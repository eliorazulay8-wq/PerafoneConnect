/*
 * Decompiled with CFR 0.152.
 */
package dev.cinebloco.client.peraos;

import dev.cinebloco.client.peraos.Mola;
import dev.cinebloco.client.peraos.Tela;

public final class TrocaPagina {
    private final Mola mola = new Mola(0.36f, 1.0f, 1.0f);
    private int dir = 1;

    public void comecar(int dir) {
        this.dir = dir;
        this.mola.jeito(0.36f, 1.0f).ir(0.0f).alvo(1.0f);
    }

    public void continuar(int dir, float p, float v) {
        this.dir = dir;
        this.mola.jeito(0.3f, 1.0f).ir(p);
        this.mola.soltar(1.0f, Math.max(0.0f, v));
    }

    public int dir() {
        return this.dir;
    }

    public float andamento() {
        return this.mola.get();
    }

    public boolean andando() {
        return !this.mola.chegou(0.002f);
    }

    public void acabar() {
        this.mola.ir(1.0f);
    }

    public static void desenhar(Tela t, int dir, float s, int w, int h, Pagina velha, Pagina nova) {
        s = Math.max(0.0f, Math.min(1.0f, s));
        switch (dir) {
            case 1: {
                int vx = Math.round((float)(-w) * 0.3f * s);
                int nx = Math.round((float)w * (1.0f - s));
                velha.desenhar(vx, 0);
                TrocaPagina.escurecer(t, vx, 0, w, h, 0.22f * s);
                TrocaPagina.sombra(t, nx, h, Math.min(1.0f, s * 5.0f));
                nova.desenhar(nx, 0);
                break;
            }
            case -1: {
                int nx = Math.round((float)(-w) * 0.3f * (1.0f - s));
                int vx = Math.round((float)w * s);
                nova.desenhar(nx, 0);
                TrocaPagina.escurecer(t, nx, 0, w, h, 0.22f * (1.0f - s));
                TrocaPagina.sombra(t, vx, h, Math.min(1.0f, (1.0f - s) * 5.0f));
                velha.desenhar(vx, 0);
                break;
            }
            case 2: {
                int ny = Math.round((float)h * (1.0f - s));
                velha.desenhar(0, 0);
                TrocaPagina.escurecer(t, 0, 0, w, h, 0.4f * s);
                nova.desenhar(0, ny);
                break;
            }
            default: {
                int vy = Math.round((float)h * s);
                nova.desenhar(0, 0);
                TrocaPagina.escurecer(t, 0, 0, w, h, 0.4f * (1.0f - s));
                velha.desenhar(0, vy);
            }
        }
    }

    private static void escurecer(Tela t, int x, int y, int w, int h, float a) {
        if (a > 0.004f) {
            t.ret(x, y, w, h, Math.round(a * 255.0f) << 24);
        }
    }

    private static void sombra(Tela t, int x, int h, float a) {
        if (a <= 0.01f) {
            return;
        }
        for (int i = 1; i <= 5; ++i) {
            t.ret(x - i, 0, 1, h, Math.round(a * (0.24f - (float)i * 0.04f) * 255.0f) << 24);
        }
    }

    public static interface Pagina {
        public void desenhar(int var1, int var2);
    }
}

