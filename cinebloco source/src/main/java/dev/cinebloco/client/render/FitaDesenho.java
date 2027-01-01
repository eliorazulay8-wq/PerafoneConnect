/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.mojang.blaze3d.vertex.PoseStack$Pose
 *  com.mojang.blaze3d.vertex.VertexConsumer
 *  net.minecraft.client.renderer.texture.OverlayTexture
 *  net.minecraft.core.Direction
 *  net.minecraft.util.Mth
 *  net.minecraft.world.phys.Vec3
 *  org.joml.Quaternionf
 *  org.joml.Vector3f
 *  org.joml.Vector3fc
 */
package dev.cinebloco.client.render;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import dev.cinebloco.block.ScreenBlockEntity;
import dev.cinebloco.client.ClientClock;
import java.util.Map;
import java.util.WeakHashMap;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.Direction;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;
import org.joml.Quaternionf;
import org.joml.Vector3f;
import org.joml.Vector3fc;

final class FitaDesenho {
    private static final Map<ScreenBlockEntity, long[]> VISTO = new WeakHashMap<ScreenBlockEntity, long[]>();

    private FitaDesenho() {
    }

    static Vector3f origem(ScreenBlockEntity be, Vector3f alvo, float dist) {
        Vector3f d;
        Vec3 de = be.fitaDe();
        if (de == null) {
            d = new Vector3f(0.0f, 0.35f, -1.0f);
        } else {
            Vector3f olho = FitaDesenho.paraModelo(be.facing(), de).mul(16.0f).add(8.0f, 8.0f, 8.0f);
            d = olho.sub((Vector3fc)alvo);
        }
        d.z = Math.min(d.z, -0.45f * d.length());
        d.y = Mth.m_14036_((float)d.y, (float)(0.1f * d.length()), (float)(0.8f * d.length()));
        return d.normalize().mul(dist).add((Vector3fc)alvo);
    }

    static Vector3f paraModelo(Direction facing, Vec3 w) {
        Vector3f v = new Vector3f((float)w.f_82479_, (float)w.f_82480_, (float)w.f_82481_);
        Quaternionf q = switch (facing) {
            case Direction.SOUTH -> new Quaternionf().rotationY((float)Math.PI);
            case Direction.EAST -> new Quaternionf().rotationY(-1.5707964f);
            case Direction.WEST -> new Quaternionf().rotationY(1.5707964f);
            case Direction.UP -> new Quaternionf().rotationX(1.5707964f);
            case Direction.DOWN -> new Quaternionf().rotationX(-1.5707964f);
            default -> new Quaternionf();
        };
        return q.conjugate().transform(v);
    }

    static Quaternionf giroNaMao(Vector3f de, Vector3f alvo) {
        Vector3f d = new Vector3f((Vector3fc)de).sub((Vector3fc)alvo);
        float guinada = (float)Math.atan2(-d.x, -d.z);
        return new Quaternionf().rotationY(guinada * 0.8f).rotateX(-0.42f).rotateZ(0.18f);
    }

    static long desde(ScreenBlockEntity be, long carimbo, boolean saida) {
        if (carimbo <= 0L) {
            return 0x1FFFFFFFFFFFFFFFL;
        }
        long[] v = VISTO.computeIfAbsent(be, k -> new long[4]);
        int i = saida ? 2 : 0;
        long aqui = System.currentTimeMillis();
        if (v[i] != carimbo) {
            v[i] = carimbo;
            long ja = ClientClock.serverNow() - carimbo;
            v[i + 1] = ja < 0L || ja > 2500L ? aqui - ja : aqui;
        }
        return aqui - v[i + 1];
    }

    static float u(float t, float a, float b) {
        return Mth.m_14036_((float)((t - a) / (b - a)), (float)0.0f, (float)1.0f);
    }

    static float suave(float x) {
        return x * x * (3.0f - 2.0f * x);
    }

    static float sai(float x) {
        return 1.0f - (1.0f - x) * (1.0f - x) * (1.0f - x);
    }

    static float chega(float x) {
        return 1.0f - (1.0f - x) * (1.0f - x);
    }

    static float entra(float x) {
        return x * x * x;
    }

    static float mola(float x) {
        if (x >= 1.0f) {
            return 1.0f;
        }
        return 1.0f - (float)(Math.exp(-6.5 * (double)x) * Math.cos(9.0 * (double)x));
    }

    static void caixa(VertexConsumer vc, PoseStack.Pose p, int light, float hx, float hy, float hz, float[] frente, float[] liso, int[] cor, float lado) {
        float s = 0.0625f;
        float x = hx * s;
        float y = hy * s;
        float z = hz * s;
        float u0 = frente[0] / lado;
        float v0 = frente[1] / lado;
        float u1 = (frente[0] + frente[2]) / lado;
        float v1 = (frente[1] + frente[3]) / lado;
        FitaDesenho.quad(vc, p, light, 0.0f, 0.0f, -1.0f, 255, 255, 255, x, y, -z, u0, v0, x, -y, -z, u0, v1, -x, -y, -z, u1, v1, -x, y, -z, u1, v0);
        float a0 = liso[0] / lado;
        float b0 = liso[1] / lado;
        float a1 = (liso[0] + liso[2]) / lado;
        float b1 = (liso[1] + liso[3]) / lado;
        int r = cor[0];
        int g = cor[1];
        int b = cor[2];
        FitaDesenho.quad(vc, p, light, 0.0f, 0.0f, 1.0f, r, g, b, -x, y, z, a0, b0, -x, -y, z, a0, b1, x, -y, z, a1, b1, x, y, z, a1, b0);
        FitaDesenho.quad(vc, p, light, 0.0f, 1.0f, 0.0f, r + 14, g + 14, b + 14, -x, y, -z, a0, b0, -x, y, z, a0, b1, x, y, z, a1, b1, x, y, -z, a1, b0);
        FitaDesenho.quad(vc, p, light, 0.0f, -1.0f, 0.0f, r - 6, g - 6, b - 6, -x, -y, z, a0, b0, -x, -y, -z, a0, b1, x, -y, -z, a1, b1, x, -y, z, a1, b0);
        FitaDesenho.quad(vc, p, light, 1.0f, 0.0f, 0.0f, r, g, b, x, y, z, a0, b0, x, -y, z, a0, b1, x, -y, -z, a1, b1, x, y, -z, a1, b0);
        FitaDesenho.quad(vc, p, light, -1.0f, 0.0f, 0.0f, r, g, b, -x, y, -z, a0, b0, -x, -y, -z, a0, b1, -x, -y, z, a1, b1, -x, y, z, a1, b0);
    }

    static void frente(VertexConsumer vc, PoseStack.Pose p, int light, float x0, float y0, float x1, float y1, float z, float[] uv, int r, int g, int b, int a, float lado) {
        float s = 0.0625f;
        float u0 = uv[0] / lado;
        float v0 = uv[1] / lado;
        float u1 = (uv[0] + uv[2]) / lado;
        float v1 = (uv[1] + uv[3]) / lado;
        for (float[] v : new float[][]{{x1, y1, u0, v0}, {x1, y0, u0, v1}, {x0, y0, u1, v1}, {x0, y1, u1, v0}}) {
            vc.m_252986_(p.m_252922_(), v[0] * s, v[1] * s, z * s).m_6122_(r, g, b, a).m_7421_(v[2], v[3]).m_86008_(OverlayTexture.f_118083_).m_85969_(light).m_252939_(p.m_252943_(), 0.0f, 0.0f, -1.0f).m_5752_();
        }
    }

    static void cima(VertexConsumer vc, PoseStack.Pose p, int light, float x0, float z0, float x1, float z1, float y, float[] uv, int r, int g, int b, float lado) {
        float s = 0.0625f;
        float u0 = uv[0] / lado;
        float v0 = uv[1] / lado;
        float u1 = (uv[0] + uv[2]) / lado;
        float v1 = (uv[1] + uv[3]) / lado;
        FitaDesenho.quad(vc, p, light, 0.0f, 1.0f, 0.0f, r, g, b, x0 * s, y * s, z0 * s, u0, v0, x0 * s, y * s, z1 * s, u0, v1, x1 * s, y * s, z1 * s, u1, v1, x1 * s, y * s, z0 * s, u1, v0);
    }

    private static void quad(VertexConsumer vc, PoseStack.Pose p, int light, float nx, float ny, float nz, int r, int g, int b, float ... v) {
        int cr = Mth.m_14045_((int)r, (int)0, (int)255);
        int cg = Mth.m_14045_((int)g, (int)0, (int)255);
        int cb = Mth.m_14045_((int)b, (int)0, (int)255);
        for (int i = 0; i < 20; i += 5) {
            vc.m_252986_(p.m_252922_(), v[i], v[i + 1], v[i + 2]).m_6122_(cr, cg, cb, 255).m_7421_(v[i + 3], v[i + 4]).m_86008_(OverlayTexture.f_118083_).m_85969_(light).m_252939_(p.m_252943_(), nx, ny, nz).m_5752_();
        }
    }
}

