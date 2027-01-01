/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.sun.jna.Callback
 *  com.sun.jna.CallbackReference
 *  com.sun.jna.CallbackThreadInitializer
 *  com.sun.jna.Native
 *  com.sun.jna.Pointer
 *  javax.annotation.Nullable
 */
package dev.cinebloco.client.vlc;

import com.sun.jna.Callback;
import com.sun.jna.CallbackReference;
import com.sun.jna.CallbackThreadInitializer;
import com.sun.jna.Native;
import com.sun.jna.Pointer;
import dev.cinebloco.CineBloco;
import dev.cinebloco.client.audio.AudioMeter;
import dev.cinebloco.client.audio.PcmRing;
import dev.cinebloco.client.vlc.LibVlc;
import dev.cinebloco.client.vlc.SerialExecutor;
import dev.cinebloco.client.vlc.VideoFrames;
import dev.cinebloco.client.vlc.VlcEngine;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.CopyOnWriteArrayList;
import javax.annotation.Nullable;

public final class VlcPlayer {
    public static final int AUDIO_RATE = 48000;
    public static final int AUDIO_CHANNELS = 2;
    public static final int AUDIO_BPS = 192000;
    private final SerialExecutor queue = VlcEngine.newQueue();
    private final String mrl;
    private final long startMs;
    private final boolean video;
    @Nullable
    final VideoFrames frames;
    private final List<PcmRing> sinks = new CopyOnWriteArrayList<PcmRing>();
    private final PcmRing history = new PcmRing(480000, 192000);
    private final Object audioLock = new Object();
    private volatile long firstFrameAt;
    private volatile long firstAudioAt;
    private volatile long firstAudioDue;
    private volatile int flushes;
    private volatile int audioFlushSeen;
    private volatile long audioAfterFlushAt;
    private volatile long audioAfterFlushDue;
    private final boolean startPaused;
    @Nullable
    private volatile AudioMeter meter;
    private volatile long meterWantedAt;
    private volatile Pointer mp;
    private volatile boolean released;
    private volatile int vlcState = 0;
    private volatile long timeMs = -1L;
    private volatile long lengthMs = 0L;
    private volatile boolean seekable = false;
    private volatile String error = "";
    private volatile int wantPause = -1;
    private volatile long wantSeek = -1L;
    private volatile float wantRate = 1.0f;
    private float appliedRate = 1.0f;
    private volatile int wantVideo = -1;
    private volatile boolean videoOff;
    private int savedVideoTrack = -1;
    private volatile boolean pollQueued;
    private volatile boolean pollAgain;
    private volatile long anchorTimeMs = -1L;
    private volatile long anchorNanos;
    private volatile float anchorRate = 1.0f;
    private final LibVlc.FormatCb formatCb;
    private final LibVlc.CleanupCb cleanupCb;
    private final LibVlc.LockCb lockCb;
    private final LibVlc.UnlockCb unlockCb;
    private final LibVlc.DisplayCb displayCb;
    private final LibVlc.AudioPlayCb playCb;
    private final LibVlc.AudioPauseCb pauseCb;
    private final LibVlc.AudioResumeCb resumeCb;
    private final LibVlc.AudioFlushCb flushCb;
    private final LibVlc.AudioDrainCb drainCb;
    private final boolean loop;
    private static final boolean DEBUG_AV = Boolean.getBoolean("cinebloco.debugvlc");
    private final long openedAt = System.currentTimeMillis();
    private volatile boolean firstFrameLogged;
    private volatile boolean firstAudioLogged;
    @Nullable
    private final String audioSlave;
    @Nullable
    private final String videoFilter;

    private VlcPlayer(String mrl, @Nullable String audioSlave, long startMs, boolean video, int maxHeight, boolean loop, @Nullable String videoFilter, boolean startPaused) {
        this.mrl = mrl;
        this.audioSlave = audioSlave;
        this.loop = loop;
        this.videoFilter = videoFilter;
        this.startMs = Math.max(0L, startMs);
        this.video = video;
        this.startPaused = startPaused;
        this.frames = video ? new VideoFrames(maxHeight) : null;
        this.formatCb = (opaque, chroma, w, h, pitches, lines) -> {
            try {
                return this.frames != null && !this.released ? this.frames.format(chroma, w, h, pitches, lines) : 0;
            }
            catch (Throwable t) {
                return 0;
            }
        };
        this.cleanupCb = opaque -> {
            if (this.frames != null) {
                this.frames.cleanup();
            }
        };
        this.lockCb = (opaque, planes) -> this.frames != null ? this.frames.lock(planes) : null;
        this.unlockCb = (opaque, picture, planes) -> {};
        this.displayCb = (opaque, picture) -> {
            if (this.frames != null) {
                this.frames.display(picture);
            }
            if (this.firstFrameAt == 0L) {
                this.firstFrameAt = System.currentTimeMillis();
            }
            if (DEBUG_AV && !this.firstFrameLogged) {
                this.firstFrameLogged = true;
                CineBloco.LOG.info("[CineBloco/av] 1\u00ba quadro em {} ms ({})", (Object)(System.currentTimeMillis() - this.openedAt), (Object)this.shortName());
            }
        };
        this.playCb = (data, samples, count, pts) -> {
            int f;
            long now;
            if (this.released || samples == null || count <= 0) {
                return;
            }
            long due = now = System.currentTimeMillis();
            LibVlc lib = VlcEngine.lib();
            if (lib != null) {
                due += (pts - lib.libvlc_clock()) / 1000L;
            }
            int bytes = count * 2 * 2;
            if (this.firstAudioAt == 0L) {
                this.firstAudioDue = due;
                this.firstAudioAt = now;
            }
            if ((f = this.flushes) != this.audioFlushSeen) {
                this.audioFlushSeen = f;
                this.audioAfterFlushDue = due;
                this.audioAfterFlushAt = now;
            }
            if (DEBUG_AV && !this.firstAudioLogged) {
                this.firstAudioLogged = true;
                CineBloco.LOG.info("[CineBloco/av] 1\u00ba \u00e1udio do VLC em {} ms, soa daqui a {} ms, an\u00e9is={} ({})", new Object[]{now - this.openedAt, due - now, this.sinks.size(), this.shortName()});
            }
            Object object = this.audioLock;
            synchronized (object) {
                this.history.write(samples, bytes, due);
                for (PcmRing ring : this.sinks) {
                    ring.write(samples, bytes, due);
                }
            }
            AudioMeter m = this.meter;
            if (m != null) {
                if (System.currentTimeMillis() - this.meterWantedAt > 2000L) {
                    this.meter = null;
                } else {
                    m.analyze(samples, count, due);
                }
            }
        };
        this.pauseCb = (data, pts) -> {
            long now = System.currentTimeMillis();
            Object object = this.audioLock;
            synchronized (object) {
                this.history.pause(now);
                for (PcmRing ring : this.sinks) {
                    ring.pause(now);
                }
            }
        };
        this.resumeCb = (data, pts) -> {
            long now = System.currentTimeMillis();
            Object object = this.audioLock;
            synchronized (object) {
                this.history.resume(now);
                for (PcmRing ring : this.sinks) {
                    ring.resume(now);
                }
            }
        };
        this.flushCb = (data, pts) -> {
            this.audioAfterFlushAt = 0L;
            ++this.flushes;
            Object object = this.audioLock;
            synchronized (object) {
                this.history.clear();
                for (PcmRing ring : this.sinks) {
                    ring.clear();
                }
            }
            AudioMeter m = this.meter;
            if (m != null) {
                m.clear();
            }
        };
        this.drainCb = data -> {};
        CallbackThreadInitializer init = new CallbackThreadInitializer(true, false, "CineBloco-VLC-cb");
        for (Object cb : new Object[]{this.formatCb, this.cleanupCb, this.lockCb, this.unlockCb, this.displayCb, this.playCb, this.pauseCb, this.resumeCb, this.flushCb, this.drainCb}) {
            Native.setCallbackThreadInitializer((Callback)((Callback)cb), (CallbackThreadInitializer)init);
        }
    }

    public static VlcPlayer open(String mrl, @Nullable String audioSlave, long startMs, boolean video, int maxHeight, boolean loop, @Nullable String videoFilter) {
        VlcPlayer p = new VlcPlayer(mrl, audioSlave, startMs, video, maxHeight, loop, videoFilter, false);
        p.queue.execute(p::create);
        return p;
    }

    public static VlcPlayer openPaused(String mrl, @Nullable String audioSlave, boolean video, int maxHeight, @Nullable String videoFilter) {
        VlcPlayer p = new VlcPlayer(mrl, audioSlave, 0L, video, maxHeight, false, videoFilter, true);
        p.queue.execute(p::create);
        return p;
    }

    public AudioMeter meter() {
        this.meterWantedAt = System.currentTimeMillis();
        AudioMeter m = this.meter;
        if (m == null) {
            this.meter = m = new AudioMeter();
        }
        return m;
    }

    private String shortName() {
        return (this.audioSlave != null ? "v\u00eddeo+\u00e1udio separados " : "") + (String)(this.mrl.length() > 60 ? this.mrl.substring(0, 60) + "\u2026" : this.mrl);
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    public void addSink(PcmRing ring) {
        Object object = this.audioLock;
        synchronized (object) {
            if (this.sinks.contains(ring)) {
                return;
            }
            this.history.copyPendingTo(ring, System.currentTimeMillis());
            this.sinks.add(ring);
        }
    }

    public void removeSink(PcmRing ring) {
        this.sinks.remove(ring);
    }

    public boolean hasAudioSlave() {
        return this.audioSlave != null;
    }

    public long firstFrameAt() {
        return this.firstFrameAt;
    }

    public long firstPlayAt() {
        long a = this.firstAudioDue;
        return a != 0L ? a : this.firstFrameAt;
    }

    public boolean hasAudio() {
        return this.firstAudioAt != 0L;
    }

    public int flushes() {
        return this.flushes;
    }

    public long audioAfterFlushAt() {
        return this.audioAfterFlushAt;
    }

    public long audioAfterFlushDue() {
        return this.audioAfterFlushDue;
    }

    private void create() {
        LibVlc lib = VlcEngine.lib();
        Pointer inst = VlcEngine.instance();
        if (lib == null || inst == null || this.released) {
            return;
        }
        try {
            Pointer media = lib.libvlc_media_new_location(inst, this.mrl);
            if (media == null) {
                this.error = "URL inv\u00e1lida";
                this.vlcState = 7;
                return;
            }
            if (this.startMs > 0L && !this.loop) {
                lib.libvlc_media_add_option(media, String.format(Locale.ROOT, ":start-time=%.3f", (double)this.startMs / 1000.0));
            }
            if (!this.video) {
                lib.libvlc_media_add_option(media, ":no-video");
            }
            if (this.loop) {
                lib.libvlc_media_add_option(media, ":input-repeat=65535");
            }
            if (this.audioSlave != null) {
                lib.libvlc_media_add_option(media, ":input-slave=" + this.audioSlave);
            }
            if (this.video && this.videoFilter != null) {
                lib.libvlc_media_add_option(media, ":video-filter=" + this.videoFilter);
            }
            lib.libvlc_media_add_option(media, ":http-user-agent=CineBloco/1.0 (Minecraft)");
            if (this.video) {
                lib.libvlc_media_add_option(media, ":prefetch-buffer-size=32768");
            }
            if (this.startPaused) {
                lib.libvlc_media_add_option(media, ":start-paused");
            }
            Pointer p = lib.libvlc_media_player_new_from_media(media);
            lib.libvlc_media_release(media);
            if (p == null) {
                this.error = "libvlc: " + lib.libvlc_errmsg();
                this.vlcState = 7;
                return;
            }
            if (this.video) {
                lib.libvlc_video_set_format_callbacks(p, this.formatCb, this.cleanupCb);
                lib.libvlc_video_set_callbacks(p, this.lockCb, this.unlockCb, this.displayCb, null);
            }
            lib.libvlc_audio_set_callbacks(p, this.playCb, this.pauseCb, this.resumeCb, this.flushCb, this.drainCb, null);
            lib.libvlc_audio_set_format(p, "S16N", 48000, 2);
            if (this.released) {
                lib.libvlc_media_player_release(p);
                return;
            }
            if (Boolean.getBoolean("cinebloco.debugvlc")) {
                CineBloco.LOG.info("[CineBloco/vlc] player {} | lock={} format={} play={}", new Object[]{this.mrl, CallbackReference.getFunctionPointer((Callback)this.lockCb), CallbackReference.getFunctionPointer((Callback)this.formatCb), CallbackReference.getFunctionPointer((Callback)this.playCb)});
            }
            this.mp = p;
            if (lib.libvlc_media_player_play(p) != 0) {
                this.error = "n\u00e3o abriu";
                this.vlcState = 7;
            } else {
                this.vlcState = 1;
            }
        }
        catch (Throwable t) {
            this.error = t.toString();
            this.vlcState = 7;
            CineBloco.LOG.warn("[CineBloco] Falha ao abrir {}: {}", (Object)this.mrl, (Object)t.toString());
        }
    }

    public void tick() {
        if (this.released) {
            return;
        }
        if (this.pollQueued) {
            this.pollAgain = true;
            return;
        }
        this.pollQueued = true;
        this.queue.execute(this::poll);
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    private void poll() {
        try {
            float rate;
            int wv;
            long seek;
            LibVlc lib = VlcEngine.lib();
            Pointer p = this.mp;
            if (lib == null || p == null || this.released) {
                return;
            }
            int pause = this.wantPause;
            if (pause >= 0) {
                lib.libvlc_media_player_set_pause(p, pause);
                this.wantPause = -1;
            }
            if ((seek = this.wantSeek) >= 0L) {
                lib.libvlc_media_player_set_time(p, seek);
                this.wantSeek = -1L;
                this.anchorTimeMs = seek;
                this.anchorNanos = System.nanoTime();
            }
            if ((wv = this.wantVideo) >= 0) {
                this.wantVideo = -1;
                if (wv == 0 && !this.videoOff) {
                    int t = lib.libvlc_video_get_track(p);
                    if (t >= 0 && lib.libvlc_video_set_track(p, -1) == 0) {
                        this.savedVideoTrack = t;
                        this.videoOff = true;
                    }
                } else if (wv == 1 && this.videoOff) {
                    lib.libvlc_video_set_track(p, this.savedVideoTrack);
                    this.videoOff = false;
                }
            }
            if (Math.abs((rate = this.wantRate) - this.appliedRate) > 0.001f) {
                lib.libvlc_media_player_set_rate(p, rate);
                this.appliedRate = rate;
            }
            this.vlcState = lib.libvlc_media_player_get_state(p);
            long t = lib.libvlc_media_player_get_time(p);
            if (t != this.timeMs) {
                this.anchorTimeMs = t;
                this.anchorNanos = System.nanoTime();
                this.anchorRate = this.appliedRate;
            }
            this.timeMs = t;
            long len = lib.libvlc_media_player_get_length(p);
            if (len > 0L) {
                this.lengthMs = len;
            }
            this.seekable = lib.libvlc_media_player_is_seekable(p) != 0;
        }
        catch (Throwable t) {
            this.error = t.toString();
        }
        finally {
            this.pollQueued = false;
            if (this.pollAgain) {
                this.pollAgain = false;
                this.tick();
            }
        }
    }

    public void requestPause(boolean pause) {
        this.wantPause = pause ? 1 : 0;
    }

    public void requestSeek(long ms) {
        this.wantSeek = Math.max(0L, ms);
    }

    public void requestRate(float rate) {
        this.wantRate = Math.max(0.5f, Math.min(1.5f, rate));
    }

    public void requestVideo(boolean on) {
        if (!this.video) {
            return;
        }
        if (on == !this.videoOff && this.wantVideo < 0) {
            return;
        }
        this.wantVideo = on ? 1 : 0;
    }

    public boolean videoOff() {
        return this.videoOff;
    }

    public int state() {
        return this.vlcState;
    }

    public long timeMs() {
        return this.timeMs;
    }

    public long estimatedTimeMs() {
        long a = this.anchorTimeMs;
        if (a < 0L) {
            return this.timeMs;
        }
        if (this.vlcState != 3) {
            return a;
        }
        return a + (long)((double)(System.nanoTime() - this.anchorNanos) / 1000000.0 * (double)this.anchorRate);
    }

    public long lengthMs() {
        return this.lengthMs;
    }

    public boolean seekable() {
        return this.seekable;
    }

    public String mrlTail() {
        int slash;
        String m = this.mrl;
        int q = m.indexOf(63);
        if (q > 0) {
            m = m.substring(0, q);
        }
        String tail = (slash = m.lastIndexOf(47)) >= 0 && slash < m.length() - 1 ? m.substring(slash + 1) : m;
        return tail.length() > 40 ? tail.substring(0, 40) : tail;
    }

    public String error() {
        return this.error;
    }

    public boolean released() {
        return this.released;
    }

    public String stats() {
        String v = this.frames == null ? "sem v\u00eddeo" : "fmt=" + this.frames.formatCalls + " lock=" + this.frames.lockCalls + " disp=" + this.frames.displayCalls + " desc=" + this.frames.displayMismatch + " " + this.frames.width() + "x" + this.frames.height();
        int pcm = 0;
        for (PcmRing ring : this.sinks) {
            pcm = Math.max(pcm, ring.available());
        }
        return v + " som=" + this.sinks.size() + "x" + pcm + "B estado=" + this.vlcState + (String)(this.error.isEmpty() ? "" : " erro=" + this.error);
    }

    public boolean hasVideo() {
        return this.video;
    }

    @Nullable
    public VideoFrames.Frame beginRead(long lastSeq) {
        return this.frames == null ? null : this.frames.beginRead(lastSeq);
    }

    public void endRead() {
        if (this.frames != null) {
            this.frames.endRead();
        }
    }

    public void release(@Nullable Runnable after) {
        this.released = true;
        this.queue.execute(() -> {
            LibVlc lib = VlcEngine.lib();
            Pointer p = this.mp;
            this.mp = null;
            try {
                if (lib != null && p != null) {
                    lib.libvlc_media_player_stop(p);
                    lib.libvlc_media_player_release(p);
                }
            }
            catch (Throwable t) {
                CineBloco.LOG.warn("[CineBloco] Erro ao liberar player: {}", (Object)t.toString());
            }
            finally {
                Object object = this.audioLock;
                synchronized (object) {
                    for (PcmRing ring : this.sinks) {
                        ring.clear();
                    }
                    this.sinks.clear();
                    this.history.clear();
                }
                if (after != null) {
                    after.run();
                }
            }
        });
    }
}

