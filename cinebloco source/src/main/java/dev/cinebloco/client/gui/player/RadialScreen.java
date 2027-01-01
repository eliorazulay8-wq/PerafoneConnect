/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.mojang.blaze3d.platform.InputConstants
 *  com.mojang.blaze3d.platform.InputConstants$Key
 *  com.mojang.blaze3d.platform.InputConstants$Type
 *  com.mojang.blaze3d.systems.RenderSystem
 *  javax.annotation.Nullable
 *  net.minecraft.client.KeyMapping
 *  net.minecraft.client.Minecraft
 *  net.minecraft.client.gui.GuiGraphics
 *  net.minecraft.client.gui.screens.Screen
 *  net.minecraft.client.resources.sounds.SimpleSoundInstance
 *  net.minecraft.client.resources.sounds.SoundInstance
 *  net.minecraft.network.chat.Component
 *  net.minecraft.resources.ResourceLocation
 *  net.minecraft.sounds.SoundEvent
 *  net.minecraft.sounds.SoundEvents
 *  org.lwjgl.glfw.GLFW
 */
package dev.cinebloco.client.gui.player;

import com.mojang.blaze3d.platform.InputConstants;
import com.mojang.blaze3d.systems.RenderSystem;
import dev.cinebloco.CineBloco;
import dev.cinebloco.block.ScreenBlockEntity;
import dev.cinebloco.client.ClientClock;
import dev.cinebloco.client.ClientMp3s;
import dev.cinebloco.client.ClientPackets;
import dev.cinebloco.client.UiHints;
import dev.cinebloco.client.gui.AimHud;
import dev.cinebloco.client.gui.Anim;
import dev.cinebloco.client.gui.Draw;
import dev.cinebloco.client.gui.UiTheme;
import dev.cinebloco.client.gui.player.PlayerScreen;
import dev.cinebloco.client.media.MediaDevice;
import dev.cinebloco.client.media.MediaManager;
import dev.cinebloco.client.media.ScreenRuntime;
import dev.cinebloco.item.TapeItem;
import dev.cinebloco.net.C2SChannelOp;
import dev.cinebloco.net.C2SControl;
import dev.cinebloco.net.C2SMp3Control;
import dev.cinebloco.net.C2SMp3Mode;
import dev.cinebloco.net.C2SOpenPlayer;
import dev.cinebloco.net.C2STapeOp;
import dev.cinebloco.net.CBNetwork;
import dev.cinebloco.screen.ControlAction;
import dev.cinebloco.screen.MediaItem;
import dev.cinebloco.screen.MediaProgram;
import dev.cinebloco.screen.ScreenGeometry;
import dev.cinebloco.screen.ScreenType;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import javax.annotation.Nullable;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import org.lwjgl.glfw.GLFW;

public class RadialScreen
extends Screen {
    private static final int CENTER = -1;
    private static final int NONE = -2;
    private static final int UP = 0;
    private static final int RIGHT = 1;
    private static final int DOWN = 2;
    private static final int LEFT = 3;
    private static final int PLASTICO = -13882062;
    private static final int BORRACHA = -9012865;
    private static final int OK_AZUL = -12158766;
    private static final int LIGAR = -3921884;
    private static final int VERDE = -11755436;
    private static final int AMARELO = -1915844;
    private static final int AZUL = -12816686;
    private static final int IR = -6939102;
    private static final ResourceLocation PERA = CineBloco.id("textures/controle/pera.png");
    private static final SoundEvent TECLA = SoundEvent.m_262824_((ResourceLocation)CineBloco.id("controle.tecla"));
    private long irAt = -4611686018427387904L;
    private final Map<String, Long> teclaAt = new HashMap<String, Long>();
    private static final long APPEAR_MS = 110L;
    private static final double HYST_PX = 6.0;
    private final Target target;
    private final InputConstants.Key holdKey;
    private final long openedAt = System.currentTimeMillis();
    private long shownAt;
    private float lastAlpha;
    private float cx;
    private float cy;
    private float zx0;
    private float zy0;
    private float zx1;
    private float zy1;
    private int lastVolumeDir = 0;
    private int hovered = -2;
    private int lastHovered = -2;
    private final Anim open = new Anim(12.0f, 0.0f);
    private final Anim[] dirHover = new Anim[]{new Anim(15.0f), new Anim(15.0f), new Anim(15.0f), new Anim(15.0f)};
    private final Anim centerHover = new Anim(15.0f);
    private final long[] flashAt = new long[5];
    private long lastActionAt;
    private String lastActionLabel = "";
    private boolean holdMode;
    private boolean actedWhileHeld;
    private boolean movedOut;
    private int volumeLocal = -1;
    private int volumeSent = -1;
    private long volumeTouchedAt;
    private long volumeSentAt;
    private int mouseX;
    private int mouseY;
    private int forcedX = Integer.MIN_VALUE;
    private int forcedY;
    private final List<float[]> chipBoxes = new ArrayList<float[]>();
    private final List<Chip> chips = new ArrayList<Chip>();
    @Nullable
    private Component toast;
    private long toastAt;
    private boolean toastOk;

    public RadialScreen(ScreenBlockEntity be, boolean viaRemote) {
        this(new BlockTarget(be, viaRemote), Minecraft.m_91087_().f_91066_.f_92095_.getKey());
    }

    private RadialScreen(Target target, InputConstants.Key holdKey) {
        super((Component)Component.m_237115_((String)"cinebloco.wheel.title"));
        this.target = target;
        this.holdKey = holdKey;
        UiTheme.accent = target.retro() ? -19129 : -10777345;
        this.holdMode = this.held();
    }

    public static RadialScreen mp3(InputConstants.Key holdKey) {
        return new RadialScreen(new Mp3Target(), holdKey);
    }

    private boolean held() {
        return RadialScreen.physicallyDown(this.holdKey);
    }

    public static boolean useHeld() {
        Minecraft mc = Minecraft.m_91087_();
        return RadialScreen.physicallyDown(mc.f_91066_.f_92095_.getKey());
    }

    public static boolean physicallyDown(InputConstants.Key k) {
        long w = Minecraft.m_91087_().m_91268_().m_85439_();
        return switch (k.m_84868_()) {
            case InputConstants.Type.MOUSE -> {
                if (GLFW.glfwGetMouseButton((long)w, (int)k.m_84873_()) == 1) {
                    yield true;
                }
                yield false;
            }
            case InputConstants.Type.KEYSYM -> {
                if (k.m_84873_() != InputConstants.f_84822_.m_84873_() && InputConstants.m_84830_((long)w, (int)k.m_84873_())) {
                    yield true;
                }
                yield false;
            }
            default -> false;
        };
    }

    private static void syncSneak() {
        Minecraft mc = Minecraft.m_91087_();
        if (((Boolean)mc.f_91066_.m_231831_().m_231551_()).booleanValue()) {
            return;
        }
        KeyMapping sneak = mc.f_91066_.f_92090_;
        boolean down = RadialScreen.physicallyDown(sneak.getKey());
        if (sneak.m_90857_() != down) {
            sneak.m_7249_(down);
        }
    }

    private void release() {
        this.holdMode = false;
        int p = this.hovered;
        if (!this.actedWhileHeld && this.movedOut && p >= 0) {
            this.activate(p, RadialScreen.m_96638_());
        } else if (!this.actedWhileHeld && !this.movedOut && this.mp3() && System.currentTimeMillis() - this.openedAt < 250L) {
            this.activate(-1, false);
        }
        this.m_7379_();
    }

    public void m_7379_() {
        if (this.shownAt > 0L && this.lastAlpha > 0.05f) {
            AimHud.wheelGhost(this, this.lastAlpha);
        }
        super.m_7379_();
    }

    @Nullable
    public ScreenBlockEntity device() {
        return this.target.device();
    }

    public boolean mp3() {
        return this.target.speaker() != null;
    }

    public boolean m_7043_() {
        return false;
    }

    protected void m_7856_() {
        this.cx = (float)this.f_96543_ / 2.0f;
        this.cy = (float)this.f_96544_ / 2.0f;
        float hw = Math.max(70.0f, (float)this.f_96543_ * 0.17f);
        float hh = Math.max(46.0f, (float)this.f_96544_ * 0.2f);
        this.zx0 = this.cx - hw;
        this.zx1 = this.cx + hw;
        this.zy0 = this.cy - hh;
        this.zy1 = this.cy + hh;
        GLFW.glfwSetInputMode((long)Minecraft.m_91087_().m_91268_().m_85439_(), (int)208897, (int)212994);
        RadialScreen.syncSneak();
    }

    private boolean channel() {
        return this.target.channel();
    }

    private boolean tape() {
        return this.target.tape();
    }

    private int volume() {
        if (this.volumeLocal >= 0 && System.currentTimeMillis() - this.volumeTouchedAt < 1500L) {
            return this.volumeLocal;
        }
        return this.target.volume();
    }

    private boolean playing() {
        return this.target.playing();
    }

    @Nullable
    private MediaItem current() {
        return this.target.current();
    }

    @Nullable
    private MediaDevice rt() {
        return this.target.runtime();
    }

    private UiTheme.Icon iconOf(int dir, boolean shift) {
        return switch (dir) {
            case 0 -> UiTheme.Icon.PLUS;
            case 2 -> UiTheme.Icon.MINUS;
            case 3 -> {
                if (!shift) {
                    yield UiTheme.Icon.PREV;
                }
                if (this.channel()) {
                    yield UiTheme.Icon.CHAN_DOWN;
                }
                yield UiTheme.Icon.REPLAY10;
            }
            default -> !shift ? UiTheme.Icon.NEXT : (this.channel() ? UiTheme.Icon.CHAN_UP : UiTheme.Icon.FORWARD10);
        };
    }

    private String labelOf(int target) {
        return switch (target) {
            case -1 -> Component.m_237115_((String)(!this.target.on() ? "cinebloco.player.power_on" : (this.playing() ? "cinebloco.wheel.pause" : "cinebloco.wheel.play"))).getString() + this.timeSuffix();
            case 0, 2 -> Component.m_237110_((String)"cinebloco.wheel.volume", (Object[])new Object[]{this.volume()}).getString();
            case 3 -> Component.m_237115_((String)"cinebloco.wheel.prev").getString();
            case 1 -> Component.m_237115_((String)"cinebloco.wheel.next").getString();
            default -> "";
        };
    }

    private String timeSuffix() {
        long dur;
        MediaDevice rt = this.rt();
        long l = dur = rt == null ? -1L : rt.durationMs();
        if (dur <= 0L) {
            return "";
        }
        return "  \u00b7  " + PlayerScreen.fmt(rt.positionMs(ClientClock.serverNow())) + " / " + PlayerScreen.fmt(dur);
    }

    private void send(ControlAction a, long v) {
        this.target.send(a, v);
    }

    private void activate(int target, boolean shift) {
        if (target == -2) {
            return;
        }
        if (this.holdMode) {
            this.actedWhileHeld = true;
        }
        this.flashAt[target == -1 ? 4 : target] = System.currentTimeMillis();
        this.apertou(null);
        switch (target) {
            case -1: {
                this.send(this.target.on() ? ControlAction.TOGGLE : ControlAction.POWER, 0L);
                break;
            }
            case 0: {
                this.lastVolumeDir = 0;
                this.volume(5);
                break;
            }
            case 2: {
                this.lastVolumeDir = 2;
                this.volume(-5);
                break;
            }
            case 1: {
                if (!shift) {
                    this.send(ControlAction.NEXT, 0L);
                    break;
                }
                if (this.channel()) {
                    this.target.zap(1);
                    break;
                }
                this.send(ControlAction.SKIP, 10000L);
                break;
            }
            case 3: {
                if (!shift) {
                    this.send(ControlAction.PREV, 0L);
                    break;
                }
                if (this.channel()) {
                    this.target.zap(-1);
                    break;
                }
                this.send(ControlAction.SKIP, -10000L);
                break;
            }
        }
        this.lastActionAt = System.currentTimeMillis();
        this.lastActionLabel = shift && (target == 3 || target == 1) ? Component.m_237115_((String)(this.channel() ? (target == 1 ? "cinebloco.wheel.chan_up" : "cinebloco.wheel.chan_down") : (target == 1 ? "cinebloco.wheel.fwd" : "cinebloco.wheel.back"))).getString() : this.labelOf(target);
    }

    private void volume(int delta) {
        this.volumeLocal = Math.max(0, Math.min(100, this.volume() + delta));
        this.volumeTouchedAt = System.currentTimeMillis();
    }

    private void mute() {
        this.send(ControlAction.MUTE, 0L);
        this.apertou("mute");
    }

    private void openPlayer() {
        this.apertou("open");
        this.target.openPlayer();
    }

    private void eject() {
        this.target.eject();
        this.apertou("eject");
        this.m_7379_();
    }

    private void power() {
        if (this.target.speaker() != null) {
            return;
        }
        boolean on = this.target.on();
        this.send(ControlAction.POWER, 0L);
        this.apertou("power");
        if (this.holdMode) {
            this.actedWhileHeld = true;
        }
        this.lastActionAt = System.currentTimeMillis();
        this.lastActionLabel = Component.m_237115_((String)(on ? "cinebloco.player.power_off" : "cinebloco.player.power_on")).getString();
    }

    private void apertou(@Nullable String id) {
        long now;
        this.irAt = now = System.currentTimeMillis();
        if (id != null) {
            this.teclaAt.put(id, now);
        }
        float tom = 0.94f + (float)(Math.random() * 0.12);
        Minecraft.m_91087_().m_91106_().m_120367_((SoundInstance)SimpleSoundInstance.m_119755_((SoundEvent)TECLA, (float)tom, (float)0.8f));
    }

    private void toggleSpeaker() {
        Boolean sp = this.target.speaker();
        if (sp == null) {
            return;
        }
        this.target.toggleSpeaker();
        this.apertou("speaker");
        this.lastActionAt = System.currentTimeMillis();
        this.lastActionLabel = Component.m_237115_((String)(sp != false ? "cinebloco.mp3.mode_phones" : "cinebloco.mp3.mode_speaker")).getString();
    }

    private void sound(float pitch, float vol) {
        Minecraft.m_91087_().m_91106_().m_120367_((SoundInstance)SimpleSoundInstance.m_119755_((SoundEvent)((SoundEvent)SoundEvents.f_12490_.m_203334_()), (float)pitch, (float)vol));
    }

    public void showFeedback(boolean ok, Component msg) {
        this.toast = msg;
        this.toastOk = ok;
        this.toastAt = System.currentTimeMillis();
    }

    public void autotest(int dir) {
        float[] fArray;
        if (dir < 0) {
            float[] fArray2 = new float[2];
            fArray2[0] = this.cx;
            fArray = fArray2;
            fArray2[1] = this.cy;
        } else {
            fArray = this.iconPos(dir);
        }
        float[] p = fArray;
        this.forcedX = (int)p[0];
        this.forcedY = (int)p[1];
    }

    public void m_86600_() {
        Minecraft mc = Minecraft.m_91087_();
        if (mc.f_91074_ == null || !this.target.alive(mc)) {
            this.m_7379_();
            return;
        }
        MediaDevice rt = this.rt();
        if (rt != null) {
            rt.focus();
        }
        RadialScreen.syncSneak();
        long now = System.currentTimeMillis();
        if (this.volumeLocal >= 0 && this.volumeLocal != this.volumeSent && now - this.volumeSentAt >= 140L) {
            this.send(ControlAction.VOLUME, this.volumeLocal);
            this.volumeSent = this.volumeLocal;
            this.volumeSentAt = now;
        }
    }

    public void m_7861_() {
        GLFW.glfwSetInputMode((long)Minecraft.m_91087_().m_91268_().m_85439_(), (int)208897, (int)212993);
        super.m_7861_();
    }

    public void m_280273_(GuiGraphics g) {
    }

    public void m_88315_(GuiGraphics g, int mx, int my, float pt) {
        float o;
        if (this.forcedX != Integer.MIN_VALUE) {
            mx = this.forcedX;
            my = this.forcedY;
        }
        this.mouseX = mx;
        this.mouseY = my;
        int n = this.hovered = this.overChip(mx, my) >= 0 ? -2 : this.pick(mx, my);
        if (this.hovered >= 0) {
            this.movedOut = true;
        }
        if (this.holdMode && this.forcedX == Integer.MIN_VALUE && !this.held()) {
            this.release();
            return;
        }
        long now = System.currentTimeMillis();
        if (this.shownAt == 0L) {
            if (this.holdMode && !this.movedOut && now - this.openedAt < 110L && this.forcedX == Integer.MIN_VALUE) {
                return;
            }
            this.shownAt = now;
            UiHints.wheelOpened();
        }
        this.lastAlpha = o = Draw.ease(this.open.to(1.0f));
        if (this.hovered != this.lastHovered) {
            if (this.hovered >= 0 && o > 0.6f) {
                this.sound(1.9f, 0.06f);
            }
            this.lastHovered = this.hovered;
        }
        this.drawZones(g, o);
        this.drawMiddle(g, o);
        this.drawTexts(g, o);
        this.drawChips(g, o);
        this.drawToast(g);
        if (this.forcedX == Integer.MIN_VALUE) {
            Draw.disc(g, mx, my, 3.4f, Draw.alpha(-1728053248, o));
            Draw.disc(g, mx, my, 2.2f, Draw.alpha(-1, o));
        }
    }

    private int pick(double mx, double my) {
        if (this.hovered != -2 && this.inZone(this.hovered, mx, my, 6.0)) {
            return this.hovered;
        }
        if (this.inZone(-1, mx, my, 0.0)) {
            return -1;
        }
        for (int d = 0; d < 4; ++d) {
            if (!this.inZone(d, mx, my, 0.0)) continue;
            return d;
        }
        return -1;
    }

    private boolean inZone(int z, double mx, double my, double slack) {
        if (z == -1) {
            return mx >= (double)this.zx0 - slack && mx <= (double)this.zx1 + slack && my >= (double)this.zy0 - slack && my <= (double)this.zy1 + slack;
        }
        if (z < 0) {
            return false;
        }
        float[] p = this.zone(z);
        for (int i = 0; i < 4; ++i) {
            float bx = p[(2 * i + 2) % 8];
            float ax = p[2 * i];
            double ex = bx - ax;
            float ay = p[2 * i + 1];
            float by = p[(2 * i + 3) % 8];
            double ey = by - ay;
            double len = Math.max(1.0E-6, Math.hypot(ex, ey));
            if (!((ex * (my - (double)ay) - ey * (mx - (double)ax)) / len < -slack)) continue;
            return false;
        }
        return true;
    }

    private float[] zone(int d) {
        float[] fArray;
        float w = this.f_96543_;
        float h = this.f_96544_;
        switch (d) {
            case 0: {
                float[] fArray2 = new float[8];
                fArray2[0] = 0.0f;
                fArray2[1] = 0.0f;
                fArray2[2] = w;
                fArray2[3] = 0.0f;
                fArray2[4] = this.zx1;
                fArray2[5] = this.zy0;
                fArray2[6] = this.zx0;
                fArray = fArray2;
                fArray2[7] = this.zy0;
                break;
            }
            case 1: {
                float[] fArray3 = new float[8];
                fArray3[0] = w;
                fArray3[1] = 0.0f;
                fArray3[2] = w;
                fArray3[3] = h;
                fArray3[4] = this.zx1;
                fArray3[5] = this.zy1;
                fArray3[6] = this.zx1;
                fArray = fArray3;
                fArray3[7] = this.zy0;
                break;
            }
            case 2: {
                float[] fArray4 = new float[8];
                fArray4[0] = w;
                fArray4[1] = h;
                fArray4[2] = 0.0f;
                fArray4[3] = h;
                fArray4[4] = this.zx0;
                fArray4[5] = this.zy1;
                fArray4[6] = this.zx1;
                fArray = fArray4;
                fArray4[7] = this.zy1;
                break;
            }
            default: {
                float[] fArray5 = new float[8];
                fArray5[0] = 0.0f;
                fArray5[1] = h;
                fArray5[2] = 0.0f;
                fArray5[3] = 0.0f;
                fArray5[4] = this.zx0;
                fArray5[5] = this.zy0;
                fArray5[6] = this.zx0;
                fArray = fArray5;
                fArray5[7] = this.zy1;
            }
        }
        return fArray;
    }

    private float[] iconPos(int d) {
        float[] fArray;
        switch (d) {
            case 0: {
                float[] fArray2 = new float[2];
                fArray2[0] = this.cx;
                fArray = fArray2;
                fArray2[1] = Math.max(26.0f, this.zy0 * 0.42f);
                break;
            }
            case 1: {
                float[] fArray3 = new float[2];
                fArray3[0] = (float)this.f_96543_ - Math.max(34.0f, ((float)this.f_96543_ - this.zx1) * 0.42f);
                fArray = fArray3;
                fArray3[1] = this.cy;
                break;
            }
            case 2: {
                float[] fArray4 = new float[2];
                fArray4[0] = this.cx;
                fArray = fArray4;
                fArray4[1] = (float)this.f_96544_ - Math.max(50.0f, ((float)this.f_96544_ - this.zy1) * 0.52f);
                break;
            }
            default: {
                float[] fArray5 = new float[2];
                fArray5[0] = Math.max(34.0f, this.zx0 * 0.42f);
                fArray = fArray5;
                fArray5[1] = this.cy;
            }
        }
        return fArray;
    }

    public void renderGhost(GuiGraphics g, float a) {
        if (a < 0.02f) {
            return;
        }
        this.drawZones(g, a);
        this.drawMiddle(g, a);
    }

    private void drawZones(GuiGraphics g, float o) {
        long now = System.currentTimeMillis();
        boolean shift = RadialScreen.m_96638_();
        for (int d = 0; d < 4; ++d) {
            float h = this.dirHover[d].to(this.hovered == d ? 1.0f : 0.0f);
            float flash = Math.max(0.0f, 1.0f - (float)(now - this.flashAt[d]) / 260.0f);
            float lit = Math.max(h, flash);
            int outer = Draw.alpha(Draw.mix(973802511, 0x2EFFFFFF, lit), o);
            int inner = Draw.alpha(Draw.mix(0, 0xCFFFFFF, lit), o);
            Draw.quad(g, this.zone(d), new int[]{outer, outer, inner, inner});
            float[] c = this.iconPos(d);
            float kw = 34.0f;
            float kh = 26.0f;
            float is = 14.0f;
            float ty = RadialScreen.tecla(g, c[0] - kw / 2.0f, c[1] - kh / 2.0f, kw, kh, 7.0f, -9012865, Math.max(h * 0.45f, flash), o);
            UiTheme.Icon ic = this.iconOf(d, shift);
            UiTheme.icon(g, ic, c[0] - is / 2.0f + 0.7f, ty + (kh - is) / 2.0f + 0.7f, is, Draw.alpha(0x66000000, o));
            UiTheme.icon(g, ic, c[0] - is / 2.0f, ty + (kh - is) / 2.0f, is, Draw.alpha(-134217729, o));
            String label = this.zoneLabel(d, shift);
            g.m_280056_(this.f_96547_, label, (int)(c[0] - (float)this.f_96547_.m_92895_(label) / 2.0f), (int)(c[1] + kh / 2.0f + 5.0f), Draw.alpha(Draw.mix(-1275068417, -1, lit), o), true);
            long since = now - this.volumeTouchedAt;
            if (d != 0 && d != 2 || d != this.lastVolumeDir || this.volumeLocal < 0 || since >= 1500L) continue;
            float va = (since < 1100L ? 1.0f : 1.0f - (float)(since - 1100L) / 400.0f) * o;
            float bw = 56.0f;
            float bx = c[0] - bw / 2.0f;
            float by = c[1] + kh / 2.0f + 17.0f;
            Draw.round(g, bx, by, bw, 3.0f, 1.5f, Draw.alpha(0x40FFFFFF, va));
            int v = this.volume();
            if (v <= 0) continue;
            Draw.round(g, bx, by, bw * (float)v / 100.0f, 3.0f, 1.5f, Draw.alpha(this.target.muted() ? -9736072 : UiTheme.accent, va));
        }
        int line = Draw.alpha(0x1FFFFFFF, o);
        Draw.line(g, 0.0f, 0.0f, this.zx0, this.zy0, 1.0f, line);
        Draw.line(g, this.f_96543_, 0.0f, this.zx1, this.zy0, 1.0f, line);
        Draw.line(g, this.f_96543_, this.f_96544_, this.zx1, this.zy1, 1.0f, line);
        Draw.line(g, 0.0f, this.f_96544_, this.zx0, this.zy1, 1.0f, line);
    }

    private String zoneLabel(int d, boolean shift) {
        boolean recent = this.volumeLocal >= 0 && System.currentTimeMillis() - this.volumeTouchedAt < 1500L;
        return switch (d) {
            case 0 -> {
                if (recent) {
                    yield Component.m_237110_((String)"cinebloco.wheel.volume", (Object[])new Object[]{this.volume()}).getString();
                }
                yield Component.m_237115_((String)"cinebloco.wheel.vol_up").getString();
            }
            case 2 -> {
                if (recent) {
                    yield Component.m_237110_((String)"cinebloco.wheel.volume", (Object[])new Object[]{this.volume()}).getString();
                }
                yield Component.m_237115_((String)"cinebloco.wheel.vol_down").getString();
            }
            case 3 -> Component.m_237115_((String)(!shift ? "cinebloco.wheel.prev" : (this.channel() ? "cinebloco.wheel.chan_down" : "cinebloco.wheel.back"))).getString();
            default -> Component.m_237115_((String)(!shift ? "cinebloco.wheel.next" : (this.channel() ? "cinebloco.wheel.chan_up" : "cinebloco.wheel.fwd"))).getString();
        };
    }

    private void drawMiddle(GuiGraphics g, float o) {
        float h = this.centerHover.to(this.hovered == -1 ? 1.0f : 0.0f);
        float flash = Math.max(0.0f, 1.0f - (float)(System.currentTimeMillis() - this.flashAt[4]) / 240.0f);
        MediaDevice rt = this.rt();
        if (rt != null && rt.status() == ScreenRuntime.Status.LOADING) {
            Draw.spinner(g, this.cx, this.cy, 9.0f, 2.2f, Draw.alpha(-1, o));
            return;
        }
        Draw.glow(g, this.cx, this.cy + 1.0f, 20.0f, Draw.alpha(0x59000000, o));
        float r = 11.0f;
        float is = 12.0f;
        float ty = RadialScreen.tecla(g, this.cx - r, this.cy - r, 2.0f * r, 2.0f * r, r, this.target.on() ? -12158766 : -3921884, Math.max(h * 0.45f, flash), o);
        UiTheme.Icon ic = !this.target.on() ? UiTheme.Icon.POWER : (this.playing() ? UiTheme.Icon.PAUSE : UiTheme.Icon.PLAY);
        float ix = this.cx - is / 2.0f + (ic == UiTheme.Icon.PLAY ? 0.8f : 0.0f);
        float iy = ty + r - is / 2.0f;
        UiTheme.icon(g, ic, ix + 0.6f, iy + 0.6f, is, Draw.alpha(0x59000000, o));
        UiTheme.icon(g, ic, ix, iy, is, Draw.alpha(-83886081, o));
    }

    private static int sh(int c, float k) {
        int r = Math.min(255, Math.round((float)(c >> 16 & 0xFF) * k));
        int gr = Math.min(255, Math.round((float)(c >> 8 & 0xFF) * k));
        int b = Math.min(255, Math.round((float)(c & 0xFF) * k));
        return c & 0xFF000000 | r << 16 | gr << 8 | b;
    }

    private static float tecla(GuiGraphics g, float x, float y, float w, float h, float r, int base, float aperta, float o) {
        float alto = 2.4f * (1.0f - Math.min(1.0f, aperta));
        Draw.round(g, x - 0.6f, y + 0.9f, w + 1.2f, h + 1.2f, r + 0.6f, Draw.alpha(0x66000000, o));
        Draw.round(g, x, y, w, h, r, Draw.alpha(RadialScreen.sh(base, 0.58f), o));
        float ty = y - alto;
        Draw.round(g, x, ty, w, h, r, Draw.alpha(RadialScreen.sh(base, 1.14f), o), Draw.alpha(RadialScreen.sh(base, 0.9f), o));
        Draw.round(g, x + r * 0.7f, ty + 0.7f, w - r * 1.4f, 1.0f, 0.5f, Draw.alpha(0x47FFFFFF, o));
        return ty;
    }

    private void drawTexts(GuiGraphics g, float o) {
        String label;
        String rtTitle;
        MediaItem cur = this.current();
        MediaDevice rt = this.rt();
        String string = rtTitle = rt == null ? "" : rt.title();
        String title = cur == null ? Component.m_237115_((String)(this.mp3() ? "cinebloco.mp3.empty" : "cinebloco.player.nothing")).getString() : (!cur.title().isEmpty() ? cur.title() : (rtTitle.isEmpty() ? PlayerScreen.pretty(cur.url()) : rtTitle));
        title = Draw.ellipsize(this.f_96547_, title, (int)Math.min((float)(this.f_96543_ - 40), (this.zx1 - this.zx0) * 1.4f));
        String sub = this.timeSuffix().replace("  \u00b7  ", "");
        ScreenBlockEntity dev = this.target.device();
        if (dev != null && !dev.settings().name.isBlank()) {
            sub = sub.isEmpty() ? dev.displayName().getString() : dev.displayName().getString() + "  \u00b7  " + sub;
        }
        float ty = this.zy0 - (float)(sub.isEmpty() ? 16 : 27);
        if (!sub.isEmpty()) {
            sub = Draw.ellipsize(this.f_96547_, sub, (int)Math.min((float)(this.f_96543_ - 40), (this.zx1 - this.zx0) * 1.4f));
        }
        float vw = Math.max(this.f_96547_.m_92895_(title), sub.isEmpty() ? 0 : this.f_96547_.m_92895_(sub)) + 16;
        float vh = sub.isEmpty() ? 14.0f : 25.0f;
        Draw.round(g, this.cx - vw / 2.0f, ty - 3.0f, vw, vh, 5.0f, Draw.alpha(-938207976, o));
        Draw.outline(g, this.cx - vw / 2.0f, ty - 3.0f, vw, vh, 5.0f, 1.0f, Draw.alpha(0x1FFFFFFF, o));
        g.m_280056_(this.f_96547_, title, (int)(this.cx - (float)this.f_96547_.m_92895_(title) / 2.0f), (int)ty, Draw.alpha(-218103809, o), false);
        if (!sub.isEmpty()) {
            g.m_280056_(this.f_96547_, sub, (int)(this.cx - (float)this.f_96547_.m_92895_(sub) / 2.0f), (int)ty + 11, Draw.alpha(UiTheme.accent, o * 0.92f), false);
        }
        String string2 = label = System.currentTimeMillis() - this.lastActionAt < 900L ? this.lastActionLabel : "";
        if (!label.isEmpty()) {
            int lw = this.f_96547_.m_92895_(label) + 16;
            float lx = this.cx - (float)lw / 2.0f;
            float ly = this.zy1 - 22.0f;
            Draw.round(g, lx, ly, lw, 14.0f, 7.0f, Draw.alpha(-871559406, o));
            g.m_280056_(this.f_96547_, label, (int)lx + 8, (int)ly + 3, Draw.alpha(-1, o), false);
        }
    }

    private void drawChips(GuiGraphics g, float o) {
        this.chips.clear();
        this.chipBoxes.clear();
        boolean muted = this.target.muted();
        Boolean speaker = this.target.speaker();
        if (speaker == null) {
            this.chips.add(new Chip("power", UiTheme.Icon.POWER, Component.m_237115_((String)(this.target.on() ? "cinebloco.player.power_off" : "cinebloco.player.power_on")).getString(), "L", -3921884, this::power));
        }
        this.chips.add(new Chip("mute", muted ? UiTheme.Icon.VOLUME : UiTheme.Icon.MUTE, Component.m_237115_((String)(muted ? "cinebloco.wheel.unmute" : "cinebloco.wheel.mute")).getString(), "M", -9012865, this::mute));
        this.chips.add(new Chip("open", UiTheme.Icon.QUEUE, Component.m_237115_((String)"cinebloco.wheel.open").getString(), "P", -11755436, this::openPlayer));
        if (this.target.ejectable()) {
            this.chips.add(new Chip("eject", UiTheme.Icon.EJECT, Component.m_237115_((String)"cinebloco.wheel.eject").getString(), "X", -1915844, this::eject));
        }
        if (speaker != null) {
            this.chips.add(new Chip("speaker", speaker != false ? UiTheme.Icon.SPEAKER : UiTheme.Icon.HEADPHONES, Component.m_237115_((String)(speaker != false ? "cinebloco.wheel.speaker" : "cinebloco.wheel.phones")).getString(), "F", -12816686, this::toggleSpeaker));
        }
        float kw = 16.0f;
        float kh = 13.0f;
        float gap = 10.0f;
        float pad = 9.0f;
        float irW = 6.0f;
        float peraW = 13.0f;
        float ph = 27.0f;
        float[] widths = new float[this.chips.size()];
        float total = pad + irW + 10.0f + 10.0f + peraW + pad - gap;
        for (int i = 0; i < this.chips.size(); ++i) {
            Chip c = this.chips.get(i);
            widths[i] = kw + 5.0f + (float)this.f_96547_.m_92895_(c.label()) + 5.0f + (float)this.f_96547_.m_92895_(c.key());
            total += widths[i] + gap;
        }
        float px = this.cx - total / 2.0f;
        float py = this.zy1 + 6.0f;
        long now = System.currentTimeMillis();
        Draw.shadow(g, px, py, total, ph, 8.0f, 5, (int)(12.0f * o));
        Draw.round(g, px, py, total, ph, 8.0f, Draw.alpha(RadialScreen.sh(-13882062, 1.16f), o), Draw.alpha(RadialScreen.sh(-13882062, 0.9f), o));
        Draw.outline(g, px, py, total, ph, 8.0f, 1.0f, Draw.alpha(0x1AFFFFFF, o));
        Draw.round(g, px + 8.0f, py + 1.0f, total - 16.0f, 1.0f, 0.5f, Draw.alpha(0x26FFFFFF, o));
        float ir = Math.max(0.0f, 1.0f - (float)(now - this.irAt) / 220.0f);
        float ix = px + pad;
        float iy = py + ph / 2.0f - 6.0f;
        if (ir > 0.0f) {
            Draw.glow(g, ix + irW / 2.0f, iy + 6.0f, 16.0f, Draw.alpha(-54750, o * ir * 0.55f));
        }
        Draw.round(g, ix, iy, irW, 12.0f, 2.0f, Draw.alpha(Draw.mix(RadialScreen.sh(-6939102, 1.1f), -42418, ir), o), Draw.alpha(Draw.mix(RadialScreen.sh(-6939102, 0.6f), -2084822, ir), o));
        Draw.round(g, ix + 1.0f, iy + 1.5f, 1.2f, 4.0f, 0.6f, Draw.alpha(0x40FFFFFF, o));
        float x = ix + irW + 10.0f;
        for (int i = 0; i < this.chips.size(); ++i) {
            boolean travada;
            Chip c = this.chips.get(i);
            float w = widths[i];
            boolean hv = (float)this.mouseX >= x - 4.0f && (float)this.mouseX < x + w + 4.0f && (float)this.mouseY >= py && (float)this.mouseY < py + ph;
            boolean bl = travada = c.id().equals("mute") && muted || c.id().equals("speaker") && Boolean.TRUE.equals(speaker);
            float aperta = Math.max(travada ? 0.85f : (hv ? 0.45f : 0.0f), Math.max(0.0f, 1.0f - (float)(now - this.teclaAt.getOrDefault(c.id(), 0L)) / 180.0f));
            float ky = py + (ph - kh) / 2.0f + 1.2f;
            float ty = RadialScreen.tecla(g, x, ky, kw, kh, 3.5f, c.cor(), aperta, o);
            int simbolo = c.cor() == -1915844 ? -13882062 : -1;
            UiTheme.icon(g, c.icon(), x + (kw - 9.0f) / 2.0f, ty + (kh - 9.0f) / 2.0f, 9.0f, Draw.alpha(simbolo, o));
            float tx = x + kw + 5.0f;
            float txy = py + ph / 2.0f - 4.0f;
            g.m_280056_(this.f_96547_, c.label(), (int)tx, (int)txy, Draw.alpha(hv ? -1 : -520093697, o), false);
            g.m_280056_(this.f_96547_, c.key(), (int)(tx + (float)this.f_96547_.m_92895_(c.label()) + 5.0f), (int)txy, Draw.alpha(0x73FFFFFF, o), false);
            this.chipBoxes.add(new float[]{x - 4.0f, py, w + 8.0f, ph});
            x += w + gap;
        }
        g.m_280262_();
        RenderSystem.enableBlend();
        g.m_280246_(1.0f, 1.0f, 1.0f, o);
        g.m_280168_().m_85836_();
        g.m_280168_().m_252880_(px + total - pad - peraW, py + (ph - peraW) / 2.0f, 0.0f);
        g.m_280168_().m_85841_(peraW / 32.0f, peraW / 32.0f, 1.0f);
        g.m_280163_(PERA, 0, 0, 0.0f, 0.0f, 32, 32, 32, 32);
        g.m_280168_().m_85849_();
        g.m_280262_();
        g.m_280246_(1.0f, 1.0f, 1.0f, 1.0f);
    }

    private int overChip(double mx, double my) {
        for (int i = 0; i < this.chipBoxes.size(); ++i) {
            float[] b = this.chipBoxes.get(i);
            if (!(mx >= (double)b[0]) || !(mx < (double)(b[0] + b[2])) || !(my >= (double)b[1]) || !(my < (double)(b[1] + b[3]))) continue;
            return i;
        }
        return -1;
    }

    private void drawToast(GuiGraphics g) {
        if (this.toast == null) {
            return;
        }
        long since = System.currentTimeMillis() - this.toastAt;
        if (since > 2600L) {
            this.toast = null;
            return;
        }
        float a = since > 2200L ? 1.0f - (float)(since - 2200L) / 400.0f : 1.0f;
        String s = this.toast.getString();
        int tw = this.f_96547_.m_92895_(s) + 28;
        float x = this.cx - (float)tw / 2.0f;
        float y = 16.0f;
        Draw.round(g, x, y, tw, 18.0f, 9.0f, Draw.alpha(-233103579, a));
        UiTheme.icon(g, this.toastOk ? UiTheme.Icon.CHECK : UiTheme.Icon.WARNING, x + 6.0f, y + 3.0f, 12.0f, Draw.alpha(this.toastOk ? -12723068 : -19129, a));
        g.m_280056_(this.f_96547_, s, (int)x + 21, (int)y + 5, Draw.alpha(-920587, a), false);
    }

    public boolean m_6375_(double mx, double my, int button) {
        int chip = this.overChip(mx, my);
        if (chip >= 0) {
            this.chips.get(chip).action().run();
            return true;
        }
        int p = this.pick(mx, my);
        if (p == -2) {
            this.m_7379_();
            return true;
        }
        if (button == 1 && p == -1) {
            this.m_7379_();
            return true;
        }
        this.activate(p, RadialScreen.m_96638_());
        return true;
    }

    public boolean m_6348_(double mx, double my, int button) {
        if (this.holdMode && !this.held()) {
            this.release();
            return true;
        }
        return super.m_6348_(mx, my, button);
    }

    public boolean m_6050_(double mx, double my, double delta) {
        this.activate(delta > 0.0 ? 0 : 2, false);
        return true;
    }

    public boolean m_7933_(int key, int scan, int mods) {
        Minecraft mc = Minecraft.m_91087_();
        boolean shift = RadialScreen.m_96638_();
        switch (key) {
            case 87: 
            case 265: {
                this.activate(0, false);
                break;
            }
            case 83: 
            case 264: {
                this.activate(2, false);
                break;
            }
            case 68: 
            case 262: {
                this.activate(1, shift);
                break;
            }
            case 65: 
            case 263: {
                this.activate(3, shift);
                break;
            }
            case 32: {
                this.activate(-1, false);
                break;
            }
            case 257: 
            case 335: {
                this.activate(this.hovered == -2 ? -1 : this.hovered, shift);
                break;
            }
            case 77: {
                this.mute();
                break;
            }
            case 80: 
            case 258: {
                this.openPlayer();
                break;
            }
            case 88: {
                if (!this.target.ejectable()) break;
                this.eject();
                break;
            }
            case 70: {
                this.toggleSpeaker();
                break;
            }
            case 76: {
                this.power();
                break;
            }
            default: {
                if (key == 256 || mc.f_91066_.f_92092_.m_90832_(key, scan)) {
                    this.m_7379_();
                    return true;
                }
                return super.m_7933_(key, scan, mods);
            }
        }
        return true;
    }

    @Nullable
    private static MediaItem currentOf(@Nullable MediaProgram p) {
        if (p == null || !p.hasMedia()) {
            return null;
        }
        int i = p.index();
        return i >= 0 && i < p.items().size() ? p.items().get(i) : null;
    }

    private record BlockTarget(ScreenBlockEntity be, boolean viaRemote) implements Target
    {
        @Override
        public MediaDevice runtime() {
            return MediaManager.runtime(this.be);
        }

        @Override
        public boolean alive(Minecraft mc) {
            if (this.be.m_58901_()) {
                return false;
            }
            return this.viaRemote || mc.f_91074_ == null || ScreenGeometry.distance(this.be.interactionBounds(), mc.f_91074_.m_20299_(1.0f)) <= 12.0;
        }

        @Override
        public boolean on() {
            return this.be.isOn();
        }

        @Override
        public boolean playing() {
            MediaProgram p = this.runtime().program();
            return p != null && p.hasMedia() && p.clock().playing() && this.be.isOn();
        }

        @Override
        public MediaItem current() {
            if (this.tape() && !this.be.hasPendrive()) {
                String url = TapeItem.url(this.be.tape());
                return url.isEmpty() ? null : new MediaItem(url, TapeItem.title(this.be.tape()), 0L);
            }
            return RadialScreen.currentOf(this.runtime().program());
        }

        @Override
        public int volume() {
            return Math.round(this.be.settings().volume * 100.0f);
        }

        @Override
        public boolean muted() {
            return this.be.settings().muted;
        }

        @Override
        public boolean channel() {
            return this.be.source() == ScreenBlockEntity.Source.CHANNEL;
        }

        @Override
        public boolean tape() {
            return this.be.source() == ScreenBlockEntity.Source.TAPE;
        }

        @Override
        public boolean ejectable() {
            return this.tape() || this.be.hasTablet();
        }

        @Override
        public boolean showsVideo() {
            return this.be.type().hasScreen();
        }

        @Override
        public boolean retro() {
            return this.be.type().line == ScreenType.Line.RETRO;
        }

        @Override
        public void send(ControlAction a, long v) {
            CBNetwork.sendToServer(new C2SControl(this.be.m_58899_(), a, v));
        }

        @Override
        public void zap(int dir) {
            CBNetwork.sendToServer(C2SChannelOp.zap(this.be.m_58899_(), dir));
        }

        @Override
        public void openPlayer() {
            CBNetwork.sendToServer(new C2SOpenPlayer(this.be.m_58899_()));
        }

        @Override
        public void eject() {
            CBNetwork.sendToServer(new C2STapeOp(this.be.m_58899_()));
        }

        @Override
        public Boolean speaker() {
            return null;
        }

        @Override
        public void toggleSpeaker() {
        }

        @Override
        public ScreenBlockEntity device() {
            return this.be;
        }
    }

    private static interface Target {
        @Nullable
        public MediaDevice runtime();

        public boolean alive(Minecraft var1);

        public boolean on();

        public boolean playing();

        @Nullable
        public MediaItem current();

        public int volume();

        public boolean muted();

        public boolean channel();

        public boolean tape();

        public boolean ejectable();

        public boolean showsVideo();

        public boolean retro();

        public void send(ControlAction var1, long var2);

        public void zap(int var1);

        public void openPlayer();

        public void eject();

        @Nullable
        public Boolean speaker();

        public void toggleSpeaker();

        @Nullable
        public ScreenBlockEntity device();
    }

    private static final class Mp3Target
    implements Target {
        private Mp3Target() {
        }

        @Nullable
        private static ClientMp3s.View view() {
            return ClientMp3s.mine();
        }

        @Override
        public MediaDevice runtime() {
            return MediaManager.myMp3();
        }

        @Override
        public boolean alive(Minecraft mc) {
            return Mp3Target.view() != null;
        }

        @Override
        public boolean on() {
            return true;
        }

        @Override
        public boolean playing() {
            ClientMp3s.View v = Mp3Target.view();
            return v != null && v.state().program.hasMedia() && v.state().program.clock().playing();
        }

        @Override
        public MediaItem current() {
            ClientMp3s.View v = Mp3Target.view();
            return v == null ? null : RadialScreen.currentOf(v.state().program);
        }

        @Override
        public int volume() {
            ClientMp3s.View v = Mp3Target.view();
            return v == null ? 0 : Math.round(v.state().volume * 100.0f);
        }

        @Override
        public boolean muted() {
            ClientMp3s.View v = Mp3Target.view();
            return v != null && v.state().muted;
        }

        @Override
        public boolean channel() {
            return false;
        }

        @Override
        public boolean tape() {
            return false;
        }

        @Override
        public boolean ejectable() {
            return false;
        }

        @Override
        public boolean showsVideo() {
            return false;
        }

        @Override
        public boolean retro() {
            return false;
        }

        @Override
        public void send(ControlAction a, long v) {
            CBNetwork.sendToServer(new C2SMp3Control(a, v));
        }

        @Override
        public void zap(int dir) {
        }

        @Override
        public void openPlayer() {
            ClientPackets.openMp3Player();
        }

        @Override
        public void eject() {
        }

        @Override
        public Boolean speaker() {
            ClientMp3s.View v = Mp3Target.view();
            return v != null && v.state().speaker;
        }

        @Override
        public void toggleSpeaker() {
            ClientMp3s.View v = Mp3Target.view();
            if (v != null) {
                CBNetwork.sendToServer(new C2SMp3Mode(!v.state().speaker, v.state().range));
            }
        }

        @Override
        public ScreenBlockEntity device() {
            return null;
        }
    }

    private record Chip(String id, UiTheme.Icon icon, String label, String key, int cor, Runnable action) {
    }
}

