/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.mojang.blaze3d.vertex.PoseStack
 *  com.mojang.blaze3d.vertex.PoseStack$Pose
 *  com.mojang.blaze3d.vertex.VertexConsumer
 *  javax.annotation.Nullable
 *  net.minecraft.client.Minecraft
 *  net.minecraft.client.renderer.MultiBufferSource
 *  net.minecraft.client.renderer.RenderType
 *  net.minecraft.client.renderer.texture.OverlayTexture
 *  net.minecraft.resources.ResourceLocation
 *  org.joml.Matrix4f
 *  org.joml.Vector3f
 */
package dev.cinebloco.client.render;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import dev.cinebloco.CineBloco;
import dev.cinebloco.block.ScreenBlockEntity;
import dev.cinebloco.client.media.ScreenRuntime;
import dev.cinebloco.client.render.CBRenderTypes;
import dev.cinebloco.client.render.ScreenRenderer;
import dev.cinebloco.screen.ScreenType;
import java.util.Map;
import java.util.WeakHashMap;
import javax.annotation.Nullable;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import org.joml.Matrix4f;
import org.joml.Vector3f;

final class VidaPera {
    static final ResourceLocation PERA = CineBloco.id("textures/misc/pera.png");
    private static final long BOOT_MS = 1400L;
    private static final long RESPIRA_MS = 3200L;
    private static final long ESCURECE_MS = 280L;
    private static final long APAGA_MS = 760L;
    private static final Map<ScreenBlockEntity, Estado> ESTADO = new WeakHashMap<ScreenBlockEntity, Estado>();

    private VidaPera() {
    }

    static Estado update(ScreenBlockEntity be, long now) {
        ScreenBlockEntity ctl = be.controller() != null ? be.controller() : be;
        Estado e = ESTADO.computeIfAbsent(be, k -> new Estado());
        boolean on = ctl.isOn();
        if (!e.visto || now - e.vistoEm > 1000L) {
            e.visto = true;
        } else if (on && !e.on) {
            e.boot = now;
        } else if (!on && e.on) {
            e.desligou = now;
        }
        e.on = on;
        e.vistoEm = now;
        return e;
    }

    static void lembra(Estado e, @Nullable ScreenRuntime.Content c) {
        e.ultima = c;
    }

    @Nullable
    static ScreenRuntime.Content apagando(Estado e, long now) {
        if (e.on || e.desligou <= 0L || now - e.desligou >= 280L || e.ultima == null) {
            return null;
        }
        return Minecraft.m_91087_().m_91097_().m_174786_(e.ultima.texture(), null) != null ? e.ultima : null;
    }

    static float brilho(Estado e, long now) {
        float f = Math.min(1.0f, (float)(now - e.desligou) / 280.0f);
        return 1.0f - f * f;
    }

    static int vidro(Estado e, long now) {
        if (e.on || e.desligou <= 0L) {
            return 0;
        }
        long t = now - e.desligou;
        if (t >= 760L) {
            return 0;
        }
        if (t < 280L) {
            return 255;
        }
        float f = (float)(t - 280L) / 480.0f;
        return Math.round(255.0f * (1.0f - f) * (1.0f - f));
    }

    static void render(Estado e, ScreenBlockEntity be, ScreenRuntime rt, PoseStack pose, MultiBufferSource buffers, Vector3f up, int light, float x0, float y0, float x1, float y1, float z, float dir, float eps, boolean principal, float cx, float cy, float altura, boolean emissive, long now) {
        Matrix4f m = pose.m_85850_().m_252922_();
        long t = now - e.boot;
        if (e.on && e.boot > 0L && t < 1400L) {
            float f = (float)t / 1400.0f;
            int fundo = Math.round(255.0f * Math.min(1.0f, (1.0f - f) / 0.18f));
            ScreenRenderer.quad(buffers.m_6299_(CBRenderTypes.screen(ScreenRenderer.WHITE, false, emissive)), m, up, false, x0, y0, x1, y1, z + dir * 5.0f * eps, 0.0f, 0.0f, 1.0f, 1.0f, 0, 0, 0, fundo);
            if (principal) {
                float a = f < 0.22f ? f / 0.22f : (f > 0.68f ? Math.max(0.0f, (0.84f - f) / 0.16f) : 1.0f);
                float hh = altura * 0.3f;
                float hw = hh * 0.75f;
                ScreenRenderer.quad(buffers.m_6299_(CBRenderTypes.screen(PERA, true, emissive)), m, up, false, cx - hw / 2.0f, cy - hh / 2.0f, cx + hw / 2.0f, cy + hh / 2.0f, z + dir * 6.0f * eps, 0.0f, 0.0f, 1.0f, 1.0f, 238, 240, 245, Math.round(a * 255.0f));
            }
        }
        if (rt.status() == ScreenRuntime.Status.PAUSED) {
            VidaPera.respira(be.type(), pose, buffers, light, now);
        }
    }

    private static void respira(ScreenType type, PoseStack pose, MultiBufferSource buffers, int light, long now) {
        int cor;
        float[] p;
        switch (type) {
            case TV: {
                p = new float[]{7.82f, 0.245f, 8.18f, 0.505f, 6.73f};
                cor = 10790830;
                break;
            }
            case TELAO: {
                p = new float[]{7.78f, 0.59f, 8.22f, 0.91f, 14.98f};
                cor = 10790830;
                break;
            }
            case MONITOR: {
                p = new float[]{7.72f, 3.41f, 8.28f, 4.09f, 6.48f};
                cor = 0x909399;
                break;
            }
            case MONITOR_PRETO: {
                p = new float[]{7.72f, 3.41f, 8.28f, 4.09f, 6.48f};
                cor = 2631982;
                break;
            }
            default: {
                return;
            }
        }
        double fase = (double)(now % 3200L) / 3200.0;
        int alpha = (int)Math.round((0.5 - 0.5 * Math.cos(fase * 2.0 * Math.PI)) * 0.92 * 255.0);
        if (alpha <= 2) {
            return;
        }
        float s = 0.0625f;
        float z = (p[4] - 0.01f) * s;
        float x0 = p[0] * s;
        float y0 = p[1] * s;
        float x1 = p[2] * s;
        float y1 = p[3] * s;
        int r = cor >> 16 & 0xFF;
        int g = cor >> 8 & 0xFF;
        int b = cor & 0xFF;
        VertexConsumer vc = buffers.m_6299_(RenderType.m_110473_((ResourceLocation)PERA));
        PoseStack.Pose ps = pose.m_85850_();
        float[] v = new float[]{x1, y1, 0.0f, 0.0f, x1, y0, 0.0f, 1.0f, x0, y0, 1.0f, 1.0f, x0, y1, 1.0f, 0.0f};
        for (int i = 0; i < 16; i += 4) {
            vc.m_252986_(ps.m_252922_(), v[i], v[i + 1], z).m_6122_(r, g, b, alpha).m_7421_(v[i + 2], v[i + 3]).m_86008_(OverlayTexture.f_118083_).m_85969_(light).m_252939_(ps.m_252943_(), 0.0f, 0.0f, -1.0f).m_5752_();
        }
    }

    static final class Estado {
        boolean visto;
        boolean on;
        long boot;
        long desligou;
        long vistoEm;
        @Nullable
        ScreenRuntime.Content ultima;

        Estado() {
        }
    }
}

