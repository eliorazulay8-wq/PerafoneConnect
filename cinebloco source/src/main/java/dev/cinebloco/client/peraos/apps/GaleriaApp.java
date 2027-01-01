/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  javax.annotation.Nullable
 *  net.minecraft.Util
 *  net.minecraft.resources.ResourceLocation
 */
package dev.cinebloco.client.peraos.apps;

import dev.cinebloco.client.peraos.AppComum;
import dev.cinebloco.client.peraos.Galeria;
import dev.cinebloco.client.peraos.Glifo;
import dev.cinebloco.client.peraos.Mola;
import dev.cinebloco.client.peraos.Preferencias;
import dev.cinebloco.client.peraos.Rolagem;
import dev.cinebloco.client.peraos.apps.Transmitir;
import java.util.List;
import javax.annotation.Nullable;
import net.minecraft.Util;
import net.minecraft.resources.ResourceLocation;

public final class GaleriaApp
extends AppComum {
    private static final int CLARO = -723464;
    private static final int TEXTO = -15395044;
    private static final int TEXTO2 = -9735552;
    private static final int AZUL = -12747777;
    private static final int VERMELHO = -45745;
    @Nullable
    private String aberta;
    private boolean controles = true;
    private final Rolagem rolGrade = new Rolagem();
    private long apagarEm;
    private final Mola heroi = new Mola(0.36f, 0.94f, 1.0f);
    @Nullable
    private int[] heroiTile;
    @Nullable
    private float[] heroiCheio;
    private float heroiFundo = 1.0f;
    private boolean fechandoHeroi;
    private final Mola deslizeX = new Mola(0.32f, 1.0f, 0.0f);
    private final Mola descida = new Mola(0.3f, 0.86f, 0.0f);
    private int desceX;
    private final AppComum.Arraste deslize = new AppComum.Arraste(){
        private int x0 = Integer.MIN_VALUE;
        private int y0;
        private int modo;

        @Override
        public void mover(int x, int y) {
            if (this.x0 == Integer.MIN_VALUE) {
                this.x0 = x;
                this.y0 = y;
                this.modo = 0;
                return;
            }
            int dx = x - this.x0;
            int dy = y - this.y0;
            if (this.modo == 0 && Math.abs(dx) + Math.abs(dy) > 4) {
                int n = this.modo = dy > 0 && Math.abs(dy) > Math.abs(dx) ? 2 : 1;
            }
            if (this.modo == 1) {
                GaleriaApp.this.deslizeX.segurar(dx);
            } else if (this.modo == 2) {
                GaleriaApp.this.descida.segurar(Math.max(-12, dy));
                GaleriaApp.this.desceX = dx;
            }
        }

        @Override
        public void soltar(int x, int y) {
            int m = this.modo;
            this.x0 = Integer.MIN_VALUE;
            this.modo = 0;
            String a = GaleriaApp.this.aberta;
            if (a == null) {
                return;
            }
            if (m == 0) {
                GaleriaApp.this.controles = !GaleriaApp.this.controles;
                return;
            }
            if (m == 1) {
                int passo;
                String viz;
                GaleriaApp.this.deslizeX.soltar(0.0f);
                float d = GaleriaApp.this.deslizeX.valor();
                float v = GaleriaApp.this.deslizeX.vel();
                if ((Math.abs(d) > (float)GaleriaApp.this.W / 5.0f || Math.abs(v) > 500.0f) && (viz = GaleriaApp.vizinha(a, passo = d + v * 0.1f < 0.0f ? 1 : -1)) != null) {
                    GaleriaApp.this.aberta = viz;
                    GaleriaApp.this.apagarEm = 0L;
                    GaleriaApp.this.deslizeX.deslocar(passo * (GaleriaApp.this.W + 8));
                }
                return;
            }
            GaleriaApp.this.descida.soltar(GaleriaApp.this.descida.valor());
            if (GaleriaApp.this.descida.valor() > 46.0f || GaleriaApp.this.descida.vel() > 380.0f) {
                GaleriaApp.this.fecharPuxada(a);
            } else {
                GaleriaApp.this.descida.soltar(0.0f);
            }
        }
    };

    @Override
    public String id() {
        return "galeria";
    }

    @Override
    public int fundo() {
        return this.aberta != null ? -16777216 : -723464;
    }

    @Override
    public boolean barraEscura() {
        return this.aberta == null || this.heroi.valor() < 0.5f;
    }

    @Override
    public boolean telaCheia() {
        return this.aberta != null && this.heroi.valor() > 0.5f && this.descida.valor() < 20.0f;
    }

    @Override
    public void fechou() {
        this.aberta = null;
        this.fechandoHeroi = false;
        this.heroi.ir(1.0f);
        this.descida.ir(0.0f);
        this.deslizeX.ir(0.0f);
    }

    public void abrirFoto(String nome) {
        this.aberta = nome;
        this.fechandoHeroi = false;
        this.heroi.ir(1.0f);
        this.descida.ir(0.0f);
        this.deslizeX.ir(0.0f);
        this.controles = true;
        this.apagarEm = 0L;
    }

    private void ver(String nome, int[] tile) {
        this.aberta = nome;
        this.heroiTile = tile;
        this.heroiCheio = null;
        this.heroiFundo = 1.0f;
        this.fechandoHeroi = false;
        this.heroi.jeito(0.36f, 0.94f).ir(0.0f).alvo(1.0f);
        this.descida.ir(0.0f);
        this.deslizeX.ir(0.0f);
        this.controles = true;
        this.apagarEm = 0L;
    }

    private void fecharFoto() {
        String a = this.aberta;
        if (a == null || this.fechandoHeroi) {
            return;
        }
        this.heroiTile = this.tileDe(a);
        this.heroiCheio = null;
        this.heroiFundo = 1.0f;
        this.fechandoHeroi = true;
        this.heroi.jeito(0.34f, 0.92f).soltar(0.0f);
    }

    private void fecharPuxada(String a) {
        this.heroiCheio = this.puxada(a);
        this.heroiFundo = this.fundoPuxada();
        this.heroiTile = this.tileDe(a);
        this.fechandoHeroi = true;
        this.descida.ir(0.0f);
        this.heroi.jeito(0.34f, 0.92f).ir(1.0f);
        this.heroi.soltar(0.0f);
    }

    @Override
    public boolean voltar() {
        if (this.aberta != null) {
            this.fecharFoto();
            return true;
        }
        return false;
    }

    @Nullable
    private static String vizinha(String nome, int passo) {
        List<String> l = Galeria.fotos();
        int i = l.indexOf(nome);
        if (i < 0) {
            return null;
        }
        int j = i + passo;
        return j >= 0 && j < l.size() ? l.get(j) : null;
    }

    private int colunas() {
        return this.tablet() ? 6 : 3;
    }

    private int lado() {
        int cols = this.colunas();
        int gap = 3;
        return (this.W - 12 - (cols - 1) * gap) / cols;
    }

    private float rolagemGrade() {
        int cols = this.colunas();
        int tile = this.lado();
        int linhas = (Galeria.fotos().size() + cols - 1) / cols;
        int ly0 = this.Y0 + 27;
        int ly1 = this.Y0 + this.H;
        return this.rolGrade.pos(Math.max(0, linhas * (tile + 3) + 4 - (ly1 - ly0)));
    }

    private int[] tileDe(String nome) {
        List<String> fotos = Galeria.fotos();
        int i = fotos.indexOf(nome);
        int cols = this.colunas();
        int gap = 3;
        int tile = this.lado();
        int ly0 = this.Y0 + 27;
        int ly1 = this.Y0 + this.H;
        if (i < 0) {
            return new int[]{(this.W - tile) / 2, (this.telaH - tile) / 2, tile, tile};
        }
        int x0 = (this.W - (cols * tile + (cols - 1) * gap)) / 2;
        int yRel = i / cols * (tile + gap);
        float sc = this.rolagemGrade();
        if ((float)(ly0 + yRel) - sc < (float)ly0 || (float)(ly0 + yRel + tile) - sc > (float)ly1) {
            int linhas = (fotos.size() + cols - 1) / cols;
            float max = Math.max(0, linhas * (tile + gap) + 4 - (ly1 - ly0));
            this.rolGrade.pular(Math.max(0.0f, Math.min(max, (float)yRel - (float)(ly1 - ly0 - tile) / 2.0f)));
            sc = this.rolagemGrade();
        }
        return new int[]{x0 + i % cols * (tile + gap), Math.round((float)(ly0 + yRel) - sc), tile, tile};
    }

    private void grade() {
        this.t.ret(0, 0, this.W, this.telaH, -723464);
        List<String> fotos = Galeria.fotos();
        this.t.texto(GaleriaApp.txt("cinebloco.peraos.app.galeria", new Object[0]), 8.0f, this.Y0 + 5, -15395044, 1.0f);
        this.t.texto(fotos.size() == 1 ? GaleriaApp.txt("cinebloco.peraos.ga.uma_foto", new Object[0]) : GaleriaApp.txt("cinebloco.peraos.ga.n_fotos", fotos.size()), 8.0f, this.Y0 + 16, -9735552, 0.6666667f);
        boolean ap = this.apertado(this.W - 24, this.Y0, 24, 22);
        if (ap) {
            this.t.arred(this.W - 23, this.Y0 + 2, 20, 18, 5, 0x14000000);
        }
        Glifo.PASTA.desenhar(this.t, this.W - 18, this.Y0 + 6, -15395044);
        this.zona(this.W - 24, this.Y0, 24, 22, Galeria::abrirPasta);
        int ly0 = this.Y0 + 27;
        int ly1 = this.Y0 + this.H;
        if (fotos.isEmpty()) {
            int bw;
            int by;
            int bx;
            int cy = ly0 + Math.max(20, (ly1 - ly0) / 2 - 40);
            Glifo.FOTO.desenhar(this.t, (float)((this.W - 27) / 2), (float)cy, 3.0f, 1075123996);
            List<String> ls = this.t.quebrar(GaleriaApp.txt("cinebloco.peraos.ga.vazio", new Object[0]), this.W - 36, 0.6666667f, 3);
            for (int i = 0; i < ls.size(); ++i) {
                this.t.texto(ls.get(i), ((float)this.W - this.t.largura(ls.get(i), 0.6666667f)) / 2.0f, cy + 34 + i * 8, -9735552, 0.6666667f);
            }
            String s = GaleriaApp.txt("cinebloco.peraos.ga.abrir_camera", new Object[0]);
            this.t.arred(bx, by, bw, 15, 6, this.apertado(bx = (this.W - (bw = (int)Math.ceil(this.t.largura(s, 0.6666667f)) + 16)) / 2, by = cy + 40 + ls.size() * 8, bw, 15) ? -13670688 : -12747777);
            this.t.texto(s, bx + 8, (float)by + 5.3333335f, -1, 0.6666667f);
            this.zona(bx, by, bw, 15, () -> this.abrirOutro("camera", null));
            return;
        }
        int cols = this.colunas();
        int gap = 3;
        int tile = this.lado();
        int x0 = (this.W - (cols * tile + (cols - 1) * gap)) / 2;
        this.t.recortar(0, ly0, this.W, ly1 - ly0);
        this.cortarZonas(0, ly0, this.W, ly1 - ly0);
        float sc = this.rolagemGrade();
        String escondida = this.aberta;
        for (int i = 0; i < fotos.size(); ++i) {
            int x = x0 + i % cols * (tile + gap);
            int y = Math.round((float)(ly0 + i / cols * (tile + gap)) - sc);
            if (y + tile < ly0 || y > ly1) continue;
            String n = fotos.get(i);
            if (n.equals(escondida)) {
                this.t.ret(x, y, tile, tile, -1644306);
                continue;
            }
            if (!Galeria.desenhar(this.t, n, 160, x, y, tile, tile)) {
                this.t.ret(x, y, tile, tile, -2236186);
            }
            if (this.apertado(x, y, tile, tile)) {
                this.t.ret(x, y, tile, tile, 0x33000000);
            }
            int[] r = new int[]{x, y, tile, tile};
            this.zona(x, y, tile, tile, () -> this.ver(n, r));
        }
        this.soltarZonas();
        this.t.soltar();
        this.area(0, ly0, this.W, ly1 - ly0, this.rolGrade, false);
    }

    @Override
    protected void quadro(float pt) {
        String a = this.aberta;
        if (a == null) {
            this.grade();
            return;
        }
        float hv = this.heroi.get();
        if (this.fechandoHeroi || hv < 0.999f) {
            boolean antes = this.vivo;
            this.vivo = false;
            this.grade();
            this.vivo = antes;
            float k = Math.max(0.0f, Math.min(1.0f, hv));
            this.t.ret(0, 0, this.W, this.telaH, Math.round(k * this.heroiFundo * 255.0f) << 24);
            int[] tile = this.heroiTile != null ? this.heroiTile : this.tileDe(a);
            float[] ch = this.heroiCheio != null ? this.heroiCheio : this.cheio(a);
            float x = (float)tile[0] + (ch[0] - (float)tile[0]) * hv;
            float y = (float)tile[1] + (ch[1] - (float)tile[1]) * hv;
            float w = (float)tile[2] + (ch[2] - (float)tile[2]) * hv;
            float h = (float)tile[3] + (ch[3] - (float)tile[3]) * hv;
            if (!Galeria.desenhar(this.t, a, 1024, Math.round(x), Math.round(y), Math.max(1, Math.round(w)), Math.max(1, Math.round(h)))) {
                this.t.ret(Math.round(x), Math.round(y), Math.round(w), Math.round(h), -14013389);
            }
            if (this.fechandoHeroi && this.heroi.chegou(0.004f)) {
                this.aberta = null;
                this.fechandoHeroi = false;
                this.heroi.ir(1.0f);
            }
            return;
        }
        this.foto(a);
    }

    private float[] cheio(String nome) {
        int[] tam = Galeria.tamanho(nome, 1024);
        if (tam == null) {
            return new float[]{0.0f, (float)(this.telaH - this.W) / 2.0f, this.W, this.W};
        }
        float k = Math.min((float)this.W / (float)tam[0], (float)this.telaH / (float)tam[1]);
        float fw = (float)tam[0] * k;
        float fh = (float)tam[1] * k;
        return new float[]{((float)this.W - fw) / 2.0f, ((float)this.telaH - fh) / 2.0f, fw, fh};
    }

    private float[] puxada(String nome) {
        float[] c = this.cheio(nome);
        float dy = Math.max(0.0f, this.descida.valor());
        float k = 1.0f - 0.38f * Math.min(1.0f, dy / ((float)this.telaH * 0.6f));
        float cx = c[0] + c[2] / 2.0f + (float)this.desceX * 0.85f;
        float cy = c[1] + c[3] / 2.0f + dy;
        return new float[]{cx - c[2] * k / 2.0f, cy - c[3] * k / 2.0f, c[2] * k, c[3] * k};
    }

    private float fundoPuxada() {
        return 1.0f - Math.min(1.0f, Math.max(0.0f, this.descida.valor()) / ((float)this.telaH * 0.42f));
    }

    private void foto(String nome) {
        String v;
        float dy = this.descida.get();
        if (dy > 0.5f || this.descida.presa()) {
            boolean antes = this.vivo;
            this.vivo = false;
            this.grade();
            this.vivo = antes;
            this.t.ret(0, 0, this.W, this.telaH, Math.round(this.fundoPuxada() * 255.0f) << 24);
            float[] r = this.puxada(nome);
            this.desenharFotoEm(nome, r);
            this.barra(0, 0, this.W, this.telaH, this.deslize);
            return;
        }
        int dx = Math.round(this.deslizeX.get());
        this.t.ret(0, 0, this.W, this.telaH, -16777216);
        this.desenharFoto(nome, dx);
        if (dx < 0) {
            v = GaleriaApp.vizinha(nome, 1);
            if (v != null) {
                this.desenharFoto(v, dx + this.W + 8);
            }
        } else if (dx > 0 && (v = GaleriaApp.vizinha(nome, -1)) != null) {
            this.desenharFoto(v, dx - this.W - 8);
        }
        int topo = this.controles ? 22 : 0;
        int base = this.controles ? 50 : 0;
        this.barra(0, topo, this.W, this.telaH - topo - base, this.deslize);
        if (!this.controles) {
            return;
        }
        this.t.ret(0, 0, this.W, 22, -1946157056);
        Glifo.VOLTAR.desenhar(this.t, 5.0f, 7.0f, -1);
        this.zona(0, 0, 20, 22, this::fecharFoto);
        List<String> l = Galeria.fotos();
        String qual = GaleriaApp.txt("cinebloco.peraos.ga.de", l.indexOf(nome) + 1, l.size());
        float qw = this.t.largura(qual, 0.6666667f);
        String q = this.t.cabe(Galeria.quando(nome), (float)(this.W - 40) - qw, 0.6666667f);
        this.t.texto(q, ((float)this.W - this.t.largura(q, 0.6666667f)) / 2.0f, 8.0f, -1, 0.6666667f);
        this.t.texto(qual, (float)(this.W - 6) - qw, 8.0f, -5592406, 0.6666667f);
        int by = this.telaH - 50;
        this.t.ret(0, by, this.W, 50, -1946157056);
        boolean confirmar = Util.m_137550_() - this.apagarEm < 3000L;
        this.acao(this.W / 6, by + 4, Glifo.FOTO, GaleriaApp.txt("cinebloco.peraos.ga.papel", new Object[0]), -1, () -> {
            Preferencias.papel = "foto:" + nome;
            Preferencias.salvar();
            this.aviso(Glifo.FOTO, -1, Glifo.CHECK, -13577896);
        });
        this.acao(this.W / 2, by + 4, Glifo.TRANSMITIR, GaleriaApp.txt("cinebloco.peraos.pt.transmitir", new Object[0]), -1, () -> this.abrirOutro("transmitir", a -> {
            if (a instanceof Transmitir) {
                Transmitir tr = (Transmitir)a;
                tr.enviarArquivo(Galeria.pasta().resolve(nome));
            }
        }));
        this.acao(this.W * 5 / 6, by + 4, Glifo.LIXO, GaleriaApp.txt(confirmar ? "cinebloco.peraos.ga.apagar_mesmo" : "cinebloco.peraos.ga.apagar", new Object[0]), confirmar ? -45745 : -1, () -> {
            if (Util.m_137550_() - this.apagarEm >= 3000L) {
                this.apagarEm = Util.m_137550_();
                return;
            }
            String prox = GaleriaApp.vizinha(nome, 1);
            if (prox == null) {
                prox = GaleriaApp.vizinha(nome, -1);
            }
            Galeria.apagar(nome);
            this.aviso(Glifo.LIXO, -47814, Glifo.CHECK, -13577896);
            this.apagarEm = 0L;
            if (prox != null) {
                this.aberta = prox;
            } else {
                this.aberta = null;
                this.heroi.ir(1.0f);
            }
        });
    }

    private void desenharFoto(String nome, int dx) {
        ResourceLocation tex = Galeria.textura(nome, 1024);
        int[] tam = Galeria.tamanho(nome, 1024);
        if (tex == null || tam == null) {
            this.t.carregando(this.W / 2 + dx, this.telaH / 2, -1711276033);
            return;
        }
        float[] c = this.cheio(nome);
        this.t.imgParte(tex, c[0] + (float)dx, c[1], c[2], c[3], 0.0f, 0.0f, tam[0], tam[1], tam[0], tam[1]);
    }

    private void desenharFotoEm(String nome, float[] r) {
        ResourceLocation tex = Galeria.textura(nome, 1024);
        int[] tam = Galeria.tamanho(nome, 1024);
        if (tex == null || tam == null) {
            this.t.ret(Math.round(r[0]), Math.round(r[1]), Math.round(r[2]), Math.round(r[3]), -14013389);
            return;
        }
        this.t.imgParte(tex, r[0], r[1], r[2], r[3], 0.0f, 0.0f, tam[0], tam[1], tam[0], tam[1]);
    }

    private void acao(int cx, int y, Glifo g, String nome, int cor, Runnable run) {
        boolean ap = this.apertado(cx - 13, y - 1, 26, 24);
        this.t.arred(cx - 11, y, 22, 22, 11, ap ? 0x59FFFFFF : 0x33FFFFFF);
        g.desenhar(this.t, (float)cx - 4.5f + 0.16666667f, (float)y + 6.5f + 0.16666667f, cor);
        String s = this.t.cabe(nome, (float)this.W / 3.0f - 4.0f, 0.6666667f);
        this.t.texto(s, (float)cx - this.t.largura(s, 0.6666667f) / 2.0f, y + 26, cor, 0.6666667f);
        this.zona(cx - 13, y - 1, 26, 24, run);
    }
}

