/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.util.Mth
 */
package dev.cinebloco.client.peraos.apps;

import dev.cinebloco.CineBloco;
import dev.cinebloco.client.peraos.AppComum;
import dev.cinebloco.client.peraos.Galeria;
import dev.cinebloco.client.peraos.Glifo;
import dev.cinebloco.client.peraos.Preferencias;
import dev.cinebloco.client.peraos.Rolagem;
import dev.cinebloco.config.CBConfig;
import net.minecraft.util.Mth;

public final class Ajustes
extends AppComum {
    private static final int FUNDO = -15724010;
    private static final int GRUPO = -14934492;
    private static final int LINHA = -13881802;
    private static final int VERDE = -13318311;
    private static final int LARANJA = -24822;
    private static final int VERMELHO = -47814;
    private static final int AZUL = -12747777;
    private static final int ROXO = -5287202;
    private static final String[] CEUS = new String[]{"noite", "aurora", "grafite"};
    private final Rolagem rol = new Rolagem();
    private final Rolagem rolDir = new Rolagem();
    private float max;
    private float maxDir;
    private static final int[] TEMPOS = new int[]{30, 60, 120, 300, 0};

    @Override
    public String id() {
        return "ajustes";
    }

    @Override
    public int fundo() {
        return -15724010;
    }

    @Override
    public void abriu() {
        Preferencias.carregar();
    }

    @Override
    protected void quadro(float pt) {
        this.t.ret(0, 0, this.W, this.telaH, -15724010);
        this.t.texto(Ajustes.txt("cinebloco.peraos.app.ajustes", new Object[0]), 8.0f, this.Y0 + 5, -1, 1.0f);
        int ly0 = this.Y0 + 18;
        int ly1 = this.Y0 + this.H;
        if (this.tablet()) {
            int cw = (this.W - 18) / 2;
            this.max = this.coluna(0, this.rol, 6, cw, ly0, ly1, this.max);
            this.maxDir = this.coluna(1, this.rolDir, 12 + cw, cw, ly0, ly1, this.maxDir);
        } else {
            this.max = this.coluna(-1, this.rol, 6, this.W - 12, ly0, ly1, this.max);
        }
    }

    private float coluna(int qual, Rolagem r, int x, int w, int ly0, int ly1, float maxAntes) {
        int y0;
        this.t.recortar(x - 4, ly0, w + 8, ly1 - ly0);
        this.cortarZonas(x - 4, ly0, w + 8, ly1 - ly0);
        float sc = r.pos(maxAntes);
        int y = y0 = Math.round((float)(ly0 + 2) - sc);
        if (qual <= 0) {
            y = this.papel(x, y, w);
            y = this.telaESom(x, y, w);
        }
        if (qual != 0) {
            y = this.apps(x, y, w);
            y = this.sobre(x, y, w);
        }
        this.soltarZonas();
        this.t.soltar();
        this.area(x - 4, ly0, w + 8, ly1 - ly0, r, false);
        return Math.max(0, y + 4 - y0 - (ly1 - ly0));
    }

    private int titulo(int x, int y, String chave) {
        this.t.texto(Ajustes.txt(chave, new Object[0]), x + 2, y + 4, -5592406, 0.6666667f);
        return y + 13;
    }

    private int papel(int x, int y, int w) {
        y = this.titulo(x, y, "cinebloco.peraos.aj.papel");
        boolean tab = this.tablet();
        int tw = tab ? 32 : 24;
        int th = tab ? 23 : 51;
        int gap = tab ? 5 : 7;
        int gh = th + 8;
        this.t.arred(x, y, w, gh, 6, -14934492);
        String atual = Preferencias.papel == null ? "noite" : Preferencias.papel;
        for (int i = 0; i < CEUS.length; ++i) {
            int tx = x + 6 + i * (tw + gap);
            int ty = y + 4;
            String id = CEUS[i];
            if (atual.equals(id)) {
                this.t.arred(tx - 2, ty - 2, tw + 4, th + 4, 4, -1);
            }
            this.t.img(CineBloco.id("textures/peraos/papel_" + id + "_" + (tab ? "tablet" : "celular") + ".png"), tx, ty, tw, th, tab ? 320 : 150, tab ? 232 : 320);
            if (this.apertado(tx - 2, ty - 2, tw + 4, th + 4)) {
                this.t.ret(tx, ty, tw, th, 0x33000000);
            }
            this.zona(tx - 2, ty - 2, tw + 4, th + 4, () -> {
                Preferencias.papel = id;
                Preferencias.salvar();
            });
        }
        int tx = x + 6 + 3 * (tw + gap);
        int ty = y + 4;
        boolean foto = atual.startsWith("foto:");
        if (foto) {
            this.t.arred(tx - 2, ty - 2, tw + 4, th + 4, 4, -1);
        }
        if (!foto || !Galeria.desenhar(this.t, atual.substring(5), 160, tx, ty, tw, th)) {
            this.t.arred(tx, ty, tw, th, 3, -13881802);
            Glifo.FOTO.desenhar(this.t, tx + (tw - 9) / 2, ty + (th - 9) / 2, -5592406);
        }
        if (this.apertado(tx - 2, ty - 2, tw + 4, th + 4)) {
            this.t.ret(tx, ty, tw, th, 0x33000000);
        }
        this.zona(tx - 2, ty - 2, tw + 4, th + 4, () -> {
            this.abrirOutro("galeria", null);
            this.aviso(Glifo.FOTO, -1, Ajustes.txt("cinebloco.peraos.aj.escolha_foto", new Object[0]));
        });
        return y + gh + 6;
    }

    private int telaESom(int x, int y, int w) {
        y = this.titulo(x, y, "cinebloco.peraos.aj.tela_som");
        this.t.arred(x, y, w, 84, 6, -14934492);
        this.rotulo(x, y, w, Glifo.SOL, -24822, Ajustes.txt("cinebloco.peraos.aj.brilho", new Object[0]), false);
        final int bx = x + 25 + (int)Math.ceil(this.t.largura(Ajustes.txt("cinebloco.peraos.aj.brilho", new Object[0]), 0.6666667f)) + 8;
        final int bw = x + w - 8 - bx;
        float f = (Preferencias.brilho - 0.35f) / 0.65f;
        this.t.ret(bx, y + 10, bw, 1, 0x40FFFFFF);
        this.t.ret(bx, y + 10, Math.round((float)bw * f), 1, -1);
        this.t.arred(bx + Math.round((float)bw * f) - 2, y + 8, 5, 5, 2, -1);
        this.barra(bx - 4, y + 2, bw + 8, 17, new AppComum.Arraste(){

            @Override
            public void mover(int px, int py) {
                Preferencias.brilho = 0.35f + 0.65f * Mth.m_14036_((float)((float)(px - bx) / (float)bw), (float)0.0f, (float)1.0f);
            }

            @Override
            public void soltar(int px, int py) {
                Preferencias.salvar();
            }
        });
        this.rotulo(x, y += 21, w, Glifo.LIGAR, -7434605, Ajustes.txt("cinebloco.peraos.aj.bloqueio", new Object[0]), false);
        String tempo = Ajustes.tempoBloqueio(Preferencias.bloqueio);
        this.t.texto(tempo + " \u203a", (float)(x + w - 8) - this.t.largura(tempo + " \u203a", 0.6666667f), y + 8, -5592406, 0.6666667f);
        if (this.apertado(x, y, w, 21)) {
            this.t.ret(x + 1, y + 1, w - 2, 19, 0x1AFFFFFF);
        }
        this.zona(x, y, w, 21, () -> {
            int i;
            for (i = 0; i < TEMPOS.length && TEMPOS[i] != Preferencias.bloqueio; ++i) {
            }
            Preferencias.bloqueio = TEMPOS[(i + 1) % TEMPOS.length];
            Preferencias.salvar();
            this.os.mexeu();
        });
        this.rotulo(x, y += 21, w, Glifo.VOLUME, -47814, Ajustes.txt("cinebloco.peraos.aj.som", new Object[0]), false);
        this.interruptor(x + w - 24, y + 5, Preferencias.somToque, () -> {
            Preferencias.somToque = !Preferencias.somToque;
            Preferencias.salvar();
        });
        this.rotulo(x, y += 21, w, Glifo.TELA_CHEIA, -12747777, Ajustes.txt("cinebloco.peraos.aj.na_cara", new Object[0]), true);
        boolean cara = CBConfig.safe(CBConfig.PHONE_3D, true);
        this.interruptor(x + w - 24, y + 5, cara, () -> {
            CBConfig.PHONE_3D.set((Object)(!cara ? 1 : 0));
            CBConfig.CLIENT_SPEC.save();
            this.aviso(Glifo.ENGRENAGEM, -1, Ajustes.txt("cinebloco.peraos.aj.proxima_vez", new Object[0]));
        });
        return y + 21 + 6;
    }

    private static String tempoBloqueio(int s) {
        if (s <= 0) {
            return Ajustes.txt("cinebloco.peraos.aj.nunca", new Object[0]);
        }
        return s < 60 ? s + " s" : s / 60 + " min";
    }

    private int apps(int x, int y, int w) {
        y = this.titulo(x, y, "cinebloco.peraos.aj.apps");
        this.t.arred(x, y, w, 63, 6, -14934492);
        this.rotulo(x, y, w, Glifo.PLAY, -52416, Ajustes.txt("cinebloco.peraos.aj.automatico", new Object[0]), false);
        this.interruptor(x + w - 24, y + 5, Preferencias.automatico, () -> {
            Preferencias.automatico = !Preferencias.automatico;
            Preferencias.salvar();
        });
        this.rotulo(x, y += 21, w, Glifo.LUA, -5287202, Ajustes.txt("cinebloco.peraos.aj.alarme_noite", new Object[0]), false);
        this.interruptor(x + w - 24, y + 5, Preferencias.alarmeNoite, () -> {
            Preferencias.alarmeNoite = !Preferencias.alarmeNoite;
            Preferencias.salvar();
        });
        this.rotulo(x, y += 21, w, Glifo.SOL, -24822, Ajustes.txt("cinebloco.peraos.aj.alarme_dia", new Object[0]), true);
        this.interruptor(x + w - 24, y + 5, Preferencias.alarmeDia, () -> {
            Preferencias.alarmeDia = !Preferencias.alarmeDia;
            Preferencias.salvar();
        });
        return y + 21 + 6;
    }

    private int sobre(int x, int y, int w) {
        y = this.titulo(x, y, "cinebloco.peraos.aj.sobre");
        this.t.arred(x, y, w, 42, 6, -14934492);
        this.t.texto("PeraOS 1.0", x + 8, y + 8, -1, 0.6666667f);
        int n = Galeria.fotos().size();
        String fotos = n == 1 ? Ajustes.txt("cinebloco.peraos.ga.uma_foto", new Object[0]) : Ajustes.txt("cinebloco.peraos.ga.n_fotos", n);
        String modelo = Ajustes.txt(this.tablet() ? "item.cinebloco.tablet" : "item.cinebloco.perafone", new Object[0]);
        this.t.texto(this.t.cabe(modelo + " \u00b7 " + fotos, w - 16, 0.6666667f), x + 8, y + 17, -5592406, 0.6666667f);
        this.t.texto(Ajustes.txt("cinebloco.peraos.aj.feito", new Object[0]), x + 8, y + 28, -5592406, 0.6666667f);
        return y + 42 + 6;
    }

    private void rotulo(int x, int y, int w, Glifo g, int cor, String nome, boolean ultima) {
        this.t.arred(x + 6, y + 4, 13, 13, 4, cor);
        g.desenhar(this.t, x + 8, y + 6, -1);
        this.t.texto(this.t.cabe(nome, w - 25 - 30, 0.6666667f), x + 25, y + 8, -1, 0.6666667f);
        if (!ultima) {
            this.t.ret(x + 25, y + 20, w - 25, 1, -13881802);
        }
    }

    private void interruptor(int x, int y, boolean ligado, Runnable acao) {
        this.t.arred(x, y, 18, 10, 5, ligado ? -13318311 : -12039598);
        this.t.arred(x + (ligado ? 9 : 1), y + 1, 8, 8, 4, -1);
        this.zona(x - 6, y - 5, 30, 20, acao);
    }
}

