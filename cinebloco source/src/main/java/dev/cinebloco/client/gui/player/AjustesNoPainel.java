/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  javax.annotation.Nullable
 *  net.minecraft.client.gui.Font
 *  net.minecraft.client.gui.GuiGraphics
 *  net.minecraft.client.gui.components.EditBox
 *  net.minecraft.client.gui.screens.Screen
 *  net.minecraft.network.chat.Component
 */
package dev.cinebloco.client.gui.player;

import dev.cinebloco.block.ScreenBlockEntity;
import dev.cinebloco.client.gui.Draw;
import dev.cinebloco.client.gui.player.AjustesEmGrupos;
import dev.cinebloco.client.gui.player.Mesa;
import dev.cinebloco.client.gui.player.PeleModerna;
import dev.cinebloco.client.gui.player.Sala;
import dev.cinebloco.client.media.ScreenRuntime;
import dev.cinebloco.client.peraos.Glifo;
import dev.cinebloco.screen.ControlAction;
import java.util.ArrayList;
import java.util.List;
import javax.annotation.Nullable;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

abstract class AjustesNoPainel
extends AjustesEmGrupos {
    static final int BRANCO = -1;
    static final int CLARO = -2565404;
    static final int FRACO = -6644568;
    static final int TINTA = -15724262;
    final int PX;
    final int PY;
    final int PW;
    final int PH;
    final int LATERAL;
    final int realce;
    private static final int PROPRIA = -1;
    private static final int IMAGEM = 0;
    private static final int SOM = 1;
    private static final int QUEM = 2;
    private static final int CANAIS = 3;
    private final String[] partes;
    private final Glifo[] glifos;
    private final int[] tipos;
    boolean comPrevia;
    int parte;

    AjustesNoPainel(ScreenBlockEntity be, int permissions, boolean viaRemote, @Nullable Screen parent, int w, int h, int realce, int px, int py, int pw, int ph, int lateral, boolean comImagem) {
        this(be, permissions, viaRemote, parent, w, h, realce, px, py, pw, ph, lateral, comImagem, null, null);
    }

    AjustesNoPainel(ScreenBlockEntity be, int permissions, boolean viaRemote, @Nullable Screen parent, int w, int h, int realce, int px, int py, int pw, int ph, int lateral, boolean comImagem, @Nullable String chavePropria, @Nullable Glifo glifoProprio) {
        super(be, permissions, viaRemote, parent, w, h, true, realce, px + lateral + 10, pw - lateral - 18, py + 22, py + ph - 6);
        this.PX = px;
        this.PY = py;
        this.PW = pw;
        this.PH = ph;
        this.LATERAL = lateral;
        this.realce = realce;
        this.comPrevia = comImagem;
        ArrayList<String> nomes = new ArrayList<String>();
        ArrayList<Glifo> sinais = new ArrayList<Glifo>();
        ArrayList<Integer> quais = new ArrayList<Integer>();
        if (chavePropria != null) {
            nomes.add(chavePropria);
            sinais.add(glifoProprio);
            quais.add(-1);
        }
        if (comImagem) {
            nomes.add("mod.imagem");
            sinais.add(Glifo.SOL);
            quais.add(0);
        }
        nomes.addAll(List.of("pc.aj.som", "pc.aj.quem", "pc.aj.canais"));
        sinais.addAll(List.of(Glifo.VOLUME, Glifo.PESSOA, Glifo.TRANSMITIR));
        quais.addAll(List.of(Integer.valueOf(1), Integer.valueOf(2), Integer.valueOf(3)));
        this.partes = nomes.toArray(new String[0]);
        this.glifos = sinais.toArray(new Glifo[0]);
        this.tipos = quais.stream().mapToInt(Integer::intValue).toArray();
        this.chave3d = "cinebloco.mod.s3d";
    }

    static String tp(String chave, Object ... a) {
        return Component.m_237110_((String)("cinebloco." + chave), (Object[])a).getString();
    }

    abstract void cena(GuiGraphics var1, long var2);

    void foraDoPainel(GuiGraphics g, Font f, long agora) {
    }

    void partePropria(GuiGraphics g, Font f) {
    }

    @Override
    Component motivo(String zona) {
        return zona.equals("tamanho") && this.canEdit && this.be.inWall() ? Component.m_237115_((String)"cinebloco.mod.na_parede") : super.motivo(zona);
    }

    List<Extra> extras() {
        return List.of();
    }

    boolean quadro(GuiGraphics g, float x, float y, float w, float h) {
        ScreenRuntime.Content content;
        ScreenRuntime.Content content2 = content = this.be.isOn() ? this.rt.content() : null;
        if (content == null) {
            return false;
        }
        float ta = (float)content.width() / (float)Math.max(1, content.height());
        float bw = w;
        float bh = w / ta;
        if (bh > h) {
            bh = h;
            bw = h * ta;
        }
        int b = Math.round(255.0f * Math.max(0.05f, Math.min(1.0f, this.draft.brightness)));
        Draw.texRound(g, content.texture(), x + (w - bw) / 2.0f, y + (h - bh) / 2.0f, bw, bh, 0.0f, this.draft.flipX ? 1.0f : 0.0f, this.draft.flipY ? 1.0f : 0.0f, this.draft.flipX ? 0.0f : 1.0f, this.draft.flipY ? 0.0f : 1.0f, 0xFF000000 | b << 16 | b << 8 | b);
        return true;
    }

    @Override
    void desenhar(GuiGraphics g) {
        Font f = this.f_96547_;
        long agora = System.currentTimeMillis();
        this.comecar();
        this.cena(g, agora);
        Sala.painel(g, this.PX, this.PY, this.PW, this.PH, 0.92f);
        this.lateral(g, f);
        Mesa.negrito(g, f, AjustesNoPainel.tp(this.partes[this.parte], new Object[0]), this.GX, this.PY + 9, -1);
        switch (this.tipos[this.parte]) {
            case -1: {
                this.partePropria(g, f);
                break;
            }
            case 0: {
                this.parteTela(g, f);
                break;
            }
            case 1: {
                this.parteSom(g, f);
                break;
            }
            case 2: {
                this.parteQuemMexe(g, f);
                break;
            }
            default: {
                this.parteCanais(g, f);
            }
        }
        this.foraDoPainel(g, f, agora);
    }

    private void lateral(GuiGraphics g, Font f) {
        int x = this.PX;
        int y = this.PY;
        Mesa.redondo(g, x + 1, y + 1, this.LATERAL, this.PH - 2, 4, -15395299);
        g.m_280509_(x + this.LATERAL - 3, y + 1, x + this.LATERAL + 1, y + this.PH - 1, -15395299);
        g.m_280509_(x + this.LATERAL + 1, y + 1, x + this.LATERAL + 2, y + this.PH - 1, 0x26FFFFFF);
        for (int i = 0; i < this.partes.length; ++i) {
            int ly = y + 6 + i * 18;
            int indice = i;
            float a = this.m.zona("parte_" + i, x + 4, ly, x + this.LATERAL - 2, ly + 17, () -> this.irPara(indice), null, true);
            if (i == this.parte) {
                Mesa.redondo(g, x + 4, ly, this.LATERAL - 6, 17, 5, this.realce);
            } else if (a > 0.01f) {
                Mesa.redondo(g, x + 4, ly, this.LATERAL - 6, 17, 5, Draw.alpha(-1, 0.09f * a));
            }
            int cor = i == this.parte ? -15724262 : -2565404;
            Mesa.glifo(g, this.glifos[i], x + 10, ly + 4, cor);
            Mesa.texto(g, f, Mesa.cortar(f, AjustesNoPainel.tp(this.partes[i], new Object[0]), this.LATERAL - 30), x + 24, ly + 5, cor);
        }
        ArrayList<Extra> teclas = new ArrayList<Extra>(this.extras());
        teclas.add(new Extra("voltar", Glifo.VOLTAR, AjustesNoPainel.tp("mod.voltar", new Object[0]), this::m_7379_, null, true));
        int ty = y + this.PH - 6 - teclas.size() * 17;
        int livre0 = y + 6 + this.partes.length * 18 + 4;
        int livre1 = ty - 6;
        int pw = this.LATERAL - 12;
        int ph = pw * 9 / 16;
        if (this.comPrevia && livre1 - livre0 >= ph) {
            int px = x + 7;
            int py = livre0 + (livre1 - livre0 - ph) / 2;
            Mesa.redondo(g, px - 1, py - 1, pw + 2, ph + 2, 2, 0x40FFFFFF);
            g.m_280509_(px, py, px + pw, py + ph, -16448250);
            if (!this.quadro(g, px, py, pw, ph)) {
                Mesa.pera(g, px + pw / 2 - 3, py + ph / 2 - 4, -12960956);
            }
        }
        for (Extra e : teclas) {
            boolean voltar = e.id().equals("voltar");
            float a = this.m.zona(e.id(), x + 5, ty, x + this.LATERAL - 3, ty + 14, e.acao(), e.dica(), e.pode());
            Mesa.redondo(g, x + 5, ty, this.LATERAL - 8, 14, 5, Draw.alpha(-1, voltar ? 0.3f : 0.16f));
            Mesa.redondo(g, x + 6, ty + 1, this.LATERAL - 10, 12, 4, voltar ? Draw.mix(this.realce, -1, 0.12f * a) : Draw.mix(-14539989, -13355457, a));
            int cor = !e.pode() ? -10592151 : (voltar ? -15724262 : -1447184);
            Mesa.glifo(g, e.glifo(), x + 11, ty + 2, cor);
            Mesa.texto(g, f, Mesa.cortar(f, e.nome(), this.LATERAL - 34), x + 25, ty + 3, cor);
            ty += 17;
        }
    }

    private void irPara(int qual) {
        this.parte = qual;
        this.focar(null);
    }

    int[] lugarDoAviso() {
        return new int[]{this.GX + this.GW / 2, this.PY + this.PH - 24};
    }

    @Override
    void desenharAviso(GuiGraphics g, Component aviso, boolean ok, long desde) {
        int[] a = this.lugarDoAviso();
        PeleModerna.aviso(g, this.f_96547_, aviso, ok, desde, a[0], a[1]);
    }

    @Override
    void desenharDica(GuiGraphics g, String texto) {
        this.m.dica(g, this.f_96547_, texto, 0, 0, this.escala.W, this.escala.H);
    }

    @Override
    boolean apertou(double mx, double my, int botao) {
        return this.pegarBarra(mx, my);
    }

    @Override
    boolean rolou(double mx, double my, double delta) {
        return this.rolouNosGrupos(mx, my, delta, this.tipos[this.parte] == 2, this.tipos[this.parte] == 3);
    }

    @Override
    public boolean m_7933_(int tecla, int scan, int mods) {
        EditBox campo = this.campoFocado();
        if (campo == null) {
            if (tecla == 258) {
                this.irPara(Math.floorMod(this.parte + ((mods & 1) != 0 ? -1 : 1), this.partes.length));
                PeleModerna.som();
                return true;
            }
            if (tecla == 32 && this.canControl) {
                this.controle(ControlAction.TOGGLE);
                return true;
            }
        }
        return super.m_7933_(tecla, scan, mods);
    }

    @Override
    void som(String zona) {
        PeleModerna.som();
    }

    record Extra(String id, Glifo glifo, String nome, Runnable acao, @Nullable Component dica, boolean pode) {
    }
}

