/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  javax.annotation.Nullable
 *  net.minecraft.client.Minecraft
 *  net.minecraft.client.resources.sounds.SoundInstance
 *  net.minecraft.client.sounds.SoundManager
 *  net.minecraft.sounds.SoundSource
 *  net.minecraft.world.phys.Vec3
 */
package dev.cinebloco.client.media;

import dev.cinebloco.CineBloco;
import dev.cinebloco.client.audio.PcmRing;
import dev.cinebloco.client.audio.ScreenAudioStream;
import dev.cinebloco.client.audio.ScreenSoundInstance;
import dev.cinebloco.client.media.MediaDevice;
import dev.cinebloco.client.media.VideoSession;
import dev.cinebloco.config.CBConfig;
import javax.annotation.Nullable;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.client.sounds.SoundManager;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.phys.Vec3;

final class AudioSink {
    private final MediaDevice device;
    @Nullable
    private PcmRing ring;
    @Nullable
    private VideoSession attached;
    @Nullable
    private ScreenSoundInstance sound;
    @Nullable
    private ScreenAudioStream stream;
    private boolean allowedLastTick;
    private int range = -1;
    private boolean spatial;
    private boolean zone;
    private long retryAt;
    private long attachedAt;

    AudioSink(MediaDevice device) {
        this.device = device;
    }

    void tick(@Nullable VideoSession session, boolean allowed) {
        this.allowedLastTick = allowed;
        SoundManager sm = Minecraft.m_91087_().m_91106_();
        if (!allowed || session == null || !session.audioActive()) {
            this.stop((String)(!allowed ? "sem vaga/alcance" : (session == null ? "sem player" : "player parado (estado " + session.state() + ")")));
            return;
        }
        if (this.attached != session || this.ring == null) {
            this.stop("trocou de player");
            this.ring = new PcmRing(768000, 192000);
            session.player.addSink(this.ring);
            this.attached = session;
            this.attachedAt = System.currentTimeMillis();
        }
        PcmRing pcm = this.ring;
        boolean wantSpatial = this.device.spatialSound();
        int wantRange = this.device.audioRange();
        boolean wantZone = this.device.zoneSound();
        if (this.sound != null && (this.range != wantRange || this.spatial != wantSpatial || this.zone != wantZone)) {
            this.stopSound(sm);
        }
        if (this.sound == null || !sm.m_120403_((SoundInstance)this.sound)) {
            ScreenAudioStream stream;
            long now = System.currentTimeMillis();
            if (now < this.retryAt) {
                return;
            }
            if (pcm.available() == 0 && now - this.attachedAt < 1500L) {
                return;
            }
            this.retryAt = now + 2000L;
            if (this.sound != null) {
                sm.m_120399_((SoundInstance)this.sound);
            }
            this.stream = stream = new ScreenAudioStream(pcm, 48000, 2, wantSpatial ? 1 : 2, CBConfig.safe(CBConfig.AUDIO_DELAY_MS, 200));
            final VideoSession owner = session;
            this.sound = new ScreenSoundInstance(stream, AudioSink.category(), wantRange, wantSpatial, wantZone, new ScreenSoundInstance.Target(){

                @Override
                public boolean alive() {
                    return AudioSink.this.attached == owner && !owner.player.released() && AudioSink.this.device.alive();
                }

                @Override
                public Vec3 position() {
                    return AudioSink.this.device.soundPosition();
                }

                @Override
                public float volume() {
                    return AudioSink.this.device.soundVolume(owner);
                }
            });
            this.range = wantRange;
            this.spatial = wantSpatial;
            this.zone = wantZone;
            sm.m_120367_((SoundInstance)this.sound);
        }
    }

    boolean wantsAudio() {
        return this.allowedLastTick;
    }

    boolean soundStartedFor(VideoSession v) {
        ScreenAudioStream s = this.stream;
        long at = s == null ? 0L : s.firstSoundAt();
        return this.attached == v && at > 0L && System.currentTimeMillis() >= at;
    }

    boolean playing() {
        return this.sound != null && Minecraft.m_91087_().m_91106_().m_120403_((SoundInstance)this.sound);
    }

    void stop() {
        this.stop("");
    }

    private void stop(String why) {
        if (this.ring != null && this.attached != null && Boolean.getBoolean("cinebloco.debugvlc") && this.ring.available() > 0) {
            CineBloco.LOG.info("[CineBloco] som parado com {} ms ainda no anel: {} ({})", new Object[]{(long)this.ring.available() * 1000L / (long)this.ring.bytesPerSecond(), this.device.debugName(), why});
        }
        this.stopSound(Minecraft.m_91087_().m_91106_());
        if (this.attached != null && this.ring != null) {
            this.attached.player.removeSink(this.ring);
        }
        this.attached = null;
        this.ring = null;
    }

    private void stopSound(SoundManager sm) {
        if (this.sound != null) {
            sm.m_120399_((SoundInstance)this.sound);
        }
        this.sound = null;
        this.stream = null;
        this.range = -1;
    }

    private static SoundSource category() {
        return switch (CBConfig.safe(CBConfig.SOUND_CATEGORY, CBConfig.SoundCategoryChoice.RECORDS)) {
            case CBConfig.SoundCategoryChoice.MUSIC -> SoundSource.MUSIC;
            case CBConfig.SoundCategoryChoice.AMBIENT -> SoundSource.AMBIENT;
            case CBConfig.SoundCategoryChoice.BLOCKS -> SoundSource.BLOCKS;
            case CBConfig.SoundCategoryChoice.MASTER -> SoundSource.MASTER;
            default -> SoundSource.RECORDS;
        };
    }
}

