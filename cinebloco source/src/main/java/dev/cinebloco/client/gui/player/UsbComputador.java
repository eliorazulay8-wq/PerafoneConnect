/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.mojang.math.Axis
 *  javax.annotation.Nullable
 *  net.minecraft.client.gui.Font
 *  net.minecraft.client.gui.GuiGraphics
 *  net.minecraft.client.gui.screens.Screen
 *  net.minecraft.network.chat.Component
 *  net.minecraft.network.chat.FormattedText
 *  net.minecraft.util.FormattedCharSequence
 *  net.minecraft.util.Mth
 */
package dev.cinebloco.client.gui.player;

import com.mojang.math.Axis;
import dev.cinebloco.block.ScreenBlockEntity;
import dev.cinebloco.client.ClientClock;
import dev.cinebloco.client.gui.Draw;
import dev.cinebloco.client.gui.player.CbScreen;
import dev.cinebloco.client.gui.player.Covers;
import dev.cinebloco.client.gui.player.Escala;
import dev.cinebloco.client.gui.player.Mesa;
import dev.cinebloco.client.gui.player.PlayerScreen;
import dev.cinebloco.client.gui.player.UsbScreen;
import dev.cinebloco.client.media.ImageCache;
import dev.cinebloco.client.media.MediaManager;
import dev.cinebloco.client.media.ScreenRuntime;
import dev.cinebloco.client.peraos.Glifo;
import dev.cinebloco.client.render.UsbMenu;
import dev.cinebloco.net.C2SControl;
import dev.cinebloco.net.C2STapeOp;
import dev.cinebloco.net.CBNetwork;
import dev.cinebloco.screen.ControlAction;
import dev.cinebloco.screen.MediaItem;
import dev.cinebloco.screen.MediaProgram;
import dev.cinebloco.screen.ScreenType;
import java.util.ArrayList;
import java.util.List;
import javax.annotation.Nullable;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.FormattedText;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.util.Mth;

public class UsbComputador
extends CbScreen {
    private static final int SX = 8;
    private static final int SY = 6;
    private static final int SW = 524;
    private static final int JX = 18;
    private static final int JY = 23;
    private static final int JW = 504;
    private static final int JH = 239;
    private static final int LATERAL = 112;
    private static final int GX = 140;
    private static final int GW = 372;
    private static final int COLS = 4;
    private static final int VAO = 8;
    private static final int CW = 87;
    private static final int TH = 48;
    private static final int CH = 70;
    private static final int GRADE_Y = 60;
    private static final int MINI_Y = 231;
    private static final int LINS = Math.max(1, 2);
    private final ScreenBlockEntity be;
    private final int permissions;
    private final boolean viaRemote;
    private final boolean canControl;
    private final boolean canEdit;
    private final Escala escala = new Escala(540, 330);
    private final Mesa m;
    private final Covers covers = new Covers();
    private int page;
    private boolean menuAberto;
    private int[] areaDoMenu = new int[]{0, 0, 0, 0};
    private String dicaDe = "";
    private long dicaDesde;

    public UsbComputador(ScreenBlockEntity be, int permissions, boolean viaRemote) {
        super((Component)Component.m_237115_((String)"cinebloco.usb.title"));
        this.be = be;
        this.permissions = permissions;
        this.viaRemote = viaRemote;
        this.canControl = (permissions & 1) != 0;
        this.canEdit = (permissions & 2) != 0;
        this.m = new Mesa(this, this.ctl().type() == ScreenType.MONITOR_PRETO);
    }

    private ScreenBlockEntity ctl() {
        return this.be.controller() != null ? this.be.controller() : this.be;
    }

    @Nullable
    private MediaProgram lista() {
        return this.ctl().tapeProgram();
    }

    private static String t(String chave, Object ... a) {
        return Component.m_237110_((String)("cinebloco.pc." + chave), (Object[])a).getString();
    }

    public boolean m_7043_() {
        return false;
    }

    protected void m_7856_() {
        this.escala.medir(this.f_96543_, this.f_96544_);
    }

    public void m_86600_() {
        this.covers.tick();
        if (this.be.m_58901_() || !this.ctl().hasPendrive() || !this.ctl().usbNaTela()) {
            this.f_96541_.m_91152_((Screen)(this.be.m_58901_() ? null : new PlayerScreen(this.be, this.permissions, this.viaRemote)));
        }
    }

    public void m_7861_() {
        this.covers.releaseAll();
        super.m_7861_();
    }

    private void usb(int op, int value) {
        CBNetwork.sendToServer(new C2STapeOp(this.ctl().m_58899_(), op, value));
    }

    private void controle(ControlAction a, long value) {
        CBNetwork.sendToServer(new C2SControl(this.ctl().m_58899_(), a, value));
    }

    private void abrirPlayer() {
        this.f_96541_.m_91152_((Screen)new PlayerScreen(this.be, this.permissions, this.viaRemote));
    }

    private int tocandoIndex(@Nullable MediaProgram p) {
        if (p == null || !p.hasMedia() || this.ctl().usbMenu()) {
            return -1;
        }
        int i = p.index();
        return i >= 0 && i < p.size() ? i : -1;
    }

    public void m_88315_(GuiGraphics g, int mx, int my, float pt) {
        CbScreen.Zone z;
        this.beginFrame((int)Math.floor(this.escala.x(mx)), (int)Math.floor(this.escala.y(my)));
        this.m_280273_(g);
        g.m_280168_().m_85836_();
        this.escala.aplicar(g);
        Font f = this.f_96547_;
        MediaProgram p = this.lista();
        List<Object> itens = p == null ? List.of() : p.items();
        int atual = this.tocandoIndex(p);
        String nome = UsbMenu.nameOf(this.ctl());
        this.m.fundo(g);
        this.m.barraDeMenus(g, f, this.menuAberto, () -> {
            this.menuAberto = !this.menuAberto;
        });
        Mesa.negrito(g, f, UsbComputador.t("pen.arquivos", new Object[0]), 30, 8, this.m.barraTexto);
        this.m.janela(g, f, 18, 23, 504, 239, UsbComputador.t("pen.titulo", nome));
        this.m.semaforo(g, "j", 23, 26, this::abrirPlayer, null, null, (Component)Component.m_237115_((String)"cinebloco.pc.aj.voltar"), null);
        this.lateral(g, f, nome, itens.size());
        this.botoes(g, f, p, itens);
        this.grade(g, f, itens, atual);
        this.tocando(g, f, p, atual);
        this.dock(g, f);
        if (this.menuAberto) {
            boolean ligado = this.ctl().isOn();
            ArrayList<Mesa.ItemDeMenu> menu = new ArrayList<Mesa.ItemDeMenu>();
            menu.add(new Mesa.ItemDeMenu(UsbComputador.t("aj.voltar", new Object[0]), this::abrirPlayer, true));
            menu.add(new Mesa.ItemDeMenu(Component.m_237115_((String)"cinebloco.usb.eject").getString(), () -> CBNetwork.sendToServer(new C2STapeOp(this.ctl().m_58899_())), this.canEdit));
            menu.add(Mesa.ItemDeMenu.fio());
            menu.add(new Mesa.ItemDeMenu(UsbComputador.t(ligado ? "menu.desligar" : "menu.ligar", new Object[0]), () -> this.controle(ControlAction.POWER, 0L), this.canControl));
            this.areaDoMenu = this.m.menu(g, f, menu, () -> {
                this.menuAberto = false;
            });
        }
        String id = (z = this.zoneAt(this.mouseX, this.mouseY)) == null ? "" : z.id();
        long agora = System.currentTimeMillis();
        if (!id.equals(this.dicaDe)) {
            this.dicaDe = id;
            this.dicaDesde = agora;
        }
        if (z != null && z.tip() != null && agora - this.dicaDesde >= 450L) {
            this.m.dica(g, f, z.tip().getString());
        }
        g.m_280168_().m_85849_();
    }

    private void lateral(GuiGraphics g, Font f, String nome, int quantos) {
        int x = 18;
        int y = 35;
        Mesa.redondo(g, x, y, 112, 227, 4, this.m.lateral, false, true);
        g.m_280509_(x + 112 - 4, y, x + 112, 258, this.m.lateral);
        g.m_280509_(x + 112, y, x + 112 + 1, 262, this.m.fio);
        Mesa.texto(g, f, UsbComputador.t("pen.aparelhos", new Object[0]), x + 8, y + 7, this.m.fraco);
        Mesa.redondo(g, x + 4, y + 18, 104, 17, 4, this.m.realce);
        Mesa.glifo(g, Glifo.USB, x + 9, y + 22, -1);
        Mesa.texto(g, f, Mesa.cortar(f, nome, 66), x + 22, y + 23, -1);
        this.m.botaoGlifo(g, "ejetar", Glifo.EJETAR, x + 112 - 19, y + 22, () -> CBNetwork.sendToServer(new C2STapeOp(this.ctl().m_58899_())), (Component)Component.m_237115_((String)"cinebloco.usb.eject"), this.canEdit, false, -1);
        float tt = (float)(System.currentTimeMillis() % 6000L) / 6000.0f * ((float)Math.PI * 2);
        Mesa.disco(g, x + 56, y + 92, 15, Draw.alpha(this.m.realce, 0.14f));
        g.m_280168_().m_85836_();
        g.m_280168_().m_252880_((float)x + 56.0f, (float)(y + 92), 120.0f);
        g.m_280168_().m_252781_(Axis.f_252436_.m_252977_((float)Math.sin(tt) * 18.0f));
        g.m_280168_().m_252781_(Axis.f_252529_.m_252977_((float)Math.cos(tt) * 6.0f));
        g.m_280168_().m_85841_(3.6f, 3.6f, 3.6f);
        g.m_280168_().m_252880_(0.0f, 0.0f, -150.0f);
        g.m_280480_(this.ctl().tape(), -8, -8);
        g.m_280168_().m_85849_();
        Mesa.centro(g, f, Component.m_237110_((String)(quantos == 1 ? "cinebloco.pendrive.one" : "cinebloco.pendrive.count"), (Object[])new Object[]{quantos}).getString(), x + 56, y + 128, this.m.fraco);
        int ly = 226;
        for (FormattedCharSequence linha : f.m_92923_((FormattedText)Component.m_237113_((String)UsbComputador.t("pen.encher", new Object[0])), 96)) {
            g.m_280649_(f, linha, x + 8, ly, this.m.apagado, false);
            ly += 10;
        }
    }

    private void botoes(GuiGraphics g, Font f, @Nullable MediaProgram p, List<MediaItem> itens) {
        int y = 41;
        int x = 140;
        String tudo = Component.m_237115_((String)"cinebloco.usb.play_all").getString();
        int w = f.m_92895_(tudo) + 16;
        this.m.botao(g, f, "tocar_tudo", x, y, w, tudo, 1, () -> this.usb(1, 0), null, this.canControl && !itens.isEmpty());
        x += w + 5;
        String continuar = UsbMenu.resumeLabel(this.ctl(), p);
        if (continuar != null) {
            String c = Mesa.cortar(f, continuar, 130);
            w = f.m_92895_(c) + 14;
            this.m.botao(g, f, "continuar", x, y, w, c, 0, () -> this.usb(2, 0), null, this.canControl);
            x += w + 5;
        }
        boolean mistura = p != null && p.shuffle();
        String ale = Component.m_237115_((String)"cinebloco.usb.shuffle").getString();
        w = f.m_92895_(ale) + 26;
        float a = this.m.zona("aleatorio", x, y, x + w, y + 12, () -> this.controle(ControlAction.SHUFFLE, 0L), null, this.canEdit && !itens.isEmpty());
        Mesa.caixa(g, x, y, w, 12, 3, mistura ? Draw.alpha(this.m.realce, 0.2f) : Draw.mix(this.m.botao, this.m.realce, 0.1f * a), mistura ? this.m.realce : this.m.campoBorda);
        Mesa.glifo(g, Glifo.ALEATORIO, x + 5, y + 2, mistura ? this.m.realce : (this.canEdit ? this.m.texto : this.m.apagado));
        Mesa.texto(g, f, ale, x + 18, y + 2, mistura ? this.m.realce : (this.canEdit && !itens.isEmpty() ? this.m.texto : this.m.apagado));
        int por = 4 * LINS;
        int paginas = Math.max(1, (itens.size() + por - 1) / por);
        this.page = Mth.m_14045_((int)this.page, (int)0, (int)(paginas - 1));
        if (paginas > 1) {
            int rx = 512;
            this.m.botaoGlifo(g, "pag_mais", Glifo.SEGUIR, rx - 10, y + 2, () -> {
                this.page = Math.min(paginas - 1, this.page + 1);
            }, (Component)Component.m_237115_((String)"cinebloco.usb.next_page"), this.page < paginas - 1, false, this.m.texto);
            this.m.botaoGlifo(g, "pag_menos", Glifo.VOLTAR, rx - 24, y + 2, () -> {
                this.page = Math.max(0, this.page - 1);
            }, (Component)Component.m_237115_((String)"cinebloco.usb.prev_page"), this.page > 0, false, this.m.texto);
            Mesa.direita(g, f, Component.m_237110_((String)"cinebloco.usb.page", (Object[])new Object[]{this.page + 1, paginas}).getString(), rx - 30, y + 2, this.m.fraco);
        }
    }

    private void grade(GuiGraphics g, Font f, List<MediaItem> itens, int atual) {
        if (itens.isEmpty()) {
            Mesa.centro(g, f, Component.m_237115_((String)"cinebloco.usb.empty").getString(), 326, 141, this.m.fraco);
            return;
        }
        int por = 4 * LINS;
        int i = this.page * por;
        int k = 0;
        while (i < Math.min(itens.size(), (this.page + 1) * por)) {
            String dur;
            MediaItem it = itens.get(i);
            int cx = 140 + k % 4 * 95;
            int cy = 60 + k / 4 * 78;
            boolean em = this.canControl && this.mouseX >= cx - 2 && this.mouseX < cx + 87 + 2 && this.mouseY >= cy - 2 && this.mouseY < cy + 70;
            float a = this.hover("item_" + i).to(em ? 1.0f : 0.0f);
            if (i == atual) {
                Mesa.redondo(g, cx - 3, cy - 3, 93, 74, 3, Draw.alpha(this.m.realce, this.m.escuro ? 0.3f : 0.16f));
            } else if (a > 0.01f) {
                Mesa.redondo(g, cx - 3, cy - 3, 93, 74, 3, Draw.alpha(this.m.escuro ? -1 : -16777216, 0.07f * a));
            }
            String tipo = UsbScreen.tipo(it);
            ImageCache.Entry e = this.covers.get(Covers.thumbOf(it), 160);
            if (e != null && e.status() == ImageCache.Status.READY) {
                float[] uv = Draw.coverUv(e.width(), e.height(), 87.0f, 48.0f);
                Draw.texRound(g, e.texture(), cx, cy, 87.0f, 48.0f, 0.0f, uv[0], uv[1], uv[2], uv[3], -1);
            } else {
                g.m_280509_(cx, cy, cx + 87, cy + 48, this.m.escuro ? -15066336 : -2499872);
                Mesa.glifo(g, "imagem".equals(tipo) ? Glifo.FOTO : ("m\u00fasica".equals(tipo) ? Glifo.MUSICA : Glifo.PLAY), cx + 43 - 4, cy + 24 - 4, this.m.fraco);
            }
            if (i == atual) {
                g.m_280509_(cx, cy, cx + 17, cy + 13, -1342177280);
                for (int b = 0; b < 3; ++b) {
                    int alto = 3 + (int)Math.round(3.0 + 3.0 * Math.sin((double)System.currentTimeMillis() / 150.0 + (double)b * 1.9));
                    g.m_280509_(cx + 4 + b * 4, cy + 11 - alto, cx + 6 + b * 4, cy + 11, -1);
                }
            }
            String string = dur = it.hintMs() > 0L ? UsbMenu.time(it.hintMs()) : "";
            if (!dur.isEmpty()) {
                g.m_280509_(cx + 87 - f.m_92895_(dur) - 5, cy + 48 - 11, cx + 87 - 1, cy + 48 - 1, -654311424);
                Mesa.direita(g, f, dur, cx + 87 - 3, cy + 48 - 10, -1);
            }
            Mesa.texto(g, f, Mesa.cortar(f, UsbMenu.titleOf(it), 87), cx, cy + 48 + 3, i == atual ? this.m.realce : this.m.texto);
            Mesa.texto(g, f, Component.m_237115_((String)("cinebloco.usb.kind_" + ("imagem".equals(tipo) ? "image" : ("m\u00fasica".equals(tipo) ? "music" : "video")))).getString(), cx, cy + 48 + 12, this.m.fraco);
            int qual = i;
            this.zone("item_" + i, cx - 2, cy - 2, 91.0f, 72.0f, () -> this.usb(1, qual), null, this.canControl);
            ++i;
            ++k;
        }
    }

    private void tocando(GuiGraphics g, Font f, @Nullable MediaProgram p, int atual) {
        int x = 140;
        int y = 231;
        int w = 372;
        Mesa.caixa(g, x, y, w, 26, 4, this.m.grupo, this.m.fio);
        if (p == null || atual < 0) {
            Mesa.centro(g, f, Component.m_237115_((String)"cinebloco.usb.pick").getString(), x + w / 2, y + 9, this.m.fraco);
            return;
        }
        MediaItem it = p.items().get(atual);
        ImageCache.Entry e = this.covers.get(Covers.thumbOf(it), 64);
        if (e != null && e.status() == ImageCache.Status.READY) {
            float[] uv = Draw.coverUv(e.width(), e.height(), 32.0f, 18.0f);
            Draw.texRound(g, e.texture(), x + 4, y + 4, 32.0f, 18.0f, 0.0f, uv[0], uv[1], uv[2], uv[3], -1);
        } else {
            Mesa.redondo(g, x + 4, y + 4, 32, 18, 2, this.m.realce);
            Mesa.glifo(g, Glifo.PLAY, x + 16, y + 9, -1);
        }
        ScreenRuntime rt = MediaManager.runtime(this.ctl());
        long pos = Math.max(0L, rt.positionMs(ClientClock.serverNow()));
        long dur = p.effectiveDuration();
        Mesa.texto(g, f, Mesa.cortar(f, UsbMenu.titleOf(it), 120), x + 41, y + 4, this.m.texto);
        Mesa.texto(g, f, UsbMenu.time(pos) + (String)(dur > 0L ? " / " + UsbMenu.time(dur) : ""), x + 41, y + 14, this.m.fraco);
        boolean tocando = p.clock().playing() && this.ctl().isOn();
        int cx = x + 190;
        this.m.botaoGlifo(g, "m_volta", Glifo.ANTERIOR, cx - 22, y + 9, () -> this.controle(ControlAction.PREV, 0L), (Component)Component.m_237115_((String)"cinebloco.gui.prev"), this.canControl, false, this.m.texto);
        this.m.botaoGlifo(g, "m_toca", tocando ? Glifo.PAUSA : Glifo.PLAY, cx - 4, y + 9, () -> this.controle(ControlAction.TOGGLE, 0L), null, this.canControl, false, this.m.texto);
        this.m.botaoGlifo(g, "m_vai", Glifo.PROXIMO, cx + 14, y + 9, () -> this.controle(ControlAction.NEXT, 0L), (Component)Component.m_237115_((String)"cinebloco.gui.next"), this.canControl, false, this.m.texto);
        int bx0 = cx + 34;
        int bx1 = x + w - 12;
        if (dur > 0L) {
            float parte = Mth.m_14036_((float)((float)pos / (float)dur), (float)0.0f, (float)1.0f);
            boolean em = this.mouseX >= bx0 - 4 && this.mouseX < bx1 + 4 && this.mouseY >= y + 6 && this.mouseY < y + 20;
            this.m.barrinha(g, bx0, y + 13, bx1 - bx0, parte, this.canControl, em);
            this.zone("tempo", bx0 - 4, y + 6, bx1 - bx0 + 8, 14.0f, () -> this.controle(ControlAction.SEEK, (long)(Mesa.parteNaBarrinha(this.mouseX, bx0, bx1 - bx0) * (float)dur)), null, this.canControl);
        }
    }

    private void dock(GuiGraphics g, Font f) {
        boolean ligado = this.ctl().isOn();
        ArrayList<Mesa.NoDock> itens = new ArrayList<Mesa.NoDock>();
        itens.add(new Mesa.NoDock("player", "player", UsbComputador.t("player", new Object[0]), this::abrirPlayer, false, true));
        itens.add(new Mesa.NoDock("pendrive", "pendrive", UsbMenu.nameOf(this.ctl()), () -> {}, true, true));
        itens.add(new Mesa.NoDock("energia", "energia", Component.m_237115_((String)(ligado ? "cinebloco.player.power_off" : "cinebloco.player.power_on")).getString(), () -> this.controle(ControlAction.POWER, 0L), false, this.canControl));
        this.m.dock(g, f, itens);
    }

    public boolean m_6375_(double mxTela, double myTela, int button) {
        double mx = this.escala.x(mxTela);
        double my = this.escala.y(myTela);
        if (mx < 0.0 || mx >= 540.0 || my < 0.0 || my >= 330.0) {
            this.m_7379_();
            return true;
        }
        if (!(!this.menuAberto || mx >= (double)this.areaDoMenu[0] && mx < (double)this.areaDoMenu[2] && my >= (double)this.areaDoMenu[1] && my < (double)this.areaDoMenu[3] || mx >= 10.0 && mx < 24.0 && my >= 6.0 && my < 18.0)) {
            this.menuAberto = false;
            return true;
        }
        CbScreen.Zone z = this.zoneAt(mx, my);
        if (button == 0 && z != null && z.enabled()) {
            Mesa.somMouse();
            z.action().run();
        }
        return true;
    }

    public boolean m_6050_(double mx, double my, double delta) {
        MediaProgram p = this.lista();
        int por = 4 * LINS;
        int paginas = Math.max(1, ((p == null ? 0 : p.size()) + por - 1) / por);
        this.page = Mth.m_14045_((int)(this.page + (delta < 0.0 ? 1 : -1)), (int)0, (int)(paginas - 1));
        return true;
    }
}

