/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  javax.annotation.Nullable
 *  net.minecraft.client.Minecraft
 *  net.minecraft.client.gui.Font
 *  net.minecraft.client.gui.GuiGraphics
 *  net.minecraft.network.chat.Component
 *  net.minecraft.network.chat.FormattedText
 *  net.minecraft.util.FormattedCharSequence
 */
package dev.cinebloco.client.gui.player;

import dev.cinebloco.block.ScreenBlockEntity;
import dev.cinebloco.channel.Channel;
import dev.cinebloco.client.ClientClock;
import dev.cinebloco.client.gui.Draw;
import dev.cinebloco.client.gui.UiTheme;
import dev.cinebloco.client.gui.player.CbScreen;
import dev.cinebloco.client.gui.player.Covers;
import dev.cinebloco.client.gui.player.Mesa;
import dev.cinebloco.client.gui.player.Pele;
import dev.cinebloco.client.gui.player.PlayerList;
import dev.cinebloco.client.gui.player.PlayerScreen;
import dev.cinebloco.client.gui.player.UsbScreen;
import dev.cinebloco.client.library.Recommendations;
import dev.cinebloco.client.media.ImageCache;
import dev.cinebloco.client.media.ScreenRuntime;
import dev.cinebloco.client.media.imports.ImportResult;
import dev.cinebloco.client.media.imports.MusicSource;
import dev.cinebloco.client.peraos.Glifo;
import dev.cinebloco.client.render.UsbMenu;
import dev.cinebloco.client.vlc.VlcEngine;
import dev.cinebloco.net.C2SChannelOp;
import dev.cinebloco.net.C2STapeOp;
import dev.cinebloco.net.CBNetwork;
import dev.cinebloco.screen.ControlAction;
import dev.cinebloco.screen.MediaItem;
import dev.cinebloco.screen.MediaProgram;
import dev.cinebloco.screen.RepeatMode;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import javax.annotation.Nullable;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.FormattedText;
import net.minecraft.util.FormattedCharSequence;

final class PeleComputador
extends Pele {
    private static final int SX = 8;
    private static final int SY = 6;
    private static final int SW = 524;
    private static final int SH = 295;
    private static final int PX = 16;
    private static final int PY = 23;
    private static final int PW = 330;
    private static final int PH = 239;
    private static final int VX = 17;
    private static final int VY = 35;
    private static final int VW = 328;
    private static final int VH = 185;
    private static final int CY = 220;
    private static final int BX = 354;
    private static final int BY = 23;
    private static final int BW = 170;
    private static final int BH = 239;
    private static final int ABAS_Y = 56;
    private static final int LINHAS_FIM = 258;
    final Mesa m;
    private boolean telaCheia;
    private boolean menuAberto;
    private boolean arrastandoVolume;
    private long ultimoQuadro;
    private long mouseMexeuEm;
    private long volumeEm;
    private long cliqueNoVideoEm;
    private int mouseAntesX = -1;
    private int mouseAntesY = -1;
    private int[] areaDoMenu = new int[]{0, 0, 0, 0};
    private int tempoX0 = 100;
    private int tempoX1 = 200;
    private int volX0;
    private int volX1;
    private int volY;
    private final float[] faixas = new float[16];
    private final float[] faixasVistas = new float[16];
    private String dicaDe = "";
    private long dicaDesde;

    PeleComputador(PlayerScreen s, boolean escuro) {
        super(s, 540, 330);
        this.m = new Mesa(s, escuro);
    }

    @Override
    void layout() {
        this.s.left = 0;
        this.s.top = 0;
        this.s.W = this.W;
        this.s.H = this.H;
        this.s.listX = 360;
        this.s.listY = 56;
        this.s.listW = 154;
        this.s.listH = 202;
        this.s.barY = 39;
        this.campoX = 374;
        this.campoY = 42;
        this.campoW = 97;
    }

    @Override
    int corDoCampo() {
        return this.m.texto;
    }

    @Override
    boolean noCampo(double mx, double my) {
        return !this.telaCheia && this.dentro(mx, my, 360, 39, 471, 52);
    }

    @Override
    boolean listaVisivel() {
        return !this.telaCheia;
    }

    @Override
    float parteDoTempo(double mx) {
        return Mesa.parteNaBarrinha(mx, this.tempoX0, this.tempoX1 - this.tempoX0);
    }

    private static String t(String chave, Object ... a) {
        return Component.m_237110_((String)("cinebloco.pc." + chave), (Object[])a).getString();
    }

    @Override
    void desenhar(GuiGraphics g) {
        Font font = this.font();
        long agora = System.currentTimeMillis();
        float dt = this.ultimoQuadro == 0L ? 0.0f : Math.min(0.1f, (float)(agora - this.ultimoQuadro) / 1000.0f);
        this.ultimoQuadro = agora;
        if (this.s.mouseX != this.mouseAntesX || this.s.mouseY != this.mouseAntesY) {
            this.mouseMexeuEm = agora;
        }
        this.mouseAntesX = this.s.mouseX;
        this.mouseAntesY = this.s.mouseY;
        this.m.fundo(g);
        MediaItem cur = this.s.currentItem();
        boolean ctl = this.s.canControlPlayback();
        if (this.telaCheia) {
            boolean mostra;
            this.video(g, font, 8, 6, 524, 295, true, cur, dt, agora);
            boolean bl = mostra = agora - this.mouseMexeuEm < 2600L || !this.s.playing() || this.s.dragSeek || this.arrastandoVolume;
            if (mostra) {
                g.m_280024_(8, 239, 532, 301, 0, -436207616);
                this.controles(g, font, 20, 257, 500, true, cur, ctl);
                Mesa.redondo(g, 14, 12, 15, 15, 4, -1728053248);
                this.m.botaoGlifo(g, "cheia_sair", Glifo.SAIR_TELA_CHEIA, 17, 15, () -> {
                    this.telaCheia = false;
                }, (Component)Component.m_237115_((String)"cinebloco.pc.sair_cheia"), true, false, -1);
            }
            return;
        }
        this.barraDeMenus(g, font);
        this.m.janela(g, font, 16, 23, 330, 239, PeleComputador.t("player", new Object[0]));
        this.m.semaforo(g, "jp", 21, 26, this.s::m_7379_, null, () -> {
            this.telaCheia = true;
        }, (Component)Component.m_237115_((String)"cinebloco.gui.close"), (Component)Component.m_237115_((String)"cinebloco.pc.cheia"));
        this.video(g, font, 17, 35, 328, 185, false, cur, dt, agora);
        this.controles(g, font, 17, 220, 328, false, cur, ctl);
        this.m.janela(g, font, 354, 23, 170, 239, PeleComputador.t("biblioteca", new Object[0]));
        this.m.semaforo(g, "jb", 359, 26, null, null, null, null, null);
        this.busca(g, font, agora);
        this.dock(g, font);
    }

    private void barraDeMenus(GuiGraphics g, Font font) {
        int fim = this.m.barraDeMenus(g, font, this.menuAberto, () -> {
            this.menuAberto = !this.menuAberto;
        });
        int y = 8;
        if (this.s.renaming && this.s.nameField != null) {
            this.m.campo(g, 27, 6, 120, 12, true);
            this.s.nameField.m_252865_(31);
            this.s.nameField.m_253211_(y);
            this.s.nameField.m_93674_(112);
            this.campoDeTexto(g, this.s.nameField, 31, y, 112, "", this.m.texto, this.m.apagado);
        } else {
            float a;
            String nome = Mesa.cortarNegrito(font, this.s.be.displayName().getString(), 150);
            int nw = Mesa.larguraNegrito(font, nome);
            float f = this.s.canEdit ? this.m.zona("rename", 27, 6, 33 + nw, 18, this.s::startRename, (Component)Component.m_237115_((String)"cinebloco.player.rename"), true) : (a = 0.0f);
            if (a > 0.01f) {
                Mesa.redondo(g, 27, 7, nw + 6, 10, 2, Draw.alpha(this.m.realce, 0.22f * a));
            }
            Mesa.negrito(g, font, nome, 30, y, this.m.barraTexto);
        }
        boolean mudo = this.s.deviceMuted() || this.s.volume() == 0;
        int x = fim - 9;
        this.m.botaoGlifo(g, "mute", mudo ? Glifo.MUDO : Glifo.VOLUME, x, 7, () -> this.s.send(ControlAction.MUTE, 0L), (Component)Component.m_237115_((String)"cinebloco.gui.mute"), this.s.canControl, false, this.m.barraTexto);
        x -= 8;
        ScreenBlockEntity be = this.s.be;
        if (be.source() == ScreenBlockEntity.Source.CHANNEL) {
            Channel c = this.s.channel();
            this.m.botaoGlifo(g, "zap_next", Glifo.SEGUIR, x - 9, 7, () -> CBNetwork.sendToServer(C2SChannelOp.zap(be.m_58899_(), 1)), (Component)Component.m_237115_((String)"cinebloco.gui.zap_next"), this.s.canControl, false, this.m.barraTexto);
            this.m.botaoGlifo(g, "zap_prev", Glifo.VOLTAR, x - 22, 7, () -> CBNetwork.sendToServer(C2SChannelOp.zap(be.m_58899_(), -1)), (Component)Component.m_237115_((String)"cinebloco.gui.zap_prev"), this.s.canControl, false, this.m.barraTexto);
            String nome = Mesa.cortar(font, c == null ? Component.m_237115_((String)"cinebloco.gui.source.channel_missing").getString() : c.name, 90);
            Mesa.direita(g, font, nome, x - 27, y, this.m.barraTexto);
            Mesa.glifo(g, Glifo.TRANSMITIR, x - 27 - font.m_92895_(nome) - 12, 7, this.m.realce);
        } else if (be.hasPendrive()) {
            String nome;
            int nx;
            float a;
            boolean dele = this.s.pendrive();
            this.m.botaoGlifo(g, "usb_ejetar", Glifo.EJETAR, x - 9, 7, () -> CBNetwork.sendToServer(new C2STapeOp(be.m_58899_())), (Component)Component.m_237115_((String)"cinebloco.gui.eject"), this.s.canEdit, false, this.m.barraTexto);
            int px = x - 22;
            if (dele) {
                this.m.botaoGlifo(g, "usb_menu", Glifo.FILA, px, 7, () -> CBNetwork.sendToServer(new C2STapeOp(be.m_58899_(), 3, 0)), (Component)Component.m_237115_((String)"cinebloco.buttons.usb_menu"), this.s.canControl && !be.usbMenu(), be.usbMenu(), this.m.barraTexto);
                px -= 13;
            }
            if ((a = this.m.zona("usb_ver", (nx = px + 8 - font.m_92895_(nome = Mesa.cortar(font, UsbMenu.nameOf(be), 90))) - 13, 6, px + 9, 18, this::pendrive, (Component)Component.m_237115_((String)(dele ? "cinebloco.usb.open_usb" : "cinebloco.usb.back_to_usb")), this.s.canControl)) > 0.01f) {
                Mesa.redondo(g, nx - 14, 7, px + 11 - (nx - 14), 10, 2, Draw.alpha(this.m.realce, 0.22f * a));
            }
            Mesa.texto(g, font, nome, nx, y, this.m.barraTexto);
            Mesa.glifo(g, Glifo.USB, nx - 11, 7, dele ? this.m.realce : this.m.barraTexto);
        }
    }

    private void pendrive() {
        if (this.s.pendrive()) {
            Minecraft.m_91087_().m_91152_(UsbScreen.nova(this.s.be, this.s.permissions, this.s.viaRemote));
        } else {
            this.s.voltarAoUsb();
        }
    }

    private void video(GuiGraphics g, Font font, int x, int y, int w, int h, boolean cheia, @Nullable MediaItem cur, float dt, long agora) {
        long desde;
        int cx;
        ScreenRuntime.Status st;
        block25: {
            float forca;
            boolean pode;
            boolean em;
            int cy;
            block24: {
                g.m_280509_(x, y, x + w, y + h, -16777216);
                boolean ligado = this.s.be.isOn();
                st = this.s.rt.status();
                boolean falha = st == ScreenRuntime.Status.ERROR || st == ScreenRuntime.Status.BLOCKED || st == ScreenRuntime.Status.NO_VLC;
                boolean tocando = st == ScreenRuntime.Status.PLAYING || st == ScreenRuntime.Status.PAUSED;
                ScreenRuntime.Content content = ligado ? this.s.rt.content() : null;
                cx = x + w / 2;
                cy = y + h / 2;
                em = this.dentro(this.s.mouseX, this.s.mouseY, x, y, x + w, y + h);
                boolean bl = pode = this.s.canControlPlayback() || this.s.canControl;
                if (!ligado) {
                    g.m_280509_(x, y, x + w, y + h, -16316406);
                    float a = this.m.zona("pv_power", cx - 12, cy - 18, cx + 13, cy + 7, () -> this.s.send(ControlAction.POWER, 0L), (Component)Component.m_237115_((String)"cinebloco.player.power_on"), this.s.canControl);
                    Mesa.disco(g, cx, cy - 6, 11, Draw.alpha(-1, 0.1f + 0.14f * a));
                    Mesa.glifo(g, Glifo.LIGAR, cx - 4, cy - 10, Draw.mix(-6644828, -1, a));
                    Mesa.centro(g, font, PeleComputador.t("desligado", new Object[0]), cx, cy + 12, -6644828);
                    return;
                }
                if (content != null && !falha) {
                    float ta = (float)content.width() / (float)Math.max(1, content.height());
                    float bw = w;
                    float bh = (float)w / ta;
                    if (bh > (float)h) {
                        bh = h;
                        bw = (float)h * ta;
                    }
                    Draw.texRound(g, content.texture(), (float)x + ((float)w - bw) / 2.0f, (float)y + ((float)h - bh) / 2.0f, bw, bh, 0.0f, 0.0f, 0.0f, 1.0f, 1.0f, -1);
                } else if (tocando && cur != null) {
                    this.somSemImagem(g, font, x, y, w, h, cur, dt);
                } else if (st == ScreenRuntime.Status.LOADING) {
                    Mesa.esperando(g, cx, cy - 6, -1);
                    float baixou = this.s.rt.downloadProgress();
                    String texto = baixou >= 0.0f ? Component.m_237110_((String)"cinebloco.player.loading_file", (Object[])new Object[]{Math.round(baixou * 100.0f) + "%"}).getString() : PeleComputador.t("carregando", new Object[0]);
                    Mesa.centro(g, font, texto, cx, cy + 10, -4671038);
                } else if (falha) {
                    Mesa.glifo(g, Glifo.AVISO, cx - 4, cy - 26, -14249);
                    String msg = st == ScreenRuntime.Status.NO_VLC ? Component.m_237115_((String)VlcEngine.hintKey()).getString() : (st == ScreenRuntime.Status.BLOCKED ? Component.m_237115_((String)"cinebloco.status.blocked").getString() : this.s.rt.message());
                    Mesa.centro(g, font, PeleComputador.t("nao_abriu", new Object[0]), cx, cy - 12, -1);
                    int ly = cy + 1;
                    for (Object linha : font.m_92923_((FormattedText)Component.m_237113_((String)msg), w - 40)) {
                        if (ly <= y + h - 14) {
                            g.m_280649_(font, (FormattedCharSequence)linha, cx - font.m_92724_((FormattedCharSequence)linha) / 2, ly, -4671038, false);
                            ly += 10;
                            continue;
                        }
                        break;
                    }
                } else if (cheia || st == ScreenRuntime.Status.OFF_AIR || !this.s.canEditQueue() || !this.recomendacoes(g, font, x, y, w, h)) {
                    boolean foraDoAr = st == ScreenRuntime.Status.OFF_AIR;
                    Mesa.disco(g, cx, cy - 16, 11, 0x1FFFFFFF);
                    Mesa.glifo(g, foraDoAr ? Glifo.TRANSMITIR : Glifo.PLAY, cx - 4 + (foraDoAr ? 0 : 1), cy - 20, -3092008);
                    Mesa.centro(g, font, Component.m_237115_((String)(foraDoAr ? "cinebloco.status.off_air" : "cinebloco.player.empty_title")).getString(), cx, cy + 2, -1);
                    int ly = cy + 15;
                    String dica = Component.m_237115_((String)(foraDoAr ? "cinebloco.player.offair_hint" : (this.s.canEditQueue() ? "cinebloco.pc.vazio" : "cinebloco.player.empty_ro"))).getString();
                    for (FormattedCharSequence linha : font.m_92923_((FormattedText)Component.m_237113_((String)dica), w - 60)) {
                        g.m_280649_(font, linha, cx - font.m_92724_(linha) / 2, ly, -6644828, false);
                        ly += 10;
                    }
                }
                if (tocando) break block24;
                if (st != ScreenRuntime.Status.STANDBY) break block25;
            }
            this.s.zone("pv_toggle", x, y, w, h, this.s::togglePlay, null, pode);
            boolean pausado = st == ScreenRuntime.Status.PAUSED;
            float a = this.s.hover("pv_hover").to(em && !cheia && agora - this.mouseMexeuEm < 2600L ? 1.0f : 0.0f);
            float f = forca = pausado ? 1.0f : a;
            if (forca > 0.01f) {
                g.m_280509_(x, y, x + w, y + h, Draw.alpha(-16777216, 0.3f * forca));
                Mesa.disco(g, cx, cy, 12, Draw.alpha(-1, 0.9f * forca));
                Mesa.glifo(g, this.s.playing() ? Glifo.PAUSA : Glifo.PLAY, cx - 4 + (this.s.playing() ? 0 : 1), cy - 4, Draw.alpha(-15724268, forca));
            }
        }
        if (this.s.rt.durationMs() == 0L && st == ScreenRuntime.Status.PLAYING) {
            String vivo = Component.m_237115_((String)"cinebloco.player.live").getString();
            int lw = font.m_92895_(vivo) + 16;
            Mesa.redondo(g, x + 8, y + 8, lw, 12, 4, -1756117);
            if (agora / 500L % 2L == 0L) {
                Mesa.disco(g, x + 15, y + 14, 2, -1);
            }
            Mesa.texto(g, font, vivo, x + 22, y + 10, -1);
        }
        if ((desde = agora - this.volumeEm) < 1400L) {
            float a = desde < 1100L ? 1.0f : 1.0f - (float)(desde - 1100L) / 300.0f;
            int v = this.s.deviceMuted() ? 0 : this.s.volume();
            int ox = cx - 60;
            int oy = y + h - (cheia ? 76 : 28);
            Mesa.redondo(g, ox, oy, 120, 17, 6, Draw.alpha(-15724268, 0.86f * a));
            Mesa.glifo(g, v == 0 ? Glifo.MUDO : Glifo.VOLUME, ox + 7, oy + 4, Draw.alpha(-1, a));
            Mesa.redondo(g, ox + 22, oy + 7, 64, 3, 1, Draw.alpha(-1, 0.25f * a));
            Mesa.redondo(g, ox + 22, oy + 7, Math.round((float)(64 * v) / 100.0f), 3, 1, Draw.alpha(-1, a));
            Mesa.direita(g, font, v + "%", ox + 114, oy + 5, Draw.alpha(-1, a));
        }
    }

    private void somSemImagem(GuiGraphics g, Font font, int x, int y, int w, int h, MediaItem cur, float dt) {
        g.m_280024_(x, y, x + w, y + h, -15329508, -16316406);
        int lado = Math.min(h - 56, 124);
        int cx = x + w / 2;
        int cx0 = cx - lado / 2;
        int cy0 = y + 14;
        ImageCache.Entry e = this.s.covers.get(Covers.thumbOf(cur), 256);
        if (e != null && e.status() == ImageCache.Status.READY) {
            Mesa.redondo(g, cx0 - 1, cy0 - 1, lado + 2, lado + 2, 2, -14013646);
            float[] uv = Draw.coverUv(e.width(), e.height(), lado, lado);
            Draw.texRound(g, e.texture(), cx0, cy0, lado, lado, 0.0f, uv[0], uv[1], uv[2], uv[3], -1);
        } else {
            Mesa.redondo(g, cx0, cy0, lado, lado, 8, -14474198);
            g.m_280168_().m_85836_();
            g.m_280168_().m_252880_((float)(cx - 18), (float)cy0 + (float)lado / 2.0f - 18.0f, 0.0f);
            g.m_280168_().m_85841_(4.0f, 4.0f, 1.0f);
            Mesa.glifo(g, Glifo.MUSICA, 0, 0, -10855578);
            g.m_280168_().m_85849_();
        }
        boolean tem = this.s.rt.spectrum(this.faixas);
        int bx = cx - 54;
        int base = y + h - 10;
        for (int i = 0; i < this.faixas.length; ++i) {
            float alvo = tem ? this.faixas[i] : 0.0f;
            int n = i;
            this.faixasVistas[n] = this.faixasVistas[n] + (alvo - this.faixasVistas[i]) * (1.0f - (float)Math.exp(-dt * (alvo > this.faixasVistas[i] ? 26.0f : 6.0f)));
            int alto = 2 + Math.round(Math.min(1.0f, this.faixasVistas[i] * 1.6f) * 24.0f);
            Mesa.redondo(g, bx + i * 7, base - alto, 4, alto, 1, this.m.realce);
        }
    }

    private boolean recomendacoes(GuiGraphics g, Font font, int x, int y, int w, int h) {
        List<Recommendations.Rec> recs = Recommendations.get();
        boolean buscando = Recommendations.loading();
        if (!(!recs.isEmpty() || buscando && Recommendations.hasSeeds())) {
            return false;
        }
        Mesa.negrito(g, font, Component.m_237115_((String)"cinebloco.player.recs_title").getString(), x + 10, y + 8, -1);
        if (buscando) {
            Mesa.esperando(g, x + w - 34, y + 12, -1);
        }
        this.m.botaoGlifo(g, "recs_refresh", Glifo.VIRAR, x + w - 20, y + 7, Recommendations::refresh, (Component)Component.m_237115_((String)"cinebloco.player.recs_refresh"), !buscando, false, -3092008);
        int cols = 3;
        int vao = 8;
        int cw = (w - 20 - vao * (cols - 1)) / cols;
        int th = cw * 9 / 16;
        int ch = th + 22;
        int n = Math.min(cols * 2, recs.isEmpty() ? cols * 2 : recs.size());
        for (int i = 0; i < n; ++i) {
            ImageCache.Entry e;
            int rx = x + 10 + i % cols * (cw + vao);
            int ry = y + 24 + i / cols * (ch + 6);
            if (i >= recs.size()) {
                g.m_280509_(rx, ry, rx + cw, ry + th, -15000543);
                g.m_280509_(rx, ry + th + 4, rx + cw * 3 / 4, ry + th + 10, -15000543);
                continue;
            }
            Recommendations.Rec rec = recs.get(i);
            boolean edit = this.s.canEditQueue();
            boolean emCima = edit && this.dentro(this.s.mouseX, this.s.mouseY, rx - 2, ry - 2, rx + cw + 2, ry + ch);
            float a = this.s.hover("rec_" + i).to(emCima ? 1.0f : 0.0f);
            if (a > 0.01f) {
                Mesa.redondo(g, rx - 3, ry - 3, cw + 6, ch + 4, 3, Draw.alpha(-1, 0.1f * a));
            }
            if ((e = this.s.covers.get(rec.thumb(), 320)) != null && e.status() == ImageCache.Status.READY) {
                float[] uv = Draw.coverUv(e.width(), e.height(), cw, th);
                Draw.texRound(g, e.texture(), rx, ry, cw, th, 0.0f, uv[0], uv[1], uv[2], uv[3], -1);
            } else {
                g.m_280509_(rx, ry, rx + cw, ry + th, -15000543);
                Mesa.glifo(g, Glifo.PLAY, rx + cw / 2 - 4, ry + th / 2 - 4, -11908268);
            }
            if (rec.durationMs() > 0L) {
                String d = PlayerScreen.fmt(rec.durationMs());
                g.m_280509_(rx + cw - font.m_92895_(d) - 5, ry + th - 11, rx + cw - 1, ry + th - 1, -654311424);
                Mesa.direita(g, font, d, rx + cw - 3, ry + th - 10, -1);
            }
            Mesa.texto(g, font, Mesa.cortar(font, rec.title(), cw), rx, ry + th + 3, -1);
            Mesa.texto(g, font, Mesa.cortar(font, rec.channel(), cw), rx, ry + th + 12, -6644828);
            this.s.zone("rec_" + i, rx - 2, ry - 2, cw + 4, ch + 2, () -> this.s.playNow(List.of(rec.toItem()), false), (Component)Component.m_237110_((String)"cinebloco.player.recs_play", (Object[])new Object[]{rec.title()}), edit);
            if (!(a > 0.01f)) continue;
            Mesa.redondo(g, rx + cw - 14, ry + 2, 12, 12, 3, Draw.alpha(-15724268, 0.9f * a));
            this.m.botaoGlifo(g, "rec_" + i + "_add", Glifo.MAIS, rx + cw - 13, ry + 3, () -> this.s.enqueue(List.of(rec.toItem())), (Component)Component.m_237115_((String)"cinebloco.player.recs_add"), edit, false, -1);
        }
        return true;
    }

    private void controles(GuiGraphics g, Font font, int x, int y, int w, boolean noVideo, @Nullable MediaItem cur, boolean ctl) {
        float parte;
        String a;
        int cTexto = noVideo ? -1 : this.m.texto;
        int cFraco = noVideo ? -3881522 : this.m.fraco;
        ScreenRuntime.Status st = this.s.rt.status();
        MediaProgram prog = this.s.rt.program();
        long dur = this.s.rt.durationMs();
        long pos = this.s.rt.positionMs(ClientClock.serverNow());
        if (this.s.dragSeek && this.s.seekPreview >= 0.0f && dur > 0L) {
            pos = (long)(this.s.seekPreview * (float)dur);
        }
        String string = a = cur == null || dur < 0L ? "0:00" : PlayerScreen.fmt(Math.max(0L, pos));
        String b = dur > 0L ? PlayerScreen.fmt(dur) : (dur == 0L && st == ScreenRuntime.Status.PLAYING ? Component.m_237115_((String)"cinebloco.player.live").getString() : "--:--");
        Mesa.texto(g, font, a, x + 8, y + 5, cFraco);
        Mesa.direita(g, font, b, x + w - 8, y + 5, cFraco);
        this.tempoX0 = x + 8 + font.m_92895_(a) + 7;
        this.tempoX1 = x + w - 8 - font.m_92895_(b) - 7;
        float f = parte = dur > 0L ? Math.max(0.0f, Math.min(1.0f, (float)pos / (float)dur)) : 0.0f;
        if (this.s.dragSeek && this.s.seekPreview >= 0.0f) {
            parte = this.s.seekPreview;
        }
        boolean noTempo = this.dentro(this.s.mouseX, this.s.mouseY, this.tempoX0 - 3, y + 3, this.tempoX1 + 3, y + 15);
        this.m.barrinha(g, this.tempoX0, y + 9, this.tempoX1 - this.tempoX0, parte, ctl && dur > 0L, noTempo || this.s.dragSeek);
        this.s.zone("seekbar", this.tempoX0 - 4, y + 3, this.tempoX1 - this.tempoX0 + 8, 12.0f, () -> {}, null, ctl && dur > 0L);
        int my = y + 27;
        if (cur != null) {
            String[] p = this.s.splitTitle(cur);
            Mesa.negrito(g, font, Mesa.cortarNegrito(font, p[0], w / 2 - 52), x + 8, y + 18, cTexto);
            String sub = p[1];
            if (prog != null && prog.size() > 1 && !this.s.fita()) {
                String onde = Component.m_237110_((String)"cinebloco.player.position", (Object[])new Object[]{prog.index() + 1, prog.size()}).getString();
                sub = sub.isEmpty() ? onde : sub + " \u00b7 " + onde;
            }
            Mesa.texto(g, font, Mesa.cortar(font, sub, w / 2 - 52), x + 8, y + 28, cFraco);
        } else {
            Mesa.texto(g, font, Component.m_237115_((String)"cinebloco.player.empty_title").getString(), x + 8, y + 23, cFraco);
        }
        int cx = x + w / 2;
        boolean tocando = this.s.playing();
        boolean pode = ctl || this.s.canControl;
        this.m.botaoGlifo(g, "prev", Glifo.ANTERIOR, cx - 31, my - 4, () -> this.s.send(ControlAction.PREV, 0L), (Component)Component.m_237115_((String)"cinebloco.gui.prev"), ctl, false, cTexto);
        float at = this.m.zona("toggle", cx - 10, my - 10, cx + 11, my + 11, this.s::togglePlay, (Component)Component.m_237115_((String)(tocando ? "cinebloco.player.pause" : "cinebloco.player.play")), pode);
        Mesa.disco(g, cx, my, 9, !pode ? this.m.apagado : (noVideo ? Draw.mix(-1, this.m.realce, 0.25f * at) : Draw.mix(this.m.realce, -1, 0.16f * at)));
        Mesa.glifo(g, tocando ? Glifo.PAUSA : Glifo.PLAY, cx - 4 + (tocando ? 0 : 1), my - 4, noVideo ? -15724268 : -1);
        this.m.botaoGlifo(g, "next", Glifo.PROXIMO, cx + 22, my - 4, () -> this.s.send(ControlAction.NEXT, 0L), (Component)Component.m_237115_((String)"cinebloco.gui.next"), ctl, false, cTexto);
        boolean mistura = prog != null && prog.shuffle();
        RepeatMode rep = prog != null ? prog.repeat() : RepeatMode.TODOS;
        boolean varias = !this.s.fita() && this.s.queue.size() > 1;
        boolean modos = this.s.canEditQueue();
        int rx = x + w - 112;
        this.m.botaoGlifo(g, "shuffle", Glifo.ALEATORIO, rx, my - 4, () -> this.s.send(ControlAction.SHUFFLE, 0L), (Component)Component.m_237115_((String)(mistura ? "cinebloco.player.shuffle_on" : "cinebloco.player.shuffle_off")), modos && varias, mistura, cTexto);
        this.m.botaoGlifo(g, "repeat", Glifo.REPETIR, rx + 16, my - 4, () -> this.s.send(ControlAction.REPEAT, 0L), (Component)Component.m_237115_((String)("cinebloco.player.repeat_" + rep.name().toLowerCase(Locale.ROOT))), modos && !this.s.fita(), rep != RepeatMode.NENHUM, cTexto);
        if (rep == RepeatMode.UM) {
            Mesa.disco(g, rx + 26, my - 4, 2, this.m.realce);
            g.m_280509_(rx + 26, my - 6, rx + 27, my - 2, -1);
        }
        boolean mudo = this.s.deviceMuted() || this.s.volume() == 0;
        Mesa.glifo(g, mudo ? Glifo.MUDO : Glifo.VOLUME, rx + 34, my - 4, this.s.canControl ? cTexto : Draw.alpha(cTexto, 0.35f));
        this.volX0 = rx + 48;
        this.volX1 = x + w - 12;
        this.volY = my;
        boolean noVolume = this.dentro(this.s.mouseX, this.s.mouseY, this.volX0 - 4, my - 6, this.volX1 + 4, my + 7);
        this.m.barrinha(g, this.volX0, my, this.volX1 - this.volX0, mudo ? 0.0f : (float)this.s.volume() / 100.0f, this.s.canControl, noVolume || this.arrastandoVolume);
    }

    private void busca(GuiGraphics g, Font font, long agora) {
        int x = 360;
        int y = 39;
        int w = 124;
        this.m.campo(g, x, y, w, 13, this.s.field.m_93696_());
        String texto = this.s.field.m_94155_().strip();
        if (this.s.importBusy() || this.s.searchBusy()) {
            int vez = (int)(agora / 120L % 3L);
            for (int i = 0; i < 3; ++i) {
                g.m_280509_(x + 4 + i * 3, y + 6, x + 6 + i * 3, y + 8, i == vez ? this.m.realce : this.m.apagado);
            }
        } else if (!texto.isEmpty() && PlayerScreen.looksLikeUrl(texto)) {
            Mesa.disco(g, x + 8, y + 6, 3, 0xFF000000 | UiTheme.brandColor(MusicSource.detect(texto)) & 0xFFFFFF);
        } else {
            Mesa.glifo(g, Glifo.BUSCA, x + 4, y + 2, this.m.fraco);
        }
        this.campoDeTexto(g, this.s.field, this.campoX, this.campoY, this.campoW, PeleComputador.t(this.s.pendrive() ? "campo_pendrive" : "campo", new Object[0]), this.m.texto, this.m.apagado);
        this.m.botaoGlifo(g, "paste", Glifo.COLAR, x + w - 12, y + 2, this.s::pasteClipboard, (Component)Component.m_237115_((String)"cinebloco.gui.paste"), !this.s.fita(), false, this.m.fraco);
        boolean edit = this.s.canEditQueue();
        boolean podeTocar = !this.s.fita() && (edit || !texto.isEmpty() && !PlayerScreen.looksLikeUrl(texto));
        int bx = x + w + 3;
        float a1 = this.m.zona("bar_play", bx, y, bx + 15, y + 13, () -> this.s.submit(1), (Component)Component.m_237115_((String)"cinebloco.pc.tocar_dica"), podeTocar);
        Mesa.redondo(g, bx, y, 15, 13, 3, podeTocar ? Draw.mix(this.m.realce, -1, 0.14f * a1) : this.m.trilho);
        Mesa.glifo(g, Glifo.PLAY, bx + 4, y + 2, podeTocar ? -1 : this.m.apagado);
        float a2 = this.m.zona("bar_queue", bx + 17, y, bx + 32, y + 13, () -> this.s.submit(2), (Component)Component.m_237115_((String)"cinebloco.pc.fila_dica"), edit);
        Mesa.caixa(g, bx + 17, y, 15, 13, 3, Draw.mix(this.m.botao, this.m.realce, 0.1f * a2), this.m.campoBorda);
        Mesa.glifo(g, Glifo.MAIS, bx + 20, y + 2, edit ? this.m.texto : this.m.apagado);
    }

    private void dock(GuiGraphics g, Font font) {
        ArrayList<Mesa.NoDock> itens = new ArrayList<Mesa.NoDock>();
        boolean ligado = this.s.be.isOn();
        itens.add(new Mesa.NoDock("player", "player", PeleComputador.t("player", new Object[0]), () -> this.s.list.showQueue(), true, true));
        itens.add(new Mesa.NoDock("ajustes", "ajustes", PeleComputador.t("ajustes", new Object[0]), this.s::openSettings, false, true));
        itens.add(new Mesa.NoDock("area", "area_som", Component.m_237115_((String)"cinebloco.zone.title").getString(), this.s::openZone, false, true));
        if (this.s.be.hasPendrive()) {
            itens.add(new Mesa.NoDock("pendrive", "pendrive", UsbMenu.nameOf(this.s.be), this::pendrive, this.s.pendrive(), this.s.canControl));
        }
        itens.add(new Mesa.NoDock("energia", "energia", Component.m_237115_((String)(ligado ? "cinebloco.player.power_off" : "cinebloco.player.power_on")).getString(), () -> this.s.send(ControlAction.POWER, 0L), false, this.s.canControl));
        this.m.dock(g, font, itens);
    }

    @Override
    int alturaDaLinha() {
        return 22;
    }

    @Override
    int abas(GuiGraphics g, PlayerList lista, int x, int y, int w) {
        Font font = this.font();
        List<PlayerList.Tab> abas = lista.tabs();
        int n = abas.size();
        int larg = 158;
        Mesa.redondo(g, x, y, larg, 12, 3, this.m.escuro ? -14934751 : -2105115);
        int total = 0;
        for (PlayerList.Tab aba : abas) {
            total += font.m_92895_(lista.nomeDaAba(aba)) + 10;
        }
        boolean curtas = total > larg;
        int[] ws = new int[n];
        int sobra = larg;
        for (int i = 0; i < n; ++i) {
            boolean esta = abas.get(i) == lista.tab();
            int n2 = ws[i] = curtas && !esta ? 17 : -1;
            if (ws[i] <= 0) continue;
            sobra -= ws[i];
        }
        int livres = 0;
        for (int v : ws) {
            if (v >= 0) continue;
            ++livres;
        }
        int tx = x;
        for (int i = 0; i < n; ++i) {
            boolean esta;
            PlayerList.Tab aba = abas.get(i);
            boolean bl = esta = aba == lista.tab();
            int tw = ws[i] > 0 ? ws[i] : (i == n - 1 ? x + larg - tx : sobra / Math.max(1, livres));
            String nome = lista.nomeDaAba(aba);
            float a = this.m.zona("tab_" + aba, tx, y, tx + tw, y + 12, () -> lista.switchTo(aba), (Component)(ws[i] > 0 ? Component.m_237113_((String)nome) : null), true);
            if (esta) {
                Mesa.redondo(g, tx + 1, y + 1, tw - 2, 10, 2, this.m.realce);
            } else if (a > 0.01f) {
                Mesa.redondo(g, tx + 1, y + 1, tw - 2, 10, 2, Draw.alpha(this.m.escuro ? -1 : -16777216, 0.08f * a));
            }
            if (ws[i] > 0) {
                Mesa.glifo(g, switch (aba) {
                    default -> throw new IncompatibleClassChangeError();
                    case PlayerList.Tab.SEARCH -> Glifo.BUSCA;
                    case PlayerList.Tab.QUEUE -> Glifo.FILA;
                    case PlayerList.Tab.HISTORY -> Glifo.RELOGIO;
                    case PlayerList.Tab.FAVORITES -> Glifo.CORACAO;
                }, tx + 4, y + 1, this.m.fraco);
            } else {
                Mesa.centro(g, font, Mesa.cortar(font, nome, tw - 4), tx + tw / 2, y + 2, esta ? this.m.sobreRealce : this.m.texto);
            }
            tx += tw;
        }
        return y + 15;
    }

    @Override
    void linha(GuiGraphics g, PlayerList lista, PlayerList.Linha l, int i, int x, float yy, int w, boolean atual, boolean levantada, boolean mouse) {
        ImageCache.Entry e;
        Font font = this.font();
        int y = Math.round(yy);
        if (levantada) {
            Mesa.sombra(g, x, y, w, 21);
            Mesa.caixa(g, x, y, w, 21, 3, this.m.grupo, this.m.campoBorda);
        } else if (atual) {
            Mesa.redondo(g, x, y, w, 21, 3, Draw.alpha(this.m.realce, this.m.escuro ? 0.3f : 0.16f));
        } else if (mouse) {
            Mesa.redondo(g, x, y, w, 21, 3, this.m.linhaMouse);
        }
        int tx = x + 3;
        int ty = y + 3;
        ImageCache.Entry entry = e = l.thumb().isEmpty() ? null : this.s.covers.get(l.thumb(), 96);
        if (e != null && e.status() == ImageCache.Status.READY) {
            float[] uv = Draw.coverUv(e.width(), e.height(), 27.0f, 15.0f);
            Draw.texRound(g, e.texture(), tx, ty, 27.0f, 15.0f, 0.0f, uv[0], uv[1], uv[2], uv[3], -1);
        } else {
            Mesa.redondo(g, tx, ty, 27, 15, 2, 0xFF000000 | UiTheme.brandColor(l.src()) & 0xFFFFFF);
            Mesa.glifo(g, l.collection() ? Glifo.FILA : Glifo.PLAY, tx + 9 + (l.collection() ? 0 : 1), ty + 3, -1);
        }
        if (atual) {
            g.m_280509_(tx, ty, tx + 27, ty + 15, -1728053248);
            for (int k = 0; k < 3; ++k) {
                int alto = this.s.playing() ? 3 + (int)Math.round(3.5 + 3.5 * Math.sin((double)System.currentTimeMillis() / 140.0 + (double)k * 2.1)) : 3;
                g.m_280509_(tx + 9 + k * 4, ty + 12 - alto, tx + 11 + k * 4, ty + 12, -1);
            }
        }
        int direita = x + w - 4;
        List<PlayerList.Acao> acoes = lista.acoes(l, i, mouse);
        if (!acoes.isEmpty()) {
            for (PlayerList.Acao a : acoes) {
                boolean em;
                direita -= 13;
                Glifo gl = switch (a.tipo()) {
                    default -> throw new IncompatibleClassChangeError();
                    case PlayerList.Acao.Tipo.REMOVER, PlayerList.Acao.Tipo.ESQUECER -> Glifo.FECHAR;
                    case PlayerList.Acao.Tipo.GUARDAR -> Glifo.MAIS;
                    case PlayerList.Acao.Tipo.FAVORITO -> Glifo.CORACAO;
                };
                boolean fav = a.tipo() == PlayerList.Acao.Tipo.FAVORITO && a.ligada();
                boolean bl = em = a.pode() && this.dentro(this.s.mouseX, this.s.mouseY, direita - 2, y + 4, direita + 11, y + 17);
                if (em) {
                    Mesa.redondo(g, direita - 2, y + 4, 13, 13, 3, Draw.alpha(this.m.escuro ? -1 : -16777216, 0.1f));
                }
                Mesa.glifo(g, gl, direita, y + 6, fav ? -45203 : (!a.pode() ? this.m.apagado : (em ? this.m.texto : this.m.fraco)));
                this.s.zone(a.id(), direita - 2, y + 4, 13.0f, 13.0f, a.acao(), a.dica(), a.pode());
            }
            direita -= 4;
        } else {
            String meta = l.collection() ? "" : l.meta();
            Mesa.direita(g, font, meta, direita, y + 7, this.m.fraco);
            direita -= font.m_92895_(meta) + (meta.isEmpty() ? 0 : 5);
        }
        String nome = l.collection() ? l.title() + " (" + l.count() + ")" : l.title();
        int nx = x + 34;
        Mesa.texto(g, font, Mesa.cortar(font, nome, direita - nx), nx, y + 2, this.m.texto);
        String sub = l.sub().isEmpty() ? l.src().label : l.sub();
        Mesa.texto(g, font, Mesa.cortar(font, sub, direita - nx), nx, y + 11, this.m.fraco);
    }

    @Override
    void listaVazia(GuiGraphics g, PlayerList lista, int x, int y, int w, int h) {
        Font font = this.font();
        String chave = switch (lista.tab()) {
            default -> throw new IncompatibleClassChangeError();
            case PlayerList.Tab.QUEUE -> "cinebloco.player.queue_empty";
            case PlayerList.Tab.HISTORY -> "cinebloco.player.history_empty";
            case PlayerList.Tab.FAVORITES -> "cinebloco.player.fav_empty";
            case PlayerList.Tab.SEARCH -> this.s.searchBusy() ? "cinebloco.retro.procurando" : "cinebloco.player.search_empty";
        };
        String a = this.s.searchError != null && lista.tab() == PlayerList.Tab.SEARCH && !this.s.searchBusy() ? this.s.searchError : Component.m_237115_((String)chave).getString();
        int cx = x + w / 2;
        int ly = y + h / 2 - 22;
        Mesa.glifo(g, switch (lista.tab()) {
            default -> throw new IncompatibleClassChangeError();
            case PlayerList.Tab.QUEUE -> Glifo.FILA;
            case PlayerList.Tab.HISTORY -> Glifo.RELOGIO;
            case PlayerList.Tab.FAVORITES -> Glifo.CORACAO;
            case PlayerList.Tab.SEARCH -> Glifo.BUSCA;
        }, cx - 4, ly, this.m.apagado);
        ly += 14;
        for (FormattedCharSequence linha : font.m_92923_((FormattedText)Component.m_237113_((String)a), w - 10)) {
            g.m_280649_(font, linha, cx - font.m_92724_(linha) / 2, ly, this.m.fraco, false);
            ly += 10;
        }
        if (lista.tab() == PlayerList.Tab.QUEUE && this.s.canEditQueue()) {
            for (FormattedCharSequence linha : font.m_92923_((FormattedText)Component.m_237113_((String)PeleComputador.t("fila_vazia_dica", new Object[0])), w - 10)) {
                g.m_280649_(font, linha, cx - font.m_92724_(linha) / 2, ly + 3, this.m.apagado, false);
                ly += 10;
            }
        }
    }

    @Override
    void rolagem(GuiGraphics g, int x, int y, int w, int h, float parte, float onde) {
        int alto = Math.max(14, Math.round((float)h * Math.min(1.0f, parte)));
        Mesa.redondo(g, x + w + 3, y + Math.round((float)(h - alto) * onde), 3, alto, 1, this.m.apagado);
    }

    @Override
    void limpar(GuiGraphics g, PlayerList lista, int x, float yy, int w) {
        int y = Math.round(yy);
        boolean armado = lista.limparArmado();
        String texto = PeleComputador.t(armado ? "certeza" : (lista.tab() == PlayerList.Tab.HISTORY ? "limpar_historico" : "limpar_fila"), new Object[0]);
        int tw = this.font().m_92895_(texto) + 14;
        this.m.botao(g, this.font(), "l_clear", x + (w - tw) / 2, y + 4, tw, texto, armado ? 2 : 0, lista::limpar, null, true);
    }

    @Override
    void porCima(GuiGraphics g) {
        CbScreen.Zone z;
        String id;
        Font font = this.font();
        if (this.telaCheia) {
            this.s.list.areaDoCartao(false, 0.0f, 0.0f, 0.0f, 0.0f);
        } else {
            this.cartao(g, font);
            if (this.menuAberto) {
                ArrayList<Mesa.ItemDeMenu> itens = new ArrayList<Mesa.ItemDeMenu>();
                boolean ligado = this.s.be.isOn();
                itens.add(new Mesa.ItemDeMenu(PeleComputador.t("menu.ajustes", new Object[0]), this.s::openSettings, true));
                itens.add(new Mesa.ItemDeMenu(PeleComputador.t("menu.area", new Object[0]), this.s::openZone, true));
                itens.add(new Mesa.ItemDeMenu(PeleComputador.t("menu.cheia", new Object[0]), () -> {
                    this.telaCheia = true;
                }, true));
                itens.add(Mesa.ItemDeMenu.fio());
                itens.add(new Mesa.ItemDeMenu(PeleComputador.t(ligado ? "menu.desligar" : "menu.ligar", new Object[0]), () -> this.s.send(ControlAction.POWER, 0L), this.s.canControl));
                itens.add(new Mesa.ItemDeMenu(PeleComputador.t("menu.sair", new Object[0]), this.s::m_7379_, true));
                this.areaDoMenu = this.m.menu(g, font, itens, () -> {
                    this.menuAberto = false;
                });
            }
        }
        long agora = System.currentTimeMillis();
        if (this.s.toast != null) {
            if (agora - this.s.toastAt > 3200L) {
                this.s.toast = null;
            } else {
                this.m.aviso(g, font, this.s.toast, this.s.toastOk, agora - this.s.toastAt);
            }
        }
        String string = id = (z = this.s.zoneAt(this.s.mouseX, this.s.mouseY)) == null ? "" : z.id();
        if (!id.equals(this.dicaDe)) {
            this.dicaDe = id;
            this.dicaDesde = agora;
        }
        if (z != null && z.tip() != null && agora - this.dicaDesde >= 450L) {
            this.m.dica(g, font, (z.enabled() ? z.tip() : Component.m_237115_((String)this.s.denyKey(z.id()))).getString());
        }
    }

    private void cartao(GuiGraphics g, Font font) {
        boolean lendo = this.s.importBusy();
        ImportResult r = this.s.card;
        String erro = this.s.cardError;
        boolean mostra = !(!lendo && r == null && erro == null || this.s.field.m_94155_().isBlank() && !lendo);
        int x = 360;
        int y = 54;
        int w = 158;
        int h = 44;
        int cabe = w - 14;
        this.s.list.areaDoCartao(mostra, x, y, w, h);
        if (!mostra) {
            return;
        }
        this.s.zone("card_bg", x, y, w, h, () -> {}, null, true);
        Mesa.sombra(g, x, y, w, h);
        Mesa.caixa(g, x, y, w, h, 4, this.m.balao, this.m.balaoBorda);
        if (lendo) {
            Mesa.esperando(g, x + 14, y + 22, this.m.fraco);
            Mesa.texto(g, font, Mesa.cortar(font, Component.m_237110_((String)"cinebloco.player.reading", (Object[])new Object[]{MusicSource.detect((String)this.s.cardUrlPending()).label}).getString(), cabe - 22), x + 28, y + 18, this.m.texto);
            return;
        }
        if (erro != null) {
            int ly = y + 5;
            for (FormattedCharSequence linha : font.m_92923_((FormattedText)Component.m_237110_((String)"cinebloco.player.import_failed", (Object[])new Object[]{erro}), cabe - 12)) {
                if (ly > y + h - 12) break;
                g.m_280649_(font, linha, x + 7, ly, this.m.perigo, false);
                ly += 10;
            }
            this.m.botaoGlifo(g, "card_close", Glifo.FECHAR, x + w - 13, y + 4, () -> this.s.field.m_94144_(""), null, true, false, this.m.fraco);
            return;
        }
        Mesa.negrito(g, font, Mesa.cortarNegrito(font, r.title(), cabe), x + 7, y + 5, this.m.texto);
        Object sub = r.subtitle();
        if (r.collection()) {
            String n = Component.m_237110_((String)"cinebloco.player.tracks", (Object[])new Object[]{Math.max(r.total(), r.items().size())}).getString();
            sub = ((String)sub).isEmpty() ? n : (String)sub + " \u00b7 " + n;
        } else if (!r.items().isEmpty() && r.items().get(0).hintMs() > 0L) {
            sub = (String)sub + " \u00b7 " + PlayerScreen.fmt(r.items().get(0).hintMs());
        }
        Mesa.texto(g, font, Mesa.cortar(font, (String)sub, cabe), x + 7, y + 15, this.m.fraco);
        boolean edit = this.s.canEditQueue();
        String tocar = PeleComputador.t("tocar", new Object[0]);
        String guardar = PeleComputador.t("guardar", new Object[0]);
        int bw = font.m_92895_(tocar) + 14;
        this.m.botao(g, font, "card_play", x + 7, y + 28, bw, tocar, 1, () -> this.s.submitCard(1), null, edit);
        this.m.botao(g, font, "card_queue", x + 7 + bw + 4, y + 28, font.m_92895_(guardar) + 14, guardar, 0, () -> this.s.submitCard(2), null, edit);
    }

    private void volume(int v) {
        this.s.setVolume(v);
        this.volumeEm = System.currentTimeMillis();
    }

    @Override
    boolean mouseClicked(double mx, double my, int botao) {
        boolean noVideo;
        boolean mostra;
        if (this.menuAberto && !this.dentro(mx, my, this.areaDoMenu[0], this.areaDoMenu[1], this.areaDoMenu[2], this.areaDoMenu[3]) && !this.dentro(mx, my, 10, 6, 24, 18)) {
            this.menuAberto = false;
            return true;
        }
        if (botao != 0) {
            return false;
        }
        boolean bl = mostra = !this.telaCheia || System.currentTimeMillis() - this.mouseMexeuEm < 2600L || !this.s.playing();
        if (mostra && this.s.canControl && this.dentro(mx, my, this.volX0 - 4, this.volY - 6, this.volX1 + 4, this.volY + 7)) {
            this.arrastandoVolume = true;
            this.volume(Math.round(Mesa.parteNaBarrinha(mx, this.volX0, this.volX1 - this.volX0) * 100.0f));
            Mesa.somMouse();
            return true;
        }
        boolean bl2 = noVideo = this.telaCheia ? this.dentro(mx, my, 8, 30, 532, 253) : this.dentro(mx, my, 17, 35, 345, 220);
        if (noVideo && this.s.be.isOn()) {
            long agora = System.currentTimeMillis();
            if (agora - this.cliqueNoVideoEm < 320L) {
                this.telaCheia = !this.telaCheia;
                this.cliqueNoVideoEm = 0L;
            } else {
                this.cliqueNoVideoEm = agora;
            }
        }
        return false;
    }

    @Override
    boolean mouseDragged(double mx, double my, int botao) {
        if (!this.arrastandoVolume) {
            return false;
        }
        this.volume(Math.round(Mesa.parteNaBarrinha(mx, this.volX0, this.volX1 - this.volX0) * 100.0f));
        return true;
    }

    @Override
    boolean mouseReleased(double mx, double my, int botao) {
        if (!this.arrastandoVolume) {
            return false;
        }
        this.arrastandoVolume = false;
        return true;
    }

    @Override
    boolean mouseScrolled(double mx, double my, double delta) {
        boolean noVolume;
        boolean ctl = this.s.canControlPlayback();
        if (this.dentro(mx, my, this.tempoX0 - 6, this.volY - 26, this.tempoX1 + 6, this.volY - 12) && this.s.rt.durationMs() > 0L) {
            if (ctl) {
                this.s.send(ControlAction.SKIP, delta > 0.0 ? 5000L : -5000L);
            }
            return true;
        }
        boolean noVideo = this.telaCheia ? this.dentro(mx, my, 8, 6, 532, 301) : this.dentro(mx, my, 17, 35, 345, 220);
        boolean bl = noVolume = this.dentro(mx, my, this.volX0 - 20, this.volY - 7, this.volX1 + 4, this.volY + 8) || this.dentro(mx, my, 472, 6, 502, 18);
        if (noVideo || noVolume) {
            if (this.s.canControl) {
                this.volume(this.s.volume() + (delta > 0.0 ? 5 : -5));
            }
            return true;
        }
        return false;
    }

    @Override
    boolean tecla(int tecla, int mods) {
        if (tecla == 256 && (this.menuAberto || this.telaCheia)) {
            if (this.menuAberto) {
                this.menuAberto = false;
            } else {
                this.telaCheia = false;
            }
            return true;
        }
        if (tecla == 70 || tecla == 300) {
            this.telaCheia = !this.telaCheia;
            return true;
        }
        if (tecla == 265 || tecla == 264) {
            this.volumeEm = System.currentTimeMillis();
        }
        return false;
    }

    @Override
    void clique(@Nullable String zona) {
        Mesa.somMouse();
    }

    @Override
    void digitou() {
        this.telaCheia = false;
        Mesa.somTecla();
    }
}

