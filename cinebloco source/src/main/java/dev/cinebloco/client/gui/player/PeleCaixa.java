/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.mojang.math.Axis
 *  javax.annotation.Nullable
 *  net.minecraft.client.gui.Font
 *  net.minecraft.client.gui.GuiGraphics
 *  net.minecraft.client.gui.components.events.GuiEventListener
 *  net.minecraft.network.chat.Component
 *  net.minecraft.resources.ResourceLocation
 */
package dev.cinebloco.client.gui.player;

import com.mojang.math.Axis;
import dev.cinebloco.CineBloco;
import dev.cinebloco.client.gui.Anim;
import dev.cinebloco.client.gui.Draw;
import dev.cinebloco.client.gui.player.Covers;
import dev.cinebloco.client.gui.player.Mesa;
import dev.cinebloco.client.gui.player.PeleModerna;
import dev.cinebloco.client.gui.player.PlayerScreen;
import dev.cinebloco.client.media.ImageCache;
import dev.cinebloco.client.media.ScreenRuntime;
import dev.cinebloco.client.peraos.Glifo;
import dev.cinebloco.screen.ControlAction;
import dev.cinebloco.screen.MediaItem;
import dev.cinebloco.screen.MediaProgram;
import dev.cinebloco.screen.RepeatMode;
import java.util.Locale;
import javax.annotation.Nullable;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;

final class PeleCaixa
extends PeleModerna {
    static final ResourceLocation FUNDO = CineBloco.id("textures/gui/caixa/sala.png");
    static final int W = 540;
    static final int H = 330;
    static final int FX0 = 43;
    static final int FY0 = 31;
    static final int FX1 = 169;
    static final int FY1 = 233;
    static final int WX = 106;
    static final int WY = 160;
    static final int WR = 45;
    static final int ANEL0 = 53;
    static final int ANEL1 = 58;
    static final int PERA_X = 106;
    static final int PERA_Y = 42;
    static final int LED_X = 148;
    static final int LED_Y = 42;
    private static final int PX = 212;
    private static final int PY = 18;
    private static final int PW = 312;
    private static final int PH = 262;
    private static final int MEIO = 368;
    private static final int CAPA = 100;
    private static final int CAPA_X = 296;
    private static final int CAPA_Y = 30;
    private static final int TEMPO_Y = 178;
    private static final int TECLAS_Y = 205;
    private static final int VOLUME_Y = 232;
    private static final int MIUDAS_Y = 258;
    static final int REALCE = -6503450;
    private static boolean filaAberta;
    private final Anim luz = new Anim(5.0f);
    private float giro;
    private float grave;
    private float batida;

    PeleCaixa(PlayerScreen s) {
        super(s, 540, 330, -6503450);
        this.abasLarg = 288;
    }

    @Override
    void layout() {
        this.s.left = 0;
        this.s.top = 0;
        this.s.W = 540;
        this.s.H = 330;
        this.s.listX = 224;
        this.s.listY = 43;
        this.s.listW = 284;
        this.s.listH = 126;
        this.s.barY = 26;
        this.campoX = 239;
        this.campoY = 29;
        this.campoW = 223;
    }

    private boolean filaAVista() {
        return filaAberta && this.s.be.isOn();
    }

    @Override
    boolean noCampo(double mx, double my) {
        return this.filaAVista() && this.dentro(mx, my, 224, 26, 463, 39);
    }

    @Override
    boolean listaVisivel() {
        return this.filaAVista();
    }

    @Override
    @Nullable
    int[] lugarDoCartao() {
        int[] nArray;
        if (this.filaAVista()) {
            int[] nArray2 = new int[3];
            nArray2[0] = 224;
            nArray2[1] = 41;
            nArray = nArray2;
            nArray2[2] = 288;
        } else {
            nArray = null;
        }
        return nArray;
    }

    @Override
    int[] lugarDoAviso() {
        return new int[]{368, 24};
    }

    private static Component dica(String chave) {
        return Component.m_237115_((String)chave);
    }

    @Override
    void desenhar(GuiGraphics g) {
        Font font = this.font();
        this.comecar();
        boolean ligada = this.s.be.isOn();
        MediaItem cur = this.s.currentItem();
        g.m_280163_(FUNDO, 0, 0, 0.0f, 0.0f, 540, 330, 540, 330);
        this.atualizarFaixas();
        boolean tocando = ligada && this.s.playing();
        float alvoGrave = tocando ? Math.min(1.0f, (this.faixa(0) + this.faixa(1) + this.faixa(2)) / 1.6f) : 0.0f;
        float alvoBatida = tocando ? Math.min(1.0f, (this.faixa(0) + this.faixa(1) + this.faixa(3) + this.faixa(6) + this.faixa(9)) / 2.2f) : 0.0f;
        this.grave += (alvoGrave - this.grave) * (1.0f - (float)Math.exp(-this.dt * 22.0f));
        this.batida += (alvoBatida - this.batida) * (1.0f - (float)Math.exp(-this.dt * 14.0f));
        if (tocando) {
            this.giro = (this.giro + this.dt * 200.0f) % 360.0f;
        }
        this.caixa(g, ligada, tocando, this.luz.to(ligada ? 1.0f : 0.0f));
        this.nomeEFonte(g, font, 14, 10, true);
        this.cartao(g, font, cur, ligada);
    }

    private void caixa(GuiGraphics g, boolean ligada, boolean tocando, float acesa) {
        boolean ctl;
        boolean bl = ctl = this.s.canControlPlayback() || this.s.canControl;
        if (ligada) {
            this.s.zone("toggle_caixa", 43.0f, 31.0f, 126.0f, 202.0f, this.s::togglePlay, PeleCaixa.dica(tocando ? "cinebloco.player.pause" : "cinebloco.player.play"), ctl);
        } else {
            this.s.zone("pv_power", 43.0f, 31.0f, 126.0f, 202.0f, () -> this.s.send(ControlAction.POWER, 0L), PeleCaixa.dica("cinebloco.player.power_on"), this.s.canControl);
        }
        PeleCaixa.cone(g, 106, 160, 45, this.grave);
        long desde = this.agora - this.volumeEm;
        if (ligada && desde < 1400L) {
            float some = desde < 1100L ? 1.0f : 1.0f - (float)(desde - 1100L) / 300.0f;
            int v = this.s.deviceMuted() ? 0 : this.s.volume();
            float a0 = 2.3561945f;
            float a1 = a0 + 4.712389f * (float)v / 100.0f;
            Draw.ring(g, 106.0f, 160.0f, 53.0f, 58.0f, a0, a0 + 4.712389f, Draw.alpha(-12958124, some));
            if (v > 0) {
                Draw.ring(g, 106.0f, 160.0f, 53.0f, 58.0f, a0, a1, Draw.alpha(-1, some));
            }
        } else if (acesa > 0.02f) {
            float forca = (0.3f + 0.7f * this.batida) * acesa;
            Draw.ring(g, 106.0f, 160.0f, 53.0f, 58.0f, 0.0f, (float)Math.PI * 2, Draw.alpha(-6503450, forca));
            Draw.ring(g, 106.0f, 160.0f, 58.0f, 67.0f, 0.0f, (float)Math.PI * 2, Draw.alpha(-6503450, 0.3f * this.batida * acesa), 10273766);
            Draw.ring(g, 106.0f, 160.0f, 47.0f, 53.0f, 0.0f, (float)Math.PI * 2, 10273766, Draw.alpha(-6503450, 0.22f * this.batida * acesa));
        }
        if (acesa > 0.02f) {
            Mesa.pera(g, 103, 38, Draw.alpha(-723464, acesa));
        }
        g.m_280509_(146, 42, 150, 43, ligada ? -10690420 : -4176324);
    }

    static void cone(GuiGraphics g, int cx, int cy, int r, float empurra) {
        float k = 1.0f + 0.045f * empurra;
        Draw.disc(g, cx, cy, r, -15855854);
        Draw.ring(g, cx, cy, r - 7, r - 1, 0.0f, (float)Math.PI * 2, -15000543, -15526889);
        Draw.disc(g, cx, cy, (float)(r - 8) * k, -14671321);
        Draw.ring(g, cx, cy, 0.0f, (float)(r - 8) * k, 0.0f, (float)Math.PI * 2, -13947596, -15066336);
        Draw.ring(g, cx, cy, (float)(r - 20) * k, (float)(r - 19) * k, 0.0f, (float)Math.PI * 2, 0x30FFFFFF);
        Draw.disc(g, cx, cy, 13.0f * k, -15395302);
        Draw.ring(g, cx, cy, 0.0f, 12.0f * k, 0.0f, (float)Math.PI * 2, -12960699, -14539734);
        Draw.ring(g, (float)cx - 3.0f * k, (float)cy - 4.0f * k, 0.0f, 4.0f * k, 0.0f, (float)Math.PI * 2, 0x38FFFFFF, 0xFFFFFF);
    }

    private void cartao(GuiGraphics g, Font font, @Nullable MediaItem cur, boolean ligada) {
        PeleCaixa.painel(g, 212, 18, 312, 262, 0.9f);
        boolean fila = this.filaAVista();
        if (fila) {
            this.fundoDoPainel(212, 18, 312, 154, 224, 26, 463, 39);
            this.campo(g, font, 224, 26, 288, true);
        } else if (!ligada) {
            this.desligada(g, font);
        } else {
            this.tocando(g, font, cur);
        }
        g.m_280509_(224, 170, 512, 171, 0x1EFFFFFF);
        this.tempo(g, font, 226, 178, 284, cur, ligada);
        this.teclas(g, ligada);
        if (ligada) {
            this.volume(g, 284, 452, 232, true);
        }
        this.miudas(g, ligada);
    }

    private void tocando(GuiGraphics g, Font font, @Nullable MediaItem cur) {
        boolean falha;
        ScreenRuntime.Status st = this.s.rt.status();
        boolean bl = falha = st == ScreenRuntime.Status.ERROR || st == ScreenRuntime.Status.BLOCKED || st == ScreenRuntime.Status.NO_VLC;
        if (cur == null || falha || st == ScreenRuntime.Status.OFF_AIR) {
            this.semVideo(g, font, 368, 288, 28, 166, cur);
            return;
        }
        int cy = 80;
        PeleCaixa.disco(g, 400, cy, 46, this.giro);
        g.m_280509_(396, 33, 400, 127, 0x50000000);
        ImageCache.Entry e = this.s.covers.get(Covers.thumbOf(cur), 256);
        if (e != null && e.status() == ImageCache.Status.READY) {
            float[] uv = Draw.coverUv(e.width(), e.height(), 100.0f, 100.0f);
            Draw.texRound(g, e.texture(), 296.0f, 30.0f, 100.0f, 100.0f, 0.0f, uv[0], uv[1], uv[2], uv[3], -1);
        } else {
            Mesa.redondo(g, 296, 30, 100, 100, 4, -14473938);
            g.m_280168_().m_85836_();
            g.m_280168_().m_252880_(328.0f, 62.0f, 0.0f);
            g.m_280168_().m_85841_(4.0f, 4.0f, 1.0f);
            Mesa.glifo(g, Glifo.MUSICA, 0, 0, Draw.alpha(-6503450, 0.55f));
            g.m_280168_().m_85849_();
        }
        if (st == ScreenRuntime.Status.LOADING) {
            g.m_280509_(296, 30, 396, 130, -1728053248);
            Mesa.esperando(g, 346, cy, -1);
        }
        String[] p = this.s.splitTitle(cur);
        int w = 272;
        String nome = Mesa.cortarNegrito(font, p[0], w);
        Mesa.negrito(g, font, nome, 368 - Mesa.larguraNegrito(font, nome) / 2, 140, -1);
        Object sub = p[1];
        MediaProgram prog = this.s.rt.program();
        if (prog != null && prog.size() > 1 && !this.s.fita()) {
            String onde = prog.index() + 1 + "/" + prog.size();
            sub = ((String)sub).isEmpty() ? onde : (String)sub + " \u00b7 " + onde;
        }
        Mesa.centro(g, font, Mesa.cortar(font, (String)sub, w), 368, 151, -6644568);
    }

    private static void disco(GuiGraphics g, int cx, int cy, int r, float graus) {
        Draw.disc(g, cx, cy, r, -16053491);
        for (int i = 0; i < 4; ++i) {
            Draw.ring(g, cx, cy, r - 6 - i * 6, (float)r - 5.4f - (float)(i * 6), 0.0f, (float)Math.PI * 2, 0x1AFFFFFF);
        }
        g.m_280168_().m_85836_();
        g.m_280168_().m_252880_((float)cx, (float)cy, 0.0f);
        g.m_280168_().m_252781_(Axis.f_252403_.m_252977_(graus));
        float abre = 0.34f;
        Draw.ring(g, 0.0f, 0.0f, 16.0f, r - 2, -abre, abre, 0xFFFFFF, 0x20FFFFFF);
        Draw.ring(g, 0.0f, 0.0f, 16.0f, r - 2, (float)Math.PI - abre, (float)Math.PI + abre, 0xFFFFFF, 0x20FFFFFF);
        Draw.disc(g, 0.0f, 0.0f, 15.0f, -6503450);
        Draw.ring(g, 0.0f, 0.0f, 9.0f, 10.0f, 0.4f, 2.2f, 0x60000000);
        Draw.disc(g, 0.0f, 0.0f, 2.5f, -16053491);
        g.m_280168_().m_85849_();
    }

    private void desligada(GuiGraphics g, Font font) {
        int cy = 90;
        g.m_280168_().m_85836_();
        g.m_280168_().m_252880_(357.5f, (float)(cy - 22), 0.0f);
        g.m_280168_().m_85841_(3.0f, 3.0f, 1.0f);
        Mesa.pera(g, 0, 0, -12960698);
        g.m_280168_().m_85849_();
        Mesa.centro(g, font, PeleCaixa.tm("caixa.desligada", new Object[0]), 368, cy + 16, -6644568);
    }

    private void teclas(GuiGraphics g, boolean ligada) {
        boolean ctl = this.s.canControlPlayback();
        boolean pode = ctl || this.s.canControl;
        this.redonda(g, "prev", 332, 205, 10, Glifo.ANTERIOR, () -> this.s.send(ControlAction.PREV, 0L), PeleCaixa.dica("cinebloco.gui.prev"), ctl && ligada, false, -14013645);
        this.redonda(g, "next", 404, 205, 10, Glifo.PROXIMO, () -> this.s.send(ControlAction.NEXT, 0L), PeleCaixa.dica("cinebloco.gui.next"), ctl && ligada, false, -14013645);
        boolean tocando = this.s.playing();
        boolean vale = pode && ligada;
        float a = this.m.zona("toggle", 355, 192, 382, 219, this.s::togglePlay, PeleCaixa.dica(tocando ? "cinebloco.player.pause" : "cinebloco.player.play"), vale);
        int corpo = vale ? Draw.mix(-6503450, -1, 0.3f * a) : -11908010;
        Mesa.disco(g, 368, 205, 13, this.afundada("toggle") ? Draw.mix(corpo, -16777216, 0.25f) : corpo);
        Mesa.glifo(g, tocando ? Glifo.PAUSA : Glifo.PLAY, 364 + (tocando ? 0 : 1), 201, -15724262);
        MediaProgram prog = this.s.rt.program();
        boolean mistura = prog != null && prog.shuffle();
        RepeatMode rep = prog != null ? prog.repeat() : RepeatMode.TODOS;
        boolean varias = !this.s.fita() && this.s.queue.size() > 1;
        boolean modos = this.s.canEditQueue() && ligada;
        this.m.botaoGlifo(g, "shuffle", Glifo.ALEATORIO, 284, 201, () -> this.s.send(ControlAction.SHUFFLE, 0L), PeleCaixa.dica(mistura ? "cinebloco.player.shuffle_on" : "cinebloco.player.shuffle_off"), modos && varias, mistura, -2565404);
        this.m.botaoGlifo(g, "repeat", Glifo.REPETIR, 444, 201, () -> this.s.send(ControlAction.REPEAT, 0L), PeleCaixa.dica("cinebloco.player.repeat_" + rep.name().toLowerCase(Locale.ROOT)), modos && !this.s.fita(), rep != RepeatMode.NENHUM, -2565404);
        if (rep == RepeatMode.UM) {
            Mesa.disco(g, 454, 201, 2, this.realce);
            g.m_280509_(454, 199, 455, 203, -15724262);
        }
    }

    private void miudas(GuiGraphics g, boolean ligada) {
        int x = 304;
        int passo = 30;
        this.m.botaoGlifo(g, "buscar", Glifo.BUSCA, x, 258, this::buscar, PeleCaixa.dica("cinebloco.mod.buscar"), ligada && !this.s.fita(), false, -2565404);
        this.m.botaoGlifo(g, "fila", Glifo.FILA, x + passo, 258, () -> {
            filaAberta = !filaAberta;
        }, PeleCaixa.dica("cinebloco.mod.fila"), ligada, this.filaAVista(), -2565404);
        this.m.botaoGlifo(g, "area", Glifo.CAIXA, x + passo * 2, 258, this.s::openZone, PeleCaixa.dica("cinebloco.zone.title"), true, false, -2565404);
        this.m.botaoGlifo(g, "ajustes", Glifo.ENGRENAGEM, x + passo * 3, 258, this.s::openSettings, PeleCaixa.dica("cinebloco.mod.menu_caixa"), true, false, -2565404);
        this.m.botaoGlifo(g, "energia", Glifo.LIGAR, x + passo * 4, 258, () -> this.s.send(ControlAction.POWER, 0L), PeleCaixa.dica(ligada ? "cinebloco.player.power_off" : "cinebloco.player.power_on"), this.s.canControl, false, ligada ? -2565404 : -38045);
    }

    private void buscar() {
        filaAberta = true;
        this.s.m_7522_((GuiEventListener)this.s.field);
        this.s.field.m_93692_(true);
        this.s.field.m_94201_();
    }

    @Override
    boolean mouseScrolled(double mx, double my, double delta) {
        if (!this.s.be.isOn()) {
            return false;
        }
        if (this.filaAVista() && this.dentro(mx, my, 212, 18, 524, 170)) {
            return false;
        }
        if (this.dentro(mx, my, this.tempoX0 - 6, 174, this.tempoX1 + 6, 190) && this.s.rt.durationMs() > 0L) {
            if (this.s.canControlPlayback()) {
                this.s.send(ControlAction.SKIP, delta > 0.0 ? 5000L : -5000L);
            }
            return true;
        }
        if (this.dentro(mx, my, 40, 28, 172, 236) || this.dentro(mx, my, 212, 222, 524, 242)) {
            if (this.s.canControl) {
                this.porVolume(Math.max(0, Math.min(100, this.s.volume() + (delta > 0.0 ? 5 : -5))));
            }
            return true;
        }
        return false;
    }

    @Override
    void digitou() {
        this.mouseMexeuEm = System.currentTimeMillis();
        if (!this.s.renaming && this.s.be.isOn()) {
            filaAberta = true;
        }
    }
}

