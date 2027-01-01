/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  javax.annotation.Nullable
 *  net.minecraft.ChatFormatting
 *  net.minecraft.client.Minecraft
 *  net.minecraft.nbt.CompoundTag
 *  net.minecraft.network.chat.Component
 *  net.minecraft.world.item.ItemStack
 */
package dev.cinebloco.client;

import dev.cinebloco.client.Mp3Keys;
import dev.cinebloco.item.Mp3Item;
import dev.cinebloco.portable.Mp3State;
import dev.cinebloco.screen.MediaProgram;
import java.net.URI;
import java.util.Collection;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import javax.annotation.Nullable;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;

public final class ClientMp3s {
    private static final Map<Integer, View> VIEWS = new HashMap<Integer, View>();
    private static int version;

    private ClientMp3s() {
    }

    public static void put(int entityId, CompoundTag tag) {
        Mp3State st = Mp3State.load(tag);
        if (st == null) {
            return;
        }
        Minecraft mc = Minecraft.m_91087_();
        if (mc.f_91074_ != null && mc.f_91074_.m_19879_() == entityId) {
            Mp3Keys.keepLocalVolume(st);
        }
        VIEWS.put(entityId, new View(entityId, st, System.currentTimeMillis()));
        ++version;
    }

    public static void remove(int entityId) {
        if (VIEWS.remove(entityId) != null) {
            ++version;
        }
    }

    @Nullable
    public static View get(int entityId) {
        return VIEWS.get(entityId);
    }

    public static Collection<View> all() {
        return Collections.unmodifiableCollection(VIEWS.values());
    }

    @Nullable
    public static View mine() {
        Minecraft mc = Minecraft.m_91087_();
        return mc.f_91074_ == null ? null : VIEWS.get(mc.f_91074_.m_19879_());
    }

    public static int version() {
        return version;
    }

    public static void reset() {
        VIEWS.clear();
        ++version;
    }

    public static boolean playing(ItemStack stack) {
        View v = ClientMp3s.mine();
        UUID id = Mp3Item.id(stack);
        if (v == null || id == null || !id.equals(v.state().id)) {
            return false;
        }
        MediaProgram p = v.state().program;
        return p.hasMedia() && p.clock().playing();
    }

    public static void tooltip(ItemStack stack, List<Component> tooltip) {
        View v = ClientMp3s.mine();
        UUID id = Mp3Item.id(stack);
        if (v != null && id != null && id.equals(v.state().id)) {
            MediaProgram p = v.state().program;
            if (p.hasMedia()) {
                String t = p.currentTitle();
                tooltip.add((Component)Component.m_237110_((String)(p.clock().playing() ? "cinebloco.mp3.playing" : "cinebloco.mp3.paused"), (Object[])new Object[]{t.isBlank() ? ClientMp3s.host(p.currentUrl()) : t}).m_130940_(ChatFormatting.GRAY));
                tooltip.add((Component)Component.m_237110_((String)"cinebloco.mp3.queue", (Object[])new Object[]{p.index() + 1, p.size()}).m_130940_(ChatFormatting.DARK_GRAY));
            } else {
                tooltip.add((Component)Component.m_237115_((String)"cinebloco.mp3.empty").m_130940_(ChatFormatting.GRAY));
            }
            tooltip.add((Component)Component.m_237115_((String)(v.state().speaker ? "cinebloco.mp3.mode_speaker" : "cinebloco.mp3.mode_phones")).m_130940_(ChatFormatting.DARK_GRAY));
        } else {
            tooltip.add((Component)Component.m_237115_((String)(id == null ? "cinebloco.mp3.new" : "cinebloco.mp3.idle")).m_130940_(ChatFormatting.GRAY));
        }
        tooltip.add((Component)Component.m_237110_((String)"cinebloco.mp3.hint", (Object[])new Object[]{Mp3Keys.WHEEL.m_90863_()}).m_130940_(ChatFormatting.DARK_GRAY));
        Component[] vol = Mp3Keys.volumeKeyNames();
        if (vol != null) {
            tooltip.add((Component)Component.m_237110_((String)"cinebloco.mp3.hint_volume", (Object[])new Object[]{vol[0], vol[1]}).m_130940_(ChatFormatting.DARK_GRAY));
        }
    }

    private static String host(String url) {
        try {
            String h = URI.create(url).getHost();
            return h == null ? url : h;
        }
        catch (Exception e) {
            return url;
        }
    }

    public record View(int entityId, Mp3State state, long receivedAt) {
    }
}

