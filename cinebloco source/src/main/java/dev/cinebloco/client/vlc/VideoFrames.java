/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.sun.jna.Memory
 *  com.sun.jna.Pointer
 *  com.sun.jna.ptr.IntByReference
 *  javax.annotation.Nullable
 */
package dev.cinebloco.client.vlc;

import com.sun.jna.Memory;
import com.sun.jna.Pointer;
import com.sun.jna.ptr.IntByReference;
import java.nio.charset.StandardCharsets;
import javax.annotation.Nullable;

public final class VideoFrames {
    private static final byte[] CHROMA_RGBA = "RGBA".getBytes(StandardCharsets.US_ASCII);
    private static final int MAX_WIDTH = 3840;
    private final Object lock = new Object();
    private final int maxHeight;
    private Memory[] bufs;
    private int width;
    private int height;
    private int writing = -1;
    private int ready = -1;
    private int reading = -1;
    private long seq;
    public volatile int formatCalls;
    public volatile int lockCalls;
    public volatile int displayCalls;
    public volatile int displayMismatch;

    VideoFrames(int maxHeight) {
        this.maxHeight = Math.max(144, maxHeight);
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    int format(Pointer chroma, IntByReference w, IntByReference h, Pointer pitches, Pointer lines) {
        ++this.formatCalls;
        int sw = w.getValue();
        int sh = h.getValue();
        if (sw <= 0 || sh <= 0) {
            return 0;
        }
        int th = Math.min(sh, this.maxHeight);
        int tw = Math.round((float)sw * ((float)th / (float)sh));
        if (tw > 3840) {
            th = Math.round((float)th * (3840.0f / (float)tw));
            tw = 3840;
        }
        tw = Math.max(2, tw + (tw & 1));
        th = Math.max(2, th + (th & 1));
        chroma.write(0L, CHROMA_RGBA, 0, 4);
        w.setValue(tw);
        h.setValue(th);
        pitches.setInt(0L, tw * 4);
        lines.setInt(0L, th);
        long size = (long)tw * (long)th * 4L;
        Object object = this.lock;
        synchronized (object) {
            this.bufs = new Memory[]{new Memory(size), new Memory(size), new Memory(size)};
            this.width = tw;
            this.height = th;
            this.reading = -1;
            this.ready = -1;
            this.writing = -1;
            ++this.seq;
        }
        return 1;
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    void cleanup() {
        Object object = this.lock;
        synchronized (object) {
            this.writing = -1;
            this.ready = -1;
        }
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    @Nullable
    Pointer lock(Pointer planes) {
        ++this.lockCalls;
        Object object = this.lock;
        synchronized (object) {
            int idx;
            if (this.bufs == null) {
                return null;
            }
            for (idx = 0; idx == this.ready || idx == this.reading; ++idx) {
            }
            this.writing = idx;
            planes.setPointer(0L, (Pointer)this.bufs[idx]);
            return Pointer.createConstant((int)(idx + 1));
        }
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    void display(Pointer picture) {
        ++this.displayCalls;
        int idx = picture == null ? -1 : (int)Pointer.nativeValue((Pointer)picture) - 1;
        Object object = this.lock;
        synchronized (object) {
            if (idx >= 0 && idx == this.writing) {
                this.ready = idx;
                this.writing = -1;
                ++this.seq;
            } else {
                ++this.displayMismatch;
            }
        }
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    @Nullable
    Frame beginRead(long lastSeq) {
        Object object = this.lock;
        synchronized (object) {
            if (this.ready < 0 || this.bufs == null || this.seq == lastSeq) {
                return null;
            }
            this.reading = this.ready;
            return new Frame(this.bufs[this.reading], this.width, this.height, this.seq);
        }
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    void endRead() {
        Object object = this.lock;
        synchronized (object) {
            this.reading = -1;
        }
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    int width() {
        Object object = this.lock;
        synchronized (object) {
            return this.width;
        }
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    int height() {
        Object object = this.lock;
        synchronized (object) {
            return this.height;
        }
    }

    public record Frame(Memory memory, int width, int height, long seq) {
    }
}

