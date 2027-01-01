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
import dev.cinebloco.screen.ControlAction;
import java.util.function.Supplier;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.NetworkEvent;

public record C2SMp3Control(ControlAction action, long value) {
    public static void encode(C2SMp3Control m, FriendlyByteBuf b) {
        b.writeByte(m.action.ordinal());
        b.m_130103_(m.value);
    }

    public static C2SMp3Control decode(FriendlyByteBuf b) {
        return new C2SMp3Control(ControlAction.byIndex(b.readByte()), b.m_130258_());
    }

    public static void handle(C2SMp3Control m, Supplier<NetworkEvent.Context> ctx) {
        ServerPlayer p = ctx.get().getSender();
        if (p == null || !ServerGuard.rateOk(p, ServerGuard.Rate.CONTROL)) {
            return;
        }
        PortableManager.get(p.f_8924_).control(p, m.action, m.value);
    }
}

