/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  javax.annotation.Nullable
 *  net.minecraft.client.Minecraft
 *  net.minecraft.client.gui.Font
 *  net.minecraft.client.gui.GuiGraphics
 *  net.minecraft.client.gui.components.EditBox
 *  net.minecraft.client.gui.components.events.GuiEventListener
 *  net.minecraft.client.gui.screens.Screen
 *  net.minecraft.nbt.CompoundTag
 *  net.minecraft.network.chat.Component
 *  org.lwjgl.glfw.GLFW
 */
package dev.cinebloco.client.gui.player;

import dev.cinebloco.block.ScreenBlockEntity;
import dev.cinebloco.channel.Channel;
import dev.cinebloco.client.ClientChannels;
import dev.cinebloco.client.gui.Draw;
import dev.cinebloco.client.gui.player.CbScreen;
import dev.cinebloco.client.gui.player.Escala;
import dev.cinebloco.client.gui.player.ZoneEditorScreen;
import dev.cinebloco.client.media.MediaManager;
import dev.cinebloco.client.media.ScreenRuntime;
import dev.cinebloco.net.C2SAccessEdit;
import dev.cinebloco.net.C2SChannelOp;
import dev.cinebloco.net.C2SEditScreen;
import dev.cinebloco.net.CBNetwork;
import dev.cinebloco.screen.AccessMode;
import dev.cinebloco.screen.ScreenSettings;
import dev.cinebloco.screen.SoundZone;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import javax.annotation.Nullable;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import org.lwjgl.glfw.GLFW;

public abstract class AjustesProprios
extends CbScreen {
    final ScreenBlockEntity be;
    final ScreenRuntime rt;
    @Nullable
    final Screen parent;
    final int permissions;
    final boolean viaRemote;
    final boolean canControl;
    final boolean canEdit;
    final boolean canManage;
    final boolean admin;
    final UUID me;
    final Escala escala;
    ScreenSettings draft;
    private ScreenSettings lastSeen;
    private long saveAt;
    boolean arrastando;
    EditBox campoCanal;
    EditBox campoAmigo;
    long apagarArmadoAte;
    @Nullable
    Component aviso;
    boolean avisoOk;
    long avisoEm;
    private String dicaDe = "";
    private long dicaDesde;

    AjustesProprios(ScreenBlockEntity be, int permissions, boolean viaRemote, @Nullable Screen parent, int w, int h) {
        super((Component)Component.m_237115_((String)"cinebloco.settings.title"));
        this.be = be;
        this.rt = MediaManager.runtime(be);
        this.parent = parent;
        this.permissions = permissions;
        this.viaRemote = viaRemote;
        this.canControl = (permissions & 1) != 0;
        this.canEdit = (permissions & 2) != 0;
        this.canManage = (permissions & 4) != 0;
        this.admin = (permissions & 0x10) != 0;
        Minecraft mc = Minecraft.m_91087_();
        this.me = mc.f_91074_ != null ? mc.f_91074_.m_20148_() : new UUID(0L, 0L);
        this.escala = new Escala(w, h);
        this.draft = be.settings().copy();
        this.lastSeen = be.settings();
        this.rt.preview = this.draft;
    }

    public boolean m_7043_() {
        return false;
    }

    void mudou() {
        this.saveAt = System.currentTimeMillis() + 450L;
    }

    private boolean diferente() {
        return !this.draft.save(new CompoundTag()).equals((Object)this.be.settings().save(new CompoundTag()));
    }

    private void salvar() {
        this.saveAt = 0L;
        if (!this.canEdit || !this.diferente()) {
            return;
        }
        CBNetwork.sendToServer(new C2SEditScreen(this.be.m_58899_(), this.draft.copy()));
    }

    AjustesProprios com(ScreenSettings latest) {
        this.rt.preview = this.draft = latest.copy();
        return this;
    }

    abstract AjustesProprios outra();

    void abrirArea() {
        Minecraft mc = Minecraft.m_91087_();
        if (this.saveAt != 0L) {
            this.salvar();
        }
        mc.m_91152_((Screen)new ZoneEditorScreen(this.be, this.draft.copy(), this.canEdit, (dev, latest) -> {
            boolean mesmo = dev.m_58899_().equals((Object)(this.be.controller() != null ? this.be.controller().m_58899_() : this.be.m_58899_()));
            mc.m_91152_((Screen)this.outra().com(mesmo ? latest : this.be.settings()));
        }));
    }

    void areaDesenhada(boolean ligada) {
        SoundZone z = this.draft.zone;
        SoundZone limpa = new SoundZone();
        limpa.custom = z.custom;
        if (ligada && limpa.sameAs(z)) {
            z.shape = SoundZone.Shape.CAIXA;
            z.sx = 12.0f;
            z.sy = 6.0f;
            z.sz = 12.0f;
            z.cx = 0.0f;
            z.cy = 2.5f;
            z.cz = 0.0f;
            z.hardness = 0.75f;
        }
        z.custom = ligada;
        this.mudou();
    }

    @Nullable
    Channel canal() {
        return this.be.channelId().isEmpty() ? null : ClientChannels.get(this.be.channelId());
    }

    boolean mandaNoCanal(@Nullable Channel c) {
        return c != null && (this.admin || c.owner != null && c.owner.equals(this.me));
    }

    List<Channel> canais() {
        return new ArrayList<Channel>(ClientChannels.all());
    }

    void modoDeAcesso(int i) {
        CBNetwork.sendToServer(C2SAccessEdit.setMode(this.be.m_58899_(), AccessMode.byIndex(i)));
    }

    void porAmigo() {
        String nome = this.campoAmigo.m_94155_().strip();
        if (nome.isEmpty()) {
            return;
        }
        CBNetwork.sendToServer(C2SAccessEdit.add(this.be.m_58899_(), nome));
        this.campoAmigo.m_94144_("");
    }

    void tirarAmigo(UUID id) {
        CBNetwork.sendToServer(C2SAccessEdit.remove(this.be.m_58899_(), id));
    }

    void criarCanal() {
        String nome = this.campoCanal.m_94155_().strip();
        if (nome.isEmpty()) {
            return;
        }
        CBNetwork.sendToServer(C2SChannelOp.create(this.be.m_58899_(), nome));
        this.campoCanal.m_94144_("");
    }

    void sintonizar(String id) {
        CBNetwork.sendToServer(C2SChannelOp.tune(this.be.m_58899_(), id));
    }

    void zap(int dir) {
        CBNetwork.sendToServer(C2SChannelOp.zap(this.be.m_58899_(), dir));
    }

    void sairDoCanal() {
        CBNetwork.sendToServer(C2SChannelOp.untune(this.be.m_58899_()));
    }

    void modoDoCanal(Channel c, int i) {
        CBNetwork.sendToServer(C2SChannelOp.setMode(this.be.m_58899_(), c.id, AccessMode.byIndex(i)));
    }

    void apagarCanal(Channel c) {
        if (System.currentTimeMillis() < this.apagarArmadoAte) {
            this.apagarArmadoAte = 0L;
            CBNetwork.sendToServer(C2SChannelOp.delete(this.be.m_58899_(), c.id));
        } else {
            this.apagarArmadoAte = System.currentTimeMillis() + 3000L;
            this.showFeedback(false, (Component)Component.m_237115_((String)"cinebloco.settings.delete_confirm"));
        }
    }

    public void showFeedback(boolean ok, Component msg) {
        this.aviso = msg;
        this.avisoOk = ok;
        this.avisoEm = System.currentTimeMillis();
    }

    protected void m_7856_() {
        this.escala.medir(this.f_96543_, this.f_96544_);
        this.rt.preview = this.draft;
        String antesCanal = this.campoCanal != null ? this.campoCanal.m_94155_() : "";
        String antesAmigo = this.campoAmigo != null ? this.campoAmigo.m_94155_() : "";
        this.campoCanal = this.campo(32, antesCanal);
        this.campoAmigo = this.campo(16, antesAmigo);
    }

    private EditBox campo(int max, String valor) {
        EditBox f = new EditBox(this.f_96547_, 0, 0, 80, 10, (Component)Component.m_237119_());
        f.m_94199_(max);
        f.m_94182_(false);
        f.m_94144_(valor);
        f.m_94151_(v -> this.digitou());
        this.m_7787_((GuiEventListener)f);
        return f;
    }

    public void m_86600_() {
        boolean apertado;
        if (this.be.m_58901_()) {
            this.m_7379_();
            return;
        }
        this.rt.focus();
        this.campoCanal.m_94120_();
        this.campoAmigo.m_94120_();
        long agora = System.currentTimeMillis();
        boolean bl = apertado = GLFW.glfwGetMouseButton((long)Minecraft.m_91087_().m_91268_().m_85439_(), (int)0) == 1;
        if (!apertado) {
            this.arrastando = false;
        }
        if (this.saveAt != 0L && agora >= this.saveAt && !this.arrastando) {
            this.salvar();
        }
        if (this.be.settings() != this.lastSeen) {
            this.lastSeen = this.be.settings();
            if (this.saveAt == 0L && !this.arrastando) {
                this.rt.preview = this.draft = this.be.settings().copy();
            }
        }
    }

    public void m_7861_() {
        if (this.saveAt != 0L || this.diferente()) {
            this.salvar();
        }
        this.rt.preview = null;
        super.m_7861_();
    }

    public void m_7379_() {
        if (this.saveAt != 0L) {
            this.salvar();
        }
        if (this.parent != null && this.f_96541_ != null) {
            this.f_96541_.m_91152_(this.parent);
        } else {
            super.m_7379_();
        }
    }

    public void m_88315_(GuiGraphics g, int mx, int my, float pt) {
        this.beginFrame((int)Math.floor(this.escala.x(mx)), (int)Math.floor(this.escala.y(my)));
        this.m_280273_(g);
        g.m_280168_().m_85836_();
        this.escala.aplicar(g);
        this.desenhar(g);
        this.porCima(g);
        g.m_280168_().m_85849_();
    }

    abstract void desenhar(GuiGraphics var1);

    private void porCima(GuiGraphics g) {
        CbScreen.Zone z;
        String id;
        long agora = System.currentTimeMillis();
        if (this.aviso != null && agora - this.avisoEm > 3000L) {
            this.aviso = null;
        }
        if (this.aviso != null) {
            this.desenharAviso(g, this.aviso, this.avisoOk, agora - this.avisoEm);
        }
        String string = id = (z = this.zoneAt(this.mouseX, this.mouseY)) == null ? "" : z.id();
        if (!id.equals(this.dicaDe)) {
            this.dicaDe = id;
            this.dicaDesde = agora;
        }
        if (z == null || z.tip() == null || agora - this.dicaDesde < 450L) {
            return;
        }
        this.desenharDica(g, (z.enabled() ? z.tip() : this.motivo(z.id())).getString());
    }

    Component motivo(String zona) {
        return Component.m_237115_((String)"cinebloco.gui.no_edit");
    }

    abstract void desenharAviso(GuiGraphics var1, Component var2, boolean var3, long var4);

    abstract void desenharDica(GuiGraphics var1, String var2);

    boolean dentro(double mx, double my, int x0, int y0, int x1, int y1) {
        return mx >= (double)x0 && mx < (double)x1 && my >= (double)y0 && my < (double)y1;
    }

    float zona(String id, int x0, int y0, int x1, int y1, Runnable acao, @Nullable Component dica, boolean pode) {
        boolean em = pode && this.dentro(this.mouseX, this.mouseY, x0, y0, x1, y1);
        float a = this.hover(id).to(em ? 1.0f : 0.0f);
        this.zone(id, x0, y0, x1 - x0, y1 - y0, acao, dica, pode);
        return a;
    }

    void campoDeTexto(GuiGraphics g, EditBox f, int x, int y, int w, String dica, int cor, int corDica) {
        int ini;
        f.m_252865_(x);
        f.m_253211_(y);
        f.m_93674_(w);
        Font fonte = this.f_96547_;
        String v = f.m_94155_();
        if (v.isEmpty() && !f.m_93696_()) {
            g.m_280056_(fonte, Draw.ellipsize(fonte, dica, Math.max(4, w)), x, y, corDica, false);
            return;
        }
        int cur = Math.max(0, Math.min(f.m_94207_(), v.length()));
        for (ini = 0; ini < cur && fonte.m_92895_(v.substring(ini, cur)) > w - 2; ++ini) {
        }
        String vis = fonte.m_92834_(v.substring(ini), w);
        g.m_280056_(fonte, vis, x, y, cor, false);
        if (f.m_93696_() && System.currentTimeMillis() / 300L % 2L == 0L) {
            int cx = x + fonte.m_92895_(v.substring(ini, Math.max(ini, Math.min(cur, ini + vis.length()))));
            g.m_280509_(cx, y - 1, cx + 1, y + 9, cor);
        }
    }

    abstract void som(String var1);

    void digitou() {
    }

    boolean apertou(double mx, double my, int botao) {
        return false;
    }

    boolean arrastou(double mx, double my) {
        return false;
    }

    boolean rolou(double mx, double my, double delta) {
        return false;
    }

    void enter(EditBox campo) {
        if (campo == this.campoCanal) {
            this.criarCanal();
        } else if (campo == this.campoAmigo) {
            this.porAmigo();
        }
    }

    void focar(@Nullable EditBox qual) {
        for (EditBox f : new EditBox[]{this.campoCanal, this.campoAmigo}) {
            f.m_93692_(f == qual);
        }
        this.m_7522_((GuiEventListener)qual);
    }

    @Nullable
    EditBox campoFocado() {
        return this.campoCanal.m_93696_() ? this.campoCanal : (this.campoAmigo.m_93696_() ? this.campoAmigo : null);
    }

    boolean podeEscrever(EditBox campo) {
        return campo == this.campoCanal ? this.canEdit : this.canManage;
    }

    public boolean m_6375_(double mxTela, double myTela, int botao) {
        double mx = this.escala.x(mxTela);
        double my = this.escala.y(myTela);
        if (mx < 0.0 || mx >= (double)this.escala.W || my < 0.0 || my >= (double)this.escala.H) {
            this.m_7379_();
            return true;
        }
        for (EditBox f : new EditBox[]{this.campoCanal, this.campoAmigo}) {
            if (f.m_5711_() <= 0 || !this.podeEscrever(f) || !this.dentro(mx, my, f.m_252754_() - 12, f.m_252907_() - 3, f.m_252754_() + f.m_5711_() + 2, f.m_252907_() + 11)) continue;
            this.focar(f);
            f.m_6375_(Math.max(mx, (double)f.m_252754_()), (double)(f.m_252907_() + 2), botao);
            return true;
        }
        this.focar(null);
        if (botao != 0) {
            return true;
        }
        if (this.apertou(mx, my, botao)) {
            return true;
        }
        CbScreen.Zone z = this.zoneAt(mx, my);
        if (z != null) {
            if (!z.enabled()) {
                return true;
            }
            this.som(z.id());
            z.action().run();
        }
        return true;
    }

    public boolean m_7979_(double mxTela, double myTela, int botao, double dx, double dy) {
        return this.arrastou(this.escala.x(mxTela), this.escala.y(myTela)) || super.m_7979_(mxTela, myTela, botao, dx, dy);
    }

    public boolean m_6348_(double mxTela, double myTela, int botao) {
        this.arrastando = false;
        return super.m_6348_(mxTela, myTela, botao);
    }

    public boolean m_6050_(double mxTela, double myTela, double delta) {
        return this.rolou(this.escala.x(mxTela), this.escala.y(myTela), delta) || super.m_6050_(mxTela, myTela, delta);
    }

    public boolean m_7933_(int tecla, int scan, int mods) {
        EditBox f = this.campoFocado();
        if (tecla == 256) {
            if (f != null) {
                this.focar(null);
            } else {
                this.m_7379_();
            }
            return true;
        }
        if (f != null) {
            if (tecla == 257 || tecla == 335) {
                this.enter(f);
                return true;
            }
            if (!f.m_7933_(tecla, scan, mods)) {
                // empty if block
            }
            return true;
        }
        return super.m_7933_(tecla, scan, mods);
    }

    public boolean m_5534_(char c, int mods) {
        EditBox f = this.campoFocado();
        return f != null ? f.m_5534_(c, mods) : super.m_5534_(c, mods);
    }
}

