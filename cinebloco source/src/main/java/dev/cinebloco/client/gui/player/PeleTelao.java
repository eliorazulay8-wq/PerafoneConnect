/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  javax.annotation.Nullable
 *  net.minecraft.client.gui.Font
 *  net.minecraft.client.gui.GuiGraphics
 *  net.minecraft.client.gui.components.events.GuiEventListener
 *  net.minecraft.network.chat.Component
 *  net.minecraft.resources.ResourceLocation
 */
package dev.cinebloco.client.gui.player;

import dev.cinebloco.CineBloco;
import dev.cinebloco.client.ClientClock;
import dev.cinebloco.client.gui.Anim;
import dev.cinebloco.client.gui.Draw;
import dev.cinebloco.client.gui.player.Mesa;
import dev.cinebloco.client.gui.player.PeleModerna;
import dev.cinebloco.client.gui.player.PlayerScreen;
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

final class PeleTelao
extends PeleModerna {
    static final ResourceLocation FUNDO = CineBloco.id("textures/gui/telao/sala.png");
    static final int W = 540;
    static final int H = 330;
    static final int TX = 54;
    static final int TY = 12;
    static final int TW = 432;
    static final int TH = 243;
    static final int TX1 = 486;
    static final int TY1 = 255;
    private static final int AX0 = 51;
    private static final int AY0 = 9;
    private static final int AX1 = 489;
    private static final int AY1 = 258;
    private static final int RACK = 262;
    static final int RX0 = 74;
    static final int RY0 = 270;
    static final int RX1 = 466;
    static final int RY1 = 322;
    static final int CY = 296;
    static final int VX = 102;
    static final int VY = 279;
    static final int VW = 160;
    static final int VH = 34;
    static final int ENERGIA_X = 88;
    static final int ANTERIOR_X = 280;
    static final int TOCAR_X = 302;
    static final int PROXIMO_X = 324;
    static final int MIUDA_X = 346;
    static final int MIUDA_PASSO = 17;
    static final int BX = 446;
    static final int BR = 17;
    private static final int PW = 156;
    private static final int PX = 326;
    private static final int PY = 14;
    private static final int PH = 192;
    static final int REALCE = -870325;
    static final int VFD = -14758;
    static final int VFD_FRACO = -5736148;
    static final int VFD_APAGADO = -13294065;
    private static boolean filaAberta;
    private final Anim escrito = new Anim(9.0f, 1.0f);
    private final Anim apagadas = new Anim(2.2f);
    private boolean aVista = true;
    private boolean pegouBotao;
    private boolean girou;
    private double pegouX;
    private double pegouY;

    PeleTelao(PlayerScreen s) {
        super(s, 540, 330, -870325);
        this.abasLarg = 144;
        this.volumeNaImagem = false;
    }

    @Override
    void layout() {
        this.s.left = 0;
        this.s.top = 0;
        this.s.W = 540;
        this.s.H = 330;
        this.s.listX = 332;
        this.s.listY = 35;
        this.s.listW = 140;
        this.s.listH = 170;
        this.s.barY = 18;
        this.campoX = 347;
        this.campoY = 21;
        this.campoW = 79;
    }

    private boolean filaAVista() {
        return filaAberta && this.s.be.isOn();
    }

    @Override
    boolean noCampo(double mx, double my) {
        return this.filaAVista() && this.dentro(mx, my, 332, 18, 427, 31);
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
            nArray2[0] = 290;
            nArray2[1] = 33;
            nArray = nArray2;
            nArray2[2] = 188;
        } else {
            nArray = null;
        }
        return nArray;
    }

    @Override
    int[] lugarDoAviso() {
        return new int[]{54 + (this.filaAVista() ? 266 : 432) / 2, 36};
    }

    private static Component dica(String chave) {
        return Component.m_237115_((String)chave);
    }

    @Override
    void desenhar(GuiGraphics g) {
        Font font = this.font();
        this.comecar();
        boolean ligado = this.s.be.isOn();
        MediaItem cur = this.s.currentItem();
        g.m_280163_(FUNDO, 0, 0, 0.0f, 0.0f, 540, 330, 540, 330);
        PeleTelao.luzes(g, this.apagadas.to(ligado && this.s.playing() ? 1.0f : 0.0f));
        if (ligado) {
            this.tela(g, font, cur);
        } else {
            this.s.zone("pv_power", 54.0f, 12.0f, 432.0f, 243.0f, () -> this.s.send(ControlAction.POWER, 0L), PeleTelao.dica("cinebloco.player.power_on"), this.s.canControl);
        }
        PeleTelao.led(g, ligado);
        this.receiver(g, font, cur, ligado);
    }

    static void luzes(GuiGraphics g, float quanto) {
        int c = Draw.alpha(-16777216, 0.55f * quanto);
        if (c >>> 24 == 0) {
            return;
        }
        g.m_280509_(0, 0, 540, 9, c);
        g.m_280509_(0, 9, 51, 258, c);
        g.m_280509_(489, 9, 540, 258, c);
        g.m_280509_(0, 258, 540, 262, c);
    }

    static void led(GuiGraphics g, boolean ligado) {
        g.m_280509_(477, 256, 480, 257, ligado ? -10690420 : -4176324);
    }

    private void tela(GuiGraphics g, Font font, @Nullable MediaItem cur) {
        g.m_280509_(54, 12, 486, 255, -16448250);
        boolean aberto = this.filaAVista();
        int livre = aberto ? 266 : 432;
        int lx = 54 + livre / 2;
        boolean temVideo = this.video(g, 54.0f, 12.0f, 432.0f, 243.0f, 1.0f);
        if (!temVideo) {
            this.semVideo(g, font, lx, livre, 34, 233, cur);
        }
        this.porCimaDaImagem(g, font, 54, 12, aberto ? 272 : 432, 243, lx, 133, false);
        boolean escrevendo = this.s.field.m_93696_() || this.s.renaming;
        boolean mostra = !this.s.playing() || !this.mouseParado() || this.s.dragSeek || this.pegouBotao || escrevendo || aberto;
        float a = this.escrito.to(mostra ? 1.0f : 0.0f);
        boolean bl = this.aVista = a > 0.5f;
        if (a > 0.02f) {
            g.m_280246_(1.0f, 1.0f, 1.0f, a);
            g.m_280024_(54, 12, 486, 42, -1207959552, 0);
            this.nomeEFonte(g, font, 64, 20, this.aVista);
            g.m_280246_(1.0f, 1.0f, 1.0f, 1.0f);
        }
        if (aberto) {
            PeleTelao.painel(g, 326, 14, 156, 192, 0.94f);
            this.fundoDoPainel(326, 14, 156, 192, 332, 18, 427, 31);
            this.campo(g, font, 332, 18, 144, true);
        }
    }

    static float tecla(Mesa m, GuiGraphics g, String id, int cx, int r, Glifo gl, @Nullable Runnable acao, @Nullable Component dica, boolean pode, boolean ligada, boolean afundada) {
        Mesa.disco(g, cx, 296, r + 1, -16250870);
        if (acao == null) {
            Mesa.disco(g, cx, 296, r, -14868957);
            Mesa.glifo(g, gl, cx - 4, 292, -12302769);
            return 0.0f;
        }
        float a = m.zona(id, cx - r - 1, 296 - r - 1, cx + r + 2, 296 + r + 2, acao, dica, pode);
        int corpo = ligada ? Draw.mix(m.realce, -1, 0.16f * a) : Draw.mix(-13947852, -11908008, a);
        Mesa.disco(g, cx, 296, r, afundada ? Draw.mix(corpo, -16777216, 0.35f) : corpo);
        Mesa.glifo(g, gl, cx - 4, 292, !pode ? -10592151 : (ligada ? -15724262 : Draw.mix(-2565404, -1, a)));
        return a;
    }

    static void energia(Mesa m, GuiGraphics g, boolean ligado, Runnable acao, boolean pode, boolean afundada) {
        Mesa.disco(g, 88, 296, 9, -16250870);
        float a = m.zona("energia", 79, 287, 98, 306, acao, PeleTelao.dica(ligado ? "cinebloco.player.power_off" : "cinebloco.player.power_on"), pode);
        int corpo = Draw.mix(ligado ? -13947852 : -2603716, -1, 0.14f * a);
        Mesa.disco(g, 88, 296, 8, afundada ? Draw.mix(corpo, -16777216, 0.35f) : corpo);
        Mesa.glifo(g, Glifo.LIGAR, 84, 292, ligado ? -38045 : -1);
    }

    static void tocar(Mesa m, GuiGraphics g, boolean tocando, Runnable acao, boolean pode, boolean afundada) {
        Mesa.disco(g, 302, 296, 12, -16250870);
        float a = m.zona("toggle", 290, 284, 315, 309, acao, PeleTelao.dica(tocando ? "cinebloco.player.pause" : "cinebloco.player.play"), pode);
        int corpo = pode ? Draw.mix(-1447184, -1, a) : -11908010;
        Mesa.disco(g, 302, 296, 11, afundada ? Draw.mix(corpo, -16777216, 0.25f) : corpo);
        Mesa.glifo(g, tocando ? Glifo.PAUSA : Glifo.PLAY, 298 + (tocando ? 0 : 1), 292, -15724262);
    }

    static void botaoDoVolume(GuiGraphics g, int volume, boolean mudo, boolean aceso, float mouse) {
        double a0 = Math.toRadians(135.0);
        double giro = Math.toRadians(270.0);
        int acesas = mudo || !aceso ? 0 : Math.round((float)volume / 100.0f * 12.0f) + (volume > 0 ? 1 : 0);
        for (int i = 0; i < 13; ++i) {
            double a = a0 + giro * (double)i / 12.0;
            int x = 446 + (int)Math.round(Math.cos(a) * 14.5 - 0.5);
            int y = 296 + (int)Math.round(Math.sin(a) * 14.5 - 0.5);
            g.m_280509_(x, y, x + 2, y + 2, i < acesas ? -14758 : -13294065);
        }
        Mesa.disco(g, 446, 296, 11, -16119284);
        Mesa.disco(g, 446, 296, 10, Draw.mix(-11908008, -10197388, mouse));
        Mesa.disco(g, 446, 296, 8, Draw.mix(-13487043, -12500146, mouse));
        if (mudo) {
            Mesa.glifo(g, Glifo.MUDO, 442, 292, -38045);
            return;
        }
        double a = a0 + giro * (double)volume / 100.0;
        int x = 446 + (int)Math.round(Math.cos(a) * 5.5 - 0.5);
        int y = 296 + (int)Math.round(Math.sin(a) * 5.5 - 0.5);
        g.m_280509_(x, y, x + 2, y + 2, aceso ? -1 : -10592151);
    }

    static int volumeNoAngulo(double mx, double my) {
        double graus = Math.toDegrees(Math.atan2(my - 296.0, mx - 446.0));
        double rel = ((graus - 135.0) % 360.0 + 360.0) % 360.0;
        double parte = rel <= 270.0 ? rel / 270.0 : (rel > 315.0 ? 0.0 : 1.0);
        return (int)Math.round(parte * 20.0) * 5;
    }

    static boolean noBotao(double mx, double my) {
        return Math.hypot(mx - 446.0, my - 296.0) <= 18.0;
    }

    static void volumeNoVisor(GuiGraphics g, Font font, int volume) {
        int x = 108;
        int w = 148;
        Mesa.texto(g, font, Component.m_237115_((String)"cinebloco.gui.volume").getString(), x, 284, -14758);
        Mesa.direita(g, font, String.valueOf(volume), x + w, 284, -14758);
        for (int i = 0; i < 20; ++i) {
            g.m_280509_(x + 1 + i * 7 + i / 7, 298, x + 6 + i * 7 + i / 7, 305, i * 5 < volume ? -14758 : -13294065);
        }
    }

    private void receiver(GuiGraphics g, Font font, @Nullable MediaItem cur, boolean ligado) {
        boolean ctl = this.s.canControlPlayback();
        boolean pode = ctl || this.s.canControl;
        PeleTelao.energia(this.m, g, ligado, () -> this.s.send(ControlAction.POWER, 0L), this.s.canControl, this.afundada("energia"));
        if (ligado) {
            this.visor(g, font, cur);
        }
        PeleTelao.tecla(this.m, g, "prev", 280, 8, Glifo.ANTERIOR, () -> this.s.send(ControlAction.PREV, 0L), PeleTelao.dica("cinebloco.gui.prev"), ctl && ligado, false, this.afundada("prev"));
        PeleTelao.tocar(this.m, g, this.s.playing(), this.s::togglePlay, pode && ligado, this.afundada("toggle"));
        PeleTelao.tecla(this.m, g, "next", 324, 8, Glifo.PROXIMO, () -> this.s.send(ControlAction.NEXT, 0L), PeleTelao.dica("cinebloco.gui.next"), ctl && ligado, false, this.afundada("next"));
        MediaProgram prog = this.s.rt.program();
        boolean mistura = prog != null && prog.shuffle();
        RepeatMode rep = prog != null ? prog.repeat() : RepeatMode.TODOS;
        boolean varias = !this.s.fita() && this.s.queue.size() > 1;
        boolean modos = this.s.canEditQueue() && ligado;
        int x = 346;
        PeleTelao.tecla(this.m, g, "shuffle", x, 7, Glifo.ALEATORIO, () -> this.s.send(ControlAction.SHUFFLE, 0L), PeleTelao.dica(mistura ? "cinebloco.player.shuffle_on" : "cinebloco.player.shuffle_off"), modos && varias, mistura, this.afundada("shuffle"));
        PeleTelao.tecla(this.m, g, "repeat", x += 17, 7, Glifo.REPETIR, () -> this.s.send(ControlAction.REPEAT, 0L), PeleTelao.dica("cinebloco.player.repeat_" + rep.name().toLowerCase(Locale.ROOT)), modos && !this.s.fita(), rep != RepeatMode.NENHUM, this.afundada("repeat"));
        if (rep == RepeatMode.UM) {
            Mesa.disco(g, x + 6, 290, 3, -1);
            g.m_280509_(x + 6, 288, x + 7, 293, -15724262);
        }
        PeleTelao.tecla(this.m, g, "buscar", x += 17, 7, Glifo.BUSCA, this::buscar, PeleTelao.dica("cinebloco.mod.buscar"), ligado && !this.s.fita(), false, this.afundada("buscar"));
        PeleTelao.tecla(this.m, g, "fila", x += 17, 7, Glifo.FILA, () -> {
            filaAberta = !filaAberta;
        }, PeleTelao.dica("cinebloco.mod.fila"), ligado, this.filaAVista(), this.afundada("fila"));
        PeleTelao.tecla(this.m, g, "ajustes", x += 17, 7, Glifo.ENGRENAGEM, this.s::openSettings, PeleTelao.dica("cinebloco.mod.menu"), true, false, this.afundada("ajustes"));
        float ab = this.m.zona("volume", 429, 279, 464, 314, () -> {}, PeleTelao.dica("cinebloco.mod.volume_dica"), this.s.canControl);
        PeleTelao.botaoDoVolume(g, this.s.volume(), this.s.deviceMuted() || this.s.volume() == 0, ligado, this.pegouBotao ? 1.0f : ab);
    }

    private void visor(GuiGraphics g, Font font, @Nullable MediaItem cur) {
        float parte;
        String[] p;
        int x = 108;
        int w = 148;
        if (this.agora - this.volumeEm < 1400L) {
            PeleTelao.volumeNoVisor(g, font, this.s.deviceMuted() ? 0 : this.s.volume());
            return;
        }
        ScreenRuntime.Status st = this.s.rt.status();
        Object nome = cur == null ? Component.m_237115_((String)(st == ScreenRuntime.Status.OFF_AIR ? "cinebloco.status.off_air" : "cinebloco.player.empty_title")).getString() : ((p = this.s.splitTitle(cur))[1].isEmpty() ? p[0] : p[0] + " \u2014 " + p[1]);
        this.letreiro(g, font, (String)nome, x, 283, w, cur == null ? -5736148 : -14758, 0, false);
        boolean ctl = this.s.canControlPlayback();
        long dur = this.s.rt.durationMs();
        long pos = this.s.rt.positionMs(ClientClock.serverNow());
        if (this.s.dragSeek && this.s.seekPreview >= 0.0f && dur > 0L) {
            pos = (long)(this.s.seekPreview * (float)dur);
        }
        boolean vivo = dur == 0L && st == ScreenRuntime.Status.PLAYING;
        Mesa.texto(g, font, cur == null || dur < 0L ? "0:00" : PlayerScreen.fmt(Math.max(0L, pos)), x, 294, -5736148);
        Mesa.direita(g, font, dur > 0L ? PlayerScreen.fmt(dur) : (vivo ? Component.m_237115_((String)"cinebloco.player.live").getString() : "--:--"), x + w, 294, -5736148);
        MediaProgram prog = this.s.rt.program();
        if (st == ScreenRuntime.Status.LOADING) {
            int vez = (int)(this.agora / 160L % 3L);
            for (int i = 0; i < 3; ++i) {
                g.m_280509_(177 + i * 4, 297, 179 + i * 4, 299, i == vez ? -14758 : -13294065);
            }
        } else if (prog != null && prog.size() > 1 && !this.s.fita()) {
            Mesa.centro(g, font, prog.index() + 1 + "/" + prog.size(), 182, 294, -5736148);
        }
        float f = dur > 0L ? Math.max(0.0f, Math.min(1.0f, (float)pos / (float)dur)) : (parte = vivo ? 1.0f : 0.0f);
        if (this.s.dragSeek && this.s.seekPreview >= 0.0f) {
            parte = this.s.seekPreview;
        }
        this.tempoX0 = x;
        this.tempoX1 = x + w;
        int by = 306;
        boolean pula = ctl && dur > 0L;
        boolean em = pula && (this.s.dragSeek || this.dentro(this.s.mouseX, this.s.mouseY, x - 2, by - 4, x + w + 2, by + 6));
        int alto = em ? 3 : 2;
        int cheio = Math.round((float)w * parte);
        g.m_280509_(x, by, x + w, by + alto, -13294065);
        g.m_280509_(x, by, x + cheio, by + alto, -14758);
        if (em) {
            g.m_280509_(x + cheio - 1, by - 1, x + cheio + 2, by + alto + 1, -1);
        }
        this.s.zone("seekbar", x - 2, by - 4, w + 4, 10.0f, () -> {}, null, pula);
    }

    private void buscar() {
        filaAberta = true;
        this.s.m_7522_((GuiEventListener)this.s.field);
        this.s.field.m_93692_(true);
        this.s.field.m_94201_();
    }

    @Override
    boolean mouseClicked(double mx, double my, int botao) {
        if (botao == 0 && this.s.canControl && PeleTelao.noBotao(mx, my)) {
            this.pegouBotao = true;
            this.girou = false;
            this.pegouX = mx;
            this.pegouY = my;
            return true;
        }
        return super.mouseClicked(mx, my, botao);
    }

    @Override
    boolean mouseDragged(double mx, double my, int botao) {
        if (!this.pegouBotao) {
            return super.mouseDragged(mx, my, botao);
        }
        if (!this.girou && Math.hypot(mx - this.pegouX, my - this.pegouY) < 2.0) {
            return true;
        }
        this.girou = true;
        int v = PeleTelao.volumeNoAngulo(mx, my);
        if (v != this.s.volume()) {
            this.porVolume(v);
        }
        return true;
    }

    @Override
    boolean mouseReleased(double mx, double my, int botao) {
        if (!this.pegouBotao) {
            return super.mouseReleased(mx, my, botao);
        }
        this.pegouBotao = false;
        if (!this.girou) {
            this.s.send(ControlAction.MUTE, 0L);
        }
        PeleTelao.som();
        return true;
    }

    @Override
    boolean mouseScrolled(double mx, double my, double delta) {
        if (!this.s.be.isOn()) {
            return false;
        }
        if (this.filaAVista() && this.dentro(mx, my, 326, 14, 482, 206)) {
            return false;
        }
        if (this.dentro(mx, my, 102, 299, 262, 313) && this.s.rt.durationMs() > 0L) {
            if (this.s.canControlPlayback()) {
                this.s.send(ControlAction.SKIP, delta > 0.0 ? 5000L : -5000L);
            }
            return true;
        }
        if (this.dentro(mx, my, 54, 12, 486, 255) || this.dentro(mx, my, 74, 270, 466, 322)) {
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

