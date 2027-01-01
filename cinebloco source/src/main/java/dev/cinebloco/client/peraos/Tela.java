/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.mojang.blaze3d.pipeline.TextureTarget
 *  com.mojang.blaze3d.platform.GlStateManager
 *  com.mojang.blaze3d.systems.RenderSystem
 *  com.mojang.blaze3d.vertex.BufferBuilder
 *  com.mojang.blaze3d.vertex.BufferBuilder$RenderedBuffer
 *  com.mojang.blaze3d.vertex.BufferUploader
 *  com.mojang.blaze3d.vertex.DefaultVertexFormat
 *  com.mojang.blaze3d.vertex.PoseStack
 *  com.mojang.blaze3d.vertex.Tesselator
 *  com.mojang.blaze3d.vertex.VertexFormat$Mode
 *  com.mojang.blaze3d.vertex.VertexSorting
 *  net.minecraft.Util
 *  net.minecraft.client.Minecraft
 *  net.minecraft.client.gui.Font
 *  net.minecraft.client.gui.GuiGraphics
 *  net.minecraft.client.renderer.GameRenderer
 *  net.minecraft.resources.ResourceLocation
 *  net.minecraftforge.client.ForgeHooksClient
 *  org.joml.Matrix4f
 *  org.joml.Matrix4fc
 *  org.joml.Vector3f
 */
package dev.cinebloco.client.peraos;

import com.mojang.blaze3d.pipeline.TextureTarget;
import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.BufferUploader;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.Tesselator;
import com.mojang.blaze3d.vertex.VertexFormat;
import com.mojang.blaze3d.vertex.VertexSorting;
import dev.cinebloco.CineBloco;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.List;
import net.minecraft.Util;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.client.ForgeHooksClient;
import org.joml.Matrix4f;
import org.joml.Matrix4fc;
import org.joml.Vector3f;

public final class Tela {
    public static final int S = 3;
    private static final Tela CELULAR = new Tela(Modelo.CELULAR);
    private static final Tela TABLET = new Tela(Modelo.TABLET);
    private static final Tela POD = new Tela(Modelo.POD);
    public final Modelo modelo;
    public final int w;
    public final int h;
    private TextureTarget imagem;
    private GuiGraphics g;
    private Font font;
    private Matrix4f projAntes;
    private VertexSorting ordemAntes;
    private final Deque<int[]> recortes = new ArrayDeque<int[]>();
    public static final ResourceLocation DIGITOS = CineBloco.id("textures/peraos/digitos.png");
    private static final String ORDEM = "0123456789:";
    private final TextureTarget[] camadas = new TextureTarget[2];
    private final TextureTarget[] borrao = new TextureTarget[4];
    private final Deque<int[]> recortesAntes = new ArrayDeque<int[]>();
    private int camadaAtiva = -1;

    public static Tela de(Modelo m) {
        return m == Modelo.TABLET ? TABLET : (m == Modelo.POD ? POD : CELULAR);
    }

    private Tela(Modelo m) {
        this.modelo = m;
        this.w = m.w;
        this.h = m.h;
    }

    public int texturaId() {
        return this.imagem == null ? 0 : this.imagem.m_83975_();
    }

    public void comecar(GuiGraphics gg) {
        Minecraft mc = Minecraft.m_91087_();
        if (this.imagem == null) {
            this.imagem = new TextureTarget(this.w * 3, this.h * 3, true, Minecraft.f_91002_);
            this.imagem.m_83931_(0.0f, 0.0f, 0.0f, 1.0f);
            this.imagem.m_83936_(9729);
        }
        this.g = gg;
        this.font = mc.f_91062_;
        this.g.m_280262_();
        this.projAntes = new Matrix4f((Matrix4fc)RenderSystem.getProjectionMatrix());
        this.ordemAntes = RenderSystem.getVertexSorting();
        this.imagem.m_83954_(Minecraft.f_91002_);
        this.imagem.m_83947_(true);
        RenderSystem.setProjectionMatrix((Matrix4f)new Matrix4f().setOrtho(0.0f, (float)this.w, (float)this.h, 0.0f, 1000.0f, ForgeHooksClient.getGuiFarPlane()), (VertexSorting)VertexSorting.f_276633_);
        PoseStack mv = RenderSystem.getModelViewStack();
        mv.m_85836_();
        mv.m_166856_();
        mv.m_252880_(0.0f, 0.0f, 1000.0f - ForgeHooksClient.getGuiFarPlane());
        RenderSystem.applyModelViewMatrix();
        this.recortes.clear();
    }

    public void terminar() {
        this.g.m_280262_();
        if (!this.recortes.isEmpty()) {
            this.recortes.clear();
            RenderSystem.disableScissor();
        }
        RenderSystem.colorMask((boolean)false, (boolean)false, (boolean)false, (boolean)true);
        RenderSystem.clearColor((float)0.0f, (float)0.0f, (float)0.0f, (float)1.0f);
        RenderSystem.clear((int)16384, (boolean)Minecraft.f_91002_);
        RenderSystem.colorMask((boolean)true, (boolean)true, (boolean)true, (boolean)true);
        RenderSystem.setProjectionMatrix((Matrix4f)this.projAntes, (VertexSorting)this.ordemAntes);
        RenderSystem.getModelViewStack().m_85849_();
        RenderSystem.applyModelViewMatrix();
        Minecraft.m_91087_().m_91385_().m_83947_(true);
        RenderSystem.setShaderColor((float)1.0f, (float)1.0f, (float)1.0f, (float)1.0f);
    }

    public GuiGraphics g() {
        return this.g;
    }

    public Font fonte() {
        return this.font;
    }

    public void ret(int x, int y, int ww, int hh, int argb) {
        if (ww <= 0 || hh <= 0 || argb >>> 24 == 0) {
            return;
        }
        this.g.m_280509_(x, y, x + ww, y + hh, argb);
    }

    public void arred(int x, int y, int ww, int hh, int r, int argb) {
        if (ww <= 0 || hh <= 0 || argb >>> 24 == 0) {
            return;
        }
        r = Math.max(0, Math.min(r, Math.min(ww, hh) / 2));
        for (int j = 0; j < r; ++j) {
            int d = Tela.recuo(r, (float)(r - j) - 0.5f);
            this.g.m_280509_(x + d, y + j, x + ww - d, y + j + 1, argb);
            this.g.m_280509_(x + d, y + hh - 1 - j, x + ww - d, y + hh - j, argb);
        }
        if (hh - 2 * r > 0) {
            this.g.m_280509_(x, y + r, x + ww, y + hh - r, argb);
        }
    }

    public void cantos(int x, int y, int ww, int hh, int r, int fundo) {
        this.cantos(x, y, ww, hh, r, fundo, fundo);
    }

    public void cantos(int x, int y, int ww, int hh, int r, int cima, int baixo) {
        r = Math.max(0, Math.min(r, Math.min(ww, hh) / 2));
        for (int j = 0; j < r; ++j) {
            int d = Tela.recuo(r, (float)(r - j) - 0.5f);
            if (d <= 0) continue;
            this.ret(x, y + j, d, 1, cima);
            this.ret(x + ww - d, y + j, d, 1, cima);
            this.ret(x, y + hh - 1 - j, d, 1, baixo);
            this.ret(x + ww - d, y + hh - 1 - j, d, 1, baixo);
        }
    }

    public static int corDaFaixa(int y, int hh, int cima, int baixo, int n, int yy) {
        int i = 0;
        for (int k = n - 1; k >= 0; --k) {
            if (y + hh * k / n > yy) continue;
            i = k;
            break;
        }
        return Tela.mistura(cima, baixo, n <= 1 ? 0.0f : (float)i / (float)(n - 1));
    }

    private static int recuo(int r, float dy) {
        return (int)Math.ceil((double)r - Math.sqrt(Math.max(0.0f, (float)(r * r) - dy * dy)) - (double)0.01f);
    }

    public void contorno(int x, int y, int ww, int hh, int r, int argb) {
        if (ww <= 0 || hh <= 0 || argb >>> 24 == 0) {
            return;
        }
        r = Math.max(0, Math.min(r, Math.min(ww, hh) / 2));
        for (int j = 0; j < hh; ++j) {
            int d = Tela.recuoLinha(j, hh, r);
            if (j == 0 || j == hh - 1) {
                this.g.m_280509_(x + d, y + j, x + ww - d, y + j + 1, argb);
                continue;
            }
            int fora = Tela.recuoLinha(j < hh / 2 ? j - 1 : j + 1, hh, r);
            int ate = Math.max(d + 1, fora);
            this.g.m_280509_(x + d, y + j, x + ate, y + j + 1, argb);
            this.g.m_280509_(x + ww - ate, y + j, x + ww - d, y + j + 1, argb);
        }
    }

    static int recuoLinha(int j, int hh, int r) {
        float dy = j < r ? (float)(r - j) - 0.5f : (j >= hh - r ? (float)(j - (hh - r)) + 0.5f : 0.0f);
        return dy > 0.0f ? Tela.recuo(r, dy) : 0;
    }

    public void faixas(int x, int y, int ww, int hh, int cima, int baixo, int n) {
        for (int i = 0; i < n; ++i) {
            int y0 = y + hh * i / n;
            int y1 = y + hh * (i + 1) / n;
            this.ret(x, y0, ww, y1 - y0, Tela.mistura(cima, baixo, n <= 1 ? 0.0f : (float)i / (float)(n - 1)));
        }
    }

    public static int mistura(int a, int b, float f) {
        int r = 0;
        for (int s = 0; s < 32; s += 8) {
            int ca = a >>> s & 0xFF;
            int cb = b >>> s & 0xFF;
            r |= (Math.round((float)ca + (float)(cb - ca) * f) & 0xFF) << s;
        }
        return r;
    }

    public void linhaH(int x, int y, int ww, int argb) {
        this.ret(x, y, ww, 1, argb);
    }

    public void texto(String s, float x, float y, int argb, float k, boolean sombra) {
        if (s == null || s.isEmpty() || argb >>> 24 < 4) {
            return;
        }
        this.g.m_280168_().m_85836_();
        this.g.m_280168_().m_252880_(x, y, 0.0f);
        this.g.m_280168_().m_85841_(k, k, 1.0f);
        if (sombra) {
            this.g.m_280056_(this.font, s, 1, 1, argb & 0xFF000000 | (argb & 0xFCFCFC) >> 2, false);
        }
        this.g.m_280056_(this.font, s, 0, 0, argb, false);
        this.g.m_280168_().m_85849_();
    }

    public void texto(String s, float x, float y, int argb, float k) {
        this.texto(s, x, y, argb, k, false);
    }

    public void meio(String s, float y, int argb, float k, boolean sombra) {
        this.texto(s, ((float)this.w - this.largura(s, k)) / 2.0f, y, argb, k, sombra);
    }

    public void meioDe(String s, float x0, float larg, float y, int argb, float k, boolean sombra) {
        this.texto(s, x0 + (larg - this.largura(s, k)) / 2.0f, y, argb, k, sombra);
    }

    public float largura(String s, float k) {
        return (float)this.font.m_92895_(s) * k;
    }

    public String cabe(String s, float larg, float k) {
        if (this.largura(s, k) <= larg) {
            return s;
        }
        String r = this.font.m_92834_(s, (int)(larg / k - (float)this.font.m_92895_("...")));
        return r.stripTrailing() + "...";
    }

    public List<String> quebrar(String s, float larg, float k, int max) {
        ArrayList<String> out = new ArrayList<String>();
        if (s == null || s.isEmpty() || max <= 0) {
            return out;
        }
        String resto = s.strip();
        while (!resto.isEmpty() && out.size() < max) {
            if (this.largura(resto, k) <= larg) {
                out.add(resto);
                return out;
            }
            if (out.size() == max - 1) {
                out.add(this.cabe(resto, larg, k));
                return out;
            }
            String cabe = this.font.m_92834_(resto, (int)(larg / k));
            int corte = cabe.lastIndexOf(32);
            if (corte <= 0) {
                corte = Math.max(1, cabe.length());
            }
            out.add(resto.substring(0, corte).stripTrailing());
            resto = resto.substring(corte).stripLeading();
        }
        return out;
    }

    public void carregando(int cx, int cy, int argb) {
        int[][] p = new int[][]{{0, -4}, {3, -3}, {4, 0}, {3, 3}, {0, 4}, {-3, 3}, {-4, 0}, {-3, -3}};
        int frente = (int)(Util.m_137550_() / 90L % 8L);
        int a = argb >>> 24;
        for (int i = 0; i < 8; ++i) {
            int atras = (frente - i + 8) % 8;
            float f = atras == 0 ? 1.0f : Math.max(0.15f, 0.75f - (float)atras * 0.12f);
            this.ret(cx + p[i][0], cy + p[i][1], 1, 1, (int)((float)a * f) << 24 | argb & 0xFFFFFF);
        }
    }

    public void xis(int x, int y, int n, int argb) {
        for (int i = 0; i < n; ++i) {
            this.ret(x + i, y + i, 1, 1, argb);
            if (n - 1 - i == i) continue;
            this.ret(x + n - 1 - i, y + i, 1, 1, argb);
        }
    }

    public void img(ResourceLocation tex, int x, int y, int ww, int hh, int tw, int th) {
        this.g.m_280411_(tex, x, y, ww, hh, 0.0f, 0.0f, tw, th, tw, th);
    }

    public void imgParte(ResourceLocation tex, float x, float y, float ww, float hh, float u, float v, int uw, int vh, int tw, int th) {
        this.g.m_280168_().m_85836_();
        this.g.m_280168_().m_252880_(x, y, 0.0f);
        this.g.m_280168_().m_85841_(ww / (float)uw, hh / (float)vh, 1.0f);
        this.g.m_280163_(tex, 0, 0, u, v, uw, vh, tw, th);
        this.g.m_280168_().m_85849_();
    }

    public void imgVirada(ResourceLocation tex, float x, float y, float ww, float hh) {
        this.g.m_280262_();
        RenderSystem.setShader(GameRenderer::m_172817_);
        RenderSystem.setShaderTexture((int)0, (ResourceLocation)tex);
        Matrix4f m = this.g.m_280168_().m_85850_().m_252922_();
        BufferBuilder bb = Tesselator.m_85913_().m_85915_();
        bb.m_166779_(VertexFormat.Mode.QUADS, DefaultVertexFormat.f_85817_);
        bb.m_252986_(m, x, y, 0.0f).m_7421_(0.0f, 1.0f).m_5752_();
        bb.m_252986_(m, x, y + hh, 0.0f).m_7421_(0.0f, 0.0f).m_5752_();
        bb.m_252986_(m, x + ww, y + hh, 0.0f).m_7421_(1.0f, 0.0f).m_5752_();
        bb.m_252986_(m, x + ww, y, 0.0f).m_7421_(1.0f, 1.0f).m_5752_();
        BufferUploader.m_231202_((BufferBuilder.RenderedBuffer)bb.m_231175_());
    }

    public void imgQuad(ResourceLocation tex, float[] c, float u0, float v0, float u1, float v1, float alfaCima, float alfaBaixo, int n) {
        this.g.m_280262_();
        RenderSystem.setShader(GameRenderer::m_172820_);
        RenderSystem.setShaderTexture((int)0, (ResourceLocation)tex);
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        Matrix4f m = this.g.m_280168_().m_85850_().m_252922_();
        BufferBuilder bb = Tesselator.m_85913_().m_85915_();
        bb.m_166779_(VertexFormat.Mode.QUADS, DefaultVertexFormat.f_85819_);
        for (int i = 0; i < n; ++i) {
            float a = (float)i / (float)n;
            float b = (float)(i + 1) / (float)n;
            float ua = u0 + (u1 - u0) * a;
            float ub = u0 + (u1 - u0) * b;
            bb.m_252986_(m, Tela.lerp(c[0], c[6], a), Tela.lerp(c[1], c[7], a), 0.0f).m_7421_(ua, v0).m_85950_(1.0f, 1.0f, 1.0f, alfaCima).m_5752_();
            bb.m_252986_(m, Tela.lerp(c[2], c[4], a), Tela.lerp(c[3], c[5], a), 0.0f).m_7421_(ua, v1).m_85950_(1.0f, 1.0f, 1.0f, alfaBaixo).m_5752_();
            bb.m_252986_(m, Tela.lerp(c[2], c[4], b), Tela.lerp(c[3], c[5], b), 0.0f).m_7421_(ub, v1).m_85950_(1.0f, 1.0f, 1.0f, alfaBaixo).m_5752_();
            bb.m_252986_(m, Tela.lerp(c[0], c[6], b), Tela.lerp(c[1], c[7], b), 0.0f).m_7421_(ub, v0).m_85950_(1.0f, 1.0f, 1.0f, alfaCima).m_5752_();
        }
        BufferUploader.m_231202_((BufferBuilder.RenderedBuffer)bb.m_231175_());
    }

    private static float lerp(float a, float b, float t) {
        return a + (b - a) * t;
    }

    public void imgCor(ResourceLocation tex, int x, int y, int ww, int hh, int tw, int th, int argb) {
        this.g.m_280262_();
        this.g.m_280246_((float)(argb >> 16 & 0xFF) / 255.0f, (float)(argb >> 8 & 0xFF) / 255.0f, (float)(argb & 0xFF) / 255.0f, (float)(argb >>> 24) / 255.0f);
        RenderSystem.enableBlend();
        this.img(tex, x, y, ww, hh, tw, th);
        this.g.m_280262_();
        this.g.m_280246_(1.0f, 1.0f, 1.0f, 1.0f);
    }

    private static int digL(char c) {
        return c == ':' ? 3 : 9;
    }

    private static int digX(char c) {
        int i = ORDEM.indexOf(c);
        return i < 0 ? 0 : Math.min(i, 10) * 9;
    }

    public static int larguraRelogio(String s, int k) {
        int l = 0;
        for (int i = 0; i < s.length(); ++i) {
            l += (Tela.digL(s.charAt(i)) + 1) * k;
        }
        return Math.max(0, l - k);
    }

    public void relogio(String s, int x, int y, int k, int argb) {
        this.g.m_280262_();
        this.g.m_280246_((float)(argb >> 16 & 0xFF) / 255.0f, (float)(argb >> 8 & 0xFF) / 255.0f, (float)(argb & 0xFF) / 255.0f, (float)(argb >>> 24) / 255.0f);
        RenderSystem.enableBlend();
        int cx = x;
        for (int i = 0; i < s.length(); ++i) {
            char c = s.charAt(i);
            if (ORDEM.indexOf(c) < 0) continue;
            this.g.m_280411_(DIGITOS, cx, y, Tela.digL(c) * k, 16 * k, (float)Tela.digX(c), 0.0f, Tela.digL(c), 16, 93, 16);
            cx += (Tela.digL(c) + 1) * k;
        }
        this.g.m_280262_();
        this.g.m_280246_(1.0f, 1.0f, 1.0f, 1.0f);
    }

    public void cursor(float x, float y, boolean apertando) {
        int d = apertando ? 7 : 9;
        this.g.m_280168_().m_85836_();
        this.g.m_280168_().m_252880_(x - (float)d / 2.0f, y - (float)d / 2.0f, 0.0f);
        this.arred(0, 0, d, d, d / 2, apertando ? -1723578545 : 1720619161);
        this.contorno(0, 0, d, d, d / 2, apertando ? -419430401 : -1275068417);
        this.g.m_280168_().m_85849_();
    }

    public void camada(int i) {
        this.g.m_280262_();
        if (this.camadas[i] == null) {
            this.camadas[i] = new TextureTarget(this.w * 3, this.h * 3, true, Minecraft.f_91002_);
            this.camadas[i].m_83931_(0.0f, 0.0f, 0.0f, 1.0f);
            this.camadas[i].m_83936_(9729);
        }
        this.recortesAntes.clear();
        this.recortesAntes.addAll(this.recortes);
        this.recortes.clear();
        RenderSystem.disableScissor();
        this.camadas[i].m_83954_(Minecraft.f_91002_);
        this.camadas[i].m_83947_(true);
        this.camadaAtiva = i;
    }

    public void fimCamada() {
        this.g.m_280262_();
        if (!this.recortes.isEmpty()) {
            this.recortes.clear();
            RenderSystem.disableScissor();
        }
        RenderSystem.colorMask((boolean)false, (boolean)false, (boolean)false, (boolean)true);
        RenderSystem.clearColor((float)0.0f, (float)0.0f, (float)0.0f, (float)1.0f);
        RenderSystem.clear((int)16384, (boolean)Minecraft.f_91002_);
        RenderSystem.colorMask((boolean)true, (boolean)true, (boolean)true, (boolean)true);
        this.imagem.m_83947_(true);
        this.camadaAtiva = -1;
        this.recortes.addAll(this.recortesAntes);
        this.recortesAntes.clear();
        int[] r = this.recortes.peek();
        if (r != null) {
            this.aplicar(r);
        }
    }

    public void comporCamada(int i, float x, float y, float ww, float hh, int jx, int jy, int jw, int jh, int r, float a) {
        TextureTarget c = this.camadas[i];
        if (c == null || jw <= 0 || jh <= 0 || ww <= 0.0f || hh <= 0.0f || a <= 0.003f) {
            return;
        }
        this.g.m_280262_();
        r = Math.max(0, Math.min(r, Math.min(jw, jh) / 2));
        RenderSystem.setShader(GameRenderer::m_172817_);
        RenderSystem.setShaderTexture((int)0, (int)c.m_83975_());
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        RenderSystem.setShaderColor((float)1.0f, (float)1.0f, (float)1.0f, (float)Math.min(1.0f, a));
        Matrix4f m = this.g.m_280168_().m_85850_().m_252922_();
        BufferBuilder bb = Tesselator.m_85913_().m_85915_();
        bb.m_166779_(VertexFormat.Mode.QUADS, DefaultVertexFormat.f_85817_);
        for (int j = 0; j < r; ++j) {
            int d = Tela.recuo(r, (float)(r - j) - 0.5f);
            Tela.faixa(bb, m, jx + d, jy + j, jx + jw - d, jy + j + 1, x, y, ww, hh);
            Tela.faixa(bb, m, jx + d, jy + jh - 1 - j, jx + jw - d, jy + jh - j, x, y, ww, hh);
        }
        Tela.faixa(bb, m, jx, jy + r, jx + jw, jy + jh - r, x, y, ww, hh);
        BufferUploader.m_231202_((BufferBuilder.RenderedBuffer)bb.m_231175_());
        RenderSystem.setShaderColor((float)1.0f, (float)1.0f, (float)1.0f, (float)1.0f);
    }

    private static void faixa(BufferBuilder bb, Matrix4f m, float x0, float y0, float x1, float y1, float x, float y, float ww, float hh) {
        if (x1 <= x0 || y1 <= y0) {
            return;
        }
        float u0 = (x0 - x) / ww;
        float u1 = (x1 - x) / ww;
        float v0 = 1.0f - (y0 - y) / hh;
        float v1 = 1.0f - (y1 - y) / hh;
        bb.m_252986_(m, x0, y0, 0.0f).m_7421_(u0, v0).m_5752_();
        bb.m_252986_(m, x0, y1, 0.0f).m_7421_(u0, v1).m_5752_();
        bb.m_252986_(m, x1, y1, 0.0f).m_7421_(u1, v1).m_5752_();
        bb.m_252986_(m, x1, y0, 0.0f).m_7421_(u1, v0).m_5752_();
    }

    public void imgAlfa(ResourceLocation tex, float x, float y, float ww, float hh, int tw, int th, float a) {
        if (a <= 0.003f) {
            return;
        }
        this.g.m_280262_();
        this.g.m_280246_(1.0f, 1.0f, 1.0f, Math.min(1.0f, a));
        RenderSystem.enableBlend();
        this.imgParte(tex, x, y, ww, hh, 0.0f, 0.0f, tw, th, tw, th);
        this.g.m_280262_();
        this.g.m_280246_(1.0f, 1.0f, 1.0f, 1.0f);
    }

    public void desfocar(float forca) {
        int i;
        boolean recortando;
        TextureTarget de;
        if (forca <= 0.01f) {
            return;
        }
        this.g.m_280262_();
        TextureTarget textureTarget = de = this.camadaAtiva >= 0 ? this.camadas[this.camadaAtiva] : this.imagem;
        if (de == null) {
            return;
        }
        boolean bl = recortando = !this.recortes.isEmpty();
        if (recortando) {
            RenderSystem.disableScissor();
        }
        for (i = 0; i < this.borrao.length; ++i) {
            int bw = Math.max(1, de.f_83915_ >> i + 1);
            int bh = Math.max(1, de.f_83916_ >> i + 1);
            if (this.borrao[i] == null || this.borrao[i].f_83915_ != bw || this.borrao[i].f_83916_ != bh) {
                if (this.borrao[i] != null) {
                    this.borrao[i].m_83930_();
                }
                this.borrao[i] = new TextureTarget(bw, bh, false, Minecraft.f_91002_);
                this.borrao[i].m_83936_(9729);
            }
            Tela.copiar(i == 0 ? de : this.borrao[i - 1], this.borrao[i]);
        }
        for (i = this.borrao.length - 2; i >= 0; --i) {
            Tela.copiar(this.borrao[i + 1], this.borrao[i]);
        }
        de.m_83947_(true);
        RenderSystem.setShader(GameRenderer::m_172817_);
        RenderSystem.setShaderTexture((int)0, (int)this.borrao[0].m_83975_());
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        RenderSystem.setShaderColor((float)1.0f, (float)1.0f, (float)1.0f, (float)Math.min(1.0f, forca));
        Matrix4f m = new Matrix4f();
        BufferBuilder bb = Tesselator.m_85913_().m_85915_();
        bb.m_166779_(VertexFormat.Mode.QUADS, DefaultVertexFormat.f_85817_);
        bb.m_252986_(m, 0.0f, 0.0f, 0.0f).m_7421_(0.0f, 1.0f).m_5752_();
        bb.m_252986_(m, 0.0f, (float)this.h, 0.0f).m_7421_(0.0f, 0.0f).m_5752_();
        bb.m_252986_(m, (float)this.w, (float)this.h, 0.0f).m_7421_(1.0f, 0.0f).m_5752_();
        bb.m_252986_(m, (float)this.w, 0.0f, 0.0f).m_7421_(1.0f, 1.0f).m_5752_();
        BufferUploader.m_231202_((BufferBuilder.RenderedBuffer)bb.m_231175_());
        RenderSystem.setShaderColor((float)1.0f, (float)1.0f, (float)1.0f, (float)1.0f);
        if (recortando) {
            this.aplicar(this.recortes.peek());
        }
    }

    private static void copiar(TextureTarget de, TextureTarget para) {
        GlStateManager._glBindFramebuffer((int)36008, (int)de.f_83920_);
        GlStateManager._glBindFramebuffer((int)36009, (int)para.f_83920_);
        GlStateManager._glBlitFrameBuffer((int)0, (int)0, (int)de.f_83915_, (int)de.f_83916_, (int)0, (int)0, (int)para.f_83915_, (int)para.f_83916_, (int)16384, (int)9729);
        GlStateManager._glBindFramebuffer((int)36160, (int)0);
    }

    public void recortar(int x, int y, int ww, int hh) {
        this.g.m_280262_();
        Matrix4f m = this.g.m_280168_().m_85850_().m_252922_();
        Vector3f a = m.transformPosition(new Vector3f((float)x, (float)y, 0.0f));
        Vector3f b = m.transformPosition(new Vector3f((float)(x + ww), (float)(y + hh), 0.0f));
        int[] r = new int[]{Math.round(Math.min(a.x, b.x)), Math.round(Math.min(a.y, b.y)), Math.round(Math.max(a.x, b.x)), Math.round(Math.max(a.y, b.y))};
        int[] fora = this.recortes.peek();
        if (fora != null) {
            r = new int[]{Math.max(r[0], fora[0]), Math.max(r[1], fora[1]), Math.min(r[2], fora[2]), Math.min(r[3], fora[3])};
        }
        this.recortes.push(r);
        this.aplicar(r);
    }

    public void soltar() {
        this.g.m_280262_();
        this.recortes.poll();
        int[] r = this.recortes.peek();
        if (r == null) {
            RenderSystem.disableScissor();
        } else {
            this.aplicar(r);
        }
    }

    private void aplicar(int[] r) {
        int x0 = Math.max(0, r[0]);
        int y0 = Math.max(0, r[1]);
        int x1 = Math.min(this.w, r[2]);
        int y1 = Math.min(this.h, r[3]);
        RenderSystem.enableScissor((int)(x0 * 3), (int)((this.h - Math.max(y0, y1)) * 3), (int)(Math.max(0, x1 - x0) * 3), (int)(Math.max(0, y1 - y0) * 3));
    }

    public static enum Modelo {
        CELULAR(150, 320),
        TABLET(320, 232),
        POD(160, 120);

        public final int w;
        public final int h;

        private Modelo(int w, int h) {
            this.w = w;
            this.h = h;
        }
    }
}

