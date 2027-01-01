/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  javax.annotation.Nullable
 *  net.minecraft.client.gui.Font
 *  net.minecraft.client.gui.GuiGraphics
 *  net.minecraft.client.gui.screens.Screen
 *  net.minecraft.network.chat.Component
 *  net.minecraft.network.chat.FormattedText
 *  net.minecraft.util.FormattedCharSequence
 */
package dev.cinebloco.client.gui.player;

import dev.cinebloco.block.ScreenBlock;
import dev.cinebloco.block.ScreenBlockEntity;
import dev.cinebloco.client.gui.Anim;
import dev.cinebloco.client.gui.Draw;
import dev.cinebloco.client.gui.player.AjustesNoPainel;
import dev.cinebloco.client.gui.player.AjustesProprios;
import dev.cinebloco.client.gui.player.Mesa;
import dev.cinebloco.client.gui.player.PeleCaixa;
import dev.cinebloco.client.peraos.Glifo;
import dev.cinebloco.net.C2SControl;
import dev.cinebloco.net.CBNetwork;
import dev.cinebloco.screen.ControlAction;
import javax.annotation.Nullable;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.FormattedText;
import net.minecraft.util.FormattedCharSequence;

public final class AjustesCaixa
extends AjustesNoPainel {
    private static final int WX = 106;
    private static final int WY = 160;
    private static final String[] POSICOES = new String[]{"mod.caixa.em_pe", "mod.caixa.deitada", "mod.caixa.costas"};
    private static final String[] DICAS = new String[]{"settings.posicao_em_pe_tip", "settings.posicao_deitada_tip", "settings.posicao_costas_tip"};
    private final Anim luz = new Anim(5.0f);

    public AjustesCaixa(ScreenBlockEntity be, int permissions, boolean viaRemote, @Nullable Screen parent) {
        super(be, permissions, viaRemote, parent, 540, 330, -6503450, 180, 14, 352, 268, 88, false, "mod.caixa.parte", Glifo.CAIXA);
        this.chave3d = "cinebloco.mod.caixa.s3d";
    }

    @Override
    AjustesProprios outra() {
        AjustesCaixa a = new AjustesCaixa(this.be, this.permissions, this.viaRemote, this.parent);
        a.parte = this.parte;
        return a;
    }

    @Override
    void cena(GuiGraphics g, long agora) {
        g.m_280163_(PeleCaixa.FUNDO, 0, 0, 0.0f, 0.0f, 540, 330, 540, 330);
        boolean ligada = this.be.isOn();
        float acesa = this.luz.to(ligada ? 1.0f : 0.0f);
        PeleCaixa.cone(g, 106, 160, 45, 0.0f);
        if (acesa > 0.02f) {
            float a0 = 2.3561945f;
            float giro = 4.712389f;
            float parte = this.draft.muted ? 0.0f : this.draft.volume;
            Draw.ring(g, 106.0f, 160.0f, 53.0f, 58.0f, a0, a0 + giro, Draw.alpha(-12958124, acesa));
            if (parte > 0.0f) {
                Draw.ring(g, 106.0f, 160.0f, 53.0f, 58.0f, a0, a0 + giro * parte, Draw.alpha(-6503450, acesa));
            }
            Mesa.pera(g, 103, 38, Draw.alpha(-723464, acesa));
        }
        g.m_280509_(146, 42, 150, 43, ligada ? -10690420 : -4176324);
    }

    @Override
    void partePropria(GuiGraphics g, Font f) {
        boolean edit = this.canEdit;
        int y = this.TOPO;
        int agora = ScreenBlock.Caixa.posicaoDe(this.be.m_58900_());
        Mesa.texto(g, f, AjustesCaixa.tp("mod.caixa.posicao", new Object[0]), this.GX + 2, y, this.m.fraco);
        y += 12;
        int vao = 6;
        int cw = (this.GW - vao * 2) / 3;
        int ch = 74;
        for (int i = 0; i < 3; ++i) {
            int x = this.GX + i * (cw + vao);
            int qual = i;
            boolean esta = i == agora;
            float a = this.m.zona("posicao_" + i, x, y, x + cw, y + ch, () -> CBNetwork.sendToServer(new C2SControl(this.be.m_58899_(), ControlAction.POSICAO, qual)), (Component)Component.m_237115_((String)("cinebloco." + DICAS[i])), edit);
            Mesa.caixa(g, x, y, cw, ch, 4, Draw.mix(this.m.grupo, -12829112, a), esta ? this.realce : this.m.fio);
            if (esta) {
                Mesa.caixa(g, x + 1, y + 1, cw - 2, ch - 2, 3, Draw.mix(this.m.grupo, -12829112, a), this.realce);
            }
            this.desenho(g, i, x + cw / 2, y + 46, esta, edit);
            Mesa.centro(g, f, Mesa.cortar(f, AjustesCaixa.tp(POSICOES[i], new Object[0]), cw - 6), x + cw / 2, y + ch - 14, !edit ? this.m.apagado : (esta ? -1 : -2565404));
        }
        if (agora < 0) {
            int ly = y + ch + 8;
            for (FormattedCharSequence linha : f.m_92923_((FormattedText)Component.m_237115_((String)"cinebloco.mod.caixa.no_teto"), this.GW - 4)) {
                g.m_280649_(f, linha, this.GX + 2, ly, this.m.fraco, false);
                ly += 10;
            }
        }
    }

    private void desenho(GuiGraphics g, int qual, int cx, int base, boolean esta, boolean pode) {
        int alu = pode ? -3552044 : -9802634;
        int frente = -15592682;
        int aro = pode ? -6446934 : -11184289;
        int luzCor = esta ? this.realce : aro;
        g.m_280509_(cx - 26, base, cx + 26, base + 1, -10855322);
        switch (qual) {
            case 0: {
                g.m_280509_(cx - 10, base - 31, cx + 10, base, alu);
                g.m_280509_(cx - 9, base - 30, cx + 9, base - 1, frente);
                Mesa.disco(g, cx, base - 23, 3, aro);
                Mesa.disco(g, cx, base - 23, 2, frente);
                Mesa.disco(g, cx, base - 10, 7, luzCor);
                Mesa.disco(g, cx, base - 10, 6, frente);
                Mesa.disco(g, cx, base - 10, 2, aro);
                break;
            }
            case 1: {
                g.m_280509_(cx - 16, base - 20, cx + 15, base, alu);
                g.m_280509_(cx - 15, base - 19, cx + 14, base - 1, frente);
                Mesa.disco(g, cx + 8, base - 10, 3, aro);
                Mesa.disco(g, cx + 8, base - 10, 2, frente);
                Mesa.disco(g, cx - 5, base - 10, 7, luzCor);
                Mesa.disco(g, cx - 5, base - 10, 6, frente);
                Mesa.disco(g, cx - 5, base - 10, 2, aro);
                break;
            }
            default: {
                g.m_280509_(cx - 16, base - 10, cx + 15, base, alu);
                g.m_280509_(cx - 16, base - 11, cx + 15, base - 10, frente);
                for (int k = 0; k < 3; ++k) {
                    int w = 6 + k * 5;
                    int yy = base - 16 - k * 5;
                    g.m_280509_(cx - w, yy, cx + w, yy + 1, Draw.alpha(luzCor, 0.9f - (float)k * 0.25f));
                }
            }
        }
    }
}

