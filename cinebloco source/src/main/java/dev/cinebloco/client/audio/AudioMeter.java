/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.sun.jna.Pointer
 */
package dev.cinebloco.client.audio;

import com.sun.jna.Pointer;
import java.util.Arrays;

public final class AudioMeter {
    public static final int BANDS = 16;
    private static final int N = 512;
    private static final int FRAMES = 96;
    private static final float[] WINDOW;
    private static final int[] EDGES;
    private final long[] due = new long[96];
    private final float[][] bands = new float[96][16];
    private int head;
    private final short[] pcm = new short[1024];
    private final float[] re = new float[512];
    private final float[] im = new float[512];

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    public void analyze(Pointer samples, int frames, long dueMs) {
        int n = Math.min(512, frames);
        if (n < 64) {
            return;
        }
        samples.read(0L, this.pcm, 0, n * 2);
        for (int i = 0; i < 512; ++i) {
            float v = i < n ? (float)(this.pcm[i * 2] + this.pcm[i * 2 + 1]) / 65536.0f : 0.0f;
            this.re[i] = v * WINDOW[i];
            this.im[i] = 0.0f;
        }
        AudioMeter.fft(this.re, this.im);
        float[] out = new float[16];
        for (int b = 0; b < 16; ++b) {
            float peak = 0.0f;
            for (int k = EDGES[b]; k < EDGES[b + 1] && k < 256; ++k) {
                float m = this.re[k] * this.re[k] + this.im[k] * this.im[k];
                if (!(m > peak)) continue;
                peak = m;
            }
            double db = 10.0 * Math.log10((double)peak + 1.0E-12) - 20.0 * Math.log10(128.0) + (double)b * 0.9;
            out[b] = (float)Math.max(0.0, Math.min(1.0, (db + 62.0) / 54.0));
        }
        AudioMeter audioMeter = this;
        synchronized (audioMeter) {
            this.head = (this.head + 1) % 96;
            this.due[this.head] = dueMs;
            this.bands[this.head] = out;
        }
    }

    public synchronized boolean read(long nowMs, float[] outBands) {
        int best = -1;
        long bestDue = Long.MIN_VALUE;
        for (int i = 0; i < 96; ++i) {
            long d = this.due[i];
            if (d == 0L || d > nowMs || d <= bestDue) continue;
            best = i;
            bestDue = d;
        }
        if (best < 0 || nowMs - bestDue > 400L) {
            return false;
        }
        System.arraycopy(this.bands[best], 0, outBands, 0, Math.min(16, outBands.length));
        return true;
    }

    public synchronized void clear() {
        Arrays.fill(this.due, 0L);
    }

    private static void fft(float[] re, float[] im) {
        int n = re.length;
        int j = 0;
        for (int i = 1; i < n; ++i) {
            int bit = n >> 1;
            while ((j & bit) != 0) {
                j ^= bit;
                bit >>= 1;
            }
            if (i >= (j ^= bit)) continue;
            float t = re[i];
            re[i] = re[j];
            re[j] = t;
            t = im[i];
            im[i] = im[j];
            im[j] = t;
        }
        for (int len = 2; len <= n; len <<= 1) {
            double ang = Math.PI * -2 / (double)len;
            float wr = (float)Math.cos(ang);
            float wi = (float)Math.sin(ang);
            for (int i = 0; i < n; i += len) {
                float cr = 1.0f;
                float ci = 0.0f;
                for (int k = 0; k < len / 2; ++k) {
                    int a = i + k;
                    int b = a + len / 2;
                    float tr = re[b] * cr - im[b] * ci;
                    float ti = re[b] * ci + im[b] * cr;
                    re[b] = re[a] - tr;
                    im[b] = im[a] - ti;
                    int n2 = a;
                    re[n2] = re[n2] + tr;
                    int n3 = a;
                    im[n3] = im[n3] + ti;
                    float ncr = cr * wr - ci * wi;
                    ci = cr * wi + ci * wr;
                    cr = ncr;
                }
            }
        }
    }

    static {
        int b;
        WINDOW = new float[512];
        EDGES = new int[17];
        for (int i = 0; i < 512; ++i) {
            AudioMeter.WINDOW[i] = (float)(0.5 - 0.5 * Math.cos(Math.PI * 2 * (double)i / 511.0));
        }
        double lo = Math.log(45.0);
        double hi = Math.log(16000.0);
        for (b = 0; b <= 16; ++b) {
            double hz = Math.exp(lo + (hi - lo) * (double)b / 16.0);
            AudioMeter.EDGES[b] = (int)Math.max(1L, Math.round(hz * 512.0 / 48000.0));
        }
        for (b = 1; b <= 16; ++b) {
            if (EDGES[b] > EDGES[b - 1]) continue;
            AudioMeter.EDGES[b] = EDGES[b - 1] + 1;
        }
    }
}

