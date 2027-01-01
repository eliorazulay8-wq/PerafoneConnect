/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.world.item.Item
 *  net.minecraft.world.item.ItemStack
 */
package dev.cinebloco.item;

import dev.cinebloco.CBRegistry;
import dev.cinebloco.item.AparelhoItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

public final class Inspecionavel {
    private Inspecionavel() {
    }

    public static boolean pode(ItemStack s) {
        if (s.m_41619_()) {
            return false;
        }
        Item i = s.m_41720_();
        return i == CBRegistry.PERAFONE.get() || i == CBRegistry.TABLET.get() || i == CBRegistry.MP3.get() || i == CBRegistry.REMOTE.get() || i == CBRegistry.TAPE_VHS.get() || i == CBRegistry.TAPE_CASSETTE.get() || i == CBRegistry.PENDRIVE.get() || i instanceof AparelhoItem;
    }
}

