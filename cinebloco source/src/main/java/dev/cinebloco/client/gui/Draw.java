/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.mojang.blaze3d.systems.RenderSystem
 *  com.mojang.blaze3d.vertex.BufferBuilder
 *  com.mojang.blaze3d.vertex.BufferBuilder$RenderedBuffer
 *  com.mojang.blaze3d.vertex.BufferUploader
 *  com.mojang.blaze3d.vertex.DefaultVertexFormat
 *  com.mojang.blaze3d.vertex.Tesselator
 *  com.mojang.blaze3d.vertex.VertexFormat$Mode
 *  net.minecraft.client.Minecraft
 *  net.minecraft.client.gui.Font
 *  net.minecraft.client.gui.GuiGraphics
 *  net.minecraft.client.renderer.GameRenderer
 *  net.minecraft.resources.ResourceLocation
 *  net.minecraft.util.FormattedCharSequence
 *  org.joml.Matrix4f
 */
package dev.cinebloco.client.gui;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.BufferUploader;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.Tesselator;
import com.mojang.blaze3d.vertex.VertexFormat;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.FormattedCharSequence;
import org.joml.Matrix4f;

public final class Draw {
    public static final float TAU = (float)Math.PI * 2;

    private Draw() {
    }

    public static void ring(GuiGraphics g, float cx, float cy, float r0, float r1, float a0, float a1, int color) {
        Draw.ring(g, cx, cy, r0, r1, a0, a1, color, color);
    }

    public static void ring(GuiGraphics g, float cx, float cy, float r0, float r1, float a0, float a1, int colorIn, int colorOut) {
        if (r1 <= 0.0f || a1 == a0) {
            return;
        }
        Matrix4f m = g.m_280168_().m_85850_().m_252922_();
        BufferBuilder bb = Draw.beginColor(VertexFormat.Mode.TRIANGLE_STRIP);
        int n = Draw.segments(r1, a1 - a0);
        for (int i = 0; i <= n; ++i) {
            float a = a0 + (a1 - a0) * (float)i / (float)n;
            float cos = (float)Math.cos(a);
            float sin = (float)Math.sin(a);
            Draw.vc(bb, m, cx + cos * r1, cy + sin * r1, colorOut);
            Draw.vc(bb, m, cx + cos * r0, cy + sin * r0, colorIn);
        }
        Draw.end(bb);
    }

    public static void disc(GuiGraphics g, float cx, float cy, float r, int color) {
        Draw.ring(g, cx, cy, 0.0f, r, 0.0f, (float)Math.PI * 2, color, color);
    }

    public static void glow(GuiGraphics g, float cx, float cy, float r, int color) {
        Draw.ring(g, cx, cy, 0.0f, r, 0.0f, (float)Math.PI * 2, color, color & 0xFFFFFF);
    }

    public static void round(GuiGraphics g, float x, float y, float w, float h, float r, int colorTop, int colorBottom) {
        if (w <= 0.0f || h <= 0.0f) {
            return;
        }
        r = Math.max(0.0f, Math.min(r, Math.min(w, h) / 2.0f));
        Matrix4f m = g.m_280168_().m_85850_().m_252922_();
        BufferBuilder bb = Draw.beginColor(VertexFormat.Mode.TRIANGLE_FAN);
        float cx = x + w / 2.0f;
        float cy = y + h / 2.0f;
        Draw.vc(bb, m, cx, cy, Draw.mix(colorTop, colorBottom, 0.5f));
        float[] pts = Draw.perimeter(x, y, w, h, r);
        for (int i = 0; i < pts.length; i += 2) {
            Draw.vc(bb, m, pts[i], pts[i + 1], Draw.mix(colorTop, colorBottom, (pts[i + 1] - y) / h));
        }
        Draw.vc(bb, m, pts[0], pts[1], Draw.mix(colorTop, colorBottom, (pts[1] - y) / h));
        Draw.end(bb);
    }

    public static void round(GuiGraphics g, float x, float y, float w, float h, float r, int color) {
        Draw.round(g, x, y, w, h, r, color, color);
    }

    public static void outline(GuiGraphics g, float x, float y, float w, float h, float r, float t, int color) {
        if (w <= 0.0f || h <= 0.0f) {
            return;
        }
        r = Math.max(0.0f, Math.min(r, Math.min(w, h) / 2.0f));
        int n = Draw.cornerSegments(r);
        float[] out = Draw.perimeter(x, y, w, h, r, n);
        float[] in = Draw.perimeter(x + t, y + t, w - 2.0f * t, h - 2.0f * t, Math.max(0.0f, r - t), n);
        Matrix4f m = g.m_280168_().m_85850_().m_252922_();
        BufferBuilder bb = Draw.beginColor(VertexFormat.Mode.TRIANGLE_STRIP);
        for (int i = 0; i <= out.length; i += 2) {
            int k = i % out.length;
            Draw.vc(bb, m, out[k], out[k + 1], color);
            Draw.vc(bb, m, in[k], in[k + 1], color);
        }
        Draw.end(bb);
    }

    public static void hGradient(GuiGraphics g, float x0, float y0, float x1, float y1, int left, int right) {
        Matrix4f m = g.m_280168_().m_85850_().m_252922_();
        BufferBuilder bb = Draw.beginColor(VertexFormat.Mode.QUADS);
        Draw.vc(bb, m, x0, y0, left);
        Draw.vc(bb, m, x0, y1, left);
        Draw.vc(bb, m, x1, y1, right);
        Draw.vc(bb, m, x1, y0, right);
        Draw.end(bb);
    }

    public static void shadow(GuiGraphics g, float x, float y, float w, float h, float r, int layers, int alphaPerLayer) {
        for (int i = layers; i >= 1; --i) {
            Draw.round(g, x - (float)i, y - (float)i + (float)i * 0.6f, w + (float)(2 * i), h + (float)(2 * i), r + (float)i, alphaPerLayer << 24);
        }
    }

    public static void texRound(GuiGraphics g, ResourceLocation tex, float x, float y, float w, float h, float r, float u0, float v0, float u1, float v1, int tint) {
        if (w <= 0.0f || h <= 0.0f) {
            return;
        }
        r = Math.max(0.0f, Math.min(r, Math.min(w, h) / 2.0f));
        Matrix4f m = g.m_280168_().m_85850_().m_252922_();
        BufferBuilder bb = Draw.beginTex(tex, VertexFormat.Mode.TRIANGLE_FAN);
        float cx = x + w / 2.0f;
        float cy = y + h / 2.0f;
        Draw.vt(bb, m, cx, cy, (u0 + u1) / 2.0f, (v0 + v1) / 2.0f, tint);
        float[] pts = Draw.perimeter(x, y, w, h, r);
        for (int i = 0; i <= pts.length; i += 2) {
            int k = i % pts.length;
            float px = pts[k];
            float py = pts[k + 1];
            Draw.vt(bb, m, px, py, u0 + (u1 - u0) * (px - x) / w, v0 + (v1 - v0) * (py - y) / h, tint);
        }
        Draw.end(bb);
    }

    public static void texDisc(GuiGraphics g, ResourceLocation tex, float cx, float cy, float r, float u0, float v0, float u1, float v1, int tint) {
        Matrix4f m = g.m_280168_().m_85850_().m_252922_();
        BufferBuilder bb = Draw.beginTex(tex, VertexFormat.Mode.TRIANGLE_FAN);
        Draw.vt(bb, m, cx, cy, (u0 + u1) / 2.0f, (v0 + v1) / 2.0f, tint);
        int n = Draw.segments(r, (float)Math.PI * 2);
        for (int i = 0; i <= n; ++i) {
            float a = (float)Math.PI * 2 * (float)i / (float)n;
            float dx = (float)Math.cos(a);
            float dy = (float)Math.sin(a);
            Draw.vt(bb, m, cx + dx * r, cy + dy * r, u0 + (u1 - u0) * (dx + 1.0f) / 2.0f, v0 + (v1 - v0) * (dy + 1.0f) / 2.0f, tint);
        }
        Draw.end(bb);
    }

    public static float[] coverUv(int texW, int texH, float boxW, float boxH) {
        if (texW <= 0 || texH <= 0 || boxW <= 0.0f || boxH <= 0.0f) {
            return new float[]{0.0f, 0.0f, 1.0f, 1.0f};
        }
        float ta = (float)texW / (float)texH;
        float ba = boxW / boxH;
        if (ta > ba) {
            float f = ba / ta;
            return new float[]{(1.0f - f) / 2.0f, 0.0f, (1.0f + f) / 2.0f, 1.0f};
        }
        float f = ta / ba;
        return new float[]{0.0f, (1.0f - f) / 2.0f, 1.0f, (1.0f + f) / 2.0f};
    }

    public static void spinner(GuiGraphics g, float cx, float cy, float r, float thickness, int color) {
        long t = System.currentTimeMillis();
        Draw.ring(g, cx, cy, r - thickness, r, 0.0f, (float)Math.PI * 2, color & 0xFFFFFF | 0x26000000);
        long k = t / 1400L;
        float cycle = (float)(t % 1400L) / 1400.0f;
        float base = (float)(k % 64L) * 0.78f * ((float)Math.PI * 2) + (float)(t % 2600L) / 2600.0f * ((float)Math.PI * 2) - 1.5707964f;
        float head = Draw.ease(Math.min(1.0f, cycle * 1.7f));
        float tail = Draw.ease(Math.max(0.0f, (cycle - 0.4f) / 0.6f));
        float a1 = base + head * 0.78f * ((float)Math.PI * 2) + 0.12f;
        float a0 = base + tail * 0.78f * ((float)Math.PI * 2);
        Draw.ring(g, cx, cy, r - thickness, r, a0, a1, color);
        float mid = r - thickness / 2.0f;
        Draw.disc(g, cx + (float)Math.cos(a0) * mid, cy + (float)Math.sin(a0) * mid, thickness / 2.0f, color);
        Draw.disc(g, cx + (float)Math.cos(a1) * mid, cy + (float)Math.sin(a1) * mid, thickness / 2.0f, color);
    }

    public static void dots(GuiGraphics g, float x, float cy, float r, int color) {
        long t = System.currentTimeMillis();
        for (int i = 0; i < 3; ++i) {
            float p = (float)((t + (long)i * 160L) % 900L) / 900.0f;
            float lift = p < 0.5f ? (float)Math.sin((double)(p * 2.0f) * Math.PI) * r * 1.2f : 0.0f;
            Draw.disc(g, x + (float)i * r * 3.0f, cy - Math.max(0.0f, lift), r, color);
        }
    }

    public static void bars(GuiGraphics g, float x, float bottom, float w, float h, int count, float gap, int color, float[] levels, boolean moving) {
        float bw = (w - gap * (float)(count - 1)) / (float)count;
        long t = System.currentTimeMillis();
        for (int i = 0; i < count; ++i) {
            float lv = levels != null && levels.length > 0 ? levels[Math.min(levels.length - 1, i * levels.length / count)] : (moving ? 0.35f + 0.65f * (float)Math.abs(Math.sin((double)t / (210.0 + (double)(i * 47)) + (double)i * 1.7)) : 0.25f);
            float bh = Math.max(bw * 0.8f, h * Math.max(0.08f, Math.min(1.0f, lv)));
            Draw.round(g, x + (float)i * (bw + gap), bottom - bh, bw, bh, Math.min(bw / 2.0f, 1.5f), color);
        }
    }

    public static float titleScale() {
        double gs = Minecraft.m_91087_().m_91268_().m_85449_();
        if (gs <= 1.0) {
            return 1.5f;
        }
        return (float)((gs + 1.0) / gs);
    }

    public static void text(GuiGraphics g, Font font, String s, float x, float y, int color, float scale, boolean shadow) {
        g.m_280168_().m_85836_();
        g.m_280168_().m_252880_(x, y, 0.0f);
        g.m_280168_().m_85841_(scale, scale, 1.0f);
        g.m_280056_(font, s, 0, 0, color, shadow);
        g.m_280168_().m_85849_();
    }

    public static void text(GuiGraphics g, Font font, FormattedCharSequence s, float x, float y, int color, float scale) {
        g.m_280168_().m_85836_();
        g.m_280168_().m_252880_(x, y, 0.0f);
        g.m_280168_().m_85841_(scale, scale, 1.0f);
        g.m_280649_(font, s, 0, 0, color, false);
        g.m_280168_().m_85849_();
    }

    public static void marquee(GuiGraphics g, Font font, String s, int x, int y, int maxW, int color, float scale) {
        float tw = (float)font.m_92895_(s) * scale;
        if (tw <= (float)maxW) {
            Draw.text(g, font, s, x, y, color, scale, false);
            return;
        }
        float over = tw - (float)maxW + 6.0f;
        long period = (long)(2600.0f + over * 45.0f);
        long t = System.currentTimeMillis() % (period * 2L);
        float p = t < 1300L ? 0.0f : (t < period ? (float)(t - 1300L) / (float)(period - 1300L) : (t < period + 1300L ? 1.0f : 1.0f - (float)(t - period - 1300L) / (float)(period - 1300L)));
        float off = Draw.ease(Math.max(0.0f, Math.min(1.0f, p))) * over;
        g.m_280588_(x, y - 1, x + maxW, y + (int)Math.ceil(9.0f * scale) + 1);
        Draw.text(g, font, s, (float)x - off, y, color, scale, false);
        g.m_280618_();
    }

    public static String ellipsize(Font font, String s, int maxW) {
        if (font.m_92895_(s) <= maxW) {
            return s;
        }
        String dots = "\u2026";
        int w = maxW - font.m_92895_(dots);
        return w <= 0 ? dots : font.m_92834_(s, w).stripTrailing() + dots;
    }

    public static float ease(float t) {
        return (t = Math.max(0.0f, Math.min(1.0f, t))) < 0.5f ? 4.0f * t * t * t : 1.0f - (float)Math.pow(-2.0f * t + 2.0f, 3.0) / 2.0f;
    }

    public static float easeOutBack(float t) {
        t = Math.max(0.0f, Math.min(1.0f, t));
        float c1 = 1.70158f;
        float c3 = c1 + 1.0f;
        return 1.0f + c3 * (float)Math.pow(t - 1.0f, 3.0) + c1 * (float)Math.pow(t - 1.0f, 2.0);
    }

    public static int mix(int a, int b, float t) {
        t = Math.max(0.0f, Math.min(1.0f, t));
        int aa = a >>> 24;
        int ar = a >> 16 & 0xFF;
        int ag = a >> 8 & 0xFF;
        int ab = a & 0xFF;
        int ba = b >>> 24;
        int br = b >> 16 & 0xFF;
        int bg = b >> 8 & 0xFF;
        int bb = b & 0xFF;
        return Math.round((float)aa + (float)(ba - aa) * t) << 24 | Math.round((float)ar + (float)(br - ar) * t) << 16 | Math.round((float)ag + (float)(bg - ag) * t) << 8 | Math.round((float)ab + (float)(bb - ab) * t);
    }

    public static int alpha(int color, float a) {
        int base = color >>> 24;
        return Math.round((float)base * Math.max(0.0f, Math.min(1.0f, a))) << 24 | color & 0xFFFFFF;
    }

    public static void line(GuiGraphics g, float x0, float y0, float x1, float y1, float t, int color) {
        float dx = x1 - x0;
        float dy = y1 - y0;
        float len = (float)Math.hypot(dx, dy);
        if (len < 0.01f || color >>> 24 == 0) {
            return;
        }
        float nx = -dy / len * t / 2.0f;
        float ny = dx / len * t / 2.0f;
        Matrix4f m = g.m_280168_().m_85850_().m_252922_();
        BufferBuilder bb = Draw.beginColor(VertexFormat.Mode.TRIANGLE_STRIP);
        Draw.vc(bb, m, x0 + nx, y0 + ny, color);
        Draw.vc(bb, m, x0 - nx, y0 - ny, color);
        Draw.vc(bb, m, x1 + nx, y1 + ny, color);
        Draw.vc(bb, m, x1 - nx, y1 - ny, color);
        Draw.end(bb);
    }

    public static void dashed(GuiGraphics g, float x0, float y0, float x1, float y1, float t, float dash, float gap, int color) {
        float dx = x1 - x0;
        float dy = y1 - y0;
        float len = (float)Math.hypot(dx, dy);
        if (len < 0.01f || color >>> 24 == 0) {
            return;
        }
        float ux = dx / len;
        float uy = dy / len;
        float nx = -uy * t / 2.0f;
        float ny = ux * t / 2.0f;
        Matrix4f m = g.m_280168_().m_85850_().m_252922_();
        BufferBuilder bb = Draw.beginColor(VertexFormat.Mode.QUADS);
        for (float s = 0.0f; s < len; s += dash + gap) {
            float e = Math.min(len, s + dash);
            float ax = x0 + ux * s;
            float ay = y0 + uy * s;
            float bx = x0 + ux * e;
            float by = y0 + uy * e;
            Draw.vc(bb, m, ax + nx, ay + ny, color);
            Draw.vc(bb, m, ax - nx, ay - ny, color);
            Draw.vc(bb, m, bx - nx, by - ny, color);
            Draw.vc(bb, m, bx + nx, by + ny, color);
        }
        Draw.end(bb);
    }

    public static void polyline(GuiGraphics g, float[] pts, boolean closed, float t, int color) {
        int n = pts.length / 2;
        if (n < 2 || color >>> 24 == 0) {
            return;
        }
        Matrix4f m = g.m_280168_().m_85850_().m_252922_();
        BufferBuilder bb = Draw.beginColor(VertexFormat.Mode.QUADS);
        int segs = closed ? n : n - 1;
        for (int i = 0; i < segs; ++i) {
            int j = (i + 1) % n;
            float x1 = pts[2 * j];
            float x0 = pts[2 * i];
            float dx = x1 - x0;
            float y1 = pts[2 * j + 1];
            float y0 = pts[2 * i + 1];
            float dy = y1 - y0;
            float len = (float)Math.hypot(dx, dy);
            if (len < 1.0E-4f) continue;
            float nx = -dy / len * t / 2.0f;
            float ny = dx / len * t / 2.0f;
            Draw.vc(bb, m, x0 + nx, y0 + ny, color);
            Draw.vc(bb, m, x0 - nx, y0 - ny, color);
            Draw.vc(bb, m, x1 - nx, y1 - ny, color);
            Draw.vc(bb, m, x1 + nx, y1 + ny, color);
        }
        Draw.end(bb);
    }

    public static void band(GuiGraphics g, float[] in, float[] out, int colorIn, int colorOut) {
        int n = Math.min(in.length, out.length) / 2;
        if (n < 3) {
            return;
        }
        Matrix4f m = g.m_280168_().m_85850_().m_252922_();
        BufferBuilder bb = Draw.beginColor(VertexFormat.Mode.TRIANGLE_STRIP);
        for (int i = 0; i <= n; ++i) {
            int k = i % n * 2;
            Draw.vc(bb, m, out[k], out[k + 1], colorOut);
            Draw.vc(bb, m, in[k], in[k + 1], colorIn);
        }
        Draw.end(bb);
    }

    public static void convex(GuiGraphics g, float[] pts, int color) {
        if (pts.length < 6 || color >>> 24 == 0) {
            return;
        }
        Matrix4f m = g.m_280168_().m_85850_().m_252922_();
        BufferBuilder bb = Draw.beginColor(VertexFormat.Mode.TRIANGLE_FAN);
        int i = 0;
        while (i + 1 < pts.length) {
            Draw.vc(bb, m, pts[i], pts[i + 1], color);
            i += 2;
        }
        Draw.end(bb);
    }

    public static void quad(GuiGraphics g, float[] pts, int[] colors) {
        if (pts.length < 8 || colors.length < 4) {
            return;
        }
        Matrix4f m = g.m_280168_().m_85850_().m_252922_();
        BufferBuilder bb = Draw.beginColor(VertexFormat.Mode.TRIANGLE_FAN);
        for (int i = 0; i < 4; ++i) {
            Draw.vc(bb, m, pts[2 * i], pts[2 * i + 1], colors[i]);
        }
        Draw.end(bb);
    }

    private static int segments(float r, float sweep) {
        return Math.max(8, Math.min(160, (int)Math.ceil(Math.abs(sweep) * Math.max(2.0f, r) * 0.9f)));
    }

    private static int cornerSegments(float r) {
        return Math.max(3, Math.min(16, (int)Math.ceil(r * 1.4f)));
    }

    private static float[] perimeter(float x, float y, float w, float h, float r) {
        if (r <= 0.01f) {
            return new float[]{x, y, x + w, y, x + w, y + h, x, y + h};
        }
        return Draw.perimeter(x, y, w, h, r, Draw.cornerSegments(r));
    }

    private static float[] perimeter(float x, float y, float w, float h, float r, int n) {
        float[][] corners;
        float[] out = new float[(n + 1) * 4 * 2];
        int k = 0;
        for (float[] c : corners = new float[][]{{x + r, y + r, (float)Math.PI}, {x + w - r, y + r, 4.712389f}, {x + w - r, y + h - r, 0.0f}, {x + r, y + h - r, 1.5707964f}}) {
            for (int i = 0; i <= n; ++i) {
                float a = c[2] + 1.5707964f * (float)i / (float)n;
                out[k++] = c[0] + (float)Math.cos(a) * r;
                out[k++] = c[1] + (float)Math.sin(a) * r;
            }
        }
        return out;
    }

    private static BufferBuilder beginColor(VertexFormat.Mode mode) {
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        RenderSystem.disableCull();
        RenderSystem.setShader(GameRenderer::m_172811_);
        BufferBuilder bb = Tesselator.m_85913_().m_85915_();
        bb.m_166779_(mode, DefaultVertexFormat.f_85815_);
        return bb;
    }

    private static BufferBuilder beginTex(ResourceLocation tex, VertexFormat.Mode mode) {
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        RenderSystem.disableCull();
        RenderSystem.setShaderTexture((int)0, (ResourceLocation)tex);
        RenderSystem.setShader(GameRenderer::m_172820_);
        BufferBuilder bb = Tesselator.m_85913_().m_85915_();
        bb.m_166779_(mode, DefaultVertexFormat.f_85819_);
        return bb;
    }

    private static void end(BufferBuilder bb) {
        BufferUploader.m_231202_((BufferBuilder.RenderedBuffer)bb.m_231175_());
        RenderSystem.enableCull();
    }

    private static void vc(BufferBuilder bb, Matrix4f m, float x, float y, int c) {
        bb.m_252986_(m, x, y, 0.0f).m_6122_(c >> 16 & 0xFF, c >> 8 & 0xFF, c & 0xFF, c >>> 24).m_5752_();
    }

    private static void vt(BufferBuilder bb, Matrix4f m, float x, float y, float u, float v, int c) {
        bb.m_252986_(m, x, y, 0.0f).m_7421_(u, v).m_6122_(c >> 16 & 0xFF, c >> 8 & 0xFF, c & 0xFF, c >>> 24).m_5752_();
    }
}

