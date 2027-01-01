/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.Util
 */
package dev.cinebloco.client.peraos;

import net.minecraft.Util;

public final class Mola {
    private float k;
    private float c;
    private float valor;
    private float vel;
    private float alvo;
    private long nanos;
    private boolean presa;

    public Mola(float resposta, float amortecimento, float inicial) {
        this.jeito(resposta, amortecimento);
        this.valor = this.alvo = inicial;
    }

    public Mola jeito(float resposta, float amortecimento) {
        float w = (float)(Math.PI * 2 / (double)Math.max(0.05f, resposta));
        this.k = w * w;
        this.c = 2.0f * amortecimento * w;
        return this;
    }

    public float get() {
        long agora = Util.m_137569_();
        float dt = this.nanos == 0L ? 0.0f : Math.min(0.05f, (float)(agora - this.nanos) / 1.0E9f);
        this.nanos = agora;
        if (this.presa || dt <= 0.0f || this.valor == this.alvo && this.vel == 0.0f) {
            return this.valor;
        }
        int n = (int)Math.ceil(dt * 240.0f);
        float h = dt / (float)n;
        for (int i = 0; i < n; ++i) {
            this.vel += (-this.k * (this.valor - this.alvo) - this.c * this.vel) * h;
            this.valor += this.vel * h;
        }
        if (Math.abs(this.valor - this.alvo) < 0.001f && Math.abs(this.vel) < 0.01f) {
            this.valor = this.alvo;
            this.vel = 0.0f;
        }
        return this.valor;
    }

    public float valor() {
        return this.valor;
    }

    public float alvo() {
        return this.alvo;
    }

    public Mola alvo(float a) {
        this.alvo = a;
        this.presa = false;
        return this;
    }

    public Mola ir(float v) {
        this.valor = this.alvo = v;
        this.vel = 0.0f;
        this.presa = false;
        this.nanos = Util.m_137569_();
        return this;
    }

    public void segurar(float v) {
        long agora = Util.m_137569_();
        float dt = (float)(agora - this.nanos) / 1.0E9f;
        if (this.presa && dt > 1.0E-4f) {
            this.vel = this.vel * 0.35f + (v - this.valor) / dt * 0.65f;
        } else if (!this.presa) {
            this.vel = 0.0f;
        }
        this.presa = true;
        this.valor = v;
        this.nanos = agora;
    }

    public void soltar(float a) {
        if ((float)(Util.m_137569_() - this.nanos) / 1.0E9f > 0.08f) {
            this.vel = 0.0f;
        }
        this.presa = false;
        this.alvo = a;
        this.nanos = Util.m_137569_();
    }

    public void soltar(float a, float velocidade) {
        this.presa = false;
        this.alvo = a;
        this.vel = velocidade;
        this.nanos = Util.m_137569_();
    }

    public float vel() {
        return this.vel;
    }

    public void deslocar(float d) {
        this.valor += d;
    }

    public boolean presa() {
        return this.presa;
    }

    public boolean parada() {
        return !this.presa && this.valor == this.alvo && this.vel == 0.0f;
    }

    public boolean chegou(float tol) {
        if (this.presa) {
            return false;
        }
        if (this.valor == this.alvo && this.vel == 0.0f) {
            return true;
        }
        if (Math.abs(this.valor - this.alvo) < tol && Math.abs(this.vel) < tol * 12.0f) {
            this.valor = this.alvo;
            this.vel = 0.0f;
            return true;
        }
        return false;
    }
}

