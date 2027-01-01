/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  javax.annotation.Nullable
 *  net.minecraft.client.gui.Font
 *  net.minecraft.client.gui.GuiGraphics
 *  net.minecraft.client.gui.screens.Screen
 *  net.minecraft.network.chat.Component
 */
package dev.cinebloco.client.gui.player;

import dev.cinebloco.block.ScreenBlockEntity;
import dev.cinebloco.client.gui.Anim;
import dev.cinebloco.client.gui.player.AjustesNoPainel;
import dev.cinebloco.client.gui.player.AjustesProprios;
import dev.cinebloco.client.gui.player.Mesa;
import dev.cinebloco.client.gui.player.PeleModerna;
import dev.cinebloco.client.gui.player.PeleTelao;
import dev.cinebloco.client.peraos.Glifo;
import dev.cinebloco.screen.ControlAction;
import dev.cinebloco.screen.MediaProgram;
import javax.annotation.Nullable;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

public final class AjustesTelao
extends AjustesNoPainel {
    private static final int VX = 102;
    private static final int VY = 279;
    private static final int VW = 160;
    private static final int VFD = -14758;
    private static final int VFD_FRACO = -5736148;
    private final Anim apagadas = new Anim(2.2f);
    private String apertada = "";
    private long apertadaEm;
    private long volumeEm;
    private boolean pegouBotao;
    private boolean girou;
    private double pegouX;
    private double pegouY;

    public AjustesTelao(ScreenBlockEntity be, int permissions, boolean viaRemote, @Nullable Screen parent) {
        super(be, permissions, viaRemote, parent, 540, 330, -870325, 80, 27, 380, 212, 94, true);
        this.chave3d = "cinebloco.mod.telao.s3d";
    }

    @Override
    AjustesProprios outra() {
        AjustesTelao a = new AjustesTelao(this.be, this.permissions, this.viaRemote, this.parent);
        a.parte = this.parte;
        return a;
    }

    private boolean tocando() {
        MediaProgram prog = this.rt.program();
        return this.be.isOn() && prog != null && prog.hasMedia() && prog.clock().playing();
    }

    @Override
    void cena(GuiGraphics g, long agora) {
        g.m_280163_(PeleTelao.FUNDO, 0, 0, 0.0f, 0.0f, 540, 330, 540, 330);
        PeleTelao.luzes(g, this.apagadas.to(this.tocando() ? 1.0f : 0.0f));
        if (this.be.isOn()) {
            g.m_280509_(54, 12, 486, 255, -16448250);
            this.quadro(g, 54.0f, 12.0f, 432.0f, 243.0f);
        }
        PeleTelao.led(g, this.be.isOn());
    }

    private boolean afundada(String id) {
        return id.equals(this.apertada) && System.currentTimeMillis() - this.apertadaEm < 150L;
    }

    private int volume() {
        return Math.round(this.draft.volume * 100.0f);
    }

    private void porVolume(int v) {
        if ((v = AjustesTelao.entre(v, 0, 100)) == this.volume() && !this.draft.muted) {
            return;
        }
        this.draft.volume = (float)v / 100.0f;
        if (v > 0) {
            this.draft.muted = false;
        }
        this.mudou();
        this.volumeEm = System.currentTimeMillis();
    }

    @Override
    void foraDoPainel(GuiGraphics g, Font f, long agora) {
        boolean ligado = this.be.isOn();
        PeleTelao.energia(this.m, g, ligado, () -> this.controle(ControlAction.POWER), this.canControl, this.afundada("energia"));
        if (ligado) {
            this.visor(g, f, agora);
        }
        PeleTelao.tecla(this.m, g, "prev", 280, 8, Glifo.ANTERIOR, () -> this.controle(ControlAction.PREV), (Component)Component.m_237115_((String)"cinebloco.gui.prev"), this.canControl && ligado, false, this.afundada("prev"));
        PeleTelao.tocar(this.m, g, this.tocando(), () -> this.controle(ControlAction.TOGGLE), this.canControl && ligado, this.afundada("toggle"));
        PeleTelao.tecla(this.m, g, "next", 324, 8, Glifo.PROXIMO, () -> this.controle(ControlAction.NEXT), (Component)Component.m_237115_((String)"cinebloco.gui.next"), this.canControl && ligado, false, this.afundada("next"));
        int x = 346;
        int passo = 17;
        PeleTelao.tecla(this.m, g, "shuffle", x, 7, Glifo.ALEATORIO, null, null, false, false, false);
        PeleTelao.tecla(this.m, g, "repeat", x + passo, 7, Glifo.REPETIR, null, null, false, false, false);
        PeleTelao.tecla(this.m, g, "buscar", x + passo * 2, 7, Glifo.BUSCA, null, null, false, false, false);
        PeleTelao.tecla(this.m, g, "fila", x + passo * 3, 7, Glifo.FILA, null, null, false, false, false);
        PeleTelao.tecla(this.m, g, "ajustes", x + passo * 4, 7, Glifo.ENGRENAGEM, this::m_7379_, (Component)Component.m_237115_((String)"cinebloco.mod.voltar"), true, true, this.afundada("ajustes"));
        float ab = this.m.zona("volume", 429, 279, 464, 314, () -> {}, (Component)Component.m_237115_((String)"cinebloco.mod.volume_dica"), this.canEdit);
        PeleTelao.botaoDoVolume(g, this.volume(), this.draft.muted || this.draft.volume <= 0.0f, ligado, this.pegouBotao ? 1.0f : ab);
    }

    private void visor(GuiGraphics g, Font f, long agora) {
        if (agora - this.volumeEm < 1400L) {
            PeleTelao.volumeNoVisor(g, f, this.draft.muted ? 0 : this.volume());
            return;
        }
        MediaProgram prog = this.rt.program();
        boolean tem = prog != null && prog.hasMedia();
        String nome = tem ? this.rt.title() : Component.m_237115_((String)"cinebloco.player.empty_title").getString();
        Mesa.texto(g, f, Mesa.cortar(f, nome, 148), 108, 283, tem ? -14758 : -5736148);
        Mesa.glifo(g, Glifo.ENGRENAGEM, 108, 296, -5736148);
        Mesa.texto(g, f, AjustesTelao.tp("mod.menu_visor", new Object[0]), 121, 297, -5736148);
    }

    @Override
    boolean apertou(double mx, double my, int botao) {
        if (botao == 0 && this.canEdit && PeleTelao.noBotao(mx, my)) {
            this.pegouBotao = true;
            this.arrastando = true;
            this.girou = false;
            this.pegouX = mx;
            this.pegouY = my;
            return true;
        }
        return super.apertou(mx, my, botao);
    }

    @Override
    boolean arrastou(double mx, double my) {
        if (!this.pegouBotao) {
            return super.arrastou(mx, my);
        }
        if (!this.girou && Math.hypot(mx - this.pegouX, my - this.pegouY) < 2.0) {
            return true;
        }
        this.girou = true;
        this.porVolume(PeleTelao.volumeNoAngulo(mx, my));
        return true;
    }

    @Override
    public boolean m_6348_(double mxTela, double myTela, int botao) {
        if (this.pegouBotao) {
            this.pegouBotao = false;
            if (!this.girou) {
                this.draft.muted = !this.draft.muted;
                this.mudou();
                this.volumeEm = System.currentTimeMillis();
            }
            PeleModerna.som();
        }
        return super.m_6348_(mxTela, myTela, botao);
    }

    @Override
    boolean rolou(double mx, double my, double delta) {
        if (this.canEdit && this.dentro(mx, my, 74, 270, 466, 322)) {
            this.porVolume(this.volume() + (delta > 0.0 ? 5 : -5));
            return true;
        }
        return super.rolou(mx, my, delta);
    }

    @Override
    void som(String zona) {
        this.apertada = zona;
        this.apertadaEm = System.currentTimeMillis();
        super.som(zona);
    }
}

