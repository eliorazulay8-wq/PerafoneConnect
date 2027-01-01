/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.mojang.blaze3d.vertex.VertexConsumer
 *  net.minecraft.client.renderer.texture.OverlayTexture
 *  net.minecraft.util.Mth
 *  org.joml.Matrix4f
 *  org.joml.Vector3f
 */
package dev.cinebloco.client.render;

import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.util.Mth;
import org.joml.Matrix4f;
import org.joml.Vector3f;

final class CrtTela {
    private static final int COLUNAS = 8;
    private static final int LINHAS = 36;
    private static final int FILEIRAS_LONGE = 8;
    private static final float LINHA_ESCURA = 0.8f;
    private static final float LINHA_FRACAO = 0.45f;
    private static final float PERTO = 2.5f;
    private static final float LONGE = 6.0f;
    private static final float VINHETA = 0.36f;
    private static final float CANTO = 0.11f;
    private static final int PEDACOS_CANTO = 6;

    private CrtTela() {
    }

    static void imagem(VertexConsumer vc, Matrix4f m, Vector3f n, boolean deTras, float sx0, float sy0, float sx1, float sy1, float x0, float y0, float x1, float y1, float z, float u0, float v0, float u1, float v1, int r, int g, int b, int a, double dist, float tracking, long agora) {
        if (tracking > 0.0f) {
            float dv = (v1 - v0) * 0.12f * tracking * tracking * (float)Math.sin((double)agora * 0.021);
            v0 += dv;
            v1 += dv;
        }
        float forca = (float)Mth.m_14008_((double)((6.0 - dist) / 3.5), (double)0.0, (double)1.0);
        float escura = 1.0f - 0.19999999f * forca;
        int fileiras = forca > 0.01f ? 36 : 8;
        float sw = sx1 - sx0;
        float sh = sy1 - sy0;
        float esq = deTras ? x0 : x1;
        float dir = deTras ? x1 : x0;
        for (int i = 0; i < fileiras; ++i) {
            float ga = (float)i / (float)fileiras;
            float gb = (float)(i + 1) / (float)fileiras;
            if (forca > 0.01f) {
                float gm = ga + (gb - ga) * 0.55f;
                float du = CrtTela.tremor(i, tracking, agora) * (u1 - u0);
                CrtTela.fileira(vc, m, n, deTras, esq, dir, y0, y1, sx0, sw, sy0, sh, ga, gm, z, u0 + du, v0, u1 + du, v1, r, g, b, a, 1.0f);
                CrtTela.fileira(vc, m, n, deTras, esq, dir, y0, y1, sx0, sw, sy0, sh, gm, gb, z, u0 + du, v0, u1 + du, v1, r, g, b, a, escura);
                continue;
            }
            float du = CrtTela.tremor(i, tracking, agora) * (u1 - u0);
            CrtTela.fileira(vc, m, n, deTras, esq, dir, y0, y1, sx0, sw, sy0, sh, ga, gb, z, u0 + du, v0, u1 + du, v1, r, g, b, a, 1.0f);
        }
    }

    private static float tremor(int fileira, float tracking, long agora) {
        if (tracking <= 0.0f) {
            return 0.0f;
        }
        long quadro = agora / 45L;
        float sacode = (float)(((long)fileira * 7919L + quadro * 104729L) % 97L) / 97.0f - 0.5f;
        return tracking * (0.03f * (float)Math.sin((double)fileira * 0.85 + (double)agora * 0.04) + 0.035f * sacode * tracking);
    }

    static void faixa(VertexConsumer vc, Matrix4f m, Vector3f n, boolean deTras, float sx0, float sy0, float sx1, float sy1, float z, float onde, double dist) {
        float h = (sy1 - sy0) * 0.16f;
        float meio = sy0 - h / 2.0f + (sy1 - sy0 + h) * onde;
        float fy0 = Math.max(sy0, meio - h / 2.0f);
        float fy1 = Math.min(sy1, meio + h / 2.0f);
        if (fy1 - fy0 < 1.0E-4f) {
            return;
        }
        CrtTela.imagem(vc, m, n, deTras, sx0, sy0, sx1, sy1, sx0, fy0, sx1, fy1, z, 0.0f, 0.0f, 1.0f, 1.0f, 175, 175, 175, 255, dist, 0.0f, 0L);
    }

    private static void fileira(VertexConsumer vc, Matrix4f m, Vector3f n, boolean deTras, float esq, float dir, float y0, float y1, float sx0, float sw, float sy0, float sh, float ga, float gb, float z, float u0, float v0, float u1, float v1, int r, int g, int b, int a, float k) {
        float ya = y1 + (y0 - y1) * ga;
        float yb = y1 + (y0 - y1) * gb;
        float va = v0 + (v1 - v0) * ga;
        float vb = v0 + (v1 - v0) * gb;
        for (int j = 0; j < 8; ++j) {
            float fa = (float)j / 8.0f;
            float fb = (float)(j + 1) / 8.0f;
            float xa = esq + (dir - esq) * fa;
            float xb = esq + (dir - esq) * fb;
            float ua = u0 + (u1 - u0) * fa;
            float ub = u0 + (u1 - u0) * fb;
            CrtTela.vertice(vc, m, n, xa, ya, z, ua, va, r, g, b, a, k * CrtTela.vinheta(xa, ya, deTras, sx0, sw, sy0, sh));
            CrtTela.vertice(vc, m, n, xa, yb, z, ua, vb, r, g, b, a, k * CrtTela.vinheta(xa, yb, deTras, sx0, sw, sy0, sh));
            CrtTela.vertice(vc, m, n, xb, yb, z, ub, vb, r, g, b, a, k * CrtTela.vinheta(xb, yb, deTras, sx0, sw, sy0, sh));
            CrtTela.vertice(vc, m, n, xb, ya, z, ub, va, r, g, b, a, k * CrtTela.vinheta(xb, ya, deTras, sx0, sw, sy0, sh));
        }
    }

    private static float vinheta(float x, float y, boolean deTras, float sx0, float sw, float sy0, float sh) {
        float fx = (x - sx0) / sw;
        float fy = (y - sy0) / sh;
        if (!deTras) {
            fx = 1.0f - fx;
        }
        float dx = Math.abs(fx * 2.0f - 1.0f);
        float dy = Math.abs(fy * 2.0f - 1.0f);
        float k = (float)(Math.pow(dx, 2.5) + Math.pow(dy, 2.5));
        return 1.0f - 0.36f * Math.min(k, 1.6f);
    }

    static void cantos(VertexConsumer vc, Matrix4f m, Vector3f n, boolean deTras, float sx0, float sy0, float sx1, float sy1, float z) {
        float rr = (sy1 - sy0) * 0.11f;
        CrtTela.cantoEm(vc, m, n, deTras, deTras ? sx0 : sx1, sy1, deTras ? 1.0f : -1.0f, -1.0f, rr, z);
        CrtTela.cantoEm(vc, m, n, deTras, deTras ? sx1 : sx0, sy1, deTras ? -1.0f : 1.0f, -1.0f, rr, z);
        CrtTela.cantoEm(vc, m, n, deTras, deTras ? sx0 : sx1, sy0, deTras ? 1.0f : -1.0f, 1.0f, rr, z);
        CrtTela.cantoEm(vc, m, n, deTras, deTras ? sx1 : sx0, sy0, deTras ? -1.0f : 1.0f, 1.0f, rr, z);
    }

    private static void cantoEm(VertexConsumer vc, Matrix4f m, Vector3f n, boolean deTras, float px, float py, float sx, float sy, float rr, float z) {
        float cx = px + sx * rr;
        float cy = py + sy * rr;
        for (int k = 0; k < 6; ++k) {
            double a0 = 1.5707963267948966 * (double)k / 6.0;
            double a1 = 1.5707963267948966 * (double)(k + 1) / 6.0;
            float ax = cx - sx * rr * (float)Math.cos(a0);
            float ay = cy - sy * rr * (float)Math.sin(a0);
            float bx = cx - sx * rr * (float)Math.cos(a1);
            float by = cy - sy * rr * (float)Math.sin(a1);
            float cruz = (ax - px) * (by - py) - (ay - py) * (bx - px);
            if (cruz < 0.0f != deTras) {
                CrtTela.tri(vc, m, n, px, py, ax, ay, bx, by, z);
                continue;
            }
            CrtTela.tri(vc, m, n, px, py, bx, by, ax, ay, z);
        }
    }

    private static void tri(VertexConsumer vc, Matrix4f m, Vector3f n, float x0, float y0, float x1, float y1, float x2, float y2, float z) {
        CrtTela.vertice(vc, m, n, x0, y0, z, 0.0f, 0.0f, 6, 6, 7, 255, 1.0f);
        CrtTela.vertice(vc, m, n, x1, y1, z, 0.0f, 1.0f, 6, 6, 7, 255, 1.0f);
        CrtTela.vertice(vc, m, n, x2, y2, z, 1.0f, 1.0f, 6, 6, 7, 255, 1.0f);
        CrtTela.vertice(vc, m, n, x2, y2, z, 1.0f, 0.0f, 6, 6, 7, 255, 1.0f);
    }

    private static void vertice(VertexConsumer vc, Matrix4f m, Vector3f n, float x, float y, float z, float u, float v, int r, int g, int b, int a, float k) {
        vc.m_252986_(m, x, y, z).m_6122_(Math.round((float)r * k), Math.round((float)g * k), Math.round((float)b * k), a).m_7421_(u, v).m_86008_(OverlayTexture.f_118083_).m_85969_(0xF000F0).m_5601_(n.x(), n.y(), n.z()).m_5752_();
    }
}

