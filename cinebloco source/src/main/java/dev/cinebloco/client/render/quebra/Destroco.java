/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.mojang.blaze3d.vertex.VertexConsumer
 *  net.minecraft.client.Camera
 *  net.minecraft.client.multiplayer.ClientLevel
 *  net.minecraft.client.particle.Particle
 *  net.minecraft.client.particle.ParticleRenderType
 *  net.minecraft.util.Mth
 *  net.minecraft.world.entity.Entity
 *  net.minecraft.world.level.Level
 *  net.minecraft.world.phys.AABB
 *  net.minecraft.world.phys.Vec3
 *  org.joml.Quaternionf
 *  org.joml.Quaternionfc
 *  org.joml.Vector3f
 *  org.joml.Vector3fc
 */
package dev.cinebloco.client.render.quebra;

import com.mojang.blaze3d.vertex.VertexConsumer;
import dev.cinebloco.client.render.quebra.Solido;
import java.util.List;
import net.minecraft.client.Camera;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleRenderType;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.joml.Quaternionf;
import org.joml.Quaternionfc;
import org.joml.Vector3f;
import org.joml.Vector3fc;

final class Destroco
extends Particle {
    private final Solido s;
    private final float[][] atlas = new float[6][];
    private final float k;
    private final Quaternionf giro = new Quaternionf();
    private final Quaternionf antes = new Quaternionf();
    private final Quaternionf entre = new Quaternionf();
    private final Vector3f roda = new Vector3f();
    private final float[] cor = new float[]{1.0f, 1.0f, 1.0f};
    private Quaternionf deitado;
    private int tinta = 0xFFFFFF;
    private int tintaDaMoldura = 0xFFFFFF;
    private int atraso;
    private int quiques = 1;
    private float pulo = 0.25f;
    private boolean parado;
    private boolean brasa;
    private float tamanho = 1.0f;
    private final Vector3f lugar = new Vector3f();

    Destroco(ClientLevel level, Vec3 onde, Quaternionf giro, Solido s, float escala) {
        super(level, onde.f_82479_, onde.f_82480_, onde.f_82481_);
        this.s = s;
        this.k = escala;
        this.giro.set((Quaternionfc)giro);
        this.antes.set((Quaternionfc)giro);
        this.f_107219_ = true;
        this.f_107226_ = 1.0f;
        this.f_107225_ = 22 + this.f_107223_.m_188503_(10);
        for (int f = 0; f < 6; ++f) {
            float[] uv = s.face(f);
            if (uv == null) continue;
            this.atlas[f] = new float[8];
            for (int i = 0; i < 4; ++i) {
                this.atlas[f][i * 2] = s.folha.m_118367_((double)uv[i * 2]);
                this.atlas[f][i * 2 + 1] = s.folha.m_118393_((double)uv[i * 2 + 1]);
            }
        }
        float fino = Math.min(s.hx, Math.min(s.hy, s.hz)) * 2.0f * escala;
        this.m_107250_(Mth.m_14036_((float)fino, (float)0.03f, (float)0.3f), Mth.m_14036_((float)fino, (float)0.03f, (float)0.3f));
    }

    Destroco para(Vector3f dir, float de, float ate) {
        float f = de + this.f_107223_.m_188501_() * (ate - de);
        this.f_107215_ += (double)(dir.x * f);
        this.f_107216_ += (double)(dir.y * f);
        this.f_107217_ += (double)(dir.z * f);
        return this;
    }

    Destroco fora(Vec3 de, float forca) {
        double dx = this.f_107212_ - de.f_82479_;
        double dy = this.f_107213_ - de.f_82480_;
        double dz = this.f_107214_ - de.f_82481_;
        double n = Math.sqrt(dx * dx + dy * dy + dz * dz);
        if (n < 1.0E-4) {
            return this;
        }
        float f = forca * (0.6f + 0.8f * this.f_107223_.m_188501_());
        this.f_107215_ += dx / n * (double)f;
        this.f_107216_ += dy / n * (double)f;
        this.f_107217_ += dz / n * (double)f;
        return this;
    }

    Destroco sobe(float de, float ate) {
        this.f_107216_ += (double)(de + this.f_107223_.m_188501_() * (ate - de));
        return this;
    }

    Destroco espalha(float forca) {
        this.f_107215_ += (double)((this.f_107223_.m_188501_() - 0.5f) * 2.0f * forca);
        this.f_107217_ += (double)((this.f_107223_.m_188501_() - 0.5f) * 2.0f * forca);
        return this;
    }

    Destroco gira(float forca) {
        this.roda.set(this.f_107223_.m_188501_() - 0.5f, this.f_107223_.m_188501_() - 0.5f, this.f_107223_.m_188501_() - 0.5f);
        if (this.roda.lengthSquared() > 1.0E-6f) {
            this.roda.normalize(forca * (0.5f + this.f_107223_.m_188501_()));
        }
        return this;
    }

    Destroco giraEm(Vector3f eixo, float forca) {
        this.roda.set((Vector3fc)eixo).mul(forca);
        return this;
    }

    Destroco atraso(int instantes) {
        this.atraso = Math.max(0, instantes);
        return this;
    }

    Destroco quica(int vezes, float pulo) {
        this.quiques = vezes;
        this.pulo = pulo;
        return this;
    }

    Destroco vida(int de, int ate) {
        this.f_107225_ = de + this.f_107223_.m_188503_(Math.max(1, ate - de + 1));
        return this;
    }

    Destroco peso(float gravidade) {
        this.f_107226_ = gravidade;
        return this;
    }

    Destroco tinta(int carcaca, int moldura) {
        this.tinta = carcaca;
        this.tintaDaMoldura = moldura;
        return this;
    }

    Destroco brasa() {
        this.brasa = true;
        this.f_107226_ = 0.6f;
        this.quiques = 2;
        this.pulo = 0.45f;
        this.f_107225_ = 6 + this.f_107223_.m_188503_(9);
        return this;
    }

    public void m_5989_() {
        this.f_107209_ = this.f_107212_;
        this.f_107210_ = this.f_107213_;
        this.f_107211_ = this.f_107214_;
        this.antes.set((Quaternionfc)this.giro);
        if (this.atraso > 0) {
            --this.atraso;
            return;
        }
        if (this.f_107224_++ >= this.f_107225_) {
            this.m_107274_();
            return;
        }
        if (this.parado) {
            if (this.deitado != null) {
                this.giro.slerp((Quaternionfc)this.deitado, 0.45f);
            }
            return;
        }
        this.f_107216_ -= 0.04 * (double)this.f_107226_;
        this.m_6257_(this.f_107215_, this.f_107216_, this.f_107217_);
        this.f_107215_ *= 0.98;
        this.f_107216_ *= 0.98;
        this.f_107217_ *= 0.98;
        float w = this.roda.length();
        if (w > 1.0E-4f) {
            new Quaternionf().rotationAxis(w, this.roda.x / w, this.roda.y / w, this.roda.z / w).mul((Quaternionfc)this.giro, this.giro);
        }
    }

    public void m_6257_(double x, double y, double z) {
        double x0 = x;
        double y0 = y;
        double z0 = z;
        if (x != 0.0 || y != 0.0 || z != 0.0) {
            Vec3 v = Entity.m_198894_(null, (Vec3)new Vec3(x, y, z), (AABB)this.m_107277_(), (Level)this.f_107208_, List.of());
            x = v.f_82479_;
            y = v.f_82480_;
            z = v.f_82481_;
        }
        if (x != 0.0 || y != 0.0 || z != 0.0) {
            this.m_107259_(this.m_107277_().m_82386_(x, y, z));
            this.m_107275_();
        }
        boolean bl = this.f_107218_ = y0 != y && y0 < 0.0;
        if (x0 != x) {
            this.f_107215_ = -this.f_107215_ * 0.3;
        }
        if (z0 != z) {
            this.f_107217_ = -this.f_107217_ * 0.3;
        }
        if (this.f_107218_) {
            if (this.quiques > 0 && y0 < -0.09) {
                --this.quiques;
                this.f_107216_ = -y0 * (double)this.pulo;
                this.f_107215_ *= 0.7;
                this.f_107217_ *= 0.7;
                this.roda.mul(0.55f);
            } else {
                this.parado = true;
                this.f_107217_ = 0.0;
                this.f_107216_ = 0.0;
                this.f_107215_ = 0.0;
                this.deitado = this.brasa ? null : this.deitar();
            }
        } else if (y0 != y) {
            this.f_107216_ = 0.0;
        }
    }

    private Quaternionf deitar() {
        int eixo = this.s.fino();
        float fino = this.s.meia(eixo);
        float meio = Math.max(Math.min(this.s.hx, this.s.hy), Math.min(Math.max(this.s.hx, this.s.hy), this.s.hz));
        Vector3f d = new Vector3f();
        if (fino > meio * 0.7f) {
            float melhor = -1.0f;
            for (int e = 0; e < 3; ++e) {
                this.giro.transform(d.set(e == 0 ? 1.0f : 0.0f, e == 1 ? 1.0f : 0.0f, e == 2 ? 1.0f : 0.0f));
                if (!(Math.abs(d.y) > melhor)) continue;
                melhor = Math.abs(d.y);
                eixo = e;
            }
        }
        this.giro.transform(d.set(eixo == 0 ? 1.0f : 0.0f, eixo == 1 ? 1.0f : 0.0f, eixo == 2 ? 1.0f : 0.0f));
        return new Quaternionf().rotationTo(d.x, d.y, d.z, 0.0f, d.y < 0.0f ? -1.0f : 1.0f, 0.0f).mul((Quaternionfc)this.giro);
    }

    public ParticleRenderType m_7556_() {
        return ParticleRenderType.f_107429_;
    }

    float pose(float pt, Camera camera, Vector3f onde, Quaternionf q) {
        Vec3 cam = camera.m_90583_();
        onde.set((float)(Mth.m_14139_((double)pt, (double)this.f_107209_, (double)this.f_107212_) - cam.f_82479_), (float)(Mth.m_14139_((double)pt, (double)this.f_107210_, (double)this.f_107213_) - cam.f_82480_), (float)(Mth.m_14139_((double)pt, (double)this.f_107211_, (double)this.f_107214_) - cam.f_82481_));
        this.antes.slerp((Quaternionfc)this.giro, pt, q);
        float t = Mth.m_14036_((float)(((float)this.f_107224_ + pt) / (float)this.f_107225_), (float)0.0f, (float)1.0f);
        return this.k * this.tamanho * (this.brasa ? 1.0f - t * t : Mth.m_14036_((float)(((float)(this.f_107225_ - this.f_107224_) - pt) / 4.0f), (float)0.0f, (float)1.0f));
    }

    boolean esperando() {
        return this.atraso > 0;
    }

    double x() {
        return this.f_107212_;
    }

    double y() {
        return this.f_107213_;
    }

    double z() {
        return this.f_107214_;
    }

    float meiaX() {
        return this.s.hx;
    }

    float meiaY() {
        return this.s.hy;
    }

    float meiaZ() {
        return this.s.hz;
    }

    public void m_5744_(VertexConsumer vc, Camera camera, float pt) {
        Quaternionf q = this.entre;
        float e = this.pose(pt, camera, this.lugar, q);
        if (e <= 0.001f) {
            return;
        }
        float px = this.lugar.x;
        float py = this.lugar.y;
        float pz = this.lugar.z;
        int luz = this.brasa ? 0xF000F0 : this.m_6355_(pt);
        float t = Mth.m_14036_((float)(((float)this.f_107224_ + pt) / (float)this.f_107225_), (float)0.0f, (float)1.0f);
        if (this.brasa) {
            this.cor[0] = 1.0f;
            this.cor[1] = 0.97f - 0.5f * t;
            this.cor[2] = 0.86f - 0.78f * Math.min(1.0f, t * 1.6f);
        }
        float hx = this.s.hx * e;
        float hy = this.s.hy * e;
        float hz = this.s.hz * e;
        Vector3f v = new Vector3f();
        for (int f = 0; f < 6; ++f) {
            int tinge;
            float[] uv = this.atlas[f];
            if (uv == null) continue;
            float[] n = Solido.NORMAIS[f];
            q.transform(v.set(n[0], n[1], n[2]));
            float sombra = this.brasa ? 1.0f : Mth.m_14036_((float)(0.6f + 0.2f * Math.abs(v.z) + 0.4f * Math.max(0.0f, v.y) - 0.1f * Math.max(0.0f, -v.y)), (float)0.45f, (float)1.0f);
            float r = sombra * this.cor[0];
            float g = sombra * this.cor[1];
            float b = sombra * this.cor[2];
            int n2 = this.s.tinta[f] == 0 ? this.tinta : (tinge = this.s.tinta[f] == 1 ? this.tintaDaMoldura : 0xFFFFFF);
            if (tinge != 0xFFFFFF) {
                r *= (float)(tinge >> 16 & 0xFF) / 255.0f;
                g *= (float)(tinge >> 8 & 0xFF) / 255.0f;
                b *= (float)(tinge & 0xFF) / 255.0f;
            }
            int[][] cantos = Solido.CANTOS[f];
            for (int i = 0; i < 4; ++i) {
                q.transform(v.set((float)cantos[i][0] * hx, (float)cantos[i][1] * hy, (float)cantos[i][2] * hz));
                vc.m_5483_((double)(px + v.x), (double)(py + v.y), (double)(pz + v.z)).m_7421_(uv[i * 2], uv[i * 2 + 1]).m_85950_(r, g, b, 1.0f).m_85969_(luz).m_5752_();
            }
        }
    }

    Destroco tamanho(float vezes) {
        this.tamanho = vezes;
        return this;
    }
}

