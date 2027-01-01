/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.network.FriendlyByteBuf
 *  net.minecraftforge.api.distmarker.Dist
 *  net.minecraftforge.fml.DistExecutor
 *  net.minecraftforge.network.NetworkEvent$Context
 */
package dev.cinebloco.net;

import dev.cinebloco.client.files.ClientFiles;
import java.util.function.Supplier;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.network.NetworkEvent;

public record S2CFileStatus(byte[] hash, Kind kind, long value, String key) {
    public static void encode(S2CFileStatus m, FriendlyByteBuf b) {
        b.m_130087_(m.hash);
        b.m_130068_((Enum)m.kind);
        b.m_130103_(m.value);
        b.m_130072_(m.key, 96);
    }

    public static S2CFileStatus decode(FriendlyByteBuf b) {
        return new S2CFileStatus(b.m_130101_(32), (Kind)b.m_130066_(Kind.class), b.m_130258_(), b.m_130136_(96));
    }

    public static void handle(S2CFileStatus m, Supplier<NetworkEvent.Context> ctx) {
        ctx.get().setPacketHandled(true);
        DistExecutor.unsafeRunWhenOn((Dist)Dist.CLIENT, () -> () -> ClientFiles.onStatus(m));
    }

    public static enum Kind {
        HAVE,
        SEND,
        ACK,
        DONE,
        FAILED,
        MISSING;

    }
}

