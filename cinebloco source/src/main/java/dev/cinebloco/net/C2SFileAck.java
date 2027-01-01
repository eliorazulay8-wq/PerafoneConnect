/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.network.FriendlyByteBuf
 *  net.minecraft.server.level.ServerPlayer
 *  net.minecraftforge.network.NetworkEvent$Context
 */
package dev.cinebloco.net;

import dev.cinebloco.server.FileStore;
import java.util.function.Supplier;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.NetworkEvent;

public record C2SFileAck(byte[] hash, long received) {
    public static void encode(C2SFileAck m, FriendlyByteBuf b) {
        b.m_130087_(m.hash);
        b.m_130103_(m.received);
    }

    public static C2SFileAck decode(FriendlyByteBuf b) {
        return new C2SFileAck(b.m_130101_(32), b.m_130258_());
    }

    public static void handle(C2SFileAck m, Supplier<NetworkEvent.Context> ctx) {
        ctx.get().setPacketHandled(true);
        ServerPlayer p = ctx.get().getSender();
        if (p == null) {
            return;
        }
        FileStore.get(p.f_8924_).ack(p, m.hash, m.received);
    }
}

