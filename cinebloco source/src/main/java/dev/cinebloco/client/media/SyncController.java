/*
 * Decompiled with CFR 0.152.
 */
package dev.cinebloco.client.media;

import java.util.Locale;

final class SyncController {
    static final long STARTUP_TOLERANCE_MS = 600L;
    static final long STARTUP_TOLERANCE_SLOW_MS = 1000L;
    static final long STARTUP_REVEAL_MS = 1500L;
    static final int MAX_STARTUP_SEEKS = 2;
    static final long STARTUP_GIVE_UP_MS = 6000L;
    static final long RATE_LIMIT_MS = 2500L;
    static final long MIN_SEEK_INTERVAL_MS = 6000L;
    static final long RATE_LIMIT_SLOW_MS = 5000L;
    static final long MIN_SEEK_INTERVAL_SLOW_MS = 20000L;
    static final long SETTLE_TIMEOUT_MS = 7000L;
    static final long CONFIRM_MS = 300L;
    static final long CONFIRM_SLOW_STARTUP_MS = 1200L;
    static final long CONFIRM_SLOW_AFTER_SEEK_MS = 800L;
    static final long STALL_MS = 700L;
    static final long RATE_START_MS = 120L;
    static final long RATE_STOP_MS = 30L;
    static final long JUMP_SEEK_MS = 300L;
    static final long JUMP_LEAD_MAX_MS = 200L;
    static final long SEEK_RETRY_MS = 350L;
    private static volatile long seekSlow = 900L;
    private static volatile long seekFast = 250L;
    private static volatile long openSlow = 1600L;
    private static volatile long openFast = 250L;
    private final boolean slowSource;
    private final long createdAt;
    private long openTook = -1L;
    private long playingSince = -1L;
    private boolean startupDone;
    private boolean settling;
    private boolean correcting;
    private boolean jumpPending;
    private long settleStart;
    private long lastSeekAt = -4611686018427387904L;
    private long lastMeasured = -1L;
    private long lastSeekTo = -1L;
    private long lastLead;
    private long resumedDue;
    private boolean retryPending;
    private boolean retried;
    private boolean awaitingResume;
    private boolean jumpSeek;
    private boolean audioClock;
    private long prevRaw = Long.MIN_VALUE;
    private long lastChangeAt;
    private long spanStart = -1L;
    private int seeks;
    private int startupSeeks;

    SyncController(boolean slowSource, long now) {
        this(slowSource, now, false);
    }

    SyncController(boolean slowSource, long now, boolean warm) {
        this.slowSource = slowSource;
        this.createdAt = now;
        if (warm) {
            this.openTook = 0L;
            this.startupDone = true;
        }
    }

    static boolean slow(String url) {
        String u = url.toLowerCase(Locale.ROOT);
        if (!u.contains("://") || u.startsWith("file:")) {
            return false;
        }
        return !u.contains("://127.0.0.1") && !u.contains("://localhost") && !u.contains("://[::1]");
    }

    static long openLead(boolean slowSource) {
        return slowSource ? openSlow : openFast;
    }

    boolean startupDone() {
        return this.startupDone;
    }

    boolean settling() {
        return this.settling;
    }

    int seeks() {
        return this.seeks;
    }

    void skipStartup() {
        this.startupDone = true;
    }

    void started(long at, boolean audio) {
        if (audio) {
            this.audioClock = true;
        }
        if (this.openTook >= 0L || at <= 0L) {
            return;
        }
        this.openTook = Math.max(0L, at - this.createdAt);
        if (this.slowSource) {
            openSlow = SyncController.ema(openSlow, this.openTook);
        } else {
            openFast = SyncController.ema(openFast, this.openTook);
        }
    }

    void jumped() {
        this.jumpPending = true;
    }

    void seekResumed(long due) {
        if (!this.awaitingResume || this.lastSeekTo < 0L) {
            return;
        }
        this.awaitingResume = false;
        this.resumedDue = due;
        long took = Math.max(0L, due - this.settleStart);
        this.lastMeasured = Math.max(40L, Math.min(4000L, took));
        if (this.slowSource) {
            seekSlow = SyncController.emaSeek(seekSlow, this.lastMeasured);
        } else {
            seekFast = SyncController.emaSeek(seekFast, this.lastMeasured);
        }
        if (this.startupDone && this.jumpSeek && !this.retried && took - this.lastLead > 350L) {
            this.retryPending = true;
        }
    }

    Action update(long now, boolean playing, long raw, long est, long target, long loopDur) {
        long drift;
        long confirm = this.startupDone || !this.slowSource || this.settling ? 300L : (this.startupSeeks == 0 ? 1200L : 800L);
        boolean advancing = this.track(now, playing, raw, confirm);
        if (!this.startupDone) {
            this.jumpPending = false;
        }
        if (this.jumpPending && playing && est >= 0L) {
            this.jumpPending = false;
            drift = SyncController.wrapDrift(target - est, loopDur);
            if (Math.abs(drift) > 300L) {
                Action a = this.seek(now, est + drift, Math.min(this.seekLead(), 200L), loopDur, false);
                this.jumpSeek = true;
                return a;
            }
        }
        if (this.retryPending && playing) {
            long drift2;
            this.retryPending = false;
            long pos = this.lastSeekTo + Math.max(0L, now - this.resumedDue);
            if (loopDur > 0L) {
                pos = Math.floorMod(pos, loopDur);
            }
            if ((drift2 = SyncController.wrapDrift(target - pos, loopDur)) > 350L) {
                Action a = this.seek(now, pos + drift2, Math.min(this.seekLead(), 200L), loopDur, true);
                this.jumpSeek = true;
                return a;
            }
        }
        if (this.settling) {
            boolean resumed;
            boolean bl = resumed = advancing && now - this.settleStart >= 500L && (!this.audioClock || this.resumedDue != 0L || now - this.settleStart > 2500L);
            if (resumed || now - this.settleStart > 7000L) {
                this.settling = false;
                if (resumed && this.resumedDue == 0L) {
                    this.lastMeasured = Math.max(80L, Math.min(4000L, now - this.settleStart - 300L));
                    if (this.slowSource) {
                        seekSlow = SyncController.ema(seekSlow, this.lastMeasured);
                    } else {
                        seekFast = SyncController.ema(seekFast, this.lastMeasured);
                    }
                }
            }
            return Action.NONE;
        }
        if (!playing) {
            return Action.NONE;
        }
        if (this.playingSince < 0L) {
            this.playingSince = now;
        }
        if (!advancing) {
            if (!this.startupDone && now - this.playingSince > 6000L) {
                this.startupDone = true;
            }
            return Action.NONE;
        }
        if (this.openTook < 0L) {
            this.openTook = Math.max(0L, this.spanStart - this.createdAt);
            if (this.slowSource) {
                openSlow = SyncController.ema(openSlow, this.openTook);
            } else {
                openFast = SyncController.ema(openFast, this.openTook);
            }
        }
        if (est < 0L) {
            return Action.NONE;
        }
        drift = SyncController.wrapDrift(target - est, loopDur);
        if (!this.startupDone) {
            boolean far;
            long tolerance;
            long l = tolerance = this.slowSource ? 1000L : 600L;
            boolean bl = this.startupSeeks == 0 ? Math.abs(drift) > tolerance : (far = Math.abs(drift) > 1500L);
            if (far && this.startupSeeks < 2) {
                ++this.startupSeeks;
                long lead = this.startupSeeks > 1 ? (this.lastMeasured > 0L ? this.lastMeasured : this.seekLead()) : (this.slowSource ? Math.max(this.seekLead(), Math.min(4000L, this.openTook * 4L / 5L)) : this.seekLead());
                return this.seek(now, est + drift, lead, loopDur, false);
            }
            this.startupDone = true;
        }
        long limit = this.slowSource ? 5000L : 2500L;
        long ad = Math.abs(drift);
        if (ad > limit) {
            long interval;
            long l = interval = this.slowSource ? 20000L : 6000L;
            if (now - this.lastSeekAt >= interval) {
                return this.seek(now, est + drift, this.seekLead(), loopDur, false);
            }
            this.correcting = true;
            return new Action(-1L, drift > 0L ? 1.06f : 0.94f);
        }
        if (ad > 120L) {
            this.correcting = true;
        } else if (ad < 30L) {
            this.correcting = false;
        }
        if (!this.correcting) {
            return new Action(-1L, 1.0f);
        }
        float r = (float)Math.max(0.015, Math.min(0.06, (double)ad / 5000.0));
        return new Action(-1L, drift > 0L ? 1.0f + r : 1.0f - r);
    }

    private boolean track(long now, boolean playing, long raw, long confirm) {
        if (!playing || raw < 0L) {
            this.prevRaw = Long.MIN_VALUE;
            this.spanStart = -1L;
            return false;
        }
        if (this.prevRaw == Long.MIN_VALUE) {
            this.prevRaw = raw;
            this.lastChangeAt = now;
            this.spanStart = -1L;
            return false;
        }
        if (raw != this.prevRaw) {
            boolean jump;
            boolean bl = jump = raw < this.prevRaw || raw - this.prevRaw > 2000L;
            if (jump || this.spanStart < 0L) {
                this.spanStart = now;
            }
            this.prevRaw = raw;
            this.lastChangeAt = now;
        } else if (now - this.lastChangeAt > 700L) {
            this.spanStart = -1L;
        }
        return this.spanStart >= 0L && now - this.spanStart >= confirm;
    }

    private long seekLead() {
        return this.slowSource ? seekSlow : seekFast;
    }

    private static long wrapDrift(long drift, long loopDur) {
        if (loopDur <= 0L) {
            return drift;
        }
        return (drift = Math.floorMod(drift, loopDur)) > loopDur / 2L ? drift - loopDur : drift;
    }

    private Action seek(long now, long goal, long lead, long loopDur, boolean retry) {
        this.retried = retry;
        this.jumpSeek = false;
        this.settling = true;
        this.correcting = false;
        this.settleStart = now;
        this.prevRaw = Long.MIN_VALUE;
        this.spanStart = -1L;
        this.lastSeekAt = now;
        ++this.seeks;
        long to = goal + lead;
        if (loopDur > 0L) {
            to = Math.floorMod(to, loopDur);
        }
        this.lastSeekTo = Math.max(0L, to);
        this.lastLead = lead;
        this.resumedDue = 0L;
        this.awaitingResume = true;
        return new Action(this.lastSeekTo, 1.0f);
    }

    private static long ema(long old, long measured) {
        long m = Math.max(80L, Math.min(4000L, measured));
        return (old + m) / 2L;
    }

    private static long emaSeek(long old, long measured) {
        long m = Math.max(40L, Math.min(4000L, measured));
        return (old + m) / 2L;
    }

    static void resetLearning() {
        seekSlow = 900L;
        seekFast = 250L;
        openSlow = 1600L;
        openFast = 250L;
    }

    record Action(long seekTo, float rate) {
        static final Action NONE = new Action(-1L, 0.0f);
    }
}

