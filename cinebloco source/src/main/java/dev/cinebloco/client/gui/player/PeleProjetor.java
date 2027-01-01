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
 *  net.minecraft.world.item.Item
 */
package dev.cinebloco.client.gui.player;

import dev.cinebloco.block.ScreenBlock;
import dev.cinebloco.block.ScreenBlockEntity;
import dev.cinebloco.channel.Channel;
import dev.cinebloco.client.ClientClock;
import dev.cinebloco.client.gui.Anim;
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
import dev.cinebloco.item.PendriveItem;
import dev.cinebloco.net.C2SChannelOp;
import dev.cinebloco.net.C2STapeOp;
import dev.cinebloco.net.CBNetwork;
import dev.cinebloco.screen.ControlAction;
import dev.cinebloco.screen.MediaItem;
import dev.cinebloco.screen.MediaProgram;
import dev.cinebloco.screen.RepeatMode;
import dev.cinebloco.screen.ScreenSettings;
import java.util.List;
import java.util.Locale;
import javax.annotation.Nullable;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.FormattedText;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.world.item.Item;

final class PeleProjetor
extends Pele {
    private static final int IX = 62;
    private static final int IY = 10;
    private static final int IW = 416;
    private static final int IH = 234;
    private static final int IX1 = 478;
    private static final int IY1 = 244;
    private static final int TOPO = 22;
    private static final int PE = 44;
    private static final int FX = 210;
    private static final int FY = 15;
    private static final int FW = 152;
    private static final int GW = 158;
    private static final int GX = 316;
    private static final int GY = 34;
    private static final int GH = 157;
    private static final int ABAS_Y = 39;
    private static final int C1X = 12;
    private static final int C2X = 336;
    private static final int CY = 262;
    private static final int CW = 192;
    private static final int CH = 58;
    private static final int BRANCO = -1;
    private static final int CLARO = -2565404;
    private static final int FRACO = -6644568;
    private static final int APAGADO = -10592151;
    private static boolean gavetaAberta = true;
    final Mesa m;
    private final Anim luz = new Anim(4.0f);
    private final Anim escrito = new Anim(9.0f, 1.0f);
    private boolean arrastandoVolume;
    private long ultimoQuadro;
    private long mouseMexeuEm = System.currentTimeMillis();
    private long volumeEm;
    private int mouseAntesX = -1;
    private int mouseAntesY = -1;
    private int tempoX0 = 100;
    private int tempoX1 = 200;
    private int volX0;
    private int volX1;
    private int volY;
    private boolean aVista = true;
    private final float[] faixas = new float[16];
    private final float[] faixasVistas = new float[16];
    private String dicaDe = "";
    private long dicaDesde;

    PeleProjetor(PlayerScreen s) {
        super(s, 540, 330);
        this.m = new Mesa(s, true, -7562241);
    }

    @Override
    void layout() {
        this.s.left = 0;
        this.s.top = 0;
        this.s.W = this.W;
        this.s.H = this.H;
        this.s.listX = 322;
        this.s.listY = 39;
        this.s.listW = 142;
        this.s.listH = 148;
        this.s.barY = 15;
        this.campoX = 225;
        this.campoY = 18;
        this.campoW = 123;
    }

    @Override
    int corDoCampo() {
        return -1;
    }

    @Override
    boolean noCampo(double mx, double my) {
        return this.s.be.isOn() && this.aVista && this.dentro(mx, my, 210, 15, 349, 28);
    }

    @Override
    boolean listaVisivel() {
        return gavetaAberta && this.s.be.isOn();
    }

    @Override
    float parteDoTempo(double mx) {
        return Mesa.parteNaBarrinha(mx, this.tempoX0, this.tempoX1 - this.tempoX0);
    }

    private static String t(String chave, Object ... a) {
        return Component.m_237110_((String)("cinebloco.proj." + chave), (Object[])a).getString();
    }

    static String num(double v, int casas) {
        String n = String.format(Locale.ROOT, "%." + casas + "f", v);
        return Minecraft.m_91087_().f_91066_.f_92075_.startsWith("pt") ? n.replace('.', ',') : n;
    }

    static int corDoPendrive(ScreenBlockEntity be) {
        int n;
        if (!be.hasPendrive()) {
            return 0;
        }
        Item item = be.tape().m_41720_();
        if (item instanceof PendriveItem) {
            PendriveItem p = (PendriveItem)item;
            n = 0xFF000000 | p.m_41121_(be.tape());
        } else {
            n = -12829116;
        }
        return n;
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
        boolean ligado = this.s.be.isOn();
        float forca = this.luz.to(ligado ? 1.0f : 0.0f);
        MediaItem cur = this.s.currentItem();
        Sala.fundo(g);
        Sala.luz(g, forca, agora);
        this.imagem(g, font, cur, dt, agora, ligado, forca);
        Sala.aparelho(g, ligado, PeleProjetor.corDoPendrive(this.s.be), this.s.rt.status() == ScreenRuntime.Status.LOADING, agora);
        boolean escrevendo = this.s.field.m_93696_() || this.s.renaming;
        boolean mostra = ligado && (!this.s.playing() || agora - this.mouseMexeuEm < 2600L || this.s.dragSeek || this.arrastandoVolume || escrevendo || gavetaAberta);
        float a = this.escrito.to(mostra ? 1.0f : 0.0f);
        boolean bl = this.aVista = ligado && a > 0.5f;
        if (ligado && a > 0.02f) {
            g.m_280246_(1.0f, 1.0f, 1.0f, a);
            g.m_280024_(62, 10, 478, 46, -872415232, 0);
            g.m_280024_(62, 178, 478, 244, 0, -352321536);
            this.emCima(g, font, agora);
            this.controles(g, font, 72, 202, 396, cur, this.s.canControlPlayback());
            if (gavetaAberta) {
                Sala.painel(g, 316, 34, 158, 157, 0.92f);
                if (this.aVista) {
                    int ly0 = this.s.listY + 15;
                    int ly1 = Math.min(191, this.s.listY + this.s.listH);
                    int lx0 = this.s.listX;
                    int lx1 = this.s.listX + this.s.listW;
                    this.s.zone("gaveta_cima", 316.0f, 34.0f, 158.0f, ly0 - 34, () -> {}, null, true);
                    this.s.zone("gaveta_esq", 316.0f, ly0, lx0 - 316, ly1 - ly0, () -> {}, null, true);
                    this.s.zone("gaveta_dir", lx1, ly0, 474 - lx1, ly1 - ly0, () -> {}, null, true);
                    if (191 > ly1) {
                        this.s.zone("gaveta_baixo", 316.0f, ly1, 158.0f, 191 - ly1, () -> {}, null, true);
                    }
                }
            }
            g.m_280246_(1.0f, 1.0f, 1.0f, 1.0f);
        }
        this.cartaoDaImagem(g, font);
        this.cartaoDoAparelho(g, font, ligado);
    }

    private void imagem(GuiGraphics g, Font font, @Nullable MediaItem cur, float dt, long agora, boolean ligado, float forca) {
        long desde;
        boolean pode;
        int cx = 270;
        int cy = 127;
        if (!ligado) {
            int marca = 0x38FFFFFF;
            int l = 10;
            g.m_280509_(62, 10, 62 + l, 11, marca);
            g.m_280509_(62, 10, 63, 10 + l, marca);
            g.m_280509_(478 - l, 10, 478, 11, marca);
            g.m_280509_(477, 10, 478, 10 + l, marca);
            g.m_280509_(62, 243, 62 + l, 244, marca);
            g.m_280509_(62, 244 - l, 63, 244, marca);
            g.m_280509_(478 - l, 243, 478, 244, marca);
            g.m_280509_(477, 244 - l, 478, 244, marca);
            float a = this.m.zona("pv_power", cx - 15, cy - 26, cx + 16, cy + 5, () -> this.s.send(ControlAction.POWER, 0L), (Component)Component.m_237115_((String)"cinebloco.player.power_on"), this.s.canControl);
            Mesa.disco(g, cx, cy - 11, 14, Draw.alpha(-1, 0.08f + 0.12f * a));
            Mesa.disco(g, cx, cy - 11, 12, Draw.mix(-15329507, -14013384, a));
            Mesa.glifo(g, Glifo.LIGAR, cx - 4, cy - 15, Draw.mix(-6644568, -1, a));
            Mesa.centro(g, font, PeleProjetor.t("desligado", new Object[0]), cx, cy + 12, -2565404);
            if (this.s.canControl) {
                Mesa.centro(g, font, PeleProjetor.t("ligar_dica", new Object[0]), cx, cy + 24, -10592151);
            }
            return;
        }
        g.m_280509_(62, 10, 478, 244, Draw.mix(-15724266, -16448250, forca));
        ScreenRuntime.Status st = this.s.rt.status();
        boolean falha = st == ScreenRuntime.Status.ERROR || st == ScreenRuntime.Status.BLOCKED || st == ScreenRuntime.Status.NO_VLC;
        boolean tocando = st == ScreenRuntime.Status.PLAYING || st == ScreenRuntime.Status.PAUSED;
        ScreenRuntime.Content content = this.s.rt.content();
        int livre = gavetaAberta ? 248 : 416;
        int lx = 62 + livre / 2;
        if (content != null && !falha) {
            float ta = (float)content.width() / (float)Math.max(1, content.height());
            float bw = 416.0f;
            float bh = 416.0f / ta;
            if (bh > 234.0f) {
                bh = 234.0f;
                bw = 234.0f * ta;
            }
            int brilho = Math.round(255.0f * (0.25f + 0.75f * forca));
            Draw.texRound(g, content.texture(), 62.0f + (416.0f - bw) / 2.0f, 10.0f + (234.0f - bh) / 2.0f, bw, bh, 0.0f, 0.0f, 0.0f, 1.0f, 1.0f, 0xFF000000 | brilho << 16 | brilho << 8 | brilho);
        } else if (tocando && cur != null) {
            this.somSemImagem(g, font, lx, cur, dt);
        } else if (st == ScreenRuntime.Status.LOADING) {
            Mesa.esperando(g, lx, cy - 6, -1);
            float baixou = this.s.rt.downloadProgress();
            String texto = baixou >= 0.0f ? Component.m_237110_((String)"cinebloco.player.loading_file", (Object[])new Object[]{Math.round(baixou * 100.0f) + "%"}).getString() : PeleProjetor.t("carregando", new Object[0]);
            Mesa.centro(g, font, texto, lx, cy + 10, -2565404);
        } else if (falha) {
            Mesa.glifo(g, Glifo.AVISO, lx - 4, cy - 28, -14249);
            String msg = st == ScreenRuntime.Status.NO_VLC ? Component.m_237115_((String)VlcEngine.hintKey()).getString() : (st == ScreenRuntime.Status.BLOCKED ? Component.m_237115_((String)"cinebloco.status.blocked").getString() : this.s.rt.message());
            Mesa.centro(g, font, PeleProjetor.t("nao_abriu", new Object[0]), lx, cy - 14, -1);
            int ly = cy;
            for (FormattedCharSequence linha : font.m_92923_((FormattedText)Component.m_237113_((String)msg), livre - 40)) {
                if (ly <= 188) {
                    g.m_280649_(font, linha, lx - font.m_92724_(linha) / 2, ly, -2565404, false);
                    ly += 10;
                    continue;
                }
                break;
            }
        } else if (st == ScreenRuntime.Status.OFF_AIR || !this.s.canEditQueue() || !this.recomendacoes(g, font, 70, 38, livre - 16)) {
            boolean foraDoAr = st == ScreenRuntime.Status.OFF_AIR;
            g.m_280168_().m_85836_();
            g.m_280168_().m_252880_((float)lx - 10.5f, (float)(cy - 52), 0.0f);
            g.m_280168_().m_85841_(3.0f, 3.0f, 1.0f);
            Mesa.pera(g, 0, 0, Draw.alpha(-7562241, 0.9f));
            g.m_280168_().m_85849_();
            Mesa.negrito(g, font, PeleProjetor.t("nome", new Object[0]), lx - Mesa.larguraNegrito(font, PeleProjetor.t("nome", new Object[0])) / 2, cy - 16, -1);
            Mesa.centro(g, font, Component.m_237115_((String)(foraDoAr ? "cinebloco.status.off_air" : "cinebloco.player.empty_title")).getString(), lx, cy - 2, -2565404);
            int ly = cy + 11;
            String dica = foraDoAr ? Component.m_237115_((String)"cinebloco.player.offair_hint").getString() : (this.s.canEditQueue() ? PeleProjetor.t("vazio", new Object[0]) : Component.m_237115_((String)"cinebloco.player.empty_ro").getString());
            for (FormattedCharSequence linha : font.m_92923_((FormattedText)Component.m_237113_((String)dica), livre - 60)) {
                g.m_280649_(font, linha, lx - font.m_92724_(linha) / 2, ly, -6644568, false);
                ly += 10;
            }
        }
        boolean bl = pode = this.s.canControlPlayback() || this.s.canControl;
        if (tocando || st == ScreenRuntime.Status.STANDBY) {
            float f;
            this.s.zone("pv_toggle", 62.0f, 10.0f, gavetaAberta ? 254.0f : 416.0f, 234.0f, this.s::togglePlay, null, pode);
            boolean pausado = st == ScreenRuntime.Status.PAUSED;
            boolean em = this.dentro(this.s.mouseX, this.s.mouseY, 62, 32, gavetaAberta ? 316 : 478, 200);
            float a = this.s.hover("pv_hover").to(em && agora - this.mouseMexeuEm < 2600L ? 1.0f : 0.0f);
            float f2 = f = pausado ? 1.0f : a;
            if (f > 0.01f) {
                if (pausado) {
                    g.m_280509_(62, 10, 478, 244, Draw.alpha(-16777216, 0.32f));
                }
                Mesa.disco(g, lx, cy - 4, 14, Draw.alpha(-16777216, 0.45f * f));
                Mesa.disco(g, lx, cy - 4, 12, Draw.alpha(-1, 0.92f * f));
                Mesa.glifo(g, this.s.playing() ? Glifo.PAUSA : Glifo.PLAY, lx - 4 + (this.s.playing() ? 0 : 1), cy - 8, Draw.alpha(-15724268, f));
            }
        }
        if (this.s.rt.durationMs() == 0L && st == ScreenRuntime.Status.PLAYING) {
            String vivo = Component.m_237115_((String)"cinebloco.player.live").getString();
            int lw = font.m_92895_(vivo) + 16;
            Mesa.redondo(g, 70, 38, lw, 12, 4, -1756117);
            if (agora / 500L % 2L == 0L) {
                Mesa.disco(g, 77, 44, 2, -1);
            }
            Mesa.texto(g, font, vivo, 84, 40, -1);
        }
        if ((desde = agora - this.volumeEm) < 1400L) {
            float a = desde < 1100L ? 1.0f : 1.0f - (float)(desde - 1100L) / 300.0f;
            int v = this.s.deviceMuted() ? 0 : this.s.volume();
            int ox = lx - 60;
            int oy = 176;
            Mesa.redondo(g, ox, oy, 120, 17, 6, Draw.alpha(-15724268, 0.86f * a));
            Mesa.glifo(g, v == 0 ? Glifo.MUDO : Glifo.VOLUME, ox + 7, oy + 4, Draw.alpha(-1, a));
            Mesa.redondo(g, ox + 22, oy + 7, 64, 3, 1, Draw.alpha(-1, 0.25f * a));
            Mesa.redondo(g, ox + 22, oy + 7, Math.round((float)(64 * v) / 100.0f), 3, 1, Draw.alpha(-7562241, a));
            Mesa.direita(g, font, v + "%", ox + 114, oy + 5, Draw.alpha(-1, a));
        }
    }

    private void somSemImagem(GuiGraphics g, Font font, int cx, MediaItem cur, float dt) {
        g.m_280024_(62, 10, 478, 244, -15461092, -16382456);
        int lado = 118;
        int cx0 = cx - lado / 2;
        int cy0 = 44;
        ImageCache.Entry e = this.s.covers.get(Covers.thumbOf(cur), 256);
        if (e != null && e.status() == ImageCache.Status.READY) {
            Mesa.redondo(g, cx0 - 1, cy0 - 1, lado + 2, lado + 2, 2, -14013642);
            float[] uv = Draw.coverUv(e.width(), e.height(), lado, lado);
            Draw.texRound(g, e.texture(), cx0, cy0, lado, lado, 0.0f, uv[0], uv[1], uv[2], uv[3], -1);
        } else {
            Mesa.redondo(g, cx0, cy0, lado, lado, 8, -14803160);
            g.m_280168_().m_85836_();
            g.m_280168_().m_252880_((float)(cx - 18), (float)cy0 + (float)lado / 2.0f - 18.0f, 0.0f);
            g.m_280168_().m_85841_(4.0f, 4.0f, 1.0f);
            Mesa.glifo(g, Glifo.MUSICA, 0, 0, -11250070);
            g.m_280168_().m_85849_();
        }
        boolean tem = this.s.rt.spectrum(this.faixas);
        int bx = cx - 54;
        int base = 194;
        for (int i = 0; i < this.faixas.length; ++i) {
            float alvo = tem ? this.faixas[i] : 0.0f;
            int n = i;
            this.faixasVistas[n] = this.faixasVistas[n] + (alvo - this.faixasVistas[i]) * (1.0f - (float)Math.exp(-dt * (alvo > this.faixasVistas[i] ? 26.0f : 6.0f)));
            int alto = 2 + Math.round(Math.min(1.0f, this.faixasVistas[i] * 1.6f) * 20.0f);
            Mesa.redondo(g, bx + i * 7, base - alto, 4, alto, 1, -7562241);
        }
    }

    private boolean recomendacoes(GuiGraphics g, Font font, int x, int y, int w) {
        List<Recommendations.Rec> recs = Recommendations.get();
        boolean buscando = Recommendations.loading();
        if (!(!recs.isEmpty() || buscando && Recommendations.hasSeeds())) {
            return false;
        }
        int cols = 3;
        int vao = 8;
        int cw = Math.min(81, (w - vao * (cols - 1)) / cols);
        int th = cw * 9 / 16;
        int ch = th + 22;
        int larg = cols * cw + vao * (cols - 1);
        int gx = x + (w - larg) / 2;
        Mesa.negrito(g, font, Component.m_237115_((String)"cinebloco.player.recs_title").getString(), gx, y, -1);
        if (buscando) {
            Mesa.esperando(g, gx + larg - 24, y + 4, -1);
        }
        this.m.botaoGlifo(g, "recs_refresh", Glifo.VIRAR, gx + larg - 10, y - 1, Recommendations::refresh, (Component)Component.m_237115_((String)"cinebloco.player.recs_refresh"), !buscando, false, -2565404);
        int n = Math.min(cols * 2, recs.isEmpty() ? cols * 2 : recs.size());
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

    private void emCima(GuiGraphics g, Font font, long agora) {
        int y = 18;
        Mesa.pera(g, 70, 17, -7562241);
        if (this.s.renaming && this.s.nameField != null) {
            Mesa.caixa(g, 81, 15, 122, 13, 3, -435154408, -7562241);
            this.s.nameField.m_252865_(85);
            this.s.nameField.m_253211_(y);
            this.s.nameField.m_93674_(114);
            this.campoDeTexto(g, this.s.nameField, 85, y, 114, "", -1, -10592151);
        } else {
            float a;
            String nome = Mesa.cortarNegrito(font, this.s.be.displayName().getString(), 118);
            int nw = Mesa.larguraNegrito(font, nome);
            float f = this.s.canEdit && this.aVista ? this.m.zona("rename", 81, 15, 87 + nw, 28, this.s::startRename, (Component)Component.m_237115_((String)"cinebloco.player.rename"), true) : (a = 0.0f);
            if (a > 0.01f) {
                Mesa.redondo(g, 81, 15, nw + 6, 13, 3, Draw.alpha(-7562241, 0.25f * a));
            }
            Mesa.negrito(g, font, nome, 84, y, -1);
        }
        boolean foco = this.s.field.m_93696_();
        Mesa.caixa(g, 210, 15, 152, 13, 5, foco ? -267382248 : -1341124072, foco ? -7562241 : 0x50FFFFFF);
        String texto = this.s.field.m_94155_().strip();
        if (this.s.importBusy() || this.s.searchBusy()) {
            int vez = (int)(agora / 120L % 3L);
            for (int i = 0; i < 3; ++i) {
                g.m_280509_(214 + i * 3, 21, 216 + i * 3, 23, i == vez ? -7562241 : -10592151);
            }
        } else if (!texto.isEmpty() && PlayerScreen.looksLikeUrl(texto)) {
            Mesa.disco(g, 218, 21, 3, 0xFF000000 | UiTheme.brandColor(MusicSource.detect(texto)) & 0xFFFFFF);
        } else {
            Mesa.glifo(g, Glifo.BUSCA, 214, 17, -6644568);
        }
        this.campoDeTexto(g, this.s.field, this.campoX, this.campoY, this.campoW, PeleProjetor.t("campo", new Object[0]), -1, -6644568);
        if (this.aVista) {
            this.m.botaoGlifo(g, "paste", Glifo.COLAR, 350, 17, this.s::pasteClipboard, (Component)Component.m_237115_((String)"cinebloco.gui.paste"), !this.s.fita(), false, -2565404);
        }
        boolean edit = this.s.canEditQueue();
        boolean podeTocar = !this.s.fita() && (edit || !texto.isEmpty() && !PlayerScreen.looksLikeUrl(texto));
        int bx = 365;
        float a1 = this.aVista ? this.m.zona("bar_play", bx, 15, bx + 15, 28, () -> this.s.submit(1), (Component)Component.m_237115_((String)"cinebloco.pc.tocar_dica"), podeTocar) : 0.0f;
        Mesa.redondo(g, bx, 15, 15, 13, 5, podeTocar ? Draw.mix(-7562241, -1, 0.18f * a1) : -14013645);
        Mesa.glifo(g, Glifo.PLAY, bx + 4, 17, podeTocar ? -15724262 : -10592151);
        float a2 = this.aVista ? this.m.zona("bar_queue", bx + 17, 15, bx + 32, 28, () -> this.s.submit(2), (Component)Component.m_237115_((String)"cinebloco.pc.fila_dica"), edit) : 0.0f;
        Mesa.caixa(g, bx + 17, 15, 15, 13, 5, Draw.mix(-1341124072, -13355457, a2), 0x50FFFFFF);
        Mesa.glifo(g, Glifo.MAIS, bx + 20, 17, edit ? -1 : -10592151);
        if (this.aVista) {
            this.m.botaoGlifo(g, "gaveta", Glifo.FILA, 461, 17, () -> {
                gavetaAberta = !gavetaAberta;
            }, (Component)Component.m_237115_((String)(gavetaAberta ? "cinebloco.proj.gaveta_fechar" : "cinebloco.proj.gaveta_abrir")), true, gavetaAberta, -1);
        } else {
            Mesa.glifo(g, Glifo.FILA, 461, 17, gavetaAberta ? -7562241 : -1);
        }
        Mesa.direita(g, font, Mesa.hora(), 453, y, -2565404);
    }

    private void controles(GuiGraphics g, Font font, int x, int y, int w, @Nullable MediaItem cur, boolean ctl) {
        boolean mudo;
        float parte;
        String a;
        ScreenRuntime.Status st = this.s.rt.status();
        MediaProgram prog = this.s.rt.program();
        boolean vivo = this.aVista;
        long dur = this.s.rt.durationMs();
        long pos = this.s.rt.positionMs(ClientClock.serverNow());
        if (this.s.dragSeek && this.s.seekPreview >= 0.0f && dur > 0L) {
            pos = (long)(this.s.seekPreview * (float)dur);
        }
        String string = a = cur == null || dur < 0L ? "0:00" : PlayerScreen.fmt(Math.max(0L, pos));
        String b = dur > 0L ? PlayerScreen.fmt(dur) : (dur == 0L && st == ScreenRuntime.Status.PLAYING ? Component.m_237115_((String)"cinebloco.player.live").getString() : "--:--");
        Mesa.texto(g, font, a, x, y + 5, -2565404);
        Mesa.direita(g, font, b, x + w, y + 5, -2565404);
        this.tempoX0 = x + font.m_92895_(a) + 7;
        this.tempoX1 = x + w - font.m_92895_(b) - 7;
        float f = parte = dur > 0L ? Math.max(0.0f, Math.min(1.0f, (float)pos / (float)dur)) : 0.0f;
        if (this.s.dragSeek && this.s.seekPreview >= 0.0f) {
            parte = this.s.seekPreview;
        }
        boolean noTempo = this.dentro(this.s.mouseX, this.s.mouseY, this.tempoX0 - 3, y + 3, this.tempoX1 + 3, y + 15);
        this.m.barrinha(g, this.tempoX0, y + 9, this.tempoX1 - this.tempoX0, parte, ctl && dur > 0L, noTempo || this.s.dragSeek);
        if (vivo) {
            this.s.zone("seekbar", this.tempoX0 - 4, y + 3, this.tempoX1 - this.tempoX0 + 8, 12.0f, () -> {}, null, ctl && dur > 0L);
        }
        int my = y + 28;
        if (cur != null) {
            String[] p = this.s.splitTitle(cur);
            Mesa.negrito(g, font, Mesa.cortarNegrito(font, p[0], w / 2 - 44), x, y + 19, -1);
            String sub = p[1];
            if (prog != null && prog.size() > 1 && !this.s.fita()) {
                String onde = Component.m_237110_((String)"cinebloco.player.position", (Object[])new Object[]{prog.index() + 1, prog.size()}).getString();
                sub = sub.isEmpty() ? onde : sub + " \u00b7 " + onde;
            }
            Mesa.texto(g, font, Mesa.cortar(font, sub, w / 2 - 44), x, y + 29, -6644568);
        } else {
            Mesa.texto(g, font, Component.m_237115_((String)"cinebloco.player.empty_title").getString(), x, y + 24, -6644568);
        }
        int cx = x + w / 2;
        boolean tocando = this.s.playing();
        boolean pode = ctl || this.s.canControl;
        float at = 0.0f;
        if (vivo) {
            this.m.botaoGlifo(g, "prev", Glifo.ANTERIOR, cx - 31, my - 4, () -> this.s.send(ControlAction.PREV, 0L), (Component)Component.m_237115_((String)"cinebloco.gui.prev"), ctl, false, -1);
            at = this.m.zona("toggle", cx - 10, my - 10, cx + 11, my + 11, this.s::togglePlay, (Component)Component.m_237115_((String)(tocando ? "cinebloco.player.pause" : "cinebloco.player.play")), pode);
            this.m.botaoGlifo(g, "next", Glifo.PROXIMO, cx + 22, my - 4, () -> this.s.send(ControlAction.NEXT, 0L), (Component)Component.m_237115_((String)"cinebloco.gui.next"), ctl, false, -1);
        } else {
            Mesa.glifo(g, Glifo.ANTERIOR, cx - 31, my - 4, -1);
            Mesa.glifo(g, Glifo.PROXIMO, cx + 22, my - 4, -1);
        }
        Mesa.disco(g, cx, my, 9, !pode ? -10592151 : Draw.mix(-1, -7562241, 0.3f * at));
        Mesa.glifo(g, tocando ? Glifo.PAUSA : Glifo.PLAY, cx - 4 + (tocando ? 0 : 1), my - 4, -15724268);
        boolean mistura = prog != null && prog.shuffle();
        RepeatMode rep = prog != null ? prog.repeat() : RepeatMode.TODOS;
        boolean varias = !this.s.fita() && this.s.queue.size() > 1;
        boolean modos = this.s.canEditQueue();
        int rx = x + w - 108;
        if (vivo) {
            this.m.botaoGlifo(g, "shuffle", Glifo.ALEATORIO, rx, my - 4, () -> this.s.send(ControlAction.SHUFFLE, 0L), (Component)Component.m_237115_((String)(mistura ? "cinebloco.player.shuffle_on" : "cinebloco.player.shuffle_off")), modos && varias, mistura, -1);
            this.m.botaoGlifo(g, "repeat", Glifo.REPETIR, rx + 16, my - 4, () -> this.s.send(ControlAction.REPEAT, 0L), (Component)Component.m_237115_((String)("cinebloco.player.repeat_" + rep.name().toLowerCase(Locale.ROOT))), modos && !this.s.fita(), rep != RepeatMode.NENHUM, -1);
        }
        if (rep == RepeatMode.UM) {
            Mesa.disco(g, rx + 26, my - 4, 2, -7562241);
            g.m_280509_(rx + 26, my - 6, rx + 27, my - 2, -1);
        }
        boolean bl = mudo = this.s.deviceMuted() || this.s.volume() == 0;
        if (vivo) {
            this.m.botaoGlifo(g, "mute", mudo ? Glifo.MUDO : Glifo.VOLUME, rx + 34, my - 4, () -> this.s.send(ControlAction.MUTE, 0L), (Component)Component.m_237115_((String)"cinebloco.gui.mute"), this.s.canControl, false, -1);
        } else {
            Mesa.glifo(g, mudo ? Glifo.MUDO : Glifo.VOLUME, rx + 34, my - 4, -1);
        }
        this.volX0 = rx + 49;
        this.volX1 = x + w - 4;
        this.volY = my;
        boolean noVolume = this.dentro(this.s.mouseX, this.s.mouseY, this.volX0 - 4, my - 6, this.volX1 + 4, my + 7);
        this.m.barrinha(g, this.volX0, my, this.volX1 - this.volX0, mudo ? 0.0f : (float)this.s.volume() / 100.0f, this.s.canControl, noVolume || this.arrastandoVolume);
    }

    private void cartaoDaImagem(GuiGraphics g, Font font) {
        ScreenSettings a = this.s.be.settings();
        Sala.painel(g, 12, 262, 192, 58, 0.78f);
        Mesa.glifo(g, Glifo.PROJETOR, 20, 269, -7562241);
        String tamanho = PeleProjetor.num(a.width, 2) + " \u00d7 " + PeleProjetor.num(a.height, 2);
        Mesa.negrito(g, font, tamanho, 33, 270, -1);
        Mesa.texto(g, font, PeleProjetor.t("blocos", new Object[0]), 37 + Mesa.larguraNegrito(font, tamanho), 270, -6644568);
        int para = ScreenBlock.Projetor.posicaoDe(this.s.be.m_58900_());
        Mesa.texto(g, font, Mesa.cortar(font, PeleProjetor.t("a_distancia", PeleProjetor.num(a.projectionDistance, 1), PeleProjetor.t(para == 1 ? "no_teto" : (para == 2 ? "no_chao" : "na_parede"), new Object[0])), 176), 20, 282, -2565404);
        Mesa.disco(g, 23, 297, 2, a.autoFoco ? -10690420 : -14249);
        Mesa.texto(g, font, PeleProjetor.t(a.autoFoco ? "foco_auto" : "foco_manual", new Object[0]), 29, 293, -6644568);
        String nome = PeleProjetor.t("ajustar", new Object[0]);
        int w = font.m_92895_(nome) + 23;
        Sala.tecla(this.m, g, font, "resize", 20, 301, w, Glifo.TELA_CHEIA, nome, this.s::openResize, (Component)Component.m_237115_((String)"cinebloco.proj.ajustar_dica"), this.s.canEdit, false);
    }

    private void cartaoDoAparelho(GuiGraphics g, Font font, boolean ligado) {
        Sala.painel(g, 336, 262, 192, 58, 0.78f);
        ScreenBlockEntity be = this.s.be;
        int x = 344;
        int y = 270;
        int fim = 520;
        if (be.source() == ScreenBlockEntity.Source.CHANNEL) {
            Channel c = this.s.channel();
            this.m.botaoGlifo(g, "zap_next", Glifo.SEGUIR, fim - 9, y - 1, () -> CBNetwork.sendToServer(C2SChannelOp.zap(be.m_58899_(), 1)), (Component)Component.m_237115_((String)"cinebloco.gui.zap_next"), this.s.canControl, false, -1);
            this.m.botaoGlifo(g, "zap_prev", Glifo.VOLTAR, fim - 22, y - 1, () -> CBNetwork.sendToServer(C2SChannelOp.zap(be.m_58899_(), -1)), (Component)Component.m_237115_((String)"cinebloco.gui.zap_prev"), this.s.canControl, false, -1);
            Mesa.glifo(g, Glifo.TRANSMITIR, x, y - 1, -7562241);
            String nome = c == null ? Component.m_237115_((String)"cinebloco.gui.source.channel_missing").getString() : c.name;
            Mesa.negrito(g, font, Mesa.cortarNegrito(font, nome, fim - 30 - (x + 13)), x + 13, y, -1);
        } else if (be.hasPendrive()) {
            String nome;
            float a;
            boolean dele = this.s.pendrive();
            this.m.botaoGlifo(g, "usb_ejetar", Glifo.EJETAR, fim - 9, y - 1, () -> CBNetwork.sendToServer(new C2STapeOp(be.m_58899_())), (Component)Component.m_237115_((String)"cinebloco.gui.eject"), this.s.canEdit, false, -1);
            int px = fim - 22;
            if (dele) {
                this.m.botaoGlifo(g, "usb_menu", Glifo.FILA, px, y - 1, () -> CBNetwork.sendToServer(new C2STapeOp(be.m_58899_(), 3, 0)), (Component)Component.m_237115_((String)"cinebloco.buttons.usb_menu"), this.s.canControl && !be.usbMenu(), be.usbMenu(), -1);
                px -= 13;
            }
            if ((a = this.m.zona("usb_ver", x - 2, y - 3, x + 15 + Mesa.larguraNegrito(font, nome = Mesa.cortarNegrito(font, UsbMenu.nameOf(be), px - 4 - (x + 13))), y + 10, this::pendrive, (Component)Component.m_237115_((String)(dele ? "cinebloco.usb.open_usb" : "cinebloco.usb.back_to_usb")), this.s.canControl)) > 0.01f) {
                Mesa.redondo(g, x - 2, y - 3, 17 + Mesa.larguraNegrito(font, nome), 13, 3, Draw.alpha(-7562241, 0.25f * a));
            }
            Mesa.glifo(g, Glifo.USB, x, y - 1, dele ? -7562241 : -1);
            Mesa.negrito(g, font, nome, x + 13, y, -1);
        } else {
            Mesa.glifo(g, Glifo.FILA, x, y - 1, -6644568);
            int n = this.s.queue.size();
            Mesa.texto(g, font, n == 0 ? PeleProjetor.t("fonte_vazia", new Object[0]) : PeleProjetor.t("fonte_fila", n), x + 13, y, -2565404);
        }
        int ty = 285;
        int meio = 86;
        Sala.tecla(this.m, g, font, "ajustes", x, ty, meio, Glifo.ENGRENAGEM, PeleProjetor.t("menu", new Object[0]), this.s::openSettings, (Component)Component.m_237115_((String)"cinebloco.proj.menu_dica"), true, false);
        Sala.tecla(this.m, g, font, "area", x + meio + 4, ty, meio, Glifo.CAIXA, PeleProjetor.t("area", new Object[0]), this.s::openZone, (Component)Component.m_237115_((String)"cinebloco.zone.title"), true, false);
        Sala.tecla(this.m, g, font, "energia", x, ty + 17, meio, Glifo.LIGAR, PeleProjetor.t(ligado ? "desligar" : "ligar", new Object[0]), () -> this.s.send(ControlAction.POWER, 0L), null, this.s.canControl, !ligado);
        if (ligado) {
            Sala.tecla(this.m, g, font, "gaveta2", x + meio + 4, ty + 17, meio, Glifo.FILA, PeleProjetor.t(gavetaAberta ? "fechar_fila" : "abrir_fila", new Object[0]), () -> {
                gavetaAberta = !gavetaAberta;
            }, null, true, gavetaAberta);
        }
    }

    private void pendrive() {
        if (this.s.pendrive()) {
            Minecraft.m_91087_().m_91152_(UsbScreen.nova(this.s.be, this.s.permissions, this.s.viaRemote));
        } else {
            this.s.voltarAoUsb();
        }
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
        int larg = 146;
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
                Mesa.redondo(g, tx + 1, y + 1, tw - 2, 10, 3, -7562241);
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
            Mesa.redondo(g, x, y, w, 21, 3, Draw.alpha(-7562241, 0.3f));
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
        int ly = y + h / 2 - 22;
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
        if (lista.tab() == PlayerList.Tab.QUEUE && this.s.canEditQueue()) {
            for (FormattedCharSequence linha : font.m_92923_((FormattedText)Component.m_237113_((String)PeleProjetor.t("fila_vazia_dica", new Object[0])), w - 10)) {
                g.m_280649_(font, linha, cx - font.m_92724_(linha) / 2, ly + 3, -10592151, false);
                ly += 10;
            }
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

    @Override
    void porCima(GuiGraphics g) {
        CbScreen.Zone z;
        String id;
        Font font = this.font();
        if (this.s.be.isOn() && this.aVista) {
            this.cartao(g, font);
        } else {
            this.s.list.areaDoCartao(false, 0.0f, 0.0f, 0.0f, 0.0f);
        }
        long agora = System.currentTimeMillis();
        if (this.s.toast != null) {
            if (agora - this.s.toastAt > 3200L) {
                this.s.toast = null;
            } else {
                Sala.aviso(g, font, this.s.toast, this.s.toastOk, agora - this.s.toastAt, 62 + (gavetaAberta && this.s.be.isOn() ? 248 : 416) / 2);
            }
        }
        String string = id = (z = this.s.zoneAt(this.s.mouseX, this.s.mouseY)) == null ? "" : z.id();
        if (!id.equals(this.dicaDe)) {
            this.dicaDe = id;
            this.dicaDesde = agora;
        }
        if (z != null && z.tip() != null && agora - this.dicaDesde >= 450L) {
            this.m.dica(g, font, (z.enabled() ? z.tip() : Component.m_237115_((String)this.s.denyKey(z.id()))).getString(), 0, 0, this.W, this.H);
        }
    }

    private void cartao(GuiGraphics g, Font font) {
        boolean lendo = this.s.importBusy();
        ImportResult r = this.s.card;
        String erro = this.s.cardError;
        boolean mostra = !(!lendo && r == null && erro == null || this.s.field.m_94155_().isBlank() && !lendo);
        int x = 194;
        int y = 31;
        int w = 202;
        int h = 44;
        int cabe = w - 14;
        this.s.list.areaDoCartao(mostra, x, y, w, h);
        if (!mostra) {
            return;
        }
        g.m_280168_().m_85836_();
        g.m_280168_().m_252880_(0.0f, 0.0f, 200.0f);
        this.s.zone("card_bg", x, y, w, h, () -> {}, null, true);
        Sala.painel(g, x, y, w, h, 0.97f);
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

    private void volume(int v) {
        this.s.setVolume(v);
        this.volumeEm = System.currentTimeMillis();
    }

    @Override
    boolean mouseClicked(double mx, double my, int botao) {
        if (botao != 0) {
            return false;
        }
        if (this.aVista && this.s.canControl && this.dentro(mx, my, this.volX0 - 4, this.volY - 6, this.volX1 + 4, this.volY + 7)) {
            this.arrastandoVolume = true;
            this.volume(Math.round(Mesa.parteNaBarrinha(mx, this.volX0, this.volX1 - this.volX0) * 100.0f));
            Sala.som();
            return true;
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
        if (!this.s.be.isOn()) {
            return false;
        }
        if (gavetaAberta && this.dentro(mx, my, 316, 34, 474, 191)) {
            return false;
        }
        if (this.dentro(mx, my, this.tempoX0 - 6, this.volY - 26, this.tempoX1 + 6, this.volY - 12) && this.s.rt.durationMs() > 0L) {
            if (this.s.canControlPlayback()) {
                this.s.send(ControlAction.SKIP, delta > 0.0 ? 5000L : -5000L);
            }
            return true;
        }
        if (this.dentro(mx, my, 62, 10, 478, 244)) {
            if (this.s.canControl) {
                this.volume(this.s.volume() + (delta > 0.0 ? 5 : -5));
            }
            return true;
        }
        return false;
    }

    @Override
    boolean tecla(int tecla, int mods) {
        if (tecla == 265 || tecla == 264) {
            this.volumeEm = System.currentTimeMillis();
        }
        this.mouseMexeuEm = System.currentTimeMillis();
        return false;
    }

    @Override
    void clique(@Nullable String zona) {
        Sala.som();
    }

    @Override
    void digitou() {
        this.mouseMexeuEm = System.currentTimeMillis();
        String v = this.s.field.m_94155_().strip();
        if (this.s.field.m_93696_() && !v.isEmpty() && !PlayerScreen.looksLikeUrl(v)) {
            gavetaAberta = true;
        }
    }
}

