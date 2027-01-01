/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.mojang.blaze3d.platform.InputConstants
 *  com.mojang.blaze3d.platform.InputConstants$Key
 *  com.mojang.blaze3d.platform.InputConstants$Type
 *  javax.annotation.Nullable
 *  net.minecraft.ChatFormatting
 *  net.minecraft.client.KeyMapping
 *  net.minecraft.client.Minecraft
 *  net.minecraft.client.Options
 *  net.minecraft.client.gui.GuiGraphics
 *  net.minecraft.client.gui.components.EditBox
 *  net.minecraft.client.gui.components.events.GuiEventListener
 *  net.minecraft.client.gui.screens.Screen
 *  net.minecraft.client.player.Input
 *  net.minecraft.nbt.CompoundTag
 *  net.minecraft.network.chat.Component
 *  net.minecraft.network.chat.FormattedText
 *  net.minecraft.network.chat.MutableComponent
 *  net.minecraft.util.Mth
 *  org.lwjgl.glfw.GLFW
 */
package dev.cinebloco.client.gui.player;

import com.mojang.blaze3d.platform.InputConstants;
import dev.cinebloco.block.ScreenBlock;
import dev.cinebloco.block.ScreenBlockEntity;
import dev.cinebloco.channel.Channel;
import dev.cinebloco.client.ClientChannels;
import dev.cinebloco.client.ClientClock;
import dev.cinebloco.client.gui.Anim;
import dev.cinebloco.client.gui.Cursors;
import dev.cinebloco.client.gui.Draw;
import dev.cinebloco.client.gui.UiTheme;
import dev.cinebloco.client.gui.player.CbScreen;
import dev.cinebloco.client.gui.player.Covers;
import dev.cinebloco.client.gui.player.PlayerScreen;
import dev.cinebloco.client.gui.player.ScreenGizmo;
import dev.cinebloco.client.gui.player.TvTamanhoScreen;
import dev.cinebloco.client.gui.player.ZoneEditorScreen;
import dev.cinebloco.client.media.MediaManager;
import dev.cinebloco.client.media.ScreenRuntime;
import dev.cinebloco.item.TapeItem;
import dev.cinebloco.net.C2SAccessEdit;
import dev.cinebloco.net.C2SChannelOp;
import dev.cinebloco.net.C2SControl;
import dev.cinebloco.net.C2SEditScreen;
import dev.cinebloco.net.C2SWallOp;
import dev.cinebloco.net.CBNetwork;
import dev.cinebloco.screen.AccessMode;
import dev.cinebloco.screen.AudioMode;
import dev.cinebloco.screen.ControlAction;
import dev.cinebloco.screen.FitMode;
import dev.cinebloco.screen.MediaItem;
import dev.cinebloco.screen.MediaProgram;
import dev.cinebloco.screen.RetroFilter;
import dev.cinebloco.screen.ScreenSettings;
import dev.cinebloco.screen.ScreenType;
import dev.cinebloco.screen.SoundZone;
import dev.cinebloco.screen.TvTamanho;
import dev.cinebloco.screen.WallInfo;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;
import java.util.function.Consumer;
import java.util.function.DoubleFunction;
import java.util.function.IntConsumer;
import javax.annotation.Nullable;
import net.minecraft.ChatFormatting;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Options;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.player.Input;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.FormattedText;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.util.Mth;
import org.lwjgl.glfw.GLFW;

public class SettingsScreen
extends CbScreen {
    private static final float ROW = 20.0f;
    private static final float GAP = 10.0f;
    private static final float[] RATIOS = new float[]{1.7777778f, 1.3333334f, 1.0f, 2.3333333f};
    private static final String[] RATIO_LABELS = new String[]{"16:9", "4:3", "1:1", "21:9"};
    private static final float MINI_H = 28.0f;
    private static final float ZONE_CARD_W = 136.0f;
    private final ScreenBlockEntity be;
    private final ScreenRuntime rt;
    private final ScreenType type;
    private final boolean canControl;
    private final boolean canEdit;
    private final boolean canManage;
    private final boolean admin;
    private final int permissions;
    private final boolean viaRemote;
    private final UUID me;
    @Nullable
    private final Screen parent;
    private ScreenSettings draft;
    private ScreenSettings lastSeen;
    private final ScreenSettings snapshot;
    private final CompoundTag snapshotTag;
    private long saveAt;
    private long savedAt;
    private static final int HISTORY_MAX = 100;
    private static final long MERGE_MS = 700L;
    private final ArrayDeque<ScreenSettings> undoSteps = new ArrayDeque();
    private final ArrayDeque<ScreenSettings> redoSteps = new ArrayDeque();
    @Nullable
    private ScreenSettings beforeGesture;
    private String stepId = "";
    private long stepAt;
    private Tab tab;
    private final Anim open = new Anim(12.0f, 0.0f);
    private final Anim dockAnim = new Anim(14.0f, 74.0f);
    private float contentH = 74.0f;
    private float dockX;
    private float dockY;
    private float dockW;
    private float dockH;
    private boolean laidOut;
    private float fx;
    private float fy;
    private float fx0;
    private float fx1;
    private final Map<String, SliderDef> sliders = new HashMap<String, SliderDef>();
    @Nullable
    private String dragSlider;
    @Nullable
    private Runnable held;
    private long heldSince;
    private final ScreenGizmo gizmo;
    private ScreenGizmo.Part gizmoHover = ScreenGizmo.Part.NONE;
    private ScreenGizmo.Part tipPart = ScreenGizmo.Part.NONE;
    private boolean gizmoDrag;
    private long tipSince;
    private boolean dragging;
    private boolean dragMoved;
    private double dragX;
    private double dragY;
    private float startA;
    private float startB;
    private boolean moveMode;
    private boolean lockRatio = true;
    private float ratio;
    private boolean olhando;
    private float miniRight;
    private double forcedX = Double.NaN;
    private double forcedY;
    @Nullable
    private float[] soundBtn;
    private boolean soundPress;
    private boolean overSound;
    private double soundPressX;
    private double soundPressY;
    private long overSoundSince;
    private final Covers covers = new Covers();
    private int volLocal = -1;
    private int volSent = -1;
    private int volShown = -1;
    private long volTouchedAt;
    private long volSentAt;
    private EditBox channelField;
    private EditBox trustField;
    private long deleteArmedUntil;
    @Nullable
    private Component toast;
    private boolean toastOk;
    private long toastAt;
    private boolean resizeOnly;
    private boolean zoneCardOn;

    public SettingsScreen(ScreenBlockEntity be, int permissions, boolean viaRemote, @Nullable Screen parent) {
        super((Component)Component.m_237115_((String)"cinebloco.settings.title"));
        this.be = be;
        this.rt = MediaManager.runtime(be);
        this.type = be.type();
        this.parent = parent;
        this.permissions = permissions;
        this.viaRemote = viaRemote;
        this.canControl = (permissions & 1) != 0;
        this.canEdit = (permissions & 2) != 0;
        this.canManage = (permissions & 4) != 0;
        this.admin = (permissions & 0x10) != 0;
        Minecraft mc = Minecraft.m_91087_();
        this.me = mc.f_91074_ != null ? mc.f_91074_.m_20148_() : new UUID(0L, 0L);
        this.draft = be.settings().copy();
        this.snapshot = be.settings().copy();
        this.snapshotTag = this.snapshot.save(new CompoundTag());
        this.lastSeen = be.settings();
        this.rt.preview = this.draft;
        this.ratio = SettingsScreen.ratioOf(this.draft);
        this.gizmo = new ScreenGizmo(be);
        this.tab = this.type.resizable() ? Tab.TAMANHO : (this.type.hasScreen() ? Tab.IMAGEM : Tab.SOM);
        UiTheme.accent = this.type.line == ScreenType.Line.RETRO ? -19129 : -10777345;
    }

    public boolean m_7043_() {
        return false;
    }

    private boolean resizable() {
        return this.type.resizable() && !this.be.inWall();
    }

    private boolean gizmoOn() {
        return this.tab == Tab.TAMANHO && this.resizable() && this.canEdit;
    }

    public SettingsScreen resumeSound(ScreenSettings latest) {
        return this.resume(latest, Tab.SOM, false);
    }

    private SettingsScreen resume(ScreenSettings latest, Tab back, boolean onlyResize) {
        this.rt.preview = this.draft = latest.copy();
        this.ratio = SettingsScreen.ratioOf(this.draft);
        if (onlyResize) {
            this.resizeOnly();
        } else {
            this.tab = back;
        }
        return this;
    }

    private void openTvSize() {
        this.stopGestures();
        if (this.saveAt != 0L) {
            this.save();
        }
        Minecraft.m_91087_().m_91152_((Screen)new TvTamanhoScreen(this.be, this.permissions, this.viaRemote, () -> new SettingsScreen(this.be, this.permissions, this.viaRemote, this.parent).resume(this.be.settings(), Tab.TAMANHO, false)));
    }

    private void openZoneEditor() {
        Minecraft mc = Minecraft.m_91087_();
        this.stopGestures();
        if (this.saveAt != 0L) {
            this.save();
        }
        ScreenSettings start = this.draft.copy();
        Tab back = this.tab;
        boolean onlyResize = this.resizeOnly;
        mc.m_91152_((Screen)new ZoneEditorScreen(this.be, start, this.canEdit, (dev, latest) -> {
            boolean same = dev.m_58899_().equals((Object)(this.be.controller() != null ? this.be.controller().m_58899_() : this.be.m_58899_()));
            mc.m_91152_((Screen)new SettingsScreen(this.be, this.permissions, this.viaRemote, this.parent).resume(same ? latest : this.be.settings(), back, onlyResize));
        }));
    }

    public void resizeOnly() {
        if (!this.type.resizable() || this.be.inWall()) {
            return;
        }
        this.resizeOnly = true;
        this.tab = Tab.TAMANHO;
        this.moveMode = false;
    }

    private List<Tab> tabs() {
        if (this.resizeOnly) {
            return List.of(Tab.TAMANHO);
        }
        ArrayList<Tab> l = new ArrayList<Tab>();
        if (this.type.resizable() || this.type.wallable()) {
            l.add(Tab.TAMANHO);
        }
        if (this.type.hasScreen()) {
            l.add(Tab.IMAGEM);
        }
        l.add(Tab.SOM);
        l.add(Tab.ACESSO);
        l.add(Tab.CANAL);
        return l;
    }

    public void autotest(String action) {
        switch (action) {
            case "posicao": {
                this.tab = Tab.TAMANHO;
                this.moveMode = true;
                break;
            }
            case "crescer": {
                this.gesture("autoteste:crescer", true);
                this.setSize(this.draft.width * 1.3f, this.draft.height * 1.3f);
                break;
            }
            case "alca": {
                if (!this.gizmo.visible()) break;
                float[] p = this.gizmo.guiOf(ScreenGizmo.Part.CORNER_PP);
                this.forcedX = p[0];
                this.forcedY = p[1];
                break;
            }
            case "arrastar": {
                if (!this.gizmo.visible()) {
                    return;
                }
                float[] p = this.gizmo.guiOf(ScreenGizmo.Part.CORNER_PP);
                float[] c = this.gizmo.guiOf(ScreenGizmo.Part.MOVE);
                double dx = p[0] - c[0];
                double dy = p[1] - c[1];
                double len = Math.max(1.0, Math.hypot(dx, dy));
                if (!this.gizmo.begin(ScreenGizmo.Part.CORNER_PP, p[0], p[1])) break;
                this.gizmoDrag = true;
                this.gesture("gizmo:" + ScreenGizmo.Part.CORNER_PP, true);
                this.forcedX = (double)p[0] + dx / len * 40.0;
                this.forcedY = (double)p[1] + dy / len * 40.0;
                if (!this.gizmo.drag(this.forcedX, this.forcedY, this.draft, this.lockRatio, false, false)) break;
                this.changed();
                break;
            }
            case "girar": {
                this.endGizmoDrag();
                if (!this.gizmo.visible()) {
                    return;
                }
                float[] k = this.gizmo.guiOf(ScreenGizmo.Part.ROTATE);
                float[] c = this.gizmo.guiOf(ScreenGizmo.Part.MOVE);
                double a = Math.toRadians(20.0);
                double vx = k[0] - c[0];
                double vy = k[1] - c[1];
                if (!this.gizmo.begin(ScreenGizmo.Part.ROTATE, k[0], k[1])) break;
                this.gizmoDrag = true;
                this.gesture("gizmo:" + ScreenGizmo.Part.ROTATE, true);
                this.forcedX = (double)c[0] + vx * Math.cos(a) - vy * Math.sin(a);
                this.forcedY = (double)c[1] + vx * Math.sin(a) + vy * Math.cos(a);
                if (!this.gizmo.drag(this.forcedX, this.forcedY, this.draft, this.lockRatio, false, false)) break;
                this.changed();
                break;
            }
            case "soltar": {
                this.endGizmoDrag();
                this.forcedX = Double.NaN;
                break;
            }
            case "desfazer": {
                this.undoAll();
                break;
            }
            case "ctrlz": {
                this.undoStep();
                break;
            }
            case "ctrly": {
                this.redoStep();
                break;
            }
            default: {
                for (Tab t : this.tabs()) {
                    if (!t.name().equalsIgnoreCase(action)) continue;
                    this.tab = t;
                }
            }
        }
    }

    public String autotestState() {
        return String.format(Locale.ROOT, "w=%.2f h=%.2f giro=%.0f x=%.2f y=%.2f desfazer=%d refazer=%d", Float.valueOf(this.draft.width), Float.valueOf(this.draft.height), Float.valueOf(this.draft.rotation), Float.valueOf(this.draft.offsetX), Float.valueOf(this.draft.offsetY), this.undoSteps.size(), this.redoSteps.size());
    }

    @Nullable
    private Channel channel() {
        return this.be.channelId().isEmpty() ? null : ClientChannels.get(this.be.channelId());
    }

    private boolean canManageChannel(@Nullable Channel c) {
        return c != null && (this.admin || c.owner != null && c.owner.equals(this.me));
    }

    private boolean canPlayback() {
        if (this.be.source() == ScreenBlockEntity.Source.CHANNEL) {
            Channel c = this.channel();
            return c != null && (this.admin || c.owner != null && c.owner.equals(this.me) || c.mode != AccessMode.PRIVADO);
        }
        return this.canControl;
    }

    private static float ratioOf(ScreenSettings s) {
        return s.height > 0.0f ? s.width / s.height : 1.7777778f;
    }

    private void changed() {
        this.saveAt = System.currentTimeMillis() + 450L;
        this.recordStep();
    }

    private void gesture(String id, boolean newStep) {
        long now = System.currentTimeMillis();
        if (!newStep && id.equals(this.stepId) && now - this.stepAt < 700L) {
            return;
        }
        this.beforeGesture = this.draft.copy();
        this.stepId = id;
        this.stepAt = now;
    }

    private void recordStep() {
        this.stepAt = System.currentTimeMillis();
        if (this.beforeGesture == null || SettingsScreen.same(this.beforeGesture, this.draft)) {
            return;
        }
        this.undoSteps.push(this.beforeGesture);
        while (this.undoSteps.size() > 100) {
            this.undoSteps.removeLast();
        }
        this.redoSteps.clear();
        this.beforeGesture = null;
    }

    private static boolean same(ScreenSettings a, ScreenSettings b) {
        return a.save(new CompoundTag()).equals((Object)b.save(new CompoundTag()));
    }

    private void undoStep() {
        this.stopGestures();
        while (!this.undoSteps.isEmpty() && SettingsScreen.same(this.undoSteps.peek(), this.draft)) {
            this.undoSteps.pop();
        }
        if (this.undoSteps.isEmpty()) {
            this.showFeedback(false, (Component)Component.m_237115_((String)"cinebloco.settings.nothing_to_undo"));
            return;
        }
        this.redoSteps.push(this.draft.copy());
        this.adopt(this.undoSteps.pop());
        this.showFeedback(true, (Component)Component.m_237115_((String)"cinebloco.settings.undone"));
    }

    private void redoStep() {
        this.stopGestures();
        while (!this.redoSteps.isEmpty() && SettingsScreen.same(this.redoSteps.peek(), this.draft)) {
            this.redoSteps.pop();
        }
        if (this.redoSteps.isEmpty()) {
            this.showFeedback(false, (Component)Component.m_237115_((String)"cinebloco.settings.nothing_to_redo"));
            return;
        }
        this.undoSteps.push(this.draft.copy());
        this.adopt(this.redoSteps.pop());
        this.showFeedback(true, (Component)Component.m_237115_((String)"cinebloco.settings.redone"));
    }

    private void stopGestures() {
        this.endGizmoDrag();
        this.dragging = false;
        this.dragSlider = null;
        this.held = null;
    }

    private void adopt(ScreenSettings s) {
        this.rt.preview = this.draft = s.copy();
        this.ratio = SettingsScreen.ratioOf(this.draft);
        this.beforeGesture = null;
        this.stepId = "";
        this.changed();
    }

    private boolean differs() {
        return !this.draft.save(new CompoundTag()).equals((Object)this.be.settings().save(new CompoundTag()));
    }

    private void save() {
        this.saveAt = 0L;
        if (!this.canEdit || !this.differs()) {
            return;
        }
        CBNetwork.sendToServer(new C2SEditScreen(this.be.m_58899_(), this.draft.copy()));
        this.savedAt = System.currentTimeMillis();
    }

    private boolean changedSinceOpen() {
        return !this.draft.save(new CompoundTag()).equals((Object)this.snapshotTag);
    }

    private void undoAll() {
        this.stopGestures();
        if (!SettingsScreen.same(this.draft, this.snapshot)) {
            this.undoSteps.push(this.draft.copy());
            this.redoSteps.clear();
        }
        this.adopt(this.snapshot);
    }

    public void showFeedback(boolean ok, Component msg) {
        this.toast = msg;
        this.toastOk = ok;
        this.toastAt = System.currentTimeMillis();
    }

    public boolean isEditing(ScreenBlockEntity other) {
        return other == this.be;
    }

    protected void m_7856_() {
        this.rt.preview = this.draft;
        String keepCh = this.channelField != null ? this.channelField.m_94155_() : "";
        String keepTr = this.trustField != null ? this.trustField.m_94155_() : "";
        this.channelField = this.field(32, (Component)Component.m_237115_((String)"cinebloco.gui.channel.name_hint"), keepCh);
        this.trustField = this.field(16, (Component)Component.m_237115_((String)"cinebloco.gui.player_name"), keepTr);
    }

    private EditBox field(int max, Component hint, String value) {
        EditBox f = new EditBox(this.f_96547_, 0, 0, 100, 10, hint);
        f.m_94199_(max);
        f.m_94182_(false);
        f.m_94202_(-920587);
        f.m_257771_((Component)hint.m_6881_().m_130940_(ChatFormatting.DARK_GRAY));
        f.m_94144_(value);
        f.f_93624_ = false;
        this.m_142416_((GuiEventListener)f);
        return f;
    }

    public void m_86600_() {
        boolean busy;
        boolean leftDown;
        if (this.be.m_58901_()) {
            this.m_7379_();
            return;
        }
        this.rt.focus();
        this.covers.tick();
        this.channelField.m_94120_();
        this.trustField.m_94120_();
        long now = System.currentTimeMillis();
        boolean bl = leftDown = GLFW.glfwGetMouseButton((long)Minecraft.m_91087_().m_91268_().m_85439_(), (int)0) == 1;
        if (this.held != null) {
            if (!leftDown) {
                this.held = null;
            } else if (now - this.heldSince > 380L) {
                this.held.run();
            }
        }
        if (this.olhando && (!this.gizmoOn() || GLFW.glfwGetMouseButton((long)Minecraft.m_91087_().m_91268_().m_85439_(), (int)1) != 1)) {
            this.stopLook();
        }
        if (!leftDown && Double.isNaN(this.forcedX)) {
            this.soundPress = false;
            this.endGizmoDrag();
            if (this.dragging) {
                this.dragging = false;
                this.ratio = SettingsScreen.ratioOf(this.draft);
            }
            this.dragSlider = null;
        }
        if (this.volLocal >= 0 && this.volLocal != this.volSent && now - this.volSentAt >= 140L) {
            this.control(ControlAction.VOLUME, this.volLocal);
            this.volSent = this.volLocal;
            this.volSentAt = now;
        }
        boolean bl2 = busy = this.dragSlider != null || this.dragging || this.gizmoDrag || this.held != null;
        if (this.saveAt != 0L && now >= this.saveAt && !busy) {
            this.save();
        }
        if (this.be.settings() != this.lastSeen) {
            this.lastSeen = this.be.settings();
            if (this.saveAt == 0L && !busy) {
                this.rt.preview = this.draft = this.be.settings().copy();
                this.ratio = SettingsScreen.ratioOf(this.draft);
            }
        }
    }

    public void m_7861_() {
        this.stopLook();
        if (this.saveAt != 0L || this.differs()) {
            this.save();
        }
        this.rt.preview = null;
        this.covers.releaseAll();
        Cursors.reset();
        super.m_7861_();
    }

    public void m_7379_() {
        this.endGizmoDrag();
        if (this.saveAt != 0L) {
            this.save();
        }
        if (this.parent != null && this.f_96541_ != null) {
            this.f_96541_.m_91152_(this.parent);
        } else {
            super.m_7379_();
        }
    }

    public void m_280273_(GuiGraphics g) {
    }

    public void m_88315_(GuiGraphics g, int mxIn, int myIn, float pt) {
        boolean gz;
        boolean forced = !Double.isNaN(this.forcedX);
        int mx = forced ? (int)this.forcedX : mxIn;
        int my = forced ? (int)this.forcedY : myIn;
        this.beginFrame(mx, my);
        this.sliders.clear();
        this.channelField.f_93624_ = false;
        this.trustField.f_93624_ = false;
        float o = Draw.ease(this.open.to(1.0f));
        boolean bl = gz = this.gizmoOn() && this.gizmo.layout(this.draft);
        if (this.gizmoDrag && !this.gizmoOn()) {
            this.endGizmoDrag();
        }
        this.soundBtn = gz && !this.gizmoDrag ? this.soundButtonAt() : null;
        boolean wasOver = this.overSound;
        boolean bl2 = this.overSound = this.soundBtn != null && this.zoneAt(mx, my) == null && Math.hypot((float)mx - this.soundBtn[0], (float)my - this.soundBtn[1]) <= (double)(this.soundBtn[2] + 3.0f);
        if (this.overSound && !wasOver) {
            this.overSoundSince = System.currentTimeMillis();
        }
        ScreenGizmo.Part part = this.gizmoDrag ? this.gizmo.active() : (!gz || this.overSound ? ScreenGizmo.Part.NONE : (this.gizmoHover = this.zoneAt(mx, my) == null ? this.gizmo.hit(mx, my) : ScreenGizmo.Part.NONE));
        if (gz) {
            this.gizmo.draw(g, this.gizmoHover, o);
        }
        if (this.soundBtn != null) {
            this.drawSoundButton(g, o, this.overSound || this.soundPress);
        }
        this.dockW = Math.min(this.f_96543_ - 16, 600);
        this.dockX = ((float)this.f_96543_ - this.dockW) / 2.0f;
        this.dockH = this.dockAnim.to(this.contentH);
        this.dockY = (float)(this.f_96544_ - 8) - this.dockH + (1.0f - o) * (this.dockH + 28.0f + 18.0f);
        Draw.shadow(g, this.dockX, this.dockY, this.dockW, this.dockH, 12.0f, 7, 26);
        Draw.round(g, this.dockX, this.dockY, this.dockW, this.dockH, 12.0f, -267513837, -200602352);
        Draw.outline(g, this.dockX, this.dockY, this.dockW, this.dockH, 12.0f, 1.0f, 0x24FFFFFF);
        this.zone("dock", this.dockX, this.dockY, this.dockW, this.dockH, () -> {}, null, true);
        this.drawTop(g);
        this.fx0 = this.dockX + 12.0f;
        this.fx1 = this.dockX + this.dockW - 12.0f;
        boolean bl3 = this.zoneCardOn = this.tab == Tab.TAMANHO && this.dockW >= 430.0f;
        if (this.zoneCardOn) {
            this.fx1 -= 146.0f;
        }
        this.fx = this.fx0;
        this.fy = this.dockY + 31.0f;
        g.m_280588_((int)this.dockX, (int)this.dockY + 27, (int)(this.dockX + this.dockW), (int)(this.dockY + this.dockH));
        switch (this.tab) {
            case TAMANHO: {
                this.drawTamanho(g);
                break;
            }
            case IMAGEM: {
                this.drawImagem(g);
                break;
            }
            case SOM: {
                this.drawSom(g);
                break;
            }
            case ACESSO: {
                this.drawAcesso(g);
                break;
            }
            case CANAL: {
                this.drawCanal(g);
            }
        }
        this.flowBreak();
        float cardH = 0.0f;
        if (this.zoneCardOn) {
            cardH = Math.max(40.0f, this.fy - (this.dockY + 31.0f) - 4.0f);
            this.zoneCard(g, this.fx1 + 10.0f, this.dockY + 31.0f, 136.0f, cardH);
        }
        super.m_88315_(g, mx, my, pt);
        g.m_280618_();
        this.contentH = Math.max(Math.max(54.0f, this.fy + 3.0f - this.dockY), this.zoneCardOn ? 31.0f + cardH + 9.0f : 0.0f);
        if (!this.laidOut) {
            this.laidOut = true;
            this.dockAnim.snap(this.contentH);
        }
        this.drawMini(g);
        this.drawCameraKeys(g, o);
        this.drawToast(g);
        if (this.gizmoDrag) {
            this.drawReadout(g);
        }
        this.drawTooltip(g);
        this.drawGizmoTip(g);
        this.drawSoundTip(g);
        if (!forced) {
            Cursors.set(this.overSound && !this.gizmoDrag ? Cursors.Shape.HAND : this.cursorFor(gz));
        }
    }

    @Nullable
    private float[] soundButtonAt() {
        float side = this.gizmo.guiMinSide();
        if (side < 26.0f) {
            return null;
        }
        float[] c = this.gizmo.guiOf(ScreenGizmo.Part.MOVE);
        return new float[]{c[0], c[1], Mth.m_14036_((float)(side * 0.13f), (float)7.5f, (float)22.0f), side >= 70.0f ? 1.0f : 0.0f};
    }

    private void drawSoundButton(GuiGraphics g, float alpha, boolean hv) {
        float cx = this.soundBtn[0];
        float cy = this.soundBtn[1];
        float r = this.soundBtn[2];
        float a = this.hover("som_centro").to(hv ? 1.0f : 0.0f);
        float rr = r + 1.6f * a;
        int accent = UiTheme.accent;
        long now = System.currentTimeMillis();
        for (int k = 0; k < 2; ++k) {
            float t = (float)((now + (long)k * 900L) % 1800L) / 1800.0f;
            float wr = rr + 2.0f + t * (r * 0.9f + 6.0f);
            float wa = (1.0f - t) * (0.45f + 0.3f * a) * alpha;
            Draw.ring(g, cx, cy, wr, wr + 1.6f, 0.0f, (float)Math.PI * 2, Draw.alpha(accent, wa));
        }
        Draw.disc(g, cx, cy + 1.2f, rr + 3.2f, Draw.alpha(0x66000000, alpha));
        Draw.disc(g, cx, cy, rr + 1.8f, Draw.alpha(Draw.mix(accent, -1, 0.3f * a), alpha));
        Draw.disc(g, cx, cy, rr, Draw.alpha(-233827819, alpha));
        float is = rr * 1.15f;
        UiTheme.icon(g, UiTheme.Icon.SOUND_AREA, cx - is / 2.0f, cy - is / 2.0f, is, Draw.alpha(Draw.mix(-920587, -1, a), alpha));
        if (this.soundBtn[3] < 0.5f) {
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
        if (py + ph > this.dockY - 6.0f - 28.0f - 2.0f) {
            py = cy - rr - 5.0f - ph;
        }
        Draw.round(g, px, py, pw, ph, ph / 2.0f, Draw.alpha(Draw.mix(-435154411, Draw.alpha(accent, 0.95f), 0.25f + 0.5f * a), alpha));
        float ic = big ? 10.0f : 8.0f;
        UiTheme.icon(g, UiTheme.Icon.SOUND_AREA, px + (float)(big ? 6 : 4), py + (ph - ic) / 2.0f, ic, Draw.alpha(-1, alpha));
        Draw.text(g, this.f_96547_, label, px + (float)(big ? 19 : 14), py + (ph - 8.0f * s) / 2.0f + 0.4f, Draw.alpha(-1, alpha), s, false);
    }

    private void drawSoundTip(GuiGraphics g) {
        if (!this.overSound || this.soundPress || this.gizmoDrag || System.currentTimeMillis() - this.overSoundSince < 450L) {
            return;
        }
        String s = Component.m_237115_((String)"cinebloco.settings.sound_center_tip").getString();
        int tw = this.f_96547_.m_92895_(s) + 12;
        int tx = Mth.m_14045_((int)(this.mouseX - tw / 2), (int)4, (int)(this.f_96543_ - tw - 4));
        int ty = this.mouseY + 18 > this.f_96544_ - 20 ? this.mouseY - 24 : this.mouseY + 18;
        g.m_280168_().m_85836_();
        g.m_280168_().m_252880_(0.0f, 0.0f, 400.0f);
        Draw.round(g, tx, ty, tw, 14.0f, 7.0f, -232774871);
        g.m_280056_(this.f_96547_, s, tx + 6, ty + 3, -920587, false);
        g.m_280168_().m_85849_();
    }

    private void drawTop(GuiGraphics g) {
        float y = this.dockY + 5.0f;
        MutableComponent done = Component.m_237115_((String)"cinebloco.settings.done");
        float doneW = this.f_96547_.m_92852_((FormattedText)done) + 30;
        float rx = this.dockX + this.dockW - 8.0f - doneW;
        this.pillButton(g, "done", rx, y, doneW, 17.0f, UiTheme.Icon.CHECK, (Component)done, true, this::m_7379_, true);
        if (this.canEdit && this.changedSinceOpen()) {
            this.iconButton(g, "undo", rx - 22.0f, y, 18.0f, 17.0f, UiTheme.Icon.RESET, 11.0f, this::undoAll, (Component)Component.m_237115_((String)"cinebloco.settings.undo_all"), true, false);
        }
        long now = System.currentTimeMillis();
        String saving = Component.m_237115_((String)"cinebloco.settings.saving").getString();
        String st = this.saveAt != 0L ? saving : (now - this.savedAt < 2000L ? Component.m_237115_((String)"cinebloco.settings.saved").getString() : "");
        float stRight = rx - 27.0f;
        if (!st.isEmpty()) {
            this.text(g, st, stRight - (float)this.f_96547_.m_92895_(st), y + 5.0f, this.saveAt != 0L ? -6051406 : -12723068);
        }
        float maxX = stRight - (float)this.f_96547_.m_92895_(saving) - 8.0f;
        List<Tab> tabs = this.tabs();
        float x = this.dockX + 8.0f;
        float full = 0.0f;
        for (Tab t : tabs) {
            full += (float)(26 + this.f_96547_.m_92852_((FormattedText)this.topLabel(t)) + 3);
        }
        boolean compact = x + full > maxX;
        for (Tab t : tabs) {
            Component label = this.topLabel(t);
            boolean active = t == this.tab;
            boolean named = !compact || active;
            float w = named ? (float)(26 + this.f_96547_.m_92852_((FormattedText)label)) : 22.0f;
            boolean hv = (float)this.mouseX >= x && (float)this.mouseX < x + w && (float)this.mouseY >= y && (float)this.mouseY < y + 17.0f;
            float a = this.hover("tab_" + t).to(hv && !active ? 1.0f : 0.0f);
            if (active) {
                Draw.round(g, x, y, w, 17.0f, 8.5f, Draw.alpha(UiTheme.accent, 0.22f));
            } else if (a > 0.01f) {
                Draw.round(g, x, y, w, 17.0f, 8.5f, Draw.alpha(0x1FFFFFFF, a));
            }
            UiTheme.icon(g, SettingsScreen.tabIcon(t), x + (float)(named ? 6 : 5), y + 2.5f, 12.0f, active ? UiTheme.accent : Draw.mix(-6051406, -920587, a));
            if (named) {
                this.text(g, label.getString(), x + 21.0f, y + 5.0f, active ? -920587 : Draw.mix(-6051406, -920587, a));
            }
            Tab target = t;
            this.zone("tab_" + t, x, y, w, 17.0f, () -> {
                this.endGizmoDrag();
                this.tab = target;
            }, named ? null : label, true);
            x += w + 3.0f;
        }
        g.m_280509_((int)this.dockX + 10, (int)this.dockY + 26, (int)(this.dockX + this.dockW - 10.0f), (int)this.dockY + 27, 0x14FFFFFF);
    }

    private Component topLabel(Tab t) {
        return this.resizeOnly && t == Tab.TAMANHO ? Component.m_237115_((String)"cinebloco.player.resize") : SettingsScreen.tabLabel(t);
    }

    private static Component tabLabel(Tab t) {
        return Component.m_237115_((String)(switch (t) {
            default -> throw new IncompatibleClassChangeError();
            case Tab.TAMANHO -> "cinebloco.settings.tab.tamanho";
            case Tab.IMAGEM -> "cinebloco.settings.tab.imagem";
            case Tab.SOM -> "cinebloco.settings.tab.som";
            case Tab.ACESSO -> "cinebloco.settings.tab.acesso";
            case Tab.CANAL -> "cinebloco.settings.tab.canal";
        }));
    }

    private static UiTheme.Icon tabIcon(Tab t) {
        return switch (t) {
            default -> throw new IncompatibleClassChangeError();
            case Tab.TAMANHO -> UiTheme.Icon.RATIO;
            case Tab.IMAGEM -> UiTheme.Icon.IMAGE;
            case Tab.SOM -> UiTheme.Icon.VOL_HIGH;
            case Tab.ACESSO -> UiTheme.Icon.LOCK;
            case Tab.CANAL -> UiTheme.Icon.CHANNEL;
        };
    }

    private Cursors.Shape cursorFor(boolean gz) {
        ScreenGizmo.Part p;
        ScreenGizmo.Part part = p = this.gizmoDrag ? this.gizmo.active() : this.gizmoHover;
        if (!gz && !this.gizmoDrag || p == ScreenGizmo.Part.NONE) {
            return Cursors.Shape.ARROW;
        }
        return switch (this.gizmo.cursor(p)) {
            case ScreenGizmo.Cursor.MOVE -> Cursors.Shape.MOVE;
            case ScreenGizmo.Cursor.ROTATE -> Cursors.Shape.HAND;
            case ScreenGizmo.Cursor.H_RESIZE -> Cursors.Shape.H_RESIZE;
            case ScreenGizmo.Cursor.V_RESIZE -> Cursors.Shape.V_RESIZE;
            case ScreenGizmo.Cursor.NWSE -> Cursors.Shape.NWSE;
            case ScreenGizmo.Cursor.NESW -> Cursors.Shape.NESW;
            default -> Cursors.Shape.ARROW;
        };
    }

    private void drawReadout(GuiGraphics g) {
        ScreenGizmo.Part p = this.gizmo.active();
        String s = p == ScreenGizmo.Part.ROTATE ? Math.round(this.draft.rotation) + "\u00b0" : (p == ScreenGizmo.Part.MOVE ? "X " + SettingsScreen.num(this.draft.offsetX, 2) + "   Y " + SettingsScreen.num(this.draft.offsetY, 2) : SettingsScreen.num(this.draft.width, 2) + " \u00d7 " + SettingsScreen.num(this.draft.height, 2));
        int tw = this.f_96547_.m_92895_(s) + 12;
        float x = Mth.m_14045_((int)(this.mouseX + 14), (int)4, (int)(this.f_96543_ - tw - 4));
        float y = Mth.m_14045_((int)(this.mouseY + 14), (int)4, (int)(this.f_96544_ - 18));
        g.m_280168_().m_85836_();
        g.m_280168_().m_252880_(0.0f, 0.0f, 400.0f);
        Draw.round(g, x, y, tw, 14.0f, 7.0f, -351268331);
        g.m_280056_(this.f_96547_, s, (int)x + 6, (int)y + 3, -920587, false);
        g.m_280168_().m_85849_();
    }

    private void drawGizmoTip(GuiGraphics g) {
        ScreenGizmo.Part p = this.gizmoDrag ? ScreenGizmo.Part.NONE : this.gizmoHover;
        long now = System.currentTimeMillis();
        if (p != this.tipPart) {
            this.tipPart = p;
            this.tipSince = now;
        }
        if (p == ScreenGizmo.Part.NONE || now - this.tipSince < 600L) {
            return;
        }
        String key = p == ScreenGizmo.Part.MOVE ? "cinebloco.settings.gizmo.move" : (p == ScreenGizmo.Part.ROTATE ? "cinebloco.settings.gizmo.rotate" : (p.corner() ? "cinebloco.settings.gizmo.corner" : "cinebloco.settings.gizmo.side"));
        String s = Component.m_237115_((String)key).getString();
        int tw = this.f_96547_.m_92895_(s) + 12;
        int tx = Mth.m_14045_((int)(this.mouseX - tw / 2), (int)4, (int)(this.f_96543_ - tw - 4));
        int ty = this.mouseY + 16 > this.f_96544_ - 20 ? this.mouseY - 22 : this.mouseY + 16;
        g.m_280168_().m_85836_();
        g.m_280168_().m_252880_(0.0f, 0.0f, 400.0f);
        Draw.round(g, tx, ty, tw, 14.0f, 7.0f, -232774871);
        g.m_280056_(this.f_96547_, s, tx + 6, ty + 3, -920587, false);
        g.m_280168_().m_85849_();
    }

    private void endGizmoDrag() {
        if (!this.gizmoDrag) {
            return;
        }
        this.gizmo.end();
        this.gizmoDrag = false;
        this.ratio = SettingsScreen.ratioOf(this.draft);
    }

    @Nullable
    private MediaItem currentItem() {
        if (this.be.source() == ScreenBlockEntity.Source.TAPE && !this.be.hasPendrive()) {
            String url = TapeItem.url(this.be.tape());
            return url.isEmpty() ? null : new MediaItem(url, TapeItem.title(this.be.tape()), 0L);
        }
        MediaProgram p = this.rt.program();
        if (p == null || !p.hasMedia()) {
            return null;
        }
        int i = p.index();
        return i >= 0 && i < p.items().size() ? p.items().get(i) : null;
    }

    private boolean playingNow() {
        MediaProgram p = this.rt.program();
        return p != null && p.hasMedia() && p.clock().playing() && this.be.isOn();
    }

    private void control(ControlAction a, long value) {
        CBNetwork.sendToServer(new C2SControl(this.be.m_58899_(), a, value));
    }

    private void togglePlay() {
        this.control(this.be.isOn() ? ControlAction.TOGGLE : ControlAction.POWER, 0L);
    }

    private void toggleMute() {
        if (this.canEdit) {
            this.draft.muted = !this.draft.muted;
            this.changed();
        } else {
            this.control(ControlAction.MUTE, 0L);
        }
    }

    private void miniVolume(double delta) {
        int v = Mth.m_14045_((int)(this.currentVolume() + (delta > 0.0 ? 5 : -5)), (int)0, (int)100);
        if (this.canEdit) {
            this.draft.volume = (float)v / 100.0f;
            this.changed();
        } else if (this.canControl) {
            this.volLocal = v;
        } else {
            return;
        }
        this.volShown = v;
        this.volTouchedAt = System.currentTimeMillis();
    }

    private int currentVolume() {
        if (!this.canEdit && this.volLocal >= 0 && System.currentTimeMillis() - this.volTouchedAt < 1500L) {
            return this.volLocal;
        }
        return Math.round((this.canEdit ? this.draft : this.be.settings()).volume * 100.0f);
    }

    private void drawMini(GuiGraphics g) {
        ScreenRuntime.Content c;
        String sub;
        MediaItem cur = this.currentItem();
        boolean on = this.be.isOn();
        boolean playing = this.playingNow();
        long dur = this.rt.durationMs();
        long pos = this.rt.positionMs(ClientClock.serverNow());
        long now = System.currentTimeMillis();
        String title = cur == null ? Component.m_237115_((String)"cinebloco.player.nothing").getString() : (!cur.title().isEmpty() ? cur.title() : (!this.rt.title().isEmpty() ? this.rt.title() : PlayerScreen.pretty(cur.url())));
        int subColor = -6051406;
        if (now - this.volTouchedAt < 1200L && this.volShown >= 0) {
            sub = Component.m_237110_((String)"cinebloco.wheel.volume", (Object[])new Object[]{this.volShown}).getString();
            subColor = -920587;
        } else if (!on) {
            sub = Component.m_237115_((String)"cinebloco.status.off").getString();
        } else if (cur == null) {
            sub = "";
        } else if (this.rt.status() == ScreenRuntime.Status.LOADING) {
            sub = Component.m_237115_((String)"cinebloco.status.loading").getString();
        } else if (dur == 0L && playing) {
            sub = Component.m_237115_((String)"cinebloco.player.live").getString();
            subColor = -50340;
        } else {
            String time;
            String string = time = dur > 0L ? PlayerScreen.fmt(pos) + " / " + PlayerScreen.fmt(dur) : "";
            sub = playing ? time : Component.m_237115_((String)"cinebloco.status.paused").getString() + (String)(time.isEmpty() ? "" : "  \u00b7  " + time);
        }
        float h = 28.0f;
        float art = 20.0f;
        float buttons = 72.0f;
        float textW = Mth.m_14036_((float)Math.max(this.f_96547_.m_92895_(title), this.f_96547_.m_92895_(sub)), (float)70.0f, (float)Math.min(160.0f, this.dockW - 140.0f));
        float w = 4.0f + art + 7.0f + textW + 10.0f + buttons + 6.0f;
        float x = this.dockX;
        float y = this.dockY - 6.0f - h;
        this.miniRight = x + w;
        Draw.shadow(g, x, y, w, h, 10.0f, 5, 22);
        Draw.round(g, x, y, w, h, 10.0f, -267513837, -200602352);
        Draw.outline(g, x, y, w, h, 10.0f, 1.0f, 0x24FFFFFF);
        this.zone("mini", x, y, w, h, () -> {}, null, true);
        float ax = x + 4.0f;
        float ay = y + 4.0f;
        String thumb = cur == null ? "" : Covers.thumbOf(cur);
        ScreenRuntime.Content content = c = this.type.hasScreen() && on ? this.rt.content() : null;
        if (thumb.isEmpty() && c != null) {
            float[] uv = Draw.coverUv(c.width(), c.height(), art, art);
            Draw.texRound(g, c.texture(), ax, ay, art, art, 5.0f, uv[0], uv[1], uv[2], uv[3], -1);
        } else {
            this.covers.draw(g, thumb, ax, ay, art, art, 5.0f, 96, 255, this.type.hasScreen() ? UiTheme.Icon.FILM : UiTheme.Icon.MUSIC, -14933978);
        }
        float tx = ax + art + 7.0f;
        this.text(g, Draw.ellipsize(this.f_96547_, title, (int)textW), tx, y + 5.0f, on && cur != null ? -920587 : -6051406);
        if (!sub.isEmpty()) {
            this.text(g, Draw.ellipsize(this.f_96547_, sub, (int)textW), tx, y + 16.0f, subColor);
        }
        boolean ctl = this.canPlayback();
        float bx = x + w - 6.0f - buttons;
        this.iconButton(g, "mp_prev", bx, y + 6.0f, 16.0f, 16.0f, UiTheme.Icon.PREV, 10.0f, () -> this.control(ControlAction.PREV, 0L), (Component)Component.m_237115_((String)"cinebloco.wheel.prev"), ctl && on && cur != null, false);
        float pcx = bx + 18.0f + 9.0f;
        float pcy = y + 14.0f;
        boolean pe = ctl && (cur != null || !on);
        boolean hv = pe && Math.hypot((float)this.mouseX - pcx, (float)this.mouseY - pcy) <= 9.5;
        float hA = this.hover("mp_play").to(hv ? 1.0f : 0.0f);
        Draw.disc(g, pcx, pcy, 8.5f + 0.8f * hA, pe ? Draw.mix(-1512723, -1, hA) : -12959929);
        UiTheme.Icon pi = !on ? UiTheme.Icon.POWER : (playing ? UiTheme.Icon.PAUSE : UiTheme.Icon.PLAY);
        UiTheme.icon(g, pi, pcx - 5.0f + (pi == UiTheme.Icon.PLAY ? 0.7f : 0.0f), pcy - 5.0f, 10.0f, -15921390);
        this.zone("mp_play", pcx - 9.5f, pcy - 9.5f, 19.0f, 19.0f, this::togglePlay, (Component)Component.m_237115_((String)(!on ? "cinebloco.player.power_on" : (playing ? "cinebloco.wheel.pause" : "cinebloco.wheel.play"))), pe);
        this.iconButton(g, "mp_next", bx + 38.0f, y + 6.0f, 16.0f, 16.0f, UiTheme.Icon.NEXT, 10.0f, () -> this.control(ControlAction.NEXT, 0L), (Component)Component.m_237115_((String)"cinebloco.wheel.next"), ctl && on && cur != null, false);
        boolean muted = (this.canEdit ? this.draft : this.be.settings()).muted;
        this.iconButton(g, "mp_mute", bx + 56.0f, y + 6.0f, 16.0f, 16.0f, muted ? UiTheme.Icon.MUTE : UiTheme.Icon.VOL_HIGH, 10.0f, this::toggleMute, (Component)Component.m_237115_((String)(muted ? "cinebloco.player.unmute" : "cinebloco.player.mute")), this.canEdit || this.canControl, muted);
        if (dur > 0L && cur != null && on) {
            float f = Mth.m_14036_((float)((float)pos / (float)dur), (float)0.0f, (float)1.0f);
            float px0 = x + 10.0f;
            float px1 = x + w - 10.0f;
            Draw.round(g, px0, y + h - 3.5f, px1 - px0, 1.5f, 0.75f, 0x26FFFFFF);
            if (f > 0.002f) {
                Draw.round(g, px0, y + h - 3.5f, (px1 - px0) * f, 1.5f, 0.75f, UiTheme.accent);
            }
        }
    }

    private float[] place(float w) {
        if (this.fx > this.fx0 && this.fx + w > this.fx1) {
            this.fx = this.fx0;
            this.fy += 20.0f;
        }
        float[] p = new float[]{this.fx, this.fy};
        this.fx += w + 10.0f;
        return p;
    }

    private void flowBreak() {
        if (this.fx > this.fx0) {
            this.fx = this.fx0;
            this.fy += 20.0f;
        }
    }

    private float half() {
        float w = (this.fx1 - this.fx0 - 10.0f) / 2.0f;
        return w < 150.0f ? this.fx1 - this.fx0 : w;
    }

    private void label(GuiGraphics g, String s, int color, @Nullable Component tip) {
        float[] p = this.place(this.f_96547_.m_92895_(s));
        this.text(g, s, p[0], p[1] + 4.0f, color);
        if (tip != null) {
            this.zone("lbl_" + s, p[0], p[1], this.f_96547_.m_92895_(s), 16.0f, () -> {}, tip, true);
        }
    }

    private void stepper(GuiGraphics g, String id, String label, @Nullable UiTheme.Icon icon, @Nullable Component tip, String value, Runnable minus, Runnable plus, boolean enabled) {
        float lw = icon != null ? 12.0f : (float)this.f_96547_.m_92895_(label);
        float pw = 70.0f;
        float[] p = this.place(lw + 5.0f + pw);
        float x = p[0];
        float y = p[1];
        if (icon != null) {
            UiTheme.icon(g, icon, x, y + 2.0f, 12.0f, enabled ? -6051406 : -10196107);
        } else {
            this.text(g, label, x, y + 4.0f, enabled ? -6051406 : -10196107);
        }
        if (tip != null) {
            this.zone("lbl_" + id, x - 2.0f, y, lw + 4.0f, 16.0f, () -> {}, tip, true);
        }
        float sx = x + lw + 5.0f;
        Draw.round(g, sx, y, pw, 16.0f, 8.0f, -15328994);
        this.stepButton(g, id + "_m", sx + 1.0f, y + 1.0f, UiTheme.Icon.MINUS, minus, enabled);
        this.text(g, value, sx + 16.0f + (float)(38 - this.f_96547_.m_92895_(value)) / 2.0f, y + 4.0f, enabled ? -920587 : -10196107);
        this.stepButton(g, id + "_p", sx + pw - 15.0f, y + 1.0f, UiTheme.Icon.PLUS, plus, enabled);
    }

    private void stepButton(GuiGraphics g, String id, float x, float y, UiTheme.Icon icon, Runnable action, boolean enabled) {
        boolean hv = enabled && (float)this.mouseX >= x && (float)this.mouseX < x + 14.0f && (float)this.mouseY >= y && (float)this.mouseY < y + 14.0f;
        float h = this.hover(id).to(hv ? 1.0f : 0.0f);
        Draw.round(g, x, y, 14.0f, 14.0f, 7.0f, Draw.mix(-14276047, -12959670, h));
        UiTheme.icon(g, icon, x + 2.0f, y + 2.0f, 10.0f, enabled ? -920587 : -10196107);
        this.zone("step:" + id, x, y, 14.0f, 14.0f, action, null, enabled);
    }

    private void toggle(GuiGraphics g, String id, String label, boolean value, Runnable flip, boolean enabled) {
        this.toggle(g, id, label, value, flip, enabled, null);
    }

    private void toggle(GuiGraphics g, String id, String label, boolean value, Runnable flip, boolean enabled, @Nullable Component tip) {
        float w = 27 + this.f_96547_.m_92895_(label);
        float[] p = this.place(w);
        float x = p[0];
        float y = p[1];
        float t = this.hovers.computeIfAbsent("tg_" + id, z -> new Anim(16.0f, value ? 1.0f : 0.0f)).to(value ? 1.0f : 0.0f);
        Draw.round(g, x, y + 2.0f, 22.0f, 12.0f, 6.0f, Draw.mix(-14012617, enabled ? UiTheme.accent : -11907241, t));
        Draw.disc(g, x + 6.0f + 10.0f * t, y + 8.0f, 4.0f, -1);
        this.text(g, label, x + 27.0f, y + 4.0f, enabled ? -920587 : -10196107);
        this.zone("tg_" + id, x, y, w, 16.0f, () -> {
            flip.run();
            this.changed();
        }, tip, enabled);
    }

    private void iconToggles(GuiGraphics g, String id, UiTheme.Icon[] icons, boolean[] values, Runnable[] flips, Component[] tips, boolean enabled) {
        float bw = 22.0f;
        float[] p = this.place((float)icons.length * (bw + 3.0f) - 3.0f);
        float x = p[0];
        float y = p[1];
        for (int i = 0; i < icons.length; ++i) {
            boolean on = values[i];
            boolean hv = enabled && (float)this.mouseX >= x && (float)this.mouseX < x + bw && (float)this.mouseY >= y && (float)this.mouseY < y + 16.0f;
            float a = this.hover("it_" + id + i).to(hv ? 1.0f : 0.0f);
            Draw.round(g, x, y, bw, 16.0f, 8.0f, on ? Draw.alpha(UiTheme.accent, 0.3f) : Draw.mix(-14868185, -14012617, a));
            if (on) {
                Draw.outline(g, x, y, bw, 16.0f, 8.0f, 1.0f, UiTheme.accent);
            }
            UiTheme.icon(g, icons[i], x + (bw - 11.0f) / 2.0f, y + 2.5f, 11.0f, !enabled ? -10196107 : (on ? -920587 : Draw.mix(-6051406, -920587, a)));
            Runnable flip = flips[i];
            this.zone("it_" + id + i, x, y, bw, 16.0f, () -> {
                flip.run();
                this.changed();
            }, tips[i], enabled);
            x += bw + 3.0f;
        }
    }

    private void slider(GuiGraphics g, String id, String label, @Nullable UiTheme.Icon icon, double min, double max, double step, double value, DoubleFunction<String> fmt, Consumer<Double> set, boolean enabled, float w, @Nullable Component tip) {
        float[] p = this.place(w);
        float x = p[0];
        float y = p[1];
        float lw = icon != null ? 12.0f : (float)this.f_96547_.m_92895_(label);
        float t0 = x + lw + 9.0f;
        float t1 = x + w - (float)Math.max(30, this.f_96547_.m_92895_(fmt.apply(max)) + 13);
        this.sliders.put(id, new SliderDef(t0, t1, min, max, step, value, set));
        boolean hv = enabled && (float)this.mouseX >= x && (float)this.mouseX < x + w && (float)this.mouseY >= y && (float)this.mouseY < y + 16.0f;
        float h = this.hover("sl_" + id).to(hv || id.equals(this.dragSlider) ? 1.0f : 0.0f);
        if (icon != null) {
            UiTheme.icon(g, icon, x, y + 2.0f, 12.0f, enabled ? Draw.mix(-6051406, -920587, h) : -10196107);
        } else {
            this.text(g, label, x, y + 4.0f, enabled ? -6051406 : -10196107);
        }
        String v = fmt.apply(value);
        this.text(g, v, x + w - (float)this.f_96547_.m_92895_(v), y + 4.0f, enabled ? -920587 : -10196107);
        float f = (float)Mth.m_14008_((double)((value - min) / (max - min)), (double)0.0, (double)1.0);
        float th = 3.0f + 1.5f * h;
        float ty = y + 8.0f - th / 2.0f;
        Draw.round(g, t0, ty, t1 - t0, th, th / 2.0f, 0x2EFFFFFF);
        if (f > 0.005f) {
            Draw.round(g, t0, ty, (t1 - t0) * f, th, th / 2.0f, enabled ? UiTheme.accent : -11907241);
        }
        Draw.disc(g, t0 + (t1 - t0) * f, y + 8.0f, 3.5f + 1.5f * h, enabled ? -1 : -9736072);
        Component t = tip != null ? tip : (icon != null ? Component.m_237113_((String)label) : null);
        this.zone("sl:" + id, x, y, w, 16.0f, () -> {}, t, enabled);
    }

    private void applySlider(SliderDef d, double mx) {
        double f = Mth.m_14008_((double)((mx - (double)d.x0()) / (double)(d.x1() - d.x0())), (double)0.0, (double)1.0);
        double v = (double)Math.round((d.min() + f * (d.max() - d.min())) / d.step()) * d.step();
        d.set().accept(Mth.m_14008_((double)v, (double)d.min(), (double)d.max()));
        this.changed();
    }

    private void segmented(GuiGraphics g, String id, String[] labels, @Nullable UiTheme.Icon[] icons, int selected, IntConsumer pick, @Nullable Component[] tips, @Nullable boolean[] each, boolean enabled) {
        int n = labels.length;
        float[] ws = new float[n];
        float total = 0.0f;
        for (int i = 0; i < n; ++i) {
            boolean ic;
            boolean bl = ic = icons != null && icons[i] != null;
            ws[i] = ic && labels[i].isEmpty() ? 26.0f : (float)((ic ? 15 : 0) + this.f_96547_.m_92895_(labels[i]) + 14);
            total += ws[i];
        }
        float[] p = this.place(total + 4.0f);
        float x = p[0];
        float y = p[1];
        Draw.round(g, x, y, total + 4.0f, 16.0f, 8.0f, -16250613);
        if (selected >= 0) {
            float sx = 2.0f;
            float sw = ws[selected];
            for (int i = 0; i < selected; ++i) {
                sx += ws[i];
            }
            float relX = sx;
            float ax = this.hovers.computeIfAbsent("segx_" + id, k -> new Anim(18.0f, relX)).to(sx);
            float aw = this.hovers.computeIfAbsent("segw_" + id, k -> new Anim(18.0f, sw)).to(sw);
            Draw.round(g, x + ax, y + 2.0f, aw, 12.0f, 6.0f, enabled ? UiTheme.accent : -12959929);
        }
        float bx = x + 2.0f;
        for (int i = 0; i < n; ++i) {
            boolean hv;
            boolean on = enabled && (each == null || each[i]);
            boolean bl = hv = on && (float)this.mouseX >= bx && (float)this.mouseX < bx + ws[i] && (float)this.mouseY >= y && (float)this.mouseY < y + 16.0f;
            int c = i == selected ? -1 : (!on ? -10196107 : (hv ? -920587 : -6051406));
            float lx = bx + 7.0f;
            if (icons != null && icons[i] != null) {
                UiTheme.icon(g, icons[i], labels[i].isEmpty() ? bx + (ws[i] - 11.0f) / 2.0f : lx, y + 2.5f, 11.0f, c);
                lx += 15.0f;
            }
            this.text(g, labels[i], lx, y + 4.0f, c);
            int idx = i;
            this.zone("seg_" + id + "_" + i, bx, y, ws[i], 16.0f, () -> {
                if (idx != selected) {
                    pick.accept(idx);
                }
            }, tips != null ? tips[i] : null, on);
            bx += ws[i];
        }
    }

    private void chip(GuiGraphics g, String id, String label, boolean on, Runnable action, boolean enabled) {
        float w = this.f_96547_.m_92895_(label) + 14;
        float[] p = this.place(w);
        float x = p[0];
        float y = p[1];
        boolean hv = enabled && (float)this.mouseX >= x && (float)this.mouseX < x + w && (float)this.mouseY >= y && (float)this.mouseY < y + 16.0f;
        float a = this.hover("chip_" + id).to(hv ? 1.0f : 0.0f);
        Draw.round(g, x, y, w, 16.0f, 8.0f, on ? Draw.alpha(UiTheme.accent, 0.28f) : Draw.mix(-14868185, -14012617, a));
        if (on) {
            Draw.outline(g, x, y, w, 16.0f, 8.0f, 1.0f, UiTheme.accent);
        }
        this.text(g, label, x + 7.0f, y + 4.0f, !enabled ? -10196107 : (on ? -920587 : Draw.mix(-6051406, -920587, a)));
        this.zone("chip_" + id, x, y, w, 16.0f, action, null, enabled);
    }

    private void button(GuiGraphics g, String id, UiTheme.Icon icon, Component label, boolean primary, Runnable action, boolean enabled, @Nullable Component tip) {
        float w = this.f_96547_.m_92852_((FormattedText)label) + 30;
        float[] p = this.place(w);
        this.pillButton(g, id, p[0], p[1], w, 16.0f, icon, label, primary, action, enabled);
        if (tip != null) {
            this.zone(id, p[0], p[1], w, 16.0f, action, tip, enabled);
        }
    }

    private void input(GuiGraphics g, EditBox f, float w, boolean enabled) {
        float[] p = this.place(w);
        Draw.round(g, p[0], p[1], w, 16.0f, 8.0f, f.m_93696_() ? -14407376 : -15328994);
        if (f.m_93696_()) {
            Draw.outline(g, p[0], p[1], w, 16.0f, 8.0f, 1.0f, Draw.alpha(UiTheme.accent, 0.6f));
        }
        f.m_252865_((int)p[0] + 8);
        f.m_253211_((int)p[1] + 4);
        f.m_93674_((int)w - 16);
        f.m_94186_(enabled);
        f.f_93624_ = true;
    }

    private void drawTamanho(GuiGraphics g) {
        boolean edit = this.canEdit;
        WallInfo wi = this.be.wall();
        if (this.type == ScreenType.TV && !this.be.inWall()) {
            float k = this.draft.width;
            this.label(g, Component.m_237110_((String)"cinebloco.tv.tam.atual", (Object[])new Object[]{TvTamanho.polegadas(k), TvTamanho.medidas(k, Minecraft.m_91087_().f_91066_.f_92075_.startsWith("pt"))}).getString(), -920587, null);
            this.button(g, "tv_tamanho", UiTheme.Icon.TV, (Component)Component.m_237115_((String)"cinebloco.tv.tam.pill"), true, this::openTvSize, edit, (Component)Component.m_237115_((String)"cinebloco.tv.tam.pill_tip"));
            this.flowBreak();
        }
        if (this.be.inWall() || !this.type.resizable()) {
            String info;
            String string = info = this.be.inWall() ? Component.m_237115_((String)"cinebloco.settings.in_wall").getString() : Component.m_237115_((String)"cinebloco.gui.wall.hint").getString();
            if (wi != null) {
                this.label(g, Component.m_237110_((String)"cinebloco.gui.wall.info", (Object[])new Object[]{wi.cols(), wi.rows()}).getString(), -920587, null);
            }
            this.label(g, Draw.ellipsize(this.f_96547_, info, (int)(this.fx1 - this.fx0)), -6051406, null);
            this.flowBreak();
            this.wallButton(g, wi);
            if (!this.zoneCardOn) {
                this.zoneButton(g);
            }
            return;
        }
        this.segmented(g, "mode", new String[]{"", ""}, new UiTheme.Icon[]{UiTheme.Icon.RATIO, UiTheme.Icon.MOVE}, this.moveMode ? 1 : 0, i -> {
            this.moveMode = i == 1;
        }, new Component[]{SettingsScreen.tabLabel(Tab.TAMANHO), Component.m_237115_((String)"cinebloco.settings.adjust_pos")}, null, true);
        if (!this.moveMode) {
            this.stepper(g, "w", "", UiTheme.Icon.WIDTH, (Component)Component.m_237115_((String)"cinebloco.gui.width"), SettingsScreen.num(this.draft.width, 2), () -> this.nudge("w", -1), () -> this.nudge("w", 1), edit);
            this.fx -= 5.0f;
            float[] p = this.place(16.0f);
            this.fx -= 5.0f;
            boolean hv = edit && (float)this.mouseX >= p[0] && (float)this.mouseX < p[0] + 16.0f && (float)this.mouseY >= p[1] && (float)this.mouseY < p[1] + 16.0f;
            float a = this.hover("lock").to(hv ? 1.0f : 0.0f);
            Draw.round(g, p[0], p[1], 16.0f, 16.0f, 8.0f, this.lockRatio ? Draw.alpha(UiTheme.accent, 0.28f) : Draw.mix(-14868185, -14012617, a));
            UiTheme.icon(g, UiTheme.Icon.LINK, p[0] + 2.5f, p[1] + 2.5f, 11.0f, !edit ? -10196107 : (this.lockRatio ? UiTheme.accent : Draw.mix(-10196107, -920587, a)));
            this.zone("lock", p[0], p[1], 16.0f, 16.0f, () -> {
                this.lockRatio = !this.lockRatio;
                this.ratio = SettingsScreen.ratioOf(this.draft);
            }, (Component)Component.m_237115_((String)(this.lockRatio ? "cinebloco.settings.lock_ratio_on" : "cinebloco.settings.lock_ratio_off")), edit);
            this.stepper(g, "h", "", UiTheme.Icon.HEIGHT, (Component)Component.m_237115_((String)"cinebloco.gui.height"), SettingsScreen.num(this.draft.height, 2), () -> this.nudge("h", -1), () -> this.nudge("h", 1), edit);
            ScreenRuntime.Content c = this.rt.content();
            float media = c != null && c.width() > 0 && c.height() > 0 ? (float)c.width() / (float)c.height() : 0.0f;
            float cur = SettingsScreen.ratioOf(this.draft);
            String[] labels = new String[RATIOS.length + 1];
            int sel = -1;
            for (int i2 = 0; i2 < RATIOS.length; ++i2) {
                labels[i2] = RATIO_LABELS[i2];
                if (sel >= 0 || !(Math.abs(cur - RATIOS[i2]) < 0.02f)) continue;
                sel = i2;
            }
            labels[SettingsScreen.RATIOS.length] = "";
            if (sel < 0 && media > 0.0f && Math.abs(cur - media) < 0.02f) {
                sel = RATIOS.length;
            }
            Component[] tips = new Component[RATIOS.length + 1];
            tips[SettingsScreen.RATIOS.length] = Component.m_237115_((String)"cinebloco.gui.ratio_media");
            boolean[] each = new boolean[]{true, true, true, true, media > 0.0f};
            UiTheme.Icon[] ratioIcons = new UiTheme.Icon[RATIOS.length + 1];
            ratioIcons[SettingsScreen.RATIOS.length] = UiTheme.Icon.FILM;
            this.segmented(g, "ratio", labels, ratioIcons, sel, i -> {
                float rv;
                float f = rv = i < RATIOS.length ? RATIOS[i] : media;
                if (rv <= 0.0f) {
                    return;
                }
                this.setSize(this.draft.width, this.draft.width / rv);
                this.ratio = rv;
            }, tips, each, edit);
        } else {
            this.stepper(g, "x", "X", null, null, SettingsScreen.num(this.draft.offsetX, 2), () -> this.nudge("x", -1), () -> this.nudge("x", 1), edit);
            this.stepper(g, "y", "Y", null, null, SettingsScreen.num(this.draft.offsetY, 2), () -> this.nudge("y", -1), () -> this.nudge("y", 1), edit);
            this.stepper(g, "r", "", UiTheme.Icon.ROTATE, (Component)Component.m_237115_((String)"cinebloco.gui.rotation"), Math.round(this.draft.rotation) + "\u00b0", () -> this.nudge("r", -1), () -> this.nudge("r", 1), edit);
            if (this.type.projects()) {
                this.stepper(g, "d", Component.m_237115_((String)"cinebloco.gui.projection").getString(), null, null, SettingsScreen.num(this.draft.projectionDistance, 1), () -> this.nudge("d", -1), () -> this.nudge("d", 1), edit);
                this.toggle(g, "foco", Component.m_237115_((String)"cinebloco.settings.auto_foco").getString(), this.draft.autoFoco, () -> {
                    this.draft.autoFoco = !this.draft.autoFoco;
                }, edit, (Component)Component.m_237115_((String)"cinebloco.settings.auto_foco_tip"));
                this.segmented(g, "projetar", new String[]{Component.m_237115_((String)"cinebloco.settings.projetar_frente").getString(), Component.m_237115_((String)"cinebloco.settings.projetar_teto").getString(), Component.m_237115_((String)"cinebloco.settings.projetar_chao").getString()}, null, ScreenBlock.Projetor.posicaoDe(this.be.m_58900_()), i -> this.control(ControlAction.POSICAO, i), new Component[]{Component.m_237115_((String)"cinebloco.settings.projetar_frente_tip"), Component.m_237115_((String)"cinebloco.settings.projetar_teto_tip"), Component.m_237115_((String)"cinebloco.settings.projetar_chao_tip")}, null, edit);
            }
        }
        if (this.type.wallable()) {
            this.wallButton(g, wi);
        }
        if (!this.zoneCardOn) {
            this.zoneButton(g);
        }
    }

    private void wallButton(GuiGraphics g, @Nullable WallInfo wi) {
        boolean panels = this.type.joinsByTouch();
        String form = panels ? "cinebloco.gui.wall.join" : "cinebloco.gui.wall.form";
        String undo = panels ? "cinebloco.gui.wall.split" : "cinebloco.gui.wall.dissolve";
        this.button(g, "wall", UiTheme.Icon.WALL, (Component)Component.m_237115_((String)(wi != null ? undo : form)), false, () -> CBNetwork.sendToServer(new C2SWallOp(this.be.m_58899_(), wi == null)), this.canEdit, (Component)(wi == null ? Component.m_237115_((String)(panels ? "cinebloco.gui.wall.join_hint" : "cinebloco.gui.wall.hint")) : null));
    }

    private void drawImagem(GuiGraphics g) {
        boolean edit = this.canEdit;
        float hw = this.half();
        this.slider(g, "bright", Component.m_237115_((String)"cinebloco.gui.brightness").getString(), UiTheme.Icon.SUN, 5.0, 100.0, 5.0, this.draft.brightness * 100.0f, v -> Math.round(v) + "%", v -> {
            this.draft.brightness = v.floatValue() / 100.0f;
        }, edit, hw, null);
        this.slider(g, "alpha", Component.m_237115_((String)"cinebloco.gui.opacity").getString(), UiTheme.Icon.OPACITY, 5.0, 100.0, 5.0, this.draft.opacity * 100.0f, v -> Math.round(v) + "%", v -> {
            this.draft.opacity = v.floatValue() / 100.0f;
        }, edit, hw, null);
        this.flowBreak();
        String[] fits = new String[]{Component.m_237115_((String)"cinebloco.fit.ajustar").getString(), Component.m_237115_((String)"cinebloco.fit.preencher").getString(), Component.m_237115_((String)"cinebloco.fit.esticar").getString()};
        this.segmented(g, "fit", fits, null, this.draft.fit.ordinal(), i -> {
            this.draft.fit = FitMode.byIndex(i);
            this.changed();
        }, null, null, edit);
        RetroFilter[] rf = RetroFilter.values();
        String[] filters = new String[]{Component.m_237115_((String)"cinebloco.settings.no_filter").getString(), Component.m_237115_((String)"cinebloco.retro.vhs").getString(), Component.m_237115_((String)"cinebloco.retro.filme_antigo").getString()};
        Component[] filterTips = new Component[]{Component.m_237115_((String)"cinebloco.settings.retro_none_desc"), Component.m_237115_((String)"cinebloco.settings.retro_vhs_desc"), Component.m_237115_((String)"cinebloco.settings.retro_old_desc")};
        this.segmented(g, "retro", filters, null, Math.min(this.draft.retroFilter.ordinal(), filters.length - 1), i -> {
            this.draft.retroFilter = rf[Math.min(i, rf.length - 1)];
            this.changed();
        }, filterTips, null, edit);
        this.slider(g, "view", Component.m_237115_((String)"cinebloco.gui.view_distance").getString(), UiTheme.Icon.EYE, 16.0, 128.0, 4.0, this.draft.renderDistance, v -> Math.round(v) + " " + Component.m_237115_((String)"cinebloco.gui.blocks").getString(), v -> {
            this.draft.renderDistance = (int)Math.round(v);
        }, edit, Math.min(hw, 170.0f), null);
        this.toggle(g, "smooth", Component.m_237115_((String)"cinebloco.gui.smooth").getString(), this.draft.smooth, () -> {
            this.draft.smooth = !this.draft.smooth;
        }, edit);
        this.iconToggles(g, "flip", new UiTheme.Icon[]{UiTheme.Icon.FLIP_H, UiTheme.Icon.FLIP_V}, new boolean[]{this.draft.flipX, this.draft.flipY}, new Runnable[]{() -> {
            this.draft.flipX = !this.draft.flipX;
        }, () -> {
            this.draft.flipY = !this.draft.flipY;
        }}, new Component[]{Component.m_237115_((String)"cinebloco.gui.flip_x"), Component.m_237115_((String)"cinebloco.gui.flip_y")}, edit);
        if (this.type == ScreenType.QUADRO) {
            this.toggle(g, "frame", Component.m_237115_((String)"cinebloco.gui.frame").getString(), this.draft.showFrame, () -> {
                this.draft.showFrame = !this.draft.showFrame;
            }, edit);
            this.toggle(g, "both", Component.m_237115_((String)"cinebloco.gui.both_sides").getString(), this.draft.bothSides, () -> {
                this.draft.bothSides = !this.draft.bothSides;
            }, edit);
        }
    }

    private void drawSom(GuiGraphics g) {
        boolean edit = this.canEdit;
        float hw = this.half();
        if (this.type == ScreenType.CAIXA_SOM) {
            this.segmented(g, "posicao", new String[]{Component.m_237115_((String)"cinebloco.settings.posicao_em_pe").getString(), Component.m_237115_((String)"cinebloco.settings.posicao_deitada").getString(), Component.m_237115_((String)"cinebloco.settings.posicao_costas").getString()}, null, ScreenBlock.Caixa.posicaoDe(this.be.m_58900_()), i -> this.control(ControlAction.POSICAO, i), new Component[]{Component.m_237115_((String)"cinebloco.settings.posicao_em_pe_tip"), Component.m_237115_((String)"cinebloco.settings.posicao_deitada_tip"), Component.m_237115_((String)"cinebloco.settings.posicao_costas_tip")}, null, edit);
            this.flowBreak();
        }
        this.slider(g, "vol", Component.m_237115_((String)"cinebloco.gui.volume").getString(), UiTheme.Icon.VOL_HIGH, 0.0, 100.0, 1.0, this.draft.volume * 100.0f, v -> Math.round(v) + "%", v -> {
            this.draft.volume = v.floatValue() / 100.0f;
        }, edit, hw, (Component)Component.m_237115_((String)"cinebloco.settings.jukebox_tip"));
        this.iconToggles(g, "mute", new UiTheme.Icon[]{UiTheme.Icon.MUTE}, new boolean[]{this.draft.muted}, new Runnable[]{() -> {
            this.draft.muted = !this.draft.muted;
        }}, new Component[]{Component.m_237115_((String)"cinebloco.gui.mute")}, edit);
        this.flowBreak();
        SoundZone z = this.draft.zone;
        this.segmented(g, "zone", new String[]{Component.m_237115_((String)"cinebloco.zone.mode_range").getString(), Component.m_237115_((String)"cinebloco.zone.mode_area").getString()}, new UiTheme.Icon[]{UiTheme.Icon.RANGE, UiTheme.Icon.Z_BOX}, z.custom ? 1 : 0, i -> {
            if (i == 1 && SettingsScreen.pristineZone(z)) {
                z.shape = SoundZone.Shape.CAIXA;
                z.sx = 12.0f;
                z.sy = 6.0f;
                z.sz = 12.0f;
                z.cx = 0.0f;
                z.cy = 2.5f;
                z.cz = 0.0f;
                z.hardness = 0.75f;
            }
            z.custom = i == 1;
            this.changed();
        }, new Component[]{Component.m_237115_((String)"cinebloco.zone.mode_range_tip"), Component.m_237115_((String)"cinebloco.zone.mode_area_tip")}, null, edit);
        if (!z.custom) {
            this.slider(g, "range", Component.m_237115_((String)"cinebloco.settings.range_label").getString(), UiTheme.Icon.RANGE, 2.0, 96.0, 1.0, this.draft.audioRange, v -> Component.m_237110_((String)"cinebloco.settings.range_value", (Object[])new Object[]{Math.round(v)}).getString(), v -> {
                this.draft.audioRange = (int)Math.round(v);
            }, edit, hw, null);
        } else {
            this.label(g, SettingsScreen.zoneSummary(z), -920587, (Component)Component.m_237115_((String)"cinebloco.zone.mode_area_tip"));
        }
        this.button(g, "zone_edit", UiTheme.Icon.SOUND_AREA, (Component)Component.m_237115_((String)"cinebloco.settings.zone_edit"), true, this::openZoneEditor, true, (Component)Component.m_237115_((String)"cinebloco.settings.zone_edit_tip"));
        this.flowBreak();
        String[] modes = new String[]{Component.m_237115_((String)"cinebloco.audio.espacial").getString(), Component.m_237115_((String)"cinebloco.audio.estereo").getString()};
        Component[] tips = new Component[]{Component.m_237115_((String)"cinebloco.settings.spatial_desc"), Component.m_237115_((String)"cinebloco.settings.stereo_desc")};
        this.segmented(g, "amode", modes, null, this.draft.audioMode.ordinal(), i -> {
            this.draft.audioMode = AudioMode.byIndex(i);
            this.changed();
        }, tips, null, edit);
    }

    private void zoneButton(GuiGraphics g) {
        this.button(g, "zone_area", UiTheme.Icon.SOUND_AREA, (Component)Component.m_237115_((String)"cinebloco.zone.title"), true, this::openZoneEditor, true, (Component)Component.m_237115_((String)"cinebloco.settings.zone_edit_tip"));
    }

    private void zoneCard(GuiGraphics g, float x, float y, float w, float h) {
        boolean hv = (float)this.mouseX >= x && (float)this.mouseX < x + w && (float)this.mouseY >= y && (float)this.mouseY < y + h;
        float a = this.hover("zone_card").to(hv ? 1.0f : 0.0f);
        int acc = UiTheme.accent;
        Draw.round(g, x, y, w, h, 10.0f, Draw.alpha(acc, 0.3f + 0.12f * a), Draw.alpha(acc, 0.14f + 0.1f * a));
        Draw.outline(g, x, y, w, h, 10.0f, 1.0f, Draw.alpha(acc, 0.55f + 0.35f * a));
        float ic = Math.min(24.0f, h - 14.0f);
        float icx = x + 10.0f + ic / 2.0f + 2.0f;
        float icy = y + h / 2.0f;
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
        String title = Component.m_237115_((String)"cinebloco.zone.title").getString();
        g.m_280056_(this.f_96547_, Draw.ellipsize(this.f_96547_, title, (int)tw), (int)tx, (int)(icy - 9.0f), -1, false);
        String sum = this.draft.zone.custom ? SettingsScreen.zoneSummary(this.draft.zone) : Component.m_237110_((String)"cinebloco.zone.short_range", (Object[])new Object[]{this.draft.audioRange}).getString();
        Draw.text(g, this.f_96547_, Draw.ellipsize(this.f_96547_, sum, (int)(tw / 0.75f)), tx, icy + 3.0f, Draw.mix(-6051406, -920587, 0.35f), 0.75f, false);
        this.zone("zone_card", x, y, w, h, this::openZoneEditor, (Component)Component.m_237115_((String)"cinebloco.settings.zone_edit_tip"), true);
    }

    public boolean autotestSoundCenter() {
        if (this.soundBtn == null) {
            return false;
        }
        this.soundPress = true;
        this.soundPressX = this.soundBtn[0];
        this.soundPressY = this.soundBtn[1];
        return this.m_6348_(this.soundBtn[0], this.soundBtn[1], 0);
    }

    private static boolean pristineZone(SoundZone z) {
        SoundZone d = new SoundZone();
        d.custom = z.custom;
        return d.sameAs(z);
    }

    private static String zoneSummary(SoundZone z) {
        String shape = Component.m_237115_((String)("cinebloco.zone.shape." + z.shape.name().toLowerCase(Locale.ROOT))).getString();
        String size = switch (z.shape) {
            default -> throw new IncompatibleClassChangeError();
            case SoundZone.Shape.CAIXA -> SettingsScreen.num(z.sx, 1) + " \u00d7 " + SettingsScreen.num(z.sy, 1) + " \u00d7 " + SettingsScreen.num(z.sz, 1);
            case SoundZone.Shape.CILINDRO -> "\u2300 " + SettingsScreen.num(Math.max(z.sx, z.sz), 1) + " \u00d7 " + SettingsScreen.num(z.sy, 1);
            case SoundZone.Shape.ESFERA -> "\u2300 " + SettingsScreen.num(Math.max(Math.max(z.sx, z.sy), z.sz), 1);
        };
        return Component.m_237110_((String)"cinebloco.zone.summary", (Object[])new Object[]{shape, size.replace(",0", "").replace(".0", ""), Math.round(z.hardness * 100.0f)}).getString();
    }

    private void drawAcesso(GuiGraphics g) {
        Object owner;
        Object object = owner = this.be.access().ownerName.isEmpty() ? "\u2014" : this.be.access().ownerName;
        if (this.be.access().isOwner(this.me)) {
            owner = (String)owner + " " + Component.m_237115_((String)"cinebloco.settings.you").getString();
        }
        this.label(g, Component.m_237110_((String)"cinebloco.gui.owner", (Object[])new Object[]{owner}).getString(), -920587, null);
        String[] modes = new String[]{Component.m_237115_((String)"cinebloco.access.publico").getString(), Component.m_237115_((String)"cinebloco.access.so_controle").getString(), Component.m_237115_((String)"cinebloco.access.privado").getString()};
        Component[] tips = new Component[]{Component.m_237115_((String)"cinebloco.access.hint.publico"), Component.m_237115_((String)"cinebloco.access.hint.so_controle"), Component.m_237115_((String)"cinebloco.access.hint.privado")};
        this.segmented(g, "acc", modes, null, this.be.access().mode.ordinal(), i -> CBNetwork.sendToServer(C2SAccessEdit.setMode(this.be.m_58899_(), AccessMode.byIndex(i))), tips, null, this.canManage);
        this.flowBreak();
        this.label(g, Component.m_237115_((String)"cinebloco.settings.trusted_card").getString() + ":", -6051406, (Component)Component.m_237115_((String)"cinebloco.settings.trusted_desc"));
        ArrayList<Map.Entry<UUID, String>> trusted = new ArrayList<Map.Entry<UUID, String>>(this.be.access().trusted.entrySet());
        if (trusted.isEmpty()) {
            this.label(g, Component.m_237115_((String)"cinebloco.gui.trusted_none").getString(), -10196107, null);
        }
        for (int i2 = 0; i2 < trusted.size(); ++i2) {
            Map.Entry e = (Map.Entry)trusted.get(i2);
            String name = (String)e.getValue();
            float w = this.f_96547_.m_92895_(name) + 26;
            float[] p = this.place(w);
            Draw.round(g, p[0], p[1], w, 16.0f, 8.0f, -14802134);
            this.text(g, name, p[0] + 8.0f, p[1] + 4.0f, -920587);
            UUID id = (UUID)e.getKey();
            this.iconButton(g, "untrust_" + i2, p[0] + w - 16.0f, p[1] + 1.0f, 14.0f, 14.0f, UiTheme.Icon.CLOSE, 8.0f, () -> CBNetwork.sendToServer(C2SAccessEdit.remove(this.be.m_58899_(), id)), (Component)Component.m_237115_((String)"cinebloco.gui.remove"), this.canManage, false);
        }
        this.input(g, this.trustField, 130.0f, this.canManage);
        this.button(g, "trust_add", UiTheme.Icon.PLUS, (Component)Component.m_237115_((String)"cinebloco.gui.add"), true, this::addTrusted, this.canManage && !this.trustField.m_94155_().isBlank(), null);
    }

    private void addTrusted() {
        String name = this.trustField.m_94155_().strip();
        if (name.isEmpty()) {
            return;
        }
        CBNetwork.sendToServer(C2SAccessEdit.add(this.be.m_58899_(), name));
        this.trustField.m_94144_("");
    }

    private void drawCanal(GuiGraphics g) {
        boolean zapOk;
        Channel cur = this.channel();
        boolean tuned = !this.be.channelId().isEmpty();
        boolean bl = zapOk = tuned ? this.canControl : this.canEdit;
        String head = cur != null ? Component.m_237110_((String)"cinebloco.gui.channel.tuned", (Object[])new Object[]{cur.name}).getString() : (tuned ? Component.m_237115_((String)"cinebloco.gui.source.channel_missing").getString() : Component.m_237115_((String)"cinebloco.settings.off_channel").getString());
        this.label(g, Draw.ellipsize(this.f_96547_, head, (int)Math.max(80.0f, Math.min(this.fx1 - this.fx0 - 160.0f, 260.0f))), cur != null ? -920587 : -6051406, null);
        float[] p = this.place(38.0f);
        this.iconButton(g, "zap_prev", p[0], p[1] - 1.0f, 18.0f, 18.0f, UiTheme.Icon.PREV, 11.0f, () -> CBNetwork.sendToServer(C2SChannelOp.zap(this.be.m_58899_(), -1)), (Component)Component.m_237115_((String)"cinebloco.gui.zap_prev"), zapOk, false);
        this.iconButton(g, "zap_next", p[0] + 20.0f, p[1] - 1.0f, 18.0f, 18.0f, UiTheme.Icon.NEXT, 11.0f, () -> CBNetwork.sendToServer(C2SChannelOp.zap(this.be.m_58899_(), 1)), (Component)Component.m_237115_((String)"cinebloco.gui.zap_next"), zapOk, false);
        if (tuned) {
            this.button(g, "leave", UiTheme.Icon.CLOSE, (Component)Component.m_237115_((String)"cinebloco.gui.leave_channel"), false, () -> CBNetwork.sendToServer(C2SChannelOp.untune(this.be.m_58899_())), this.canEdit, null);
        }
        this.flowBreak();
        ArrayList<Channel> list = new ArrayList<Channel>(ClientChannels.all());
        if (list.isEmpty()) {
            this.label(g, Draw.ellipsize(this.f_96547_, Component.m_237115_((String)"cinebloco.gui.channel.list_empty").getString(), (int)(this.fx1 - this.fx0)), -10196107, null);
        }
        for (Channel c : list) {
            boolean on = c.id.equals(this.be.channelId());
            String id = c.id;
            String label = Draw.ellipsize(this.f_96547_, c.name, 110) + "  " + Component.m_237110_((String)"cinebloco.gui.channel.items", (Object[])new Object[]{c.program.size()}).getString();
            this.chip(g, "ch_" + c.id, label, on, () -> {
                if (!on) {
                    CBNetwork.sendToServer(C2SChannelOp.tune(this.be.m_58899_(), id));
                }
            }, this.canEdit);
        }
        if (list.isEmpty()) {
            this.flowBreak();
        }
        this.input(g, this.channelField, 130.0f, this.canEdit);
        this.button(g, "ch_create", UiTheme.Icon.PLUS, (Component)Component.m_237115_((String)"cinebloco.gui.channel.create"), true, this::createChannel, this.canEdit && !this.channelField.m_94155_().isBlank(), null);
        if (cur != null) {
            boolean manage = this.canManageChannel(cur);
            String[] modes = new String[]{Component.m_237115_((String)"cinebloco.access.publico").getString(), Component.m_237115_((String)"cinebloco.access.so_controle").getString(), Component.m_237115_((String)"cinebloco.access.privado").getString()};
            this.segmented(g, "chmode", modes, null, cur.mode.ordinal(), i -> CBNetwork.sendToServer(C2SChannelOp.setMode(this.be.m_58899_(), cur.id, AccessMode.byIndex(i))), null, null, manage);
            boolean armed = System.currentTimeMillis() < this.deleteArmedUntil;
            this.button(g, "ch_delete", UiTheme.Icon.TRASH, (Component)Component.m_237115_((String)"cinebloco.gui.channel.delete"), armed, () -> {
                if (System.currentTimeMillis() < this.deleteArmedUntil) {
                    this.deleteArmedUntil = 0L;
                    CBNetwork.sendToServer(C2SChannelOp.delete(this.be.m_58899_(), cur.id));
                } else {
                    this.deleteArmedUntil = System.currentTimeMillis() + 3000L;
                    this.showFeedback(false, (Component)Component.m_237115_((String)"cinebloco.settings.delete_confirm"));
                }
            }, manage, null);
        }
    }

    private void createChannel() {
        String name = this.channelField.m_94155_().strip();
        if (name.isEmpty()) {
            return;
        }
        CBNetwork.sendToServer(C2SChannelOp.create(this.be.m_58899_(), name));
        this.channelField.m_94144_("");
    }

    private void drawToast(GuiGraphics g) {
        if (this.toast == null) {
            return;
        }
        long since = System.currentTimeMillis() - this.toastAt;
        if (since > 3000L) {
            this.toast = null;
            return;
        }
        float out = since > 2600L ? 1.0f - (float)(since - 2600L) / 400.0f : 1.0f;
        String s = this.toast.getString();
        int tw = this.f_96547_.m_92895_(s) + 30;
        float x = (float)(this.f_96543_ - tw) / 2.0f;
        float y = 12.0f;
        Draw.round(g, x, y, tw, 18.0f, 9.0f, Draw.alpha(-233103579, out));
        UiTheme.icon(g, this.toastOk ? UiTheme.Icon.CHECK : UiTheme.Icon.WARNING, x + 6.0f, y + 3.0f, 12.0f, Draw.alpha(this.toastOk ? -12723068 : -19129, out));
        g.m_280056_(this.f_96547_, s, (int)x + 22, (int)y + 5, Draw.alpha(-920587, out), false);
    }

    @Override
    protected String denyKey(String id) {
        if (id.equals("seg_ratio_" + RATIOS.length)) {
            return "cinebloco.settings.no_media";
        }
        if (id.startsWith("seg_acc_") || id.startsWith("untrust_")) {
            return "cinebloco.gui.no_manage";
        }
        if (id.startsWith("seg_chmode_")) {
            return "cinebloco.settings.no_channel_manage";
        }
        if (id.startsWith("zap_") || id.startsWith("mp_")) {
            return "cinebloco.gui.no_control";
        }
        return "cinebloco.gui.no_edit";
    }

    private static float round16(float v) {
        return (float)Math.round(v * 16.0f) / 16.0f;
    }

    private void setSize(float w, float h) {
        this.draft.width = SettingsScreen.round16(Mth.m_14036_((float)w, (float)0.25f, (float)32.0f));
        this.draft.height = SettingsScreen.round16(Mth.m_14036_((float)h, (float)0.25f, (float)32.0f));
        this.changed();
    }

    private void nudge(String field, int dir) {
        boolean fine = SettingsScreen.m_96638_();
        float step = fine ? 0.0625f : 0.25f;
        switch (field) {
            case "w": {
                float w = this.draft.width + (float)dir * step;
                this.setSize(w, this.lockRatio ? w / this.ratio : this.draft.height);
                break;
            }
            case "h": {
                float h = this.draft.height + (float)dir * step;
                this.setSize(this.lockRatio ? h * this.ratio : this.draft.width, h);
                break;
            }
            case "x": {
                this.draft.offsetX = SettingsScreen.round16(Mth.m_14036_((float)(this.draft.offsetX + (float)dir * step), (float)-32.0f, (float)32.0f));
                this.changed();
                break;
            }
            case "y": {
                this.draft.offsetY = SettingsScreen.round16(Mth.m_14036_((float)(this.draft.offsetY + (float)dir * step), (float)-32.0f, (float)32.0f));
                this.changed();
                break;
            }
            case "d": {
                this.draft.projectionDistance = Mth.m_14036_((float)(this.draft.projectionDistance + (float)dir * (fine ? 0.1f : 0.5f)), (float)0.1f, (float)32.0f);
                this.draft.autoFoco = false;
                this.changed();
                break;
            }
            case "r": {
                this.draft.rotation = Mth.m_14177_((float)(this.draft.rotation + (float)(dir * (fine ? 1 : 5))));
                this.changed();
                break;
            }
        }
    }

    public boolean m_6375_(double mx, double my, int button) {
        CbScreen.Zone z = this.zoneAt(mx, my);
        if (z == null) {
            this.unfocusFields(Double.NaN, Double.NaN);
            if (!this.gizmoOn()) {
                this.m_7379_();
                return true;
            }
            if (button == 1) {
                this.startLook();
                return true;
            }
            if (button == 0) {
                if (this.soundBtn != null && Math.hypot(mx - (double)this.soundBtn[0], my - (double)this.soundBtn[1]) <= (double)(this.soundBtn[2] + 3.0f)) {
                    this.soundPress = true;
                    this.soundPressX = mx;
                    this.soundPressY = my;
                    return true;
                }
                if (this.gizmo.visible()) {
                    ScreenGizmo.Part p = this.gizmo.hit(mx, my);
                    if (p != ScreenGizmo.Part.NONE && this.gizmo.begin(p, mx, my)) {
                        this.gizmoDrag = true;
                        this.gesture("gizmo:" + p, true);
                    }
                } else {
                    this.gesture("drag", true);
                    this.dragging = true;
                    this.dragMoved = false;
                    this.dragX = mx;
                    this.dragY = my;
                    this.startA = this.moveMode ? this.draft.offsetX : this.draft.width;
                    float f = this.startB = this.moveMode ? this.draft.offsetY : this.draft.height;
                    if (!this.moveMode && this.lockRatio) {
                        this.ratio = SettingsScreen.ratioOf(this.draft);
                    }
                }
            }
            return true;
        }
        this.unfocusFields(mx, my);
        if (button != 0 || z.id().equals("dock") || z.id().equals("mini")) {
            return super.m_6375_(mx, my, button);
        }
        if (!z.enabled()) {
            return true;
        }
        if (z.id().startsWith("sl:")) {
            String id = z.id().substring(3);
            SliderDef d = this.sliders.get(id);
            if (d != null) {
                this.gesture(z.id(), true);
                this.dragSlider = id;
                this.applySlider(d, mx);
            }
            return true;
        }
        this.click();
        this.gesture(z.id(), false);
        z.action().run();
        if (z.id().startsWith("step:")) {
            this.held = z.action();
            this.heldSince = System.currentTimeMillis();
        }
        return true;
    }

    private void unfocusFields(double mx, double my) {
        for (EditBox f : new EditBox[]{this.channelField, this.trustField}) {
            boolean in;
            boolean bl = in = f.f_93624_ && mx >= (double)(f.m_252754_() - 8) && mx < (double)(f.m_252754_() + f.m_5711_() + 8) && my >= (double)(f.m_252907_() - 4) && my < (double)(f.m_252907_() + 12);
            if (in) {
                this.m_7522_((GuiEventListener)f);
                f.m_93692_(true);
                continue;
            }
            if (!f.m_93696_()) continue;
            f.m_93692_(false);
            if (this.m_7222_() != f) continue;
            this.m_7522_(null);
        }
    }

    public boolean m_7979_(double mx, double my, int button, double dx, double dy) {
        if (this.olhando) {
            SettingsScreen.girar(dx, dy);
            return true;
        }
        if (this.soundPress) {
            if (Math.hypot(mx - this.soundPressX, my - this.soundPressY) < 4.0) {
                return true;
            }
            this.soundPress = false;
            if (this.gizmo.begin(ScreenGizmo.Part.MOVE, this.soundPressX, this.soundPressY)) {
                this.gizmoDrag = true;
                this.gesture("gizmo:" + ScreenGizmo.Part.MOVE, true);
            }
        }
        if (this.gizmoDrag) {
            if (this.gizmo.drag(mx, my, this.draft, this.lockRatio, SettingsScreen.m_96638_(), SettingsScreen.m_96639_())) {
                this.changed();
            }
            return true;
        }
        if (this.dragging) {
            double px = mx - this.dragX;
            double py = my - this.dragY;
            if (!this.dragMoved && Math.abs(px) + Math.abs(py) < 3.0) {
                return true;
            }
            this.dragMoved = true;
            double k = SettingsScreen.m_96638_() ? 0.006 : 0.03;
            double ddx = px * k;
            double ddy = py * k;
            if (!this.moveMode) {
                if (this.lockRatio) {
                    double d = Math.abs(ddx) >= Math.abs(ddy) ? ddx : -ddy * (double)this.ratio;
                    float w = (float)((double)this.startA + d);
                    this.setSize(w, w / this.ratio);
                } else {
                    this.setSize((float)((double)this.startA + ddx), (float)((double)this.startB - ddy));
                }
            } else {
                float sx = this.type.projects() ? 1.0f : -1.0f;
                this.draft.offsetX = SettingsScreen.round16((float)Mth.m_14008_((double)((double)this.startA + (double)sx * ddx), (double)-32.0, (double)32.0));
                this.draft.offsetY = SettingsScreen.round16((float)Mth.m_14008_((double)((double)this.startB - ddy), (double)-32.0, (double)32.0));
                this.changed();
            }
            return true;
        }
        if (this.dragSlider != null) {
            SliderDef d = this.sliders.get(this.dragSlider);
            if (d != null) {
                this.applySlider(d, mx);
            }
            return true;
        }
        return super.m_7979_(mx, my, button, dx, dy);
    }

    public boolean m_6348_(double mx, double my, int button) {
        if (button == 1 && this.olhando) {
            this.stopLook();
            return true;
        }
        this.held = null;
        if (this.soundPress) {
            this.soundPress = false;
            this.click();
            this.openZoneEditor();
            return true;
        }
        if (this.gizmoDrag) {
            this.endGizmoDrag();
            return true;
        }
        if (this.dragging) {
            this.dragging = false;
            this.ratio = SettingsScreen.ratioOf(this.draft);
            return true;
        }
        if (this.dragSlider != null) {
            this.dragSlider = null;
            return true;
        }
        return super.m_6348_(mx, my, button);
    }

    public boolean m_6050_(double mx, double my, double delta) {
        CbScreen.Zone z = this.zoneAt(mx, my);
        this.gesture("scroll:" + (z == null ? "mundo" : z.id()), false);
        if (z != null && (z.id().equals("mini") || z.id().startsWith("mp_"))) {
            this.miniVolume(delta);
            return true;
        }
        if (z != null && z.id().startsWith("sl:") && z.enabled()) {
            SliderDef d = this.sliders.get(z.id().substring(3));
            if (d != null) {
                d.set().accept(Mth.m_14008_((double)(d.value() + Math.signum(delta) * d.step()), (double)d.min(), (double)d.max()));
                this.changed();
            }
            return true;
        }
        if (z == null && this.gizmoOn() && !this.gizmoDrag) {
            if (!this.moveMode) {
                float f = (float)Math.pow(SettingsScreen.m_96638_() ? 1.02 : 1.08, delta);
                this.setSize(this.draft.width * f, this.draft.height * f);
            } else if (this.type.projects() && !SettingsScreen.m_96638_()) {
                this.nudge("d", delta > 0.0 ? 1 : -1);
            } else {
                this.nudge("r", delta > 0.0 ? 1 : -1);
            }
        }
        return true;
    }

    public boolean m_7933_(int key, int scan, int mods) {
        boolean typing;
        boolean bl = typing = this.channelField.m_93696_() || this.trustField.m_93696_();
        if (key == 256) {
            if (typing) {
                this.channelField.m_93692_(false);
                this.trustField.m_93692_(false);
                this.m_7522_(null);
                return true;
            }
            this.m_7379_();
            return true;
        }
        if (key == 257 || key == 335) {
            if (this.channelField.m_93696_()) {
                this.createChannel();
            } else if (this.trustField.m_93696_()) {
                this.addTrusted();
            } else {
                this.m_7379_();
            }
            return true;
        }
        if (typing) {
            return super.m_7933_(key, scan, mods);
        }
        if (SettingsScreen.m_96637_() && !SettingsScreen.m_96639_() && (key == 90 || key == 89)) {
            if (key == 90 && !SettingsScreen.m_96638_()) {
                this.undoStep();
            } else {
                this.redoStep();
            }
            return true;
        }
        if (key == 258) {
            List<Tab> tabs = this.tabs();
            this.endGizmoDrag();
            this.tab = tabs.get(Math.floorMod(tabs.indexOf((Object)this.tab) + (SettingsScreen.m_96638_() ? -1 : 1), tabs.size()));
            return true;
        }
        if (this.gizmoOn() && !this.gizmoDrag) {
            boolean front;
            boolean bl2 = front = !this.type.projects();
            if (key >= 262 && key <= 265) {
                this.gesture("seta:" + key, false);
            }
            switch (key) {
                case 263: {
                    this.nudge(this.moveMode ? "x" : "w", this.moveMode && front ? 1 : -1);
                    break;
                }
                case 262: {
                    this.nudge(this.moveMode ? "x" : "w", this.moveMode && front ? -1 : 1);
                    break;
                }
                case 265: {
                    this.nudge(this.moveMode ? "y" : "h", 1);
                    break;
                }
                case 264: {
                    this.nudge(this.moveMode ? "y" : "h", -1);
                    break;
                }
                default: {
                    return super.m_7933_(key, scan, mods);
                }
            }
            return true;
        }
        return super.m_7933_(key, scan, mods);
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

    private boolean typing() {
        return this.channelField != null && this.channelField.m_93696_() || this.trustField != null && this.trustField.m_93696_();
    }

    public static void andar(Input in) {
        TvTamanhoScreen t;
        SettingsScreen s;
        boolean pode;
        Minecraft mc = Minecraft.m_91087_();
        Screen screen = mc.f_91080_;
        boolean bl = pode = screen instanceof SettingsScreen && (s = (SettingsScreen)screen).gizmoOn() && !s.gizmoDrag && !s.typing() || (screen = mc.f_91080_) instanceof TvTamanhoScreen && (t = (TvTamanhoScreen)screen).deixaAndar();
        if (!pode || !mc.m_91302_()) {
            return;
        }
        Options o = mc.f_91066_;
        in.f_108568_ = SettingsScreen.tecla(o.f_92085_);
        in.f_108569_ = SettingsScreen.tecla(o.f_92087_);
        in.f_108570_ = SettingsScreen.tecla(o.f_92086_);
        in.f_108571_ = SettingsScreen.tecla(o.f_92088_);
        float f = in.f_108568_ == in.f_108569_ ? 0.0f : (in.f_108567_ = in.f_108568_ ? 1.0f : -1.0f);
        in.f_108566_ = in.f_108570_ == in.f_108571_ ? 0.0f : (in.f_108570_ ? 1.0f : -1.0f);
    }

    private static boolean tecla(KeyMapping k) {
        InputConstants.Key key = k.getKey();
        int v = key.m_84873_();
        if (key.m_84868_() != InputConstants.Type.KEYSYM || v < 0 || v >= 262 && v <= 265) {
            return false;
        }
        return InputConstants.m_84830_((long)Minecraft.m_91087_().m_91268_().m_85439_(), (int)v);
    }

    private void drawCameraKeys(GuiGraphics g, float alpha) {
        if (!this.gizmoOn() || this.gizmoDrag || alpha < 0.05f) {
            return;
        }
        String botao = Component.m_237115_((String)"cinebloco.zone.key_right").getString();
        String olhar = Component.m_237115_((String)"cinebloco.settings.k_look").getString();
        String andar = Component.m_237115_((String)"cinebloco.settings.k_walk").getString();
        String[] wasd = new String[]{"W", "A", "S", "D"};
        float w = 7.0f + this.capW(botao) + 4.0f + this.tinyW(olhar) + 12.0f + 7.0f;
        for (String c : wasd) {
            w += this.capW(c) + 2.0f;
        }
        float h = 17.0f;
        float x = this.dockX + this.dockW - (w += 2.0f + this.tinyW(andar));
        float y = this.dockY - 6.0f - h;
        if (x < this.miniRight + 8.0f) {
            return;
        }
        Draw.round(g, x, y, w, h, 8.0f, Draw.alpha(-1207037933, alpha));
        float lx = x + 7.0f;
        float ly = y + 3.5f;
        lx += this.keycap(g, lx, ly, botao, alpha) + 4.0f;
        this.tiny(g, olhar, lx, ly + 2.5f, Draw.alpha(-6051406, alpha));
        lx += this.tinyW(olhar) + 12.0f;
        for (String c : wasd) {
            lx += this.keycap(g, lx, ly, c, alpha) + 2.0f;
        }
        this.tiny(g, andar, lx + 2.0f, ly + 2.5f, Draw.alpha(-6051406, alpha));
    }

    private float keycap(GuiGraphics g, float x, float y, String s, float alpha) {
        float w = this.capW(s);
        Draw.round(g, x, y + 1.0f, w, 10.5f, 3.0f, Draw.alpha(-16447993, alpha));
        Draw.round(g, x, y, w, 10.0f, 3.0f, Draw.alpha(-14276047, alpha));
        Draw.outline(g, x, y, w, 10.0f, 3.0f, 1.0f, Draw.alpha(0x22FFFFFF, alpha));
        this.tiny(g, s, x + (w - this.tinyW(s)) / 2.0f, y + 2.3f, Draw.alpha(-920587, alpha));
        return w;
    }

    private float capW(String s) {
        return Math.max(11.0f, this.tinyW(s) + 7.0f);
    }

    private void tiny(GuiGraphics g, String s, float x, float y, int color) {
        Draw.text(g, this.f_96547_, s, x, y, color, 0.75f, false);
    }

    private float tinyW(String s) {
        return (float)this.f_96547_.m_92895_(s) * 0.75f;
    }

    private static String num(double v, int decimals) {
        String s = String.format(Locale.ROOT, "%." + decimals + "f", v);
        return Minecraft.m_91087_().f_91066_.f_92075_.startsWith("pt") ? s.replace('.', ',') : s;
    }

    static enum Tab {
        TAMANHO,
        IMAGEM,
        SOM,
        ACESSO,
        CANAL;

    }

    private record SliderDef(float x0, float x1, double min, double max, double step, double value, Consumer<Double> set) {
    }
}

