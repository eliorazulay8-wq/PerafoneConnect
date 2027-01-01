/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.core.Direction
 *  net.minecraft.util.Mth
 *  net.minecraft.world.phys.shapes.Shapes
 *  net.minecraft.world.phys.shapes.VoxelShape
 */
package dev.cinebloco.screen;

import dev.cinebloco.screen.ScreenType;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import net.minecraft.core.Direction;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

public final class TvTamanho {
    public static final int[] POLEGADAS = new int[]{32, 43, 55, 65, 75, 85, 100, 120};
    public static final int PADRAO = 65;
    private static final float BASE = 43.0f;
    private static final float CX0 = 0.0f;
    private static final float CX1 = 16.0f;
    private static final float CY1 = 9.84375f;
    private static final float CZ0 = 6.75f;
    private static final float CZ1 = 9.5f;
    private static final Map<Integer, VoxelShape> FORMAS = new ConcurrentHashMap<Integer, VoxelShape>();

    private TvTamanho() {
    }

    public static float escala(int polegadas) {
        return (float)polegadas / 43.0f;
    }

    public static float padrao() {
        return TvTamanho.escala(65);
    }

    public static float minimo() {
        return TvTamanho.escala(POLEGADAS[0]);
    }

    public static float maximo() {
        return TvTamanho.escala(POLEGADAS[POLEGADAS.length - 1]);
    }

    public static int passo(float k) {
        if (!Float.isFinite(k)) {
            return TvTamanho.indice(43);
        }
        int best = 0;
        float d = Float.MAX_VALUE;
        for (int i = 0; i < POLEGADAS.length; ++i) {
            float e = Math.abs(TvTamanho.escala(POLEGADAS[i]) - k);
            if (!(e < d)) continue;
            d = e;
            best = i;
        }
        return best;
    }

    public static int indice(int polegadas) {
        for (int i = 0; i < POLEGADAS.length; ++i) {
            if (POLEGADAS[i] != polegadas) continue;
            return i;
        }
        return 1;
    }

    public static float ajustar(float k) {
        return TvTamanho.escala(POLEGADAS[TvTamanho.passo(k)]);
    }

    public static int polegadas(float k) {
        return POLEGADAS[TvTamanho.passo(k)];
    }

    public static float altura(float k) {
        return 9.84375f * k / 16.0f;
    }

    public static String medidas(float k, boolean virgula) {
        String s = String.format(Locale.ROOT, "%.1f \u00d7 %.1f", Float.valueOf(k), Float.valueOf(TvTamanho.altura(k)));
        return virgula ? s.replace('.', ',') : s;
    }

    public static float x(float x, float k) {
        return 8.0f + (x - 8.0f) * k;
    }

    public static float y(float y, float k) {
        return y * k;
    }

    public static float z(float z, float k) {
        return 8.0f + (z - 8.0f) * k;
    }

    public static ScreenType.Rect rect(ScreenType.Rect r, float k) {
        if (Math.abs(k - 1.0f) < 1.0E-4f) {
            return r;
        }
        return new ScreenType.Rect(TvTamanho.x(r.x0(), k), TvTamanho.y(r.y0(), k), TvTamanho.x(r.x1(), k), TvTamanho.y(r.y1(), k), TvTamanho.z(r.z(), k));
    }

    public static int colunas(float k) {
        return k > 1.001f ? 3 : 1;
    }

    public static int fileiras(float k) {
        return 9.84375f * k > 16.01f ? 2 : 1;
    }

    public static boolean ocupa(float k, int lado, boolean cima) {
        if (lado != 1 && TvTamanho.colunas(k) < 3) {
            return false;
        }
        return !cima || TvTamanho.fileiras(k) > 1;
    }

    public static VoxelShape forma(Direction facing, float k, int lado, boolean cima) {
        int p = TvTamanho.passo(k);
        int chave = ((facing.ordinal() * 16 + p) * 4 + lado) * 2 + (cima ? 1 : 0);
        return FORMAS.computeIfAbsent(chave, c -> {
            float kk = TvTamanho.escala(POLEGADAS[p]);
            float ox = (float)(lado - 1) * 16.0f;
            float oy = cima ? 16.0f : 0.0f;
            float x0 = Math.max(TvTamanho.x(0.0f, kk), ox);
            float x1 = Math.min(TvTamanho.x(16.0f, kk), ox + 16.0f);
            float y0 = Math.max(0.0f, oy);
            float y1 = Math.min(TvTamanho.y(9.84375f, kk), oy + 16.0f);
            float z0 = Mth.m_14036_((float)TvTamanho.z(6.75f, kk), (float)0.0f, (float)16.0f);
            float z1 = Mth.m_14036_((float)TvTamanho.z(9.5f, kk), (float)0.0f, (float)16.0f);
            if (x1 - x0 < 0.01f || y1 - y0 < 0.01f || z1 - z0 < 0.01f) {
                return Shapes.m_83040_();
            }
            return ScreenType.rotateBox(new float[]{x0 - ox, y0 - oy, z0, x1 - ox, y1 - oy, z1}, facing);
        });
    }
}

