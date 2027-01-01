/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.mojang.blaze3d.vertex.PoseStack
 *  com.mojang.math.Axis
 *  javax.annotation.Nullable
 *  net.minecraft.Util
 *  net.minecraft.client.Minecraft
 *  net.minecraft.client.multiplayer.ClientLevel
 *  net.minecraft.client.resources.sounds.SimpleSoundInstance
 *  net.minecraft.client.resources.sounds.SoundInstance
 *  net.minecraft.network.chat.Component
 *  net.minecraft.sounds.SoundEvent
 *  net.minecraft.sounds.SoundEvents
 *  net.minecraft.util.Mth
 */
package dev.cinebloco.client.peraos;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import dev.cinebloco.CineBloco;
import dev.cinebloco.block.ScreenBlockEntity;
import dev.cinebloco.client.ClientClock;
import dev.cinebloco.client.mao.Celular3D;
import dev.cinebloco.client.media.PhoneRuntime;
import dev.cinebloco.client.media.ScreenRuntime;
import dev.cinebloco.client.media.YtDlp;
import dev.cinebloco.client.peraos.Aparelhos;
import dev.cinebloco.client.peraos.App;
import dev.cinebloco.client.peraos.Capas;
import dev.cinebloco.client.peraos.Central;
import dev.cinebloco.client.peraos.Galeria;
import dev.cinebloco.client.peraos.Glifo;
import dev.cinebloco.client.peraos.Mola;
import dev.cinebloco.client.peraos.Preferencias;
import dev.cinebloco.client.peraos.Relogio;
import dev.cinebloco.client.peraos.Tela;
import dev.cinebloco.client.peraos.VolumeLado;
import dev.cinebloco.client.peraos.apps.Ajustes;
import dev.cinebloco.client.peraos.apps.Camera;
import dev.cinebloco.client.peraos.apps.Controle;
import dev.cinebloco.client.peraos.apps.GaleriaApp;
import dev.cinebloco.client.peraos.apps.Musica;
import dev.cinebloco.client.peraos.apps.PeraTube;
import dev.cinebloco.client.peraos.apps.RelogioApp;
import dev.cinebloco.client.peraos.apps.Transmitir;
import dev.cinebloco.screen.ControlAction;
import dev.cinebloco.screen.MediaItem;
import dev.cinebloco.screen.MediaProgram;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.function.Consumer;
import java.util.function.Supplier;
import javax.annotation.Nullable;
import net.minecraft.Util;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;

public final class PeraOS {
    private static final PeraOS CELULAR = new PeraOS(Tela.Modelo.CELULAR);
    private static final PeraOS TABLET = new PeraOS(Tela.Modelo.TABLET);
    public static final int TOPO = 12;
    public static final int BASE = 12;
    private static final int BRANCO = -1;
    public final Tela.Modelo modelo;
    public final int w;
    public final int h;
    public final boolean tablet;
    private final List<App> apps = new ArrayList<App>();
    private final List<String> doca = List.of("peratube", "musica", "camera", "galeria");
    private final List<String> grade = List.of("controle", "transmitir", "ajustes", "relogio");
    final Capas capas = new Capas();
    private boolean bloqueado = true;
    private final Mola capa = new Mola(0.42f, 1.0f, 1.0f);
    private long mexeuEm = Util.m_137550_();
    private final Mola penumbra = new Mola(0.5f, 1.0f, 1.0f);
    private static final float PENUMBRA = 0.35f;
    private float arrastoCapa;
    private long pulinho;
    private long abaixouEm = -4611686018427387904L;
    private boolean abrindoDoBloqueio;
    @Nullable
    private int[] playBloqueio;
    @Nullable
    private App app;
    private boolean fechandoApp;
    private int[] origem = new int[]{0, 0, 24, 24};
    private final Mola janX = new Mola(0.44f, 1.0f, 0.0f);
    private final Mola janY = new Mola(0.44f, 1.0f, 0.0f);
    private final Mola janW = new Mola(0.44f, 1.0f, 24.0f);
    private final Mola janH = new Mola(0.44f, 1.0f, 24.0f);
    private float jx;
    private float jy;
    private float jw;
    private float jh;
    private float jp;
    @Nullable
    private App appAtras;
    final Central central = new Central(this);
    private final VolumeLado volumeLado = new VolumeLado();
    private boolean acesa = true;
    private long acendeuEm = -4611686018427387904L;
    private long apagouEm = -4611686018427387904L;
    private Gesto gesto = Gesto.NENHUM;
    private int px0;
    private int py0;
    private float ultX;
    private float ultY;
    private float vy;
    private long ultT;
    private boolean movido;
    @Nullable
    public Mao mao;
    public boolean deitadoAgora;
    public int sentido = 1;
    private int pipCanto = 3;
    private final Mola pipMX = new Mola(0.36f, 0.82f, 0.0f);
    private final Mola pipMY = new Mola(0.36f, 0.82f, 0.0f);
    private boolean pipVisivel;
    private boolean pipArrastando;
    private long pipApareceu;
    private long pipControlesAte;
    private int pipFechado = -1;
    @Nullable
    private int[] pipRect;
    @Nullable
    private Ilha ilhaAviso;
    @Nullable
    private Ilha ilhaConteudo;
    @Nullable
    private Ilha ilhaAntes;
    private long ilhaEm;
    private long conteudoEm;
    private boolean expandidaAntes;
    @Nullable
    private int[] ilhaRect;
    private final Mola ilhaW = new Mola(0.36f, 0.66f, 6.0f);
    private final Mola ilhaH = new Mola(0.36f, 0.66f, 6.0f);
    public static final int ILHA_VERDE = -13577896;
    public static final int ILHA_VERMELHO = -47814;
    public static final int ILHA_LARANJA = -24822;
    public static final int ILHA_AZUL = -16087809;
    public static final int ILHA_AMARELO = -10742;
    public static final int ILHA_ROSA = -51361;
    public static final int ILHA_CINZA = -7434605;
    public static final int ILHA_LILAS = -5917441;
    @Nullable
    private ScreenBlockEntity perto;
    private static final Ilha MUSICA_TOCANDO = new Ilha(Glifo.MUSICA, -51361, null, null, -13577896, false, true, Long.MAX_VALUE);

    public static PeraOS de(Tela.Modelo m) {
        return m == Tela.Modelo.TABLET ? TABLET : CELULAR;
    }

    private PeraOS(Tela.Modelo m) {
        this.modelo = m;
        this.w = m.w;
        this.h = m.h;
        this.tablet = m == Tela.Modelo.TABLET;
        this.registrar(new PeraTube());
        this.registrar(new Controle());
        this.registrar(new Transmitir());
        this.registrar(new Musica());
        this.registrar(new Camera());
        this.registrar(new GaleriaApp());
        this.registrar(new Ajustes());
        this.registrar(new RelogioApp());
    }

    public void registrar(App a) {
        a.ligar(this);
        for (int i = 0; i < this.apps.size(); ++i) {
            if (!this.apps.get(i).id().equals(a.id())) continue;
            this.apps.set(i, a);
            return;
        }
        this.apps.add(a);
    }

    @Nullable
    public App app(String id) {
        for (App a : this.apps) {
            if (!a.id().equals(id)) continue;
            return a;
        }
        return null;
    }

    @Nullable
    public App aberto() {
        return this.fechandoApp ? null : this.app;
    }

    public void levantou() {
        Preferencias.carregar();
        this.segurarSeRodando();
        this.acender();
        this.mexeu();
        this.gesto = Gesto.NENHUM;
    }

    public void mexeu() {
        this.mexeuEm = Util.m_137550_();
    }

    private void bloqueioAutomatico() {
        this.segurarSeRodando();
        long limite = (long)Preferencias.bloqueio * 1000L;
        if (limite <= 0L || !this.acesa) {
            this.penumbra.alvo(1.0f);
            return;
        }
        long ocioso = Util.m_137550_() - this.mexeuEm;
        long escurece = Math.min(10000L, limite / 4L);
        if (ocioso >= limite) {
            this.travar();
            this.apagar();
            this.penumbra.ir(1.0f);
            return;
        }
        this.penumbra.alvo(ocioso >= limite - escurece ? 0.35f : 1.0f);
    }

    public float brilhoAgora() {
        return Preferencias.brilho * Mth.m_14036_((float)this.penumbra.get(), (float)0.35f, (float)1.0f);
    }

    public void apagar() {
        if (!this.acesa) {
            return;
        }
        this.acesa = false;
        this.apagouEm = Util.m_137550_();
    }

    public void acender() {
        long agora = Util.m_137550_();
        if (this.acesa) {
            this.mexeuEm = agora;
            return;
        }
        if (Preferencias.bloqueio > 0 && agora - this.mexeuEm >= (long)Preferencias.bloqueio * 1000L) {
            this.travar();
        }
        this.acesa = true;
        this.acendeuEm = agora;
        this.mexeuEm = agora;
        this.penumbra.ir(1.0f);
    }

    private void telaApagada(Tela t) {
        t.ret(0, 0, this.w, this.h, -16448249);
        PoseStack ps = t.g().m_280168_();
        ps.m_85836_();
        ps.m_252880_((float)this.w * 0.15f, (float)(-this.h) * 0.05f, 0.0f);
        ps.m_252781_(Axis.f_252403_.m_252977_(28.0f));
        t.ret(0, 0, Math.round((float)this.w * 0.35f), Math.round((float)this.h * 1.2f), 0xAFFFFFF);
        t.ret(Math.round((float)this.w * 0.38f), 0, Math.round((float)this.w * 0.06f), Math.round((float)this.h * 1.2f), 0x8FFFFFF);
        ps.m_85849_();
    }

    private static boolean videoTocando() {
        PhoneRuntime pr = PhoneRuntime.get();
        return pr.program().hasMedia() && pr.playing() && !pr.pocket();
    }

    private boolean algoRodando() {
        PhoneRuntime pr = PhoneRuntime.get();
        return pr.program().hasMedia() && pr.playing() || this.app != null && !this.fechandoApp && this.app.mira();
    }

    private void segurarSeRodando() {
        if (this.algoRodando()) {
            this.mexeuEm = Math.max(this.mexeuEm, Util.m_137550_());
        }
    }

    private void travar() {
        this.bloqueado = true;
        this.capa.jeito(0.42f, 1.0f).ir(1.0f);
        this.abrindoDoBloqueio = false;
    }

    public void abaixou() {
        this.abaixouEm = Util.m_137550_();
        this.gesto = Gesto.NENHUM;
        this.pipArrastando = false;
        this.central.fecharJa();
        if (this.app != null && this.app.mira()) {
            this.app.fechou();
            this.app = null;
            this.fechandoApp = false;
        }
        this.capas.soltarTudo();
        Galeria.soltarTudo();
    }

    public void tick() {
        this.capas.tick();
        Galeria.tick();
        this.perto = null;
        List<ScreenBlockEntity> l = Aparelhos.perto();
        if (!l.isEmpty()) {
            this.perto = l.get(0);
        }
        if (this.app != null) {
            this.app.tick();
        }
    }

    private boolean janelaChegou() {
        boolean a = this.janX.chegou(0.4f);
        boolean b = this.janY.chegou(0.4f);
        boolean c = this.janW.chegou(0.6f);
        boolean d = this.janH.chegou(0.6f);
        return a && b && c && d;
    }

    private boolean janelaCheia() {
        return this.app != null && !this.fechandoApp && this.janW.alvo() >= (float)this.w && this.janelaChegou();
    }

    public boolean querMira() {
        return !this.bloqueado && this.janelaCheia() && this.app.mira() && !this.central.visivel();
    }

    public void cliqueMira(int botao) {
        this.mexeu();
        if (this.querMira()) {
            this.app.cliqueMira(botao);
        }
    }

    public boolean querDeitado() {
        return !this.tablet && !this.bloqueado && this.janelaCheia() && this.app.deitado();
    }

    public int larguraAgora() {
        return this.deitadoAgora ? this.h : this.w;
    }

    public int alturaAgora() {
        return this.deitadoAgora ? this.w : this.h;
    }

    private int[] deitar(int x, int y) {
        int[] nArray;
        if (x < 0 || y < 0) {
            return new int[]{-1, -1};
        }
        if (this.sentido > 0) {
            int[] nArray2 = new int[2];
            nArray2[0] = y;
            nArray = nArray2;
            nArray2[1] = this.w - 1 - x;
        } else {
            int[] nArray3 = new int[2];
            nArray3[0] = this.h - 1 - y;
            nArray = nArray3;
            nArray3[1] = x;
        }
        return nArray;
    }

    public void desenharNaMao(Tela t, float pt) {
        this.deitadoAgora = false;
        this.desenhar(t, -1, -1, pt);
    }

    public void tickNaMao() {
        this.segurarSeRodando();
        this.capas.tick();
        Galeria.tick();
        this.perto = null;
        List<ScreenBlockEntity> l = Aparelhos.perto();
        if (!l.isEmpty()) {
            this.perto = l.get(0);
        }
    }

    public boolean animandoNaMao() {
        long agora = Util.m_137550_();
        if (!this.acesa) {
            return agora - this.apagouEm < 300L;
        }
        if (agora - this.acendeuEm < 600L) {
            return true;
        }
        if (this.ilhaAviso != null || !this.ilhaW.parada() || this.central.visivel() || agora - this.abaixouEm < 1500L || !this.capa.parada() || !this.penumbra.parada()) {
            return true;
        }
        return this.app != null && !this.janelaChegou();
    }

    public boolean appParaFechar() {
        if (this.bloqueado || this.deitadoAgora || this.gesto != Gesto.NENHUM || this.central.visivel() || !this.janelaCheia()) {
            return false;
        }
        return !this.app.id().equals("peratube") || !PeraOS.videoTocando();
    }

    public void puxarCasa(float p) {
        if (this.app == null || this.fechandoApp) {
            return;
        }
        this.cartao((float)this.w / 2.0f, (float)(this.h - 6) - p * (float)this.h * 0.45f, (float)this.w / 2.0f, this.h - 6);
    }

    public void soltarCasa() {
        this.fecharApp();
    }

    public boolean digitando() {
        return this.app != null && !this.fechandoApp && !this.bloqueado && this.app.digitando() && !this.central.visivel();
    }

    public void desenhar(Tela t, int mx, int my, float pt) {
        boolean telaCheia;
        boolean soBloqueio;
        this.bloqueioAutomatico();
        if (!this.acesa && Util.m_137550_() - this.apagouEm >= 250L) {
            this.telaApagada(t);
            return;
        }
        if (this.deitadoAgora && this.app != null && !this.fechandoApp) {
            t.ret(0, 0, this.w, this.h, -16777216);
            PoseStack ps = t.g().m_280168_();
            ps.m_85836_();
            if (this.sentido > 0) {
                ps.m_252880_((float)this.w, 0.0f, 0.0f);
                ps.m_252781_(Axis.f_252403_.m_252977_(90.0f));
            } else {
                ps.m_252880_(0.0f, (float)this.h, 0.0f);
                ps.m_252781_(Axis.f_252403_.m_252977_(-90.0f));
            }
            int[] m = this.deitar(mx, my);
            this.app.desenhar(t, 0, 0, this.h, this.w, m[0], m[1], pt);
            this.ilha(t, this.h, false);
            ps.m_85849_();
            this.volumeLado.desenhar(t, this.tablet, this.sentido, Celular3D.sentido() < 0);
            this.furo(t);
            return;
        }
        this.andarJanela();
        float acorda = PeraOS.suave(Mth.m_14036_((float)((float)(Util.m_137550_() - this.acendeuEm) / 420.0f), (float)0.0f, (float)1.0f));
        if (acorda < 1.0f) {
            t.g().m_280168_().m_85836_();
            PeraOS.escala(t.g().m_280168_(), (float)this.w / 2.0f, (float)this.h / 2.0f, 1.0f + 0.035f * (1.0f - acorda));
        }
        if (this.app != null && this.fechandoApp && this.janelaChegou()) {
            this.app.fechou();
            this.app = null;
            this.fechandoApp = false;
        }
        float c = this.capa.get();
        boolean cheia = this.janelaCheia();
        boolean bl = soBloqueio = this.bloqueado && c >= 0.9995f && this.pulinhoY() == 0.0f && !this.abrindoDoBloqueio;
        if (cheia) {
            this.abrindoDoBloqueio = false;
            this.soltarAppAtras();
        }
        if (!soBloqueio) {
            if (cheia) {
                t.ret(0, 0, this.w, this.h, this.app.fundo());
                this.app.desenhar(t, 0, 12, this.w, this.h - 12 - 12, mx, my, pt);
            } else {
                float z;
                float f = z = this.app != null && !this.abrindoDoBloqueio ? this.jp : 0.0f;
                if (!this.abrindoDoBloqueio) {
                    z = Math.max(z, Mth.m_14036_((float)c, (float)0.0f, (float)1.0f));
                }
                this.fundo(t, mx, my, this.abrindoDoBloqueio ? this.jp : z);
                if (this.app != null) {
                    this.janela(t, pt);
                }
            }
        }
        this.pip(t, mx, my);
        boolean escura = this.app != null && !this.fechandoApp && this.jp > 0.5f && this.app.barraEscura() && c < 0.5f;
        boolean bl2 = telaCheia = cheia && !this.bloqueado && this.app.telaCheia();
        if (!this.abrindoDoBloqueio && (c > 5.0E-4f || this.bloqueado)) {
            t.g().m_280168_().m_85836_();
            t.g().m_280168_().m_252880_(0.0f, (float)Math.round(-(1.0f - c) * (float)this.h + this.pulinhoY()), 0.0f);
            this.bloqueio(t);
            t.g().m_280168_().m_85849_();
        }
        if (!telaCheia) {
            boolean noBloqueio = c > 0.5f && !this.abrindoDoBloqueio || this.abrindoDoBloqueio && this.jp < 0.5f;
            this.barra(t, noBloqueio, escura && !noBloqueio);
            this.barrinha(t, escura && !noBloqueio ? -870704094 : -419430401);
        }
        this.central.desenhar(t);
        this.ilha(t, this.w, true);
        if (!this.central.visivel()) {
            this.volumeLado.desenhar(t, this.tablet, 0, Celular3D.sentido() < 0);
        }
        if (acorda < 1.0f) {
            t.g().m_280168_().m_85849_();
            t.ret(0, 0, this.w, this.h, Math.round((1.0f - acorda) * 255.0f) << 24);
        }
        if (!this.acesa) {
            t.ret(0, 0, this.w, this.h, Math.round(PeraOS.suave((float)(Util.m_137550_() - this.apagouEm) / 250.0f) * 255.0f) << 24);
        }
        this.furo(t);
    }

    private void soltarAppAtras() {
        if (this.appAtras != null && this.appAtras != this.app) {
            this.appAtras.fechou();
        }
        this.appAtras = null;
    }

    private void andarJanela() {
        float cx = this.janX.get();
        float cy = this.janY.get();
        this.jw = Math.max(1.0f, this.janW.get());
        this.jh = Math.max(1.0f, this.janH.get());
        this.jx = cx - this.jw / 2.0f;
        this.jy = cy - this.jh / 2.0f;
        float a0 = this.origem[2] * this.origem[3];
        this.jp = Mth.m_14036_((float)((this.jw * this.jh - a0) / Math.max(1.0f, (float)(this.w * this.h) - a0)), (float)0.0f, (float)1.0f);
    }

    private boolean doIcone() {
        return this.app != null && Arrays.equals(this.origem, this.icone(this.app.id()));
    }

    private void janelaPara(float x, float y, float ww, float hh, float resposta, float amortecimento) {
        for (Mola m : new Mola[]{this.janX, this.janY, this.janW, this.janH}) {
            m.jeito(resposta, amortecimento);
        }
        this.janX.soltar(x);
        this.janY.soltar(y);
        this.janW.soltar(ww);
        this.janH.soltar(hh);
    }

    private void fundo(Tela t, int mx, int my, float z) {
        PoseStack ps = t.g().m_280168_();
        if (this.abrindoDoBloqueio) {
            this.bloqueio(t);
        } else if (this.appAtras != null && !this.fechandoApp) {
            t.ret(0, 0, this.w, this.h, this.appAtras.fundo());
            this.appAtras.desenhar(t, 0, 12, this.w, this.h - 12 - 12, -1, -1, 0.0f);
        } else {
            ps.m_85836_();
            PeraOS.escala(ps, (float)this.w / 2.0f, (float)this.h / 2.0f, 1.0f + 0.035f * z);
            this.papel(t);
            ps.m_85849_();
            float ax = this.app != null ? (float)this.origem[0] + (float)this.origem[2] / 2.0f : (float)this.w / 2.0f;
            float ay = this.app != null ? (float)this.origem[1] + (float)this.origem[3] / 2.0f : (float)this.h / 2.0f;
            ps.m_85836_();
            PeraOS.escala(ps, ax, ay, 1.0f + 0.11f * z);
            this.inicio(t, z > 0.01f ? -1 : mx, z > 0.01f ? -1 : my);
            ps.m_85849_();
        }
        if (z > 0.002f) {
            t.ret(0, 0, this.w, this.h, Math.round(0.34f * Math.min(1.0f, z) * 255.0f) << 24);
        }
    }

    private static void escala(PoseStack ps, float cx, float cy, float s) {
        ps.m_252880_(cx, cy, 0.0f);
        ps.m_85841_(s, s, 1.0f);
        ps.m_252880_(-cx, -cy, 0.0f);
    }

    private void janela(Tela t, float pt) {
        float aIcone;
        float p = this.jp;
        int wx = Math.round(this.jx);
        int wy = Math.round(this.jy);
        int ww = Math.round(this.jw);
        int wh = Math.round(this.jh);
        int r = Math.round(Math.min(Math.min(9.0f, 60.0f * (1.0f - p)), this.jw / 4.8f));
        boolean icone = this.doIcone();
        float aFundo = icone ? Mth.m_14036_((float)(p / 0.12f), (float)0.0f, (float)1.0f) : 1.0f;
        float aApp = icone ? Mth.m_14036_((float)((p - 0.04f) / 0.3f), (float)0.0f, (float)1.0f) : Mth.m_14036_((float)(0.3f + p * 3.0f), (float)0.0f, (float)1.0f);
        float f = aIcone = icone ? Mth.m_14036_((float)(1.0f - p / 0.32f), (float)0.0f, (float)1.0f) : 0.0f;
        if (aFundo > 0.003f) {
            t.arred(wx, wy, ww, wh, r, (int)(aFundo * 255.0f) << 24 | this.app.fundo() & 0xFFFFFF);
        }
        if (aApp > 0.003f) {
            t.camada(0);
            t.ret(0, 0, this.w, this.h, this.app.fundo());
            this.app.desenhar(t, 0, 12, this.w, this.h - 12 - 12, -1, -1, pt);
            t.fimCamada();
            float s = this.jw / (float)this.w;
            float ch = (float)this.h * s;
            t.comporCamada(0, this.jx, this.jy + this.jh / 2.0f - ch / 2.0f, this.jw, ch, wx, wy, ww, wh, r, aApp);
        }
        if (aIcone > 0.003f) {
            float is = Math.min(this.jw, this.jh);
            t.imgAlfa(this.app.icone(), this.jx + this.jw / 2.0f - is / 2.0f, this.jy + this.jh / 2.0f - is / 2.0f, is, is, 24, 24, aIcone);
        }
    }

    private boolean pipQuer() {
        PhoneRuntime pr = PhoneRuntime.get();
        if (!pr.program().hasMedia() || pr.pocket() || this.pipFechado == pr.program().serial()) {
            return false;
        }
        App a = this.app != null && !this.fechandoApp ? this.app : null;
        return a == null || !a.id().equals("peratube") && !a.mira() && !a.telaCheia();
    }

    private float[] pipCantoXY(int canto, int pw, int ph) {
        float x;
        float f = x = canto % 2 == 0 ? 6.0f : (float)(this.w - 6 - pw);
        float y = canto < 2 ? 18.0f : (float)(this.h - (this.tablet ? 52 : 58) - ph);
        return new float[]{x, y};
    }

    private void pip(Tela t, int mx, int my) {
        if (!this.pipQuer()) {
            this.pipRect = null;
            this.pipVisivel = false;
            return;
        }
        PhoneRuntime pr = PhoneRuntime.get();
        PhoneRuntime.setWatching(true);
        int pw = this.tablet ? 110 : 84;
        int ph = Math.round((float)(pw * 9) / 16.0f);
        float[] alvo = this.pipCantoXY(this.pipCanto, pw, ph);
        if (!this.pipVisivel) {
            this.pipMX.ir(alvo[0]);
            this.pipMY.ir(alvo[1]);
            this.pipVisivel = true;
            this.pipApareceu = Util.m_137550_();
        } else if (!(this.pipArrastando || this.pipMX.alvo() == alvo[0] && this.pipMY.alvo() == alvo[1])) {
            this.pipMX.alvo(alvo[0]);
            this.pipMY.alvo(alvo[1]);
        }
        int x = Math.round(this.pipMX.get());
        int y = Math.round(this.pipMY.get());
        float e = Mth.m_14036_((float)((float)(Util.m_137550_() - this.pipApareceu) / 320.0f), (float)0.0f, (float)1.0f);
        float s = e >= 1.0f ? 1.0f : 0.6f + 0.4f * PeraOS.voltaComPulo(e);
        PoseStack ps = t.g().m_280168_();
        ps.m_85836_();
        if (s != 1.0f) {
            PeraOS.escala(ps, (float)x + (float)pw / 2.0f, (float)y + (float)ph / 2.0f, s);
        }
        t.arred(x - 2, y - 1, pw + 4, ph + 4, 6, 0x40000000);
        t.arred(x - 2, y - 2, pw + 4, ph + 4, 6, -16119284);
        t.ret(x, y, pw, ph, -16777216);
        ScreenRuntime.Content c = pr.content();
        MediaItem it = PeraOS.itemDoCelular(pr);
        if (c != null && c.width() > 0 && c.height() > 0) {
            float ma = (float)c.width() / (float)c.height();
            float fw = pw;
            float fh = ph;
            if (ma > (float)pw / (float)ph) {
                fh = (float)pw / ma;
            } else {
                fw = (float)ph * ma;
            }
            t.imgParte(c.texture(), (float)x + ((float)pw - fw) / 2.0f, (float)y + ((float)ph - fh) / 2.0f, fw, fh, 0.0f, 0.0f, c.width(), c.height(), c.width(), c.height());
        } else if (it != null) {
            this.capas.desenhar(t, Capas.de(it), x, y, pw, ph, -15395044, Glifo.PLAY);
        }
        long agora = Util.m_137550_();
        if (agora < this.pipControlesAte || !pr.playing()) {
            t.ret(x, y, pw, ph, 0x66000000);
            Glifo.FECHAR.desenhar(t, x + 4, y + 4, -1);
            Glifo.TELA_CHEIA.desenhar(t, x + pw - 13, y + 4, -1);
            (pr.playing() ? Glifo.PAUSA : Glifo.PLAY).desenhar(t, (float)x + (float)pw / 2.0f - 9.0f, (float)y + (float)ph / 2.0f - 9.0f, 2.0f, -1);
        }
        long dur = pr.durationMs();
        long pos = Math.max(0L, pr.positionMs(ClientClock.serverNow()));
        if (dur > 0L) {
            t.ret(x, y + ph - 1, Math.round((float)pw * Math.min(1.0f, (float)pos / (float)dur)), 1, -52416);
        }
        ps.m_85849_();
        this.pipRect = new int[]{x, y, pw, ph};
    }

    private static float voltaComPulo(float x) {
        float c1 = 1.7f;
        float c3 = c1 + 1.0f;
        float u = x - 1.0f;
        return 1.0f + c3 * u * u * u + c1 * u * u;
    }

    private void tocouPip(int x, int y) {
        boolean botoes;
        int[] r = this.pipRect;
        if (r == null) {
            return;
        }
        PhoneRuntime pr = PhoneRuntime.get();
        boolean bl = botoes = Util.m_137550_() < this.pipControlesAte || !pr.playing();
        if (!botoes) {
            this.pipControlesAte = Util.m_137550_() + 3000L;
            return;
        }
        int lx = x - r[0];
        int ly = y - r[1];
        if (lx < 16 && ly < 16) {
            pr.control(ControlAction.PAUSE, 0L);
            this.pipFechado = pr.program().serial();
        } else if (lx > r[2] - 16 && ly < 16) {
            App a = this.app("peratube");
            if (a != null) {
                this.abrirApp(a, (int[])r.clone());
                if (a instanceof PeraTube) {
                    PeraTube pt = (PeraTube)a;
                    pt.abrirAssistindo();
                }
            }
        } else {
            pr.control(ControlAction.TOGGLE, 0L);
            this.pipControlesAte = Util.m_137550_() + 3000L;
        }
        this.clique();
    }

    public void avisoVolume(float antes, float nivel, int sentido) {
        this.mexeu();
        this.volumeLado.mostrar(antes, nivel, sentido);
    }

    public void botaoLigar() {
        this.mexeu();
        if (this.acesa) {
            this.travar();
            this.apagar();
            Minecraft.m_91087_().m_91106_().m_120367_((SoundInstance)SimpleSoundInstance.m_119755_((SoundEvent)((SoundEvent)SoundEvents.f_12490_.m_203334_()), (float)1.5f, (float)0.2f));
        } else {
            this.acender();
        }
    }

    public boolean acesa() {
        return this.acesa;
    }

    public void aviso(String texto) {
        this.mostrar(new Ilha(null, -1, texto, null, 0, false, false, 2800L));
    }

    public void aviso(Glifo icone, int cor, Glifo fim, int corFim) {
        this.mostrar(new Ilha(icone, cor, null, fim, corFim, false, false, 1700L));
    }

    public void aviso(Glifo icone, int cor, String valor) {
        this.mostrar(new Ilha(icone, cor, valor, null, 0, false, false, 2200L));
    }

    public void avisoErro(String texto) {
        this.mostrar(new Ilha(Glifo.FECHAR, -47814, texto, null, 0, false, false, 3200L));
    }

    public void alarme(Glifo icone, int cor, String hora) {
        this.mostrar(new Ilha(icone, cor, hora, null, 0, true, false, 5000L));
    }

    private void mostrar(Ilha a) {
        this.ilhaAviso = a;
        this.ilhaEm = Util.m_137550_();
    }

    @Nullable
    private Ilha atividade() {
        PhoneRuntime pr = PhoneRuntime.get();
        if (this.bloqueado || !pr.pocket() || !pr.playing() || PeraOS.itemDoCelular(pr) == null) {
            return null;
        }
        if (this.app != null && !this.fechandoApp && this.app.id().equals("musica")) {
            return null;
        }
        return MUSICA_TOCANDO;
    }

    /*
     * Enabled force condition propagation
     * Lifted jumps to return sites
     */
    private boolean expandida(Tela t, Ilha c, int larg) {
        if (c.musica()) return false;
        if (c.valor() == null) {
            return false;
        }
        if (c.icone() == null) return true;
        if (t.largura(c.valor(), 0.6666667f) > (float)(this.tablet ? 96 : 44)) return true;
        if (larg >= 120) return false;
        return true;
    }

    private float lado(Tela t, Ilha c) {
        float fim = c.musica() || c.fim() != null ? 9.0f : (c.valor() == null ? 0.0f : t.largura(c.valor(), 0.6666667f));
        return Math.max(9.0f, fim);
    }

    private void ilha(Tela t, int larg, boolean comFuro) {
        Ilha c;
        long agora = Util.m_137550_();
        Ilha a = this.ilhaAviso;
        if (a != null && agora - this.ilhaEm > a.dura()) {
            a = null;
            this.ilhaAviso = null;
        }
        Ilha ilha = c = a != null ? a : this.atividade();
        if (c != this.ilhaConteudo) {
            this.ilhaAntes = this.ilhaConteudo;
            this.expandidaAntes = this.ilhaConteudo != null && this.expandida(t, this.ilhaConteudo, larg);
            this.ilhaConteudo = c;
            this.conteudoEm = agora;
        }
        float k = 0.6666667f;
        float furoW = comFuro ? 6.0f : 0.0f;
        boolean exp = c != null && this.expandida(t, c, larg);
        List<Object> linhas = List.of();
        float alvoW = 6.0f;
        float alvoH = 6.0f;
        if (c != null && exp) {
            float textoMax = Math.min(larg - 16, this.tablet ? 230 : larg - 16) - (c.icone() == null ? 20 : 34);
            linhas = t.quebrar(c.valor(), textoMax, k, 2);
            float tw = 0.0f;
            for (String string : linhas) {
                tw = Math.max(tw, t.largura(string, k));
            }
            alvoW = Math.min((float)(larg - 12), Math.max(74.0f, tw + (float)(c.icone() == null ? 22 : 36)));
            alvoH = linhas.size() > 1 ? 30.0f : 23.0f;
        } else if (c != null) {
            alvoW = 2.0f * this.lado(t, c) + furoW + (float)(comFuro ? 14 : 12) + 8.0f;
            alvoH = 10.0f;
        }
        this.ilhaW.alvo(alvoW);
        this.ilhaH.alvo(alvoH);
        float iw = this.ilhaW.get();
        float ih = this.ilhaH.get();
        if (c == null && iw < 6.3f && ih < 6.3f) {
            this.ilhaW.ir(6.0f);
            this.ilhaH.ir(6.0f);
            this.ilhaRect = null;
            this.ilhaAntes = null;
            return;
        }
        float x = (float)larg / 2.0f - iw / 2.0f;
        float f = comFuro ? 6.0f - Math.min(ih, 10.0f) / 2.0f : 3.0f;
        int xi = Math.round(x);
        int yi = Math.round(f);
        int wi = Math.max(1, Math.round(iw));
        int hi = Math.max(1, Math.round(ih));
        t.arred(xi, yi, wi, hi, Math.min(hi / 2, 11), -16777216);
        this.ilhaRect = new int[]{xi, yi, wi, hi};
        t.recortar(xi, yi, wi, hi);
        float xa = Mth.m_14036_((float)((float)(agora - this.conteudoEm) / 110.0f), (float)0.0f, (float)1.0f);
        if (this.ilhaAntes != null && xa < 1.0f) {
            this.conteudo(t, this.ilhaAntes, this.expandidaAntes, x, f, iw, ih, comFuro, 1.0f - xa, 1.0f);
        }
        if (c != null) {
            float e = PeraOS.suave(Mth.m_14036_((float)((float)(agora - this.conteudoEm - 80L) / 170.0f), (float)0.0f, (float)1.0f));
            if (a != null && agora - this.ilhaEm > a.dura() - 130L) {
                e *= PeraOS.suave(Mth.m_14036_((float)((float)(a.dura() - (agora - this.ilhaEm)) / 130.0f), (float)0.0f, (float)1.0f));
            }
            if (e > 0.01f) {
                this.conteudo(t, c, exp, x, f, iw, ih, comFuro, e, 0.82f + 0.18f * e);
            }
        }
        t.soltar();
    }

    private void conteudo(Tela t, Ilha c, boolean exp, float x, float y, float iw, float ih, boolean comFuro, float alfa, float escala) {
        float pad;
        float k = 0.6666667f;
        int a8 = Math.round(Mth.m_14036_((float)alfa, (float)0.0f, (float)1.0f) * 255.0f);
        PoseStack ps = t.g().m_280168_();
        if (exp) {
            float topo = y + (float)(comFuro ? 10 : 2);
            float meio = topo + (ih - (topo - y)) / 2.0f;
            List<String> linhas = t.quebrar(c.valor(), iw - (float)(c.icone() == null ? 20 : 34), k, 2);
            float tx = x + (float)(c.icone() == null ? 10 : 24);
            float ty = meio - (float)(linhas.size() * 8) / 2.0f + 1.5f;
            if (c.icone() != null) {
                this.icone(t, c, x + 9.0f, meio - 4.5f, a8, escala);
            }
            for (int i = 0; i < linhas.size(); ++i) {
                t.texto(linhas.get(i), tx, ty + (float)(i * 8), a8 << 24 | 0xFFFFFF, k);
            }
            return;
        }
        float meio = y + ih / 2.0f;
        float f = pad = comFuro ? 7.0f : 6.0f;
        if (c.musica()) {
            MediaItem it = PeraOS.itemDoCelular(PhoneRuntime.get());
            if (it != null) {
                int cx = Math.round(x + pad);
                int cy = Math.round(meio - 4.5f);
                this.capas.desenhar(t, Capas.de(it), cx, cy, 9, 9, -12834696, Glifo.MUSICA);
                t.cantos(cx, cy, 9, 9, 2, -16777216);
                if (a8 < 250) {
                    t.ret(cx, cy, 9, 9, 255 - a8 << 24);
                }
            }
            this.barrinhas(t, x + iw - pad - 9.0f, meio - 4.5f, a8);
            return;
        }
        if (c.icone() != null) {
            this.icone(t, c, x + pad, meio - 4.5f, a8, escala);
        }
        if (c.fim() != null) {
            float fx = x + iw - pad - 9.0f;
            float fy = meio - 4.5f;
            ps.m_85836_();
            ps.m_252880_(fx + 4.5f, fy + 4.5f, 0.0f);
            ps.m_85841_(escala, escala, 1.0f);
            c.fim().desenhar(t, -4.5f, -4.5f, a8 << 24 | c.corFim() & 0xFFFFFF);
            ps.m_85849_();
        } else if (c.valor() != null) {
            float vw = t.largura(c.valor(), k);
            t.texto(c.valor(), x + iw - pad - vw, meio - 2.5f, a8 << 24 | (c.alarme() ? c.cor() : 0xFFFFFF) & 0xFFFFFF, k);
        }
    }

    private void icone(Tela t, Ilha c, float x, float y, int a8, float escala) {
        long d;
        float fase;
        PoseStack ps = t.g().m_280168_();
        ps.m_85836_();
        ps.m_252880_(x + 4.5f, y + 4.5f, 0.0f);
        ps.m_85841_(escala, escala, 1.0f);
        if (c.alarme() && (fase = (float)((d = Util.m_137550_() - this.ilhaEm) % 1200L) / 1200.0f) < 0.55f) {
            ps.m_252781_(Axis.f_252403_.m_252977_((float)Math.sin(fase * 40.0f) * 22.0f * (1.0f - fase / 0.55f)));
        }
        c.icone().desenhar(t, -4.5f, -4.5f, a8 << 24 | c.cor() & 0xFFFFFF);
        ps.m_85849_();
    }

    private void barrinhas(Tela t, float x, float y, int a8) {
        long f = Util.m_137550_();
        int cor = a8 << 24 | 0x30D158;
        for (int i = 0; i < 4; ++i) {
            float hh = 2.0f + 6.0f * (0.5f + 0.5f * (float)Math.sin((double)f / (110.0 + (double)(i * 37)) + (double)i * 1.7));
            t.g().m_280509_(Math.round(x + (float)i * 2.5f), Math.round(y + 9.0f - hh), Math.round(x + (float)i * 2.5f + 1.5f), Math.round(y + 9.0f), cor);
        }
    }

    private boolean tocouIlha(int x, int y) {
        int[] r = this.ilhaRect;
        if (r == null || this.ilhaConteudo == null || !this.ilhaConteudo.musica() || !PeraOS.dentro(new int[]{r[0] - 3, r[1] - 3, r[2] + 6, r[3] + 6}, x, y)) {
            return false;
        }
        this.abrirDireto("musica", (int[])r.clone(), a -> {
            if (a instanceof Musica) {
                Musica m = (Musica)a;
                m.abrirTocando();
            }
        });
        this.clique();
        return true;
    }

    private float pulinhoY() {
        long d = Util.m_137550_() - this.pulinho;
        if (d < 0L || d > 420L) {
            return 0.0f;
        }
        float x = (float)d / 420.0f;
        return -((float)Math.sin((double)x * Math.PI)) * 18.0f * (1.0f - x);
    }

    private static float suave(float x) {
        x = Math.max(0.0f, Math.min(1.0f, x));
        return x * x * (3.0f - 2.0f * x);
    }

    private void papel(Tela t) {
        String p;
        String string = p = Preferencias.papel == null ? "noite" : Preferencias.papel;
        if (p.startsWith("foto:")) {
            if (Galeria.desenhar(t, p.substring(5), 1024, 0, 0, this.w, this.h)) {
                t.ret(0, 0, this.w, this.h, 0x33000000);
                return;
            }
            p = "noite";
        }
        if (!p.equals("aurora") && !p.equals("grafite")) {
            p = "noite";
        }
        t.img(CineBloco.id("textures/peraos/papel_" + p + "_" + (this.tablet ? "tablet" : "celular") + ".png"), 0, 0, this.w, this.h, this.w, this.h);
    }

    private int[] botaoBloqueio(boolean direita) {
        int d = 22;
        int y = this.h - (this.tablet ? 42 : 48);
        return new int[]{direita ? this.w - (this.tablet ? 22 : 16) - d : (this.tablet ? 22 : 16), y, d, d};
    }

    private void bloqueio(Tela t) {
        ScreenRuntime.Content video;
        this.papel(t);
        int y0 = this.tablet ? 16 : 22;
        t.img(CineBloco.id("textures/peraos/cadeado.png"), (this.w - 10) / 2, y0, 10, 14, 5, 7);
        String data = t.cabe(Relogio.data(), this.w - 14, 1.0f);
        t.meio(data, y0 + 22, -419430401, 1.0f, true);
        String hora = Relogio.hora();
        int k = 3;
        int hy = y0 + 33;
        t.relogio(hora, (this.w - Tela.larguraRelogio(hora, k)) / 2, hy, k, -1);
        ClientLevel nivel = Minecraft.m_91087_().f_91073_;
        Glifo ceu = nivel != null && nivel.m_46471_() ? Glifo.CHUVA : (Relogio.noite() ? Glifo.LUA : Glifo.SOL);
        String tempo = Relogio.tempo() + " \u00b7 " + Relogio.temperatura() + "\u00b0";
        float kt = 0.6666667f;
        float tw = t.largura(tempo, kt) + 12.0f;
        int ty = hy + 16 * k + 7;
        ceu.desenhar(t, ((float)this.w - tw) / 2.0f, ty - 2, -637534209);
        t.texto(tempo, ((float)this.w - tw) / 2.0f + 12.0f, ty, -637534209, kt);
        PhoneRuntime pr = PhoneRuntime.get();
        MediaItem it = PeraOS.itemDoCelular(pr);
        ScreenRuntime.Content content = video = it != null && !pr.pocket() ? pr.content() : null;
        if (it != null && !pr.pocket()) {
            PhoneRuntime.setWatching(true);
        }
        this.playBloqueio = null;
        int cy = ty + 14;
        if (video != null && video.width() > 0 && video.height() > 0) {
            cw = this.tablet ? 132 : 126;
            cx = (this.w - cw) / 2;
            int vh = Math.round((float)((cw - 8) * 9) / 16.0f);
            t.arred(cx, cy, cw, vh + 26, 7, -1944842456);
            t.ret(cx + 4, cy + 4, cw - 8, vh, -16777216);
            float ma = (float)video.width() / (float)video.height();
            float fw = cw - 8;
            float fh = vh;
            if (ma > fw / fh) {
                fh = fw / ma;
            } else {
                fw = fh * ma;
            }
            t.imgParte(video.texture(), (float)(cx + 4) + ((float)(cw - 8) - fw) / 2.0f, (float)(cy + 4) + ((float)vh - fh) / 2.0f, fw, fh, 0.0f, 0.0f, video.width(), video.height(), video.width(), video.height());
            t.texto(t.cabe(PeraOS.titulo(it), cw - 24, 0.6666667f), cx + 6, cy + vh + 9, -1, 0.6666667f);
            (pr.playing() ? Glifo.PAUSA : Glifo.PLAY).desenhar(t, cx + cw - 14, cy + vh + 7, -1);
            this.playBloqueio = new int[]{cx + cw - 20, cy + vh + 2, 20, 22};
        } else if (it != null) {
            cw = this.tablet ? 180 : 126;
            cx = (this.w - cw) / 2;
            t.arred(cx, cy, cw, 34, 6, -1944842456);
            this.capas.desenhar(t, Capas.de(it), cx + 4, cy + 4, 26, 26, -12834696, Glifo.MUSICA);
            t.texto(t.cabe(PeraOS.titulo(it), cw - 54, 0.6666667f), cx + 34, cy + 8, -1, 0.6666667f);
            t.texto(t.cabe(Component.m_237115_((String)"cinebloco.peraos.tocando_celular").getString(), cw - 54, 0.6666667f), cx + 34, cy + 18, -1711276033, 0.6666667f);
            (pr.playing() ? Glifo.PAUSA : Glifo.PLAY).desenhar(t, cx + cw - 14, cy + 12, -1);
            this.playBloqueio = new int[]{cx + cw - 20, cy + 6, 20, 22};
        }
        for (int i = 0; i < 2; ++i) {
            int[] r = this.botaoBloqueio(i == 1);
            boolean ap = this.gesto == Gesto.BLOQUEIO && !this.movido && PeraOS.dentro(PeraOS.perto(r), this.px0, this.py0);
            t.arred(r[0], r[1], r[2], r[3], 11, ap ? -1711276033 : 0x4D000000);
            (i == 1 ? Glifo.FOTO : Glifo.RELOGIO).desenhar(t, (float)r[0] + 6.5f, (float)r[1] + 6.5f, ap ? -15395044 : -1);
        }
        t.meio(Component.m_237115_((String)"cinebloco.peraos.arraste").getString(), this.h - 22, -1493172225, 0.6666667f, false);
    }

    private static int[] perto(int[] r) {
        return new int[]{r[0] - 4, r[1] - 4, r[2] + 8, r[3] + 8};
    }

    @Nullable
    ScreenBlockEntity pertoAgora() {
        return this.perto;
    }

    @Nullable
    static MediaItem itemDoCelular(PhoneRuntime pr) {
        MediaProgram p = pr.program();
        if (!p.hasMedia()) {
            return null;
        }
        int i = p.index();
        return i >= 0 && i < pr.items().size() ? pr.items().get(i) : null;
    }

    static String titulo(MediaItem it) {
        if (!it.title().isEmpty()) {
            return it.title();
        }
        String k = YtDlp.knownTitle(it.url());
        return k.isEmpty() ? it.url() : k;
    }

    private int[] widgetRelogio() {
        int[] nArray;
        if (this.tablet) {
            int[] nArray2 = new int[4];
            nArray2[0] = 12;
            nArray2[1] = 18;
            nArray2[2] = 140;
            nArray = nArray2;
            nArray2[3] = 76;
        } else {
            int[] nArray3 = new int[4];
            nArray3[0] = 8;
            nArray3[1] = 18;
            nArray3[2] = this.w - 16;
            nArray = nArray3;
            nArray3[3] = 62;
        }
        return nArray;
    }

    private int[] widgetPerto() {
        int[] nArray;
        if (this.tablet) {
            int[] nArray2 = new int[4];
            nArray2[0] = 12;
            nArray2[1] = 102;
            nArray2[2] = 140;
            nArray = nArray2;
            nArray2[3] = 46;
        } else {
            int[] nArray3 = new int[4];
            nArray3[0] = 8;
            nArray3[1] = 140;
            nArray3[2] = this.w - 16;
            nArray = nArray3;
            nArray3[3] = 46;
        }
        return nArray;
    }

    private int[] doca() {
        if (this.tablet) {
            int dw = 154;
            return new int[]{(this.w - dw) / 2, this.h - 46, dw, 34};
        }
        return new int[]{6, this.h - 50, this.w - 12, 34};
    }

    @Nullable
    private int[] icone(String id) {
        int i = this.grade.indexOf(id);
        if (i >= 0) {
            if (this.tablet) {
                float col = (float)(this.w - 166 - 8) / 4.0f;
                return new int[]{Math.round(166.0f + col * (float)i + (col - 24.0f) / 2.0f), 26, 24, 24};
            }
            float col = (float)this.w / 4.0f;
            return new int[]{Math.round(col * (float)i + (col - 24.0f) / 2.0f), 96, 24, 24};
        }
        i = this.doca.indexOf(id);
        if (i >= 0) {
            int[] d = this.doca();
            if (this.tablet) {
                return new int[]{d[0] + 11 + i * 36, d[1] + 5, 24, 24};
            }
            float cd = (float)d[2] / 4.0f;
            return new int[]{Math.round((float)d[0] + cd * (float)i + (cd - 24.0f) / 2.0f), d[1] + 5, 24, 24};
        }
        return null;
    }

    private void inicio(Tela t, int mx, int my) {
        int[] r = this.widgetRelogio();
        t.arred(r[0], r[1], r[2], r[3], 7, 0x21FFFFFF);
        t.ret(r[0] + 6, r[1], r[2] - 12, 1, 0x1FFFFFFF);
        t.relogio(Relogio.hora(), r[0] + 9, r[1] + 9, 1, -1);
        t.texto(t.cabe(Relogio.dataCurta(), r[2] - 18, 1.0f), r[0] + 9, r[1] + 32, -1, 1.0f);
        t.texto(Relogio.tempo() + " \u00b7 " + Relogio.temperatura() + "\u00b0", r[0] + 9, r[1] + 44, -1275068417, 0.6666667f);
        Glifo ceu = Minecraft.m_91087_().f_91073_ != null && Minecraft.m_91087_().f_91073_.m_46471_() ? Glifo.CHUVA : (Relogio.noite() ? Glifo.LUA : Glifo.SOL);
        ceu.desenhar(t, (float)(r[0] + r[2] - 9 - 18), (float)(r[1] + 9), 2.0f, ceu == Glifo.SOL ? -11686 : -419430401);
        int[] p = this.widgetPerto();
        t.arred(p[0], p[1], p[2], p[3], 7, 0x21FFFFFF);
        t.texto(Component.m_237115_((String)"cinebloco.peraos.perto").getString(), p[0] + 8, p[1] + 6, -1493172225, 0.6666667f);
        ScreenBlockEntity be = this.perto;
        if (be == null) {
            t.texto(t.cabe(Component.m_237115_((String)"cinebloco.phone.none").getString(), p[2] - 16, 0.6666667f), p[0] + 8, p[1] + 24, -855638017, 0.6666667f);
        } else {
            t.arred(p[0] + 8, p[1] + 16, 22, 22, 5, Aparelhos.cor(be.type()));
            Aparelhos.glifo(be.type()).desenhar(t, (float)(p[0] + 8) + 6.6666665f, (float)(p[1] + 16) + 6.6666665f, -1);
            int tx = p[0] + 36;
            int tw = p[2] - 36 - 26;
            t.texto(t.cabe(be.displayName().getString(), tw, 1.0f), tx, p[1] + 17, -1, 1.0f);
            t.texto(t.cabe(Aparelhos.status(be), tw, 0.6666667f), tx, p[1] + 28, -1493172225, 0.6666667f);
            int bx = p[0] + p[2] - 22;
            int by = p[1] + 19;
            t.arred(bx, by, 16, 16, 8, -218103809);
            (Aparelhos.tocando(be) ? Glifo.PAUSA : Glifo.PLAY).desenhar(t, (float)bx + 3.3333333f, (float)by + 3.3333333f, -15395044);
        }
        String naJanela = this.app != null && !this.janelaCheia() && Arrays.equals(this.icone(this.app.id()), this.origem) ? this.app.id() : null;
        for (String id : this.grade) {
            this.desenharIcone(t, id, true, id.equals(naJanela));
        }
        int[] d = this.doca();
        t.arred(d[0], d[1], d[2], d[3], 9, 0x29FFFFFF);
        for (String id : this.doca) {
            this.desenharIcone(t, id, false, id.equals(naJanela));
        }
    }

    private void desenharIcone(Tela t, String id, boolean nome, boolean escondido) {
        App a = this.app(id);
        int[] r = this.icone(id);
        if (a == null || r == null) {
            return;
        }
        if (!escondido) {
            boolean apertado = this.gesto == Gesto.INICIO && !this.movido && PeraOS.dentro(r, this.px0, this.py0);
            t.img(a.icone(), r[0], r[1], 24, 24, 24, 24);
            if (apertado) {
                t.arred(r[0], r[1], 24, 24, 6, 0x55000000);
            }
        }
        if (nome) {
            float k = 0.6666667f;
            String s = a.nome();
            t.texto(s, (float)(r[0] + 12) - t.largura(s, k) / 2.0f, r[1] + 27, -1, k, true);
        }
    }

    private static boolean dentro(int[] r, int x, int y) {
        return x >= r[0] && x < r[0] + r[2] && y >= r[1] && y < r[1] + r[3];
    }

    private void barra(Tela t, boolean noBloqueio, boolean escura) {
        int cor = escura ? -15395044 : -1;
        float k = 0.6666667f;
        if (noBloqueio) {
            t.texto("Pera", 8.0f, 3.0f, escura ? cor : -637534209, k);
        } else {
            t.texto(Relogio.hora(), 8.0f, 3.0f, cor, k);
        }
        t.imgCor(CineBloco.id("textures/peraos/sinal.png"), this.w - 24, 3, 7, 5, 7, 5, cor);
        t.imgCor(CineBloco.id("textures/peraos/bateria.png"), this.w - 15, 3, 10, 6, 10, 6, cor);
    }

    private void barrinha(Tela t, int cor) {
        int bw = this.tablet ? 60 : 40;
        int dy = this.gesto == Gesto.CASA && this.movido ? Math.round(Math.max(-6.0f, Math.min(0.0f, (this.ultY - (float)this.py0) * 0.08f))) : 0;
        t.arred((this.w - bw) / 2, this.h - 9 + dy, bw, 3, 1, cor);
    }

    private void furo(Tela t) {
        t.arred(this.w / 2 - 3, 3, 6, 6, 3, -16382455);
        t.arred(this.w / 2 - 1, 5, 2, 2, 1, -14801860);
    }

    public void apertou(int x, int y) {
        this.mexeu();
        if (this.deitadoAgora) {
            int[] l = this.deitar(x, y);
            x = l[0];
            y = l[1];
        }
        this.px0 = x;
        this.py0 = y;
        this.ultX = x;
        this.ultY = y;
        this.ultT = Util.m_137569_();
        this.vy = 0.0f;
        this.movido = false;
        if (!this.acesa) {
            this.acender();
            this.gesto = Gesto.NENHUM;
            return;
        }
        if (this.central.aberta()) {
            this.central.apertou(x, y);
            this.gesto = Gesto.CENTRAL_ABERTA;
            return;
        }
        if (!(this.deitadoAgora || y >= 13 || this.bloqueado && !(this.capa.valor() > 0.98f))) {
            this.gesto = Gesto.CENTRAL;
            return;
        }
        if (this.bloqueado) {
            this.gesto = Gesto.BLOQUEIO;
            this.arrastoCapa = 0.0f;
            return;
        }
        if (!this.deitadoAgora && this.pipRect != null && x >= this.pipRect[0] && x < this.pipRect[0] + this.pipRect[2] && y >= this.pipRect[1] && y < this.pipRect[1] + this.pipRect[3]) {
            this.gesto = Gesto.PIP;
            return;
        }
        if (this.app != null && !this.fechandoApp) {
            if (!this.deitadoAgora && y >= this.h - 16 && this.jp > 0.6f) {
                this.gesto = Gesto.CASA;
                return;
            }
            if (!this.janelaCheia()) {
                this.gesto = Gesto.NENHUM;
                return;
            }
            this.gesto = this.app.apertou(x, y) ? Gesto.APP_ARRASTE : Gesto.APP;
            return;
        }
        this.gesto = Gesto.INICIO;
    }

    public void arrastou(int x, int y) {
        this.mexeu();
        if (this.deitadoAgora) {
            int[] l = this.deitar(x, y);
            x = l[0];
            y = l[1];
        }
        long agora = Util.m_137569_();
        float dt = Math.max(0.001f, (float)(agora - this.ultT) / 1.0E9f);
        float dx = (float)x - this.ultX;
        float dy = (float)y - this.ultY;
        this.vy = this.vy * 0.5f + dy / dt * 0.5f;
        this.ultX = x;
        this.ultY = y;
        this.ultT = agora;
        if (!this.movido && Math.abs(x - this.px0) + Math.abs(y - this.py0) > 3) {
            this.movido = true;
        }
        switch (this.gesto) {
            case PIP: {
                if (!this.movido || this.pipRect == null) break;
                this.pipArrastando = true;
                this.pipMX.segurar(Mth.m_14036_((float)(this.pipMX.valor() + dx), (float)2.0f, (float)(this.w - this.pipRect[2] - 2)));
                this.pipMY.segurar(Mth.m_14036_((float)(this.pipMY.valor() + dy), (float)12.0f, (float)(this.h - 12 - this.pipRect[3])));
                break;
            }
            case BLOQUEIO: {
                this.arrastoCapa = Math.min(0, y - this.py0);
                if (!this.movido) break;
                this.capa.segurar(1.0f + this.arrastoCapa / (float)this.h);
                break;
            }
            case CASA: {
                if (!this.movido) break;
                this.cartao(x, y, this.px0, this.py0);
                break;
            }
            case CENTRAL: {
                if (!this.movido) break;
                this.central.puxar(y, this.py0);
                break;
            }
            case CENTRAL_ABERTA: {
                this.central.arrastou(y, this.py0, this.movido);
                break;
            }
            case APP_ARRASTE: {
                this.app.arrastou(x, y, dx, dy);
                break;
            }
            case APP: {
                if (!this.movido) break;
                this.app.arrastou(x, y, dx, dy);
                break;
            }
        }
    }

    private void cartao(float x, float y, float x0, float y0) {
        float sobe = Math.max(0.0f, y0 - y);
        float q = Math.min(1.0f, sobe / ((float)this.h * 0.6f));
        float k = 1.0f - 0.5f * q;
        float cw = (float)this.w * k;
        float ch = (float)this.h * k;
        float cy = Math.max(ch / 2.0f + 4.0f, (float)this.h - sobe * 0.92f - ch / 2.0f);
        float cx = (float)this.w / 2.0f + (x - x0) * 0.8f;
        this.janX.segurar(cx);
        this.janY.segurar(cy);
        this.janW.segurar(cw);
        this.janH.segurar(ch);
    }

    public void soltou(int x, int y) {
        this.mexeu();
        if (this.deitadoAgora && x >= 0) {
            int[] l = this.deitar(x, y);
            x = l[0];
            y = l[1];
        }
        if ((float)(Util.m_137569_() - this.ultT) / 1.0E9f > 0.09f) {
            this.vy = 0.0f;
        }
        Gesto g = this.gesto;
        this.gesto = Gesto.NENHUM;
        switch (g) {
            case PIP: {
                if (!this.movido) {
                    this.tocouPip(x, y);
                    break;
                }
                if (this.pipRect == null) break;
                this.pipArrastando = false;
                float px = this.pipMX.valor() + this.pipMX.vel() * 0.16f;
                float py = this.pipMY.valor() + this.pipMY.vel() * 0.16f;
                boolean direita = px + (float)this.pipRect[2] / 2.0f > (float)this.w / 2.0f;
                boolean baixo = py + (float)this.pipRect[3] / 2.0f > (float)this.h / 2.0f;
                this.pipCanto = (baixo ? 2 : 0) + (direita ? 1 : 0);
                float[] a = this.pipCantoXY(this.pipCanto, this.pipRect[2], this.pipRect[3]);
                this.pipMX.soltar(a[0]);
                this.pipMY.soltar(a[1]);
                break;
            }
            case BLOQUEIO: {
                if (!this.movido) {
                    if (!this.tocouBloqueio(x, y)) {
                        this.pulinho = Util.m_137550_();
                    }
                } else if (this.arrastoCapa < (float)(-this.h) * 0.22f || this.vy < -350.0f) {
                    this.desbloquear();
                } else {
                    this.capa.jeito(0.36f, 0.72f).soltar(1.0f);
                }
                this.arrastoCapa = 0.0f;
                break;
            }
            case CENTRAL: {
                if (this.movido) {
                    this.central.soltouPuxada(this.vy);
                    break;
                }
                if (this.tocouIlha(x, y) || this.bloqueado || this.app == null || this.fechandoApp || !this.janelaCheia() || !this.app.toque(x, y)) break;
                this.clique();
                break;
            }
            case CENTRAL_ABERTA: {
                this.central.soltou(x, y, this.movido, this.vy);
                break;
            }
            case CASA: {
                if (!this.movido) break;
                if ((float)(this.py0 - y) > (float)this.h * 0.1f || this.vy < -260.0f) {
                    this.fecharApp();
                    break;
                }
                this.janelaPara((float)this.w / 2.0f, (float)this.h / 2.0f, this.w, this.h, 0.36f, 0.9f);
                break;
            }
            case APP_ARRASTE: {
                this.app.soltou(x, y, this.vy);
                break;
            }
            case APP: {
                if (!this.movido) {
                    if (!this.app.toque(x, y)) break;
                    this.clique();
                    break;
                }
                this.app.soltou(x, y, this.vy);
                break;
            }
            case INICIO: {
                if (this.movido) break;
                this.tocouInicio(x, y);
                break;
            }
        }
    }

    public boolean rolou(int x, int y, double delta) {
        this.mexeu();
        if (this.deitadoAgora) {
            int[] l = this.deitar(x, y);
            x = l[0];
            y = l[1];
        }
        if (this.central.visivel()) {
            return this.central.rolou(x, y, delta);
        }
        return !this.bloqueado && this.app != null && !this.fechandoApp && this.app.rolou(x, y, delta);
    }

    public boolean tecla(int key, int scan, int mods) {
        this.mexeu();
        return !this.bloqueado && this.app != null && !this.fechandoApp && !this.central.visivel() && this.app.tecla(key, scan, mods);
    }

    public boolean caractere(char c, int mods) {
        this.mexeu();
        return !this.bloqueado && this.app != null && !this.fechandoApp && !this.central.visivel() && this.app.caractere(c, mods);
    }

    public boolean voltar() {
        if (this.central.aberta()) {
            this.central.fechar();
            return true;
        }
        if (this.bloqueado) {
            return false;
        }
        if (this.app != null && !this.fechandoApp) {
            if (!this.app.voltar()) {
                this.fecharApp();
            }
            return true;
        }
        return false;
    }

    private void desbloquear() {
        this.bloqueado = false;
        this.capa.jeito(0.42f, 1.0f).soltar(0.0f);
        this.clique();
    }

    private boolean tocouBloqueio(int x, int y) {
        if (this.capa.valor() < 0.98f) {
            return false;
        }
        int[] pb = this.playBloqueio;
        if (pb != null && PeraOS.dentro(pb, x, y) && PeraOS.dentro(pb, this.px0, this.py0)) {
            PhoneRuntime.get().control(ControlAction.TOGGLE, 0L);
            this.clique();
            return true;
        }
        for (int i = 0; i < 2; ++i) {
            int[] r = this.botaoBloqueio(i == 1);
            if (!PeraOS.dentro(PeraOS.perto(r), x, y) || !PeraOS.dentro(PeraOS.perto(r), this.px0, this.py0)) continue;
            if (this.app(i == 1 ? "camera" : "relogio") == null) {
                return false;
            }
            this.abrirDireto(i == 1 ? "camera" : "relogio", r, a -> {
                if (a instanceof RelogioApp) {
                    RelogioApp rl = (RelogioApp)a;
                    rl.abrirAlarmes();
                }
            });
            this.clique();
            return true;
        }
        return false;
    }

    private void tocouInicio(int x, int y) {
        for (String id : this.grade) {
            if (!this.tocarIcone(id, x, y)) continue;
            return;
        }
        for (String id : this.doca) {
            if (!this.tocarIcone(id, x, y)) continue;
            return;
        }
        int[] p = this.widgetPerto();
        if (this.perto != null && PeraOS.dentro(p, x, y)) {
            ScreenBlockEntity be = this.perto;
            if (x >= p[0] + p[2] - 26) {
                Aparelhos.mandar(be, be.isOn() ? ControlAction.TOGGLE : ControlAction.POWER, 0L);
                this.clique();
            } else {
                this.abrirComMao("controle", p, () -> {
                    App a = this.app("controle");
                    if (a instanceof AbreAparelho) {
                        AbreAparelho ab = (AbreAparelho)((Object)a);
                        ab.abrirAparelho(be);
                    }
                });
            }
            return;
        }
        int[] r = this.widgetRelogio();
        if (PeraOS.dentro(r, x, y)) {
            this.abrirComMao("relogio", r, null);
        }
    }

    private boolean tocarIcone(String id, int x, int y) {
        int[] r = this.icone(id);
        if (r == null || !PeraOS.dentro(new int[]{r[0] - 4, r[1] - 3, 32, 38}, x, y)) {
            return false;
        }
        this.abrirComMao(id, r, null);
        return true;
    }

    private void abrirComMao(String id, int[] r, @Nullable Runnable depois) {
        App a = this.app(id);
        if (a == null) {
            return;
        }
        Runnable abrir = () -> {
            this.abrirApp(a, r);
            if (depois != null) {
                depois.run();
            }
            this.clique();
        };
        float u = ((float)r[0] + (float)r[2] / 2.0f) / (float)this.w;
        float v = ((float)r[1] + (float)r[3] / 2.0f) / (float)this.h;
        if (this.mao == null || !this.mao.tocar(u, v, abrir)) {
            abrir.run();
        }
    }

    public void abrirApp(App a, int[] r) {
        boolean voltando = this.app == a && this.fechandoApp;
        this.soltarAppAtras();
        if (this.app != null && this.app != a) {
            if (!this.fechandoApp && this.janelaCheia() && !this.bloqueado) {
                this.appAtras = this.app;
            } else {
                this.app.fechou();
            }
        }
        this.app = a;
        this.fechandoApp = false;
        this.abrindoDoBloqueio = false;
        this.origem = (int[])r.clone();
        if (!voltando) {
            this.janX.ir((float)r[0] + (float)r[2] / 2.0f);
            this.janY.ir((float)r[1] + (float)r[3] / 2.0f);
            this.janW.ir(r[2]);
            this.janH.ir(r[3]);
            a.abriu();
        }
        this.janelaPara((float)this.w / 2.0f, (float)this.h / 2.0f, this.w, this.h, 0.38f, 0.92f);
        this.andarJanela();
    }

    void abrirDireto(String id, int[] r, @Nullable Consumer<App> depois) {
        App a = this.app(id);
        if (a == null) {
            return;
        }
        boolean doBloqueio = this.bloqueado;
        if (this.bloqueado) {
            this.bloqueado = false;
            this.capa.ir(0.0f);
        }
        this.abrirApp(a, r);
        if (doBloqueio) {
            this.abrindoDoBloqueio = true;
        }
        if (depois != null) {
            depois.accept(a);
        }
    }

    public void trocarPara(String id, @Nullable Consumer<App> depois) {
        int[] nArray;
        int[] r = this.icone(id);
        if (r != null) {
            nArray = r;
        } else {
            int[] nArray2 = new int[4];
            nArray2[0] = this.w / 2 - 12;
            nArray2[1] = this.h / 2 - 12;
            nArray2[2] = 24;
            nArray = nArray2;
            nArray2[3] = 24;
        }
        this.trocarPara(id, nArray, depois);
    }

    public void trocarPara(String id, int[] de, @Nullable Consumer<App> depois) {
        App a = this.app(id);
        if (a == null) {
            return;
        }
        this.abrirApp(a, de);
        if (depois != null) {
            depois.accept(a);
        }
    }

    public void arquivos(List<Path> paths) {
        if (!this.bloqueado && this.app != null && !this.fechandoApp) {
            this.app.arquivos(paths);
        }
    }

    public void fecharApp() {
        if (this.app == null || this.fechandoApp) {
            return;
        }
        int[] r = this.icone(this.app.id());
        if (r != null) {
            this.origem = r;
        }
        this.fechandoApp = true;
        this.abrindoDoBloqueio = false;
        this.soltarAppAtras();
        this.janelaPara((float)this.origem[0] + (float)this.origem[2] / 2.0f, (float)this.origem[1] + (float)this.origem[3] / 2.0f, this.origem[2], this.origem[3], 0.4f, 0.84f);
    }

    public void clique() {
        if (!Preferencias.somToque) {
            return;
        }
        Minecraft.m_91087_().m_91106_().m_120367_((SoundInstance)SimpleSoundInstance.m_119755_((SoundEvent)((SoundEvent)SoundEvents.f_12490_.m_203334_()), (float)1.7f, (float)0.12f));
    }

    public static Supplier<PeraOS> para(boolean tablet) {
        return () -> PeraOS.de(tablet ? Tela.Modelo.TABLET : Tela.Modelo.CELULAR);
    }

    private static enum Gesto {
        NENHUM,
        BLOQUEIO,
        CASA,
        INICIO,
        APP,
        APP_ARRASTE,
        PIP,
        CENTRAL,
        CENTRAL_ABERTA;

    }

    private record Ilha(@Nullable Glifo icone, int cor, @Nullable String valor, @Nullable Glifo fim, int corFim, boolean alarme, boolean musica, long dura) {
    }

    public static interface Mao {
        public boolean tocar(float var1, float var2, Runnable var3);
    }

    public static interface AbreAparelho {
        public void abrirAparelho(ScreenBlockEntity var1);
    }
}

