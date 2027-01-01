/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.mojang.blaze3d.vertex.PoseStack
 *  com.mojang.math.Axis
 *  net.minecraft.Util
 *  net.minecraft.util.Mth
 */
package dev.cinebloco.client.peraos;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import dev.cinebloco.client.peraos.Glifo;
import dev.cinebloco.client.peraos.Mola;
import dev.cinebloco.client.peraos.Tela;
import net.minecraft.Util;
import net.minecraft.util.Mth;

final class VolumeLado {
    private static final int MEIO_CEL = 52;
    private static final int MEIO_TAB = 53;
    private static final int LARGO_CEL = 13;
    private static final int LARGO_TAB = 15;
    private static final int ALTO_CEL = 46;
    private static final int ALTO_TAB = 50;
    private static final int PESCOCO = 2;
    private static final int[] CURVA = new int[]{3, 2, 1};
    private static final int FUNDO = -231328199;
    private static final int CHEIO = -1184272;
    private static final int ICONE_CHEIO = -7434605;
    private static final int ICONE_VAZIO = -3684404;
    private static final int BORDA = -16777216;
    private static final long CHEIA_MS = 1100L;
    private static final long FINA_MS = 1900L;
    private final Mola abre = new Mola(0.32f, 0.62f, 0.0f);
    private final Mola nivel = new Mola(0.2f, 0.9f, 0.0f);
    private final Mola estica = new Mola(0.3f, 0.5f, 0.0f);
    private final Mola fina = new Mola(0.28f, 0.85f, 0.0f);
    private long ultimo = -4611686018427387904L;

    VolumeLado() {
    }

    void mostrar(float antes, float depois, int sentido) {
        if (this.abre.alvo() < 0.5f && this.abre.get() < 0.05f) {
            this.nivel.ir(Mth.m_14036_((float)antes, (float)0.0f, (float)1.0f));
        }
        this.ultimo = Util.m_137550_();
        this.abre.jeito(0.32f, 0.62f).alvo(1.0f);
        this.fina.alvo(0.0f);
        this.nivel.alvo(Mth.m_14036_((float)depois, (float)0.0f, (float)1.0f));
        if (Math.abs(depois - antes) < 1.0E-4f && (sentido > 0 ? depois >= 0.999f : depois <= 0.001f)) {
            this.estica.soltar(0.0f, (float)sentido * 90.0f);
        }
    }

    void desenhar(Tela t, boolean tablet, int giro) {
        this.desenhar(t, tablet, giro, false);
    }

    void desenhar(Tela t, boolean tablet, int giro, boolean esquerda) {
        float a;
        long ocioso = Util.m_137550_() - this.ultimo;
        if (ocioso > 1100L) {
            this.fina.alvo(1.0f);
        }
        if (ocioso > 1900L) {
            this.abre.jeito(0.26f, 1.0f).alvo(0.0f);
        }
        if ((a = this.abre.get()) <= 0.003f && this.abre.alvo() == 0.0f) {
            return;
        }
        float n = Mth.m_14036_((float)this.nivel.get(), (float)0.0f, (float)1.0f);
        float e = this.estica.get();
        float f = Mth.m_14036_((float)this.fina.get(), (float)0.0f, (float)1.0f);
        int meio = tablet ? 53 : 52;
        int pw = tablet ? 15 : 13;
        int ph = tablet ? 50 : 46;
        int lw = Math.max(4, Math.round(Mth.m_14179_((float)f, (float)pw, (float)5.0f)));
        int r = lw / 2;
        float x = (float)t.w - (float)(2 + lw) * a;
        int xi = (int)Math.floor(x);
        int cima = Math.round((float)meio - (float)ph / 2.0f - Math.max(0.0f, e));
        int baixo = Math.round((float)meio + (float)ph / 2.0f + Math.max(0.0f, -e));
        int hh = baixo - cima;
        PoseStack ps = t.g().m_280168_();
        ps.m_85836_();
        ps.m_252880_((float)(esquerda ? -1 : 1) * (x - (float)xi), 0.0f, 0.0f);
        int ny0 = cima + r;
        int ny1 = baixo - r;
        VolumeLado.ret(t, esquerda, xi + lw / 2, ny0, t.w + 1 - (xi + lw / 2), ny1 - ny0, -16777216);
        for (int j = 0; j < CURVA.length; ++j) {
            int cw = Math.round((float)CURVA[j] * Math.min(1.0f, a));
            if (cw <= 0) continue;
            VolumeLado.ret(t, esquerda, t.w - cw, ny0 - 1 - j, cw + 1, 1, -16777216);
            VolumeLado.ret(t, esquerda, t.w - cw, ny1 + j, cw + 1, 1, -16777216);
        }
        t.arred(esquerda ? t.w - xi - lw : xi, cima, lw, hh, r, -231328199);
        int topo = Math.round((float)baixo - (float)hh * n);
        for (int y = Math.max(cima, topo); y < baixo; ++y) {
            int d = Tela.recuoLinha(y - cima, hh, r);
            VolumeLado.ret(t, esquerda, xi + d, y, lw - 2 * d, 1, -1184272);
        }
        float ia = 1.0f - f;
        if (ia > 0.02f) {
            Glifo g = n <= 0.001f ? Glifo.MUDO : Glifo.VOLUME;
            float gx = (esquerda ? (float)(t.w - xi) - (float)lw / 2.0f : (float)xi + (float)lw / 2.0f) - 4.5f;
            float gy = baixo - 13;
            int cor = n * (float)hh >= 8.5f ? -7434605 : -3684404;
            ps.m_85836_();
            if (giro != 0) {
                ps.m_252880_(gx + 4.5f, gy + 4.5f, 0.0f);
                ps.m_252781_(Axis.f_252403_.m_252977_(giro > 0 ? 90.0f : -90.0f));
                ps.m_252880_(-gx - 4.5f, -gy - 4.5f, 0.0f);
            }
            g.desenhar(t, gx, gy, Math.round(ia * 255.0f) << 24 | cor & 0xFFFFFF);
            ps.m_85849_();
        }
        ps.m_85849_();
    }

    private static void ret(Tela t, boolean esquerda, int x, int y, int ww, int hh, int cor) {
        t.ret(esquerda ? t.w - x - ww : x, y, ww, hh, cor);
    }
}

