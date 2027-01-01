/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.mojang.blaze3d.systems.RenderSystem
 *  com.mojang.blaze3d.vertex.BufferBuilder
 *  com.mojang.blaze3d.vertex.DefaultVertexFormat
 *  com.mojang.blaze3d.vertex.Tesselator
 *  com.mojang.blaze3d.vertex.VertexConsumer
 *  com.mojang.blaze3d.vertex.VertexFormat$Mode
 *  net.minecraft.client.Camera
 *  net.minecraft.client.multiplayer.ClientLevel
 *  net.minecraft.client.particle.Particle
 *  net.minecraft.client.particle.ParticleRenderType
 *  net.minecraft.resources.ResourceLocation
 *  net.minecraft.util.Mth
 *  org.joml.Quaternionf
 *  org.joml.Vector3f
 */
package dev.cinebloco.client.render.quebra;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.Tesselator;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.blaze3d.vertex.VertexFormat;
import dev.cinebloco.client.render.quebra.Destroco;
import dev.cinebloco.client.render.quebra.Imagem;
import net.minecraft.client.Camera;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleRenderType;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import org.joml.Quaternionf;
import org.joml.Vector3f;

final class Retrato
extends Particle {
    private static final int APAGA = 14;
    private final Destroco caco;
    private final Imagem.Foto foto;
    private final float x0;
    private final float x1;
    private final float y0;
    private final float y1;
    private final float[] uv;
    private final float brilho;
    private final float fase;
    private final Vector3f onde = new Vector3f();
    private final Vector3f ponto = new Vector3f();
    private final Quaternionf giro = new Quaternionf();
    private int solto;
    private boolean largou;

    Retrato(ClientLevel level, Destroco caco, Imagem.Foto foto, float x0, float x1, float y0, float y1, float[] uv, float brilho) {
        super(level, caco.x(), caco.y(), caco.z());
        this.caco = caco;
        this.foto = foto;
        this.x0 = x0;
        this.x1 = x1;
        this.y0 = y0;
        this.y1 = y1;
        this.uv = uv;
        this.brilho = brilho;
        this.fase = this.f_107223_.m_188501_() * 6.28f;
        this.f_107219_ = false;
        this.f_107225_ = 200;
        foto.pega();
    }

    public void m_5989_() {
        if (!this.caco.m_107276_() || this.solto > 14) {
            this.m_107274_();
            return;
        }
        this.m_107264_(this.caco.x(), this.caco.y(), this.caco.z());
        if (!this.caco.esperando()) {
            ++this.solto;
        }
    }

    public void m_107274_() {
        super.m_107274_();
        if (!this.largou) {
            this.largou = true;
            this.foto.larga();
        }
    }

    public ParticleRenderType m_7556_() {
        return ParticleRenderType.f_107433_;
    }

    public void m_5744_(VertexConsumer vc, Camera camera, float pt) {
        float e = this.caco.pose(pt, camera, this.onde, this.giro);
        if (e <= 0.001f) {
            return;
        }
        float t = this.caco.esperando() ? 0.0f : Mth.m_14036_((float)(((float)this.solto + pt) / 14.0f), (float)0.0f, (float)1.0f);
        float luz = this.brilho * (float)Math.pow(1.0f - t, 1.5) * (t > 0.0f ? 0.82f + 0.18f * Mth.m_14031_((float)(this.fase + ((float)this.solto + pt) * 2.4f)) : 1.0f);
        float hx = this.caco.meiaX() * e;
        float hy = this.caco.meiaY() * e;
        float z = -this.caco.meiaZ() * e - 0.0012f;
        float[][] c = new float[][]{{this.x1, this.y1}, {this.x1, this.y0}, {this.x0, this.y0}, {this.x0, this.y1}};
        Tesselator t2 = Tesselator.m_85913_();
        BufferBuilder b = t2.m_85915_();
        RenderSystem.setShaderTexture((int)0, (ResourceLocation)this.foto.onde);
        b.m_166779_(VertexFormat.Mode.QUADS, DefaultVertexFormat.f_85813_);
        for (int i = 0; i < 4; ++i) {
            this.giro.transform(this.ponto.set(c[i][0] * hx, c[i][1] * hy, z));
            b.m_5483_((double)(this.onde.x + this.ponto.x), (double)(this.onde.y + this.ponto.y), (double)(this.onde.z + this.ponto.z)).m_7421_(this.uv[i * 2], this.uv[i * 2 + 1]).m_85950_(luz, luz, luz, 1.0f).m_85969_(0xF000F0).m_5752_();
        }
        t2.m_85914_();
    }
}

