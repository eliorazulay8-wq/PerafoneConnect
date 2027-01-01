/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  javax.annotation.Nullable
 *  net.minecraft.client.gui.Font
 *  net.minecraft.client.gui.GuiGraphics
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
import dev.cinebloco.client.library.MediaLibrary;
import dev.cinebloco.client.media.ImageCache;
import dev.cinebloco.client.media.ScreenRuntime;
import dev.cinebloco.client.media.imports.MusicSource;
import dev.cinebloco.net.C2STapeOp;
import dev.cinebloco.net.CBNetwork;
import dev.cinebloco.screen.ControlAction;
import dev.cinebloco.screen.MediaItem;
import dev.cinebloco.screen.MediaProgram;
import dev.cinebloco.screen.RepeatMode;
import java.util.List;
import java.util.Locale;
import javax.annotation.Nullable;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.FormattedText;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.util.FormattedCharSequence;

final class PeleRadio
extends PeleRetro {
    private static final ResourceLocation FUNDO = CineBloco.id("textures/gui/retro/radio.png");
    private static final int DIAL_MEIO = 218;
    private static final int TRILHO_X0 = 130;
    private static final int TRILHO_X1 = 270;
    private static final int TRILHO_Y = 140;
    private static final int VOL_X = 152;
    private static final int SINT_X = 248;
    private static final int BOTAO_Y = 167;
    private static final int BOTAO_R = 14;
    private static final int TECLA_X = 130;
    private static final int TECLA_Y = 198;
    private static final int TECLA_W = 26;
    private static final int TECLA_H = 40;
    private static final int TECLA_PASSO = 28;
    private static final int FITAS_X = 286;
    private static final int FITAS_W = 121;
    private static final int FITAS_Y = 29;
    private static final int FITAS_FIM = 198;
    private static final int BRANCA_X0 = 286;
    private static final int BRANCA_Y0 = 205;
    private static final int BRANCA_X1 = 374;
    private static final int BRANCA_Y1 = 219;
    private final float[] faixas = new float[16];
    private float vu;
    private float sintonia = -1.0f;
    private float misturaPos;
    private float repetePos = -1.0f;
    private long ultimoQuadro;
    private boolean girandoVolume;
    private String apertada = "";
    private long apertadaEm;

    PeleRadio(PlayerScreen s) {
        super(s, 428, 254);
    }

    @Override
    void layout() {
        this.s.left = 0;
        this.s.top = 0;
        this.s.W = this.W;
        this.s.H = this.H;
        this.s.listX = 286;
        this.s.listY = 29;
        this.s.listW = 121;
        this.s.listH = 169;
        this.s.barY = 205;
        this.campoX = 297;
        this.campoY = 209;
        this.campoW = 74;
    }

    @Override
    int corDoCampo() {
        return -14141841;
    }

    @Override
    boolean noCampo(double mx, double my) {
        return this.dentro(mx, my, 296, 205, 374, 219);
    }

    @Override
    float parteDoTempo(double mx) {
        return (float)Math.max(0.0, Math.min(1.0, (mx - 130.0) / 140.0));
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
        g.m_280509_(4, 6, this.W + 4, this.H + 6, 0x66000000);
        g.m_280163_(FUNDO, 0, 0, 0.0f, 0.0f, this.W, this.H, this.W, this.H);
        boolean ligado = this.s.be.isOn();
        MediaItem cur = this.s.currentItem();
        MediaProgram prog = this.s.rt.program();
        ScreenRuntime.Status st = this.s.rt.status();
        boolean ctl = this.s.canControlPlayback();
        this.cima(g, font);
        this.capa(g, font, cur, prog);
        this.chavinhas(g, font, prog, dt);
        this.dial(g, font, cur, prog, st, ligado, dt);
        this.tocaFitas(g, font, cur, st, ligado);
        this.trilho(g, ctl);
        this.botoes(g, font, prog, ligado, dt);
        this.teclas(g, ctl);
        this.fitaEmBranco(g, font);
    }

    private void cima(GuiGraphics g, Font font) {
        if (this.s.renaming && this.s.nameField != null) {
            g.m_280509_(15, 6, 133, 15, -329488);
            this.s.nameField.m_252865_(19);
            this.s.nameField.m_253211_(7);
            this.s.nameField.m_93674_(110);
            this.campoDeTexto(g, this.s.nameField, 19, 7, 110, "", -13360622, -9541540);
        } else {
            float a;
            float f = this.s.canEdit ? this.zona("rename", 14, 5, 134, 16, this.s::startRename, (Component)Component.m_237115_((String)"cinebloco.player.rename"), true) : (a = 0.0f);
            if (a > 0.01f) {
                g.m_280509_(15, 6, 133, 15, Draw.alpha(-1, 0.25f * a));
            }
            Retro.texto(g, font, Retro.cortar(font, this.s.be.displayName().getString(), 108), 20, 7, -13360622);
        }
        float aj = this.zona("settings", 340, 5, 400, 16, this.s::openSettings, (Component)Component.m_237115_((String)"cinebloco.player.settings"), true);
        if (aj > 0.01f) {
            g.m_280509_(341, 6, 399, 15, Draw.alpha(-1, 0.25f * aj));
        }
        Retro.centro(g, font, PeleRadio.t("ajustes", new Object[0]), 370, 7, -13360622);
        float fx = this.zona("close", 406, 5, 420, 16, this.s::m_7379_, (Component)Component.m_237115_((String)"cinebloco.gui.close"), true);
        if (fx > 0.01f) {
            g.m_280509_(407, 6, 419, 15, Draw.alpha(-1, 0.25f * fx));
        }
        Retro.centro(g, font, "PERA", 98, 153, -13360622);
    }

    private void capa(GuiGraphics g, Font font, @Nullable MediaItem cur, @Nullable MediaProgram prog) {
        MusicSource src;
        if (cur == null) {
            return;
        }
        ImageCache.Entry e = this.s.covers.get(Covers.thumbOf(cur), 160);
        if (e != null && e.status() == ImageCache.Status.READY) {
            float[] uv = Draw.coverUv(e.width(), e.height(), 44.0f, 44.0f);
            Draw.texRound(g, e.texture(), 20.0f, 174.0f, 44.0f, 44.0f, 0.0f, uv[0], uv[1], uv[2], uv[3], -1);
        } else {
            Draw.disc(g, 42.0f, 196.0f, 9.0f, -12961216);
            Draw.disc(g, 42.0f, 196.0f, 3.0f, -15066594);
        }
        MusicSource musicSource = src = cur.source().isEmpty() ? MusicSource.detect(cur.url()) : MusicSource.byId(cur.source());
        if (prog != null && prog.size() > 1 && !this.s.fita()) {
            Retro.texto(g, font, Retro.cortar(font, Component.m_237110_((String)"cinebloco.player.position", (Object[])new Object[]{prog.index() + 1, prog.size()}).getString(), 42), 22, 221, -9541540);
        }
        Retro.texto(g, font, Retro.cortar(font, this.s.fita() ? PeleRadio.t("fita", new Object[0]) : src.label, 42), 22, 229, -6939110);
        if (!this.s.fita()) {
            boolean fav = MediaLibrary.isFavorite(cur.url());
            Retro.peca(g, 56, 169, fav ? Retro.CORACAO : Retro.CORACAO_VAZIO);
            this.zona("fav_cur", 56, 169, 69, 182, () -> this.s.toggleFavorite(cur), (Component)Component.m_237115_((String)(fav ? "cinebloco.player.unfav" : "cinebloco.player.fav")), true);
        }
    }

    private void chavinhas(GuiGraphics g, Font font, @Nullable MediaProgram prog, float dt) {
        float alvo;
        boolean mistura = prog != null && prog.shuffle();
        RepeatMode rep = prog != null ? prog.repeat() : RepeatMode.TODOS;
        boolean varias = !this.s.fita() && this.s.queue.size() > 1;
        boolean modos = this.s.canEditQueue();
        this.misturaPos += ((mistura ? 1.0f : 0.0f) - this.misturaPos) * Math.min(1.0f, dt * 18.0f);
        float f = rep == RepeatMode.NENHUM ? 0.0f : (alvo = rep == RepeatMode.UM ? 1.0f : 2.0f);
        if (this.repetePos < 0.0f) {
            this.repetePos = alvo;
        }
        this.repetePos += (alvo - this.repetePos) * Math.min(1.0f, dt * 18.0f);
        Retro.texto(g, font, PeleRadio.t("mistura", new Object[0]), 72, 176, -13360622);
        Retro.cursor(g, 72, 187, this.misturaPos, 10);
        this.zona("shuffle", 70, 174, 122, 196, () -> this.s.send(ControlAction.SHUFFLE, 0L), (Component)Component.m_237115_((String)(mistura ? "cinebloco.player.shuffle_on" : "cinebloco.player.shuffle_off")), modos && varias);
        Retro.texto(g, font, PeleRadio.t("repete", new Object[0]), 72, 204, -13360622);
        Retro.cursor(g, 72, 215, this.repetePos, 10);
        Retro.texto(g, font, PeleRadio.t("repete_marcas", new Object[0]), 75, 224, Draw.mix(-13360622, -3226968, 0.35f));
        this.zona("repeat", 70, 202, 122, 233, () -> this.s.send(ControlAction.REPEAT, 0L), (Component)Component.m_237115_((String)("cinebloco.player.repeat_" + rep.name().toLowerCase(Locale.ROOT))), modos && !this.s.fita());
    }

    private void dial(GuiGraphics g, Font font, @Nullable MediaItem cur, @Nullable MediaProgram prog, ScreenRuntime.Status st, boolean ligado, float dt) {
        Object nome;
        float nivel = 0.0f;
        if (ligado && st == ScreenRuntime.Status.PLAYING && this.s.rt.spectrum(this.faixas)) {
            float soma = 0.0f;
            for (float b : this.faixas) {
                soma += b * b;
            }
            nivel = Math.min(1.0f, (float)Math.sqrt(soma / (float)this.faixas.length) * 2.0f * (this.s.deviceMuted() ? 0.0f : (float)this.s.volume() / 100.0f));
        }
        if (this.girandoVolume) {
            nivel = Math.max(nivel, (float)this.s.volume() / 100.0f);
        }
        this.vu += (nivel - this.vu) * (1.0f - (float)Math.exp(-dt * (nivel > this.vu ? 22.0f : 3.5f)));
        double a = Math.toRadians(-34.0f + 68.0f * this.vu - 90.0f);
        Draw.line(g, 147.0f, 64.0f, 147.0f + (float)Math.cos(a) * 25.0f, 64.0f + (float)Math.sin(a) * 25.0f, 1.0f, -15461354);
        Draw.disc(g, 147.0f, 64.0f, 1.5f, -15461354);
        int n = prog == null || this.s.fita() ? 0 : prog.size();
        int idx = prog == null ? 0 : prog.index();
        for (int k = -2; k <= 2; ++k) {
            int num = idx + 1 + k;
            if (n == 0 || num < 1 || num > n) continue;
            Retro.centro(g, font, String.valueOf(num), 218 + k * 20, 32, k == 0 ? -13360622 : Draw.mix(-13360622, -874691, 0.45f));
        }
        int cor = -13360622;
        if (!ligado) {
            nome = "";
        } else if (st == ScreenRuntime.Status.LOADING) {
            nome = PeleRadio.t("sintonizando", new Object[0]) + ".".repeat((int)(System.currentTimeMillis() / 350L % 4L));
        } else if (st == ScreenRuntime.Status.ERROR || st == ScreenRuntime.Status.BLOCKED || st == ScreenRuntime.Status.NO_VLC) {
            nome = st == ScreenRuntime.Status.BLOCKED ? Component.m_237115_((String)"cinebloco.status.blocked").getString() : PeleRadio.t("chiado", new Object[0]);
            cor = -6939110;
        } else {
            String[] p;
            nome = cur == null ? PeleRadio.t("nada", new Object[0]) : ((p = this.s.splitTitle(cur))[1].isEmpty() ? p[0] : p[0] + " \u2014 " + p[1]);
        }
        this.letreiro(g, font, (String)nome, 170, 57, 96, cor, 0, true);
        if (!ligado) {
            g.m_280509_(131, 29, 269, 69, -1206250998);
        }
        boolean ctl = this.s.canControlPlayback();
        this.zona("dial_prev", 167, 29, 211, 52, () -> this.s.send(ControlAction.PREV, 0L), (Component)Component.m_237115_((String)"cinebloco.gui.prev"), ctl && n > 1);
        this.zona("dial_next", 211, 29, 269, 52, () -> this.s.send(ControlAction.NEXT, 0L), (Component)Component.m_237115_((String)"cinebloco.gui.next"), ctl && n > 1);
    }

    private void tocaFitas(GuiGraphics g, Font font, @Nullable MediaItem cur, ScreenRuntime.Status st, boolean ligado) {
        float parte;
        long dur = this.s.rt.durationMs();
        long pos = this.s.rt.positionMs(ClientClock.serverNow());
        if (this.s.dragSeek && this.s.seekPreview >= 0.0f && dur > 0L) {
            pos = (long)(this.s.seekPreview * (float)dur);
        }
        float f = parte = dur > 0L ? Math.max(0.0f, Math.min(1.0f, (float)pos / (float)dur)) : 0.0f;
        if (cur != null) {
            Retro.peca(g, 135, 85, Retro.CASSETE);
            String[] p = this.s.splitTitle(cur);
            Retro.texto(g, font, Retro.cortar(font, p[0], 78), 142, 91, -14141841);
            Retro.texto(g, font, Retro.cortar(font, p[1], 78), 142, 99, -9541540);
            this.carretel(g, 164.0f, 116.0f, 1.0f - parte, this.s.playing());
            this.carretel(g, 198.0f, 116.0f, parte, this.s.playing());
        }
        g.m_280509_(132, 82, 230, 130, 776358484);
        boolean pode = this.s.canControlPlayback() || this.s.canControl;
        this.zona("toggle_fita", 132, 82, 230, 130, this.s::togglePlay, (Component)Component.m_237115_((String)(this.s.playing() ? "cinebloco.player.pause" : "cinebloco.player.play")), pode && cur != null);
        long seg = Math.max(0L, pos) / 1000L;
        String rodas = String.format(Locale.ROOT, "%02d%02d", Math.min(99L, seg / 60L), seg % 60L);
        for (int i = 0; i < 4; ++i) {
            Retro.texto(g, font, rodas.substring(i, i + 1), 238 + i * 7, 86, -986896);
        }
        Retro.texto(g, font, PeleRadio.t("tempo", new Object[0]), 238, 99, -6908260);
        Retro.texto(g, font, dur < 0L ? "0:00" : PlayerScreen.fmt(pos), 238, 111, -3226968);
        Retro.texto(g, font, dur == 0L && st == ScreenRuntime.Status.PLAYING ? PeleRadio.t("ao_vivo", new Object[0]) : (dur > 0L ? PlayerScreen.fmt(dur) : "--:--"), 238, 120, -6908260);
    }

    private void carretel(GuiGraphics g, float cx, float cy, float cheio, boolean girando) {
        Draw.disc(g, cx, cy, 2.5f + 4.0f * cheio, -10995678);
        Draw.disc(g, cx, cy, 2.4f, -986896);
        double a = girando ? (double)System.currentTimeMillis() / 160.0 : 0.6;
        g.m_280509_((int)cx, (int)cy, (int)cx + 1, (int)cy + 1, -15461354);
        Draw.line(g, cx, cy, cx + (float)Math.cos(a) * 2.2f, cy + (float)Math.sin(a) * 2.2f, 1.0f, -15461354);
    }

    private void trilho(GuiGraphics g, boolean ctl) {
        float parte;
        long dur = this.s.rt.durationMs();
        long pos = this.s.rt.positionMs(ClientClock.serverNow());
        float f = parte = dur > 0L ? Math.max(0.0f, Math.min(1.0f, (float)pos / (float)dur)) : 0.0f;
        if (this.s.dragSeek && this.s.seekPreview >= 0.0f) {
            parte = this.s.seekPreview;
        }
        int xm = 130 + Math.round(140.0f * parte);
        for (int i = 0; i < 4; ++i) {
            g.m_280509_(xm - 3 + i, 135 + i, xm + 4 - i, 136 + i, -2734532);
        }
        g.m_280509_(xm, 139, xm + 1, 144, -2734532);
        this.s.zone("seekbar", 128.0f, 134.0f, 146.0f, 12.0f, () -> {}, null, ctl && dur > 0L);
    }

    private void botoes(GuiGraphics g, Font font, @Nullable MediaProgram prog, boolean ligado, float dt) {
        float alvo;
        float av = this.s.hover("b_vol").to(this.perto(152) || this.girandoVolume ? 1.0f : 0.0f);
        Retro.botao(g, 152.0f, 167.0f, 14.0f, -135.0f + 270.0f * (this.s.deviceMuted() ? 0.0f : (float)this.s.volume() / 100.0f), av);
        Retro.centro(g, font, PeleRadio.t("volume", new Object[0]), 152, 186, -13360622);
        float f = alvo = prog != null && prog.size() > 0 ? ((float)prog.index() + 0.5f) / (float)prog.size() : 0.5f;
        if (this.sintonia < 0.0f) {
            this.sintonia = alvo;
        }
        this.sintonia += (alvo - this.sintonia) * (1.0f - (float)Math.exp(-dt * 2.6f));
        float as = this.s.hover("b_sint").to(this.perto(248) ? 1.0f : 0.0f);
        Retro.botao(g, 248.0f, 167.0f, 14.0f, -135.0f + 270.0f * this.sintonia, as);
        Retro.centro(g, font, PeleRadio.t("sintonia", new Object[0]), 248, 186, -13360622);
        boolean ctl = this.s.canControlPlayback();
        boolean varias = prog != null && prog.size() > 1 && !this.s.fita();
        this.s.zone("sint_prev", 231.0f, 150.0f, 17.0f, 34.0f, () -> this.s.send(ControlAction.PREV, 0L), (Component)Component.m_237115_((String)"cinebloco.gui.prev"), ctl && varias);
        this.s.zone("sint_next", 248.0f, 150.0f, 17.0f, 34.0f, () -> this.s.send(ControlAction.NEXT, 0L), (Component)Component.m_237115_((String)"cinebloco.gui.next"), ctl && varias);
        Retro.centro(g, font, PeleRadio.t("liga", new Object[0]), 200, 152, -13360622);
        Retro.peca(g, 188, 161, ligado ? Retro.ALAVANCA_ON : Retro.ALAVANCA_OFF);
        if (ligado) {
            Retro.peca(g, 207, 169, Retro.LUZ_AMBAR);
        }
        this.zona("power", 184, 150, 216, 184, () -> this.s.send(ControlAction.POWER, 0L), (Component)Component.m_237115_((String)(ligado ? "cinebloco.player.power_off" : "cinebloco.player.power_on")), this.s.canControl);
    }

    private boolean perto(int cx) {
        return Math.hypot(this.s.mouseX - cx, this.s.mouseY - 167) <= 17.0;
    }

    private void teclas(GuiGraphics g, boolean ctl) {
        boolean tocando = this.s.playing();
        boolean fita = this.s.tape() && !this.s.be.hasPendrive();
        String[] ids = new String[]{"prev", "toggle", "next", "stop", "eject"};
        Runnable[] runnableArray = new Runnable[5];
        runnableArray[0] = () -> this.s.send(ControlAction.PREV, 0L);
        runnableArray[1] = this.s::togglePlay;
        runnableArray[2] = () -> this.s.send(ControlAction.NEXT, 0L);
        runnableArray[3] = () -> this.s.send(ControlAction.STOP, 0L);
        runnableArray[4] = () -> CBNetwork.sendToServer(new C2STapeOp(this.s.be.m_58899_()));
        Runnable[] acoes = runnableArray;
        String[] dicas = new String[]{"cinebloco.gui.prev", tocando ? "cinebloco.player.pause" : "cinebloco.player.play", "cinebloco.gui.next", "cinebloco.retro.parar", "cinebloco.gui.eject"};
        boolean[] pode = new boolean[]{ctl, ctl || this.s.canControl, ctl, ctl, fita && this.s.canEdit};
        long agora = System.currentTimeMillis();
        for (int i = 0; i < 5; ++i) {
            boolean baixa;
            int x = 130 + i * 28;
            boolean bl = baixa = i == 1 && tocando || ids[i].equals(this.apertada) && agora - this.apertadaEm < 160L;
            if (baixa) {
                Retro.teclaApertada(g, x, 198, i == 1 && tocando ? 5 : i);
            } else if (!pode[i]) {
                g.m_280509_(x, 198, x + 26, 236, 1082161256);
            }
            float a = this.zona(ids[i], x, 198, x + 26, 238, acoes[i], (Component)Component.m_237115_((String)dicas[i]), pode[i]);
            if (!(a > 0.01f) || baixa) continue;
            g.m_280509_(x + 2, 200, x + 26 - 2, 234, Draw.alpha(-1, 0.22f * a));
        }
    }

    private void fitaEmBranco(GuiGraphics g, Font font) {
        boolean foco = this.s.field.m_93696_();
        if (foco) {
            Retro.relevo(g, 285, 204, 375, 220, -2734532, -2734532);
        }
        float lp = this.zona("paste", 286, 207, 296, 219, this.s::pasteClipboard, (Component)Component.m_237115_((String)"cinebloco.gui.paste"), !this.s.fita());
        int corLapis = Draw.mix(-9541540, -6939110, lp);
        for (int i = 0; i < 6; ++i) {
            g.m_280509_(288 + i, 215 - i, 290 + i, 216 - i, corLapis);
        }
        g.m_280509_(287, 216, 288, 217, -15461354);
        boolean edit = this.s.canEditQueue();
        String texto = this.s.field.m_94155_().strip();
        long agora = System.currentTimeMillis();
        String[] ids = new String[]{"bar_play", "bar_queue"};
        boolean[] pode = new boolean[]{!this.s.fita() && (edit || !texto.isEmpty() && !PlayerScreen.looksLikeUrl(texto)), edit};
        String[] dicas = new String[]{"cinebloco.player.play_now", "cinebloco.player.queue_add_tip"};
        for (int i = 0; i < 2; ++i) {
            int x = 377 + i * 16;
            int intencao = i + 1;
            if (ids[i].equals(this.apertada) && agora - this.apertadaEm < 160L) {
                Retro.teclinhaApertada(g, x, 205, i);
            } else if (!pode[i]) {
                g.m_280509_(x, 205, x + 15, 218, 1082161256);
            }
            float a = this.zona(ids[i], x, 205, x + 15, 220, () -> this.s.submit(intencao), (Component)Component.m_237115_((String)dicas[i]), pode[i]);
            if (!(a > 0.01f)) continue;
            g.m_280509_(x + 2, 207, x + 13, 216, Draw.alpha(-1, 0.22f * a));
        }
        this.campoDeTexto(g, this.s.field, this.campoX, this.campoY, this.campoW, PeleRadio.t(this.s.fita() ? "campo_fita" : "campo", new Object[0]), -14141841, -6646650);
        String dica = this.s.importBusy() || this.s.searchBusy() ? PeleRadio.t("lendo", new Object[0]) + ".".repeat((int)(agora / 350L % 4L)) : PeleRadio.t("enter", new Object[0]);
        Draw.text(g, font, dica, 286.0f, 225.0f, -10462642, 0.75f, false);
    }

    @Override
    int alturaDaLinha() {
        return 13;
    }

    @Override
    int abas(GuiGraphics g, PlayerList lista, int x, int y, int w) {
        Font font = this.font();
        List<PlayerList.Tab> abas = lista.tabs();
        String[] nomes = new String[abas.size()];
        int total = 0;
        for (int i = 0; i < nomes.length; ++i) {
            nomes[i] = PeleRadio.nomeDaAba(abas.get(i));
            total += font.m_92895_(nomes[i]) + 4 + 1;
        }
        boolean curtas = total > 132;
        int tx = 281;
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
        return y + 14;
    }

    private static String nomeDaAba(PlayerList.Tab aba) {
        return PeleRadio.t(switch (aba) {
            default -> throw new IncompatibleClassChangeError();
            case PlayerList.Tab.SEARCH -> "aba.busca";
            case PlayerList.Tab.QUEUE -> "aba.fila";
            case PlayerList.Tab.HISTORY -> "aba.tocadas";
            case PlayerList.Tab.FAVORITES -> "aba.favoritas";
        }, new Object[0]);
    }

    @Override
    void linha(GuiGraphics g, PlayerList lista, PlayerList.Linha l, int i, int x, float yy, int w, boolean atual, boolean levantada, boolean mouse) {
        Font font = this.font();
        int y = Math.round(yy);
        int x0 = atual || levantada ? x - 4 : x;
        int x1 = x + w;
        if (levantada) {
            g.m_280509_(x0 + 2, y + 2, x1 + 2, y + 14, 0x60000000);
        }
        Retro.caixa(g, x0, y, x1, y + 12, -14144976, -12565942, -15461354);
        int papel = atual ? -338282 : (mouse ? -526 : -988976);
        g.m_280509_(x0 + 2, y + 1, x1 - 24, y + 11, papel);
        g.m_280509_(x0 + 2, y + 1, x0 + 5, y + 11, 0xFF000000 | UiTheme.brandColor(l.src()) & 0xFFFFFF);
        int tx = x0 + 8;
        if (atual) {
            for (int k = 0; k < 4; ++k) {
                g.m_280509_(tx + k, y + 3 + k, tx + k + 1, y + 10 - k, -2734532);
            }
            tx += 7;
        }
        int direita = x1 - 26;
        List<PlayerList.Acao> acoes = lista.acoes(l, i, mouse);
        if (!acoes.isEmpty()) {
            direita = this.acoesDaLinha(g, acoes, x1 - 25, y + 1, -9541540, -6939110) - 1;
        }
        String nome = l.collection() ? l.title() + " (" + l.count() + ")" : l.title();
        Retro.texto(g, font, Retro.cortar(font, nome, direita - tx), tx, y + 2, -14141841);
        String meta = l.collection() ? "" : l.meta();
        Retro.direita(g, font, meta, x1 - 2, y + 2, -3226968);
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
            for (FormattedCharSequence linha : font.m_92923_((FormattedText)Component.m_237113_((String)PeleRadio.t("vazia_dica", new Object[0])), w - 10)) {
                g.m_280649_(font, linha, x + (w - font.m_92724_(linha)) / 2, ly + 4, -6649232, false);
                ly += 10;
            }
        }
    }

    @Override
    void rolagem(GuiGraphics g, int x, int y, int w, int h, float parte, float onde) {
        int alto = Math.max(12, Math.round(155.0f * Math.min(1.0f, parte)));
        int yy = 43 + Math.round((float)(155 - alto) * onde);
        g.m_280509_(410, yy, 412, yy + alto, -3891116);
    }

    @Override
    void limpar(GuiGraphics g, PlayerList lista, int x, float yy, int w) {
        Font font = this.font();
        int y = Math.round(yy);
        boolean armado = lista.limparArmado();
        String texto = PeleRadio.t(armado ? "certeza" : "limpar", new Object[0]);
        int tw = font.m_92895_(texto) + 6;
        int tx = x + (w - tw) / 2;
        boolean em = this.dentro(this.s.mouseX, this.s.mouseY, tx, y + 1, tx + tw, y + 12);
        Retro.etiqueta(g, font, tx, y + 1, texto, armado || em ? -5625822 : -15461354, tw);
        this.s.zone("l_clear", tx, y + 1, tw, 11.0f, lista::limpar, null, true);
    }

    @Override
    void porCima(GuiGraphics g) {
        Font font = this.font();
        this.cartao(g, font, 282, 158, 410, 200);
        this.aviso(g, font, 22);
        this.dica(g, font);
    }

    @Override
    boolean mouseClicked(double mx, double my, int botao) {
        if (botao == 0 && this.s.canControl && Math.hypot(mx - 152.0, my - 167.0) <= 17.0) {
            this.girandoVolume = true;
            this.girar(mx, my);
            Retro.som((SoundEvent)CBSons.RADIO_VOLUME.get(), 0.4f);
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
        double graus = Math.toDegrees(Math.atan2(mx - 152.0, -(my - 167.0)));
        if (Math.hypot(mx - 152.0, my - 167.0) < 4.0) {
            return;
        }
        this.s.setVolume((int)Math.round(Math.max(0.0, Math.min(1.0, (graus + 135.0) / 270.0)) * 100.0));
    }

    @Override
    boolean mouseScrolled(double mx, double my, double delta) {
        boolean ctl = this.s.canControlPlayback();
        if (Math.hypot(mx - 152.0, my - 167.0) <= 18.0 || this.dentro(mx, my, 18, 28, 120, 164)) {
            if (this.s.canControl) {
                this.s.setVolume(this.s.volume() + (delta > 0.0 ? 5 : -5));
            }
            return true;
        }
        if (Math.hypot(mx - 248.0, my - 167.0) <= 18.0 || this.dentro(mx, my, 128, 26, 272, 72)) {
            if (ctl) {
                this.s.send(delta > 0.0 ? ControlAction.NEXT : ControlAction.PREV, 0L);
                Retro.som((SoundEvent)CBSons.RADIO_SINTONIA.get(), 0.4f);
            }
            return true;
        }
        if (this.dentro(mx, my, 128, 134, 274, 146) && this.s.rt.durationMs() > 0L) {
            if (ctl) {
                this.s.send(ControlAction.SKIP, delta > 0.0 ? 5000L : -5000L);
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
            case "prev": {
                Retro.som((SoundEvent)CBSons.RADIO_VOLTAR.get(), 0.5f);
                break;
            }
            case "toggle": 
            case "toggle_fita": {
                Retro.som((SoundEvent)CBSons.RADIO_TOCAR.get(), 0.5f);
                break;
            }
            case "next": {
                Retro.som((SoundEvent)CBSons.RADIO_AVANCAR.get(), 0.5f);
                break;
            }
            case "stop": {
                Retro.som((SoundEvent)CBSons.RADIO_PARAR.get(), 0.5f);
                break;
            }
            case "eject": {
                Retro.som((SoundEvent)CBSons.RADIO_EJETAR.get(), 0.5f);
                break;
            }
            case "dial_prev": 
            case "dial_next": 
            case "sint_prev": 
            case "sint_next": {
                Retro.som((SoundEvent)CBSons.RADIO_SINTONIA.get(), 0.4f);
                break;
            }
            case "shuffle": 
            case "repeat": 
            case "power": {
                Retro.som((SoundEvent)CBSons.RADIO_VOLUME.get(), 0.5f);
                break;
            }
            default: {
                Retro.som((SoundEvent)CBSons.VCR_TECLA.get(), 0.4f);
            }
        }
    }
}

