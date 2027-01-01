/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.mojang.blaze3d.pipeline.RenderTarget
 *  com.mojang.blaze3d.pipeline.TextureTarget
 *  com.mojang.blaze3d.platform.GlStateManager
 *  com.mojang.blaze3d.platform.NativeImage
 *  com.mojang.blaze3d.systems.RenderSystem
 *  javax.annotation.Nullable
 *  net.minecraft.Util
 *  net.minecraft.client.Minecraft
 *  net.minecraft.client.Screenshot
 *  net.minecraft.client.renderer.texture.AbstractTexture
 *  net.minecraft.resources.ResourceLocation
 *  net.minecraft.server.packs.resources.ResourceManager
 *  net.minecraftforge.api.distmarker.Dist
 *  net.minecraftforge.client.event.RenderGuiEvent$Pre
 *  net.minecraftforge.client.event.RenderLevelStageEvent
 *  net.minecraftforge.client.event.RenderLevelStageEvent$Stage
 *  net.minecraftforge.eventbus.api.EventPriority
 *  net.minecraftforge.eventbus.api.SubscribeEvent
 *  net.minecraftforge.fml.common.Mod$EventBusSubscriber
 *  net.minecraftforge.fml.common.Mod$EventBusSubscriber$Bus
 */
package dev.cinebloco.client.peraos;

import com.mojang.blaze3d.pipeline.RenderTarget;
import com.mojang.blaze3d.pipeline.TextureTarget;
import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.platform.NativeImage;
import com.mojang.blaze3d.systems.RenderSystem;
import dev.cinebloco.CineBloco;
import dev.cinebloco.client.mao.MaoAdiada;
import dev.cinebloco.client.render.ShaderCompat;
import java.util.function.Consumer;
import javax.annotation.Nullable;
import net.minecraft.Util;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Screenshot;
import net.minecraft.client.renderer.texture.AbstractTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RenderGuiEvent;
import net.minecraftforge.client.event.RenderLevelStageEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid="cinebloco", value={Dist.CLIENT}, bus=Mod.EventBusSubscriber.Bus.FORGE)
public final class Visor {
    public static final ResourceLocation TEXTURA = CineBloco.id("peraos/visor");
    @Nullable
    private static TextureTarget imagem;
    private static boolean registrada;
    private static long pedidoEm;
    private static float aspecto;
    private static float zoom;
    private static int largura;
    private static int altura;
    @Nullable
    private static Consumer<NativeImage> foto;

    private Visor() {
    }

    public static ResourceLocation pedir(int w, int h, float zoom) {
        pedidoEm = Util.m_137550_();
        aspecto = (float)w / (float)h;
        Visor.zoom = Math.max(1.0f, zoom);
        largura = w * 3;
        altura = h * 3;
        if (!registrada) {
            Minecraft.m_91087_().m_91097_().m_118495_(TEXTURA, new AbstractTexture(){

                public void m_6704_(ResourceManager manager) {
                }

                public int m_117963_() {
                    return imagem != null ? imagem.m_83975_() : super.m_117963_();
                }

                public void m_117964_() {
                }

                public void close() {
                }
            });
            registrada = true;
        }
        return TEXTURA;
    }

    public static void proporcao(int w, int h) {
        aspecto = (float)w / (float)h;
        zoom = 1.0f;
    }

    public static boolean pronto() {
        return imagem != null;
    }

    public static void fotografar(Consumer<NativeImage> pronta) {
        foto = pronta;
    }

    public static boolean adiarAparelho() {
        return ShaderCompat.shaderPackInUse() && (Util.m_137550_() - pedidoEm < 300L || foto != null);
    }

    @SubscribeEvent
    public static void mundo(RenderLevelStageEvent e) {
        if (e.getStage() != RenderLevelStageEvent.Stage.AFTER_LEVEL) {
            return;
        }
        if (ShaderCompat.shaderPackInUse()) {
            return;
        }
        Visor.copiar();
    }

    @SubscribeEvent(priority=EventPriority.HIGHEST)
    public static void depoisDoShader(RenderGuiEvent.Pre e) {
        if (!ShaderCompat.shaderPackInUse()) {
            return;
        }
        Visor.copiar();
        MaoAdiada.desenhar();
    }

    private static void copiar() {
        boolean visor;
        Consumer<NativeImage> f = foto;
        boolean bl = visor = Util.m_137550_() - pedidoEm < 300L;
        if (!visor && f == null) {
            return;
        }
        RenderTarget main = Minecraft.m_91087_().m_91385_();
        int fh = main.f_83916_;
        float ch = (float)fh / zoom;
        float cw = ch * aspecto;
        int fw = main.f_83915_;
        if (cw > (float)fw / zoom) {
            cw = (float)fw / zoom;
            ch = cw / aspecto;
        }
        int x0 = Math.round(((float)fw - cw) / 2.0f);
        int y0 = Math.round(((float)fh - ch) / 2.0f);
        int x1 = Math.round((float)x0 + cw);
        int y1 = Math.round((float)y0 + ch);
        if (visor) {
            if (imagem == null || Visor.imagem.f_83915_ != largura || Visor.imagem.f_83916_ != altura) {
                if (imagem != null) {
                    imagem.m_83930_();
                }
                imagem = new TextureTarget(largura, altura, false, Minecraft.f_91002_);
                imagem.m_83936_(9729);
            }
            GlStateManager._glBindFramebuffer((int)36008, (int)main.f_83920_);
            GlStateManager._glBindFramebuffer((int)36009, (int)Visor.imagem.f_83920_);
            GlStateManager._glBlitFrameBuffer((int)x0, (int)y0, (int)x1, (int)y1, (int)0, (int)0, (int)largura, (int)altura, (int)16384, (int)9729);
            GlStateManager._glBindFramebuffer((int)36160, (int)Visor.imagem.f_83920_);
            RenderSystem.colorMask((boolean)false, (boolean)false, (boolean)false, (boolean)true);
            RenderSystem.clearColor((float)0.0f, (float)0.0f, (float)0.0f, (float)1.0f);
            RenderSystem.clear((int)16384, (boolean)Minecraft.f_91002_);
            RenderSystem.colorMask((boolean)true, (boolean)true, (boolean)true, (boolean)true);
            main.m_83947_(false);
        }
        if (f != null) {
            foto = null;
            NativeImage tudo = Screenshot.m_92279_((RenderTarget)main);
            int ow = x1 - x0;
            int oh = y1 - y0;
            float k = Math.max(Math.min(1.0f, 1600.0f / (float)Math.max(ow, oh)), Math.min(4.0f, 1080.0f / (float)Math.max(ow, oh)));
            NativeImage saida = new NativeImage(Math.max(1, Math.round((float)ow * k)), Math.max(1, Math.round((float)oh * k)), false);
            tudo.m_85034_(x0, fh - y1, ow, oh, saida);
            tudo.close();
            f.accept(saida);
        }
    }

    static {
        aspecto = 0.46875f;
        zoom = 1.0f;
        largura = 450;
        altura = 960;
    }
}

