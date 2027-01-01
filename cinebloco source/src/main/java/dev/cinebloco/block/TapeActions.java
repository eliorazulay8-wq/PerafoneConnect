/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.server.level.ServerPlayer
 *  net.minecraft.sounds.SoundEvents
 *  net.minecraft.sounds.SoundSource
 *  net.minecraft.world.InteractionHand
 *  net.minecraft.world.item.Item
 *  net.minecraft.world.item.ItemStack
 */
package dev.cinebloco.block;

import dev.cinebloco.block.ScreenBlockEntity;
import dev.cinebloco.item.PendriveItem;
import dev.cinebloco.item.TabletItem;
import dev.cinebloco.item.TapeItem;
import dev.cinebloco.net.S2CFeedback;
import dev.cinebloco.screen.MediaItem;
import dev.cinebloco.screen.ScreenType;
import dev.cinebloco.security.Permissions;
import dev.cinebloco.security.UrlPolicy;
import dev.cinebloco.server.MediaRules;
import java.util.List;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

public final class TapeActions {
    private TapeActions() {
    }

    public static void insert(ServerPlayer p, ScreenBlockEntity be, InteractionHand hand) {
        ItemStack held = p.m_21120_(hand);
        Item item = held.m_41720_();
        if (!(item instanceof TapeItem)) {
            return;
        }
        TapeItem tape = (TapeItem)item;
        if (!be.type().acceptsTape(tape.isVhs())) {
            S2CFeedback.send(p, false, tape.isVhs() ? "cinebloco.tape.needs_screen" : "cinebloco.tape.needs_audio");
            return;
        }
        if (!Permissions.can(p, be, Permissions.Need.EDIT)) {
            S2CFeedback.send(p, false, "cinebloco.msg.no_permission");
            return;
        }
        if (!TapeItem.isRecorded(held)) {
            S2CFeedback.send(p, false, "cinebloco.tape.blank_insert");
            return;
        }
        UrlPolicy.Check c = MediaRules.check(TapeItem.url(held), p);
        if (c.status() != UrlPolicy.Status.OK) {
            S2CFeedback.send(p, false, c.status().key);
            return;
        }
        ItemStack one = p.m_150110_().f_35937_ ? held.m_255036_(1) : held.m_41620_(1);
        ItemStack old = be.insertTape(one, p.m_146892_());
        TapeActions.give(p, old);
        String title = TapeItem.title(one);
        S2CFeedback.send(p, true, "cinebloco.tape.inserted", title.isBlank() ? "" : title);
    }

    public static void placeTablet(ServerPlayer p, ScreenBlockEntity be, InteractionHand hand) {
        ItemStack held = p.m_21120_(hand);
        if (!TabletItem.is(held) || be.type() != ScreenType.SUPORTE) {
            return;
        }
        if (!Permissions.can(p, be, Permissions.Need.EDIT)) {
            S2CFeedback.send(p, false, "cinebloco.msg.no_permission");
            return;
        }
        ItemStack one = p.m_150110_().f_35937_ ? held.m_255036_(1) : held.m_41620_(1);
        TapeActions.give(p, be.insertTablet(one));
        p.m_9236_().m_5594_(null, be.m_58899_(), SoundEvents.f_12013_, SoundSource.BLOCKS, 0.8f, 1.2f);
        S2CFeedback.send(p, true, "cinebloco.stand.placed");
    }

    public static void insertPendrive(ServerPlayer p, ScreenBlockEntity be, InteractionHand hand) {
        ItemStack held = p.m_21120_(hand);
        if (!PendriveItem.is(held)) {
            return;
        }
        if (!be.type().acceptsPendrive()) {
            S2CFeedback.send(p, false, "cinebloco.pendrive.needs_modern");
            return;
        }
        if (!Permissions.can(p, be, Permissions.Need.EDIT)) {
            S2CFeedback.send(p, false, "cinebloco.msg.no_permission");
            return;
        }
        List<MediaItem> items = PendriveItem.items(held);
        if (items.isEmpty()) {
            S2CFeedback.send(p, false, "cinebloco.pendrive.empty_insert");
            return;
        }
        List<MediaItem> ok = MediaRules.filter(items, p);
        if (ok.isEmpty()) {
            S2CFeedback.send(p, false, "cinebloco.pendrive.nothing_ok");
            return;
        }
        ItemStack one = p.m_150110_().f_35937_ ? held.m_255036_(1) : held.m_41620_(1);
        ItemStack old = be.insertPendrive(one, ok);
        TapeActions.give(p, old);
        p.m_9236_().m_5594_(null, be.m_58899_(), SoundEvents.f_12013_, SoundSource.BLOCKS, 0.7f, 1.6f);
        String name = PendriveItem.name(one);
        S2CFeedback.send(p, true, "cinebloco.pendrive.inserted", name.isBlank() ? "" : name);
    }

    public static void usb(ServerPlayer p, ScreenBlockEntity be, int op, int value) {
        if (!be.hasPendrive()) {
            return;
        }
        switch (op) {
            case 1: {
                be.usbPlay(value);
                break;
            }
            case 2: {
                be.usbResume();
                break;
            }
            case 3: {
                be.usbToMenu();
                break;
            }
            case 4: {
                be.usbPage(value);
                break;
            }
        }
    }

    public static void eject(ServerPlayer p, ScreenBlockEntity be) {
        if (be.tape().m_41619_()) {
            return;
        }
        if (!Permissions.can(p, be, Permissions.Need.EDIT)) {
            S2CFeedback.send(p, false, "cinebloco.msg.no_permission");
            return;
        }
        TapeActions.give(p, be.ejectTape(p.m_146892_()));
    }

    private static void give(ServerPlayer p, ItemStack s) {
        if (s.m_41619_()) {
            return;
        }
        if (!p.m_150109_().m_36054_(s)) {
            p.m_36176_(s, false);
        }
    }
}

