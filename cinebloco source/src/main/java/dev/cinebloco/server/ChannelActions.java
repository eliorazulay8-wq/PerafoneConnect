/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.server.level.ServerPlayer
 */
package dev.cinebloco.server;

import dev.cinebloco.block.ScreenBlockEntity;
import dev.cinebloco.channel.Channel;
import dev.cinebloco.channel.ChannelManager;
import dev.cinebloco.config.CBConfig;
import dev.cinebloco.net.S2CFeedback;
import dev.cinebloco.net.ServerGuard;
import dev.cinebloco.screen.AccessMode;
import dev.cinebloco.screen.MediaProgram;
import dev.cinebloco.security.Permissions;
import dev.cinebloco.server.MediaRules;
import dev.cinebloco.server.ServerClock;
import net.minecraft.server.level.ServerPlayer;

public final class ChannelActions {
    private ChannelActions() {
    }

    public static void create(ServerPlayer p, ScreenBlockEntity be, String rawName) {
        if (!ServerGuard.allowed(p, be, Permissions.Need.EDIT)) {
            return;
        }
        ChannelManager cm = ChannelManager.get(p.f_8924_);
        if (!Permissions.isAdmin(p) && cm.countOwnedBy(p.m_20148_()) >= (Integer)CBConfig.MAX_CHANNELS_PER_PLAYER.get()) {
            S2CFeedback.send(p, false, "cinebloco.channel.limit", String.valueOf(CBConfig.MAX_CHANNELS_PER_PLAYER.get()));
            return;
        }
        String base = Channel.normalizeId(rawName);
        if (base == null) {
            S2CFeedback.send(p, false, "cinebloco.channel.bad_name");
            return;
        }
        Object id = base;
        for (int n = 2; cm.get((String)id) != null && n < 100; ++n) {
            String suffix = "-" + n;
            id = (base.length() + suffix.length() > 24 ? base.substring(0, 24 - suffix.length()) : base) + suffix;
        }
        Channel c = cm.create((String)id, Channel.cleanName(rawName), p, be.program().copy());
        if (c == null) {
            S2CFeedback.send(p, false, "cinebloco.channel.full");
            return;
        }
        cm.changed(c);
        be.tune(c.id);
        S2CFeedback.send(p, true, "cinebloco.channel.created", c.name);
    }

    public static void tune(ServerPlayer p, ScreenBlockEntity be, String id) {
        if (!ServerGuard.allowed(p, be, Permissions.Need.EDIT)) {
            return;
        }
        Channel c = ChannelManager.get(p.f_8924_).get(id);
        if (c == null) {
            S2CFeedback.send(p, false, "cinebloco.channel.missing");
            return;
        }
        be.tune(c.id);
        S2CFeedback.send(p, true, "cinebloco.channel.tuned", c.name);
    }

    public static void untune(ServerPlayer p, ScreenBlockEntity be) {
        if (!ServerGuard.allowed(p, be, Permissions.Need.EDIT)) {
            return;
        }
        be.tune("");
        S2CFeedback.send(p, true, "cinebloco.channel.untuned");
    }

    public static void zap(ServerPlayer p, ScreenBlockEntity be, int dir) {
        boolean tuned = !be.channelId().isEmpty();
        if (!ServerGuard.allowed(p, be, tuned ? Permissions.Need.CONTROL : Permissions.Need.EDIT)) {
            return;
        }
        Channel next = ChannelManager.get(p.f_8924_).neighbor(be.channelId(), dir >= 0 ? 1 : -1);
        if (next == null) {
            S2CFeedback.send(p, false, "cinebloco.channel.none");
            return;
        }
        be.tune(next.id);
        S2CFeedback.send(p, true, "cinebloco.channel.tuned", next.name);
    }

    public static void edit(ServerPlayer p, String id, MediaProgram.Edit edit, boolean quiet) {
        ChannelManager cm = ChannelManager.get(p.f_8924_);
        Channel c = cm.get(id);
        if (c == null) {
            S2CFeedback.send(p, false, "cinebloco.channel.missing");
            return;
        }
        if (!ServerGuard.allowedChannel(p, c, Permissions.Need.EDIT)) {
            return;
        }
        MediaRules.Validated v = MediaRules.validate(edit.items(), p);
        if (!v.ok()) {
            S2CFeedback.send(p, false, "cinebloco.msg.item_bad", String.valueOf(v.errorIndex() + 1));
            return;
        }
        c.program.apply(v.items(), edit, ServerClock.now());
        cm.changed(c);
        if (!quiet) {
            S2CFeedback.send(p, true, "cinebloco.msg.saved");
        }
    }

    public static void setMode(ServerPlayer p, String id, AccessMode mode) {
        ChannelManager cm = ChannelManager.get(p.f_8924_);
        Channel c = cm.get(id);
        if (c == null) {
            return;
        }
        if (!ServerGuard.allowedChannel(p, c, Permissions.Need.MANAGE)) {
            return;
        }
        c.mode = mode;
        cm.changed(c);
        S2CFeedback.send(p, true, "cinebloco.msg.saved");
    }

    public static void delete(ServerPlayer p, String id) {
        ChannelManager cm = ChannelManager.get(p.f_8924_);
        Channel c = cm.get(id);
        if (c == null) {
            return;
        }
        if (!ServerGuard.allowedChannel(p, c, Permissions.Need.MANAGE)) {
            return;
        }
        cm.delete(c.id);
        S2CFeedback.send(p, true, "cinebloco.channel.deleted", c.name);
    }
}

