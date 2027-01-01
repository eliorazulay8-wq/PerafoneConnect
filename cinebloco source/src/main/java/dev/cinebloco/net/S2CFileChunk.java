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

public record S2CFileChunk(byte[] hash, long offset, long total, byte[] data) {
    public static void encode(S2CFileChunk m, FriendlyByteBuf b) {
        b.m_130087_(m.hash);
        b.m_130103_(m.offset);
        b.m_130103_(m.total);
        b.m_130087_(m.data);
    }

    public static S2CFileChunk decode(FriendlyByteBuf b) {
        return new S2CFileChunk(b.m_130101_(32), b.m_130258_(), b.m_130258_(), b.m_130101_(30720));
    }

    public static void handle(S2CFileChunk m, Supplier<NetworkEvent.Context> ctx) {
        ctx.get().setPacketHandled(true);
        DistExecutor.unsafeRunWhenOn((Dist)Dist.CLIENT, () -> () -> ClientFiles.onChunk(m));
    }
}

