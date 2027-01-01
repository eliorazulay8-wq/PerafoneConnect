/*
 * Decompiled with CFR 0.152.
 */
package dev.cinebloco.client.peraos;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.List;

public final class Zonas {
    private final List<Zona> lista = new ArrayList<Zona>();
    private final Deque<int[]> cortes = new ArrayDeque<int[]>();

    public void limpar() {
        this.lista.clear();
        this.cortes.clear();
    }

    public void cortar(int x, int y, int w, int h) {
        int[] r = new int[]{x, y, x + w, y + h};
        int[] fora = this.cortes.peek();
        if (fora != null) {
            r = new int[]{Math.max(r[0], fora[0]), Math.max(r[1], fora[1]), Math.min(r[2], fora[2]), Math.min(r[3], fora[3])};
        }
        this.cortes.push(r);
    }

    public void soltar() {
        this.cortes.poll();
    }

    public void zona(int x, int y, int w, int h, Runnable acao) {
        int x0 = x;
        int y0 = y;
        int x1 = x + w;
        int y1 = y + h;
        int[] c = this.cortes.peek();
        if (c != null) {
            x0 = Math.max(x0, c[0]);
            y0 = Math.max(y0, c[1]);
            x1 = Math.min(x1, c[2]);
            y1 = Math.min(y1, c[3]);
        }
        if (x1 > x0 && y1 > y0) {
            this.lista.add(new Zona(x0, y0, x1, y1, acao));
        }
    }

    public boolean tocar(int x, int y) {
        for (int i = this.lista.size() - 1; i >= 0; --i) {
            Zona z = this.lista.get(i);
            if (x < z.x0 || x >= z.x1 || y < z.y0 || y >= z.y1) continue;
            z.acao.run();
            return true;
        }
        return false;
    }

    private record Zona(int x0, int y0, int x1, int y1, Runnable acao) {
    }
}

