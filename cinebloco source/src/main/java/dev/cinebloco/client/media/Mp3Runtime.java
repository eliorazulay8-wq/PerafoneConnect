/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  javax.annotation.Nullable
 *  net.minecraft.client.Minecraft
 *  net.minecraft.world.entity.Entity
 *  net.minecraft.world.phys.Vec3
 */
package dev.cinebloco.client.media;

import dev.cinebloco.client.ClientMp3s;
import dev.cinebloco.client.media.MediaDevice;
import dev.cinebloco.client.media.ScreenRuntime;
import dev.cinebloco.client.media.SourceRef;
import dev.cinebloco.client.media.VideoSession;
import dev.cinebloco.config.CBConfig;
import dev.cinebloco.net.C2SMp3Info;
import dev.cinebloco.net.CBNetwork;
import dev.cinebloco.portable.Mp3State;
import dev.cinebloco.screen.MediaProgram;
import java.util.UUID;
import javax.annotation.Nullable;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;

final class Mp3Runtime
extends MediaDevice {
    final int entityId;
    ClientMp3s.View view;
    @Nullable
    private Entity carrier;

    Mp3Runtime(ClientMp3s.View view) {
        this.entityId = view.entityId();
        this.view = view;
    }

    boolean mine() {
        Minecraft mc = Minecraft.m_91087_();
        return mc.f_91074_ != null && mc.f_91074_.m_19879_() == this.entityId;
    }

    UUID mp3Id() {
        return this.view.state().id;
    }

    @Override
    @Nullable
    public MediaProgram program() {
        return this.view.state().program;
    }

    @Override
    boolean alive() {
        return this.carrier != null && !this.carrier.m_213877_();
    }

    @Override
    void measure(Vec3 camera) {
        Minecraft mc = Minecraft.m_91087_();
        this.carrier = mc.f_91073_ == null ? null : mc.f_91073_.m_6815_(this.entityId);
        Mp3State st = this.view.state();
        this.visible = false;
        if (this.carrier == null) {
            this.distance = Double.MAX_VALUE;
            this.inRange = false;
            this.audible = false;
            return;
        }
        boolean mine = this.mine();
        this.distance = mine ? 0.0 : this.carrier.m_146892_().m_82554_(camera);
        this.audible = mine || st.speaker && this.distance <= (double)st.range;
        this.inRange = this.audible || st.speaker && this.distance <= (double)(st.range + 16);
    }

    @Override
    double score() {
        return this.mine() ? 9000.0 : 600.0 - this.distance * 4.0;
    }

    @Override
    int wantedHeight() {
        return 240;
    }

    @Override
    @Nullable
    SourceRef resolveSource() {
        Mp3State st = this.view.state();
        if (this.carrier == null || !st.program.hasMedia()) {
            this.ownStatus = ScreenRuntime.Status.IDLE;
            return null;
        }
        String base = "mp3:" + st.id;
        UUID id = st.id;
        SourceRef.Reporter reporter = this.mine() ? (serial, ms, image) -> {
            if (!image) {
                CBNetwork.sendToServer(new C2SMp3Info(id, serial, ms));
            }
        } : (serial, ms, image) -> {};
        return new SourceRef(base + "|", base, st.program, reporter, null);
    }

    @Override
    boolean hasScreen() {
        return false;
    }

    @Override
    boolean muted() {
        return this.view.state().muted;
    }

    @Override
    boolean spatialSound() {
        return this.view.state().speaker && !this.mine();
    }

    @Override
    int audioRange() {
        return this.view.state().range;
    }

    @Override
    Vec3 soundPosition() {
        Entity c = this.carrier;
        return c == null ? Vec3.f_82478_ : c.m_20182_().m_82520_(0.0, (double)c.m_20206_() * 0.6, 0.0);
    }

    @Override
    float soundVolume(VideoSession owner) {
        boolean meu;
        Mp3State st = this.view.state();
        if (st.muted) {
            return 0.0f;
        }
        float v = st.volume * ((float)CBConfig.safe(CBConfig.PERSONAL_VOLUME, 100).intValue() / 100.0f) * owner.fade();
        boolean bl = meu = Minecraft.m_91087_().f_91074_ != null && this.entityId == Minecraft.m_91087_().f_91074_.m_19879_();
        if (!meu && CBConfig.safe(CBConfig.MUTE_UNFOCUSED, true).booleanValue() && !Minecraft.m_91087_().m_91302_()) {
            v = 0.0f;
        }
        return v;
    }

    @Override
    String debugName() {
        return "mp3 de " + (String)(this.carrier == null ? "#" + this.entityId : this.carrier.m_7755_().getString());
    }
}

