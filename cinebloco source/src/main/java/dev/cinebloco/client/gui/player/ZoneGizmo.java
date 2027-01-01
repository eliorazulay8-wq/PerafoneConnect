/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  javax.annotation.Nullable
 *  net.minecraft.client.gui.GuiGraphics
 *  net.minecraft.util.Mth
 *  net.minecraft.world.phys.Vec3
 */
package dev.cinebloco.client.gui.player;

import dev.cinebloco.client.gui.Cursors;
import dev.cinebloco.client.gui.Draw;
import dev.cinebloco.client.gui.UiTheme;
import dev.cinebloco.client.render.WorldProjector;
import dev.cinebloco.screen.SoundZone;
import java.util.Arrays;
import javax.annotation.Nullable;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;

final class ZoneGizmo {
    static final Part[] FACES = new Part[]{Part.PX, Part.NX, Part.PY, Part.NY, Part.PZ, Part.NZ};
    static final int COLOR_X = -1750963;
    static final int COLOR_Y = -12146856;
    static final int COLOR_Z = -12682246;
    private static final float FOOT = 3.5f;
    private static final float STEM = 9.0f;
    private static final float HEAD = 7.5f;
    private static final float HEAD_W = 4.8f;
    private static final float HIT = 6.5f;
    private static final int RING_N = 72;
    private static final int RIM_N = 64;
    private static final int[][] EDGES = new int[][]{{0, 1, 0}, {2, 3, 0}, {4, 5, 0}, {6, 7, 0}, {0, 2, 1}, {1, 3, 1}, {4, 6, 1}, {5, 7, 1}, {0, 4, 2}, {1, 5, 2}, {2, 6, 2}, {3, 7, 2}};
    private Tool tool = Tool.STRETCH;
    private Vec3 center = Vec3.f_82478_;
    private final float[][] foot = new float[6][];
    private final float[][] dir = new float[6][];
    private final boolean[] back = new boolean[6];
    private final boolean[] faceFront = new boolean[6];
    private final double[] depth = new double[6];
    private final float[][] corner = new float[8][];
    private final boolean[] cornerFront = new boolean[8];
    private final boolean[] edgeFront = new boolean[12];
    @Nullable
    private float[] rimA;
    @Nullable
    private float[] rimB;
    private final float[][] ring = new float[3][];
    private final boolean[][] ringFront = new boolean[3][];
    @Nullable
    private float[] moveAt;
    @Nullable
    private float[] liftAt;
    @Nullable
    private float[] avoid;
    private boolean visible;
    private Grab active = Grab.NONE;
    private SoundZone start = new SoundZone();
    private Vec3 startCenter = Vec3.f_82478_;
    private Vec3 axisPoint = Vec3.f_82478_;
    private Vec3 axisDir = Vec3.f_82478_;
    private Vec3 planeHit = Vec3.f_82478_;
    private Vec3 planePoint = Vec3.f_82478_;
    private Vec3 planeNormal = Vec3.f_82478_;
    private Vec3 planeU = Vec3.f_82478_;
    private Vec3 planeV = Vec3.f_82478_;
    private double startT;
    private double mx0;
    private double my0;
    private double startAngle;
    private double startRadius;
    private boolean linear;
    private float sdx;
    private float sdy = -1.0f;
    private float pxPerBlock;
    private Part faceA = Part.NONE;
    private Part faceB = Part.NONE;
    private float[] va = new float[2];
    private float[] vb = new float[2];
    private double swept;
    private static final float[][] MOVE_TRIES = new float[][]{{0.0f, 0.0f}, {0.0f, 18.0f}, {18.0f, 0.0f}, {-18.0f, 0.0f}, {0.0f, -18.0f}, {18.0f, 18.0f}, {-18.0f, 18.0f}, {18.0f, -18.0f}, {-18.0f, -18.0f}, {0.0f, 32.0f}, {32.0f, 0.0f}, {-32.0f, 0.0f}};
    private static final float[][] LIFT_TRIES = new float[][]{{17.0f, 0.0f}, {-17.0f, 0.0f}, {0.0f, -22.0f}, {0.0f, 22.0f}, {15.0f, -16.0f}, {-15.0f, -16.0f}, {15.0f, 16.0f}, {-15.0f, 16.0f}};

    ZoneGizmo() {
    }

    Grab active() {
        return this.active;
    }

    boolean visible() {
        return this.visible;
    }

    Tool tool() {
        return this.tool;
    }

    static int color(Part p) {
        if (p == Part.MOVE_Y) {
            return -12146856;
        }
        if (p.face() || p.ring()) {
            return ZoneGizmo.axisColor(p.axis);
        }
        return -1;
    }

    static int axisColor(int axis) {
        return axis == 0 ? -1750963 : (axis == 1 ? -12146856 : -12682246);
    }

    static float size(SoundZone z, int a) {
        return a == 0 ? z.sx : (a == 1 ? z.sy : z.sz);
    }

    private static Vec3 v(double[] d) {
        return new Vec3(d[0], d[1], d[2]);
    }

    private static Vec3 handle(Vec3 c, SoundZone z, Part p) {
        return c.m_82549_(ZoneGizmo.v(z.axis(p.axis)).m_82490_((double)((float)p.sign * ZoneGizmo.size(z, p.axis)) / 2.0));
    }

    private static Vec3 cornerWorld(Vec3 c, SoundZone z, int i) {
        double[] w = z.toWorld((double)((float)((i & 1) == 0 ? -1 : 1) * z.sx) / 2.0, (double)((float)((i & 2) == 0 ? -1 : 1) * z.sy) / 2.0, (double)((float)((i & 4) == 0 ? -1 : 1) * z.sz) / 2.0);
        return c.m_82520_(w[0], w[1], w[2]);
    }

    private static int bitSign(int corner, int axis) {
        return (corner & 1 << axis) == 0 ? -1 : 1;
    }

    boolean layout(Vec3 worldCenter, SoundZone z, Vec3 eye, Vec3 look, @Nullable float[] avoid, Tool tool) {
        float[] liftFrom;
        double dc;
        Vec3 toC;
        this.center = worldCenter;
        this.tool = tool;
        this.avoid = avoid;
        this.visible = false;
        if (!WorldProjector.ready()) {
            return false;
        }
        boolean stretch = tool == Tool.STRETCH;
        for (int i = 0; i < 6; ++i) {
            float dy;
            float dx;
            float len;
            Part p = FACES[i];
            this.foot[i] = null;
            Vec3 ax = ZoneGizmo.v(z.axis(p.axis)).m_82490_((double)p.sign);
            Vec3 h = ZoneGizmo.handle(worldCenter, z, p);
            Vec3 toH = h.m_82546_(eye);
            double dist = toH.m_82553_();
            boolean bl = this.faceFront[i] = dist > 1.0E-6 && ax.m_82526_(toH) < 0.0;
            if (!stretch || dist < 0.5 || Math.abs(ax.m_82526_(toH) / dist) > 0.94 || Math.abs(ax.m_82526_(look)) > 0.96) continue;
            float[] a = WorldProjector.toGui(h);
            float[] b = WorldProjector.toGui(h.m_82549_(ax));
            if (a == null || b == null || (len = (float)Math.hypot(dx = b[0] - a[0], dy = b[1] - a[1])) < 0.8f) continue;
            this.foot[i] = a;
            this.dir[i] = new float[]{dx / len, dy / len};
            this.back[i] = !this.faceFront[i];
            this.depth[i] = dist;
        }
        boolean box = z.shape == SoundZone.Shape.CAIXA;
        for (int i = 0; i < 8; ++i) {
            this.corner[i] = stretch && box ? WorldProjector.toGui(ZoneGizmo.cornerWorld(worldCenter, z, i)) : null;
            this.cornerFront[i] = false;
            for (int a = 0; a < 3; ++a) {
                if (!this.faceFront[ZoneGizmo.indexOf(Part.face(a, ZoneGizmo.bitSign(i, a)))]) continue;
                this.cornerFront[i] = true;
            }
        }
        for (int e = 0; e < 12; ++e) {
            int c = EDGES[e][2];
            int i = EDGES[e][0];
            int a = (c + 1) % 3;
            int b = (c + 2) % 3;
            this.edgeFront[e] = this.faceFront[ZoneGizmo.indexOf(Part.face(a, ZoneGizmo.bitSign(i, a)))] || this.faceFront[ZoneGizmo.indexOf(Part.face(b, ZoneGizmo.bitSign(i, b)))];
        }
        this.rimB = null;
        this.rimA = null;
        if (stretch && !box) {
            if (z.shape == SoundZone.Shape.ESFERA) {
                this.rimA = ZoneGizmo.ellipse(worldCenter, z, 0.0, 64);
            } else {
                this.rimA = ZoneGizmo.ellipse(worldCenter, z, (double)z.sy / 2.0, 64);
                this.rimB = ZoneGizmo.ellipse(worldCenter, z, (double)(-z.sy) / 2.0, 64);
            }
        }
        for (int k = 0; k < 3; ++k) {
            this.ring[k] = null;
        }
        if (!stretch) {
            double r = ZoneGizmo.ringRadius(z);
            for (int k = 0; k < 3; ++k) {
                Vec3[] uv = ZoneGizmo.ringBasis(z, ZoneGizmo.ringPart(k));
                float[] pts = new float[144];
                boolean[] front = new boolean[72];
                boolean ok = true;
                for (int j = 0; j < 72 && ok; ++j) {
                    double a = Math.PI * 2 * (double)j / 72.0;
                    Vec3 p = worldCenter.m_82549_(uv[0].m_82490_(Math.cos(a) * r)).m_82549_(uv[1].m_82490_(Math.sin(a) * r));
                    float[] gp = WorldProjector.toGui(p);
                    if (gp == null) {
                        ok = false;
                        continue;
                    }
                    pts[2 * j] = gp[0];
                    pts[2 * j + 1] = gp[1];
                    front[j] = p.m_82546_(worldCenter).m_82526_(eye.m_82546_(worldCenter)) >= 0.0;
                }
                if (!ok) continue;
                this.ring[k] = pts;
                this.ringFront[k] = front;
            }
        }
        boolean moveOk = Math.abs(toC.f_82480_ / (dc = Math.max(1.0E-6, (toC = worldCenter.m_82546_(eye)).m_82553_()))) > 0.14;
        boolean liftOk = Math.abs(toC.f_82480_ / dc) < 0.95 && Math.abs(look.f_82480_) < 0.96;
        float[] c = WorldProjector.toGui(worldCenter);
        this.moveAt = c == null || !moveOk ? null : this.freeSpot(c, MOVE_TRIES, null, 12.0f);
        float[] fArray = liftFrom = this.moveAt != null ? this.moveAt : c;
        this.liftAt = liftFrom == null || !liftOk ? null : this.freeSpot(liftFrom, this.moveAt != null ? LIFT_TRIES : MOVE_TRIES, this.moveAt, 11.0f);
        this.visible = true;
        return true;
    }

    private static int indexOf(Part p) {
        for (int i = 0; i < 6; ++i) {
            if (FACES[i] != p) continue;
            return i;
        }
        return 0;
    }

    @Nullable
    private static float[] ellipse(Vec3 c, SoundZone z, double ly, int n) {
        float[] pts = new float[n * 2];
        for (int j = 0; j < n; ++j) {
            double a = Math.PI * 2 * (double)j / (double)n;
            double[] w = z.toWorld((double)z.sx / 2.0 * Math.cos(a), ly, (double)z.sz / 2.0 * Math.sin(a));
            float[] g = WorldProjector.toGui(c.m_82520_(w[0], w[1], w[2]));
            if (g == null) {
                return null;
            }
            pts[2 * j] = g[0];
            pts[2 * j + 1] = g[1];
        }
        return pts;
    }

    private static Part ringPart(int k) {
        return k == 0 ? Part.ROT_YAW : (k == 1 ? Part.ROT_PITCH : Part.ROT_ROLL);
    }

    private static int ringIndex(Part p) {
        return p == Part.ROT_YAW ? 0 : (p == Part.ROT_PITCH ? 1 : 2);
    }

    private static double ringRadius(SoundZone z) {
        return (double)Math.max(Math.max(z.sx, z.sy), z.sz) / 2.0 * 1.12 + 0.6;
    }

    private static Vec3[] ringBasis(SoundZone z, Part p) {
        double y = Math.toRadians(z.yaw);
        double pt = Math.toRadians(z.pitch);
        Vec3 ex = new Vec3(Math.cos(y), 0.0, -Math.sin(y));
        Vec3 ey = new Vec3(0.0, 1.0, 0.0);
        Vec3 ez = new Vec3(Math.sin(y), 0.0, Math.cos(y));
        if (p == Part.ROT_YAW) {
            return new Vec3[]{new Vec3(0.0, 0.0, 1.0), new Vec3(1.0, 0.0, 0.0), ey};
        }
        if (p == Part.ROT_PITCH) {
            return new Vec3[]{ey, ez, ex};
        }
        Vec3 ey2 = ey.m_82490_(Math.cos(pt)).m_82549_(ez.m_82490_(Math.sin(pt)));
        Vec3 ez2 = ey.m_82490_(-Math.sin(pt)).m_82549_(ez.m_82490_(Math.cos(pt)));
        return new Vec3[]{ex, ey2, ez2};
    }

    private float[] freeSpot(float[] from, float[][] tries, @Nullable float[] also, float clear) {
        for (float[] t : tries) {
            int i;
            float x = from[0] + t[0];
            float y = from[1] + t[1];
            boolean ok = (also == null || Math.hypot(also[0] - x, also[1] - y) >= (double)(clear + 4.0f)) && (this.avoid == null || Math.hypot(this.avoid[0] - x, this.avoid[1] - y) >= (double)(clear + 8.0f));
            for (i = 0; i < 6 && ok; ++i) {
                if (this.foot[i] == null || !(ZoneGizmo.segDist(x, y, this.foot[i], this.tip(i, 1.0f)) < (double)clear)) continue;
                ok = false;
            }
            for (i = 0; i < 8 && ok; ++i) {
                if (this.corner[i] == null || !this.cornerFront[i] || !(Math.hypot(this.corner[i][0] - x, this.corner[i][1] - y) < (double)clear)) continue;
                ok = false;
            }
            if (!ok) continue;
            return new float[]{x, y};
        }
        return new float[]{from[0] + tries[0][0], from[1] + tries[0][1]};
    }

    private float[] tip(int i, float k) {
        float t = 20.0f * k;
        return new float[]{this.foot[i][0] + this.dir[i][0] * t, this.foot[i][1] + this.dir[i][1] * t};
    }

    private static double segDist(double px, double py, float[] a, float[] b) {
        return ZoneGizmo.segDist(px, py, a[0], a[1], b[0], b[1]);
    }

    private static double segDist(double px, double py, float ax, float ay, float bx, float by) {
        double dx = bx - ax;
        double dy = by - ay;
        double l2 = dx * dx + dy * dy;
        double t = l2 < 1.0E-6 ? 0.0 : Mth.m_14008_((double)(((px - (double)ax) * dx + (py - (double)ay) * dy) / l2), (double)0.0, (double)1.0);
        return Math.hypot(px - ((double)ax + dx * t), py - ((double)ay + dy * t));
    }

    @Nullable
    float[] guiOf(Part p) {
        if (p == Part.MOVE) {
            return this.moveAt == null ? null : (float[])this.moveAt.clone();
        }
        if (p == Part.MOVE_Y) {
            return this.liftAt == null ? null : (float[])this.liftAt.clone();
        }
        for (int i = 0; i < 6; ++i) {
            if (FACES[i] != p) continue;
            return this.foot[i] == null ? null : (float[])this.foot[i].clone();
        }
        return null;
    }

    @Nullable
    float[] guiOf(Grab g) {
        if (g.is(Part.CORNER)) {
            return this.corner[g.index()] == null ? null : (float[])this.corner[g.index()].clone();
        }
        if (g.is(Part.EDGE)) {
            float[] fArray;
            float[] a = this.corner[EDGES[g.index()][0]];
            float[] b = this.corner[EDGES[g.index()][1]];
            if (a == null || b == null) {
                fArray = null;
            } else {
                float[] fArray2 = new float[2];
                fArray2[0] = (a[0] + b[0]) / 2.0f;
                fArray = fArray2;
                fArray2[1] = (a[1] + b[1]) / 2.0f;
            }
            return fArray;
        }
        if (g.part().ring()) {
            float[] fArray;
            int k = ZoneGizmo.ringIndex(g.part());
            float[] r = this.ring[k];
            if (r == null) {
                return null;
            }
            int best = -1;
            for (int j = 0; j < 72; ++j) {
                if (!this.ringFront[k][j] || best >= 0 && !(r[2 * j + 1] > r[2 * best + 1])) continue;
                best = j;
            }
            if (best < 0) {
                fArray = null;
            } else {
                float[] fArray3 = new float[2];
                fArray3[0] = r[2 * best];
                fArray = fArray3;
                fArray3[1] = r[2 * best + 1];
            }
            return fArray;
        }
        return this.guiOf(g.part());
    }

    @Nullable
    float[] dirOf(Part p) {
        float[] fArray;
        for (int i = 0; i < 6; ++i) {
            if (FACES[i] != p) continue;
            return this.foot[i] == null ? null : (float[])this.dir[i].clone();
        }
        if (p == Part.MOVE_Y) {
            float[] fArray2 = new float[2];
            fArray2[0] = 0.0f;
            fArray = fArray2;
            fArray2[1] = -1.0f;
        } else {
            fArray = null;
        }
        return fArray;
    }

    @Nullable
    float[] outward(Grab g) {
        float[] at = this.guiOf(g);
        float[] c = WorldProjector.toGui(this.center);
        if (at == null || c == null) {
            return null;
        }
        double dx = at[0] - c[0];
        double dy = at[1] - c[1];
        double len = Math.max(0.001, Math.hypot(dx, dy));
        return new float[]{(float)(dx / len), (float)(dy / len)};
    }

    Grab hit(double mx, double my) {
        double d;
        if (!this.visible) {
            return Grab.NONE;
        }
        for (int i = 0; i < 8; ++i) {
            if (this.corner[i] == null || !this.cornerFront[i] || !(Math.hypot((double)this.corner[i][0] - mx, (double)this.corner[i][1] - my) <= 6.5)) continue;
            return new Grab(Part.CORNER, i);
        }
        Grab best = Grab.NONE;
        double bestD = 6.5;
        if (this.liftAt != null && Math.abs(mx - (double)this.liftAt[0]) <= 7.0 && Math.abs(my - (double)this.liftAt[1]) <= 12.0) {
            best = new Grab(Part.MOVE_Y, -1);
            bestD = Math.abs(mx - (double)this.liftAt[0]) * 0.5;
        }
        if (this.moveAt != null && (d = Math.hypot((double)this.moveAt[0] - mx, (double)this.moveAt[1] - my)) < 9.5 && (best.is(Part.NONE) || d < bestD)) {
            best = new Grab(Part.MOVE, -1);
            bestD = d;
        }
        if (!best.is(Part.NONE)) {
            return best;
        }
        for (int i = 0; i < 6; ++i) {
            if (this.foot[i] == null) continue;
            double d2 = ZoneGizmo.segDist(mx, my, this.foot[i], this.tip(i, 1.0f));
            if (this.back[i]) {
                d2 += 1.5;
            }
            if (!(d2 < bestD)) continue;
            bestD = d2;
            best = new Grab(FACES[i], -1);
        }
        if (!best.is(Part.NONE)) {
            return best;
        }
        double edgeBest = 4.8;
        for (int e = 0; e < 12; ++e) {
            double d3;
            float[] a = this.corner[EDGES[e][0]];
            float[] b = this.corner[EDGES[e][1]];
            if (a == null || b == null || !this.edgeFront[e] || !((d3 = ZoneGizmo.segDist(mx, my, a, b)) < edgeBest)) continue;
            edgeBest = d3;
            best = new Grab(Part.EDGE, e);
        }
        double rimBest = 5.0;
        float[][] rims = new float[][]{this.rimA, this.rimB};
        for (int k = 0; k < 2; ++k) {
            float[] r = rims[k];
            if (r == null) continue;
            for (int j = 0; j < 64; ++j) {
                int n = (j + 1) % 64;
                double d4 = ZoneGizmo.segDist(mx, my, r[2 * j], r[2 * j + 1], r[2 * n], r[2 * n + 1]);
                if (!(d4 < rimBest)) continue;
                rimBest = d4;
                best = new Grab(Part.RIM, k);
            }
        }
        double ringBest = 6.0;
        for (int k = 0; k < 3; ++k) {
            float[] r = this.ring[k];
            if (r == null) continue;
            for (int j = 0; j < 72; ++j) {
                int n = (j + 1) % 72;
                double d5 = ZoneGizmo.segDist(mx, my, r[2 * j], r[2 * j + 1], r[2 * n], r[2 * n + 1]) + (this.ringFront[k][j] ? 0.0 : 2.5);
                if (!(d5 < ringBest)) continue;
                ringBest = d5;
                best = new Grab(ZoneGizmo.ringPart(k), -1);
            }
        }
        return best;
    }

    Cursors.Shape cursor(Grab g) {
        Part p = g.part();
        if (p == Part.MOVE) {
            return Cursors.Shape.MOVE;
        }
        if (p == Part.MOVE_Y) {
            return Cursors.Shape.V_RESIZE;
        }
        if (p.ring() || p == Part.CORNER || p == Part.EDGE || p == Part.RIM) {
            return Cursors.Shape.HAND;
        }
        float[] d = this.dirOf(p);
        if (d == null) {
            return Cursors.Shape.MOVE;
        }
        return ZoneGizmo.cursorFor(d[0], d[1]);
    }

    static Cursors.Shape cursorFor(float dx, float dy) {
        float ay;
        float ax = Math.abs(dx);
        if (ax > (ay = Math.abs(dy)) * 2.0f) {
            return Cursors.Shape.H_RESIZE;
        }
        if (ay > ax * 2.0f) {
            return Cursors.Shape.V_RESIZE;
        }
        return dx * dy > 0.0f ? Cursors.Shape.NWSE : Cursors.Shape.NESW;
    }

    boolean begin(Grab g, double mx, double my, SoundZone z) {
        Part p = g.part();
        if (p == Part.NONE || !this.visible) {
            return false;
        }
        Vec3[] ray = WorldProjector.ray(mx, my);
        if (ray == null) {
            return false;
        }
        this.start = z.copy();
        this.startCenter = this.center;
        this.mx0 = mx;
        this.my0 = my;
        this.swept = 0.0;
        this.linear = false;
        switch (p) {
            case MOVE: {
                Vec3 h = ZoneGizmo.planeHit(ray, this.center.f_82480_);
                if (h == null) {
                    return false;
                }
                this.planeHit = h;
                break;
            }
            case EDGE: 
            case CORNER: {
                int ci;
                int c;
                if (p == Part.EDGE) {
                    c = EDGES[g.index()][2];
                    ci = EDGES[g.index()][0];
                    this.planePoint = ZoneGizmo.cornerWorld(this.center, z, ci).m_82549_(ZoneGizmo.cornerWorld(this.center, z, EDGES[g.index()][1])).m_82490_(0.5);
                } else {
                    ci = g.index();
                    c = 0;
                    double bestDot = -1.0;
                    for (int a = 0; a < 3; ++a) {
                        double d = Math.abs(ZoneGizmo.v(z.axis(a)).m_82526_(ray[1]));
                        if (!(d > bestDot)) continue;
                        bestDot = d;
                        c = a;
                    }
                    this.planePoint = ZoneGizmo.cornerWorld(this.center, z, ci);
                }
                int a = (c + 1) % 3;
                int b = (c + 2) % 3;
                this.faceA = Part.face(a, ZoneGizmo.bitSign(ci, a));
                this.faceB = Part.face(b, ZoneGizmo.bitSign(ci, b));
                this.planeNormal = ZoneGizmo.v(z.axis(c));
                Vec3 h = ZoneGizmo.hitPlane(ray, this.planePoint, this.planeNormal);
                this.linear = h == null || Math.abs(ray[1].m_82526_(this.planeNormal)) < 0.2;
                this.planeHit = h == null ? this.planePoint : h;
                this.va = ZoneGizmo.screenStep(this.planePoint, ZoneGizmo.v(z.axis(a)).m_82490_((double)this.faceA.sign));
                this.vb = ZoneGizmo.screenStep(this.planePoint, ZoneGizmo.v(z.axis(b)).m_82490_((double)this.faceB.sign));
                break;
            }
            case RIM: {
                this.planeNormal = ZoneGizmo.v(z.axis(1));
                this.planePoint = this.center.m_82549_(this.planeNormal.m_82490_(z.shape == SoundZone.Shape.CILINDRO ? (double)((float)(g.index() == 0 ? 1 : -1) * z.sy) / 2.0 : 0.0));
                Vec3 h = ZoneGizmo.hitPlane(ray, this.planePoint, this.planeNormal);
                this.linear = h == null || Math.abs(ray[1].m_82526_(this.planeNormal)) < 0.15;
                float[] c = WorldProjector.toGui(this.planePoint);
                Vec3 vec3 = this.planeHit = c == null ? Vec3.f_82478_ : new Vec3((double)c[0], (double)c[1], 0.0);
                this.startRadius = this.linear || h == null ? (c == null ? 1.0 : Math.max(4.0, Math.hypot(mx - (double)c[0], my - (double)c[1]))) : Math.max(0.25, h.m_82546_(this.planePoint).m_82553_());
                break;
            }
            case ROT_YAW: 
            case ROT_PITCH: 
            case ROT_ROLL: {
                Vec3[] uvn = ZoneGizmo.ringBasis(z, p);
                this.planeU = uvn[0];
                this.planeV = uvn[1];
                this.planeNormal = uvn[2];
                this.planePoint = this.center;
                Vec3 h = ZoneGizmo.hitPlane(ray, this.center, this.planeNormal);
                this.linear = h == null || Math.abs(ray[1].m_82526_(this.planeNormal)) < 0.12;
                this.startAngle = this.linear || h == null ? 0.0 : this.angleOn(h);
                break;
            }
            default: {
                boolean lift = p == Part.MOVE_Y;
                this.axisPoint = lift ? this.center : ZoneGizmo.handle(this.center, z, p);
                this.axisDir = lift ? new Vec3(0.0, 1.0, 0.0) : ZoneGizmo.v(z.axis(p.axis)).m_82490_((double)p.sign);
                float[] a = WorldProjector.toGui(this.axisPoint);
                float[] b = WorldProjector.toGui(this.axisPoint.m_82549_(this.axisDir));
                float dx = a == null || b == null ? 0.0f : b[0] - a[0];
                float dy = a == null || b == null ? 0.0f : b[1] - a[1];
                this.pxPerBlock = (float)Math.hypot(dx, dy);
                if (this.pxPerBlock > 0.5f) {
                    this.sdx = dx / this.pxPerBlock;
                    this.sdy = dy / this.pxPerBlock;
                } else {
                    this.sdx = 0.0f;
                    this.sdy = -1.0f;
                }
                Double t = this.closest(ray);
                this.linear = t == null || Math.abs(this.axisDir.m_82526_(ray[1])) > 0.9;
                this.startT = t == null ? 0.0 : t;
            }
        }
        this.active = g;
        return true;
    }

    void end() {
        this.active = Grab.NONE;
        this.swept = 0.0;
    }

    private double angleOn(Vec3 h) {
        Vec3 d = h.m_82546_(this.center);
        return Math.toDegrees(Math.atan2(d.m_82526_(this.planeV), d.m_82526_(this.planeU)));
    }

    private static float[] screenStep(Vec3 p, Vec3 d) {
        float[] a = WorldProjector.toGui(p);
        float[] b = WorldProjector.toGui(p.m_82549_(d));
        if (a == null || b == null) {
            return new float[]{0.0f, 0.0f};
        }
        return new float[]{b[0] - a[0], b[1] - a[1]};
    }

    @Nullable
    private Double along(double mx, double my) {
        if (this.linear) {
            return ((mx - this.mx0) * (double)this.sdx + (my - this.my0) * (double)this.sdy) / (double)Math.max(this.pxPerBlock, 6.0f);
        }
        Vec3[] ray = WorldProjector.ray(mx, my);
        if (ray == null) {
            return null;
        }
        Double t = this.closest(ray);
        return t == null ? null : Double.valueOf(t - this.startT);
    }

    boolean drag(double mx, double my, SoundZone z, boolean ctrl, boolean alt, boolean shift, double maxRange) {
        Part p = this.active.part();
        if (p == Part.NONE) {
            return false;
        }
        double lim = Math.max(2.0, maxRange);
        switch (p) {
            case MOVE: {
                Vec3[] ray = WorldProjector.ray(mx, my);
                if (ray == null) {
                    return false;
                }
                Vec3 h = ZoneGizmo.planeHit(ray, this.startCenter.f_82480_);
                if (h == null) {
                    return false;
                }
                ZoneGizmo.move(this.start, h.f_82479_ - this.planeHit.f_82479_, 0.0, h.f_82481_ - this.planeHit.f_82481_, lim, z);
                return true;
            }
            case EDGE: 
            case CORNER: {
                double db;
                double da;
                Vec3 h;
                Vec3[] ray = this.linear ? null : WorldProjector.ray(mx, my);
                Vec3 vec3 = h = ray == null ? null : ZoneGizmo.hitPlane(ray, this.planePoint, this.planeNormal);
                if (h != null) {
                    Vec3 d = h.m_82546_(this.planeHit);
                    da = d.m_82526_(ZoneGizmo.v(this.start.axis(this.faceA.axis))) * (double)this.faceA.sign;
                    db = d.m_82526_(ZoneGizmo.v(this.start.axis(this.faceB.axis))) * (double)this.faceB.sign;
                } else {
                    double ux = mx - this.mx0;
                    double uy = my - this.my0;
                    double det = this.va[0] * this.vb[1] - this.va[1] * this.vb[0];
                    if (Math.abs(det) < 4.0) {
                        boolean useA = Math.hypot(this.va[0], this.va[1]) >= Math.hypot(this.vb[0], this.vb[1]);
                        float[] s = useA ? this.va : this.vb;
                        double len2 = Math.max(16.0f, s[0] * s[0] + s[1] * s[1]);
                        double k = (ux * (double)s[0] + uy * (double)s[1]) / len2;
                        da = useA ? k : 0.0;
                        db = useA ? 0.0 : k;
                    } else {
                        da = (ux * (double)this.vb[1] - uy * (double)this.vb[0]) / det;
                        db = ((double)this.va[0] * uy - (double)this.va[1] * ux) / det;
                    }
                }
                SoundZone mid = this.start.copy();
                ZoneGizmo.resize(this.start, this.faceA, da, ctrl, alt, lim, mid);
                ZoneGizmo.resize(mid, this.faceB, db, ctrl, alt, lim, z);
                return true;
            }
            case RIM: {
                double k;
                if (this.linear) {
                    k = Math.hypot(mx - this.planeHit.f_82479_, my - this.planeHit.f_82480_) / this.startRadius;
                } else {
                    Vec3 h;
                    Vec3[] ray = WorldProjector.ray(mx, my);
                    Vec3 vec3 = h = ray == null ? null : ZoneGizmo.hitPlane(ray, this.planePoint, this.planeNormal);
                    if (h == null) {
                        return false;
                    }
                    k = h.m_82546_(this.planePoint).m_82553_() / this.startRadius;
                }
                k = Mth.m_14008_((double)k, (double)0.05, (double)50.0);
                z.sx = (float)Mth.m_14008_((double)ZoneGizmo.snap((double)this.start.sx * k, 0.5), (double)1.0, (double)(lim * 2.0));
                z.sz = (float)Mth.m_14008_((double)ZoneGizmo.snap((double)this.start.sz * k, 0.5), (double)1.0, (double)(lim * 2.0));
                if (this.start.shape == SoundZone.Shape.ESFERA) {
                    z.sy = (float)Mth.m_14008_((double)ZoneGizmo.snap((double)this.start.sy * k, 0.5), (double)1.0, (double)(lim * 2.0));
                }
                return true;
            }
            case ROT_YAW: 
            case ROT_PITCH: 
            case ROT_ROLL: {
                double delta;
                if (this.linear) {
                    delta = (mx - this.mx0) * 0.6;
                } else {
                    Vec3 h;
                    Vec3[] ray = WorldProjector.ray(mx, my);
                    Vec3 vec3 = h = ray == null ? null : ZoneGizmo.hitPlane(ray, this.center, this.planeNormal);
                    if (h == null) {
                        return false;
                    }
                    delta = Mth.m_14175_((double)(this.angleOn(h) - this.startAngle));
                }
                double step = shift ? 1.0 : 15.0;
                this.swept = delta;
                if (p == Part.ROT_YAW) {
                    z.yaw = Mth.m_14177_((float)((float)ZoneGizmo.snap((double)this.start.yaw + delta, step)));
                } else if (p == Part.ROT_PITCH) {
                    z.pitch = (float)Mth.m_14008_((double)ZoneGizmo.snap((double)this.start.pitch + delta, step), (double)-90.0, (double)90.0);
                } else {
                    z.roll = (float)Mth.m_14008_((double)ZoneGizmo.snap((double)this.start.roll + delta, step), (double)-90.0, (double)90.0);
                }
                return true;
            }
        }
        Double d = this.along(mx, my);
        if (d == null) {
            return false;
        }
        if (p == Part.MOVE_Y) {
            ZoneGizmo.move(this.start, 0.0, d, 0.0, lim, z);
        } else {
            ZoneGizmo.resize(this.start, p, d, ctrl, alt, lim, z);
        }
        return true;
    }

    static void resize(SoundZone start, Part p, double delta, boolean ctrl, boolean alt, double lim, SoundZone out) {
        int a = p.axis;
        double s0 = ZoneGizmo.size(start, a);
        double s1 = Mth.m_14008_((double)ZoneGizmo.snap(s0 + (double)(alt ? 2 : 1) * delta, 0.5), (double)1.0, (double)(lim * 2.0));
        double grown = s1 - s0;
        boolean round = !ctrl && (start.shape == SoundZone.Shape.ESFERA || start.shape == SoundZone.Shape.CILINDRO && a != 1);
        out.sx = start.sx;
        out.sy = start.sy;
        out.sz = start.sz;
        ZoneGizmo.setSize(out, a, (float)s1);
        if (round) {
            double k = s1 / Math.max(0.001, s0);
            for (int o = 0; o < 3; ++o) {
                if (o == a || start.shape == SoundZone.Shape.CILINDRO && o == 1) continue;
                ZoneGizmo.setSize(out, o, (float)Mth.m_14008_((double)ZoneGizmo.snap((double)ZoneGizmo.size(start, o) * k, 0.5), (double)1.0, (double)(lim * 2.0)));
            }
        }
        double shift = alt ? 0.0 : (double)p.sign * grown / 2.0;
        double[] ax = start.axis(a);
        out.cx = (float)Mth.m_14008_((double)((double)start.cx + ax[0] * shift), (double)(-lim), (double)lim);
        out.cy = (float)Mth.m_14008_((double)((double)start.cy + ax[1] * shift), (double)(-lim), (double)lim);
        out.cz = (float)Mth.m_14008_((double)((double)start.cz + ax[2] * shift), (double)(-lim), (double)lim);
    }

    static void move(SoundZone start, double dx, double dy, double dz, double lim, SoundZone out) {
        out.cx = (float)Mth.m_14008_((double)((double)start.cx + ZoneGizmo.snap(dx, 0.5)), (double)(-lim), (double)lim);
        out.cy = (float)Mth.m_14008_((double)((double)start.cy + ZoneGizmo.snap(dy, 0.5)), (double)(-lim), (double)lim);
        out.cz = (float)Mth.m_14008_((double)((double)start.cz + ZoneGizmo.snap(dz, 0.5)), (double)(-lim), (double)lim);
    }

    static void setSize(SoundZone z, int a, float v) {
        if (a == 0) {
            z.sx = v;
        } else if (a == 1) {
            z.sy = v;
        } else {
            z.sz = v;
        }
    }

    static double snap(double v, double step) {
        return (double)Math.round(v / step) * step;
    }

    @Nullable
    private static Vec3 planeHit(Vec3[] ray, double y) {
        if (Math.abs(ray[1].f_82480_) < 1.0E-4) {
            return null;
        }
        double t = (y - ray[0].f_82480_) / ray[1].f_82480_;
        if (!(t > 0.0) || t > 512.0) {
            return null;
        }
        return ray[0].m_82549_(ray[1].m_82490_(t));
    }

    @Nullable
    private static Vec3 hitPlane(Vec3[] ray, Vec3 p, Vec3 n) {
        double dn = ray[1].m_82526_(n);
        if (Math.abs(dn) < 1.0E-4) {
            return null;
        }
        double t = p.m_82546_(ray[0]).m_82526_(n) / dn;
        if (!(t > 0.0) || t > 1024.0) {
            return null;
        }
        return ray[0].m_82549_(ray[1].m_82490_(t));
    }

    @Nullable
    private Double closest(Vec3[] ray) {
        Vec3 w0 = this.axisPoint.m_82546_(ray[0]);
        double b = this.axisDir.m_82526_(ray[1]);
        double d = this.axisDir.m_82526_(w0);
        double e = ray[1].m_82526_(w0);
        double denom = 1.0 - b * b;
        if (denom < 1.0E-5) {
            return null;
        }
        return (b * e - d) / denom;
    }

    void draw(GuiGraphics g, Grab hover, float alpha) {
        boolean busy;
        if (!this.visible || alpha < 0.02f) {
            return;
        }
        Grab lit = !this.active.is(Part.NONE) ? this.active : hover;
        boolean bl = busy = !this.active.is(Part.NONE);
        if (this.tool == Tool.ROTATE) {
            this.drawRings(g, lit, busy, alpha);
        } else {
            this.drawFrame(g, lit, busy, alpha);
            Integer[] order = new Integer[]{0, 1, 2, 3, 4, 5};
            Arrays.sort(order, (a, b) -> Double.compare(this.depth[b], this.depth[a]));
            Integer[] integerArray = order;
            int n = integerArray.length;
            for (int i = 0; i < n; ++i) {
                int i2 = integerArray[i];
                if (this.foot[i2] == null) continue;
                Part p = FACES[i2];
                boolean on = lit.is(p);
                float a2 = alpha * (on ? 1.0f : (busy ? 0.22f : (this.back[i2] ? 0.6f : 1.0f)));
                int c = on ? Draw.mix(ZoneGizmo.color(p), -1, 0.3f) : ZoneGizmo.color(p);
                ZoneGizmo.arrow(g, this.foot[i2], this.dir[i2], on ? 1.2f : 1.0f, c, a2);
            }
            for (int i = 0; i < 8; ++i) {
                if (this.corner[i] == null || !this.cornerFront[i]) continue;
                boolean on = lit.is(Part.CORNER) && lit.index() == i;
                ZoneGizmo.knob(g, this.corner[i], on, alpha * (on || !busy ? 1.0f : 0.3f));
            }
        }
        if (this.liftAt != null) {
            boolean on = lit.is(Part.MOVE_Y);
            ZoneGizmo.lift(g, this.liftAt[0], this.liftAt[1], on, alpha * (on || !busy ? 1.0f : 0.22f));
        }
        if (this.moveAt != null) {
            boolean on = lit.is(Part.MOVE);
            ZoneGizmo.puck(g, this.moveAt[0], this.moveAt[1], on, alpha * (on || !busy ? 1.0f : 0.22f));
        }
    }

    private void drawFrame(GuiGraphics g, Grab lit, boolean busy, float alpha) {
        float[] b;
        float[] a;
        int e;
        int acc = UiTheme.accent;
        float dim = busy ? 0.4f : 1.0f;
        for (e = 0; e < 12; ++e) {
            a = this.corner[EDGES[e][0]];
            b = this.corner[EDGES[e][1]];
            if (a == null || b == null || this.edgeFront[e]) continue;
            Draw.dashed(g, a[0], a[1], b[0], b[1], 1.1f, 3.0f, 3.0f, Draw.alpha(0x66FFFFFF, alpha * dim));
        }
        for (e = 0; e < 12; ++e) {
            a = this.corner[EDGES[e][0]];
            b = this.corner[EDGES[e][1]];
            if (a == null || b == null || !this.edgeFront[e]) continue;
            Draw.line(g, a[0], a[1], b[0], b[1], 5.0f, Draw.alpha(0x73000000, alpha * dim));
        }
        for (e = 0; e < 12; ++e) {
            a = this.corner[EDGES[e][0]];
            b = this.corner[EDGES[e][1]];
            if (a == null || b == null || !this.edgeFront[e]) continue;
            boolean on = lit.is(Part.EDGE) && lit.index() == e || lit.is(Part.CORNER) && (EDGES[e][0] == lit.index() || EDGES[e][1] == lit.index());
            Draw.line(g, a[0], a[1], b[0], b[1], on ? 3.0f : 2.2f, Draw.alpha(on ? acc : -218103809, alpha * (on ? 1.0f : dim)));
        }
        float[][] rims = new float[][]{this.rimA, this.rimB};
        for (int k = 0; k < 2; ++k) {
            if (rims[k] == null) continue;
            boolean on = lit.is(Part.RIM) && lit.index() == k;
            Draw.polyline(g, rims[k], true, 5.0f, Draw.alpha(0x66000000, alpha * dim));
            Draw.polyline(g, rims[k], true, on ? 3.0f : 2.2f, Draw.alpha(on ? acc : -419430401, alpha * (on ? 1.0f : dim)));
        }
    }

    private void drawRings(GuiGraphics g, Grab lit, boolean busy, float alpha) {
        for (int k = 0; k < 3; ++k) {
            int n;
            int j;
            float[] r = this.ring[k];
            if (r == null) continue;
            Part p = ZoneGizmo.ringPart(k);
            boolean on = lit.is(p);
            float a = alpha * (on ? 1.0f : (busy ? 0.25f : 1.0f));
            int c = on ? Draw.mix(ZoneGizmo.color(p), -1, 0.3f) : ZoneGizmo.color(p);
            for (j = 0; j < 72; ++j) {
                n = (j + 1) % 72;
                if (this.ringFront[k][j] && this.ringFront[k][n]) continue;
                Draw.line(g, r[2 * j], r[2 * j + 1], r[2 * n], r[2 * n + 1], 1.2f, Draw.alpha(c, a * 0.45f));
            }
            for (j = 0; j < 72; ++j) {
                n = (j + 1) % 72;
                if (!this.ringFront[k][j] || !this.ringFront[k][n]) continue;
                Draw.line(g, r[2 * j], r[2 * j + 1], r[2 * n], r[2 * n + 1], on ? 5.6f : 4.6f, Draw.alpha(0x66000000, a));
            }
            for (j = 0; j < 72; ++j) {
                n = (j + 1) % 72;
                if (!this.ringFront[k][j] || !this.ringFront[k][n]) continue;
                Draw.line(g, r[2 * j], r[2 * j + 1], r[2 * n], r[2 * n + 1], on ? 3.2f : 2.4f, Draw.alpha(c, a));
            }
        }
        if (this.active.part().ring() && !this.linear && Math.abs(this.swept) > 0.5) {
            float[] cg = WorldProjector.toGui(this.center);
            if (cg == null) {
                return;
            }
            double r = ZoneGizmo.ringRadius(this.start) * 0.92;
            int steps = Math.max(2, (int)Math.ceil(Math.abs(this.swept) / 4.0));
            float[] pts = new float[(steps + 1) * 2];
            for (int i = 0; i <= steps; ++i) {
                double ang = Math.toRadians(this.startAngle + this.swept * (double)i / (double)steps);
                float[] q = WorldProjector.toGui(this.center.m_82549_(this.planeU.m_82490_(Math.cos(ang) * r)).m_82549_(this.planeV.m_82490_(Math.sin(ang) * r)));
                if (q == null) {
                    return;
                }
                pts[2 * i] = q[0];
                pts[2 * i + 1] = q[1];
            }
            int col = Draw.alpha(ZoneGizmo.color(this.active.part()), alpha * 0.22f);
            for (int i = 0; i < steps; ++i) {
                Draw.convex(g, new float[]{cg[0], cg[1], pts[2 * i], pts[2 * i + 1], pts[2 * i + 2], pts[2 * i + 3]}, col);
            }
        }
    }

    private static void knob(GuiGraphics g, float[] at, boolean on, float alpha) {
        float r = on ? 4.4f : 3.4f;
        Draw.round(g, at[0] - r - 1.6f, at[1] - r - 1.1f, (r + 1.6f) * 2.0f, (r + 1.6f) * 2.0f, 2.2f, Draw.alpha(0x66000000, alpha));
        Draw.round(g, at[0] - r - 0.9f, at[1] - r - 0.9f, (r + 0.9f) * 2.0f, (r + 0.9f) * 2.0f, 1.8f, Draw.alpha(on ? -1 : -15065822, alpha));
        Draw.round(g, at[0] - r, at[1] - r, r * 2.0f, r * 2.0f, 1.2f, Draw.alpha(on ? UiTheme.accent : -1, alpha));
    }

    private static void arrow(GuiGraphics g, float[] p, float[] d, float k, int color, float alpha) {
        float ax = p[0];
        float ay = p[1];
        float dx = d[0];
        float dy = d[1];
        float nx = -dy;
        float ny = dx;
        float s0 = 3.5f * k;
        float s1 = 12.5f * k;
        float tip = 20.0f * k;
        float hw = 4.8f * k;
        int dark = Draw.alpha(-1610612736, alpha);
        int body = Draw.alpha(color, alpha);
        float[] head = new float[]{ax + dx * tip, ay + dy * tip, ax + dx * s1 + nx * hw, ay + dy * s1 + ny * hw, ax + dx * s1 - nx * hw, ay + dy * s1 - ny * hw};
        float o = 1.3f;
        float[] headOut = new float[]{ax + dx * (tip + o * 1.6f), ay + dy * (tip + o * 1.6f), ax + dx * (s1 - o) + nx * (hw + o * 1.5f), ay + dy * (s1 - o) + ny * (hw + o * 1.5f), ax + dx * (s1 - o) - nx * (hw + o * 1.5f), ay + dy * (s1 - o) - ny * (hw + o * 1.5f)};
        Draw.line(g, ax + dx * s0, ay + dy * s0, ax + dx * (s1 + 0.5f), ay + dy * (s1 + 0.5f), 2.4f * k + 2.4f, dark);
        Draw.convex(g, headOut, dark);
        Draw.disc(g, ax, ay, 2.6f * k + 1.2f, dark);
        Draw.line(g, ax + dx * s0, ay + dy * s0, ax + dx * (s1 + 0.5f), ay + dy * (s1 + 0.5f), 2.4f * k, body);
        Draw.convex(g, head, body);
        Draw.disc(g, ax, ay, 2.6f * k, body);
    }

    private static void lift(GuiGraphics g, float x, float y, boolean on, float alpha) {
        float w = on ? 10.0f : 9.0f;
        float h = on ? 22.0f : 20.0f;
        int c = Draw.alpha(on ? Draw.mix(-12146856, -1, 0.25f) : -12146856, alpha);
        Draw.round(g, x - w / 2.0f - 1.3f, y - h / 2.0f - 1.3f, w + 2.6f, h + 2.6f, (w + 2.6f) / 2.0f, Draw.alpha(-1610612736, alpha));
        Draw.round(g, x - w / 2.0f, y - h / 2.0f, w, h, w / 2.0f, c);
        int t = Draw.alpha(-1, alpha);
        float s = w * 0.3f;
        Draw.convex(g, new float[]{x, y - h / 2.0f + 3.0f, x + s, y - h / 2.0f + 3.0f + s * 1.2f, x - s, y - h / 2.0f + 3.0f + s * 1.2f}, t);
        Draw.convex(g, new float[]{x, y + h / 2.0f - 3.0f, x - s, y + h / 2.0f - 3.0f - s * 1.2f, x + s, y + h / 2.0f - 3.0f - s * 1.2f}, t);
        Draw.round(g, x - 1.0f, y - 1.5f, 2.0f, 3.0f, 1.0f, Draw.alpha(-855638017, alpha));
    }

    private static void puck(GuiGraphics g, float x, float y, boolean on, float alpha) {
        float r = on ? 7.5f : 6.5f;
        Draw.disc(g, x, y + 0.6f, r + 2.0f, Draw.alpha(-2013265920, alpha));
        Draw.disc(g, x, y, r + 1.0f, Draw.alpha(on ? UiTheme.accent : -15394787, alpha));
        Draw.disc(g, x, y, r, Draw.alpha(-1, alpha));
        UiTheme.icon(g, UiTheme.Icon.MOVE, x - 4.5f, y - 4.5f, 9.0f, Draw.alpha(-15394787, alpha));
    }

    static enum Tool {
        STRETCH,
        ROTATE;

    }

    record Grab(Part part, int index) {
        static final Grab NONE = new Grab(Part.NONE, -1);

        boolean is(Part p) {
            return this.part == p;
        }
    }

    static enum Part {
        NONE(-1, 0),
        MOVE(-1, 0),
        MOVE_Y(-1, 0),
        PX(0, 1),
        NX(0, -1),
        PY(1, 1),
        NY(1, -1),
        PZ(2, 1),
        NZ(2, -1),
        EDGE(-1, 0),
        CORNER(-1, 0),
        RIM(-1, 0),
        ROT_YAW(1, 0),
        ROT_PITCH(0, 0),
        ROT_ROLL(2, 0);

        final int axis;
        final int sign;

        private Part(int axis, int sign) {
            this.axis = axis;
            this.sign = sign;
        }

        boolean face() {
            return this.sign != 0;
        }

        boolean ring() {
            return this == ROT_YAW || this == ROT_PITCH || this == ROT_ROLL;
        }

        static Part face(int axis, int sign) {
            for (Part p : FACES) {
                if (p.axis != axis || p.sign != sign) continue;
                return p;
            }
            return NONE;
        }
    }
}

