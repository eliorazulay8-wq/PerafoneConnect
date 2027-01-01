/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.mojang.blaze3d.platform.GlStateManager
 *  com.mojang.blaze3d.platform.NativeImage
 *  com.mojang.blaze3d.platform.NativeImage$Format
 *  com.mojang.blaze3d.systems.RenderSystem
 *  javax.annotation.Nullable
 *  net.minecraft.client.Minecraft
 *  net.minecraft.client.renderer.texture.AbstractTexture
 *  net.minecraft.client.renderer.texture.DynamicTexture
 *  net.minecraft.client.renderer.texture.TextureManager
 *  net.minecraft.resources.ResourceLocation
 */
package dev.cinebloco.client.render.quebra;

import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.platform.NativeImage;
import com.mojang.blaze3d.systems.RenderSystem;
import dev.cinebloco.CineBloco;
import dev.cinebloco.block.ScreenBlockEntity;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;
import javax.annotation.Nullable;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.AbstractTexture;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.client.renderer.texture.TextureManager;
import net.minecraft.resources.ResourceLocation;

public final class Imagem {
    private static final Map<ScreenBlockEntity, Vista> VISTAS = new WeakHashMap<ScreenBlockEntity, Vista>();
    private static final List<Foto> VIVAS = new ArrayList<Foto>();
    private static int conta;

    private Imagem() {
    }

    public static void vista(ScreenBlockEntity be, ResourceLocation textura, float xEsq, float xDir, float yBase, float yTopo, float u0, float v0, float u1, float v1, float brilho, float cx, float cy) {
        Vista v = VISTAS.computeIfAbsent(be, k -> new Vista());
        v.textura = textura;
        v.xEsq = xEsq;
        v.xDir = xDir;
        v.yBase = yBase;
        v.yTopo = yTopo;
        v.u0 = u0;
        v.v0 = v0;
        v.u1 = u1;
        v.v1 = v1;
        v.brilho = brilho;
        v.cx = cx;
        v.cy = cy;
        v.quando = System.currentTimeMillis();
    }

    @Nullable
    static Foto tirar(@Nullable ScreenBlockEntity be) {
        if (be == null || !RenderSystem.isOnRenderThread()) {
            return null;
        }
        Vista v = VISTAS.get((Object)be);
        long agora = System.currentTimeMillis();
        if (v == null || v.textura == null || agora - v.quando > 400L) {
            return null;
        }
        for (Foto f : new ArrayList<Foto>(VIVAS)) {
            if (agora - f.nasceu <= 15000L) continue;
            f.soltar();
        }
        try {
            TextureManager tm = Minecraft.m_91087_().m_91097_();
            AbstractTexture t = tm.m_174786_(v.textura, null);
            if (t == null) {
                return null;
            }
            RenderSystem.bindTexture((int)t.m_117963_());
            int w = GlStateManager._getTexLevelParameter((int)3553, (int)0, (int)4096);
            int h = GlStateManager._getTexLevelParameter((int)3553, (int)0, (int)4097);
            if (w <= 0 || h <= 0 || (long)w * (long)h > 2400000L) {
                return null;
            }
            NativeImage img = new NativeImage(NativeImage.Format.RGBA, w, h, false);
            img.m_85045_(0, true);
            DynamicTexture copia = new DynamicTexture(img);
            copia.m_117960_(true, false);
            ResourceLocation onde = CineBloco.id("dynamic/quebra_" + conta++);
            tm.m_118495_(onde, (AbstractTexture)copia);
            Vista dela = new Vista();
            dela.textura = onde;
            dela.xEsq = v.xEsq;
            dela.xDir = v.xDir;
            dela.yBase = v.yBase;
            dela.yTopo = v.yTopo;
            dela.u0 = v.u0;
            dela.v0 = v.v0;
            dela.u1 = v.u1;
            dela.v1 = v.v1;
            dela.brilho = v.brilho;
            dela.cx = v.cx;
            dela.cy = v.cy;
            Foto f = new Foto(onde, dela);
            VIVAS.add(f);
            return f;
        }
        catch (RuntimeException e) {
            CineBloco.LOG.warn("CineBloco: a foto da tela n\u00e3o saiu (os cacos v\u00e3o s\u00f3 de vidro): {}", (Object)e.toString());
            return null;
        }
    }

    static void conferir(@Nullable Foto f) {
        if (f != null && f.usos <= 0) {
            f.soltar();
        }
    }

    static final class Vista {
        ResourceLocation textura;
        float xEsq;
        float xDir;
        float yBase;
        float yTopo;
        float u0;
        float v0;
        float u1;
        float v1;
        float brilho;
        float cx;
        float cy;
        long quando;

        Vista() {
        }
    }

    static final class Foto {
        final ResourceLocation onde;
        final Vista vista;
        private final long nasceu = System.currentTimeMillis();
        private int usos;
        private boolean solta;

        Foto(ResourceLocation onde, Vista vista) {
            this.onde = onde;
            this.vista = vista;
        }

        void pega() {
            ++this.usos;
        }

        void larga() {
            if (--this.usos <= 0) {
                this.soltar();
            }
        }

        private void soltar() {
            if (this.solta) {
                return;
            }
            this.solta = true;
            Minecraft.m_91087_().m_91097_().m_118513_(this.onde);
            VIVAS.remove(this);
        }
    }
}

