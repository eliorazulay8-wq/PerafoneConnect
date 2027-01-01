/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.mojang.blaze3d.vertex.PoseStack
 *  com.mojang.blaze3d.vertex.VertexConsumer
 *  com.mojang.math.Axis
 *  javax.annotation.Nullable
 *  net.minecraft.client.Minecraft
 *  net.minecraft.client.gui.Font
 *  net.minecraft.client.gui.Font$DisplayMode
 *  net.minecraft.client.renderer.MultiBufferSource
 *  net.minecraft.network.chat.Component
 *  org.joml.Matrix4f
 *  org.joml.Vector3f
 */
package dev.cinebloco.client.render;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import dev.cinebloco.block.Controles;
import dev.cinebloco.block.ScreenBlockEntity;
import dev.cinebloco.client.render.CBRenderTypes;
import dev.cinebloco.client.render.ScreenRenderer;
import dev.cinebloco.screen.MediaProgram;
import java.util.Map;
import java.util.WeakHashMap;
import javax.annotation.Nullable;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.network.chat.Component;
import org.joml.Matrix4f;
import org.joml.Vector3f;

final class CrtOsd {
    static final long MOSTRA_MS = 2600L;
    static final long CHIADO_MS = 300L;
    private static final int VERDE = -8585334;
    private static final int[] VERDE_RGB = new int[]{124, 255, 138};
    private static final int[] SOMBRA_RGB = new int[]{31, 63, 34};
    private static final Map<ScreenBlockEntity, long[]> VISTO = new WeakHashMap<ScreenBlockEntity, long[]>();

    private CrtOsd() {
    }

    static long desde(ScreenBlockEntity ctl, Controles.Part part, long agora) {
        long[] v = VISTO.computeIfAbsent(ctl, k -> new long[]{ctl.lastKeyTime(), Long.MIN_VALUE});
        if (v[0] != ctl.lastKeyTime()) {
            v[0] = ctl.lastKeyTime();
            v[1] = agora;
        }
        return v[1] == Long.MIN_VALUE || ctl.lastKey() != part.ordinal() ? Long.MAX_VALUE : agora - v[1];
    }

    static int chiado(long ms) {
        if (ms >= 300L) {
            return 0;
        }
        return ms < 150L ? 255 : Math.round(255.0f * (float)(300L - ms) / 150.0f);
    }

    static void play(PoseStack pose, MultiBufferSource buffers, float x0, float y0, float x1, float y1, float z, boolean fromBack) {
        float h = y1 - y0;
        float margem = h * 0.08f;
        CrtOsd.texto(pose, buffers, "PLAY \u25b6", fromBack ? x0 + margem : x1 - margem, y1 - margem, z, CrtOsd.escala(h), fromBack, false);
    }

    static void canal(PoseStack pose, MultiBufferSource buffers, @Nullable MediaProgram p, float x0, float y0, float x1, float y1, float z, boolean fromBack) {
        float h = y1 - y0;
        float margem = h * 0.08f;
        String n = p == null || p.size() == 0 ? "--" : String.format("%02d", p.index() + 1);
        CrtOsd.texto(pose, buffers, "CH " + n, fromBack ? x1 - margem : x0 + margem, y1 - margem, z, CrtOsd.escala(h) * 1.5f, fromBack, true);
    }

    static void volume(PoseStack pose, MultiBufferSource buffers, Matrix4f m, Vector3f up, float volume, float x0, float y0, float x1, float y1, float z, float zSombra, boolean fromBack, boolean emissive) {
        float h = y1 - y0;
        float margem = h * 0.08f;
        float esc = CrtOsd.escala(h);
        float esq = fromBack ? x0 + margem : x1 - margem;
        float dir = fromBack ? x1 - margem : x0 + margem;
        float lado = Math.signum(dir - esq);
        int n = 20;
        int cheios = Math.round(volume * (float)n);
        float passo = Math.abs(dir - esq) / (float)n;
        float traco = passo * 0.6f;
        float b0 = y0 + h * 0.1f;
        float b1 = b0 + h * 0.055f;
        VertexConsumer vc = buffers.m_6299_(CBRenderTypes.screen(ScreenRenderer.WHITE, false, emissive));
        for (int i = 0; i < n; ++i) {
            float a = esq + lado * (float)i * passo;
            float b = a + lado * traco;
            float lo = Math.min(a, b);
            float hi = Math.max(a, b);
            if (i < cheios) {
                ScreenRenderer.quad(vc, m, up, fromBack, lo + lado * esc, b0 - esc, hi + lado * esc, b1 - esc, zSombra, 0.0f, 0.0f, 1.0f, 1.0f, SOMBRA_RGB[0], SOMBRA_RGB[1], SOMBRA_RGB[2], 255);
                ScreenRenderer.quad(vc, m, up, fromBack, lo, b0, hi, b1, z, 0.0f, 0.0f, 1.0f, 1.0f, VERDE_RGB[0], VERDE_RGB[1], VERDE_RGB[2], 255);
                continue;
            }
            ScreenRenderer.quad(vc, m, up, fromBack, lo, b0, hi, b1, z, 0.0f, 0.0f, 1.0f, 1.0f, VERDE_RGB[0], VERDE_RGB[1], VERDE_RGB[2], 56);
        }
        float topo = b1 + h * 0.035f + 8.0f * esc;
        CrtOsd.texto(pose, buffers, "VOLUME", esq, topo, z, esc, fromBack, false);
        CrtOsd.texto(pose, buffers, String.valueOf(Math.round(volume * 100.0f)), dir, topo, z, esc, fromBack, true);
    }

    private static float escala(float h) {
        return Math.max(0.0012f, h * 0.075f / 9.0f);
    }

    private static void texto(PoseStack pose, MultiBufferSource buffers, String s, float x, float topo, float z, float escala, boolean fromBack, boolean direita) {
        Font font = Minecraft.m_91087_().f_91062_;
        pose.m_85836_();
        pose.m_252880_(x, topo, z);
        if (!fromBack) {
            pose.m_252781_(Axis.f_252436_.m_252977_(180.0f));
        }
        pose.m_85841_(escala, -escala, escala);
        font.m_272077_((Component)Component.m_237113_((String)s), direita ? (float)(-font.m_92895_(s)) : 0.0f, 0.0f, -8585334, true, pose.m_85850_().m_252922_(), buffers, Font.DisplayMode.POLYGON_OFFSET, 0, 0xF000F0);
        pose.m_85849_();
    }
}

