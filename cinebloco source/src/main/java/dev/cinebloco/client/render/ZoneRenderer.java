/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.mojang.blaze3d.vertex.PoseStack$Pose
 *  com.mojang.blaze3d.vertex.VertexConsumer
 *  javax.annotation.Nullable
 *  net.minecraft.client.Camera
 *  net.minecraft.client.Minecraft
 *  net.minecraft.client.renderer.MultiBufferSource$BufferSource
 *  net.minecraft.util.Mth
 *  net.minecraft.world.phys.Vec3
 *  net.minecraftforge.client.event.RenderLevelStageEvent
 *  org.joml.Matrix3f
 *  org.joml.Matrix4f
 *  org.joml.Vector3f
 */
package dev.cinebloco.client.render;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import dev.cinebloco.client.render.CBRenderTypes;
import dev.cinebloco.screen.SoundZone;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import javax.annotation.Nullable;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.client.event.RenderLevelStageEvent;
import org.joml.Matrix3f;
import org.joml.Matrix4f;
import org.joml.Vector3f;

public final class ZoneRenderer {
    private static final int RINGS = 16;
    private static final int SEGS = 40;
    private static final int BOX_GRID = 6;
    private static final int SHELLS = 3;
    private static final int COLOR_X = 15026253;
    private static final int COLOR_Y = 4630360;
    private static final int COLOR_Z = 4094970;
    private static final long RIPPLE_MS = 2600L;
    private static final int FIELD_POINTS = 1400;
    private static List<Item> items = List.of();
    @Nullable
    private static Extras extras;
    private static long shownAt;

    private ZoneRenderer() {
    }

    public static void show(List<Item> list, @Nullable Extras x) {
        items = list;
        extras = x;
        shownAt = System.nanoTime();
    }

    public static void clear() {
        items = List.of();
        extras = null;
    }

    public static void render(RenderLevelStageEvent e) {
        List<Item> list = items;
        if (list.isEmpty() || System.nanoTime() - shownAt > 400000000L) {
            return;
        }
        Extras x = extras;
        Camera camera = e.getCamera();
        Vec3 cam = camera.m_90583_();
        PoseStack.Pose pose = e.getPoseStack().m_85850_();
        Matrix4f m = pose.m_252922_();
        Matrix3f n = pose.m_252943_();
        MultiBufferSource.BufferSource buf = Minecraft.m_91087_().m_91269_().m_110104_();
        Item sel = null;
        for (Item it : list) {
            if (!it.selected()) continue;
            sel = it;
        }
        boolean box = sel != null && sel.zone().shape == SoundZone.Shape.CAIXA;
        boolean range = x != null && x.range();
        float level = x == null ? 0.0f : x.level();
        VertexConsumer fill = buf.m_6299_(CBRenderTypes.ZONE_FILL);
        for (Item item : list) {
            boolean inside;
            Frame frame = new Frame(item.center().m_82546_(cam), item.zone());
            SoundZone soundZone = item.zone();
            Vec3 o = frame.o;
            boolean bl = inside = soundZone.normalized(-o.f_82479_, -o.f_82480_, -o.f_82481_) <= 1.0;
            int a = item.selected() ? (inside ? 16 : 30) + Math.round(level * 14.0f) : 12;
            ZoneRenderer.surface(fill, m, frame, soundZone, 0.0, ZoneRenderer.argb(a, item.color()));
            float f = soundZone.featherBlocks();
            if (!item.selected() || !(f > 0.05f) || range) continue;
            for (int k = 1; k <= 3; ++k) {
                ZoneRenderer.surface(fill, m, frame, soundZone, (double)(f * (float)k) / 3.0, ZoneRenderer.argb(20 - (k - 1) * 5, item.color()));
            }
        }
        if (sel != null && x != null) {
            Frame fr2 = new Frame(sel.center().m_82546_(cam), sel.zone());
            if (box && x.hotAxis() >= 0) {
                ZoneRenderer.face(fill, m, fr2, sel.zone(), x.hotAxis(), x.hotSign(), ZoneRenderer.argb(72, ZoneRenderer.axisRgb(x.hotAxis())));
            }
            if (!Double.isNaN(x.groundY())) {
                ZoneRenderer.groundFill(fill, m, sel, cam, x.groundY(), ZoneRenderer.argb(28, sel.color()));
            }
            if (x.field()) {
                ZoneRenderer.field(fill, m, camera, fr2, sel.zone(), range, level, sel.color());
            }
        }
        buf.m_109912_(CBRenderTypes.ZONE_FILL);
        VertexConsumer fillX = buf.m_6299_(CBRenderTypes.ZONE_FILL_XRAY);
        for (Item item : list) {
            ZoneRenderer.surface(fillX, m, new Frame(item.center().m_82546_(cam), item.zone()), item.zone(), 0.0, ZoneRenderer.argb(6, item.color()));
        }
        buf.m_109912_(CBRenderTypes.ZONE_FILL_XRAY);
        if (sel != null) {
            VertexConsumer vertexConsumer = buf.m_6299_(CBRenderTypes.ZONE_LINES_BOLD);
            ZoneRenderer.outline(vertexConsumer, m, n, new Frame(sel.center().m_82546_(cam), sel.zone()), sel.zone(), 0.0, ZoneRenderer.argb(140, 724240), false);
            buf.m_109912_(CBRenderTypes.ZONE_LINES_BOLD);
        }
        VertexConsumer vertexConsumer = buf.m_6299_(CBRenderTypes.ZONE_LINES);
        for (Item item : list) {
            Frame fr3 = new Frame(item.center().m_82546_(cam), item.zone());
            ZoneRenderer.outline(vertexConsumer, m, n, fr3, item.zone(), 0.0, ZoneRenderer.argb(item.selected() ? 255 : 112, item.selected() ? ZoneRenderer.lighten(item.color()) : item.color()), false);
            float f = item.zone().featherBlocks();
            if (!item.selected() || !(f > 0.05f) || range) continue;
            ZoneRenderer.outline(vertexConsumer, m, n, fr3, item.zone(), f, ZoneRenderer.argb(102, item.color()), true);
        }
        if (sel != null && x != null) {
            Frame frame = new Frame(sel.center().m_82546_(cam), sel.zone());
            if (box && x.hotAxis() >= 0) {
                ZoneRenderer.faceOutline(vertexConsumer, m, n, frame, sel.zone(), x.hotAxis(), x.hotSign(), ZoneRenderer.argb(255, ZoneRenderer.axisRgb(x.hotAxis())));
            }
            if (x.ripple()) {
                ZoneRenderer.ripples(vertexConsumer, m, n, frame, sel.zone(), range, sel.color());
            }
            if (!Double.isNaN(x.groundY())) {
                ZoneRenderer.groundOutline(vertexConsumer, m, n, sel, cam, x.groundY(), ZoneRenderer.argb(128, sel.color()));
            }
        }
        buf.m_109912_(CBRenderTypes.ZONE_LINES);
        VertexConsumer vertexConsumer2 = buf.m_6299_(CBRenderTypes.ZONE_LINES_XRAY);
        for (Item it : list) {
            ZoneRenderer.outline(vertexConsumer2, m, n, new Frame(it.center().m_82546_(cam), it.zone()), it.zone(), 0.0, ZoneRenderer.argb(it.selected() ? 85 : 40, it.color()), false);
        }
        if (sel != null && x != null) {
            Vec3 vec3 = sel.center();
            SoundZone z = sel.zone();
            Vec3 g = x.guideAt().m_82546_(cam);
            if (x.guide() >= 0 && x.guide() <= 2) {
                double[] d = z.axis(x.guide());
                ZoneRenderer.seg(vertexConsumer2, m, n, ZoneRenderer.argb(160, ZoneRenderer.axisRgb(x.guide())), g.f_82479_ - d[0] * 48.0, g.f_82480_ - d[1] * 48.0, g.f_82481_ - d[2] * 48.0, g.f_82479_ + d[0] * 48.0, g.f_82480_ + d[1] * 48.0, g.f_82481_ + d[2] * 48.0, false);
            } else if (x.guide() == 3) {
                ZoneRenderer.seg(vertexConsumer2, m, n, ZoneRenderer.argb(128, 15026253), g.f_82479_ - 48.0, g.f_82480_, g.f_82481_, g.f_82479_ + 48.0, g.f_82480_, g.f_82481_, false);
                ZoneRenderer.seg(vertexConsumer2, m, n, ZoneRenderer.argb(128, 4094970), g.f_82479_, g.f_82480_, g.f_82481_ - 48.0, g.f_82479_, g.f_82480_, g.f_82481_ + 48.0, false);
            } else if (x.guide() == 4) {
                ZoneRenderer.seg(vertexConsumer2, m, n, ZoneRenderer.argb(160, 4630360), g.f_82479_, g.f_82480_ - 48.0, g.f_82481_, g.f_82479_, g.f_82480_ + 48.0, g.f_82481_, false);
            }
            double bottom = vec3.f_82480_ - z.halfHeight();
            if (!Double.isNaN(x.groundY()) && bottom > x.groundY() + 0.25) {
                ZoneRenderer.seg(vertexConsumer2, m, n, ZoneRenderer.argb(144, sel.color()), vec3.f_82479_ - cam.f_82479_, bottom - cam.f_82480_, vec3.f_82481_ - cam.f_82481_, vec3.f_82479_ - cam.f_82479_, x.groundY() - cam.f_82480_, vec3.f_82481_ - cam.f_82481_, true);
            }
            if (x.source() != null && x.source().m_82554_(vec3) > 0.75) {
                Vec3 s = x.source().m_82546_(cam);
                Vec3 o = vec3.m_82546_(cam);
                ZoneRenderer.seg(vertexConsumer2, m, n, ZoneRenderer.argb(112, sel.color()), s.f_82479_, s.f_82480_, s.f_82481_, o.f_82479_, o.f_82480_, o.f_82481_, true);
            }
        }
        buf.m_109912_(CBRenderTypes.ZONE_LINES_XRAY);
    }

    private static int argb(int a, int rgb) {
        return Math.max(0, Math.min(255, a)) << 24 | rgb & 0xFFFFFF;
    }

    private static int lighten(int rgb) {
        int r = rgb >> 16 & 0xFF;
        int g = rgb >> 8 & 0xFF;
        int b = rgb & 0xFF;
        return r + (255 - r) * 35 / 100 << 16 | g + (255 - g) * 35 / 100 << 8 | b + (255 - b) * 35 / 100;
    }

    private static int axisRgb(int axis) {
        return axis == 0 ? 15026253 : (axis == 1 ? 4630360 : 4094970);
    }

    private static void quad(VertexConsumer vc, Matrix4f m, int argb, float[] a, float[] b, float[] c, float[] d) {
        int al = argb >>> 24;
        int r = argb >> 16 & 0xFF;
        int g = argb >> 8 & 0xFF;
        int bl = argb & 0xFF;
        vc.m_252986_(m, a[0], a[1], a[2]).m_6122_(r, g, bl, al).m_5752_();
        vc.m_252986_(m, b[0], b[1], b[2]).m_6122_(r, g, bl, al).m_5752_();
        vc.m_252986_(m, c[0], c[1], c[2]).m_6122_(r, g, bl, al).m_5752_();
        vc.m_252986_(m, d[0], d[1], d[2]).m_6122_(r, g, bl, al).m_5752_();
    }

    private static void surface(VertexConsumer vc, Matrix4f m, Frame fr, SoundZone z, double grow, int argb) {
        double hx = (double)z.sx / 2.0;
        double hy = (double)z.sy / 2.0;
        double hz = (double)z.sz / 2.0;
        switch (z.shape) {
            case CAIXA: {
                int g = grow > 0.0 ? 6 : 1;
                for (int a = 0; a < 3; ++a) {
                    for (int s = -1; s <= 1; s += 2) {
                        ZoneRenderer.boxFace(vc, m, fr, hx, hy, hz, a, s, g, grow, argb);
                    }
                }
                break;
            }
            case ESFERA: {
                for (int i = 0; i < 16; ++i) {
                    double t0 = Math.PI * (double)i / 16.0 - 1.5707963267948966;
                    double t1 = Math.PI * (double)(i + 1) / 16.0 - 1.5707963267948966;
                    for (int j = 0; j < 40; ++j) {
                        double p0 = Math.PI * 2 * (double)j / 40.0;
                        double p1 = Math.PI * 2 * (double)(j + 1) / 40.0;
                        ZoneRenderer.quad(vc, m, argb, fr.at(hx * Math.cos(t0) * Math.cos(p0), hy * Math.sin(t0), hz * Math.cos(t0) * Math.sin(p0), grow), fr.at(hx * Math.cos(t0) * Math.cos(p1), hy * Math.sin(t0), hz * Math.cos(t0) * Math.sin(p1), grow), fr.at(hx * Math.cos(t1) * Math.cos(p1), hy * Math.sin(t1), hz * Math.cos(t1) * Math.sin(p1), grow), fr.at(hx * Math.cos(t1) * Math.cos(p0), hy * Math.sin(t1), hz * Math.cos(t1) * Math.sin(p0), grow));
                    }
                }
                break;
            }
            case CILINDRO: {
                int g = grow > 0.0 ? 4 : 1;
                for (int j = 0; j < 40; ++j) {
                    double p0 = Math.PI * 2 * (double)j / 40.0;
                    double p1 = Math.PI * 2 * (double)(j + 1) / 40.0;
                    double c0 = Math.cos(p0);
                    double s0 = Math.sin(p0);
                    double c1 = Math.cos(p1);
                    double s1 = Math.sin(p1);
                    for (int k = 0; k < g; ++k) {
                        double y0 = -hy + 2.0 * hy * (double)k / (double)g;
                        double y1 = -hy + 2.0 * hy * (double)(k + 1) / (double)g;
                        ZoneRenderer.quad(vc, m, argb, fr.at(hx * c0, y0, hz * s0, grow), fr.at(hx * c1, y0, hz * s1, grow), fr.at(hx * c1, y1, hz * s1, grow), fr.at(hx * c0, y1, hz * s0, grow));
                    }
                    for (int sy = -1; sy <= 1; sy += 2) {
                        for (int k = 0; k < g; ++k) {
                            double r0 = (double)k / (double)g;
                            double r1 = (double)(k + 1) / (double)g;
                            ZoneRenderer.quad(vc, m, argb, fr.at(hx * c0 * r0, (double)sy * hy, hz * s0 * r0, grow), fr.at(hx * c1 * r0, (double)sy * hy, hz * s1 * r0, grow), fr.at(hx * c1 * r1, (double)sy * hy, hz * s1 * r1, grow), fr.at(hx * c0 * r1, (double)sy * hy, hz * s0 * r1, grow));
                        }
                    }
                }
                break;
            }
        }
    }

    private static void boxFace(VertexConsumer vc, Matrix4f m, Frame fr, double hx, double hy, double hz, int a, int s, int g, double grow, int argb) {
        double[] h = new double[]{hx, hy, hz};
        int u = (a + 1) % 3;
        int v = (a + 2) % 3;
        for (int i = 0; i < g; ++i) {
            for (int j = 0; j < g; ++j) {
                double u0 = -h[u] + 2.0 * h[u] * (double)i / (double)g;
                double u1 = -h[u] + 2.0 * h[u] * (double)(i + 1) / (double)g;
                double v0 = -h[v] + 2.0 * h[v] * (double)j / (double)g;
                double v1 = -h[v] + 2.0 * h[v] * (double)(j + 1) / (double)g;
                ZoneRenderer.quad(vc, m, argb, ZoneRenderer.at(fr, a, (double)s * h[a], u, u0, v, v0, grow), ZoneRenderer.at(fr, a, (double)s * h[a], u, u1, v, v0, grow), ZoneRenderer.at(fr, a, (double)s * h[a], u, u1, v, v1, grow), ZoneRenderer.at(fr, a, (double)s * h[a], u, u0, v, v1, grow));
            }
        }
    }

    private static float[] at(Frame fr, int a, double av, int u, double uv, int v, double vv, double grow) {
        double[] p = new double[3];
        p[a] = av;
        p[u] = uv;
        p[v] = vv;
        return fr.at(p[0], p[1], p[2], grow);
    }

    private static void face(VertexConsumer vc, Matrix4f m, Frame fr, SoundZone z, int axis, int sign, int argb) {
        ZoneRenderer.boxFace(vc, m, fr, (double)z.sx / 2.0, (double)z.sy / 2.0, (double)z.sz / 2.0, axis, sign, 1, 0.0, argb);
    }

    private static void field(VertexConsumer vc, Matrix4f m, Camera camera, Frame fr, SoundZone z, boolean range, float level, int color) {
        double f = range ? 0.0 : (double)z.featherBlocks();
        double ex = (double)z.sx / 2.0 + f;
        double ey = (double)z.sy / 2.0 + f;
        double ez = (double)z.sz / 2.0 + f;
        double vol = 8.0 * ex * ey * ez;
        double d = Math.max(0.75, Math.cbrt(vol / 1400.0));
        int nx = (int)Math.floor(ex / d);
        int ny = (int)Math.floor(ey / d);
        int nz = (int)Math.floor(ez / d);
        Vector3f left = camera.m_252775_();
        Vector3f up = camera.m_253028_();
        double rMean = Math.max(1.0, (double)(z.sx + z.sy + z.sz) / 6.0);
        double lambda = Mth.m_14008_((double)(rMean / 2.2), (double)2.0, (double)8.0);
        double period = 1.5;
        double t = (double)(System.currentTimeMillis() % 600000L) / 1000.0;
        int r0 = color >> 16 & 0xFF;
        int g0 = color >> 8 & 0xFF;
        int b0 = color & 0xFF;
        for (int i = -nx; i <= nx; ++i) {
            for (int j = -ny; j <= ny; ++j) {
                for (int k = -nz; k <= nz; ++k) {
                    float s;
                    double lx = (double)i * d;
                    double ly = (double)j * d;
                    double lz = (double)k * d;
                    double r = Math.sqrt(lx * lx + ly * ly + lz * lz);
                    float f2 = s = range ? (float)Math.max(0.0, 1.0 - z.normalizedLocal(lx, ly, lz)) : z.factorLocal(lx, ly, lz);
                    if (s < 0.03f) continue;
                    double w = 0.5 + 0.5 * Math.cos(Math.PI * 2 * (r / lambda - t / period));
                    double peak = w * w * w;
                    double k2 = (double)s * (0.3 + 0.7 * peak * (0.55 + 0.45 * (double)level));
                    float[] p = fr.at(lx, ly, lz, 0.0);
                    double dist = Math.sqrt(p[0] * p[0] + p[1] * p[1] + p[2] * p[2]);
                    double near = Mth.m_14008_((double)((dist - 1.5) / 3.0), (double)0.0, (double)1.0);
                    if (near <= 0.01) continue;
                    float size = (float)Math.min(d * 0.3, dist * 0.0055 * (0.7 + 0.9 * k2));
                    int al = (int)Math.round(255.0 * (0.08 + 0.62 * k2) * near);
                    double white = peak * 0.55 * (double)s;
                    int cr = (int)((double)r0 + (double)(255 - r0) * white);
                    int cg = (int)((double)g0 + (double)(255 - g0) * white);
                    int cb = (int)((double)b0 + (double)(255 - b0) * white);
                    ZoneRenderer.dot(vc, m, p, left, up, size, cr, cg, cb, al);
                }
            }
        }
    }

    private static void dot(VertexConsumer vc, Matrix4f m, float[] p, Vector3f left, Vector3f up, float s, int r, int g, int b, int a) {
        float lx = left.x() * s;
        float ly = left.y() * s;
        float lz = left.z() * s;
        float ux = up.x() * s;
        float uy = up.y() * s;
        float uz = up.z() * s;
        vc.m_252986_(m, p[0] - lx - ux, p[1] - ly - uy, p[2] - lz - uz).m_6122_(r, g, b, a).m_5752_();
        vc.m_252986_(m, p[0] + lx - ux, p[1] + ly - uy, p[2] + lz - uz).m_6122_(r, g, b, a).m_5752_();
        vc.m_252986_(m, p[0] + lx + ux, p[1] + ly + uy, p[2] + lz + uz).m_6122_(r, g, b, a).m_5752_();
        vc.m_252986_(m, p[0] - lx + ux, p[1] - ly + uy, p[2] - lz + uz).m_6122_(r, g, b, a).m_5752_();
    }

    public static double[] footprint(SoundZone z) {
        double hx = (double)z.sx / 2.0;
        double hy = (double)z.sy / 2.0;
        double hz = (double)z.sz / 2.0;
        ArrayList<double[]> pts = new ArrayList<double[]>();
        switch (z.shape) {
            case CAIXA: {
                int i;
                for (i = 0; i < 8; ++i) {
                    pts.add(new double[]{(i & 1) == 0 ? -hx : hx, (i & 2) == 0 ? -hy : hy, (i & 4) == 0 ? -hz : hz});
                }
                break;
            }
            case ESFERA: {
                int i;
                for (i = 1; i < 8; ++i) {
                    double th = Math.PI * (double)i / 8.0 - 1.5707963267948966;
                    for (int j = 0; j < 24; ++j) {
                        double ph = Math.PI * 2 * (double)j / 24.0;
                        pts.add(new double[]{hx * Math.cos(th) * Math.cos(ph), hy * Math.sin(th), hz * Math.cos(th) * Math.sin(ph)});
                    }
                }
                break;
            }
            case CILINDRO: {
                for (int j = 0; j < 32; ++j) {
                    double ph = Math.PI * 2 * (double)j / 32.0;
                    pts.add(new double[]{hx * Math.cos(ph), -hy, hz * Math.sin(ph)});
                    pts.add(new double[]{hx * Math.cos(ph), hy, hz * Math.sin(ph)});
                }
                break;
            }
        }
        double[] xz = new double[pts.size() * 2];
        for (int i = 0; i < pts.size(); ++i) {
            double[] w = z.toWorld(((double[])pts.get(i))[0], ((double[])pts.get(i))[1], ((double[])pts.get(i))[2]);
            xz[2 * i] = w[0];
            xz[2 * i + 1] = w[2];
        }
        return ZoneRenderer.hull(xz);
    }

    static double[] hull(double[] xz) {
        int n = xz.length / 2;
        Integer[] idx = new Integer[n];
        for (int i = 0; i < n; ++i) {
            idx[i] = i;
        }
        Arrays.sort(idx, (a, b) -> xz[2 * a] != xz[2 * b] ? Double.compare(xz[2 * a], xz[2 * b]) : Double.compare(xz[2 * a + 1], xz[2 * b + 1]));
        int[] h = new int[2 * n + 1];
        int k = 0;
        for (int pass = 0; pass < 2; ++pass) {
            int start = k;
            for (int q = 0; q < n; ++q) {
                int i = idx[pass == 0 ? q : n - 1 - q];
                while (k >= start + 2 && ZoneRenderer.cross(xz, h[k - 2], h[k - 1], i) <= 0.0) {
                    --k;
                }
                h[k++] = i;
            }
            --k;
        }
        double[] out = new double[Math.max(0, k) * 2];
        for (int i = 0; i < k; ++i) {
            out[2 * i] = xz[2 * h[i]];
            out[2 * i + 1] = xz[2 * h[i] + 1];
        }
        return out;
    }

    private static double cross(double[] p, int o, int a, int b) {
        return (p[2 * a] - p[2 * o]) * (p[2 * b + 1] - p[2 * o + 1]) - (p[2 * a + 1] - p[2 * o + 1]) * (p[2 * b] - p[2 * o]);
    }

    private static void groundFill(VertexConsumer vc, Matrix4f m, Item it, Vec3 cam, double groundY, int argb) {
        double[] h = ZoneRenderer.footprint(it.zone());
        int n = h.length / 2;
        if (n < 3) {
            return;
        }
        float y = (float)(groundY + 0.03 - cam.f_82480_);
        float cx = 0.0f;
        float cz = 0.0f;
        for (int i = 0; i < n; ++i) {
            cx = (float)((double)cx + h[2 * i]);
            cz = (float)((double)cz + h[2 * i + 1]);
        }
        Vec3 c = it.center();
        float[] mid = new float[]{(float)(c.f_82479_ - cam.f_82479_ + (double)(cx / (float)n)), y, (float)(c.f_82481_ - cam.f_82481_ + (double)(cz / (float)n))};
        for (int i = 0; i < n; ++i) {
            int j = (i + 1) % n;
            float[] a = new float[]{(float)(c.f_82479_ - cam.f_82479_ + h[2 * i]), y, (float)(c.f_82481_ - cam.f_82481_ + h[2 * i + 1])};
            float[] b = new float[]{(float)(c.f_82479_ - cam.f_82479_ + h[2 * j]), y, (float)(c.f_82481_ - cam.f_82481_ + h[2 * j + 1])};
            ZoneRenderer.quad(vc, m, argb, mid, mid, b, a);
        }
    }

    private static void groundOutline(VertexConsumer vc, Matrix4f m, Matrix3f n, Item it, Vec3 cam, double groundY, int argb) {
        double[] h = ZoneRenderer.footprint(it.zone());
        int k = h.length / 2;
        Vec3 c = it.center();
        float y = (float)(groundY + 0.03 - cam.f_82480_);
        for (int i = 0; i < k; ++i) {
            int j = (i + 1) % k;
            ZoneRenderer.line(vc, m, n, argb, new float[]{(float)(c.f_82479_ - cam.f_82479_ + h[2 * i]), y, (float)(c.f_82481_ - cam.f_82481_ + h[2 * i + 1])}, new float[]{(float)(c.f_82479_ - cam.f_82479_ + h[2 * j]), y, (float)(c.f_82481_ - cam.f_82481_ + h[2 * j + 1])});
        }
    }

    private static void outline(VertexConsumer vc, Matrix4f m, Matrix3f n, Frame fr, SoundZone z, double grow, int argb, boolean dashed) {
        double hx = (double)z.sx / 2.0;
        double hy = (double)z.sy / 2.0;
        double hz = (double)z.sz / 2.0;
        switch (z.shape) {
            case CAIXA: {
                double[] xs = new double[]{-hx, hx};
                double[] ys = new double[]{-hy, hy};
                double[] zs = new double[]{-hz, hz};
                for (double y : ys) {
                    for (double zz : zs) {
                        ZoneRenderer.edge(vc, m, n, fr, xs[0], y, zz, xs[1], y, zz, grow, argb, dashed);
                    }
                }
                for (double x : xs) {
                    for (double zz : zs) {
                        ZoneRenderer.edge(vc, m, n, fr, x, ys[0], zz, x, ys[1], zz, grow, argb, dashed);
                    }
                }
                for (double x : xs) {
                    for (double y : ys) {
                        ZoneRenderer.edge(vc, m, n, fr, x, y, zs[0], x, y, zs[1], grow, argb, dashed);
                    }
                }
                break;
            }
            case ESFERA: {
                ZoneRenderer.ellipse(vc, m, n, fr, 0.0, 0.0, 0.0, hx, 0.0, 0.0, 0.0, 0.0, hz, grow, argb, dashed);
                ZoneRenderer.ellipse(vc, m, n, fr, 0.0, 0.0, 0.0, hx, 0.0, 0.0, 0.0, hy, 0.0, grow, argb, dashed);
                ZoneRenderer.ellipse(vc, m, n, fr, 0.0, 0.0, 0.0, 0.0, 0.0, hz, 0.0, hy, 0.0, grow, argb, dashed);
                break;
            }
            case CILINDRO: {
                ZoneRenderer.ellipse(vc, m, n, fr, 0.0, -hy, 0.0, hx, 0.0, 0.0, 0.0, 0.0, hz, grow, argb, dashed);
                ZoneRenderer.ellipse(vc, m, n, fr, 0.0, hy, 0.0, hx, 0.0, 0.0, 0.0, 0.0, hz, grow, argb, dashed);
                for (int k = 0; k < 4; ++k) {
                    double a = 1.5707963267948966 * (double)k + 0.7853981633974483;
                    double x = hx * Math.cos(a);
                    double zz = hz * Math.sin(a);
                    ZoneRenderer.edge(vc, m, n, fr, x, -hy, zz, x, hy, zz, grow, argb, dashed);
                }
                break;
            }
        }
    }

    private static void faceOutline(VertexConsumer vc, Matrix4f m, Matrix3f n, Frame fr, SoundZone z, int axis, int sign, int argb) {
        double[] h = new double[]{(double)z.sx / 2.0, (double)z.sy / 2.0, (double)z.sz / 2.0};
        int u = (axis + 1) % 3;
        int v = (axis + 2) % 3;
        double[][] c = new double[][]{{-1.0, -1.0}, {1.0, -1.0}, {1.0, 1.0}, {-1.0, 1.0}};
        for (int i = 0; i < 4; ++i) {
            double[] p = new double[3];
            double[] q = new double[3];
            p[axis] = q[axis] = (double)sign * h[axis];
            p[u] = c[i][0] * h[u];
            p[v] = c[i][1] * h[v];
            q[u] = c[(i + 1) % 4][0] * h[u];
            q[v] = c[(i + 1) % 4][1] * h[v];
            ZoneRenderer.edge(vc, m, n, fr, p[0], p[1], p[2], q[0], q[1], q[2], 0.0, argb, false);
        }
    }

    private static void section(VertexConsumer vc, Matrix4f m, Matrix3f n, Frame fr, SoundZone z, double scale, double grow, int argb, boolean dashed) {
        double hx = (double)z.sx / 2.0 * scale;
        double hz = (double)z.sz / 2.0 * scale;
        if (z.shape == SoundZone.Shape.CAIXA) {
            ZoneRenderer.edge(vc, m, n, fr, -hx, 0.0, -hz, hx, 0.0, -hz, grow, argb, dashed);
            ZoneRenderer.edge(vc, m, n, fr, hx, 0.0, -hz, hx, 0.0, hz, grow, argb, dashed);
            ZoneRenderer.edge(vc, m, n, fr, hx, 0.0, hz, -hx, 0.0, hz, grow, argb, dashed);
            ZoneRenderer.edge(vc, m, n, fr, -hx, 0.0, hz, -hx, 0.0, -hz, grow, argb, dashed);
        } else {
            ZoneRenderer.ellipse(vc, m, n, fr, 0.0, 0.0, 0.0, hx, 0.0, 0.0, 0.0, 0.0, hz, grow, argb, dashed);
        }
    }

    private static void ripples(VertexConsumer vc, Matrix4f m, Matrix3f n, Frame fr, SoundZone z, boolean range, int color) {
        double r = Math.max(0.5, (double)(z.sx + z.sz) / 4.0);
        double f = range ? 0.0 : (double)z.featherBlocks();
        long now = System.currentTimeMillis();
        for (int w = 0; w < 2; ++w) {
            int a;
            double t = (double)((now + (long)w * 2600L / 2L) % 2600L) / 2600.0;
            double u = t * (r + f);
            if (u < r) {
                double s = Math.max(0.04, u / r);
                double in = Math.min(1.0, s / 0.15);
                a = (int)Math.round(120.0 * in * (range ? 1.0 - s : 1.0));
                if (a <= 2) continue;
                ZoneRenderer.section(vc, m, n, fr, z, s, 0.0, ZoneRenderer.argb(a, color), false);
                continue;
            }
            double d = u - r;
            a = (int)Math.round(120.0 * (1.0 - d / Math.max(0.001, f)));
            if (a <= 2) continue;
            ZoneRenderer.section(vc, m, n, fr, z, 1.0, d, ZoneRenderer.argb(a, color), false);
        }
    }

    private static void ellipse(VertexConsumer vc, Matrix4f m, Matrix3f n, Frame fr, double cx, double cy, double cz, double ux, double uy, double uz, double vx, double vy, double vz, double grow, int argb, boolean dashed) {
        int segs = 80;
        float[] prev = null;
        for (int j = 0; j <= segs; ++j) {
            double a = Math.PI * 2 * (double)j / (double)segs;
            double c = Math.cos(a);
            double s = Math.sin(a);
            float[] p = fr.at(cx + ux * c + vx * s, cy + uy * c + vy * s, cz + uz * c + vz * s, grow);
            if (!(prev == null || dashed && (j & 1) == 0)) {
                ZoneRenderer.line(vc, m, n, argb, prev, p);
            }
            prev = p;
        }
    }

    private static void edge(VertexConsumer vc, Matrix4f m, Matrix3f n, Frame fr, double x0, double y0, double z0, double x1, double y1, double z1, double grow, int argb, boolean dashed) {
        double len = Math.sqrt((x1 - x0) * (x1 - x0) + (y1 - y0) * (y1 - y0) + (z1 - z0) * (z1 - z0));
        int parts = dashed ? Math.max(1, (int)Math.round(len / 0.5)) : (grow > 0.0 ? 12 : 1);
        float[] prev = fr.at(x0, y0, z0, grow);
        for (int i = 1; i <= parts; ++i) {
            double f = (double)i / (double)parts;
            float[] p = fr.at(x0 + (x1 - x0) * f, y0 + (y1 - y0) * f, z0 + (z1 - z0) * f, grow);
            if (!dashed || (i & 1) != 0) {
                ZoneRenderer.line(vc, m, n, argb, prev, p);
            }
            prev = p;
        }
    }

    private static void seg(VertexConsumer vc, Matrix4f m, Matrix3f n, int argb, double x0, double y0, double z0, double x1, double y1, double z1, boolean dashed) {
        double dx = x1 - x0;
        double dy = y1 - y0;
        double dz = z1 - z0;
        double len = Math.sqrt(dx * dx + dy * dy + dz * dz);
        if (len < 1.0E-6) {
            return;
        }
        int parts = dashed ? Math.max(1, (int)Math.round(len / 0.5)) : 1;
        for (int i = 0; i < parts; ++i) {
            if (dashed && (i & 1) == 1) continue;
            double f0 = (double)i / (double)parts;
            double f1 = (double)(i + 1) / (double)parts;
            ZoneRenderer.line(vc, m, n, argb, new float[]{(float)(x0 + dx * f0), (float)(y0 + dy * f0), (float)(z0 + dz * f0)}, new float[]{(float)(x0 + dx * f1), (float)(y0 + dy * f1), (float)(z0 + dz * f1)});
        }
    }

    private static void line(VertexConsumer vc, Matrix4f m, Matrix3f n, int argb, float[] a, float[] b) {
        float dx = b[0] - a[0];
        float dy = b[1] - a[1];
        float dz = b[2] - a[2];
        float len = (float)Math.sqrt(dx * dx + dy * dy + dz * dz);
        if (len < 1.0E-6f) {
            return;
        }
        float nx = dx / len;
        float ny = dy / len;
        float nz = dz / len;
        int al = argb >>> 24;
        int r = argb >> 16 & 0xFF;
        int g = argb >> 8 & 0xFF;
        int bl = argb & 0xFF;
        vc.m_252986_(m, a[0], a[1], a[2]).m_6122_(r, g, bl, al).m_252939_(n, nx, ny, nz).m_5752_();
        vc.m_252986_(m, b[0], b[1], b[2]).m_6122_(r, g, bl, al).m_252939_(n, nx, ny, nz).m_5752_();
    }

    public record Extras(int hotAxis, int hotSign, int guide, Vec3 guideAt, double groundY, Vec3 source, boolean ripple, boolean range, float level, boolean field) {
    }

    public record Item(Vec3 center, SoundZone zone, int color, boolean selected) {
    }

    private static final class Frame {
        final Vec3 o;
        @Nullable
        final double[] m;

        Frame(Vec3 o, SoundZone z) {
            this.o = o;
            this.m = z.rotated() ? z.rotation() : null;
        }

        float[] at(double x, double y, double z, double grow) {
            double len;
            if (grow != 0.0 && (len = Math.sqrt(x * x + y * y + z * z)) > 1.0E-6) {
                double k = 1.0 + grow / len;
                x *= k;
                y *= k;
                z *= k;
            }
            if (this.m != null) {
                double wx = this.m[0] * x + this.m[1] * y + this.m[2] * z;
                double wy = this.m[3] * x + this.m[4] * y + this.m[5] * z;
                double wz = this.m[6] * x + this.m[7] * y + this.m[8] * z;
                x = wx;
                y = wy;
                z = wz;
            }
            return new float[]{(float)(this.o.f_82479_ + x), (float)(this.o.f_82480_ + y), (float)(this.o.f_82481_ + z)};
        }
    }
}

