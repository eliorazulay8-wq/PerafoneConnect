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
import dev.cinebloco.security.Permissions;
import java.util.function.Supplier;
import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.NetworkEvent;

public record C2SMediaInfo(BlockPos pos, String source, int serial, long durationMs, boolean image) {
    public static void encode(C2SMediaInfo m, FriendlyByteBuf b) {
        b.m_130064_(m.pos);
        b.m_130072_(m.source, 32);
        b.m_130130_(m.serial);
        b.m_130103_(m.durationMs);
        b.writeBoolean(m.image);
    }

    public static C2SMediaInfo decode(FriendlyByteBuf b) {
        return new C2SMediaInfo(b.m_130135_(), b.m_130136_(32), b.m_130242_(), b.m_130258_(), b.readBoolean());
    }

    public static void handle(C2SMediaInfo m, Supplier<NetworkEvent.Context> ctx) {
        ServerPlayer p = ctx.get().getSender();
        ServerGuard.run(p, m.pos, Permissions.Need.VIEW, ServerGuard.Rate.INFO, be -> be.reportMedia(m.source, m.serial, m.durationMs, m.image));
    }
}

