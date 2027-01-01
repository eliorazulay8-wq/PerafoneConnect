/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  javax.annotation.Nullable
 *  net.minecraft.client.Minecraft
 *  net.minecraft.client.gui.GuiGraphics
 *  net.minecraft.client.gui.screens.Screen
 *  net.minecraft.client.resources.sounds.SimpleSoundInstance
 *  net.minecraft.client.resources.sounds.SoundInstance
 *  net.minecraft.network.chat.Component
 *  net.minecraft.sounds.SoundEvent
 *  net.minecraft.sounds.SoundEvents
 */
package dev.cinebloco.client.gui.player;

import dev.cinebloco.client.gui.Anim;
import dev.cinebloco.client.gui.Draw;
import dev.cinebloco.client.gui.UiTheme;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import javax.annotation.Nullable;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;

public abstract class CbScreen
extends Screen {
    static final int BG = -267579630;
    static final int CARD = -15394787;
    static final int CARD_HI = -14933978;
    static final int LINE = 0x22FFFFFF;
    static final int TXT = -920587;
    static final int DIM = -6051406;
    static final int OFF = -10196107;
    static final int LIVE = -50340;
    final List<Zone> zones = new ArrayList<Zone>();
    private final List<Zone> lastZones = new ArrayList<Zone>();
    final Map<String, Anim> hovers = new HashMap<String, Anim>();
    @Nullable
    private String hoverId;
    private long hoverSince;
    int mouseX;
    int mouseY;
    float ui = 1.0f;

    protected CbScreen(Component title) {
        super(title);
    }

    protected void beginFrame(int mx, int my) {
        this.mouseX = mx;
        this.mouseY = my;
        this.lastZones.clear();
        this.lastZones.addAll(this.zones);
        this.zones.clear();
    }

    int col(int argb) {
        return this.ui >= 0.999f ? argb : Draw.alpha(argb, this.ui);
    }

    void text(GuiGraphics g, String s, float x, float y, int color) {
        int c = this.col(color);
        if (c >>> 24 < 6) {
            return;
        }
        g.m_280056_(this.f_96547_, s, (int)x, (int)y, c, false);
    }

    void click() {
        Minecraft.m_91087_().m_91106_().m_120367_((SoundInstance)SimpleSoundInstance.m_119755_((SoundEvent)((SoundEvent)SoundEvents.f_12490_.m_203334_()), (float)1.25f, (float)0.3f));
    }

    Anim hover(String id) {
        return this.hovers.computeIfAbsent(id, k -> new Anim(12.0f));
    }

    void zone(String id, float x, float y, float w, float h, Runnable action, @Nullable Component tip, boolean enabled) {
        this.zones.add(new Zone(id, x, y, w, h, action, tip, enabled));
    }

    @Nullable
    Zone zoneAt(double mx, double my) {
        for (int i = this.lastZones.size() - 1; i >= 0; --i) {
            Zone z = this.lastZones.get(i);
            if (!z.in(mx, my)) continue;
            return z;
        }
        return null;
    }

    void iconButton(GuiGraphics g, String id, float x, float y, float w, float h, UiTheme.Icon icon, float size, Runnable action, @Nullable Component tip, boolean enabled, boolean on) {
        boolean hv = enabled && (float)this.mouseX >= x && (float)this.mouseX < x + w && (float)this.mouseY >= y && (float)this.mouseY < y + h;
        float a = this.hover(id).to(hv ? 1.0f : 0.0f);
        if (a > 0.01f) {
            Draw.round(g, x, y, w, h, Math.min(w, h) / 2.0f, this.col(Draw.alpha(0x26FFFFFF, a)));
        }
        int color = !enabled ? 0x55FFFFFF : (on ? UiTheme.accent : Draw.mix(-6051406, -920587, a));
        UiTheme.icon(g, icon, x + (w - size) / 2.0f, y + (h - size) / 2.0f, size, this.col(color));
        if (on && enabled) {
            Draw.disc(g, x + w / 2.0f, y + h + 0.5f, 1.2f, this.col(UiTheme.accent));
        }
        this.zone(id, x, y, w, h, action, tip, enabled);
    }

    void pillButton(GuiGraphics g, String id, float x, float y, float w, float h, UiTheme.Icon icon, Component label, boolean primary, Runnable action, boolean enabled) {
        boolean hv = enabled && (float)this.mouseX >= x && (float)this.mouseX < x + w && (float)this.mouseY >= y && (float)this.mouseY < y + h;
        float a = this.hover(id).to(hv ? 1.0f : 0.0f);
        int bg = !enabled ? -15000029 : (primary ? Draw.mix(UiTheme.accent, -1, 0.12f * a) : Draw.mix(-14473426, -13815238, a));
        Draw.round(g, x, y, w, h, h / 2.0f, this.col(bg));
        int fg = !enabled ? -10196107 : (primary ? -1 : -920587);
        String s = label.getString();
        float tw = (icon != null ? 15 : 0) + this.f_96547_.m_92895_(s);
        float sx = x + (w - tw) / 2.0f;
        if (icon != null) {
            UiTheme.icon(g, icon, sx, y + (h - 12.0f) / 2.0f, 12.0f, this.col(fg));
        }
        this.text(g, s, sx + (float)(icon != null ? 15 : 0), y + (h - 8.0f) / 2.0f, fg);
        this.zone(id, x, y, w, h, action, null, enabled);
    }

    protected void drawTooltip(GuiGraphics g) {
        String id;
        Zone z = this.zoneAt(this.mouseX, this.mouseY);
        String string = id = z == null ? null : z.id();
        if (id == null || !id.equals(this.hoverId)) {
            this.hoverId = id;
            this.hoverSince = System.currentTimeMillis();
        }
        if (z == null || z.tip() == null || System.currentTimeMillis() - this.hoverSince < 450L || this.ui < 0.5f) {
            return;
        }
        Component tip = z.enabled() ? z.tip() : Component.m_237115_((String)this.denyKey(z.id()));
        String s = tip.getString();
        int tw = this.f_96547_.m_92895_(s) + 12;
        int tx = Math.min(this.f_96543_ - tw - 4, Math.max(4, this.mouseX - tw / 2));
        int ty = this.mouseY + 14 > this.f_96544_ - 20 ? this.mouseY - 20 : this.mouseY + 14;
        g.m_280168_().m_85836_();
        g.m_280168_().m_252880_(0.0f, 0.0f, 400.0f);
        Draw.round(g, tx, ty, tw, 14.0f, 7.0f, -232774871);
        g.m_280056_(this.f_96547_, s, tx + 6, ty + 3, -920587, false);
        g.m_280168_().m_85849_();
    }

    protected String denyKey(String id) {
        return "cinebloco.gui.no_control";
    }

    record Zone(String id, float x, float y, float w, float h, Runnable action, @Nullable Component tip, boolean enabled) {
        boolean in(double mx, double my) {
            return mx >= (double)this.x && mx < (double)(this.x + this.w) && my >= (double)this.y && my < (double)(this.y + this.h);
        }
    }
}

