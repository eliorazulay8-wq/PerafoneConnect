/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  javax.annotation.Nullable
 *  net.minecraft.client.Minecraft
 *  net.minecraft.client.ParticleStatus
 *  net.minecraft.client.multiplayer.ClientLevel
 *  net.minecraft.client.particle.Particle
 *  net.minecraft.client.particle.ParticleEngine
 *  net.minecraft.core.BlockPos
 *  net.minecraft.core.Vec3i
 *  net.minecraft.util.Mth
 *  net.minecraft.util.RandomSource
 *  net.minecraft.world.level.Level
 *  net.minecraft.world.level.block.entity.BlockEntity
 *  net.minecraft.world.level.block.state.BlockState
 *  net.minecraft.world.level.block.state.properties.Property
 *  net.minecraft.world.phys.BlockHitResult
 *  net.minecraft.world.phys.HitResult
 *  net.minecraft.world.phys.HitResult$Type
 *  net.minecraft.world.phys.Vec3
 *  org.joml.Quaternionf
 *  org.joml.Quaternionfc
 *  org.joml.Vector3f
 *  org.joml.Vector3fc
 */
package dev.cinebloco.client.render.quebra;

import dev.cinebloco.block.Pintura;
import dev.cinebloco.block.ScreenBlock;
import dev.cinebloco.block.ScreenBlockEntity;
import dev.cinebloco.client.Contorno;
import dev.cinebloco.client.media.MediaManager;
import dev.cinebloco.client.render.quebra.Destroco;
import dev.cinebloco.client.render.quebra.Imagem;
import dev.cinebloco.client.render.quebra.Modelo;
import dev.cinebloco.client.render.quebra.Retrato;
import dev.cinebloco.client.render.quebra.Risco;
import dev.cinebloco.client.render.quebra.Solido;
import dev.cinebloco.screen.ScreenGeometry;
import dev.cinebloco.screen.ScreenType;
import java.util.ArrayList;
import java.util.List;
import javax.annotation.Nullable;
import net.minecraft.client.Minecraft;
import net.minecraft.client.ParticleStatus;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleEngine;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Vec3i;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import org.joml.Quaternionf;
import org.joml.Quaternionfc;
import org.joml.Vector3f;
import org.joml.Vector3fc;

final class Cena {
    final ClientLevel level;
    final BlockPos pos;
    final BlockState state;
    @Nullable
    final ScreenBlockEntity be;
    final ScreenType tipo;
    final boolean ligado;
    final Modelo.Montado modelo;
    final RandomSource r;
    final float menos;
    final Vector3f frente = new Vector3f(0.0f, 0.0f, -1.0f);
    final Vector3f tras = new Vector3f(0.0f, 0.0f, 1.0f);
    final Vector3f direita = new Vector3f(-1.0f, 0.0f, 0.0f);
    final Vector3f cima = new Vector3f(0.0f, 1.0f, 0.0f);
    Vec3 golpe;
    Vec3 meio;
    private Quaternionf giro;
    private Vector3f pivo = new Vector3f(0.5f, 0.5f, 0.5f);
    private Vec3 base;
    float escala = 1.0f;
    private int tinta = 0xFFFFFF;
    private int tintaDaMoldura = 0xFFFFFF;
    @Nullable
    private Imagem.Foto foto;
    private boolean emVoltaDoMeio;
    private final ParticleEngine motor;

    Cena(ClientLevel level, BlockPos pos, BlockState state) {
        BlockHitResult b;
        ScreenBlockEntity b2;
        this.motor = Minecraft.m_91087_().f_91061_;
        this.level = level;
        this.pos = pos;
        this.state = state;
        BlockEntity blockEntity = level.m_7702_(pos);
        this.be = blockEntity instanceof ScreenBlockEntity ? (b2 = (ScreenBlockEntity)blockEntity) : null;
        this.tipo = ((ScreenBlock)state.m_60734_()).type;
        this.ligado = (Boolean)state.m_61143_((Property)ScreenBlock.LIT);
        this.modelo = Modelo.de(state);
        this.r = level.f_46441_;
        ParticleStatus op = (ParticleStatus)Minecraft.m_91087_().f_91066_.m_231929_().m_231551_();
        this.menos = op == ParticleStatus.ALL ? 1.0f : (op == ParticleStatus.DECREASED ? 0.6f : 0.35f);
        this.base = Vec3.m_82528_((Vec3i)pos);
        if (this.be != null) {
            if (this.tipo == ScreenType.TV) {
                this.escala = ScreenGeometry.escala(this.tipo, MediaManager.runtime(this.be).settings());
            }
            int cor = this.be.cor();
            this.tinta = Pintura.tinta(cor, 0);
            this.tintaDaMoldura = Pintura.tinta(cor, 1);
        } else {
            this.tintaDaMoldura = Pintura.tinta(-1, 1);
        }
        this.girar(this.modelo.giro());
        this.golpe = this.meio = this.be != null ? Contorno.caixa((Level)level, this.be).m_82399_() : Vec3.m_82512_((Vec3i)pos);
        Minecraft mc = Minecraft.m_91087_();
        HitResult hitResult = mc.f_91077_;
        if (hitResult instanceof BlockHitResult && (b = (BlockHitResult)hitResult).m_6662_() == HitResult.Type.BLOCK && pos.equals((Object)ScreenBlock.meio(b.m_82425_(), level.m_8055_(b.m_82425_())))) {
            this.golpe = b.m_82450_();
        }
    }

    private void girar(Quaternionf q) {
        this.giro = new Quaternionf((Quaternionfc)q);
        q.transform(this.frente.set(0.0f, 0.0f, -1.0f));
        q.transform(this.tras.set(0.0f, 0.0f, 1.0f));
        q.transform(this.direita.set(-1.0f, 0.0f, 0.0f));
        q.transform(this.cima.set(0.0f, 1.0f, 0.0f));
    }

    void montadoEm(Vec3 centro, Quaternionf q) {
        this.base = centro;
        this.pivo = new Vector3f();
        this.escala = 1.0f;
        this.emVoltaDoMeio = true;
        this.girar(q);
    }

    void fotografar() {
        if (this.ligado) {
            this.foto = Imagem.tirar(this.be);
        }
    }

    void acabou() {
        Imagem.conferir(this.foto);
    }

    Destroco comImagem(Destroco d, Solido k) {
        if (this.foto == null) {
            return d;
        }
        Imagem.Vista v = this.foto.vista;
        float cx = k.centro.x + (this.emVoltaDoMeio ? v.cx : 0.0f);
        float cy = k.centro.y + (this.emVoltaDoMeio ? v.cy : 0.0f);
        float xa = Math.max(Math.min(v.xEsq, v.xDir), cx - k.hx);
        float xb = Math.min(Math.max(v.xEsq, v.xDir), cx + k.hx);
        float ya = Math.max(Math.min(v.yBase, v.yTopo), cy - k.hy);
        float yb = Math.min(Math.max(v.yBase, v.yTopo), cy + k.hy);
        if (xb - xa < 1.0E-4f || yb - ya < 1.0E-4f || Math.abs(v.xDir - v.xEsq) < 1.0E-5f || Math.abs(v.yBase - v.yTopo) < 1.0E-5f) {
            return d;
        }
        float ua = v.u0 + (xa - v.xEsq) / (v.xDir - v.xEsq) * (v.u1 - v.u0);
        float ub = v.u0 + (xb - v.xEsq) / (v.xDir - v.xEsq) * (v.u1 - v.u0);
        float va = v.v0 + (ya - v.yTopo) / (v.yBase - v.yTopo) * (v.v1 - v.v0);
        float vb = v.v0 + (yb - v.yTopo) / (v.yBase - v.yTopo) * (v.v1 - v.v0);
        this.motor.m_107344_((Particle)new Retrato(this.level, d, this.foto, (xa - cx) / k.hx, (xb - cx) / k.hx, (ya - cy) / k.hy, (yb - cy) / k.hy, new float[]{ub, vb, ub, va, ua, va, ua, vb}, v.brilho));
        return d;
    }

    void risco(Solido tela) {
        this.motor.m_107344_((Particle)new Risco(this.level, this.lugar(tela).m_82520_((double)this.frente.x * 0.02, (double)this.frente.y * 0.02, (double)this.frente.z * 0.02), this.direita, this.cima, tela.hx * this.escala, tela.hy * this.escala));
    }

    Vec3 noMundo(Vector3f p) {
        Vector3f v = new Vector3f((Vector3fc)p).sub((Vector3fc)this.pivo);
        this.giro.transform(v).add((Vector3fc)this.pivo);
        if (this.escala != 1.0f) {
            v.set(0.5f + (v.x - 0.5f) * this.escala, v.y * this.escala, 0.5f + (v.z - 0.5f) * this.escala);
        }
        return new Vec3(this.base.f_82479_ + (double)v.x, this.base.f_82480_ + (double)v.y, this.base.f_82481_ + (double)v.z);
    }

    Vector3f noModelo(Vec3 w) {
        Vector3f v = new Vector3f((float)(w.f_82479_ - this.base.f_82479_), (float)(w.f_82480_ - this.base.f_82480_), (float)(w.f_82481_ - this.base.f_82481_));
        if (this.escala != 1.0f) {
            v.set(0.5f + (v.x - 0.5f) / this.escala, v.y / this.escala, 0.5f + (v.z - 0.5f) / this.escala);
        }
        v.sub((Vector3fc)this.pivo);
        new Quaternionf((Quaternionfc)this.giro).conjugate().transform(v);
        return v.add((Vector3fc)this.pivo);
    }

    Vec3 lugar(Solido s) {
        return this.noMundo(s.centro);
    }

    List<Solido> cacos(Solido s, float celula, int max) {
        int fino = s.fino();
        int a = fino == 0 ? 1 : 0;
        int b = fino == 2 ? 1 : 2;
        int na = Math.max(1, Math.round(s.meia(a) * 2.0f * this.escala / celula));
        int nb = Math.max(1, Math.round(s.meia(b) * 2.0f * this.escala / celula));
        float teto = Math.max(1.0f, (float)max * this.menos);
        while ((float)(na * nb) > teto && (na > 1 || nb > 1)) {
            if (s.meia(a) / (float)na < s.meia(b) / (float)nb && na > 1 || nb == 1) {
                --na;
                continue;
            }
            --nb;
        }
        float[] ca = this.cortes(na);
        float[] cb = this.cortes(nb);
        ArrayList<Solido> out = new ArrayList<Solido>(na * nb);
        float[] f0 = new float[]{0.0f, 0.0f, 0.0f};
        float[] f1 = new float[]{1.0f, 1.0f, 1.0f};
        for (int i = 0; i < na; ++i) {
            for (int j = 0; j < nb; ++j) {
                f0[a] = ca[i];
                f1[a] = ca[i + 1];
                f0[b] = cb[j];
                f1[b] = cb[j + 1];
                out.add(s.pedaco(f0[0], f1[0], f0[1], f1[1], f0[2], f1[2]));
            }
        }
        return out;
    }

    Solido[] camadas(Solido painel, float vidro) {
        return new Solido[]{painel.pedaco(0.0f, 1.0f, 0.0f, 1.0f, 0.0f, vidro), painel.pedaco(0.0f, 1.0f, 0.0f, 1.0f, vidro, 1.0f)};
    }

    List<Solido> barras(Solido s, float comprimento) {
        int e = s.comprido();
        int n = Mth.m_14045_((int)Math.round(s.meia(e) * 2.0f * this.escala / comprimento), (int)1, (int)6);
        float[] c = this.cortes(n);
        float[] f0 = new float[]{0.0f, 0.0f, 0.0f};
        float[] f1 = new float[]{1.0f, 1.0f, 1.0f};
        ArrayList<Solido> out = new ArrayList<Solido>(n);
        for (int i = 0; i < n; ++i) {
            f0[e] = c[i];
            f1[e] = c[i + 1];
            out.add(s.pedaco(f0[0], f1[0], f0[1], f1[1], f0[2], f1[2]));
        }
        return out;
    }

    List<Solido> nacos(Solido s, float lado, int max) {
        int[] n = new int[3];
        for (int e = 0; e < 3; ++e) {
            n[e] = Math.max(1, Math.round(s.meia(e) * 2.0f * this.escala / lado));
        }
        float teto = Math.max(1.0f, (float)max * this.menos);
        while ((float)(n[0] * n[1] * n[2]) > teto) {
            int maior = 0;
            for (int e = 1; e < 3; ++e) {
                if (n[e] <= n[maior]) continue;
                maior = e;
            }
            if (n[maior] == 1) break;
            int n2 = maior;
            n[n2] = n[n2] - 1;
        }
        float[] cx = this.cortes(n[0]);
        float[] cy = this.cortes(n[1]);
        float[] cz = this.cortes(n[2]);
        ArrayList<Solido> out = new ArrayList<Solido>(n[0] * n[1] * n[2]);
        for (int i = 0; i < n[0]; ++i) {
            for (int j = 0; j < n[1]; ++j) {
                for (int l = 0; l < n[2]; ++l) {
                    out.add(s.pedaco(cx[i], cx[i + 1], cy[j], cy[j + 1], cz[l], cz[l + 1]));
                }
            }
        }
        return out;
    }

    private float[] cortes(int n) {
        float[] c = new float[n + 1];
        c[n] = 1.0f;
        for (int i = 1; i < n; ++i) {
            c[i] = ((float)i + (this.r.m_188501_() - 0.5f) * 0.5f) / (float)n;
        }
        return c;
    }

    Destroco solta(Solido s) {
        Destroco d = new Destroco(this.level, this.noMundo(s.centro), new Quaternionf((Quaternionfc)this.giro).mul((Quaternionfc)s.giro), s, this.escala).tinta(this.tinta, this.tintaDaMoldura);
        this.motor.m_107344_((Particle)d);
        return d;
    }

    int onda(Vec3 p, float ritmo, int max) {
        return Math.min(max, (int)(p.m_82554_(this.golpe) * (double)ritmo));
    }

    void faiscas(Vec3 onde, int quantas, float forca) {
        Solido brasa = Solido.liso("faisca", new Vector3f(), 0.011f, 0.011f, 0.011f, Modelo.folha("branco"), 8.0f, 8.0f);
        for (int i = Math.round((float)quantas * this.menos); i > 0; --i) {
            double a = this.r.m_188500_() * Math.PI * 2.0;
            double v = (double)forca * (0.4 + 0.9 * this.r.m_188500_());
            Vec3 p = onde.m_82520_((this.r.m_188500_() - 0.5) * 0.12, (this.r.m_188500_() - 0.5) * 0.08, (this.r.m_188500_() - 0.5) * 0.12);
            Destroco d = new Destroco(this.level, p, new Quaternionf(), brasa, 1.0f).brasa().tamanho(0.7f + this.r.m_188501_() * 0.9f);
            d.para(new Vector3f((float)Math.cos(a), 0.0f, (float)Math.sin(a)), (float)v, (float)v).sobe(0.06f, 0.2f).para(this.frente, 0.0f, forca * 0.5f);
            this.motor.m_107344_((Particle)d);
        }
    }

    void lasca(Vec3 ponto, Vector3f normal, List<Solido> pecas) {
        Vector3f m = this.noModelo(ponto);
        Vector3f d = new Vector3f();
        Solido alvo = null;
        float perto = Float.MAX_VALUE;
        for (Solido s : pecas) {
            float fz;
            float fy;
            new Quaternionf((Quaternionfc)s.giro).conjugate().transform(d.set((Vector3fc)m).sub((Vector3fc)s.centro));
            float fx = Math.max(0.0f, Math.abs(d.x) - s.hx);
            float dist = fx * fx + (fy = Math.max(0.0f, Math.abs(d.y) - s.hy)) * fy + (fz = Math.max(0.0f, Math.abs(d.z) - s.hz)) * fz;
            if (!(dist < perto)) continue;
            perto = dist;
            alvo = s;
        }
        if (alvo == null) {
            return;
        }
        new Quaternionf((Quaternionfc)alvo.giro).conjugate().transform(d.set((Vector3fc)m).sub((Vector3fc)alvo.centro));
        float lado = (0.028f + this.r.m_188501_() * 0.03f) / this.escala;
        float[] f0 = new float[3];
        float[] f1 = new float[3];
        for (int e = 0; e < 3; ++e) {
            float h = Math.max(alvo.meia(e), 1.0E-4f);
            float c = Mth.m_14036_((float)((e == 0 ? d.x : (e == 1 ? d.y : d.z)) / h), (float)-1.0f, (float)1.0f) * 0.5f + 0.5f;
            float meia = Math.min(0.5f, lado / (2.0f * h) * (0.6f + 0.8f * this.r.m_188501_()) * 0.5f);
            f0[e] = Mth.m_14036_((float)(c - meia), (float)0.0f, (float)(1.0f - 2.0f * meia));
            f1[e] = f0[e] + 2.0f * meia;
        }
        this.solta(alvo.pedaco(f0[0], f1[0], f0[1], f1[1], f0[2], f1[2])).para(normal, 0.03f, 0.08f).sobe(0.02f, 0.08f).espalha(0.035f).gira(0.6f).quica(1, 0.3f).vida(8, 15);
    }
}

