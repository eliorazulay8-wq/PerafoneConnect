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

public record C2SFileChunk(byte[] hash, long offset, byte[] data) {
    public static void encode(C2SFileChunk m, FriendlyByteBuf b) {
        b.m_130087_(m.hash);
        b.m_130103_(m.offset);
        b.m_130087_(m.data);
    }

    public static C2SFileChunk decode(FriendlyByteBuf b) {
        return new C2SFileChunk(b.m_130101_(32), b.m_130258_(), b.m_130101_(30720));
    }

    public static void handle(C2SFileChunk m, Supplier<NetworkEvent.Context> ctx) {
        ctx.get().setPacketHandled(true);
        ServerPlayer p = ctx.get().getSender();
        if (p == null) {
            return;
        }
        FileStore.get(p.f_8924_).chunk(p, m.hash, m.offset, m.data);
    }
}

