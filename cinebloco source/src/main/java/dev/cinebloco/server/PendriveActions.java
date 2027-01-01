/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.server.level.ServerPlayer
 *  net.minecraft.world.InteractionHand
 *  net.minecraft.world.item.ItemStack
 */
package dev.cinebloco.server;

import dev.cinebloco.item.PendriveItem;
import dev.cinebloco.net.S2CFeedback;
import dev.cinebloco.screen.MediaItem;
import dev.cinebloco.server.MediaRules;
import java.util.List;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;

public final class PendriveActions {
    private PendriveActions() {
    }

    public static void write(ServerPlayer p, InteractionHand hand, List<MediaItem> items) {
        ItemStack held = p.m_21120_(hand);
        if (!PendriveItem.is(held) || p.m_5833_()) {
            return;
        }
        List<MediaItem> list = items.size() > 32 ? items.subList(0, 32) : items;
        MediaRules.Validated v = MediaRules.validate(list, p);
        if (!v.ok()) {
            S2CFeedback.send(p, false, "cinebloco.msg.item_bad", String.valueOf(v.errorIndex() + 1));
            return;
        }
        PendriveItem.setItems(held, v.items());
    }

    public static void rename(ServerPlayer p, InteractionHand hand, String name) {
        ItemStack held = p.m_21120_(hand);
        if (!PendriveItem.is(held) || p.m_5833_()) {
            return;
        }
        PendriveItem.setName(held, name);
    }
}

