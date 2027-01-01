/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  javax.annotation.Nullable
 *  net.minecraft.client.Minecraft
 *  net.minecraft.client.gui.GuiGraphics
 *  net.minecraft.client.gui.screens.Screen
 *  net.minecraft.client.resources.sounds.SimpleSoundInstance
 *  net.minecraft.client.resources.sounds.SoundInstance
 *  net.minecraft.core.BlockPos
 *  net.minecraft.core.Direction
 *  net.minecraft.core.Vec3i
 *  net.minecraft.nbt.CompoundTag
 *  net.minecraft.network.chat.Component
 *  net.minecraft.network.chat.FormattedText
 *  net.minecraft.network.chat.MutableComponent
 *  net.minecraft.sounds.SoundEvent
 *  net.minecraft.sounds.SoundEvents
 *  net.minecraft.util.Mth
 *  net.minecraft.world.level.BlockGetter
 *  net.minecraft.world.phys.Vec3
 *  org.lwjgl.glfw.GLFW
 */
package dev.cinebloco.client.gui.player;

import dev.cinebloco.block.ScreenBlockEntity;
import dev.cinebloco.block.TvParte;
import dev.cinebloco.client.gui.Anim;
import dev.cinebloco.client.gui.Cursors;
import dev.cinebloco.client.gui.Draw;
import dev.cinebloco.client.gui.UiTheme;
import dev.cinebloco.client.gui.player.CbScreen;
import dev.cinebloco.client.gui.player.ZoneEditorScreen;
import dev.cinebloco.client.media.MediaManager;
import dev.cinebloco.client.media.ScreenRuntime;
import dev.cinebloco.client.render.OndasNoChao;
import dev.cinebloco.client.render.WorldProjector;
import dev.cinebloco.client.render.ZoneRenderer;
import dev.cinebloco.config.CBConfig;
import dev.cinebloco.net.C2SEditScreen;
import dev.cinebloco.net.CBNetwork;
import dev.cinebloco.screen.ScreenGeometry;
import dev.cinebloco.screen.ScreenSettings;
import dev.cinebloco.screen.ScreenType;
import dev.cinebloco.screen.SoundZone;
import dev.cinebloco.screen.TvTamanho;
import java.util.ArrayList;
import java.util.function.Supplier;
import javax.annotation.Nullable;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Vec3i;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.FormattedText;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.phys.Vec3;
import org.lwjgl.glfw.GLFW;

public class TvTamanhoScreen
extends CbScreen {
    private static final float SOM_W = 172.0f;
    private static final float GAP = 16.0f;
    private static final float LADO_A_LADO = 470.0f;
    private static final float ALTO = 9.84375f;
    private static final float FRENTE = 7.5f;
    private static final float TRILHO = 0.75f;
    private static final float ALCA_HIT = 7.5f;
    private final ScreenBlockEntity be;
    private final ScreenRuntime rt;
    private final boolean canEdit;
    private final int permissions;
    private final boolean viaRemote;
    @Nullable
    private final Supplier<Screen> voltar;
    private ScreenSettings draft;
    private ScreenSettings lastSeen;
    private final ScreenSettings snapshot;
    private final CompoundTag snapshotTag;
    private long saveAt;
    private long savedAt;
    private final Anim open = new Anim(12.0f, 0.0f);
    private final Anim dockAnim = new Anim(14.0f, 100.0f);
    private float contentH = 100.0f;
    private boolean laidOut;
    private float dockX;
    private float dockY;
    private float dockW;
    private float dockH;
    private final boolean[] cabe = new boolean[TvTamanho.POLEGADAS.length];
    private long cabeAt;
    private int hoverPasso = -1;
    @Nullable
    private float[] alcaA;
    @Nullable
    private float[] alcaB;
    @Nullable
    private float[][] contorno;
    private int alcaHover;
    private int arrasto;
    private Vec3 arrO = Vec3.f_82478_;
    private Vec3 arrX = Vec3.f_82478_;
    private Vec3 arrY = Vec3.f_82478_;
    @Nullable
    private float[] somBtn;
    private boolean somPress;
    private boolean somHover;
    private boolean sliderArrasto;
    private float sliderX0;
    private float sliderX1;
    private float sliderY;
    private final float[] spectrum = new float[16];
    private float level;
    private boolean olhando;
    private boolean forcaSom;
    private int forcaHover = -1;

    public TvTamanhoScreen(ScreenBlockEntity be, int permissions, boolean viaRemote, @Nullable Supplier<Screen> voltar) {
        super((Component)Component.m_237115_((String)"cinebloco.tv.tam.titulo"));
        this.be = be;
        this.rt = MediaManager.runtime(be);
        this.permissions = permissions;
        this.viaRemote = viaRemote;
        this.voltar = voltar;
        this.canEdit = (permissions & 2) != 0;
        this.draft = be.settings().copy();
        this.snapshot = be.settings().copy();
        this.snapshotTag = this.snapshot.save(new CompoundTag());
        this.lastSeen = be.settings().copy();
        this.rt.preview = this.draft;
        UiTheme.accent = -10777345;
        this.conferirCabe(true);
    }

    private TvTamanhoScreen retomar(ScreenSettings latest) {
        this.rt.preview = this.draft = latest.copy();
        this.lastSeen = this.be.settings().copy();
        return this;
    }

    protected void m_7856_() {
        super.m_7856_();
        this.rt.preview = this.draft;
    }

    public boolean m_7043_() {
        return false;
    }

    public void m_280273_(GuiGraphics g) {
    }

    private BlockPos pos() {
        return this.be.m_58899_();
    }

    private Direction facing() {
        return this.be.facing();
    }

    private int passo() {
        return TvTamanho.passo(this.draft.width);
    }

    private void conferirCabe(boolean ja) {
        long now = System.currentTimeMillis();
        if (!ja && now - this.cabeAt < 250L) {
            return;
        }
        this.cabeAt = now;
        Minecraft mc = Minecraft.m_91087_();
        for (int i = 0; i < this.cabe.length; ++i) {
            this.cabe[i] = mc.f_91073_ == null || TvParte.cabe((BlockGetter)mc.f_91073_, this.pos(), this.facing(), TvTamanho.escala(TvTamanho.POLEGADAS[i]));
        }
        this.cabe[this.passo()] = true;
    }

    private int maiorQueCabe() {
        int m = 0;
        for (int i = 0; i < this.cabe.length; ++i) {
            if (!this.cabe[i]) continue;
            m = i;
        }
        return m;
    }

    private void irPara(int i, boolean som) {
        if (!this.canEdit) {
            return;
        }
        if (!this.cabe[i = Mth.m_14045_((int)i, (int)0, (int)(TvTamanho.POLEGADAS.length - 1))] || i == this.passo()) {
            return;
        }
        this.draft.width = this.draft.height = TvTamanho.escala(TvTamanho.POLEGADAS[i]);
        if (som) {
            this.click();
        }
        this.changed();
    }

    private void alcance(int r) {
        if (!this.canEdit) {
            return;
        }
        int v = Mth.m_14045_((int)r, (int)2, (int)TvTamanhoScreen.maxRange());
        if (v == this.draft.audioRange) {
            return;
        }
        this.draft.audioRange = v;
        this.changed();
    }

    private static int maxRange() {
        return Math.max(2, CBConfig.limits().maxAudioRange());
    }

    private void changed() {
        this.saveAt = System.currentTimeMillis() + 450L;
    }

    private void save() {
        this.saveAt = 0L;
        if (!this.canEdit || TvTamanhoScreen.same(this.draft, this.be.settings())) {
            return;
        }
        CBNetwork.sendToServer(new C2SEditScreen(this.be.m_58899_(), this.draft.copy()));
        this.savedAt = System.currentTimeMillis();
    }

    private static boolean same(ScreenSettings a, ScreenSettings b) {
        return a.save(new CompoundTag()).equals((Object)b.save(new CompoundTag()));
    }

    private boolean changedSinceOpen() {
        return !this.draft.save(new CompoundTag()).equals((Object)this.snapshotTag);
    }

    private void undoAll() {
        this.rt.preview = this.draft = this.snapshot.copy();
        this.conferirCabe(true);
        this.changed();
    }

    public void m_86600_() {
        long now = System.currentTimeMillis();
        if (this.rt.preview != this.draft) {
            this.rt.preview = this.draft;
        }
        if (this.saveAt != 0L && now >= this.saveAt) {
            this.save();
        }
        ScreenSettings srv = this.be.settings();
        if (this.saveAt == 0L && now - this.savedAt > 300L && !TvTamanhoScreen.same(srv, this.lastSeen)) {
            this.lastSeen = srv.copy();
            if (!TvTamanhoScreen.same(srv, this.draft)) {
                this.rt.preview = this.draft = srv.copy();
            }
        }
        if (this.olhando && GLFW.glfwGetMouseButton((long)Minecraft.m_91087_().m_91268_().m_85439_(), (int)1) != 1) {
            this.stopLook();
        }
        if (GLFW.glfwGetMouseButton((long)Minecraft.m_91087_().m_91268_().m_85439_(), (int)0) != 1) {
            this.arrasto = 0;
            this.sliderArrasto = false;
            this.somPress = false;
        }
        if (this.be.m_58901_() || this.be.inWall()) {
            this.m_7379_();
        }
    }

    public void m_7861_() {
        this.stopLook();
        if (this.saveAt != 0L) {
            this.save();
        }
        this.rt.preview = null;
        ZoneRenderer.clear();
        OndasNoChao.limpar();
        Cursors.reset();
        super.m_7861_();
    }

    public void m_7379_() {
        Screen p;
        if (this.saveAt != 0L) {
            this.save();
        }
        Screen screen = p = this.voltar != null ? this.voltar.get() : null;
        if (p != null && this.f_96541_ != null) {
            this.f_96541_.m_91152_(p);
        } else {
            super.m_7379_();
        }
    }

    private void abrirAreaDoSom() {
        Minecraft mc = Minecraft.m_91087_();
        if (this.saveAt != 0L) {
            this.save();
        }
        this.stopLook();
        mc.m_91152_((Screen)new ZoneEditorScreen(this.be, this.draft.copy(), this.canEdit, (dev, latest) -> {
            boolean mesma = dev.m_58899_().equals((Object)this.be.m_58899_());
            mc.m_91152_((Screen)new TvTamanhoScreen(this.be, this.permissions, this.viaRemote, this.voltar).retomar(mesma ? latest : this.be.settings()));
        }));
    }

    public void m_88315_(GuiGraphics g, int mx, int my, float pt) {
        this.beginFrame(mx, my);
        this.conferirCabe(false);
        float o = Draw.ease(this.open.to(1.0f));
        this.ui = 1.0f;
        boolean hasSpectrum = this.rt.spectrum(this.spectrum);
        float sum = 0.0f;
        for (float v : this.spectrum) {
            sum += hasSpectrum ? v : 0.0f;
        }
        this.level += (Mth.m_14036_((float)(sum / (float)this.spectrum.length * 1.6f), (float)0.0f, (float)1.0f) - this.level) * 0.25f;
        this.layoutMundo();
        this.alcaHover = this.arrasto != 0 ? this.arrasto : (this.zoneAt(mx, my) != null ? 0 : this.alcaEm(mx, my));
        this.somHover = this.somBtn != null && this.arrasto == 0 && this.zoneAt(mx, my) == null && this.alcaHover == 0 && Math.hypot((float)mx - this.somBtn[0], (float)my - this.somBtn[1]) <= (double)(this.somBtn[2] + 3.0f);
        this.drawMundo(g, o);
        this.dockW = Math.min(this.f_96543_ - 16, 540);
        this.dockX = ((float)this.f_96543_ - this.dockW) / 2.0f;
        this.dockH = this.dockAnim.to(this.contentH);
        this.dockY = (float)(this.f_96544_ - 8) - this.dockH + (1.0f - o) * (this.dockH + 24.0f);
        Draw.shadow(g, this.dockX, this.dockY, this.dockW, this.dockH, 12.0f, 7, 26);
        Draw.round(g, this.dockX, this.dockY, this.dockW, this.dockH, 12.0f, -267513837, -200602352);
        Draw.outline(g, this.dockX, this.dockY, this.dockW, this.dockH, 12.0f, 1.0f, 0x24FFFFFF);
        this.zone("dock", this.dockX, this.dockY, this.dockW, this.dockH, () -> {}, null, true);
        this.drawTopo(g);
        boolean lado = this.dockW >= 470.0f;
        float x0 = this.dockX + 14.0f;
        float y0 = this.dockY + 33.0f;
        float reguaW = lado ? this.dockW - 28.0f - 16.0f - 172.0f : this.dockW - 28.0f;
        float fimRegua = this.drawRegua(g, x0, y0, reguaW);
        float somX = lado ? x0 + reguaW + 16.0f : x0;
        float somY = lado ? y0 : fimRegua + 10.0f;
        float fimSom = this.drawSom(g, somX, somY, lado ? 172.0f : reguaW);
        this.contentH = Math.max(fimRegua, fimSom) + 9.0f - this.dockY;
        if (!this.laidOut) {
            this.laidOut = true;
            this.dockAnim.snap(this.contentH);
        }
        this.drawTeclas(g, o);
        if (this.arrasto != 0) {
            this.drawLeitura(g);
        }
        this.drawTooltip(g);
        this.mostrarNoMundo();
        Cursors.set(this.arrasto != 0 || this.alcaHover != 0 ? this.cursorAlca(this.alcaHover) : (this.somHover || this.sliderArrasto ? Cursors.Shape.HAND : Cursors.Shape.ARROW));
    }

    private void drawTopo(GuiGraphics g) {
        String st;
        float y = this.dockY + 5.0f;
        UiTheme.icon(g, UiTheme.Icon.TV, this.dockX + 10.0f, y + 2.5f, 12.0f, UiTheme.accent);
        this.text(g, Component.m_237115_((String)"cinebloco.tv.tam.titulo").getString(), this.dockX + 27.0f, y + 5.0f, -920587);
        MutableComponent done = Component.m_237115_((String)"cinebloco.settings.done");
        float doneW = this.f_96547_.m_92852_((FormattedText)done) + 30;
        float rx = this.dockX + this.dockW - 8.0f - doneW;
        this.pillButton(g, "done", rx, y, doneW, 17.0f, UiTheme.Icon.CHECK, (Component)done, true, this::m_7379_, true);
        if (this.canEdit && this.changedSinceOpen()) {
            this.iconButton(g, "undo", rx - 22.0f, y, 18.0f, 17.0f, UiTheme.Icon.RESET, 11.0f, this::undoAll, (Component)Component.m_237115_((String)"cinebloco.settings.undo_all"), true, false);
        }
        long now = System.currentTimeMillis();
        String string = this.saveAt != 0L ? Component.m_237115_((String)"cinebloco.settings.saving").getString() : (st = now - this.savedAt < 2000L ? Component.m_237115_((String)"cinebloco.settings.saved").getString() : "");
        if (!st.isEmpty()) {
            this.text(g, st, rx - 27.0f - (float)this.f_96547_.m_92895_(st), y + 5.0f, this.saveAt != 0L ? -6051406 : -12723068);
        }
        g.m_280509_((int)this.dockX + 10, (int)this.dockY + 26, (int)(this.dockX + this.dockW - 10.0f), (int)this.dockY + 27, 0x14FFFFFF);
    }

    private void secao(GuiGraphics g, String key, float x, float y) {
        Draw.text(g, this.f_96547_, Component.m_237115_((String)key).getString(), x, y, Draw.mix(-6051406, -10196107, 0.25f), 0.75f, false);
    }

    private float drawRegua(GuiGraphics g, float x, float y, float w) {
        this.secao(g, "cinebloco.tv.tam.secao_tamanho", x, y);
        int n = TvTamanho.POLEGADAS.length;
        int atual = this.passo();
        float col = w / (float)n;
        float maxW = Math.min(col - 6.0f, 40.0f);
        float base = y + 34.0f;
        float top = y + 9.0f;
        this.hoverPasso = -1;
        Draw.round(g, x + 2.0f, base + 1.5f, w - 4.0f, 1.2f, 0.6f, 0x1CFFFFFF);
        for (int i = 0; i < n; ++i) {
            int fill;
            boolean hv;
            float cx = x + col * ((float)i + 0.5f);
            int pol = TvTamanho.POLEGADAS[i];
            float tw = maxW * (float)pol / 120.0f;
            float th = tw * 9.0f / 16.0f + Math.max(1.5f, tw * 0.06f);
            boolean sel = i == atual;
            boolean ok = this.cabe[i];
            boolean bl = hv = this.forcaHover == i || (float)this.mouseX >= x + col * (float)i && (float)this.mouseX < x + col * (float)(i + 1) && (float)this.mouseY >= top && (float)this.mouseY < base + 16.0f;
            if (hv) {
                this.hoverPasso = i;
            }
            float a = this.hover("passo_" + i).to(hv ? 1.0f : 0.0f);
            float tx0 = cx - tw / 2.0f;
            float ty0 = base - 1.5f - th;
            if (sel) {
                Draw.glow(g, cx, ty0 + th / 2.0f, tw * 0.75f + 6.0f, Draw.alpha(UiTheme.accent, 0.18f));
            }
            int n2 = sel ? Draw.alpha(UiTheme.accent, 0.42f) : (fill = !ok ? 0xAFFFFFF : Draw.mix(0x14FFFFFF, 0x30FFFFFF, a));
            int line = sel ? UiTheme.accent : (!ok ? (hv ? Draw.alpha(-42401, 0.85f) : 0x30FFFFFF) : Draw.mix(0x70FFFFFF, -419430401, a));
            Draw.round(g, tx0, ty0, tw, th, Math.min(1.2f, th / 4.0f), fill);
            Draw.outline(g, tx0, ty0, tw, th, Math.min(1.2f, th / 4.0f), 1.0f, line);
            Draw.round(g, tx0, base - 1.3f, tw, 1.3f, 0.5f, sel ? Draw.mix(UiTheme.accent, -1, 0.35f) : (!ok ? 0x30FFFFFF : -1714893356));
            if (!ok) {
                Draw.line(g, tx0 - 1.0f, base - 0.5f, tx0 + tw + 1.0f, ty0 - 1.0f, 1.0f, hv ? Draw.alpha(-42401, 0.9f) : 0x40FFFFFF);
            }
            String s = pol + "\"";
            int tc = sel ? -1 : (!ok ? (hv ? Draw.alpha(-42401, 0.9f) : -10196107) : Draw.mix(-6051406, -920587, a));
            this.text(g, s, cx - (float)this.f_96547_.m_92895_(s) / 2.0f, base + 5.0f, tc);
            if (sel) {
                Draw.disc(g, cx, base + 15.5f, 1.4f, UiTheme.accent);
            }
            int alvo = i;
            MutableComponent tip = ok ? Component.m_237110_((String)"cinebloco.tv.tam.dica_passo", (Object[])new Object[]{pol, TvTamanho.medidas(TvTamanho.escala(pol), TvTamanhoScreen.virgula())}) : Component.m_237115_((String)"cinebloco.tv.tam.nao_cabe");
            this.zone("passo_" + i, x + col * (float)i, top, col, base + 16.0f - top, () -> this.irPara(alvo, false), (Component)tip, this.canEdit && (ok || sel));
        }
        float ly = base + 21.0f;
        int pol = TvTamanho.POLEGADAS[atual];
        String a = Component.m_237110_((String)"cinebloco.tv.tam.polegadas", (Object[])new Object[]{pol}).getString();
        String b = " \u00b7 " + Component.m_237110_((String)"cinebloco.tv.tam.blocos", (Object[])new Object[]{TvTamanho.medidas(this.draft.width, TvTamanhoScreen.virgula())}).getString();
        this.text(g, a, x + 2.0f, ly, -920587);
        this.text(g, b, x + 2.0f + (float)this.f_96547_.m_92895_(a), ly, -6051406);
        if (this.maiorQueCabe() < n - 1 && this.canEdit) {
            Object[] objectArray = new Object[]{TvTamanho.POLEGADAS[this.maiorQueCabe()]};
            String c = Component.m_237110_((String)"cinebloco.tv.tam.limite", (Object[])objectArray).getString();
            float cw = (float)this.f_96547_.m_92895_(c) * 0.75f;
            float cx = x + w - cw - 2.0f;
            if (cx > x + 2.0f + (float)this.f_96547_.m_92895_(a + b) + 8.0f) {
                Draw.text(g, this.f_96547_, c, cx, ly + 1.5f, -10196107, 0.75f, false);
            }
        }
        return ly + 9.0f;
    }

    private float drawSom(GuiGraphics g, float x, float y, float w) {
        this.secao(g, "cinebloco.tv.tam.secao_som", x, y);
        float cy = y + 10.0f;
        float ch = 30.0f;
        boolean hv = (float)this.mouseX >= x && (float)this.mouseX < x + w && (float)this.mouseY >= cy && (float)this.mouseY < cy + ch;
        float a = this.hover("area").to(hv ? 1.0f : 0.0f);
        int acc = UiTheme.accent;
        Draw.round(g, x, cy, w, ch, 10.0f, Draw.alpha(acc, 0.3f + 0.12f * a), Draw.alpha(acc, 0.14f + 0.1f * a));
        Draw.outline(g, x, cy, w, ch, 10.0f, 1.0f, Draw.alpha(acc, 0.55f + 0.35f * a));
        float ic = 18.0f;
        float icx = x + 10.0f + ic / 2.0f + 2.0f;
        float icy = cy + ch / 2.0f;
        long now = System.currentTimeMillis();
        for (int k = 0; k < 2; ++k) {
            float t = (float)((now + (long)k * 800L) % 1600L) / 1600.0f;
            float wr = ic / 2.0f + 3.0f + t * 8.0f;
            Draw.ring(g, icx, icy, wr, wr + 1.3f, 0.0f, (float)Math.PI * 2, Draw.alpha(acc, (1.0f - t) * 0.65f));
        }
        Draw.disc(g, icx, icy, ic / 2.0f + 3.0f, -435154411);
        UiTheme.icon(g, UiTheme.Icon.SOUND_AREA, icx - ic / 2.0f + 1.5f, icy - ic / 2.0f + 1.5f, ic - 3.0f, -1);
        float tx = icx + ic / 2.0f + 10.0f;
        float tw = x + w - 8.0f - tx;
        g.m_280056_(this.f_96547_, Draw.ellipsize(this.f_96547_, Component.m_237115_((String)"cinebloco.zone.title").getString(), (int)tw), (int)tx, (int)(icy - 9.0f), -1, false);
        String sum = this.draft.zone.custom ? Component.m_237115_((String)"cinebloco.tv.tam.area_desenhada").getString() : Component.m_237110_((String)"cinebloco.zone.short_range", (Object[])new Object[]{this.draft.audioRange}).getString();
        Draw.text(g, this.f_96547_, Draw.ellipsize(this.f_96547_, sum, (int)(tw / 0.75f)), tx, icy + 3.0f, Draw.mix(-6051406, -920587, 0.35f), 0.75f, false);
        this.zone("area", x, cy, w, ch, this::abrirAreaDoSom, (Component)Component.m_237115_((String)"cinebloco.settings.zone_edit_tip"), true);
        float ry = cy + ch + 8.0f;
        if (this.draft.zone.custom) {
            Draw.text(g, this.f_96547_, Component.m_237115_((String)"cinebloco.tv.tam.segue_area").getString(), x + 2.0f, ry + 2.0f, -10196107, 0.75f, false);
            return ry + 10.0f;
        }
        UiTheme.icon(g, UiTheme.Icon.RANGE, x + 1.0f, ry - 1.0f, 11.0f, this.canEdit ? -6051406 : -10196107);
        String val = Component.m_237110_((String)"cinebloco.tv.tam.alcance_valor", (Object[])new Object[]{this.draft.audioRange}).getString();
        float vw = Math.max(this.f_96547_.m_92895_(val), this.f_96547_.m_92895_(Component.m_237110_((String)"cinebloco.tv.tam.alcance_valor", (Object[])new Object[]{TvTamanhoScreen.maxRange()}).getString()));
        this.sliderX0 = x + 18.0f;
        this.sliderX1 = x + w - vw - 10.0f;
        this.sliderY = ry + 4.5f;
        float t = ((float)this.draft.audioRange - 2.0f) / (float)Math.max(1, TvTamanhoScreen.maxRange() - 2);
        boolean shv = this.canEdit && (float)this.mouseX >= this.sliderX0 - 4.0f && (float)this.mouseX < this.sliderX1 + 4.0f && (float)this.mouseY >= ry - 3.0f && (float)this.mouseY < ry + 12.0f;
        float sa = this.hover("alcance").to(shv || this.sliderArrasto ? 1.0f : 0.0f);
        Draw.round(g, this.sliderX0, this.sliderY - 1.5f, this.sliderX1 - this.sliderX0, 3.0f, 1.5f, 0x26FFFFFF);
        Draw.round(g, this.sliderX0, this.sliderY - 1.5f, (this.sliderX1 - this.sliderX0) * t, 3.0f, 1.5f, this.canEdit ? acc : -10196107);
        float kx = this.sliderX0 + (this.sliderX1 - this.sliderX0) * t;
        Draw.disc(g, kx, this.sliderY, 4.5f + sa, this.canEdit ? -1 : -10196107);
        Draw.disc(g, kx, this.sliderY, 2.0f, this.canEdit ? acc : -14012617);
        this.text(g, val, x + w - vw, ry, -920587);
        String como = Component.m_237115_((String)("cinebloco.tv.tam.ouve." + TvTamanhoScreen.ouve(this.draft.audioRange))).getString();
        Draw.text(g, this.f_96547_, como, this.sliderX0, ry + 10.0f, -10196107, 0.75f, false);
        this.zone("alcance", this.sliderX0 - 4.0f, ry - 3.0f, this.sliderX1 - this.sliderX0 + 8.0f, 15.0f, () -> {}, (Component)Component.m_237115_((String)"cinebloco.tv.tam.alcance_dica"), this.canEdit);
        return ry + 18.0f;
    }

    private static int ouve(int r) {
        return r <= 6 ? 0 : (r <= 12 ? 1 : (r <= 24 ? 2 : (r <= 48 ? 3 : 4)));
    }

    private static boolean virgula() {
        return Minecraft.m_91087_().f_91066_.f_92075_.startsWith("pt");
    }

    private void layoutMundo() {
        ScreenType.Rect r;
        float[] c;
        this.alcaB = null;
        this.alcaA = null;
        this.contorno = null;
        this.somBtn = null;
        if (!WorldProjector.ready()) {
            return;
        }
        float k = this.draft.width;
        float z = TvTamanho.z(7.5f, k) - 0.05f;
        float xa = TvTamanho.x(0.0f, k);
        float xb = TvTamanho.x(16.0f, k);
        float yb = TvTamanho.y(0.75f, k);
        float yt = TvTamanho.y(9.84375f, k);
        float[] p0 = this.gui(xa, yb, z);
        float[] p1 = this.gui(xb, yb, z);
        float[] p2 = this.gui(xb, yt, z);
        float[] p3 = this.gui(xa, yt, z);
        if (p0 == null || p1 == null || p2 == null || p3 == null) {
            return;
        }
        this.contorno = new float[][]{p0, p1, p2, p3};
        if (this.canEdit) {
            this.alcaA = p3;
            this.alcaB = p2;
        }
        float[] fArray = c = (r = ScreenGeometry.rect(ScreenType.TV, this.draft)) == null ? null : this.gui((r.x0() + r.x1()) / 2.0f, (r.y0() + r.y1()) / 2.0f, r.z() - 0.1f);
        if (c == null) {
            return;
        }
        float side = Math.min(TvTamanhoScreen.dist(p0, p3), TvTamanhoScreen.dist(p0, p1));
        if (side < 26.0f) {
            return;
        }
        this.somBtn = new float[]{c[0], c[1], Mth.m_14036_((float)(side * 0.13f), (float)7.5f, (float)22.0f), side >= 70.0f ? 1.0f : 0.0f};
    }

    @Nullable
    private float[] gui(float px, float py, float pz) {
        return WorldProjector.toGui(ScreenGeometry.toWorld(this.pos(), this.facing(), px, py, pz));
    }

    private static float dist(float[] a, float[] b) {
        return (float)Math.hypot(a[0] - b[0], a[1] - b[1]);
    }

    private int alcaEm(double mx, double my) {
        if (this.alcaA != null && Math.hypot(mx - (double)this.alcaA[0], my - (double)this.alcaA[1]) <= 7.5) {
            return -1;
        }
        if (this.alcaB != null && Math.hypot(mx - (double)this.alcaB[0], my - (double)this.alcaB[1]) <= 7.5) {
            return 1;
        }
        return 0;
    }

    private Cursors.Shape cursorAlca(int lado) {
        float[] q;
        float[] p = lado < 0 ? this.alcaA : this.alcaB;
        float[] fArray = q = lado < 0 ? this.alcaB : this.alcaA;
        if (p == null || q == null) {
            return Cursors.Shape.NWSE;
        }
        return p[0] < q[0] ? Cursors.Shape.NWSE : Cursors.Shape.NESW;
    }

    private void drawMundo(GuiGraphics g, float o) {
        if (this.contorno == null) {
            return;
        }
        boolean ativo = this.arrasto != 0 || this.alcaHover != 0;
        float[] pts = new float[8];
        for (int i = 0; i < 4; ++i) {
            pts[i * 2] = this.contorno[i][0];
            pts[i * 2 + 1] = this.contorno[i][1];
        }
        Draw.polyline(g, pts, true, 1.6f, Draw.alpha(-16777216, 0.35f * o));
        Draw.polyline(g, pts, true, 1.0f, Draw.alpha(UiTheme.accent, (ativo ? 0.9f : 0.5f) * o));
        if (this.somBtn != null) {
            this.drawBotaoSom(g, o);
        }
        for (int lado : new int[]{-1, 1}) {
            float[] p;
            float[] fArray = p = lado < 0 ? this.alcaA : this.alcaB;
            if (p == null) continue;
            boolean hv = this.alcaHover == lado;
            float a = this.hover("alca_" + lado).to(hv ? 1.0f : 0.0f);
            float r = 4.2f + 1.3f * a;
            Draw.disc(g, p[0], p[1] + 0.8f, r + 1.6f, Draw.alpha(0x66000000, o));
            Draw.disc(g, p[0], p[1], r + 1.2f, Draw.alpha(UiTheme.accent, o));
            Draw.disc(g, p[0], p[1], r, Draw.alpha(this.arrasto == lado ? Draw.mix(UiTheme.accent, -1, 0.35f) : -1, o));
            if (!hv || this.arrasto != 0) continue;
            this.zone("alca_" + lado, p[0] - 7.5f, p[1] - 7.5f, 15.0f, 15.0f, () -> {}, (Component)Component.m_237115_((String)"cinebloco.tv.tam.alca"), true);
        }
    }

    private void drawBotaoSom(GuiGraphics g, float alpha) {
        float cx = this.somBtn[0];
        float cy = this.somBtn[1];
        float r = this.somBtn[2];
        float a = this.hover("som_centro").to(this.somHover ? 1.0f : 0.0f);
        float rr = r + 1.6f * a;
        int accent = UiTheme.accent;
        long now = System.currentTimeMillis();
        for (int k = 0; k < 2; ++k) {
            float t = (float)((now + (long)k * 900L) % 1800L) / 1800.0f;
            float wr = rr + 2.0f + t * (r * 0.9f + 6.0f);
            Draw.ring(g, cx, cy, wr, wr + 1.6f, 0.0f, (float)Math.PI * 2, Draw.alpha(accent, (1.0f - t) * (0.45f + 0.3f * a) * alpha));
        }
        Draw.disc(g, cx, cy + 1.2f, rr + 3.2f, Draw.alpha(0x66000000, alpha));
        Draw.disc(g, cx, cy, rr + 1.8f, Draw.alpha(Draw.mix(accent, -1, 0.3f * a), alpha));
        Draw.disc(g, cx, cy, rr, Draw.alpha(-233827819, alpha));
        float is = rr * 1.15f;
        UiTheme.icon(g, UiTheme.Icon.SOUND_AREA, cx - is / 2.0f, cy - is / 2.0f, is, Draw.alpha(Draw.mix(-920587, -1, a), alpha));
        if (this.somBtn[3] < 0.5f) {
            return;
        }
        String label = Component.m_237115_((String)"cinebloco.zone.title").getString();
        boolean big = r >= 15.0f;
        float s = big ? 1.0f : 0.75f;
        float tw = (float)this.f_96547_.m_92895_(label) * s;
        float pw = tw + (float)(big ? 26 : 20);
        float ph = big ? 14.0f : 11.0f;
        float px = cx - pw / 2.0f;
        float py = cy + rr + 5.0f;
        if (py + ph > this.dockY - 6.0f) {
            py = cy - rr - 5.0f - ph;
        }
        Draw.round(g, px, py, pw, ph, ph / 2.0f, Draw.alpha(Draw.mix(-435154411, Draw.alpha(accent, 0.95f), 0.25f + 0.5f * a), alpha));
        float ic = big ? 10.0f : 8.0f;
        UiTheme.icon(g, UiTheme.Icon.SOUND_AREA, px + (float)(big ? 6 : 4), py + (ph - ic) / 2.0f, ic, Draw.alpha(-1, alpha));
        Draw.text(g, this.f_96547_, label, px + (float)(big ? 19 : 14), py + (ph - 8.0f * s) / 2.0f + 0.4f, Draw.alpha(-1, alpha), s, false);
    }

    private void drawLeitura(GuiGraphics g) {
        int pol = TvTamanho.POLEGADAS[this.passo()];
        String a = pol + "\"";
        String b = Component.m_237110_((String)"cinebloco.tv.tam.blocos", (Object[])new Object[]{TvTamanho.medidas(this.draft.width, TvTamanhoScreen.virgula())}).getString();
        float aw = (float)this.f_96547_.m_92895_(a) * 1.5f;
        float bw = (float)this.f_96547_.m_92895_(b) * 0.75f;
        float w = Math.max(aw, bw) + 14.0f;
        float h = 30.0f;
        float x = Mth.m_14036_((float)(this.mouseX + 16), (float)4.0f, (float)((float)this.f_96543_ - w - 4.0f));
        float y = Mth.m_14036_((float)(this.mouseY + 12), (float)4.0f, (float)((float)this.f_96544_ - h - 4.0f));
        g.m_280168_().m_85836_();
        g.m_280168_().m_252880_(0.0f, 0.0f, 400.0f);
        Draw.round(g, x, y, w, h, 8.0f, -232774871);
        Draw.outline(g, x, y, w, h, 8.0f, 1.0f, Draw.alpha(UiTheme.accent, 0.6f));
        Draw.text(g, this.f_96547_, a, x + (w - aw) / 2.0f, y + 4.0f, -1, 1.5f, false);
        Draw.text(g, this.f_96547_, b, x + (w - bw) / 2.0f, y + 20.0f, -6051406, 0.75f, false);
        g.m_280168_().m_85849_();
    }

    private void drawTeclas(GuiGraphics g, float alpha) {
        if (this.arrasto != 0 || alpha < 0.05f) {
            return;
        }
        String botao = Component.m_237115_((String)"cinebloco.zone.key_right").getString();
        String olhar = Component.m_237115_((String)"cinebloco.settings.k_look").getString();
        String andar = Component.m_237115_((String)"cinebloco.settings.k_walk").getString();
        String[] wasd = new String[]{"W", "A", "S", "D"};
        float w = 7.0f + this.capW(botao) + 4.0f + (float)this.f_96547_.m_92895_(olhar) * 0.75f + 12.0f + 7.0f + 2.0f + (float)this.f_96547_.m_92895_(andar) * 0.75f;
        for (String c : wasd) {
            w += this.capW(c) + 2.0f;
        }
        float h = 17.0f;
        float x = this.dockX + this.dockW - w;
        float y = this.dockY - 6.0f - h;
        Draw.round(g, x, y, w, h, 8.0f, Draw.alpha(-1207037933, alpha));
        float lx = x + 7.0f;
        float ly = y + 3.5f;
        lx += this.keycap(g, lx, ly, botao, alpha) + 4.0f;
        Draw.text(g, this.f_96547_, olhar, lx, ly + 2.5f, Draw.alpha(-6051406, alpha), 0.75f, false);
        lx += (float)this.f_96547_.m_92895_(olhar) * 0.75f + 12.0f;
        for (String c : wasd) {
            lx += this.keycap(g, lx, ly, c, alpha) + 2.0f;
        }
        Draw.text(g, this.f_96547_, andar, lx + 2.0f, ly + 2.5f, Draw.alpha(-6051406, alpha), 0.75f, false);
    }

    private float keycap(GuiGraphics g, float x, float y, String s, float alpha) {
        float w = this.capW(s);
        Draw.round(g, x, y + 1.0f, w, 10.5f, 3.0f, Draw.alpha(-16447993, alpha));
        Draw.round(g, x, y, w, 10.0f, 3.0f, Draw.alpha(-14276047, alpha));
        Draw.outline(g, x, y, w, 10.0f, 3.0f, 1.0f, Draw.alpha(0x22FFFFFF, alpha));
        Draw.text(g, this.f_96547_, s, x + (w - (float)this.f_96547_.m_92895_(s) * 0.75f) / 2.0f, y + 2.3f, Draw.alpha(-920587, alpha), 0.75f, false);
        return w;
    }

    private float capW(String s) {
        return Math.max(11.0f, (float)this.f_96547_.m_92895_(s) * 0.75f + 7.0f);
    }

    private void mostrarNoMundo() {
        int h;
        boolean som;
        Minecraft mc = Minecraft.m_91087_();
        ArrayList<ZoneRenderer.Item> items = new ArrayList<ZoneRenderer.Item>();
        Vec3 base = Vec3.m_82512_((Vec3i)this.pos());
        boolean bl = som = this.forcaSom || this.somHover || this.sliderArrasto || this.hoverId("area") || this.hoverId("alcance");
        if (som && this.draft.zone.custom) {
            SoundZone z = this.draft.zone;
            items.add(new ZoneRenderer.Item(base.m_82520_((double)z.cx, (double)z.cy, (double)z.cz), z, UiTheme.accent, true));
        } else if (som) {
            double y = this.pos().m_123342_();
            if (mc.f_91074_ != null && Math.abs(mc.f_91074_.m_20186_() - y) <= 3.0) {
                y = mc.f_91074_.m_20186_();
            }
            OndasNoChao.mostrar(new Vec3((double)this.pos().m_123341_() + 0.5, y + 0.03, (double)this.pos().m_123343_() + 0.5), this.draft.audioRange, UiTheme.accent, this.level);
        }
        int n = h = this.forcaHover >= 0 ? this.forcaHover : this.hoverPasso;
        if (h >= 0 && !this.cabe[h] && mc.f_91073_ != null) {
            for (BlockPos q : TvParte.bloqueios((BlockGetter)mc.f_91073_, this.pos(), this.facing(), TvTamanho.escala(TvTamanho.POLEGADAS[h]))) {
                SoundZone b = new SoundZone();
                b.custom = true;
                b.shape = SoundZone.Shape.CAIXA;
                b.sz = 1.04f;
                b.sy = 1.04f;
                b.sx = 1.04f;
                b.hardness = 1.0f;
                items.add(new ZoneRenderer.Item(Vec3.m_82512_((Vec3i)q), b, -42401, false));
            }
        }
        if (items.isEmpty()) {
            ZoneRenderer.clear();
            return;
        }
        ZoneRenderer.show(items, som ? new ZoneRenderer.Extras(-1, 0, -1, base, Double.NaN, base, true, false, this.level, false) : null);
    }

    private boolean hoverId(String id) {
        CbScreen.Zone z = this.zoneAt(this.mouseX, this.mouseY);
        return z != null && z.id().equals(id);
    }

    public boolean m_6375_(double mx, double my, int button) {
        CbScreen.Zone z = this.zoneAt(mx, my);
        if (z == null || z.id().startsWith("alca_")) {
            if (button == 1) {
                this.startLook();
                return true;
            }
            if (button != 0) {
                return true;
            }
            int lado = this.alcaEm(mx, my);
            if (lado != 0 && this.canEdit) {
                this.comecarArrasto(lado);
                return true;
            }
            if (this.somBtn != null && Math.hypot(mx - (double)this.somBtn[0], my - (double)this.somBtn[1]) <= (double)(this.somBtn[2] + 3.0f)) {
                this.somPress = true;
                return true;
            }
            return true;
        }
        if (button != 0 || z.id().equals("dock")) {
            return true;
        }
        if (!z.enabled()) {
            return true;
        }
        if (z.id().equals("alcance")) {
            this.sliderArrasto = true;
            this.slider(mx);
            return true;
        }
        this.click();
        z.action().run();
        return true;
    }

    private void slider(double mx) {
        float t = (float)Mth.m_14008_((double)((mx - (double)this.sliderX0) / (double)Math.max(1.0f, this.sliderX1 - this.sliderX0)), (double)0.0, (double)1.0);
        this.alcance(Math.round(2.0f + t * (float)(TvTamanhoScreen.maxRange() - 2)));
    }

    private void comecarArrasto(int lado) {
        float z = TvTamanho.z(7.5f, this.draft.width);
        this.arrO = ScreenGeometry.toWorld(this.pos(), this.facing(), 0.0, 0.0, z);
        this.arrX = ScreenGeometry.toWorld(this.pos(), this.facing(), 1.0, 0.0, z).m_82546_(this.arrO);
        this.arrY = ScreenGeometry.toWorld(this.pos(), this.facing(), 0.0, 1.0, z).m_82546_(this.arrO);
        this.arrasto = lado;
    }

    private void arrastar(double mx, double my) {
        Vec3[] ray = WorldProjector.ray(mx, my);
        if (ray == null) {
            return;
        }
        Vec3 n = this.arrX.m_82537_(this.arrY);
        double den = ray[1].m_82526_(n);
        if (Math.abs(den) < 1.0E-9) {
            return;
        }
        double t = this.arrO.m_82546_(ray[0]).m_82526_(n) / den;
        if (t <= 0.0) {
            return;
        }
        Vec3 p = ray[0].m_82549_(ray[1].m_82490_(t)).m_82546_(this.arrO);
        double px = p.m_82526_(this.arrX) / this.arrX.m_82556_();
        double py = p.m_82526_(this.arrY) / this.arrY.m_82556_();
        double dx = 8.0 * (double)this.arrasto;
        double dy = 9.84375;
        double k = ((px - 8.0) * dx + py * dy) / (dx * dx + dy * dy);
        int best = 0;
        double bd = Double.MAX_VALUE;
        for (int i = 0; i <= this.maiorQueCabe(); ++i) {
            double d = Math.abs((double)TvTamanho.escala(TvTamanho.POLEGADAS[i]) - k);
            if (!(d < bd)) continue;
            bd = d;
            best = i;
        }
        if (best != this.passo()) {
            this.irPara(best, false);
            Minecraft.m_91087_().m_91106_().m_120367_((SoundInstance)SimpleSoundInstance.m_119755_((SoundEvent)((SoundEvent)SoundEvents.f_12490_.m_203334_()), (float)1.6f, (float)0.18f));
        }
    }

    public boolean m_7979_(double mx, double my, int button, double dx, double dy) {
        if (this.olhando) {
            TvTamanhoScreen.girar(dx, dy);
            return true;
        }
        if (this.arrasto != 0) {
            this.arrastar(mx, my);
            return true;
        }
        if (this.sliderArrasto) {
            this.slider(mx);
            return true;
        }
        return super.m_7979_(mx, my, button, dx, dy);
    }

    public boolean m_6348_(double mx, double my, int button) {
        if (button == 1 && this.olhando) {
            this.stopLook();
            return true;
        }
        if (this.somPress) {
            this.somPress = false;
            if (this.somBtn != null && Math.hypot(mx - (double)this.somBtn[0], my - (double)this.somBtn[1]) <= (double)(this.somBtn[2] + 4.0f)) {
                this.click();
                this.abrirAreaDoSom();
            }
            return true;
        }
        this.arrasto = 0;
        this.sliderArrasto = false;
        return super.m_6348_(mx, my, button);
    }

    public boolean m_6050_(double mx, double my, double delta) {
        CbScreen.Zone z = this.zoneAt(mx, my);
        if (z != null && z.id().equals("alcance")) {
            this.alcance(this.draft.audioRange + (delta > 0.0 ? 1 : -1));
            return true;
        }
        if (z == null || z.id().startsWith("passo_") || z.id().equals("dock")) {
            this.irPara(this.passo() + (delta > 0.0 ? 1 : -1), true);
            return true;
        }
        return super.m_6050_(mx, my, delta);
    }

    public boolean m_7933_(int key, int scan, int mods) {
        switch (key) {
            case 256: 
            case 257: 
            case 335: {
                this.m_7379_();
                return true;
            }
            case 262: {
                this.irPara(this.passo() + 1, true);
                return true;
            }
            case 263: {
                this.irPara(this.passo() - 1, true);
                return true;
            }
            case 265: {
                if (!this.draft.zone.custom) {
                    this.alcance(this.draft.audioRange + 1);
                }
                return true;
            }
            case 264: {
                if (!this.draft.zone.custom) {
                    this.alcance(this.draft.audioRange - 1);
                }
                return true;
            }
        }
        return super.m_7933_(key, scan, mods);
    }

    boolean deixaAndar() {
        return this.arrasto == 0 && !this.sliderArrasto;
    }

    private void startLook() {
        if (this.olhando) {
            return;
        }
        this.olhando = true;
        GLFW.glfwSetInputMode((long)Minecraft.m_91087_().m_91268_().m_85439_(), (int)208897, (int)212995);
    }

    private void stopLook() {
        if (!this.olhando) {
            return;
        }
        this.olhando = false;
        GLFW.glfwSetInputMode((long)Minecraft.m_91087_().m_91268_().m_85439_(), (int)208897, (int)212993);
    }

    private static void girar(double dx, double dy) {
        Minecraft mc = Minecraft.m_91087_();
        if (mc.f_91074_ == null) {
            return;
        }
        double s = (Double)mc.f_91066_.m_231964_().m_231551_() * 0.6 + 0.2;
        double k = s * s * s * 8.0 * mc.m_91268_().m_85449_();
        mc.f_91074_.m_19884_(dx * k, dy * k * (double)((Boolean)mc.f_91066_.m_231820_().m_231551_() != false ? -1 : 1));
    }

    private void autotest(String acao, String arg) {
        int n = arg.isEmpty() ? 0 : Integer.parseInt(arg.trim());
        switch (acao) {
            case "passo": {
                this.conferirCabe(true);
                int i = n >= TvTamanho.POLEGADAS.length ? TvTamanho.indice(n) : n;
                this.irPara(i, false);
                this.save();
                break;
            }
            case "som": {
                this.forcaSom = n != 0;
                break;
            }
            case "alcance": {
                this.alcance(n);
                this.save();
                break;
            }
            case "hover": {
                this.forcaHover = n;
                break;
            }
            case "area": {
                this.abrirAreaDoSom();
                break;
            }
        }
    }
}

