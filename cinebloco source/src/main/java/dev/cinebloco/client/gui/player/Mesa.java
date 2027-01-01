/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  javax.annotation.Nullable
 *  net.minecraft.client.Minecraft
 *  net.minecraft.client.gui.Font
 *  net.minecraft.client.gui.GuiGraphics
 *  net.minecraft.client.gui.components.EditBox
 *  net.minecraft.client.multiplayer.ClientLevel
 *  net.minecraft.client.resources.sounds.SimpleSoundInstance
 *  net.minecraft.client.resources.sounds.SoundInstance
 *  net.minecraft.network.chat.Component
 *  net.minecraft.network.chat.FormattedText
 *  net.minecraft.network.chat.Style
 *  net.minecraft.resources.ResourceLocation
 *  net.minecraft.sounds.SoundEvent
 *  net.minecraft.util.FormattedCharSequence
 */
package dev.cinebloco.client.gui.player;

import dev.cinebloco.CineBloco;
import dev.cinebloco.client.gui.Draw;
import dev.cinebloco.client.gui.player.CbScreen;
import dev.cinebloco.client.peraos.Glifo;
import java.util.List;
import java.util.Locale;
import java.util.function.IntConsumer;
import javax.annotation.Nullable;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.FormattedText;
import net.minecraft.network.chat.Style;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.util.FormattedCharSequence;

final class Mesa {
    static final int W = 540;
    static final int H = 330;
    static final int SX = 8;
    static final int SY = 6;
    static final int SW = 524;
    static final int SH = 295;
    static final int BARRA = 12;
    static final int TITULO = 12;
    static final int DOCK_H = 30;
    static final int DOCK_Y = 268;
    private static final SoundEvent MOUSE = SoundEvent.m_262824_((ResourceLocation)CineBloco.id("aparelho.pc_mouse"));
    private static final SoundEvent TECLA = SoundEvent.m_262824_((ResourceLocation)CineBloco.id("aparelho.pc_tecla"));
    private static final String[] PERA = new String[]{"....#..", "...#...", "..###..", "..###..", ".#####.", "#######", "#######", "#######", ".#####."};
    private static final int[][] CANTOS = new int[16][];
    final CbScreen tela;
    final boolean escuro;
    private final ResourceLocation monitor;
    private final ResourceLocation papel;
    final int janela;
    final int barraTitulo;
    final int bordaJanela;
    final int texto;
    final int fraco;
    final int apagado;
    final int fio;
    final int lateral;
    final int grupo;
    final int campo;
    final int campoBorda;
    final int botao;
    final int trilho;
    final int barraFundo;
    final int barraTexto;
    final int dockFundo;
    final int dockBorda;
    final int linhaMouse;
    final int linhaPar;
    final int balao;
    final int balaoBorda;
    final int realce;
    final int sobreRealce = -1;
    final int perigo;
    final int certo;
    static final int VERMELHO = -41129;
    static final int AMARELO = -82898;
    static final int VERDE = -14104512;

    Mesa(CbScreen tela, boolean escuro) {
        this(tela, escuro, 0);
    }

    Mesa(CbScreen tela, boolean escuro, int realceProprio) {
        this.tela = tela;
        this.realce = realceProprio != 0 ? realceProprio : (escuro ? -12743681 : -13665034);
        this.escuro = escuro;
        this.monitor = CineBloco.id("textures/gui/mesa/monitor_" + (escuro ? "preto" : "prata") + ".png");
        this.papel = CineBloco.id("textures/peraos/papel_" + (escuro ? "noite" : "aurora") + "_mesa.png");
        if (escuro) {
            this.janela = -14276820;
            this.barraTitulo = -13487302;
            this.bordaJanela = -15855854;
            this.texto = -855308;
            this.fraco = -6118484;
            this.apagado = -10263442;
            this.fio = -12763578;
            this.lateral = -13882061;
            this.grupo = -13618888;
            this.campo = -15000544;
            this.campoBorda = -11908268;
            this.botao = -12237234;
            this.trilho = -11908268;
            this.barraFundo = -669377760;
            this.barraTexto = -855308;
            this.dockFundo = -1473631439;
            this.dockBorda = 0x50FFFFFF;
            this.linhaMouse = -13355716;
            this.linhaPar = -14079441;
            this.balao = -180733118;
            this.balaoBorda = -10855578;
            this.perigo = -38045;
            this.certo = -12791696;
        } else {
            this.janela = -657929;
            this.barraTitulo = -1644822;
            this.bordaJanela = -6315864;
            this.texto = -14869215;
            this.fraco = -9671306;
            this.apagado = -5526348;
            this.fio = -2960423;
            this.lateral = -1447443;
            this.grupo = -1;
            this.campo = -1;
            this.campoBorda = -4013110;
            this.botao = -1;
            this.trilho = -3157802;
            this.barraFundo = -655035146;
            this.barraTexto = -14869215;
            this.dockFundo = -1460473099;
            this.dockBorda = -2130706433;
            this.linhaMouse = -1578772;
            this.linhaPar = -1052686;
            this.balao = -167772161;
            this.balaoBorda = -4934211;
            this.perigo = -2542549;
            this.certo = -14703024;
        }
    }

    private static int[] canto(int r) {
        if (CANTOS[r] == null) {
            int[] v = new int[r];
            double c = (double)r - 0.5;
            double lim = ((double)r - 0.2) * ((double)r - 0.2);
            for (int i = 0; i < r; ++i) {
                int x;
                for (x = 0; x < r && ((double)x - c) * ((double)x - c) + ((double)i - c) * ((double)i - c) > lim; ++x) {
                }
                v[i] = x;
            }
            Mesa.CANTOS[r] = v;
        }
        return CANTOS[r];
    }

    static void redondo(GuiGraphics g, int x, int y, int w, int h, int r, int cor, boolean cima, boolean baixo) {
        if (w <= 0 || h <= 0) {
            return;
        }
        if ((r = Math.max(0, Math.min(Math.min(r, 15), Math.min(w, h) / 2))) == 0 || !cima && !baixo) {
            g.m_280509_(x, y, x + w, y + h, cor);
            return;
        }
        int[] c = Mesa.canto(r);
        g.m_280509_(x, y + (cima ? r : 0), x + w, y + h - (baixo ? r : 0), cor);
        for (int i = 0; i < r; ++i) {
            if (cima) {
                g.m_280509_(x + c[i], y + i, x + w - c[i], y + i + 1, cor);
            }
            if (!baixo) continue;
            g.m_280509_(x + c[i], y + h - 1 - i, x + w - c[i], y + h - i, cor);
        }
    }

    static void redondo(GuiGraphics g, int x, int y, int w, int h, int r, int cor) {
        Mesa.redondo(g, x, y, w, h, r, cor, true, true);
    }

    static void caixa(GuiGraphics g, int x, int y, int w, int h, int r, int fundo, int borda) {
        Mesa.redondo(g, x, y, w, h, r, borda);
        Mesa.redondo(g, x + 1, y + 1, w - 2, h - 2, Math.max(0, r - 1), fundo);
    }

    static void disco(GuiGraphics g, int cx, int cy, int r, int cor) {
        Mesa.redondo(g, cx - r, cy - r, r * 2 + 1, r * 2 + 1, r, cor);
    }

    static void sombra(GuiGraphics g, int x, int y, int w, int h) {
        for (int i = 1; i <= 3; ++i) {
            Mesa.redondo(g, x - i, y - i + 3, w + i * 2, h + i * 2, 4 + i, 0x16000000);
        }
    }

    static void texto(GuiGraphics g, Font font, String s, int x, int y, int cor) {
        g.m_280056_(font, s, x, y, cor, false);
    }

    static void centro(GuiGraphics g, Font font, String s, int cx, int y, int cor) {
        g.m_280056_(font, s, cx - font.m_92895_(s) / 2, y, cor, false);
    }

    static void direita(GuiGraphics g, Font font, String s, int x1, int y, int cor) {
        g.m_280056_(font, s, x1 - font.m_92895_(s), y, cor, false);
    }

    private static Component gordo(String s) {
        return Component.m_237113_((String)s).m_130948_(Style.f_131099_.m_131136_(Boolean.valueOf(true)));
    }

    static int larguraNegrito(Font font, String s) {
        return font.m_92852_((FormattedText)Mesa.gordo(s));
    }

    static void negrito(GuiGraphics g, Font font, String s, int x, int y, int cor) {
        g.m_280614_(font, Mesa.gordo(s), x, y, cor, false);
    }

    static String cortar(Font font, String s, int largura) {
        return Draw.ellipsize(font, s, Math.max(4, largura));
    }

    static String cortarNegrito(Font font, String s, int largura) {
        if (Mesa.larguraNegrito(font, s) <= largura) {
            return s;
        }
        String r = s;
        while (r.length() > 1 && Mesa.larguraNegrito(font, r + "...") > largura) {
            r = r.substring(0, r.length() - 1);
        }
        return r.stripTrailing() + "...";
    }

    static void glifo(GuiGraphics g, Glifo gl, int x, int y, int cor) {
        gl.desenhar(g, (float)x, (float)y, 1.0f, cor);
    }

    static void pera(GuiGraphics g, int x, int y, int cor) {
        for (int j = 0; j < PERA.length; ++j) {
            String l = PERA[j];
            for (int i = 0; i < l.length(); ++i) {
                if (l.charAt(i) != '#') continue;
                g.m_280509_(x + i, y + j, x + i + 1, y + j + 1, cor);
            }
        }
    }

    static void esperando(GuiGraphics g, int cx, int cy, int cor) {
        int vez = (int)(System.currentTimeMillis() / 90L % 8L);
        for (int i = 0; i < 8; ++i) {
            double a = Math.PI * 2 * (double)i / 8.0;
            int x = cx + (int)Math.round(Math.cos(a) * 6.0);
            int y = cy + (int)Math.round(Math.sin(a) * 6.0);
            float forca = 1.0f - (float)Math.floorMod(vez - i, 8) / 8.0f;
            g.m_280509_(x - 1, y - 1, x + 1, y + 1, Draw.alpha(cor, 0.2f + 0.8f * forca));
        }
    }

    void fundo(GuiGraphics g) {
        g.m_280509_(4, 6, 544, 328, 0x40000000);
        g.m_280163_(this.monitor, 0, 0, 0.0f, 0.0f, 540, 330, 540, 330);
        g.m_280163_(this.papel, 8, 6, 0.0f, 0.0f, 524, 295, 524, 295);
    }

    static String hora() {
        ClientLevel mundo = Minecraft.m_91087_().f_91073_;
        long dia = mundo == null ? 6000L : mundo.m_46468_() % 24000L;
        return String.format(Locale.ROOT, "%02d:%02d", (dia / 1000L + 6L) % 24L, dia % 1000L * 60L / 1000L);
    }

    int barraDeMenus(GuiGraphics g, Font font, boolean menuAberto, Runnable naPera) {
        g.m_280509_(8, 6, 532, 18, this.barraFundo);
        float a = this.zona("pera", 10, 6, 24, 18, naPera, null, true);
        if (menuAberto || a > 0.01f) {
            Mesa.redondo(g, 11, 7, 13, 10, 2, Draw.alpha(this.realce, menuAberto ? 1.0f : 0.25f * a));
        }
        Mesa.pera(g, 14, 7, menuAberto ? -1 : this.barraTexto);
        String h = Mesa.hora();
        int hx = 525 - font.m_92895_(h);
        Mesa.texto(g, font, h, hx, 8, this.barraTexto);
        return hx - 8;
    }

    int[] menu(GuiGraphics g, Font font, List<ItemDeMenu> itens, Runnable fechar) {
        int w = 60;
        for (ItemDeMenu itemDeMenu : itens) {
            if (itemDeMenu.nome() == null) continue;
            w = Math.max(w, font.m_92895_(itemDeMenu.nome()) + 20);
        }
        int h = 6;
        for (ItemDeMenu it : itens) {
            h += it.nome() == null ? 5 : 12;
        }
        int n = 11;
        int y = 19;
        Mesa.sombra(g, n, y, w, h);
        Mesa.caixa(g, n, y, w, h, 4, this.balao, this.balaoBorda);
        this.tela.zone("menu_fundo", n, y, w, h, () -> {}, null, true);
        int ly = y + 3;
        for (int i = 0; i < itens.size(); ++i) {
            boolean em;
            ItemDeMenu it = itens.get(i);
            if (it.nome() == null) {
                g.m_280509_(n + 6, ly + 2, n + w - 6, ly + 3, this.fio);
                ly += 5;
                continue;
            }
            boolean bl = em = it.pode() && this.tela.mouseX >= n + 2 && this.tela.mouseX < n + w - 2 && this.tela.mouseY >= ly && this.tela.mouseY < ly + 12;
            if (em) {
                Mesa.redondo(g, n + 3, ly, w - 6, 12, 3, this.realce);
            }
            Mesa.texto(g, font, it.nome(), n + 9, ly + 2, !it.pode() ? this.apagado : (em ? -1 : this.texto));
            Runnable acao = it.acao();
            this.tela.zone("menu_" + i, n + 2, ly, w - 4, 12.0f, () -> {
                fechar.run();
                if (acao != null) {
                    acao.run();
                }
            }, null, it.pode());
            ly += 12;
        }
        return new int[]{n, y, n + w, y + h};
    }

    void janela(GuiGraphics g, Font font, int x, int y, int w, int h, String titulo) {
        Mesa.sombra(g, x, y, w, h);
        Mesa.redondo(g, x - 1, y - 1, w + 2, h + 2, 5, this.bordaJanela);
        Mesa.redondo(g, x, y, w, h, 4, this.janela);
        Mesa.redondo(g, x, y, w, 12, 4, this.barraTitulo, true, false);
        g.m_280509_(x, y + 12 - 1, x + w, y + 12, this.fio);
        String t = Mesa.cortarNegrito(font, titulo, w - 36);
        Mesa.negrito(g, font, t, Math.max(x + 30, x + (w - Mesa.larguraNegrito(font, t)) / 2), y + 2, this.fraco);
    }

    void semaforo(GuiGraphics g, String id, int x, int y, @Nullable Runnable fechar, @Nullable Runnable amarelo, @Nullable Runnable verde, @Nullable Component dicaFechar, @Nullable Component dicaVerde) {
        boolean perto = this.tela.mouseX >= x - 2 && this.tela.mouseX < x + 26 && this.tela.mouseY >= y - 2 && this.tela.mouseY < y + 9;
        Runnable[] acoes = new Runnable[]{fechar, amarelo, verde};
        int[] cores = new int[]{-41129, -82898, -14104512};
        Component[] dicas = new Component[]{dicaFechar, null, dicaVerde};
        for (int i = 0; i < 3; ++i) {
            int cx = x + 2 + i * 8;
            int cy = y + 3;
            Mesa.disco(g, cx, cy, 2, acoes[i] == null ? (this.escuro ? -11776683 : -3420974) : cores[i]);
            if (acoes[i] == null) continue;
            if (perto) {
                int sinal = -1728053248;
                if (i == 0) {
                    g.m_280509_(cx - 1, cy - 1, cx, cy, sinal);
                    g.m_280509_(cx + 1, cy - 1, cx + 2, cy, sinal);
                    g.m_280509_(cx, cy, cx + 1, cy + 1, sinal);
                    g.m_280509_(cx - 1, cy + 1, cx, cy + 2, sinal);
                    g.m_280509_(cx + 1, cy + 1, cx + 2, cy + 2, sinal);
                } else if (i == 1) {
                    g.m_280509_(cx - 1, cy, cx + 2, cy + 1, sinal);
                } else {
                    g.m_280509_(cx - 1, cy, cx + 2, cy + 1, sinal);
                    g.m_280509_(cx, cy - 1, cx + 1, cy + 2, sinal);
                }
            }
            this.tela.zone(id + "_" + i, cx - 3, cy - 3, 7.0f, 7.0f, acoes[i], dicas[i], true);
        }
    }

    float zona(String id, int x0, int y0, int x1, int y1, Runnable acao, @Nullable Component dica, boolean pode) {
        boolean em = pode && this.tela.mouseX >= x0 && this.tela.mouseX < x1 && this.tela.mouseY >= y0 && this.tela.mouseY < y1;
        float a = this.tela.hover(id).to(em ? 1.0f : 0.0f);
        this.tela.zone(id, x0, y0, x1 - x0, y1 - y0, acao, dica, pode);
        return a;
    }

    void botao(GuiGraphics g, Font font, String id, int x, int y, int w, String nome, int estilo, Runnable acao, @Nullable Component dica, boolean pode) {
        float a = this.zona(id, x, y, x + w, y + 12, acao, dica, pode);
        if (estilo == 1 && pode) {
            Mesa.redondo(g, x, y, w, 12, 3, Draw.mix(this.realce, -1, 0.14f * a));
        } else {
            Mesa.caixa(g, x, y, w, 12, 3, Draw.mix(this.botao, this.realce, 0.1f * a), this.campoBorda);
        }
        int cor = !pode ? this.apagado : (estilo == 1 ? -1 : (estilo == 2 ? this.perigo : this.texto));
        Mesa.centro(g, font, Mesa.cortar(font, nome, w - 6), x + w / 2, y + 2, cor);
    }

    float botaoGlifo(GuiGraphics g, String id, Glifo gl, int x, int y, Runnable acao, @Nullable Component dica, boolean pode, boolean ligado, int cor) {
        float a = this.zona(id, x - 2, y - 2, x + 11, y + 11, acao, dica, pode);
        if (a > 0.01f) {
            Mesa.redondo(g, x - 2, y - 2, 13, 13, 3, Draw.alpha(this.escuro ? -1 : -16777216, 0.1f * a));
        }
        Mesa.glifo(g, gl, x, y, !pode ? Draw.alpha(cor, 0.35f) : (ligado ? this.realce : cor));
        return a;
    }

    void interruptor(GuiGraphics g, String id, int x, int y, boolean ligado, Runnable acao, boolean pode) {
        float pos = this.tela.hover(id + "_pos").to(ligado ? 1.0f : 0.0f);
        this.zona(id, x - 2, y - 2, x + 18, y + 11, acao, null, pode);
        int fundo = Draw.mix(this.trilho, this.realce, pos);
        Mesa.redondo(g, x, y, 16, 9, 4, pode ? fundo : Draw.alpha(fundo, 0.5f));
        Mesa.disco(g, x + 4 + Math.round(7.0f * pos), y + 4, 3, -1);
    }

    void barrinha(GuiGraphics g, int x, int y, int w, float parte, boolean pode, boolean viva) {
        parte = Math.max(0.0f, Math.min(1.0f, parte));
        int cheio = Math.round((float)w * parte);
        Mesa.redondo(g, x, y - 1, w, 3, 1, this.trilho);
        if (cheio > 0) {
            Mesa.redondo(g, x, y - 1, cheio, 3, 1, pode ? this.realce : this.apagado);
        }
        Mesa.disco(g, x + cheio, y, 4, this.escuro ? 0x60000000 : 0x38000000);
        Mesa.disco(g, x + cheio, y, 3, viva ? Draw.mix(-1, this.realce, 0.18f) : -1);
    }

    static float parteNaBarrinha(double mx, int x, int w) {
        return (float)Math.max(0.0, Math.min(1.0, (mx - (double)x) / (double)Math.max(1, w)));
    }

    void abas(GuiGraphics g, Font font, String id, int x, int y, int w, String[] nomes, int escolhida, IntConsumer escolher, boolean pode, @Nullable Component[] dicas) {
        Mesa.redondo(g, x, y, w, 12, 3, this.escuro ? -14934751 : -2105115);
        int n = nomes.length;
        for (int i = 0; i < n; ++i) {
            int x0 = x + w * i / n;
            int x1 = x + w * (i + 1) / n;
            int qual = i;
            float a = this.zona(id + "_" + i, x0, y, x1, y + 12, () -> escolher.accept(qual), dicas == null ? null : dicas[i], pode);
            if (i == escolhida) {
                Mesa.redondo(g, x0 + 1, y + 1, x1 - x0 - 2, 10, 2, pode ? this.realce : this.apagado);
            } else if (a > 0.01f) {
                Mesa.redondo(g, x0 + 1, y + 1, x1 - x0 - 2, 10, 2, Draw.alpha(this.escuro ? -1 : -16777216, 0.08f * a));
            }
            Mesa.centro(g, font, Mesa.cortar(font, nomes[i], x1 - x0 - 4), (x0 + x1) / 2, y + 2, i == escolhida ? -1 : (pode ? this.texto : this.apagado));
        }
    }

    void campo(GuiGraphics g, int x, int y, int w, int h, boolean foco) {
        Mesa.caixa(g, x, y, w, h, 3, this.campo, foco ? this.realce : this.campoBorda);
    }

    static void campoDeTexto(GuiGraphics g, Font font, EditBox f, int x, int y, int w, String dica, int cor, int corDica) {
        int ini;
        f.m_252865_(x);
        f.m_253211_(y);
        f.m_93674_(w);
        String v = f.m_94155_();
        if (v.isEmpty() && !f.m_93696_()) {
            g.m_280056_(font, Mesa.cortar(font, dica, w), x, y, corDica, false);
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

    static void tracejado(GuiGraphics g, int x, int y, int w, int h, int cor) {
        int i;
        for (i = 4; i < w - 6; i += 7) {
            g.m_280509_(x + i, y, x + i + 4, y + 1, cor);
            g.m_280509_(x + i, y + h - 1, x + i + 4, y + h, cor);
        }
        for (i = 4; i < h - 6; i += 7) {
            g.m_280509_(x, y + i, x + 1, y + i + 4, cor);
            g.m_280509_(x + w - 1, y + i, x + w, y + i + 4, cor);
        }
    }

    void dock(GuiGraphics g, Font font, List<NoDock> itens) {
        int n = itens.size();
        int w = n * 24 + (n - 1) * 6 + 12;
        int x = 8 + (524 - w) / 2;
        int y = 268;
        Mesa.redondo(g, x - 1, y - 1, w + 2, 32, 8, this.dockBorda);
        Mesa.redondo(g, x, y, w, 30, 7, this.dockFundo);
        for (int i = 0; i < n; ++i) {
            NoDock it = itens.get(i);
            int ix = x + 6 + i * 30;
            float a = this.zona("dock_" + it.id(), ix - 3, y, ix + 27, y + 30, it.acao(), null, it.pode());
            int sobe = Math.round(3.0f * a);
            g.m_280163_(CineBloco.id("textures/peraos/app/" + it.icone() + ".png"), ix, y + 2 - sobe, 0.0f, 0.0f, 24, 24, 24, 24);
            if (!it.pode()) {
                Mesa.redondo(g, ix, y + 2, 24, 24, 6, Draw.alpha(this.dockFundo, 0.6f));
            }
            if (it.aberto()) {
                g.m_280509_(ix + 11, y + 30 - 3, ix + 13, y + 30 - 1, this.escuro ? -1513236 : -12960958);
            }
            if (!(a > 0.5f)) continue;
            int tw = font.m_92895_(it.nome()) + 10;
            int tx = Math.max(10, Math.min(532 - tw - 2, ix + 12 - tw / 2));
            Mesa.caixa(g, tx, y - 17, tw, 13, 4, this.balao, this.balaoBorda);
            Mesa.texto(g, font, it.nome(), tx + 5, y - 14, this.texto);
        }
    }

    void dica(GuiGraphics g, Font font, String texto) {
        this.dica(g, font, texto, 8, 6, 532, 301);
    }

    void dica(GuiGraphics g, Font font, String texto, int x0, int y0, int x1, int y1) {
        int tw = font.m_92895_(texto) + 10;
        int tx = Math.max(x0 + 2, Math.min(x1 - tw - 2, this.tela.mouseX - tw / 2));
        int ty = this.tela.mouseY + 26 > y1 ? this.tela.mouseY - 16 : this.tela.mouseY + 12;
        g.m_280168_().m_85836_();
        g.m_280168_().m_252880_(0.0f, 0.0f, 400.0f);
        Mesa.caixa(g, tx, ty, tw, 13, 4, this.balao, this.balaoBorda);
        Mesa.texto(g, font, texto, tx + 5, ty + 3, this.texto);
        g.m_280168_().m_85849_();
    }

    void aviso(GuiGraphics g, Font font, Component aviso, boolean ok, long desde) {
        List linhas = font.m_92923_((FormattedText)aviso, 150);
        int n = Math.min(3, linhas.size());
        int w = 22;
        int h = 8 + n * 10;
        for (int i = 0; i < n; ++i) {
            w = Math.max(w, font.m_92724_((FormattedCharSequence)linhas.get(i)) + 22);
        }
        float entra = Draw.ease(Math.min(1.0f, (float)desde / 220.0f));
        int x = 526 - w + Math.round((1.0f - entra) * (float)(w + 10));
        int y = 23;
        g.m_280168_().m_85836_();
        g.m_280168_().m_252880_(0.0f, 0.0f, 300.0f);
        Mesa.sombra(g, x, y, w, h);
        Mesa.caixa(g, x, y, w, h, 5, this.balao, this.balaoBorda);
        Mesa.disco(g, x + 9, y + h / 2, 2, ok ? this.certo : this.perigo);
        for (int i = 0; i < n; ++i) {
            g.m_280649_(font, (FormattedCharSequence)linhas.get(i), x + 16, y + 4 + i * 10, this.texto, false);
        }
        g.m_280168_().m_85849_();
    }

    static void somMouse() {
        Minecraft.m_91087_().m_91106_().m_120367_((SoundInstance)SimpleSoundInstance.m_119755_((SoundEvent)MOUSE, (float)1.0f, (float)0.55f));
    }

    static void somTecla() {
        Minecraft.m_91087_().m_91106_().m_120367_((SoundInstance)SimpleSoundInstance.m_119755_((SoundEvent)TECLA, (float)1.0f, (float)0.5f));
    }

    record ItemDeMenu(@Nullable String nome, @Nullable Runnable acao, boolean pode) {
        static ItemDeMenu fio() {
            return new ItemDeMenu(null, null, false);
        }
    }

    record NoDock(String id, String icone, String nome, Runnable acao, boolean aberto, boolean pode) {
    }
}

