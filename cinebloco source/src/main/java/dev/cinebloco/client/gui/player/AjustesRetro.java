/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  javax.annotation.Nullable
 *  net.minecraft.client.gui.Font
 *  net.minecraft.client.gui.GuiGraphics
 *  net.minecraft.client.gui.screens.Screen
 *  net.minecraft.network.chat.Component
 *  net.minecraft.sounds.SoundEvent
 */
package dev.cinebloco.client.gui.player;

import dev.cinebloco.CBSons;
import dev.cinebloco.block.ScreenBlockEntity;
import dev.cinebloco.client.gui.player.AjustesProprios;
import dev.cinebloco.client.gui.player.Retro;
import javax.annotation.Nullable;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvent;

public abstract class AjustesRetro
extends AjustesProprios {
    AjustesRetro(ScreenBlockEntity be, int permissions, boolean viaRemote, @Nullable Screen parent, int w, int h) {
        super(be, permissions, viaRemote, parent, w, h);
    }

    static String t(String chave, Object ... a) {
        return Component.m_237110_((String)("cinebloco.retro." + chave), (Object[])a).getString();
    }

    int avisoY() {
        return 4;
    }

    boolean avisoNaTela() {
        return false;
    }

    @Override
    void desenharAviso(GuiGraphics g, Component aviso, boolean ok, long desde) {
        if (this.avisoNaTela()) {
            return;
        }
        Font f = this.f_96547_;
        String texto = Retro.cortar(f, aviso.getString(), this.escala.W - 40);
        int tw = f.m_92895_(texto) + 10;
        int x = (this.escala.W - tw) / 2;
        g.m_280509_(x + 1, this.avisoY() + 2, x + tw + 1, this.avisoY() + 13, 0x60000000);
        Retro.etiqueta(g, f, x, this.avisoY(), texto, ok ? -15461354 : -5625822, tw);
    }

    @Override
    void desenharDica(GuiGraphics g, String texto) {
        Font f = this.f_96547_;
        int tw = f.m_92895_(texto) + 8;
        int tx = Math.max(2, Math.min(this.escala.W - tw - 2, this.mouseX - tw / 2));
        int ty = this.mouseY + 14 > this.escala.H - 14 ? this.mouseY - 15 : this.mouseY + 12;
        g.m_280168_().m_85836_();
        g.m_280168_().m_252880_(0.0f, 0.0f, 400.0f);
        g.m_280509_(tx + 1, ty + 1, tx + tw + 1, ty + 13, 0x60000000);
        Retro.caixa(g, tx, ty, tx + tw, ty + 12, -988976, -1304, -3753316);
        Retro.texto(g, f, texto, tx + 4, ty + 2, -13360622);
        g.m_280168_().m_85849_();
    }

    @Override
    void som(String zona) {
        Retro.som((SoundEvent)CBSons.RADIO_VOLUME.get(), 0.45f);
    }
}

