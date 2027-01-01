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
import java.util.function.Supplier;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.NetworkEvent;

public record C2SMp3Mode(boolean speaker, int range, int fone) {
    public C2SMp3Mode(boolean speaker, int range) {
        this(speaker, range, -1);
    }

    public static void encode(C2SMp3Mode m, FriendlyByteBuf b) {
        b.writeBoolean(m.speaker);
        b.m_130130_(m.range);
        b.m_130130_(m.fone + 1);
    }

    public static C2SMp3Mode decode(FriendlyByteBuf b) {
        return new C2SMp3Mode(b.readBoolean(), b.m_130242_(), b.m_130242_() - 1);
    }

    public static void handle(C2SMp3Mode m, Supplier<NetworkEvent.Context> ctx) {
        ServerPlayer p = ctx.get().getSender();
        if (p == null || !ServerGuard.rateOk(p, ServerGuard.Rate.CONTROL)) {
            return;
        }
        PortableManager.get(p.f_8924_).setMode(p, m.speaker, m.range, m.fone);
    }
}

