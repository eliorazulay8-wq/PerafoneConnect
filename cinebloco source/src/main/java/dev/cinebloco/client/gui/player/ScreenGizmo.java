/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  javax.annotation.Nullable
 *  net.minecraft.client.gui.GuiGraphics
 *  net.minecraft.core.BlockPos
 *  net.minecraft.core.Direction
 *  net.minecraft.util.Mth
 *  net.minecraft.world.phys.Vec3
 */
package dev.cinebloco.client.gui.player;

import dev.cinebloco.block.ScreenBlockEntity;
import dev.cinebloco.client.gui.Draw;
import dev.cinebloco.client.gui.UiTheme;
import dev.cinebloco.client.render.WorldProjector;
import dev.cinebloco.screen.ScreenGeometry;
import dev.cinebloco.screen.ScreenSettings;
import dev.cinebloco.screen.ScreenType;
import javax.annotation.Nullable;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;

final class ScreenGizmo {
    private static final Part[] CORNERS = new Part[]{Part.CORNER_PP, Part.CORNER_NP, Part.CORNER_NN, Part.CORNER_PN};
    private static final Part[] SIDES = new Part[]{Part.EDGE_PY, Part.EDGE_NX, Part.EDGE_NY, Part.EDGE_PX};
    private static final float MIN_PX = 4.0f;
    private static final float MAX_PX = 512.0f;
    private static final float HANDLE_HIT = 6.5f;
    private static final float EDGE_HIT = 4.0f;
    private static final float ROT_OFFSET = 16.0f;
    private final ScreenBlockEntity be;
    private final boolean fromBack;
    private Vec3 origin = Vec3.f_82478_;
    private Vec3 ex = new Vec3(1.0, 0.0, 0.0);
    private Vec3 ey = new Vec3(0.0, 1.0, 0.0);
    private Vec3 normal = new Vec3(0.0, 0.0, 1.0);
    private double cx;
    private double cy;
    private double hw;
    private double hh;
    private double rot;
    private boolean visible;
    private boolean showSides;
    private final float[][] corner = new float[4][];
    private final float[][] side = new float[4][];
    private float[] center = new float[2];
    private float[] rotKnob = new float[2];
    private float[] rotBase = new float[2];
    private Part active = Part.NONE;
    private double sCx;
    private double sCy;
    private double sHw;
    private double sHh;
    private double sRot;
    private double[] sLocal = new double[2];
    private double[] sHit = new double[2];

    ScreenGizmo(ScreenBlockEntity be) {
        this.be = be;
        this.fromBack = be.type().projects();
    }

    boolean visible() {
        return this.visible;
    }

    Part active() {
        return this.active;
    }

    boolean layout(ScreenSettings s) {
        this.visible = false;
        ScreenType.Rect r = ScreenGeometry.rect(this.be.type(), s);
        if (r == null || !WorldProjector.ready()) {
            return false;
        }
        BlockPos pos = this.be.m_58899_();
        Direction f = this.be.facing();
        this.origin = ScreenGeometry.toWorld(pos, f, 0.0, 0.0, r.z());
        this.ex = ScreenGeometry.toWorld(pos, f, 16.0, 0.0, r.z()).m_82546_(this.origin);
        this.ey = ScreenGeometry.toWorld(pos, f, 0.0, 16.0, r.z()).m_82546_(this.origin);
        this.normal = this.ex.m_82537_(this.ey);
        this.cx = (double)(r.x0() + r.x1()) / 2.0;
        this.cy = (double)(r.y0() + r.y1()) / 2.0;
        this.hw = (double)r.width() / 2.0;
        this.hh = (double)r.height() / 2.0;
        this.rot = this.fromBack ? (double)(-s.rotation) : (double)s.rotation;
        for (int i = 0; i < 4; ++i) {
            this.corner[i] = this.gui((double)ScreenGizmo.CORNERS[i].sx * this.hw, (double)ScreenGizmo.CORNERS[i].sy * this.hh);
            this.side[i] = this.gui((double)ScreenGizmo.SIDES[i].sx * this.hw, (double)ScreenGizmo.SIDES[i].sy * this.hh);
            if (this.corner[i] != null && this.side[i] != null) continue;
            return false;
        }
        float[] c = this.gui(0.0, 0.0);
        if (c == null) {
            return false;
        }
        this.center = c;
        this.rotBase = this.side[0];
        float dx = this.rotBase[0] - this.center[0];
        float dy = this.rotBase[1] - this.center[1];
        float len = (float)Math.hypot(dx, dy);
        if (len < 0.5f) {
            dx = 0.0f;
            dy = -1.0f;
            len = 1.0f;
        }
        this.rotKnob = new float[]{this.rotBase[0] + dx / len * 16.0f, this.rotBase[1] + dy / len * 16.0f};
        this.showSides = Math.min(ScreenGizmo.dist(this.corner[0], this.corner[1]), ScreenGizmo.dist(this.corner[1], this.corner[2])) > 34.0f;
        this.visible = true;
        return true;
    }

    @Nullable
    private float[] gui(double lx, double ly) {
        double[] m = ScreenGizmo.model(lx, ly, this.cx, this.cy, this.rot);
        return WorldProjector.toGui(this.origin.m_82549_(this.ex.m_82490_(m[0] / 16.0)).m_82549_(this.ey.m_82490_(m[1] / 16.0)));
    }

    private static double[] model(double lx, double ly, double ccx, double ccy, double deg) {
        double a = Math.toRadians(deg);
        double c = Math.cos(a);
        double s = Math.sin(a);
        return new double[]{ccx + lx * c - ly * s, ccy + lx * s + ly * c};
    }

    private static double[] local(double mx, double my, double ccx, double ccy, double deg) {
        double a = Math.toRadians(-deg);
        double c = Math.cos(a);
        double s = Math.sin(a);
        double dx = mx - ccx;
        double dy = my - ccy;
        return new double[]{dx * c - dy * s, dx * s + dy * c};
    }

    @Nullable
    private double[] modelHit(double mx, double my) {
        Vec3[] ray = WorldProjector.ray(mx, my);
        if (ray == null) {
            return null;
        }
        double denom = ray[1].m_82526_(this.normal);
        if (Math.abs(denom) < 1.0E-4) {
            return null;
        }
        double t = this.origin.m_82546_(ray[0]).m_82526_(this.normal) / denom;
        if (!(t > 0.0) || t > 1024.0) {
            return null;
        }
        Vec3 h = ray[0].m_82549_(ray[1].m_82490_(t)).m_82546_(this.origin);
        return new double[]{h.m_82526_(this.ex) * 16.0, h.m_82526_(this.ey) * 16.0};
    }

    Part hit(double mx, double my) {
        double d;
        int i;
        if (!this.visible) {
            return Part.NONE;
        }
        Part best = Part.NONE;
        double bestD = 6.5;
        for (i = 0; i < 4; ++i) {
            d = ScreenGizmo.dist(this.corner[i], mx, my);
            if (!(d < bestD)) continue;
            bestD = d;
            best = CORNERS[i];
        }
        if (best != Part.NONE) {
            return best;
        }
        if (ScreenGizmo.dist(this.rotKnob, mx, my) < 6.5) {
            return Part.ROTATE;
        }
        bestD = Double.MAX_VALUE;
        for (i = 0; i < 4; ++i) {
            boolean grab;
            d = ScreenGizmo.segment(this.corner[i], this.corner[(i + 1) % 4], mx, my);
            boolean bl = grab = d < 4.0 || this.showSides && ScreenGizmo.dist(this.side[i], mx, my) < 6.5;
            if (!grab || !(d < bestD)) continue;
            bestD = d;
            best = SIDES[i];
        }
        if (best != Part.NONE) {
            return best;
        }
        return this.inside(mx, my) ? Part.MOVE : Part.NONE;
    }

    boolean begin(Part p, double mx, double my) {
        if (p == Part.NONE || !this.visible) {
            return false;
        }
        double[] h = this.modelHit(mx, my);
        if (h == null) {
            return false;
        }
        this.active = p;
        this.sCx = this.cx;
        this.sCy = this.cy;
        this.sHw = this.hw;
        this.sHh = this.hh;
        this.sRot = this.rot;
        this.sHit = h;
        this.sLocal = ScreenGizmo.local(h[0], h[1], this.cx, this.cy, this.rot);
        return true;
    }

    void end() {
        this.active = Part.NONE;
    }

    boolean drag(double mx, double my, ScreenSettings s, boolean lock, boolean shift, boolean alt) {
        if (this.active == Part.NONE) {
            return false;
        }
        double[] h = this.modelHit(mx, my);
        if (h == null) {
            return false;
        }
        switch (this.active) {
            case MOVE: {
                double dx = h[0] - this.sHit[0];
                double dy = h[1] - this.sHit[1];
                if (shift) {
                    if (Math.abs(dx) >= Math.abs(dy)) {
                        dy = 0.0;
                    } else {
                        dx = 0.0;
                    }
                }
                s.offsetX = (float)Mth.m_14008_((double)((double)Math.round((this.sCx + dx - 8.0) / 16.0 * 16.0) / 16.0), (double)-32.0, (double)32.0);
                s.offsetY = (float)Mth.m_14008_((double)((double)Math.round((this.sCy + dy - 8.0) / 16.0 * 16.0) / 16.0), (double)-32.0, (double)32.0);
                break;
            }
            case ROTATE: {
                double straight;
                double a0 = Math.atan2(this.sHit[1] - this.sCy, this.sHit[0] - this.sCx);
                double a1 = Math.atan2(h[1] - this.sCy, h[0] - this.sCx);
                double deg = this.sRot + Math.toDegrees(a1 - a0);
                if (shift) {
                    deg = (double)Math.round(deg / 15.0) * 15.0;
                } else if (Math.abs((deg = (double)Math.round(deg)) - (straight = (double)Math.round(deg / 90.0) * 90.0)) <= 3.0) {
                    deg = straight;
                }
                float r = Mth.m_14177_((float)((float)deg));
                s.rotation = this.fromBack ? -r : r;
                break;
            }
            default: {
                this.resize(h, s, lock != shift, alt);
            }
        }
        return true;
    }

    private void resize(double[] h, ScreenSettings s, boolean proportional, boolean fromCenter) {
        Part p = this.active;
        double[] l = ScreenGizmo.local(h[0], h[1], this.sCx, this.sCy, this.sRot);
        double dlx = l[0] - this.sLocal[0];
        double dly = l[1] - this.sLocal[1];
        double w0 = this.sHw * 2.0;
        double h0 = this.sHh * 2.0;
        double ax = fromCenter ? 0.0 : (double)(-p.sx) * this.sHw;
        double ay = fromCenter ? 0.0 : (double)(-p.sy) * this.sHh;
        double qx = (double)p.sx * this.sHw + dlx;
        double qy = (double)p.sy * this.sHh + dly;
        double w = w0;
        double hgt = h0;
        if (p.sx != 0) {
            double d = w = fromCenter ? (double)(2 * p.sx) * qx : (double)p.sx * (qx - ax);
        }
        if (p.sy != 0) {
            double d = hgt = fromCenter ? (double)(2 * p.sy) * qy : (double)p.sy * (qy - ay);
        }
        if (proportional) {
            double k;
            if (p.corner()) {
                double ux = fromCenter ? this.sHw : w0;
                double uy = fromCenter ? this.sHh : h0;
                double vx = fromCenter ? (double)p.sx * qx : (double)p.sx * (qx - ax);
                double vy = fromCenter ? (double)p.sy * qy : (double)p.sy * (qy - ay);
                k = (vx * ux + vy * uy) / (ux * ux + uy * uy);
            } else {
                k = p.sx != 0 ? w / w0 : hgt / h0;
            }
            double kMin = Math.max(4.0 / w0, 4.0 / h0);
            double kMax = Math.min(512.0 / w0, 512.0 / h0);
            k = Mth.m_14008_((double)k, (double)kMin, (double)kMax);
            w = w0 * k;
            hgt = h0 * k;
        } else {
            w = Mth.m_14008_((double)w, (double)4.0, (double)512.0);
            hgt = Mth.m_14008_((double)hgt, (double)4.0, (double)512.0);
        }
        w = Math.max(4.0f, (float)Math.round(w));
        hgt = Math.max(4.0f, (float)Math.round(hgt));
        double ncx = fromCenter || p.sx == 0 ? 0.0 : ax + (double)p.sx * w / 2.0;
        double ncy = fromCenter || p.sy == 0 ? 0.0 : ay + (double)p.sy * hgt / 2.0;
        double[] c = ScreenGizmo.model(ncx, ncy, this.sCx, this.sCy, this.sRot);
        s.width = (float)(w / 16.0);
        s.height = (float)(hgt / 16.0);
        s.offsetX = (float)Mth.m_14008_((double)((double)Math.round((c[0] - 8.0) / 16.0 * 32.0) / 32.0), (double)-32.0, (double)32.0);
        s.offsetY = (float)Mth.m_14008_((double)((double)Math.round((c[1] - 8.0) / 16.0 * 32.0) / 32.0), (double)-32.0, (double)32.0);
    }

    Cursor cursor(Part p) {
        if (p == Part.MOVE) {
            return Cursor.MOVE;
        }
        if (p == Part.ROTATE) {
            return Cursor.ROTATE;
        }
        if (!p.resize() || !this.visible) {
            return Cursor.ARROW;
        }
        float[] at = p.corner() ? this.corner[ScreenGizmo.indexOf(CORNERS, p)] : this.side[ScreenGizmo.indexOf(SIDES, p)];
        float dx = at[0] - this.center[0];
        float dy = at[1] - this.center[1];
        if (p.corner()) {
            return dx * dy > 0.0f ? Cursor.NWSE : Cursor.NESW;
        }
        return Math.abs(dx) >= Math.abs(dy) ? Cursor.H_RESIZE : Cursor.V_RESIZE;
    }

    private static int indexOf(Part[] arr, Part p) {
        for (int i = 0; i < arr.length; ++i) {
            if (arr[i] != p) continue;
            return i;
        }
        return 0;
    }

    float guiMinSide() {
        if (!this.visible) {
            return 0.0f;
        }
        return Math.min(ScreenGizmo.dist(this.corner[0], this.corner[1]), ScreenGizmo.dist(this.corner[1], this.corner[2]));
    }

    float[] readoutAnchor() {
        float maxY = -3.4028235E38f;
        for (float[] c : this.corner) {
            maxY = Math.max(maxY, c[1]);
        }
        return new float[]{this.center[0], maxY};
    }

    void draw(GuiGraphics g, Part hover, float alpha) {
        float[] b;
        int i;
        boolean moving;
        if (!this.visible || alpha < 0.02f) {
            return;
        }
        int accent = UiTheme.accent;
        Part lit = this.active != Part.NONE ? this.active : hover;
        boolean bl = moving = lit == Part.MOVE;
        if (moving) {
            float[] pts = new float[8];
            for (int i2 = 0; i2 < 4; ++i2) {
                pts[i2 * 2] = this.corner[i2][0];
                pts[i2 * 2 + 1] = this.corner[i2][1];
            }
            Draw.convex(g, pts, Draw.alpha(accent, 0.14f * alpha));
        }
        for (i = 0; i < 4; ++i) {
            float[] a = this.corner[i];
            b = this.corner[(i + 1) % 4];
            Draw.line(g, a[0], a[1], b[0], b[1], 3.0f, Draw.alpha(0x55000000, alpha));
        }
        for (i = 0; i < 4; ++i) {
            float[] a = this.corner[i];
            b = this.corner[(i + 1) % 4];
            boolean on = lit == SIDES[i] || moving;
            Draw.line(g, a[0], a[1], b[0], b[1], on ? 1.6f : 1.1f, Draw.alpha(on ? accent : -419430401, alpha));
        }
        Draw.line(g, this.rotBase[0], this.rotBase[1], this.rotKnob[0], this.rotKnob[1], 2.6f, Draw.alpha(0x55000000, alpha));
        Draw.line(g, this.rotBase[0], this.rotBase[1], this.rotKnob[0], this.rotKnob[1], 1.1f, Draw.alpha(-419430401, alpha));
        ScreenGizmo.knob(g, this.rotKnob, lit == Part.ROTATE, true, alpha);
        if (this.showSides) {
            for (i = 0; i < 4; ++i) {
                ScreenGizmo.knob(g, this.side[i], lit == SIDES[i], false, alpha);
            }
        }
        for (i = 0; i < 4; ++i) {
            ScreenGizmo.knob(g, this.corner[i], lit == CORNERS[i], false, alpha);
        }
    }

    private static void knob(GuiGraphics g, float[] at, boolean on, boolean round, float alpha) {
        int fill;
        float r = on ? 4.2f : 3.2f;
        int n = fill = on ? UiTheme.accent : -1;
        if (round) {
            Draw.disc(g, at[0], at[1] + 0.5f, r + 1.6f, Draw.alpha(0x66000000, alpha));
            Draw.disc(g, at[0], at[1], r + 0.9f, Draw.alpha(on ? -1 : -15065822, alpha));
            Draw.disc(g, at[0], at[1], r, Draw.alpha(fill, alpha));
        } else {
            Draw.round(g, at[0] - r - 1.6f, at[1] - r - 1.1f, (r + 1.6f) * 2.0f, (r + 1.6f) * 2.0f, 2.2f, Draw.alpha(0x66000000, alpha));
            Draw.round(g, at[0] - r - 0.9f, at[1] - r - 0.9f, (r + 0.9f) * 2.0f, (r + 0.9f) * 2.0f, 1.8f, Draw.alpha(on ? -1 : -15065822, alpha));
            Draw.round(g, at[0] - r, at[1] - r, r * 2.0f, r * 2.0f, 1.2f, Draw.alpha(fill, alpha));
        }
    }

    private static double dist(float[] p, double x, double y) {
        return Math.hypot((double)p[0] - x, (double)p[1] - y);
    }

    private static float dist(float[] a, float[] b) {
        return (float)Math.hypot(a[0] - b[0], a[1] - b[1]);
    }

    private static double segment(float[] a, float[] b, double x, double y) {
        double vx = b[0] - a[0];
        double vy = b[1] - a[1];
        double len2 = vx * vx + vy * vy;
        if (len2 < 1.0E-6) {
            return ScreenGizmo.dist(a, x, y);
        }
        double t = Mth.m_14008_((double)(((x - (double)a[0]) * vx + (y - (double)a[1]) * vy) / len2), (double)0.0, (double)1.0);
        return Math.hypot((double)a[0] + vx * t - x, (double)a[1] + vy * t - y);
    }

    private boolean inside(double x, double y) {
        int sign = 0;
        for (int i = 0; i < 4; ++i) {
            int sg;
            float[] b = this.corner[(i + 1) % 4];
            float[] a = this.corner[i];
            double cross = (double)(b[0] - a[0]) * (y - (double)a[1]) - (double)(b[1] - a[1]) * (x - (double)a[0]);
            int n = cross > 0.0 ? 1 : (sg = cross < 0.0 ? -1 : 0);
            if (sg == 0) continue;
            if (sign == 0) {
                sign = sg;
                continue;
            }
            if (sg == sign) continue;
            return false;
        }
        return true;
    }

    float[] guiOf(Part p) {
        if (p == Part.MOVE) {
            return (float[])this.center.clone();
        }
        if (p == Part.ROTATE) {
            return (float[])this.rotKnob.clone();
        }
        return p.corner() ? (float[])this.corner[ScreenGizmo.indexOf(CORNERS, p)].clone() : (float[])this.side[ScreenGizmo.indexOf(SIDES, p)].clone();
    }

    static enum Part {
        NONE(0, 0),
        MOVE(0, 0),
        ROTATE(0, 0),
        CORNER_PP(1, 1),
        CORNER_NP(-1, 1),
        CORNER_NN(-1, -1),
        CORNER_PN(1, -1),
        EDGE_PX(1, 0),
        EDGE_PY(0, 1),
        EDGE_NX(-1, 0),
        EDGE_NY(0, -1);

        final int sx;
        final int sy;

        private Part(int sx, int sy) {
            this.sx = sx;
            this.sy = sy;
        }

        boolean resize() {
            return this.sx != 0 || this.sy != 0;
        }

        boolean corner() {
            return this.sx != 0 && this.sy != 0;
        }
    }

    static enum Cursor {
        ARROW,
        MOVE,
        ROTATE,
        H_RESIZE,
        V_RESIZE,
        NWSE,
        NESW;

    }
}

