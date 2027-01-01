/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.network.FriendlyByteBuf
 *  net.minecraft.server.level.ServerPlayer
 *  net.minecraft.world.InteractionHand
 *  net.minecraftforge.network.NetworkEvent$Context
 */
package dev.cinebloco.net;

import dev.cinebloco.net.ServerGuard;
import dev.cinebloco.server.PendriveActions;
import java.util.function.Supplier;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraftforge.network.NetworkEvent;

public record C2SPendriveName(InteractionHand hand, String name) {
    public static void encode(C2SPendriveName m, FriendlyByteBuf b) {
        b.m_130068_((Enum)m.hand);
        b.m_130072_(m.name, 64);
    }

    public static C2SPendriveName decode(FriendlyByteBuf b) {
        return new C2SPendriveName((InteractionHand)b.m_130066_(InteractionHand.class), b.m_130136_(64));
    }

    public static void handle(C2SPendriveName m, Supplier<NetworkEvent.Context> ctx) {
        ServerPlayer p = ctx.get().getSender();
        if (p == null || !ServerGuard.rateOk(p, ServerGuard.Rate.EDIT)) {
            return;
        }
        PendriveActions.rename(p, m.hand, m.name);
    }
}

