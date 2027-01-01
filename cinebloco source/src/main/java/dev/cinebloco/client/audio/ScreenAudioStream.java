/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.client.sounds.AudioStream
 *  org.lwjgl.BufferUtils
 */
package dev.cinebloco.client.audio;

import dev.cinebloco.CineBloco;
import dev.cinebloco.client.audio.PcmRing;
import java.nio.ByteBuffer;
import javax.sound.sampled.AudioFormat;
import net.minecraft.client.sounds.AudioStream;
import org.lwjgl.BufferUtils;

public final class ScreenAudioStream
implements AudioStream {
    private static final int EARLY_TOLERANCE_MS = 30;
    private static final int LATE_TOLERANCE_MS = 80;
    private static final int QUEUE_MS = 200;
    private final PcmRing ring;
    private final AudioFormat format;
    private final int rate;
    private final int inFrame;
    private final int outFrame;
    private final int latencyMs;
    private byte[] scratch = new byte[0];
    private volatile boolean closed;
    private final long createdAt = System.currentTimeMillis();
    private volatile long firstSoundAt;
    private long startedAt;
    private long framesOut;

    public ScreenAudioStream(PcmRing ring, int rate, int inChannels, int outChannels, int latencyMs) {
        this.ring = ring;
        this.rate = rate;
        this.format = new AudioFormat(rate, 16, outChannels, true, false);
        this.inFrame = inChannels * 2;
        this.outFrame = outChannels * 2;
        this.latencyMs = latencyMs;
    }

    public AudioFormat m_6206_() {
        return this.format;
    }

    public ByteBuffer m_7118_(int size) {
        long queued;
        long playAt;
        int frames = Math.max(1, Math.min(size / this.outFrame, this.rate / 20));
        ByteBuffer out = BufferUtils.createByteBuffer((int)(frames * this.outFrame));
        long now = System.currentTimeMillis();
        if (this.startedAt == 0L) {
            this.startedAt = now;
        }
        long l = playAt = (queued = this.framesOut * 1000L / (long)this.rate) < 200L ? this.startedAt + queued + (long)(this.latencyMs - 200) : now + (long)this.latencyMs;
        if (!this.closed) {
            int silence = 0;
            long due = this.ring.headDueMs();
            if (due != Long.MIN_VALUE) {
                long diff = due - playAt;
                if (diff > 30L) {
                    silence = (int)Math.min((long)frames, diff * (long)this.rate / 1000L);
                } else if (diff < -80L) {
                    long late = Math.min((long)this.rate, -diff * (long)this.rate / 1000L);
                    this.ring.skip((int)late * this.inFrame);
                }
            }
            for (int i = 0; i < silence * this.outFrame; ++i) {
                out.put((byte)0);
            }
            this.copy(out, frames - silence, playAt + (long)silence * 1000L / (long)this.rate);
        }
        while (out.hasRemaining()) {
            out.put((byte)0);
        }
        out.flip();
        this.framesOut += (long)frames;
        return out;
    }

    private void copy(ByteBuffer out, int frames, long playAt) {
        if (frames <= 0) {
            return;
        }
        int need = frames * this.inFrame;
        if (this.scratch.length < need) {
            this.scratch = new byte[need];
        }
        int got = this.ring.read(this.scratch, 0, need);
        got -= got % this.inFrame;
        if (this.firstSoundAt == 0L && got > 0) {
            this.firstSoundAt = Math.max(playAt, this.createdAt + 1L);
            if (Boolean.getBoolean("cinebloco.debugvlc")) {
                CineBloco.LOG.info("[CineBloco/av] som saindo {} ms depois de criar o som do aparelho", (Object)(this.firstSoundAt - this.createdAt));
            }
        }
        if (this.inFrame == this.outFrame) {
            out.put(this.scratch, 0, got);
            return;
        }
        int i = 0;
        while (i + 3 < got) {
            short l = (short)(this.scratch[i] & 0xFF | this.scratch[i + 1] << 8);
            short r = (short)(this.scratch[i + 2] & 0xFF | this.scratch[i + 3] << 8);
            int m = (l + r) / 2;
            out.put((byte)m);
            out.put((byte)(m >> 8));
            i += 4;
        }
    }

    public long firstSoundAt() {
        return this.firstSoundAt;
    }

    public void close() {
        this.closed = true;
    }
}

