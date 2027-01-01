/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.mojang.blaze3d.vertex.PoseStack
 *  com.mojang.blaze3d.vertex.PoseStack$Pose
 *  com.mojang.blaze3d.vertex.VertexConsumer
 *  com.mojang.math.Axis
 *  net.minecraft.client.renderer.MultiBufferSource
 *  net.minecraft.client.renderer.RenderType
 *  net.minecraft.client.renderer.texture.OverlayTexture
 *  net.minecraft.resources.ResourceLocation
 *  net.minecraft.world.level.block.state.BlockState
 *  net.minecraft.world.level.block.state.properties.Property
 */
package dev.cinebloco.client.render;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import dev.cinebloco.CineBloco;
import dev.cinebloco.block.ScreenBlock;
import dev.cinebloco.block.ScreenBlockEntity;
import dev.cinebloco.client.media.MediaManager;
import dev.cinebloco.client.media.ScreenRuntime;
import dev.cinebloco.client.render.ScreenRenderer;
import java.util.Map;
import java.util.WeakHashMap;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.Property;

final class CaixaRenderer {
    private static final ResourceLocation TEX = CineBloco.id("textures/block/caixa_partes.png");
    private static final float Z0 = 10.5f;
    private static final float CX = 8.0f;
    private static final float CY = 4.9f;
    private static final float CONE_R = 3.13f;
    private static final float BRILHO_R = 3.98f;
    private static final float[] CONE = new float[]{0.0f, 0.0f, 32.0f, 32.0f};
    private static final float[] BRILHO = new float[]{32.0f, 0.0f, 32.0f, 32.0f};
    private static final Map<ScreenBlockEntity, Anim> ANIM = new WeakHashMap<ScreenBlockEntity, Anim>();
    private static final float[] BANDS = new float[16];

    private CaixaRenderer() {
    }

    static void render(ScreenBlockEntity be, PoseStack pose, MultiBufferSource buffers, int light) {
        ScreenRuntime rt = MediaManager.runtime(be);
        boolean playing = rt.status() == ScreenRuntime.Status.PLAYING;
        Anim a = ANIM.computeIfAbsent(be, k -> new Anim());
        long now = System.nanoTime();
        float dt = a.last == 0L ? 0.0f : Math.min(0.1f, (float)(now - a.last) / 1.0E9f);
        a.last = now;
        float grave = 0.0f;
        float nivel = 0.0f;
        if (playing && rt.spectrum(BANDS)) {
            for (int i = 0; i < 4; ++i) {
                grave = Math.max(grave, BANDS[i]);
            }
            float soma = 0.0f;
            for (float b : BANDS) {
                soma += b * b;
            }
            nivel = Math.min(1.0f, (float)Math.sqrt(soma / (float)BANDS.length) * 1.6f);
        }
        a.grave = a.grave + (grave - a.grave) * (1.0f - (float)Math.exp(-dt * (grave > a.grave ? 30.0f : 9.0f)));
        a.nivel = a.nivel + (nivel - a.nivel) * (1.0f - (float)Math.exp(-dt * (nivel > a.nivel ? 18.0f : 5.0f)));
        pose.m_85836_();
        ScreenRenderer.orient(pose, be.facing());
        CaixaRenderer.deitar(pose, be);
        float z = 10.44f - a.grave * 0.18f;
        CaixaRenderer.quadN(buffers.m_6299_(RenderType.m_110452_((ResourceLocation)TEX)), pose.m_85850_(), light, 4.87f, 1.77f, 11.13f, 8.030001f, z, CONE, 255);
        if (((Boolean)be.m_58900_().m_61143_((Property)ScreenBlock.LIT)).booleanValue() && a.nivel > 0.02f) {
            CaixaRenderer.quadN(buffers.m_6299_(RenderType.m_234338_((ResourceLocation)TEX)), pose.m_85850_(), 0xF000F0, 4.02f, 0.9200001f, 11.98f, 8.88f, 10.465f, BRILHO, Math.round(Math.min(1.0f, a.nivel * 1.2f) * 220.0f));
        }
        pose.m_85849_();
    }

    static void deitar(PoseStack pose, ScreenBlockEntity be) {
        BlockState s = be.m_58900_();
        if (!s.m_61138_((Property)ScreenBlock.Caixa.DEITADA) || !((Boolean)s.m_61143_((Property)ScreenBlock.Caixa.DEITADA)).booleanValue()) {
            return;
        }
        pose.m_252880_(0.9375f, -0.21875f, 0.0f);
        pose.m_252781_(Axis.f_252403_.m_252977_(90.0f));
    }

    private static void quadN(VertexConsumer vc, PoseStack.Pose p, int light, float x0, float y0, float x1, float y1, float z, float[] uv, int alpha) {
        float s = 0.0625f;
        float u0 = uv[0] / 64.0f;
        float v0 = uv[1] / 64.0f;
        float u1 = (uv[0] + uv[2]) / 64.0f;
        float v1 = (uv[1] + uv[3]) / 64.0f;
        float[] v = new float[]{x1 * s, y1 * s, z * s, u0, v0, x1 * s, y0 * s, z * s, u0, v1, x0 * s, y0 * s, z * s, u1, v1, x0 * s, y1 * s, z * s, u1, v0};
        for (int i = 0; i < 20; i += 5) {
            vc.m_252986_(p.m_252922_(), v[i], v[i + 1], v[i + 2]).m_6122_(255, 255, 255, alpha).m_7421_(v[i + 3], v[i + 4]).m_86008_(OverlayTexture.f_118083_).m_85969_(light).m_252939_(p.m_252943_(), 0.0f, 0.0f, -1.0f).m_5752_();
        }
    }

    private static final class Anim {
        float grave;
        float nivel;
        long last;

        private Anim() {
        }
    }
}

