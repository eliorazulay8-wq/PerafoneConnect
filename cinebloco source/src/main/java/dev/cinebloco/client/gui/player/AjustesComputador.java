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
import dev.cinebloco.client.gui.player.AjustesProprios;
import dev.cinebloco.client.gui.player.Mesa;
import dev.cinebloco.client.media.ScreenRuntime;
import dev.cinebloco.client.peraos.Glifo;
import dev.cinebloco.screen.ControlAction;
import dev.cinebloco.screen.MediaProgram;
import java.util.ArrayList;
import javax.annotation.Nullable;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

public final class AjustesComputador
extends AjustesEmGrupos {
    private static final int SX = 8;
    private static final int SY = 6;
    private static final int SW = 524;
    private static final int JX = 18;
    private static final int JY = 23;
    private static final int JW = 388;
    private static final int JH = 239;
    private static final int LATERAL = 112;
    private static final int MX = 414;
    private static final int MY = 23;
    private static final int MW = 110;
    private static final int MVH = 60;
    private static final int MH = 106;
    private static final String[] PARTES = new String[]{"aj.tela", "aj.som", "aj.quem", "aj.canais"};
    private static final Glifo[] GLIFOS = new Glifo[]{Glifo.MONITOR, Glifo.VOLUME, Glifo.PESSOA, Glifo.TRANSMITIR};
    private static final int[] CORES = new int[]{-12743681, -45189, -13318311, -24822};
    private final boolean escuro;
    private int parte;
    private boolean menuAberto;
    private int[] areaDoMenu = new int[]{0, 0, 0, 0};

    public AjustesComputador(ScreenBlockEntity be, int permissions, boolean viaRemote, @Nullable Screen parent, boolean escuro) {
        super(be, permissions, viaRemote, parent, 540, 330, escuro, 0, 140, 256, 55, 262);
        this.escuro = escuro;
    }

    @Override
    AjustesProprios outra() {
        AjustesComputador a = new AjustesComputador(this.be, this.permissions, this.viaRemote, this.parent, this.escuro);
        a.parte = this.parte;
        return a;
    }

    @Override
    void desenhar(GuiGraphics g) {
        Font f = this.f_96547_;
        this.comecar();
        this.m.fundo(g);
        this.m.barraDeMenus(g, f, this.menuAberto, () -> {
            this.menuAberto = !this.menuAberto;
        });
        Mesa.negrito(g, f, AjustesComputador.t("ajustes", new Object[0]), 30, 8, this.m.barraTexto);
        this.m.janela(g, f, 18, 23, 388, 239, AjustesComputador.t("ajustes", new Object[0]));
        this.m.semaforo(g, "ja", 23, 26, this::m_7379_, null, null, (Component)Component.m_237115_((String)"cinebloco.pc.aj.voltar"), null);
        this.lateral(g, f);
        Mesa.negrito(g, f, AjustesComputador.t(PARTES[this.parte], new Object[0]), this.GX, 42, this.m.texto);
        switch (this.parte) {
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
        this.playerPequeno(g, f);
        this.dock(g, f);
        if (this.menuAberto) {
            boolean ligado = this.be.isOn();
            ArrayList<Mesa.ItemDeMenu> itens = new ArrayList<Mesa.ItemDeMenu>();
            itens.add(new Mesa.ItemDeMenu(AjustesComputador.t("aj.voltar", new Object[0]), this::m_7379_, true));
            itens.add(new Mesa.ItemDeMenu(AjustesComputador.t("menu.area", new Object[0]), this::abrirArea, true));
            itens.add(Mesa.ItemDeMenu.fio());
            itens.add(new Mesa.ItemDeMenu(AjustesComputador.t(ligado ? "menu.desligar" : "menu.ligar", new Object[0]), () -> this.controle(ControlAction.POWER), this.canControl));
            this.areaDoMenu = this.m.menu(g, f, itens, () -> {
                this.menuAberto = false;
            });
        }
    }

    private void lateral(GuiGraphics g, Font f) {
        int x = 18;
        int y = 35;
        Mesa.redondo(g, x, y, 112, 227, 4, this.m.lateral, false, true);
        g.m_280509_(x + 112 - 4, y, x + 112, 258, this.m.lateral);
        g.m_280509_(x + 112, y, x + 112 + 1, 262, this.m.fio);
        Mesa.negrito(g, f, Mesa.cortarNegrito(f, this.be.displayName().getString(), 96), x + 8, y + 7, this.m.texto);
        String dono = this.be.access().ownerName.isEmpty() ? "\u2014" : this.be.access().ownerName;
        Mesa.glifo(g, Glifo.PESSOA, x + 8, y + 17, this.m.fraco);
        Mesa.texto(g, f, Mesa.cortar(f, dono, 82), x + 21, y + 18, this.m.fraco);
        g.m_280509_(x + 8, y + 31, x + 112 - 8, y + 32, this.m.fio);
        for (int i = 0; i < PARTES.length; ++i) {
            int ly = y + 38 + i * 18;
            int qual = i;
            float a = this.m.zona("parte_" + i, x + 4, ly, x + 112 - 4, ly + 17, () -> this.irPara(qual), null, true);
            if (i == this.parte) {
                Mesa.redondo(g, x + 4, ly, 104, 17, 4, this.m.realce);
            } else if (a > 0.01f) {
                Mesa.redondo(g, x + 4, ly, 104, 17, 4, Draw.alpha(this.m.escuro ? -1 : -16777216, 0.07f * a));
            }
            Mesa.redondo(g, x + 8, ly + 2, 13, 13, 3, CORES[i]);
            Mesa.glifo(g, GLIFOS[i], x + 10, ly + 4, -1);
            Mesa.texto(g, f, AjustesComputador.t(PARTES[i], new Object[0]), x + 26, ly + 5, i == this.parte ? this.m.sobreRealce : this.m.texto);
        }
    }

    private void irPara(int qual) {
        this.parte = qual;
        this.focar(null);
    }

    private void playerPequeno(GuiGraphics g, Font f) {
        ScreenRuntime.Content content;
        this.m.janela(g, f, 414, 23, 110, 106, AjustesComputador.t("player", new Object[0]));
        this.m.semaforo(g, "jm", 419, 26, null, null, null, null, null);
        int x = 415;
        int y = 35;
        int w = 108;
        int h = 60;
        g.m_280509_(x, y, x + w, y + h, -16777216);
        boolean ligado = this.be.isOn();
        MediaProgram prog = this.rt.program();
        boolean tem = prog != null && prog.hasMedia();
        boolean tocando = tem && prog.clock().playing() && ligado;
        ScreenRuntime.Content content2 = content = ligado ? this.rt.content() : null;
        if (content != null) {
            float ta = (float)content.width() / (float)Math.max(1, content.height());
            float bw = w;
            float bh = (float)w / ta;
            if (bh > (float)h) {
                bh = h;
                bw = (float)h * ta;
            }
            int b = Math.round(255.0f * Math.max(0.05f, Math.min(1.0f, this.draft.brightness)));
            Draw.texRound(g, content.texture(), (float)x + ((float)w - bw) / 2.0f, (float)y + ((float)h - bh) / 2.0f, bw, bh, 0.0f, this.draft.flipX ? 1.0f : 0.0f, this.draft.flipY ? 1.0f : 0.0f, this.draft.flipX ? 0.0f : 1.0f, this.draft.flipY ? 0.0f : 1.0f, 0xFF000000 | b << 16 | b << 8 | b);
        } else {
            Mesa.glifo(g, ligado ? (tem ? Glifo.MUSICA : Glifo.PLAY) : Glifo.LIGAR, x + w / 2 - 4, y + h / 2 - 4, -10855578);
        }
        String nome = tem ? this.rt.title() : Component.m_237115_((String)(ligado ? "cinebloco.player.empty_title" : "cinebloco.pc.desligado")).getString();
        int corte = nome.indexOf(" \u2014 ");
        Mesa.texto(g, f, Mesa.cortar(f, corte > 0 ? nome.substring(0, corte) : nome, 98), 420, y + h + 5, this.m.texto);
        int cx = 469;
        int by = y + h + 18;
        this.m.botaoGlifo(g, "prev", Glifo.ANTERIOR, cx - 26, by, () -> this.controle(ControlAction.PREV), (Component)Component.m_237115_((String)"cinebloco.gui.prev"), this.canControl, false, this.m.texto);
        this.m.botaoGlifo(g, "toggle", tocando ? Glifo.PAUSA : Glifo.PLAY, cx - 4, by, () -> this.controle(ControlAction.TOGGLE), (Component)Component.m_237115_((String)(tocando ? "cinebloco.player.pause" : "cinebloco.player.play")), this.canControl, false, this.m.texto);
        this.m.botaoGlifo(g, "next", Glifo.PROXIMO, cx + 18, by, () -> this.controle(ControlAction.NEXT), (Component)Component.m_237115_((String)"cinebloco.gui.next"), this.canControl, false, this.m.texto);
    }

    private void dock(GuiGraphics g, Font f) {
        boolean ligado = this.be.isOn();
        ArrayList<Mesa.NoDock> itens = new ArrayList<Mesa.NoDock>();
        itens.add(new Mesa.NoDock("player", "player", AjustesComputador.t("player", new Object[0]), this::m_7379_, true, true));
        itens.add(new Mesa.NoDock("ajustes", "ajustes", AjustesComputador.t("ajustes", new Object[0]), () -> {}, true, true));
        itens.add(new Mesa.NoDock("area", "area_som", Component.m_237115_((String)"cinebloco.zone.title").getString(), this::abrirArea, false, true));
        itens.add(new Mesa.NoDock("energia", "energia", Component.m_237115_((String)(ligado ? "cinebloco.player.power_off" : "cinebloco.player.power_on")).getString(), () -> this.controle(ControlAction.POWER), false, this.canControl));
        this.m.dock(g, f, itens);
    }

    @Override
    void desenharAviso(GuiGraphics g, Component aviso, boolean ok, long desde) {
        this.m.aviso(g, this.f_96547_, aviso, ok, desde);
    }

    @Override
    void desenharDica(GuiGraphics g, String texto) {
        this.m.dica(g, this.f_96547_, texto);
    }

    @Override
    boolean apertou(double mx, double my, int botao) {
        if (this.menuAberto && !this.dentro(mx, my, this.areaDoMenu[0], this.areaDoMenu[1], this.areaDoMenu[2], this.areaDoMenu[3]) && !this.dentro(mx, my, 10, 6, 24, 18)) {
            this.menuAberto = false;
            return true;
        }
        return this.pegarBarra(mx, my);
    }

    @Override
    boolean rolou(double mx, double my, double delta) {
        return this.rolouNosGrupos(mx, my, delta, this.parte == 2, this.parte == 3);
    }

    @Override
    public boolean m_7933_(int tecla, int scan, int mods) {
        EditBox campo = this.campoFocado();
        if (campo == null) {
            if (tecla == 256 && this.menuAberto) {
                this.menuAberto = false;
                return true;
            }
            if (tecla == 258) {
                this.irPara(Math.floorMod(this.parte + ((mods & 1) != 0 ? -1 : 1), PARTES.length));
                Mesa.somTecla();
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
        Mesa.somMouse();
    }

    @Override
    void digitou() {
        Mesa.somTecla();
    }
}

