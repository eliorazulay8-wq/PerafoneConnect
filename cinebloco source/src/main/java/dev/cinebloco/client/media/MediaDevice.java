/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  javax.annotation.Nullable
 *  net.minecraft.world.phys.Vec3
 */
package dev.cinebloco.client.media;

import dev.cinebloco.client.media.AudioSink;
import dev.cinebloco.client.media.MediaSession;
import dev.cinebloco.client.media.ScreenRuntime;
import dev.cinebloco.client.media.SourceRef;
import dev.cinebloco.client.media.VideoSession;
import dev.cinebloco.screen.MediaProgram;
import javax.annotation.Nullable;
import net.minecraft.world.phys.Vec3;

public abstract class MediaDevice {
    final AudioSink sink = new AudioSink(this);
    double distance = Double.MAX_VALUE;
    boolean visible;
    boolean audible;
    boolean inRange;
    @Nullable
    private MediaSession session;
    ScreenRuntime.Status ownStatus = ScreenRuntime.Status.IDLE;
    private volatile long focusedUntil;

    abstract boolean alive();

    abstract void measure(Vec3 var1);

    abstract double score();

    abstract int wantedHeight();

    @Nullable
    abstract SourceRef resolveSource();

    abstract boolean hasScreen();

    abstract boolean muted();

    abstract boolean spatialSound();

    abstract int audioRange();

    boolean zoneSound() {
        return false;
    }

    abstract Vec3 soundPosition();

    abstract float soundVolume(VideoSession var1);

    abstract String debugName();

    @Nullable
    public abstract MediaProgram program();

    public ScreenRuntime.Status status() {
        return this.session != null ? this.session.status() : this.ownStatus;
    }

    public String message() {
        return this.session != null ? this.session.message() : "";
    }

    public float downloadProgress() {
        return this.session != null ? this.session.downloadProgress() : -1.0f;
    }

    public long positionMs(long serverNow) {
        MediaProgram p = this.program();
        return p == null || !p.hasMedia() ? 0L : p.position(serverNow);
    }

    public long durationMs() {
        MediaProgram p = this.program();
        if (p == null || !p.hasMedia()) {
            return -1L;
        }
        long d = p.effectiveDuration();
        if (d > 0L) {
            return d;
        }
        if (this.session != null) {
            long len = this.session.playerLengthMs();
            if (len > 0L) {
                return len;
            }
            if (this.session.isLive()) {
                return 0L;
            }
        }
        return -1L;
    }

    public String title() {
        String t;
        MediaProgram p = this.program();
        String string = t = p == null ? "" : p.currentTitle();
        if (t.isEmpty() && this.session != null) {
            t = this.session.title();
        }
        return t;
    }

    public boolean isImage() {
        return this.session != null && this.session.isImage();
    }

    public boolean spectrum(float[] out) {
        VideoSession v;
        MediaSession s = this.session;
        VideoSession videoSession = v = s == null ? null : s.video;
        if (v == null || v.player.released()) {
            return false;
        }
        return v.player.meter().read(System.currentTimeMillis(), out);
    }

    public void focus() {
        this.focusedUntil = System.currentTimeMillis() + 1500L;
    }

    boolean focused() {
        return System.currentTimeMillis() < this.focusedUntil;
    }

    public long playerTimeMs() {
        MediaSession s = this.session;
        VideoSession v = s == null ? null : s.video;
        return v == null || v.player.released() ? -1L : v.player.estimatedTimeMs();
    }

    public String debug() {
        return this.session == null ? this.ownStatus.name() : this.session.debug() + (this.sink.playing() ? " som=ativo" : " som=n\u00e3o");
    }

    boolean visible() {
        return this.visible;
    }

    public boolean audible() {
        return this.audible;
    }

    boolean inRange() {
        return this.inRange;
    }

    public double distance() {
        return this.distance;
    }

    double soundDistance() {
        return this.distance;
    }

    void attach(@Nullable MediaSession s) {
        this.session = s;
    }

    @Nullable
    MediaSession session() {
        return this.session;
    }

    @Nullable
    public ScreenRuntime.Content content() {
        return this.session != null ? this.session.content() : null;
    }

    void dispose() {
        this.sink.stop();
        this.session = null;
    }
}

