/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.mojang.blaze3d.systems.RenderSystem
 *  com.mojang.blaze3d.vertex.PoseStack
 *  com.mojang.blaze3d.vertex.VertexSorting
 *  net.minecraft.client.Minecraft
 *  net.minecraft.client.player.LocalPlayer
 *  net.minecraft.client.renderer.MultiBufferSource
 *  net.minecraft.client.renderer.MultiBufferSource$BufferSource
 *  org.joml.Matrix3f
 *  org.joml.Matrix3fc
 *  org.joml.Matrix4f
 *  org.joml.Matrix4fc
 */
package dev.cinebloco.client.mao;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexSorting;
import dev.cinebloco.client.mao.Celular3D;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.MultiBufferSource;
import org.joml.Matrix3f;
import org.joml.Matrix3fc;
import org.joml.Matrix4f;
import org.joml.Matrix4fc;

public final class MaoAdiada {
    private static boolean pendente;
    private static boolean doZoom;
    private static int luz;
    private static final Matrix4f POSE;
    private static final Matrix4f PROJ;
    private static final Matrix3f NORMAL;

    private MaoAdiada() {
    }

    static void guardar(PoseStack ps, int luzDaMao, boolean zoom) {
        POSE.set((Matrix4fc)ps.m_85850_().m_252922_());
        NORMAL.set((Matrix3fc)ps.m_85850_().m_252943_());
        PROJ.set((Matrix4fc)RenderSystem.getProjectionMatrix());
        luz = luzDaMao;
        doZoom = zoom;
        pendente = true;
    }

    public static void desenhar() {
        if (!pendente) {
            return;
        }
        pendente = false;
        Minecraft mc = Minecraft.m_91087_();
        LocalPlayer p = mc.f_91074_;
        if (p == null) {
            return;
        }
        Matrix4f projAntes = new Matrix4f((Matrix4fc)RenderSystem.getProjectionMatrix());
        VertexSorting ordemAntes = RenderSystem.getVertexSorting();
        PoseStack mv = RenderSystem.getModelViewStack();
        mv.m_85836_();
        mv.m_166856_();
        RenderSystem.applyModelViewMatrix();
        RenderSystem.setProjectionMatrix((Matrix4f)new Matrix4f((Matrix4fc)PROJ), (VertexSorting)VertexSorting.f_276450_);
        RenderSystem.clear((int)256, (boolean)Minecraft.f_91002_);
        mc.f_91063_.m_109154_().m_109896_();
        PoseStack ps = new PoseStack();
        ps.m_85850_().m_252922_().set((Matrix4fc)POSE);
        ps.m_85850_().m_252943_().set((Matrix3fc)NORMAL);
        MultiBufferSource.BufferSource buf = mc.m_91269_().m_110104_();
        if (doZoom) {
            Celular3D.desenharZoom(ps, (MultiBufferSource)buf, luz, p);
        } else {
            Celular3D.desenharNaMao(ps, (MultiBufferSource)buf, luz, p);
        }
        buf.m_109911_();
        mc.f_91063_.m_109154_().m_109891_();
        mv.m_85849_();
        RenderSystem.applyModelViewMatrix();
        RenderSystem.setProjectionMatrix((Matrix4f)projAntes, (VertexSorting)ordemAntes);
        RenderSystem.clear((int)256, (boolean)Minecraft.f_91002_);
    }

    static {
        POSE = new Matrix4f();
        PROJ = new Matrix4f();
        NORMAL = new Matrix3f();
    }
}

