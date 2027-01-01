/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.mojang.blaze3d.systems.RenderSystem
 *  net.minecraft.client.gui.GuiGraphics
 *  net.minecraft.resources.ResourceLocation
 */
package dev.cinebloco.client.peraos;

import com.mojang.blaze3d.systems.RenderSystem;
import dev.cinebloco.CineBloco;
import dev.cinebloco.client.peraos.Tela;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.resources.ResourceLocation;

public enum Glifo {
    PLAY,
    PAUSA,
    PROXIMO,
    ANTERIOR,
    VOLTAR,
    SEGUIR,
    BUSCA,
    MAIS,
    FECHAR,
    TV,
    CAIXA,
    RADIO,
    LIGAR,
    VOLUME,
    MUDO,
    CHECK,
    TRANSMITIR,
    FILA,
    PASTA,
    SOL,
    LUA,
    CHUVA,
    TELA_CHEIA,
    USB,
    LIXO,
    REPETIR,
    ALEATORIO,
    CORACAO,
    MUSICA,
    FOTO,
    ENGRENAGEM,
    RELOGIO,
    BAIXO,
    SAIR_TELA_CHEIA,
    PROJETOR,
    TUBO,
    MONITOR,
    COLAR,
    VIRAR,
    EJETAR,
    PESSOA,
    AVISO;

    public static final ResourceLocation TIRA;
    private static final int TOTAL;

    public void desenhar(Tela t, float x, float y, float k, int argb) {
        GuiGraphics g = t.g();
        g.m_280262_();
        g.m_280246_((float)(argb >> 16 & 0xFF) / 255.0f, (float)(argb >> 8 & 0xFF) / 255.0f, (float)(argb & 0xFF) / 255.0f, (float)(argb >>> 24) / 255.0f);
        RenderSystem.enableBlend();
        t.imgParte(TIRA, x, y, 9.0f * k, 9.0f * k, this.ordinal() * 9, 0.0f, 9, 9, 9 * TOTAL, 9);
        g.m_280262_();
        g.m_280246_(1.0f, 1.0f, 1.0f, 1.0f);
    }

    public void desenhar(Tela t, float x, float y, int argb) {
        this.desenhar(t, x, y, 1.0f, argb);
    }

    public void desenhar(GuiGraphics g, float x, float y, float k, int argb) {
        g.m_280262_();
        g.m_280246_((float)(argb >> 16 & 0xFF) / 255.0f, (float)(argb >> 8 & 0xFF) / 255.0f, (float)(argb & 0xFF) / 255.0f, (float)(argb >>> 24) / 255.0f);
        RenderSystem.enableBlend();
        g.m_280168_().m_85836_();
        g.m_280168_().m_252880_(x, y, 0.0f);
        g.m_280168_().m_85841_(k, k, 1.0f);
        g.m_280163_(TIRA, 0, 0, (float)(this.ordinal() * 9), 0.0f, 9, 9, 9 * TOTAL, 9);
        g.m_280168_().m_85849_();
        g.m_280262_();
        g.m_280246_(1.0f, 1.0f, 1.0f, 1.0f);
    }

    static {
        TIRA = CineBloco.id("textures/peraos/glifos.png");
        TOTAL = Glifo.values().length;
    }
}

