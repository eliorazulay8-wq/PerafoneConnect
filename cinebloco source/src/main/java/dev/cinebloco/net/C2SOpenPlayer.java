/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.core.BlockPos
 *  net.minecraft.network.FriendlyByteBuf
 *  net.minecraft.server.level.ServerPlayer
 *  net.minecraft.world.entity.player.Player
 *  net.minecraftforge.network.NetworkEvent$Context
 */
package dev.cinebloco.net;

import dev.cinebloco.item.RemoteItem;
import dev.cinebloco.net.CBNetwork;
import dev.cinebloco.net.S2COpenEditor;
import dev.cinebloco.net.ServerGuard;
import dev.cinebloco.security.Permissions;
import java.util.function.Supplier;
import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.network.NetworkEvent;

public record C2SOpenPlayer(BlockPos pos) {
    public static void encode(C2SOpenPlayer m, FriendlyByteBuf b) {
        b.m_130064_(m.pos);
    }

    public static C2SOpenPlayer decode(FriendlyByteBuf b) {
        return new C2SOpenPlayer(b.m_130135_());
    }

    public static void handle(C2SOpenPlayer m, Supplier<NetworkEvent.Context> ctx) {
        ServerPlayer p = ctx.get().getSender();
        ServerGuard.run(p, m.pos, Permissions.Need.VIEW, ServerGuard.Rate.CONTROL, be -> CBNetwork.sendTo(p, new S2COpenEditor(be.m_58899_(), Permissions.mask(p, be), RemoteItem.holdsRemoteFor((Player)p, m.pos))));
    }
}

