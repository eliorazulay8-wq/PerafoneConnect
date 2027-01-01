/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.mojang.blaze3d.platform.InputConstants$Key
 *  com.mojang.blaze3d.platform.InputConstants$Type
 *  com.mojang.blaze3d.systems.RenderSystem
 *  com.mojang.blaze3d.vertex.BufferBuilder
 *  com.mojang.blaze3d.vertex.BufferBuilder$RenderedBuffer
 *  com.mojang.blaze3d.vertex.BufferUploader
 *  com.mojang.blaze3d.vertex.DefaultVertexFormat
 *  com.mojang.blaze3d.vertex.Tesselator
 *  com.mojang.blaze3d.vertex.VertexFormat$Mode
 *  net.minecraft.Util
 *  net.minecraft.client.Minecraft
 *  net.minecraft.client.gui.GuiGraphics
 *  net.minecraft.client.gui.screens.Screen
 *  net.minecraft.client.player.LocalPlayer
 *  net.minecraft.client.renderer.GameRenderer
 *  net.minecraft.network.chat.Component
 *  net.minecraft.util.Mth
 *  net.minecraft.world.item.ItemStack
 *  org.joml.Matrix4f
 *  org.lwjgl.glfw.GLFW
 */
package dev.cinebloco.client.perapod;

import com.mojang.blaze3d.platform.InputConstants;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.BufferUploader;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.Tesselator;
import com.mojang.blaze3d.vertex.VertexFormat;
import dev.cinebloco.client.ClientMp3s;
import dev.cinebloco.client.ClientPackets;
import dev.cinebloco.client.Mp3Keys;
import dev.cinebloco.client.gui.Draw;
import dev.cinebloco.client.gui.player.RadialScreen;
import dev.cinebloco.client.peraos.Tela;
import dev.cinebloco.client.perapod.PodOS;
import dev.cinebloco.client.perapod.PodSom;
import dev.cinebloco.client.perapod.PodViva;
import dev.cinebloco.client.perapod.RodaClique;
import dev.cinebloco.item.Mp3Item;
import dev.cinebloco.net.C2SMp3Control;
import dev.cinebloco.net.C2SMp3Mode;
import dev.cinebloco.net.CBNetwork;
import dev.cinebloco.screen.ControlAction;
import java.util.EnumMap;
import java.util.Locale;
import java.util.Map;
import net.minecraft.Util;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemStack;
import org.joml.Matrix4f;
import org.lwjgl.glfw.GLFW;

public class PodRoda
extends Screen {
    private static final long APARECE = 70L;
    private static final long SURGE = 140L;
    private final InputConstants.Key tecla;
    private final long abriuEm = Util.m_137550_();
    private boolean segurando;
    private boolean mexeu;
    private boolean agiu;
    private boolean girando;
    private boolean apertando;
    private boolean shiftLivre = !PodRoda.m_96638_();
    private final RodaClique roda = new RodaClique();
    private RodaClique.Zona zona = RodaClique.Zona.NADA;
    private RodaClique.Zona apertada = RodaClique.Zona.NADA;
    private final Map<RodaClique.Zona, Long> piscouEm = new EnumMap<RodaClique.Zona, Long>(RodaClique.Zona.class);
    private String aviso = "";
    private long avisoEm = -4611686018427387904L;
    private double rodaSoma;
    private float cx;
    private float cy;
    private float r;
    private float rMeio;
    private float bx;
    private float by;
    private float bw;
    private float bh;
    private float tx;
    private float ty;
    private float tw;
    private float th;

    public PodRoda(InputConstants.Key tecla) {
        super((Component)Component.m_237115_((String)"cinebloco.perapod.titulo"));
        this.tecla = tecla;
        this.segurando = RadialScreen.physicallyDown(tecla);
    }

    public boolean m_7043_() {
        return false;
    }

    protected void m_7856_() {
        GLFW.glfwSetInputMode((long)Minecraft.m_91087_().m_91268_().m_85439_(), (int)208897, (int)212994);
        this.r = Mth.m_14036_((float)((float)this.f_96544_ * 0.105f), (float)30.0f, (float)54.0f);
        this.rMeio = this.r * 0.33513513f;
        float pad = this.r * 0.17f;
        this.tw = this.r * 2.0f * 1.32f;
        this.th = this.tw * (float)Tela.Modelo.POD.h / (float)Tela.Modelo.POD.w;
        this.bw = this.tw + 2.0f * pad;
        this.cx = (float)this.f_96543_ / 2.0f;
        this.cy = (float)this.f_96544_ / 2.0f;
        float vao = this.r * 0.32f;
        this.by = this.cy - this.r - vao - this.th - pad;
        this.bh = this.cy + this.r + pad * 1.5f - this.by;
        this.bx = this.cx - this.bw / 2.0f;
        this.tx = this.cx - this.tw / 2.0f;
        this.ty = this.by + pad;
    }

    private boolean tecla() {
        return RadialScreen.physicallyDown(this.tecla);
    }

    private boolean shift() {
        if (!PodRoda.m_96638_()) {
            this.shiftLivre = true;
        }
        return this.shiftLivre && PodRoda.m_96638_();
    }

    private RodaClique.Zona zonaDoMouse() {
        Minecraft mc = Minecraft.m_91087_();
        double mx = mc.f_91067_.m_91589_() * (double)this.f_96543_ / (double)mc.m_91268_().m_85443_();
        double my = mc.f_91067_.m_91594_() * (double)this.f_96544_ / (double)mc.m_91268_().m_85444_();
        return RodaClique.zona((float)(mx - (double)this.cx) / this.r, (float)(my - (double)this.cy) / this.r, 1.0f, this.rMeio / this.r);
    }

    private void soltar() {
        boolean toque;
        this.segurando = false;
        this.zona = this.zonaDoMouse();
        if (this.zona != RodaClique.Zona.MEIO) {
            this.mexeu = true;
        }
        boolean bl = toque = !this.mexeu && !this.agiu && Util.m_137550_() - this.abriuEm < 250L;
        if (toque) {
            this.ativar(RodaClique.Zona.TOCAR, false);
        } else if (!this.agiu && !this.girando && this.zona.botao()) {
            this.ativar(this.zona, this.shift());
        }
        this.m_7379_();
    }

    public void m_86600_() {
        if (this.segurando && !this.tecla()) {
            this.soltar();
        }
        if (ClientMp3s.mine() == null) {
            this.m_7379_();
        }
    }

    private void ativar(RodaClique.Zona z, boolean shift) {
        PodOS os = PodOS.get();
        String feito = PodRoda.nome(z, shift);
        this.piscouEm.put(z, Util.m_137550_());
        switch (z) {
            case PROXIMA: {
                if (shift) {
                    PodSom.clique();
                    CBNetwork.sendToServer(new C2SMp3Control(ControlAction.SKIP, 10000L));
                    break;
                }
                os.proxima();
                break;
            }
            case ANTERIOR: {
                if (shift) {
                    PodSom.clique();
                    CBNetwork.sendToServer(new C2SMp3Control(ControlAction.SKIP, -10000L));
                    break;
                }
                os.anterior();
                break;
            }
            case TOCAR: 
            case MEIO: {
                os.tocarPausar();
                break;
            }
            case MENU: {
                PodSom.clique();
                ClientPackets.openMp3Player();
                break;
            }
            default: {
                return;
            }
        }
        this.avisar(feito);
    }

    private void avisar(String s) {
        this.aviso = s;
        this.avisoEm = Util.m_137550_();
    }

    private static String nome(RodaClique.Zona z, boolean shift) {
        String k = switch (z) {
            case RodaClique.Zona.PROXIMA -> {
                if (shift) {
                    yield "cinebloco.wheel.fwd";
                }
                yield "cinebloco.wheel.next";
            }
            case RodaClique.Zona.ANTERIOR -> {
                if (shift) {
                    yield "cinebloco.wheel.back";
                }
                yield "cinebloco.wheel.prev";
            }
            case RodaClique.Zona.TOCAR, RodaClique.Zona.MEIO -> {
                if (PodOS.tocando()) {
                    yield "cinebloco.wheel.pause";
                }
                yield "cinebloco.wheel.play";
            }
            case RodaClique.Zona.MENU -> "cinebloco.perapod.abrir_player";
            default -> "";
        };
        return k.isEmpty() ? "" : Component.m_237115_((String)k).getString();
    }

    public void m_88315_(GuiGraphics g, int mx, int my, float pt) {
        String txt;
        if (this.segurando && !this.tecla()) {
            this.soltar();
            return;
        }
        long agora = Util.m_137550_();
        float t = (float)(agora - this.abriuEm - 70L) / 140.0f;
        if (t <= 0.0f) {
            return;
        }
        float a = Draw.ease(Mth.m_14036_((float)t, (float)0.0f, (float)1.0f));
        float dx = ((float)mx - this.cx) / this.r;
        float dy = ((float)my - this.cy) / this.r;
        RodaClique.Zona z = RodaClique.zona(dx, dy, 1.0f, this.rMeio / this.r);
        if (z != RodaClique.Zona.MEIO) {
            this.mexeu = true;
        }
        this.zona = z;
        boolean preto = PodRoda.preto();
        g.m_280168_().m_85836_();
        float s = 0.94f + 0.06f * Draw.easeOutBack(Mth.m_14036_((float)t, (float)0.0f, (float)1.0f));
        g.m_280168_().m_252880_(this.cx, this.cy, 0.0f);
        g.m_280168_().m_85841_(s, s, 1.0f);
        g.m_280168_().m_252880_(-this.cx, -this.cy, 0.0f);
        this.corpo(g, a, preto);
        this.tela(g, a);
        this.rodaDesenho(g, a, preto, agora);
        g.m_280168_().m_85849_();
        String string = agora - this.avisoEm < 900L ? this.aviso : (txt = this.zona.botao() ? PodRoda.nome(this.zona, this.shift()) : "");
        if (!txt.isEmpty()) {
            float ty2 = this.by + this.bh + 8.0f;
            float w = this.f_96547_.m_92895_(txt) + 12;
            Draw.round(g, this.cx - w / 2.0f, ty2 - 3.0f, w, 14.0f, 7.0f, Draw.alpha(-804253420, a));
            g.m_280056_(this.f_96547_, txt, (int)(this.cx - (float)this.f_96547_.m_92895_(txt) / 2.0f), (int)ty2, Draw.alpha(-920587, a), false);
        }
        Draw.disc(g, mx, my, 3.2f, Draw.alpha(-1441787628, a));
        Draw.disc(g, mx, my, 2.2f, Draw.alpha(-1, a));
    }

    public void m_280273_(GuiGraphics g) {
    }

    private static boolean preto() {
        LocalPlayer p = Minecraft.m_91087_().f_91074_;
        if (p == null) {
            return false;
        }
        if (Mp3Item.is(p.m_21205_())) {
            return Mp3Item.preto(p.m_21205_());
        }
        if (Mp3Item.is(p.m_21206_())) {
            return Mp3Item.preto(p.m_21206_());
        }
        for (ItemStack st : p.m_150109_().f_35974_) {
            if (!Mp3Item.is(st)) continue;
            return Mp3Item.preto(st);
        }
        return false;
    }

    private void corpo(GuiGraphics g, float a, boolean preto) {
        float rr = this.r * 0.32f;
        Draw.shadow(g, this.bx, this.by, this.bw, this.bh, rr, 6, (int)(14.0f * a));
        Draw.round(g, this.bx, this.by, this.bw, this.bh, rr, Draw.alpha(preto ? -11908271 : -1512722, a), Draw.alpha(preto ? -13882062 : -3881010, a));
        Draw.outline(g, this.bx, this.by, this.bw, this.bh, rr, 1.0f, Draw.alpha(preto ? -10592153 : -526086, a * 0.8f));
        Draw.round(g, this.tx - 2.5f, this.ty - 2.5f, this.tw + 5.0f, this.th + 5.0f, 3.0f, Draw.alpha(-15987698, a));
    }

    private void tela(GuiGraphics g, float a) {
        if (!PodViva.viva()) {
            Draw.round(g, this.tx, this.ty, this.tw, this.th, 1.5f, Draw.alpha(-15066336, a), Draw.alpha(-15856111, a));
            return;
        }
        g.m_280262_();
        RenderSystem.setShader(GameRenderer::m_172820_);
        RenderSystem.setShaderTexture((int)0, (int)Tela.de(Tela.Modelo.POD).texturaId());
        RenderSystem.enableBlend();
        Matrix4f m = g.m_280168_().m_85850_().m_252922_();
        BufferBuilder bb = Tesselator.m_85913_().m_85915_();
        bb.m_166779_(VertexFormat.Mode.QUADS, DefaultVertexFormat.f_85819_);
        bb.m_252986_(m, this.tx, this.ty, 0.0f).m_7421_(0.0f, 1.0f).m_85950_(1.0f, 1.0f, 1.0f, a).m_5752_();
        bb.m_252986_(m, this.tx, this.ty + this.th, 0.0f).m_7421_(0.0f, 0.0f).m_85950_(1.0f, 1.0f, 1.0f, a).m_5752_();
        bb.m_252986_(m, this.tx + this.tw, this.ty + this.th, 0.0f).m_7421_(1.0f, 0.0f).m_85950_(1.0f, 1.0f, 1.0f, a).m_5752_();
        bb.m_252986_(m, this.tx + this.tw, this.ty, 0.0f).m_7421_(1.0f, 1.0f).m_85950_(1.0f, 1.0f, 1.0f, a).m_5752_();
        BufferUploader.m_231202_((BufferBuilder.RenderedBuffer)bb.m_231175_());
    }

    private void rodaDesenho(GuiGraphics g, float a, boolean preto, long agora) {
        int anel = preto ? -14869216 : -394759;
        int anelFora = preto ? -15461354 : -1447188;
        int letra = preto ? -7697260 : -7368039;
        int letraFunda = preto ? -3552303 : -11249826;
        Draw.disc(g, this.cx, this.cy, this.r + 1.2f, Draw.alpha(preto ? -15856112 : -4604733, a * 0.6f));
        Draw.ring(g, this.cx, this.cy, this.rMeio, this.r, 0.0f, (float)Math.PI * 2, Draw.alpha(anel, a), Draw.alpha(anelFora, a));
        float[][] setores = new float[][]{{-0.75f, -0.25f}, {-0.25f, 0.25f}, {0.25f, 0.75f}, {0.75f, 1.25f}};
        RodaClique.Zona[] ordem = new RodaClique.Zona[]{RodaClique.Zona.MENU, RodaClique.Zona.PROXIMA, RodaClique.Zona.TOCAR, RodaClique.Zona.ANTERIOR};
        for (int i = 0; i < 4; ++i) {
            long pisca;
            RodaClique.Zona z = ordem[i];
            float f = (z == this.zona ? 0.75f : 0.0f) + (this.apertando && z == this.apertada ? 0.45f : 0.0f) + Math.max(0.0f, 1.0f - (float)(pisca = agora - this.piscouEm.getOrDefault((Object)z, -4611686018427387904L)) / 260.0f) * 0.8f;
            if (f <= 0.01f) continue;
            float a0 = setores[i][0] * (float)Math.PI;
            float a1 = setores[i][1] * (float)Math.PI;
            Draw.ring(g, this.cx, this.cy, this.rMeio + 1.0f, this.r - 0.5f, a0, a1, Draw.alpha(preto ? 0x3CFFFFFF : 0x26000000, a * Math.min(1.0f, f)), Draw.alpha(preto ? 0x50FFFFFF : 0x3A000000, a * Math.min(1.0f, f)));
        }
        float m = (this.r + this.rMeio) / 2.0f;
        float k = this.r / 54.0f;
        int cMenu = Draw.alpha(this.zona == RodaClique.Zona.MENU ? letraFunda : letra, a);
        String menu = Component.m_237115_((String)"cinebloco.perapod.menu").getString();
        Draw.text(g, this.f_96547_, menu, this.cx - (float)this.f_96547_.m_92895_(menu) * 0.9f * k / 2.0f, this.cy - m - 3.5f * k, cMenu, 0.9f * k, false);
        PodRoda.proxima(g, this.cx + m, this.cy, k, Draw.alpha(this.zona == RodaClique.Zona.PROXIMA ? letraFunda : letra, a), 1);
        PodRoda.proxima(g, this.cx - m, this.cy, k, Draw.alpha(this.zona == RodaClique.Zona.ANTERIOR ? letraFunda : letra, a), -1);
        PodRoda.tocarPausar(g, this.cx, this.cy + m, k, Draw.alpha(this.zona == RodaClique.Zona.TOCAR ? letraFunda : letra, a));
        long piscaMeio = agora - this.piscouEm.getOrDefault((Object)RodaClique.Zona.MEIO, -4611686018427387904L);
        boolean fundo = this.zona == RodaClique.Zona.MEIO && (this.apertando || piscaMeio < 200L);
        Draw.disc(g, this.cx, this.cy, this.rMeio + 0.8f, Draw.alpha(preto ? -16053491 : -3552046, a));
        Draw.ring(g, this.cx, this.cy, 0.0f, this.rMeio, 0.0f, (float)Math.PI * 2, Draw.alpha(fundo ? (preto ? -13750476 : -2499616) : (preto ? -12566200 : -1184015), a), Draw.alpha(preto ? -13421510 : -2236188, a));
    }

    private static void proxima(GuiGraphics g, float x, float y, float k, int cor, int dir) {
        float h = 6.2f * k;
        float w = 4.6f * k;
        float gap = 0.2f * k;
        float x0 = x - (float)dir * (w + gap + 0.9f * k) / 1.0f;
        for (int i = 0; i < 2; ++i) {
            float bx = x0 + (float)(dir * i) * (w * 0.92f);
            Draw.convex(g, new float[]{bx, y - h / 2.0f, bx + (float)dir * w, y, bx, y + h / 2.0f}, cor);
        }
        float barra = x0 + (float)dir * (2.0f * w * 0.92f + 0.3f * k);
        Draw.round(g, Math.min(barra, barra + (float)dir * 1.3f * k), y - h / 2.0f, 1.3f * k, h, 0.0f, cor);
    }

    private static void tocarPausar(GuiGraphics g, float x, float y, float k, int cor) {
        float h = 6.0f * k;
        float w = 4.6f * k;
        float x0 = x - 4.6f * k;
        Draw.convex(g, new float[]{x0, y - h / 2.0f, x0 + w, y, x0, y + h / 2.0f}, cor);
        Draw.round(g, x0 + w + 1.2f * k, y - h / 2.0f, 1.3f * k, h, 0.0f, cor);
        Draw.round(g, x0 + w + 3.4f * k, y - h / 2.0f, 1.3f * k, h, 0.0f, cor);
    }

    public boolean m_6375_(double mx, double my, int button) {
        if (button != 0) {
            return super.m_6375_(mx, my, button);
        }
        float dx = (float)(mx - (double)this.cx) / this.r;
        float dy = (float)(my - (double)this.cy) / this.r;
        RodaClique.Zona z = RodaClique.zona(dx, dy, 1.0f, this.rMeio / this.r);
        if (z == RodaClique.Zona.NADA) {
            if (!this.segurando) {
                this.m_7379_();
            }
            return true;
        }
        this.mexeu = true;
        this.apertando = true;
        this.apertada = z;
        this.girando = false;
        if (z == RodaClique.Zona.MEIO) {
            this.agiu = true;
            this.ativar(z, false);
        } else {
            this.roda.encostar((float)Math.atan2(dy, dx));
        }
        return true;
    }

    public boolean m_7979_(double mx, double my, int button, double ddx, double ddy) {
        if (button != 0 || !this.apertando || this.apertada == RodaClique.Zona.MEIO) {
            return true;
        }
        float dx = (float)(mx - (double)this.cx) / this.r;
        float dy = (float)(my - (double)this.cy) / this.r;
        int passos = this.roda.girar((float)Math.atan2(dy, dx));
        if (!this.girando && this.roda.girou() > 0.24f) {
            this.girando = true;
        }
        if (this.girando && passos != 0) {
            PodOS.get().girar(passos);
            this.agiu = true;
        }
        return true;
    }

    public boolean m_6348_(double mx, double my, int button) {
        if (button == 0 && this.apertando) {
            this.apertando = false;
            if (!this.girando && this.apertada.botao()) {
                this.agiu = true;
                this.ativar(this.apertada, this.shift());
            }
            this.roda.soltar();
            this.apertada = RodaClique.Zona.NADA;
            this.girando = false;
            return true;
        }
        if (this.segurando && !this.tecla()) {
            this.soltar();
            return true;
        }
        return super.m_6348_(mx, my, button);
    }

    public boolean m_6050_(double mx, double my, double delta) {
        this.rodaSoma += delta;
        while (Math.abs(this.rodaSoma) >= 1.0) {
            int n = this.rodaSoma > 0.0 ? 1 : -1;
            this.rodaSoma -= (double)n;
            PodOS.get().rolar(n);
            this.agiu = true;
            this.mexeu = true;
        }
        return true;
    }

    public boolean m_7933_(int key, int scan, int mods) {
        Minecraft mc = Minecraft.m_91087_();
        if (key == 256 || mc.f_91066_.f_92092_.m_90832_(key, scan)) {
            this.m_7379_();
            return true;
        }
        PodOS os = PodOS.get();
        boolean shift = this.shift();
        switch (key) {
            case 265: {
                os.rolar(1);
                break;
            }
            case 264: {
                os.rolar(-1);
                break;
            }
            case 262: {
                this.ativar(RodaClique.Zona.PROXIMA, shift);
                break;
            }
            case 263: {
                this.ativar(RodaClique.Zona.ANTERIOR, shift);
                break;
            }
            case 32: 
            case 257: 
            case 335: {
                this.ativar(RodaClique.Zona.TOCAR, false);
                break;
            }
            case 77: {
                PodSom.clique();
                CBNetwork.sendToServer(new C2SMp3Control(ControlAction.MUTE, 0L));
                this.avisar(Component.m_237115_((String)"cinebloco.wheel.mute").getString());
                break;
            }
            case 70: {
                ClientMp3s.View v = ClientMp3s.mine();
                if (v == null) break;
                PodSom.clique();
                boolean alto = !v.state().speaker;
                CBNetwork.sendToServer(new C2SMp3Mode(alto, v.state().range));
                this.avisar(Component.m_237115_((String)(alto ? "cinebloco.perapod.alto_falante" : "cinebloco.perapod.fone")).getString());
                break;
            }
            case 80: 
            case 258: {
                this.ativar(RodaClique.Zona.MENU, false);
                break;
            }
            default: {
                if (Mp3Keys.VOL_UP.m_90832_(key, scan) || Mp3Keys.VOL_UP_NUM.m_90832_(key, scan)) {
                    os.girarVolume(5);
                    break;
                }
                if (Mp3Keys.VOL_DOWN.m_90832_(key, scan) || Mp3Keys.VOL_DOWN_NUM.m_90832_(key, scan)) {
                    os.girarVolume(-5);
                    break;
                }
                return super.m_7933_(key, scan, mods);
            }
        }
        this.agiu = true;
        this.mexeu = true;
        return true;
    }

    public boolean m_7920_(int key, int scan, int mods) {
        if (this.segurando && this.tecla.m_84868_() == InputConstants.Type.KEYSYM && this.tecla.m_84873_() == key) {
            this.soltar();
            return true;
        }
        return super.m_7920_(key, scan, mods);
    }

    public void m_7861_() {
        GLFW.glfwSetInputMode((long)Minecraft.m_91087_().m_91268_().m_85439_(), (int)208897, (int)212993);
        super.m_7861_();
    }

    public void autotest(String acao, String arg) {
        switch (acao) {
            case "zona": {
                RodaClique.Zona z = RodaClique.Zona.valueOf(arg.toUpperCase(Locale.ROOT));
                float[] c = RodaClique.centroDe(z, this.rMeio / this.r);
                double gx = this.cx + c[0] * this.r;
                double gy = this.cy + c[1] * this.r;
                Minecraft mc = Minecraft.m_91087_();
                double sc = mc.m_91268_().m_85449_();
                GLFW.glfwSetCursorPos((long)mc.m_91268_().m_85439_(), (double)(gx * sc), (double)(gy * sc));
                this.mexeu = z != RodaClique.Zona.MEIO;
                this.zona = z;
                break;
            }
            case "clicar": {
                this.agiu = true;
                this.ativar(this.zona, false);
                break;
            }
            case "volume": {
                PodOS.get().girar(Integer.parseInt(arg));
                this.agiu = true;
                break;
            }
            case "soltar": {
                this.soltar();
                break;
            }
        }
    }
}

