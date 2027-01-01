/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.mojang.blaze3d.systems.RenderSystem
 *  javax.annotation.Nullable
 *  net.minecraft.client.Minecraft
 *  net.minecraft.client.renderer.texture.AbstractTexture
 *  net.minecraft.resources.ResourceLocation
 */
package dev.cinebloco.client.media;

import com.mojang.blaze3d.systems.RenderSystem;
import dev.cinebloco.CineBloco;
import dev.cinebloco.client.media.SyncController;
import dev.cinebloco.client.render.CBRenderTypes;
import dev.cinebloco.client.render.VideoTexture;
import dev.cinebloco.client.vlc.VlcPlayer;
import dev.cinebloco.config.CBConfig;
import dev.cinebloco.screen.MediaProgram;
import java.util.concurrent.atomic.AtomicInteger;
import javax.annotation.Nullable;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.AbstractTexture;
import net.minecraft.resources.ResourceLocation;

public final class VideoSession {
    private static final AtomicInteger IDS = new AtomicInteger();
    private static final long OPEN_TIMEOUT_MS = 25000L;
    private static final long JUMP_MS = 900L;
    private static final boolean DEBUG = Boolean.getBoolean("cinebloco.debugvlc");
    final VlcPlayer player;
    @Nullable
    final VideoTexture texture;
    @Nullable
    final ResourceLocation textureId;
    final boolean video;
    final boolean loopAtOpen;
    final boolean warm;
    private final long openedAt = System.currentTimeMillis();
    private final SyncController sync;
    private long lastHardSeekMs;
    private float fade;
    boolean restartRequested;
    boolean failed;
    String failure = "";
    private boolean wantPlaying;
    private long lastTarget = Long.MIN_VALUE;
    private long lastTargetAt;
    private boolean lastAdvancing;
    private int seekFlushBase = -1;
    private long seekAt;
    private boolean seekLogged;

    VideoSession(String url, @Nullable String audioSlave, long startMs, boolean video, int maxHeight, boolean loop, @Nullable String videoFilter) {
        this(VlcPlayer.open(url, audioSlave, startMs, video, maxHeight, loop, videoFilter), url, loop, false);
    }

    static VideoSession adopt(VlcPlayer warmPlayer, String url) {
        return new VideoSession(warmPlayer, url, false, true);
    }

    private VideoSession(VlcPlayer player, String url, boolean loop, boolean warm) {
        this.player = player;
        this.video = player.hasVideo();
        this.loopAtOpen = loop;
        this.warm = warm;
        this.sync = new SyncController(SyncController.slow(url), this.openedAt, warm);
        if (warm) {
            this.fade = 1.0f;
        }
        if (this.video) {
            this.texture = new VideoTexture();
            this.textureId = CineBloco.id("video/" + IDS.incrementAndGet());
            Minecraft.m_91087_().m_91097_().m_118495_(this.textureId, (AbstractTexture)this.texture);
        } else {
            this.texture = null;
            this.textureId = null;
        }
    }

    void tick(MediaProgram prog, long serverNow) {
        boolean quiet;
        boolean opening;
        this.player.tick();
        int st = this.player.state();
        long now = System.currentTimeMillis();
        if (st == 7) {
            this.failed = true;
            this.failure = this.player.error().isEmpty() ? "n\u00e3o foi poss\u00edvel abrir" : this.player.error();
            return;
        }
        boolean bl = opening = st == 0 || st == 1 || st == 2;
        if (opening && now - this.openedAt > 25000L && this.player.timeMs() <= 0L) {
            this.failed = true;
            this.failure = "tempo esgotado ao abrir";
            return;
        }
        boolean loop = prog.loopsCurrent();
        if (loop != this.loopAtOpen) {
            this.restartRequested = true;
        }
        long serverDur = prog.durationMs();
        long len = this.player.lengthMs();
        long dur = serverDur > 0L ? serverDur : len;
        boolean clockPlaying = prog.clock().playing();
        boolean gamePaused = Minecraft.m_91087_().m_91104_();
        long target = prog.clock().positionAt(serverNow, dur, loop);
        boolean live = !this.player.seekable() || dur <= 0L;
        this.wantPlaying = clockPlaying && !gamePaused;
        this.sync.started(this.player.firstPlayAt(), this.player.hasAudio());
        if (this.seekFlushBase >= 0 && this.player.flushes() != this.seekFlushBase && this.player.audioAfterFlushAt() != 0L) {
            long due = this.player.audioAfterFlushDue();
            this.sync.seekResumed(due);
            if (DEBUG && !this.seekLogged) {
                this.seekLogged = true;
                CineBloco.LOG.info("[CineBloco/sync] pulo pronto: ponto novo tocando {} ms depois do pedido (som chegando em ~{} ms) | {}", new Object[]{due - this.seekAt, this.player.audioAfterFlushAt() + VideoSession.audioDelay() - this.seekAt, this.player.mrlTail()});
            }
        }
        boolean jumped = false;
        if (this.lastTarget != Long.MIN_VALUE && !live) {
            long d = target - (this.lastTarget + (this.wantPlaying && this.lastAdvancing ? now - this.lastTargetAt : 0L));
            if (loop && dur > 0L && (d = Math.floorMod(d, dur)) > dur / 2L) {
                d -= dur;
            }
            boolean bl2 = jumped = Math.abs(d) > 900L;
            if (jumped) {
                this.sync.jumped();
                if (DEBUG) {
                    CineBloco.LOG.info("[CineBloco/sync] o jogador pulou {} ms (alvo {}) | {}", new Object[]{d, target, this.player.mrlTail()});
                }
            }
        }
        this.lastTarget = target;
        this.lastTargetAt = now;
        this.lastAdvancing = this.wantPlaying;
        if (st == 6 && clockPlaying && (loop || dur > 0L && target < dur - 4000L)) {
            this.restartRequested = true;
        }
        boolean asked = false;
        if (!clockPlaying || gamePaused) {
            if (!clockPlaying) {
                this.sync.skipStartup();
            }
            if (st == 3) {
                this.player.requestPause(true);
                asked = true;
            }
            if (!live && st == 4 && Math.abs(this.player.timeMs() - target) > 500L && (jumped || now - this.lastHardSeekMs > 1000L)) {
                this.player.requestSeek(target);
                this.lastHardSeekMs = now;
                asked = true;
            }
        } else {
            if (st == 4) {
                this.player.requestPause(false);
                asked = true;
            }
            if (live && st == 3) {
                this.sync.skipStartup();
            } else {
                long t = this.player.estimatedTimeMs();
                SyncController.Action a = this.sync.update(now, st == 3, this.player.timeMs(), t, target, loop && dur > 0L ? dur : 0L);
                if (a.seekTo() >= 0L) {
                    this.seekFlushBase = this.player.flushes();
                    this.seekAt = now;
                    this.seekLogged = false;
                    this.player.requestSeek(a.seekTo());
                    this.lastHardSeekMs = now;
                    asked = true;
                    if (DEBUG) {
                        CineBloco.LOG.info("[CineBloco/sync] pulo {} ({}): alvo {} tempo {} (lido {}) \u2192 {} | dur {} (servidor {}, vlc {}) repete {} | {}", new Object[]{this.sync.seeks(), this.sync.startupDone() ? "tocando" : "escondido no come\u00e7o", target, t, this.player.timeMs(), a.seekTo(), dur, serverDur, len, loop, this.player.mrlTail()});
                    }
                }
                if (a.rate() > 0.0f) {
                    this.player.requestRate(a.rate());
                }
            }
        }
        if (asked) {
            this.player.tick();
        }
        boolean bl3 = quiet = this.sync.settling() && !this.seekAudible(now) || !this.sync.startupDone();
        if (quiet) {
            this.fade = Math.max(0.0f, this.fade - 0.5f);
        } else if (st == 3) {
            this.fade = Math.min(1.0f, this.fade + 0.34f);
        }
    }

    private boolean seekAudible(long now) {
        if (this.seekFlushBase < 0 || this.player.flushes() == this.seekFlushBase) {
            return false;
        }
        long after = this.player.audioAfterFlushAt();
        return after != 0L && now >= after + VideoSession.audioDelay();
    }

    private static long audioDelay() {
        return CBConfig.safe(CBConfig.AUDIO_DELAY_MS, 200).intValue();
    }

    boolean startupDone() {
        return this.sync.startupDone();
    }

    boolean audioActive() {
        int st = this.player.state();
        return !this.player.released() && (st == 3 || st == 2 || st == 1 || st == 6 || st == 4 && this.wantPlaying);
    }

    String debug() {
        return this.player.stats() + " up=" + (String)(this.texture == null ? "-" : this.texture.uploads + (String)(this.texture.hasFrame() ? "(" + this.texture.width() + "x" + this.texture.height() + ")" : "")) + (this.warm ? " aquecido" : "");
    }

    float fade() {
        return this.fade;
    }

    void upload() {
        if (this.texture != null && !this.player.released()) {
            this.texture.upload(this.player);
        }
    }

    boolean hasFrame() {
        return this.texture != null && this.texture.hasFrame();
    }

    int state() {
        return this.player.state();
    }

    void release(boolean keepTexture) {
        this.player.release(keepTexture || this.textureId == null ? null : () -> VideoSession.freeTexture(this.textureId));
    }

    static void freeTexture(@Nullable ResourceLocation id) {
        if (id == null) {
            return;
        }
        RenderSystem.recordRenderCall(() -> {
            CBRenderTypes.forget(id);
            Minecraft.m_91087_().m_91097_().m_118513_(id);
        });
    }
}

