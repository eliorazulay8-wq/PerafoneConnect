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
import dev.cinebloco.client.gui.Anim;
import dev.cinebloco.client.gui.Draw;
import dev.cinebloco.client.gui.player.AjustesNoPainel;
import dev.cinebloco.client.gui.player.AjustesProprios;
import dev.cinebloco.client.gui.player.Mesa;
import dev.cinebloco.client.gui.player.PeleProjetor;
import dev.cinebloco.client.gui.player.PeleQuadro;
import dev.cinebloco.client.gui.player.SettingsScreen;
import dev.cinebloco.client.peraos.Glifo;
import dev.cinebloco.net.C2SWallOp;
import dev.cinebloco.net.CBNetwork;
import dev.cinebloco.screen.WallInfo;
import java.util.List;
import javax.annotation.Nullable;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

public final class AjustesQuadro
extends AjustesNoPainel {
    private static final int QX = 12;
    private static final int QY = 30;
    private static final int QW = 144;
    private static final int QH = 160;
    private final Anim luz = new Anim(4.0f);

    public AjustesQuadro(ScreenBlockEntity be, int permissions, boolean viaRemote, @Nullable Screen parent) {
        super(be, permissions, viaRemote, parent, 540, 330, -30107, 170, 20, 360, 222, 86, true, "mod.quadro.parte", Glifo.FOTO);
        this.comPrevia = false;
        this.linhaDaParede = false;
        this.chave3d = "cinebloco.mod.quadro.s3d";
    }

    @Override
    AjustesProprios outra() {
        AjustesQuadro a = new AjustesQuadro(this.be, this.permissions, this.viaRemote, this.parent);
        a.parte = this.parte;
        return a;
    }

    @Override
    void cena(GuiGraphics g, long agora) {
        g.m_280163_(PeleQuadro.FUNDO, 0, 0, 0.0f, 0.0f, 540, 330, 540, 330);
        boolean ligado = this.be.isOn();
        WallInfo parede = this.be.wall();
        int cx = 84;
        int[] t = PeleQuadro.tamanho(PeleQuadro.formato(parede, this.draft), 144, 160);
        int fw = t[0];
        int fh = t[1];
        int fx = cx - fw / 2;
        int fy = 30 + (160 - fh) / 2;
        float claro = this.luz.to(ligado ? 1.0f : 0.0f);
        if (claro > 0.02f) {
            g.m_280168_().m_85836_();
            g.m_280168_().m_252880_((float)cx, 110.0f, 0.0f);
            g.m_280168_().m_85841_(1.15f, 1.3f, 1.0f);
            Draw.glow(g, 0.0f, 0.0f, 92.0f, Draw.alpha(-5692, 0.34f * claro));
            g.m_280168_().m_85849_();
        }
        PeleQuadro.moldura(g, fx, fy, fw, fh, this.draft.showFrame);
        g.m_280509_(fx, fy, fx + fw, fy + fh, -16448250);
        if (!this.quadro(g, fx, fy, fw, fh)) {
            Mesa.pera(g, cx - 3, fy + fh / 2 - 4, -14013645);
        }
        String tamanho = parede != null ? AjustesQuadro.tp("mod.quadro.tamanho", parede.cols(), parede.rows()) : AjustesQuadro.tp("mod.quadro.tamanho", PeleProjetor.num(this.draft.width, 2), PeleProjetor.num(this.draft.height, 2));
        int pw = this.f_96547_.m_92895_(tamanho) + 18;
        int px = cx - pw / 2;
        int py = 206;
        for (int i = 1; i <= 2; ++i) {
            g.m_280509_(px + i, py + i + 1, px + pw + i, py + 15 + i, 0x1C000000);
        }
        Mesa.redondo(g, px, py, pw, 15, 2, -3687260);
        Mesa.redondo(g, px, py, pw, 14, 2, -922917);
        Mesa.centro(g, this.f_96547_, tamanho, cx, py + 3, -14014942);
    }

    @Override
    void partePropria(GuiGraphics g, Font f) {
        boolean edit = this.canEdit;
        boolean juntavel = this.be.type().wallable();
        int y = this.TOPO;
        this.grupo(g, y, juntavel ? 3 : 2);
        this.interruptorDaLinha(g, f, "moldura", AjustesQuadro.tp("mod.quadro.moldura", new Object[0]), y + 1, this.draft.showFrame, () -> {
            this.draft.showFrame = !this.draft.showFrame;
            this.mudou();
        }, edit);
        this.interruptorDaLinha(g, f, "dois_lados", AjustesQuadro.tp("mod.quadro.dois_lados", new Object[0]), y + 1 + 16, this.draft.bothSides, () -> {
            this.draft.bothSides = !this.draft.bothSides;
            this.mudou();
        }, edit);
        if (!juntavel) {
            return;
        }
        WallInfo parede = this.be.wall();
        this.rotulo(g, f, parede != null ? AjustesQuadro.tp("mod.quadro.paineis_de", parede.cols(), parede.rows()) : AjustesQuadro.tp("mod.quadro.paineis", new Object[0]), y + 1 + 32, true);
        String nome = AjustesQuadro.tp(parede != null ? "mod.quadro.separar" : "mod.quadro.juntar", new Object[0]);
        int bw = f.m_92895_(nome) + 14;
        this.m.botao(g, f, "parede", this.GX + this.GW - 8 - bw, y + 3 + 32, bw, nome, 0, () -> CBNetwork.sendToServer(new C2SWallOp(this.be.m_58899_(), parede == null)), (Component)(parede == null ? Component.m_237115_((String)"cinebloco.gui.wall.join_hint") : null), edit);
    }

    @Override
    List<AjustesNoPainel.Extra> extras() {
        return List.of(new AjustesNoPainel.Extra("tamanho", Glifo.TELA_CHEIA, AjustesQuadro.tp("mod.tamanho", new Object[0]), this::tamanho, (Component)Component.m_237115_((String)"cinebloco.player.resize_tip"), this.canEdit && !this.be.inWall()));
    }

    private void tamanho() {
        SettingsScreen s = new SettingsScreen(this.be, this.permissions, this.viaRemote, this.parent);
        s.resizeOnly();
        Minecraft.m_91087_().m_91152_((Screen)s);
    }
}

