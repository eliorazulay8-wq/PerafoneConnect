/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.network.FriendlyByteBuf
 *  net.minecraft.server.level.ServerPlayer
 *  net.minecraftforge.api.distmarker.Dist
 *  net.minecraftforge.fml.DistExecutor
 *  net.minecraftforge.network.NetworkEvent$Context
 */
package dev.cinebloco.net;

import dev.cinebloco.client.ClientPackets;
import dev.cinebloco.net.CBNetwork;
import java.util.function.Supplier;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.network.NetworkEvent;

public record S2CFeedback(boolean ok, String key, String arg) {
    public static void send(ServerPlayer p, boolean ok, String key) {
        CBNetwork.sendTo(p, new S2CFeedback(ok, key, ""));
    }

    public static void send(ServerPlayer p, boolean ok, String key, String arg) {
        CBNetwork.sendTo(p, new S2CFeedback(ok, key, arg == null ? "" : arg));
    }

    public static void encode(S2CFeedback m, FriendlyByteBuf b) {
        b.writeBoolean(m.ok);
        b.m_130072_(m.key, 128);
        b.m_130072_(m.arg, 256);
    }

    public static S2CFeedback decode(FriendlyByteBuf b) {
        return new S2CFeedback(b.readBoolean(), b.m_130136_(128), b.m_130136_(256));
    }

    public static void handle(S2CFeedback m, Supplier<NetworkEvent.Context> ctx) {
        DistExecutor.unsafeRunWhenOn((Dist)Dist.CLIENT, () -> () -> ClientPackets.feedback(m));
    }
}

