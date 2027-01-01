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
import dev.cinebloco.screen.MediaItem;
import dev.cinebloco.security.Permissions;
import dev.cinebloco.server.PhoneActions;
import java.util.function.Supplier;
import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.NetworkEvent;

public record C2SPhoneCast(BlockPos pos, MediaItem item, long startMs) {
    public static void encode(C2SPhoneCast m, FriendlyByteBuf b) {
        b.m_130064_(m.pos);
        m.item.write(b);
        b.m_130103_(Math.max(0L, m.startMs));
    }

    public static C2SPhoneCast decode(FriendlyByteBuf b) {
        return new C2SPhoneCast(b.m_130135_(), MediaItem.read(b), b.m_130258_());
    }

    public static void handle(C2SPhoneCast m, Supplier<NetworkEvent.Context> ctx) {
        ServerPlayer p = ctx.get().getSender();
        ServerGuard.run(p, m.pos, Permissions.Need.VIEW, ServerGuard.Rate.EDIT, be -> PhoneActions.cast(p, be, m.item, m.startMs));
    }
}

