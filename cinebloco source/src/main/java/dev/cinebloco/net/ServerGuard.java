/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  javax.annotation.Nullable
 *  net.minecraft.core.BlockPos
 *  net.minecraft.core.Vec3i
 *  net.minecraft.server.level.ServerLevel
 *  net.minecraft.server.level.ServerPlayer
 *  net.minecraft.world.entity.player.Player
 *  net.minecraft.world.level.block.entity.BlockEntity
 *  net.minecraft.world.phys.Vec3
 */
package dev.cinebloco.net;

import dev.cinebloco.block.ScreenBlockEntity;
import dev.cinebloco.channel.Channel;
import dev.cinebloco.config.CBConfig;
import dev.cinebloco.item.PhoneItem;
import dev.cinebloco.item.RemoteItem;
import dev.cinebloco.net.S2CFeedback;
import dev.cinebloco.screen.ScreenGeometry;
import dev.cinebloco.security.Permissions;
import dev.cinebloco.security.RateLimiter;
import java.util.function.Consumer;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Vec3i;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.phys.Vec3;

public final class ServerGuard {
    private static final RateLimiter CONTROL = new RateLimiter();
    private static final RateLimiter EDIT = new RateLimiter();
    private static final RateLimiter INFO = new RateLimiter();
    private static final RateLimiter UPLOAD = new RateLimiter();

    private ServerGuard() {
    }

    public static void run(@Nullable ServerPlayer p, BlockPos pos, Permissions.Need need, Rate rate, Consumer<ScreenBlockEntity> action) {
        if (p == null || !p.m_6084_()) {
            return;
        }
        if (!ServerGuard.acquire(p, rate)) {
            if (rate != Rate.INFO) {
                S2CFeedback.send(p, false, "cinebloco.msg.slow_down");
            }
            return;
        }
        ScreenBlockEntity be = ServerGuard.resolve(p, pos, rate == Rate.INFO);
        if (be == null) {
            if (rate != Rate.INFO) {
                S2CFeedback.send(p, false, "cinebloco.msg.too_far");
            }
            return;
        }
        if (!ServerGuard.allowed(p, be, need)) {
            return;
        }
        action.accept(be);
    }

    public static boolean allowed(ServerPlayer p, ScreenBlockEntity be, Permissions.Need need) {
        if (Permissions.can(p, be, need)) {
            return true;
        }
        S2CFeedback.send(p, false, "cinebloco.msg.no_permission");
        return false;
    }

    public static boolean allowedChannel(ServerPlayer p, Channel c, Permissions.Need need) {
        if (Permissions.canChannel(p, c, need)) {
            return true;
        }
        S2CFeedback.send(p, false, "cinebloco.channel.no_permission");
        return false;
    }

    public static boolean rateOk(ServerPlayer p, Rate rate) {
        if (ServerGuard.acquire(p, rate)) {
            return true;
        }
        if (rate != Rate.INFO) {
            S2CFeedback.send(p, false, "cinebloco.msg.slow_down");
        }
        return false;
    }

    private static boolean acquire(ServerPlayer p, Rate rate) {
        return switch (rate) {
            default -> throw new IncompatibleClassChangeError();
            case Rate.CONTROL -> CONTROL.tryAcquire(p.m_20148_(), (Integer)CBConfig.CONTROL_PER_SECOND.get());
            case Rate.EDIT -> EDIT.tryAcquire(p.m_20148_(), (Integer)CBConfig.EDIT_PER_SECOND.get());
            case Rate.INFO -> INFO.tryAcquire(p.m_20148_(), 8);
            case Rate.UPLOAD -> UPLOAD.tryAcquire(p.m_20148_(), 64);
        };
    }

    @Nullable
    public static ScreenBlockEntity resolve(ServerPlayer p, BlockPos pos, boolean lenient) {
        ServerLevel level = p.m_284548_();
        if (!level.m_46749_(pos)) {
            return null;
        }
        BlockEntity blockEntity = level.m_7702_(pos);
        if (!(blockEntity instanceof ScreenBlockEntity)) {
            return null;
        }
        ScreenBlockEntity be = (ScreenBlockEntity)blockEntity;
        ScreenBlockEntity target = be.controller();
        if (target == null) {
            return null;
        }
        double dist = ScreenGeometry.distance(be.interactionBounds(), p.m_146892_());
        if (lenient) {
            return dist <= (double)((Integer)CBConfig.MAX_RENDER_DISTANCE.get() + 32) ? target : null;
        }
        if (dist <= (double)((Integer)CBConfig.INTERACT_DISTANCE.get()).intValue()) {
            return target;
        }
        if ((RemoteItem.holdsRemoteFor((Player)p, pos) || PhoneItem.holds((Player)p)) && p.m_20182_().m_82554_(Vec3.m_82512_((Vec3i)pos)) <= (double)((Integer)CBConfig.REMOTE_RANGE.get()).intValue()) {
            return target;
        }
        return null;
    }

    public static void forget(ServerPlayer p) {
        CONTROL.forget(p.m_20148_());
        EDIT.forget(p.m_20148_());
        INFO.forget(p.m_20148_());
        UPLOAD.forget(p.m_20148_());
    }

    public static enum Rate {
        CONTROL,
        EDIT,
        INFO,
        UPLOAD;

    }
}

