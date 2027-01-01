/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  javax.annotation.Nullable
 *  net.minecraft.client.Minecraft
 *  net.minecraft.client.gui.Font
 *  net.minecraft.client.gui.GuiGraphics
 *  net.minecraft.client.gui.screens.Screen
 *  net.minecraft.network.chat.Component
 */
package dev.cinebloco.client.gui.player;

import dev.cinebloco.block.ScreenBlockEntity;
import dev.cinebloco.client.gui.player.AjustesNoPainel;
import dev.cinebloco.client.gui.player.AjustesProprios;
import dev.cinebloco.client.gui.player.Mesa;
import dev.cinebloco.client.gui.player.PeleTV;
import dev.cinebloco.client.gui.player.TvTamanhoScreen;
import dev.cinebloco.client.peraos.Glifo;
import dev.cinebloco.screen.ControlAction;
import dev.cinebloco.screen.MediaProgram;
import java.util.List;
import javax.annotation.Nullable;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

public final class AjustesTV
extends AjustesNoPainel {
    private static final int CX = 480;
    private static final int ANEL_Y = 98;
    private static final int COL_E = 458;
    private static final int COL_D = 502;
    private static final int FILEIRA_Y = 152;
    private static final int PASSO = 28;
    private String apertada = "";
    private long apertadaEm;

    public AjustesTV(ScreenBlockEntity be, int permissions, boolean viaRemote, @Nullable Screen parent) {
        super(be, permissions, viaRemote, parent, 540, 330, -12723264, 24, 22, 376, 208, 88, true);
        this.chave3d = "cinebloco.mod.tv.s3d";
    }

    @Override
    AjustesProprios outra() {
        AjustesTV a = new AjustesTV(this.be, this.permissions, this.viaRemote, this.parent);
        a.parte = this.parte;
        return a;
    }

    private boolean tocando() {
        MediaProgram prog = this.rt.program();
        return this.be.isOn() && prog != null && prog.hasMedia() && prog.clock().playing();
    }

    @Override
    void cena(GuiGraphics g, long agora) {
        g.m_280163_(PeleTV.FUNDO, 0, 0, 0.0f, 0.0f, 540, 330, 540, 330);
        if (this.be.isOn()) {
            g.m_280509_(20, 18, 404, 234, -16448250);
            this.quadro(g, 20.0f, 18.0f, 384.0f, 216.0f);
        }
        PeleTV.luzes(g, this.be.isOn(), this.tocando());
    }

    @Override
    List<AjustesNoPainel.Extra> extras() {
        return List.of(new AjustesNoPainel.Extra("tamanho", Glifo.TELA_CHEIA, AjustesTV.tp("mod.tamanho", new Object[0]), this::tamanho, (Component)Component.m_237115_((String)"cinebloco.tv.tam.pill_tip"), this.canEdit && !this.be.inWall()));
    }

    private void tamanho() {
        Minecraft.m_91087_().m_91152_((Screen)new TvTamanhoScreen(this.be, this.permissions, this.viaRemote, this::outra));
    }

    private boolean afundada(String id) {
        return id.equals(this.apertada) && System.currentTimeMillis() - this.apertadaEm < 150L;
    }

    private void volume(int passo) {
        int v = AjustesTV.entre(Math.round(this.draft.volume * 100.0f) + passo, 0, 100);
        this.draft.volume = (float)v / 100.0f;
        if (passo > 0) {
            this.draft.muted = false;
        }
        this.mudou();
        this.showFeedback(true, (Component)Component.m_237115_((String)"cinebloco.gui.volume").m_130946_(" " + v + "%"));
    }

    @Override
    void foraDoPainel(GuiGraphics g, Font f, long agora) {
        boolean ligada = this.be.isOn();
        PeleTV.energia(this.m, g, ligada, () -> this.controle(ControlAction.POWER), this.canControl, this.afundada("energia"));
        PeleTV.tecla(this.m, g, "ajustes", 502, 38, Glifo.ENGRENAGEM, this::m_7379_, (Component)Component.m_237115_((String)"cinebloco.mod.voltar"), true, true, this.afundada("ajustes"));
        PeleTV.direcao(this.m, g, "vol_mais", 480, 74, () -> this.volume(5), "cinebloco.mod.vol_mais", this.canEdit, Glifo.MAIS, this.afundada("vol_mais"));
        PeleTV.direcao(this.m, g, "vol_menos", 480, 122, () -> this.volume(-5), "cinebloco.mod.vol_menos", this.canEdit, null, this.afundada("vol_menos"));
        PeleTV.direcao(this.m, g, "prev", 456, 98, () -> this.controle(ControlAction.PREV), "cinebloco.gui.prev", this.canControl && ligada, Glifo.ANTERIOR, this.afundada("prev"));
        PeleTV.direcao(this.m, g, "next", 504, 98, () -> this.controle(ControlAction.NEXT), "cinebloco.gui.next", this.canControl && ligada, Glifo.PROXIMO, this.afundada("next"));
        PeleTV.meio(this.m, g, this.tocando(), () -> this.controle(ControlAction.TOGGLE), this.canControl && ligada, this.afundada("toggle"));
        PeleTV.tecla(this.m, g, "buscar", 458, 152, Glifo.BUSCA, null, null, false, false, false);
        PeleTV.tecla(this.m, g, "fila", 502, 152, Glifo.FILA, null, null, false, false, false);
        PeleTV.tecla(this.m, g, "shuffle", 458, 180, Glifo.ALEATORIO, null, null, false, false, false);
        PeleTV.tecla(this.m, g, "repeat", 502, 180, Glifo.REPETIR, null, null, false, false, false);
        boolean mudo = this.draft.muted || this.draft.volume <= 0.0f;
        PeleTV.tecla(this.m, g, "mute", 458, 208, mudo ? Glifo.MUDO : Glifo.VOLUME, () -> {
            this.draft.muted = !this.draft.muted;
            this.mudou();
        }, (Component)Component.m_237115_((String)"cinebloco.gui.mute"), this.canEdit, mudo, this.afundada("mute"));
        PeleTV.tecla(this.m, g, "area", 502, 208, Glifo.CAIXA, this::abrirArea, (Component)Component.m_237115_((String)"cinebloco.zone.title"), true, false, this.afundada("area"));
        Mesa.pera(g, 477, 238, -6644312);
    }

    @Override
    void som(String zona) {
        this.apertada = zona;
        this.apertadaEm = System.currentTimeMillis();
        super.som(zona);
    }
}

