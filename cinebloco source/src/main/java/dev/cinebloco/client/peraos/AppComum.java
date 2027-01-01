/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  javax.annotation.Nullable
 *  net.minecraft.Util
 *  net.minecraft.network.chat.Component
 */
package dev.cinebloco.client.peraos;

import dev.cinebloco.block.ScreenBlockEntity;
import dev.cinebloco.client.peraos.Aparelhos;
import dev.cinebloco.client.peraos.App;
import dev.cinebloco.client.peraos.Glifo;
import dev.cinebloco.client.peraos.Mola;
import dev.cinebloco.client.peraos.Rolagem;
import dev.cinebloco.client.peraos.Tela;
import dev.cinebloco.client.peraos.TrocaPagina;
import dev.cinebloco.client.peraos.Zonas;
import dev.cinebloco.screen.ScreenType;
import java.util.ArrayList;
import java.util.List;
import javax.annotation.Nullable;
import net.minecraft.Util;
import net.minecraft.network.chat.Component;

public abstract class AppComum
extends App {
    protected static final float K = 0.6666667f;
    protected static final int BRANCO = -1;
    protected static final int CINZA = -5592406;
    protected static final int CARTAO = -14606047;
    protected static final int ESCURO = -15790321;
    protected static final int CLARAO = 0x17FFFFFF;
    protected Tela t;
    protected int W;
    protected int Y0;
    protected int H;
    protected int telaH;
    protected int mx;
    protected int my;
    protected boolean vivo = true;
    private final Zonas zonas = new Zonas();
    private final List<Area> areas = new ArrayList<Area>();
    private final List<Barra> barras = new ArrayList<Barra>();
    protected int toqueX = -1;
    protected int toqueY = -1;
    private boolean toqueVivo;
    private boolean toqueParou;
    @Nullable
    private Area rolando;
    @Nullable
    private Arraste arrastando;
    private final TrocaPagina troca = new TrocaPagina();
    private final Mola puxada = new Mola(0.3f, 1.0f, 0.0f);
    @Nullable
    private Runnable tras;
    private boolean trasDeBaixo;
    private boolean puxando;
    private boolean talvezPuxar;
    private int puxaX0;
    private int puxaY0;

    @Override
    public final void desenhar(Tela t, int x0, int y0, int w, int h, int mx, int my, float pt) {
        this.t = t;
        this.W = w;
        this.Y0 = y0;
        this.H = h;
        this.telaH = this.alturaTela();
        this.mx = mx;
        this.my = my;
        this.zonas.limpar();
        this.areas.clear();
        this.barras.clear();
        this.vivo = true;
        Runnable r = this.tras;
        if (r != null) {
            float p = this.puxada.get();
            if (!this.puxando && this.puxada.alvo() <= 0.0f && this.puxada.chegou(0.002f)) {
                this.tras = null;
            } else {
                this.vivo = false;
                TrocaPagina.desenhar(t, this.trasDeBaixo ? -2 : -1, p, this.W, this.telaH, (dx, dy) -> this.desenharEm(() -> this.quadro(pt), dx, dy), (dx, dy) -> this.desenharEm(r, dx, dy));
                this.vivo = true;
                return;
            }
        }
        this.quadro(pt);
    }

    protected abstract void quadro(float var1);

    protected void zona(int x, int y, int w, int h, Runnable acao) {
        if (this.vivo) {
            this.zonas.zona(x, y, w, h, acao);
        }
    }

    protected void cortarZonas(int x, int y, int w, int h) {
        this.zonas.cortar(x, y, w, h);
    }

    protected void soltarZonas() {
        this.zonas.soltar();
    }

    protected void area(int x, int y, int w, int h, Rolagem rol, boolean deitada) {
        if (this.vivo) {
            this.areas.add(new Area(x, y, w, h, rol, deitada));
        }
    }

    protected void barra(int x, int y, int w, int h, Arraste a) {
        if (this.vivo) {
            this.barras.add(new Barra(x, y, w, h, a));
        }
    }

    protected boolean apertado(int x, int y, int w, int h) {
        return this.vivo && this.toqueVivo && this.toqueX >= x && this.toqueX < x + w && this.toqueY >= y && this.toqueY < y + h;
    }

    protected boolean arrastando(Arraste a) {
        return this.arrastando == a;
    }

    protected void deslizar(int dir) {
        this.troca.comecar(dir);
        this.rolando = null;
        this.arrastando = null;
    }

    protected void paginas(@Nullable Runnable velha, Runnable nova) {
        if (velha == null || !this.troca.andando()) {
            nova.run();
            return;
        }
        float s = this.troca.andamento();
        boolean antes = this.vivo;
        this.vivo = false;
        TrocaPagina.desenhar(this.t, this.troca.dir(), s, this.W, this.telaH, (dx, dy) -> this.desenharEm(velha, dx, dy), (dx, dy) -> this.desenharEm(nova, dx, dy));
        this.vivo = antes;
    }

    protected boolean trocando() {
        return this.troca.andando();
    }

    @Nullable
    protected Runnable paginaDeTras() {
        return null;
    }

    protected boolean paginaDeBaixo() {
        return false;
    }

    private void desenharEm(Runnable r, int dx, int dy) {
        this.t.g().m_280168_().m_85836_();
        this.t.g().m_280168_().m_252880_((float)dx, (float)dy, 0.0f);
        r.run();
        this.t.g().m_280168_().m_85849_();
    }

    protected int folha(Mola m, int fw, int altura, int cor, Runnable fechar) {
        float f = m.get();
        if (f <= 0.002f && m.alvo() <= 0.0f) {
            return Integer.MIN_VALUE;
        }
        float fc = Math.max(0.0f, Math.min(1.0f, f));
        this.t.ret(0, 0, this.W, this.telaH, Math.round(fc * 115.0f) << 24);
        this.zona(0, 0, this.W, this.telaH, fechar);
        int x = (this.W - fw) / 2;
        int y = Math.round((float)this.telaH - (float)altura * f);
        this.t.arred(x, y, fw, altura + 14, 10, cor);
        this.t.arred(x + fw / 2 - 12, y + 4, 24, 3, 1, 0x4DFFFFFF);
        this.zona(x, y, fw, altura + 14, () -> {});
        this.barra(x, y, fw, 24, new ArrasteFolha(m, altura, fechar));
        return y;
    }

    protected static String txt(String chave, Object ... args) {
        return Component.m_237110_((String)chave, (Object[])args).getString();
    }

    protected void vazio(int y0, int y1, String msg, Glifo g) {
        int cy = y0 + Math.max(16, (y1 - y0) / 2 - 30);
        g.desenhar(this.t, (float)this.W / 2.0f - 9.0f, (float)cy, 2.0f, 0x59FFFFFF);
        List<String> ls = this.t.quebrar(msg, this.W - 36, 0.6666667f, 3);
        for (int i = 0; i < ls.size(); ++i) {
            this.t.texto(ls.get(i), ((float)this.W - this.t.largura(ls.get(i), 0.6666667f)) / 2.0f, cy + 26 + i * 8, -5592406, 0.6666667f);
        }
    }

    protected int pilula(int x, int y, Glifo g, String texto, boolean ativa, boolean pode, Runnable acao) {
        int cor;
        boolean ap;
        int w = (int)Math.ceil(this.t.largura(texto, 0.6666667f)) + 22;
        boolean bl = ap = pode && this.apertado(x, y, w, 14);
        int fundo = ativa ? -1 : (ap ? -12961222 : -14606047);
        int n = cor = ativa ? -15790321 : -1;
        if (!pode) {
            fundo = Tela.mistura(fundo, 0, 0.45f);
            cor = Tela.mistura(cor, 0, 0.55f);
        }
        this.t.arred(x, y, w, 14, 6, fundo);
        g.desenhar(this.t, x + 4, y + 3, cor);
        this.t.texto(texto, x + 16, y + 5, cor, 0.6666667f);
        if (pode) {
            this.zona(x, y - 1, w, 16, acao);
        }
        return w;
    }

    protected void barrinha(int x, int y, int w, float f, int cor, boolean bolinha) {
        f = Math.max(0.0f, Math.min(1.0f, f));
        this.t.ret(x, y, w, 2, 0x40FFFFFF);
        this.t.ret(x, y, Math.round((float)w * f), 2, cor);
        if (bolinha) {
            this.t.arred(x + Math.round((float)w * f) - 2, y - 1, 5, 4, 2, cor);
        }
    }

    protected void linhaAparelho(ScreenBlockEntity be, int x, int y, int cw, Runnable acao) {
        if (this.apertado(x - 2, y, cw + 4, 30)) {
            this.t.arred(x - 2, y, cw + 4, 30, 5, 0x17FFFFFF);
        }
        this.ladrilho(be.type(), x + 2, y + 5, 20, !be.isOn());
        String d = Math.round(Aparelhos.distancia(be)) + " m";
        int dw = (int)Math.ceil(this.t.largura(d, 0.6666667f));
        this.t.texto(this.t.cabe(be.displayName().getString(), cw - 28 - dw - 6, 0.6666667f), x + 28, y + 7, -1, 0.6666667f);
        this.t.texto(this.t.cabe(Aparelhos.status(be), cw - 28 - 12, 0.6666667f), x + 28, y + 16, -5592406, 0.6666667f);
        this.t.texto(d, x + cw - dw - 2, y + 7, -5592406, 0.6666667f);
        if (Aparelhos.tocando(be)) {
            this.barrinhasTocando(x + cw - 7, y + 15, -12723068);
        }
        this.zona(x - 2, y, cw + 4, 30, acao);
    }

    protected void ladrilho(ScreenType tipo, int x, int y, int d, boolean apagado) {
        int cor = Aparelhos.cor(tipo);
        if (apagado) {
            cor = Tela.mistura(cor, -14013389, 0.55f);
        }
        this.t.arred(x, y, d, d, 5, cor);
        Aparelhos.glifo(tipo).desenhar(this.t, (float)x + (float)(d - 9) / 2.0f, (float)y + (float)(d - 9) / 2.0f, apagado ? -1275068417 : -1);
    }

    protected void barrinhasTocando(int x, int y, int cor) {
        long f = Util.m_137550_() / 140L;
        for (int i = 0; i < 3; ++i) {
            int hh = 1 + (int)((f * (long)(i + 2) + (long)(i * 3)) % 5L);
            this.t.ret(x + i * 2, y + 5 - hh, 1, hh, cor);
        }
    }

    @Override
    public boolean apertou(int x, int y) {
        int i;
        boolean deBaixo;
        this.toqueX = x;
        this.toqueY = y;
        this.toqueVivo = true;
        this.toqueParou = false;
        this.rolando = null;
        this.arrastando = null;
        this.talvezPuxar = false;
        if (this.tras == null && !this.troca.andando() && ((deBaixo = this.paginaDeBaixo()) ? y < this.Y0 + 34 : x <= 7) && this.paginaDeTras() != null) {
            this.talvezPuxar = true;
            this.trasDeBaixo = deBaixo;
            this.puxaX0 = x;
            this.puxaY0 = y;
        }
        for (i = this.barras.size() - 1; i >= 0; --i) {
            Barra b = this.barras.get(i);
            if (!b.tem(x, y)) continue;
            this.arrastando = b.a;
            b.a.mover(x, y);
            return true;
        }
        for (i = this.areas.size() - 1; i >= 0; --i) {
            Area a = this.areas.get(i);
            if (!a.tem(x, y)) continue;
            this.rolando = a;
            this.toqueParou = a.rol.pegar();
            break;
        }
        return false;
    }

    @Override
    public boolean arrastou(int x, int y, float dx, float dy) {
        this.toqueVivo = false;
        if (this.talvezPuxar && !this.puxando) {
            boolean outro;
            boolean certo;
            int ax = x - this.puxaX0;
            int ay = y - this.puxaY0;
            boolean bl = this.trasDeBaixo ? ay > 6 && ay > Math.abs(ax) : (certo = ax > 6 && ax > Math.abs(ay));
            boolean bl2 = this.trasDeBaixo ? ay < -6 || Math.abs(ax) > Math.max(6, ay) : (outro = ax < -6 || Math.abs(ay) > Math.max(6, ax));
            if (certo) {
                Runnable r = this.paginaDeTras();
                if (r != null) {
                    this.puxando = true;
                    this.tras = r;
                    this.puxada.ir(0.0f);
                    if (this.rolando != null) {
                        this.rolando.rol.soltar(0.0f);
                    }
                    this.rolando = null;
                    this.arrastando = null;
                }
                this.talvezPuxar = false;
            } else if (outro) {
                this.talvezPuxar = false;
            }
        }
        if (this.puxando) {
            float p = this.trasDeBaixo ? (float)(y - this.puxaY0) / (float)this.telaH : (float)(x - this.puxaX0) / (float)this.W;
            this.puxada.segurar(Math.max(0.0f, Math.min(1.0f, p)));
            return true;
        }
        if (this.arrastando != null) {
            this.arrastando.mover(x, y);
            return true;
        }
        if (this.rolando != null) {
            this.rolando.rol.arrastar(this.rolando.deitada ? dx : dy);
            return true;
        }
        return false;
    }

    @Override
    public boolean soltou(int x, int y, float vy) {
        this.toqueVivo = false;
        this.talvezPuxar = false;
        if (this.puxando) {
            this.puxando = false;
            this.puxada.soltar(this.puxada.valor());
            float p = this.puxada.valor();
            float v = this.puxada.vel();
            if (p > 0.33f || v > 1.1f) {
                this.tras = null;
                this.puxada.ir(0.0f);
                if (this.voltar()) {
                    this.troca.continuar(this.trasDeBaixo ? -2 : -1, p, v);
                }
            } else {
                this.puxada.alvo(0.0f);
            }
            return true;
        }
        if (this.arrastando != null) {
            Arraste a = this.arrastando;
            this.arrastando = null;
            a.soltar(x, y);
            return true;
        }
        if (this.rolando != null) {
            this.rolando.rol.soltar(this.rolando.deitada ? 0.0f : vy);
            this.rolando = null;
            return true;
        }
        return false;
    }

    @Override
    public boolean toque(int x, int y) {
        this.toqueVivo = false;
        this.talvezPuxar = false;
        Area r = this.rolando;
        this.rolando = null;
        if (r != null) {
            r.rol.soltar(0.0f);
        }
        if (this.toqueParou) {
            return false;
        }
        return this.zonas.tocar(x, y);
    }

    @Override
    public boolean rolou(int x, int y, double delta) {
        for (int i = this.areas.size() - 1; i >= 0; --i) {
            Area a = this.areas.get(i);
            if (!a.tem(x, y)) continue;
            a.rol.rodinha(delta, 30.0f);
            return true;
        }
        return false;
    }

    private record Area(int x, int y, int w, int h, Rolagem rol, boolean deitada) {
        boolean tem(int px, int py) {
            return px >= this.x && px < this.x + this.w && py >= this.y && py < this.y + this.h;
        }
    }

    private record Barra(int x, int y, int w, int h, Arraste a) {
        boolean tem(int px, int py) {
            return px >= this.x && px < this.x + this.w && py >= this.y && py < this.y + this.h;
        }
    }

    protected static interface Arraste {
        public void mover(int var1, int var2);

        default public void soltar(int x, int y) {
        }
    }

    private final class ArrasteFolha
    implements Arraste {
        private final Mola m;
        private final int altura;
        private final Runnable fechar;
        private int y0 = Integer.MIN_VALUE;
        private boolean andou;

        ArrasteFolha(Mola m, int altura, Runnable fechar) {
            this.m = m;
            this.altura = altura;
            this.fechar = fechar;
        }

        @Override
        public void mover(int x, int y) {
            if (this.y0 == Integer.MIN_VALUE) {
                this.y0 = y;
                return;
            }
            if (!this.andou && Math.abs(y - this.y0) > 3) {
                this.andou = true;
            }
            if (this.andou) {
                this.m.segurar(1.0f - (float)Math.max(0, y - this.y0) / (float)this.altura);
            }
        }

        @Override
        public void soltar(int x, int y) {
            if (!this.andou) {
                if (AppComum.this.zonas.tocar(x, y)) {
                    AppComum.this.clique();
                }
                return;
            }
            if ((float)(y - this.y0) / (float)this.altura > 0.3f || this.m.vel() < -2.2f) {
                this.fechar.run();
            } else {
                this.m.soltar(1.0f);
            }
        }
    }
}

