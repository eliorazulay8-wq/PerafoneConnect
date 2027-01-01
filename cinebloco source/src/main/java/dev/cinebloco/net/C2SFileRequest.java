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

public record C2SFileRequest(byte[] hash, String ext, int op) {
    public static final int GET = 0;
    public static final int STOP = 1;
    public static final int CANCEL_UPLOAD = 2;

    public static void encode(C2SFileRequest m, FriendlyByteBuf b) {
        b.m_130087_(m.hash);
        b.m_130072_(m.ext, 8);
        b.writeByte(m.op);
    }

    public static C2SFileRequest decode(FriendlyByteBuf b) {
        return new C2SFileRequest(b.m_130101_(32), b.m_130136_(8), b.readByte());
    }

    public static void handle(C2SFileRequest m, Supplier<NetworkEvent.Context> ctx) {
        ServerPlayer p = ctx.get().getSender();
        if (p == null || !ServerGuard.rateOk(p, ServerGuard.Rate.INFO)) {
            return;
        }
        FileStore store = FileStore.get(p.f_8924_);
        switch (m.op) {
            case 0: {
                store.request(p, m.hash, m.ext);
                break;
            }
            case 1: {
                store.stop(p, m.hash);
                break;
            }
            case 2: {
                store.cancelUpload(p, m.hash);
                break;
            }
        }
    }
}

