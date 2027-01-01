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
import dev.cinebloco.client.gui.Anim;
import dev.cinebloco.client.gui.Draw;
import dev.cinebloco.client.gui.player.Mesa;
import dev.cinebloco.client.gui.player.PeleModerna;
import dev.cinebloco.client.gui.player.PlayerScreen;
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

final class PeleTV
extends PeleModerna {
    static final ResourceLocation FUNDO = CineBloco.id("textures/gui/tv/sala.png");
    static final int W = 540;
    static final int H = 330;
    static final int TX = 20;
    static final int TY = 18;
    static final int TW = 384;
    static final int TH = 216;
    static final int TX1 = 404;
    static final int TY1 = 234;
    static final int CX = 480;
    static final int ANEL_Y = 98;
    static final int TOPO_Y = 38;
    static final int FILEIRA_Y = 152;
    static final int PASSO = 28;
    static final int COL_E = 458;
    static final int COL_D = 502;
    static final int PERA_Y = 238;
    private static final int PW = 156;
    private static final int PX = 244;
    private static final int PY = 20;
    private static final int PH = 170;
    static final int REALCE = -12723264;
    private static final int TECLA = -14013645;
    private static boolean filaAberta;
    private final Anim escrito = new Anim(9.0f, 1.0f);
    private boolean aVista = true;

    PeleTV(PlayerScreen s) {
        super(s, 540, 330, -12723264);
        this.abasLarg = 144;
    }

    @Override
    void layout() {
        this.s.left = 0;
        this.s.top = 0;
        this.s.W = 540;
        this.s.H = 330;
        this.s.listX = 250;
        this.s.listY = 41;
        this.s.listW = 140;
        this.s.listH = 148;
        this.s.barY = 24;
        this.campoX = 265;
        this.campoY = 27;
        this.campoW = 79;
    }

    private boolean filaAVista() {
        return filaAberta && this.s.be.isOn();
    }

    @Override
    boolean noCampo(double mx, double my) {
        return this.filaAVista() && this.dentro(mx, my, 250, 24, 345, 37);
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
            nArray2[0] = 208;
            nArray2[1] = 39;
            nArray = nArray2;
            nArray2[2] = 188;
        } else {
            nArray = null;
        }
        return nArray;
    }

    @Override
    int[] lugarDoAviso() {
        return new int[]{20 + (this.filaAVista() ? 218 : 384) / 2, 42};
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
        if (ligada) {
            this.tela(g, font, cur);
        } else {
            this.s.zone("pv_power", 20.0f, 18.0f, 384.0f, 216.0f, () -> this.s.send(ControlAction.POWER, 0L), PeleTV.dica("cinebloco.player.power_on"), this.s.canControl);
        }
        PeleTV.luzes(g, ligada, this.s.playing());
        this.controle(g, font, ligada);
    }

    private void tela(GuiGraphics g, Font font, @Nullable MediaItem cur) {
        g.m_280509_(20, 18, 404, 234, -16448250);
        boolean aberto = this.filaAVista();
        int livre = aberto ? 218 : 384;
        int lx = 20 + livre / 2;
        boolean temVideo = this.video(g, 20.0f, 18.0f, 384.0f, 216.0f, 1.0f);
        if (!temVideo) {
            this.semVideo(g, font, lx, livre, 38, 190, cur);
        }
        this.porCimaDaImagem(g, font, 20, 18, aberto ? 224 : 384, 216, lx, 122, false);
        boolean escrevendo = this.s.field.m_93696_() || this.s.renaming;
        boolean mostra = !this.s.playing() || !this.mouseParado() || this.s.dragSeek || this.arrastandoVolume || escrevendo || aberto;
        float a = this.escrito.to(mostra ? 1.0f : 0.0f);
        boolean bl = this.aVista = a > 0.5f;
        if (a > 0.02f) {
            g.m_280246_(1.0f, 1.0f, 1.0f, a);
            g.m_280024_(20, 18, 404, 48, -1207959552, 0);
            g.m_280024_(20, 178, 404, 234, 0, -436207616);
            this.nomeEFonte(g, font, 30, 26, this.aVista);
            this.oQueToca(g, font, 30, 198, 364, cur, false);
            this.tempo(g, font, 30, 221, 364, cur, this.aVista);
            g.m_280246_(1.0f, 1.0f, 1.0f, 1.0f);
        }
        if (aberto) {
            PeleTV.painel(g, 244, 20, 156, 170, 0.94f);
            this.fundoDoPainel(244, 20, 156, 170, 250, 24, 345, 37);
            this.campo(g, font, 250, 24, 144, true);
        }
    }

    static void luzes(GuiGraphics g, boolean ligada, boolean tocando) {
        g.m_280509_(210, 236, 214, 239, ligada && tocando ? -723464 : -12960956);
        g.m_280509_(395, 237, 398, 238, ligada ? -10690420 : -4176324);
    }

    static float tecla(Mesa m, GuiGraphics g, String id, int cx, int cy, Glifo gl, @Nullable Runnable acao, @Nullable Component dica, boolean pode, boolean ligada, boolean afundada) {
        Mesa.disco(g, cx, cy + 1, 10, -6644312);
        if (acao == null) {
            Mesa.disco(g, cx, cy, 10, -14013645);
            Mesa.glifo(g, gl, cx - 4, cy - 4, -10592151);
            return 0.0f;
        }
        int baixa = afundada ? 1 : 0;
        float a = m.zona(id, cx - 10, cy - 10, cx + 11, cy + 11, acao, dica, pode);
        Mesa.disco(g, cx, cy + baixa, 10, Draw.mix(ligada ? m.realce : -14013645, -1, 0.14f * a));
        Mesa.glifo(g, gl, cx - 4, cy - 4 + baixa, !pode ? -10592151 : (ligada ? -15724262 : Draw.mix(-2565404, -1, a)));
        return a;
    }

    static void energia(Mesa m, GuiGraphics g, boolean ligada, Runnable acao, boolean pode, boolean afundada) {
        int baixa = afundada ? 1 : 0;
        Mesa.disco(g, 458, 39, 10, -6644312);
        float a = m.zona("energia", 448, 28, 469, 49, acao, PeleTV.dica(ligada ? "cinebloco.player.power_off" : "cinebloco.player.power_on"), pode);
        Mesa.disco(g, 458, 38 + baixa, 10, Draw.mix(ligada ? -14013645 : -2603716, -1, 0.14f * a));
        Mesa.glifo(g, Glifo.LIGAR, 454, 34 + baixa, ligada ? -38045 : -1);
    }

    static void direcao(Mesa m, GuiGraphics g, String id, int cx, int cy, Runnable acao, String chaveDaDica, boolean pode, @Nullable Glifo gl, boolean afundada) {
        int cor;
        float a = m.zona(id, cx - 10, cy - 10, cx + 11, cy + 11, acao, PeleTV.dica(chaveDaDica), pode);
        if (afundada) {
            Mesa.disco(g, cx, cy, 9, -15987439);
        } else if (a > 0.01f) {
            Mesa.disco(g, cx, cy, 9, Draw.alpha(-1, 0.1f * a));
        }
        int n = cor = !pode ? -10592151 : Draw.mix(-2565404, -1, a);
        if (gl != null) {
            Mesa.glifo(g, gl, cx - 4, cy - 4, cor);
        } else {
            g.m_280509_(cx - 3, cy, cx + 4, cy + 1, cor);
        }
    }

    static void meio(Mesa m, GuiGraphics g, boolean tocando, Runnable acao, boolean pode, boolean afundada) {
        int baixa = afundada ? 1 : 0;
        float a = m.zona("toggle", 467, 85, 494, 112, acao, PeleTV.dica(tocando ? "cinebloco.player.pause" : "cinebloco.player.play"), pode);
        Mesa.disco(g, 480, 99, 13, -15987439);
        Mesa.disco(g, 480, 98 + baixa, 13, pode ? Draw.mix(-1447184, -1, a) : -11908010);
        Mesa.glifo(g, tocando ? Glifo.PAUSA : Glifo.PLAY, 476 + (tocando ? 0 : 1), 94 + baixa, -15724262);
    }

    private float teclaDoControle(GuiGraphics g, String id, int cx, int cy, Glifo gl, Runnable acao, String chaveDaDica, boolean pode, boolean ligada) {
        return PeleTV.tecla(this.m, g, id, cx, cy, gl, acao, PeleTV.dica(chaveDaDica), pode, ligada, this.afundada(id));
    }

    private void controle(GuiGraphics g, Font font, boolean ligada) {
        boolean ctl = this.s.canControlPlayback();
        boolean pode = ctl || this.s.canControl;
        PeleTV.energia(this.m, g, ligada, () -> this.s.send(ControlAction.POWER, 0L), this.s.canControl, this.afundada("energia"));
        this.teclaDoControle(g, "ajustes", 502, 38, Glifo.ENGRENAGEM, this.s::openSettings, "cinebloco.mod.menu", true, false);
        PeleTV.direcao(this.m, g, "vol_mais", 480, 74, () -> this.porVolume(Math.min(100, this.s.volume() + 5)), "cinebloco.mod.vol_mais", this.s.canControl && ligada, Glifo.MAIS, this.afundada("vol_mais"));
        PeleTV.direcao(this.m, g, "vol_menos", 480, 122, () -> this.porVolume(Math.max(0, this.s.volume() - 5)), "cinebloco.mod.vol_menos", this.s.canControl && ligada, null, this.afundada("vol_menos"));
        PeleTV.direcao(this.m, g, "prev", 456, 98, () -> this.s.send(ControlAction.PREV, 0L), "cinebloco.gui.prev", ctl && ligada, Glifo.ANTERIOR, this.afundada("prev"));
        PeleTV.direcao(this.m, g, "next", 504, 98, () -> this.s.send(ControlAction.NEXT, 0L), "cinebloco.gui.next", ctl && ligada, Glifo.PROXIMO, this.afundada("next"));
        PeleTV.meio(this.m, g, this.s.playing(), this.s::togglePlay, pode && ligada, this.afundada("toggle"));
        MediaProgram prog = this.s.rt.program();
        boolean mistura = prog != null && prog.shuffle();
        RepeatMode rep = prog != null ? prog.repeat() : RepeatMode.TODOS;
        boolean varias = !this.s.fita() && this.s.queue.size() > 1;
        boolean modos = this.s.canEditQueue() && ligada;
        this.teclaDoControle(g, "buscar", 458, 152, Glifo.BUSCA, this::buscar, "cinebloco.mod.buscar", ligada && !this.s.fita(), false);
        this.teclaDoControle(g, "fila", 502, 152, Glifo.FILA, () -> {
            filaAberta = !filaAberta;
        }, "cinebloco.mod.fila", ligada, this.filaAVista());
        this.teclaDoControle(g, "shuffle", 458, 180, Glifo.ALEATORIO, () -> this.s.send(ControlAction.SHUFFLE, 0L), mistura ? "cinebloco.player.shuffle_on" : "cinebloco.player.shuffle_off", modos && varias, mistura);
        this.teclaDoControle(g, "repeat", 502, 180, Glifo.REPETIR, () -> this.s.send(ControlAction.REPEAT, 0L), "cinebloco.player.repeat_" + rep.name().toLowerCase(Locale.ROOT), modos && !this.s.fita(), rep != RepeatMode.NENHUM);
        if (rep == RepeatMode.UM) {
            Mesa.disco(g, 510, 172, 3, -1);
            g.m_280509_(510, 170, 511, 175, -15724262);
        }
        boolean mudo = this.s.deviceMuted() || this.s.volume() == 0;
        this.teclaDoControle(g, "mute", 458, 208, mudo ? Glifo.MUDO : Glifo.VOLUME, () -> this.s.send(ControlAction.MUTE, 0L), "cinebloco.gui.mute", this.s.canControl, mudo);
        this.teclaDoControle(g, "area", 502, 208, Glifo.CAIXA, this.s::openZone, "cinebloco.zone.title", true, false);
        Mesa.pera(g, 477, 238, -6644312);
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
        if (this.filaAVista() && this.dentro(mx, my, 244, 20, 400, 190)) {
            return false;
        }
        if (this.aVista && this.dentro(mx, my, this.tempoX0 - 6, 216, this.tempoX1 + 6, 232) && this.s.rt.durationMs() > 0L) {
            if (this.s.canControlPlayback()) {
                this.s.send(ControlAction.SKIP, delta > 0.0 ? 5000L : -5000L);
            }
            return true;
        }
        if (this.dentro(mx, my, 20, 18, 404, 234) || this.dentro(mx, my, 436, 18, 524, 262)) {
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

