/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.network.FriendlyByteBuf
 *  net.minecraft.server.level.ServerPlayer
 *  net.minecraft.world.InteractionHand
 *  net.minecraftforge.network.NetworkEvent$Context
 *  net.minecraftforge.network.PacketDistributor
 */
package dev.cinebloco.net;

import dev.cinebloco.item.Inspecionavel;
import dev.cinebloco.net.CBNetwork;
import dev.cinebloco.net.S2CInspecionar;
import dev.cinebloco.net.ServerGuard;
import java.util.function.Supplier;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraftforge.network.NetworkEvent;
import net.minecraftforge.network.PacketDistributor;

public record C2SInspecionar(boolean principal, int variacao) {
    public static void encode(C2SInspecionar m, FriendlyByteBuf b) {
        b.writeBoolean(m.principal);
        b.writeByte(m.variacao);
    }

    public static C2SInspecionar decode(FriendlyByteBuf b) {
        return new C2SInspecionar(b.readBoolean(), Math.max(0, Math.min(15, b.readByte())));
    }

    public static void handle(C2SInspecionar m, Supplier<NetworkEvent.Context> ctx) {
        ServerPlayer p = ctx.get().getSender();
        if (p == null || !ServerGuard.rateOk(p, ServerGuard.Rate.INFO)) {
            return;
        }
        if (!Inspecionavel.pode(p.m_21120_(m.principal ? InteractionHand.MAIN_HAND : InteractionHand.OFF_HAND))) {
            return;
        }
        CBNetwork.CHANNEL.send(PacketDistributor.TRACKING_ENTITY.with(() -> p), (Object)new S2CInspecionar(p.m_19879_(), m.principal, m.variacao));
    }
}

