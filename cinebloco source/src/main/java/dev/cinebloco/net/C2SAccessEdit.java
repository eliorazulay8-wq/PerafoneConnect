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

import dev.cinebloco.net.S2CFeedback;
import dev.cinebloco.net.ServerGuard;
import dev.cinebloco.screen.AccessMode;
import dev.cinebloco.security.Permissions;
import java.util.UUID;
import java.util.function.Supplier;
import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.NetworkEvent;

public record C2SAccessEdit(BlockPos pos, Op op, AccessMode mode, String name, UUID id) {
    private static final UUID NIL = new UUID(0L, 0L);

    public static C2SAccessEdit setMode(BlockPos pos, AccessMode mode) {
        return new C2SAccessEdit(pos, Op.SET_MODE, mode, "", NIL);
    }

    public static C2SAccessEdit add(BlockPos pos, String name) {
        return new C2SAccessEdit(pos, Op.ADD_TRUSTED, AccessMode.SO_CONTROLE, name, NIL);
    }

    public static C2SAccessEdit remove(BlockPos pos, UUID id) {
        return new C2SAccessEdit(pos, Op.REMOVE_TRUSTED, AccessMode.SO_CONTROLE, "", id);
    }

    public static void encode(C2SAccessEdit m, FriendlyByteBuf b) {
        b.m_130064_(m.pos);
        b.writeByte(m.op.ordinal());
        b.writeByte(m.mode.ordinal());
        b.m_130072_(m.name, 16);
        b.m_130077_(m.id);
    }

    public static C2SAccessEdit decode(FriendlyByteBuf b) {
        BlockPos pos = b.m_130135_();
        byte op = b.readByte();
        Op o = op >= 0 && op < Op.values().length ? Op.values()[op] : Op.SET_MODE;
        return new C2SAccessEdit(pos, o, AccessMode.byIndex(b.readByte()), b.m_130136_(16), b.m_130259_());
    }

    public static void handle(C2SAccessEdit m, Supplier<NetworkEvent.Context> ctx) {
        ServerPlayer p = ctx.get().getSender();
        ServerGuard.run(p, m.pos, Permissions.Need.MANAGE, ServerGuard.Rate.EDIT, be -> {
            switch (m.op) {
                case SET_MODE: {
                    be.setAccessMode(m.mode);
                    S2CFeedback.send(p, true, "cinebloco.msg.saved");
                    break;
                }
                case ADD_TRUSTED: {
                    ServerPlayer target = p.f_8924_.m_6846_().m_11255_(m.name);
                    if (target == null) {
                        S2CFeedback.send(p, false, "cinebloco.msg.player_offline", m.name);
                        break;
                    }
                    if (be.addTrusted(target.m_20148_(), target.m_36316_().getName())) {
                        S2CFeedback.send(p, true, "cinebloco.msg.trusted_added", target.m_36316_().getName());
                        break;
                    }
                    S2CFeedback.send(p, false, "cinebloco.msg.trusted_full");
                    break;
                }
                case REMOVE_TRUSTED: {
                    be.removeTrusted(m.id);
                }
            }
        });
    }

    public static enum Op {
        SET_MODE,
        ADD_TRUSTED,
        REMOVE_TRUSTED;

    }
}

