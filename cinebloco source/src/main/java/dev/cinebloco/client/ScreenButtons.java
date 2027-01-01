/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.mojang.blaze3d.platform.InputConstants$Key
 *  com.mojang.blaze3d.platform.InputConstants$Type
 *  com.mojang.blaze3d.systems.RenderSystem
 *  com.mojang.blaze3d.vertex.PoseStack
 *  javax.annotation.Nullable
 *  net.minecraft.client.KeyMapping
 *  net.minecraft.client.Minecraft
 *  net.minecraft.client.gui.Font
 *  net.minecraft.client.gui.GuiGraphics
 *  net.minecraft.client.resources.sounds.SimpleSoundInstance
 *  net.minecraft.client.resources.sounds.SoundInstance
 *  net.minecraft.core.BlockPos
 *  net.minecraft.core.GlobalPos
 *  net.minecraft.core.Vec3i
 *  net.minecraft.network.chat.Component
 *  net.minecraft.resources.ResourceLocation
 *  net.minecraft.sounds.SoundEvent
 *  net.minecraft.sounds.SoundEvents
 *  net.minecraft.util.Mth
 *  net.minecraft.world.InteractionHand
 *  net.minecraft.world.entity.Entity
 *  net.minecraft.world.item.ItemStack
 *  net.minecraft.world.level.ClipContext
 *  net.minecraft.world.level.ClipContext$Block
 *  net.minecraft.world.level.ClipContext$Fluid
 *  net.minecraft.world.level.block.entity.BlockEntity
 *  net.minecraft.world.phys.BlockHitResult
 *  net.minecraft.world.phys.HitResult$Type
 *  net.minecraft.world.phys.Vec3
 *  net.minecraftforge.api.distmarker.Dist
 *  net.minecraftforge.client.event.InputEvent$MouseButton$Pre
 *  net.minecraftforge.client.event.InputEvent$MouseScrollingEvent
 *  net.minecraftforge.client.event.RegisterKeyMappingsEvent
 *  net.minecraftforge.client.settings.IKeyConflictContext
 *  net.minecraftforge.client.settings.KeyConflictContext
 *  net.minecraftforge.eventbus.api.SubscribeEvent
 *  net.minecraftforge.fml.common.Mod$EventBusSubscriber
 *  net.minecraftforge.fml.common.Mod$EventBusSubscriber$Bus
 *  org.joml.Matrix4f
 */
package dev.cinebloco.client;

import com.mojang.blaze3d.platform.InputConstants;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.PoseStack;
import dev.cinebloco.CineBloco;
import dev.cinebloco.block.ScreenBlockEntity;
import dev.cinebloco.channel.Channel;
import dev.cinebloco.client.ClientChannels;
import dev.cinebloco.client.ClientClock;
import dev.cinebloco.client.UiHints;
import dev.cinebloco.client.gui.Anim;
import dev.cinebloco.client.gui.Draw;
import dev.cinebloco.client.gui.UiTheme;
import dev.cinebloco.client.media.MediaManager;
import dev.cinebloco.client.media.ScreenRuntime;
import dev.cinebloco.client.peraos.Glifo;
import dev.cinebloco.client.render.UsbMenu;
import dev.cinebloco.client.render.WorldProjector;
import dev.cinebloco.config.CBConfig;
import dev.cinebloco.item.RemoteItem;
import dev.cinebloco.item.TapeItem;
import dev.cinebloco.net.C2SControl;
import dev.cinebloco.net.C2SOpenPlayer;
import dev.cinebloco.net.C2STapeOp;
import dev.cinebloco.net.CBNetwork;
import dev.cinebloco.screen.AccessMode;
import dev.cinebloco.screen.ControlAction;
import dev.cinebloco.screen.MediaItem;
import dev.cinebloco.screen.MediaProgram;
import dev.cinebloco.screen.ScreenAccess;
import dev.cinebloco.screen.ScreenGeometry;
import dev.cinebloco.screen.ScreenSettings;
import dev.cinebloco.screen.ScreenType;
import dev.cinebloco.screen.WallInfo;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import javax.annotation.Nullable;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.core.BlockPos;
import net.minecraft.core.GlobalPos;
import net.minecraft.core.Vec3i;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.InputEvent;
import net.minecraftforge.client.event.RegisterKeyMappingsEvent;
import net.minecraftforge.client.settings.IKeyConflictContext;
import net.minecraftforge.client.settings.KeyConflictContext;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import org.joml.Matrix4f;

public final class ScreenButtons {
    public static final KeyMapping KEY = new KeyMapping("key.cinebloco.screen_buttons", (IKeyConflictContext)KeyConflictContext.IN_GAME, InputConstants.Type.KEYSYM, 341, "key.categories.cinebloco");
    private static final float CANVAS_H = 100.0f;
    private static final int YT_RED = -65485;
    private static final int BRANCO = -1;
    private static final int TINTA = -15724262;
    private static final int VERDE_TUBO = -8585334;
    private static final Tema TEMA_TV = new Tema(-12723264, -349557965, -1447184, -1447184, -15724262, -1, -1, 0x59FFFFFF, 0, true);
    private static final Tema TEMA_TELAO = new Tema(-870325, -349492172, -1447184, -1447184, -15724262, -14758, -14758, 1722317100, 0, true);
    private static final Tema TEMA_QUADRO = new Tema(-2534101, -1728053248, -1, -922917, -14014942, -1, -14014942, -4015966, -922917, false);
    private static final Tema TEMA_PROJETOR = new Tema(-7562241, -653258216, -1, -7562241, -15724262, -1, -1, 0x59FFFFFF, 0, true);
    private static final Tema TEMA_PC_CLARO = new Tema(-13665034, -336202249, -14869215, -13665034, -1, -1, -1, 0x59FFFFFF, 0, true);
    private static final Tema TEMA_PC_ESCURO = new Tema(-12743681, -349821140, -855308, -12743681, -1, -1, -1, 0x59FFFFFF, 0, true);
    private static final Tema TEMA_TUBO = new Tema(-8585334, -653981690, -8585334, -653981690, -8585334, -8585334, -8585334, 1501364106, 0, true);
    private static final SoundEvent TECLA = SoundEvent.m_262824_((ResourceLocation)CineBloco.id("controle.tecla"));
    private static final long SEND_EVERY_MS = 150L;
    private static final long LOCAL_MS = 1500L;
    private static final long GRACE_MS = 260L;
    private static final double MARGIN = 0.07;
    @Nullable
    private static ScreenBlockEntity target;
    @Nullable
    private static ScreenBlockEntity shown;
    private static BlockPos sendPos;
    private static Button hover;
    private static float seekFrac;
    private static float volFrac;
    private static long lastHitAt;
    private static final Anim SHOWN;
    private static final Map<Button, Anim> HOVERS;
    private static Button flash;
    private static long flashAt;
    private static boolean swallowRelease;
    private static int volLocal;
    private static int volPending;
    private static long volTouchedAt;
    private static long volSentAt;
    private static BlockPos volPos;
    private static boolean dragSeek;
    @Nullable
    private static ScreenBlockEntity dragTarget;
    private static BlockPos dragPos;
    private static float dragFrac;
    private static boolean dragVolume;
    @Nullable
    private static UsbMenu.Hit usbHover;
    @Nullable
    private static UsbMenu.Layout usbLayout;

    private ScreenButtons() {
    }

    private static Tema tema(ScreenBlockEntity be) {
        return switch (be.type()) {
            case ScreenType.TV -> TEMA_TV;
            case ScreenType.TELAO -> TEMA_TELAO;
            case ScreenType.QUADRO -> TEMA_QUADRO;
            case ScreenType.PROJETOR -> TEMA_PROJETOR;
            case ScreenType.MONITOR -> TEMA_PC_CLARO;
            case ScreenType.TV_CRT -> TEMA_TUBO;
            default -> TEMA_PC_ESCURO;
        };
    }

    @Nullable
    private static Glifo glifo(UiTheme.Icon i) {
        return switch (i) {
            case UiTheme.Icon.PLAY -> Glifo.PLAY;
            case UiTheme.Icon.PAUSE -> Glifo.PAUSA;
            case UiTheme.Icon.PREV -> Glifo.ANTERIOR;
            case UiTheme.Icon.NEXT -> Glifo.PROXIMO;
            case UiTheme.Icon.POWER -> Glifo.LIGAR;
            case UiTheme.Icon.QUEUE -> Glifo.FILA;
            case UiTheme.Icon.PLAYLIST -> Glifo.USB;
            case UiTheme.Icon.MUTE -> Glifo.MUDO;
            case UiTheme.Icon.VOL_LOW, UiTheme.Icon.VOL_HIGH -> Glifo.VOLUME;
            default -> null;
        };
    }

    public static boolean visible() {
        return target != null;
    }

    public static void frame(Minecraft mc, float pt) {
        boolean keyDown;
        ScreenButtons.flushVolume();
        if (mc.f_91080_ != null) {
            dragSeek = false;
            dragVolume = false;
            swallowRelease = false;
        }
        if (dragSeek && ScreenButtons.dragging(mc, pt)) {
            return;
        }
        if (dragVolume && ScreenButtons.draggingVolume(mc, pt)) {
            return;
        }
        ScreenBlockEntity found = null;
        double fu = 0.0;
        double fv = 0.0;
        double best = Double.MAX_VALUE;
        Vec3[] fc = null;
        BlockPos fpos = null;
        boolean bl = keyDown = mc.f_91074_ != null && mc.f_91073_ != null && mc.f_91080_ == null && !mc.f_91066_.f_92062_ && !mc.f_91074_.m_5833_() && !KEY.m_90862_() && KEY.m_90857_();
        if (keyDown) {
            Vec3 eye = mc.f_91074_.m_20299_(pt);
            Vec3 dir = mc.f_91074_.m_20252_(pt);
            double maxReach = Math.max(ScreenButtons.handReach(), ScreenButtons.remoteReach()) + 1.0;
            HashSet<ScreenBlockEntity> seen = new HashSet<ScreenBlockEntity>();
            for (ScreenBlockEntity any : MediaManager.loaded()) {
                BlockPos via;
                double m;
                double reach;
                ScreenBlockEntity be;
                if (any.m_58901_() || any.m_58904_() != mc.f_91073_ || !seen.add(be = any.controller() != null ? any.controller() : any) || !be.type().hasScreen() || (reach = ScreenGeometry.distance(be.interactionBounds(), eye)) > maxReach) continue;
                Vec3[] c = ScreenButtons.corners(be);
                double[] h = c == null ? null : ScreenButtons.plane(c, eye, dir);
                double d = m = be == target ? 0.07 : 0.0;
                if (h == null || h[0] < -m || h[0] > 1.0 + m || h[1] < -m || h[1] > 1.0 + m || h[2] >= best || (via = ScreenButtons.viaPos(mc, be, reach)) == null || ScreenButtons.blocked(mc, be, eye, dir, h[2])) continue;
                best = h[2];
                found = be;
                fu = Mth.m_14008_((double)h[0], (double)0.0, (double)1.0);
                fv = Mth.m_14008_((double)h[1], (double)0.0, (double)1.0);
                fc = c;
                fpos = via;
            }
        }
        long now = System.currentTimeMillis();
        if (found == null) {
            if (keyDown && target != null && !target.m_58901_() && now - lastHitAt < 260L) {
                hover = Button.NONE;
                return;
            }
            target = null;
            hover = Button.NONE;
            usbHover = null;
            return;
        }
        lastHitAt = now;
        target = found;
        shown = found;
        sendPos = fpos;
        if (UsbMenu.showing(found)) {
            UsbMenu.Layout ul;
            usbLayout = ul = UsbMenu.layout(found, 100.0f * ScreenButtons.aspectOf(fc), 100.0f);
            usbHover = ScreenButtons.canControl(found) ? UsbMenu.hitAt(ul, (float)(fu * (double)ul.cw()), (float)(fv * (double)ul.ch())) : null;
            hover = usbHover != null ? Button.USB : Button.NONE;
            return;
        }
        usbHover = null;
        Layout l = ScreenButtons.layout(found, 100.0f * ScreenButtons.aspectOf(fc), 100.0f);
        hover = ScreenButtons.hitButton(l, (float)(fu * (double)l.cw()), (float)(fv * (double)l.ch()));
    }

    @Nullable
    static Vec3[] corners(ScreenBlockEntity be) {
        ScreenSettings s;
        ScreenType type = be.type();
        ScreenType.Rect r = ScreenGeometry.rect(type, s = MediaManager.runtime(be).settings());
        if (r == null) {
            return null;
        }
        boolean back = type.projects();
        WallInfo w = be.wall();
        int col = w != null ? w.col() : 0;
        int row = w != null ? w.row() : 0;
        int cols = w != null ? w.cols() : 1;
        int rows = w != null ? w.rows() : 1;
        double x0 = (double)r.x0() / 16.0;
        double x1 = (double)r.x1() / 16.0;
        double y0 = (double)r.y0() / 16.0;
        double y1 = (double)r.y1() / 16.0;
        double ax0 = back ? x0 : 1.0 - x1;
        double ax1 = back ? x1 : (double)cols - x0;
        double ay0 = 1.0 - y1;
        double ay1 = (double)rows - y0;
        double[][] view = new double[][]{{ax0, ay0}, {ax1, ay0}, {ax1, ay1}, {ax0, ay1}};
        double rot = w == null ? Math.toRadians(back ? (double)(-s.rotation) : (double)s.rotation) : 0.0;
        double pcx = (double)(r.x0() + r.x1()) / 2.0;
        double pcy = (double)(r.y0() + r.y1()) / 2.0;
        Vec3[] out = new Vec3[4];
        for (int i = 0; i < 4; ++i) {
            double mx = (back ? view[i][0] : (double)(col + 1) - view[i][0]) * 16.0;
            double my = ((double)(row + 1) - view[i][1]) * 16.0;
            if (rot != 0.0) {
                double dx = mx - pcx;
                double dy = my - pcy;
                double c = Math.cos(rot);
                double sn = Math.sin(rot);
                mx = pcx + dx * c - dy * sn;
                my = pcy + dx * sn + dy * c;
            }
            out[i] = ScreenGeometry.screenToWorld(be.m_58899_(), be.facing(), type, mx, my, r.z());
        }
        return out;
    }

    @Nullable
    private static double[] plane(Vec3[] c, Vec3 eye, Vec3 dir) {
        Vec3 ey;
        Vec3 o = c[0];
        Vec3 ex = c[1].m_82546_(o);
        Vec3 n = ex.m_82537_(ey = c[3].m_82546_(o));
        double denom = dir.m_82526_(n);
        if (denom < 1.0E-6) {
            return null;
        }
        double t = o.m_82546_(eye).m_82526_(n) / denom;
        if (!(t > 0.0)) {
            return null;
        }
        Vec3 p = eye.m_82549_(dir.m_82490_(t)).m_82546_(o);
        return new double[]{p.m_82526_(ex) / ex.m_82556_(), p.m_82526_(ey) / ey.m_82556_(), t};
    }

    private static boolean dragging(Minecraft mc, float pt) {
        double[] h;
        ScreenBlockEntity be = dragTarget;
        if (be == null || be.m_58901_() || mc.f_91074_ == null) {
            dragSeek = false;
            return false;
        }
        Vec3[] c = ScreenButtons.corners(be);
        double[] dArray = h = c == null ? null : ScreenButtons.plane(c, mc.f_91074_.m_20299_(pt), mc.f_91074_.m_20252_(pt));
        if (h != null) {
            Layout l = ScreenButtons.layout(be, 100.0f * ScreenButtons.aspectOf(c), 100.0f);
            dragFrac = Mth.m_14036_((float)((float)((h[0] * (double)l.cw() - (double)l.barX0()) / (double)(l.barX1() - l.barX0()))), (float)0.0f, (float)1.0f);
        }
        target = be;
        shown = be;
        sendPos = dragPos;
        hover = Button.SEEK;
        return true;
    }

    private static boolean draggingVolume(Minecraft mc, float pt) {
        double[] h;
        ScreenBlockEntity be = dragTarget;
        if (be == null || be.m_58901_() || mc.f_91074_ == null) {
            dragVolume = false;
            return false;
        }
        Vec3[] c = ScreenButtons.corners(be);
        double[] dArray = h = c == null ? null : ScreenButtons.plane(c, mc.f_91074_.m_20299_(pt), mc.f_91074_.m_20252_(pt));
        if (h != null) {
            Layout l = ScreenButtons.layout(be, 100.0f * ScreenButtons.aspectOf(c), 100.0f);
            ScreenButtons.setVolume(Mth.m_14036_((float)((float)((h[0] * (double)l.cw() - (double)l.volX0()) / (double)(l.volX1() - l.volX0()))), (float)0.0f, (float)1.0f), dragPos);
        }
        target = be;
        shown = be;
        sendPos = dragPos;
        hover = Button.VOLUME;
        return true;
    }

    private static void setVolume(float frac, BlockPos pos) {
        volLocal = Math.round(frac * 100.0f);
        volTouchedAt = System.currentTimeMillis();
        volPending = volLocal;
        volPos = pos;
        ScreenButtons.flushVolume();
    }

    private static int volumeShown(ScreenBlockEntity be) {
        return volLocal >= 0 && System.currentTimeMillis() - volTouchedAt < 1500L ? volLocal : Math.round(be.settings().volume * 100.0f);
    }

    private static UiTheme.Icon volumeIcon(ScreenBlockEntity be) {
        int v = ScreenButtons.volumeShown(be);
        return be.settings().muted || v == 0 ? UiTheme.Icon.MUTE : (v < 50 ? UiTheme.Icon.VOL_LOW : UiTheme.Icon.VOL_HIGH);
    }

    private static void finishDrag() {
        ScreenBlockEntity be = dragTarget;
        dragSeek = false;
        if (be == null || be.m_58901_()) {
            return;
        }
        long dur = MediaManager.runtime(be).durationMs();
        if (dur > 0L) {
            CBNetwork.sendToServer(new C2SControl(dragPos, ControlAction.SEEK, (long)(dragFrac * (float)dur)));
        }
    }

    private static float aspectOf(Vec3[] c) {
        double h = c[3].m_82554_(c[0]);
        return (float)Mth.m_14008_((double)(c[1].m_82554_(c[0]) / Math.max(1.0E-6, h)), (double)0.25, (double)5.0);
    }

    private static boolean blocked(Minecraft mc, ScreenBlockEntity be, Vec3 eye, Vec3 dir, double t) {
        ScreenBlockEntity s;
        BlockHitResult r = mc.f_91073_.m_45547_(new ClipContext(eye, eye.m_82549_(dir.m_82490_(t)), ClipContext.Block.OUTLINE, ClipContext.Fluid.NONE, (Entity)mc.f_91074_));
        if (r.m_6662_() != HitResult.Type.BLOCK || r.m_82450_().m_82554_(eye) >= t - 0.35) {
            return false;
        }
        BlockEntity blockEntity = mc.f_91073_.m_7702_(r.m_82425_());
        return !(blockEntity instanceof ScreenBlockEntity && ((s = (ScreenBlockEntity)blockEntity) == be || s.controller() == be));
    }

    private static double handReach() {
        return CBConfig.safe(CBConfig.INTERACT_DISTANCE, 12).intValue();
    }

    private static double remoteReach() {
        return CBConfig.safe(CBConfig.REMOTE_RANGE, 48).intValue();
    }

    @Nullable
    private static BlockPos viaPos(Minecraft mc, ScreenBlockEntity be, double reach) {
        if (reach <= ScreenButtons.handReach()) {
            return be.m_58899_();
        }
        for (InteractionHand hand : InteractionHand.values()) {
            ScreenBlockEntity rb;
            BlockPos bp;
            BlockEntity blockEntity;
            Optional<GlobalPos> g;
            ItemStack held = mc.f_91074_.m_21120_(hand);
            if (!(held.m_41720_() instanceof RemoteItem) || (g = RemoteItem.boundTarget(held)).isEmpty() || !g.get().m_122640_().equals((Object)mc.f_91073_.m_46472_()) || !((blockEntity = mc.f_91073_.m_7702_(bp = g.get().m_122646_())) instanceof ScreenBlockEntity) || (rb = (ScreenBlockEntity)blockEntity) != be && rb.controller() != be || !(mc.f_91074_.m_20182_().m_82554_(Vec3.m_82512_((Vec3i)bp)) <= ScreenButtons.remoteReach())) continue;
            return bp;
        }
        return null;
    }

    public static boolean canControl(ScreenBlockEntity be) {
        Minecraft mc = Minecraft.m_91087_();
        if (mc.f_91074_ == null || mc.f_91074_.m_5833_()) {
            return false;
        }
        if (mc.f_91074_.m_20310_(2)) {
            return true;
        }
        UUID me = mc.f_91074_.m_20148_();
        if (be.source() == ScreenBlockEntity.Source.CHANNEL) {
            Channel c = be.channelId().isEmpty() ? null : ClientChannels.get(be.channelId());
            return c != null && (c.owner != null && c.owner.equals(me) || c.mode != AccessMode.PRIVADO);
        }
        ScreenAccess a = be.access();
        return a.isOwner(me) || a.isTrusted(me) || a.mode != AccessMode.PRIVADO;
    }

    private static Layout layout(ScreenBlockEntity be, float cw, float ch) {
        float s = Math.min(ch, cw / 1.5f);
        float pad = 0.055f * s;
        ScreenRuntime rt = MediaManager.runtime(be);
        MediaProgram p = rt.program();
        boolean on = be.isOn();
        boolean media = on && p != null && p.hasMedia();
        boolean playing = media && p.clock().playing();
        boolean tape = be.source() == ScreenBlockEntity.Source.TAPE && !be.hasPendrive();
        ArrayList<Spot> spots = new ArrayList<Spot>();
        boolean ctl = ScreenButtons.canControl(be);
        float rS = 0.052f * s;
        float rowY = ch - pad - rS;
        float barY = rowY - rS - 0.06f * s;
        float volX0 = pad + 2.0f * rS + 0.03f * s;
        float volX1 = volX0 + 0.24f * s;
        if (ctl) {
            spots.add(new Spot(Button.MUTE, pad + rS, rowY, rS, ScreenButtons.volumeIcon(be)));
            spots.add(new Spot(Button.PLAYER, cw - pad - rS, rowY, rS, UiTheme.Icon.QUEUE));
            if (be.hasPendrive() && be.type().hasScreen()) {
                spots.add(new Spot(Button.USB_MENU, cw - pad - 3.4f * rS, rowY, rS, UiTheme.Icon.PLAYLIST));
            }
            float cy = ch / 2.0f - 0.03f * s;
            spots.add(new Spot(Button.PLAY, cw / 2.0f, cy, 0.15f * s, !on ? UiTheme.Icon.POWER : (!media ? UiTheme.Icon.QUEUE : (playing ? UiTheme.Icon.PAUSE : UiTheme.Icon.PLAY))));
            if (media && !tape) {
                float gap = Math.min(0.42f * s, cw * 0.3f);
                spots.add(new Spot(Button.PREV, cw / 2.0f - gap, cy, 0.105f * s, UiTheme.Icon.PREV));
                spots.add(new Spot(Button.NEXT, cw / 2.0f + gap, cy, 0.105f * s, UiTheme.Icon.NEXT));
            }
        }
        long dur = rt.durationMs();
        return new Layout(cw, ch, s, pad, spots, ctl && media && dur > 0L, media && dur == 0L, pad, cw - pad, barY, rowY, volX0, volX1, ctl);
    }

    private static Button hitButton(Layout l, float x, float y) {
        for (Spot sp : l.spots()) {
            if (!(Math.hypot(x - sp.x(), y - sp.y()) <= (double)(sp.r() * 1.2f))) continue;
            return sp.button();
        }
        float tol = 0.03f * l.s();
        if (l.vol() && Math.abs(y - l.rowY()) <= 0.055f * l.s() && x >= l.volX0() - tol && x <= l.volX1() + tol) {
            volFrac = Mth.m_14036_((float)((x - l.volX0()) / (l.volX1() - l.volX0())), (float)0.0f, (float)1.0f);
            return Button.VOLUME;
        }
        if (l.bar() && Math.abs(y - l.barY()) <= 0.045f * l.s() && x >= l.barX0() - tol && x <= l.barX1() + tol) {
            seekFrac = Mth.m_14036_((float)((x - l.barX0()) / (l.barX1() - l.barX0())), (float)0.0f, (float)1.0f);
            return Button.SEEK;
        }
        return Button.NONE;
    }

    public static boolean press(Minecraft mc) {
        ScreenBlockEntity be = target;
        if (be == null) {
            return false;
        }
        Button b = hover;
        if (b != Button.NONE && ScreenButtons.canControl(be)) {
            if (b == Button.SEEK) {
                dragSeek = true;
                dragTarget = be;
                dragPos = sendPos;
                dragFrac = seekFrac;
            } else if (b == Button.VOLUME) {
                dragVolume = true;
                dragTarget = be;
                dragPos = sendPos;
                ScreenButtons.setVolume(volFrac, sendPos);
            } else {
                ScreenButtons.act(be, b);
            }
            flash = b;
            flashAt = System.currentTimeMillis();
            boolean moderno = be.type().line == ScreenType.Line.MODERN;
            mc.m_91106_().m_120367_((SoundInstance)(moderno ? SimpleSoundInstance.m_119755_((SoundEvent)TECLA, (float)1.0f, (float)0.45f) : SimpleSoundInstance.m_119755_((SoundEvent)((SoundEvent)SoundEvents.f_12490_.m_203334_()), (float)1.3f, (float)0.25f)));
            UiHints.screenButtonsUsed();
        }
        return true;
    }

    private static void act(ScreenBlockEntity be, Button b) {
        ScreenRuntime rt = MediaManager.runtime(be);
        MediaProgram p = rt.program();
        boolean media = be.isOn() && p != null && p.hasMedia();
        switch (b) {
            case PLAY: {
                if (!be.isOn()) {
                    ScreenButtons.send(ControlAction.POWER, 0L);
                    break;
                }
                if (!media) {
                    CBNetwork.sendToServer(new C2SOpenPlayer(sendPos));
                    break;
                }
                ScreenButtons.send(ControlAction.TOGGLE, 0L);
                break;
            }
            case PREV: {
                ScreenButtons.send(ControlAction.PREV, 0L);
                break;
            }
            case NEXT: {
                ScreenButtons.send(ControlAction.NEXT, 0L);
                break;
            }
            case MUTE: {
                if (!be.settings().muted && ScreenButtons.volumeShown(be) == 0) {
                    ScreenButtons.setVolume(0.5f, sendPos);
                    break;
                }
                ScreenButtons.send(ControlAction.MUTE, 0L);
                break;
            }
            case PLAYER: {
                CBNetwork.sendToServer(new C2SOpenPlayer(sendPos));
                break;
            }
            case USB_MENU: {
                CBNetwork.sendToServer(new C2STapeOp(sendPos, 3, 0));
                break;
            }
            case USB: {
                ScreenButtons.actUsb();
                break;
            }
        }
    }

    private static void actUsb() {
        C2STapeOp msg;
        UsbMenu.Hit h = usbHover;
        UsbMenu.Layout l = usbLayout;
        if (h == null || l == null) {
            return;
        }
        switch (h.kind()) {
            default: {
                throw new IncompatibleClassChangeError();
            }
            case ITEM: {
                C2STapeOp c2STapeOp = new C2STapeOp(sendPos, 1, h.index());
                break;
            }
            case PLAY_ALL: {
                C2STapeOp c2STapeOp = new C2STapeOp(sendPos, 1, 0);
                break;
            }
            case RESUME: {
                C2STapeOp c2STapeOp = new C2STapeOp(sendPos, 2, 0);
                break;
            }
            case PREV_PAGE: {
                C2STapeOp c2STapeOp;
                if (l.page() > 0) {
                    c2STapeOp = new C2STapeOp(sendPos, 4, l.page() - 1);
                    break;
                }
                c2STapeOp = null;
                break;
            }
            case NEXT_PAGE: {
                C2STapeOp c2STapeOp;
                if (l.page() < l.pages() - 1) {
                    c2STapeOp = new C2STapeOp(sendPos, 4, l.page() + 1);
                    break;
                }
                c2STapeOp = null;
                break;
            }
            case EJECT: {
                C2STapeOp c2STapeOp = msg = new C2STapeOp(sendPos);
            }
        }
        if (msg != null) {
            CBNetwork.sendToServer(msg);
        }
    }

    private static void send(ControlAction a, long value) {
        CBNetwork.sendToServer(new C2SControl(sendPos, a, value));
    }

    private static boolean scroll(double delta) {
        ScreenBlockEntity be = target;
        if (be == null || !ScreenButtons.canControl(be)) {
            return false;
        }
        long now = System.currentTimeMillis();
        int base = volLocal >= 0 && now - volTouchedAt < 1500L ? volLocal : Math.round(be.settings().volume * 100.0f);
        ScreenButtons.setVolume((float)Mth.m_14045_((int)(base + (delta > 0.0 ? 5 : -5)), (int)0, (int)100) / 100.0f, sendPos);
        return true;
    }

    private static void flushVolume() {
        if (volPending < 0 || System.currentTimeMillis() - volSentAt < 150L) {
            return;
        }
        CBNetwork.sendToServer(new C2SControl(volPos, ControlAction.VOLUME, volPending));
        volSentAt = System.currentTimeMillis();
        volPending = -1;
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    public static void render(GuiGraphics g, float pt, int sw, int sh) {
        ScreenBlockEntity be;
        Minecraft mc = Minecraft.m_91087_();
        float a = Draw.ease(SHOWN.to(target != null ? 1.0f : 0.0f));
        ScreenBlockEntity screenBlockEntity = be = target != null ? target : shown;
        if (a < 0.02f || be == null || be.m_58901_() || mc.f_91066_.f_92062_ || mc.f_91080_ != null) {
            return;
        }
        Vec3[] c = ScreenButtons.corners(be);
        if (c == null) {
            return;
        }
        float[][] p = new float[4][];
        for (int i = 0; i < 4; ++i) {
            p[i] = WorldProjector.toGui(c[i]);
            if (p[i] != null) continue;
            return;
        }
        float ch = 100.0f;
        float cw = 100.0f * ScreenButtons.aspectOf(c);
        Matrix4f m = ScreenButtons.homography(p, cw, ch);
        if (m == null) {
            return;
        }
        g.m_280262_();
        PoseStack mv = RenderSystem.getModelViewStack();
        mv.m_85836_();
        mv.m_252931_(m);
        RenderSystem.applyModelViewMatrix();
        ScreenButtons.layersOnTop();
        try {
            if (UsbMenu.showing(be)) {
                ScreenButtons.drawUsb(g, mc.f_91062_, be, UsbMenu.layout(be, cw, ch), a, System.currentTimeMillis());
            } else {
                ScreenButtons.drawCanvas(g, mc.f_91062_, be, ScreenButtons.layout(be, cw, ch), a);
            }
            g.m_280262_();
        }
        finally {
            RenderSystem.depthMask((boolean)true);
            RenderSystem.depthFunc((int)515);
            mv.m_85849_();
            RenderSystem.applyModelViewMatrix();
        }
    }

    private static void layersOnTop() {
        RenderSystem.depthFunc((int)519);
        RenderSystem.depthMask((boolean)false);
    }

    @Nullable
    private static Matrix4f homography(float[][] q, float cw, float ch) {
        double x0 = q[0][0];
        double y0 = q[0][1];
        double x1 = q[1][0];
        double y1 = q[1][1];
        double x2 = q[2][0];
        double y2 = q[2][1];
        double x3 = q[3][0];
        double y3 = q[3][1];
        double dx1 = x1 - x2;
        double dx2 = x3 - x2;
        double dx3 = x0 - x1 + x2 - x3;
        double dy1 = y1 - y2;
        double dy2 = y3 - y2;
        double dy3 = y0 - y1 + y2 - y3;
        double gg = 0.0;
        double hh = 0.0;
        if (Math.abs(dx3) > 1.0E-6 || Math.abs(dy3) > 1.0E-6) {
            double den = dx1 * dy2 - dx2 * dy1;
            if (Math.abs(den) < 1.0E-9) {
                return null;
            }
            gg = (dx3 * dy2 - dx2 * dy3) / den;
            hh = (dx1 * dy3 - dx3 * dy1) / den;
        }
        double a = x1 - x0 + gg * x1;
        double b = x3 - x0 + hh * x3;
        double d = y1 - y0 + gg * y1;
        double e = y3 - y0 + hh * y3;
        return new Matrix4f((float)(a / (double)cw), (float)(d / (double)cw), 0.0f, (float)(gg / (double)cw), (float)(b / (double)ch), (float)(e / (double)ch), 0.0f, (float)(hh / (double)ch), 0.0f, 0.0f, 1.0f, 0.0f, (float)x0, (float)y0, 0.0f, 1.0f);
    }

    private static void drawCanvas(GuiGraphics g, Font font, ScreenBlockEntity be, Layout l, float a) {
        float cw = l.cw();
        float ch = l.ch();
        float s = l.s();
        float pad = l.pad();
        ScreenRuntime rt = MediaManager.runtime(be);
        long now = System.currentTimeMillis();
        Tema t = ScreenButtons.tema(be);
        boolean placa = t.placa() != 0 && !l.spots().isEmpty();
        Draw.round(g, 0.0f, 0.0f, cw, ch, 0.0f, Draw.alpha(0x47000000, a));
        Draw.round(g, 0.0f, 0.0f, cw, ch * 0.3f, 0.0f, Draw.alpha(-1946157056, a), 0);
        if (placa) {
            float py = l.barY() - 0.055f * s;
            float ph = ch - 0.4f * pad - py;
            float px = 0.4f * pad;
            float pw = cw - 0.8f * pad;
            Draw.round(g, px + 0.012f * s, py + 0.02f * s, pw, ph, 0.03f * s, Draw.alpha(0x55000000, a));
            Draw.round(g, px, py, pw, ph, 0.03f * s, Draw.alpha(t.placa(), a));
        } else {
            Draw.round(g, 0.0f, ch * 0.55f, cw, ch * 0.45f, 0.0f, 0, Draw.alpha(-872415232, a));
        }
        ScreenButtons.text(g, font, ScreenButtons.titleOf(be, rt), pad, pad + 0.05f * s, 0.075f * s, cw - 2.0f * pad, t.texto(), a, -1);
        if (l.spots().isEmpty()) {
            float is = 0.16f * s;
            UiTheme.icon(g, UiTheme.Icon.LOCK, cw / 2.0f - is / 2.0f, ch / 2.0f - is, is, Draw.alpha(-419430401, a));
            ScreenButtons.text(g, font, Component.m_237115_((String)"cinebloco.gui.no_control").getString(), cw / 2.0f, ch / 2.0f + 0.07f * s, 0.06f * s, cw - 2.0f * pad, -1, a, 0);
            return;
        }
        for (Spot sp : l.spots()) {
            ScreenButtons.drawSpot(g, sp, t, a, now);
        }
        if (l.bar()) {
            boolean drag = dragSeek && dragTarget == be;
            long dur = rt.durationMs();
            long pos = Math.min(dur, rt.positionMs(ClientClock.serverNow()));
            float frac = drag ? dragFrac : Mth.m_14036_((float)((float)pos / (float)dur), (float)0.0f, (float)1.0f);
            float at = drag ? dragFrac : seekFrac;
            long shownPos = drag ? (long)(dragFrac * (float)dur) : pos;
            float h = ScreenButtons.anim(Button.SEEK).to(hover == Button.SEEK || drag ? 1.0f : 0.0f);
            float th = (0.024f + 0.016f * h) * s;
            float bw = l.barX1() - l.barX0();
            float by = l.barY() - th / 2.0f;
            Draw.round(g, l.barX0(), by, bw, th, th / 2.0f, Draw.alpha(t.trilho(), a));
            if (h > 0.01f && !drag) {
                Draw.round(g, l.barX0(), by, bw * at, th, th / 2.0f, Draw.alpha(placa ? 0x40000000 : 0x40FFFFFF, a * h));
            }
            Draw.round(g, l.barX0(), by, Math.max(th, bw * frac), th, th / 2.0f, Draw.alpha(t.realce(), a));
            Draw.disc(g, l.barX0() + bw * frac, l.barY(), (0.03f + 0.022f * h) * s, Draw.alpha(placa ? t.linha() : Draw.mix(t.realce(), -1, 0.55f), a));
            String time = ScreenButtons.fmt(shownPos) + " / " + ScreenButtons.fmt(dur);
            float ts = 0.058f * s;
            ScreenButtons.text(g, font, time, l.volX1() + 0.05f * s, l.rowY(), ts, cw - l.volX1() - 0.2f * s, t.linha(), a, -1, !placa);
            if (h > 0.01f) {
                String jump = ScreenButtons.fmt((long)(at * (float)dur));
                float jw = (float)font.m_92895_(jump) * ts / 9.0f + 0.05f * s;
                float jy = l.barY() - 0.19f * s;
                float hx = Mth.m_14036_((float)(l.barX0() + bw * at), (float)(pad + jw / 2.0f), (float)(cw - pad - jw / 2.0f));
                Draw.round(g, hx - jw / 2.0f, jy - ts * 0.8f, jw, ts * 1.6f, ts * 0.8f, Draw.alpha(-653258219, a * h));
                ScreenButtons.text(g, font, jump, hx, jy, ts, cw, -1, a * h, 0);
            }
        } else if (l.live()) {
            String live = Component.m_237115_((String)"cinebloco.player.live").getString();
            float ts = 0.055f * s;
            float lw = (float)font.m_92895_(live) * ts / 9.0f + 0.07f * s;
            float lh = 0.1f * s;
            float lx = l.volX1() + 0.05f * s;
            float ly = l.rowY() - lh / 2.0f;
            Draw.round(g, lx, ly, lw, lh, lh / 2.0f, Draw.alpha(-65485, a));
            ScreenButtons.text(g, font, live, lx + lw / 2.0f, l.rowY(), ts, lw, -1, a, 0);
        }
        if (l.vol()) {
            int v = ScreenButtons.volumeShown(be);
            boolean muted = be.settings().muted;
            boolean dv = dragVolume && dragTarget == be;
            float h = ScreenButtons.anim(Button.VOLUME).to(hover == Button.VOLUME || dv ? 1.0f : 0.0f);
            float th = (0.02f + 0.012f * h) * s;
            float bw = l.volX1() - l.volX0();
            float by = l.rowY() - th / 2.0f;
            float frac = muted ? 0.0f : (float)v / 100.0f;
            Draw.round(g, l.volX0(), by, bw, th, th / 2.0f, Draw.alpha(t.trilho(), a));
            Draw.round(g, l.volX0(), by, Math.max(th, bw * frac), th, th / 2.0f, Draw.alpha(muted ? -7696488 : t.linha(), a));
            Draw.disc(g, l.volX0() + bw * frac, l.rowY(), (0.026f + 0.016f * h) * s, Draw.alpha(t.linha(), a));
            long since = now - volTouchedAt;
            float pa = Math.max(h, volLocal >= 0 && since < 1500L ? (since < 1100L ? 1.0f : 1.0f - (float)(since - 1100L) / 400.0f) : 0.0f);
            if (pa > 0.02f) {
                Object pct = muted ? "0%" : v + "%";
                float ts = 0.05f * s;
                float pw = (float)font.m_92895_((String)pct) * ts / 9.0f + 0.05f * s;
                float py = l.rowY() - 0.1f * s;
                float px = Mth.m_14036_((float)(l.volX0() + bw * frac), (float)(pad + pw / 2.0f), (float)(cw - pad - pw / 2.0f));
                Draw.round(g, px - pw / 2.0f, py - ts * 0.8f, pw, ts * 1.6f, ts * 0.8f, Draw.alpha(-653258219, a * pa));
                ScreenButtons.text(g, font, (String)pct, px, py, ts, cw, -1, a * pa, 0);
            }
        }
        float ls = 0.055f * s;
        for (Spot sp : l.spots()) {
            String label;
            float h = ScreenButtons.anim(sp.button()).get();
            String string = label = h < 0.02f ? "" : ScreenButtons.labelOf(be, sp.button());
            if (label.isEmpty()) continue;
            float half = (float)font.m_92895_(label) * ls / 9.0f / 2.0f;
            float lx = Mth.m_14036_((float)sp.x(), (float)(pad + half), (float)Math.max(pad + half, cw - pad - half));
            boolean low = sp.y() > ch * 0.75f;
            float ly = low ? sp.y() - sp.r() - 0.17f * s : sp.y() + sp.r() + 0.07f * s;
            ScreenButtons.text(g, font, label, lx, ly, ls, cw - 2.0f * pad, -1, a * h, 0);
        }
    }

    private static void drawUsb(GuiGraphics g, Font font, ScreenBlockEntity be, UsbMenu.Layout l, float a, long now) {
        float ly;
        String label;
        float cw = l.cw();
        float ch = l.ch();
        float u = l.u();
        if (!ScreenButtons.canControl(be)) {
            float is = 16.0f * u;
            Draw.disc(g, cw / 2.0f, ch / 2.0f - 2.0f * u, 15.0f * u, Draw.alpha(-1291845632, a));
            UiTheme.icon(g, UiTheme.Icon.LOCK, cw / 2.0f - is / 2.0f, ch / 2.0f - is / 2.0f - 4.0f * u, is, Draw.alpha(-419430401, a));
            ScreenButtons.text(g, font, Component.m_237115_((String)"cinebloco.gui.no_control").getString(), cw / 2.0f, ch / 2.0f + 7.0f * u, 5.0f * u, cw - 2.0f * l.pad(), -1, a, 0);
            return;
        }
        UsbMenu.Hit h = usbHover;
        float hv = ScreenButtons.anim(Button.USB).to(h != null ? 1.0f : 0.0f);
        if (h == null || hv < 0.02f) {
            return;
        }
        float f = flash == Button.USB ? Math.max(0.0f, 1.0f - (float)(now - flashAt) / 240.0f) : 0.0f;
        boolean item = h.kind() == UsbMenu.Kind.ITEM;
        float bh = item ? l.thumbH() : h.h();
        float r = item ? 1.6f * u : bh / 2.0f;
        float grow = (0.8f + 0.6f * f) * u;
        Draw.round(g, h.x() - grow, h.y() - grow, h.w() + 2.0f * grow, bh + 2.0f * grow, r + grow, Draw.alpha(0x33FFFFFF, a * hv));
        Draw.outline(g, h.x() - grow, h.y() - grow, h.w() + 2.0f * grow, bh + 2.0f * grow, r + grow, 0.9f * u, Draw.alpha(-1, a * hv));
        switch (h.kind()) {
            default: {
                throw new IncompatibleClassChangeError();
            }
            case ITEM: {
                String string;
                MediaProgram p = be.tapeProgram();
                if (p != null && h.index() < p.size()) {
                    string = UsbMenu.titleOf(p.items().get(h.index()));
                    break;
                }
                string = "";
                break;
            }
            case PLAY_ALL: {
                String string = "";
                break;
            }
            case RESUME: {
                String string = "";
                break;
            }
            case PREV_PAGE: {
                String string = Component.m_237115_((String)"cinebloco.usb.prev_page").getString();
                break;
            }
            case NEXT_PAGE: {
                String string = Component.m_237115_((String)"cinebloco.usb.next_page").getString();
                break;
            }
            case EJECT: {
                String string = label = Component.m_237115_((String)"cinebloco.usb.eject").getString();
            }
        }
        if (label.isEmpty()) {
            return;
        }
        float ts = 4.2f * u;
        float lw = Math.min(cw - 2.0f * l.pad(), (float)font.m_92895_(label) * ts / 9.0f + 4.0f * u);
        float lx = Mth.m_14036_((float)(h.x() + h.w() / 2.0f), (float)(l.pad() + lw / 2.0f), (float)(cw - l.pad() - lw / 2.0f));
        boolean above = h.y() > ch * 0.45f || h.kind() == UsbMenu.Kind.PREV_PAGE || h.kind() == UsbMenu.Kind.NEXT_PAGE;
        float f2 = ly = above ? h.y() - 4.6f * u : h.y() + bh + 4.6f * u;
        if (h.kind() == UsbMenu.Kind.EJECT) {
            ly = h.y() + h.h() + 4.6f * u;
        }
        Draw.round(g, lx - lw / 2.0f, ly - ts * 0.85f, lw, ts * 1.7f, ts * 0.85f, Draw.alpha(-435154411, a * hv));
        ScreenButtons.text(g, font, label, lx, ly, ts, lw - 3.0f * u, -1, a * hv, 0);
    }

    private static void drawSpot(GuiGraphics g, Spot sp, Tema t, float a, long now) {
        int sinal;
        boolean embaixo;
        float h = ScreenButtons.anim(sp.button()).to(hover == sp.button() ? 1.0f : 0.0f);
        float f = flash == sp.button() ? Math.max(0.0f, 1.0f - (float)(now - flashAt) / 240.0f) : 0.0f;
        float r = sp.r() * (1.0f + 0.07f * h + 0.05f * f);
        boolean meio = sp.button() == Button.PLAY;
        boolean bl = embaixo = sp.button() == Button.MUTE || sp.button() == Button.PLAYER || sp.button() == Button.USB_MENU;
        int n = meio ? t.sinalMeio() : (sinal = embaixo && !t.teclaEmBaixo() ? t.linha() : t.sinal());
        if (embaixo && !t.teclaEmBaixo()) {
            if (Math.max(h, f) > 0.01f) {
                Draw.disc(g, sp.x(), sp.y(), r, Draw.alpha(Draw.mix(0x22000000, t.realce(), f), a * Math.max(h, f)));
            }
        } else {
            int corpo = meio ? t.meio() : t.tecla();
            boolean claro = (corpo >> 16 & 0xFF) + (corpo >> 8 & 0xFF) + (corpo & 0xFF) > 420;
            corpo = Draw.mix(corpo, claro ? -3618094 : -10855320, 0.45f * h);
            Draw.disc(g, sp.x(), sp.y() + 1.2f, r, Draw.alpha(0x55000000, a));
            Draw.disc(g, sp.x(), sp.y(), r, Draw.alpha(Draw.mix(corpo, t.realce(), f), a));
        }
        float is = r * 1.05f;
        Glifo gl = ScreenButtons.glifo(sp.icon());
        if (gl != null) {
            float ox = gl == Glifo.PLAY ? is * 0.06f : 0.0f;
            gl.desenhar(g, sp.x() - is / 2.0f + ox, sp.y() - is / 2.0f, is / 9.0f, Draw.alpha(sinal, a));
            ScreenButtons.layersOnTop();
            return;
        }
        float ox = sp.icon() == UiTheme.Icon.PLAY ? is * 0.05f : 0.0f;
        UiTheme.icon(g, sp.icon(), sp.x() - is / 2.0f + ox, sp.y() - is / 2.0f, is, Draw.alpha(sinal, a));
    }

    private static Anim anim(Button b) {
        return HOVERS.computeIfAbsent(b, k -> new Anim(14.0f, 0.0f));
    }

    private static void text(GuiGraphics g, Font font, String s, float x, float y, float size, float maxW, int color, float a, int align) {
        ScreenButtons.text(g, font, s, x, y, size, maxW, color, a, align, true);
    }

    private static void text(GuiGraphics g, Font font, String s, float x, float y, float size, float maxW, int color, float a, int align, boolean sombra) {
        if (a < 0.03f || s.isEmpty()) {
            return;
        }
        float k = size / 9.0f;
        String t = Draw.ellipsize(font, s, (int)Math.max(8.0f, maxW / k));
        float w = (float)font.m_92895_(t) * k;
        g.m_280168_().m_85836_();
        g.m_280168_().m_252880_(align == 0 ? x - w / 2.0f : x, y - size / 2.0f, 0.0f);
        g.m_280168_().m_85841_(k, k, 1.0f);
        g.m_280056_(font, t, 0, 0, Draw.alpha(color, a), sombra);
        g.m_280168_().m_85849_();
        ScreenButtons.layersOnTop();
    }

    private static String titleOf(ScreenBlockEntity be, ScreenRuntime rt) {
        if (!be.isOn()) {
            return Component.m_237115_((String)"cinebloco.status.off").getString();
        }
        if (be.source() == ScreenBlockEntity.Source.TAPE && !be.hasPendrive()) {
            String t = TapeItem.title(be.tape());
            return t.isBlank() ? Component.m_237115_((String)"cinebloco.gui.source.tape_untitled").getString() : t;
        }
        MediaProgram p = rt.program();
        if (p == null || !p.hasMedia()) {
            return Component.m_237115_((String)"cinebloco.player.nothing").getString();
        }
        MediaItem it = p.index() >= 0 && p.index() < p.items().size() ? p.items().get(p.index()) : null;
        String t = it != null && !it.title().isEmpty() ? it.title() : rt.title();
        return t.isEmpty() ? be.displayName().getString() : t;
    }

    private static String labelOf(ScreenBlockEntity be, Button b) {
        MediaProgram p = MediaManager.runtime(be).program();
        boolean media = be.isOn() && p != null && p.hasMedia();
        String key = switch (b) {
            case Button.PLAY -> {
                if (!be.isOn()) {
                    yield "cinebloco.buttons.power";
                }
                if (!media) {
                    yield "cinebloco.buttons.player";
                }
                if (p.clock().playing()) {
                    yield "cinebloco.buttons.pause";
                }
                yield "cinebloco.buttons.play";
            }
            case Button.PREV -> "cinebloco.buttons.prev";
            case Button.NEXT -> "cinebloco.buttons.next";
            case Button.PLAYER -> "cinebloco.buttons.player";
            case Button.USB_MENU -> "cinebloco.buttons.usb_menu";
            case Button.MUTE -> {
                if (be.settings().muted) {
                    yield "cinebloco.buttons.unmute";
                }
                if (ScreenButtons.volumeShown(be) == 0) {
                    yield "cinebloco.buttons.unmute";
                }
                yield "cinebloco.buttons.mute";
            }
            default -> "";
        };
        return key.isEmpty() ? "" : Component.m_237115_((String)key).getString();
    }

    private static String fmt(long ms) {
        long s = Math.max(0L, ms) / 1000L;
        long hh = s / 3600L;
        long mm = s / 60L % 60L;
        long ss = s % 60L;
        return hh > 0L ? String.format(Locale.ROOT, "%d:%02d:%02d", hh, mm, ss) : String.format(Locale.ROOT, "%d:%02d", mm, ss);
    }

    public static void autotestKey(boolean down) {
        KeyMapping.m_90837_((InputConstants.Key)KEY.getKey(), (boolean)down);
        if (down) {
            KeyMapping.m_90835_((InputConstants.Key)KEY.getKey());
        }
    }

    public static String autotestState() {
        if (target == null) {
            return "-";
        }
        String s = target.type().name() + " " + hover;
        if (hover == Button.USB && usbHover != null) {
            s = s + " " + usbHover.kind() + (String)(usbHover.index() >= 0 ? " " + usbHover.index() : "");
        }
        if (hover == Button.SEEK) {
            s = s + String.format(Locale.ROOT, " %.2f", Float.valueOf(dragSeek ? dragFrac : seekFrac));
        }
        if (hover == Button.VOLUME) {
            s = s + String.format(Locale.ROOT, " %.2f", Float.valueOf(volFrac));
        }
        if (dragSeek || dragVolume) {
            s = s + " arrastando";
        }
        return s + " | som=" + ScreenButtons.volumeIcon(target) + " " + ScreenButtons.volumeShown(target) + "%" + (ScreenButtons.target.settings().muted ? " mudo" : "");
    }

    @Nullable
    public static Vec3 autotestPoint(ScreenBlockEntity be, String what) {
        float x;
        Vec3[] c = ScreenButtons.corners(be);
        if (c == null) {
            return null;
        }
        String[] a = what.split(":");
        if (a[0].equals("usb")) {
            UsbMenu.Layout ul = UsbMenu.layout(be, 100.0f * ScreenButtons.aspectOf(c), 100.0f);
            UsbMenu.Kind want = switch (a.length > 1 ? a[1] : "") {
                case "item" -> UsbMenu.Kind.ITEM;
                case "resume" -> UsbMenu.Kind.RESUME;
                case "eject" -> UsbMenu.Kind.EJECT;
                case "next" -> UsbMenu.Kind.NEXT_PAGE;
                case "prev" -> UsbMenu.Kind.PREV_PAGE;
                default -> UsbMenu.Kind.PLAY_ALL;
            };
            int idx = a.length > 2 ? Integer.parseInt(a[2]) : -1;
            for (UsbMenu.Hit h : ul.hits()) {
                if (h.kind() != want || idx >= 0 && h.index() != idx) continue;
                float hy = h.kind() == UsbMenu.Kind.ITEM ? h.y() + ul.thumbH() / 2.0f : h.y() + h.h() / 2.0f;
                double uu = (h.x() + h.w() / 2.0f) / ul.cw();
                double vv = hy / ul.ch();
                return c[0].m_82549_(c[1].m_82546_(c[0]).m_82490_(uu)).m_82549_(c[3].m_82546_(c[0]).m_82490_(vv));
            }
            return null;
        }
        Layout l = ScreenButtons.layout(be, 100.0f * ScreenButtons.aspectOf(c), 100.0f);
        float f = a.length > 1 ? Float.parseFloat(a[1]) : 0.5f;
        float y = switch (a[0]) {
            case "volume" -> {
                x = l.volX0() + (l.volX1() - l.volX0()) * f;
                yield l.rowY();
            }
            case "mudo" -> {
                x = l.pad() + 0.052f * l.s();
                yield l.rowY();
            }
            case "player" -> {
                x = l.cw() - l.pad() - 0.052f * l.s();
                yield l.rowY();
            }
            case "barra" -> {
                x = l.barX0() + (l.barX1() - l.barX0()) * f;
                yield l.barY();
            }
            case "titulo" -> {
                x = l.cw() * 0.2f;
                yield l.pad() + 0.05f * l.s();
            }
            case "fora_topo" -> {
                x = l.cw() * 0.5f;
                yield -0.03f * l.ch();
            }
            default -> {
                x = l.cw() / 2.0f;
                yield l.ch() / 2.0f - 0.03f * l.s();
            }
        };
        double u = x / l.cw();
        double v = y / l.ch();
        return c[0].m_82549_(c[1].m_82546_(c[0]).m_82490_(u)).m_82549_(c[3].m_82546_(c[0]).m_82490_(v));
    }

    public static void autotestMouse(Minecraft mc, boolean down) {
        if (down) {
            if (ScreenButtons.press(mc)) {
                swallowRelease = true;
            }
        } else if (swallowRelease) {
            swallowRelease = false;
            if (dragSeek) {
                ScreenButtons.finishDrag();
            }
            dragVolume = false;
        }
    }

    static {
        sendPos = BlockPos.f_121853_;
        hover = Button.NONE;
        SHOWN = new Anim(14.0f, 0.0f);
        HOVERS = new EnumMap<Button, Anim>(Button.class);
        flash = Button.NONE;
        volLocal = -1;
        volPending = -1;
        volPos = BlockPos.f_121853_;
        dragPos = BlockPos.f_121853_;
    }

    private record Tema(int realce, int tecla, int sinal, int meio, int sinalMeio, int texto, int linha, int trilho, int placa, boolean teclaEmBaixo) {
    }

    public static enum Button {
        NONE,
        PLAY,
        PREV,
        NEXT,
        MUTE,
        PLAYER,
        SEEK,
        VOLUME,
        USB,
        USB_MENU;

    }

    private record Layout(float cw, float ch, float s, float pad, List<Spot> spots, boolean bar, boolean live, float barX0, float barX1, float barY, float rowY, float volX0, float volX1, boolean vol) {
    }

    private record Spot(Button button, float x, float y, float r, UiTheme.Icon icon) {
    }

    @Mod.EventBusSubscriber(modid="cinebloco", value={Dist.CLIENT})
    public static final class Input {
        private Input() {
        }

        @SubscribeEvent
        public static void onMouse(InputEvent.MouseButton.Pre e) {
            Minecraft mc = Minecraft.m_91087_();
            if (mc.f_91080_ != null || !mc.f_91066_.f_92096_.m_90830_(e.getButton())) {
                return;
            }
            if (e.getAction() == 1) {
                if (ScreenButtons.press(mc)) {
                    e.setCanceled(true);
                    swallowRelease = true;
                }
            } else if (e.getAction() == 0 && swallowRelease) {
                swallowRelease = false;
                if (dragSeek) {
                    ScreenButtons.finishDrag();
                }
                dragVolume = false;
                e.setCanceled(true);
            }
        }

        @SubscribeEvent
        public static void onScroll(InputEvent.MouseScrollingEvent e) {
            if (Minecraft.m_91087_().f_91080_ == null && ScreenButtons.scroll(e.getScrollDelta())) {
                e.setCanceled(true);
            }
        }
    }

    @Mod.EventBusSubscriber(modid="cinebloco", value={Dist.CLIENT}, bus=Mod.EventBusSubscriber.Bus.MOD)
    public static final class Keys {
        private Keys() {
        }

        @SubscribeEvent
        public static void register(RegisterKeyMappingsEvent e) {
            e.register(KEY);
        }
    }
}

