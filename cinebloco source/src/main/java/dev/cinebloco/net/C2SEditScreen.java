/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.core.BlockPos
 *  net.minecraft.network.FriendlyByteBuf
 *  net.minecraft.server.level.ServerPlayer
 *  net.minecraftforge.network.NetworkEvent$Context
 */
package dev.cinebloco.net;

import dev.cinebloco.net.ServerGuard;
import dev.cinebloco.screen.ScreenSettings;
import dev.cinebloco.security.Permissions;
import java.util.function.Supplier;
import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.NetworkEvent;

public record C2SEditScreen(BlockPos pos, ScreenSettings settings) {
    public static void encode(C2SEditScreen m, FriendlyByteBuf b) {
        b.m_130064_(m.pos);
        m.settings.write(b);
    }

    public static C2SEditScreen decode(FriendlyByteBuf b) {
        return new C2SEditScreen(b.m_130135_(), ScreenSettings.read(b));
    }

    public static void handle(C2SEditScreen m, Supplier<NetworkEvent.Context> ctx) {
        ServerPlayer p = ctx.get().getSender();
        ServerGuard.run(p, m.pos, Permissions.Need.EDIT, ServerGuard.Rate.EDIT, be -> be.applySettings(m.settings));
    }
}

