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

import dev.cinebloco.client.ClientClock;
import java.util.function.Supplier;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.network.NetworkEvent;

public record S2CClockSync(long serverNowMs, long arrivedAtMs) {
    public S2CClockSync(long serverNowMs) {
        this(serverNowMs, 0L);
    }

    public static void encode(S2CClockSync m, FriendlyByteBuf b) {
        b.writeLong(m.serverNowMs);
    }

    public static S2CClockSync decode(FriendlyByteBuf b) {
        return new S2CClockSync(b.readLong(), System.currentTimeMillis());
    }

    public static void handle(S2CClockSync m, Supplier<NetworkEvent.Context> ctx) {
        DistExecutor.unsafeRunWhenOn((Dist)Dist.CLIENT, () -> () -> ClientClock.onSync(m.serverNowMs, m.arrivedAtMs));
    }
}

