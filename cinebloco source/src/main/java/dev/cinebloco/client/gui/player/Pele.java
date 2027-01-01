/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  javax.annotation.Nullable
 *  net.minecraft.client.Minecraft
 *  net.minecraft.client.gui.Font
 *  net.minecraft.client.gui.GuiGraphics
 *  net.minecraft.client.gui.components.EditBox
 *  net.minecraft.network.chat.Component
 */
package dev.cinebloco.client.gui.player;

import dev.cinebloco.client.gui.Draw;
import dev.cinebloco.client.gui.player.Escala;
import dev.cinebloco.client.gui.player.PeleCaixa;
import dev.cinebloco.client.gui.player.PeleComputador;
import dev.cinebloco.client.gui.player.PeleProjetor;
import dev.cinebloco.client.gui.player.PeleQuadro;
import dev.cinebloco.client.gui.player.PeleRadio;
import dev.cinebloco.client.gui.player.PeleTV;
import dev.cinebloco.client.gui.player.PeleTelao;
import dev.cinebloco.client.gui.player.PeleTubo;
import dev.cinebloco.client.gui.player.PlayerList;
import dev.cinebloco.client.gui.player.PlayerScreen;
import dev.cinebloco.screen.ScreenType;
import javax.annotation.Nullable;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.network.chat.Component;

abstract class Pele {
    final PlayerScreen s;
    final int W;
    final int H;
    final Escala escala;
    int campoX;
    int campoY;
    int campoW;

    Pele(PlayerScreen s, int w, int h) {
        this.s = s;
        this.W = w;
        this.H = h;
        this.escala = new Escala(w, h);
    }

    @Nullable
    static Pele para(PlayerScreen s, @Nullable ScreenType type) {
        if (type == ScreenType.RADIO) {
            return new PeleRadio(s);
        }
        if (type == ScreenType.TV_CRT) {
            return new PeleTubo(s);
        }
        if (type != null && type.isMonitor()) {
            return new PeleComputador(s, type == ScreenType.MONITOR_PRETO);
        }
        if (type == ScreenType.PROJETOR) {
            return new PeleProjetor(s);
        }
        if (type == ScreenType.TV) {
            return new PeleTV(s);
        }
        if (type == ScreenType.TELAO) {
            return new PeleTelao(s);
        }
        if (type == ScreenType.QUADRO) {
            return new PeleQuadro(s);
        }
        if (type == ScreenType.CAIXA_SOM) {
            return new PeleCaixa(s);
        }
        return null;
    }

    Font font() {
        return Minecraft.m_91087_().f_91062_;
    }

    void escalar(int largura, int altura) {
        this.escala.medir(largura, altura);
    }

    double mx(double tela) {
        return this.escala.x(tela);
    }

    double my(double tela) {
        return this.escala.y(tela);
    }

    void aplicar(GuiGraphics g) {
        this.escala.aplicar(g);
    }

    void recortar(GuiGraphics g, int x0, int y0, int x1, int y1) {
        this.escala.recortar(g, x0, y0, x1, y1);
    }

    boolean dentro(double mx, double my, int x0, int y0, int x1, int y1) {
        return mx >= (double)x0 && mx < (double)x1 && my >= (double)y0 && my < (double)y1;
    }

    abstract void layout();

    abstract void desenhar(GuiGraphics var1);

    abstract void porCima(GuiGraphics var1);

    abstract int corDoCampo();

    abstract boolean noCampo(double var1, double var3);

    abstract int alturaDaLinha();

    boolean listaVisivel() {
        return true;
    }

    abstract int abas(GuiGraphics var1, PlayerList var2, int var3, int var4, int var5);

    abstract void linha(GuiGraphics var1, PlayerList var2, PlayerList.Linha var3, int var4, int var5, float var6, int var7, boolean var8, boolean var9, boolean var10);

    abstract void listaVazia(GuiGraphics var1, PlayerList var2, int var3, int var4, int var5, int var6);

    abstract void rolagem(GuiGraphics var1, int var2, int var3, int var4, int var5, float var6, float var7);

    abstract void limpar(GuiGraphics var1, PlayerList var2, int var3, float var4, int var5);

    abstract float parteDoTempo(double var1);

    abstract void clique(@Nullable String var1);

    void digitou() {
    }

    boolean mouseClicked(double mx, double my, int botao) {
        return false;
    }

    boolean mouseDragged(double mx, double my, int botao) {
        return false;
    }

    boolean mouseReleased(double mx, double my, int botao) {
        return false;
    }

    boolean mouseScrolled(double mx, double my, double delta) {
        return false;
    }

    boolean tecla(int tecla, int mods) {
        return false;
    }

    float zona(String id, int x0, int y0, int x1, int y1, Runnable acao, @Nullable Component dica, boolean pode) {
        boolean em = pode && this.dentro(this.s.mouseX, this.s.mouseY, x0, y0, x1, y1);
        float a = this.s.hover(id).to(em ? 1.0f : 0.0f);
        this.s.zone(id, x0, y0, x1 - x0, y1 - y0, acao, dica, pode);
        return a;
    }

    void campoDeTexto(GuiGraphics g, EditBox f, int x, int y, int w, String dica, int cor, int corDica) {
        int ini;
        Font font = this.font();
        String v = f.m_94155_();
        if (v.isEmpty() && !f.m_93696_()) {
            g.m_280056_(font, Draw.ellipsize(font, dica, Math.max(4, w)), x, y, corDica, false);
            return;
        }
        int cur = Math.max(0, Math.min(f.m_94207_(), v.length()));
        for (ini = 0; ini < cur && font.m_92895_(v.substring(ini, cur)) > w - 2; ++ini) {
        }
        String vis = font.m_92834_(v.substring(ini), w);
        String sel = f.m_94173_();
        if (!sel.isEmpty() && f.m_93696_()) {
            int a = cur - sel.length() >= 0 && v.startsWith(sel, cur - sel.length()) ? cur - sel.length() : cur;
            int s0 = Math.max(a, ini);
            int s1 = Math.min(a + sel.length(), ini + vis.length());
            if (s1 > s0) {
                g.m_280509_(x + font.m_92895_(v.substring(ini, s0)), y - 1, x + font.m_92895_(v.substring(ini, s1)), y + 9, 1715236572);
            }
        }
        g.m_280056_(font, vis, x, y, cor, false);
        if (f.m_93696_() && System.currentTimeMillis() / 300L % 2L == 0L) {
            int cx = x + font.m_92895_(v.substring(ini, Math.max(ini, Math.min(cur, ini + vis.length()))));
            g.m_280509_(cx, y - 1, cx + 1, y + 9, cor);
        }
    }

    void letreiro(GuiGraphics g, Font font, String texto, int x, int y, int largura, int cor, int sombra, boolean centro) {
        boolean rola;
        int tw = font.m_92895_(texto);
        int dx = 0;
        boolean bl = rola = tw > largura;
        if (!rola) {
            dx = centro ? (largura - tw) / 2 : 0;
        } else {
            float sobra = tw - largura + 6;
            long periodo = (long)(2600.0f + sobra * 45.0f);
            long tt = System.currentTimeMillis() % (periodo * 2L);
            float pp = tt < 1300L ? 0.0f : (tt < periodo ? (float)(tt - 1300L) / (float)(periodo - 1300L) : (tt < periodo + 1300L ? 1.0f : 1.0f - (float)(tt - periodo - 1300L) / (float)(periodo - 1300L)));
            dx = -Math.round(Draw.ease(Math.max(0.0f, Math.min(1.0f, pp))) * sobra);
            this.recortar(g, x, y - 1, x + largura, y + 10);
        }
        if (sombra != 0) {
            g.m_280056_(font, texto, x + dx + 1, y + 1, sombra, false);
        }
        g.m_280056_(font, texto, x + dx, y, cor, false);
        if (rola) {
            g.m_280618_();
        }
    }
}

