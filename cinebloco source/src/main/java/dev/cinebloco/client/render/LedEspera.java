/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.mojang.blaze3d.vertex.PoseStack
 *  com.mojang.blaze3d.vertex.VertexConsumer
 *  javax.annotation.Nullable
 *  net.minecraft.client.renderer.MultiBufferSource
 *  org.joml.Matrix4f
 *  org.joml.Vector3f
 */
package dev.cinebloco.client.render;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import dev.cinebloco.block.ScreenBlockEntity;
import dev.cinebloco.client.render.CBRenderTypes;
import dev.cinebloco.client.render.ScreenRenderer;
import dev.cinebloco.screen.ScreenType;
import javax.annotation.Nullable;
import net.minecraft.client.renderer.MultiBufferSource;
import org.joml.Matrix4f;
import org.joml.Vector3f;

final class LedEspera {
    private LedEspera() {
    }

    @Nullable
    private static float[] led(ScreenType t) {
        float[] fArray;
        switch (t) {
            case TV: {
                float[] fArray2 = new float[5];
                fArray2[0] = 1.0f;
                fArray2[1] = 0.3125f;
                fArray2[2] = 1.25f;
                fArray2[3] = 0.4375f;
                fArray = fArray2;
                fArray2[4] = 6.73f;
                break;
            }
            case TELAO: {
                float[] fArray3 = new float[5];
                fArray3[0] = -15.0f;
                fArray3[1] = 0.6875f;
                fArray3[2] = -14.7f;
                fArray3[3] = 0.8125f;
                fArray = fArray3;
                fArray3[4] = 14.98f;
                break;
            }
            case MONITOR: 
            case MONITOR_PRETO: {
                float[] fArray4 = new float[5];
                fArray4[0] = 1.75f;
                fArray4[1] = 3.6875f;
                fArray4[2] = 2.0f;
                fArray4[3] = 3.8125f;
                fArray = fArray4;
                fArray4[4] = 6.48f;
                break;
            }
            case TV_CRT: {
                float[] fArray5 = new float[5];
                fArray5[0] = 12.6f;
                fArray5[1] = 4.25f;
                fArray5[2] = 12.9f;
                fArray5[3] = 4.55f;
                fArray = fArray5;
                fArray5[4] = 3.24f;
                break;
            }
            default: {
                fArray = null;
            }
        }
        return fArray;
    }

    static void render(ScreenBlockEntity be, PoseStack pose, MultiBufferSource buffers, Vector3f up, boolean emissive) {
        ScreenBlockEntity ctl;
        ScreenBlockEntity screenBlockEntity = ctl = be.controller() != null ? be.controller() : be;
        if (ctl.isOn()) {
            return;
        }
        float[] p = LedEspera.led(be.type());
        if (p == null) {
            return;
        }
        float s = 0.0625f;
        float cx = (p[0] + p[2]) / 2.0f * s;
        float cy = (p[1] + p[3]) / 2.0f * s;
        float hw = (p[2] - p[0]) / 2.0f * s;
        float hh = (p[3] - p[1]) / 2.0f * s;
        float z = p[4] * s;
        VertexConsumer vc = buffers.m_6299_(CBRenderTypes.screen(ScreenRenderer.WHITE, false, emissive));
        Matrix4f m = pose.m_85850_().m_252922_();
        float halo = Math.max(hw, hh) * 1.6f;
        ScreenRenderer.quad(vc, m, up, false, cx - hw - halo, cy - hh - halo, cx + hw + halo, cy + hh + halo, z - 0.03f * s, 0.0f, 0.0f, 1.0f, 1.0f, 255, 40, 30, 40);
        ScreenRenderer.quad(vc, m, up, false, cx - hw, cy - hh, cx + hw, cy + hh, z - 0.045f * s, 0.0f, 0.0f, 1.0f, 1.0f, 225, 40, 32, 228);
    }
}

