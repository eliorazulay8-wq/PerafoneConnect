/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.nbt.CompoundTag
 */
package dev.cinebloco.screen;

import net.minecraft.nbt.CompoundTag;

public final class PlaybackClock {
    private boolean playing = true;
    private long anchorServerMs;
    private long anchorPositionMs;

    public boolean playing() {
        return this.playing;
    }

    public long positionAt(long serverNowMs) {
        if (!this.playing) {
            return this.anchorPositionMs;
        }
        return this.anchorPositionMs + Math.max(0L, serverNowMs - this.anchorServerMs);
    }

    public long positionAt(long serverNowMs, long durationMs, boolean loop) {
        long p = this.positionAt(serverNowMs);
        if (durationMs > 0L) {
            if (loop) {
                return Math.floorMod(p, durationMs);
            }
            return Math.min(p, durationMs);
        }
        return p;
    }

    public void play(long nowMs) {
        if (!this.playing) {
            this.anchorServerMs = nowMs;
            this.playing = true;
        }
    }

    public void pause(long nowMs) {
        if (this.playing) {
            this.anchorPositionMs = this.positionAt(nowMs);
            this.playing = false;
        }
    }

    public void seek(long nowMs, long positionMs) {
        this.anchorPositionMs = Math.max(0L, positionMs);
        this.anchorServerMs = nowMs;
    }

    public void restart(long nowMs) {
        this.seek(nowMs, 0L);
    }

    public void normalize(long nowMs, long durationMs, boolean loop) {
        if (this.playing && loop && durationMs > 0L && this.positionAt(nowMs) > durationMs * 4L) {
            this.seek(nowMs, this.positionAt(nowMs, durationMs, true));
        }
    }

    public CompoundTag save(CompoundTag t) {
        t.m_128379_("playing", this.playing);
        t.m_128356_("anchor", this.anchorServerMs);
        t.m_128356_("pos", this.anchorPositionMs);
        return t;
    }

    public PlaybackClock load(CompoundTag t) {
        this.playing = !t.m_128441_("playing") || t.m_128471_("playing");
        this.anchorServerMs = t.m_128454_("anchor");
        this.anchorPositionMs = Math.max(0L, t.m_128454_("pos"));
        return this;
    }

    public static PlaybackClock of(long nowMs, long positionMs, boolean playing) {
        PlaybackClock c = new PlaybackClock();
        c.anchorServerMs = nowMs;
        c.anchorPositionMs = Math.max(0L, positionMs);
        c.playing = playing;
        return c;
    }
}

