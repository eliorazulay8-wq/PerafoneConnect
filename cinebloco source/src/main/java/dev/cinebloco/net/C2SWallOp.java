/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.core.BlockPos
 *  net.minecraft.network.FriendlyByteBuf
 *  net.minecraft.server.level.ServerPlayer
 *  net.minecraft.world.level.Level
 *  net.minecraftforge.network.NetworkEvent$Context
 */
package dev.cinebloco.net;

import dev.cinebloco.block.WallManager;
import dev.cinebloco.net.S2CFeedback;
import dev.cinebloco.net.ServerGuard;
import dev.cinebloco.security.Permissions;
import java.util.function.Supplier;
import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.Level;
import net.minecraftforge.network.NetworkEvent;

public record C2SWallOp(BlockPos pos, boolean form) {
    public static void encode(C2SWallOp m, FriendlyByteBuf b) {
        b.m_130064_(m.pos);
        b.writeBoolean(m.form);
    }

    public static C2SWallOp decode(FriendlyByteBuf b) {
        return new C2SWallOp(b.m_130135_(), b.readBoolean());
    }

    public static void handle(C2SWallOp m, Supplier<NetworkEvent.Context> ctx) {
        ServerPlayer p = ctx.get().getSender();
        ServerGuard.run(p, m.pos, Permissions.Need.EDIT, ServerGuard.Rate.EDIT, be -> {
            if (be.type().joinsByTouch()) {
                if (m.form) {
                    WallManager.Result r = WallManager.joinManual(p, be);
                    S2CFeedback.send(p, r.ok(), r.key(), r.arg());
                } else if (be.wall() != null) {
                    WallManager.separate((Level)p.m_284548_(), be);
                    S2CFeedback.send(p, true, "cinebloco.wall.split");
                }
            } else if (m.form) {
                WallManager.Result r = WallManager.form(p, be);
                S2CFeedback.send(p, r.ok(), r.key(), r.arg());
            } else if (be.wall() != null) {
                WallManager.dissolve((Level)p.m_284548_(), be);
                S2CFeedback.send(p, true, "cinebloco.wall.dissolved");
            }
        });
    }
}

