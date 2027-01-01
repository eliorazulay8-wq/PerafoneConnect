/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  javax.annotation.Nullable
 *  net.minecraft.client.Minecraft
 *  net.minecraft.client.gui.Font
 *  net.minecraft.client.gui.GuiGraphics
 *  net.minecraft.client.multiplayer.ClientLevel
 *  net.minecraft.network.chat.Component
 *  net.minecraft.network.chat.FormattedText
 *  net.minecraft.resources.ResourceLocation
 *  net.minecraft.sounds.SoundEvent
 *  net.minecraft.util.FormattedCharSequence
 */
package dev.cinebloco.client.gui.player;

import dev.cinebloco.CBSons;
import dev.cinebloco.CineBloco;
import dev.cinebloco.client.ClientClock;
import dev.cinebloco.client.gui.Draw;
import dev.cinebloco.client.gui.UiTheme;
import dev.cinebloco.client.gui.player.Covers;
import dev.cinebloco.client.gui.player.PeleRetro;
import dev.cinebloco.client.gui.player.PlayerList;
import dev.cinebloco.client.gui.player.PlayerScreen;
import dev.cinebloco.client.gui.player.Retro;
import dev.cinebloco.client.media.ImageCache;
import dev.cinebloco.client.media.ScreenRuntime;
import dev.cinebloco.client.media.imports.MusicSource;
import dev.cinebloco.client.render.NoiseTexture;
import dev.cinebloco.client.vlc.VlcEngine;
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
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.FormattedText;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.util.FormattedCharSequence;

final class PeleTubo
extends PeleRetro {
    private static final ResourceLocation FUNDO = CineBloco.id("textures/gui/retro/tubo.png");
    private static final int TX0 = 26;
    private static final int TY0 = 22;
    private static final int TX1 = 218;
    private static final int TY1 = 166;
    private static final int COL_X = 247;
    private static final int CANAL_Y = 44;
    private static final int CANAL_R = 15;
    private static final int VOL_Y = 90;
    private static final int VOL_R = 12;
    private static final int TECLA_X = 202;
    private static final int TECLA_Y = 204;
    private static final int TECLA_PASSO = 15;
    private static final int PILHA_X = 292;
    private static final int PILHA_W = 142;
    private static final int PILHA_Y = 20;
    private static final int PILHA_FIM = 200;
    private static final int BRANCA_X0 = 293;
    private static final int BRANCA_Y0 = 216;
    private static final int BRANCA_X1 = 400;
    private static final int BRANCA_Y1 = 228;
    private static final int CORPO_VCR = -14935008;
    private static final int[] TORTAS = new int[]{0, 2, -3, 1, 0, 3, -1, 1, 0, 2, -1, 0, 1};
    private final float[] faixas = new float[16];
    private final float[] faixasVistas = new float[16];
    private float canalPos = -1.0f;
    private long ultimoQuadro;
    private boolean girandoVolume;
    private long volumeEm;
    private int canalVisto = Integer.MIN_VALUE;
    private long chiadoEm;
    private String apertada = "";
    private long apertadaEm;
    private int barraX0 = 60;
    private int barraX1 = 180;

    PeleTubo(PlayerScreen s) {
        super(s, 444, 254);
    }

    @Override
    void layout() {
        this.s.left = 0;
        this.s.top = 0;
        this.s.W = this.W;
        this.s.H = this.H;
        this.s.listX = 292;
        this.s.listY = 20;
        this.s.listW = 142;
        this.s.listH = 180;
        this.s.barY = 213;
        this.campoX = 310;
        this.campoY = 218;
        this.campoW = 88;
    }

    @Override
    int corDoCampo() {
        return -14141841;
    }

    @Override
    boolean noCampo(double mx, double my) {
        return this.dentro(mx, my, 309, 214, 400, 230);
    }

    @Override
    float parteDoTempo(double mx) {
        return (float)Math.max(0.0, Math.min(1.0, (mx - (double)this.barraX0) / (double)Math.max(1, this.barraX1 - this.barraX0)));
    }

    private static String t(String chave, Object ... a) {
        return Component.m_237110_((String)("cinebloco.retro." + chave), (Object[])a).getString();
    }

    @Override
    void desenhar(GuiGraphics g) {
        Font font = this.font();
        long agora = System.currentTimeMillis();
        float dt = this.ultimoQuadro == 0L ? 0.0f : Math.min(0.1f, (float)(agora - this.ultimoQuadro) / 1000.0f);
        this.ultimoQuadro = agora;
        g.m_280163_(FUNDO, 0, 0, 0.0f, 0.0f, this.W, this.H, this.W, this.H);
        boolean ligado = this.s.be.isOn();
        MediaItem cur = this.s.currentItem();
        MediaProgram prog = this.s.rt.program();
        ScreenRuntime.Status st = this.s.rt.status();
        boolean ctl = this.s.canControlPlayback();
        this.tubo(g, font, cur, prog, st, ligado, ctl, dt, agora);
        this.nome(g, font);
        this.coluna(g, font, prog, ligado, dt);
        this.videocassete(g, font, cur, prog, ligado, ctl, agora);
        this.fitaEmBranco(g, font, agora);
        float fx = this.zona("close", 422, 4, 436, 15, this.s::m_7379_, (Component)Component.m_237115_((String)"cinebloco.gui.close"), true);
        if (fx > 0.01f) {
            g.m_280509_(423, 5, 435, 14, Draw.alpha(-1, 0.25f * fx));
        }
    }

    private void tubo(GuiGraphics g, Font font, @Nullable MediaItem cur, @Nullable MediaProgram prog, ScreenRuntime.Status st, boolean ligado, boolean ctl, float dt, long agora) {
        int canal;
        int w = 192;
        int h = 144;
        int n = prog == null ? 0 : prog.size();
        int idx = prog == null ? 0 : prog.index();
        int n2 = canal = n == 0 ? -1 : idx;
        if (this.canalVisto != Integer.MIN_VALUE && canal != this.canalVisto) {
            this.chiadoEm = agora;
        }
        this.canalVisto = canal;
        boolean tocando = st == ScreenRuntime.Status.PLAYING || st == ScreenRuntime.Status.PAUSED;
        ScreenRuntime.Content content = ligado ? this.s.rt.content() : null;
        boolean falha = st == ScreenRuntime.Status.ERROR || st == ScreenRuntime.Status.BLOCKED || st == ScreenRuntime.Status.NO_VLC;
        boolean som = false;
        if (!ligado) {
            g.m_280509_(26, 22, 218, 166, -16118770);
            g.m_280024_(26, 22, 218, 78, 0x12FFFFFF, 0xFFFFFF);
        } else if (content != null && !falha) {
            float ta = (float)content.width() / (float)Math.max(1, content.height());
            float bw = w;
            float bh = (float)w / ta;
            if (bh > (float)h) {
                bh = h;
                bw = (float)h * ta;
            }
            Draw.texRound(g, content.texture(), 26.0f + ((float)w - bw) / 2.0f, 22.0f + ((float)h - bh) / 2.0f, bw, bh, 0.0f, 0.0f, 0.0f, 1.0f, 1.0f, -1);
        } else if (tocando && cur != null) {
            som = true;
            ImageCache.Entry e = this.s.covers.get(Covers.thumbOf(cur), 256);
            if (e != null && e.status() == ImageCache.Status.READY) {
                float[] uv = Draw.coverUv(e.width(), e.height(), h, h);
                Draw.texRound(g, e.texture(), 26.0f + (float)(w - h) / 2.0f, 22.0f, h, h, 0.0f, uv[0], uv[1], uv[2], uv[3], -4934476);
            }
        } else {
            boolean forte = st == ScreenRuntime.Status.IDLE || st == ScreenRuntime.Status.OFF_AIR;
            Draw.texRound(g, NoiseTexture.get(), 26.0f, 22.0f, w, h, 0.0f, 0.0f, 0.0f, 1.0f, 1.0f, forte ? -6908266 : -11908534);
        }
        if (som) {
            this.barrinhas(g, dt);
        }
        long troca = agora - this.chiadoEm;
        if (ligado && troca < 300L) {
            int a = troca < 150L ? 255 : Math.round(255.0f * (float)(300L - troca) / 150.0f);
            Draw.texRound(g, NoiseTexture.get(), 26.0f, 22.0f, w, h, 0.0f, 0.0f, 0.0f, 1.0f, 1.0f, a << 24 | 0x969696);
        }
        PeleTubo.vidro(g, 26, 22, 218, 166, ligado);
        boolean pode = this.s.canControlPlayback() || this.s.canControl;
        this.s.zone("toggle_tela", 26.0f, 22.0f, w, h, this.s::togglePlay, null, pode && cur != null && ligado);
        if (!ligado) {
            return;
        }
        String ch = "CH " + (n == 0 ? "--" : String.format(Locale.ROOT, "%02d", idx + 1));
        int chW = font.m_92895_(ch);
        Retro.osd(g, font, ch, 213 - chW, 26);
        if (cur != null) {
            String[] p = this.s.splitTitle(cur);
            this.letreiro(g, font, (String)(p[1].isEmpty() ? p[0] : p[0] + " \u2014 " + p[1]), 32, 26, w - 22 - chW, -8585334, -14729438, false);
        }
        int meio = 122;
        if (st == ScreenRuntime.Status.LOADING) {
            texto = this.s.rt.downloadProgress() >= 0.0f ? Component.m_237110_((String)"cinebloco.screen.downloading", (Object[])new Object[]{Math.round(this.s.rt.downloadProgress() * 100.0f) + "%"}).getString() : PeleTubo.t("sintonizando", new Object[0]).toUpperCase(Locale.ROOT) + ".".repeat((int)(agora / 350L % 4L));
            Retro.osd(g, font, (String)texto, meio - font.m_92895_(((String)texto).replace(".", "")) / 2, 22 + h / 2 - 4);
        } else if (falha) {
            String titulo = PeleTubo.t("tv.sem_imagem", new Object[0]);
            Retro.osd(g, font, titulo, meio - font.m_92895_(titulo) / 2, 68);
            String msg = st == ScreenRuntime.Status.NO_VLC ? Component.m_237115_((String)VlcEngine.hintKey()).getString() : (st == ScreenRuntime.Status.BLOCKED ? Component.m_237115_((String)"cinebloco.status.blocked").getString() : this.s.rt.message());
            int ly = 82;
            for (FormattedCharSequence linha : font.m_92923_((FormattedText)Component.m_237113_((String)msg), w - 24)) {
                if (ly <= 136) {
                    g.m_280649_(font, linha, meio - font.m_92724_(linha) / 2 + 1, ly + 1, -14729438, false);
                    g.m_280649_(font, linha, meio - font.m_92724_(linha) / 2, ly, -8585334, false);
                    ly += 10;
                    continue;
                }
                break;
            }
        } else if (content == null && !som) {
            texto = Component.m_237115_((String)(st == ScreenRuntime.Status.OFF_AIR ? "cinebloco.screen.off_air" : (st == ScreenRuntime.Status.STANDBY ? "cinebloco.screen.standby" : "cinebloco.screen.no_signal"))).getString().toUpperCase(Locale.ROOT);
            Retro.osd(g, font, (String)texto, meio - font.m_92895_((String)texto) / 2, 22 + h / 2 - 4);
        }
        if (st == ScreenRuntime.Status.PAUSED) {
            Retro.osd(g, font, PeleTubo.t("tv.pausa", new Object[0]), 32, 37);
            int px = 35 + font.m_92895_(PeleTubo.t("tv.pausa", new Object[0]));
            for (int i = 0; i < 2; ++i) {
                g.m_280509_(px + i * 4 + 1, 38, px + i * 4 + 3, 45, -14729438);
                g.m_280509_(px + i * 4, 37, px + i * 4 + 2, 44, -8585334);
            }
        }
        if (agora - this.volumeEm < 1800L) {
            int vol = this.s.deviceMuted() ? 0 : this.s.volume();
            Retro.osd(g, font, PeleTubo.t("volume", new Object[0]), 32, 128);
            String num = String.valueOf(vol);
            Retro.osd(g, font, num, 213 - font.m_92895_(num), 128);
            int cheios = Math.round((float)vol / 5.0f);
            for (int i = 0; i < 20; ++i) {
                int x = 32 + i * 9;
                if (i < cheios) {
                    g.m_280509_(x + 1, 139, x + 7, 144, -14729438);
                    g.m_280509_(x, 138, x + 6, 143, -8585334);
                    continue;
                }
                g.m_280509_(x, 138, x + 6, 143, Draw.alpha(-8585334, 0.22f));
            }
        }
        long dur = this.s.rt.durationMs();
        long pos = this.s.rt.positionMs(ClientClock.serverNow());
        if (this.s.dragSeek && this.s.seekPreview >= 0.0f && dur > 0L) {
            pos = (long)(this.s.seekPreview * (float)dur);
        }
        if (cur == null || falha || dur < 0L) {
            return;
        }
        int by = 153;
        String a = PlayerScreen.fmt(Math.max(0L, pos));
        String b = dur > 0L ? PlayerScreen.fmt(dur) : (tocando ? PeleTubo.t("ao_vivo", new Object[0]).toUpperCase(Locale.ROOT) : "--:--");
        Retro.osd(g, font, a, 32, by);
        Retro.osd(g, font, b, 213 - font.m_92895_(b), by);
        this.barraX0 = 32 + font.m_92895_(a) + 6;
        this.barraX1 = 213 - font.m_92895_(b) - 6;
        if (dur <= 0L) {
            return;
        }
        float parte = Math.max(0.0f, Math.min(1.0f, (float)pos / (float)dur));
        if (this.s.dragSeek && this.s.seekPreview >= 0.0f) {
            parte = this.s.seekPreview;
        }
        int tracos = Math.max(1, (this.barraX1 - this.barraX0) / 6);
        int cheios = Math.round(parte * (float)tracos);
        this.barraX1 = this.barraX0 + tracos * 6 - 2;
        for (int i = 0; i < tracos; ++i) {
            g.m_280509_(this.barraX0 + i * 6, by + 1, this.barraX0 + i * 6 + 4, by + 8, i < cheios ? -8585334 : -14790616);
        }
        this.s.zone("seekbar", this.barraX0 - 3, by - 2, this.barraX1 - this.barraX0 + 6, 13.0f, () -> {}, null, ctl);
    }

    static void vidro(GuiGraphics g, int x0, int y0, int x1, int y1, boolean ligado) {
        if (ligado) {
            for (int y = y0 + 1; y < y1; y += 2) {
                g.m_280509_(x0, y, x1, y + 1, 0x22000000);
            }
        }
        g.m_280024_(x0, y0, x1, y0 + 14, 0x60000000, 0);
        g.m_280024_(x0, y1 - 14, x1, y1, 0, 0x60000000);
        Draw.hGradient(g, x0, y0, x0 + 14, y1, 0x60000000, 0);
        Draw.hGradient(g, x1 - 14, y0, x1, y1, 0, 0x60000000);
        int[] canto = new int[]{5, 3, 2, 1, 1};
        for (int i = 0; i < canto.length; ++i) {
            g.m_280509_(x0, y0 + i, x0 + canto[i], y0 + i + 1, -16382200);
            g.m_280509_(x1 - canto[i], y0 + i, x1, y0 + i + 1, -16382200);
            g.m_280509_(x0, y1 - i - 1, x0 + canto[i], y1 - i, -16382200);
            g.m_280509_(x1 - canto[i], y1 - i - 1, x1, y1 - i, -16382200);
        }
    }

    private void barrinhas(GuiGraphics g, float dt) {
        boolean tem = this.s.rt.spectrum(this.faixas);
        for (int i = 0; i < this.faixas.length; ++i) {
            float alvo = tem ? this.faixas[i] : 0.0f;
            int n = i;
            this.faixasVistas[n] = this.faixasVistas[n] + (alvo - this.faixasVistas[i]) * (1.0f - (float)Math.exp(-dt * (alvo > this.faixasVistas[i] ? 26.0f : 6.0f)));
            int acesos = 1 + Math.round(Math.min(1.0f, this.faixasVistas[i] * 1.6f) * 13.0f);
            int x = 36 + i * 11;
            for (int k = 0; k < 14; ++k) {
                int y = 142 - k * 4;
                g.m_280509_(x, y, x + 8, y + 3, k < acesos ? (k >= 11 ? -6054 : -8585334) : Draw.alpha(-8585334, 0.12f));
            }
        }
    }

    private void nome(GuiGraphics g, Font font) {
        float a;
        if (this.s.renaming && this.s.nameField != null) {
            g.m_280509_(69, 174, 177, 183, -329488);
            this.s.nameField.m_252865_(72);
            this.s.nameField.m_253211_(175);
            this.s.nameField.m_93674_(102);
            this.campoDeTexto(g, this.s.nameField, 72, 175, 102, "", -13360622, -9541540);
            return;
        }
        float f = this.s.canEdit ? this.zona("rename", 68, 173, 178, 184, this.s::startRename, (Component)Component.m_237115_((String)"cinebloco.player.rename"), true) : (a = 0.0f);
        if (a > 0.01f) {
            g.m_280509_(69, 174, 177, 183, Draw.alpha(-1, 0.25f * a));
        }
        String nome = Retro.cortar(font, this.s.be.displayName().getString(), this.s.canEdit ? 86 : 98);
        int tw = font.m_92895_(nome) + (this.s.canEdit ? 10 : 0);
        int x = 123 - tw / 2;
        Retro.texto(g, font, nome, x, 175, -13360622);
        if (this.s.canEdit) {
            int lx = x + font.m_92895_(nome) + 3;
            for (int i = 0; i < 5; ++i) {
                g.m_280509_(lx + i, 181 - i, lx + i + 2, 182 - i, -13360622);
            }
        }
    }

    private void coluna(GuiGraphics g, Font font, @Nullable MediaProgram prog, boolean ligado, float dt) {
        float al;
        float alvo;
        Retro.centro(g, font, PeleTubo.t("tv.canal", new Object[0]), 247, 18, -13360622);
        float f = alvo = prog != null && prog.size() > 0 ? ((float)prog.index() + 0.5f) / (float)prog.size() : 0.5f;
        if (this.canalPos < 0.0f) {
            this.canalPos = alvo;
        }
        this.canalPos += (alvo - this.canalPos) * (1.0f - (float)Math.exp(-dt * 9.0f));
        float ac = this.s.hover("b_canal").to(this.perto(44, 15) ? 1.0f : 0.0f);
        Retro.botao(g, 247.0f, 44.0f, 15.0f, -135.0f + 270.0f * this.canalPos, ac);
        boolean ctl = this.s.canControlPlayback();
        boolean varias = prog != null && prog.size() > 1 && !this.s.fita();
        this.s.zone("canal_prev", 229.0f, 26.0f, 18.0f, 36.0f, () -> this.s.send(ControlAction.PREV, 0L), (Component)Component.m_237115_((String)"cinebloco.gui.prev"), ctl && varias);
        this.s.zone("canal_next", 247.0f, 26.0f, 18.0f, 36.0f, () -> this.s.send(ControlAction.NEXT, 0L), (Component)Component.m_237115_((String)"cinebloco.gui.next"), ctl && varias);
        Retro.centro(g, font, PeleTubo.t("volume", new Object[0]), 247, 67, -13360622);
        float av = this.s.hover("b_vol").to(this.perto(90, 12) || this.girandoVolume ? 1.0f : 0.0f);
        Retro.botao(g, 247.0f, 90.0f, 12.0f, -135.0f + 270.0f * (this.s.deviceMuted() ? 0.0f : (float)this.s.volume() / 100.0f), av);
        if (ligado) {
            Retro.caixa(g, 226, 146, 256, 158, Draw.mix(-1910076, -7172996, 0.35f), -7172996, -593435);
        }
        if ((al = this.zona("power", 224, 144, 268, 160, () -> this.s.send(ControlAction.POWER, 0L), (Component)Component.m_237115_((String)(ligado ? "cinebloco.player.power_off" : "cinebloco.player.power_on")), this.s.canControl)) > 0.01f) {
            g.m_280509_(227, 147, 255, 157, Draw.alpha(-1, 0.25f * al));
        }
        Retro.centro(g, font, PeleTubo.t("liga", new Object[0]), 241, ligado ? 149 : 148, -13360622);
        Retro.peca(g, 258, 149, ligado ? Retro.LUZ_VERDE : Retro.LUZ_VERMELHA);
    }

    private boolean perto(int cy, int r) {
        return Math.hypot(this.s.mouseX - 247, this.s.mouseY - cy) <= (double)(r + 3);
    }

    private void videocassete(GuiGraphics g, Font font, @Nullable MediaItem cur, @Nullable MediaProgram prog, boolean ligado, boolean ctl, long agora) {
        ClientLevel mundo;
        boolean tocando = this.s.playing();
        if (cur != null) {
            MusicSource src = cur.source().isEmpty() ? MusicSource.detect(cur.url()) : MusicSource.byId(cur.source());
            g.m_280509_(21, 206, 123, 218, -14803422);
            g.m_280509_(26, 207, 118, 217, -329488);
            g.m_280509_(26, 207, 30, 217, 0xFF000000 | UiTheme.brandColor(src) & 0xFFFFFF);
            Retro.texto(g, font, Retro.cortar(font, this.s.splitTitle(cur)[0], 83), 33, 208, -14141841);
        }
        boolean pode = ctl || this.s.canControl;
        this.zona("toggle_fita", 18, 204, 126, 220, this.s::togglePlay, (Component)Component.m_237115_((String)(tocando ? "cinebloco.player.pause" : "cinebloco.player.play")), pode && cur != null);
        long dur = this.s.rt.durationMs();
        long pos = this.s.rt.positionMs(ClientClock.serverNow());
        if (this.s.dragSeek && this.s.seekPreview >= 0.0f && dur > 0L) {
            pos = (long)(this.s.seekPreview * (float)dur);
        }
        if (ligado) {
            long seg = Math.max(0L, pos) / 1000L;
            String cont = cur == null ? "-:--:--" : String.format(Locale.ROOT, "%d:%02d:%02d", Math.min(9L, seg / 3600L), seg / 60L % 60L, seg % 60L);
            Retro.texto(g, font, cont, 136, 205, -8847456);
            ScreenRuntime.Status st = this.s.rt.status();
            if (st == ScreenRuntime.Status.PLAYING) {
                for (int i = 0; i < 4; ++i) {
                    g.m_280509_(187 + i, 206 + i, 188 + i, 213 - i, -8847456);
                }
            } else if (st == ScreenRuntime.Status.PAUSED) {
                g.m_280509_(187, 206, 189, 213, -8847456);
                g.m_280509_(191, 206, 193, 213, -8847456);
            } else if (st == ScreenRuntime.Status.LOADING && agora / 300L % 2L == 0L) {
                g.m_280509_(188, 208, 192, 212, -8847456);
            }
        }
        if ((mundo = Minecraft.m_91087_().f_91073_) != null) {
            long dia = mundo.m_46468_() % 24000L;
            int ambar = ligado ? -20416 : Draw.mix(-20416, -16116208, 0.55f);
            String hh = String.format(Locale.ROOT, "%02d", (dia / 1000L + 6L) % 24L);
            String mm = String.format(Locale.ROOT, "%02d", dia % 1000L * 60L / 1000L);
            Retro.texto(g, font, hh, 136, 213, ambar);
            if (agora / 500L % 2L == 0L) {
                Retro.texto(g, font, ":", 136 + font.m_92895_(hh) + 1, 213, ambar);
            }
            Retro.texto(g, font, mm, 136 + font.m_92895_(hh) + 4, 213, ambar);
        }
        String[] ids = new String[]{"eject", "prev", "toggle", "next", "stop"};
        Runnable[] runnableArray = new Runnable[5];
        runnableArray[0] = () -> CBNetwork.sendToServer(new C2STapeOp(this.s.be.m_58899_()));
        runnableArray[1] = () -> this.s.send(ControlAction.PREV, 0L);
        runnableArray[2] = this.s::togglePlay;
        runnableArray[3] = () -> this.s.send(ControlAction.NEXT, 0L);
        runnableArray[4] = () -> this.s.send(ControlAction.STOP, 0L);
        Runnable[] acoes = runnableArray;
        String[] dicas = new String[]{"cinebloco.gui.eject", "cinebloco.gui.prev", tocando ? "cinebloco.player.pause" : "cinebloco.player.play", "cinebloco.gui.next", "cinebloco.retro.parar"};
        boolean[] podem = new boolean[]{this.s.fita() && this.s.canEdit, ctl, pode, ctl, ctl};
        for (int i = 0; i < 5; ++i) {
            boolean baixa;
            int x = 202 + i * 15;
            boolean bl = baixa = i == 2 && tocando || ids[i].equals(this.apertada) && agora - this.apertadaEm < 160L;
            if (baixa) {
                g.m_280509_(x, 204, x + 14, 220, -14935008);
                Retro.teclaVcr(g, x, 204, i == 2 && tocando ? 5 : i);
            } else if (!podem[i]) {
                g.m_280509_(x, 204, x + 14, 218, 1881153572);
            }
            float a = this.zona(ids[i], x, 204, x + 14, 220, acoes[i], (Component)Component.m_237115_((String)dicas[i]), podem[i]);
            if (!(a > 0.01f) || baixa) continue;
            g.m_280509_(x + 1, 205, x + 13, 217, Draw.alpha(-1, 0.3f * a));
        }
        float am = this.zona("settings", 18, 227, 58, 238, this.s::openSettings, (Component)Component.m_237115_((String)"cinebloco.player.settings"), true);
        if (am > 0.01f) {
            g.m_280509_(19, 228, 57, 237, Draw.alpha(-1, 0.25f * am));
        }
        Retro.centro(g, font, PeleTubo.t("tv.menu", new Object[0]), 38, 229, -13360622);
        boolean mistura = prog != null && prog.shuffle();
        RepeatMode rep = prog != null ? prog.repeat() : RepeatMode.TODOS;
        boolean varias = !this.s.fita() && this.s.queue.size() > 1;
        boolean modos = this.s.canEditQueue();
        int x = 68;
        String m = PeleTubo.t("mistura", new Object[0]);
        Retro.texto(g, font, m, x, 229, -3226968);
        int lx = x + font.m_92895_(m) + 3;
        Retro.peca(g, lx, 229, mistura ? Retro.LUZ_VERDE : Retro.LUZ_APAGADA);
        this.zona("shuffle", x - 2, 226, lx + 9, 239, () -> this.s.send(ControlAction.SHUFFLE, 0L), (Component)Component.m_237115_((String)(mistura ? "cinebloco.player.shuffle_on" : "cinebloco.player.shuffle_off")), modos && varias);
        x = lx + 16;
        String r = PeleTubo.t("repete", new Object[0]);
        Retro.texto(g, font, r, x, 229, -3226968);
        lx = x + font.m_92895_(r) + 3;
        Retro.peca(g, lx, 229, rep != RepeatMode.NENHUM ? Retro.LUZ_VERDE : Retro.LUZ_APAGADA);
        String modo = PeleTubo.t("rep." + rep.name().toLowerCase(Locale.ROOT), new Object[0]);
        Retro.texto(g, font, modo, lx + 10, 229, -6908260);
        this.zona("repeat", x - 2, 226, lx + 12 + font.m_92895_(modo), 239, () -> this.s.send(ControlAction.REPEAT, 0L), (Component)Component.m_237115_((String)("cinebloco.player.repeat_" + rep.name().toLowerCase(Locale.ROOT))), modos && !this.s.fita());
    }

    private void fitaEmBranco(GuiGraphics g, Font font, long agora) {
        if (this.s.field.m_93696_()) {
            Retro.relevo(g, 292, 215, 401, 229, -2734532, -2734532);
        }
        float lp = this.zona("paste", 298, 216, 309, 228, this.s::pasteClipboard, (Component)Component.m_237115_((String)"cinebloco.gui.paste"), !this.s.fita());
        int corLapis = Draw.mix(-9541540, -6939110, lp);
        for (int i = 0; i < 6; ++i) {
            g.m_280509_(300 + i, 225 - i, 302 + i, 226 - i, corLapis);
        }
        g.m_280509_(299, 226, 300, 227, -15461354);
        boolean edit = this.s.canEditQueue();
        String texto = this.s.field.m_94155_().strip();
        String[] ids = new String[]{"bar_play", "bar_queue"};
        boolean[] pode = new boolean[]{!this.s.fita() && (edit || !texto.isEmpty() && !PlayerScreen.looksLikeUrl(texto)), edit};
        String[] dicas = new String[]{"cinebloco.player.play_now", "cinebloco.player.queue_add_tip"};
        for (int i = 0; i < 2; ++i) {
            int x = 403 + i * 16;
            int intencao = i + 1;
            if (ids[i].equals(this.apertada) && agora - this.apertadaEm < 160L) {
                Retro.teclinhaApertada(g, x, 215, i);
            } else if (!pode[i]) {
                g.m_280509_(x, 215, x + 15, 228, 1082161256);
            }
            float a = this.zona(ids[i], x, 215, x + 15, 230, () -> this.s.submit(intencao), (Component)Component.m_237115_((String)dicas[i]), pode[i]);
            if (!(a > 0.01f)) continue;
            g.m_280509_(x + 2, 217, x + 13, 226, Draw.alpha(-1, 0.22f * a));
        }
        this.campoDeTexto(g, this.s.field, this.campoX, this.campoY, this.campoW, PeleTubo.t(this.s.fita() ? "campo_fita" : "campo", new Object[0]), -14141841, -6646650);
        String dica = this.s.importBusy() || this.s.searchBusy() ? PeleTubo.t("lendo", new Object[0]) + ".".repeat((int)(agora / 350L % 4L)) : PeleTubo.t("enter", new Object[0]);
        Retro.texto(g, font, Retro.cortar(font, dica, 140), 293, 232, -8224118);
    }

    @Override
    int alturaDaLinha() {
        return 15;
    }

    @Override
    int abas(GuiGraphics g, PlayerList lista, int x, int y, int w) {
        Font font = this.font();
        List<PlayerList.Tab> abas = lista.tabs();
        String[] nomes = new String[abas.size()];
        int total = 0;
        for (int i = 0; i < nomes.length; ++i) {
            nomes[i] = PeleTubo.nomeDaAba(abas.get(i));
            total += font.m_92895_(nomes[i]) + 4 + 1;
        }
        boolean curtas = total > 148;
        int tx = 288;
        for (int i = 0; i < nomes.length; ++i) {
            int fita;
            PlayerList.Tab aba = abas.get(i);
            boolean esta = aba == lista.tab();
            boolean simbolo = curtas && !esta;
            int tw = simbolo ? 13 : font.m_92895_(nomes[i]) + 4;
            boolean em = this.dentro(this.s.mouseX, this.s.mouseY, tx, y, tx + tw, y + 11);
            int n = esta ? -5625822 : (fita = em ? -12961216 : -15461354);
            if (simbolo) {
                Retro.etiqueta(g, font, tx, y, "", fita, tw);
                Retro.simbolo(g, switch (aba) {
                    default -> throw new IncompatibleClassChangeError();
                    case PlayerList.Tab.SEARCH -> 'l';
                    case PlayerList.Tab.QUEUE -> 'f';
                    case PlayerList.Tab.HISTORY -> 'r';
                    case PlayerList.Tab.FAVORITES -> 'c';
                }, tx + 3, y + 2, -723724);
            } else {
                Retro.etiqueta(g, font, tx, y, nomes[i], fita, tw);
            }
            this.s.zone("tab_" + aba, tx, y, tw, 11.0f, () -> lista.switchTo(aba), (Component)(simbolo ? Component.m_237113_((String)nomes[i]) : null), true);
            tx += tw + 1;
        }
        return y + 15;
    }

    private static String nomeDaAba(PlayerList.Tab aba) {
        return PeleTubo.t(switch (aba) {
            default -> throw new IncompatibleClassChangeError();
            case PlayerList.Tab.SEARCH -> "aba.busca";
            case PlayerList.Tab.QUEUE -> "aba.fila";
            case PlayerList.Tab.HISTORY -> "tv.passou";
            case PlayerList.Tab.FAVORITES -> "aba.favoritas";
        }, new Object[0]);
    }

    @Override
    void linha(GuiGraphics g, PlayerList lista, PlayerList.Linha l, int i, int x, float yy, int w, boolean atual, boolean levantada, boolean mouse) {
        Font font = this.font();
        int y = Math.round(yy);
        int dx = atual || levantada ? -5 : TORTAS[Math.floorMod(i, TORTAS.length)];
        int x0 = x + dx;
        int x1 = x + w + Math.min(0, dx);
        if (levantada) {
            g.m_280509_(x0 + 2, y + 2, x1 + 2, y + 16, 0x60000000);
        }
        Retro.caixa(g, x0, y, x1, y + 14, -14803422, -12565942, -15461354);
        g.m_280509_(x0 + 5, y + 2, x1 - 34, y + 12, atual ? -338282 : (mouse ? -1 : -329488));
        g.m_280509_(x0 + 5, y + 2, x0 + 9, y + 12, 0xFF000000 | UiTheme.brandColor(l.src()) & 0xFFFFFF);
        int tx = x0 + 12;
        if (atual) {
            for (int k = 0; k < 4; ++k) {
                g.m_280509_(tx + k, y + 3 + k, tx + k + 1, y + 10 - k, -2734532);
            }
            tx += 7;
        }
        int direita = x1 - 36;
        List<PlayerList.Acao> acoes = lista.acoes(l, i, mouse);
        if (!acoes.isEmpty()) {
            direita = this.acoesDaLinha(g, acoes, x1 - 35, y + 2, -9541540, -6939110) - 1;
        }
        String nome = l.collection() ? l.title() + " (" + l.count() + ")" : l.title();
        Retro.texto(g, font, Retro.cortar(font, nome, direita - tx), tx, y + 3, -14141841);
        Retro.direita(g, font, l.collection() ? "" : l.meta(), x1 - 4, y + 3, -3226968);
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
        int ly = y + h / 2 - 14;
        for (FormattedCharSequence linha : font.m_92923_((FormattedText)Component.m_237113_((String)a), w - 10)) {
            g.m_280649_(font, linha, x + (w - font.m_92724_(linha)) / 2, ly, -3226968, false);
            ly += 10;
        }
        if (lista.tab() == PlayerList.Tab.QUEUE && this.s.canEditQueue()) {
            for (FormattedCharSequence linha : font.m_92923_((FormattedText)Component.m_237113_((String)PeleTubo.t("vazia_dica", new Object[0])), w - 10)) {
                g.m_280649_(font, linha, x + (w - font.m_92724_(linha)) / 2, ly + 4, -6645086, false);
                ly += 10;
            }
        }
    }

    @Override
    void rolagem(GuiGraphics g, int x, int y, int w, int h, float parte, float onde) {
        int alto = Math.max(12, Math.round(165.0f * Math.min(1.0f, parte)));
        int yy = 35 + Math.round((float)(165 - alto) * onde);
        g.m_280509_(438, yy, 440, yy + alto, -3420717);
    }

    @Override
    void limpar(GuiGraphics g, PlayerList lista, int x, float yy, int w) {
        Font font = this.font();
        int y = Math.round(yy);
        boolean armado = lista.limparArmado();
        String texto = PeleTubo.t(armado ? "certeza" : "limpar", new Object[0]);
        int tw = font.m_92895_(texto) + 6;
        int tx = x + (w - tw) / 2;
        boolean em = this.dentro(this.s.mouseX, this.s.mouseY, tx, y + 2, tx + tw, y + 13);
        Retro.etiqueta(g, font, tx, y + 2, texto, armado || em ? -5625822 : -15461354, tw);
        this.s.zone("l_clear", tx, y + 2, tw, 11.0f, lista::limpar, null, true);
    }

    @Override
    void porCima(GuiGraphics g) {
        Font font = this.font();
        this.cartao(g, font, 288, 168, 436, 211);
        this.aviso(g, font, 14);
        this.dica(g, font);
    }

    @Override
    boolean mouseClicked(double mx, double my, int botao) {
        if (botao == 0 && this.s.canControl && Math.hypot(mx - 247.0, my - 90.0) <= 15.0) {
            this.girandoVolume = true;
            this.girar(mx, my);
            Retro.som((SoundEvent)CBSons.TV_VOLUME.get(), 0.4f);
            return true;
        }
        return false;
    }

    @Override
    boolean mouseDragged(double mx, double my, int botao) {
        if (!this.girandoVolume) {
            return false;
        }
        this.girar(mx, my);
        return true;
    }

    @Override
    boolean mouseReleased(double mx, double my, int botao) {
        if (!this.girandoVolume) {
            return false;
        }
        this.girandoVolume = false;
        return true;
    }

    private void girar(double mx, double my) {
        if (Math.hypot(mx - 247.0, my - 90.0) < 4.0) {
            return;
        }
        double graus = Math.toDegrees(Math.atan2(mx - 247.0, -(my - 90.0)));
        this.volume((int)Math.round(Math.max(0.0, Math.min(1.0, (graus + 135.0) / 270.0)) * 100.0));
    }

    private void volume(int v) {
        this.s.setVolume(v);
        this.volumeEm = System.currentTimeMillis();
    }

    @Override
    boolean mouseScrolled(double mx, double my, double delta) {
        boolean ctl = this.s.canControlPlayback();
        if (this.dentro(mx, my, 26, 150, 218, 166) && this.s.rt.durationMs() > 0L) {
            if (ctl) {
                this.s.send(ControlAction.SKIP, delta > 0.0 ? 5000L : -5000L);
            }
            return true;
        }
        if (Math.hypot(mx - 247.0, my - 90.0) <= 16.0 || this.dentro(mx, my, 26, 22, 218, 166) || this.dentro(mx, my, 228, 108, 266, 140)) {
            if (this.s.canControl) {
                this.volume(this.s.volume() + (delta > 0.0 ? 5 : -5));
            }
            return true;
        }
        if (Math.hypot(mx - 247.0, my - 44.0) <= 19.0) {
            if (ctl) {
                this.s.send(delta > 0.0 ? ControlAction.NEXT : ControlAction.PREV, 0L);
                Retro.som((SoundEvent)CBSons.TV_DIAL.get(), 0.4f);
            }
            return true;
        }
        return false;
    }

    @Override
    void clique(@Nullable String zona) {
        String z;
        this.apertada = z = zona == null ? "" : zona;
        this.apertadaEm = System.currentTimeMillis();
        switch (z) {
            case "canal_prev": 
            case "canal_next": {
                Retro.som((SoundEvent)CBSons.TV_DIAL.get(), 0.4f);
                break;
            }
            case "eject": 
            case "prev": 
            case "toggle": 
            case "toggle_fita": 
            case "toggle_tela": 
            case "next": 
            case "stop": 
            case "power": {
                Retro.som((SoundEvent)CBSons.VCR_TECLA.get(), 0.55f);
                break;
            }
            default: {
                Retro.som((SoundEvent)CBSons.VCR_TECLA.get(), 0.35f);
            }
        }
    }
}

