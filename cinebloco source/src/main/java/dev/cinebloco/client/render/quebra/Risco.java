/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.mojang.blaze3d.vertex.VertexConsumer
 *  net.minecraft.client.Camera
 *  net.minecraft.client.multiplayer.ClientLevel
 *  net.minecraft.client.particle.Particle
 *  net.minecraft.client.particle.ParticleRenderType
 *  net.minecraft.client.renderer.texture.TextureAtlasSprite
 *  net.minecraft.util.Mth
 *  net.minecraft.world.phys.Vec3
 *  org.joml.Vector3f
 *  org.joml.Vector3fc
 */
package dev.cinebloco.client.render.quebra;

import com.mojang.blaze3d.vertex.VertexConsumer;
import dev.cinebloco.client.render.quebra.Modelo;
import net.minecraft.client.Camera;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleRenderType;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;
import org.joml.Vector3f;
import org.joml.Vector3fc;

final class Risco
extends Particle {
    private final Vector3f direita;
    private final Vector3f cima;
    private final float meiaLarg;
    private final float meiaAlt;
    private final TextureAtlasSprite branco = Modelo.folha("branco");

    Risco(ClientLevel level, Vec3 centro, Vector3f direita, Vector3f cima, float meiaLarg, float meiaAlt) {
        super(level, centro.f_82479_, centro.f_82480_, centro.f_82481_);
        this.direita = new Vector3f((Vector3fc)direita);
        this.cima = new Vector3f((Vector3fc)cima);
        this.meiaLarg = meiaLarg;
        this.meiaAlt = meiaAlt;
        this.f_107219_ = false;
        this.f_107226_ = 0.0f;
        this.f_107225_ = 7;
    }

    public void m_5989_() {
        if (this.f_107224_++ >= this.f_107225_) {
            this.m_107274_();
        }
    }

    public ParticleRenderType m_7556_() {
        return ParticleRenderType.f_107429_;
    }

    public void m_5744_(VertexConsumer vc, Camera camera, float pt) {
        float t = Mth.m_14036_((float)(((float)this.f_107224_ + pt) / (float)this.f_107225_), (float)0.0f, (float)1.0f);
        float h = this.meiaAlt * Math.max(0.035f, 1.0f - t / 0.3f);
        float w = this.meiaLarg * (t < 0.3f ? 1.0f : Math.max(0.03f, 1.0f - (t - 0.3f) / 0.55f));
        float luz = t < 0.85f ? 1.0f : Math.max(0.0f, 1.0f - (t - 0.85f) / 0.15f);
        Vec3 cam = camera.m_90583_();
        float px = (float)(this.f_107212_ - cam.f_82479_);
        float py = (float)(this.f_107213_ - cam.f_82480_);
        float pz = (float)(this.f_107214_ - cam.f_82481_);
        float u = this.branco.m_118367_(8.0);
        float v = this.branco.m_118393_(8.0);
        float[][] c = new float[][]{{-1.0f, 1.0f}, {-1.0f, -1.0f}, {1.0f, -1.0f}, {1.0f, 1.0f}};
        for (int lado = 0; lado < 2; ++lado) {
            for (int i = 0; i < 4; ++i) {
                float[] k = c[lado == 0 ? i : 3 - i];
                vc.m_5483_((double)(px + this.direita.x * k[0] * w + this.cima.x * k[1] * h), (double)(py + this.direita.y * k[0] * w + this.cima.y * k[1] * h), (double)(pz + this.direita.z * k[0] * w + this.cima.z * k[1] * h)).m_7421_(u, v).m_85950_(1.0f, 1.0f, 0.96f, luz).m_85969_(0xF000F0).m_5752_();
            }
        }
    }
}

