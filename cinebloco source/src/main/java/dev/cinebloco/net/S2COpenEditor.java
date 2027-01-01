/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.core.BlockPos
 *  net.minecraft.network.FriendlyByteBuf
 *  net.minecraftforge.api.distmarker.Dist
 *  net.minecraftforge.fml.DistExecutor
 *  net.minecraftforge.network.NetworkEvent$Context
 */
package dev.cinebloco.net;

import dev.cinebloco.client.ClientPackets;
import java.util.function.Supplier;
import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.network.NetworkEvent;

public record S2COpenEditor(BlockPos pos, int permissions, boolean viaRemote) {
    public static void encode(S2COpenEditor m, FriendlyByteBuf b) {
        b.m_130064_(m.pos);
        b.writeByte(m.permissions);
        b.writeBoolean(m.viaRemote);
    }

    public static S2COpenEditor decode(FriendlyByteBuf b) {
        return new S2COpenEditor(b.m_130135_(), b.readByte(), b.readBoolean());
    }

    public static void handle(S2COpenEditor m, Supplier<NetworkEvent.Context> ctx) {
        DistExecutor.unsafeRunWhenOn((Dist)Dist.CLIENT, () -> () -> ClientPackets.openEditor(m));
    }
}

