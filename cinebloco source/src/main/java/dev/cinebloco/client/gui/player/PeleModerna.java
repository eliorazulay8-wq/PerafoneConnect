/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  javax.annotation.Nullable
 *  net.minecraft.client.Minecraft
 *  net.minecraft.client.gui.Font
 *  net.minecraft.client.gui.GuiGraphics
 *  net.minecraft.client.resources.sounds.SimpleSoundInstance
 *  net.minecraft.client.resources.sounds.SoundInstance
 *  net.minecraft.network.chat.Component
 *  net.minecraft.network.chat.FormattedText
 *  net.minecraft.resources.ResourceLocation
 *  net.minecraft.sounds.SoundEvent
 *  net.minecraft.util.FormattedCharSequence
 */
package dev.cinebloco.client.gui.player;

import dev.cinebloco.CineBloco;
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
import dev.cinebloco.client.gui.player.Sala;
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
import java.util.List;
import java.util.Locale;
import javax.annotation.Nullable;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.FormattedText;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.util.FormattedCharSequence;

abstract class PeleModerna
extends Pele {
    static final int BRANCO = -1;
    static final int CLARO = -2565404;
    static final int FRACO = -6644568;
    static final int APAGADO = -10592151;
    static final int TINTA = -15724262;
    private static final SoundEvent TECLA = SoundEvent.m_262824_((ResourceLocation)CineBloco.id("controle.tecla"));
    final Mesa m;
    final int realce;
    boolean arrastandoVolume;
    long agora;
    long mouseMexeuEm = System.currentTimeMillis();
    long volumeEm;
    float dt;
    private long ultimoQuadro;
    private int mouseAntesX = -1;
    private int mouseAntesY = -1;
    int tempoX0 = 100;
    int tempoX1 = 200;
    int volX0;
    int volX1;
    int volY = -100;
    int abasLarg = 140;
    private final float[] faixas = new float[16];
    private final float[] faixasVistas = new float[16];
    private String dicaDe = "";
    private String apertada = "";
    private long dicaDesde;
    private long apertadaEm;
    private long faixasEm;
    boolean volumeNaImagem = true;
    boolean comRecomendacoes = true;

    PeleModerna(PlayerScreen s, int w, int h, int realce) {
        super(s, w, h);
        this.realce = realce;
        this.m = new Mesa(s, true, realce);
    }

    static String tm(String chave, Object ... a) {
        return Component.m_237110_((String)("cinebloco.mod." + chave), (Object[])a).getString();
    }

    void comecar() {
        this.agora = System.currentTimeMillis();
        this.dt = this.ultimoQuadro == 0L ? 0.0f : Math.min(0.1f, (float)(this.agora - this.ultimoQuadro) / 1000.0f);
        this.ultimoQuadro = this.agora;
        if (this.s.mouseX != this.mouseAntesX || this.s.mouseY != this.mouseAntesY) {
            this.mouseMexeuEm = this.agora;
        }
        this.mouseAntesX = this.s.mouseX;
        this.mouseAntesY = this.s.mouseY;
        if (!this.arrastandoVolume) {
            this.volY = -100;
        }
    }

    boolean mouseParado() {
        return this.agora - this.mouseMexeuEm >= 2600L;
    }

    @Override
    int corDoCampo() {
        return -1;
    }

    @Override
    float parteDoTempo(double mx) {
        return Mesa.parteNaBarrinha(mx, this.tempoX0, this.tempoX1 - this.tempoX0);
    }

    static void painel(GuiGraphics g, int x, int y, int w, int h, float forca) {
        Sala.painel(g, x, y, w, h, forca);
    }

    float redonda(GuiGraphics g, String id, int cx, int cy, int r, Glifo gl, Runnable acao, @Nullable Component dica, boolean pode, boolean ligada, int fundo) {
        float a = this.m.zona(id, cx - r, cy - r, cx + r + 1, cy + r + 1, acao, dica, pode);
        Mesa.disco(g, cx, cy, r, ligada ? Draw.mix(this.realce, -1, 0.14f * a) : Draw.mix(fundo, -1, 0.14f * a));
        Mesa.glifo(g, gl, cx - 4, cy - 4, !pode ? -10592151 : (ligada ? -15724262 : Draw.mix(-2565404, -1, a)));
        return a;
    }

    static void som() {
        Minecraft.m_91087_().m_91106_().m_120367_((SoundInstance)SimpleSoundInstance.m_119755_((SoundEvent)TECLA, (float)1.0f, (float)0.45f));
    }

    @Override
    void clique(@Nullable String zona) {
        if (zona != null && (zona.startsWith("painel_") || zona.equals("card_bg"))) {
            return;
        }
        this.apertada = zona == null ? "" : zona;
        this.apertadaEm = System.currentTimeMillis();
        PeleModerna.som();
    }

    boolean afundada(String id) {
        return id.equals(this.apertada) && this.agora - this.apertadaEm < 150L;
    }

    boolean video(GuiGraphics g, float x, float y, float w, float h, float brilho) {
        ScreenRuntime.Content content = this.s.be.isOn() ? this.s.rt.content() : null;
        ScreenRuntime.Status st = this.s.rt.status();
        if (content == null || st == ScreenRuntime.Status.ERROR || st == ScreenRuntime.Status.BLOCKED || st == ScreenRuntime.Status.NO_VLC) {
            return false;
        }
        float ta = (float)content.width() / (float)Math.max(1, content.height());
        float bw = w;
        float bh = w / ta;
        if (bh > h) {
            bh = h;
            bw = h * ta;
        }
        int b = Math.round(255.0f * Math.max(0.05f, Math.min(1.0f, brilho)));
        Draw.texRound(g, content.texture(), x + (w - bw) / 2.0f, y + (h - bh) / 2.0f, bw, bh, 0.0f, 0.0f, 0.0f, 1.0f, 1.0f, 0xFF000000 | b << 16 | b << 8 | b);
        return true;
    }

    void semVideo(GuiGraphics g, Font font, int cx, int livre, int y0, int y1, @Nullable MediaItem cur) {
        block7: {
            int cy;
            boolean falha;
            ScreenRuntime.Status st;
            block9: {
                block8: {
                    st = this.s.rt.status();
                    falha = st == ScreenRuntime.Status.ERROR || st == ScreenRuntime.Status.BLOCKED || st == ScreenRuntime.Status.NO_VLC;
                    boolean tocando = st == ScreenRuntime.Status.PLAYING || st == ScreenRuntime.Status.PAUSED;
                    cy = (y0 + y1) / 2;
                    if (!tocando || cur == null) break block8;
                    this.capa(g, cx, y0 + 6, y1 - 4, cur);
                    break block7;
                }
                if (st != ScreenRuntime.Status.LOADING) break block9;
                Mesa.esperando(g, cx, cy - 6, -1);
                float baixou = this.s.rt.downloadProgress();
                if (!(baixou >= 0.0f)) break block7;
                Mesa.centro(g, font, Math.round(baixou * 100.0f) + "%", cx, cy + 10, -2565404);
                break block7;
            }
            if (falha) {
                Mesa.glifo(g, Glifo.AVISO, cx - 4, cy - 24, -14249);
                String msg = st == ScreenRuntime.Status.NO_VLC ? Component.m_237115_((String)VlcEngine.hintKey()).getString() : (st == ScreenRuntime.Status.BLOCKED ? Component.m_237115_((String)"cinebloco.status.blocked").getString() : this.s.rt.message());
                int ly = cy - 10;
                for (FormattedCharSequence linha : font.m_92923_((FormattedText)Component.m_237113_((String)msg), livre - 40)) {
                    if (ly <= y1 - 12) {
                        g.m_280649_(font, linha, cx - font.m_92724_(linha) / 2, ly, -2565404, false);
                        ly += 10;
                        continue;
                    }
                    break;
                }
            } else if (!(st != ScreenRuntime.Status.OFF_AIR && this.s.canEditQueue() && this.comRecomendacoes && this.recomendacoes(g, font, cx - livre / 2 + 8, y0 + 4, livre - 16, y1 - y0 - 8))) {
                boolean foraDoAr = st == ScreenRuntime.Status.OFF_AIR;
                g.m_280168_().m_85836_();
                g.m_280168_().m_252880_((float)cx - 10.5f, (float)(cy - 34), 0.0f);
                g.m_280168_().m_85841_(3.0f, 3.0f, 1.0f);
                Mesa.pera(g, 0, 0, Draw.alpha(this.realce, 0.9f));
                g.m_280168_().m_85849_();
                String dica = foraDoAr ? Component.m_237115_((String)"cinebloco.status.off_air").getString() : (this.s.canEditQueue() ? PeleModerna.tm("vazio", new Object[0]) : Component.m_237115_((String)"cinebloco.player.empty_title").getString());
                int ly = cy + 6;
                for (FormattedCharSequence linha : font.m_92923_((FormattedText)Component.m_237113_((String)dica), Math.max(40, livre - 20))) {
                    if (ly <= y1 - 6) {
                        g.m_280649_(font, linha, cx - font.m_92724_(linha) / 2, ly, -2565404, false);
                        ly += 10;
                        continue;
                    }
                    break;
                }
            }
        }
    }

    void capa(GuiGraphics g, int cx, int y0, int y1, MediaItem cur) {
        int lado = Math.max(24, Math.min(118, y1 - y0 - 30));
        int cx0 = cx - lado / 2;
        ImageCache.Entry e = this.s.covers.get(Covers.thumbOf(cur), 256);
        if (e != null && e.status() == ImageCache.Status.READY) {
            Mesa.redondo(g, cx0 - 1, y0 - 1, lado + 2, lado + 2, 2, -14013642);
            float[] uv = Draw.coverUv(e.width(), e.height(), lado, lado);
            Draw.texRound(g, e.texture(), cx0, y0, lado, lado, 0.0f, uv[0], uv[1], uv[2], uv[3], -1);
        } else {
            Mesa.redondo(g, cx0, y0, lado, lado, 8, -14803160);
            g.m_280168_().m_85836_();
            g.m_280168_().m_252880_((float)(cx - 18), (float)y0 + (float)lado / 2.0f - 18.0f, 0.0f);
            g.m_280168_().m_85841_(4.0f, 4.0f, 1.0f);
            Mesa.glifo(g, Glifo.MUSICA, 0, 0, -11250070);
            g.m_280168_().m_85849_();
        }
        this.barrinhasDoSom(g, cx, y1, 20);
    }

    void barrinhasDoSom(GuiGraphics g, int cx, int base, int altura) {
        this.atualizarFaixas();
        int bx = cx - 54;
        for (int i = 0; i < this.faixas.length; ++i) {
            float v = this.faixasVistas[i];
            int alto = 2 + Math.round(Math.min(1.0f, 1.25f * v / (v + 0.55f)) * (float)altura);
            Mesa.redondo(g, bx + i * 7, base - alto, 4, alto, 1, this.realce);
        }
    }

    void atualizarFaixas() {
        if (this.faixasEm == this.agora) {
            return;
        }
        this.faixasEm = this.agora;
        boolean tem = this.s.rt.spectrum(this.faixas);
        for (int i = 0; i < this.faixas.length; ++i) {
            float alvo = tem && this.s.playing() ? this.faixas[i] : 0.0f;
            int n = i;
            this.faixasVistas[n] = this.faixasVistas[n] + (alvo - this.faixasVistas[i]) * (1.0f - (float)Math.exp(-this.dt * (alvo > this.faixasVistas[i] ? 26.0f : 6.0f)));
        }
    }

    float faixa(int i) {
        return this.faixasVistas[Math.max(0, Math.min(15, i))];
    }

    boolean recomendacoes(GuiGraphics g, Font font, int x, int y, int w, int h) {
        List<Recommendations.Rec> recs = Recommendations.get();
        boolean buscando = Recommendations.loading();
        if (!(!recs.isEmpty() || buscando && Recommendations.hasSeeds())) {
            return false;
        }
        int cols = 3;
        int vao = 8;
        int linhas = h >= 150 ? 2 : 1;
        int cw = Math.min(Math.min(81, (w - vao * (cols - 1)) / cols), ((h - 16) / linhas - 28) * 16 / 9);
        int th = cw * 9 / 16;
        int ch = th + 22;
        int larg = cols * cw + vao * (cols - 1);
        int gx = x + (w - larg) / 2;
        Mesa.negrito(g, font, Component.m_237115_((String)"cinebloco.player.recs_title").getString(), gx, y, -1);
        if (buscando) {
            Mesa.esperando(g, gx + larg - 24, y + 4, -1);
        }
        this.m.botaoGlifo(g, "recs_refresh", Glifo.VIRAR, gx + larg - 10, y - 1, Recommendations::refresh, (Component)Component.m_237115_((String)"cinebloco.player.recs_refresh"), !buscando, false, -2565404);
        int n = Math.min(cols * linhas, recs.isEmpty() ? cols * linhas : recs.size());
        for (int i = 0; i < n; ++i) {
            ImageCache.Entry e;
            int rx = gx + i % cols * (cw + vao);
            int ry = y + 16 + i / cols * (ch + 6);
            if (i >= recs.size()) {
                g.m_280509_(rx, ry, rx + cw, ry + th, -15066334);
                g.m_280509_(rx, ry + th + 4, rx + cw * 3 / 4, ry + th + 10, -15066334);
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
                g.m_280509_(rx, ry, rx + cw, ry + th, -15066334);
                Mesa.glifo(g, Glifo.PLAY, rx + cw / 2 - 4, ry + th / 2 - 4, -11908004);
            }
            if (rec.durationMs() > 0L) {
                String d = PlayerScreen.fmt(rec.durationMs());
                g.m_280509_(rx + cw - font.m_92895_(d) - 5, ry + th - 11, rx + cw - 1, ry + th - 1, -654311424);
                Mesa.direita(g, font, d, rx + cw - 3, ry + th - 10, -1);
            }
            Mesa.texto(g, font, Mesa.cortar(font, rec.title(), cw), rx, ry + th + 3, -1);
            Mesa.texto(g, font, Mesa.cortar(font, rec.channel(), cw), rx, ry + th + 12, -6644568);
            this.s.zone("rec_" + i, rx - 2, ry - 2, cw + 4, ch + 2, () -> this.s.playNow(List.of(rec.toItem()), false), (Component)Component.m_237110_((String)"cinebloco.player.recs_play", (Object[])new Object[]{rec.title()}), edit);
            if (!(a > 0.01f)) continue;
            Mesa.redondo(g, rx + cw - 14, ry + 2, 12, 12, 3, Draw.alpha(-15724268, 0.9f * a));
            this.m.botaoGlifo(g, "rec_" + i + "_add", Glifo.MAIS, rx + cw - 13, ry + 3, () -> this.s.enqueue(List.of(rec.toItem())), (Component)Component.m_237115_((String)"cinebloco.player.recs_add"), edit, false, -1);
        }
        return true;
    }

    void porCimaDaImagem(GuiGraphics g, Font font, int x, int y, int w, int h, int cx, int cy, boolean discoComMouse) {
        float a;
        boolean tocando;
        ScreenRuntime.Status st = this.s.rt.status();
        boolean bl = tocando = st == ScreenRuntime.Status.PLAYING || st == ScreenRuntime.Status.PAUSED;
        if (tocando || st == ScreenRuntime.Status.STANDBY) {
            float f;
            this.s.zone("pv_toggle", x, y, w, h, this.s::togglePlay, null, this.s.canControlPlayback() || this.s.canControl);
            boolean pausado = st == ScreenRuntime.Status.PAUSED;
            boolean em = discoComMouse && this.dentro(this.s.mouseX, this.s.mouseY, x, y, x + w, y + h);
            a = this.s.hover("pv_hover").to(em && !this.mouseParado() ? 1.0f : 0.0f);
            float f2 = f = pausado ? 1.0f : a;
            if (f > 0.01f) {
                if (pausado) {
                    g.m_280509_(x, y, x + w, y + h, Draw.alpha(-16777216, 0.3f));
                }
                Mesa.disco(g, cx, cy, 14, Draw.alpha(-16777216, 0.45f * f));
                Mesa.disco(g, cx, cy, 12, Draw.alpha(-1, 0.92f * f));
                Mesa.glifo(g, this.s.playing() ? Glifo.PAUSA : Glifo.PLAY, cx - 4 + (this.s.playing() ? 0 : 1), cy - 4, Draw.alpha(-15724268, f));
            }
        }
        if (this.s.rt.durationMs() == 0L && st == ScreenRuntime.Status.PLAYING) {
            String vivo = Component.m_237115_((String)"cinebloco.player.live").getString();
            int lw = font.m_92895_(vivo) + 16;
            Mesa.redondo(g, x + 8, y + 8, lw, 12, 4, -1756117);
            if (this.agora / 500L % 2L == 0L) {
                Mesa.disco(g, x + 15, y + 14, 2, -1);
            }
            Mesa.texto(g, font, vivo, x + 22, y + 10, -1);
        }
        long desde = this.agora - this.volumeEm;
        if (this.volumeNaImagem && desde < 1400L) {
            a = desde < 1100L ? 1.0f : 1.0f - (float)(desde - 1100L) / 300.0f;
            int v = this.s.deviceMuted() ? 0 : this.s.volume();
            int ox = cx - 50;
            int oy = y + h - 30;
            Mesa.redondo(g, ox, oy, 100, 15, 6, Draw.alpha(-15724268, 0.86f * a));
            Mesa.glifo(g, v == 0 ? Glifo.MUDO : Glifo.VOLUME, ox + 6, oy + 3, Draw.alpha(-1, a));
            Mesa.redondo(g, ox + 20, oy + 6, 72, 3, 1, Draw.alpha(-1, 0.25f * a));
            Mesa.redondo(g, ox + 20, oy + 6, Math.round((float)(72 * v) / 100.0f), 3, 1, Draw.alpha(this.realce, a));
        }
    }

    void nomeEFonte(GuiGraphics g, Font font, int x, int y, boolean vivo) {
        float a;
        if (this.s.renaming && this.s.nameField != null) {
            Mesa.caixa(g, x - 3, y - 3, 122, 13, 3, -435154408, this.realce);
            this.s.nameField.m_252865_(x + 1);
            this.s.nameField.m_253211_(y);
            this.s.nameField.m_93674_(114);
            this.campoDeTexto(g, this.s.nameField, x + 1, y, 114, "", -1, -10592151);
            return;
        }
        String nome = Mesa.cortarNegrito(font, this.s.be.displayName().getString(), 110);
        int nw = Mesa.larguraNegrito(font, nome);
        float f = this.s.canEdit && vivo ? this.m.zona("rename", x - 3, y - 3, x + nw + 3, y + 10, this.s::startRename, (Component)Component.m_237115_((String)"cinebloco.player.rename"), true) : (a = 0.0f);
        if (a > 0.01f) {
            Mesa.redondo(g, x - 3, y - 3, nw + 6, 13, 3, Draw.alpha(this.realce, 0.3f * a));
        }
        Mesa.negrito(g, font, nome, x, y, -1);
        x += nw + 12;
        ScreenBlockEntity be = this.s.be;
        if (be.source() == ScreenBlockEntity.Source.CHANNEL) {
            Channel c = this.s.channel();
            String canal = Mesa.cortar(font, c == null ? Component.m_237115_((String)"cinebloco.gui.source.channel_missing").getString() : c.name, 90);
            Mesa.glifo(g, Glifo.TRANSMITIR, x, y - 1, this.realce);
            Mesa.texto(g, font, canal, x + 12, y, -2565404);
            int fx = x + 16 + font.m_92895_(canal);
            if (vivo) {
                this.m.botaoGlifo(g, "zap_prev", Glifo.VOLTAR, fx, y - 1, () -> CBNetwork.sendToServer(C2SChannelOp.zap(be.m_58899_(), -1)), (Component)Component.m_237115_((String)"cinebloco.gui.zap_prev"), this.s.canControl, false, -1);
                this.m.botaoGlifo(g, "zap_next", Glifo.SEGUIR, fx + 13, y - 1, () -> CBNetwork.sendToServer(C2SChannelOp.zap(be.m_58899_(), 1)), (Component)Component.m_237115_((String)"cinebloco.gui.zap_next"), this.s.canControl, false, -1);
            }
        } else if (be.hasPendrive()) {
            float ap;
            boolean dele = this.s.pendrive();
            String pen = Mesa.cortar(font, UsbMenu.nameOf(be), 80);
            int pw = font.m_92895_(pen);
            float f2 = vivo ? this.m.zona("usb_ver", x - 2, y - 3, x + 14 + pw, y + 10, this::pendrive, (Component)Component.m_237115_((String)(dele ? "cinebloco.usb.open_usb" : "cinebloco.usb.back_to_usb")), this.s.canControl) : (ap = 0.0f);
            if (ap > 0.01f) {
                Mesa.redondo(g, x - 2, y - 3, pw + 16, 13, 3, Draw.alpha(this.realce, 0.3f * ap));
            }
            Mesa.glifo(g, Glifo.USB, x, y - 1, dele ? this.realce : -2565404);
            Mesa.texto(g, font, pen, x + 12, y, -2565404);
            if (vivo) {
                this.m.botaoGlifo(g, "usb_ejetar", Glifo.EJETAR, x + 18 + pw, y - 1, () -> CBNetwork.sendToServer(new C2STapeOp(be.m_58899_())), (Component)Component.m_237115_((String)"cinebloco.gui.eject"), this.s.canEdit, false, -1);
            }
        }
    }

    private void pendrive() {
        if (this.s.pendrive()) {
            Minecraft.m_91087_().m_91152_(UsbScreen.nova(this.s.be, this.s.permissions, this.s.viaRemote));
        } else {
            this.s.voltarAoUsb();
        }
    }

    void tempo(GuiGraphics g, Font font, int x, int y, int w, @Nullable MediaItem cur, boolean vivo) {
        float parte;
        String a;
        ScreenRuntime.Status st = this.s.rt.status();
        boolean ctl = this.s.canControlPlayback();
        long dur = this.s.rt.durationMs();
        long pos = this.s.rt.positionMs(ClientClock.serverNow());
        if (this.s.dragSeek && this.s.seekPreview >= 0.0f && dur > 0L) {
            pos = (long)(this.s.seekPreview * (float)dur);
        }
        String string = a = cur == null || dur < 0L ? "0:00" : PlayerScreen.fmt(Math.max(0L, pos));
        String b = dur > 0L ? PlayerScreen.fmt(dur) : (dur == 0L && st == ScreenRuntime.Status.PLAYING ? Component.m_237115_((String)"cinebloco.player.live").getString() : "--:--");
        Mesa.texto(g, font, a, x, y, -2565404);
        Mesa.direita(g, font, b, x + w, y, -2565404);
        this.tempoX0 = x + font.m_92895_(a) + 7;
        this.tempoX1 = x + w - font.m_92895_(b) - 7;
        float f = parte = dur > 0L ? Math.max(0.0f, Math.min(1.0f, (float)pos / (float)dur)) : 0.0f;
        if (this.s.dragSeek && this.s.seekPreview >= 0.0f) {
            parte = this.s.seekPreview;
        }
        boolean noTempo = this.dentro(this.s.mouseX, this.s.mouseY, this.tempoX0 - 3, y - 2, this.tempoX1 + 3, y + 10);
        this.m.barrinha(g, this.tempoX0, y + 4, this.tempoX1 - this.tempoX0, parte, ctl && dur > 0L, noTempo || this.s.dragSeek);
        if (vivo) {
            this.s.zone("seekbar", this.tempoX0 - 4, y - 2, this.tempoX1 - this.tempoX0 + 8, 12.0f, () -> {}, null, ctl && dur > 0L);
        }
    }

    void oQueToca(GuiGraphics g, Font font, int x, int y, int w, @Nullable MediaItem cur, boolean umaLinha) {
        if (cur == null) {
            Mesa.texto(g, font, Component.m_237115_((String)"cinebloco.player.empty_title").getString(), x, y + (umaLinha ? 0 : 5), -6644568);
            return;
        }
        String[] p = this.s.splitTitle(cur);
        Mesa.negrito(g, font, Mesa.cortarNegrito(font, p[0], w), x, y, -1);
        if (umaLinha) {
            return;
        }
        Object sub = p[1];
        MediaProgram prog = this.s.rt.program();
        if (prog != null && prog.size() > 1 && !this.s.fita()) {
            String onde = prog.index() + 1 + "/" + prog.size();
            sub = ((String)sub).isEmpty() ? onde : (String)sub + " \u00b7 " + onde;
        }
        Mesa.texto(g, font, Mesa.cortar(font, (String)sub, w), x, y + 10, -6644568);
    }

    void volume(GuiGraphics g, int x0, int x1, int cy, boolean vivo) {
        boolean mudo;
        boolean bl = mudo = this.s.deviceMuted() || this.s.volume() == 0;
        if (vivo) {
            this.m.botaoGlifo(g, "mute", mudo ? Glifo.MUDO : Glifo.VOLUME, x0, cy - 4, () -> this.s.send(ControlAction.MUTE, 0L), (Component)Component.m_237115_((String)"cinebloco.gui.mute"), this.s.canControl, false, -1);
        } else {
            Mesa.glifo(g, mudo ? Glifo.MUDO : Glifo.VOLUME, x0, cy - 4, -1);
        }
        this.volX0 = x0 + 15;
        this.volX1 = x1;
        this.volY = vivo ? cy : -100;
        boolean noVolume = this.dentro(this.s.mouseX, this.s.mouseY, this.volX0 - 4, cy - 6, this.volX1 + 4, cy + 7);
        this.m.barrinha(g, this.volX0, cy, this.volX1 - this.volX0, mudo ? 0.0f : (float)this.s.volume() / 100.0f, this.s.canControl, noVolume || this.arrastandoVolume);
    }

    void modos(GuiGraphics g, int x, int cy) {
        MediaProgram prog = this.s.rt.program();
        boolean mistura = prog != null && prog.shuffle();
        RepeatMode rep = prog != null ? prog.repeat() : RepeatMode.TODOS;
        boolean varias = !this.s.fita() && this.s.queue.size() > 1;
        boolean pode = this.s.canEditQueue();
        this.m.botaoGlifo(g, "shuffle", Glifo.ALEATORIO, x, cy - 4, () -> this.s.send(ControlAction.SHUFFLE, 0L), (Component)Component.m_237115_((String)(mistura ? "cinebloco.player.shuffle_on" : "cinebloco.player.shuffle_off")), pode && varias, mistura, -1);
        this.m.botaoGlifo(g, "repeat", Glifo.REPETIR, x + 16, cy - 4, () -> this.s.send(ControlAction.REPEAT, 0L), (Component)Component.m_237115_((String)("cinebloco.player.repeat_" + rep.name().toLowerCase(Locale.ROOT))), pode && !this.s.fita(), rep != RepeatMode.NENHUM, -1);
        if (rep == RepeatMode.UM) {
            Mesa.disco(g, x + 26, cy - 4, 2, this.realce);
            g.m_280509_(x + 26, cy - 6, x + 27, cy - 2, -1);
        }
    }

    void fundoDoPainel(int x, int y, int w, int h, int cx0, int cy0, int cx1, int cy1) {
        int lx0 = this.s.listX;
        int lx1 = this.s.listX + this.s.listW;
        int ly0 = Math.max(cy1, this.s.listY + 15);
        int ly1 = Math.min(y + h, this.s.listY + this.s.listH);
        this.vao("painel_cima", x, y, w, cy0 - y);
        this.vao("painel_esq", x, cy0, cx0 - x, cy1 - cy0);
        this.vao("painel_dir", cx1, cy0, x + w - cx1, cy1 - cy0);
        this.vao("painel_abas", x, cy1, w, ly0 - cy1);
        this.vao("painel_lista_esq", x, ly0, lx0 - x, ly1 - ly0);
        this.vao("painel_lista_dir", lx1, ly0, x + w - lx1, ly1 - ly0);
        this.vao("painel_baixo", x, ly1, w, y + h - ly1);
    }

    private void vao(String id, int x, int y, int w, int h) {
        if (w > 0 && h > 0) {
            this.s.zone(id, x, y, w, h, () -> {}, null, true);
        }
    }

    void campo(GuiGraphics g, Font font, int x, int y, int w, boolean vivo) {
        int fw = w - 36;
        boolean foco = this.s.field.m_93696_();
        Mesa.caixa(g, x, y, fw, 13, 5, foco ? -267382248 : -804253160, foco ? this.realce : 0x50FFFFFF);
        String texto = this.s.field.m_94155_().strip();
        if (this.s.importBusy() || this.s.searchBusy()) {
            int vez = (int)(this.agora / 120L % 3L);
            for (int i = 0; i < 3; ++i) {
                g.m_280509_(x + 4 + i * 3, y + 6, x + 6 + i * 3, y + 8, i == vez ? this.realce : -10592151);
            }
        } else if (!texto.isEmpty() && PlayerScreen.looksLikeUrl(texto)) {
            Mesa.disco(g, x + 8, y + 6, 3, 0xFF000000 | UiTheme.brandColor(MusicSource.detect(texto)) & 0xFFFFFF);
        } else {
            Mesa.glifo(g, Glifo.BUSCA, x + 4, y + 2, -6644568);
        }
        this.campoX = x + 15;
        this.campoY = y + 3;
        this.campoW = fw - 15 - 14;
        this.campoDeTexto(g, this.s.field, this.campoX, this.campoY, this.campoW, PeleModerna.tm("campo", new Object[0]), -1, -6644568);
        boolean edit = this.s.canEditQueue();
        boolean podeTocar = !this.s.fita() && (edit || !texto.isEmpty() && !PlayerScreen.looksLikeUrl(texto));
        int bx = x + fw + 3;
        if (!vivo) {
            return;
        }
        this.m.botaoGlifo(g, "paste", Glifo.COLAR, x + fw - 12, y + 2, this.s::pasteClipboard, (Component)Component.m_237115_((String)"cinebloco.gui.paste"), !this.s.fita(), false, -2565404);
        float a1 = this.m.zona("bar_play", bx, y, bx + 15, y + 13, () -> this.s.submit(1), (Component)Component.m_237115_((String)"cinebloco.pc.tocar_dica"), podeTocar);
        Mesa.redondo(g, bx, y, 15, 13, 5, podeTocar ? Draw.mix(this.realce, -1, 0.18f * a1) : -14013645);
        Mesa.glifo(g, Glifo.PLAY, bx + 4, y + 2, podeTocar ? -15724262 : -10592151);
        float a2 = this.m.zona("bar_queue", bx + 17, y, bx + 32, y + 13, () -> this.s.submit(2), (Component)Component.m_237115_((String)"cinebloco.pc.fila_dica"), edit);
        Mesa.caixa(g, bx + 17, y, 15, 13, 5, Draw.mix(-804253160, -13355457, a2), 0x50FFFFFF);
        Mesa.glifo(g, Glifo.MAIS, bx + 20, y + 2, edit ? -1 : -10592151);
    }

    @Override
    int alturaDaLinha() {
        return 22;
    }

    @Override
    int abas(GuiGraphics g, PlayerList lista, int x, int y, int w) {
        int i;
        Font font = this.font();
        List<PlayerList.Tab> abas = lista.tabs();
        int n = abas.size();
        int larg = this.abasLarg;
        Mesa.redondo(g, x, y, larg, 12, 4, -15066334);
        int total = 0;
        for (PlayerList.Tab aba : abas) {
            total += font.m_92895_(lista.nomeDaAba(aba)) + 8;
        }
        boolean curtas = total > larg;
        int[] ws = new int[n];
        int sobra = larg;
        int livres = 0;
        for (int i2 = 0; i2 < n; ++i2) {
            boolean esta = abas.get(i2) == lista.tab();
            int n2 = ws[i2] = curtas && !esta ? 17 : -1;
            if (ws[i2] > 0) {
                sobra -= ws[i2];
                continue;
            }
            ++livres;
        }
        if (!curtas) {
            int folga = (larg - total) / n;
            for (i = 0; i < n; ++i) {
                ws[i] = font.m_92895_(lista.nomeDaAba(abas.get(i))) + 8 + folga;
            }
        }
        int tx = x;
        for (i = 0; i < n; ++i) {
            boolean esta;
            PlayerList.Tab aba = abas.get(i);
            boolean bl = esta = aba == lista.tab();
            int tw = i == n - 1 ? x + larg - tx : (ws[i] > 0 ? ws[i] : sobra / Math.max(1, livres));
            String nome = lista.nomeDaAba(aba);
            boolean sinal = curtas && !esta;
            float a = this.m.zona("tab_" + aba, tx, y, tx + tw, y + 12, () -> lista.switchTo(aba), (Component)(sinal ? Component.m_237113_((String)nome) : null), true);
            if (esta) {
                Mesa.redondo(g, tx + 1, y + 1, tw - 2, 10, 3, this.realce);
            } else if (a > 0.01f) {
                Mesa.redondo(g, tx + 1, y + 1, tw - 2, 10, 3, Draw.alpha(-1, 0.1f * a));
            }
            if (sinal) {
                Mesa.glifo(g, switch (aba) {
                    default -> throw new IncompatibleClassChangeError();
                    case PlayerList.Tab.SEARCH -> Glifo.BUSCA;
                    case PlayerList.Tab.QUEUE -> Glifo.FILA;
                    case PlayerList.Tab.HISTORY -> Glifo.RELOGIO;
                    case PlayerList.Tab.FAVORITES -> Glifo.CORACAO;
                }, tx + 4, y + 1, -6644568);
            } else {
                Mesa.centro(g, font, Mesa.cortar(font, nome, tw - 4), tx + tw / 2, y + 2, esta ? -15724262 : -2565404);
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
            Mesa.caixa(g, x, y, w, 21, 3, -14013642, 0x60FFFFFF);
        } else if (atual) {
            Mesa.redondo(g, x, y, w, 21, 3, Draw.alpha(this.realce, 0.3f));
        } else if (mouse) {
            Mesa.redondo(g, x, y, w, 21, 3, Draw.alpha(-1, 0.09f));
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
                    Mesa.redondo(g, direita - 2, y + 4, 13, 13, 3, Draw.alpha(-1, 0.12f));
                }
                Mesa.glifo(g, gl, direita, y + 6, fav ? -45203 : (!a.pode() ? -10592151 : (em ? -1 : -6644568)));
                this.s.zone(a.id(), direita - 2, y + 4, 13.0f, 13.0f, a.acao(), a.dica(), a.pode());
            }
            direita -= 4;
        } else {
            String meta = l.collection() ? "" : l.meta();
            Mesa.direita(g, font, meta, direita, y + 7, -6644568);
            direita -= font.m_92895_(meta) + (meta.isEmpty() ? 0 : 5);
        }
        String nome = l.collection() ? l.title() + " (" + l.count() + ")" : l.title();
        int nx = x + 34;
        Mesa.texto(g, font, Mesa.cortar(font, nome, direita - nx), nx, y + 2, -1);
        String sub = l.sub().isEmpty() ? l.src().label : l.sub();
        Mesa.texto(g, font, Mesa.cortar(font, sub, direita - nx), nx, y + 11, -6644568);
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
        int ly = y + h / 2 - 16;
        Mesa.glifo(g, switch (lista.tab()) {
            default -> throw new IncompatibleClassChangeError();
            case PlayerList.Tab.QUEUE -> Glifo.FILA;
            case PlayerList.Tab.HISTORY -> Glifo.RELOGIO;
            case PlayerList.Tab.FAVORITES -> Glifo.CORACAO;
            case PlayerList.Tab.SEARCH -> Glifo.BUSCA;
        }, cx - 4, ly, -10592151);
        ly += 14;
        for (FormattedCharSequence linha : font.m_92923_((FormattedText)Component.m_237113_((String)a), w - 10)) {
            g.m_280649_(font, linha, cx - font.m_92724_(linha) / 2, ly, -6644568, false);
            ly += 10;
        }
    }

    @Override
    void rolagem(GuiGraphics g, int x, int y, int w, int h, float parte, float onde) {
        int alto = Math.max(14, Math.round((float)h * Math.min(1.0f, parte)));
        Mesa.redondo(g, x + w + 3, y + Math.round((float)(h - alto) * onde), 3, alto, 1, -10592151);
    }

    @Override
    void limpar(GuiGraphics g, PlayerList lista, int x, float yy, int w) {
        int y = Math.round(yy);
        boolean armado = lista.limparArmado();
        String texto = Component.m_237115_((String)("cinebloco.pc." + (armado ? "certeza" : (lista.tab() == PlayerList.Tab.HISTORY ? "limpar_historico" : "limpar_fila")))).getString();
        int tw = this.font().m_92895_(texto) + 14;
        this.m.botao(g, this.font(), "l_clear", x + (w - tw) / 2, y + 4, tw, texto, armado ? 2 : 0, lista::limpar, null, true);
    }

    @Nullable
    abstract int[] lugarDoCartao();

    abstract int[] lugarDoAviso();

    @Override
    void porCima(GuiGraphics g) {
        CbScreen.Zone z;
        String id;
        Font font = this.font();
        int[] c = this.lugarDoCartao();
        if (c != null) {
            this.cartao(g, font, c[0], c[1], c[2]);
        } else {
            this.s.list.areaDoCartao(false, 0.0f, 0.0f, 0.0f, 0.0f);
        }
        long agoraJa = System.currentTimeMillis();
        if (this.s.toast != null) {
            if (agoraJa - this.s.toastAt > 3200L) {
                this.s.toast = null;
            } else {
                int[] a = this.lugarDoAviso();
                PeleModerna.aviso(g, font, this.s.toast, this.s.toastOk, agoraJa - this.s.toastAt, a[0], a[1]);
            }
        }
        String string = id = (z = this.s.zoneAt(this.s.mouseX, this.s.mouseY)) == null ? "" : z.id();
        if (!id.equals(this.dicaDe)) {
            this.dicaDe = id;
            this.dicaDesde = agoraJa;
        }
        if (z != null && z.tip() != null && agoraJa - this.dicaDesde >= 450L) {
            Component dica = z.enabled() ? z.tip() : this.motivo(z.id());
            this.m.dica(g, font, (dica != null ? dica : Component.m_237115_((String)this.s.denyKey(z.id()))).getString(), 0, 0, this.W, this.H);
        }
    }

    @Nullable
    Component motivo(String zona) {
        return null;
    }

    static void aviso(GuiGraphics g, Font font, Component aviso, boolean ok, long desde, int cx, int y) {
        List linhas = font.m_92923_((FormattedText)aviso, 200);
        int n = Math.min(3, linhas.size());
        int w = 22;
        int h = 8 + n * 10;
        for (int i = 0; i < n; ++i) {
            w = Math.max(w, font.m_92724_((FormattedCharSequence)linhas.get(i)) + 24);
        }
        float entra = Draw.ease(Math.min(1.0f, (float)desde / 220.0f));
        int x = cx - w / 2;
        int yy = y - Math.round((1.0f - entra) * 12.0f);
        g.m_280168_().m_85836_();
        g.m_280168_().m_252880_(0.0f, 0.0f, 300.0f);
        PeleModerna.painel(g, x, yy, w, h, 0.96f);
        Mesa.disco(g, x + 9, yy + h / 2, 2, ok ? -12791696 : -38045);
        for (int i = 0; i < n; ++i) {
            g.m_280649_(font, (FormattedCharSequence)linhas.get(i), x + 16, yy + 4 + i * 10, -1, false);
        }
        g.m_280168_().m_85849_();
    }

    private void cartao(GuiGraphics g, Font font, int x, int y, int w) {
        boolean lendo = this.s.importBusy();
        ImportResult r = this.s.card;
        String erro = this.s.cardError;
        boolean mostra = !(!lendo && r == null && erro == null || this.s.field.m_94155_().isBlank() && !lendo);
        int h = 44;
        int cabe = w - 14;
        this.s.list.areaDoCartao(mostra, x, y, w, h);
        if (!mostra) {
            return;
        }
        g.m_280168_().m_85836_();
        g.m_280168_().m_252880_(0.0f, 0.0f, 200.0f);
        this.s.zone("card_bg", x, y, w, h, () -> {}, null, true);
        PeleModerna.painel(g, x, y, w, h, 1.0f);
        if (lendo) {
            Mesa.esperando(g, x + 14, y + 22, -6644568);
            Mesa.texto(g, font, Mesa.cortar(font, Component.m_237110_((String)"cinebloco.player.reading", (Object[])new Object[]{MusicSource.detect((String)this.s.cardUrlPending()).label}).getString(), cabe - 22), x + 28, y + 18, -1);
        } else if (erro != null) {
            int ly = y + 5;
            for (FormattedCharSequence linha : font.m_92923_((FormattedText)Component.m_237110_((String)"cinebloco.player.import_failed", (Object[])new Object[]{erro}), cabe - 12)) {
                if (ly > y + h - 12) break;
                g.m_280649_(font, linha, x + 7, ly, this.m.perigo, false);
                ly += 10;
            }
            this.m.botaoGlifo(g, "card_close", Glifo.FECHAR, x + w - 13, y + 4, () -> this.s.field.m_94144_(""), null, true, false, -6644568);
        } else {
            Mesa.negrito(g, font, Mesa.cortarNegrito(font, r.title(), cabe), x + 7, y + 5, -1);
            Object sub = r.subtitle();
            if (r.collection()) {
                String n = Component.m_237110_((String)"cinebloco.player.tracks", (Object[])new Object[]{Math.max(r.total(), r.items().size())}).getString();
                sub = ((String)sub).isEmpty() ? n : (String)sub + " \u00b7 " + n;
            } else if (!r.items().isEmpty() && r.items().get(0).hintMs() > 0L) {
                sub = (String)sub + " \u00b7 " + PlayerScreen.fmt(r.items().get(0).hintMs());
            }
            Mesa.texto(g, font, Mesa.cortar(font, (String)sub, cabe), x + 7, y + 15, -6644568);
            boolean edit = this.s.canEditQueue();
            String tocar = Component.m_237115_((String)"cinebloco.pc.tocar").getString();
            String guardar = Component.m_237115_((String)"cinebloco.pc.guardar").getString();
            int bw = font.m_92895_(tocar) + 14;
            this.m.botao(g, font, "card_play", x + 7, y + 28, bw, tocar, 1, () -> this.s.submitCard(1), null, edit);
            this.m.botao(g, font, "card_queue", x + 7 + bw + 4, y + 28, font.m_92895_(guardar) + 14, guardar, 0, () -> this.s.submitCard(2), null, edit);
        }
        g.m_280168_().m_85849_();
    }

    void porVolume(int v) {
        this.s.setVolume(v);
        this.volumeEm = System.currentTimeMillis();
    }

    @Override
    boolean mouseClicked(double mx, double my, int botao) {
        if (botao != 0 || !this.s.canControl || !this.dentro(mx, my, this.volX0 - 4, this.volY - 6, this.volX1 + 4, this.volY + 7)) {
            return false;
        }
        this.arrastandoVolume = true;
        this.porVolume(Math.round(Mesa.parteNaBarrinha(mx, this.volX0, this.volX1 - this.volX0) * 100.0f));
        PeleModerna.som();
        return true;
    }

    @Override
    boolean mouseDragged(double mx, double my, int botao) {
        if (!this.arrastandoVolume) {
            return false;
        }
        this.porVolume(Math.round(Mesa.parteNaBarrinha(mx, this.volX0, this.volX1 - this.volX0) * 100.0f));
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
    boolean tecla(int tecla, int mods) {
        if (tecla == 265 || tecla == 264) {
            this.volumeEm = System.currentTimeMillis();
        }
        this.mouseMexeuEm = System.currentTimeMillis();
        return false;
    }
}

