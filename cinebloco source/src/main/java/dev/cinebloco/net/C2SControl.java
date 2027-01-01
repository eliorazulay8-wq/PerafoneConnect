/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.core.BlockPos
 *  net.minecraft.network.FriendlyByteBuf
 *  net.minecraft.server.level.ServerPlayer
 *  net.minecraft.world.entity.player.Player
 *  net.minecraft.world.level.block.Block
 *  net.minecraftforge.network.NetworkEvent$Context
 */
package dev.cinebloco.net;

import dev.cinebloco.block.ScreenBlock;
import dev.cinebloco.block.ScreenBlockEntity;
import dev.cinebloco.channel.Channel;
import dev.cinebloco.channel.ChannelManager;
import dev.cinebloco.net.ServerGuard;
import dev.cinebloco.screen.ControlAction;
import dev.cinebloco.security.Permissions;
import dev.cinebloco.server.ServerClock;
import java.util.function.Supplier;
import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.Block;
import net.minecraftforge.network.NetworkEvent;

public record C2SControl(BlockPos pos, ControlAction action, long value) {
    public static void encode(C2SControl m, FriendlyByteBuf b) {
        b.m_130064_(m.pos);
        b.writeByte(m.action.ordinal());
        b.m_130103_(m.value);
    }

    public static C2SControl decode(FriendlyByteBuf b) {
        return new C2SControl(b.m_130135_(), ControlAction.byIndex(b.readByte()), b.m_130258_());
    }

    public static void handle(C2SControl m, Supplier<NetworkEvent.Context> ctx) {
        ServerPlayer p = ctx.get().getSender();
        ServerGuard.run(p, m.pos, Permissions.Need.VIEW, ServerGuard.Rate.CONTROL, be -> C2SControl.apply(p, be, m.action, m.value));
    }

    public static void apply(ServerPlayer p, ScreenBlockEntity be, ControlAction a, long value) {
        if (a == ControlAction.POSICAO) {
            if (be.m_58904_() == null || !ServerGuard.allowed(p, be, Permissions.Need.EDIT)) {
                return;
            }
            int qual = (int)Math.max(0L, Math.min(2L, value));
            Block block = be.m_58900_().m_60734_();
            if (block instanceof ScreenBlock.Caixa) {
                ScreenBlock.Caixa caixa = (ScreenBlock.Caixa)block;
                caixa.posicao(be.m_58904_(), be.m_58899_(), be.m_58900_(), qual, (Player)p);
            } else {
                block = be.m_58900_().m_60734_();
                if (block instanceof ScreenBlock.Projetor) {
                    ScreenBlock.Projetor proj = (ScreenBlock.Projetor)block;
                    proj.posicao(be.m_58904_(), be.m_58899_(), be.m_58900_(), qual, (Player)p);
                    if (be.focar()) {
                        be.markUpdated();
                    }
                }
            }
            return;
        }
        if (a.isDevice()) {
            if (ServerGuard.allowed(p, be, Permissions.Need.CONTROL)) {
                be.deviceControl(a, value);
            }
            return;
        }
        if (be.source() == ScreenBlockEntity.Source.CHANNEL) {
            Channel c = be.tunedChannel();
            if (c == null) {
                return;
            }
            if (!(be.isOn() || a != ControlAction.PLAY && a != ControlAction.TOGGLE)) {
                if (ServerGuard.allowed(p, be, Permissions.Need.CONTROL)) {
                    be.deviceControl(ControlAction.POWER, 0L);
                }
                return;
            }
            if (!ServerGuard.allowedChannel(p, c, a.isEdit() ? Permissions.Need.EDIT : Permissions.Need.CONTROL)) {
                return;
            }
            c.program.control(a, value, ServerClock.now());
            ChannelManager.get(p.f_8924_).changed(c);
            return;
        }
        if (ServerGuard.allowed(p, be, a.isEdit() ? Permissions.Need.EDIT : Permissions.Need.CONTROL)) {
            be.programControl(a, value);
        }
    }
}

