/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  javax.annotation.Nullable
 *  net.minecraft.client.Minecraft
 *  net.minecraft.core.BlockPos
 *  net.minecraft.core.Vec3i
 *  net.minecraft.resources.ResourceLocation
 *  net.minecraft.world.phys.AABB
 *  net.minecraft.world.phys.Vec3
 */
package dev.cinebloco.client.media;

import dev.cinebloco.block.ScreenBlockEntity;
import dev.cinebloco.client.media.MediaDevice;
import dev.cinebloco.client.media.MediaManager;
import dev.cinebloco.client.media.SourceRef;
import dev.cinebloco.client.media.VideoSession;
import dev.cinebloco.config.CBConfig;
import dev.cinebloco.net.C2SMediaInfo;
import dev.cinebloco.net.CBNetwork;
import dev.cinebloco.screen.AudioMode;
import dev.cinebloco.screen.MediaProgram;
import dev.cinebloco.screen.ScreenGeometry;
import dev.cinebloco.screen.ScreenSettings;
import dev.cinebloco.screen.ScreenType;
import dev.cinebloco.screen.SoundZone;
import dev.cinebloco.screen.WallInfo;
import javax.annotation.Nullable;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Vec3i;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

public final class ScreenRuntime
extends MediaDevice {
    private static final long VISIBLE_NANOS = 300000000L;
    final ScreenBlockEntity be;
    private long lastRenderNanos;
    private float zoneFactor = 1.0f;
    private double soundDistance = Double.MAX_VALUE;
    @Nullable
    public ScreenSettings preview;

    ScreenRuntime(ScreenBlockEntity be) {
        this.be = be;
    }

    public ScreenSettings settings() {
        return this.preview != null ? this.preview : this.be.settings();
    }

    public ScreenSettings lookSettings() {
        ScreenBlockEntity c = this.be.controller();
        if (c == null || c == this.be) {
            return this.settings();
        }
        return MediaManager.runtime(c).settings();
    }

    @Override
    @Nullable
    public MediaProgram program() {
        ScreenBlockEntity c = this.be.controller();
        return c == null ? null : c.effectiveProgram();
    }

    public void markRendered() {
        this.lastRenderNanos = System.nanoTime();
    }

    @Override
    boolean alive() {
        return !this.be.m_58901_();
    }

    @Override
    void measure(Vec3 camera) {
        ScreenSettings look = this.lookSettings();
        AABB box = this.be.inWall() ? this.be.interactionBounds() : ScreenGeometry.bounds(this.be.m_58899_(), this.be.facing(), this.be.type(), this.settings());
        this.distance = ScreenGeometry.distance(box, camera);
        boolean focus = this.focused();
        this.visible = focus || System.nanoTime() - this.lastRenderNanos < 300000000L;
        SoundZone z = look.zone;
        if (z.custom) {
            Vec3 c = this.zoneCenter();
            double dx = camera.f_82479_ - c.f_82479_;
            double dy = camera.f_82480_ - c.f_82480_;
            double dz = camera.f_82481_ - c.f_82481_;
            this.zoneFactor = z.factor(dx, dy, dz);
            this.soundDistance = z.distanceOutside(dx, dy, dz);
            this.audible = !this.be.isWallMember() && this.zoneFactor > 0.0f;
            this.inRange = focus || this.distance <= (double)(look.renderDistance + 16) || this.soundDistance <= (double)(z.featherBlocks() + 16.0f);
        } else {
            this.zoneFactor = 1.0f;
            this.soundDistance = this.distance;
            this.audible = !this.be.isWallMember() && this.distance <= (double)look.audioRange;
            this.inRange = focus || this.distance <= (double)(Math.max(look.renderDistance, look.audioRange) + 16);
        }
    }

    public Vec3 zoneCenter() {
        ScreenBlockEntity c = this.be.controller();
        BlockPos pos = c != null ? c.m_58899_() : this.be.m_58899_();
        SoundZone z = this.lookSettings().zone;
        return Vec3.m_82512_((Vec3i)pos).m_82520_((double)z.cx, (double)z.cy, (double)z.cz);
    }

    public float zoneFactor() {
        return this.zoneFactor;
    }

    @Override
    double score() {
        double sc = 0.0;
        if (this.focused()) {
            sc += 5000.0;
        }
        if (this.visible) {
            sc += 1000.0;
        }
        if (this.audible) {
            sc += 600.0;
        }
        sc -= this.distance * 4.0;
        ScreenType.Rect r = ScreenGeometry.rect(this.be.type(), this.settings());
        if (r != null) {
            sc += Math.min(200.0, (double)(r.width() * r.height()) / 64.0);
        }
        return sc;
    }

    @Override
    int wantedHeight() {
        int cap = CBConfig.safe(CBConfig.MAX_VIDEO_HEIGHT, 720);
        ScreenType.Rect r = ScreenGeometry.rect(this.be.type(), this.settings());
        if (r == null) {
            return 240;
        }
        WallInfo w = this.be.wall();
        float blocks = r.height() / 16.0f * (float)(w != null ? w.rows() : 1);
        return Math.min(cap, (int)Math.max(360.0f, blocks * 240.0f));
    }

    @Override
    @Nullable
    SourceRef resolveSource() {
        ScreenBlockEntity c = this.be.controller();
        if (c == null) {
            this.ownStatus = Status.IDLE;
            return null;
        }
        if (!c.isOn() || c.type() == ScreenType.SUPORTE && !c.hasTablet()) {
            this.ownStatus = Status.OFF;
            return null;
        }
        MediaProgram p = c.effectiveProgram();
        if (p == null) {
            this.ownStatus = Status.OFF_AIR;
            return null;
        }
        if (!p.hasMedia() || c.usbMenu()) {
            this.ownStatus = Status.IDLE;
            return null;
        }
        String filter = c.type().hasScreen() ? MediaManager.runtime((ScreenBlockEntity)c).settings().retroFilter.vlcFilter : null;
        String base = switch (c.source()) {
            default -> throw new IncompatibleClassChangeError();
            case ScreenBlockEntity.Source.TAPE -> "tape:" + c.m_58899_().m_121878_();
            case ScreenBlockEntity.Source.CHANNEL -> "ch:" + c.channelId();
            case ScreenBlockEntity.Source.SELF -> "be:" + c.m_58899_().m_121878_();
        };
        BlockPos pos = c.m_58899_();
        String source = c.sourceKey();
        return new SourceRef(base + "|" + (filter == null ? "" : filter), base, p, (serial, ms, image) -> CBNetwork.sendToServer(new C2SMediaInfo(pos, source, serial, ms, image)), filter);
    }

    @Override
    boolean hasScreen() {
        return this.be.type().hasScreen();
    }

    @Override
    boolean muted() {
        return this.lookSettings().muted;
    }

    @Override
    boolean spatialSound() {
        return this.lookSettings().audioMode == AudioMode.ESPACIAL;
    }

    @Override
    int audioRange() {
        return this.lookSettings().audioRange;
    }

    @Override
    boolean zoneSound() {
        return this.lookSettings().zone.custom;
    }

    @Override
    double soundDistance() {
        return this.soundDistance;
    }

    @Override
    Vec3 soundPosition() {
        if (this.be.inWall()) {
            return this.be.interactionBounds().m_82399_();
        }
        return ScreenGeometry.center(this.be.m_58899_(), this.be.facing(), this.be.type(), this.settings());
    }

    @Override
    float soundVolume(VideoSession owner) {
        ScreenSettings s = this.lookSettings();
        if (s.muted) {
            return 0.0f;
        }
        float v = s.volume * ((float)CBConfig.safe(CBConfig.PERSONAL_VOLUME, 100).intValue() / 100.0f) * owner.fade();
        if (CBConfig.safe(CBConfig.MUTE_UNFOCUSED, true).booleanValue() && !Minecraft.m_91087_().m_91302_()) {
            v = 0.0f;
        }
        if (s.zone.custom) {
            v *= this.zoneFactor;
        } else if (s.audioMode != AudioMode.ESPACIAL) {
            v *= (float)Math.max(0.0, 1.0 - this.distance / (double)Math.max(1, s.audioRange));
        }
        return v;
    }

    @Override
    String debugName() {
        return this.be.type().id + " " + this.be.m_58899_().m_123344_();
    }

    public static enum Status {
        OFF,
        IDLE,
        OFF_AIR,
        LOADING,
        PLAYING,
        PAUSED,
        STANDBY,
        ERROR,
        BLOCKED,
        NO_VLC;

    }

    public record Content(ResourceLocation texture, int width, int height) {
    }
}

