/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.mojang.blaze3d.platform.Window
 *  com.mojang.blaze3d.systems.RenderSystem
 *  com.mojang.blaze3d.vertex.BufferBuilder
 *  com.mojang.blaze3d.vertex.BufferBuilder$RenderedBuffer
 *  com.mojang.blaze3d.vertex.BufferUploader
 *  com.mojang.blaze3d.vertex.DefaultVertexFormat
 *  com.mojang.blaze3d.vertex.Tesselator
 *  com.mojang.blaze3d.vertex.VertexFormat$Mode
 *  javax.annotation.Nullable
 *  net.minecraft.Util
 *  net.minecraft.client.CameraType
 *  net.minecraft.client.Minecraft
 *  net.minecraft.client.gui.GuiGraphics
 *  net.minecraft.client.gui.screens.Screen
 *  net.minecraft.client.renderer.GameRenderer
 *  net.minecraft.network.chat.Component
 *  net.minecraft.world.InteractionHand
 *  org.joml.Matrix4f
 *  org.lwjgl.glfw.GLFW
 */
package dev.cinebloco.client.peraos;

import com.mojang.blaze3d.platform.Window;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.BufferUploader;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.Tesselator;
import com.mojang.blaze3d.vertex.VertexFormat;
import dev.cinebloco.block.ScreenBlockEntity;
import dev.cinebloco.client.ClientClock;
import dev.cinebloco.client.gui.Draw;
import dev.cinebloco.client.mao.Celular3D;
import dev.cinebloco.client.mao.MaoEstado;
import dev.cinebloco.client.media.PhoneRuntime;
import dev.cinebloco.client.peraos.Aparelhos;
import dev.cinebloco.client.peraos.App;
import dev.cinebloco.client.peraos.PeraOS;
import dev.cinebloco.client.peraos.Selfie;
import dev.cinebloco.client.peraos.Tela;
import dev.cinebloco.client.peraos.Zoom;
import dev.cinebloco.client.peraos.apps.Camera;
import dev.cinebloco.item.PhoneItem;
import dev.cinebloco.item.TabletItem;
import dev.cinebloco.screen.ControlAction;
import java.nio.file.Path;
import java.util.List;
import javax.annotation.Nullable;
import net.minecraft.Util;
import net.minecraft.client.CameraType;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import org.joml.Matrix4f;
import org.lwjgl.glfw.GLFW;

public class PeraScreen
extends Screen {
    private final InteractionHand hand;
    private final boolean tablet;
    private boolean naCara;
    private final PeraOS os;
    private final Tela tela;
    private boolean abriu;
    @Nullable
    private static PeraScreen aberta;
    private float px;
    private float py;
    private float pw;
    private float ph;
    private float pr;
    private float sx;
    private float sy;
    private float sw;
    private float sh;
    private boolean mirando;
    private double mx0 = Double.NaN;
    private double my0;
    private boolean puxandoBarrinha;
    private long puxouEm;
    private long abaixarEm;
    private boolean apertando;
    @Nullable
    private float[] dedo0;
    private boolean dedoSeguindo;
    @Nullable
    private CameraType cameraAntes;
    private double rodaSoma;

    public PeraScreen(InteractionHand hand) {
        super((Component)Component.m_237115_((String)"item.cinebloco.perafone"));
        this.hand = hand;
        Minecraft mc = Minecraft.m_91087_();
        this.tablet = mc.f_91074_ != null && TabletItem.is(mc.f_91074_.m_21120_(hand));
        Tela.Modelo m = this.tablet ? Tela.Modelo.TABLET : Tela.Modelo.CELULAR;
        this.os = PeraOS.de(m);
        this.tela = Tela.de(m);
        if (Celular3D.ligado() && !mc.f_91066_.m_92176_().m_90612_() && Celular3D.temAnimacao(hand)) {
            this.cameraAntes = mc.f_91066_.m_92176_();
            mc.f_91066_.m_92157_(CameraType.FIRST_PERSON);
        }
        this.naCara = Celular3D.ligado() && Celular3D.temAparelho(hand);
    }

    public boolean m_7043_() {
        return false;
    }

    protected void m_7856_() {
        if (this.tablet) {
            float ratio = 1.3684211f;
            this.pw = Math.round(Math.min((float)Math.min(this.f_96543_ - 20, 600), Math.max(240.0f, (float)(this.f_96544_ - 20) * ratio)));
            this.ph = Math.round(this.pw / ratio);
            if (this.ph > (float)(this.f_96544_ - 12)) {
                this.ph = this.f_96544_ - 12;
                this.pw = Math.round(this.ph * ratio);
            }
        } else {
            this.ph = Math.min(340, Math.max(180, this.f_96544_ - 20));
            this.pw = Math.round(this.ph * 0.48f);
        }
        this.px = ((float)this.f_96543_ - this.pw) / 2.0f;
        this.py = ((float)this.f_96544_ - this.ph) / 2.0f;
        this.pr = this.tablet ? Math.min(this.pw, this.ph) * 0.09f : this.pw * 0.15f;
        float in = this.tablet ? Math.max(4.0f, Math.min(this.pw, this.ph) * 0.035f) : Math.max(3.5f, this.pw * 0.032f);
        this.sh = this.ph - 2.0f * in;
        this.sw = this.sh * (float)this.tela.w / (float)this.tela.h;
        if (this.sw > this.pw - 2.0f * in) {
            this.sw = this.pw - 2.0f * in;
            this.sh = this.sw * (float)this.tela.h / (float)this.tela.w;
        }
        this.sx = this.px + (this.pw - this.sw) / 2.0f;
        this.sy = this.py + (this.ph - this.sh) / 2.0f;
        aberta = this;
        if (!this.mirando) {
            GLFW.glfwSetInputMode((long)Minecraft.m_91087_().m_91268_().m_85439_(), (int)208897, (int)212994);
        }
        if (!this.abriu) {
            this.abriu = true;
            if (this.naCara) {
                Celular3D.abrir(this.hand);
            }
            MaoEstado.focoLocal(true, this.hand == InteractionHand.MAIN_HAND);
            this.os.levantou();
            this.os.mao = this.naCara ? Celular3D::tocarApp : null;
        }
    }

    public void m_88315_(GuiGraphics g, int mx, int my, float pt) {
        boolean mira;
        long agora = Util.m_137550_();
        if (this.abaixarEm > 0L && agora >= this.abaixarEm || this.puxandoBarrinha && this.abaixarEm == 0L && agora - this.puxouEm > 1600L) {
            this.abaixarEm = 0L;
            this.puxandoBarrinha = false;
            this.m_7379_();
        }
        boolean bl = mira = this.os.querMira() && !PeraScreen.m_96637_() && Minecraft.m_91087_().m_91302_();
        if (mira != this.mirando) {
            this.trocarMira(mira);
        }
        boolean quer = this.os.querDeitado();
        if (this.naCara) {
            Celular3D.deitar(quer);
            this.os.deitadoAgora = Celular3D.deitado() >= 0.5f;
            this.os.sentido = Celular3D.sentido();
        } else {
            this.os.deitadoAgora = quer;
            this.os.sentido = 1;
        }
        App app = this.os.aberto();
        if (app instanceof Camera) {
            Camera cam = (Camera)app;
            if (Selfie.deFrente()) {
                cam.desenharSelfie(g, this.f_96543_, this.f_96544_, mx, my, !this.mirando);
                if (!this.mirando) {
                    this.ponteiro(g, mx, my);
                }
                this.escuroDaTroca(g);
                return;
            }
        }
        float[] c = this.mirando ? null : this.paraTela(mx, my);
        int cx = c == null ? -1 : (int)Math.floor(c[0]);
        int cy = c == null ? -1 : (int)Math.floor(c[1]);
        boolean noAparelho = !this.mirando && this.naTela(c);
        this.tela.comecar(g);
        this.os.desenhar(this.tela, cx, cy, pt);
        float b = this.os.brilhoAgora();
        if (b < 0.999f) {
            this.tela.ret(0, 0, this.tela.w, this.tela.h, (int)((1.0f - b) * 210.0f) << 24);
        }
        if (noAparelho && !this.puxandoBarrinha) {
            this.tela.cursor(c[0], c[1], this.apertando);
        }
        this.tela.terminar();
        if (this.naCara) {
            Celular3D.usarTela(this.tela.texturaId());
            if (Celular3D.semMao()) {
                this.naCara = false;
                this.os.mao = null;
                Celular3D.parar();
            }
            if (!this.mirando && !noAparelho) {
                this.ponteiro(g, mx, my);
            }
            this.escuroDaTroca(g);
            return;
        }
        this.m_280273_(g);
        this.corpo(g);
        this.imagemPlana(g);
        if (!this.mirando && !noAparelho) {
            this.ponteiro(g, mx, my);
        }
    }

    private void ponteiro(GuiGraphics g, int mx, int my) {
        boolean botao;
        boolean bl = botao = this.naCara && Celular3D.botaoNoMouse(mx, my) != 0;
        float r = this.apertando ? 2.6f : (botao ? 4.4f : 3.2f);
        Draw.disc(g, mx, my, r + 1.1f, -1726671076);
        Draw.disc(g, mx, my, r, botao ? -1 : -218103809);
    }

    private void escuroDaTroca(GuiGraphics g) {
        float e = Selfie.escuro();
        if (e > 0.003f) {
            g.m_280509_(0, 0, this.f_96543_, this.f_96544_, Math.round(Math.min(1.0f, e) * 255.0f) << 24);
        }
    }

    private void corpo(GuiGraphics g) {
        if (this.os.deitadoAgora) {
            float[] r = this.telaDeitada();
            float in = Math.max(3.5f, r[3] * 0.032f);
            Draw.shadow(g, r[0] - in, r[1] - in, r[2] + 2.0f * in, r[3] + 2.0f * in, this.pr, 10, 22);
            Draw.round(g, r[0] - in, r[1] - in, r[2] + 2.0f * in, r[3] + 2.0f * in, this.pr, -2762272, -7433058);
            Draw.round(g, r[0] - in + 1.2f, r[1] - in + 1.2f, r[2] + 2.0f * in - 2.4f, r[3] + 2.0f * in - 2.4f, this.pr - 1.0f, -16448249);
            return;
        }
        Draw.shadow(g, this.px, this.py, this.pw, this.ph, this.pr, 10, 22);
        if (this.tablet) {
            Draw.round(g, this.px + this.pw * 0.8f, this.py - 1.7f, this.pw * 0.09f, 2.2f, 1.0f, -4604216);
            Draw.round(g, this.px + this.pw - 0.5f, this.py + this.ph * 0.2f, 2.2f, this.ph * 0.2f, 1.0f, -4604216);
        } else {
            Draw.round(g, this.px + this.pw - 0.5f, this.py + this.ph * 0.24f, 2.2f, this.ph * 0.07f, 1.0f, -4604216);
            Draw.round(g, this.px + this.pw - 0.5f, this.py + this.ph * 0.34f, 2.2f, this.ph * 0.11f, 1.0f, -4604216);
        }
        Draw.round(g, this.px, this.py, this.pw, this.ph, this.pr, -2762272, -7433058);
        Draw.round(g, this.px + 1.2f, this.py + 1.2f, this.pw - 2.4f, this.ph - 2.4f, this.pr - 1.0f, -16448249);
    }

    private void imagemPlana(GuiGraphics g) {
        g.m_280262_();
        RenderSystem.setShader(GameRenderer::m_172817_);
        RenderSystem.setShaderTexture((int)0, (int)this.tela.texturaId());
        RenderSystem.disableBlend();
        Matrix4f m = g.m_280168_().m_85850_().m_252922_();
        BufferBuilder bb = Tesselator.m_85913_().m_85915_();
        bb.m_166779_(VertexFormat.Mode.QUADS, DefaultVertexFormat.f_85817_);
        if (this.os.deitadoAgora) {
            float[] r = this.telaDeitada();
            bb.m_252986_(m, r[0], r[1], 0.0f).m_7421_(1.0f, 1.0f).m_5752_();
            bb.m_252986_(m, r[0], r[1] + r[3], 0.0f).m_7421_(0.0f, 1.0f).m_5752_();
            bb.m_252986_(m, r[0] + r[2], r[1] + r[3], 0.0f).m_7421_(0.0f, 0.0f).m_5752_();
            bb.m_252986_(m, r[0] + r[2], r[1], 0.0f).m_7421_(1.0f, 0.0f).m_5752_();
        } else {
            bb.m_252986_(m, this.sx, this.sy, 0.0f).m_7421_(0.0f, 1.0f).m_5752_();
            bb.m_252986_(m, this.sx, this.sy + this.sh, 0.0f).m_7421_(0.0f, 0.0f).m_5752_();
            bb.m_252986_(m, this.sx + this.sw, this.sy + this.sh, 0.0f).m_7421_(1.0f, 0.0f).m_5752_();
            bb.m_252986_(m, this.sx + this.sw, this.sy, 0.0f).m_7421_(1.0f, 1.0f).m_5752_();
        }
        BufferUploader.m_231202_((BufferBuilder.RenderedBuffer)bb.m_231175_());
        RenderSystem.enableBlend();
    }

    private float[] telaDeitada() {
        float lw = Math.min((float)(this.f_96543_ - 24), this.sh * 1.25f);
        float lh = lw * this.sw / this.sh;
        if (lh > (float)(this.f_96544_ - 24)) {
            lh = this.f_96544_ - 24;
            lw = lh * this.sh / this.sw;
        }
        return new float[]{((float)this.f_96543_ - lw) / 2.0f, ((float)this.f_96544_ - lh) / 2.0f, lw, lh};
    }

    @Nullable
    private float[] paraTela(double mx, double my) {
        if (this.naCara) {
            float[] fArray;
            float[] uv = Celular3D.naTela(mx, my);
            if (uv == null) {
                fArray = null;
            } else {
                float[] fArray2 = new float[2];
                fArray2[0] = uv[0] * (float)this.tela.w;
                fArray = fArray2;
                fArray2[1] = uv[1] * (float)this.tela.h;
            }
            return fArray;
        }
        if (this.os.deitadoAgora) {
            float[] r = this.telaDeitada();
            float lx = (float)((mx - (double)r[0]) / (double)r[2]);
            float ly = (float)((my - (double)r[1]) / (double)r[3]);
            return new float[]{(1.0f - ly) * (float)this.tela.w, lx * (float)this.tela.h};
        }
        return new float[]{(float)((mx - (double)this.sx) / (double)this.sw * (double)this.tela.w), (float)((my - (double)this.sy) / (double)this.sh * (double)this.tela.h)};
    }

    private boolean naTela(float[] c) {
        return c != null && c[0] >= 0.0f && c[0] < (float)this.tela.w && c[1] >= 0.0f && c[1] < (float)this.tela.h;
    }

    private void trocarMira(boolean m) {
        this.mirando = m;
        this.mx0 = Double.NaN;
        Window w = Minecraft.m_91087_().m_91268_();
        GLFW.glfwSetInputMode((long)w.m_85439_(), (int)208897, (int)(m ? 212995 : 212994));
        if (!m) {
            GLFW.glfwSetCursorPos((long)w.m_85439_(), (double)((double)w.m_85441_() / 2.0), (double)((double)w.m_85442_() / 2.0));
        }
    }

    public void m_94757_(double mx, double my) {
        if (this.mirando) {
            if (!Double.isNaN(this.mx0)) {
                PeraScreen.girar(mx - this.mx0, my - this.my0);
            }
            this.mx0 = mx;
            this.my0 = my;
            return;
        }
        super.m_94757_(mx, my);
    }

    private static void girar(double dx, double dy) {
        Minecraft mc = Minecraft.m_91087_();
        if (mc.f_91074_ == null) {
            return;
        }
        double s = (Double)mc.f_91066_.m_231964_().m_231551_() * 0.6 + 0.2;
        double k = s * s * s * 8.0 * mc.m_91268_().m_85449_() * Zoom.sensibilidade();
        mc.f_91074_.m_19884_(dx * k, dy * k * (double)((Boolean)mc.f_91066_.m_231820_().m_231551_() != false ? -1 : 1));
    }

    public boolean m_6375_(double mx, double my, int button) {
        int b;
        if (this.puxandoBarrinha || this.abaixarEm > 0L) {
            return true;
        }
        if (button == 0) {
            this.apertando = true;
        }
        if (this.mirando) {
            if (button == 1) {
                this.abaixar();
            } else {
                this.os.cliqueMira(button);
            }
            return true;
        }
        App app = this.os.aberto();
        if (app instanceof Camera) {
            Camera cam = (Camera)app;
            if (Selfie.deFrente()) {
                if (button == 1) {
                    this.abaixar();
                } else if (button == 0) {
                    cam.toqueSelfie((int)mx, (int)my);
                }
                return true;
            }
        }
        if (this.naCara && button == 1) {
            this.abaixar();
            return true;
        }
        if (button != 0) {
            return true;
        }
        if (this.naCara && (b = Celular3D.botaoNoMouse(mx, my)) != 0) {
            if (b == 1) {
                this.botaoLigar();
            } else {
                this.botaoVolume(b == 2 ? 1 : -1);
            }
            return true;
        }
        if (this.naCara && !Celular3D.pronto()) {
            return true;
        }
        float[] c = this.paraTela(mx, my);
        if (!this.naTela(c)) {
            if (!this.naCara && !this.os.deitadoAgora && (mx < (double)this.px || mx >= (double)(this.px + this.pw) || my < (double)this.py || my >= (double)(this.py + this.ph))) {
                this.m_7379_();
            }
            return true;
        }
        this.os.apertou((int)c[0], (int)c[1]);
        if (this.naCara) {
            this.dedo0 = Celular3D.naTela(mx, my);
            this.dedoSeguindo = false;
        }
        return true;
    }

    public boolean m_7979_(double mx, double my, int button, double dx, double dy) {
        float[] uv;
        if (this.mirando) {
            return true;
        }
        float[] c = this.paraTela(mx, my);
        if (c != null && button == 0) {
            this.os.arrastou((int)Math.floor(c[0]), (int)Math.floor(c[1]));
        }
        if (this.naCara && button == 0 && this.dedo0 != null && !this.puxandoBarrinha && (uv = Celular3D.naTela(mx, my)) != null) {
            float px = (uv[0] - this.dedo0[0]) * (float)this.tela.w;
            float py = (uv[1] - this.dedo0[1]) * (float)this.tela.h;
            if (!this.dedoSeguindo && px * px + py * py > 16.0f) {
                this.dedoSeguindo = Celular3D.dedoComecar(this.dedo0[0], this.dedo0[1]);
            }
            if (this.dedoSeguindo) {
                Celular3D.dedoMover(uv[0], uv[1]);
            }
        }
        return true;
    }

    public boolean m_6348_(double mx, double my, int button) {
        if (button == 0) {
            this.apertando = false;
            if (this.dedoSeguindo) {
                Celular3D.dedoSoltar();
            }
            this.dedoSeguindo = false;
            this.dedo0 = null;
        }
        if (this.mirando) {
            return true;
        }
        float[] c = this.paraTela(mx, my);
        if (button == 0) {
            this.os.soltou(c == null ? -1 : (int)Math.floor(c[0]), c == null ? -1 : (int)Math.floor(c[1]));
        }
        return true;
    }

    public boolean m_6050_(double mx, double my, double delta) {
        if (this.mirando) {
            this.os.rolou(-1, -1, delta);
            return true;
        }
        float[] c = this.paraTela(mx, my);
        if (this.naTela(c) && this.os.rolou((int)c[0], (int)c[1], delta)) {
            this.rodaSoma = 0.0;
            return true;
        }
        if (this.os.digitando()) {
            return true;
        }
        this.rodaSoma += delta;
        while (Math.abs(this.rodaSoma) >= 1.0) {
            int d = this.rodaSoma > 0.0 ? 1 : -1;
            this.rodaSoma -= (double)d;
            this.botaoVolume(d);
        }
        return true;
    }

    public boolean m_7933_(int key, int scan, int mods) {
        if (key == 256) {
            if (!this.os.voltar()) {
                this.m_7379_();
            }
            return true;
        }
        if (this.naCara && !this.os.digitando() && !this.puxandoBarrinha) {
            if (MaoEstado.BOTAO_LIGAR.m_90832_(key, scan)) {
                this.botaoLigar();
                return true;
            }
            if (key == 45 || key == 333 || key == 61 || key == 334) {
                this.botaoVolume(key == 45 || key == 333 ? -1 : 1);
                return true;
            }
        }
        return this.os.tecla(key, scan, mods) || super.m_7933_(key, scan, mods);
    }

    public boolean m_5534_(char c, int mods) {
        return this.os.caractere(c, mods) || super.m_5534_(c, mods);
    }

    public void m_7400_(List<Path> paths) {
        this.os.arquivos(paths);
    }

    public boolean podeAndar() {
        return this.naCara && !this.os.digitando();
    }

    private void botaoLigar() {
        Runnable r = this.os::botaoLigar;
        if (!Celular3D.apertarBotao(true, r)) {
            r.run();
        }
    }

    private void botaoVolume(int d) {
        Runnable r = () -> {
            if (this.os.querMira()) {
                this.os.cliqueMira(0);
                return;
            }
            PhoneRuntime pr = PhoneRuntime.get();
            float antes = pr.volume();
            float v = (float)Math.max(0, Math.min(16, Math.round(antes * 16.0f) + d)) / 16.0f;
            pr.control(ControlAction.VOLUME, Math.round(v * 100.0f));
            this.os.avisoVolume(antes, v, d);
        };
        if (!Celular3D.apertarVolume(d, r)) {
            r.run();
        }
    }

    public boolean naCamera() {
        return this.naCara && this.os.querMira();
    }

    public boolean podePular() {
        return this.naCara && this.os.querMira();
    }

    private void abaixar() {
        if (this.puxandoBarrinha || this.abaixarEm > 0L) {
            return;
        }
        if (this.naCara && !Selfie.visivel() && this.os.appParaFechar()) {
            if (Celular3D.puxarBarrinha(this.os::puxarCasa, () -> {
                this.os.soltarCasa();
                this.abaixarEm = Util.m_137550_() + 170L;
            })) {
                this.puxandoBarrinha = true;
                this.puxouEm = Util.m_137550_();
                this.apertando = false;
                return;
            }
        }
        this.m_7379_();
    }

    public void m_86600_() {
        Minecraft mc = Minecraft.m_91087_();
        if (mc.f_91074_ == null || !PhoneItem.is(mc.f_91074_.m_21120_(this.hand))) {
            this.m_7379_();
            return;
        }
        this.os.tick();
    }

    public void m_7379_() {
        if (this.naCara && Celular3D.fechar(() -> super.m_7379_())) {
            return;
        }
        super.m_7379_();
    }

    public void m_7861_() {
        if (this.mirando) {
            this.trocarMira(false);
        }
        GLFW.glfwSetInputMode((long)Minecraft.m_91087_().m_91268_().m_85439_(), (int)208897, (int)212993);
        Selfie.parar();
        if (this.cameraAntes != null) {
            Minecraft mc = Minecraft.m_91087_();
            if (mc.f_91066_.m_92176_().m_90612_()) {
                mc.f_91066_.m_92157_(this.cameraAntes);
            }
            this.cameraAntes = null;
        }
        if (aberta == this) {
            aberta = null;
        }
        PhoneRuntime.setWatching(false);
        this.os.abaixou();
        this.os.mao = null;
        Celular3D.parar();
        MaoEstado.focoLocal(false, this.hand == InteractionHand.MAIN_HAND);
        super.m_7861_();
    }

    public static void autotest(String acao, String arg) {
        PeraScreen s = aberta;
        if (s == null || Minecraft.m_91087_().f_91080_ != s) {
            return;
        }
        PeraOS os = s.os;
        switch (acao) {
            case "app": {
                os.trocarPara(switch (arg) {
                    case "", "controle" -> "controle";
                    case "videos" -> "peratube";
                    default -> arg;
                }, null);
                break;
            }
            case "aparelho": {
                List<ScreenBlockEntity> perto = Aparelhos.perto();
                int i = Integer.parseInt(arg);
                if (i < 0 || i >= perto.size()) break;
                os.trocarPara("controle", a -> {
                    if (a instanceof PeraOS.AbreAparelho) {
                        PeraOS.AbreAparelho ab = (PeraOS.AbreAparelho)((Object)a);
                        ab.abrirAparelho((ScreenBlockEntity)((Object)((Object)perto.get(i))));
                    }
                });
                break;
            }
            case "voltar": {
                os.voltar();
                break;
            }
            case "celular": {
                PhoneRuntime.get().control(ControlAction.valueOf(arg), 0L);
                break;
            }
            default: {
                App a2 = os.aberto();
                if (a2 == null) break;
                a2.autotest(acao, arg);
            }
        }
    }

    public static String autotestState() {
        PeraScreen s = aberta;
        if (s == null) {
            return "celular fechado";
        }
        App a = s.os.aberto();
        StringBuilder b = new StringBuilder("app=").append(a == null ? "in\u00edcio" : a.id());
        if (a != null && !a.autotestEstado().isEmpty()) {
            b.append(" | ").append(a.autotestEstado());
        }
        List<ScreenBlockEntity> perto = Aparelhos.perto();
        b.append(" | perto=").append(perto.size());
        for (int i = 0; i < Math.min(3, perto.size()); ++i) {
            ScreenBlockEntity be = perto.get(i);
            b.append(i == 0 ? " [" : ", ").append(be.displayName().getString()).append(' ').append(Math.round(Aparelhos.distancia(be))).append("m");
        }
        if (!perto.isEmpty()) {
            b.append(']');
        }
        PhoneRuntime pr = PhoneRuntime.get();
        b.append(" | celular: ").append(pr.items().size()).append(" na fila, ").append(pr.playing() ? "tocando" : "parado").append(" status=").append((Object)pr.status()).append(" pos=").append(pr.positionMs(ClientClock.serverNow()) / 1000L).append("s");
        return b.toString();
    }
}

