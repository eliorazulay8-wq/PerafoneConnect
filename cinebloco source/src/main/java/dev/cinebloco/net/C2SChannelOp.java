/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  javax.annotation.Nullable
 *  net.minecraft.core.BlockPos
 *  net.minecraft.network.FriendlyByteBuf
 *  net.minecraft.server.level.ServerPlayer
 *  net.minecraftforge.network.NetworkEvent$Context
 */
package dev.cinebloco.net;

import dev.cinebloco.net.ServerGuard;
import dev.cinebloco.screen.AccessMode;
import dev.cinebloco.screen.MediaProgram;
import dev.cinebloco.security.Permissions;
import dev.cinebloco.server.ChannelActions;
import java.util.function.Supplier;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.NetworkEvent;

public record C2SChannelOp(BlockPos pos, Op op, String id, String name, int arg, @Nullable MediaProgram.Edit edit) {
    public static C2SChannelOp create(BlockPos pos, String name) {
        return new C2SChannelOp(pos, Op.CREATE, "", name, 0, null);
    }

    public static C2SChannelOp tune(BlockPos pos, String id) {
        return new C2SChannelOp(pos, Op.TUNE, id, "", 0, null);
    }

    public static C2SChannelOp untune(BlockPos pos) {
        return new C2SChannelOp(pos, Op.UNTUNE, "", "", 0, null);
    }

    public static C2SChannelOp zap(BlockPos pos, int dir) {
        return new C2SChannelOp(pos, Op.ZAP, "", "", dir, null);
    }

    public static C2SChannelOp setMode(BlockPos pos, String id, AccessMode mode) {
        return new C2SChannelOp(pos, Op.SET_MODE, id, "", mode.ordinal(), null);
    }

    public static C2SChannelOp delete(BlockPos pos, String id) {
        return new C2SChannelOp(pos, Op.DELETE, id, "", 0, null);
    }

    public static void encode(C2SChannelOp m, FriendlyByteBuf b) {
        b.m_130064_(m.pos);
        b.writeByte(m.op.ordinal());
        b.m_130072_(m.id, 24);
        b.m_130072_(m.name, 32);
        b.m_130130_(m.arg);
        b.writeBoolean(m.edit != null);
        if (m.edit != null) {
            m.edit.write(b);
        }
    }

    public static C2SChannelOp decode(FriendlyByteBuf b) {
        BlockPos pos = b.m_130135_();
        byte op = b.readByte();
        Op o = op >= 0 && op < Op.values().length ? Op.values()[op] : Op.TUNE;
        String id = b.m_130136_(24);
        String name = b.m_130136_(32);
        int arg = b.m_130242_();
        MediaProgram.Edit edit = b.readBoolean() ? MediaProgram.Edit.read(b) : null;
        return new C2SChannelOp(pos, o, id, name, arg, edit);
    }

    public static void handle(C2SChannelOp m, Supplier<NetworkEvent.Context> ctx) {
        ServerPlayer p = ctx.get().getSender();
        ServerGuard.run(p, m.pos, Permissions.Need.VIEW, ServerGuard.Rate.EDIT, be -> {
            switch (m.op) {
                case CREATE: {
                    ChannelActions.create(p, be, m.name);
                    break;
                }
                case TUNE: {
                    ChannelActions.tune(p, be, m.id);
                    break;
                }
                case UNTUNE: {
                    ChannelActions.untune(p, be);
                    break;
                }
                case ZAP: {
                    ChannelActions.zap(p, be, m.arg);
                    break;
                }
                case SET_MODE: {
                    ChannelActions.setMode(p, m.id, AccessMode.byIndex(m.arg));
                    break;
                }
                case DELETE: {
                    ChannelActions.delete(p, m.id);
                }
            }
        });
    }

    public static enum Op {
        CREATE,
        TUNE,
        UNTUNE,
        ZAP,
        SET_MODE,
        DELETE;

    }
}

