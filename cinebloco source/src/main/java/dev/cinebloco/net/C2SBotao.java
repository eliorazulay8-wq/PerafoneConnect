/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.core.BlockPos
 *  net.minecraft.network.FriendlyByteBuf
 *  net.minecraft.server.level.ServerPlayer
 *  net.minecraft.util.Mth
 *  net.minecraftforge.network.NetworkEvent$Context
 */
package dev.cinebloco.net;

import dev.cinebloco.block.Controles;
import dev.cinebloco.net.ServerGuard;
import dev.cinebloco.security.Permissions;
import java.util.function.Supplier;
import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Mth;
import net.minecraftforge.network.NetworkEvent;

public record C2SBotao(BlockPos pos, int peca, int giro) {
    public static void encode(C2SBotao m, FriendlyByteBuf b) {
        b.m_130064_(m.pos);
        b.writeByte(m.peca);
        b.writeByte(m.giro);
    }

    public static C2SBotao decode(FriendlyByteBuf b) {
        return new C2SBotao(b.m_130135_(), b.readByte(), b.readByte());
    }

    public static void handle(C2SBotao m, Supplier<NetworkEvent.Context> ctx) {
        ServerPlayer p = ctx.get().getSender();
        Controles.Part[] pecas = Controles.Part.values();
        if (p == null || m.peca < 0 || m.peca >= pecas.length || !pecas[m.peca].gira() || m.giro == 0) {
            return;
        }
        if (!p.m_21205_().m_41619_()) {
            return;
        }
        int giro = Mth.m_14045_((int)m.giro, (int)-10, (int)10);
        ServerGuard.run(p, m.pos, Permissions.Need.VIEW, ServerGuard.Rate.CONTROL, be -> {
            if (Controles.temControles(be.type())) {
                Controles.press(p, be, pecas[m.peca], giro);
            }
        });
    }
}

