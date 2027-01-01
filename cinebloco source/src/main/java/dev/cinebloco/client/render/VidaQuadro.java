/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.core.BlockPos
 *  net.minecraft.core.Direction
 */
package dev.cinebloco.client.render;

import dev.cinebloco.block.ScreenBlockEntity;
import dev.cinebloco.screen.WallInfo;
import java.util.Map;
import java.util.WeakHashMap;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;

final class VidaQuadro {
    private static final long PASSO_MS = 80L;
    private static final long ACENDE_MS = 240L;
    private static final long CLARAO_MS = 260L;
    private static final long BRILHO_MS = 520L;
    private static final Map<ScreenBlockEntity, Estado> ESTADO = new WeakHashMap<ScreenBlockEntity, Estado>();

    private VidaQuadro() {
    }

    static Estado update(ScreenBlockEntity be) {
        Estado e = ESTADO.computeIfAbsent(be, k -> new Estado());
        ScreenBlockEntity ctl = be.controller() != null ? be.controller() : be;
        boolean on = ctl.isOn();
        WallInfo w = be.wall();
        int id = w != null ? w.id() : 0;
        long now = System.currentTimeMillis();
        if (!e.visto) {
            e.visto = true;
        } else {
            if (on && !e.on) {
                e.liga = now;
            }
            if (!on && e.on) {
                e.desliga = now;
            }
            if (id != e.wallId && id != 0) {
                e.junta = now;
            }
        }
        e.on = on;
        e.wallId = id;
        e.atraso = w == null ? 0L : VidaQuadro.distancia(be, w) * 80L;
        return e;
    }

    private static long distancia(ScreenBlockEntity be, WallInfo w) {
        Direction f = be.facing();
        BlockPos origin = w.origin(be.m_58899_(), f);
        BlockPos m = w.master();
        Direction right = WallInfo.right(f);
        int mc = (m.m_123341_() - origin.m_123341_()) * right.m_122429_() + (m.m_123343_() - origin.m_123343_()) * right.m_122431_();
        int mr = origin.m_123342_() - m.m_123342_();
        return Math.abs(w.col() - mc) + Math.abs(w.row() - mr);
    }

    static float cobre(Estado e, long now) {
        if (e.liga == 0L) {
            return 0.0f;
        }
        long t = now - e.liga - e.atraso;
        if (t < 0L) {
            return 1.0f;
        }
        return t >= 240L ? 0.0f : 1.0f - (float)t / 240.0f;
    }

    static float clarao(Estado e, long now) {
        float a = 0.0f;
        if (e.liga > 0L) {
            a = Math.max(a, VidaQuadro.pulso(now - e.liga - e.atraso, 260L) * 0.45f);
        }
        if (e.desliga > 0L) {
            a = Math.max(a, VidaQuadro.pulso(now - e.desliga - e.atraso, 260L) * 0.7f);
        }
        return a;
    }

    static float brilho(Estado e, long now) {
        return e.junta == 0L ? 0.0f : VidaQuadro.pulso(now - e.junta - e.atraso / 2L, 520L);
    }

    private static float pulso(long t, long dur) {
        if (t < 0L || t >= dur) {
            return 0.0f;
        }
        float x = (float)t / (float)dur;
        return x < 0.2f ? x / 0.2f : 1.0f - (x - 0.2f) / 0.8f;
    }

    static final class Estado {
        boolean visto;
        boolean on;
        int wallId;
        long liga;
        long desliga;
        long junta;
        long atraso;

        Estado() {
        }
    }
}

