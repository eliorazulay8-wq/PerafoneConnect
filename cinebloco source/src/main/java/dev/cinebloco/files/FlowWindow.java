/*
 * Decompiled with CFR 0.152.
 */
package dev.cinebloco.files;

import java.util.ArrayDeque;

public final class FlowWindow {
    public static final int CHUNK = 30720;
    private static final long MIN_WINDOW = 61440L;
    private static final long MAX_WINDOW = 0x800000L;
    private static final double GOOD_MS = 60.0;
    private static final double BAD_MS = 200.0;
    private final ArrayDeque<long[]> pending = new ArrayDeque();
    private long window = 122880L;
    private long sent;
    private long acked;
    private double baseRtt = -1.0;
    private long lastCut;
    private long startedAt = System.nanoTime();
    private long rateFrom;
    private long rateAt = System.nanoTime();
    private double rate;

    public boolean canSend() {
        return this.sent - this.acked < this.window;
    }

    public void sent(long end) {
        this.sent = end;
        this.pending.add(new long[]{end, System.nanoTime()});
    }

    public void ack(long received) {
        if (received <= this.acked) {
            return;
        }
        this.acked = received;
        long now = System.nanoTime();
        long sentAt = -1L;
        while (!this.pending.isEmpty() && this.pending.peekFirst()[0] <= received) {
            sentAt = this.pending.pollFirst()[1];
        }
        if (now - this.rateAt > 500000000L) {
            double r = (double)(this.acked - this.rateFrom) / ((double)(now - this.rateAt) / 1.0E9);
            this.rate = this.rate == 0.0 ? r : this.rate * 0.5 + r * 0.5;
            this.rateFrom = this.acked;
            this.rateAt = now;
        }
        if (sentAt < 0L) {
            return;
        }
        double rtt = (double)(now - sentAt) / 1000000.0;
        this.baseRtt = this.baseRtt < 0.0 || rtt < this.baseRtt ? rtt : (this.baseRtt += (rtt - this.baseRtt) * 0.002);
        if (rtt > this.baseRtt + 200.0) {
            if (now - this.lastCut > (long)((this.baseRtt + 200.0) * 1000000.0)) {
                this.window = Math.max(61440L, (long)((double)this.window * 0.7));
                this.lastCut = now;
            }
        } else if (rtt < this.baseRtt + 60.0) {
            this.window = Math.min(0x800000L, this.window + 30720L);
        }
    }

    public long acked() {
        return this.acked;
    }

    public double rate() {
        if (this.rate > 0.0) {
            return this.rate;
        }
        double secs = (double)(System.nanoTime() - this.startedAt) / 1.0E9;
        return secs > 0.2 ? (double)this.acked / secs : 0.0;
    }
}

