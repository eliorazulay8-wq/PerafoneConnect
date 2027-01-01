/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.client.Minecraft
 *  net.minecraft.client.gui.Font
 *  net.minecraft.client.gui.GuiGraphics
 *  net.minecraft.client.resources.sounds.SimpleSoundInstance
 *  net.minecraft.client.resources.sounds.SoundInstance
 *  net.minecraft.resources.ResourceLocation
 *  net.minecraft.sounds.SoundEvent
 */
package dev.cinebloco.client.gui.player;

import dev.cinebloco.CineBloco;
import dev.cinebloco.client.gui.Draw;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;

final class Retro {
    static final ResourceLocation PECAS = CineBloco.id("textures/gui/retro/pecas.png");
    private static final int PECAS_W = 256;
    private static final int PECAS_H = 128;
    static final int MAD_E = -13361390;
    static final int MAD = -10010330;
    static final int MAD_C = -8367054;
    static final int CHAMP = -3226968;
    static final int CHAMP_E = -5990274;
    static final int CHAMP_C = -1779004;
    static final int AMBAR = -874691;
    static final int AMBAR_C = -338282;
    static final int AMBAR_E = -5214178;
    static final int TINTA = -13360622;
    static final int VERMELHO = -2734532;
    static final int VERMELHO_E = -6939110;
    static final int CROMO = -3420717;
    static final int CROMO_E = -8749434;
    static final int CROMO_C = -591878;
    static final int PRETO = -15461354;
    static final int GRAFITE = -14144976;
    static final int GRAFITE_C = -12565942;
    static final int TECLA = -1910076;
    static final int TECLA_C = -593435;
    static final int TECLA_E = -7172996;
    static final int LATAO = -3891116;
    static final int LATAO_E = -8889304;
    static final int LATAO_C = -1125236;
    static final int PAPEL = -988976;
    static final int PAPEL_BRANCO = -329488;
    static final int PAPEL_E = -3753316;
    static final int PAPEL_LINHA = -5194032;
    static final int AZUL_TINTA = -14141841;
    static final int LAPIS = -9541540;
    static final int LAPIS_CLARO = -6646650;
    static final int FITA_PRETA = -15461354;
    static final int FITA_VERMELHA = -5625822;
    static final int LETRA_FITA = -723724;
    static final int VFD_VERDE = -8847456;
    static final int VFD_AMBAR = -20416;
    static final int VFD_FUNDO = -16116208;
    static final int OSD_VERDE = -8585334;
    static final int OSD_AZUL = -15588714;
    static final int OSD_AMARELO = -6054;
    static final int OSD_CIANO = -9506561;
    static final int OSD_SOMBRA = -14729438;
    static final int OSD_APAGADO = -14790616;
    static final int OSD_BRANCO = -986896;
    static final int BEGE = -2700108;
    static final int BEGE_E = -6252930;
    static final int BEGE_C = -1252144;
    static final int VHS = -14803422;
    static final int ETIQUETA = -329488;
    static final int[] CASSETE = new int[]{0, 0, 92, 42};
    static final int[] ALAVANCA_ON = new int[]{200, 44, 12, 22};
    static final int[] ALAVANCA_OFF = new int[]{214, 44, 12, 22};
    static final int[] LUZ_AMBAR = new int[]{230, 44, 7, 7};
    static final int[] LUZ_VERMELHA = new int[]{238, 44, 7, 7};
    static final int[] LUZ_VERDE = new int[]{246, 44, 7, 7};
    static final int[] CORACAO = new int[]{200, 68, 13, 13};
    static final int[] CORACAO_VAZIO = new int[]{214, 68, 13, 13};
    static final int[] LUZ_APAGADA = new int[]{230, 52, 7, 7};

    private Retro() {
    }

    static void ret(GuiGraphics g, int x0, int y0, int x1, int y1, int cor) {
        g.m_280509_(x0, y0, x1, y1, cor);
    }

    static void relevo(GuiGraphics g, int x0, int y0, int x1, int y1, int clara, int escura) {
        g.m_280509_(x0, y0, x1, y0 + 1, clara);
        g.m_280509_(x0, y0, x0 + 1, y1, clara);
        g.m_280509_(x0, y1 - 1, x1, y1, escura);
        g.m_280509_(x1 - 1, y0, x1, y1, escura);
    }

    static void caixa(GuiGraphics g, int x0, int y0, int x1, int y1, int cor, int clara, int escura) {
        g.m_280509_(x0, y0, x1, y1, cor);
        Retro.relevo(g, x0, y0, x1, y1, clara, escura);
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

    static String cortar(Font font, String s, int largura) {
        return Draw.ellipsize(font, s, Math.max(4, largura));
    }

    static int etiqueta(GuiGraphics g, Font font, int x, int y, String texto, int fita, int largura) {
        int w = largura > 0 ? largura : font.m_92895_(texto) + 6;
        g.m_280509_(x, y, x + w, y + 11, fita);
        g.m_280509_(x, y, x + w, y + 1, Draw.mix(fita, -1, 0.28f));
        g.m_280509_(x, y + 10, x + w, y + 11, Draw.mix(fita, -16777216, 0.4f));
        g.m_280056_(font, texto, x + (w - font.m_92895_(texto)) / 2 + 1, y + 2, -723724, false);
        return x + w;
    }

    static void placa(GuiGraphics g, int x0, int y0, int x1, int y1, float acesa) {
        Retro.caixa(g, x0, y0, x1, y1, Draw.mix(-3891116, -1125236, 0.45f * acesa), -1125236, -8889304);
        int my = (y0 + y1) / 2;
        g.m_280509_(x0 + 3, my, x0 + 4, my + 1, -8889304);
        g.m_280509_(x1 - 4, my, x1 - 3, my + 1, -8889304);
    }

    static void cursor(GuiGraphics g, int x, int y, float pos, int w) {
        int cx = x + Math.round(pos * (float)w);
        Retro.caixa(g, cx + 1, y + 1, cx + w - 1, y + 6, -3420717, -591878, -8749434);
    }

    static void botao(GuiGraphics g, float cx, float cy, float r, float graus, float acesa) {
        Draw.disc(g, cx + 1.0f, cy + 2.0f, r, 0x50000000);
        Draw.disc(g, cx, cy, r, -8749434);
        Draw.disc(g, cx, cy, r - 1.0f, Draw.mix(-3420717, -591878, 0.5f * acesa));
        Draw.disc(g, cx - 1.0f, cy - 1.0f, r - 3.0f, -591878);
        Draw.disc(g, cx, cy, r - 4.0f, -3420717);
        Draw.disc(g, cx, cy, Math.max(2.0f, r - 8.0f), -14144976);
        double a = Math.toRadians(graus - 90.0f);
        float c = (float)Math.cos(a);
        float s = (float)Math.sin(a);
        Draw.line(g, cx + c * 2.0f, cy + s * 2.0f, cx + c * (r - 2.0f), cy + s * (r - 2.0f), 2.0f, -15461354);
        Draw.line(g, cx + c * (r - 6.0f), cy + s * (r - 6.0f), cx + c * (r - 2.0f), cy + s * (r - 2.0f), 1.0f, -1);
    }

    static void peca(GuiGraphics g, int x, int y, int u, int v, int w, int h) {
        g.m_280163_(PECAS, x, y, (float)u, (float)v, w, h, 256, 128);
    }

    static void peca(GuiGraphics g, int x, int y, int[] p) {
        Retro.peca(g, x, y, p[0], p[1], p[2], p[3]);
    }

    static void teclaApertada(GuiGraphics g, int x, int y, int qual) {
        Retro.peca(g, x, y, qual * 27, 44, 26, 40);
    }

    static void teclinhaApertada(GuiGraphics g, int x, int y, int qual) {
        Retro.peca(g, x, y, 166 + qual * 16, 44, 15, 15);
    }

    static void teclaVcr(GuiGraphics g, int x, int y, int qual) {
        Retro.peca(g, x, y, qual * 15, 88, 14, 16);
    }

    static void osd(GuiGraphics g, Font font, String s, int x, int y, int cor, int sombra) {
        g.m_280056_(font, s, x + 1, y + 1, sombra, false);
        g.m_280056_(font, s, x, y, cor, false);
    }

    static void osd(GuiGraphics g, Font font, String s, int x, int y) {
        Retro.osd(g, font, s, x, y, -8585334, -14729438);
    }

    static void som(SoundEvent s, float volume) {
        Minecraft.m_91087_().m_91106_().m_120367_((SoundInstance)SimpleSoundInstance.m_119755_((SoundEvent)s, (float)1.0f, (float)volume));
    }

    static void simbolo(GuiGraphics g, char qual, int x, int y, int cor) {
        switch (qual) {
            case 'x': {
                for (int i = 0; i < 7; ++i) {
                    g.m_280509_(x + i, y + i, x + i + 1, y + i + 1, cor);
                    g.m_280509_(x + 6 - i, y + i, x + 7 - i, y + i + 1, cor);
                }
                break;
            }
            case '+': {
                g.m_280509_(x, y + 3, x + 7, y + 4, cor);
                g.m_280509_(x + 3, y, x + 4, y + 7, cor);
                break;
            }
            case 'c': {
                g.m_280509_(x + 1, y, x + 3, y + 1, cor);
                g.m_280509_(x + 4, y, x + 6, y + 1, cor);
                g.m_280509_(x, y + 1, x + 7, y + 3, cor);
                g.m_280509_(x + 1, y + 3, x + 6, y + 4, cor);
                g.m_280509_(x + 2, y + 4, x + 5, y + 5, cor);
                g.m_280509_(x + 3, y + 5, x + 4, y + 6, cor);
                break;
            }
            case 'l': {
                g.m_280509_(x + 1, y, x + 4, y + 1, cor);
                g.m_280509_(x, y + 1, x + 1, y + 4, cor);
                g.m_280509_(x + 4, y + 1, x + 5, y + 4, cor);
                g.m_280509_(x + 1, y + 4, x + 4, y + 5, cor);
                g.m_280509_(x + 4, y + 4, x + 5, y + 5, cor);
                g.m_280509_(x + 5, y + 5, x + 6, y + 6, cor);
                g.m_280509_(x + 6, y + 6, x + 7, y + 7, cor);
                break;
            }
            case 'f': {
                g.m_280509_(x, y + 1, x + 7, y + 2, cor);
                g.m_280509_(x, y + 3, x + 7, y + 4, cor);
                g.m_280509_(x, y + 5, x + 7, y + 6, cor);
                break;
            }
            case 'r': {
                g.m_280509_(x + 2, y, x + 5, y + 1, cor);
                g.m_280509_(x + 2, y + 6, x + 5, y + 7, cor);
                g.m_280509_(x, y + 2, x + 1, y + 5, cor);
                g.m_280509_(x + 6, y + 2, x + 7, y + 5, cor);
                g.m_280509_(x + 1, y + 1, x + 2, y + 2, cor);
                g.m_280509_(x + 5, y + 1, x + 6, y + 2, cor);
                g.m_280509_(x + 1, y + 5, x + 2, y + 6, cor);
                g.m_280509_(x + 5, y + 5, x + 6, y + 6, cor);
                g.m_280509_(x + 3, y + 2, x + 4, y + 4, cor);
                g.m_280509_(x + 3, y + 3, x + 5, y + 4, cor);
                break;
            }
        }
    }
}

