/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.server.level.ServerPlayer
 *  net.minecraft.world.level.GameType
 */
package dev.cinebloco.security;

import dev.cinebloco.block.ScreenBlockEntity;
import dev.cinebloco.channel.Channel;
import dev.cinebloco.config.CBConfig;
import dev.cinebloco.screen.AccessMode;
import dev.cinebloco.screen.ScreenAccess;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.GameType;

public final class Permissions {
    public static final int BIT_CONTROL = 1;
    public static final int BIT_EDIT = 2;
    public static final int BIT_MANAGE = 4;
    public static final int BIT_BYPASS = 8;
    public static final int BIT_ADMIN = 16;

    private Permissions() {
    }

    public static boolean isAdmin(ServerPlayer p) {
        return p.m_20310_(((Integer)CBConfig.OP_LEVEL.get()).intValue());
    }

    public static boolean can(ServerPlayer p, ScreenBlockEntity screen, Need need) {
        if (need == Need.VIEW) {
            return true;
        }
        if (p.m_5833_()) {
            return false;
        }
        if (Permissions.isAdmin(p)) {
            return true;
        }
        ScreenAccess a = screen.access();
        if (a.isOwner(p.m_20148_())) {
            return true;
        }
        if (a.isTrusted(p.m_20148_())) {
            return need != Need.MANAGE;
        }
        boolean adventure = p.f_8941_.m_9290_() == GameType.ADVENTURE;
        return switch (need) {
            case Need.CONTROL -> {
                if (a.mode != AccessMode.PRIVADO && (!adventure || ((Boolean)CBConfig.ADVENTURE_CAN_CONTROL.get()).booleanValue())) {
                    yield true;
                }
                yield false;
            }
            case Need.EDIT -> {
                if (a.mode == AccessMode.PUBLICO && !adventure) {
                    yield true;
                }
                yield false;
            }
            case Need.MANAGE -> {
                if (a.owner == null && a.mode == AccessMode.PUBLICO && !adventure) {
                    yield true;
                }
                yield false;
            }
            default -> false;
        };
    }

    public static boolean canChannel(ServerPlayer p, Channel c, Need need) {
        if (need == Need.VIEW) {
            return true;
        }
        if (p.m_5833_()) {
            return false;
        }
        if (Permissions.isAdmin(p) || c.isOwner(p.m_20148_())) {
            return true;
        }
        boolean adventure = p.f_8941_.m_9290_() == GameType.ADVENTURE;
        return switch (need) {
            case Need.CONTROL -> {
                if (c.mode != AccessMode.PRIVADO && (!adventure || ((Boolean)CBConfig.ADVENTURE_CAN_CONTROL.get()).booleanValue())) {
                    yield true;
                }
                yield false;
            }
            case Need.EDIT -> {
                if (c.mode == AccessMode.PUBLICO && !adventure) {
                    yield true;
                }
                yield false;
            }
            default -> false;
        };
    }

    public static int mask(ServerPlayer p, ScreenBlockEntity screen) {
        int m = 0;
        if (Permissions.can(p, screen, Need.CONTROL)) {
            m |= 1;
        }
        if (Permissions.can(p, screen, Need.EDIT)) {
            m |= 2;
        }
        if (Permissions.can(p, screen, Need.MANAGE)) {
            m |= 4;
        }
        if (Permissions.isAdmin(p) && ((Boolean)CBConfig.OPS_BYPASS_WHITELIST.get()).booleanValue()) {
            m |= 8;
        }
        if (Permissions.isAdmin(p)) {
            m |= 0x10;
        }
        return m;
    }

    public static enum Need {
        VIEW,
        CONTROL,
        EDIT,
        MANAGE;

    }
}

