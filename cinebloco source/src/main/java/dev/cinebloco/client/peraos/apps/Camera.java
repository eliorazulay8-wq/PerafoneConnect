/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.mojang.blaze3d.vertex.PoseStack
 *  javax.annotation.Nullable
 *  net.minecraft.Util
 *  net.minecraft.client.Minecraft
 *  net.minecraft.client.gui.Font
 *  net.minecraft.client.gui.GuiGraphics
 *  net.minecraft.client.resources.sounds.SimpleSoundInstance
 *  net.minecraft.client.resources.sounds.SoundInstance
 *  net.minecraft.client.sounds.SoundManager
 *  net.minecraft.resources.ResourceLocation
 *  net.minecraft.sounds.SoundEvent
 *  net.minecraft.sounds.SoundEvents
 *  net.minecraft.util.Mth
 */
package dev.cinebloco.client.peraos.apps;

import com.mojang.blaze3d.vertex.PoseStack;
import dev.cinebloco.client.peraos.AppComum;
import dev.cinebloco.client.peraos.Galeria;
import dev.cinebloco.client.peraos.Glifo;
import dev.cinebloco.client.peraos.Selfie;
import dev.cinebloco.client.peraos.Tela;
import dev.cinebloco.client.peraos.Visor;
import dev.cinebloco.client.peraos.Zonas;
import dev.cinebloco.client.peraos.Zoom;
import dev.cinebloco.client.peraos.apps.GaleriaApp;
import java.util.List;
import javax.annotation.Nullable;
import net.minecraft.Util;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.client.sounds.SoundManager;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;

public final class Camera
extends AppComum {
    private static final int AMARELO = -11205;
    private static final int PRETO = -16777216;
    private static final int ESCURO = -15658735;
    private static final int VERMELHO = -47814;
    private static final float[] CHIPS = new float[]{1.0f, 2.0f, 5.0f, 10.0f};
    private static final float[] SELFIE_ZOOM = new float[]{0.5f, 1.0f, 2.0f};
    private static final long DICA_MS = 6000L;
    private boolean grade;
    private boolean selfie;
    private float zoom = 1.0f;
    private float zoomSelfie = 1.0f;
    private int timer;
    private long contagemAte;
    private long flashEm = -4611686018427387904L;
    private long disparouEm = -4611686018427387904L;
    private long abriuEm;
    private long virouEm;
    private long fotoNovaEm = -4611686018427387904L;
    private int ultimoBip;
    private boolean disparando;
    @Nullable
    private String ultima;
    private final Zonas zonasSelfie = new Zonas();

    @Override
    public String id() {
        return "camera";
    }

    @Override
    public int fundo() {
        return -16777216;
    }

    @Override
    public boolean telaCheia() {
        return true;
    }

    @Override
    public boolean mira() {
        return true;
    }

    @Override
    public void abriu() {
        this.abriuEm = this.virouEm = Util.m_137550_();
    }

    @Override
    public void fechou() {
        this.contagemAte = 0L;
    }

    @Override
    public void tick() {
        long agora = Util.m_137550_();
        if (this.disparando && agora - this.disparouEm > 4000L) {
            this.disparando = false;
        }
        if (this.selfie) {
            Selfie.pedir(this.zoomSelfie, this.tablet() ? 1.3793104f : 0.46875f);
            Visor.proporcao(this.tablet() ? 320 : 150, this.tablet() ? 232 : 320);
        }
        if (this.contagemAte > 0L) {
            long falta = this.contagemAte - agora;
            if (falta <= 0L) {
                this.contagemAte = 0L;
                this.fotografar();
            } else {
                int seg = (int)Math.ceil((double)falta / 1000.0);
                if (seg != this.ultimoBip) {
                    this.ultimoBip = seg;
                    Minecraft.m_91087_().m_91106_().m_120367_((SoundInstance)SimpleSoundInstance.m_119755_((SoundEvent)((SoundEvent)SoundEvents.f_12215_.m_203334_()), (float)(seg == 1 ? 1.6f : 1.2f), (float)0.5f));
                }
            }
        }
    }

    @Override
    public boolean voltar() {
        if (this.contagemAte > 0L) {
            this.contagemAte = 0L;
            return true;
        }
        return false;
    }

    @Nullable
    private String ultimaFoto() {
        if (this.ultima != null) {
            return this.ultima;
        }
        List<String> l = Galeria.fotos();
        return l.isEmpty() ? null : l.get(0);
    }

    private void disparar() {
        if (this.disparando) {
            return;
        }
        if (this.timer > 0) {
            if (this.contagemAte > 0L) {
                this.contagemAte = 0L;
            } else {
                this.contagemAte = Util.m_137550_() + (long)this.timer * 1000L;
                this.ultimoBip = 0;
            }
            return;
        }
        this.fotografar();
    }

    private void fotografar() {
        if (this.disparando) {
            return;
        }
        this.disparando = true;
        this.flashEm = this.disparouEm = Util.m_137550_();
        SoundManager sm = Minecraft.m_91087_().m_91106_();
        sm.m_120367_((SoundInstance)SimpleSoundInstance.m_119755_((SoundEvent)((SoundEvent)SoundEvents.f_12490_.m_203334_()), (float)1.9f, (float)0.18f));
        sm.m_120367_((SoundInstance)SimpleSoundInstance.m_119755_((SoundEvent)SoundEvents.f_12493_, (float)1.6f, (float)0.45f));
        Visor.fotografar(img -> Galeria.salvar(img, nome -> {
            this.ultima = nome;
            this.disparando = false;
            this.fotoNovaEm = Util.m_137550_();
        }));
    }

    private void virar() {
        this.selfie = !this.selfie;
        this.contagemAte = 0L;
        this.virouEm = Util.m_137550_();
    }

    private void trocarTimer() {
        int n = this.timer == 0 ? 3 : (this.timer = this.timer == 3 ? 10 : 0);
        if (this.timer == 0) {
            this.aviso(Glifo.RELOGIO, -10742, Glifo.FECHAR, -7434605);
        } else {
            this.aviso(Glifo.RELOGIO, -10742, this.timer + "s");
        }
    }

    private void abrirUltima() {
        String n = this.ultimaFoto();
        this.abrirOutro("galeria", a -> {
            if (n != null && a instanceof GaleriaApp) {
                GaleriaApp g = (GaleriaApp)a;
                g.abrirFoto(n);
            }
        });
    }

    private void abrirUltima(int[] de) {
        String n = this.ultimaFoto();
        this.abrirOutro("galeria", de, a -> {
            if (n != null && a instanceof GaleriaApp) {
                GaleriaApp g = (GaleriaApp)a;
                g.abrirFoto(n);
            }
        });
    }

    private static String zoomTexto(float z) {
        return Zoom.texto(z);
    }

    private static int chipAtivo(float z, float[] chips) {
        int i = 0;
        for (int j = 0; j < chips.length; ++j) {
            if (!(z >= chips[j] - 0.001f)) continue;
            i = j;
        }
        return i;
    }

    @Override
    public void cliqueMira(int botao) {
        if (botao == 0) {
            this.disparar();
        } else if (botao == 2) {
            this.virar();
        }
    }

    @Override
    public boolean tecla(int key, int scan, int mods) {
        switch (key) {
            case 257: 
            case 335: {
                this.disparar();
                break;
            }
            case 70: {
                this.virar();
                break;
            }
            case 84: {
                this.trocarTimer();
                break;
            }
            case 71: {
                this.grade = !this.grade;
                break;
            }
            default: {
                if (this.selfie && key >= 49 && key < 49 + Selfie.Pose.values().length) {
                    Selfie.pose = Selfie.Pose.values()[key - 49];
                    return true;
                }
                return false;
            }
        }
        return true;
    }

    @Override
    public boolean rolou(int x, int y, double delta) {
        if (this.selfie) {
            int i = Camera.chipAtivo(this.zoomSelfie, SELFIE_ZOOM) + (delta > 0.0 ? 1 : -1);
            this.zoomSelfie = SELFIE_ZOOM[Mth.m_14045_((int)i, (int)0, (int)(SELFIE_ZOOM.length - 1))];
        } else {
            this.zoom = Mth.m_14036_((float)(this.zoom * (float)Math.pow(1.15, delta)), (float)1.0f, (float)10.0f);
        }
        return true;
    }

    @Override
    protected void quadro(float pt) {
        if (!this.selfie) {
            Zoom.pedir(this.zoom);
        }
        ResourceLocation v = Visor.pedir(this.W, this.telaH, this.selfie ? 1.0f : Zoom.atual());
        this.t.ret(0, 0, this.W, this.telaH, -16777216);
        if (Visor.pronto()) {
            this.t.imgVirada(v, 0.0f, 0.0f, this.W, this.telaH);
        } else {
            this.t.carregando(this.W / 2, this.telaH / 2, -1711276033);
        }
        if (this.tablet()) {
            this.layoutTablet();
        } else {
            this.layoutCelular();
        }
        this.contagem(this.tablet() ? (this.W - 60) / 2 : this.W / 2, this.tablet() ? this.telaH / 2 : (this.telaH - 64) / 2);
        long f = Util.m_137550_() - this.flashEm;
        if (f < 170L) {
            this.t.ret(0, 0, this.W, this.telaH, Math.round(230.0f * (1.0f - (float)f / 170.0f)) << 24);
        }
    }

    private void layoutCelular() {
        int base = this.telaH - 64;
        if (this.grade) {
            this.ter\u00e7os(0, 0, this.W, base);
        }
        this.t.ret(0, 0, this.W, 26, 0x59000000);
        this.botaoTimer(8, 8);
        this.botaoGrade(this.W - 26, 7);
        this.dica(30);
        this.chipsZoom(this.W / 2, base - 34);
        this.modos(this.W / 2, base - 10);
        this.t.ret(0, base, this.W, 64, -1946157056);
        this.miniatura(14, base + 18);
        this.disparador(this.W / 2, base + 30);
        this.botaoVirar(this.W - 26, base + 30);
    }

    private void layoutTablet() {
        int bx = this.W - 60;
        if (this.grade) {
            this.ter\u00e7os(0, 0, bx, this.telaH);
        }
        this.t.ret(bx, 0, 60, this.telaH, -1946157056);
        this.botaoTimer(bx + 17, 8);
        this.botaoGrade(bx + 21, 26);
        this.dica(8);
        this.chipsZoomDePe(bx - 16, this.telaH / 2 - 36);
        int my = this.telaH / 2 - 26;
        this.modo(bx + 30, my, Camera.txt("cinebloco.peraos.ca.foto", new Object[0]), !this.selfie, () -> {
            if (this.selfie) {
                this.virar();
            }
        });
        this.modo(bx + 30, my + 10, Camera.txt("cinebloco.peraos.ca.selfie", new Object[0]), this.selfie, () -> {
            if (!this.selfie) {
                this.virar();
            }
        });
        this.disparador(bx + 30, this.telaH / 2 + 10);
        this.botaoVirar(bx + 30, this.telaH / 2 + 44);
        this.miniatura(bx + 17, this.telaH - 40);
    }

    private void ter\u00e7os(int x, int y, int w, int h) {
        for (int i = 1; i <= 2; ++i) {
            this.t.ret(x + w * i / 3, y, 1, h, 0x47FFFFFF);
            this.t.ret(x, y + h * i / 3, w, 1, 0x47FFFFFF);
        }
    }

    private void dica(int y) {
        long d = Util.m_137550_() - Math.max(this.abriuEm, this.virouEm);
        if (d > 6800L) {
            return;
        }
        float a = d < 6000L ? 1.0f : 1.0f - (float)(d - 6000L) / 800.0f;
        int cor = Math.round(a * 204.0f) << 24 | 0xFFFFFF;
        int largura = this.tablet() ? this.W - 60 : this.W;
        String l1 = Camera.txt("cinebloco.peraos.ca.dica1", new Object[0]);
        String l2 = Camera.txt("cinebloco.peraos.ca.dica2", new Object[0]);
        this.t.texto(l1, ((float)largura - this.t.largura(l1, 0.6666667f)) / 2.0f, y, cor, 0.6666667f, true);
        this.t.texto(l2, ((float)largura - this.t.largura(l2, 0.6666667f)) / 2.0f, y + 8, cor, 0.6666667f, true);
    }

    private void botaoTimer(int x, int y) {
        boolean on = this.timer > 0;
        String s = on ? this.timer + "s" : "";
        int w = on ? 13 + (int)Math.ceil(this.t.largura(s, 0.6666667f)) + 3 : 13;
        this.t.arred(x, y, w, 13, 6, this.apertado(x, y, w, 13) ? -1728053248 : 0x73000000);
        Glifo.RELOGIO.desenhar(this.t, x + 2, y + 2, on ? -11205 : -1);
        if (on) {
            this.t.texto(s, x + 13, y + 4, -11205, 0.6666667f);
        }
        this.zona(x - 2, y - 2, w + 4, 17, this::trocarTimer);
    }

    private void botaoGrade(int x, int y) {
        this.t.arred(x, y, 18, 18, 9, this.grade ? -419430401 : 0x73000000);
        int c = this.grade ? -15658735 : -1;
        for (int i = 0; i < 2; ++i) {
            this.t.ret(x + 7 + i * 4, y + 4, 1, 10, c);
            this.t.ret(x + 4, y + 7 + i * 4, 10, 1, c);
        }
        this.zona(x - 2, y - 2, 22, 22, () -> {
            this.grade = !this.grade;
        });
    }

    private void chipsZoom(int cx, int y) {
        int ativo = Camera.chipAtivo(this.zoom, CHIPS);
        int x0 = cx - 39;
        this.t.arred(x0, y, 78, 18, 9, 0x73000000);
        for (int i = 0; i < CHIPS.length; ++i) {
            int xx = x0 + 3 + i * 18;
            this.chip(xx, y, i == ativo, i == ativo ? Camera.zoomTexto(this.zoom) : Camera.zoomTexto(CHIPS[i]).replace("\u00d7", ""), CHIPS[i]);
        }
    }

    private void chipsZoomDePe(int cx, int y) {
        int ativo = Camera.chipAtivo(this.zoom, CHIPS);
        this.t.arred(cx - 9, y, 18, CHIPS.length * 17 + 3, 9, 0x73000000);
        for (int i = 0; i < CHIPS.length; ++i) {
            int yy = y + 3 + i * 17;
            boolean a = i == ativo;
            int d = a ? 15 : 12;
            this.t.arred(cx - d / 2, yy + (15 - d) / 2, d, d, d / 2, -1728053248);
            String s = a ? Camera.zoomTexto(this.zoom) : Camera.zoomTexto(CHIPS[i]).replace("\u00d7", "");
            this.t.texto(s, (float)cx - this.t.largura(s, 0.6666667f) / 2.0f + 0.33333334f, yy + 5, a ? -11205 : -1, 0.6666667f);
            float z = CHIPS[i];
            this.zona(cx - 9, yy, 18, 16, () -> {
                this.zoom = z;
            });
        }
    }

    private void chip(int xx, int y, boolean ativo, String s, float valor) {
        int d = ativo ? 15 : 12;
        this.t.arred(xx + (15 - d) / 2 + 1, y + (18 - d) / 2, d, d, d / 2, -1728053248);
        this.t.texto(s, (float)(xx + 9) - this.t.largura(s, 0.6666667f) / 2.0f + 0.33333334f, (float)y + 6.3333335f, ativo ? -11205 : -1, 0.6666667f);
        this.zona(xx, y, 18, 18, () -> {
            this.zoom = valor;
        });
    }

    private void modos(int cx, int y) {
        String foto = Camera.txt("cinebloco.peraos.ca.foto", new Object[0]);
        String self = Camera.txt("cinebloco.peraos.ca.selfie", new Object[0]);
        float lf = this.t.largura(foto, 0.6666667f);
        float ls = this.t.largura(self, 0.6666667f);
        float x = this.selfie ? (float)cx - ls / 2.0f - 10.0f - lf : (float)cx - lf / 2.0f;
        this.modo(Math.round(x + lf / 2.0f), y, foto, !this.selfie, () -> {
            if (this.selfie) {
                this.virar();
            }
        });
        this.modo(Math.round(x + lf + 10.0f + ls / 2.0f), y, self, this.selfie, () -> {
            if (!this.selfie) {
                this.virar();
            }
        });
    }

    private void modo(int cx, int y, String s, boolean ativo, Runnable acao) {
        float l = this.t.largura(s, 0.6666667f);
        this.t.texto(s, (float)cx - l / 2.0f, y, ativo ? -11205 : -637534209, 0.6666667f, true);
        this.zona(Math.round((float)cx - l / 2.0f - 3.0f), y - 3, Math.round(l + 6.0f), 11, acao);
    }

    private void disparador(int cx, int cy) {
        int r;
        boolean ap = this.apertado(cx - 15, cy - 15, 30, 30);
        this.t.arred(cx - 14, cy - 14, 28, 28, 14, -1);
        this.t.arred(cx - 12, cy - 12, 24, 24, 12, -15658735);
        int n = r = ap || this.disparando ? 9 : 11;
        this.t.arred(cx - r, cy - r, 2 * r, 2 * r, r, this.contagemAte > 0L ? -47814 : (ap ? -3092272 : -1));
        this.zona(cx - 15, cy - 15, 30, 30, this::disparar);
    }

    private void botaoVirar(int cx, int cy) {
        boolean ap = this.apertado(cx - 13, cy - 13, 26, 26);
        this.t.arred(cx - 12, cy - 12, 24, 24, 12, ap ? -430944168 : -432260030);
        Glifo.VIRAR.desenhar(this.t, (float)cx - 4.5f + 0.16666667f, (float)cy - 4.5f + 0.16666667f, -1);
        this.zona(cx - 13, cy - 13, 26, 26, this::virar);
    }

    private void miniatura(int x, int y) {
        boolean pula;
        String n = this.ultimaFoto();
        long d = Util.m_137550_() - this.fotoNovaEm;
        float s = d < 0L || d > 360L ? 1.0f : 1.0f + 0.32f * (float)Math.sin((double)Math.min(1.0f, (float)d / 360.0f) * Math.PI) * (1.0f - (float)d / 360.0f);
        PoseStack ps = this.t.g().m_280168_();
        boolean bl = pula = s != 1.0f;
        if (pula) {
            ps.m_85836_();
            ps.m_252880_((float)(x + 12), (float)(y + 12), 0.0f);
            ps.m_85841_(s, s, 1.0f);
            ps.m_252880_((float)(-(x + 12)), (float)(-(y + 12)), 0.0f);
        }
        this.t.arred(x - 1, y - 1, 26, 26, 5, -419430401);
        if (n == null || !Galeria.desenhar(this.t, n, 96, x + 1, y + 1, 22, 22)) {
            this.t.ret(x + 1, y + 1, 22, 22, -14671322);
        }
        this.t.cantos(x + 1, y + 1, 22, 22, 3, -419430401);
        if (pula) {
            ps.m_85849_();
        }
        int[] r = new int[]{x + 1, y + 1, 22, 22};
        if (n != null) {
            this.zona(x - 2, y - 2, 28, 28, () -> this.abrirUltima(r));
        }
    }

    private void contagem(int cx, int cy) {
        if (this.contagemAte <= 0L) {
            return;
        }
        String s = String.valueOf((int)Math.ceil((double)(this.contagemAte - Util.m_137550_()) / 1000.0));
        int k = 2;
        int lw = Tela.larguraRelogio(s, k);
        this.t.arred(cx - 24, cy - 24, 48, 48, 24, 0x66000000);
        this.t.relogio(s, cx - lw / 2, cy - 16, k, -1);
    }

    public void desenharSelfie(GuiGraphics g, int w, int h, int mx, int my, boolean cursor) {
        long fl;
        this.zonasSelfie.limpar();
        float alfa = Mth.m_14036_((float)((Selfie.giro() - 0.6f) / 0.4f), (float)0.0f, (float)1.0f);
        if (alfa <= 0.01f) {
            return;
        }
        Font f = Minecraft.m_91087_().f_91062_;
        float asp = this.tablet() ? 1.3793104f : 0.46875f;
        int fh = h;
        int fw = Math.round((float)h * asp);
        if (fw > w) {
            fw = w;
            fh = Math.round((float)w / asp);
        }
        int fx = (w - fw) / 2;
        int fy = (h - fh) / 2;
        int veu = Math.round(alfa * 140.0f) << 24;
        g.m_280509_(0, 0, fx, h, veu);
        g.m_280509_(fx + fw, 0, w, h, veu);
        g.m_280509_(fx, 0, fx + fw, fy, veu);
        g.m_280509_(fx, fy + fh, fx + fw, h, veu);
        int branco = Math.round(alfa * 230.0f) << 24 | 0xFFFFFF;
        Camera.cantoMoldura(g, fx, fy, fw, fh, branco);
        if (this.grade) {
            for (int i = 1; i <= 2; ++i) {
                g.m_280509_(fx + fw * i / 3, fy, fx + fw * i / 3 + 1, fy + fh, Math.round(alfa * 71.0f) << 24 | 0xFFFFFF);
                g.m_280509_(fx, fy + fh * i / 3, fx + fw, fy + fh * i / 3 + 1, Math.round(alfa * 71.0f) << 24 | 0xFFFFFF);
            }
        }
        String titulo = Camera.txt("cinebloco.peraos.ca.selfie", new Object[0]);
        g.m_280056_(f, titulo, (w - f.m_92895_(titulo)) / 2, 6, Math.round(alfa * 255.0f) << 24 | 0xFFD43B, true);
        long d = Util.m_137550_() - this.virouEm;
        if (d < 6800L) {
            float a = alfa * (d < 6000L ? 1.0f : 1.0f - (float)(d - 6000L) / 800.0f);
            String dica = Camera.txt("cinebloco.peraos.ca.dica_selfie", new Object[0]);
            g.m_280168_().m_85836_();
            g.m_280168_().m_85841_(0.75f, 0.75f, 1.0f);
            g.m_280056_(f, dica, Math.round(((float)w / 0.75f - (float)f.m_92895_(dica)) / 2.0f), Math.round(24.0f), Math.round(a * 204.0f) << 24 | 0xFFFFFF, true);
            g.m_280168_().m_85849_();
        }
        Selfie.Pose[] poses = Selfie.Pose.values();
        if (fx >= 64) {
            int cx = fx / 2;
            int y = h / 2 - poses.length * 8 - 6;
            String pt = Camera.txt("cinebloco.peraos.ca.poses", new Object[0]);
            g.m_280056_(f, pt, cx - f.m_92895_(pt) / 2, y - 12, Math.round(alfa * 170.0f) << 24 | 0xFFFFFF, true);
            for (i = 0; i < poses.length; ++i) {
                this.poseChip(g, f, poses[i], i, cx, y + i * 16, alfa, mx, my, cursor);
            }
        } else {
            int total = 0;
            Selfie.Pose[] y = poses;
            int pt = y.length;
            for (i = 0; i < pt; ++i) {
                Selfie.Pose p = y[i];
                total += f.m_92895_(p.ordinal() + 1 + " " + p.nome()) + 12;
            }
            int x = (w - 60 - total) / 2;
            int y2 = fy + fh - 20;
            for (i = 0; i < poses.length; ++i) {
                String s = i + 1 + " " + poses[i].nome();
                int cw = f.m_92895_(s) + 8;
                this.poseChip(g, f, poses[i], i, x + cw / 2, y2, alfa, mx, my, cursor);
                x += cw + 4;
            }
        }
        int lado = w - (fx + fw);
        int cx = fx + fw + Math.max(30, lado / 2);
        int mid = h / 2;
        this.botaoSelfie(g, f, cx, mid - 74, this.timer > 0 ? Camera.txt("cinebloco.peraos.ca.timer_n", this.timer) : Camera.txt("cinebloco.peraos.ca.timer", new Object[0]), this.timer > 0, alfa, mx, my, cursor, this::trocarTimer);
        int zi = Camera.chipAtivo(this.zoomSelfie, SELFIE_ZOOM);
        int zw = SELFIE_ZOOM.length * 20;
        for (int i = 0; i < SELFIE_ZOOM.length; ++i) {
            int zx = cx - zw / 2 + i * 20 + 10;
            boolean a = i == zi;
            int r = a ? 9 : 7;
            g.m_280509_(zx - r, mid - 52 - r, zx + r, mid - 52 + r, Math.round(alfa * 153.0f) << 24);
            String s = Camera.zoomTexto(SELFIE_ZOOM[i]).replace("\u00d7", "");
            g.m_280168_().m_85836_();
            g.m_280168_().m_85841_(0.75f, 0.75f, 1.0f);
            g.m_280056_(f, s, Math.round(((float)zx - (float)f.m_92895_(s) * 0.375f) / 0.75f), Math.round((float)(mid - 55) / 0.75f), Math.round(alfa * 255.0f) << 24 | (a ? 16766011 : 0xFFFFFF), false);
            g.m_280168_().m_85849_();
            float z = SELFIE_ZOOM[i];
            this.zonasSelfie.zona(zx - 10, mid - 62, 20, 20, () -> {
                this.zoomSelfie = z;
            });
        }
        boolean ap = cursor && Camera.dentro(mx, my, cx - 16, mid - 16, 32, 32);
        Camera.disco(g, cx, mid, 16, Math.round(alfa * 255.0f) << 24 | 0xFFFFFF);
        Camera.disco(g, cx, mid, 14, Math.round(alfa * 255.0f) << 24 | 0x111111);
        Camera.disco(g, cx, mid, ap || this.disparando ? 10 : 12, Math.round(alfa * 255.0f) << 24 | (this.contagemAte > 0L ? 16729402 : (ap ? 0xD0D0D0 : 0xFFFFFF)));
        this.zonasSelfie.zona(cx - 16, mid - 16, 32, 32, this::disparar);
        boolean av = cursor && Camera.dentro(mx, my, cx - 12, mid + 26, 24, 24);
        Camera.disco(g, cx, mid + 38, 12, Math.round(alfa * 230.0f) << 24 | (av ? 0x505058 : 3947586));
        Glifo.VIRAR.desenhar(g, (float)cx - 4.5f, (float)mid + 33.5f, 1.0f, Math.round(alfa * 255.0f) << 24 | 0xFFFFFF);
        this.zonasSelfie.zona(cx - 12, mid + 26, 24, 24, this::virar);
        String n = this.ultimaFoto();
        if (n != null && Galeria.textura(n, 96) != null) {
            int px = cx - 11;
            int py = mid + 58;
            g.m_280509_(px - 1, py - 1, px + 23, py + 23, Math.round(alfa * 230.0f) << 24 | 0xFFFFFF);
            int[] tam = Galeria.tamanho(n, 96);
            if (tam != null) {
                int lado2 = Math.min(tam[0], tam[1]);
                g.m_280168_().m_85836_();
                g.m_280168_().m_252880_((float)px, (float)py, 0.0f);
                g.m_280168_().m_85841_(22.0f / (float)lado2, 22.0f / (float)lado2, 1.0f);
                g.m_280163_(Galeria.textura(n, 96), 0, 0, (float)(tam[0] - lado2) / 2.0f, (float)(tam[1] - lado2) / 2.0f, lado2, lado2, tam[0], tam[1]);
                g.m_280168_().m_85849_();
            }
            this.zonasSelfie.zona(px - 2, py - 2, 26, 26, this::abrirUltima);
        }
        if (this.contagemAte > 0L) {
            String s = String.valueOf((int)Math.ceil((double)(this.contagemAte - Util.m_137550_()) / 1000.0));
            int ccx = fx + fw / 2;
            int ccy = fy + fh / 2;
            Camera.disco(g, ccx, ccy, 22, 0x66000000);
            g.m_280168_().m_85836_();
            g.m_280168_().m_252880_((float)ccx, (float)ccy, 0.0f);
            g.m_280168_().m_85841_(3.0f, 3.0f, 1.0f);
            g.m_280056_(f, s, -f.m_92895_(s) / 2, -4, -1, true);
            g.m_280168_().m_85849_();
        }
        if ((fl = Util.m_137550_() - this.flashEm) < 220L) {
            g.m_280509_(0, 0, w, h, Math.round(204.0f * (1.0f - (float)fl / 220.0f)) << 24 | 0xFFFFFF);
        }
    }

    private void poseChip(GuiGraphics g, Font f, Selfie.Pose p, int i, int cx, int y, float alfa, int mx, int my, boolean cursor) {
        boolean ap;
        String s = i + 1 + " " + p.nome();
        int cw = f.m_92895_(s) + 8;
        int x = cx - cw / 2;
        boolean ativo = Selfie.pose == p;
        boolean bl = ap = cursor && Camera.dentro(mx, my, x, y, cw, 13);
        int fundo = ativo ? 16766011 : (ap ? 0x505058 : 0);
        g.m_280509_(x, y, x + cw, y + 13, Math.round(alfa * (float)(ativo ? 242 : 153)) << 24 | fundo);
        g.m_280056_(f, s, x + 4, y + 3, Math.round(alfa * 255.0f) << 24 | (ativo ? 0x111111 : 0xFFFFFF), false);
        this.zonasSelfie.zona(x, y, cw, 13, () -> {
            Selfie.pose = p;
        });
    }

    private void botaoSelfie(GuiGraphics g, Font f, int cx, int y, String s, boolean ativo, float alfa, int mx, int my, boolean cursor, Runnable acao) {
        int cw = f.m_92895_(s) + 18;
        int x = cx - cw / 2;
        boolean ap = cursor && Camera.dentro(mx, my, x, y, cw, 13);
        g.m_280509_(x, y, x + cw, y + 13, Math.round(alfa * 153.0f) << 24 | (ap ? 0x505058 : 0));
        Glifo.RELOGIO.desenhar(g, (float)(x + 3), (float)(y + 2), 1.0f, Math.round(alfa * 255.0f) << 24 | (ativo ? 16766011 : 0xFFFFFF));
        g.m_280056_(f, s, x + 14, y + 3, Math.round(alfa * 255.0f) << 24 | (ativo ? 16766011 : 0xFFFFFF), false);
        this.zonasSelfie.zona(x, y, cw, 13, acao);
    }

    private static void cantoMoldura(GuiGraphics g, int x, int y, int w, int h, int cor) {
        int l = 10;
        g.m_280509_(x, y, x + l, y + 1, cor);
        g.m_280509_(x, y, x + 1, y + l, cor);
        g.m_280509_(x + w - l, y, x + w, y + 1, cor);
        g.m_280509_(x + w - 1, y, x + w, y + l, cor);
        g.m_280509_(x, y + h - 1, x + l, y + h, cor);
        g.m_280509_(x, y + h - l, x + 1, y + h, cor);
        g.m_280509_(x + w - l, y + h - 1, x + w, y + h, cor);
        g.m_280509_(x + w - 1, y + h - l, x + w, y + h, cor);
    }

    private static void disco(GuiGraphics g, int cx, int cy, int r, int cor) {
        for (int j = -r; j < r; ++j) {
            float dy = (float)j + 0.5f;
            int d = (int)Math.floor(Math.sqrt(Math.max(0.0f, (float)(r * r) - dy * dy)));
            if (d <= 0) continue;
            g.m_280509_(cx - d, cy + j, cx + d, cy + j + 1, cor);
        }
    }

    private static boolean dentro(int mx, int my, int x, int y, int w, int h) {
        return mx >= x && mx < x + w && my >= y && my < y + h;
    }

    public boolean toqueSelfie(int x, int y) {
        return this.zonasSelfie.tocar(x, y);
    }

    public boolean emSelfie() {
        return this.selfie;
    }
}

