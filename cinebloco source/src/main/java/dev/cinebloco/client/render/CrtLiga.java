/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.mojang.blaze3d.vertex.VertexConsumer
 *  net.minecraft.client.renderer.MultiBufferSource
 *  org.joml.Matrix4f
 *  org.joml.Vector3f
 */
package dev.cinebloco.client.render;

import com.mojang.blaze3d.vertex.VertexConsumer;
import dev.cinebloco.block.ScreenBlockEntity;
import dev.cinebloco.client.render.CBRenderTypes;
import dev.cinebloco.client.render.ScreenRenderer;
import java.util.Map;
import java.util.WeakHashMap;
import net.minecraft.client.renderer.MultiBufferSource;
import org.joml.Matrix4f;
import org.joml.Vector3f;

final class CrtLiga {
    private static final long LIGA_MS = 380L;
    private static final long DESLIGA_MS = 650L;
    private static final Map<ScreenBlockEntity, Estado> ESTADO = new WeakHashMap<ScreenBlockEntity, Estado>();

    private CrtLiga() {
    }

    static void render(ScreenBlockEntity be, MultiBufferSource buffers, Matrix4f m, Vector3f up, boolean fromBack, float x0, float y0, float x1, float y1, float z, float dir, float eps, boolean emissive) {
        ScreenBlockEntity ctl = be.controller() != null ? be.controller() : be;
        Estado e = ESTADO.computeIfAbsent(be, k -> new Estado());
        boolean on = ctl.isOn();
        long now = System.currentTimeMillis();
        if (!e.visto || now - e.vistoEm > 1000L) {
            e.visto = true;
        } else {
            if (on && !e.on) {
                e.liga = now;
            }
            if (!on && e.on) {
                e.desliga = now;
            }
        }
        e.on = on;
        e.vistoEm = now;
        float cx = (x0 + x1) / 2.0f;
        float cy = (y0 + y1) / 2.0f;
        float w = x1 - x0;
        float h = y1 - y0;
        VertexConsumer vc = buffers.m_6299_(CBRenderTypes.screen(ScreenRenderer.WHITE, false, emissive));
        long tl = now - e.liga;
        if (on && e.liga > 0L && tl < 380L) {
            float f = (float)tl / 380.0f;
            float k2 = 1.0f - (float)Math.pow(1.0f - f, 3.0);
            float hh = Math.max(0.012f, k2) * h / 2.0f;
            float zc = z + dir * 2.6f * eps;
            ScreenRenderer.quad(vc, m, up, fromBack, x0, cy + hh, x1, y1, zc, 0.0f, 0.0f, 1.0f, 1.0f, 9, 10, 13, 255);
            ScreenRenderer.quad(vc, m, up, fromBack, x0, y0, x1, cy - hh, zc, 0.0f, 0.0f, 1.0f, 1.0f, 9, 10, 13, 255);
            ScreenRenderer.quad(vc, m, up, fromBack, x0, cy - hh, x1, cy + hh, z + dir * 3.6f * eps, 0.0f, 0.0f, 1.0f, 1.0f, 235, 240, 255, Math.round((1.0f - f) * 160.0f));
        }
        long td = now - e.desliga;
        if (!on && e.desliga > 0L && td < 650L) {
            float zc = z + dir * 3.6f * eps;
            if (td < 160L) {
                f = (float)td / 160.0f;
                float hh = (0.32f * (1.0f - f) + 0.012f) * h / 2.0f;
                ScreenRenderer.quad(vc, m, up, fromBack, x0, cy - hh, x1, cy + hh, zc, 0.0f, 0.0f, 1.0f, 1.0f, 230, 236, 255, 230);
            } else if (td < 400L) {
                f = (float)(td - 160L) / 240.0f;
                float hw = Math.max(0.03f, 1.0f - f) * w / 2.0f;
                float hh = 0.012f * h / 2.0f + 0.003f;
                ScreenRenderer.quad(vc, m, up, fromBack, cx - hw, cy - hh, cx + hw, cy + hh, zc, 0.0f, 0.0f, 1.0f, 1.0f, 240, 244, 255, 245);
            } else {
                f = (float)(td - 400L) / 250.0f;
                float r = Math.min(w, h) * 0.035f;
                ScreenRenderer.quad(vc, m, up, fromBack, cx - r, cy - r, cx + r, cy + r, zc, 0.0f, 0.0f, 1.0f, 1.0f, 250, 252, 255, Math.round((1.0f - f) * 255.0f));
            }
        }
    }

    private static final class Estado {
        boolean visto;
        boolean on;
        long liga;
        long desliga;
        long vistoEm;

        private Estado() {
        }
    }
}

