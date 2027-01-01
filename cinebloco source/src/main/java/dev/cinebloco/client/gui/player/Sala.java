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
import dev.cinebloco.client.gui.Draw;
import dev.cinebloco.client.gui.player.Mesa;
import dev.cinebloco.client.peraos.Glifo;
import java.util.List;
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

final class Sala {
    static final int W = 540;
    static final int H = 330;
    static final int IX = 62;
    static final int IY = 10;
    static final int IW = 416;
    static final int IH = 234;
    static final int IX1 = 478;
    static final int IY1 = 244;
    static final int LENTE_X = 270;
    static final int LENTE_Y = 264;
    private static final int LED_X = 304;
    private static final int LED_Y = 290;
    private static final int USB_X = 256;
    private static final int USB_Y = 302;
    static final int REALCE = -7562241;
    static final int LUZ = -3616001;
    private static final ResourceLocation FUNDO = CineBloco.id("textures/gui/projetor/sala.png");
    private static final SoundEvent TECLA = SoundEvent.m_262824_((ResourceLocation)CineBloco.id("controle.tecla"));

    private Sala() {
    }

    static void fundo(GuiGraphics g) {
        g.m_280163_(FUNDO, 0, 0, 0.0f, 0.0f, 540, 330, 540, 330);
    }

    static void luz(GuiGraphics g, float forca, long agora) {
        if (forca <= 0.01f) {
            return;
        }
        float[] dentro = new float[]{62.0f, 10.0f, 478.0f, 10.0f, 478.0f, 244.0f, 62.0f, 244.0f};
        float[] fora = new float[]{44.0f, -6.0f, 496.0f, -6.0f, 496.0f, 256.0f, 44.0f, 256.0f};
        Draw.band(g, dentro, fora, Draw.alpha(-3616001, 0.15f * forca), 13161215);
        int perto = Draw.alpha(-3616001, 0.3f * forca);
        int longe = Draw.alpha(-3616001, 0.035f * forca);
        Draw.quad(g, new float[]{266.0f, 264.0f, 274.0f, 264.0f, 478.0f, 244.0f, 62.0f, 244.0f}, new int[]{perto, perto, longe, longe});
        Draw.quad(g, new float[]{268.0f, 264.0f, 272.0f, 264.0f, 380.0f, 244.0f, 160.0f, 244.0f}, new int[]{perto, perto, 13161215, 13161215});
        for (int i = 0; i < 16; ++i) {
            double fase = (double)i * 2.399963;
            float u = (float)(0.5 + 0.46 * Math.sin(fase * 3.1 + (double)agora / (5200.0 + (double)(i * 310))));
            float v = (float)(0.18 + ((double)i * 0.618034 + (double)agora / (26000.0 + (double)(i * 1900))) % 0.8);
            float x = 270.0f + (62.0f + 416.0f * u - 270.0f) * v;
            float y = 264.0f + -20.0f * v;
            float brilho = (float)(0.35 + 0.3 * Math.sin((double)agora / 700.0 + fase * 5.0)) * (1.1f - v) * forca;
            if (!(brilho > 0.03f)) continue;
            g.m_280509_(Math.round(x), Math.round(y), Math.round(x) + 1, Math.round(y) + 1, Draw.alpha(-1, Math.min(0.7f, brilho)));
        }
        float pulso = 1.0f + 0.03f * (float)Math.sin((double)agora / 900.0);
        Draw.ring(g, 270.0f, 264.0f, 0.0f, 34.0f * pulso, (float)Math.PI, (float)Math.PI * 2, Draw.alpha(-7562241, 0.34f * forca), 9214975);
        Draw.ring(g, 270.0f, 264.0f, 0.0f, 15.0f * pulso, (float)Math.PI, (float)Math.PI * 2, Draw.alpha(-1, 0.85f * forca), 0xFFFFFF);
        g.m_280509_(240, 263, 300, 264, Draw.alpha(-1, 0.55f * forca));
    }

    static void aparelho(GuiGraphics g, boolean ligado, int corDoPendrive, boolean lendo, long agora) {
        int led = ligado ? -10690420 : -4176324;
        g.m_280509_(303, 289, 306, 292, Draw.alpha(led, 0.22f));
        g.m_280509_(304, 290, 305, 291, led);
        if (corDoPendrive != 0) {
            int c = 0xFF000000 | corDoPendrive & 0xFFFFFF;
            g.m_280509_(254, 300, 266, 309, 0x70000000);
            g.m_280509_(255, 301, 265, 307, c);
            g.m_280509_(255, 301, 265, 302, Draw.mix(c, -1, 0.35f));
            g.m_280509_(255, 306, 265, 307, Draw.mix(c, -16777216, 0.35f));
            boolean aceso = !lendo || agora / 160L % 2L == 0L;
            g.m_280509_(262, 303, 264, 305, aceso ? -8585296 : -14796246);
        }
    }

    static void painel(GuiGraphics g, int x, int y, int w, int h, float forca) {
        Mesa.redondo(g, x, y, w, h, 5, Draw.alpha(-16777216, 0.35f * forca));
        Mesa.redondo(g, x, y, w, h, 5, Draw.alpha(-1, 0.13f));
        Mesa.redondo(g, x + 1, y + 1, w - 2, h - 2, 4, Draw.alpha(-15921645, forca));
    }

    static float tecla(Mesa m, GuiGraphics g, Font font, String id, int x, int y, int w, @Nullable Glifo gl, String nome, Runnable acao, @Nullable Component dica, boolean pode, boolean ligada) {
        float a = m.zona(id, x, y, x + w, y + 14, acao, dica, pode);
        int fundo = ligada ? Draw.mix(-7562241, -1, 0.12f * a) : Draw.mix(-14539989, -13355457, a);
        Mesa.redondo(g, x, y, w, 14, 5, Draw.alpha(-1, ligada ? 0.3f : 0.16f));
        Mesa.redondo(g, x + 1, y + 1, w - 2, 12, 4, pode ? fundo : -15066336);
        int cor = !pode ? -10592151 : (ligada ? -15724262 : -1447184);
        int tw = (gl != null ? 11 : 0) + font.m_92895_(nome);
        int tx = x + Math.max(4, (w - tw) / 2);
        if (gl != null) {
            Mesa.glifo(g, gl, tx, y + 2, cor);
            tx += 11;
        }
        Mesa.texto(g, font, Mesa.cortar(font, nome, x + w - 4 - tx), tx, y + 3, cor);
        return a;
    }

    static void aviso(GuiGraphics g, Font font, Component aviso, boolean ok, long desde, int cx) {
        List linhas = font.m_92923_((FormattedText)aviso, 200);
        int n = Math.min(3, linhas.size());
        int w = 22;
        int h = 8 + n * 10;
        for (int i = 0; i < n; ++i) {
            w = Math.max(w, font.m_92724_((FormattedCharSequence)linhas.get(i)) + 24);
        }
        float entra = Draw.ease(Math.min(1.0f, (float)desde / 220.0f));
        int x = Math.max(66, cx - w / 2);
        int y = 40 - Math.round((1.0f - entra) * 12.0f);
        g.m_280168_().m_85836_();
        g.m_280168_().m_252880_(0.0f, 0.0f, 300.0f);
        Sala.painel(g, x, y, w, h, 0.96f);
        Mesa.disco(g, x + 9, y + h / 2, 2, ok ? -12791696 : -38045);
        for (int i = 0; i < n; ++i) {
            g.m_280649_(font, (FormattedCharSequence)linhas.get(i), x + 16, y + 4 + i * 10, -1, false);
        }
        g.m_280168_().m_85849_();
    }

    static void som() {
        Minecraft.m_91087_().m_91106_().m_120367_((SoundInstance)SimpleSoundInstance.m_119755_((SoundEvent)TECLA, (float)1.0f, (float)0.45f));
    }
}

