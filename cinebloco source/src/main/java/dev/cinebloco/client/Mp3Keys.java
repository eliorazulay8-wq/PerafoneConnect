/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.mojang.blaze3d.platform.InputConstants
 *  com.mojang.blaze3d.platform.InputConstants$Key
 *  com.mojang.blaze3d.platform.InputConstants$Type
 *  javax.annotation.Nullable
 *  net.minecraft.ChatFormatting
 *  net.minecraft.client.KeyMapping
 *  net.minecraft.client.Minecraft
 *  net.minecraft.client.gui.screens.Screen
 *  net.minecraft.client.resources.language.I18n
 *  net.minecraft.network.chat.Component
 *  net.minecraftforge.api.distmarker.Dist
 *  net.minecraftforge.client.event.RegisterKeyMappingsEvent
 *  net.minecraftforge.client.settings.IKeyConflictContext
 *  net.minecraftforge.client.settings.KeyConflictContext
 *  net.minecraftforge.eventbus.api.SubscribeEvent
 *  net.minecraftforge.fml.common.Mod$EventBusSubscriber
 *  net.minecraftforge.fml.common.Mod$EventBusSubscriber$Bus
 */
package dev.cinebloco.client;

import com.mojang.blaze3d.platform.InputConstants;
import dev.cinebloco.CineBloco;
import dev.cinebloco.client.ClientMp3s;
import dev.cinebloco.client.ClientPackets;
import dev.cinebloco.client.UiHints;
import dev.cinebloco.client.gui.player.Mp3Hud;
import dev.cinebloco.client.gui.player.RadialScreen;
import dev.cinebloco.client.perapod.PodRoda;
import dev.cinebloco.config.CBConfig;
import dev.cinebloco.net.C2SMp3Control;
import dev.cinebloco.net.C2SMp3Mode;
import dev.cinebloco.net.CBNetwork;
import dev.cinebloco.portable.Mp3State;
import dev.cinebloco.screen.ControlAction;
import java.util.ArrayList;
import java.util.List;
import javax.annotation.Nullable;
import net.minecraft.ChatFormatting;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.resources.language.I18n;
import net.minecraft.network.chat.Component;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RegisterKeyMappingsEvent;
import net.minecraftforge.client.settings.IKeyConflictContext;
import net.minecraftforge.client.settings.KeyConflictContext;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid="cinebloco", value={Dist.CLIENT}, bus=Mod.EventBusSubscriber.Bus.MOD)
public final class Mp3Keys {
    private static final String CATEGORY = "key.categories.cinebloco";
    public static final long TAP_MS = 250L;
    public static final KeyMapping WHEEL = Mp3Keys.key("key.cinebloco.mp3_wheel", 78);
    public static final KeyMapping TOGGLE = Mp3Keys.unbound("key.cinebloco.mp3_toggle");
    public static final KeyMapping NEXT = Mp3Keys.unbound("key.cinebloco.mp3_next");
    public static final KeyMapping PREV = Mp3Keys.unbound("key.cinebloco.mp3_prev");
    public static final KeyMapping VOL_UP = Mp3Keys.key("key.cinebloco.mp3_volume_up", 61);
    public static final KeyMapping VOL_DOWN = Mp3Keys.key("key.cinebloco.mp3_volume_down", 45);
    public static final KeyMapping VOL_UP_NUM = Mp3Keys.key("key.cinebloco.mp3_volume_up_num", 334);
    public static final KeyMapping VOL_DOWN_NUM = Mp3Keys.key("key.cinebloco.mp3_volume_down_num", 333);
    public static final KeyMapping PLAYER = Mp3Keys.unbound("key.cinebloco.mp3_player");
    public static final KeyMapping MODE = Mp3Keys.unbound("key.cinebloco.mp3_mode");
    private static final KeyMapping[] ALL = new KeyMapping[]{WHEEL, TOGGLE, NEXT, PREV, VOL_UP, VOL_DOWN, VOL_UP_NUM, VOL_DOWN_NUM, PLAYER, MODE};
    private static final KeyMapping[] VOLUME = new KeyMapping[]{VOL_DOWN, VOL_UP, VOL_DOWN_NUM, VOL_UP_NUM};
    private static final int STEP = 5;
    private static final int HOLD_DELAY_TICKS = 8;
    private static final int HOLD_EVERY_TICKS = 2;
    private static final long SEND_EVERY_MS = 150L;
    private static final long LOCAL_MS = 1500L;
    private static int heldDir;
    private static int heldTicks;
    private static int volLocal;
    private static int volPending;
    private static long volTouchedAt;
    private static long volSentAt;
    private static boolean conflictsChecked;

    private Mp3Keys() {
    }

    private static KeyMapping key(String name, int glfwKey) {
        return new KeyMapping(name, (IKeyConflictContext)KeyConflictContext.IN_GAME, InputConstants.Type.KEYSYM, glfwKey, CATEGORY);
    }

    private static KeyMapping unbound(String name) {
        return new KeyMapping(name, (IKeyConflictContext)KeyConflictContext.IN_GAME, InputConstants.f_84822_, CATEGORY);
    }

    @SubscribeEvent
    public static void register(RegisterKeyMappingsEvent e) {
        for (KeyMapping k : ALL) {
            e.register(k);
        }
    }

    public static void tick(Minecraft mc) {
        Mp3Keys.flushVolume();
        if (mc.f_91074_ == null || mc.f_91080_ != null) {
            for (KeyMapping k : ALL) {
                while (k.m_90859_()) {
                }
            }
            heldDir = 0;
            return;
        }
        if (!conflictsChecked && ClientMp3s.mine() != null) {
            conflictsChecked = true;
            Mp3Keys.warnConflicts(mc);
        }
        if (WHEEL.m_90859_()) {
            if (ClientMp3s.mine() == null) {
                Mp3Keys.notify(mc, (Component)Component.m_237115_((String)"cinebloco.mp3.none"));
            } else if (RadialScreen.physicallyDown(WHEEL.getKey())) {
                mc.m_91152_((Screen)new PodRoda(WHEEL.getKey()));
            } else {
                Mp3Keys.control(mc, ControlAction.TOGGLE, 0L);
            }
        }
        while (TOGGLE.m_90859_()) {
            Mp3Keys.control(mc, ControlAction.TOGGLE, 0L);
        }
        while (NEXT.m_90859_()) {
            Mp3Keys.control(mc, ControlAction.NEXT, 0L);
        }
        while (PREV.m_90859_()) {
            Mp3Keys.control(mc, ControlAction.PREV, 0L);
        }
        Mp3Keys.volumeKeys(mc);
        while (PLAYER.m_90859_()) {
            ClientPackets.openMp3Player();
        }
        while (MODE.m_90859_()) {
            ClientMp3s.View v = ClientMp3s.mine();
            if (v == null) {
                Mp3Keys.notify(mc, (Component)Component.m_237115_((String)"cinebloco.mp3.none"));
                continue;
            }
            boolean speaker = !v.state().speaker;
            CBNetwork.sendToServer(new C2SMp3Mode(speaker, v.state().range));
            Mp3Keys.notify(mc, (Component)Component.m_237115_((String)(speaker ? "cinebloco.mp3.mode_speaker" : "cinebloco.mp3.mode_phones")));
        }
    }

    private static void control(Minecraft mc, ControlAction a, long value) {
        if (ClientMp3s.mine() == null) {
            Mp3Keys.notify(mc, (Component)Component.m_237115_((String)"cinebloco.mp3.none"));
            return;
        }
        CBNetwork.sendToServer(new C2SMp3Control(a, value));
    }

    private static void volumeKeys(Minecraft mc) {
        boolean tapUp = Mp3Keys.drained(VOL_UP) | Mp3Keys.drained(VOL_UP_NUM);
        boolean tapDown = Mp3Keys.drained(VOL_DOWN) | Mp3Keys.drained(VOL_DOWN_NUM);
        int dir = (VOL_UP.m_90857_() || VOL_UP_NUM.m_90857_() ? 1 : 0) - (VOL_DOWN.m_90857_() || VOL_DOWN_NUM.m_90857_() ? 1 : 0);
        if (dir == 0) {
            if (heldDir == 0 && tapUp != tapDown) {
                Mp3Keys.volumeStep(mc, tapUp ? 1 : -1);
            }
            heldDir = 0;
            return;
        }
        if (dir != heldDir) {
            heldDir = dir;
            heldTicks = 0;
            Mp3Keys.volumeStep(mc, dir);
        } else if (++heldTicks >= 8 && (heldTicks - 8) % 2 == 0) {
            Mp3Keys.volumeStep(mc, dir);
        }
    }

    private static boolean drained(KeyMapping k) {
        boolean any = false;
        while (k.m_90859_()) {
            any = true;
        }
        return any;
    }

    private static void volumeStep(Minecraft mc, int dir) {
        if (!Mp3Keys.mudarVolume(dir * 5)) {
            return;
        }
        if (CBConfig.safe(CBConfig.MP3_HUD, CBConfig.Mp3HudMode.AUTO) == CBConfig.Mp3HudMode.NUNCA) {
            Mp3Keys.notify(mc, (Component)Component.m_237110_((String)"cinebloco.wheel.volume", (Object[])new Object[]{volLocal}));
        }
    }

    public static boolean mudarVolume(int delta) {
        ClientMp3s.View v = ClientMp3s.mine();
        if (v == null) {
            return false;
        }
        Mp3State st = v.state();
        long now = System.currentTimeMillis();
        int base = volLocal >= 0 && now - volTouchedAt < 1500L ? volLocal : Math.round(st.volume * 100.0f);
        volLocal = Math.max(0, Math.min(100, base + delta));
        volTouchedAt = now;
        st.volume = (float)volLocal / 100.0f;
        st.muted = false;
        volPending = volLocal;
        Mp3Keys.flushVolume();
        Mp3Hud.volumeTouched();
        return true;
    }

    public static int volumeAgora() {
        ClientMp3s.View v = ClientMp3s.mine();
        if (v == null) {
            return 0;
        }
        if (volLocal >= 0 && System.currentTimeMillis() - volTouchedAt < 1500L) {
            return volLocal;
        }
        return Math.round(v.state().volume * 100.0f);
    }

    private static void flushVolume() {
        if (volPending < 0) {
            return;
        }
        long now = System.currentTimeMillis();
        if (now - volSentAt < 150L) {
            return;
        }
        if (ClientMp3s.mine() != null) {
            CBNetwork.sendToServer(new C2SMp3Control(ControlAction.VOLUME, volPending));
        }
        volSentAt = now;
        volPending = -1;
    }

    static void keepLocalVolume(Mp3State st) {
        if (volLocal < 0 || System.currentTimeMillis() - volTouchedAt > 1500L) {
            return;
        }
        st.volume = (float)volLocal / 100.0f;
        st.muted = false;
    }

    @Nullable
    public static Component[] volumeKeyNames() {
        KeyMapping up;
        KeyMapping down = VOL_DOWN.m_90862_() ? VOL_DOWN_NUM : VOL_DOWN;
        KeyMapping keyMapping = up = VOL_UP.m_90862_() ? VOL_UP_NUM : VOL_UP;
        if (down.m_90862_() || up.m_90862_()) {
            return null;
        }
        return new Component[]{down.m_90863_(), up.m_90863_()};
    }

    private static void warnConflicts(Minecraft mc) {
        List<String> found = Mp3Keys.conflicts(mc);
        if (found.isEmpty() || !UiHints.volumeConflictHint()) {
            return;
        }
        String menu = Mp3Keys.strip(I18n.m_118938_((String)"options.title", (Object[])new Object[0])) + " \u2192 " + Mp3Keys.strip(I18n.m_118938_((String)"options.controls", (Object[])new Object[0])) + " \u2192 " + Mp3Keys.strip(I18n.m_118938_((String)"controls.keybinds.title", (Object[])new Object[0])) + " \u2192 " + I18n.m_118938_((String)CATEGORY, (Object[])new Object[0]);
        mc.f_91074_.m_5661_((Component)Component.m_237110_((String)"cinebloco.mp3.keys_conflict", (Object[])new Object[]{String.join((CharSequence)"; ", found), menu}).m_130940_(ChatFormatting.GRAY), false);
        CineBloco.LOG.info("[CineBloco] Teclas de volume do MP3 divididas com: {}", (Object)String.join((CharSequence)"; ", found));
    }

    public static List<String> conflicts(Minecraft mc) {
        ArrayList<String> out = new ArrayList<String>();
        for (KeyMapping ours : VOLUME) {
            if (ours.m_90862_()) continue;
            for (KeyMapping other : mc.f_91066_.f_92059_) {
                boolean bothInGame;
                boolean bl = bothInGame = ours.getKeyConflictContext().conflicts(other.getKeyConflictContext()) || other.getKeyConflictContext().conflicts(ours.getKeyConflictContext());
                if (Mp3Keys.isOurs(other) || other.m_90862_() || !bothInGame || !ours.m_90850_(other)) continue;
                out.add("[" + ours.m_90863_().getString() + "] " + I18n.m_118938_((String)other.m_90860_(), (Object[])new Object[0]) + " (" + I18n.m_118938_((String)other.m_90858_(), (Object[])new Object[0]) + ")");
            }
        }
        return out;
    }

    private static boolean isOurs(KeyMapping k) {
        for (KeyMapping o : ALL) {
            if (o != k) continue;
            return true;
        }
        return false;
    }

    private static String strip(String s) {
        return s.replace("...", "").replace("\u2026", "").strip();
    }

    private static void notify(Minecraft mc, Component msg) {
        if (mc.f_91074_ != null) {
            mc.f_91074_.m_5661_(msg, true);
        }
    }

    public static void autotestKey(KeyMapping k, boolean down) {
        KeyMapping.m_90837_((InputConstants.Key)k.getKey(), (boolean)down);
        if (down) {
            KeyMapping.m_90835_((InputConstants.Key)k.getKey());
        }
    }

    static {
        volLocal = -1;
        volPending = -1;
    }
}

