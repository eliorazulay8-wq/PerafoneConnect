/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.util.Mth
 */
package dev.cinebloco.client.perapod;

import net.minecraft.util.Mth;

public final class RodaClique {
    public static final float PASSO = 0.31415927f;
    public static final float VIRA_GIRO = 0.24f;
    private boolean tocando;
    private float anguloAntes;
    private float acumulado;
    private float total;

    public static Zona zona(float dx, float dy, float r, float rMeio) {
        float d = (float)Math.sqrt(dx * dx + dy * dy);
        if (d <= rMeio) {
            return Zona.MEIO;
        }
        if (d > r * 1.08f) {
            return Zona.NADA;
        }
        float a = (float)Math.atan2(dy, dx);
        if (a > -0.7853982f && a <= 0.7853982f) {
            return Zona.PROXIMA;
        }
        if (a > 0.7853982f && a <= 2.3561945f) {
            return Zona.TOCAR;
        }
        if (a > -2.3561945f && a <= -0.7853982f) {
            return Zona.MENU;
        }
        return Zona.ANTERIOR;
    }

    public static float[] centroDe(Zona z, float rMeio) {
        float[] fArray;
        float m = 0.5f + rMeio * 0.5f;
        switch (z) {
            case MENU: {
                float[] fArray2 = new float[2];
                fArray2[0] = 0.0f;
                fArray = fArray2;
                fArray2[1] = -m;
                break;
            }
            case PROXIMA: {
                float[] fArray3 = new float[2];
                fArray3[0] = m;
                fArray = fArray3;
                fArray3[1] = 0.0f;
                break;
            }
            case TOCAR: {
                float[] fArray4 = new float[2];
                fArray4[0] = 0.0f;
                fArray = fArray4;
                fArray4[1] = m;
                break;
            }
            case ANTERIOR: {
                float[] fArray5 = new float[2];
                fArray5[0] = -m;
                fArray = fArray5;
                fArray5[1] = 0.0f;
                break;
            }
            default: {
                float[] fArray6 = new float[2];
                fArray6[0] = 0.0f;
                fArray = fArray6;
                fArray6[1] = 0.0f;
            }
        }
        return fArray;
    }

    public void encostar(float a) {
        this.tocando = true;
        this.anguloAntes = a;
        this.acumulado = 0.0f;
        this.total = 0.0f;
    }

    public int girar(float a) {
        if (!this.tocando) {
            this.encostar(a);
            return 0;
        }
        float d = Mth.m_14177_((float)((a - this.anguloAntes) * 57.295776f)) * ((float)Math.PI / 180);
        this.anguloAntes = a;
        this.acumulado += d;
        this.total += Math.abs(d);
        int passos = (int)(this.acumulado / 0.31415927f);
        this.acumulado -= (float)passos * 0.31415927f;
        return passos;
    }

    public float girou() {
        return this.total;
    }

    public boolean tocando() {
        return this.tocando;
    }

    public void soltar() {
        this.tocando = false;
        this.acumulado = 0.0f;
    }

    public static enum Zona {
        NADA,
        MEIO,
        MENU,
        PROXIMA,
        TOCAR,
        ANTERIOR;


        public boolean botao() {
            return this == MENU || this == PROXIMA || this == TOCAR || this == ANTERIOR;
        }
    }
}

