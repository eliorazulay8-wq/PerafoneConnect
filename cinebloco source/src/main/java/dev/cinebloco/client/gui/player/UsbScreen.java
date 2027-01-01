/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  javax.annotation.Nullable
 *  net.minecraft.client.gui.GuiGraphics
 *  net.minecraft.client.gui.screens.Screen
 *  net.minecraft.network.chat.Component
 *  net.minecraft.util.Mth
 */
package dev.cinebloco.client.gui.player;

import dev.cinebloco.block.ScreenBlockEntity;
import dev.cinebloco.client.ClientClock;
import dev.cinebloco.client.gui.Draw;
import dev.cinebloco.client.gui.UiTheme;
import dev.cinebloco.client.gui.player.CbScreen;
import dev.cinebloco.client.gui.player.Covers;
import dev.cinebloco.client.gui.player.PlayerScreen;
import dev.cinebloco.client.gui.player.UsbComputador;
import dev.cinebloco.client.media.MediaManager;
import dev.cinebloco.client.media.MediaUrls;
import dev.cinebloco.client.media.ScreenRuntime;
import dev.cinebloco.client.render.UsbMenu;
import dev.cinebloco.files.FileRef;
import dev.cinebloco.net.C2SControl;
import dev.cinebloco.net.C2STapeOp;
import dev.cinebloco.net.CBNetwork;
import dev.cinebloco.screen.ControlAction;
import dev.cinebloco.screen.MediaItem;
import dev.cinebloco.screen.MediaProgram;
import java.util.List;
import java.util.Locale;
import javax.annotation.Nullable;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;

public class UsbScreen
extends CbScreen {
    private static final int MAX_W = 500;
    private static final int MAX_H = 292;
    private static final int GAP = 8;
    private final ScreenBlockEntity be;
    private final int permissions;
    private final boolean viaRemote;
    private final boolean canControl;
    private final boolean canEdit;
    private final Covers covers = new Covers();
    private int left;
    private int top;
    private int W;
    private int H;
    private int cols;
    private int rows;
    private int page;

    public UsbScreen(ScreenBlockEntity be, int permissions, boolean viaRemote) {
        super((Component)Component.m_237115_((String)"cinebloco.usb.title"));
        this.be = be;
        this.permissions = permissions;
        this.viaRemote = viaRemote;
        this.canControl = (permissions & 1) != 0;
        this.canEdit = (permissions & 2) != 0;
    }

    public static Screen para(ScreenBlockEntity be, int permissions, boolean viaRemote) {
        ScreenBlockEntity c = be.controller() != null ? be.controller() : be;
        return c.hasPendrive() && c.usbNaTela() && c.type().hasScreen() ? UsbScreen.nova(be, permissions, viaRemote) : new PlayerScreen(be, permissions, viaRemote);
    }

    public static Screen nova(ScreenBlockEntity be, int permissions, boolean viaRemote) {
        ScreenBlockEntity c = be.controller() != null ? be.controller() : be;
        return c.type().isMonitor() ? new UsbComputador(be, permissions, viaRemote) : new UsbScreen(be, permissions, viaRemote);
    }

    private ScreenBlockEntity ctl() {
        return this.be.controller() != null ? this.be.controller() : this.be;
    }

    @Nullable
    private MediaProgram lista() {
        return this.ctl().tapeProgram();
    }

    public boolean m_7043_() {
        return false;
    }

    protected void m_7856_() {
        this.W = Math.min(500, this.f_96543_ - 16);
        this.H = Math.min(292, this.f_96544_ - 12);
        this.left = (this.f_96543_ - this.W) / 2;
        this.top = Math.max(6, (this.f_96544_ - this.H) / 2);
        this.cols = this.W >= 440 ? 4 : 3;
        float cw = this.cardW();
        float ch = cw * 9.0f / 16.0f + 22.0f;
        this.rows = Math.max(1, (int)((this.gridBottom() - this.gridTop() + 8.0f) / (ch + 8.0f)));
    }

    private float cardW() {
        return (float)(this.W - 24 - (this.cols - 1) * 8) / (float)this.cols;
    }

    private float gridTop() {
        return this.top + 62;
    }

    private float gridBottom() {
        return this.top + this.H - 44;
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

    public void m_88315_(GuiGraphics g, int mx, int my, float pt) {
        this.beginFrame(mx, my);
        this.m_280273_(g);
        Draw.shadow(g, this.left, this.top, this.W, this.H, 12.0f, 8, 24);
        Draw.round(g, this.left, this.top, this.W, this.H, 12.0f, -267579630);
        Draw.outline(g, this.left, this.top, this.W, this.H, 12.0f, 1.0f, 0x1CFFFFFF);
        this.zone("panel", this.left, this.top, this.W, this.H, () -> {}, null, true);
        MediaProgram p = this.lista();
        List<Object> itens = p == null ? List.of() : p.items();
        g.m_280480_(this.ctl().tape(), this.left + 12, this.top + 10);
        this.text(g, Component.m_237115_((String)"cinebloco.usb.title").getString(), this.left + 34, this.top + 8, UiTheme.accent);
        String nome = UsbMenu.nameOf(this.ctl());
        this.text(g, nome, this.left + 34, this.top + 19, -920587);
        this.text(g, Component.m_237110_((String)"cinebloco.usb.count", (Object[])new Object[]{itens.size(), this.ctl().displayName().getString()}).getString(), this.left + 40 + this.f_96547_.m_92895_(nome), this.top + 19, -6051406);
        float sx = this.left + this.W - 214;
        Draw.round(g, sx, this.top + 10, 100.0f, 18.0f, 9.0f, this.col(-16250613));
        Draw.round(g, sx + 2.0f, this.top + 12, 48.0f, 14.0f, 7.0f, this.col(UiTheme.accent));
        String sPen = Component.m_237115_((String)"cinebloco.usb.view_usb").getString();
        String sPla = Component.m_237115_((String)"cinebloco.usb.view_player").getString();
        this.text(g, sPen, sx + 26.0f - (float)this.f_96547_.m_92895_(sPen) / 2.0f, this.top + 15, -1);
        boolean hvPla = (float)this.mouseX >= sx + 50.0f && (float)this.mouseX < sx + 100.0f && this.mouseY >= this.top + 10 && this.mouseY < this.top + 28;
        this.text(g, sPla, sx + 75.0f - (float)this.f_96547_.m_92895_(sPla) / 2.0f, this.top + 15, hvPla ? -920587 : -6051406);
        this.zone("player", sx + 50.0f, this.top + 10, 50.0f, 18.0f, this::abrirPlayer, (Component)Component.m_237115_((String)"cinebloco.usb.view_player_tip"), true);
        this.pillButton(g, "eject", this.left + this.W - 106, this.top + 10, 70.0f, 18.0f, UiTheme.Icon.EJECT, (Component)Component.m_237115_((String)"cinebloco.usb.eject_short"), false, () -> CBNetwork.sendToServer(new C2STapeOp(this.ctl().m_58899_())), this.canEdit);
        this.iconButton(g, "close", this.left + this.W - 30, this.top + 9, 20.0f, 20.0f, UiTheme.Icon.CLOSE, 10.0f, () -> ((UsbScreen)this).m_7379_(), (Component)Component.m_237115_((String)"cinebloco.gui.close"), true, false);
        float by = this.top + 38;
        String all = Component.m_237115_((String)"cinebloco.usb.play_all").getString();
        float wAll = 28 + this.f_96547_.m_92895_(all);
        this.pillButton(g, "play_all", this.left + 12, by, wAll, 18.0f, UiTheme.Icon.PLAY, (Component)Component.m_237113_((String)all), true, () -> this.usb(1, 0), this.canControl && !itens.isEmpty());
        float x = (float)(this.left + 12) + wAll + 6.0f;
        String resume = UsbMenu.resumeLabel(this.ctl(), p);
        if (resume != null) {
            String r = this.f_96547_.m_92834_(resume, (int)Math.max(40.0f, (float)this.W * 0.42f));
            float wr = 28 + this.f_96547_.m_92895_(r);
            this.pillButton(g, "resume", x, by, wr, 18.0f, UiTheme.Icon.RESTART, (Component)Component.m_237113_((String)r), false, () -> this.usb(2, 0), this.canControl);
            x += wr + 6.0f;
        }
        boolean shuffle = p != null && p.shuffle();
        String sh = Component.m_237115_((String)"cinebloco.usb.shuffle").getString();
        this.pillButton(g, "shuffle", x, by, 28 + this.f_96547_.m_92895_(sh), 18.0f, UiTheme.Icon.SHUFFLE, (Component)Component.m_237113_((String)sh), shuffle, () -> CBNetwork.sendToServer(new C2SControl(this.ctl().m_58899_(), ControlAction.SHUFFLE, 0L)), this.canEdit && !itens.isEmpty());
        int per = this.cols * this.rows;
        int pages = Math.max(1, (itens.size() + per - 1) / per);
        this.page = Mth.m_14045_((int)this.page, (int)0, (int)(pages - 1));
        if (pages > 1) {
            this.iconButton(g, "next", this.left + this.W - 32, by - 1.0f, 20.0f, 20.0f, UiTheme.Icon.NEXT, 9.0f, () -> {
                this.page = Math.min(pages - 1, this.page + 1);
            }, (Component)Component.m_237115_((String)"cinebloco.usb.next_page"), this.page < pages - 1, false);
            this.iconButton(g, "prev", this.left + this.W - 54, by - 1.0f, 20.0f, 20.0f, UiTheme.Icon.PREV, 9.0f, () -> {
                this.page = Math.max(0, this.page - 1);
            }, (Component)Component.m_237115_((String)"cinebloco.usb.prev_page"), this.page > 0, false);
            String pg = Component.m_237110_((String)"cinebloco.usb.page", (Object[])new Object[]{this.page + 1, pages}).getString();
            this.text(g, pg, this.left + this.W - 60 - this.f_96547_.m_92895_(pg), by + 5.0f, -6051406);
        }
        int atual = this.tocandoIndex(p);
        float cw = this.cardW();
        float th = cw * 9.0f / 16.0f;
        if (itens.isEmpty()) {
            String vazio = Component.m_237115_((String)"cinebloco.usb.empty").getString();
            this.text(g, vazio, (float)this.left + (float)(this.W - this.f_96547_.m_92895_(vazio)) / 2.0f, (this.gridTop() + this.gridBottom()) / 2.0f - 4.0f, -6051406);
        }
        int i = this.page * per;
        int k = 0;
        while (i < Math.min(itens.size(), (this.page + 1) * per)) {
            String dur;
            MediaItem it = (MediaItem)itens.get(i);
            float cx = (float)(this.left + 12) + (float)(k % this.cols) * (cw + 8.0f);
            float cy = this.gridTop() + (float)(k / this.cols) * (th + 22.0f + 8.0f);
            boolean hv = this.canControl && (float)this.mouseX >= cx && (float)this.mouseX < cx + cw && (float)this.mouseY >= cy && (float)this.mouseY < cy + th + 20.0f;
            float a = this.hover("item_" + i).to(hv ? 1.0f : 0.0f);
            String tipo = UsbScreen.tipo(it);
            this.covers.draw(g, Covers.thumbOf(it), cx, cy, cw, th, 5.0f, 160, 255, "imagem".equals(tipo) ? UiTheme.Icon.IMAGE : ("m\u00fasica".equals(tipo) ? UiTheme.Icon.MUSIC : UiTheme.Icon.FILM), -14473426);
            if (a > 0.01f) {
                Draw.round(g, cx, cy, cw, th, 5.0f, this.col(Draw.alpha(0x26FFFFFF, a)));
            }
            if (i == atual) {
                Draw.outline(g, cx - 1.5f, cy - 1.5f, cw + 3.0f, th + 3.0f, 6.0f, 1.5f, this.col(UiTheme.accent));
                long t = System.currentTimeMillis();
                for (int b = 0; b < 3; ++b) {
                    float hh = 3.0f + 4.0f * (0.5f + 0.5f * (float)Math.sin((double)t / 160.0 + (double)b * 1.7));
                    Draw.round(g, cx + 5.0f + (float)b * 3.5f, cy + 12.0f - hh, 2.5f, hh, 1.0f, this.col(-1));
                }
            }
            String string = dur = it.hintMs() > 0L ? UsbMenu.time(it.hintMs()) : "";
            if (!dur.isEmpty()) {
                int dw = this.f_96547_.m_92895_(dur);
                Draw.round(g, cx + cw - (float)dw - 8.0f, cy + th - 13.0f, dw + 5, 10.0f, 5.0f, this.col(-872415232));
                this.text(g, dur, cx + cw - (float)dw - 5.5f, cy + th - 11.5f, -1);
            }
            String titulo = this.f_96547_.m_92834_(UsbMenu.titleOf(it), (int)cw - 2);
            this.text(g, titulo, cx + 1.0f, cy + th + 3.0f, i == atual ? UiTheme.accent : -920587);
            this.text(g, Component.m_237115_((String)("cinebloco.usb.kind_" + ("imagem".equals(tipo) ? "image" : ("m\u00fasica".equals(tipo) ? "music" : "video")))).getString(), cx + 1.0f, cy + th + 13.0f, -10196107);
            int index = i;
            this.zone("item_" + i, cx, cy, cw, th + 20.0f, () -> this.usb(1, index), null, this.canControl);
            ++i;
            ++k;
        }
        this.miniPlayer(g, p, atual);
        this.drawTooltip(g);
    }

    private void miniPlayer(GuiGraphics g, @Nullable MediaProgram p, int atual) {
        float x = this.left + 10;
        float y = this.top + this.H - 36;
        float w = this.W - 20;
        float h = 28.0f;
        Draw.round(g, x, y, w, h, 8.0f, this.col(-14670806));
        if (p == null || atual < 0) {
            String dica = Component.m_237115_((String)"cinebloco.usb.pick").getString();
            this.text(g, dica, x + (w - (float)this.f_96547_.m_92895_(dica)) / 2.0f, y + 10.0f, -6051406);
            return;
        }
        MediaItem it = p.items().get(atual);
        this.covers.draw(g, Covers.thumbOf(it), x + 4.0f, y + 4.0f, 20.0f, 20.0f, 4.0f, 64, 255, UiTheme.Icon.MUSIC, -14012617);
        ScreenRuntime rt = MediaManager.runtime(this.ctl());
        long pos = Math.max(0L, rt.positionMs(ClientClock.serverNow()));
        long dur = p.effectiveDuration();
        float tw = Math.min(w * 0.38f, 170.0f);
        this.text(g, this.f_96547_.m_92834_(UsbMenu.titleOf(it), (int)tw), x + 30.0f, y + 5.0f, -920587);
        this.text(g, Component.m_237115_((String)"cinebloco.usb.from_pendrive").getString() + " \u00b7 " + UsbMenu.time(pos) + (String)(dur > 0L ? " / " + UsbMenu.time(dur) : ""), x + 30.0f, y + 16.0f, -6051406);
        boolean tocando = p.clock().playing() && this.ctl().isOn();
        float cx = x + w * 0.52f;
        this.iconButton(g, "m_prev", cx - 34.0f, y + 4.0f, 20.0f, 20.0f, UiTheme.Icon.PREV, 9.0f, () -> this.controle(ControlAction.PREV, 0L), null, this.canControl, false);
        this.iconButton(g, "m_play", cx - 10.0f, y + 4.0f, 20.0f, 20.0f, tocando ? UiTheme.Icon.PAUSE : UiTheme.Icon.PLAY, 10.0f, () -> this.controle(ControlAction.TOGGLE, 0L), null, this.canControl, false);
        this.iconButton(g, "m_next", cx + 14.0f, y + 4.0f, 20.0f, 20.0f, UiTheme.Icon.NEXT, 9.0f, () -> this.controle(ControlAction.NEXT, 0L), null, this.canControl, false);
        float bx0 = cx + 46.0f;
        float bx1 = x + w - 10.0f;
        if (bx1 - bx0 > 30.0f && dur > 0L) {
            float f = Mth.m_14036_((float)((float)pos / (float)dur), (float)0.0f, (float)1.0f);
            Draw.round(g, bx0, y + 12.5f, bx1 - bx0, 3.0f, 1.5f, this.col(-12959929));
            Draw.round(g, bx0, y + 12.5f, (bx1 - bx0) * f, 3.0f, 1.5f, this.col(UiTheme.accent));
            this.zone("seek", bx0, y + 6.0f, bx1 - bx0, 16.0f, () -> {
                float fx = Mth.m_14036_((float)(((float)this.mouseX - bx0) / (bx1 - bx0)), (float)0.0f, (float)1.0f);
                this.controle(ControlAction.SEEK, (long)(fx * (float)dur));
            }, null, this.canControl);
        }
    }

    private int tocandoIndex(@Nullable MediaProgram p) {
        if (p == null || !p.hasMedia() || this.ctl().usbMenu()) {
            return -1;
        }
        int i = p.index();
        return i >= 0 && i < p.size() ? i : -1;
    }

    static String tipo(MediaItem it) {
        if (MediaUrls.guess(it.url()) == MediaUrls.Kind.IMAGE) {
            return "imagem";
        }
        FileRef f = FileRef.parse(it.url());
        if (f != null) {
            return f.kind() == FileRef.Kind.AUDIO ? "m\u00fasica" : (f.kind() == FileRef.Kind.IMAGE ? "imagem" : "v\u00eddeo");
        }
        String src = it.source() == null ? "" : it.source().toLowerCase(Locale.ROOT);
        String u = it.url().toLowerCase(Locale.ROOT);
        if (src.matches("spotify|apple|deezer|soundcloud|ytmusic") || u.matches(".*\\.(mp3|ogg|wav|flac|m4a|opus|aac)(\\?.*)?$")) {
            return "m\u00fasica";
        }
        return "v\u00eddeo";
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

    public boolean m_6375_(double mx, double my, int button) {
        if (mx < (double)this.left || mx >= (double)(this.left + this.W) || my < (double)this.top || my >= (double)(this.top + this.H)) {
            this.m_7379_();
            return true;
        }
        CbScreen.Zone z = this.zoneAt(mx, my);
        if (button == 0 && z != null && !z.id().equals("panel") && z.enabled()) {
            this.click();
            z.action().run();
            return true;
        }
        return super.m_6375_(mx, my, button);
    }

    public boolean m_6050_(double mx, double my, double delta) {
        MediaProgram p = this.lista();
        int per = this.cols * this.rows;
        int pages = Math.max(1, ((p == null ? 0 : p.size()) + per - 1) / per);
        this.page = Mth.m_14045_((int)(this.page + (delta < 0.0 ? 1 : -1)), (int)0, (int)(pages - 1));
        return true;
    }
}

