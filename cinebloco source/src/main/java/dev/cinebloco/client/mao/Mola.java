/*
 * Decompiled with CFR 0.152.
 */
package dev.cinebloco.client.mao;

final class Mola {
    private static final float PASSO = 0.004166667f;
    private final float k1;
    private final float k2;
    private final float k3;
    private float x0;
    private float y;
    private float v;
    private boolean viva;

    Mola(float f, float z, float r) {
        float w = (float)(Math.PI * 2 * (double)f);
        this.k1 = z / (float)(Math.PI * (double)f);
        this.k2 = 1.0f / (w * w);
        this.k3 = r * z / w;
    }

    float passo(float dt, float x) {
        if (!this.viva || dt > 0.25f) {
            this.x0 = this.y = x;
            this.v = 0.0f;
            this.viva = true;
            return this.y;
        }
        if (dt <= 0.0f) {
            return this.y;
        }
        int n = Math.min(12, (int)Math.ceil(dt / 0.004166667f));
        float h = dt / (float)n;
        float xv = (x - this.x0) / dt;
        float k2s = Math.max(this.k2, Math.max(h * h / 2.0f + h * this.k1 / 2.0f, h * this.k1));
        for (int i = 1; i <= n; ++i) {
            float xi = this.x0 + (x - this.x0) * (float)i / (float)n;
            this.y += h * this.v;
            this.v += h * (xi + this.k3 * xv - this.y - this.k1 * this.v) / k2s;
        }
        this.x0 = x;
        return this.y;
    }

    float valor() {
        return this.y;
    }

    void empurrar(float dv) {
        if (this.viva) {
            this.v += dv;
        }
    }

    void zerar() {
        this.viva = false;
    }
}

