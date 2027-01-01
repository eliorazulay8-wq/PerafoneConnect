/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.mojang.blaze3d.vertex.PoseStack
 *  com.mojang.blaze3d.vertex.VertexConsumer
 *  javax.annotation.Nullable
 *  net.minecraft.client.Minecraft
 *  net.minecraft.client.gui.Font
 *  net.minecraft.client.gui.Font$DisplayMode
 *  net.minecraft.client.renderer.MultiBufferSource
 *  net.minecraft.client.renderer.texture.OverlayTexture
 *  net.minecraft.network.chat.Component
 *  net.minecraft.resources.ResourceLocation
 *  net.minecraft.util.Mth
 *  org.joml.Matrix4f
 *  org.joml.Vector3f
 */
package dev.cinebloco.client.render;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import dev.cinebloco.block.ScreenBlockEntity;
import dev.cinebloco.client.ClientPolicy;
import dev.cinebloco.client.ScreenButtons;
import dev.cinebloco.client.files.ClientFiles;
import dev.cinebloco.client.gui.Draw;
import dev.cinebloco.client.gui.UiTheme;
import dev.cinebloco.client.media.ImageCache;
import dev.cinebloco.client.media.YtDlp;
import dev.cinebloco.client.media.imports.MusicSource;
import dev.cinebloco.client.render.CBRenderTypes;
import dev.cinebloco.client.render.ScreenRenderer;
import dev.cinebloco.files.FileRef;
import dev.cinebloco.item.PendriveItem;
import dev.cinebloco.screen.MediaItem;
import dev.cinebloco.screen.MediaProgram;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import javax.annotation.Nullable;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import org.joml.Matrix4f;
import org.joml.Vector3f;

public final class UsbMenu {
    private static final float TILE = 27.0f;
    private static final float GAP = 3.2f;
    private static final int BG_TOP = -15591908;
    private static final int BG_BOTTOM = -16184562;
    private static final int TILE_BG = -14802134;
    private static final int RESUME_RED = -53931;
    private static final Map<String, Held> THUMBS = new HashMap<String, Held>();
    private static final Map<String, Boolean> ALLOWED = new HashMap<String, Boolean>();

    private UsbMenu() {
    }

    public static boolean showing(@Nullable ScreenBlockEntity c) {
        return c != null && c.isOn() && c.usbMenu();
    }

    public static Layout layout(ScreenBlockEntity c, float cw, float ch) {
        Font font = Minecraft.m_91087_().f_91062_;
        float u = ch / 100.0f;
        float pad = 6.0f * u;
        float gap = 3.2f * u;
        MediaProgram p = c.tapeProgram();
        int n = p == null ? 0 : p.size();
        ArrayList<Hit> hits = new ArrayList<Hit>();
        float headY = pad + 4.5f * u;
        hits.add(new Hit(Kind.EJECT, -1, cw - pad - 9.0f * u, headY - 4.5f * u, 9.0f * u, 9.0f * u));
        float rowY = 19.0f * u;
        float rowH = 9.5f * u;
        String all = Component.m_237115_((String)"cinebloco.usb.play_all").getString();
        float allW = 11.5f * u + UsbMenu.width(font, all, 4.2f * u);
        hits.add(new Hit(Kind.PLAY_ALL, -1, pad, rowY, allW, rowH));
        String resume = UsbMenu.resumeLabel(c, p);
        if (resume != null) {
            float rw = Math.min(cw - 2.0f * pad - allW - 3.0f * u, 11.5f * u + UsbMenu.width(font, resume, 4.2f * u));
            if (rw >= 26.0f * u) {
                hits.add(new Hit(Kind.RESUME, -1, pad + allW + 3.0f * u, rowY, rw, rowH));
            } else {
                resume = null;
            }
        }
        float gy0 = 33.0f * u;
        float gy1 = ch - pad - 8.0f * u;
        float gw = cw - 2.0f * pad;
        int cols = Math.max(2, (int)((gw + gap) / (27.0f * u + gap)));
        float tw = (gw - (float)(cols - 1) * gap) / (float)cols;
        float th = tw * 9.0f / 16.0f;
        float tileH = th + 7.5f * u;
        int rows = Math.max(1, (int)((gy1 - gy0 + gap) / (tileH + gap)));
        int per = cols * rows;
        int pages = Math.max(1, (n + per - 1) / per);
        int page = Mth.m_14045_((int)c.usbPage(), (int)0, (int)(pages - 1));
        int i = page * per;
        int k = 0;
        while (i < Math.min(n, (page + 1) * per)) {
            hits.add(new Hit(Kind.ITEM, i, pad + (float)(k % cols) * (tw + gap), gy0 + (float)(k / cols) * (tileH + gap), tw, tileH));
            ++i;
            ++k;
        }
        float footY = ch - pad - 3.0f * u;
        if (pages > 1) {
            float r = 4.0f * u;
            hits.add(new Hit(Kind.PREV_PAGE, -1, cw - pad - 27.0f * u, footY - r, 2.0f * r, 2.0f * r));
            hits.add(new Hit(Kind.NEXT_PAGE, -1, cw - pad - 2.0f * r, footY - r, 2.0f * r, 2.0f * r));
        }
        return new Layout(cw, ch, u, pad, hits, n, page, pages, headY, th, footY, resume);
    }

    @Nullable
    public static Hit hitAt(Layout l, float x, float y) {
        for (Hit h : l.hits()) {
            if (!h.in(x, y)) continue;
            return h;
        }
        return null;
    }

    @Nullable
    public static String resumeLabel(ScreenBlockEntity c, @Nullable MediaProgram p) {
        int i = PendriveItem.lastIndex(c.tape());
        long pos = PendriveItem.lastPosition(c.tape());
        if (p == null || i < 0 || i >= p.size() || i == 0 && pos <= 0L) {
            return null;
        }
        String t = UsbMenu.titleOf(p.items().get(i));
        return Component.m_237110_((String)"cinebloco.usb.resume", (Object[])new Object[]{t}).getString() + (String)(pos > 0L ? " \u00b7 " + UsbMenu.time(pos) : "");
    }

    public static String titleOf(MediaItem it) {
        if (!it.title().isEmpty()) {
            return it.title();
        }
        if (FileRef.is(it.url())) {
            return Component.m_237115_((String)"cinebloco.pendrive.pc_file").getString();
        }
        return it.url();
    }

    public static String nameOf(ScreenBlockEntity c) {
        String n = PendriveItem.name(c.tape());
        return n.isBlank() ? c.tape().m_41786_().getString() : n;
    }

    public static void render(ScreenBlockEntity c, PoseStack pose, MultiBufferSource buffers, Vector3f up, float ox, float oy, float k, float cw, boolean fromBack, float z, float dz, boolean emissive) {
        Layout l = UsbMenu.layout(c, cw, 100.0f);
        Font font = Minecraft.m_91087_().f_91062_;
        MediaProgram p = c.tapeProgram();
        if (p == null) {
            return;
        }
        float u = l.u();
        float pad = l.pad();
        pose.m_85836_();
        pose.m_252880_(ox, oy, 0.0f);
        pose.m_85841_(fromBack ? k : -k, -k, 1.0f);
        Matrix4f m = pose.m_85850_().m_252922_();
        float z1 = z + dz;
        float z2 = z + 2.0f * dz;
        float z3 = z + 3.0f * dz;
        float z4 = z + 4.0f * dz;
        VertexConsumer w = buffers.m_6299_(CBRenderTypes.screen(ScreenRenderer.WHITE, true, emissive));
        UsbMenu.rect(w, m, up, 0.0f, 0.0f, l.cw(), l.ch(), z1, 0.0f, 0.0f, 1.0f, 1.0f, -15591908, -16184562);
        UsbMenu.rect(w, m, up, 0.0f, 0.0f, l.cw(), 14.0f * u, z1 + dz * 0.5f, 0.0f, 0.0f, 1.0f, 1.0f, Draw.alpha(-10777345, 0.1f), 0);
        String usb = Component.m_237115_((String)"cinebloco.usb.title").getString();
        float chipW = UsbMenu.width(font, usb, 3.8f * u) + 5.0f * u;
        UsbMenu.rrect(w, m, up, pad, l.headY() - 3.5f * u, chipW, 7.0f * u, 1.8f * u, z2, -10777345);
        for (Hit h : l.hits()) {
            switch (h.kind()) {
                case PLAY_ALL: {
                    UsbMenu.rrect(w, m, up, h.x(), h.y(), h.w(), h.h(), h.h() / 2.0f, z2, -723208);
                    break;
                }
                case RESUME: {
                    UsbMenu.rrect(w, m, up, h.x(), h.y(), h.w(), h.h(), h.h() / 2.0f, z2, 0x40FFFFFF);
                    break;
                }
                case ITEM: {
                    UsbMenu.rrect(w, m, up, h.x(), h.y(), h.w(), l.thumbH(), 1.6f * u, z2, -14802134);
                    break;
                }
                case PREV_PAGE: 
                case NEXT_PAGE: 
                case EJECT: {
                    UsbMenu.rrect(w, m, up, h.x(), h.y(), h.w(), h.h(), h.h() / 2.0f, z2, 0x26FFFFFF);
                }
            }
        }
        for (Hit h : l.hits()) {
            ResourceLocation tex;
            if (h.kind() != Kind.ITEM) continue;
            ImageCache.Entry e = UsbMenu.thumb(p.items().get(h.index()));
            ResourceLocation resourceLocation = tex = e != null && e.status() == ImageCache.Status.READY ? e.texture() : null;
            if (tex == null) continue;
            Object uv = Draw.coverUv(e.width(), e.height(), h.w(), l.thumbH());
            VertexConsumer vertexConsumer = buffers.m_6299_(CBRenderTypes.screen(tex, true, emissive));
            UsbMenu.rrect(vertexConsumer, m, up, h.x(), h.y(), h.w(), l.thumbH(), 1.6f * u, z3, (float)uv[0], (float)uv[1], (float)uv[2], (float)uv[3], -1);
        }
        int resumeAt = l.resume() != null ? PendriveItem.lastIndex(c.tape()) : -1;
        long resumePos = PendriveItem.lastPosition(c.tape());
        VertexConsumer w2 = buffers.m_6299_(CBRenderTypes.screen(ScreenRenderer.WHITE, true, emissive));
        for (Hit hit : l.hits()) {
            if (hit.kind() != Kind.ITEM) continue;
            MediaItem it = p.items().get(hit.index());
            if (it.hintMs() > 0L) {
                float bw = UsbMenu.width(font, UsbMenu.time(it.hintMs()), 3.0f * u) + 2.4f * u;
                UsbMenu.rrect(w2, m, up, hit.x() + hit.w() - bw - 1.2f * u, hit.y() + l.thumbH() - 5.6f * u, bw, 4.4f * u, 1.2f * u, z4, -872415232);
            }
            if (hit.index() != resumeAt || resumePos <= 0L) continue;
            float frac = it.hintMs() > 0L ? Mth.m_14036_((float)((float)resumePos / (float)it.hintMs()), (float)0.04f, (float)1.0f) : 0.5f;
            float by = hit.y() + l.thumbH() - 1.2f * u;
            UsbMenu.rect(w2, m, up, hit.x(), by, hit.x() + hit.w(), by + 1.2f * u, z4, 0.0f, 0.0f, 1.0f, 1.0f, -2130706433, -2130706433);
            UsbMenu.rect(w2, m, up, hit.x(), by, hit.x() + hit.w() * frac, by + 1.2f * u, z4 + dz * 0.5f, 0.0f, 0.0f, 1.0f, 1.0f, -53931, -53931);
        }
        VertexConsumer ic = buffers.m_6299_(CBRenderTypes.screen(UiTheme.ICONS, true, emissive));
        for (Hit h : l.hits()) {
            float cy = h.y() + h.h() / 2.0f;
            switch (h.kind()) {
                case PLAY_ALL: {
                    UsbMenu.icon(ic, m, up, UiTheme.Icon.PLAY, h.x() + 3.4f * u, cy - 2.9f * u, 5.8f * u, z3, -16052976, false);
                    break;
                }
                case RESUME: {
                    UsbMenu.icon(ic, m, up, UiTheme.Icon.HISTORY, h.x() + 3.4f * u, cy - 2.9f * u, 5.8f * u, z3, -1, false);
                    break;
                }
                case EJECT: {
                    UsbMenu.icon(ic, m, up, UiTheme.Icon.EJECT, h.x() + 2.0f * u, h.y() + 2.0f * u, h.w() - 4.0f * u, z3, -419430401, false);
                    break;
                }
                case PREV_PAGE: {
                    UsbMenu.icon(ic, m, up, UiTheme.Icon.BACK, h.x() + 1.6f * u, h.y() + 1.6f * u, h.w() - 3.2f * u, z3, l.page() > 0 ? -419430401 : 0x4DFFFFFF, false);
                    break;
                }
                case NEXT_PAGE: {
                    UsbMenu.icon(ic, m, up, UiTheme.Icon.BACK, h.x() + 1.6f * u, h.y() + 1.6f * u, h.w() - 3.2f * u, z3, l.page() < l.pages() - 1 ? -419430401 : 0x4DFFFFFF, true);
                    break;
                }
                case ITEM: {
                    MediaItem it = p.items().get(h.index());
                    ImageCache.Entry e = UsbMenu.thumb(it);
                    if (e != null && e.status() == ImageCache.Status.READY) break;
                    float s = l.thumbH() * 0.42f;
                    UsbMenu.icon(ic, m, up, UsbMenu.kindIcon(it), h.x() + (h.w() - s) / 2.0f, h.y() + (l.thumbH() - s) / 2.0f, s, z3, -2130706433, false);
                }
            }
        }
        UsbMenu.text(pose, buffers, font, usb, pad + chipW / 2.0f, l.headY(), 3.8f * u, chipW, -1, z4, 0);
        Hit hit = l.hits().get(0);
        String count = Component.m_237110_((String)(l.count() == 1 ? "cinebloco.pendrive.one" : "cinebloco.pendrive.count"), (Object[])new Object[]{l.count()}).getString();
        float countW = UsbMenu.width(font, count, 3.8f * u);
        UsbMenu.text(pose, buffers, font, count, hit.x() - 2.5f * u, l.headY(), 3.8f * u, 40.0f * u, -6643546, z4, 1);
        UsbMenu.text(pose, buffers, font, UsbMenu.nameOf(c), pad + chipW + 3.0f * u, l.headY(), 5.4f * u, hit.x() - 6.0f * u - countW - (pad + chipW + 3.0f * u), -1, z4, -1);
        for (Hit h : l.hits()) {
            float cy = h.y() + h.h() / 2.0f;
            switch (h.kind()) {
                case PLAY_ALL: {
                    UsbMenu.text(pose, buffers, font, Component.m_237115_((String)"cinebloco.usb.play_all").getString(), h.x() + 10.4f * u, cy, 4.2f * u, h.w() - 12.0f * u, -16052976, z4, -1);
                    break;
                }
                case RESUME: {
                    UsbMenu.text(pose, buffers, font, l.resume(), h.x() + 10.4f * u, cy, 4.2f * u, h.w() - 12.5f * u, -1, z4, -1);
                    break;
                }
                case ITEM: {
                    MediaItem it = p.items().get(h.index());
                    if (it.hintMs() > 0L) {
                        String d = UsbMenu.time(it.hintMs());
                        float bw = UsbMenu.width(font, d, 3.0f * u) + 2.4f * u;
                        UsbMenu.text(pose, buffers, font, d, h.x() + h.w() - 1.2f * u - bw / 2.0f, h.y() + l.thumbH() - 3.4f * u, 3.0f * u, bw, -1, z4 + dz, 0);
                    }
                    UsbMenu.text(pose, buffers, font, UsbMenu.titleOf(it), h.x() + 0.4f * u, h.y() + l.thumbH() + 3.7f * u, 3.5f * u, h.w() - 0.8f * u, -1512723, z4, -1);
                    break;
                }
            }
        }
        String key = ScreenButtons.KEY.m_90863_().getString();
        UsbMenu.text(pose, buffers, font, Component.m_237110_((String)"cinebloco.usb.hint", (Object[])new Object[]{key}).getString(), pad, l.footY(), 3.4f * u, l.cw() - 2.0f * pad - (l.pages() > 1 ? 30.0f * u : 0.0f), -9472384, z4, -1);
        if (l.pages() > 1) {
            UsbMenu.text(pose, buffers, font, l.page() + 1 + "/" + l.pages(), l.cw() - pad - 15.5f * u, l.footY(), 3.6f * u, 12.0f * u, -3880496, z4, 0);
        }
        pose.m_85849_();
    }

    private static UiTheme.Icon kindIcon(MediaItem it) {
        FileRef ref = FileRef.parse(it.url());
        if (ref != null) {
            return ref.kind() == FileRef.Kind.AUDIO ? UiTheme.Icon.MUSIC : (ref.kind() == FileRef.Kind.IMAGE ? UiTheme.Icon.IMAGE : UiTheme.Icon.FILM);
        }
        MusicSource s = MusicSource.byId(it.source());
        if (s == MusicSource.OTHER) {
            s = MusicSource.detect(it.url());
        }
        return switch (s) {
            case MusicSource.SPOTIFY, MusicSource.APPLE, MusicSource.DEEZER, MusicSource.SOUNDCLOUD, MusicSource.YTMUSIC -> UiTheme.Icon.MUSIC;
            default -> {
                String ext = FileRef.extOf(it.url().toLowerCase(Locale.ROOT));
                FileRef.Kind k = FileRef.kindOf(ext);
                if (k == FileRef.Kind.AUDIO) {
                    yield UiTheme.Icon.MUSIC;
                }
                if (k == FileRef.Kind.IMAGE) {
                    yield UiTheme.Icon.IMAGE;
                }
                yield UiTheme.Icon.FILM;
            }
        };
    }

    public static String time(long ms) {
        long s = Math.max(0L, ms) / 1000L;
        long hh = s / 3600L;
        long mm = s / 60L % 60L;
        long ss = s % 60L;
        return hh > 0L ? String.format(Locale.ROOT, "%d:%02d:%02d", hh, mm, ss) : String.format(Locale.ROOT, "%d:%02d", mm, ss);
    }

    static float width(Font font, String s, float size) {
        return (float)font.m_92895_(s) * size / 9.0f;
    }

    @Nullable
    private static ImageCache.Entry thumb(MediaItem it) {
        String url = it.thumb().isEmpty() ? YtDlp.knownThumb(it.url()) : it.thumb();
        FileRef ref = FileRef.parse(it.url());
        if (ref != null) {
            if (ref.kind() != FileRef.Kind.IMAGE || ClientFiles.local(ref) == null) {
                return null;
            }
            url = it.url();
        } else {
            if (url == null || url.isEmpty()) {
                return null;
            }
            if (ALLOWED.size() > 1024) {
                ALLOWED.clear();
            }
            if (!ALLOWED.computeIfAbsent(url, ClientPolicy::artAllowed).booleanValue()) {
                return null;
            }
        }
        Held h = THUMBS.get(url);
        if (h == null) {
            h = new Held(ImageCache.acquire(url, 256), new long[1]);
            THUMBS.put(url, h);
        }
        h.lastUse[0] = System.currentTimeMillis();
        return h.entry;
    }

    private static void trim(long now) {
        Iterator<Held> it = THUMBS.values().iterator();
        while (it.hasNext()) {
            Held h = it.next();
            if (now - h.lastUse[0] <= 5000L) continue;
            ImageCache.release(h.entry);
            it.remove();
        }
    }

    public static void tick() {
        if (!THUMBS.isEmpty()) {
            UsbMenu.trim(System.currentTimeMillis());
        }
    }

    public static void reset() {
        for (Held h : THUMBS.values()) {
            ImageCache.release(h.entry);
        }
        THUMBS.clear();
        ALLOWED.clear();
    }

    private static void vertex(VertexConsumer vc, Matrix4f m, Vector3f n, float x, float y, float z, float u, float v, int argb) {
        vc.m_252986_(m, x, y, z).m_6122_(argb >> 16 & 0xFF, argb >> 8 & 0xFF, argb & 0xFF, argb >>> 24).m_7421_(u, v).m_86008_(OverlayTexture.f_118083_).m_85969_(0xF000F0).m_5601_(n.x(), n.y(), n.z()).m_5752_();
    }

    private static void rect(VertexConsumer vc, Matrix4f m, Vector3f n, float x0, float y0, float x1, float y1, float z, float u0, float v0, float u1, float v1, int top, int bottom) {
        UsbMenu.vertex(vc, m, n, x0, y0, z, u0, v0, top);
        UsbMenu.vertex(vc, m, n, x0, y1, z, u0, v1, bottom);
        UsbMenu.vertex(vc, m, n, x1, y1, z, u1, v1, bottom);
        UsbMenu.vertex(vc, m, n, x1, y0, z, u1, v0, top);
    }

    private static void rrect(VertexConsumer vc, Matrix4f m, Vector3f n, float x, float y, float w, float h, float r, float z, int argb) {
        UsbMenu.rrect(vc, m, n, x, y, w, h, r, z, 0.0f, 0.0f, 1.0f, 1.0f, argb);
    }

    private static void rrect(VertexConsumer vc, Matrix4f m, Vector3f n, float x, float y, float w, float h, float r, float z, float u0, float v0, float u1, float v1, int argb) {
        if (w <= 0.0f || h <= 0.0f) {
            return;
        }
        r = Math.min(r, Math.min(w, h) / 2.0f);
        float x1 = x + w;
        float y1 = y + h;
        if (r <= 0.001f) {
            UsbMenu.rect(vc, m, n, x, y, x1, y1, z, u0, v0, u1, v1, argb, argb);
            return;
        }
        UsbMenu.band(vc, m, n, x, y, w, h, x, y + r, x1, y1 - r, z, u0, v0, u1, v1, argb);
        int steps = 4;
        for (int i = 0; i < steps; ++i) {
            float ya = y + r * (float)i / (float)steps;
            float yb = y + r * (float)(i + 1) / (float)steps;
            float dy = r - ((ya + yb) / 2.0f - y);
            float in = r - (float)Math.sqrt(Math.max(0.0f, r * r - dy * dy));
            UsbMenu.band(vc, m, n, x, y, w, h, x + in, ya, x1 - in, yb, z, u0, v0, u1, v1, argb);
            UsbMenu.band(vc, m, n, x, y, w, h, x + in, y1 - (yb - y), x1 - in, y1 - (ya - y), z, u0, v0, u1, v1, argb);
        }
    }

    private static void band(VertexConsumer vc, Matrix4f m, Vector3f n, float x, float y, float w, float h, float bx0, float by0, float bx1, float by1, float z, float u0, float v0, float u1, float v1, int argb) {
        float su = (u1 - u0) / w;
        float sv = (v1 - v0) / h;
        UsbMenu.rect(vc, m, n, bx0, by0, bx1, by1, z, u0 + (bx0 - x) * su, v0 + (by0 - y) * sv, u0 + (bx1 - x) * su, v0 + (by1 - y) * sv, argb, argb);
    }

    private static void icon(VertexConsumer vc, Matrix4f m, Vector3f n, UiTheme.Icon icon, float x, float y, float s, float z, int argb, boolean mirror) {
        float cu = 0.125f;
        float cv = 0.083333336f;
        float u0 = (float)(icon.ordinal() % 8) * cu;
        float v0 = (float)(icon.ordinal() / 8) * cv;
        float a = mirror ? u0 + cu : u0;
        float b = mirror ? u0 : u0 + cu;
        UsbMenu.rect(vc, m, n, x, y, x + s, y + s, z, a, v0, b, v0 + cv, argb, argb);
    }

    private static void text(PoseStack pose, MultiBufferSource buffers, Font font, String s, float x, float y, float size, float maxW, int color, float z, int align) {
        if (s == null || s.isEmpty() || maxW <= 0.0f) {
            return;
        }
        float k = size / 9.0f;
        String t = Draw.ellipsize(font, s, (int)Math.max(8.0f, maxW / k));
        float w = (float)font.m_92895_(t) * k;
        pose.m_85836_();
        pose.m_252880_(align == 0 ? x - w / 2.0f : (align > 0 ? x - w : x), y - size * 0.45f, z);
        pose.m_85841_(k, k, 1.0f);
        font.m_271703_(t, 0.0f, 0.0f, color, false, pose.m_85850_().m_252922_(), buffers, Font.DisplayMode.POLYGON_OFFSET, 0, 0xF000F0);
        pose.m_85849_();
    }

    public static String autotestState(ScreenBlockEntity c) {
        if (!UsbMenu.showing(c)) {
            return "sem menu";
        }
        Layout l = UsbMenu.layout(c, 177.8f, 100.0f);
        long items = l.hits().stream().filter(h -> h.kind() == Kind.ITEM).count();
        return "USB '" + UsbMenu.nameOf(c) + "' " + l.count() + " itens, p\u00e1g. " + (l.page() + 1) + "/" + l.pages() + ", na tela " + items + (String)(l.resume() != null ? ", " + l.resume() : "");
    }

    public record Hit(Kind kind, int index, float x, float y, float w, float h) {
        public boolean in(float px, float py) {
            return px >= this.x && px < this.x + this.w && py >= this.y && py < this.y + this.h;
        }
    }

    public static enum Kind {
        PLAY_ALL,
        RESUME,
        ITEM,
        PREV_PAGE,
        NEXT_PAGE,
        EJECT;

    }

    public record Layout(float cw, float ch, float u, float pad, List<Hit> hits, int count, int page, int pages, float headY, float thumbH, float footY, @Nullable String resume) {
    }

    private record Held(ImageCache.Entry entry, long[] lastUse) {
    }
}

