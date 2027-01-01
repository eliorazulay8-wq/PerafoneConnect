/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.Util
 *  net.minecraft.util.Mth
 */
package dev.cinebloco.client.peraos;

import net.minecraft.Util;
import net.minecraft.util.Mth;

public final class Rolagem {
    private float pos;
    private float vel;
    private float alvoRoda = Float.NaN;
    private float max;
    private boolean segurando;
    private long nanos;
    private float encaixe;

    public Rolagem encaixe(float passo) {
        this.encaixe = passo;
        return this;
    }

    public void ir(float alvo) {
        this.alvoRoda = Mth.m_14036_((float)alvo, (float)0.0f, (float)this.max);
        this.vel = 0.0f;
    }

    public float agora() {
        return this.pos;
    }

    public void pular(float p) {
        this.pos = p;
        this.vel = 0.0f;
        this.alvoRoda = Float.NaN;
    }

    public float pos(float max) {
        this.max = Math.max(0.0f, max);
        long agora = Util.m_137569_();
        float dt = this.nanos == 0L ? 0.0f : Math.min(0.05f, (float)(agora - this.nanos) / 1.0E9f);
        this.nanos = agora;
        if (!this.segurando) {
            if (!Float.isNaN(this.alvoRoda)) {
                this.pos += (this.alvoRoda - this.pos) * (1.0f - (float)Math.exp(-dt * 16.0f));
                if (Math.abs(this.alvoRoda - this.pos) < 0.3f) {
                    this.pos = this.alvoRoda;
                    this.alvoRoda = Float.NaN;
                }
            } else if (this.vel != 0.0f) {
                this.pos += this.vel * dt;
                this.vel *= (float)Math.exp(-dt * 4.2f);
                if (Math.abs(this.vel) < 6.0f) {
                    this.vel = 0.0f;
                }
                if (this.encaixe > 0.0f && Math.abs(this.vel) < 60.0f && this.pos >= 0.0f && this.pos <= this.max) {
                    this.alvoRoda = Mth.m_14036_((float)((float)Math.round(this.pos / this.encaixe) * this.encaixe), (float)0.0f, (float)this.max);
                    this.vel = 0.0f;
                }
            } else if (this.encaixe > 0.0f && this.pos >= 0.0f && this.pos <= this.max && Math.abs(this.pos - (float)Math.round(this.pos / this.encaixe) * this.encaixe) > 0.01f) {
                this.alvoRoda = Mth.m_14036_((float)((float)Math.round(this.pos / this.encaixe) * this.encaixe), (float)0.0f, (float)this.max);
            }
            if (this.pos < 0.0f) {
                this.pos += (0.0f - this.pos) * (1.0f - (float)Math.exp(-dt * 14.0f));
                if (this.vel < 0.0f) {
                    this.vel = 0.0f;
                }
                if (this.pos > -0.3f) {
                    this.pos = 0.0f;
                }
            } else if (this.pos > this.max) {
                this.pos += (this.max - this.pos) * (1.0f - (float)Math.exp(-dt * 14.0f));
                if (this.vel > 0.0f) {
                    this.vel = 0.0f;
                }
                if (this.pos < this.max + 0.3f) {
                    this.pos = this.max;
                }
            }
        }
        return this.pos;
    }

    public boolean pegar() {
        boolean andando = Math.abs(this.vel) > 25.0f || !Float.isNaN(this.alvoRoda);
        this.segurando = true;
        this.vel = 0.0f;
        this.alvoRoda = Float.NaN;
        return andando;
    }

    public void arrastar(float dy) {
        float novo = this.pos - dy;
        if (novo < 0.0f || novo > this.max) {
            float fora = novo < 0.0f ? -novo : novo - this.max;
            float resist = 1.0f / (1.0f + fora / 18.0f);
            novo = this.pos - dy * resist;
        }
        this.pos = novo;
    }

    public void soltar(float vy) {
        this.segurando = false;
        this.vel = Mth.m_14036_((float)(-vy), (float)-900.0f, (float)900.0f);
    }

    public void rodinha(double delta, float passo) {
        float base = Float.isNaN(this.alvoRoda) ? this.pos : this.alvoRoda;
        this.alvoRoda = Mth.m_14036_((float)(base - (float)delta * passo), (float)0.0f, (float)this.max);
        this.vel = 0.0f;
    }

    public void topo() {
        this.pos = 0.0f;
        this.vel = 0.0f;
        this.alvoRoda = Float.NaN;
    }
}

