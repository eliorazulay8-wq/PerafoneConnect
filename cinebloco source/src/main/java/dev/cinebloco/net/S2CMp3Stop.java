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

import dev.cinebloco.client.ClientMp3s;
import java.util.function.Supplier;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.network.NetworkEvent;

public record S2CMp3Stop(int entityId) {
    public static void encode(S2CMp3Stop m, FriendlyByteBuf b) {
        b.m_130130_(m.entityId);
    }

    public static S2CMp3Stop decode(FriendlyByteBuf b) {
        return new S2CMp3Stop(b.m_130242_());
    }

    public static void handle(S2CMp3Stop m, Supplier<NetworkEvent.Context> ctx) {
        DistExecutor.unsafeRunWhenOn((Dist)Dist.CLIENT, () -> () -> ClientMp3s.remove(m.entityId));
    }
}

