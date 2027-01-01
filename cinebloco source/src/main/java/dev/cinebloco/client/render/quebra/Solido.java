/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  javax.annotation.Nullable
 *  net.minecraft.client.renderer.texture.TextureAtlasSprite
 *  org.joml.Quaternionf
 *  org.joml.Quaternionfc
 *  org.joml.Vector3f
 *  org.joml.Vector3fc
 */
package dev.cinebloco.client.render.quebra;

import javax.annotation.Nullable;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import org.joml.Quaternionf;
import org.joml.Quaternionfc;
import org.joml.Vector3f;
import org.joml.Vector3fc;

final class Solido {
    static final int BAIXO = 0;
    static final int CIMA = 1;
    static final int NORTE = 2;
    static final int SUL = 3;
    static final int OESTE = 4;
    static final int LESTE = 5;
    static final int[][][] CANTOS = new int[][][]{new int[][]{{-1, -1, 1}, {-1, -1, -1}, {1, -1, -1}, {1, -1, 1}}, new int[][]{{-1, 1, -1}, {-1, 1, 1}, {1, 1, 1}, {1, 1, -1}}, new int[][]{{1, 1, -1}, {1, -1, -1}, {-1, -1, -1}, {-1, 1, -1}}, new int[][]{{-1, 1, 1}, {-1, -1, 1}, {1, -1, 1}, {1, 1, 1}}, new int[][]{{-1, 1, -1}, {-1, -1, -1}, {-1, -1, 1}, {-1, 1, 1}}, new int[][]{{1, 1, 1}, {1, -1, 1}, {1, -1, -1}, {1, 1, -1}}};
    static final float[][] NORMAIS = new float[][]{{0.0f, -1.0f, 0.0f}, {0.0f, 1.0f, 0.0f}, {0.0f, 0.0f, -1.0f}, {0.0f, 0.0f, 1.0f}, {-1.0f, 0.0f, 0.0f}, {1.0f, 0.0f, 0.0f}};
    private static final int[] OPOSTA = new int[]{1, 0, 3, 2, 5, 4};
    final String nome;
    final Vector3f centro;
    final Quaternionf giro;
    final float hx;
    final float hy;
    final float hz;
    final float[][] uv;
    final int[] tinta;
    final TextureAtlasSprite folha;

    Solido(String nome, Vector3f centro, Quaternionf giro, float hx, float hy, float hz, float[][] uv, int[] tinta, TextureAtlasSprite folha) {
        this.nome = nome;
        this.centro = centro;
        this.giro = giro;
        this.hx = hx;
        this.hy = hy;
        this.hz = hz;
        this.uv = uv;
        this.tinta = tinta;
        this.folha = folha;
    }

    static Solido liso(String nome, Vector3f centro, float hx, float hy, float hz, TextureAtlasSprite folha, float u, float v) {
        float[][] uv = new float[6][];
        for (int f = 0; f < 6; ++f) {
            uv[f] = new float[]{u, v, u, v, u, v, u, v};
        }
        return new Solido(nome, centro, new Quaternionf(), hx, hy, hz, uv, new int[]{-1, -1, -1, -1, -1, -1}, folha);
    }

    static Solido caixa(String nome, float x0, float y0, float z0, float x1, float y1, float z1, TextureAtlasSprite folha, int frente, float[] daFrente, float[] dosLados) {
        float[][] uv = new float[6][];
        for (int f = 0; f < 6; ++f) {
            float[] r = f == frente ? daFrente : dosLados;
            uv[f] = new float[]{r[0], r[1], r[0], r[3], r[2], r[3], r[2], r[1]};
        }
        return new Solido(nome, new Vector3f((x0 + x1) / 32.0f, (y0 + y1) / 32.0f, (z0 + z1) / 32.0f), new Quaternionf(), Math.max(0.0015f, (x1 - x0) / 32.0f), Math.max(0.0015f, (y1 - y0) / 32.0f), Math.max(0.0015f, (z1 - z0) / 32.0f), uv, new int[]{-1, -1, -1, -1, -1, -1}, folha);
    }

    Solido refeita(Vector3f centro, float hx, float hy, float hz) {
        return new Solido(this.nome, centro, new Quaternionf(), hx, hy, hz, this.uv, this.tinta, this.folha);
    }

    Solido beirada(int f, boolean atras) {
        float[] base = this.face(f);
        if (base == null) {
            return this;
        }
        float u = (base[0] + base[2] + base[4] + base[6]) / 4.0f;
        float v = (base[1] + base[3] + base[5] + base[7]) / 4.0f;
        float[][] novo = new float[6][];
        for (int g = 0; g < 6; ++g) {
            float[] fArray;
            boolean troca;
            boolean bl = troca = g != f && (atras || g != OPOSTA[f]);
            if (troca) {
                float[] fArray2 = new float[8];
                fArray2[0] = u;
                fArray2[1] = v;
                fArray2[2] = u;
                fArray2[3] = v;
                fArray2[4] = u;
                fArray2[5] = v;
                fArray2[6] = u;
                fArray = fArray2;
                fArray2[7] = v;
            } else {
                fArray = this.uv[g];
            }
            novo[g] = fArray;
        }
        return new Solido(this.nome, this.centro, this.giro, this.hx, this.hy, this.hz, novo, new int[]{-1, -1, -1, -1, -1, -1}, this.folha);
    }

    @Nullable
    float[] face(int f) {
        if (this.uv[f] != null) {
            return this.uv[f];
        }
        if (this.uv[OPOSTA[f]] != null) {
            return this.uv[OPOSTA[f]];
        }
        for (float[] u : this.uv) {
            if (u == null) continue;
            return u;
        }
        return null;
    }

    float meia(int eixo) {
        return eixo == 0 ? this.hx : (eixo == 1 ? this.hy : this.hz);
    }

    int fino() {
        return this.hx <= this.hy && this.hx <= this.hz ? 0 : (this.hy <= this.hz ? 1 : 2);
    }

    int comprido() {
        return this.hx >= this.hy && this.hx >= this.hz ? 0 : (this.hy >= this.hz ? 1 : 2);
    }

    Solido pedaco(float x0, float x1, float y0, float y1, float z0, float z1) {
        float[] f0 = new float[]{x0, y0, z0};
        float[] f1 = new float[]{x1, y1, z1};
        float[][] novo = new float[6][];
        for (int f = 0; f < 6; ++f) {
            float[] base = this.face(f);
            if (base == null) continue;
            int[] c0 = CANTOS[f][0];
            int[] cs = CANTOS[f][3];
            int[] ct = CANTOS[f][1];
            float[] sai = new float[8];
            for (int k = 0; k < 4; ++k) {
                int[] c = CANTOS[f][k];
                float s = 0.0f;
                float t = 0.0f;
                for (int e = 0; e < 3; ++e) {
                    float p = (c[e] < 0 ? f0[e] : f1[e]) * 2.0f - 1.0f;
                    if (cs[e] != c0[e]) {
                        s = (p - (float)c0[e]) / (float)(cs[e] - c0[e]);
                    }
                    if (ct[e] == c0[e]) continue;
                    t = (p - (float)c0[e]) / (float)(ct[e] - c0[e]);
                }
                sai[k * 2] = base[0] + s * (base[6] - base[0]) + t * (base[2] - base[0]);
                sai[k * 2 + 1] = base[1] + s * (base[7] - base[1]) + t * (base[3] - base[1]);
            }
            novo[f] = sai;
        }
        Vector3f desvio = new Vector3f((x0 + x1 - 1.0f) * this.hx, (y0 + y1 - 1.0f) * this.hy, (z0 + z1 - 1.0f) * this.hz);
        this.giro.transform(desvio);
        return new Solido(this.nome, new Vector3f((Vector3fc)this.centro).add((Vector3fc)desvio), new Quaternionf((Quaternionfc)this.giro), (x1 - x0) * this.hx, (y1 - y0) * this.hy, (z1 - z0) * this.hz, novo, this.tinta, this.folha);
    }
}

