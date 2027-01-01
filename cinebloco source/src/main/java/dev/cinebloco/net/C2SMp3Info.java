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
import dev.cinebloco.portable.PortableManager;
import java.util.UUID;
import java.util.function.Supplier;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.NetworkEvent;

public record C2SMp3Info(UUID id, int serial, long durationMs) {
    public static void encode(C2SMp3Info m, FriendlyByteBuf b) {
        b.m_130077_(m.id);
        b.m_130130_(m.serial);
        b.m_130103_(m.durationMs);
    }

    public static C2SMp3Info decode(FriendlyByteBuf b) {
        return new C2SMp3Info(b.m_130259_(), b.m_130242_(), b.m_130258_());
    }

    public static void handle(C2SMp3Info m, Supplier<NetworkEvent.Context> ctx) {
        ServerPlayer p = ctx.get().getSender();
        if (p == null || !ServerGuard.rateOk(p, ServerGuard.Rate.INFO)) {
            return;
        }
        PortableManager.get(p.f_8924_).reportDuration(p, m.id, m.serial, m.durationMs);
    }
}

