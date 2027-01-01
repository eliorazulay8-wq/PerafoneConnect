/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.server.level.ServerPlayer
 *  net.minecraft.world.entity.player.Player
 */
package dev.cinebloco.server;

import dev.cinebloco.block.ScreenBlockEntity;
import dev.cinebloco.item.PhoneItem;
import dev.cinebloco.net.S2CFeedback;
import dev.cinebloco.net.ServerGuard;
import dev.cinebloco.screen.MediaItem;
import dev.cinebloco.security.Permissions;
import dev.cinebloco.security.UrlPolicy;
import dev.cinebloco.server.MediaRules;
import java.util.List;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;

public final class PhoneActions {
    private PhoneActions() {
    }

    public static void cast(ServerPlayer p, ScreenBlockEntity be, MediaItem item, long startMs) {
        if (!PhoneItem.holds((Player)p) || p.m_5833_()) {
            return;
        }
        if (!ServerGuard.allowed(p, be, Permissions.Need.EDIT)) {
            return;
        }
        if (be.source() == ScreenBlockEntity.Source.TAPE && !be.hasPendrive()) {
            S2CFeedback.send(p, false, "cinebloco.phone.cast_tape");
            return;
        }
        UrlPolicy.Check c = MediaRules.check(item.url(), p);
        if (c.status() != UrlPolicy.Status.OK) {
            S2CFeedback.send(p, false, c.status().key);
            return;
        }
        MediaRules.Validated v = MediaRules.validate(List.of(item), p);
        if (!v.ok() || v.items().isEmpty()) {
            S2CFeedback.send(p, false, "cinebloco.msg.item_bad", "1");
            return;
        }
        if (be.source() == ScreenBlockEntity.Source.CHANNEL) {
            be.tune("");
        }
        be.castNow(v.items().get(0), startMs);
        S2CFeedback.send(p, true, "cinebloco.phone.casting", be.displayName().getString());
    }
}

