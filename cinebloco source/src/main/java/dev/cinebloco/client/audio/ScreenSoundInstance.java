/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.client.resources.sounds.AbstractTickableSoundInstance
 *  net.minecraft.client.resources.sounds.Sound
 *  net.minecraft.client.resources.sounds.Sound$Type
 *  net.minecraft.client.resources.sounds.SoundInstance
 *  net.minecraft.client.resources.sounds.SoundInstance$Attenuation
 *  net.minecraft.client.sounds.AudioStream
 *  net.minecraft.client.sounds.SoundBufferLibrary
 *  net.minecraft.client.sounds.SoundManager
 *  net.minecraft.client.sounds.WeighedSoundEvents
 *  net.minecraft.resources.ResourceLocation
 *  net.minecraft.sounds.SoundEvent
 *  net.minecraft.sounds.SoundSource
 *  net.minecraft.util.valueproviders.ConstantFloat
 *  net.minecraft.util.valueproviders.SampledFloat
 *  net.minecraft.world.phys.Vec3
 */
package dev.cinebloco.client.audio;

import dev.cinebloco.CineBloco;
import dev.cinebloco.client.audio.ScreenAudioStream;
import java.util.concurrent.CompletableFuture;
import net.minecraft.client.resources.sounds.AbstractTickableSoundInstance;
import net.minecraft.client.resources.sounds.Sound;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.client.sounds.AudioStream;
import net.minecraft.client.sounds.SoundBufferLibrary;
import net.minecraft.client.sounds.SoundManager;
import net.minecraft.client.sounds.WeighedSoundEvents;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.valueproviders.ConstantFloat;
import net.minecraft.util.valueproviders.SampledFloat;
import net.minecraft.world.phys.Vec3;

public final class ScreenSoundInstance
extends AbstractTickableSoundInstance {
    private static final SoundEvent EVENT = SoundEvent.m_262824_((ResourceLocation)CineBloco.id("tela"));
    private final ScreenAudioStream stream;
    private final int range;
    private final boolean spatial;
    private final Target target;

    public ScreenSoundInstance(ScreenAudioStream stream, SoundSource source, int range, boolean spatial, boolean zone, Target target) {
        super(EVENT, source, SoundInstance.m_235150_());
        this.stream = stream;
        this.range = Math.max(1, range);
        this.spatial = spatial;
        this.target = target;
        this.f_119578_ = false;
        this.f_119579_ = 0;
        this.f_119580_ = spatial && !zone ? SoundInstance.Attenuation.LINEAR : SoundInstance.Attenuation.NONE;
        this.f_119582_ = !spatial;
        this.update();
    }

    public WeighedSoundEvents m_6775_(SoundManager manager) {
        this.f_119570_ = new Sound(this.m_7904_().toString(), (SampledFloat)ConstantFloat.m_146458_((float)1.0f), (SampledFloat)ConstantFloat.m_146458_((float)1.0f), 1, Sound.Type.FILE, true, false, this.range);
        return new WeighedSoundEvents(this.m_7904_(), null);
    }

    public CompletableFuture<AudioStream> getStream(SoundBufferLibrary library, Sound sound, boolean looping) {
        return CompletableFuture.completedFuture(this.stream);
    }

    public boolean m_7784_() {
        return true;
    }

    public void m_7788_() {
        if (!this.target.alive()) {
            this.stream.close();
            this.m_119609_();
            return;
        }
        this.update();
    }

    private void update() {
        if (this.spatial) {
            Vec3 p = this.target.position();
            this.f_119575_ = p.f_82479_;
            this.f_119576_ = p.f_82480_;
            this.f_119577_ = p.f_82481_;
        } else {
            this.f_119577_ = 0.0;
            this.f_119576_ = 0.0;
            this.f_119575_ = 0.0;
        }
        this.f_119573_ = Math.max(0.0f, Math.min(1.0f, this.target.volume()));
    }

    public static interface Target {
        public boolean alive();

        public Vec3 position();

        public float volume();
    }
}

