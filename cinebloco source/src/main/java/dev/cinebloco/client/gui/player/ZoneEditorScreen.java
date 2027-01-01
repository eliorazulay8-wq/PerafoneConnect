/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.mojang.blaze3d.platform.InputConstants
 *  com.mojang.blaze3d.platform.InputConstants$Key
 *  com.mojang.blaze3d.platform.InputConstants$Type
 *  javax.annotation.Nullable
 *  net.minecraft.client.KeyMapping
 *  net.minecraft.client.Minecraft
 *  net.minecraft.client.Options
 *  net.minecraft.client.gui.GuiGraphics
 *  net.minecraft.client.gui.screens.Screen
 *  net.minecraft.client.multiplayer.ClientLevel
 *  net.minecraft.core.BlockPos
 *  net.minecraft.core.BlockPos$MutableBlockPos
 *  net.minecraft.core.Direction
 *  net.minecraft.core.Direction$Axis
 *  net.minecraft.core.Vec3i
 *  net.minecraft.core.particles.ParticleOptions
 *  net.minecraft.core.particles.ParticleTypes
 *  net.minecraft.nbt.CompoundTag
 *  net.minecraft.network.chat.Component
 *  net.minecraft.network.chat.MutableComponent
 *  net.minecraft.util.Mth
 *  net.minecraft.util.RandomSource
 *  net.minecraft.world.level.BlockGetter
 *  net.minecraft.world.level.GameType
 *  net.minecraft.world.level.Level
 *  net.minecraft.world.level.block.entity.BlockEntity
 *  net.minecraft.world.phys.Vec3
 *  net.minecraft.world.phys.shapes.VoxelShape
 *  org.lwjgl.glfw.GLFW
 */
package dev.cinebloco.client.gui.player;

import com.mojang.blaze3d.platform.InputConstants;
import dev.cinebloco.block.ScreenBlockEntity;
import dev.cinebloco.client.gui.Anim;
import dev.cinebloco.client.gui.Cursors;
import dev.cinebloco.client.gui.Draw;
import dev.cinebloco.client.gui.UiTheme;
import dev.cinebloco.client.gui.player.CbScreen;
import dev.cinebloco.client.gui.player.ZoneCamera;
import dev.cinebloco.client.gui.player.ZoneGizmo;
import dev.cinebloco.client.media.MediaManager;
import dev.cinebloco.client.media.ScreenRuntime;
import dev.cinebloco.client.render.WorldProjector;
import dev.cinebloco.client.render.ZoneRenderer;
import dev.cinebloco.config.CBConfig;
import dev.cinebloco.net.C2SEditScreen;
import dev.cinebloco.net.CBNetwork;
import dev.cinebloco.screen.AccessMode;
import dev.cinebloco.screen.ScreenAccess;
import dev.cinebloco.screen.ScreenSettings;
import dev.cinebloco.screen.ScreenType;
import dev.cinebloco.screen.SoundZone;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.Iterator;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;
import java.util.function.BiConsumer;
import java.util.function.Consumer;
import java.util.function.DoubleConsumer;
import java.util.function.IntConsumer;
import java.util.function.Supplier;
import javax.annotation.Nullable;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Options;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Vec3i;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.lwjgl.glfw.GLFW;

public final class ZoneEditorScreen
extends CbScreen {
    private static final int HISTORY_MAX = 100;
    private static final long MERGE_MS = 700L;
    private static final int OTHER = -4932408;
    private static final double PICK_RADIUS = 48.0;
    private static final float M = 8.0f;
    private static final float PAD = 12.0f;
    private static final float GAP = 10.0f;
    private static final int PANEL_TOP = -233959405;
    private static final int PANEL_BOTTOM = -183825136;
    private static final int PANEL_LINE = 0x24FFFFFF;
    private static final int GLASS = -670167021;
    private static final int WELL = -16118769;
    private static final int WELL_LINE = 0x1FFFFFFF;
    private static final int FIELD = -15263201;
    private static final int FIELD_HI = -14605012;
    private static final int SECTION = -8551024;
    private static final int GROUND_TOP = -13878749;
    private static final int GROUND_BOTTOM = -15394031;
    private static final int GROUND_LINE = -9528754;
    private static final int SECTION_N = 64;
    private static final long RIPPLE_MS = 2600L;
    @Nullable
    private static Boolean keysPref;
    @Nullable
    private final BiConsumer<ScreenBlockEntity, ScreenSettings> onExit;
    private ScreenBlockEntity be;
    private ScreenRuntime rt;
    private boolean canEdit;
    private ScreenSettings draft;
    private ScreenSettings lastSeen;
    private ScreenSettings snapshot;
    private long saveAt;
    private long savedAt;
    private final ArrayDeque<ScreenSettings> undoSteps = new ArrayDeque();
    private final ArrayDeque<ScreenSettings> redoSteps = new ArrayDeque();
    @Nullable
    private ScreenSettings beforeGesture;
    private String stepId = "";
    private long stepAt;
    private final ZoneGizmo gizmo = new ZoneGizmo();
    private ZoneGizmo.Grab hoverGrab = ZoneGizmo.Grab.NONE;
    private ZoneGizmo.Grab tipGrab = ZoneGizmo.Grab.NONE;
    private static ZoneGizmo.Tool tool;
    private float level;
    private float notes;
    private long tipSince;
    private boolean gizmoDrag;
    private boolean looking;
    private boolean started;
    private boolean closing;
    private final Anim open = new Anim(9.0f, 0.0f);
    private float panelX;
    private float panelY;
    private float panelW;
    private float panelH;
    private float bodyTop;
    private float bodyBottom;
    private final Anim scrollAnim = new Anim(16.0f, 0.0f);
    private float scrollTarget;
    private float contentH;
    private float clipTop = Float.NEGATIVE_INFINITY;
    private float clipBottom = Float.POSITIVE_INFINITY;
    private Map<String, Grip> grips = new HashMap<String, Grip>();
    private Map<String, Grip> lastGrips = new HashMap<String, Grip>();
    private final Map<String, DoubleConsumer> wheels = new HashMap<String, DoubleConsumer>();
    private final Map<String, float[]> gripDirs = new HashMap<String, float[]>();
    @Nullable
    private Drag drag;
    @Nullable
    private String hoverId;
    @Nullable
    private Runnable held;
    private long heldSince;
    private ZoneGizmo.Part panelHot = ZoneGizmo.Part.NONE;
    @Nullable
    private Plan plan;
    @Nullable
    private Elev elev;
    private final Anim planScale = new Anim(10.0f);
    private final Anim planCx = new Anim(10.0f);
    private final Anim planCz = new Anim(10.0f);
    private final Anim planAngle = new Anim(12.0f);
    private final Anim elevScale = new Anim(10.0f);
    private final Anim elevMid = new Anim(10.0f);
    private float planAngleGoal;
    private float[] toolbarRect = new float[4];
    private float[] listenRect = new float[4];
    private float keysTop = Float.MAX_VALUE;
    private final List<ScreenBlockEntity> nearby = new ArrayList<ScreenBlockEntity>();
    private boolean devicesOpen;
    @Nullable
    private View view;
    private double groundY = Double.NaN;
    @Nullable
    private Vec3 groundFor;
    private long groundAt;
    private Hear hearNow = new Hear(0.0f, 2.0, 0.0, 0.0, 2);
    private final float[] spectrum = new float[16];
    private final float[] spectrumShown = new float[16];
    @Nullable
    private Component toast;
    private boolean toastOk;
    private long toastAt;
    private double forcedX = Double.NaN;
    private double forcedY;

    public ZoneEditorScreen(ScreenBlockEntity device, ScreenSettings start, boolean canEdit, @Nullable BiConsumer<ScreenBlockEntity, ScreenSettings> onExit) {
        super((Component)Component.m_237115_((String)"cinebloco.zone.title"));
        this.onExit = onExit;
        this.target(device, start, canEdit);
    }

    private void target(ScreenBlockEntity device, ScreenSettings start, boolean edit) {
        ScreenBlockEntity c;
        ScreenBlockEntity screenBlockEntity = c = device.controller() != null ? device.controller() : device;
        if (this.rt != null) {
            this.rt.preview = null;
        }
        this.be = c;
        this.rt = MediaManager.runtime(c);
        this.canEdit = edit;
        this.draft = (c == device ? start : c.settings()).copy();
        this.snapshot = this.draft.copy();
        this.lastSeen = c.settings();
        this.rt.preview = this.draft;
        this.undoSteps.clear();
        this.redoSteps.clear();
        this.beforeGesture = null;
        this.stepId = "";
        this.saveAt = 0L;
        this.groundFor = null;
        UiTheme.accent = c.type().line == ScreenType.Line.RETRO ? -19129 : -10777345;
    }

    public boolean m_7043_() {
        return false;
    }

    public void m_280273_(GuiGraphics g) {
    }

    private static String tr(String key, Object ... args) {
        return Component.m_237110_((String)key, (Object[])args).getString();
    }

    private Vec3 base() {
        return Vec3.m_82512_((Vec3i)this.be.m_58899_());
    }

    private Vec3 zoneCenter() {
        SoundZone z = this.draft.zone;
        return this.base().m_82520_((double)z.cx, (double)z.cy, (double)z.cz);
    }

    private Vec3 focusCenter() {
        return this.draft.zone.custom ? this.zoneCenter() : this.base();
    }

    private double focusRadius() {
        SoundZone z = this.draft.zone;
        return z.custom ? Math.max(1.0, z.reach() - (double)z.featherBlocks() * 0.7) : (double)Math.min(this.draft.audioRange, 10);
    }

    private static double maxRange() {
        return CBConfig.safe(CBConfig.MAX_AUDIO_RANGE, 96).intValue();
    }

    private static SoundZone rangeSphere(int range) {
        SoundZone z = new SoundZone();
        z.custom = true;
        z.shape = SoundZone.Shape.ESFERA;
        z.sy = z.sz = (float)range * 2.0f;
        z.sx = z.sz;
        z.hardness = 1.0f;
        return z;
    }

    private float guiW() {
        return this.f_96543_ > 0 ? (float)this.f_96543_ : (float)Minecraft.m_91087_().m_91268_().m_85445_();
    }

    private float guiH() {
        return this.f_96544_ > 0 ? (float)this.f_96544_ : (float)Minecraft.m_91087_().m_91268_().m_85446_();
    }

    private float panelWidth() {
        float w = Mth.m_14036_((float)(this.guiW() * 0.25f), (float)172.0f, (float)232.0f);
        if (this.guiW() - w - 24.0f < 200.0f) {
            w = Math.max(150.0f, this.guiW() - 200.0f - 24.0f);
        }
        return w;
    }

    private float[] viewport() {
        return new float[]{0.0f, 34.0f, this.guiW() - this.panelWidth() - 16.0f, this.guiH() - 26.0f};
    }

    private static double fov() {
        return Math.toRadians(Mth.m_14045_((int)((Integer)Minecraft.m_91087_().f_91066_.m_231837_().m_231551_()), (int)30, (int)110));
    }

    private float[] frame(Vec3 from, Vec3 target) {
        float[] r = ZoneCamera.lookAt(from, target);
        float[] vp = this.viewport();
        float w = this.guiW();
        float h = this.guiH();
        double tanV = Math.tan(ZoneEditorScreen.fov() / 2.0);
        double tanH = tanV * (double)w / (double)h;
        double fx = ((vp[0] + vp[2]) / 2.0f - w / 2.0f) / (w / 2.0f);
        double fy = ((vp[1] + vp[3]) / 2.0f - h / 2.0f) / (h / 2.0f);
        float yaw = r[0] + (float)Math.toDegrees(Math.atan(-fx * tanH));
        float pitch = r[1] + (float)Math.toDegrees(Math.atan(-fy * tanV));
        return new float[]{yaw, Mth.m_14036_((float)pitch, (float)-89.0f, (float)89.0f)};
    }

    private double fitDistance(double r) {
        float[] vp = this.viewport();
        double tanV = Math.tan(ZoneEditorScreen.fov() / 2.0);
        double tv = tanV * (double)(vp[3] - vp[1]) / (double)this.guiH();
        double th = tanV * (double)(vp[2] - vp[0]) / (double)this.guiH();
        double half = Math.atan(Math.max(0.05, Math.min(tv, th)));
        return r / Math.sin(half) * 1.04 + 1.0;
    }

    private Vec3 aerial(Vec3 center, double radius, Vec3 from) {
        Vec3 dir = new Vec3(from.f_82479_ - center.f_82479_, 0.0, from.f_82481_ - center.f_82481_);
        dir = dir.m_82556_() < 1.0E-4 ? new Vec3(0.0, 0.0, 1.0) : dir.m_82541_();
        double d = this.fitDistance(radius);
        return center.m_82549_(dir.m_82490_(d * 0.74)).m_82520_(0.0, d * 0.67 + 1.0, 0.0);
    }

    private static Vec3 look() {
        return Vec3.m_82498_((float)ZoneCamera.pitch(), (float)ZoneCamera.yaw());
    }

    private static float snap90(float yaw) {
        return (float)Math.round(yaw / 90.0f) * 90.0f;
    }

    protected void m_7856_() {
        this.rt.preview = this.draft;
        if (this.started) {
            return;
        }
        this.started = true;
        Minecraft mc = Minecraft.m_91087_();
        Vec3 c = this.focusCenter();
        Vec3 from = mc.f_91074_ != null ? mc.f_91074_.m_146892_() : c;
        Vec3 to = this.aerial(c, this.focusRadius(), from);
        float[] r = this.frame(to, c);
        ZoneCamera.start(to, r[0], r[1]);
        this.view = View.AEREA;
    }

    private void focus() {
        this.goView(View.AEREA);
    }

    private void goView(View v) {
        if (this.closing) {
            return;
        }
        this.view = v;
        SoundZone z = this.draft.zone;
        Vec3 c = this.focusCenter();
        switch (v) {
            case AEREA: {
                Vec3 to = this.aerial(c, this.focusRadius(), ZoneCamera.eye());
                float[] r = this.frame(to, c);
                ZoneCamera.flyTo(to, r[0], r[1], 600L, null);
                break;
            }
            case CIMA: {
                double rad = z.custom ? (double)Math.max(z.sx, z.sz) / 2.0 + (double)z.featherBlocks() * 0.5 + 1.0 : (double)(Math.min(this.draft.audioRange, 16) + 1);
                double top = z.custom ? (double)z.sy / 2.0 : 0.0;
                double d = this.fitDistance(rad) * 0.9 + top;
                float yaw = ZoneEditorScreen.snap90(ZoneCamera.yaw());
                double yr = Math.toRadians(yaw);
                float[] vp = this.viewport();
                float w = this.guiW();
                float h = this.guiH();
                double tanV = Math.tan(ZoneEditorScreen.fov() / 2.0);
                double tanH = tanV * (double)w / (double)h;
                double fx = ((vp[0] + vp[2]) / 2.0f - w / 2.0f) / (w / 2.0f);
                double fy = ((vp[1] + vp[3]) / 2.0f - h / 2.0f) / (h / 2.0f);
                double right = -fx * d * tanH;
                double fwd = fy * d * tanV;
                Vec3 to = c.m_82520_(0.0, d, 0.0).m_82520_(-Math.cos(yr) * right - Math.sin(yr) * fwd, 0.0, -Math.sin(yr) * right + Math.cos(yr) * fwd);
                ZoneCamera.flyTo(to, yaw, 89.9f, 650L, null);
                break;
            }
            case LADO: {
                double halfH;
                boolean alongX;
                float yaw = ZoneEditorScreen.snap90(ZoneCamera.yaw());
                double yr = Math.toRadians(yaw);
                Vec3 fwd = new Vec3(-Math.sin(yr), 0.0, Math.cos(yr));
                boolean bl = alongX = Math.abs(fwd.f_82479_) > 0.5;
                double halfW = z.custom ? (double)(alongX ? z.sz : z.sx) / 2.0 : (double)Math.min(this.draft.audioRange, 12);
                double d = halfH = z.custom ? (double)z.sy / 2.0 : (double)Math.min(this.draft.audioRange, 12);
                double near = z.custom ? (double)(alongX ? z.sx : z.sz) / 2.0 : 0.0;
                double d2 = this.fitDistance(Math.max(halfW, halfH) + (z.custom ? (double)z.featherBlocks() * 0.3 : 0.0)) * 0.85 + near;
                Vec3 to = c.m_82546_(fwd.m_82490_(d2));
                float[] r = this.frame(to, c);
                ZoneCamera.flyTo(to, r[0], r[1], 650L, null);
                break;
            }
            case DENTRO: {
                float[] fArray;
                Vec3 to;
                Vec3 src = this.base();
                if (z.custom) {
                    to = this.zoneCenter();
                } else {
                    Vec3 away = new Vec3(ZoneCamera.eye().f_82479_ - src.f_82479_, 0.0, ZoneCamera.eye().f_82481_ - src.f_82481_);
                    away = away.m_82556_() < 1.0E-4 ? new Vec3(0.0, 0.0, 1.0) : away.m_82541_();
                    to = src.m_82549_(away.m_82490_(Math.min(3.0, (double)this.draft.audioRange * 0.4))).m_82520_(0.0, 0.5, 0.0);
                }
                if (to.m_82554_(src) > 1.5) {
                    fArray = ZoneCamera.lookAt(to, src);
                } else {
                    float[] fArray2 = new float[2];
                    fArray2[0] = ZoneCamera.yaw();
                    fArray = fArray2;
                    fArray2[1] = 12.0f;
                }
                float[] r = fArray;
                ZoneCamera.flyTo(to, r[0], r[1], 700L, null);
            }
        }
    }

    private void finish() {
        if (this.closing) {
            return;
        }
        this.closing = true;
        this.stopLook();
        this.stopGestures();
        this.devicesOpen = false;
        if (this.saveAt != 0L || this.differs()) {
            this.save();
        }
        ScreenBlockEntity last = this.be;
        ScreenSettings latest = this.draft.copy();
        ZoneCamera.stop(() -> {
            Minecraft mc = Minecraft.m_91087_();
            if (mc.f_91080_ != this) {
                return;
            }
            if (this.onExit != null) {
                this.onExit.accept(last, latest);
            } else {
                mc.m_91152_(null);
            }
        });
    }

    public void m_7379_() {
        this.finish();
    }

    public void m_7861_() {
        if (this.saveAt != 0L || this.differs()) {
            this.save();
        }
        this.rt.preview = null;
        ZoneRenderer.clear();
        this.stopLook();
        if (ZoneCamera.active()) {
            ZoneCamera.release();
        }
        Cursors.reset();
        super.m_7861_();
    }

    public static void renderTick() {
        if (!ZoneCamera.active()) {
            return;
        }
        Minecraft mc = Minecraft.m_91087_();
        Screen screen = mc.f_91080_;
        if (!(screen instanceof ZoneEditorScreen)) {
            ZoneCamera.release();
            ZoneRenderer.clear();
            return;
        }
        ZoneEditorScreen ed = (ZoneEditorScreen)screen;
        ed.pollKeys();
        ZoneCamera.frame();
    }

    public static void forceRelease() {
        ZoneCamera.release();
        ZoneRenderer.clear();
    }

    private void pollKeys() {
        Minecraft mc = Minecraft.m_91087_();
        boolean free = !this.closing && !this.gizmoDrag && this.drag == null && !this.devicesOpen && mc.m_91302_();
        Options o = mc.f_91066_;
        ZoneCamera.fwd = free && ZoneEditorScreen.down(o.f_92085_);
        ZoneCamera.back = free && ZoneEditorScreen.down(o.f_92087_);
        ZoneCamera.left = free && ZoneEditorScreen.down(o.f_92086_);
        ZoneCamera.right = free && ZoneEditorScreen.down(o.f_92088_);
        ZoneCamera.up = free && ZoneEditorScreen.down(o.f_92089_);
        ZoneCamera.down = free && ZoneEditorScreen.down(o.f_92090_);
        ZoneCamera.fast = free && ZoneEditorScreen.down(o.f_92091_);
    }

    private static boolean down(KeyMapping k) {
        InputConstants.Key key = k.getKey();
        if (key.m_84868_() != InputConstants.Type.KEYSYM || key.m_84873_() < 0) {
            return false;
        }
        return InputConstants.m_84830_((long)Minecraft.m_91087_().m_91268_().m_85439_(), (int)key.m_84873_());
    }

    private static boolean clientCanEdit(ScreenBlockEntity s) {
        Minecraft mc = Minecraft.m_91087_();
        if (mc.f_91074_ == null || mc.f_91074_.m_5833_()) {
            return false;
        }
        if (mc.f_91074_.m_20310_(CBConfig.safe(CBConfig.OP_LEVEL, 2).intValue())) {
            return true;
        }
        UUID me = mc.f_91074_.m_20148_();
        ScreenAccess a = s.access();
        if (a.isOwner(me) || a.isTrusted(me)) {
            return true;
        }
        boolean adventure = mc.f_91072_ != null && mc.f_91072_.m_105295_() == GameType.ADVENTURE;
        return a.mode == AccessMode.PUBLICO && !adventure;
    }

    private static boolean inReach(ScreenBlockEntity s) {
        Minecraft mc = Minecraft.m_91087_();
        if (mc.f_91074_ == null) {
            return false;
        }
        return Vec3.m_82512_((Vec3i)s.m_58899_()).m_82554_(mc.f_91074_.m_146892_()) <= (double)CBConfig.safe(CBConfig.INTERACT_DISTANCE, 12).intValue() + 1.5;
    }

    private void switchTo(ScreenBlockEntity s) {
        this.devicesOpen = false;
        if (s == this.be || this.closing) {
            return;
        }
        if (this.saveAt != 0L || this.differs()) {
            this.save();
        }
        this.stopGestures();
        this.target(s, s.settings(), ZoneEditorScreen.clientCanEdit(s) && ZoneEditorScreen.inReach(s));
        this.focus();
        this.showFeedback(this.canEdit, (Component)Component.m_237110_((String)(this.canEdit ? "cinebloco.zone.editing" : "cinebloco.zone.viewing"), (Object[])new Object[]{s.displayName().getString()}));
    }

    private void changed() {
        this.saveAt = System.currentTimeMillis() + 450L;
        this.recordStep();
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
        if (this.beforeGesture == null || ZoneEditorScreen.same(this.beforeGesture, this.draft)) {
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
        while (!this.undoSteps.isEmpty() && ZoneEditorScreen.same(this.undoSteps.peek(), this.draft)) {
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
        while (!this.redoSteps.isEmpty() && ZoneEditorScreen.same(this.redoSteps.peek(), this.draft)) {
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

    private void undoAll() {
        this.stopGestures();
        if (!ZoneEditorScreen.same(this.draft, this.snapshot)) {
            this.undoSteps.push(this.draft.copy());
            this.redoSteps.clear();
        }
        this.adopt(this.snapshot);
    }

    private void adopt(ScreenSettings s) {
        this.rt.preview = this.draft = s.copy();
        this.beforeGesture = null;
        this.stepId = "";
        this.changed();
    }

    private void stopGestures() {
        this.endGizmoDrag();
        this.drag = null;
        this.held = null;
    }

    private void endGizmoDrag() {
        if (!this.gizmoDrag) {
            return;
        }
        this.gizmo.end();
        this.gizmoDrag = false;
    }

    public void showFeedback(boolean ok, Component msg) {
        this.toast = msg;
        this.toastOk = ok;
        this.toastAt = System.currentTimeMillis();
    }

    private void setArea(boolean on) {
        if (on == this.draft.zone.custom) {
            return;
        }
        this.gesture("modo", true);
        if (on && ZoneEditorScreen.pristine(this.draft.zone)) {
            this.draft.zone.shape = SoundZone.Shape.CAIXA;
            this.draft.zone.sx = 12.0f;
            this.draft.zone.sy = 6.0f;
            this.draft.zone.sz = 12.0f;
            this.draft.zone.cx = 0.0f;
            this.draft.zone.cy = 2.5f;
            this.draft.zone.cz = 0.0f;
            this.draft.zone.hardness = 0.75f;
        }
        this.draft.zone.custom = on;
        this.changed();
        this.focus();
    }

    private static boolean pristine(SoundZone z) {
        SoundZone d = new SoundZone();
        d.custom = z.custom;
        return d.sameAs(z);
    }

    private void setShape(SoundZone.Shape s) {
        SoundZone z = this.draft.zone;
        if (z.shape == s) {
            return;
        }
        this.gesture("forma", true);
        z.shape = s;
        float flat = Math.max(z.sx, z.sz);
        if (s == SoundZone.Shape.ESFERA) {
            z.sy = z.sz = flat;
            z.sx = z.sz;
        } else if (s == SoundZone.Shape.CILINDRO) {
            z.sx = z.sz = flat;
        }
        this.changed();
    }

    private void setSize(int axis, float v) {
        SoundZone z = this.draft.zone;
        v = Mth.m_14036_((float)v, (float)1.0f, (float)((float)ZoneEditorScreen.maxRange() * 2.0f));
        switch (z.shape) {
            case ESFERA: {
                z.sy = z.sz = v;
                z.sx = z.sz;
                break;
            }
            case CILINDRO: {
                if (axis == 1) {
                    z.sy = v;
                    break;
                }
                z.sx = z.sz = v;
                break;
            }
            case CAIXA: {
                ZoneGizmo.setSize(z, axis, v);
            }
        }
    }

    private float shownSize(int axis) {
        SoundZone z = this.draft.zone;
        return switch (z.shape) {
            default -> throw new IncompatibleClassChangeError();
            case SoundZone.Shape.ESFERA -> Math.max(Math.max(z.sx, z.sy), z.sz);
            case SoundZone.Shape.CILINDRO -> {
                if (axis == 1) {
                    yield z.sy;
                }
                yield Math.max(z.sx, z.sz);
            }
            case SoundZone.Shape.CAIXA -> axis == 0 ? z.sx : (axis == 1 ? z.sy : z.sz);
        };
    }

    private void recenter() {
        this.gesture("centro", true);
        SoundZone z = this.draft.zone;
        z.cx = 0.0f;
        z.cz = 0.0f;
        z.cy = z.shape == SoundZone.Shape.ESFERA ? 0.0f : (float)(z.halfHeight() - 0.5);
        this.changed();
        this.focus();
    }

    private void toGround() {
        double gr = this.groundRel();
        if (Double.isNaN(gr)) {
            return;
        }
        this.gesture("chao", true);
        SoundZone z = this.draft.zone;
        z.cy = (float)Mth.m_14008_((double)(gr + z.halfHeight()), (double)(-ZoneEditorScreen.maxRange()), (double)ZoneEditorScreen.maxRange());
        this.changed();
    }

    private void nudge(int key) {
        SoundZone z = this.draft.zone;
        double yr = Math.toRadians(ZoneCamera.yaw());
        double fx = -Math.sin(yr);
        double fz = Math.cos(yr);
        double rx = -Math.cos(yr);
        double rz = -Math.sin(yr);
        double dx = 0.0;
        double dy = 0.0;
        double dz = 0.0;
        switch (key) {
            case 265: {
                dx = fx;
                dz = fz;
                break;
            }
            case 264: {
                dx = -fx;
                dz = -fz;
                break;
            }
            case 262: {
                dx = rx;
                dz = rz;
                break;
            }
            case 263: {
                dx = -rx;
                dz = -rz;
                break;
            }
            case 266: {
                dy = 1.0;
                break;
            }
            default: {
                dy = -1.0;
            }
        }
        if (dy == 0.0) {
            if (Math.abs(dx) >= Math.abs(dz)) {
                dx = Math.signum(dx);
                dz = 0.0;
            } else {
                dz = Math.signum(dz);
                dx = 0.0;
            }
        }
        float step = ZoneEditorScreen.m_96637_() ? 2.0f : 0.5f;
        this.gesture("tecla:mover", false);
        ZoneGizmo.move(z.copy(), dx * (double)step, dy * (double)step, dz * (double)step, ZoneEditorScreen.maxRange(), z);
        this.changed();
        this.showFeedback(true, (Component)Component.m_237110_((String)"cinebloco.zone.r_move", (Object[])new Object[]{ZoneEditorScreen.num(z.cx), ZoneEditorScreen.num(z.cy), ZoneEditorScreen.num(z.cz)}));
    }

    private double ground() {
        Vec3 c = this.draft.zone.custom ? this.zoneCenter() : this.base();
        long now = System.currentTimeMillis();
        if (this.groundFor == null || this.groundFor.m_82557_(c) > 0.01 || now - this.groundAt > 500L) {
            this.groundY = ZoneEditorScreen.scanGround(c);
            this.groundFor = c;
            this.groundAt = now;
        }
        return this.groundY;
    }

    private double groundRel() {
        double gy = this.ground();
        return Double.isNaN(gy) ? Double.NaN : gy - this.base().f_82480_;
    }

    private static double scanGround(Vec3 c) {
        ClientLevel lv = Minecraft.m_91087_().f_91073_;
        if (lv == null) {
            return Double.NaN;
        }
        BlockPos.MutableBlockPos p = new BlockPos.MutableBlockPos(Mth.m_14107_((double)c.f_82479_), Mth.m_14107_((double)c.f_82480_), Mth.m_14107_((double)c.f_82481_));
        if (ZoneEditorScreen.solid((Level)lv, (BlockPos)p)) {
            for (int i = 0; i < 24 && ZoneEditorScreen.solid((Level)lv, (BlockPos)p); ++i) {
                p.m_122173_(Direction.UP);
            }
            return ZoneEditorScreen.solid((Level)lv, (BlockPos)p) ? Double.NaN : (double)p.m_123342_();
        }
        int min = lv.m_141937_();
        for (int i = 0; i < 64 && p.m_123342_() > min; ++i) {
            VoxelShape s;
            p.m_122173_(Direction.DOWN);
            if (lv.m_7702_((BlockPos)p) instanceof ScreenBlockEntity || (s = lv.m_8055_((BlockPos)p).m_60812_((BlockGetter)lv, (BlockPos)p)).m_83281_()) continue;
            return (double)p.m_123342_() + s.m_83297_(Direction.Axis.Y);
        }
        return Double.NaN;
    }

    private static boolean solid(Level lv, BlockPos p) {
        return !lv.m_8055_(p).m_60812_((BlockGetter)lv, p).m_83281_() && !(lv.m_7702_(p) instanceof ScreenBlockEntity);
    }

    private Hear hear() {
        Vec3 e = ZoneCamera.eye();
        double dist = e.m_82554_(this.base());
        if (this.draft.zone.custom) {
            SoundZone z = this.draft.zone;
            Vec3 c = this.zoneCenter();
            double dx = e.f_82479_ - c.f_82479_;
            double dy = e.f_82480_ - c.f_82480_;
            double dz = e.f_82481_ - c.f_82481_;
            float f = z.factor(dx, dy, dz);
            double t = z.normalized(dx, dy, dz);
            return new Hear(f, t, z.distanceOutside(dx, dy, dz), dist, t <= 1.0 ? 0 : (f > 0.0f ? 1 : 2));
        }
        float f = (float)Math.max(0.0, 1.0 - dist / (double)Math.max(1, this.draft.audioRange));
        return new Hear(f, dist / (double)Math.max(1, this.draft.audioRange), 0.0, dist, f > 0.0f ? 0 : 2);
    }

    private static int hearColor(Hear h) {
        return h.state() == 0 ? -12723068 : (h.state() == 1 ? -19129 : -6051406);
    }

    private String hearText(Hear h) {
        if (!this.draft.zone.custom) {
            return ZoneEditorScreen.tr(h.state() == 0 ? "cinebloco.zone.hear_range_in" : "cinebloco.zone.hear_range_out", new Object[0]);
        }
        return ZoneEditorScreen.tr(h.state() == 0 ? "cinebloco.zone.hear_in" : (h.state() == 1 ? "cinebloco.zone.hear_edge" : "cinebloco.zone.hear_out"), new Object[0]);
    }

    public void m_86600_() {
        boolean busy;
        boolean leftDown;
        if (this.be.m_58901_() && !this.closing) {
            this.finish();
            return;
        }
        this.rt.focus();
        if (this.rt.preview != this.draft) {
            this.rt.preview = this.draft;
        }
        if (ZoneCamera.consumeUserMoved()) {
            this.view = null;
        }
        long now = System.currentTimeMillis();
        boolean bl = leftDown = GLFW.glfwGetMouseButton((long)Minecraft.m_91087_().m_91268_().m_85439_(), (int)0) == 1;
        if (this.held != null) {
            if (!leftDown) {
                this.held = null;
            } else if (now - this.heldSince > 380L) {
                this.held.run();
            }
        }
        if (!leftDown && Double.isNaN(this.forcedX)) {
            this.endGizmoDrag();
            this.drag = null;
        }
        boolean bl2 = busy = this.drag != null || this.gizmoDrag || this.held != null;
        if (this.saveAt != 0L && now >= this.saveAt && !busy) {
            this.save();
        }
        if (this.be.settings() != this.lastSeen) {
            this.lastSeen = this.be.settings();
            if (this.saveAt == 0L && !busy) {
                this.rt.preview = this.draft = this.be.settings().copy();
            }
        }
        this.scanNearby();
        this.spawnNotes();
    }

    private void spawnNotes() {
        Minecraft mc = Minecraft.m_91087_();
        if (mc.f_91073_ == null || this.closing) {
            return;
        }
        boolean custom = this.draft.zone.custom;
        SoundZone z = custom ? this.draft.zone : ZoneEditorScreen.rangeSphere(this.draft.audioRange);
        this.notes = Math.min(6.0f, this.notes + 0.22f + this.level * 2.2f);
        double f = custom ? (double)z.featherBlocks() : 0.0;
        double ex = (double)z.sx / 2.0 + f;
        double ey = (double)z.sy / 2.0 + f;
        double ez = (double)z.sz / 2.0 + f;
        Vec3 c = this.focusCenter();
        RandomSource r = mc.f_91073_.f_46441_;
        block0: while (this.notes >= 1.0f) {
            this.notes -= 1.0f;
            for (int tries = 0; tries < 8; ++tries) {
                double pz;
                double py;
                double[] w;
                double px;
                BlockPos bp;
                float s;
                double lx = (r.m_188500_() * 2.0 - 1.0) * ex;
                double ly = (r.m_188500_() * 2.0 - 1.0) * ey;
                double lz = (r.m_188500_() * 2.0 - 1.0) * ez;
                float f2 = s = custom ? z.factorLocal(lx, ly, lz) : (float)Math.max(0.0, 1.0 - z.normalizedLocal(lx, ly, lz));
                if (s <= 0.02f || r.m_188501_() > s || !mc.f_91073_.m_8055_(bp = BlockPos.m_274561_((double)(px = c.f_82479_ + (w = z.toWorld(lx, ly, lz))[0]), (double)(py = c.f_82480_ + w[1]), (double)(pz = c.f_82481_ + w[2]))).m_60812_((BlockGetter)mc.f_91073_, bp).m_83281_()) continue;
                mc.f_91073_.m_7106_((ParticleOptions)ParticleTypes.f_123758_, px, py, pz, (double)r.m_188503_(25) / 24.0, 0.0, 0.0);
                continue block0;
            }
        }
    }

    private void scanNearby() {
        this.nearby.clear();
        Minecraft mc = Minecraft.m_91087_();
        if (mc.f_91074_ == null) {
            return;
        }
        Vec3 p = mc.f_91074_.m_146892_();
        LinkedHashSet<ScreenBlockEntity> seen = new LinkedHashSet<ScreenBlockEntity>();
        for (ScreenBlockEntity s2 : MediaManager.loaded()) {
            ScreenBlockEntity c = s2.controller();
            if (c == null || c.m_58901_() || !seen.add(c) || !(Vec3.m_82512_((Vec3i)c.m_58899_()).m_82554_(p) <= 48.0)) continue;
            this.nearby.add(c);
        }
        this.nearby.sort(Comparator.comparingDouble(s -> Vec3.m_82512_((Vec3i)s.m_58899_()).m_82557_(p)));
    }

    private void showZones() {
        ZoneGizmo.Part act;
        ArrayList<ZoneRenderer.Item> items = new ArrayList<ZoneRenderer.Item>();
        for (ScreenBlockEntity s : this.nearby) {
            if (s == this.be) continue;
            ScreenSettings st = s.settings();
            Vec3 b = Vec3.m_82512_((Vec3i)s.m_58899_());
            if (!st.zone.custom) continue;
            items.add(new ZoneRenderer.Item(b.m_82520_((double)st.zone.cx, (double)st.zone.cy, (double)st.zone.cz), st.zone, -4932408, false));
        }
        boolean custom = this.draft.zone.custom;
        if (custom) {
            items.add(new ZoneRenderer.Item(this.zoneCenter(), this.draft.zone, UiTheme.accent, true));
        } else {
            items.add(new ZoneRenderer.Item(this.base(), ZoneEditorScreen.rangeSphere(this.draft.audioRange), UiTheme.accent, true));
        }
        ZoneGizmo.Part part = this.gizmoDrag ? this.gizmo.active().part() : (act = this.drag != null ? this.drag.part() : ZoneGizmo.Part.NONE);
        ZoneGizmo.Part hot = act != ZoneGizmo.Part.NONE ? act : (this.hoverGrab.part() != ZoneGizmo.Part.NONE ? this.hoverGrab.part() : this.panelHot);
        int guide = -1;
        Vec3 guideAt = this.focusCenter();
        if (custom && act.face()) {
            guide = act.axis;
            double[] ax = this.draft.zone.axis(act.axis);
            double half = (double)((float)act.sign * ZoneGizmo.size(this.draft.zone, act.axis)) / 2.0;
            guideAt = this.zoneCenter().m_82520_(ax[0] * half, ax[1] * half, ax[2] * half);
        } else if (custom && act == ZoneGizmo.Part.MOVE) {
            guide = 3;
        } else if (custom && act == ZoneGizmo.Part.MOVE_Y) {
            guide = 4;
        }
        boolean busy = this.gizmoDrag || this.drag != null;
        ZoneRenderer.show(items, new ZoneRenderer.Extras(custom && hot.face() ? hot.axis : -1, hot.sign, guide, guideAt, custom ? this.ground() : Double.NaN, this.base(), !busy, !custom, this.level, true));
    }

    public void m_88315_(GuiGraphics g, int mxIn, int myIn, float pt) {
        float o;
        boolean forced = !Double.isNaN(this.forcedX);
        int mx = forced ? (int)this.forcedX : mxIn;
        int my = forced ? (int)this.forcedY : myIn;
        this.beginFrame(mx, my);
        this.lastGrips = this.grips;
        this.grips = new HashMap<String, Grip>();
        this.wheels.clear();
        CbScreen.Zone hz = this.zoneAt(mx, my);
        this.hoverId = hz == null ? null : hz.id();
        Grip hg = this.hoverId == null ? null : this.lastGrips.get(this.hoverId);
        this.panelHot = this.drag == null && !this.gizmoDrag && hg != null && hz.enabled() ? hg.part() : ZoneGizmo.Part.NONE;
        this.ui = o = Draw.ease(this.open.to(this.closing ? 0.0f : 1.0f));
        this.layoutPanel();
        this.hearNow = this.hear();
        boolean hasSpectrum = this.rt.spectrum(this.spectrum);
        float sum = 0.0f;
        for (int i = 0; i < this.spectrum.length; ++i) {
            float target = hasSpectrum ? this.spectrum[i] : 0.0f;
            int n = i;
            this.spectrumShown[n] = this.spectrumShown[n] + (target - this.spectrumShown[i]) * (target > this.spectrumShown[i] ? 0.55f : 0.12f);
            sum += this.spectrumShown[i];
        }
        this.level = Mth.m_14036_((float)(sum / (float)this.spectrum.length * 1.6f), (float)0.0f, (float)1.0f);
        float[] badge = WorldProjector.toGui(this.base());
        boolean gz = this.draft.zone.custom && this.canEdit && !this.closing && this.gizmo.layout(this.zoneCenter(), this.draft.zone, ZoneCamera.eye(), ZoneEditorScreen.look(), badge, tool);
        this.drawPicks(g, gz);
        this.drawSource(g, badge);
        if (this.gizmoDrag && !gz) {
            this.endGizmoDrag();
        }
        ZoneGizmo.Grab grab = this.gizmoDrag ? this.gizmo.active() : (!gz || this.looking || this.drag != null || this.devicesOpen ? ZoneGizmo.Grab.NONE : (this.hoverGrab = hz == null ? this.gizmo.hit(mx, my) : ZoneGizmo.Grab.NONE));
        if (gz) {
            this.gizmo.draw(g, this.hoverGrab, o);
        }
        this.showZones();
        this.drawViews(g);
        this.drawListen(g);
        this.drawKeys(g);
        this.drawPanel(g);
        if (this.gizmoDrag || this.drag != null) {
            this.drawReadout(g);
        }
        this.drawGizmoTip(g);
        if (this.devicesOpen) {
            this.drawDeviceList(g);
        }
        this.drawTooltip(g);
        this.drawToast(g);
        if (!forced) {
            Cursors.set(this.cursorNow(hz));
        }
    }

    private Cursors.Shape cursorNow(@Nullable CbScreen.Zone hz) {
        Grip gr;
        if (this.looking) {
            return Cursors.Shape.ARROW;
        }
        if (this.gizmoDrag) {
            return this.gizmo.cursor(this.gizmo.active());
        }
        if (this.drag != null) {
            return this.drag.cursor();
        }
        if (!this.hoverGrab.is(ZoneGizmo.Part.NONE)) {
            return this.gizmo.cursor(this.hoverGrab);
        }
        if (hz != null && hz.enabled() && (gr = this.lastGrips.get(hz.id())) != null) {
            return gr.cursor();
        }
        return Cursors.Shape.ARROW;
    }

    @Override
    void zone(String id, float x, float y, float w, float h, Runnable action, @Nullable Component tip, boolean enabled) {
        float y0 = Math.max(y, this.clipTop);
        float y1 = Math.min(y + h, this.clipBottom);
        if (y1 <= y0) {
            return;
        }
        super.zone(id, x, y0, w, y1 - y0, action, tip, enabled);
    }

    private void grip(String id, float x, float y, float w, float h, @Nullable Component tip, boolean enabled, Cursors.Shape cursor, ZoneGizmo.Part part, Starter start) {
        this.zone("drag:" + id, x, y, w, h, () -> {}, tip, enabled);
        this.grips.put("drag:" + id, new Grip(start, cursor, part));
    }

    private boolean lit(String gripId) {
        return this.drag != null ? this.drag.id().equals("drag:" + gripId) : !this.gizmoDrag && ("drag:" + gripId).equals(this.hoverId);
    }

    private boolean over(float x, float y, float w, float h) {
        return (float)this.mouseX >= x && (float)this.mouseX < x + w && (float)this.mouseY >= y && (float)this.mouseY < y + h && (float)this.mouseY >= this.clipTop && (float)this.mouseY < this.clipBottom;
    }

    private void tiny(GuiGraphics g, String s, float x, float y, int color) {
        int c = this.col(color);
        if (c >>> 24 < 6) {
            return;
        }
        Draw.text(g, this.f_96547_, s, x, y, c, 0.75f, false);
    }

    private float tinyW(String s) {
        return (float)this.f_96547_.m_92895_(s) * 0.75f;
    }

    private static UiTheme.Icon iconOf(ScreenType t) {
        return switch (t) {
            case ScreenType.RADIO -> UiTheme.Icon.RADIO;
            case ScreenType.CAIXA_SOM -> UiTheme.Icon.SPEAKER;
            case ScreenType.PROJETOR, ScreenType.TELAO -> UiTheme.Icon.FILM;
            case ScreenType.QUADRO -> UiTheme.Icon.IMAGE;
            default -> UiTheme.Icon.TV;
        };
    }

    private static String num(float v) {
        String s;
        String string = s = Math.abs(v - (float)Math.round(v)) < 0.01f ? String.valueOf(Math.round(v)) : String.format(Locale.ROOT, "%.1f", Float.valueOf(v));
        if (Math.abs(v * 2.0f - (float)Math.round(v * 2.0f)) > 0.01f && Math.abs(v * 4.0f - (float)Math.round(v * 4.0f)) < 0.01f) {
            s = String.format(Locale.ROOT, "%.2f", Float.valueOf(v));
        }
        return Minecraft.m_91087_().f_91066_.f_92075_.startsWith("pt") ? s.replace('.', ',') : s;
    }

    private static String num(double v) {
        return ZoneEditorScreen.num((float)v);
    }

    private static String hardnessText(float h) {
        int pct = Math.round(h * 100.0f);
        float feather = (1.0f - h) * 16.0f;
        return pct >= 100 ? ZoneEditorScreen.tr("cinebloco.zone.hardness_hard", pct) : ZoneEditorScreen.tr("cinebloco.zone.hardness_soft", pct, ZoneEditorScreen.num(feather));
    }

    private String sizeText() {
        SoundZone z = this.draft.zone;
        return switch (z.shape) {
            default -> throw new IncompatibleClassChangeError();
            case SoundZone.Shape.CAIXA -> ZoneEditorScreen.num(z.sx) + " \u00d7 " + ZoneEditorScreen.num(z.sy) + " \u00d7 " + ZoneEditorScreen.num(z.sz);
            case SoundZone.Shape.CILINDRO -> "\u00d8 " + ZoneEditorScreen.num(Math.max(z.sx, z.sz)) + " \u00b7 \u2195 " + ZoneEditorScreen.num(z.sy);
            case SoundZone.Shape.ESFERA -> "\u00d8 " + ZoneEditorScreen.num(this.shownSize(0));
        };
    }

    @Nullable
    private String floorText() {
        double gr = this.groundRel();
        if (Double.isNaN(gr) || !this.draft.zone.custom) {
            return null;
        }
        double d = (double)this.draft.zone.cy - this.draft.zone.halfHeight() - gr;
        if (Math.abs(d) < 0.13) {
            return ZoneEditorScreen.tr("cinebloco.zone.floor_on", new Object[0]);
        }
        return ZoneEditorScreen.tr(d > 0.0 ? "cinebloco.zone.floor_above" : "cinebloco.zone.floor_below", ZoneEditorScreen.num(Math.abs(d)));
    }

    private void layoutPanel() {
        this.panelW = this.panelWidth();
        this.panelH = (float)this.f_96544_ - 16.0f;
        this.panelY = 8.0f;
        this.panelX = (float)this.f_96543_ - 8.0f - this.panelW + (1.0f - this.ui) * (this.panelW + 16.0f);
    }

    private void drawPanel(GuiGraphics g) {
        float x = this.panelX;
        float y = this.panelY;
        float w = this.panelW;
        float h = this.panelH;
        Draw.shadow(g, x, y, w, h, 12.0f, 7, 26);
        Draw.round(g, x, y, w, h, 12.0f, this.col(-233959405), this.col(-183825136));
        Draw.outline(g, x, y, w, h, 12.0f, 1.0f, this.col(0x24FFFFFF));
        this.zone("panel", x, y, w, h, () -> {}, null, true);
        float footH = 34.0f;
        this.bodyTop = this.drawHeader(g, x, y, w);
        this.bodyBottom = y + h - footH;
        float bodyH = this.bodyBottom - this.bodyTop;
        float maxScroll = Math.max(0.0f, this.contentH - bodyH);
        this.scrollTarget = Mth.m_14036_((float)this.scrollTarget, (float)0.0f, (float)maxScroll);
        float sc = Math.min(this.scrollAnim.to(this.scrollTarget), maxScroll);
        g.m_280588_((int)x, (int)Math.ceil(this.bodyTop), (int)(x + w), (int)this.bodyBottom);
        this.clipTop = this.bodyTop;
        this.clipBottom = this.bodyBottom;
        float ix = x + 12.0f;
        float iw = w - 24.0f;
        float cy = this.bodyTop + 8.0f - sc;
        cy = this.drawSpread(g, ix, cy, iw);
        if (this.draft.zone.custom) {
            cy = this.drawShapes(g, ix, cy, iw);
        }
        cy = this.drawMap(g, ix, cy, iw);
        if (this.draft.zone.custom) {
            cy = this.drawMeasures(g, ix, cy, iw);
        }
        cy = this.drawEdge(g, ix, cy, iw);
        this.contentH = cy - 4.0f + sc - this.bodyTop;
        this.clipTop = Float.NEGATIVE_INFINITY;
        this.clipBottom = Float.POSITIVE_INFINITY;
        g.m_280618_();
        if (maxScroll > 0.5f) {
            if (sc > 0.5f) {
                Draw.round(g, x + 1.0f, this.bodyTop, w - 2.0f, 12.0f, 0.0f, this.col(-435285997), this.col(921619));
            }
            if (sc < maxScroll - 0.5f) {
                Draw.round(g, x + 1.0f, this.bodyBottom - 12.0f, w - 2.0f, 12.0f, 0.0f, this.col(724240), this.col(-435483376));
            }
            float track = bodyH - 8.0f;
            float thumb = Math.max(18.0f, track * bodyH / Math.max(1.0f, this.contentH));
            Draw.round(g, x + w - 5.0f, this.bodyTop + 4.0f + (track - thumb) * (sc / maxScroll), 2.5f, thumb, 1.25f, this.col(0x45FFFFFF));
        }
        this.drawFooter(g, x, this.bodyBottom, w);
    }

    private float drawHeader(GuiGraphics g, float x, float y, float w) {
        float h = 40.0f;
        float tx = x + 12.0f;
        float ty = y + 8.0f;
        int acc = UiTheme.accent;
        boolean others = this.nearby.size() > 1 || this.nearby.size() == 1 && this.nearby.get(0) != this.be;
        Draw.round(g, tx, ty, 24.0f, 24.0f, 7.0f, this.col(Draw.alpha(acc, 0.18f)));
        Draw.outline(g, tx, ty, 24.0f, 24.0f, 7.0f, 1.0f, this.col(Draw.alpha(acc, 0.4f)));
        UiTheme.icon(g, ZoneEditorScreen.iconOf(this.be.type()), tx + 5.0f, ty + 5.0f, 14.0f, this.col(acc));
        float nx = tx + 31.0f;
        float right = x + w - 12.0f;
        String st = null;
        int stc = -6051406;
        boolean lock = false;
        long now = System.currentTimeMillis();
        if (!this.canEdit) {
            st = ZoneEditorScreen.tr("cinebloco.zone.view_only", new Object[0]);
            stc = -19129;
            lock = true;
        } else if (this.saveAt != 0L) {
            st = ZoneEditorScreen.tr("cinebloco.settings.saving", new Object[0]);
        } else if (now - this.savedAt < 2500L) {
            st = ZoneEditorScreen.tr("cinebloco.settings.saved", new Object[0]);
            stc = -12723068;
        }
        float stW = 0.0f;
        if (st != null) {
            stW = this.tinyW(st) + (float)(lock ? 10 : 0);
            if (lock) {
                UiTheme.icon(g, UiTheme.Icon.LOCK, right - stW, ty + 0.5f, 8.0f, this.col(stc));
            }
            this.tiny(g, st, right - this.tinyW(st), ty + 1.5f, stc);
        }
        this.tiny(g, ZoneEditorScreen.tr("cinebloco.zone.title", new Object[0]).toUpperCase(Locale.ROOT), nx, ty + 1.5f, -8551024);
        String n = Draw.ellipsize(this.f_96547_, this.be.displayName().getString(), (int)Math.max(30.0f, right - nx - (float)(others ? 12 : 0)));
        float nw = this.f_96547_.m_92895_(n);
        float zx = tx - 4.0f;
        float zw = nx + nw + (float)(others ? 15 : 4) - zx;
        boolean hv = others && this.over(zx, ty - 4.0f, zw, 32.0f);
        float a = this.hover("devices").to(hv || this.devicesOpen ? 1.0f : 0.0f);
        if (a > 0.01f) {
            Draw.round(g, zx, ty - 4.0f, zw, 32.0f, 8.0f, this.col(Draw.alpha(0x14FFFFFF, a)));
        }
        this.text(g, n, nx, ty + 13.0f, -920587);
        if (others) {
            UiTheme.icon(g, this.devicesOpen ? UiTheme.Icon.UP : UiTheme.Icon.DOWN, nx + nw + 4.0f, ty + 13.0f, 8.0f, this.col(Draw.mix(-6051406, -920587, a)));
            this.zone("devices", zx, ty - 4.0f, zw, 32.0f, () -> {
                this.devicesOpen = !this.devicesOpen;
            }, (Component)Component.m_237115_((String)"cinebloco.zone.devices_tip"), true);
        }
        g.m_280509_((int)x + 10, (int)(y + h) - 1, (int)(x + w - 10.0f), (int)(y + h), this.col(0x14FFFFFF));
        return y + h;
    }

    private float section(GuiGraphics g, float x, float y, float w, String title, @Nullable String right, int rightColor) {
        this.tiny(g, title.toUpperCase(Locale.ROOT), x, y, -8551024);
        if (right != null) {
            this.tiny(g, right, x + w - this.tinyW(right), y, rightColor);
        }
        return y + 10.0f;
    }

    private void segFull(GuiGraphics g, String id, float x, float y, float w, String[] full, String[] brief, UiTheme.Icon[] icons, int sel, IntConsumer pick, @Nullable Component[] tips, boolean enabled) {
        int n = full.length;
        float h = 22.0f;
        float cw = (w - 4.0f) / (float)n;
        Draw.round(g, x, y, w, h, 8.0f, this.col(-16118769));
        Draw.outline(g, x, y, w, h, 8.0f, 1.0f, this.col(0x1FFFFFFF));
        float tx = x + 2.0f + cw * (float)sel;
        float ax = this.hovers.computeIfAbsent("segx_" + id, k -> new Anim(18.0f, tx)).to(tx);
        Draw.round(g, ax, y + 2.0f, cw, h - 4.0f, 6.0f, this.col(enabled ? UiTheme.accent : -12959929));
        for (int i = 0; i < n; ++i) {
            float bx = x + 2.0f + cw * (float)i;
            boolean hv = enabled && this.over(bx, y, cw, h);
            float a = this.hover("seg_" + id + i).to(hv ? 1.0f : 0.0f);
            if (i != sel && a > 0.01f) {
                Draw.round(g, bx, y + 2.0f, cw, h - 4.0f, 6.0f, this.col(Draw.alpha(0x14FFFFFF, a)));
            }
            int c = i == sel ? -1 : (!enabled ? -10196107 : Draw.mix(-6051406, -920587, a));
            float avail = cw - 8.0f - 14.0f;
            String label = (float)this.f_96547_.m_92895_(full[i]) <= avail ? full[i] : brief[i];
            boolean iconOnly = (float)this.f_96547_.m_92895_(label) > avail;
            float lw = iconOnly ? 11.0f : (float)(14 + this.f_96547_.m_92895_(label));
            float lx = bx + (cw - lw) / 2.0f;
            UiTheme.icon(g, icons[i], lx, y + 5.5f, 11.0f, this.col(c));
            if (!iconOnly) {
                this.text(g, label, lx + 14.0f, y + 7.0f, c);
            }
            int idx = i;
            Component tip = tips != null ? tips[i] : (iconOnly || !label.equals(full[i]) ? Component.m_237113_((String)full[i]) : null);
            this.zone("seg_" + id + "_" + i, bx, y, cw, h, () -> {
                if (idx != sel) {
                    pick.accept(idx);
                }
            }, tip, enabled);
        }
    }

    private float drawSpread(GuiGraphics g, float x, float y, float w) {
        y = this.section(g, x, y, w, ZoneEditorScreen.tr("cinebloco.zone.sec_spread", new Object[0]), null, 0);
        this.segFull(g, "modo", x, y, w, new String[]{ZoneEditorScreen.tr("cinebloco.zone.mode_range", new Object[0]), ZoneEditorScreen.tr("cinebloco.zone.mode_area", new Object[0])}, new String[]{ZoneEditorScreen.tr("cinebloco.zone.mode_range_short", new Object[0]), ZoneEditorScreen.tr("cinebloco.zone.mode_area_short", new Object[0])}, new UiTheme.Icon[]{UiTheme.Icon.RANGE, UiTheme.Icon.Z_BOX}, this.draft.zone.custom ? 1 : 0, i -> this.setArea(i == 1), new Component[]{Component.m_237115_((String)"cinebloco.zone.mode_range_tip"), Component.m_237115_((String)"cinebloco.zone.mode_area_tip")}, this.canEdit && !this.closing);
        return y + 22.0f + 10.0f;
    }

    private float drawShapes(GuiGraphics g, float x, float y, float w) {
        y = this.section(g, x, y, w, ZoneEditorScreen.tr("cinebloco.zone.sec_shape", new Object[0]), null, 0);
        SoundZone.Shape[] shapes = SoundZone.Shape.values();
        String[] l = new String[]{ZoneEditorScreen.tr("cinebloco.zone.shape.esfera", new Object[0]), ZoneEditorScreen.tr("cinebloco.zone.shape.caixa", new Object[0]), ZoneEditorScreen.tr("cinebloco.zone.shape.cilindro", new Object[0])};
        this.segFull(g, "forma", x, y, w, l, l, new UiTheme.Icon[]{UiTheme.Icon.Z_SPHERE, UiTheme.Icon.Z_BOX, UiTheme.Icon.Z_CYLINDER}, this.draft.zone.shape.ordinal(), i -> this.setShape(shapes[i]), null, this.canEdit && !this.closing);
        return y + 22.0f + 10.0f;
    }

    private float drawMap(GuiGraphics g, float x, float y, float w) {
        String up;
        boolean custom = this.draft.zone.custom;
        y = this.section(g, x, y, w, ZoneEditorScreen.tr(custom ? "cinebloco.zone.sec_map" : "cinebloco.zone.sec_map_range", new Object[0]), custom ? this.sizeText() : ZoneEditorScreen.tr("cinebloco.settings.range_value", this.draft.audioRange), -6051406);
        float ew = Math.max(36, Math.round(w * 0.2f));
        float pw = w - ew - 6.0f;
        float ph = Math.round(Mth.m_14036_((float)(pw * 0.7f), (float)80.0f, (float)136.0f));
        this.drawPlan(g, x, y, pw, ph);
        this.drawElevation(g, x + pw + 6.0f, y, ew, ph);
        y += ph + 4.0f;
        String ft = this.floorText();
        float used = 0.0f;
        if (ft != null) {
            double gr = this.groundRel();
            boolean on = Math.abs((double)this.draft.zone.cy - this.draft.zone.halfHeight() - gr) < 0.13;
            int c = on ? -9528754 : -6051406;
            used = this.tinyW(ft) + 11.0f;
            UiTheme.icon(g, UiTheme.Icon.HEIGHT, x + w - used, y - 0.5f, 8.0f, this.col(c));
            this.tiny(g, ft, x + w - this.tinyW(ft), y + 1.0f, c);
        }
        if (this.tinyW(up = ZoneEditorScreen.tr("cinebloco.zone.map_up", new Object[0])) + 10.0f + used <= w) {
            this.tiny(g, up, x, y + 1.0f, -10196107);
        }
        return y + 10.0f + 10.0f;
    }

    private double[] planBounds() {
        SoundZone z = this.draft.zone;
        if (!z.custom) {
            double r = this.draft.audioRange + 1;
            return new double[]{-r, r, -r, r};
        }
        double f = z.featherBlocks();
        double[] h = ZoneEditorScreen.halfExtents(z);
        return new double[]{Math.min((double)z.cx - h[0] - f, -1.5), Math.max((double)z.cx + h[0] + f, 1.5), Math.min((double)z.cz - h[2] - f, -1.5), Math.max((double)z.cz + h[2] + f, 1.5)};
    }

    private static double[] halfExtents(SoundZone z) {
        double hx = (double)z.sx / 2.0;
        double hy = (double)z.sy / 2.0;
        double hz = (double)z.sz / 2.0;
        if (!z.rotated()) {
            return new double[]{hx, hy, hz};
        }
        double[] m = z.rotation();
        return new double[]{Math.abs(m[0]) * hx + Math.abs(m[1]) * hy + Math.abs(m[2]) * hz, z.halfHeight(), Math.abs(m[6]) * hx + Math.abs(m[7]) * hy + Math.abs(m[8]) * hz};
    }

    private static int gridStep(float pxPerBlock) {
        int n;
        for (n = 1; (float)n * pxPerBlock < 7.0f && n < 64; n *= 2) {
        }
        return n;
    }

    private static float[] sectionPts(Plan v, SoundZone z, double scale, double grow) {
        float[] out = new float[128];
        double hx = (double)z.sx / 2.0 * scale;
        double hz = (double)z.sz / 2.0 * scale;
        int side = 16;
        for (int i = 0; i < 64; ++i) {
            double len;
            double pz;
            double px;
            if (z.shape == SoundZone.Shape.CAIXA) {
                double t = (double)(i % side) / (double)side;
                switch (i / side) {
                    case 0: {
                        px = -hx + 2.0 * hx * t;
                        pz = -hz;
                        break;
                    }
                    case 1: {
                        px = hx;
                        pz = -hz + 2.0 * hz * t;
                        break;
                    }
                    case 2: {
                        px = hx - 2.0 * hx * t;
                        pz = hz;
                        break;
                    }
                    default: {
                        px = -hx;
                        pz = hz - 2.0 * hz * t;
                        break;
                    }
                }
            } else {
                double a = Math.PI * 2 * (double)i / 64.0;
                px = hx * Math.cos(a);
                pz = hz * Math.sin(a);
            }
            if (grow > 0.0 && (len = Math.hypot(px, pz)) > 1.0E-6) {
                double k = 1.0 + grow / len;
                px *= k;
                pz *= k;
            }
            double[] wp = z.toWorld(px, 0.0, pz);
            float[] p = v.at((double)z.cx + wp[0], (double)z.cz + wp[2]);
            out[2 * i] = p[0];
            out[2 * i + 1] = p[1];
        }
        return out;
    }

    private static float[] ellipsePts(float cx, float cy, float rx, float ry, int n) {
        float[] p = new float[n * 2];
        for (int i = 0; i < n; ++i) {
            double a = Math.PI * 2 * (double)i / (double)n;
            p[2 * i] = cx + rx * (float)Math.cos(a);
            p[2 * i + 1] = cy + ry * (float)Math.sin(a);
        }
        return p;
    }

    private void drawPlan(GuiGraphics g, float x, float y, float w, float h) {
        float[] q;
        Plan v;
        SoundZone z = this.draft.zone;
        boolean custom = z.custom;
        boolean edit = this.canEdit && !this.closing;
        int acc = UiTheme.accent;
        if (this.drag != null && this.drag.id().startsWith("drag:plan") && this.plan != null) {
            v = this.plan;
        } else {
            float want = ZoneEditorScreen.snap90(ZoneCamera.yaw());
            this.planAngleGoal += Mth.m_14177_((float)(want - this.planAngleGoal));
            double ang = Math.toRadians(this.planAngle.to(this.planAngleGoal));
            double fx = -Math.sin(ang);
            double fz = Math.cos(ang);
            double rx = -Math.cos(ang);
            double rz = -Math.sin(ang);
            double[] b = this.planBounds();
            boolean swap = Math.abs(Math.sin(ang)) > 0.7071;
            double spanX = swap ? b[3] - b[2] : b[1] - b[0];
            double spanY = swap ? b[1] - b[0] : b[3] - b[2];
            float s = this.planScale.to((float)Mth.m_14008_((double)Math.min((double)(w - 18.0f) / Math.max(1.0, spanX), (double)(h - 18.0f) / Math.max(1.0, spanY)), (double)0.3, (double)14.0));
            this.plan = v = new Plan(x + w / 2.0f, y + h / 2.0f, s, this.planCx.to((float)((b[0] + b[1]) / 2.0)), this.planCz.to((float)((b[2] + b[3]) / 2.0)), rx, rz, fx, fz);
        }
        Draw.round(g, x, y, w, h, 7.0f, this.col(-16118769));
        g.m_280588_((int)x, (int)Math.max(y, this.clipTop), (int)(x + w), (int)Math.min(y + h, this.clipBottom));
        double[][] cs = new double[][]{v.world(x, y), v.world(x + w, y), v.world(x, y + h), v.world(x + w, y + h)};
        double wx0 = Double.MAX_VALUE;
        double wx1 = -1.7976931348623157E308;
        double wz0 = Double.MAX_VALUE;
        double wz1 = -1.7976931348623157E308;
        for (double[] c : cs) {
            wx0 = Math.min(wx0, c[0]);
            wx1 = Math.max(wx1, c[0]);
            wz0 = Math.min(wz0, c[1]);
            wz1 = Math.max(wz1, c[1]);
        }
        int step = ZoneEditorScreen.gridStep(v.s());
        int grid = this.col(0xEFFFFFF);
        for (double gx = Math.floor((wx0 - 0.5) / (double)step) * (double)step + 0.5; gx <= wx1; gx += (double)step) {
            float[] p = v.at(gx, wz0);
            q = v.at(gx, wz1);
            Draw.line(g, p[0], p[1], q[0], q[1], 1.0f, grid);
        }
        for (double gzz = Math.floor((wz0 - 0.5) / (double)step) * (double)step + 0.5; gzz <= wz1; gzz += (double)step) {
            float[] p = v.at(wx0, gzz);
            q = v.at(wx1, gzz);
            Draw.line(g, p[0], p[1], q[0], q[1], 1.0f, grid);
        }
        float[] ax0 = v.at(wx0, 0.0);
        float[] ax1 = v.at(wx1, 0.0);
        float[] az0 = v.at(0.0, wz0);
        float[] az1 = v.at(0.0, wz1);
        Draw.line(g, ax0[0], ax0[1], ax1[0], ax1[1], 1.0f, this.col(1357203533));
        Draw.line(g, az0[0], az0[1], az1[0], az1[1], 1.0f, this.col(1346272250));
        float[] dev = v.at(0.0, 0.0);
        if (custom) {
            float f = z.featherBlocks();
            float[] core = ZoneEditorScreen.sectionPts(v, z, 1.0, 0.0);
            if (f > 0.05f) {
                Draw.band(g, core, ZoneEditorScreen.sectionPts(v, z, 1.0, f), this.col(Draw.alpha(acc, 0.34f)), this.col(Draw.alpha(acc, 0.0f)));
            }
            Draw.convex(g, core, this.col(Draw.alpha(acc, 0.22f)));
            if (this.drag == null && !this.gizmoDrag) {
                double r = Math.max(0.5, (double)(z.sx + z.sz) / 4.0);
                long now = System.currentTimeMillis();
                for (int k = 0; k < 2; ++k) {
                    float[] pts;
                    float a;
                    double t = (double)((now + (long)k * 2600L / 2L) % 2600L) / 2600.0;
                    double u = t * (r + (double)f);
                    if (u < r) {
                        double s = Math.max(0.04, u / r);
                        a = (float)Math.min(1.0, s / 0.15) * 0.55f;
                        pts = ZoneEditorScreen.sectionPts(v, z, s, 0.0);
                    } else {
                        double d = u - r;
                        a = (float)(1.0 - d / Math.max(0.001, (double)f)) * 0.55f;
                        pts = ZoneEditorScreen.sectionPts(v, z, 1.0, d);
                    }
                    if (!(a > 0.02f)) continue;
                    Draw.polyline(g, pts, true, 1.0f, this.col(Draw.alpha(-1, a)));
                }
            }
            Draw.polyline(g, core, true, 1.5f, this.col(acc));
            if (z.pitch != 0.0f || z.roll != 0.0f) {
                double[] fp = ZoneRenderer.footprint(z);
                int n = fp.length / 2;
                for (int i = 0; i < n; ++i) {
                    int j = (i + 1) % n;
                    float[] a = v.at((double)z.cx + fp[2 * i], (double)z.cz + fp[2 * i + 1]);
                    float[] b2 = v.at((double)z.cx + fp[2 * j], (double)z.cz + fp[2 * j + 1]);
                    Draw.dashed(g, a[0], a[1], b2[0], b2[1], 1.0f, 2.5f, 2.0f, this.col(Draw.alpha(acc, 0.7f)));
                }
            }
            float[] c = v.at(z.cx, z.cz);
            if (Math.hypot(z.cx, z.cz) > 0.75) {
                Draw.dashed(g, dev[0], dev[1], c[0], c[1], 1.0f, 2.5f, 2.0f, this.col(0x60FFFFFF));
            }
            Draw.line(g, c[0] - 3.0f, c[1], c[0] + 3.0f, c[1], 1.0f, this.col(acc));
            Draw.line(g, c[0], c[1] - 3.0f, c[0], c[1] + 3.0f, 1.0f, this.col(acc));
        } else {
            float r = (float)this.draft.audioRange * v.s();
            Draw.ring(g, dev[0], dev[1], 0.0f, r, 0.0f, (float)Math.PI * 2, this.col(Draw.alpha(acc, 0.32f)), this.col(Draw.alpha(acc, 0.04f)));
            Draw.ring(g, dev[0], dev[1], r - 1.3f, r, 0.0f, (float)Math.PI * 2, this.col(acc));
        }
        Draw.disc(g, dev[0], dev[1], 6.5f, this.col(-267382251));
        Draw.ring(g, dev[0], dev[1], 5.5f, 6.8f, 0.0f, (float)Math.PI * 2, this.col(acc));
        UiTheme.icon(g, ZoneEditorScreen.iconOf(this.be.type()), dev[0] - 3.5f, dev[1] - 3.5f, 7.0f, this.col(-920587));
        Vec3 eye = ZoneCamera.eye();
        Vec3 bp = this.base();
        float[] cp = v.at(eye.f_82479_ - bp.f_82479_, eye.f_82481_ - bp.f_82481_);
        boolean away = cp[0] < x + 5.0f || cp[0] > x + w - 5.0f || cp[1] < y + 5.0f || cp[1] > y + h - 5.0f;
        cp[0] = Mth.m_14036_((float)cp[0], (float)(x + 5.0f), (float)(x + w - 5.0f));
        cp[1] = Mth.m_14036_((float)cp[1], (float)(y + 5.0f), (float)(y + h - 5.0f));
        double yr = Math.toRadians(ZoneCamera.yaw());
        float[] d = v.dir(-Math.sin(yr), Math.cos(yr));
        float nx = -d[1];
        float ny = d[0];
        int hc = ZoneEditorScreen.hearColor(this.hearNow);
        Draw.convex(g, new float[]{cp[0] + d[0] * 5.5f, cp[1] + d[1] * 5.5f, cp[0] - d[0] * 3.0f + nx * 3.8f, cp[1] - d[1] * 3.0f + ny * 3.8f, cp[0] - d[0] * 3.0f - nx * 3.8f, cp[1] - d[1] * 3.0f - ny * 3.8f}, this.col(Draw.alpha(hc, away ? 0.55f : 1.0f)));
        Plan pv = v;
        if (custom) {
            this.grip("plan:move", x, y, w, h, (Component)Component.m_237115_((String)"cinebloco.zone.map_tip"), edit, Cursors.Shape.MOVE, ZoneGizmo.Part.MOVE, (mx0, my0) -> {
                SoundZone s0 = this.draft.zone.copy();
                double[] w0 = pv.world(mx0, my0);
                return new Drag("drag:plan:move", ZoneGizmo.Part.MOVE, Cursors.Shape.MOVE, (mx, my) -> {
                    double[] w1 = pv.world((double)mx, (double)my);
                    ZoneGizmo.move(s0, w1[0] - w0[0], 0.0, w1[1] - w0[1], ZoneEditorScreen.maxRange(), this.draft.zone);
                });
            });
            for (ZoneGizmo.Part p : ZoneGizmo.FACES) {
                double[] ax = z.axis(p.axis);
                double hl = Math.hypot(ax[0], ax[2]);
                if (hl < 0.55) continue;
                double half = (double)((float)p.sign * ZoneGizmo.size(z, p.axis)) / 2.0;
                float[] hp = v.at((double)z.cx + ax[0] * half, (double)z.cz + ax[2] * half);
                float[] dir = v.dir(ax[0] * (double)p.sign, ax[2] * (double)p.sign);
                double ux = ax[0] * (double)p.sign / hl;
                double uz = ax[2] * (double)p.sign / hl;
                String id = "plan:" + p.name();
                boolean on = this.lit(id);
                int c = on ? Draw.mix(ZoneGizmo.color(p), -1, 0.3f) : ZoneGizmo.color(p);
                float len = on ? 7.0f : 6.0f;
                float th = on ? 3.4f : 2.8f;
                float ex = -dir[1] * len;
                float ey = dir[0] * len;
                Draw.line(g, hp[0] - ex * 1.15f, hp[1] - ey * 1.15f, hp[0] + ex * 1.15f, hp[1] + ey * 1.15f, th + 2.2f, this.col(-1610612736));
                Draw.line(g, hp[0] - ex, hp[1] - ey, hp[0] + ex, hp[1] + ey, th, this.col(c));
                this.gripDirs.put("drag:" + id, dir);
                Cursors.Shape cur = ZoneGizmo.cursorFor(dir[0], dir[1]);
                this.grip(id, hp[0] - 6.0f, hp[1] - 6.0f, 12.0f, 12.0f, (Component)Component.m_237115_((String)(z.shape == SoundZone.Shape.CAIXA ? "cinebloco.zone.gizmo.face" : "cinebloco.zone.gizmo.face_round")), edit, cur, p, (mx0, my0) -> {
                    SoundZone s0 = this.draft.zone.copy();
                    double[] w0 = pv.world(mx0, my0);
                    return new Drag("drag:" + id, p, cur, (mx, my) -> {
                        double[] w1 = pv.world((double)mx, (double)my);
                        double moved = ((w1[0] - w0[0]) * ux + (w1[1] - w0[1]) * uz) / hl;
                        ZoneGizmo.resize(s0, p, moved, ZoneEditorScreen.m_96637_(), ZoneEditorScreen.m_96639_(), ZoneEditorScreen.maxRange(), this.draft.zone);
                    });
                });
            }
            double yr2 = Math.toRadians(z.yaw);
            float[] c0 = v.at(z.cx, z.cz);
            double reach = (double)Math.max(z.sx, z.sz) / 2.0 * (double)v.s() + 12.0;
            float[] fwd = v.dir(Math.sin(yr2), Math.cos(yr2));
            float kx = c0[0] + fwd[0] * (float)reach;
            float ky = c0[1] + fwd[1] * (float)reach;
            boolean onRot = this.lit("plan:rot");
            Draw.line(g, c0[0], c0[1], kx, ky, 2.6f, this.col(0x66000000));
            Draw.line(g, c0[0], c0[1], kx, ky, 1.1f, this.col(onRot ? -12146856 : -419430401));
            Draw.disc(g, kx, ky + 0.5f, (onRot ? 5.0f : 4.2f) + 1.4f, this.col(0x66000000));
            Draw.disc(g, kx, ky, (onRot ? 5.0f : 4.2f) + 0.9f, this.col(onRot ? -1 : -15065822));
            Draw.disc(g, kx, ky, onRot ? 5.0f : 4.2f, this.col(onRot ? -12146856 : -1));
            this.gripDirs.put("drag:plan:rot", new float[]{-fwd[1], fwd[0]});
            this.grip("plan:rot", kx - 7.0f, ky - 7.0f, 14.0f, 14.0f, (Component)Component.m_237115_((String)"cinebloco.zone.rot_knob_tip"), edit, Cursors.Shape.HAND, ZoneGizmo.Part.ROT_YAW, (mx0, my0) -> new Drag("drag:plan:rot", ZoneGizmo.Part.ROT_YAW, Cursors.Shape.HAND, (mx, my) -> {
                double dz;
                double[] w1 = pv.world((double)mx, (double)my);
                double dx = w1[0] - (double)this.draft.zone.cx;
                if (dx * dx + (dz = w1[1] - (double)this.draft.zone.cz) * dz < 0.04) {
                    return;
                }
                double snapTo = ZoneEditorScreen.m_96638_() ? 1.0 : 15.0;
                this.draft.zone.yaw = Mth.m_14177_((float)((float)ZoneGizmo.snap(Math.toDegrees(Math.atan2(dx, dz)), snapTo)));
            }));
        } else {
            float r = (float)this.draft.audioRange * v.s();
            float[] hp = new float[]{dev[0] + r, dev[1]};
            boolean on = this.lit("plan:range");
            Draw.disc(g, hp[0], hp[1], on ? 5.0f : 4.0f, this.col(-1610612736));
            Draw.disc(g, hp[0], hp[1], on ? 3.8f : 3.0f, this.col(on ? -1 : acc));
            this.grip("plan:range", hp[0] - 6.0f, hp[1] - 6.0f, 12.0f, 12.0f, (Component)Component.m_237115_((String)"cinebloco.zone.map_range_tip"), edit, Cursors.Shape.H_RESIZE, ZoneGizmo.Part.NONE, (mx0, my0) -> new Drag("drag:plan:range", ZoneGizmo.Part.NONE, Cursors.Shape.H_RESIZE, (mx, my) -> {
                double[] w1 = pv.world((double)mx, (double)my);
                this.draft.audioRange = (int)Mth.m_14008_((double)Math.round(Math.hypot(w1[0], w1[1])), (double)2.0, (double)ZoneEditorScreen.maxRange());
            }));
            this.gripDirs.put("drag:plan:range", new float[]{1.0f, 0.0f});
        }
        g.m_280618_();
        Draw.outline(g, x, y, w, h, 7.0f, 1.0f, this.col(0x1FFFFFFF));
    }

    private void drawElevation(GuiGraphics g, float x, float y, float w, float h) {
        float gy;
        Elev e;
        SoundZone z = this.draft.zone;
        boolean custom = z.custom;
        boolean edit = this.canEdit && !this.closing;
        int acc = UiTheme.accent;
        double ground = this.groundRel();
        if (this.drag != null && this.drag.id().startsWith("drag:elev") && this.elev != null) {
            e = this.elev;
        } else {
            double f = custom ? (double)z.featherBlocks() : 0.0;
            double hh = z.halfHeight();
            double top = custom ? (double)z.cy + hh + f : (double)this.draft.audioRange;
            double bot = custom ? (double)z.cy - hh - f : (double)(-this.draft.audioRange);
            top = Math.max(top, 1.5);
            bot = Math.min(bot, -1.5);
            if (!Double.isNaN(ground) && ground > bot - 32.0) {
                bot = Math.min(bot, ground - 1.5);
            }
            float s = this.elevScale.to((float)Mth.m_14008_((double)((double)(h - 14.0f) / Math.max(1.0, top - bot)), (double)0.3, (double)14.0));
            this.elev = e = new Elev(y + h / 2.0f, s, this.elevMid.to((float)((top + bot) / 2.0)));
        }
        Draw.round(g, x, y, w, h, 7.0f, this.col(-16118769));
        g.m_280588_((int)x, (int)Math.max(y, this.clipTop), (int)(x + w), (int)Math.min(y + h, this.clipBottom));
        int step = ZoneEditorScreen.gridStep(e.s());
        double lo = e.mid() - (double)(h / 2.0f / e.s());
        double hi = e.mid() + (double)(h / 2.0f / e.s());
        for (double k = Math.floor((lo - 0.5) / (double)step) * (double)step + 0.5; k <= hi; k += (double)step) {
            float yy = e.at(k);
            g.m_280509_((int)x, (int)yy, (int)x + 4, (int)yy + 1, this.col(0x30FFFFFF));
        }
        if (!Double.isNaN(ground) && (gy = e.at(ground)) < y + h) {
            float top = Math.max(y, gy);
            Draw.round(g, x, top, w, y + h - top, 0.0f, this.col(-13878749), this.col(-15394031));
            if (gy >= y) {
                g.m_280509_((int)x, (int)gy, (int)(x + w), (int)gy + 1, this.col(-9528754));
            }
        }
        float dy = e.at(0.0);
        Draw.dashed(g, x + 11.0f, dy, x + w - 3.0f, dy, 1.0f, 2.0f, 2.0f, this.col(0x45FFFFFF));
        UiTheme.icon(g, ZoneEditorScreen.iconOf(this.be.type()), x + 2.0f, dy - 3.5f, 7.0f, this.col(-6051406));
        float bx0 = x + 12.0f;
        float bx1 = x + w - 9.0f;
        float bw = bx1 - bx0;
        float bcx = (bx0 + bx1) / 2.0f;
        Elev ev = e;
        if (custom) {
            ZoneGizmo.Part[] partArray;
            double hh = z.halfHeight();
            float yt = e.at((double)z.cy + hh);
            float yb = e.at((double)z.cy - hh);
            float f = z.featherBlocks();
            if (f > 0.05f) {
                float ft = e.at((double)z.cy + hh + (double)f);
                float fb = e.at((double)z.cy - hh - (double)f);
                Draw.round(g, bx0, ft, bw, yt - ft, 0.0f, this.col(Draw.alpha(acc, 0.0f)), this.col(Draw.alpha(acc, 0.3f)));
                Draw.round(g, bx0, yb, bw, fb - yb, 0.0f, this.col(Draw.alpha(acc, 0.3f)), this.col(Draw.alpha(acc, 0.0f)));
            }
            if (z.shape == SoundZone.Shape.ESFERA) {
                float[] pts = ZoneEditorScreen.ellipsePts(bcx, (yt + yb) / 2.0f, bw / 2.0f, (yb - yt) / 2.0f, 40);
                Draw.convex(g, pts, this.col(Draw.alpha(acc, 0.26f)));
                Draw.polyline(g, pts, true, 1.2f, this.col(acc));
            } else {
                Draw.round(g, bx0, yt, bw, yb - yt, 2.0f, this.col(Draw.alpha(acc, 0.26f)));
                Draw.outline(g, bx0, yt, bw, yb - yt, 2.0f, 1.0f, this.col(acc));
            }
            String hs = ZoneEditorScreen.num((float)(2.0 * hh));
            if (yb - yt > 14.0f) {
                this.tiny(g, hs, bcx - this.tinyW(hs) / 2.0f, (yt + yb) / 2.0f - 3.0f, -920587);
            }
            this.grip("elev:move", bx0 - 3.0f, yt + 4.0f, bw + 6.0f, Math.max(1.0f, yb - yt - 8.0f), (Component)Component.m_237115_((String)"cinebloco.zone.elev_tip"), edit, Cursors.Shape.V_RESIZE, ZoneGizmo.Part.MOVE_Y, (mx0, my0) -> {
                SoundZone s0 = this.draft.zone.copy();
                return new Drag("drag:elev:move", ZoneGizmo.Part.MOVE_Y, Cursors.Shape.V_RESIZE, (mx, my) -> ZoneGizmo.move(s0, 0.0, (my0 - my) / (double)ev.s(), 0.0, ZoneEditorScreen.maxRange(), this.draft.zone));
            });
            this.gripDirs.put("drag:elev:move", new float[]{0.0f, -1.0f});
            int va = 1;
            for (int a = 0; a < 3; ++a) {
                if (!(Math.abs(z.axis(a)[1]) > Math.abs(z.axis(va)[1]))) continue;
                va = a;
            }
            double vy = z.axis(va)[1];
            if (Math.abs(vy) < 0.55) {
                partArray = new ZoneGizmo.Part[]{};
            } else {
                ZoneGizmo.Part[] partArray2 = new ZoneGizmo.Part[2];
                partArray2[0] = ZoneGizmo.Part.face(va, vy > 0.0 ? 1 : -1);
                partArray = partArray2;
                partArray2[1] = ZoneGizmo.Part.face(va, vy > 0.0 ? -1 : 1);
            }
            for (ZoneGizmo.Part p : partArray) {
                float yy = e.at((double)z.cy + vy * (double)p.sign * (double)ZoneGizmo.size(z, va) / 2.0);
                String id = "elev:" + ((double)p.sign * vy > 0.0 ? "PY" : "NY");
                boolean on = this.lit(id);
                float gw = bw * 0.7f + (float)(on ? 3 : 0);
                float gh = on ? 4.6f : 3.8f;
                Draw.round(g, bcx - gw / 2.0f - 1.1f, yy - gh / 2.0f - 1.1f, gw + 2.2f, gh + 2.2f, (gh + 2.2f) / 2.0f, this.col(-1610612736));
                Draw.round(g, bcx - gw / 2.0f, yy - gh / 2.0f, gw, gh, gh / 2.0f, this.col(on ? Draw.mix(-12146856, -1, 0.3f) : -12146856));
                this.grip(id, bx0 - 5.0f, yy - 5.0f, bw + 10.0f, 10.0f, (Component)Component.m_237115_((String)"cinebloco.zone.elev_tip"), edit, Cursors.Shape.V_RESIZE, p, (mx0, my0) -> {
                    SoundZone s0 = this.draft.zone.copy();
                    return new Drag("drag:" + id, p, Cursors.Shape.V_RESIZE, (mx, my) -> ZoneGizmo.resize(s0, p, (my0 - my) / (double)ev.s() / ((double)p.sign * vy), ZoneEditorScreen.m_96637_(), ZoneEditorScreen.m_96639_(), ZoneEditorScreen.maxRange(), this.draft.zone));
                });
                this.gripDirs.put("drag:" + id, new float[]{0.0f, (double)p.sign * vy > 0.0 ? -1.0f : 1.0f});
            }
        } else {
            float yt = e.at(this.draft.audioRange);
            float yb = e.at(-this.draft.audioRange);
            float[] pts = ZoneEditorScreen.ellipsePts(bcx, (yt + yb) / 2.0f, bw / 2.0f, (yb - yt) / 2.0f, 40);
            Draw.convex(g, pts, this.col(Draw.alpha(acc, 0.2f)));
            Draw.polyline(g, pts, true, 1.2f, this.col(acc));
            boolean on = this.lit("elev:range");
            Draw.disc(g, bcx, yt, on ? 5.0f : 4.0f, this.col(-1610612736));
            Draw.disc(g, bcx, yt, on ? 3.8f : 3.0f, this.col(on ? -1 : acc));
            this.grip("elev:range", bcx - 7.0f, yt - 6.0f, 14.0f, 12.0f, (Component)Component.m_237115_((String)"cinebloco.zone.map_range_tip"), edit, Cursors.Shape.V_RESIZE, ZoneGizmo.Part.NONE, (mx0, my0) -> {
                int r0 = this.draft.audioRange;
                return new Drag("drag:elev:range", ZoneGizmo.Part.NONE, Cursors.Shape.V_RESIZE, (mx, my) -> {
                    this.draft.audioRange = (int)Mth.m_14008_((double)Math.round((double)r0 + (my0 - my) / (double)ev.s()), (double)2.0, (double)ZoneEditorScreen.maxRange());
                });
            });
            this.gripDirs.put("drag:elev:range", new float[]{0.0f, -1.0f});
        }
        float cy = Mth.m_14036_((float)e.at(ZoneCamera.eye().f_82480_ - this.base().f_82480_), (float)(y + 4.0f), (float)(y + h - 4.0f));
        Draw.convex(g, new float[]{x + w - 1.5f, cy - 3.6f, x + w - 1.5f, cy + 3.6f, x + w - 7.0f, cy}, this.col(ZoneEditorScreen.hearColor(this.hearNow)));
        g.m_280618_();
        Draw.outline(g, x, y, w, h, 7.0f, 1.0f, this.col(0x1FFFFFFF));
    }

    private float drawMeasures(GuiGraphics g, float x, float y, float w) {
        SoundZone z = this.draft.zone;
        boolean edit = this.canEdit && !this.closing;
        y = this.section(g, x, y, w, ZoneEditorScreen.tr("cinebloco.zone.sec_measures", new Object[0]), null, 0);
        String rs = ZoneEditorScreen.tr("cinebloco.zone.row_size", new Object[0]);
        String rp = ZoneEditorScreen.tr("cinebloco.zone.row_pos", new Object[0]);
        float lw = Math.max(this.tinyW(rs), this.tinyW(rp)) + 7.0f;
        float lim = (float)ZoneEditorScreen.maxRange();
        MutableComponent sx = Component.m_237115_((String)(z.shape == SoundZone.Shape.CAIXA ? "cinebloco.zone.size_x" : "cinebloco.zone.size_d"));
        ArrayList<Field> sizes = new ArrayList<Field>();
        sizes.add(new Field("sx", ZoneEditorScreen.tr(z.shape == SoundZone.Shape.CAIXA ? "cinebloco.zone.f_x" : "cinebloco.zone.f_d", new Object[0]), z.shape == SoundZone.Shape.CAIXA ? -1750963 : -920587, () -> Float.valueOf(this.shownSize(0)), v -> this.setSize(0, v.floatValue()), 1.0f, lim * 2.0f, (Component)sx, ZoneGizmo.Part.PX));
        if (z.shape != SoundZone.Shape.ESFERA) {
            sizes.add(new Field("sy", ZoneEditorScreen.tr("cinebloco.zone.f_y", new Object[0]), -12146856, () -> Float.valueOf(this.shownSize(1)), v -> this.setSize(1, v.floatValue()), 1.0f, lim * 2.0f, (Component)Component.m_237115_((String)"cinebloco.zone.size_y"), ZoneGizmo.Part.PY));
        }
        if (z.shape == SoundZone.Shape.CAIXA) {
            sizes.add(new Field("sz", ZoneEditorScreen.tr("cinebloco.zone.f_z", new Object[0]), -12682246, () -> Float.valueOf(this.shownSize(2)), v -> this.setSize(2, v.floatValue()), 1.0f, lim * 2.0f, (Component)Component.m_237115_((String)"cinebloco.zone.size_z"), ZoneGizmo.Part.PZ));
        }
        this.tiny(g, rs, x, y + 5.0f, -6051406);
        this.fieldsRow(g, x + lw, y, w - lw, sizes, edit);
        List<Field> pos = List.of(new Field("cx", "X", -1750963, () -> Float.valueOf(this.draft.zone.cx), v -> {
            this.draft.zone.cx = v.floatValue();
        }, -lim, lim, (Component)Component.m_237115_((String)"cinebloco.zone.pos_x"), ZoneGizmo.Part.NONE), new Field("cy", "Y", -12146856, () -> Float.valueOf(this.draft.zone.cy), v -> {
            this.draft.zone.cy = v.floatValue();
        }, -lim, lim, (Component)Component.m_237115_((String)"cinebloco.zone.pos_y"), ZoneGizmo.Part.NONE), new Field("cz", "Z", -12682246, () -> Float.valueOf(this.draft.zone.cz), v -> {
            this.draft.zone.cz = v.floatValue();
        }, -lim, lim, (Component)Component.m_237115_((String)"cinebloco.zone.pos_z"), ZoneGizmo.Part.NONE));
        this.tiny(g, rp, x, (y += 20.0f) + 5.0f, -6051406);
        this.fieldsRow(g, x + lw, y, w - lw, pos, edit);
        String ra = ZoneEditorScreen.tr("cinebloco.zone.row_angle", new Object[0]);
        this.tiny(g, ra, x, (y += 20.0f) + 5.0f, -6051406);
        float rw = w - lw - 20.0f;
        List<Field> ang = List.of(new Field("yaw", ZoneEditorScreen.tr("cinebloco.zone.f_yaw", new Object[0]), -12146856, () -> Float.valueOf(this.draft.zone.yaw), v -> {
            this.draft.zone.yaw = Mth.m_14177_((float)v.floatValue());
        }, -720.0f, 720.0f, (Component)Component.m_237115_((String)"cinebloco.zone.yaw_tip"), ZoneGizmo.Part.NONE, "\u00b0", 15.0f, 5.0f), new Field("pitch", ZoneEditorScreen.tr("cinebloco.zone.f_pitch", new Object[0]), -1750963, () -> Float.valueOf(this.draft.zone.pitch), v -> {
            this.draft.zone.pitch = v.floatValue();
        }, -90.0f, 90.0f, (Component)Component.m_237115_((String)"cinebloco.zone.pitch_tip"), ZoneGizmo.Part.NONE, "\u00b0", 15.0f, 5.0f), new Field("roll", ZoneEditorScreen.tr("cinebloco.zone.f_roll", new Object[0]), -12682246, () -> Float.valueOf(this.draft.zone.roll), v -> {
            this.draft.zone.roll = v.floatValue();
        }, -90.0f, 90.0f, (Component)Component.m_237115_((String)"cinebloco.zone.roll_tip"), ZoneGizmo.Part.NONE, "\u00b0", 15.0f, 5.0f));
        this.fieldsRow(g, x + lw, y, rw, ang, edit);
        this.iconButton(g, "reto", x + w - 17.0f, y, 17.0f, 16.0f, UiTheme.Icon.RESET, 10.0f, this::straighten, (Component)Component.m_237115_((String)"cinebloco.zone.straight_tip"), edit && this.draft.zone.rotated(), false);
        float bw = (w - 6.0f) / 2.0f;
        this.smallButton(g, "centro", x, y += 21.0f, bw, UiTheme.Icon.CENTER, ZoneEditorScreen.tr("cinebloco.zone.recenter", new Object[0]), this::recenter, edit, (Component)Component.m_237115_((String)"cinebloco.zone.recenter_tip"));
        this.smallButton(g, "chao", x + bw + 6.0f, y, bw, UiTheme.Icon.DOWN, ZoneEditorScreen.tr("cinebloco.zone.to_ground", new Object[0]), this::toGround, edit && !Double.isNaN(this.groundRel()), (Component)Component.m_237115_((String)"cinebloco.zone.to_ground_tip"));
        return y + 18.0f + 10.0f;
    }

    private void straighten() {
        this.gesture("reto", true);
        this.draft.zone.roll = 0.0f;
        this.draft.zone.pitch = 0.0f;
        this.draft.zone.yaw = 0.0f;
        this.changed();
    }

    private void fieldsRow(GuiGraphics g, float x, float y, float w, List<Field> fields, boolean edit) {
        int n = fields.size();
        float gap = 4.0f;
        float fw = (w - gap * 2.0f) / 3.0f;
        if (n < 3) {
            fw = (w - gap * (float)(n - 1)) / (float)n;
        }
        for (int i = 0; i < n; ++i) {
            this.field(g, fields.get(i), x + (float)i * (fw + gap), y, fw, edit);
        }
    }

    private void field(GuiGraphics g, Field f, float x, float y, float w, boolean edit) {
        boolean dn;
        float h = 16.0f;
        String id = "fld:" + f.id();
        boolean dragging = this.drag != null && this.drag.id().equals("drag:" + id);
        boolean hv = edit && this.over(x, y, w, h);
        float a = this.hover(id).to(hv || dragging ? 1.0f : 0.0f);
        Draw.round(g, x, y, w, h, 5.0f, this.col(Draw.mix(-15263201, -14605012, a)));
        if (dragging) {
            Draw.outline(g, x, y, w, h, 5.0f, 1.0f, this.col(Draw.alpha(f.color(), 0.85f)));
        }
        this.tiny(g, f.label(), x + 5.0f, y + 5.0f, edit ? f.color() : -10196107);
        String v = ZoneEditorScreen.num(f.get().get().floatValue()) + f.unit();
        float spin = 10.0f;
        float vx = x + 5.0f + this.tinyW(f.label()) + 2.0f + (w - 5.0f - this.tinyW(f.label()) - 2.0f - spin - (float)this.f_96547_.m_92895_(v)) / 2.0f;
        this.text(g, v, vx, y + 4.0f, edit ? -920587 : -10196107);
        float sx = x + w - spin - 1.0f;
        boolean up = edit && this.over(sx, y, spin, h / 2.0f);
        boolean bl = dn = edit && this.over(sx, y + h / 2.0f, spin, h / 2.0f);
        UiTheme.icon(g, UiTheme.Icon.UP, sx + 1.5f, y + 1.5f, 7.0f, this.col(!edit ? -10196107 : (up ? -920587 : Draw.mix(-10196107, -6051406, a))));
        UiTheme.icon(g, UiTheme.Icon.DOWN, sx + 1.5f, y + h / 2.0f - 0.5f, 7.0f, this.col(!edit ? -10196107 : (dn ? -920587 : Draw.mix(-10196107, -6051406, a))));
        MutableComponent tip = Component.m_237110_((String)"cinebloco.zone.field_tip", (Object[])new Object[]{f.tip()});
        this.grip(id, x, y, w - spin - 1.0f, h, (Component)tip, edit, Cursors.Shape.H_RESIZE, f.part(), (mx0, my0) -> {
            float v0 = f.get().get().floatValue();
            return new Drag("drag:" + id, f.part(), Cursors.Shape.H_RESIZE, (mx, my) -> f.set().accept(Float.valueOf(Mth.m_14036_((float)(v0 + (float)Math.round((mx - mx0) / 4.0) * f.fine()), (float)f.min(), (float)f.max()))));
        });
        Runnable plus = () -> {
            f.set().accept(Float.valueOf(Mth.m_14036_((float)(f.get().get().floatValue() + f.step()), (float)f.min(), (float)f.max())));
            this.changed();
        };
        Runnable minus = () -> {
            f.set().accept(Float.valueOf(Mth.m_14036_((float)(f.get().get().floatValue() - f.step()), (float)f.min(), (float)f.max())));
            this.changed();
        };
        this.zone("step:" + id + ":p", sx, y, spin + 1.0f, h / 2.0f, plus, (Component)tip, edit);
        this.zone("step:" + id + ":m", sx, y + h / 2.0f, spin + 1.0f, h / 2.0f, minus, (Component)tip, edit);
        DoubleConsumer wheel = d -> f.set().accept(Float.valueOf(Mth.m_14036_((float)(f.get().get().floatValue() + (d > 0.0 ? f.fine() : -f.fine())), (float)f.min(), (float)f.max())));
        this.wheels.put("drag:" + id, wheel);
        this.wheels.put("step:" + id + ":p", wheel);
        this.wheels.put("step:" + id + ":m", wheel);
    }

    private void smallButton(GuiGraphics g, String id, float x, float y, float w, UiTheme.Icon icon, String label, Runnable action, boolean enabled, @Nullable Component tip) {
        float h = 18.0f;
        boolean hv = enabled && this.over(x, y, w, h);
        float a = this.hover("btn_" + id).to(hv ? 1.0f : 0.0f);
        Draw.round(g, x, y, w, h, 6.0f, this.col(enabled ? Draw.mix(-14802392, -14012617, a) : -15328995));
        String s = Draw.ellipsize(this.f_96547_, label, (int)(w - 22.0f));
        float tw = 13 + this.f_96547_.m_92895_(s);
        float lx = x + (w - tw) / 2.0f;
        int c = enabled ? Draw.mix(-6051406, -920587, a) : -10196107;
        UiTheme.icon(g, icon, lx, y + 4.0f, 10.0f, this.col(c));
        this.text(g, s, lx + 13.0f, y + 5.0f, c);
        this.zone(id, x, y, w, h, action, tip, enabled);
    }

    private float drawEdge(GuiGraphics g, float x, float y, float w) {
        float youY;
        float youX;
        float knobX;
        SoundZone z = this.draft.zone;
        boolean custom = z.custom;
        boolean edit = this.canEdit && !this.closing;
        int acc = UiTheme.accent;
        y = this.section(g, x, y, w, ZoneEditorScreen.tr(custom ? "cinebloco.zone.sec_edge" : "cinebloco.zone.sec_range", new Object[0]), custom ? ZoneEditorScreen.hardnessText(z.hardness) : ZoneEditorScreen.tr("cinebloco.settings.range_value", this.draft.audioRange), edit ? acc : -10196107);
        float h = 46.0f;
        Draw.round(g, x, y, w, h, 7.0f, this.col(-16118769));
        float px0 = x + 7.0f;
        float px1 = x + w - 7.0f;
        float py0 = y + 9.0f;
        float py1 = y + h - 13.0f;
        int top = this.col(Draw.alpha(acc, 0.42f));
        int bottom = this.col(Draw.alpha(acc, 0.06f));
        boolean on = this.lit("curve");
        Hear hh = this.hearNow;
        if (custom) {
            float xe = px0 + (px1 - px0) * 0.34f;
            k = (px1 - xe) / 16.0f;
            float xf = xe + z.featherBlocks() * k;
            Draw.quad(g, new float[]{px0, py1, px0, py0, xe, py0, Math.max(xf, xe + 0.3f), py1}, new int[]{bottom, top, top, bottom});
            Draw.dashed(g, xe, py0 - 5.0f, xe, py1 + 1.0f, 1.0f, 2.0f, 2.0f, this.col(0x50FFFFFF));
            Draw.polyline(g, new float[]{px0, py0, xe, py0, xf, py1, px1, py1}, false, 1.5f, this.col(edit ? acc : -10196107));
            String in = ZoneEditorScreen.tr("cinebloco.zone.c_inside", new Object[0]);
            String edge = ZoneEditorScreen.tr("cinebloco.zone.c_edge", new Object[0]);
            this.tiny(g, in, (px0 + xe) / 2.0f - this.tinyW(in) / 2.0f, py1 + 4.0f, -10196107);
            this.tiny(g, edge, Math.min(xe - this.tinyW(edge) / 2.0f, px1 - this.tinyW(edge)), py1 + 4.0f, -10196107);
            this.tiny(g, "100%", px0 + 1.0f, py0 - 7.5f, -10196107);
            knobX = xf;
            if (hh.t() <= 1.0) {
                youX = px0 + (xe - px0) * (float)hh.t();
                youY = py0;
            } else {
                youX = xe + (float)Math.min(16.0, hh.out()) * k;
                youY = py1 - (py1 - py0) * hh.factor();
            }
            float fxe = xe;
            float fk = k;
            this.grip("curve", x, y, w, h, (Component)Component.m_237115_((String)"cinebloco.zone.hardness_tip"), edit, Cursors.Shape.H_RESIZE, ZoneGizmo.Part.NONE, (mx0, my0) -> new Drag("drag:curve", ZoneGizmo.Part.NONE, Cursors.Shape.H_RESIZE, (mx, my) -> {
                double feather = Mth.m_14008_((double)((mx - (double)fxe) / (double)fk), (double)0.0, (double)16.0);
                this.draft.zone.hardness = (float)Mth.m_14008_((double)((double)Math.round((1.0 - feather / 16.0) * 20.0) / 20.0), (double)0.0, (double)1.0);
            }));
            this.wheels.put("drag:curve", d -> {
                this.draft.zone.hardness = Mth.m_14036_((float)((float)Math.round(this.draft.zone.hardness * 20.0f + (float)(d > 0.0 ? 1 : -1)) / 20.0f), (float)0.0f, (float)1.0f);
            });
        } else {
            float rmax = (float)ZoneEditorScreen.maxRange();
            k = (px1 - px0) / rmax;
            float xr = px0 + (float)this.draft.audioRange * k;
            Draw.quad(g, new float[]{px0, py1, px0, py0, px0 + 0.3f, py0, xr, py1}, new int[]{bottom, top, top, bottom});
            Draw.polyline(g, new float[]{px0, py0, xr, py1, px1, py1}, false, 1.5f, this.col(edit ? acc : -10196107));
            this.tiny(g, ZoneEditorScreen.tr("cinebloco.zone.c_device", new Object[0]), px0, py1 + 4.0f, -10196107);
            this.tiny(g, "100%", px0 + 3.0f, py0 - 7.5f, -10196107);
            knobX = xr;
            youX = px0 + (float)Math.min((double)rmax, hh.dist()) * k;
            youY = py1 - (py1 - py0) * hh.factor();
            float fk = k;
            this.grip("curve", x, y, w, h, (Component)Component.m_237115_((String)"cinebloco.zone.range_tip"), edit, Cursors.Shape.H_RESIZE, ZoneGizmo.Part.NONE, (mx0, my0) -> new Drag("drag:curve", ZoneGizmo.Part.NONE, Cursors.Shape.H_RESIZE, (mx, my) -> {
                this.draft.audioRange = (int)Mth.m_14008_((double)Math.round((mx - (double)px0) / (double)fk), (double)2.0, (double)ZoneEditorScreen.maxRange());
            }));
            this.wheels.put("drag:curve", d -> {
                this.draft.audioRange = (int)Mth.m_14008_((double)(this.draft.audioRange + (d > 0.0 ? 1 : -1)), (double)2.0, (double)ZoneEditorScreen.maxRange());
            });
        }
        Draw.disc(g, knobX, py1, on ? 5.0f : 4.2f, this.col(-1610612736));
        Draw.disc(g, knobX, py1, on ? 4.0f : 3.3f, this.col(-1));
        Draw.disc(g, knobX, py1, on ? 2.0f : 1.6f, this.col(edit ? acc : -10196107));
        int hc = ZoneEditorScreen.hearColor(hh);
        boolean far = youX > px1;
        youX = Math.min(youX, px1);
        Draw.dashed(g, youX, youY + 3.0f, youX, py1, 1.0f, 1.5f, 1.5f, this.col(Draw.alpha(hc, 0.6f)));
        Draw.disc(g, youX, youY, 3.4f, this.col(-1073741824));
        Draw.disc(g, youX, youY, 2.5f, this.col(hc));
        String you = ZoneEditorScreen.tr("cinebloco.zone.c_you", new Object[0]) + (far ? " \u2192" : "");
        this.tiny(g, you, Mth.m_14036_((float)(youX - this.tinyW(you) / 2.0f), (float)px0, (float)(px1 - this.tinyW(you))), youY - 9.5f, hc);
        Draw.outline(g, x, y, w, h, 7.0f, 1.0f, this.col(0x1FFFFFFF));
        return y + h + 10.0f;
    }

    private void drawFooter(GuiGraphics g, float x, float y, float w) {
        g.m_280509_((int)x + 10, (int)y, (int)(x + w - 10.0f), (int)y + 1, this.col(0x14FFFFFF));
        float by = y + 8.0f;
        this.iconButton(g, "undo", x + 12.0f - 3.0f, by, 22.0f, 18.0f, UiTheme.Icon.RESET, 11.0f, this::undoAll, (Component)Component.m_237115_((String)"cinebloco.settings.undo_all"), this.canEdit && !this.closing && !ZoneEditorScreen.same(this.draft, this.snapshot), false);
        float dx = x + 12.0f + 25.0f;
        float dw = x + w - 12.0f - dx;
        this.pillButton(g, "done", dx, by, dw, 18.0f, UiTheme.Icon.CHECK, (Component)Component.m_237115_((String)"cinebloco.settings.done"), true, this::finish, true);
    }

    private void drawViews(GuiGraphics g) {
        View[] vs = View.values();
        UiTheme.Icon[] icons = new UiTheme.Icon[]{UiTheme.Icon.CAMERA, UiTheme.Icon.DOWN, UiTheme.Icon.EYE, UiTheme.Icon.HEADPHONES};
        String[] labels = new String[]{ZoneEditorScreen.tr("cinebloco.zone.v_aerial", new Object[0]), ZoneEditorScreen.tr("cinebloco.zone.v_top", new Object[0]), ZoneEditorScreen.tr("cinebloco.zone.v_side", new Object[0]), ZoneEditorScreen.tr("cinebloco.zone.v_inside", new Object[0])};
        Component[] tips = new Component[]{Component.m_237115_((String)"cinebloco.zone.v_aerial_tip"), Component.m_237115_((String)"cinebloco.zone.v_top_tip"), Component.m_237115_((String)"cinebloco.zone.v_side_tip"), Component.m_237115_((String)"cinebloco.zone.v_inside_tip")};
        float room = this.panelX - 24.0f;
        float full = 0.0f;
        for (String l : labels) {
            full += (float)(17 + this.f_96547_.m_92895_(l) + 12);
        }
        boolean withLabels = full + 30.0f < room * 0.62f;
        float x = 8.0f;
        float y = 8.0f;
        float h = 22.0f;
        boolean tools = this.draft.zone.custom && this.canEdit;
        float total = 2 + (tools ? 49 : 0);
        float[] ws = new float[vs.length];
        for (int i = 0; i < vs.length; ++i) {
            ws[i] = withLabels ? (float)(17 + this.f_96547_.m_92895_(labels[i]) + 12) : 24.0f;
            total += ws[i];
        }
        Draw.round(g, x, y, total += 27.0f, h, 9.0f, this.col(-670167021));
        Draw.outline(g, x, y, total, h, 9.0f, 1.0f, this.col(0x1EFFFFFF));
        this.zone("views", x, y, total, h, () -> {}, null, true);
        float bx = x + 2.0f;
        if (tools) {
            ZoneGizmo.Tool[] ts = ZoneGizmo.Tool.values();
            UiTheme.Icon[] ti = new UiTheme.Icon[]{UiTheme.Icon.RESIZE, UiTheme.Icon.ROTATE};
            Component[] tt = new Component[]{Component.m_237115_((String)"cinebloco.zone.tool_stretch"), Component.m_237115_((String)"cinebloco.zone.tool_rotate")};
            for (int i = 0; i < 2; ++i) {
                ZoneGizmo.Tool tl = ts[i];
                boolean on = tool == tl;
                boolean hv = this.over(bx, y + 2.0f, 24.0f, h - 4.0f);
                float a = this.hover("tool" + i).to(hv ? 1.0f : 0.0f);
                if (on) {
                    Draw.round(g, bx, y + 2.0f, 24.0f, h - 4.0f, 7.0f, this.col(UiTheme.accent));
                } else if (a > 0.01f) {
                    Draw.round(g, bx, y + 2.0f, 24.0f, h - 4.0f, 7.0f, this.col(Draw.alpha(0x16FFFFFF, a)));
                }
                UiTheme.icon(g, ti[i], bx + 6.0f, y + 5.0f, 12.0f, this.col(on ? -1 : Draw.mix(-6051406, -920587, a)));
                this.zone("tool_" + i, bx, y + 2.0f, 24.0f, h - 4.0f, () -> this.setTool(tl), tt[i], !this.closing);
                bx += 24.0f;
            }
            g.m_280509_((int)bx, (int)y + 5, (int)bx + 1, (int)(y + h) - 5, this.col(0x24FFFFFF));
            bx += 1.0f;
        }
        for (int i = 0; i < vs.length; ++i) {
            View v = vs[i];
            boolean on = this.view == v;
            boolean hv = this.over(bx, y + 2.0f, ws[i], h - 4.0f);
            float a = this.hover("view" + i).to(hv ? 1.0f : 0.0f);
            if (on) {
                Draw.round(g, bx, y + 2.0f, ws[i], h - 4.0f, 7.0f, this.col(Draw.alpha(UiTheme.accent, 0.28f)));
            } else if (a > 0.01f) {
                Draw.round(g, bx, y + 2.0f, ws[i], h - 4.0f, 7.0f, this.col(Draw.alpha(0x16FFFFFF, a)));
            }
            int c = on ? UiTheme.accent : Draw.mix(-6051406, -920587, a);
            float ix = withLabels ? bx + 7.0f : bx + (ws[i] - 12.0f) / 2.0f;
            UiTheme.icon(g, icons[i], ix, y + 5.0f, 12.0f, this.col(c));
            if (withLabels) {
                this.text(g, labels[i], ix + 17.0f, y + 7.0f, on ? -920587 : c);
            }
            this.zone("view_" + i, bx, y + 2.0f, ws[i], h - 4.0f, () -> this.goView(v), (Component)(withLabels ? tips[i] : Component.m_237113_((String)(labels[i] + " \u00b7 " + tips[i].getString()))), !this.closing);
            bx += ws[i];
        }
        g.m_280509_((int)bx, (int)y + 5, (int)bx + 1, (int)(y + h) - 5, this.col(0x24FFFFFF));
        boolean keys = this.keysOn();
        this.iconButton(g, "keys", bx += 1.0f, y + 2.0f, 24.0f, h - 4.0f, UiTheme.Icon.INFO, 11.0f, () -> {
            keysPref = !keys;
        }, (Component)Component.m_237115_((String)"cinebloco.zone.keys_tip"), true, keys);
        this.toolbarRect = new float[]{x, y, total, h};
    }

    private void setTool(ZoneGizmo.Tool t) {
        if (tool == t) {
            return;
        }
        this.endGizmoDrag();
        tool = t;
        this.showFeedback(true, (Component)Component.m_237115_((String)(t == ZoneGizmo.Tool.ROTATE ? "cinebloco.zone.tool_rotate" : "cinebloco.zone.tool_stretch")));
    }

    private void drawListen(GuiGraphics g) {
        Hear h = this.hearNow;
        int c = ZoneEditorScreen.hearColor(h);
        String title = ZoneEditorScreen.tr("cinebloco.zone.listen", new Object[0]);
        String pct = Math.round(h.factor() * 100.0f) + "%";
        String state = this.hearText(h);
        float bars = 28.0f;
        float tw = Math.max(this.tinyW(title), (float)(this.f_96547_.m_92895_(pct) + 5) + this.tinyW(state));
        float w = 29.0f + tw + 10.0f + bars + 9.0f;
        float hh = 28.0f;
        float tbRight = this.toolbarRect[0] + this.toolbarRect[2];
        float x = 8.0f + (this.panelX - 16.0f) / 2.0f - w / 2.0f;
        float y = 8.0f;
        if (x < tbRight + 8.0f && (x = tbRight + 8.0f) + w > this.panelX - 8.0f) {
            x = 8.0f;
            y = 8.0f + this.toolbarRect[3] + 6.0f;
        }
        Draw.round(g, x, y, w, hh, 10.0f, this.col(-670167021));
        Draw.outline(g, x, y, w, hh, 10.0f, 1.0f, this.col(Draw.alpha(c, 0.35f)));
        UiTheme.icon(g, UiTheme.Icon.HEADPHONES, x + 8.0f, y + 7.0f, 14.0f, this.col(c));
        float tx = x + 8.0f + 14.0f + 7.0f;
        this.tiny(g, title, tx, y + 5.0f, -6051406);
        this.text(g, pct, tx, y + 15.0f, -920587);
        this.tiny(g, state, tx + (float)this.f_96547_.m_92895_(pct) + 5.0f, y + 16.5f, c);
        float[] lv = new float[this.spectrumShown.length];
        boolean any = false;
        for (int i = 0; i < lv.length; ++i) {
            lv[i] = this.spectrumShown[i] * h.factor();
            any |= lv[i] > 0.01f;
        }
        Draw.bars(g, x + w - 9.0f - bars, y + hh - 7.0f, bars, 14.0f, 5, 1.6f, this.col(Draw.alpha(c, 0.9f)), (float[])(any ? lv : null), false);
        this.zone("listen", x, y, w, hh, () -> {}, (Component)Component.m_237115_((String)"cinebloco.zone.listen_tip"), true);
        this.listenRect = new float[]{x, y, w, hh};
    }

    private boolean keysOn() {
        return keysPref != null ? keysPref : this.panelX - 16.0f >= 330.0f && this.f_96544_ >= 300;
    }

    private void drawKeys(GuiGraphics g) {
        this.keysTop = (float)this.f_96544_ - 8.0f;
        if (!this.keysOn() || this.closing) {
            return;
        }
        List<Hint> hints = List.of(new Hint(new String[]{"W", "A", "S", "D"}, ZoneEditorScreen.tr("cinebloco.zone.k_fly", new Object[0])), new Hint(new String[]{ZoneEditorScreen.tr("cinebloco.zone.key_space", new Object[0]), "Shift"}, ZoneEditorScreen.tr("cinebloco.zone.k_updown", new Object[0])), new Hint(new String[]{"Ctrl"}, ZoneEditorScreen.tr("cinebloco.zone.k_fast", new Object[0])), new Hint(new String[]{ZoneEditorScreen.tr("cinebloco.zone.key_right", new Object[0])}, ZoneEditorScreen.tr("cinebloco.zone.k_look", new Object[0])), new Hint(new String[]{ZoneEditorScreen.tr("cinebloco.zone.key_wheel", new Object[0])}, ZoneEditorScreen.tr("cinebloco.zone.k_speed", ZoneEditorScreen.num((float)ZoneCamera.speed))), new Hint(new String[]{"\u2191\u2193\u2190\u2192"}, ZoneEditorScreen.tr("cinebloco.zone.k_move", new Object[0])), new Hint(new String[]{"PgUp", "PgDn"}, ZoneEditorScreen.tr("cinebloco.zone.k_lift", new Object[0])), new Hint(new String[]{"F"}, ZoneEditorScreen.tr("cinebloco.zone.k_focus", new Object[0])), new Hint(new String[]{"R"}, ZoneEditorScreen.tr("cinebloco.zone.k_tool", new Object[0])), new Hint(new String[]{"Ctrl+Z"}, ZoneEditorScreen.tr("cinebloco.zone.k_undo", new Object[0])));
        float maxW = this.panelX - 24.0f - 12.0f;
        ArrayList lines = new ArrayList();
        ArrayList<Float> widths = new ArrayList<Float>();
        ArrayList<Hint> cur = new ArrayList<Hint>();
        float cw = 0.0f;
        for (Hint hnt : hints) {
            float hw = this.hintW(hnt);
            if (!cur.isEmpty() && cw + 12.0f + hw > maxW) {
                lines.add(cur);
                widths.add(Float.valueOf(cw));
                cur = new ArrayList();
                cw = 0.0f;
            }
            cw += (float)(cur.isEmpty() ? 0 : 12) + hw;
            cur.add(hnt);
        }
        if (!cur.isEmpty()) {
            lines.add(cur);
            widths.add(Float.valueOf(cw));
        }
        float lineH = 15.0f;
        float boxH = (float)lines.size() * lineH + 7.0f;
        float boxW = 0.0f;
        Iterator iterator = widths.iterator();
        while (iterator.hasNext()) {
            float wd = ((Float)iterator.next()).floatValue();
            boxW = Math.max(boxW, wd);
        }
        float x = 8.0f;
        float y = (float)this.f_96544_ - 8.0f - boxH;
        Draw.round(g, x, y, boxW += 14.0f, boxH, 8.0f, this.col(-1207037933));
        for (int l = 0; l < lines.size(); ++l) {
            float lx = x + 7.0f;
            float ly = y + 5.0f + (float)l * lineH;
            for (Hint hnt : (List)lines.get(l)) {
                for (int k = 0; k < hnt.caps().length; ++k) {
                    if (k > 0 && hnt.caps().length == 2 && !"W".equals(hnt.caps()[0])) {
                        this.tiny(g, "/", lx, ly + 2.5f, -10196107);
                        lx += this.tinyW("/") + 2.0f;
                    }
                    lx += this.keycap(g, lx, ly, hnt.caps()[k]) + 2.0f;
                }
                this.tiny(g, hnt.label(), lx + 2.0f, ly + 2.5f, -6051406);
                lx += 2.0f + this.tinyW(hnt.label()) + 12.0f;
            }
        }
        this.keysTop = y;
    }

    private float hintW(Hint h) {
        float w = 0.0f;
        for (int k = 0; k < h.caps().length; ++k) {
            if (k > 0 && h.caps().length == 2 && !"W".equals(h.caps()[0])) {
                w += this.tinyW("/") + 2.0f;
            }
            w += this.capW(h.caps()[k]) + 2.0f;
        }
        return w + 2.0f + this.tinyW(h.label());
    }

    private float capW(String s) {
        return Math.max(11.0f, this.tinyW(s) + 7.0f);
    }

    private float keycap(GuiGraphics g, float x, float y, String s) {
        float w = this.capW(s);
        Draw.round(g, x, y + 1.0f, w, 10.5f, 3.0f, this.col(-16447993));
        Draw.round(g, x, y, w, 10.0f, 3.0f, this.col(-14276047));
        Draw.outline(g, x, y, w, 10.0f, 3.0f, 1.0f, this.col(0x22FFFFFF));
        this.tiny(g, s, x + (w - this.tinyW(s)) / 2.0f, y + 2.3f, -920587);
        return w;
    }

    private void drawSource(GuiGraphics g, @Nullable float[] q) {
        if (q == null || q[0] > this.panelX - 8.0f) {
            return;
        }
        int acc = UiTheme.accent;
        long t = System.currentTimeMillis();
        for (int i = 0; i < 2; ++i) {
            float p = (float)((t + (long)i * 700L) % 1400L) / 1400.0f;
            float r = 8.0f + p * 11.0f;
            Draw.ring(g, q[0], q[1], r - 1.3f, r, 0.0f, (float)Math.PI * 2, this.col(Draw.alpha(acc, 0.55f * (1.0f - p))));
        }
        Draw.disc(g, q[0], q[1] + 0.8f, 9.0f, this.col(0x66000000));
        Draw.disc(g, q[0], q[1], 8.0f, this.col(acc));
        Draw.disc(g, q[0], q[1], 6.6f, this.col(-15394787));
        UiTheme.icon(g, ZoneEditorScreen.iconOf(this.be.type()), q[0] - 4.5f, q[1] - 4.5f, 9.0f, this.col(acc));
    }

    private void drawPicks(GuiGraphics g, boolean handles) {
        float[] src;
        ArrayList<float[]> taken = new ArrayList<float[]>();
        if (handles) {
            for (ZoneGizmo.Part p : ZoneGizmo.Part.values()) {
                float[] h;
                float[] fArray = h = p == ZoneGizmo.Part.NONE ? null : this.gizmo.guiOf(p);
                if (h == null) continue;
                taken.add(h);
            }
        }
        if ((src = WorldProjector.toGui(this.base())) != null) {
            taken.add(src);
        }
        Vec3 eye = ZoneCamera.eye();
        ArrayList<ScreenBlockEntity> order = new ArrayList<ScreenBlockEntity>(this.nearby);
        order.sort(Comparator.comparingDouble(s -> Vec3.m_82512_((Vec3i)s.m_58899_()).m_82557_(eye)));
        int shown = 0;
        for (ScreenBlockEntity s2 : order) {
            float[] q;
            if (s2 == this.be || shown >= 12 || (q = WorldProjector.toGui(Vec3.m_82512_((Vec3i)s2.m_58899_()).m_82520_(0.0, 1.1, 0.0))) == null || q[0] > this.panelX - 10.0f || ZoneEditorScreen.inRect(q, this.toolbarRect, 8.0f) || ZoneEditorScreen.inRect(q, this.listenRect, 8.0f) || q[1] > this.keysTop - 6.0f) continue;
            double dist = Vec3.m_82512_((Vec3i)s2.m_58899_()).m_82554_(eye);
            float base = (float)Mth.m_14008_((double)(9.5 - dist / 6.0), (double)5.5, (double)8.5);
            boolean crowded = false;
            for (float[] t : taken) {
                if (!(Math.hypot(t[0] - q[0], t[1] - q[1]) < (double)(base * 2.0f + 5.0f))) continue;
                crowded = true;
                break;
            }
            if (crowded) continue;
            taken.add(q);
            ++shown;
            boolean editable = ZoneEditorScreen.clientCanEdit(s2) && ZoneEditorScreen.inReach(s2);
            String id = "pick_" + s2.m_58899_().m_121878_();
            boolean hv = !this.looking && this.over(q[0] - base, q[1] - base, base * 2.0f, base * 2.0f);
            float a = this.hover(id).to(hv ? 1.0f : 0.0f);
            float r = base + 1.2f * a;
            float al = 0.78f + 0.22f * a;
            int ring = editable ? Draw.mix(-12959929, -1, a) : -12959929;
            Draw.disc(g, q[0], q[1] + 0.8f, r + 2.2f, this.col(Draw.alpha(0x55000000, al)));
            Draw.disc(g, q[0], q[1], r + 1.4f, this.col(Draw.alpha(ring, al)));
            Draw.disc(g, q[0], q[1], r, this.col(Draw.alpha(-350939107, al)));
            UiTheme.icon(g, ZoneEditorScreen.iconOf(s2.type()), q[0] - r * 0.6f, q[1] - r * 0.6f, r * 1.2f, this.col(Draw.alpha(editable ? -920587 : -10196107, al)));
            if (!editable) {
                UiTheme.icon(g, UiTheme.Icon.LOCK, q[0] + r * 0.35f, q[1] + r * 0.2f, 7.0f, this.col(-6051406));
            }
            if (a > 0.05f) {
                String n = Draw.ellipsize(this.f_96547_, s2.displayName().getString(), 120);
                float tw = this.tinyW(n);
                Draw.round(g, q[0] - tw / 2.0f - 4.0f, q[1] + r + 3.0f, tw + 8.0f, 10.0f, 5.0f, this.col(Draw.alpha(-435154411, a)));
                this.tiny(g, n, q[0] - tw / 2.0f, q[1] + r + 4.5f, Draw.alpha(-6051406, a));
            }
            MutableComponent tip = editable ? Component.m_237110_((String)"cinebloco.zone.pick", (Object[])new Object[]{s2.displayName().getString()}) : Component.m_237110_((String)(!ZoneEditorScreen.clientCanEdit(s2) ? "cinebloco.zone.locked_perm" : "cinebloco.zone.locked_far"), (Object[])new Object[]{s2.displayName().getString()});
            this.zone(id, q[0] - r, q[1] - r, r * 2.0f, r * 2.0f, () -> this.switchTo(s2), (Component)tip, true);
        }
    }

    private static boolean inRect(float[] p, float[] r, float pad) {
        return p[0] >= r[0] - pad && p[0] < r[0] + r[2] + pad && p[1] >= r[1] - pad && p[1] < r[1] + r[3] + pad;
    }

    private void drawDeviceList(GuiGraphics g) {
        List<ScreenBlockEntity> list = this.nearby.subList(0, Math.min(8, this.nearby.size()));
        if (list.isEmpty()) {
            this.devicesOpen = false;
            return;
        }
        Minecraft mc = Minecraft.m_91087_();
        Vec3 me = mc.f_91074_ != null ? mc.f_91074_.m_146892_() : this.base();
        float rowH = 20.0f;
        float x = this.panelX + 8.0f;
        float y = this.panelY + 40.0f;
        float w = this.panelW - 16.0f;
        float h = (float)list.size() * rowH + 8.0f;
        g.m_280168_().m_85836_();
        g.m_280168_().m_252880_(0.0f, 0.0f, 300.0f);
        Draw.shadow(g, x, y, w, h, 10.0f, 6, 34);
        Draw.round(g, x, y, w, h, 10.0f, -133032679);
        Draw.outline(g, x, y, w, h, 10.0f, 1.0f, 0x30FFFFFF);
        this.zone("dev_list", x, y, w, h, () -> {}, null, true);
        for (int i = 0; i < list.size(); ++i) {
            boolean cur;
            ScreenBlockEntity s = list.get(i);
            boolean bl = cur = s == this.be;
            boolean editable = cur ? this.canEdit : ZoneEditorScreen.clientCanEdit(s) && ZoneEditorScreen.inReach(s);
            float ry = y + 4.0f + (float)i * rowH;
            boolean hv = this.over(x + 4.0f, ry, w - 8.0f, rowH);
            float a = this.hover("dev_" + i).to(hv ? 1.0f : 0.0f);
            if (cur) {
                Draw.round(g, x + 4.0f, ry, w - 8.0f, rowH, 6.0f, Draw.alpha(UiTheme.accent, 0.2f));
            } else if (a > 0.01f) {
                Draw.round(g, x + 4.0f, ry, w - 8.0f, rowH, 6.0f, Draw.alpha(0x16FFFFFF, a));
            }
            UiTheme.icon(g, ZoneEditorScreen.iconOf(s.type()), x + 10.0f, ry + 4.5f, 11.0f, cur ? UiTheme.accent : (editable ? -920587 : -10196107));
            String dist = ZoneEditorScreen.tr("cinebloco.zone.dist", Math.round(Vec3.m_82512_((Vec3i)s.m_58899_()).m_82554_(me)));
            float dw = this.tinyW(dist);
            String n = Draw.ellipsize(this.f_96547_, s.displayName().getString(), (int)(w - 8.0f - 22.0f - dw - 18.0f));
            g.m_280056_(this.f_96547_, n, (int)(x + 26.0f), (int)(ry + 6.0f), cur ? -920587 : (editable ? -920587 : -6051406), false);
            Draw.text(g, this.f_96547_, dist, x + w - 10.0f - dw, ry + 7.5f, -10196107, 0.75f, false);
            if (!editable) {
                UiTheme.icon(g, UiTheme.Icon.LOCK, x + w - 10.0f - dw - 10.0f, ry + 6.0f, 8.0f, -6051406);
            }
            MutableComponent tip = cur ? null : (editable ? Component.m_237110_((String)"cinebloco.zone.pick", (Object[])new Object[]{s.displayName().getString()}) : Component.m_237110_((String)(!ZoneEditorScreen.clientCanEdit(s) ? "cinebloco.zone.locked_perm" : "cinebloco.zone.locked_far"), (Object[])new Object[]{s.displayName().getString()}));
            this.zone("dev_" + s.m_58899_().m_121878_(), x + 4.0f, ry, w - 8.0f, rowH, () -> this.switchTo(s), (Component)tip, true);
        }
        g.m_280168_().m_85849_();
    }

    private void drawReadout(GuiGraphics g) {
        int dot;
        Object s;
        SoundZone z = this.draft.zone;
        ZoneGizmo.Grab gg = this.gizmo.active();
        Object id = this.gizmoDrag ? "gizmo:" + gg.part().name() : (this.drag != null ? this.drag.id() : "");
        String blocks = " " + ZoneEditorScreen.tr("cinebloco.gui.blocks", new Object[0]);
        if (((String)id).endsWith("ROT_YAW") || ((String)id).endsWith("plan:rot") || ((String)id).endsWith("fld:yaw")) {
            s = ZoneEditorScreen.tr("cinebloco.zone.f_yaw_full", new Object[0]) + ": " + ZoneEditorScreen.num(z.yaw) + "\u00b0";
            dot = -12146856;
        } else if (((String)id).endsWith("ROT_PITCH") || ((String)id).endsWith("fld:pitch")) {
            s = ZoneEditorScreen.tr("cinebloco.zone.f_pitch_full", new Object[0]) + ": " + ZoneEditorScreen.num(z.pitch) + "\u00b0";
            dot = -1750963;
        } else if (((String)id).endsWith("ROT_ROLL") || ((String)id).endsWith("fld:roll")) {
            s = ZoneEditorScreen.tr("cinebloco.zone.f_roll_full", new Object[0]) + ": " + ZoneEditorScreen.num(z.roll) + "\u00b0";
            dot = -12682246;
        } else if (((String)id).endsWith(":EDGE") || ((String)id).endsWith(":CORNER")) {
            s = ZoneEditorScreen.tr("cinebloco.zone.f_x", new Object[0]) + " " + ZoneEditorScreen.num(z.sx) + "  \u00b7  " + ZoneEditorScreen.tr("cinebloco.zone.f_y", new Object[0]) + " " + ZoneEditorScreen.num(z.sy) + "  \u00b7  " + ZoneEditorScreen.tr("cinebloco.zone.f_z", new Object[0]) + " " + ZoneEditorScreen.num(z.sz) + blocks;
            dot = UiTheme.accent;
        } else if (((String)id).endsWith(":RIM")) {
            s = ZoneEditorScreen.tr("cinebloco.zone.size_d", new Object[0]) + ": " + ZoneEditorScreen.num(Math.max(z.sx, z.sz)) + blocks;
            dot = UiTheme.accent;
        } else if (((String)id).endsWith(":MOVE") || ((String)id).endsWith("plan:move") || ((String)id).startsWith("drag:fld:c")) {
            s = ZoneEditorScreen.tr("cinebloco.zone.r_move", ZoneEditorScreen.num(z.cx), ZoneEditorScreen.num(z.cy), ZoneEditorScreen.num(z.cz));
            dot = UiTheme.accent;
        } else if (((String)id).endsWith(":MOVE_Y") || ((String)id).endsWith("elev:move")) {
            ft = this.floorText();
            s = "Y " + ZoneEditorScreen.num(z.cy) + (String)(ft != null ? "  \u00b7  " + ft : "");
            dot = -12146856;
        } else if (((String)id).endsWith("PX") || ((String)id).endsWith("NX") || ((String)id).endsWith("fld:sx")) {
            s = ZoneEditorScreen.tr(z.shape == SoundZone.Shape.CAIXA ? "cinebloco.zone.size_x" : "cinebloco.zone.size_d", new Object[0]) + ": " + ZoneEditorScreen.num(this.shownSize(0)) + " " + ZoneEditorScreen.tr("cinebloco.gui.blocks", new Object[0]);
            dot = -1750963;
        } else if (((String)id).endsWith("PY") || ((String)id).endsWith("NY") || ((String)id).endsWith("fld:sy")) {
            ft = this.floorText();
            s = ZoneEditorScreen.tr("cinebloco.zone.size_y", new Object[0]) + ": " + ZoneEditorScreen.num(z.sy) + " " + ZoneEditorScreen.tr("cinebloco.gui.blocks", new Object[0]) + (String)(ft != null ? "  \u00b7  " + ft : "");
            dot = -12146856;
        } else if (((String)id).endsWith("PZ") || ((String)id).endsWith("NZ") || ((String)id).endsWith("fld:sz")) {
            s = ZoneEditorScreen.tr(z.shape == SoundZone.Shape.CAIXA ? "cinebloco.zone.size_z" : "cinebloco.zone.size_d", new Object[0]) + ": " + ZoneEditorScreen.num(this.shownSize(2)) + " " + ZoneEditorScreen.tr("cinebloco.gui.blocks", new Object[0]);
            dot = -12682246;
        } else if (((String)id).equals("drag:curve") && z.custom) {
            s = ZoneEditorScreen.tr("cinebloco.zone.sec_edge", new Object[0]) + ": " + ZoneEditorScreen.hardnessText(z.hardness);
            dot = UiTheme.accent;
        } else {
            s = ZoneEditorScreen.tr("cinebloco.zone.sec_range", new Object[0]) + ": " + ZoneEditorScreen.tr("cinebloco.settings.range_value", this.draft.audioRange);
            dot = UiTheme.accent;
        }
        int tw = this.f_96547_.m_92895_((String)s) + 22;
        float x = Mth.m_14045_((int)(this.mouseX + 14), (int)4, (int)(this.f_96543_ - tw - 4));
        float y = Mth.m_14045_((int)(this.mouseY + 14), (int)4, (int)(this.f_96544_ - 18));
        g.m_280168_().m_85836_();
        g.m_280168_().m_252880_(0.0f, 0.0f, 400.0f);
        Draw.round(g, x, y, tw, 15.0f, 7.5f, -267382251);
        Draw.disc(g, x + 8.0f, y + 7.5f, 3.0f, dot);
        g.m_280056_(this.f_96547_, (String)s, (int)x + 15, (int)y + 4, -920587, false);
        g.m_280168_().m_85849_();
    }

    private void drawGizmoTip(GuiGraphics g) {
        ZoneGizmo.Grab gr = this.gizmoDrag ? ZoneGizmo.Grab.NONE : this.hoverGrab;
        ZoneGizmo.Part p = gr.part();
        long now = System.currentTimeMillis();
        if (!gr.equals(this.tipGrab)) {
            this.tipGrab = gr;
            this.tipSince = now;
        }
        if (p == ZoneGizmo.Part.NONE || now - this.tipSince < 500L) {
            return;
        }
        String key = switch (p) {
            case ZoneGizmo.Part.MOVE -> "cinebloco.zone.gizmo.move";
            case ZoneGizmo.Part.MOVE_Y -> "cinebloco.zone.gizmo.move_y";
            case ZoneGizmo.Part.EDGE -> "cinebloco.zone.gizmo.edge";
            case ZoneGizmo.Part.CORNER -> "cinebloco.zone.gizmo.corner";
            case ZoneGizmo.Part.RIM -> "cinebloco.zone.gizmo.rim";
            case ZoneGizmo.Part.ROT_YAW -> "cinebloco.zone.gizmo.rot_yaw";
            case ZoneGizmo.Part.ROT_PITCH -> "cinebloco.zone.gizmo.rot_pitch";
            case ZoneGizmo.Part.ROT_ROLL -> "cinebloco.zone.gizmo.rot_roll";
            default -> this.draft.zone.shape == SoundZone.Shape.CAIXA ? "cinebloco.zone.gizmo.face" : "cinebloco.zone.gizmo.face_round";
        };
        String s = ZoneEditorScreen.tr(key, new Object[0]);
        int tw = this.f_96547_.m_92895_(s) + 12;
        int tx = Mth.m_14045_((int)(this.mouseX - tw / 2), (int)4, (int)(this.f_96543_ - tw - 4));
        int ty = this.mouseY + 16 > this.f_96544_ - 20 ? this.mouseY - 22 : this.mouseY + 16;
        g.m_280168_().m_85836_();
        g.m_280168_().m_252880_(0.0f, 0.0f, 400.0f);
        Draw.round(g, tx, ty, tw, 14.0f, 7.0f, -232774871);
        g.m_280056_(this.f_96547_, s, tx + 6, ty + 3, -920587, false);
        g.m_280168_().m_85849_();
    }

    private void drawToast(GuiGraphics g) {
        if (this.toast == null) {
            return;
        }
        long since = System.currentTimeMillis() - this.toastAt;
        if (since > 2500L) {
            this.toast = null;
            return;
        }
        float out = since > 2100L ? 1.0f - (float)(since - 2100L) / 400.0f : 1.0f;
        String s = this.toast.getString();
        int tw = this.f_96547_.m_92895_(s) + 30;
        float x = (this.panelX - 8.0f - (float)tw) / 2.0f + 4.0f;
        float y = Math.min(this.keysTop, (float)this.f_96544_ - 8.0f) - 26.0f;
        Draw.round(g, x, y, tw, 18.0f, 9.0f, Draw.alpha(-233103579, out));
        UiTheme.icon(g, this.toastOk ? UiTheme.Icon.CHECK : UiTheme.Icon.WARNING, x + 6.0f, y + 3.0f, 12.0f, Draw.alpha(this.toastOk ? -12723068 : -19129, out));
        g.m_280056_(this.f_96547_, s, (int)x + 22, (int)y + 5, Draw.alpha(-920587, out), false);
    }

    @Override
    protected String denyKey(String id) {
        return "cinebloco.gui.no_edit";
    }

    public boolean m_6375_(double mx, double my, int button) {
        if (this.closing) {
            return true;
        }
        if (button == 1) {
            this.devicesOpen = false;
            this.startLook();
            return true;
        }
        if (button != 0) {
            return true;
        }
        CbScreen.Zone z = this.zoneAt(mx, my);
        if (this.devicesOpen && (z == null || !z.id().startsWith("dev_") && !z.id().equals("devices"))) {
            this.devicesOpen = false;
            return true;
        }
        if (z != null) {
            if (!z.enabled()) {
                return true;
            }
            long now = System.currentTimeMillis();
            if (z.id().startsWith("drag:")) {
                Grip gr = this.grips.get(z.id());
                if (gr == null) {
                    gr = this.lastGrips.get(z.id());
                }
                if (gr != null) {
                    this.gesture(z.id(), true);
                    this.drag = gr.start().start(mx, my);
                    this.drag.to().accept(mx, my);
                    this.changed();
                }
                return true;
            }
            if (z.id().startsWith("step:")) {
                this.gesture(z.id(), false);
                z.action().run();
                this.held = z.action();
                this.heldSince = now;
                this.click();
                return true;
            }
            this.click();
            z.action().run();
            return true;
        }
        ZoneGizmo.Grab p = this.gizmo.hit(mx, my);
        if (!p.is(ZoneGizmo.Part.NONE) && this.canEdit && this.draft.zone.custom && this.gizmo.begin(p, mx, my, this.draft.zone)) {
            this.gizmoDrag = true;
            this.gesture("gizmo:" + p.part() + p.index(), true);
        }
        return true;
    }

    public boolean m_7979_(double mx, double my, int button, double dx, double dy) {
        if (this.looking) {
            Minecraft mc = Minecraft.m_91087_();
            double s = (Double)mc.f_91066_.m_231964_().m_231551_() * 0.6 + 0.2;
            double k = s * s * s * 8.0 * 0.15 * mc.m_91268_().m_85449_();
            ZoneCamera.turn(dx * k, dy * k);
            return true;
        }
        if (this.gizmoDrag) {
            if (this.gizmo.drag(mx, my, this.draft.zone, ZoneEditorScreen.m_96637_(), ZoneEditorScreen.m_96639_(), ZoneEditorScreen.m_96638_(), ZoneEditorScreen.maxRange())) {
                this.changed();
            }
            return true;
        }
        if (this.drag != null) {
            this.drag.to().accept(mx, my);
            this.changed();
        }
        return true;
    }

    public boolean m_6348_(double mx, double my, int button) {
        if (button == 1) {
            this.stopLook();
            return true;
        }
        if (button == 0) {
            this.endGizmoDrag();
            this.drag = null;
            this.held = null;
        }
        return true;
    }

    public boolean m_6050_(double mx, double my, double delta) {
        if (this.closing) {
            return true;
        }
        CbScreen.Zone z = this.zoneAt(mx, my);
        if (z != null) {
            DoubleConsumer w = this.wheels.get(z.id());
            if (w != null && z.enabled()) {
                this.gesture("rodinha:" + z.id(), false);
                w.accept(delta);
                this.changed();
                return true;
            }
            if (mx >= (double)this.panelX) {
                this.scrollTarget -= (float)delta * 28.0f;
            }
            return true;
        }
        ZoneCamera.speed = Mth.m_14008_((double)(ZoneCamera.speed * (delta > 0.0 ? 1.25 : 0.8)), (double)1.0, (double)48.0);
        this.showFeedback(true, (Component)Component.m_237110_((String)"cinebloco.zone.speed", (Object[])new Object[]{ZoneEditorScreen.num((float)ZoneCamera.speed)}));
        return true;
    }

    public boolean m_7933_(int key, int scan, int mods) {
        if (this.closing) {
            return true;
        }
        if (key == 256) {
            if (this.devicesOpen) {
                this.devicesOpen = false;
            } else {
                this.finish();
            }
            return true;
        }
        if (ZoneEditorScreen.m_96637_() && !ZoneEditorScreen.m_96638_() && key == 90) {
            if (this.canEdit) {
                this.undoStep();
            }
            return true;
        }
        if (ZoneEditorScreen.m_96637_() && (key == 89 || ZoneEditorScreen.m_96638_() && key == 90)) {
            if (this.canEdit) {
                this.redoStep();
            }
            return true;
        }
        if (ZoneEditorScreen.m_96637_()) {
            if (ZoneEditorScreen.isNudge(key) && !ZoneEditorScreen.isMoveKey(key, scan) && this.canEdit && this.draft.zone.custom) {
                this.nudge(key);
            }
            return true;
        }
        switch (key) {
            case 49: 
            case 70: 
            case 321: {
                this.goView(View.AEREA);
                break;
            }
            case 50: 
            case 322: {
                this.goView(View.CIMA);
                break;
            }
            case 51: 
            case 323: {
                this.goView(View.LADO);
                break;
            }
            case 52: 
            case 324: {
                this.goView(View.DENTRO);
                break;
            }
            case 82: {
                if (!this.draft.zone.custom || !this.canEdit) break;
                this.setTool(tool == ZoneGizmo.Tool.ROTATE ? ZoneGizmo.Tool.STRETCH : ZoneGizmo.Tool.ROTATE);
                break;
            }
            default: {
                if (!ZoneEditorScreen.isNudge(key) || ZoneEditorScreen.isMoveKey(key, scan) || !this.canEdit || !this.draft.zone.custom || this.devicesOpen) break;
                this.nudge(key);
            }
        }
        return true;
    }

    private static boolean isNudge(int key) {
        return key == 265 || key == 264 || key == 263 || key == 262 || key == 266 || key == 267;
    }

    private static boolean isMoveKey(int key, int scan) {
        Options o = Minecraft.m_91087_().f_91066_;
        for (KeyMapping k : new KeyMapping[]{o.f_92085_, o.f_92087_, o.f_92086_, o.f_92088_, o.f_92089_, o.f_92090_}) {
            if (!k.m_90832_(key, scan)) continue;
            return true;
        }
        return false;
    }

    private void startLook() {
        if (this.looking) {
            return;
        }
        this.looking = true;
        GLFW.glfwSetInputMode((long)Minecraft.m_91087_().m_91268_().m_85439_(), (int)208897, (int)212995);
    }

    private void stopLook() {
        if (!this.looking) {
            return;
        }
        this.looking = false;
        GLFW.glfwSetInputMode((long)Minecraft.m_91087_().m_91268_().m_85439_(), (int)208897, (int)212993);
    }

    public void autotest(String action, String arg) {
        switch (action) {
            case "area": {
                this.setArea(!"nao".equals(arg));
                break;
            }
            case "forma": {
                this.setShape(SoundZone.Shape.valueOf(arg.toUpperCase(Locale.ROOT)));
                break;
            }
            case "dureza": {
                this.gesture("autoteste:dureza", true);
                this.draft.zone.hardness = Mth.m_14036_((float)((float)Integer.parseInt(arg) / 100.0f), (float)0.0f, (float)1.0f);
                this.changed();
                break;
            }
            case "puxar": {
                String[] a = arg.split(":");
                ZoneGizmo.Part p = ZoneGizmo.Part.valueOf(a[0]);
                float px = a.length > 1 ? Float.parseFloat(a[1]) : 40.0f;
                this.setTool(ZoneGizmo.Tool.STRETCH);
                if (!this.gizmo.layout(this.zoneCenter(), this.draft.zone, ZoneCamera.eye(), ZoneEditorScreen.look(), WorldProjector.toGui(this.base()), tool)) {
                    return;
                }
                float[] h = this.gizmo.guiOf(p);
                float[] d = this.gizmo.dirOf(p);
                if (h == null || d == null) {
                    return;
                }
                if (!this.gizmo.begin(new ZoneGizmo.Grab(p, -1), h[0], h[1], this.draft.zone)) break;
                this.gizmoDrag = true;
                this.gesture("gizmo:" + p, true);
                this.forcedX = h[0] + d[0] * px;
                this.forcedY = h[1] + d[1] * px;
                if (!this.gizmo.drag(this.forcedX, this.forcedY, this.draft.zone, false, false, false, ZoneEditorScreen.maxRange())) break;
                this.changed();
                break;
            }
            case "aresta": 
            case "canto": {
                String[] a = arg.split(":");
                ZoneGizmo.Grab gb = new ZoneGizmo.Grab("aresta".equals(action) ? ZoneGizmo.Part.EDGE : ZoneGizmo.Part.CORNER, Integer.parseInt(a[0]));
                float px = a.length > 1 ? Float.parseFloat(a[1]) : 30.0f;
                this.setTool(ZoneGizmo.Tool.STRETCH);
                if (!this.gizmo.layout(this.zoneCenter(), this.draft.zone, ZoneCamera.eye(), ZoneEditorScreen.look(), WorldProjector.toGui(this.base()), tool)) {
                    return;
                }
                float[] h = this.gizmo.guiOf(gb);
                float[] d = this.gizmo.outward(gb);
                if (h == null || d == null) {
                    return;
                }
                if (!this.gizmo.begin(gb, h[0], h[1], this.draft.zone)) break;
                this.gizmoDrag = true;
                this.gesture("gizmo:" + gb, true);
                this.forcedX = h[0] + d[0] * px;
                this.forcedY = h[1] + d[1] * px;
                if (!this.gizmo.drag(this.forcedX, this.forcedY, this.draft.zone, false, false, false, ZoneEditorScreen.maxRange())) break;
                this.changed();
                break;
            }
            case "anel": {
                String[] a = arg.split(":");
                ZoneGizmo.Part p = ZoneGizmo.Part.valueOf(a[0]);
                double deg = a.length > 1 ? Double.parseDouble(a[1]) : 45.0;
                this.setTool(ZoneGizmo.Tool.ROTATE);
                if (!this.gizmo.layout(this.zoneCenter(), this.draft.zone, ZoneCamera.eye(), ZoneEditorScreen.look(), WorldProjector.toGui(this.base()), tool)) {
                    return;
                }
                ZoneGizmo.Grab gb = new ZoneGizmo.Grab(p, -1);
                float[] h = this.gizmo.guiOf(gb);
                float[] c = WorldProjector.toGui(this.zoneCenter());
                if (h == null || c == null) {
                    return;
                }
                if (!this.gizmo.begin(gb, h[0], h[1], this.draft.zone)) break;
                this.gizmoDrag = true;
                this.gesture("gizmo:" + p, true);
                double ang = Math.atan2(h[1] - c[1], h[0] - c[0]);
                double r = Math.hypot(h[0] - c[0], h[1] - c[1]);
                double best = Double.MAX_VALUE;
                float bx = h[0];
                float by = h[1];
                for (int k = -90; k <= 90; ++k) {
                    double got;
                    SoundZone probe;
                    float ty;
                    double a2;
                    float tx;
                    if (k == 0 || !this.gizmo.drag(tx = (float)((double)c[0] + Math.cos(a2 = ang + Math.toRadians((double)k * 2.0)) * r), ty = (float)((double)c[1] + Math.sin(a2) * r), probe = this.draft.zone.copy(), false, false, false, ZoneEditorScreen.maxRange())) continue;
                    double d = p == ZoneGizmo.Part.ROT_YAW ? (double)probe.yaw : (got = p == ZoneGizmo.Part.ROT_PITCH ? (double)probe.pitch : (double)probe.roll);
                    double base0 = p == ZoneGizmo.Part.ROT_YAW ? (double)this.draft.zone.yaw : (p == ZoneGizmo.Part.ROT_PITCH ? (double)this.draft.zone.pitch : (double)this.draft.zone.roll);
                    double err = Math.abs(Mth.m_14175_((double)(got - base0 - deg)));
                    if (!(err < best)) continue;
                    best = err;
                    bx = tx;
                    by = ty;
                }
                this.forcedX = bx;
                this.forcedY = by;
                if (!this.gizmo.drag(this.forcedX, this.forcedY, this.draft.zone, false, false, false, ZoneEditorScreen.maxRange())) break;
                this.changed();
                break;
            }
            case "angulo": {
                String[] a = arg.split(":");
                float v = Float.parseFloat(a[1]);
                this.gesture("autoteste:angulo", true);
                switch (a[0]) {
                    case "yaw": {
                        this.draft.zone.yaw = Mth.m_14177_((float)v);
                        break;
                    }
                    case "pitch": {
                        this.draft.zone.pitch = Mth.m_14036_((float)v, (float)-90.0f, (float)90.0f);
                        break;
                    }
                    default: {
                        this.draft.zone.roll = Mth.m_14036_((float)v, (float)-90.0f, (float)90.0f);
                    }
                }
                this.changed();
                break;
            }
            case "reto": {
                this.straighten();
                break;
            }
            case "ferramenta": {
                this.setTool("girar".equals(arg) ? ZoneGizmo.Tool.ROTATE : ZoneGizmo.Tool.STRETCH);
                break;
            }
            case "mapa": 
            case "regua": {
                String[] a = arg.split(":");
                String id = "drag:" + ("mapa".equals(action) ? "plan:" : "elev:") + a[0];
                float px = a.length > 1 ? Float.parseFloat(a[1]) : 20.0f;
                Grip gr = this.grips.get(id);
                float[] d = this.gripDirs.get(id);
                CbScreen.Zone zz = null;
                for (CbScreen.Zone q : this.zones) {
                    if (!q.id().equals(id)) continue;
                    zz = q;
                }
                if (gr == null || d == null || zz == null) {
                    return;
                }
                float sx = zz.x() + zz.w() / 2.0f;
                float sy = zz.y() + zz.h() / 2.0f;
                this.gesture(id, true);
                this.drag = gr.start().start(sx, sy);
                this.forcedX = sx + d[0] * px;
                this.forcedY = sy + d[1] * px;
                this.drag.to().accept(this.forcedX, this.forcedY);
                this.changed();
                break;
            }
            case "soltar": {
                this.endGizmoDrag();
                this.drag = null;
                this.forcedX = Double.NaN;
                break;
            }
            case "camera": {
                float[] fArray;
                Vec3 to;
                SoundZone z = this.draft.zone;
                Vec3 c = this.zoneCenter();
                if (arg.startsWith("local:")) {
                    v1 = this.local(arg.substring(6));
                } else {
                    switch (arg) {
                        case "borda_local": {
                            v1 = this.local("0,0," + ((double)z.sz / 2.0 + (double)z.featherBlocks() / 2.0));
                            break;
                        }
                        case "dentro": {
                            v1 = c;
                            break;
                        }
                        case "borda": {
                            v1 = c.m_82520_((double)z.sx / 2.0 + (double)z.featherBlocks() / 2.0, 0.0, 0.0);
                            break;
                        }
                        case "fora": {
                            v1 = c.m_82520_((double)z.sx / 2.0 + (double)z.featherBlocks() + 3.0, 0.0, 0.0);
                            break;
                        }
                        default: {
                            v1 = to = this.aerial(c, this.focusRadius(), ZoneCamera.eye());
                        }
                    }
                }
                if ("aerea".equals(arg)) {
                    fArray = this.frame(to, c);
                } else {
                    float[] fArray2 = new float[2];
                    fArray2[0] = ZoneCamera.yaw();
                    fArray = fArray2;
                    fArray2[1] = 10.0f;
                }
                float[] r = fArray;
                ZoneCamera.flyTo(to, r[0], r[1], 1L, null);
                break;
            }
            case "vista": {
                this.goView(switch (arg) {
                    case "cima" -> View.CIMA;
                    case "lado" -> View.LADO;
                    case "dentro" -> View.DENTRO;
                    default -> View.AEREA;
                });
                break;
            }
            case "tecla": {
                this.nudge(switch (arg) {
                    case "cima" -> 265;
                    case "baixo" -> 264;
                    case "esquerda" -> 263;
                    case "direita" -> 262;
                    case "pgup" -> 266;
                    default -> 267;
                });
                break;
            }
            case "chao": {
                this.toGround();
                break;
            }
            case "aparelho": {
                BlockEntity blockEntity;
                String[] p = arg.split(",");
                BlockPos pos = new BlockPos(Integer.parseInt(p[0].trim()), Integer.parseInt(p[1].trim()), Integer.parseInt(p[2].trim()));
                Minecraft mc = Minecraft.m_91087_();
                if (mc.f_91073_ == null || !((blockEntity = mc.f_91073_.m_7702_(pos)) instanceof ScreenBlockEntity)) break;
                ScreenBlockEntity s = (ScreenBlockEntity)blockEntity;
                this.switchTo(s.controller() != null ? s.controller() : s);
                break;
            }
            case "pronto": {
                this.finish();
                break;
            }
        }
    }

    private Vec3 local(String xyz) {
        String[] p = xyz.split(",");
        double[] w = this.draft.zone.toWorld(Double.parseDouble(p[0].trim()), Double.parseDouble(p[1].trim()), Double.parseDouble(p[2].trim()));
        return this.zoneCenter().m_82520_(w[0], w[1], w[2]);
    }

    public String autotestState() {
        SoundZone z = this.draft.zone;
        Vec3 e = ZoneCamera.eye();
        Vec3 c = this.zoneCenter();
        String ft = this.floorText();
        return String.format(Locale.ROOT, "alvo=%s \u00e1rea=%s forma=%s %.1fx%.1fx%.1f centro=(%.2f,%.2f,%.2f) giro=%.0f\u00b0 incl=%.0f\u00b0/%.0f\u00b0 dureza=%.0f%% c\u00e2mera=(%.1f,%.1f,%.1f) aqui=%.2f som=%.2f ch\u00e3o=%s vista=%s ferramenta=%s desfazer=%d", new Object[]{this.be.type().id, z.custom ? "desenhada" : "alcance", z.shape, Float.valueOf(z.sx), Float.valueOf(z.sy), Float.valueOf(z.sz), Float.valueOf(z.cx), Float.valueOf(z.cy), Float.valueOf(z.cz), Float.valueOf(z.yaw), Float.valueOf(z.pitch), Float.valueOf(z.roll), Float.valueOf(z.hardness * 100.0f), e.f_82479_, e.f_82480_, e.f_82481_, Float.valueOf(z.custom ? z.factor(e.f_82479_ - c.f_82479_, e.f_82480_ - c.f_82480_, e.f_82481_ - c.f_82481_) : 1.0f), Float.valueOf(this.rt.zoneFactor()), ft == null ? "-" : ft, this.view == null ? "-" : this.view.name().toLowerCase(Locale.ROOT), tool == ZoneGizmo.Tool.ROTATE ? "girar" : "esticar", this.undoSteps.size()});
    }

    static {
        tool = ZoneGizmo.Tool.STRETCH;
    }

    private record Hear(float factor, double t, double out, double dist, int state) {
    }

    private static enum View {
        AEREA,
        CIMA,
        LADO,
        DENTRO;

    }

    private record Drag(String id, ZoneGizmo.Part part, Cursors.Shape cursor, BiConsumer<Double, Double> to) {
    }

    private record Grip(Starter start, Cursors.Shape cursor, ZoneGizmo.Part part) {
    }

    @FunctionalInterface
    private static interface Starter {
        public Drag start(double var1, double var3);
    }

    private record Plan(float ox, float oy, float s, double cx, double cz, double rx, double rz, double fx, double fz) {
        float[] at(double dx, double dz) {
            double a = (dx - this.cx) * this.rx + (dz - this.cz) * this.rz;
            double b = (dx - this.cx) * this.fx + (dz - this.cz) * this.fz;
            return new float[]{(float)((double)this.ox + a * (double)this.s), (float)((double)this.oy - b * (double)this.s)};
        }

        double[] world(double gx, double gy) {
            double a = (gx - (double)this.ox) / (double)this.s;
            double b = -(gy - (double)this.oy) / (double)this.s;
            return new double[]{this.cx + a * this.rx + b * this.fx, this.cz + a * this.rz + b * this.fz};
        }

        float[] dir(double wx, double wz) {
            double a = wx * this.rx + wz * this.rz;
            double b = wx * this.fx + wz * this.fz;
            double l = Math.max(1.0E-9, Math.hypot(a, b));
            return new float[]{(float)(a / l), (float)(-b / l)};
        }
    }

    private record Elev(float oy, float s, double mid) {
        float at(double dy) {
            return (float)((double)this.oy - (dy - this.mid) * (double)this.s);
        }
    }

    private record Field(String id, String label, int color, Supplier<Float> get, Consumer<Float> set, float min, float max, Component tip, ZoneGizmo.Part part, String unit, float step, float fine) {
        Field(String id, String label, int color, Supplier<Float> get, Consumer<Float> set, float min, float max, Component tip, ZoneGizmo.Part part) {
            this(id, label, color, get, set, min, max, tip, part, "", 0.5f, 0.5f);
        }
    }

    private record Hint(String[] caps, String label) {
    }
}

