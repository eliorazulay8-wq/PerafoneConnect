/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  javax.annotation.Nullable
 *  net.minecraft.client.Minecraft
 *  net.minecraft.client.gui.Font
 *  net.minecraft.client.gui.GuiGraphics
 *  net.minecraft.core.GlobalPos
 *  net.minecraft.network.chat.Component
 *  net.minecraft.world.item.ItemStack
 *  net.minecraft.world.level.block.entity.BlockEntity
 */
package dev.cinebloco.client.gui;

import dev.cinebloco.block.Controles;
import dev.cinebloco.block.ScreenBlockEntity;
import dev.cinebloco.client.AimTarget;
import dev.cinebloco.client.BotoesDeGirar;
import dev.cinebloco.client.ScreenButtons;
import dev.cinebloco.client.UiHints;
import dev.cinebloco.client.gui.Draw;
import dev.cinebloco.client.gui.UiTheme;
import dev.cinebloco.client.gui.player.RadialScreen;
import dev.cinebloco.client.media.MediaManager;
import dev.cinebloco.client.media.ScreenRuntime;
import dev.cinebloco.client.render.UsbMenu;
import dev.cinebloco.config.CBConfig;
import dev.cinebloco.item.RemoteItem;
import dev.cinebloco.item.TapeItem;
import dev.cinebloco.screen.MediaItem;
import dev.cinebloco.screen.MediaProgram;
import dev.cinebloco.screen.ScreenType;
import java.util.ArrayList;
import java.util.Locale;
import java.util.Optional;
import javax.annotation.Nullable;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.core.GlobalPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;

public final class AimHud {
    private static final long SHOW_DELAY = 140L;
    private static final long FADE_IN = 180L;
    private static final long FADE_OUT = 220L;
    private static final long GHOST_MS = 140L;
    @Nullable
    private static ScreenBlockEntity aimed;
    @Nullable
    private static ScreenBlockEntity fading;
    @Nullable
    private static ScreenBlockEntity remote;
    private static long aimedAt;
    private static long lostAt;
    private static float lostAlpha;
    @Nullable
    private static RadialScreen ghost;
    private static long ghostAt;
    private static float ghostFrom;

    private AimHud() {
    }

    public static void wheelGhost(RadialScreen wheel, float alpha) {
        ghost = wheel;
        ghostAt = System.currentTimeMillis();
        ghostFrom = alpha;
    }

    public static void tick() {
        Minecraft mc = Minecraft.m_91087_();
        ScreenBlockEntity now = null;
        remote = null;
        if (mc.f_91074_ != null && mc.f_91073_ != null && CBConfig.safe(CBConfig.AIM_HUD, true).booleanValue()) {
            BlockEntity blockEntity;
            Optional<GlobalPos> t;
            if (mc.f_91080_ == null) {
                hit = AimTarget.find(mc);
                now = hit == null ? null : hit.device();
            } else {
                hit = mc.f_91080_;
                if (hit instanceof RadialScreen) {
                    RadialScreen wheel = (RadialScreen)((Object)hit);
                    now = wheel.device();
                }
            }
            ItemStack held = mc.f_91074_.m_21205_();
            if (!(held.m_41720_() instanceof RemoteItem)) {
                held = mc.f_91074_.m_21206_();
            }
            if (held.m_41720_() instanceof RemoteItem && (t = RemoteItem.boundTarget(held)).isPresent() && t.get().m_122640_().equals((Object)mc.f_91073_.m_46472_()) && mc.f_91073_.m_46749_(t.get().m_122646_()) && (blockEntity = mc.f_91073_.m_7702_(t.get().m_122646_())) instanceof ScreenBlockEntity) {
                ScreenBlockEntity be = (ScreenBlockEntity)blockEntity;
                ScreenBlockEntity screenBlockEntity = remote = be.controller() != null ? be.controller() : be;
            }
        }
        if (now != aimed) {
            long t = System.currentTimeMillis();
            if (aimed != null) {
                lostAlpha = AimHud.fadeIn(t);
                fading = aimed;
                lostAt = t;
            }
            aimed = now;
            aimedAt = t;
        }
    }

    private static float fadeIn(long t) {
        return Draw.ease(Math.max(0.0f, Math.min(1.0f, (float)(t - aimedAt - 140L) / 180.0f)));
    }

    private static float fadeOut(long t) {
        return lostAlpha * (1.0f - Math.max(0.0f, Math.min(1.0f, (float)(t - lostAt) / 220.0f)));
    }

    public static void render(GuiGraphics g, float pt, int w, int h) {
        Minecraft mc = Minecraft.m_91087_();
        if (mc.f_91066_.f_92062_ || mc.f_91080_ != null || mc.f_91074_ == null) {
            return;
        }
        long t = System.currentTimeMillis();
        if (ghost != null) {
            long since = t - ghostAt;
            if (since >= 140L) {
                ghost = null;
            } else {
                ghost.renderGhost(g, ghostFrom * (1.0f - Draw.ease((float)since / 140.0f)));
            }
        }
        if (ScreenButtons.visible()) {
            return;
        }
        ScreenBlockEntity show = null;
        float a = 0.0f;
        boolean viaRemote = false;
        if (aimed != null && !aimed.m_58901_()) {
            show = aimed;
            a = AimHud.fadeIn(t);
        } else if (fading != null && !fading.m_58901_() && AimHud.fadeOut(t) > 0.01f) {
            show = fading;
            a = AimHud.fadeOut(t);
        } else if (remote != null && !remote.m_58901_()) {
            show = remote;
            a = 1.0f;
            viaRemote = true;
        }
        if (show != null && a > 0.01f) {
            AimHud.caption(g, mc.f_91062_, show, w, h, a, viaRemote);
        }
    }

    private static void caption(GuiGraphics g, Font font, ScreenBlockEntity be, int w, int h, float a, boolean viaRemote) {
        boolean naPeca;
        Object title;
        ScreenRuntime rt = MediaManager.runtime(be);
        MediaProgram p = rt.program();
        if (!be.isOn()) {
            title = Component.m_237115_((String)"cinebloco.status.off").getString();
        } else if (be.source() == ScreenBlockEntity.Source.TAPE && !be.hasPendrive()) {
            String tt = TapeItem.title(be.tape());
            title = tt.isBlank() ? Component.m_237115_((String)"cinebloco.gui.source.tape_untitled").getString() : tt;
        } else if (be.usbMenu()) {
            title = Component.m_237115_((String)"cinebloco.usb.title").getString() + " \u00b7 " + UsbMenu.nameOf(be);
        } else if (p == null || !p.hasMedia()) {
            title = Component.m_237115_((String)"cinebloco.player.nothing").getString();
        } else {
            MediaItem it = p.index() >= 0 && p.index() < p.items().size() ? p.items().get(p.index()) : null;
            Object object = title = it != null && !it.title().isEmpty() ? it.title() : rt.title();
            if (((String)title).isEmpty()) {
                title = Component.m_237115_((String)("cinebloco.status." + rt.status().name().toLowerCase(Locale.ROOT))).getString();
            }
        }
        if (viaRemote) {
            title = be.displayName().getString() + "  \u00b7  " + (String)title;
        }
        title = Draw.ellipsize(font, (String)title, Math.min(260, w - 60));
        boolean playing = be.isOn() && p != null && p.hasMedia() && p.clock().playing();
        int accent = be.type().line == ScreenType.Line.RETRO ? -19129 : -10777345;
        int tw = font.m_92895_((String)title) + 13;
        float x = (float)w / 2.0f - (float)tw / 2.0f;
        float y = h - 86;
        if (playing) {
            Draw.bars(g, x, y + 8.0f, 9.0f, 8.0f, 3, 1.5f, Draw.alpha(accent, a), null, true);
        } else {
            UiTheme.icon(g, be.isOn() ? UiTheme.Icon.PAUSE : UiTheme.Icon.POWER, x, y - 0.5f, 9.0f, Draw.alpha(-637534209, a));
        }
        g.m_280056_(font, (String)title, (int)x + 13, (int)y, Draw.alpha(-335544321, a), true);
        ArrayList<String> hints = new ArrayList<String>();
        if (UiHints.showWheelHint()) {
            hints.add(Component.m_237115_((String)"cinebloco.hud.hint").getString());
        }
        if (be.type().hasScreen() && !viaRemote && !ScreenButtons.KEY.m_90862_() && UiHints.showScreenButtonsHint()) {
            hints.add(Component.m_237110_((String)"cinebloco.hud.hint_buttons", (Object[])new Object[]{ScreenButtons.KEY.m_90863_()}).getString());
        }
        BotoesDeGirar.Mira peca = viaRemote ? null : BotoesDeGirar.mira(Minecraft.m_91087_());
        boolean bl = naPeca = peca != null && peca.aparelho() == be;
        if (naPeca) {
            hints.clear();
            hints.add(AimHud.dicaDaPeca(be, peca.peca()));
        }
        if (!hints.isEmpty()) {
            String hint = String.join((CharSequence)"  \u00b7  ", hints);
            float hs = 0.75f;
            Draw.text(g, font, hint, (float)w / 2.0f - (float)font.m_92895_(hint) * hs / 2.0f, y + 11.0f, Draw.alpha(naPeca ? -419430401 : -1275068417, a), hs, true);
        }
    }

    private static String dicaDaPeca(ScreenBlockEntity be, Controles.Part peca) {
        return switch (peca) {
            case Controles.Part.VOLUME -> Component.m_237110_((String)"cinebloco.hud.peca.volume", (Object[])new Object[]{Math.round((MediaManager.runtime((ScreenBlockEntity)be).lookSettings().muted ? 0.0f : MediaManager.runtime((ScreenBlockEntity)be).lookSettings().volume) * 100.0f)}).getString();
            case Controles.Part.SINTONIA -> Component.m_237115_((String)(be.type() == ScreenType.TV_CRT ? "cinebloco.hud.peca.canal" : "cinebloco.hud.peca.sintonia")).getString();
            default -> Component.m_237115_((String)("cinebloco.hud.peca." + peca.name().toLowerCase(Locale.ROOT))).getString();
        };
    }
}

