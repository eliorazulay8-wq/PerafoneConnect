/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.client.Minecraft
 *  net.minecraft.client.gui.GuiGraphics
 */
package dev.cinebloco.client.gui.player;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;

final class Escala {
    final int W;
    final int H;
    float k = 1.0f;
    float ox;
    float oy;

    Escala(int w, int h) {
        this.W = w;
        this.H = h;
    }

    void medir(int largura, int altura) {
        double gs = Math.max(1.0, Minecraft.m_91087_().m_91268_().m_85449_());
        double cabe = Math.min((double)largura / (double)this.W, (double)altura / (double)this.H);
        int px = (int)Math.floor(cabe * gs + 1.0E-4);
        this.k = px >= 1 ? (float)((double)px / gs) : (float)Math.max(0.2, cabe);
        this.ox = (float)((double)Math.round((double)((float)largura - (float)this.W * this.k) / 2.0 * gs) / gs);
        this.oy = (float)((double)Math.round((double)((float)altura - (float)this.H * this.k) / 2.0 * gs) / gs);
    }

    double x(double tela) {
        return (tela - (double)this.ox) / (double)this.k;
    }

    double y(double tela) {
        return (tela - (double)this.oy) / (double)this.k;
    }

    void aplicar(GuiGraphics g) {
        g.m_280168_().m_252880_(this.ox, this.oy, 0.0f);
        g.m_280168_().m_85841_(this.k, this.k, 1.0f);
    }

    void recortar(GuiGraphics g, int x0, int y0, int x1, int y1) {
        g.m_280588_((int)Math.floor(this.ox + (float)x0 * this.k), (int)Math.floor(this.oy + (float)y0 * this.k), (int)Math.ceil(this.ox + (float)x1 * this.k), (int)Math.ceil(this.oy + (float)y1 * this.k));
    }
}

