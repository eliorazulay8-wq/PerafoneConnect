/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.sun.jna.Pointer
 */
package dev.cinebloco.client.audio;

import com.sun.jna.Pointer;
import java.nio.ByteBuffer;
import java.util.ArrayDeque;

public final class PcmRing {
    public static final long UNKNOWN = Long.MIN_VALUE;
    private final byte[] data;
    private final int bytesPerSecond;
    private int r;
    private int w;
    private int size;
    private long writtenTotal;
    private long readTotal;
    private final ArrayDeque<long[]> marks = new ArrayDeque();
    private long pausedAt;

    public PcmRing(int capacityBytes, int bytesPerSecond) {
        this.data = new byte[capacityBytes];
        this.bytesPerSecond = bytesPerSecond;
    }

    public synchronized void write(Pointer src, int bytes, long dueWallMs) {
        if (bytes <= 0) {
            return;
        }
        int cap = this.data.length;
        long offset = 0L;
        if (bytes > cap) {
            offset = bytes - cap;
            dueWallMs += offset * 1000L / (long)this.bytesPerSecond;
            bytes = cap;
        }
        this.makeRoom(bytes);
        int first = Math.min(bytes, cap - this.w);
        src.read(offset, this.data, this.w, first);
        if (bytes > first) {
            src.read(offset + (long)first, this.data, 0, bytes - first);
        }
        this.commit(bytes, dueWallMs);
    }

    public synchronized void write(byte[] src, int off, int bytes, long dueWallMs) {
        if (bytes <= 0) {
            return;
        }
        int cap = this.data.length;
        if (bytes > cap) {
            int skip = bytes - cap;
            off += skip;
            dueWallMs += (long)skip * 1000L / (long)this.bytesPerSecond;
            bytes = cap;
        }
        this.makeRoom(bytes);
        int first = Math.min(bytes, cap - this.w);
        System.arraycopy(src, off, this.data, this.w, first);
        if (bytes > first) {
            System.arraycopy(src, off + first, this.data, 0, bytes - first);
        }
        this.commit(bytes, dueWallMs);
    }

    private void makeRoom(int bytes) {
        int overflow = this.size + bytes - this.data.length;
        if (overflow > 0) {
            this.r = (this.r + overflow) % this.data.length;
            this.size -= overflow;
            this.readTotal += (long)overflow;
        }
    }

    private void commit(int bytes, long dueWallMs) {
        this.w = (this.w + bytes) % this.data.length;
        this.size += bytes;
        this.marks.addLast(new long[]{this.writtenTotal, dueWallMs});
        this.writtenTotal += (long)bytes;
        this.trimMarks();
    }

    public synchronized void copyPendingTo(PcmRing dst, long fromDueMs) {
        if (this.size == 0 || this.marks.isEmpty()) {
            return;
        }
        long[][] ms = (long[][])this.marks.toArray((T[])new long[0][]);
        int frame = 4;
        for (int i = 0; i < ms.length; ++i) {
            long due;
            long segDueEnd;
            long segEnd;
            long segStart = Math.max(ms[i][0], this.readTotal);
            long l = segEnd = i + 1 < ms.length ? ms[i + 1][0] : this.writtenTotal;
            if (segEnd <= segStart || (segDueEnd = (due = ms[i][1] + (segStart - ms[i][0]) * 1000L / (long)this.bytesPerSecond) + (segEnd - segStart) * 1000L / (long)this.bytesPerSecond) <= fromDueMs) continue;
            if (due < fromDueMs) {
                long skip = (fromDueMs - due) * (long)this.bytesPerSecond / 1000L / (long)frame * (long)frame;
                due += skip * 1000L / (long)this.bytesPerSecond;
                if (segEnd <= (segStart += skip)) continue;
            }
            int len = (int)(segEnd - segStart);
            byte[] tmp = new byte[len];
            int pos = (int)(((long)this.r + (segStart - this.readTotal)) % (long)this.data.length);
            int first = Math.min(len, this.data.length - pos);
            System.arraycopy(this.data, pos, tmp, 0, first);
            if (len > first) {
                System.arraycopy(this.data, 0, tmp, first, len - first);
            }
            dst.write(tmp, 0, len, due);
        }
    }

    public synchronized long headDueMs() {
        if (this.size == 0 || this.marks.isEmpty()) {
            return Long.MIN_VALUE;
        }
        long[] best = null;
        for (long[] m : this.marks) {
            if (m[0] > this.readTotal) break;
            best = m;
        }
        if (best == null) {
            best = this.marks.peekFirst();
        }
        return (long)(best[1] + (this.readTotal - best[0]) * 1000L / (long)this.bytesPerSecond);
    }

    public synchronized int read(ByteBuffer out, int max) {
        int n = Math.min(this.size, Math.min(max, out.remaining()));
        int cap = this.data.length;
        int first = Math.min(n, cap - this.r);
        out.put(this.data, this.r, first);
        if (n > first) {
            out.put(this.data, 0, n - first);
        }
        this.r = (this.r + n) % cap;
        this.size -= n;
        this.readTotal += (long)n;
        this.trimMarks();
        return n;
    }

    public synchronized int read(byte[] dst, int off, int len) {
        int n = Math.min(this.size, Math.min(len, dst.length - off));
        int cap = this.data.length;
        int first = Math.min(n, cap - this.r);
        System.arraycopy(this.data, this.r, dst, off, first);
        if (n > first) {
            System.arraycopy(this.data, 0, dst, off + first, n - first);
        }
        this.r = (this.r + n) % cap;
        this.size -= n;
        this.readTotal += (long)n;
        this.trimMarks();
        return n;
    }

    public synchronized int skip(int bytes) {
        int n = Math.min(this.size, Math.max(0, bytes));
        this.r = (this.r + n) % this.data.length;
        this.size -= n;
        this.readTotal += (long)n;
        this.trimMarks();
        return n;
    }

    public synchronized void pause(long nowMs) {
        if (this.pausedAt == 0L) {
            this.pausedAt = nowMs;
        }
    }

    public synchronized void resume(long nowMs) {
        if (this.pausedAt != 0L) {
            long shift = nowMs - this.pausedAt;
            for (long[] m : this.marks) {
                m[1] = m[1] + shift;
            }
            this.pausedAt = 0L;
        }
    }

    public synchronized void clear() {
        this.size = 0;
        this.w = 0;
        this.r = 0;
        this.readTotal = this.writtenTotal;
        this.marks.clear();
        this.pausedAt = 0L;
    }

    public synchronized int available() {
        return this.size;
    }

    public int bytesPerSecond() {
        return this.bytesPerSecond;
    }

    private void trimMarks() {
        while (this.marks.size() > 1) {
            long[] second = null;
            int i = 0;
            for (long[] m : this.marks) {
                if (i++ != 1) continue;
                second = m;
                break;
            }
            if (second == null || second[0] > this.readTotal) break;
            this.marks.pollFirst();
        }
        while (this.marks.size() > 512) {
            this.marks.pollFirst();
        }
    }
}

