/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  javax.annotation.Nullable
 *  net.minecraft.client.gui.Font
 *  net.minecraft.client.gui.GuiGraphics
 *  net.minecraft.network.chat.Component
 *  net.minecraft.network.chat.FormattedText
 *  net.minecraft.sounds.SoundEvent
 *  net.minecraft.util.FormattedCharSequence
 */
package dev.cinebloco.client.gui.player;

import dev.cinebloco.CBSons;
import dev.cinebloco.client.gui.Draw;
import dev.cinebloco.client.gui.player.CbScreen;
import dev.cinebloco.client.gui.player.Pele;
import dev.cinebloco.client.gui.player.PlayerList;
import dev.cinebloco.client.gui.player.PlayerScreen;
import dev.cinebloco.client.gui.player.Retro;
import dev.cinebloco.client.media.imports.ImportResult;
import dev.cinebloco.client.media.imports.MusicSource;
import java.util.List;
import javax.annotation.Nullable;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.FormattedText;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.util.FormattedCharSequence;

abstract class PeleRetro
extends Pele {
    private String dicaDe = "";
    private long dicaDesde;

    PeleRetro(PlayerScreen s, int w, int h) {
        super(s, w, h);
    }

    @Override
    void clique(@Nullable String zona) {
        Retro.som((SoundEvent)CBSons.VCR_TECLA.get(), 0.45f);
    }

    int acoesDaLinha(GuiGraphics g, List<PlayerList.Acao> acoes, int direita, int y, int corNormal, int corMouse) {
        int x = direita;
        for (PlayerList.Acao a : acoes) {
            char simb;
            boolean em = this.dentro(this.s.mouseX, this.s.mouseY, x -= 11, y, x + 11, y + 11);
            switch (a.tipo()) {
                default: {
                    throw new IncompatibleClassChangeError();
                }
                case REMOVER: 
                case ESQUECER: {
                    char c = 'x';
                    break;
                }
                case GUARDAR: {
                    char c = '+';
                    break;
                }
                case FAVORITO: {
                    char c = simb = 'c';
                }
            }
            int cor = a.tipo() == PlayerList.Acao.Tipo.FAVORITO && a.ligada() ? -2734532 : (!a.pode() ? Draw.alpha(corNormal, 0.4f) : (em ? corMouse : corNormal));
            Retro.simbolo(g, simb, x + 2, y + 2, cor);
            this.s.zone(a.id(), x, y, 11.0f, 11.0f, a.acao(), a.dica(), a.pode());
        }
        return x;
    }

    void cartao(GuiGraphics g, Font font, int x0, int y0, int x1, int y1) {
        int ly;
        boolean lendo = this.s.importBusy();
        ImportResult r = this.s.card;
        String erro = this.s.cardError;
        boolean mostra = !(!lendo && r == null && erro == null || this.s.field.m_94155_().isBlank() && !lendo);
        this.s.list.areaDoCartao(mostra, x0, y0, x1 - x0, y1 - y0);
        if (!mostra) {
            return;
        }
        int cabe = x1 - x0 - 10;
        this.s.zone("card_bg", x0, y0, x1 - x0, y1 - y0, () -> {}, null, true);
        g.m_280509_(x0 + 2, y0 + 2, x1 + 2, y1 + 2, 0x60000000);
        Retro.caixa(g, x0, y0, x1, y1, -988976, -1304, -3753316);
        for (ly = y0 + 13; ly < y1 - 14; ly += 10) {
            g.m_280509_(x0 + 4, ly, x1 - 4, ly + 1, -5194032);
        }
        if (lendo) {
            Retro.texto(g, font, Retro.cortar(font, Component.m_237110_((String)"cinebloco.player.reading", (Object[])new Object[]{MusicSource.detect((String)this.s.cardUrlPending()).label}).getString() + ".".repeat((int)(System.currentTimeMillis() / 350L % 4L)), cabe), x0 + 5, y0 + 4, -14141841);
            return;
        }
        if (erro != null) {
            ly = y0 + 4;
            for (FormattedCharSequence linha : font.m_92923_((FormattedText)Component.m_237110_((String)"cinebloco.player.import_failed", (Object[])new Object[]{erro}), cabe - 12)) {
                if (ly > y1 - 10) break;
                g.m_280649_(font, linha, x0 + 5, ly, -6939110, false);
                ly += 10;
            }
            Retro.simbolo(g, 'x', x1 - 11, y0 + 3, -9541540);
            this.s.zone("card_close", x1 - 13, y0 + 1, 11.0f, 11.0f, () -> this.s.field.m_94144_(""), null, true);
            return;
        }
        Retro.texto(g, font, Retro.cortar(font, r.title(), cabe), x0 + 5, y0 + 4, -14141841);
        Object sub = r.subtitle();
        if (r.collection()) {
            String n = Component.m_237110_((String)"cinebloco.player.tracks", (Object[])new Object[]{Math.max(r.total(), r.items().size())}).getString();
            sub = ((String)sub).isEmpty() ? n : (String)sub + " \u00b7 " + n;
        } else if (!r.items().isEmpty() && r.items().get(0).hintMs() > 0L) {
            sub = (String)sub + " \u00b7 " + PlayerScreen.fmt(r.items().get(0).hintMs());
        }
        Retro.texto(g, font, Retro.cortar(font, (String)sub, cabe), x0 + 5, y0 + 14, -9541540);
        boolean edit = this.s.canEditQueue();
        String tocar = Component.m_237115_((String)"cinebloco.retro.tocar").getString();
        String guardar = Component.m_237115_((String)"cinebloco.retro.guardar").getString();
        int bw = font.m_92895_(tocar) + 8;
        int bx = x0 + 5;
        boolean em1 = edit && this.dentro(this.s.mouseX, this.s.mouseY, bx, y1 - 14, bx + bw, y1 - 3);
        Retro.etiqueta(g, font, bx, y1 - 14, tocar, em1 ? -3657176 : -5625822, bw);
        this.s.zone("card_play", bx, y1 - 14, bw, 11.0f, () -> this.s.submitCard(1), null, edit);
        int gx = bx + bw + 3;
        int gw = font.m_92895_(guardar) + 8;
        boolean em2 = edit && this.dentro(this.s.mouseX, this.s.mouseY, gx, y1 - 14, gx + gw, y1 - 3);
        Retro.etiqueta(g, font, gx, y1 - 14, guardar, em2 ? -12961216 : -15461354, gw);
        this.s.zone("card_queue", gx, y1 - 14, gw, 11.0f, () -> this.s.submitCard(2), null, edit);
    }

    void aviso(GuiGraphics g, Font font, int y0) {
        if (this.s.toast == null) {
            return;
        }
        long desde = System.currentTimeMillis() - this.s.toastAt;
        if (desde > 3200L) {
            this.s.toast = null;
            return;
        }
        String texto = Retro.cortar(font, this.s.toast.getString(), 250);
        int tw = font.m_92895_(texto) + 10;
        int x = (this.W - tw) / 2;
        int y = y0 - Math.round(8.0f * (1.0f - Math.min(1.0f, (float)desde / 160.0f)));
        g.m_280509_(x + 1, y + 2, x + tw + 1, y + 13, 0x60000000);
        Retro.etiqueta(g, font, x, y, texto, this.s.toastOk ? -15461354 : -5625822, tw);
    }

    void dica(GuiGraphics g, Font font) {
        String id;
        CbScreen.Zone z = this.s.zoneAt(this.s.mouseX, this.s.mouseY);
        String string = id = z == null ? "" : z.id();
        if (!id.equals(this.dicaDe)) {
            this.dicaDe = id;
            this.dicaDesde = System.currentTimeMillis();
        }
        if (z == null || z.tip() == null || System.currentTimeMillis() - this.dicaDesde < 450L) {
            return;
        }
        String texto = (z.enabled() ? z.tip() : Component.m_237115_((String)this.s.denyKey(z.id()))).getString();
        int tw = font.m_92895_(texto) + 8;
        int tx = Math.max(2, Math.min(this.W - tw - 2, this.s.mouseX - tw / 2));
        int ty = this.s.mouseY + 14 > this.H - 14 ? this.s.mouseY - 15 : this.s.mouseY + 12;
        g.m_280168_().m_85836_();
        g.m_280168_().m_252880_(0.0f, 0.0f, 400.0f);
        g.m_280509_(tx + 1, ty + 1, tx + tw + 1, ty + 13, 0x60000000);
        Retro.caixa(g, tx, ty, tx + tw, ty + 12, -988976, -1304, -3753316);
        Retro.texto(g, font, texto, tx + 4, ty + 2, -13360622);
        g.m_280168_().m_85849_();
    }
}

