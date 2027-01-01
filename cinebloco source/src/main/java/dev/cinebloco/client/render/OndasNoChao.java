/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.mojang.blaze3d.vertex.PoseStack$Pose
 *  com.mojang.blaze3d.vertex.VertexConsumer
 *  javax.annotation.Nullable
 *  net.minecraft.client.Minecraft
 *  net.minecraft.client.renderer.MultiBufferSource$BufferSource
 *  net.minecraft.world.phys.Vec3
 *  net.minecraftforge.client.event.RenderLevelStageEvent
 *  org.joml.Matrix3f
 *  org.joml.Matrix4f
 */
package dev.cinebloco.client.render;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import dev.cinebloco.client.render.CBRenderTypes;
import javax.annotation.Nullable;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.client.event.RenderLevelStageEvent;
import org.joml.Matrix3f;
import org.joml.Matrix4f;

public final class OndasNoChao {
    private static final int SEGS = 128;
    private static final int ONDAS = 3;
    private static final long ONDA_MS = 2400L;
    @Nullable
    private static Vec3 centro;
    private static float raio;
    private static float nivel;
    private static int cor;
    private static long mostradoEm;

    private OndasNoChao() {
    }

    public static void mostrar(Vec3 centro, float raio, int cor, float nivel) {
        OndasNoChao.centro = centro;
        OndasNoChao.raio = raio;
        OndasNoChao.cor = cor;
        OndasNoChao.nivel = nivel;
        mostradoEm = System.nanoTime();
    }

    public static void limpar() {
        centro = null;
    }

    public static void render(RenderLevelStageEvent e) {
        Vec3 c = centro;
        if (c == null || System.nanoTime() - mostradoEm > 400000000L) {
            return;
        }
        Vec3 cam = e.getCamera().m_90583_();
        PoseStack.Pose pose = e.getPoseStack().m_85850_();
        Matrix4f m = pose.m_252922_();
        Matrix3f n = pose.m_252943_();
        MultiBufferSource.BufferSource buf = Minecraft.m_91087_().m_91269_().m_110104_();
        double ox = c.f_82479_ - cam.f_82479_;
        double oy = c.f_82480_ - cam.f_82480_;
        double oz = c.f_82481_ - cam.f_82481_;
        int rgb = cor & 0xFFFFFF;
        VertexConsumer fill = buf.m_6299_(CBRenderTypes.ZONE_FILL);
        int a0 = 44 + Math.round(nivel * 20.0f);
        for (int j = 0; j < 128; ++j) {
            double t0 = Math.PI * 2 * (double)j / 128.0;
            double t1 = Math.PI * 2 * (double)(j + 1) / 128.0;
            float x0 = (float)(ox + Math.cos(t0) * (double)raio);
            float z0 = (float)(oz + Math.sin(t0) * (double)raio);
            float x1 = (float)(ox + Math.cos(t1) * (double)raio);
            float z1 = (float)(oz + Math.sin(t1) * (double)raio);
            fill.m_252986_(m, (float)ox, (float)oy, (float)oz).m_193479_(OndasNoChao.argb(a0, rgb)).m_5752_();
            fill.m_252986_(m, (float)ox, (float)oy, (float)oz).m_193479_(OndasNoChao.argb(a0, rgb)).m_5752_();
            fill.m_252986_(m, x1, (float)oy, z1).m_193479_(OndasNoChao.argb(a0 / 2, rgb)).m_5752_();
            fill.m_252986_(m, x0, (float)oy, z0).m_193479_(OndasNoChao.argb(a0 / 2, rgb)).m_5752_();
        }
        buf.m_109912_(CBRenderTypes.ZONE_FILL);
        VertexConsumer fx = buf.m_6299_(CBRenderTypes.ZONE_FILL);
        float y1 = (float)oy + 0.002f;
        float y2 = (float)oy + 0.004f;
        OndasNoChao.faixa(fx, m, ox, y1, oz, raio, 0.22, OndasNoChao.argb(112, 724240));
        OndasNoChao.faixa(fx, m, ox, y2, oz, raio, 0.09, OndasNoChao.argb(240, OndasNoChao.claro(rgb)));
        long agora = System.currentTimeMillis();
        for (int w = 0; w < 3; ++w) {
            double t = (double)((agora + (long)w * 2400L / 3L) % 2400L) / 2400.0;
            double r = 0.5 + t * ((double)raio - 0.5);
            int a = (int)Math.round((double)(144.0f + 96.0f * nivel) * Math.min(1.0, t / 0.12) * (1.0 - t * 0.85));
            if (a <= 3) continue;
            OndasNoChao.faixa(fx, m, ox, y2, oz, r, 0.06 + 0.05 * (1.0 - t), OndasNoChao.argb(a, rgb));
        }
        buf.m_109912_(CBRenderTypes.ZONE_FILL);
        VertexConsumer lx = buf.m_6299_(CBRenderTypes.ZONE_LINES_XRAY);
        OndasNoChao.anel(lx, m, n, ox, oy, oz, raio, OndasNoChao.argb(64, rgb), true);
        buf.m_109912_(CBRenderTypes.ZONE_LINES_XRAY);
    }

    private static void faixa(VertexConsumer vc, Matrix4f m, double ox, float y, double oz, double r, double largura, int argb) {
        int segs = Math.max(48, Math.min(256, (int)Math.round(r * 12.0)));
        double r0 = Math.max(0.01, r - largura / 2.0);
        double r1 = r + largura / 2.0;
        for (int j = 0; j < segs; ++j) {
            double t0 = Math.PI * 2 * (double)j / (double)segs;
            double t1 = Math.PI * 2 * (double)(j + 1) / (double)segs;
            double c0 = Math.cos(t0);
            double s0 = Math.sin(t0);
            double c1 = Math.cos(t1);
            double s1 = Math.sin(t1);
            vc.m_252986_(m, (float)(ox + c0 * r0), y, (float)(oz + s0 * r0)).m_193479_(argb).m_5752_();
            vc.m_252986_(m, (float)(ox + c1 * r0), y, (float)(oz + s1 * r0)).m_193479_(argb).m_5752_();
            vc.m_252986_(m, (float)(ox + c1 * r1), y, (float)(oz + s1 * r1)).m_193479_(argb).m_5752_();
            vc.m_252986_(m, (float)(ox + c0 * r1), y, (float)(oz + s0 * r1)).m_193479_(argb).m_5752_();
        }
    }

    private static void anel(VertexConsumer vc, Matrix4f m, Matrix3f n, double ox, double oy, double oz, double r, int argb, boolean tracejado) {
        int segs = Math.max(48, Math.min(256, (int)Math.round(r * 12.0)));
        float px = 0.0f;
        float pz = 0.0f;
        for (int j = 0; j <= segs; ++j) {
            double t = Math.PI * 2 * (double)j / (double)segs;
            float x = (float)(ox + Math.cos(t) * r);
            float z = (float)(oz + Math.sin(t) * r);
            if (!(j <= 0 || tracejado && (j & 1) == 0)) {
                OndasNoChao.linha(vc, m, n, argb, px, (float)oy, pz, x, (float)oy, z);
            }
            px = x;
            pz = z;
        }
    }

    private static void linha(VertexConsumer vc, Matrix4f m, Matrix3f n, int argb, float x0, float y0, float z0, float x1, float y1, float z1) {
        float dx = x1 - x0;
        float dy = y1 - y0;
        float dz = z1 - z0;
        float len = (float)Math.sqrt(dx * dx + dy * dy + dz * dz);
        if (len < 1.0E-6f) {
            return;
        }
        int al = argb >>> 24;
        int r = argb >> 16 & 0xFF;
        int g = argb >> 8 & 0xFF;
        int b = argb & 0xFF;
        vc.m_252986_(m, x0, y0, z0).m_6122_(r, g, b, al).m_252939_(n, dx / len, dy / len, dz / len).m_5752_();
        vc.m_252986_(m, x1, y1, z1).m_6122_(r, g, b, al).m_252939_(n, dx / len, dy / len, dz / len).m_5752_();
    }

    private static int claro(int rgb) {
        int r = rgb >> 16 & 0xFF;
        int g = rgb >> 8 & 0xFF;
        int b = rgb & 0xFF;
        return r + (255 - r) * 35 / 100 << 16 | g + (255 - g) * 35 / 100 << 8 | b + (255 - b) * 35 / 100;
    }

    private static int argb(int a, int rgb) {
        return Math.max(0, Math.min(255, a)) << 24 | rgb & 0xFFFFFF;
    }
}

