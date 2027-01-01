/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  javax.annotation.Nullable
 *  net.minecraft.Util
 *  net.minecraft.util.Mth
 */
package dev.cinebloco.client.peraos.apps;

import dev.cinebloco.client.ClientClock;
import dev.cinebloco.client.ClientPolicy;
import dev.cinebloco.client.library.MediaLibrary;
import dev.cinebloco.client.media.PhoneRuntime;
import dev.cinebloco.client.media.ScreenRuntime;
import dev.cinebloco.client.media.YtDlp;
import dev.cinebloco.client.media.imports.ImportResult;
import dev.cinebloco.client.media.imports.MediaImporter;
import dev.cinebloco.client.media.imports.MusicSource;
import dev.cinebloco.client.peraos.AppComum;
import dev.cinebloco.client.peraos.Campo;
import dev.cinebloco.client.peraos.Capas;
import dev.cinebloco.client.peraos.Glifo;
import dev.cinebloco.client.peraos.Midia;
import dev.cinebloco.client.peraos.Rolagem;
import dev.cinebloco.client.peraos.Tela;
import dev.cinebloco.client.peraos.apps.Transmitir;
import dev.cinebloco.screen.ControlAction;
import dev.cinebloco.screen.MediaItem;
import dev.cinebloco.screen.RepeatMode;
import dev.cinebloco.security.UrlPolicy;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import javax.annotation.Nullable;
import net.minecraft.Util;
import net.minecraft.util.Mth;

public final class Musica
extends AppComum {
    private static final int FUNDO = -15856882;
    private static final int ROSA = -41054;
    private static final int LINHA = -13751762;
    private static final int ERRO = -38037;
    private static final long DIGITAR_MS = 600L;
    private static final Map<String, List<MediaItem>> LIDAS = new HashMap<String, List<MediaItem>>();
    private final ArrayDeque<Pag> pilha = new ArrayDeque();
    @Nullable
    private Pag saindo;
    private final Rolagem rolBib = new Rolagem();
    private final Rolagem rolBibDir = new Rolagem();
    private final Rolagem rolPl = new Rolagem();
    private final Rolagem rolToc = new Rolagem();
    private final Rolagem rolBusca = new Rolagem();
    private float maxToc;
    private int miniFechado = -1;
    private String tocandoDe = "";
    private boolean plCurtidas;
    @Nullable
    private String plUrl;
    private String plTitulo = "";
    private String plSub = "";
    private String plCapa = "";
    @Nullable
    private CompletableFuture<ImportResult> plLendo;
    @Nullable
    private List<Faixa> plFaixas;
    @Nullable
    private String plErro;
    private final Campo campo = new Campo(300);
    private String digitado = "";
    private String buscaDe = "";
    private long digitadoEm;
    @Nullable
    private CompletableFuture<List<YtDlp.SearchHit>> buscando;
    @Nullable
    private List<Faixa> achados;
    @Nullable
    private String erroBusca;
    private float fracTempo = -1.0f;
    private float maxBib;

    public Musica() {
        this.pilha.push(Pag.BIBLIOTECA);
        this.campo.enviar = () -> {
            String q = this.campo.texto().strip();
            if (!q.isEmpty()) {
                this.campo.foco(false);
                this.comecar(q);
            }
        };
    }

    @Override
    public String id() {
        return "musica";
    }

    @Override
    public int fundo() {
        return -15856882;
    }

    @Override
    public void fechou() {
        this.campo.foco(false);
        this.fracTempo = -1.0f;
    }

    @Override
    public boolean digitando() {
        return this.atual() == Pag.BUSCA && this.campo.foco() && !this.trocando();
    }

    private Pag atual() {
        Pag p = this.pilha.peek();
        return p == null ? Pag.BIBLIOTECA : p;
    }

    private void ir(Pag p, int dir) {
        if (this.atual() == p) {
            return;
        }
        this.saindo = this.atual();
        this.pilha.push(p);
        if (p != Pag.BUSCA) {
            this.campo.foco(false);
        }
        if (p == Pag.TOCANDO) {
            this.rolToc.topo();
        }
        this.deslizar(dir);
    }

    private void voltarPag() {
        Pag velha;
        if (this.pilha.size() <= 1) {
            return;
        }
        this.saindo = velha = this.pilha.pop();
        this.campo.foco(false);
        this.deslizar(velha == Pag.TOCANDO ? -2 : -1);
    }

    public void abrirTocando() {
        if (this.atual() != Pag.TOCANDO) {
            this.ir(Pag.TOCANDO, 2);
        }
    }

    @Override
    protected Runnable paginaDeTras() {
        if (this.pilha.size() <= 1 || this.atual() == Pag.BUSCA && this.campo.foco() && !this.campo.texto().isBlank()) {
            return null;
        }
        Iterator<Pag> it = this.pilha.iterator();
        it.next();
        Pag de = it.next();
        return () -> this.pagina(de);
    }

    @Override
    protected boolean paginaDeBaixo() {
        return this.atual() == Pag.TOCANDO;
    }

    @Override
    public boolean voltar() {
        if (this.atual() == Pag.BUSCA && this.campo.foco() && !this.campo.texto().isBlank()) {
            this.campo.foco(false);
            return true;
        }
        if (this.pilha.size() > 1) {
            this.voltarPag();
            return true;
        }
        return false;
    }

    @Nullable
    private static MediaItem tocandoAgora() {
        PhoneRuntime pr = PhoneRuntime.get();
        if (!pr.program().hasMedia()) {
            return null;
        }
        int i = pr.program().index();
        return i >= 0 && i < pr.items().size() ? pr.items().get(i) : null;
    }

    private void tocarLista(List<Faixa> l, int i, boolean aleatorio, String de) {
        if (l.isEmpty()) {
            return;
        }
        ArrayList<MediaItem> itens = new ArrayList<MediaItem>();
        for (Faixa f : l) {
            itens.add(f.item());
            Midia.lembrarCanal(f.item().url(), f.artista());
        }
        PhoneRuntime pr = PhoneRuntime.get();
        pr.setPocket(true);
        pr.playList(itens, aleatorio ? -1 : i, aleatorio);
        MediaLibrary.recordTrack((MediaItem)itens.get(Math.max(0, Math.min(i, itens.size() - 1))));
        this.tocandoDe = de;
        this.miniFechado = -1;
        this.ir(Pag.TOCANDO, 2);
    }

    private void tocarUma(Faixa f, String de) {
        String bloq = Midia.bloqueio(f.item().url(), this.tablet());
        if (bloq != null) {
            this.avisoErro(bloq);
            return;
        }
        Midia.lembrarCanal(f.item().url(), f.artista());
        PhoneRuntime pr = PhoneRuntime.get();
        pr.setPocket(true);
        pr.addNext(f.item(), true);
        MediaLibrary.recordTrack(f.item());
        this.tocandoDe = de;
        this.miniFechado = -1;
        this.ir(Pag.TOCANDO, 2);
    }

    private void curtir(MediaItem it) {
        boolean agora = MediaLibrary.toggleFavorite(it);
        if (agora) {
            this.aviso(Glifo.CORACAO, -51361, Glifo.CHECK, -13577896);
        } else {
            this.aviso(Glifo.CORACAO, -7434605, Glifo.FECHAR, -7434605);
        }
    }

    private static String quantas(int n) {
        return n == 1 ? Musica.txt("cinebloco.peraos.mu.uma_musica", new Object[0]) : Musica.txt("cinebloco.peraos.mu.n_musicas", n);
    }

    private static List<Faixa> faixas(List<MediaLibrary.Entry> l, MediaLibrary.Kind kind, int max) {
        ArrayList<Faixa> out = new ArrayList<Faixa>();
        for (MediaLibrary.Entry e : l) {
            if (e.kind != kind) continue;
            String c = Midia.canal(e.url);
            out.add(new Faixa(e.toItem(), c.isEmpty() ? e.subtitle : c));
            if (out.size() < max) continue;
            break;
        }
        return out;
    }

    private void abrirCurtidas() {
        this.plCurtidas = true;
        this.plUrl = null;
        this.plTitulo = Musica.txt("cinebloco.peraos.mu.curtidas", new Object[0]);
        this.plCapa = "";
        this.plErro = null;
        this.rolPl.topo();
        this.ir(Pag.PLAYLIST, 1);
    }

    private void abrirPlaylist(String url, String titulo, String sub, String capa) {
        this.plCurtidas = false;
        this.plUrl = url;
        this.plTitulo = titulo;
        this.plSub = sub;
        this.plCapa = capa;
        this.plErro = null;
        List<MediaItem> lida = LIDAS.get(url);
        if (lida != null) {
            this.plFaixas = Musica.paraFaixas(lida);
            this.plLendo = null;
        } else {
            this.plFaixas = null;
            this.plLendo = MediaImporter.load(url);
        }
        this.rolPl.topo();
        this.ir(Pag.PLAYLIST, 1);
    }

    private static List<Faixa> paraFaixas(List<MediaItem> l) {
        ArrayList<Faixa> out = new ArrayList<Faixa>();
        for (MediaItem it : l) {
            out.add(new Faixa(it, Midia.canal(it.url())));
        }
        return out;
    }

    @Override
    public void tick() {
        String q;
        ArrayList<MediaItem> l;
        if (this.plLendo != null && this.plLendo.isDone()) {
            try {
                ImportResult r = this.plLendo.join();
                l = new ArrayList<MediaItem>(r.items());
                if (this.plUrl != null) {
                    LIDAS.put(this.plUrl, l);
                    MediaLibrary.recordCollection(this.plUrl, r);
                    if (this.plTitulo.isBlank()) {
                        this.plTitulo = r.title();
                    }
                    if (this.plCapa.isBlank()) {
                        this.plCapa = r.thumb();
                    }
                }
                this.plFaixas = Musica.paraFaixas(l);
                if (l.isEmpty()) {
                    this.plErro = Musica.txt("cinebloco.gui.tape.nothing", new Object[0]);
                }
            }
            catch (Exception e) {
                Throwable c = e.getCause() != null ? e.getCause() : e;
                this.plErro = c.getMessage() == null ? c.toString() : c.getMessage();
                this.plFaixas = List.of();
            }
            this.plLendo = null;
        }
        if (!(q = this.campo.texto().strip()).equals(this.digitado)) {
            this.digitado = q;
            this.digitadoEm = Util.m_137550_();
        }
        if (this.atual() == Pag.BUSCA && !q.isEmpty() && Util.m_137550_() - this.digitadoEm >= 600L) {
            this.comecar(q);
        }
        if (this.buscando != null && this.buscando.isDone()) {
            try {
                l = new ArrayList();
                for (YtDlp.SearchHit h : this.buscando.join()) {
                    Midia.lembrarCanal(h.url(), h.channel());
                    l.add((MediaItem)((Object)new Faixa(new MediaItem(h.url(), h.title(), h.durationMs(), YtDlp.knownThumb(h.url()), MusicSource.YOUTUBE.id), h.channel())));
                }
                this.achados = l;
            }
            catch (Exception e) {
                this.achados = List.of();
                this.erroBusca = Musica.txt("cinebloco.peraos.pt.erro_busca", new Object[0]);
            }
            this.buscando = null;
        }
    }

    private void comecar(String q) {
        if (Midia.pareceLink(q)) {
            boolean importa;
            String url = Midia.normalizarLink(q);
            UrlPolicy.Check c = ClientPolicy.check(url);
            MusicSource src = MusicSource.detect(url);
            boolean bl = importa = src == MusicSource.SPOTIFY || src == MusicSource.APPLE || src == MusicSource.DEEZER;
            if (!importa && !c.status().usable() && c.status() != UrlPolicy.Status.NOT_ALLOWED) {
                this.erroBusca = ClientPolicy.erro(c.status(), this.tablet() ? "tablet" : "fone");
                return;
            }
            this.campo.texto("");
            this.abrirPlaylist(url, "", "", "");
            return;
        }
        if (q.length() < 2 || q.equalsIgnoreCase(this.buscaDe)) {
            return;
        }
        this.buscaDe = q;
        this.achados = null;
        this.erroBusca = null;
        this.buscando = YtDlp.search(q, 20);
        this.rolBusca.topo();
    }

    @Override
    protected void quadro(float pt) {
        Pag p = this.atual();
        Pag s = this.saindo;
        if (!this.trocando()) {
            this.saindo = null;
        }
        this.paginas(s == null || s == p ? null : () -> this.pagina(s), () -> this.pagina(p));
    }

    private void pagina(Pag p) {
        switch (p) {
            case BIBLIOTECA: {
                this.biblioteca();
                break;
            }
            case PLAYLIST: {
                this.playlist();
                break;
            }
            case TOCANDO: {
                this.tocando();
                break;
            }
            case BUSCA: {
                this.busca();
            }
        }
    }

    private void capa(MediaItem it, int x, int y, int d, int r, int fundo) {
        this.capa(it, x, y, d, r, fundo, fundo);
    }

    private void capa(MediaItem it, int x, int y, int d, int r, int cima, int baixo) {
        this.capas().desenhar(this.t, Capas.de(it), x, y, d, d, -14606047, Glifo.MUSICA);
        this.t.cantos(x, y, d, d, r, cima, baixo);
    }

    private void linhaMusica(Faixa f, int x, int y, int w, int fundo, Runnable tocar) {
        MediaItem cur;
        boolean essa;
        if (fundo != -15856882 && this.atual() == Pag.TOCANDO) {
            fundo = Tela.corDaFaixa(0, this.telaH, fundo, -15856882, 7, y + 13);
        }
        boolean bl = essa = (cur = Musica.tocandoAgora()) != null && cur.url().equals(f.item().url());
        if (this.apertado(x - 2, y, w + 4, 26)) {
            this.t.arred(x - 2, y, w + 4, 26, 4, 0x17FFFFFF);
        }
        this.capa(f.item(), x, y + 2, 22, 2, fundo);
        String dur = f.item().hintMs() > 0L ? Midia.tempo(f.item().hintMs()) : "";
        int dw = (int)Math.ceil(this.t.largura(dur, 0.6666667f));
        int tw = w - 28 - dw - 6;
        this.t.texto(this.t.cabe(Midia.titulo(f.item()), tw, 0.6666667f), x + 27, y + 5, essa ? -41054 : -1, 0.6666667f);
        this.t.texto(this.t.cabe(Midia.subtitulo(f.item(), f.artista()), tw, 0.6666667f), x + 27, y + 14, -5592406, 0.6666667f);
        if (essa && PhoneRuntime.get().playing()) {
            this.barrinhasTocando(x + w - 6, y + 9, -41054);
        } else {
            this.t.texto(dur, x + w - dw, y + 9, -5592406, 0.6666667f);
        }
        this.zona(x - 2, y, w + 4, 26, tocar);
    }

    private boolean temMini() {
        PhoneRuntime pr = PhoneRuntime.get();
        if (Musica.tocandoAgora() == null) {
            return false;
        }
        if (pr.playing()) {
            this.miniFechado = -1;
        }
        return this.miniFechado != pr.program().serial();
    }

    private void mini(int y) {
        PhoneRuntime pr = PhoneRuntime.get();
        MediaItem cur = Musica.tocandoAgora();
        if (cur == null) {
            return;
        }
        this.t.ret(0, y, this.W, 28, -14606047);
        this.t.ret(0, y, this.W, 1, -13751762);
        long dur = pr.durationMs();
        long pos = Math.max(0L, pr.positionMs(ClientClock.serverNow()));
        if (dur > 0L) {
            this.t.ret(0, y, Math.round((float)this.W * Mth.m_14036_((float)((float)pos / (float)dur), (float)0.0f, (float)1.0f)), 1, -41054);
        }
        this.capa(cur, 5, y + 4, 20, 2, -14606047);
        int tw = this.W - 31 - 46;
        this.t.texto(this.t.cabe(Midia.titulo(cur), tw, 0.6666667f), 31.0f, y + 7, -1, 0.6666667f);
        this.t.texto(this.t.cabe(Midia.subtitulo(cur, Midia.canal(cur.url())), tw, 0.6666667f), 31.0f, y + 15, -5592406, 0.6666667f);
        boolean fav = MediaLibrary.isFavorite(cur.url());
        Glifo.CORACAO.desenhar(this.t, this.W - 40, y + 10, fav ? -41054 : -2130706433);
        if (pr.status() == ScreenRuntime.Status.LOADING && pr.playing()) {
            this.t.carregando(this.W - 23, y + 14, -1);
        } else {
            (pr.playing() ? Glifo.PAUSA : Glifo.PLAY).desenhar(this.t, this.W - 27, y + 10, -1);
        }
        Glifo.PROXIMO.desenhar(this.t, this.W - 14, y + 10, pr.program().index() < pr.items().size() - 1 ? -1 : 0x59FFFFFF);
        if (this.apertado(0, y, this.W - 46, 28)) {
            this.t.ret(0, y + 1, this.W - 46, 27, 0x17FFFFFF);
        }
        this.zona(0, y, this.W - 46, 28, () -> this.ir(Pag.TOCANDO, 2));
        this.zona(this.W - 46, y, 14, 28, () -> this.curtir(cur));
        this.zona(this.W - 32, y, 16, 28, () -> pr.control(ControlAction.TOGGLE, 0L));
        this.zona(this.W - 16, y, 16, 28, () -> pr.control(ControlAction.NEXT, 0L));
    }

    private void biblioteca() {
        this.t.ret(0, 0, this.W, this.telaH, -15856882);
        this.t.texto(Musica.txt("cinebloco.peraos.app.musica", new Object[0]), 8.0f, this.Y0 + 5, -1, 1.0f);
        Glifo.BUSCA.desenhar(this.t, this.W - 17, this.Y0 + 4, -1);
        this.zona(this.W - 26, this.Y0, 26, 19, () -> {
            this.campo.foco(true);
            this.ir(Pag.BUSCA, 1);
        });
        boolean mini = this.temMini();
        int ly0 = this.Y0 + 20;
        int ly1 = this.Y0 + this.H - (mini ? 28 : 0);
        List<MediaLibrary.Entry> hist = MediaLibrary.history();
        int curtidas = MediaLibrary.favorites().size();
        ArrayList<MediaLibrary.Entry> pls = new ArrayList<MediaLibrary.Entry>();
        for (MediaLibrary.Entry e : hist) {
            if (e.kind == MediaLibrary.Kind.COLLECTION) {
                pls.add(e);
            }
            if (pls.size() < 12) continue;
            break;
        }
        List<Faixa> recentes = Musica.faixas(hist, MediaLibrary.Kind.TRACK, 30);
        if (this.tablet()) {
            int y;
            int lw = 148;
            this.t.recortar(0, ly0, lw + 8, ly1 - ly0);
            this.cortarZonas(0, ly0, lw + 8, ly1 - ly0);
            float sc = this.rolBib.pos(this.maxBib);
            int y0 = y = Math.round((float)(ly0 + 2) - sc);
            y += this.curtidasCartao(6, y, lw - 6, curtidas) + 8;
            y += this.playlistsGrade(pls, 6, y) + 4;
            this.maxBib = Math.max(0, y - y0 - (ly1 - ly0));
            this.soltarZonas();
            this.t.soltar();
            this.area(0, ly0, lw + 8, ly1 - ly0, this.rolBib, false);
            int rx = 160;
            int rw = this.W - rx - 6;
            this.t.texto(Musica.txt("cinebloco.peraos.mu.recentes", new Object[0]), rx + 2, ly0 + 2, -5592406, 0.6666667f);
            int ry0 = ly0 + 11;
            this.t.recortar(rx - 3, ry0, rw + 6, ly1 - ry0);
            this.cortarZonas(rx - 3, ry0, rw + 6, ly1 - ry0);
            float sc2 = this.rolBibDir.pos(Math.max(0, recentes.size() * 26 + 4 - (ly1 - ry0)));
            for (int i = 0; i < recentes.size(); ++i) {
                int yy = Math.round((float)(ry0 + i * 26) - sc2);
                if (yy + 26 < ry0 || yy > ly1) continue;
                Faixa f = recentes.get(i);
                this.linhaMusica(f, rx, yy, rw, -15856882, () -> this.tocarUma(f, Musica.txt("cinebloco.peraos.mu.recentes_de", new Object[0])));
            }
            this.soltarZonas();
            this.t.soltar();
            this.area(rx - 3, ry0, rw + 6, ly1 - ry0, this.rolBibDir, false);
        } else {
            int y;
            this.t.recortar(0, ly0, this.W, ly1 - ly0);
            this.cortarZonas(0, ly0, this.W, ly1 - ly0);
            float sc = this.rolBib.pos(this.maxBib);
            int y0 = y = Math.round((float)(ly0 + 2) - sc);
            y += this.curtidasCartao(6, y, this.W - 12, curtidas) + 8;
            y += this.playlistsGrade(pls, 6, y);
            if (!recentes.isEmpty()) {
                this.t.texto(Musica.txt("cinebloco.peraos.mu.recentes", new Object[0]), 8.0f, y, -5592406, 0.6666667f);
                y += 9;
                for (Faixa f : recentes) {
                    if (y + 26 >= ly0 && y <= ly1) {
                        this.linhaMusica(f, 6, y, this.W - 12, -15856882, () -> this.tocarUma(f, Musica.txt("cinebloco.peraos.mu.recentes_de", new Object[0])));
                    }
                    y += 26;
                }
            } else if (pls.isEmpty()) {
                List<String> ls = this.t.quebrar(Musica.txt("cinebloco.peraos.mu.vazio", new Object[0]), this.W - 24, 0.6666667f, 4);
                for (String l : ls) {
                    this.t.texto(l, ((float)this.W - this.t.largura(l, 0.6666667f)) / 2.0f, y + 10, -5592406, 0.6666667f);
                    y += 8;
                }
                y += 14;
            }
            this.maxBib = Math.max(0, y + 4 - y0 - (ly1 - ly0));
            this.soltarZonas();
            this.t.soltar();
            this.area(0, ly0, this.W, ly1 - ly0, this.rolBib, false);
        }
        if (mini) {
            this.mini(this.Y0 + this.H - 28);
        }
    }

    private int curtidasCartao(int x, int y, int w, int n) {
        boolean ap = this.apertado(x, y, w, 34);
        this.t.arred(x, y, w, 34, 6, ap ? 0x22FFFFFF : 0x12FFFFFF);
        this.t.arred(x + 4, y + 4, 26, 26, 5, -41054);
        Glifo.CORACAO.desenhar(this.t, (float)(x + 4) + 8.666667f, (float)(y + 4) + 8.666667f, -1);
        this.t.texto(Musica.txt("cinebloco.peraos.mu.curtidas", new Object[0]), x + 36, y + 9, -1, 1.0f);
        this.t.texto(Musica.quantas(n), x + 36, y + 20, -5592406, 0.6666667f);
        this.zona(x, y, w, 34, this::abrirCurtidas);
        return 34;
    }

    private int playlistsGrade(List<MediaLibrary.Entry> pls, int x, int y) {
        if (pls.isEmpty()) {
            return 0;
        }
        this.t.texto(Musica.txt("cinebloco.peraos.mu.playlists", new Object[0]), x + 2, y, -5592406, 0.6666667f);
        y += 9;
        for (int i = 0; i < pls.size(); ++i) {
            MediaLibrary.Entry e = pls.get(i);
            int tx = x + i % 2 * 72;
            int ty = y + i / 2 * 92;
            this.capas().desenhar(this.t, e.thumb, tx, ty, 66, 66, -14606047, Glifo.FILA);
            this.t.cantos(tx, ty, 66, 66, 4, -15856882);
            String nome = e.title.isBlank() ? e.url : e.title;
            String sub = (String)(e.count > 0 ? Musica.quantas(e.count) + " \u00b7 " : "") + e.musicSource().label;
            this.t.texto(this.t.cabe(nome, 66.0f, 0.6666667f), tx, ty + 69, -1, 0.6666667f);
            this.t.texto(this.t.cabe(sub, 66.0f, 0.6666667f), tx, ty + 77, -5592406, 0.6666667f);
            if (this.apertado(tx - 2, ty - 2, 70, 88)) {
                this.t.arred(tx - 2, ty - 2, 70, 88, 5, 0x17FFFFFF);
            }
            this.zona(tx - 2, ty - 2, 70, 88, () -> this.abrirPlaylist(e.url, nome, sub, e.thumb));
        }
        return 9 + (pls.size() + 1) / 2 * 92;
    }

    @Nullable
    private List<Faixa> faixasDaPlaylist() {
        if (this.plCurtidas) {
            return Musica.faixas(MediaLibrary.favorites(), MediaLibrary.Kind.TRACK, 500);
        }
        return this.plFaixas;
    }

    private void playlist() {
        List<Faixa> l = this.faixasDaPlaylist();
        int cor = this.plCurtidas ? -41054 : (this.plCapa.isBlank() ? 0 : this.capas().cor(this.plCapa));
        int tint = cor != 0 ? cor | 0xFF000000 : -10850676;
        int topo = this.Y0 + 98;
        this.t.faixas(0, 0, this.W, topo, Tela.mistura(-15856882, tint, 0.45f), Tela.mistura(-15856882, tint, 0.12f), 4);
        this.t.ret(0, topo - 1, this.W, 1, 0x14FFFFFF);
        this.t.ret(0, topo, this.W, this.telaH - topo, -15856882);
        Glifo.VOLTAR.desenhar(this.t, 5.0f, this.Y0 + 5, -1);
        this.zona(0, this.Y0, 17, 20, this::voltarPag);
        int fc = Tela.mistura(-15856882, tint, 0.45f);
        int fb = Tela.mistura(-15856882, tint, 0.12f);
        if (this.plCurtidas) {
            this.t.arred(8, this.Y0 + 20, 56, 56, 6, -41054);
            Glifo.CORACAO.desenhar(this.t, 22.5f, (float)(this.Y0 + 20 + 28) - 13.5f, 3.0f, -1);
        } else {
            this.capas().desenhar(this.t, this.plCapa, 8, this.Y0 + 20, 56, 56, -14606047, Glifo.FILA);
            this.t.cantos(8, this.Y0 + 20, 56, 56, 4, Tela.corDaFaixa(0, topo, fc, fb, 4, this.Y0 + 20), Tela.corDaFaixa(0, topo, fc, fb, 4, this.Y0 + 75));
        }
        int tx = 70;
        int tw = this.W - tx - 8;
        List<String> ls = this.t.quebrar(this.plTitulo.isBlank() ? Musica.txt("cinebloco.phone.pick_wait", new Object[0]) : this.plTitulo, tw, 1.0f, 2);
        for (int j = 0; j < ls.size(); ++j) {
            this.t.texto(ls.get(j), tx, this.Y0 + 22 + j * 10, -1, 1.0f);
        }
        String sub = this.plCurtidas ? Musica.quantas(l == null ? 0 : l.size()) : (!this.plSub.isBlank() ? this.plSub : (l == null ? "" : Musica.quantas(l.size())));
        this.t.texto(this.t.cabe(sub, tw, 0.6666667f), tx, this.Y0 + 24 + ls.size() * 10, -5592406, 0.6666667f);
        boolean tem = l != null && !l.isEmpty();
        int px = 8;
        px += this.botaoTocar(px, this.Y0 + 80, tem, () -> this.tocarLista(l, 0, false, this.plTitulo)) + 4;
        this.pilula(px, this.Y0 + 80, Glifo.ALEATORIO, Musica.txt("cinebloco.peraos.mu.aleatorio", new Object[0]), false, tem, () -> this.tocarLista(l, -1, true, this.plTitulo));
        int ly0 = topo + 2;
        int ly1 = this.Y0 + this.H;
        if (l == null) {
            this.t.carregando(this.W / 2, ly0 + 24, -5592406);
            return;
        }
        if (l.isEmpty()) {
            String m = this.plErro != null ? this.plErro : Musica.txt(this.plCurtidas ? "cinebloco.peraos.mu.vazio_curtidas" : "cinebloco.gui.tape.nothing", new Object[0]);
            List<String> ms = this.t.quebrar(m, this.W - 24, 0.6666667f, 4);
            for (int i = 0; i < ms.size(); ++i) {
                this.t.texto(ms.get(i), ((float)this.W - this.t.largura(ms.get(i), 0.6666667f)) / 2.0f, ly0 + 14 + i * 8, this.plErro != null ? -38037 : -5592406, 0.6666667f);
            }
            return;
        }
        int cols = this.tablet() ? 2 : 1;
        int cw = (this.W - 12 - (cols - 1) * 8) / cols;
        int n = (l.size() + cols - 1) / cols;
        this.t.recortar(0, ly0, this.W, ly1 - ly0);
        this.cortarZonas(0, ly0, this.W, ly1 - ly0);
        float sc = this.rolPl.pos(Math.max(0, n * 26 + 4 - (ly1 - ly0)));
        for (int i = 0; i < l.size(); ++i) {
            int x = 6 + i % cols * (cw + 8);
            int y = Math.round((float)(ly0 + i / cols * 26) - sc);
            if (y + 26 < ly0 || y > ly1) continue;
            int fi = i;
            this.linhaMusica(l.get(i), x, y, cw, -15856882, () -> this.tocarLista(l, fi, false, this.plTitulo));
        }
        this.soltarZonas();
        this.t.soltar();
        this.area(0, ly0, this.W, ly1 - ly0, this.rolPl, false);
    }

    private int botaoTocar(int x, int y, boolean pode, Runnable acao) {
        boolean ap;
        String s = Musica.txt("cinebloco.peraos.mu.tocar", new Object[0]);
        int w = (int)Math.ceil(this.t.largura(s, 0.6666667f)) + 22;
        boolean bl = ap = pode && this.apertado(x, y, w, 14);
        int cor = pode ? (ap ? Tela.mistura(-41054, -1, 0.2f) : -41054) : Tela.mistura(-41054, 0, 0.5f);
        this.t.arred(x, y, w, 14, 6, cor);
        Glifo.PLAY.desenhar(this.t, x + 4, y + 3, pode ? -1 : -2130706433);
        this.t.texto(s, x + 16, y + 5, pode ? -1 : -2130706433, 0.6666667f);
        if (pode) {
            this.zona(x, y - 1, w, 16, acao);
        }
        return w;
    }

    private void tocando() {
        PhoneRuntime pr = PhoneRuntime.get();
        MediaItem cur = Musica.tocandoAgora();
        String capa = cur == null ? "" : Capas.de(cur);
        int cor = capa.isEmpty() ? 0 : this.capas().cor(capa);
        int tint = cor != 0 ? cor | 0xFF000000 : -41054;
        int fc = Tela.mistura(-15856882, tint, 0.5f);
        this.t.faixas(0, 0, this.W, this.telaH, fc, -15856882, 7);
        Glifo.BAIXO.desenhar(this.t, 5.0f, this.Y0 + 4, -1);
        this.zona(0, this.Y0, 20, 16, this::voltarPag);
        String de = this.tocandoDe.isBlank() ? Musica.txt("cinebloco.peraos.mu.tocando", new Object[0]) : Musica.txt("cinebloco.peraos.mu.tocando_de", this.tocandoDe);
        de = this.t.cabe(de.toUpperCase(Locale.ROOT), this.W - 44, 0.6666667f);
        this.t.texto(de, ((float)this.W - this.t.largura(de, 0.6666667f)) / 2.0f, this.Y0 + 6, -5592406, 0.6666667f);
        if (cur == null) {
            this.vazio(this.Y0 + 20, this.Y0 + this.H, Musica.txt("cinebloco.peraos.pt.nada_tocando", new Object[0]), Glifo.MUSICA);
            return;
        }
        if (this.tablet()) {
            int d = 128;
            int cx = 18;
            int cy = this.Y0 + 18;
            this.capa(cur, cx, cy, d, 6, Tela.corDaFaixa(0, this.telaH, fc, -15856882, 7, cy), Tela.corDaFaixa(0, this.telaH, fc, -15856882, 7, cy + d - 1));
            int tx = 166;
            int tw = this.W - tx - 10;
            int y = this.controles(pr, cur, tx, this.Y0 + 24, tw);
            this.t.texto(Musica.txt("cinebloco.peraos.pt.a_seguir", new Object[0]), tx, y + 4, -5592406, 0.6666667f);
            int ly0 = y + 13;
            int ly1 = this.Y0 + this.H;
            this.t.recortar(tx - 3, ly0, tw + 6, ly1 - ly0);
            this.cortarZonas(tx - 3, ly0, tw + 6, ly1 - ly0);
            float sc = this.rolToc.pos(this.maxToc);
            int alt = this.aSeguir(pr, tx, Math.round((float)ly0 - sc), tw, ly0, ly1, fc);
            this.maxToc = Math.max(0, alt + 4 - (ly1 - ly0));
            this.soltarZonas();
            this.t.soltar();
            this.area(tx - 3, ly0, tw + 6, ly1 - ly0, this.rolToc, false);
        } else {
            int ly0 = this.Y0 + 16;
            int ly1 = this.Y0 + this.H;
            this.t.recortar(0, ly0, this.W, ly1 - ly0);
            this.cortarZonas(0, ly0, this.W, ly1 - ly0);
            float sc = this.rolToc.pos(this.maxToc);
            int y0 = Math.round((float)(ly0 + 2) - sc);
            int d = 118;
            this.capa(cur, (this.W - d) / 2, y0, d, 6, Tela.corDaFaixa(0, this.telaH, fc, -15856882, 7, y0), Tela.corDaFaixa(0, this.telaH, fc, -15856882, 7, y0 + d - 1));
            int y = this.controles(pr, cur, 8, y0 + d + 8, this.W - 16);
            this.t.ret(0, y + 2, this.W, 1, -13751762);
            this.t.texto(Musica.txt("cinebloco.peraos.pt.a_seguir", new Object[0]), 8.0f, y + 7, -5592406, 0.6666667f);
            y += 16;
            y += this.aSeguir(pr, 6, y, this.W - 12, ly0, ly1, fc);
            this.maxToc = Math.max(0, y + 4 - y0 - (ly1 - ly0));
            this.soltarZonas();
            this.t.soltar();
            this.area(0, ly0, this.W, ly1 - ly0, this.rolToc, false);
        }
    }

    private int controles(final PhoneRuntime pr, MediaItem cur, final int tx, int y, final int tw) {
        this.t.texto(this.t.cabe(Midia.titulo(cur), tw - 14, 1.0f), tx, y, -1, 1.0f);
        this.t.texto(this.t.cabe(Midia.subtitulo(cur, Midia.canal(cur.url())), tw - 14, 0.6666667f), tx, y + 11, -5592406, 0.6666667f);
        boolean fav = MediaLibrary.isFavorite(cur.url());
        Glifo.CORACAO.desenhar(this.t, tx + tw - 9, y + 3, fav ? -41054 : -2130706433);
        this.zona(tx + tw - 13, y - 2, 16, 16, () -> this.curtir(cur));
        final long dur = pr.durationMs();
        long pos = Math.max(0L, pr.positionMs(ClientClock.serverNow()));
        int by = y + 25;
        float frac = this.fracTempo >= 0.0f ? this.fracTempo : (dur > 0L ? Mth.m_14036_((float)((float)pos / (float)dur), (float)0.0f, (float)1.0f) : 0.0f);
        this.barrinha(tx, by, tw, frac, -1, dur > 0L);
        long mostra = this.fracTempo >= 0.0f ? (long)(this.fracTempo * (float)dur) : pos;
        String esq = dur <= 0L ? "" : Midia.tempo(mostra);
        String dir = dur > 0L ? "-" + Midia.tempo(Math.max(0L, dur - mostra)) : "";
        this.t.texto(esq, tx, by + 5, -5592406, 0.6666667f);
        this.t.texto(dir, (float)(tx + tw) - this.t.largura(dir, 0.6666667f), by + 5, -5592406, 0.6666667f);
        if (dur > 0L) {
            this.barra(tx - 2, by - 5, tw + 4, 12, new AppComum.Arraste(){

                @Override
                public void mover(int x, int yy) {
                    Musica.this.fracTempo = Mth.m_14036_((float)((float)(x - tx) / (float)tw), (float)0.0f, (float)1.0f);
                }

                @Override
                public void soltar(int x, int yy) {
                    pr.control(ControlAction.SEEK, (long)(Musica.this.fracTempo * (float)dur));
                    Musica.this.fracTempo = -1.0f;
                }
            });
        }
        int cy = by + 28;
        int mid = tx + tw / 2;
        boolean aleat = pr.program().shuffle();
        RepeatMode rep = pr.program().repeat();
        Glifo.ALEATORIO.desenhar(this.t, tx, cy - 4, aleat ? -41054 : -1711276033);
        this.zona(tx - 3, cy - 8, 15, 16, () -> pr.control(ControlAction.SHUFFLE, 0L));
        Glifo.ANTERIOR.desenhar(this.t, mid - 32, cy - 4, -1);
        this.zona(mid - 38, cy - 10, 22, 20, () -> pr.control(ControlAction.PREV, 0L));
        boolean ap = this.apertado(mid - 14, cy - 14, 28, 28);
        this.t.arred(mid - 14 - (ap ? 1 : 0), cy - 14 - (ap ? 1 : 0), 28 + (ap ? 2 : 0), 28 + (ap ? 2 : 0), 14, -1);
        if (pr.status() == ScreenRuntime.Status.LOADING && pr.playing()) {
            this.t.carregando(mid, cy, -15790321);
        } else {
            (pr.playing() ? Glifo.PAUSA : Glifo.PLAY).desenhar(this.t, (float)(mid - 9), (float)(cy - 9), 2.0f, -15790321);
        }
        this.zona(mid - 15, cy - 15, 30, 30, () -> pr.control(ControlAction.TOGGLE, 0L));
        boolean temProx = pr.program().index() < pr.items().size() - 1 || aleat || rep == RepeatMode.TODOS;
        Glifo.PROXIMO.desenhar(this.t, mid + 23, cy - 4, temProx ? -1 : 0x59FFFFFF);
        if (temProx) {
            this.zona(mid + 17, cy - 10, 22, 20, () -> pr.control(ControlAction.NEXT, 0L));
        }
        Glifo.REPETIR.desenhar(this.t, tx + tw - 9, cy - 4, rep != RepeatMode.NENHUM ? -41054 : -1711276033);
        if (rep == RepeatMode.UM) {
            this.t.texto("1", tx + tw - 2, cy - 7, -41054, 0.6666667f);
        }
        this.zona(tx + tw - 12, cy - 8, 15, 16, () -> pr.control(ControlAction.REPEAT, 0L));
        int vy = cy + 24;
        boolean mudo = pr.isMuted();
        (mudo ? Glifo.MUDO : Glifo.VOLUME).desenhar(this.t, tx, vy, -5592406);
        this.zona(tx - 3, vy - 3, 15, 15, () -> pr.control(ControlAction.MUTE, 0L));
        int vx = tx + 14;
        int vw = tw - 16;
        float vf = mudo ? 0.0f : pr.volume();
        this.t.ret(vx, vy + 4, vw, 1, 0x40FFFFFF);
        this.t.ret(vx, vy + 4, Math.round((float)vw * vf), 1, -1);
        this.t.arred(vx + Math.round((float)vw * vf) - 2, vy + 2, 5, 5, 2, -1);
        this.barra(vx - 4, vy - 3, vw + 8, 15, (x, yy) -> pr.control(ControlAction.VOLUME, Math.round(Mth.m_14036_((float)((float)(x - vx) / (float)vw), (float)0.0f, (float)1.0f) * 100.0f)));
        int py = vy + 15;
        this.pilula(tx, py, Glifo.TRANSMITIR, Musica.txt("cinebloco.peraos.pt.transmitir", new Object[0]), false, true, () -> {
            long inicio = Math.max(1L, pr.positionMs(ClientClock.serverNow()));
            this.abrirOutro("transmitir", a -> {
                if (a instanceof Transmitir) {
                    Transmitir tr = (Transmitir)a;
                    tr.transmitirDeFora(cur, Midia.canal(cur.url()), inicio);
                }
            });
        });
        return py + 18;
    }

    private int aSeguir(PhoneRuntime pr, int x, int y, int w, int ly0, int ly1, int fundo) {
        List<MediaItem> fila = pr.items();
        int idx = pr.program().index();
        int n = 0;
        for (int i = idx + 1; i < fila.size(); ++i) {
            MediaItem it = fila.get(i);
            int ry = y + n * 26;
            int fi = i;
            if (ry + 26 >= ly0 && ry <= ly1) {
                this.linhaMusica(new Faixa(it, Midia.canal(it.url())), x, ry, w, fundo, () -> {
                    if (fi < pr.items().size() && pr.items().get(fi).url().equals(it.url())) {
                        pr.control(ControlAction.JUMP, fi);
                        pr.control(ControlAction.PLAY, 0L);
                    }
                });
            }
            ++n;
        }
        if (n == 0) {
            this.t.texto(this.t.cabe(Musica.txt("cinebloco.peraos.mu.fim_da_fila", new Object[0]), w, 0.6666667f), x + 2, y + 4, -5592406, 0.6666667f);
            return 14;
        }
        return n * 26;
    }

    private void busca() {
        String de;
        List<Faixa> l;
        this.t.ret(0, 0, this.W, this.telaH, -15856882);
        Glifo.VOLTAR.desenhar(this.t, 5.0f, this.Y0 + 5, -1);
        this.zona(0, this.Y0, 17, 19, this::voltarPag);
        int fx = 18;
        int fw = this.W - 24;
        String q = this.campo.texto();
        this.t.arred(fx, this.Y0 + 3, fw, 13, 6, this.campo.foco() ? -14013910 : -14606047);
        this.campo.desenhar(this.t, fx + 7, this.Y0 + 3, fw - 7 - (q.isEmpty() ? 7 : 17), 13, Musica.txt("cinebloco.peraos.mu.pesquisar", new Object[0]), -1, -41054);
        this.zona(fx, this.Y0 + 2, fw, 15, () -> this.campo.tocar(this.t, this.toqueX));
        if (!q.isEmpty()) {
            this.t.xis(fx + fw - 11, this.Y0 + 7, 5, -5592406);
            this.zona(fx + fw - 16, this.Y0 + 2, 16, 15, () -> {
                this.campo.texto("");
                this.campo.foco(true);
            });
        }
        boolean mini = this.temMini();
        int ly0 = this.Y0 + 21;
        int ly1 = this.Y0 + this.H - (mini ? 28 : 0);
        String s = q.strip();
        if (this.erroBusca != null && !s.isEmpty()) {
            List<String> ls = this.t.quebrar(this.erroBusca, this.W - 16, 0.6666667f, 2);
            for (String l2 : ls) {
                this.t.texto(l2, 8.0f, ly0 + 2, -38037, 0.6666667f);
                ly0 += 8;
            }
            ly0 += 4;
        }
        if (s.isEmpty()) {
            l = Musica.faixas(MediaLibrary.history(), MediaLibrary.Kind.TRACK, 30);
            de = Musica.txt("cinebloco.peraos.mu.recentes_de", new Object[0]);
            if (l.isEmpty()) {
                this.vazio(ly0, ly1, Musica.txt("cinebloco.peraos.mu.vazio", new Object[0]), Glifo.MUSICA);
                if (mini) {
                    this.mini(this.Y0 + this.H - 28);
                }
                return;
            }
            this.t.texto(Musica.txt("cinebloco.peraos.mu.recentes", new Object[0]), 8.0f, ly0 + 2, -5592406, 0.6666667f);
            ly0 += 11;
        } else {
            l = s.equalsIgnoreCase(this.buscaDe) ? this.achados : null;
            de = Musica.txt("cinebloco.peraos.mu.busca", new Object[0]);
            if (l == null) {
                if (this.buscando != null || Midia.pareceLink(s)) {
                    this.t.carregando(this.W / 2, ly0 + 24, -5592406);
                }
                if (mini) {
                    this.mini(this.Y0 + this.H - 28);
                }
                return;
            }
            if (l.isEmpty()) {
                if (this.erroBusca == null) {
                    this.vazio(ly0, ly1, Musica.txt("cinebloco.gui.tape.search_none", s), Glifo.BUSCA);
                }
                if (mini) {
                    this.mini(this.Y0 + this.H - 28);
                }
                return;
            }
        }
        int cols = this.tablet() ? 2 : 1;
        int cw = (this.W - 12 - (cols - 1) * 8) / cols;
        int n = (l.size() + cols - 1) / cols;
        this.t.recortar(0, ly0, this.W, ly1 - ly0);
        this.cortarZonas(0, ly0, this.W, ly1 - ly0);
        float sc = this.rolBusca.pos(Math.max(0, n * 26 + 4 - (ly1 - ly0)));
        for (int i = 0; i < l.size(); ++i) {
            int x = 6 + i % cols * (cw + 8);
            int y = Math.round((float)(ly0 + i / cols * 26) - sc);
            if (y + 26 < ly0 || y > ly1) continue;
            Faixa f = l.get(i);
            this.linhaMusica(f, x, y, cw, -15856882, () -> this.tocarUma(f, de));
        }
        this.soltarZonas();
        this.t.soltar();
        this.area(0, ly0, this.W, ly1 - ly0, this.rolBusca, false);
        if (mini) {
            this.mini(this.Y0 + this.H - 28);
        }
    }

    @Override
    public boolean arrastou(int x, int y, float dx, float dy) {
        if (this.atual() == Pag.BUSCA && Math.abs(dy) > 0.0f && this.campo.foco() && !this.campo.texto().isBlank()) {
            this.campo.foco(false);
        }
        return super.arrastou(x, y, dx, dy);
    }

    @Override
    public boolean toque(int x, int y) {
        if (this.atual() == Pag.BUSCA && this.campo.foco() && (y < this.Y0 || y >= this.Y0 + 19 || x < 18)) {
            this.campo.foco(false);
        }
        return super.toque(x, y);
    }

    @Override
    public boolean tecla(int key, int scan, int mods) {
        if (this.atual() == Pag.BUSCA && this.campo.foco()) {
            return this.campo.tecla(key, mods);
        }
        if (this.atual() == Pag.TOCANDO) {
            PhoneRuntime pr = PhoneRuntime.get();
            switch (key) {
                case 32: {
                    pr.control(ControlAction.TOGGLE, 0L);
                    break;
                }
                case 263: {
                    pr.control(ControlAction.SKIP, -5000L);
                    break;
                }
                case 262: {
                    pr.control(ControlAction.SKIP, 5000L);
                    break;
                }
                case 265: {
                    pr.control(ControlAction.VOLUME, Math.round(Mth.m_14036_((float)(pr.volume() + 0.05f), (float)0.0f, (float)1.0f) * 100.0f));
                    break;
                }
                case 264: {
                    pr.control(ControlAction.VOLUME, Math.round(Mth.m_14036_((float)(pr.volume() - 0.05f), (float)0.0f, (float)1.0f) * 100.0f));
                    break;
                }
                default: {
                    return false;
                }
            }
            return true;
        }
        return false;
    }

    @Override
    public boolean caractere(char c, int mods) {
        return this.atual() == Pag.BUSCA && this.campo.caractere(c);
    }

    private static enum Pag {
        BIBLIOTECA,
        PLAYLIST,
        TOCANDO,
        BUSCA;

    }

    private record Faixa(MediaItem item, String artista) {
    }
}

