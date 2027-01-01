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
import dev.cinebloco.screen.ScreenSettings;
import dev.cinebloco.screen.WallInfo;
import java.util.Locale;
import javax.annotation.Nullable;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;

final class PeleQuadro
extends PeleModerna {
    static final ResourceLocation FUNDO = CineBloco.id("textures/gui/quadro/sala.png");
    static final int W = 540;
    static final int H = 330;
    static final int MEIO_FECHADO = 270;
    static final int MEIO_ABERTO = 186;
    static final int QY = 34;
    static final int QW = 312;
    static final int QH = 188;
    static final int PLW = 300;
    static final int PLH = 36;
    static final int PLY = 242;
    private static final int CX0 = 368;
    private static final int CY0 = 18;
    private static final int CW = 160;
    private static final int CH = 258;
    static final int REALCE = -30107;
    static final int PAPEL = -922917;
    static final int PAPEL_SOMBRA = -3687260;
    static final int TINTA_PAPEL = -14014942;
    static final int TINTA_FRACA = -8029334;
    static final int TINTA_APAGADA = -4015966;
    static final int LIGADA = -2534101;
    private static boolean catalogoAberto;
    private final Anim meio = new Anim(9.0f, catalogoAberto ? 1.0f : 0.0f);
    private final Anim luz = new Anim(4.0f);
    private final Mesa papel;
    private int fx;
    private int fy;
    private int fw;
    private int fh;

    PeleQuadro(PlayerScreen s) {
        super(s, 540, 330, -30107);
        this.papel = new Mesa(s, false, -2534101);
        this.abasLarg = 148;
    }

    @Override
    void layout() {
        this.s.left = 0;
        this.s.top = 0;
        this.s.W = 540;
        this.s.H = 330;
        this.s.listX = 374;
        this.s.listY = 39;
        this.s.listW = 144;
        this.s.listH = 236;
        this.s.barY = 22;
        this.campoX = 389;
        this.campoY = 25;
        this.campoW = 83;
    }

    private boolean catalogoAVista() {
        return catalogoAberto && this.s.be.isOn();
    }

    @Override
    boolean noCampo(double mx, double my) {
        return this.catalogoAVista() && this.dentro(mx, my, 374, 22, 473, 35);
    }

    @Override
    boolean listaVisivel() {
        return this.catalogoAVista();
    }

    @Override
    @Nullable
    int[] lugarDoCartao() {
        int[] nArray;
        if (this.catalogoAVista()) {
            int[] nArray2 = new int[3];
            nArray2[0] = 332;
            nArray2[1] = 37;
            nArray = nArray2;
            nArray2[2] = 192;
        } else {
            nArray = null;
        }
        return nArray;
    }

    @Override
    int[] lugarDoAviso() {
        return new int[]{this.fx + this.fw / 2, 6};
    }

    private static Component dica(String chave) {
        return Component.m_237115_((String)chave);
    }

    static float formato(@Nullable WallInfo parede, ScreenSettings ajustes) {
        if (parede != null) {
            return (float)parede.cols() / (float)Math.max(1, parede.rows());
        }
        return Math.max(0.05f, ajustes.width) / Math.max(0.05f, ajustes.height);
    }

    static int[] tamanho(float formato, int larguraMax, int alturaMax) {
        int w = larguraMax;
        int h = Math.round((float)larguraMax / formato);
        if (h > alturaMax) {
            h = alturaMax;
            w = Math.round((float)alturaMax * formato);
        }
        return new int[]{Math.max(30, w), Math.max(30, h)};
    }

    @Override
    void desenhar(GuiGraphics g) {
        Font font = this.font();
        this.comecar();
        boolean ligado = this.s.be.isOn();
        MediaItem cur = this.s.currentItem();
        g.m_280163_(FUNDO, 0, 0, 0.0f, 0.0f, 540, 330, 540, 330);
        float aberto = Draw.ease(this.meio.to(this.catalogoAVista() ? 1.0f : 0.0f));
        int cx = Math.round(270.0f + -84.0f * aberto);
        int[] t = PeleQuadro.tamanho(PeleQuadro.formato(this.s.be.wall(), this.s.be.settings()), 312, 188);
        this.fw = t[0];
        this.fh = t[1];
        this.fx = cx - this.fw / 2;
        this.fy = 34 + (188 - this.fh) / 2;
        this.comRecomendacoes = this.fw >= 170 && this.fh >= 110;
        PeleQuadro.luzDoQuadro(g, cx, this.luz.to(ligado ? 1.0f : 0.0f));
        PeleQuadro.moldura(g, this.fx, this.fy, this.fw, this.fh, this.s.be.settings().showFrame);
        g.m_280509_(this.fx, this.fy, this.fx + this.fw, this.fy + this.fh, -16448250);
        if (ligado) {
            boolean temVideo = this.video(g, this.fx, this.fy, this.fw, this.fh, 1.0f);
            if (!temVideo) {
                this.semVideo(g, font, cx, this.fw, this.fy + 8, this.fy + this.fh - 8, cur);
            }
            this.porCimaDaImagem(g, font, this.fx, this.fy, this.fw, this.fh, cx, this.fy + this.fh / 2, false);
        } else {
            this.s.zone("pv_power", this.fx, this.fy, this.fw, this.fh, () -> this.s.send(ControlAction.POWER, 0L), PeleQuadro.dica("cinebloco.player.power_on"), this.s.canControl);
            Mesa.pera(g, cx - 3, this.fy + this.fh / 2 - 4, -14013645);
        }
        this.setas(g, cx, ligado);
        this.plaquinha(g, font, cx, cur, ligado);
        this.nomeEFonte(g, font, 14, 16, true);
        if (this.catalogoAVista()) {
            PeleQuadro.painel(g, 368, 18, 160, 258, 0.94f);
            this.fundoDoPainel(368, 18, 160, 258, 374, 22, 473, 35);
            this.campo(g, font, 374, 22, 148, true);
        }
    }

    static void luzDoQuadro(GuiGraphics g, int cx, float quanto) {
        if (quanto < 0.02f) {
            return;
        }
        g.m_280168_().m_85836_();
        g.m_280168_().m_252880_((float)cx, 128.0f, 0.0f);
        g.m_280168_().m_85841_(1.5f, 1.0f, 1.0f);
        Draw.glow(g, 0.0f, 0.0f, 150.0f, Draw.alpha(-5692, 0.34f * quanto));
        g.m_280168_().m_85849_();
    }

    static void moldura(GuiGraphics g, int x, int y, int w, int h, boolean comMoldura) {
        int b = comMoldura ? 4 : 0;
        for (int i = 1; i <= 4; ++i) {
            g.m_280509_(x - b + i, y - b + i + 2, x + w + b + i, y + h + b + i + 2, 0x20000000);
        }
        if (!comMoldura) {
            return;
        }
        g.m_280509_(x - 4, y - 4, x + w + 4, y + h + 4, -7433831);
        g.m_280509_(x - 4, y - 4, x + w + 3, y + h + 3, -2696737);
        g.m_280509_(x - 3, y - 3, x + w + 3, y + h + 3, -15856111);
    }

    private void setas(GuiGraphics g, int cx, boolean ligado) {
        if (!ligado || this.s.fita() || this.s.queue.size() < 2) {
            return;
        }
        boolean ctl = this.s.canControlPlayback();
        int y = this.fy + this.fh / 2;
        int borda = this.s.be.settings().showFrame ? 4 : 0;
        this.seta(g, "prev", this.fx - borda - 12, y, Glifo.VOLTAR, () -> this.s.send(ControlAction.PREV, 0L), "cinebloco.gui.prev", ctl);
        this.seta(g, "next", this.fx + this.fw + borda + 12, y, Glifo.SEGUIR, () -> this.s.send(ControlAction.NEXT, 0L), "cinebloco.gui.next", ctl);
    }

    private void seta(GuiGraphics g, String id, int cx, int cy, Glifo gl, Runnable acao, String chaveDaDica, boolean pode) {
        float a = this.m.zona(id, cx - 8, cy - 8, cx + 9, cy + 9, acao, PeleQuadro.dica(chaveDaDica), pode);
        Mesa.disco(g, cx, cy, 8, Draw.alpha(-16777216, this.afundada(id) ? 0.6f : 0.28f + 0.22f * a));
        Mesa.glifo(g, gl, cx - 4, cy - 4, !pode ? -10592151 : Draw.mix(-2565404, -1, a));
    }

    private int tecla(GuiGraphics g, String id, int x, int y, Glifo gl, Runnable acao, String chaveDaDica, boolean pode, boolean ligada) {
        this.papel.botaoGlifo(g, id, gl, x, y, acao, PeleQuadro.dica(chaveDaDica), pode, ligada, -14014942);
        return x - 15;
    }

    private void plaquinha(GuiGraphics g, Font font, int cx, @Nullable MediaItem cur, boolean ligado) {
        boolean em;
        float parte;
        String nome;
        int x = cx - 150;
        int y = 242;
        PeleQuadro.placa(g, x, y);
        boolean ctl = this.s.canControlPlayback();
        boolean pode = ctl || this.s.canControl;
        ScreenRuntime.Status st = this.s.rt.status();
        boolean tocando = st == ScreenRuntime.Status.PLAYING || st == ScreenRuntime.Status.PAUSED;
        boolean parada = !ligado || cur == null || tocando && this.s.rt.isImage();
        boolean varias = !this.s.fita() && this.s.queue.size() > 1;
        int tx = x + 300 - 20;
        int ty = y + 8;
        this.papel.botaoGlifo(g, "energia", Glifo.LIGAR, tx, ty, () -> this.s.send(ControlAction.POWER, 0L), PeleQuadro.dica(ligado ? "cinebloco.player.power_off" : "cinebloco.player.power_on"), this.s.canControl, false, ligado ? -14014942 : -2603716);
        tx -= 15;
        tx = this.tecla(g, "ajustes", tx, ty, Glifo.ENGRENAGEM, this.s::openSettings, "cinebloco.mod.menu", true, false);
        tx = this.tecla(g, "resize", tx, ty, Glifo.TELA_CHEIA, this.s::openResize, "cinebloco.player.resize_tip", this.s.canEdit && !this.s.be.inWall(), false);
        tx = this.tecla(g, "fila", tx, ty, Glifo.FILA, () -> {
            catalogoAberto = !catalogoAberto;
        }, "cinebloco.mod.catalogo", ligado, this.catalogoAVista());
        tx = this.tecla(g, "buscar", tx, ty, Glifo.BUSCA, this::buscar, "cinebloco.mod.buscar", ligado && !this.s.fita(), false);
        if (ligado && varias) {
            MediaProgram prog = this.s.rt.program();
            boolean mistura = prog != null && prog.shuffle();
            RepeatMode rep = prog != null ? prog.repeat() : RepeatMode.TODOS;
            g.m_280509_(tx + 9, ty - 1, tx + 10, ty + 10, -3687260);
            int rx = tx -= 5;
            tx = this.tecla(g, "repeat", tx, ty, Glifo.REPETIR, () -> this.s.send(ControlAction.REPEAT, 0L), "cinebloco.player.repeat_" + rep.name().toLowerCase(Locale.ROOT), this.s.canEditQueue(), rep != RepeatMode.NENHUM);
            if (rep == RepeatMode.UM) {
                Mesa.disco(g, rx + 9, ty, 2, -2534101);
                g.m_280509_(rx + 9, ty - 2, rx + 10, ty + 2, -922917);
            }
            tx = this.tecla(g, "shuffle", tx, ty, Glifo.ALEATORIO, () -> this.s.send(ControlAction.SHUFFLE, 0L), mistura ? "cinebloco.player.shuffle_on" : "cinebloco.player.shuffle_off", this.s.canEditQueue(), mistura);
        }
        if (!parada) {
            boolean mudo = this.s.deviceMuted() || this.s.volume() == 0;
            g.m_280509_(tx + 9, ty - 1, tx + 10, ty + 10, -3687260);
            tx -= 5;
            tx = this.tecla(g, "mute", tx, ty, mudo ? Glifo.MUDO : Glifo.VOLUME, () -> this.s.send(ControlAction.MUTE, 0L), "cinebloco.gui.mute", this.s.canControl, mudo);
            tx = this.tecla(g, "toggle", tx, ty, this.s.playing() ? Glifo.PAUSA : Glifo.PLAY, this.s::togglePlay, this.s.playing() ? "cinebloco.player.pause" : "cinebloco.player.play", pode, false);
        }
        int nx = x + 14;
        int cabe = tx + 9 - nx;
        Object sub = "";
        if (!ligado) {
            nome = Component.m_237115_((String)"cinebloco.mod.quadro.apagado").getString();
        } else if (cur == null) {
            nome = Component.m_237115_((String)(st == ScreenRuntime.Status.OFF_AIR ? "cinebloco.status.off_air" : "cinebloco.mod.quadro.vazio")).getString();
        } else {
            String[] p = this.s.splitTitle(cur);
            nome = p[0];
            sub = p[1];
            MediaProgram prog = this.s.rt.program();
            if (prog != null && prog.size() > 1 && !this.s.fita()) {
                String onde = prog.index() + 1 + "/" + prog.size();
                sub = ((String)sub).isEmpty() ? onde : (String)sub + " \u00b7 " + onde;
            }
        }
        long dur = this.s.rt.durationMs();
        this.tempoX0 = x + 14;
        this.tempoX1 = x + 300 - 14;
        boolean comTempo = !parada && dur > 0L;
        long pos = comTempo ? this.s.rt.positionMs(ClientClock.serverNow()) : 0L;
        float f = parte = comTempo ? Math.max(0.0f, Math.min(1.0f, (float)pos / (float)dur)) : 0.0f;
        if (comTempo && this.s.dragSeek && this.s.seekPreview >= 0.0f) {
            parte = this.s.seekPreview;
            pos = (long)(parte * (float)dur);
        }
        int by = y + 36 - 6;
        int w = this.tempoX1 - this.tempoX0;
        boolean bl = em = comTempo && ctl && (this.s.dragSeek || this.dentro(this.s.mouseX, this.s.mouseY, this.tempoX0 - 2, by - 4, this.tempoX1 + 2, by + 5));
        if (em) {
            sub = PlayerScreen.fmt(Math.max(0L, pos)) + " / " + PlayerScreen.fmt(dur);
        }
        boolean umaLinha = ((String)sub).isEmpty();
        Mesa.negrito(g, font, Mesa.cortarNegrito(font, nome, cabe), nx, y + (umaLinha ? 13 : 8), cur == null || !ligado ? -8029334 : -14014942);
        if (!umaLinha) {
            Mesa.texto(g, font, Mesa.cortar(font, (String)sub, cabe), nx, y + 18, em ? -2534101 : -8029334);
        }
        if (!comTempo) {
            return;
        }
        int alto = em ? 3 : 2;
        int cheio = Math.round((float)w * parte);
        g.m_280509_(this.tempoX0, by, this.tempoX1, by + alto, -4015966);
        g.m_280509_(this.tempoX0, by, this.tempoX0 + cheio, by + alto, -2534101);
        if (em) {
            g.m_280509_(this.tempoX0 + cheio - 1, by - 1, this.tempoX0 + cheio + 2, by + alto + 1, -14014942);
        }
        this.s.zone("seekbar", this.tempoX0 - 2, by - 4, w + 4, 9.0f, () -> {}, null, ctl);
    }

    static void placa(GuiGraphics g, int x, int y) {
        for (int i = 1; i <= 3; ++i) {
            g.m_280509_(x + i, y + i + 1, x + 300 + i, y + 36 + i + 1, 0x1C000000);
        }
        Mesa.redondo(g, x, y, 300, 36, 2, -3687260);
        Mesa.redondo(g, x, y, 300, 35, 2, -922917);
        for (int px : new int[]{x + 5, x + 300 - 7}) {
            g.m_280509_(px, y + 18 - 1, px + 2, y + 18 + 1, -5206710);
            g.m_280509_(px, y + 18 - 1, px + 1, y + 18, -1651830);
        }
    }

    @Override
    @Nullable
    Component motivo(String zona) {
        return zona.equals("resize") && this.s.canEdit && this.s.be.inWall() ? Component.m_237115_((String)"cinebloco.mod.na_parede") : null;
    }

    private void buscar() {
        catalogoAberto = true;
        this.s.m_7522_((GuiEventListener)this.s.field);
        this.s.field.m_93692_(true);
        this.s.field.m_94201_();
    }

    @Override
    boolean mouseScrolled(double mx, double my, double delta) {
        boolean video;
        if (!this.s.be.isOn()) {
            return false;
        }
        if (this.catalogoAVista() && this.dentro(mx, my, 368, 18, 528, 276)) {
            return false;
        }
        boolean bl = video = this.s.rt.durationMs() > 0L && !this.s.rt.isImage();
        if (video && this.dentro(mx, my, this.tempoX0 - 4, 266, this.tempoX1 + 4, 278)) {
            if (this.s.canControlPlayback()) {
                this.s.send(ControlAction.SKIP, delta > 0.0 ? 5000L : -5000L);
            }
            return true;
        }
        if (this.dentro(mx, my, this.fx, this.fy, this.fx + this.fw, this.fy + this.fh) && !this.s.rt.isImage()) {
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
            catalogoAberto = true;
        }
    }
}

