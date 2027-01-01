/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  javax.annotation.Nullable
 *  net.minecraft.client.gui.GuiGraphics
 *  net.minecraft.resources.ResourceLocation
 */
package dev.cinebloco.client.gui.player;

import dev.cinebloco.client.ClientPolicy;
import dev.cinebloco.client.gui.Draw;
import dev.cinebloco.client.gui.UiTheme;
import dev.cinebloco.client.media.ImageCache;
import dev.cinebloco.client.media.YtDlp;
import dev.cinebloco.screen.MediaItem;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;
import javax.annotation.Nullable;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.resources.ResourceLocation;

final class Covers {
    private final Map<String, Held> held = new HashMap<String, Held>();
    private final Map<String, Boolean> allowed = new HashMap<String, Boolean>();

    Covers() {
    }

    static String thumbOf(MediaItem it) {
        if (it == null) {
            return "";
        }
        if (!it.thumb().isEmpty()) {
            return it.thumb();
        }
        return YtDlp.knownThumb(it.url());
    }

    @Nullable
    ImageCache.Entry get(String url, int side) {
        if (url == null || url.isEmpty()) {
            return null;
        }
        if (this.allowed.size() > 2048) {
            this.allowed.clear();
        }
        if (!this.allowed.computeIfAbsent(url, ClientPolicy::artAllowed).booleanValue()) {
            return null;
        }
        String key = side + "|" + url;
        Held h = this.held.get(key);
        if (h == null) {
            h = new Held(ImageCache.acquire(url, side), new long[1]);
            this.held.put(key, h);
        }
        h.lastUse[0] = System.currentTimeMillis();
        return h.entry;
    }

    @Nullable
    ImageCache.Entry draw(GuiGraphics g, String url, float x, float y, float w, float h, float r, int side, int alpha, UiTheme.Icon fallback, int fallbackBg) {
        ResourceLocation tex;
        ImageCache.Entry e = this.get(url, side);
        ResourceLocation resourceLocation = tex = e != null && e.status() == ImageCache.Status.READY ? e.texture() : null;
        if (tex != null) {
            float[] uv = Draw.coverUv(e.width(), e.height(), w, h);
            Draw.texRound(g, tex, x, y, w, h, r, uv[0], uv[1], uv[2], uv[3], alpha << 24 | 0xFFFFFF);
        } else {
            Draw.round(g, x, y, w, h, r, Draw.alpha(fallbackBg, (float)alpha / 255.0f));
            float s = Math.min(w, h) * 0.55f;
            if (e != null && e.status() == ImageCache.Status.LOADING) {
                float p = (float)(System.currentTimeMillis() % 1200L) / 1200.0f;
                float sx = x + (w + 12.0f) * p - 12.0f;
                g.m_280588_((int)x, (int)y, (int)Math.ceil(x + w), (int)Math.ceil(y + h));
                Draw.hGradient(g, sx, y, sx + 6.0f, y + h, 0xFFFFFF, Draw.alpha(0x18FFFFFF, (float)alpha / 255.0f));
                Draw.hGradient(g, sx + 6.0f, y, sx + 12.0f, y + h, Draw.alpha(0x18FFFFFF, (float)alpha / 255.0f), 0xFFFFFF);
                g.m_280618_();
            }
            UiTheme.icon(g, fallback, x + (w - s) / 2.0f, y + (h - s) / 2.0f, s, Draw.alpha(0x66FFFFFF, (float)alpha / 255.0f));
        }
        return e;
    }

    void tick() {
        long now = System.currentTimeMillis();
        Iterator<Held> it = this.held.values().iterator();
        while (it.hasNext()) {
            Held h = it.next();
            if (now - h.lastUse[0] <= 4000L) continue;
            ImageCache.release(h.entry);
            it.remove();
        }
    }

    void releaseAll() {
        for (Held h : this.held.values()) {
            ImageCache.release(h.entry);
        }
        this.held.clear();
    }

    private record Held(ImageCache.Entry entry, long[] lastUse) {
    }
}

