/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.network.FriendlyByteBuf
 *  net.minecraft.server.level.ServerPlayer
 *  net.minecraftforge.network.NetworkEvent$Context
 */
package dev.cinebloco.net;

import dev.cinebloco.net.ServerGuard;
import dev.cinebloco.server.FileStore;
import java.util.function.Supplier;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.NetworkEvent;

public record C2SFileOffer(byte[] hash, String ext, long size, String name) {
    public static final int MAX_NAME = 120;

    public static void encode(C2SFileOffer m, FriendlyByteBuf b) {
        b.m_130087_(m.hash);
        b.m_130072_(m.ext, 8);
        b.m_130103_(m.size);
        b.m_130072_(m.name.length() > 120 ? m.name.substring(0, 120) : m.name, 120);
    }

    public static C2SFileOffer decode(FriendlyByteBuf b) {
        return new C2SFileOffer(b.m_130101_(32), b.m_130136_(8), b.m_130258_(), b.m_130136_(120));
    }

    public static void handle(C2SFileOffer m, Supplier<NetworkEvent.Context> ctx) {
        ServerPlayer p = ctx.get().getSender();
        if (p == null || !ServerGuard.rateOk(p, ServerGuard.Rate.EDIT)) {
            return;
        }
        FileStore.get(p.f_8924_).offer(p, m.hash, m.ext, m.size, m.name);
    }
}

