/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  javax.annotation.Nullable
 *  net.minecraft.Util
 *  net.minecraft.client.Minecraft
 *  net.minecraft.client.gui.screens.Screen
 *  net.minecraft.network.chat.Component
 *  net.minecraft.resources.ResourceLocation
 *  net.minecraft.util.Mth
 */
package dev.cinebloco.client.perapod;

import dev.cinebloco.CineBloco;
import dev.cinebloco.client.ClientPolicy;
import dev.cinebloco.client.PlaylistUploader;
import dev.cinebloco.client.files.FilePicker;
import dev.cinebloco.client.files.FileUpload;
import dev.cinebloco.client.gui.player.TapeScreen;
import dev.cinebloco.client.library.MediaLibrary;
import dev.cinebloco.client.media.YtDlp;
import dev.cinebloco.client.media.imports.ImportResult;
import dev.cinebloco.client.media.imports.MediaImporter;
import dev.cinebloco.client.media.imports.MusicSource;
import dev.cinebloco.client.peraos.Campo;
import dev.cinebloco.client.peraos.Capas;
import dev.cinebloco.client.peraos.Glifo;
import dev.cinebloco.client.peraos.Midia;
import dev.cinebloco.client.peraos.Tela;
import dev.cinebloco.client.perapod.PodOS;
import dev.cinebloco.client.perapod.PodSom;
import dev.cinebloco.files.FileRef;
import dev.cinebloco.portable.Mp3State;
import dev.cinebloco.screen.MediaItem;
import dev.cinebloco.screen.MediaProgram;
import dev.cinebloco.security.UrlPolicy;
import java.io.Serializable;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.CompletableFuture;
import javax.annotation.Nullable;
import net.minecraft.Util;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;

final class PodAdicionar {
    private static final int W = Tela.Modelo.POD.w;
    private static final int H = Tela.Modelo.POD.h;
    private static final int TOPO = 12;
    private static final int LINHA = 12;
    private static final int BRANCO = -1;
    private static final int VERMELHO = -2603717;
    private static final int CAMPO_X = 5;
    private static final int CAMPO_Y = 17;
    private static final int CAMPO_W = W - 10;
    private static final int CAMPO_H = 13;
    private static final int CONTEUDO = 34;
    private static final int ACHADO = 20;
    private static final ResourceLocation[] PAINEIS = new ResourceLocation[]{CineBloco.id("textures/perapod/adicionar_link.png"), CineBloco.id("textures/perapod/adicionar_busca.png"), CineBloco.id("textures/perapod/adicionar_pc.png")};
    private static final int PAINEL_W = 240;
    private static final int PAINEL_H = 324;
    private static final String[] JEITOS = new String[]{"link", "busca", "arquivos"};
    private static final PodOS.Pagina[] PAGINAS = new PodOS.Pagina[]{PodOS.Pagina.LINK, PodOS.Pagina.BUSCA, PodOS.Pagina.ARQUIVOS};
    private final PodOS os;
    private final Capas capas = new Capas();
    private int painel = 0;
    private int painelAntes = 0;
    private long painelMudouEm = -4611686018427387904L;
    private final Campo link = new Campo(2000);
    private String linkVisto = "";
    private long linkMudouEm;
    private String lendoUrl = "";
    @Nullable
    private CompletableFuture<ImportResult> lendo;
    @Nullable
    private ImportResult cartao;
    @Nullable
    private String erroLink;
    private int intencao;
    private String colado = "";
    private long cartaoDesde;
    private final Campo busca = new Campo(120);
    private String buscaDe = "";
    @Nullable
    private CompletableFuture<List<YtDlp.SearchHit>> buscando;
    @Nullable
    private List<YtDlp.SearchHit> achados;
    @Nullable
    private String erroBusca;
    private int topoBusca;
    private float rolBusca;
    private int achadoMarcado = -1;
    private long achadoDesde;
    private final List<Envio> envios = new ArrayList<Envio>();
    @Nullable
    private Folha folha;
    private int folhaSel;
    private long folhaEm;
    private String aviso = "";
    private boolean avisoBom;
    private long avisoAte;
    private List<MediaItem> enviada = List.of();
    private long enviadaEm = -4611686018427387904L;

    PodAdicionar(PodOS os) {
        this.os = os;
        this.link.enviar = this::enterLink;
        this.busca.enviar = this::enterBusca;
    }

    static boolean minha(PodOS.Pagina p) {
        return p == PodOS.Pagina.ADICIONAR || p == PodOS.Pagina.LINK || p == PodOS.Pagina.BUSCA || p == PodOS.Pagina.ARQUIVOS;
    }

    int quantos(PodOS.Pagina p) {
        return switch (p) {
            case PodOS.Pagina.ADICIONAR -> JEITOS.length;
            case PodOS.Pagina.LINK -> {
                if (this.cartao != null && !this.cartao.items().isEmpty()) {
                    yield 3;
                }
                yield 1;
            }
            case PodOS.Pagina.BUSCA -> 1 + (this.achados == null ? 0 : this.achados.size());
            case PodOS.Pagina.ARQUIVOS -> 1;
            default -> 0;
        };
    }

    boolean digitando(PodOS.Pagina p) {
        return (p == PodOS.Pagina.LINK || p == PodOS.Pagina.BUSCA) && this.folha == null;
    }

    @Nullable
    private Campo campo(PodOS.Pagina p) {
        return p == PodOS.Pagina.LINK ? this.link : (p == PodOS.Pagina.BUSCA ? this.busca : null);
    }

    void entrou(PodOS.Pagina p) {
        String clip;
        this.voltouPara(p);
        if (p == PodOS.Pagina.LINK && this.link.texto().isBlank() && PodAdicionar.pareceLink(clip = PodAdicionar.area()) && !clip.equals(this.colado)) {
            this.colado = clip;
            this.link.texto(clip);
            this.linkVisto = clip;
            this.ler(PodAdicionar.normalizado(clip));
        }
    }

    void voltouPara(PodOS.Pagina p) {
        this.folha = null;
        Campo c = this.campo(p);
        if (c == null) {
            return;
        }
        this.os.sel(p, 0);
        c.foco(true);
    }

    void saiu() {
        this.folha = null;
        this.link.foco(false);
        this.busca.foco(false);
    }

    void centro(PodOS.Pagina p, int sel) {
        switch (p) {
            case ADICIONAR: {
                this.os.entrar(PAGINAS[Mth.m_14045_((int)sel, (int)0, (int)(PAGINAS.length - 1))]);
                break;
            }
            case LINK: {
                if (sel == 0) {
                    this.enterLink();
                    break;
                }
                this.usarCartao(sel == 1 ? 1 : 2);
                break;
            }
            case BUSCA: {
                if (sel == 0) {
                    this.enterBusca();
                    break;
                }
                if (this.achados == null || sel - 1 >= this.achados.size()) break;
                this.abrirFolha(this.achados.get(sel - 1));
                break;
            }
            case ARQUIVOS: {
                this.escolher();
                break;
            }
        }
    }

    boolean folhaAberta() {
        return this.folha != null;
    }

    boolean girar(int n) {
        if (this.folha == null) {
            return false;
        }
        int novo = Mth.m_14045_((int)(this.folhaSel + n), (int)0, (int)2);
        if (novo != this.folhaSel) {
            this.folhaSel = novo;
            PodSom.tique();
        }
        return true;
    }

    boolean menu() {
        if (this.folha == null) {
            return false;
        }
        this.folha = null;
        return true;
    }

    void centroFolha() {
        this.usarFolha(this.folhaSel);
    }

    private void abrirFolha(YtDlp.SearchHit h) {
        MediaItem it = new MediaItem(h.url(), h.title(), h.durationMs(), YtDlp.knownThumb(h.url()), MusicSource.YOUTUBE.id);
        this.folha = new Folha(h.title(), List.of(it), false);
        this.folhaSel = 0;
        this.folhaEm = Util.m_137550_();
    }

    private void usarFolha(int i) {
        Folha f = this.folha;
        this.folha = null;
        if (f == null || i >= 2) {
            return;
        }
        if (i == 0) {
            if (this.tocarAgora(f.itens(), f.colecao())) {
                this.os.mostrarTocando();
            }
        } else {
            int n = this.porNaFila(f.itens());
            if (n > 0) {
                this.avisar(true, n == 1 ? PodAdicionar.txt("na_fila_um", new Object[0]) : PodAdicionar.txt("na_fila_n", n));
            }
        }
    }

    boolean tecla(PodOS.Pagina p, int key, int mods) {
        boolean doCampo;
        Campo c = this.campo(p);
        if (c == null || this.folha != null) {
            return false;
        }
        int sel = this.os.sel(p);
        if (key == 257 || key == 335) {
            PodSom.clique();
            if (sel == 0) {
                c.foco(true);
                c.tecla(key, mods);
            } else {
                this.centro(p, sel);
            }
            return true;
        }
        if (key == 265 || key == 264) {
            return false;
        }
        if (key == 259 && c.texto().isEmpty()) {
            this.os.menu();
            return true;
        }
        boolean bl = doCampo = Screen.m_96630_((int)key) || Screen.m_96634_((int)key) || Screen.m_96632_((int)key) || key == 259 || key == 261 || key == 263 || key == 262 || key == 268 || key == 269;
        if (doCampo && sel != 0) {
            this.os.sel(p, 0);
            c.foco(true);
        }
        return c.tecla(key, mods);
    }

    boolean caractere(PodOS.Pagina p, char ch) {
        Campo c = this.campo(p);
        if (c == null || this.folha != null) {
            return false;
        }
        if (this.os.sel(p) != 0) {
            this.os.sel(p, 0);
        }
        c.foco(true);
        return c.caractere(ch);
    }

    void tocar(PodOS.Pagina p, float x, float y) {
        if (this.folha != null) {
            int[] r = PodAdicionar.caixaFolha();
            int i = (int)Math.floor((y - (float)(r[1] + 14)) / 12.0f);
            if (x >= (float)r[0] && x < (float)(r[0] + r[2]) && y >= (float)(r[1] + 14) && i >= 0 && i < 3) {
                this.usarFolha(i);
            } else if (x < (float)r[0] || x >= (float)(r[0] + r[2]) || y < (float)r[1] || y >= (float)(r[1] + r[3])) {
                this.folha = null;
            }
            return;
        }
        Campo c = this.campo(p);
        if (c != null && x >= 4.0f && x <= (float)(5 + CAMPO_W) && y >= 15.0f && y <= 31.0f) {
            PodSom.clique();
            this.os.sel(p, 0);
            c.tocar(Tela.de(Tela.Modelo.POD), Math.round(x));
            return;
        }
        switch (p) {
            case LINK: {
                if (this.cartao == null) {
                    return;
                }
                int i = (int)Math.floor((y - (float)this.linhaDasAcoes()) / 12.0f);
                if (i < 0 || i >= 2) break;
                PodSom.clique();
                this.os.sel(p, i + 1);
                this.usarCartao(i + 1);
                break;
            }
            case BUSCA: {
                if (this.achados == null || y < 33.0f) {
                    return;
                }
                int i = (int)Math.floor(this.rolBusca + (y - 33.0f) / 20.0f);
                if (i < 0 || i >= this.achados.size()) break;
                PodSom.clique();
                this.os.sel(p, i + 1);
                this.abrirFolha(this.achados.get(i));
                break;
            }
            case ARQUIVOS: {
                if (!(y >= 16.0f) || !(y < 72.0f)) break;
                PodSom.clique();
                this.escolher();
                break;
            }
        }
    }

    static boolean pareceLink(String s) {
        String t = s.strip().toLowerCase(Locale.ROOT);
        if (t.isEmpty() || t.contains(" ")) {
            return false;
        }
        return t.startsWith("http://") || t.startsWith("https://") || t.startsWith("spotify:") || t.startsWith("www.") || t.matches("^[a-z0-9.-]+\\.(com|be|tv|net|org|io|link|page\\.link|co|me|fm)(/.*)?$");
    }

    static String normalizado(String s) {
        Object t = s.strip();
        if (((String)t).startsWith("www.") || !((String)t).contains("://") && !((String)t).startsWith("spotify:")) {
            t = "https://" + (String)t;
        }
        return t;
    }

    private static String area() {
        try {
            return Minecraft.m_91087_().f_91068_.m_90876_().strip();
        }
        catch (Exception e) {
            return "";
        }
    }

    private void limparLink() {
        this.lendo = null;
        this.lendoUrl = "";
        this.cartao = null;
        this.erroLink = null;
        this.intencao = 0;
    }

    private void ler(String url) {
        boolean importador;
        this.limparLink();
        this.lendoUrl = url;
        UrlPolicy.Check c = ClientPolicy.check(url);
        MusicSource src = MusicSource.detect(url);
        boolean bl = importador = src == MusicSource.SPOTIFY || src == MusicSource.APPLE || src == MusicSource.DEEZER;
        if (!importador && !c.status().usable()) {
            this.erroLink = ClientPolicy.erro(c.status(), "pod");
            return;
        }
        this.lendo = MediaImporter.load(url);
    }

    private void enterLink() {
        String t = this.link.texto().strip();
        if (t.isEmpty()) {
            String clip = PodAdicionar.area();
            if (PodAdicionar.pareceLink(clip)) {
                this.link.texto(clip);
                this.linkVisto = clip;
                this.ler(PodAdicionar.normalizado(clip));
            } else {
                this.avisar(false, PodAdicionar.txt("copie_um_link", new Object[0]));
            }
            return;
        }
        if (!PodAdicionar.pareceLink(t)) {
            this.busca.texto(t);
            this.link.texto("");
            this.linkVisto = "";
            this.limparLink();
            this.os.trocarPara(PodOS.Pagina.BUSCA);
            this.buscar(t);
            return;
        }
        String url = PodAdicionar.normalizado(t);
        if (this.cartao != null && url.equals(this.lendoUrl)) {
            this.usarCartao(1);
            return;
        }
        if (!url.equals(this.lendoUrl) || this.lendo == null && this.cartao == null && this.erroLink == null) {
            this.ler(url);
        }
        if (this.erroLink == null) {
            this.intencao = 1;
        }
    }

    private void usarCartao(int jeito) {
        ImportResult r = this.cartao;
        if (r == null) {
            return;
        }
        List<MediaItem> itens = r.items();
        if (itens.isEmpty()) {
            this.avisar(false, PodAdicionar.txt("nada_no_link", new Object[0]));
            return;
        }
        if (r.collection()) {
            MediaLibrary.recordCollection(this.lendoUrl, r);
        }
        this.colado = this.link.texto().strip();
        if (jeito == 2) {
            int n = this.porNaFila(itens);
            if (n <= 0) {
                return;
            }
            this.avisar(true, n == 1 ? PodAdicionar.txt("na_fila_um", new Object[0]) : PodAdicionar.txt("na_fila_n", n));
        } else if (this.tocarAgora(itens, r.collection())) {
            this.os.mostrarTocando();
        } else {
            return;
        }
        this.link.texto("");
        this.linkVisto = "";
        this.limparLink();
        this.os.sel(PodOS.Pagina.LINK, 0);
    }

    private void enterBusca() {
        String q = this.busca.texto().strip();
        if (q.isEmpty()) {
            return;
        }
        if (PodAdicionar.pareceLink(q)) {
            this.link.texto(q);
            this.linkVisto = q;
            this.busca.texto("");
            this.os.trocarPara(PodOS.Pagina.LINK);
            this.ler(PodAdicionar.normalizado(q));
            this.intencao = 0;
            return;
        }
        this.buscar(q);
    }

    private void buscar(String q) {
        this.buscaDe = q;
        this.achados = null;
        this.erroBusca = null;
        this.topoBusca = 0;
        this.rolBusca = 0.0f;
        this.buscando = YtDlp.search(q, 15);
    }

    private void escolher() {
        if (FilePicker.isOpen()) {
            return;
        }
        if (!ClientPolicy.canSendFiles()) {
            this.avisar(false, Component.m_237115_((String)ClientPolicy.filesBlockedKey()).getString());
            return;
        }
        FilePicker.openMany(PodAdicionar.txt("escolher_titulo", new Object[0]), PodAdicionar.txt("escolher_filtro", new Object[0]), false, this::arquivos);
    }

    void arquivos(List<Path> paths) {
        if (!ClientPolicy.canSendFiles()) {
            this.avisar(false, Component.m_237115_((String)ClientPolicy.filesBlockedKey()).getString());
            return;
        }
        int bons = 0;
        boolean ruim = false;
        for (Path p : paths) {
            FileRef.Kind k;
            FileRef.Kind kind = k = p.getFileName() == null ? null : FileRef.kindOf(FileRef.extOf(p.getFileName().toString()));
            if (!Files.isRegularFile(p, new LinkOption[0]) || k != FileRef.Kind.AUDIO && k != FileRef.Kind.VIDEO) {
                ruim = true;
                continue;
            }
            this.envios.add(new Envio(p));
            ++bons;
        }
        while (this.envios.size() > 60) {
            int i;
            for (i = 0; i < this.envios.size() && !this.envios.get((int)i).posto && this.envios.get((int)i).erro == null; ++i) {
            }
            if (i >= this.envios.size()) break;
            this.envios.remove(i);
        }
        if (bons == 0) {
            this.avisar(false, PodAdicionar.txt("arquivos_ruins", new Object[0]));
        } else if (ruim) {
            this.avisar(false, PodAdicionar.txt("alguns_ruins", new Object[0]));
        }
    }

    private List<MediaItem> base(MediaProgram p) {
        List<MediaItem> agora = p.items();
        if (Util.m_137550_() - this.enviadaEm < 5000L && !PodAdicionar.mesmos(agora, this.enviada)) {
            return new ArrayList<MediaItem>(this.enviada);
        }
        return new ArrayList<MediaItem>(agora);
    }

    private static boolean mesmos(List<MediaItem> a, List<MediaItem> b) {
        if (a.size() != b.size()) {
            return false;
        }
        for (int i = 0; i < a.size(); ++i) {
            if (a.get(i).url().equals(b.get(i).url())) continue;
            return false;
        }
        return true;
    }

    private static int atual(MediaProgram p, List<MediaItem> fila) {
        if (!p.hasMedia()) {
            return -1;
        }
        MediaItem cur = p.currentItem();
        int i = p.index();
        if (cur != null && i >= 0 && i < fila.size() && fila.get(i).url().equals(cur.url())) {
            return i;
        }
        if (cur != null) {
            for (int k = 0; k < fila.size(); ++k) {
                if (!fila.get(k).url().equals(cur.url())) continue;
                return k;
            }
        }
        return -1;
    }

    private void mandar(MediaProgram p, List<MediaItem> fila, int tocar) {
        PlaylistUploader.sendMp3(new MediaProgram.Edit(fila, p.shuffle(), p.repeat(), p.slideSeconds(), tocar), true);
        this.enviada = List.copyOf(fila);
        this.enviadaEm = Util.m_137550_();
    }

    private boolean tocarAgora(List<MediaItem> itens, boolean colecao) {
        int tocar;
        Mp3State st = PodOS.estado();
        if (st == null || itens.isEmpty()) {
            if (st == null) {
                this.avisar(false, PodAdicionar.txt("sem_mp3", new Object[0]));
            }
            return false;
        }
        MediaProgram p = st.program;
        List<MediaItem> fila = this.base(p);
        if (colecao) {
            fila.clear();
            for (MediaItem it : itens) {
                if (fila.size() >= 500) continue;
                fila.add(it);
            }
            tocar = 0;
        } else {
            MediaItem it = itens.get(0);
            int cur = PodAdicionar.atual(p, fila);
            if (fila.size() >= 500) {
                fila.remove(fila.size() - 1);
            }
            int at = Math.min(cur < 0 ? fila.size() : cur + 1, fila.size());
            fila.add(at, it);
            tocar = at;
            MediaLibrary.recordTrack(it);
        }
        this.mandar(p, fila, tocar);
        return true;
    }

    private int porNaFila(List<MediaItem> itens) {
        Mp3State st = PodOS.estado();
        if (st == null) {
            this.avisar(false, PodAdicionar.txt("sem_mp3", new Object[0]));
            return 0;
        }
        MediaProgram p = st.program;
        List<MediaItem> fila = this.base(p);
        int primeira = fila.size();
        int n = 0;
        for (MediaItem it : itens) {
            if (fila.size() >= 500) break;
            fila.add(it);
            ++n;
        }
        if (n == 0) {
            this.avisar(false, PodAdicionar.txt("fila_cheia", new Object[0]));
            return 0;
        }
        if (itens.size() == 1) {
            MediaLibrary.recordTrack(itens.get(0));
        }
        this.mandar(p, fila, p.hasMedia() ? -1 : primeira);
        return n;
    }

    private void avisar(boolean bom, String s) {
        this.aviso = s;
        this.avisoBom = bom;
        this.avisoAte = Util.m_137550_() + 2400L;
    }

    void tick() {
        CompletableFuture<List<YtDlp.SearchHit>> f;
        String url;
        this.capas.tick();
        long agora = Util.m_137550_();
        String t = this.link.texto().strip();
        if (!t.equals(this.linkVisto)) {
            this.linkVisto = t;
            this.linkMudouEm = agora;
            if (t.isEmpty()) {
                this.limparLink();
            }
        }
        if (!t.isEmpty() && PodAdicionar.pareceLink(t) && agora - this.linkMudouEm > 450L && !(url = PodAdicionar.normalizado(t)).equals(this.lendoUrl)) {
            this.ler(url);
        }
        if (this.lendo != null && this.lendo.isDone()) {
            f = this.lendo;
            this.lendo = null;
            try {
                ImportResult r = (ImportResult)((Object)f.join());
                if (r.items().isEmpty()) {
                    this.erroLink = PodAdicionar.txt("nada_no_link", new Object[0]);
                } else {
                    this.cartao = r;
                    this.cartaoDesde = agora;
                    if (this.intencao != 0) {
                        int j = this.intencao;
                        this.intencao = 0;
                        this.usarCartao(j);
                    }
                }
            }
            catch (Exception e) {
                Throwable raiz = e.getCause() != null ? e.getCause() : e;
                this.erroLink = raiz.getMessage() == null ? raiz.toString() : raiz.getMessage();
                this.intencao = 0;
            }
        }
        if (this.buscando != null && this.buscando.isDone()) {
            f = this.buscando;
            this.buscando = null;
            try {
                this.achados = f.join();
                String string = this.erroBusca = this.achados.isEmpty() ? PodAdicionar.txt("nada_achado", new Object[0]) : null;
                if (!this.achados.isEmpty() && this.os.pagina() == PodOS.Pagina.BUSCA && this.os.sel(PodOS.Pagina.BUSCA) == 0) {
                    this.os.sel(PodOS.Pagina.BUSCA, 1);
                }
            }
            catch (Exception e) {
                Throwable raiz = e.getCause() != null ? e.getCause() : e;
                this.achados = null;
                this.erroBusca = raiz.getMessage() == null ? raiz.toString() : raiz.getMessage();
            }
        }
        for (Envio e : this.envios) {
            if (e.subida == null || e.posto || e.erro != null) continue;
            FileUpload.Phase f2 = e.subida.phase();
            if (f2 == FileUpload.Phase.DONE && e.subida.ref() != null) {
                e.posto = true;
                String n = e.nome;
                int ponto = n.lastIndexOf(46);
                String titulo = TapeScreen.clean(ponto > 0 ? n.substring(0, ponto) : n);
                MediaItem it = new MediaItem(e.subida.ref().url(), titulo, 0L, "", MusicSource.DIRECT.id);
                if (this.porNaFila(List.of(it)) <= 0) continue;
                this.avisar(true, PodAdicionar.txt("na_fila_n", titulo));
                continue;
            }
            if (f2 != FileUpload.Phase.FAILED && f2 != FileUpload.Phase.CANCELLED) continue;
            e.erro = e.subida.errorText();
            if (e.erro != null && !e.erro.isBlank()) continue;
            e.erro = PodAdicionar.txt("erro", new Object[0]);
        }
        FileUpload cur = FileUpload.current();
        if (cur == null || !cur.phase().active()) {
            for (Envio e : this.envios) {
                if (e.subida != null || e.erro != null) continue;
                e.subida = FileUpload.start(e.arquivo);
                break;
            }
        }
    }

    void desenharMenu(Tela t) {
        ArrayList<String> nomes = new ArrayList<String>(JEITOS.length);
        ArrayList<Boolean> setas = new ArrayList<Boolean>(JEITOS.length);
        for (String j : JEITOS) {
            nomes.add(PodAdicionar.txt(j, new Object[0]));
            setas.add(true);
        }
        int meio = W / 2;
        this.os.lista(t, PodOS.Pagina.ADICIONAR, nomes, null, setas, -1, 0, meio);
        int sel = Mth.m_14045_((int)this.os.sel(PodOS.Pagina.ADICIONAR), (int)0, (int)(JEITOS.length - 1));
        long agora = Util.m_137550_();
        if (sel != this.painel) {
            this.painelAntes = this.painel;
            this.painel = sel;
            this.painelMudouEm = agora;
        }
        int pw = W - meio;
        int ph = H - 12;
        float a = Mth.m_14036_((float)((float)(agora - this.painelMudouEm) / 220.0f), (float)0.0f, (float)1.0f);
        if (a < 1.0f) {
            t.img(PAINEIS[this.painelAntes], meio, 12, pw, ph, 240, 324);
        }
        t.imgAlfa(PAINEIS[this.painel], meio, 12.0f, pw, ph, 240, 324, a * a * (3.0f - 2.0f * a));
        for (int i = 0; i < 18; ++i) {
            t.ret(meio, H - 18 + i, pw, 1, (int)((float)i * 7.5f) << 24);
        }
        List<String> l = t.quebrar(PodAdicionar.txt("legenda_" + JEITOS[this.painel], new Object[0]), pw - 8, 0.6666667f, 2);
        for (int i = 0; i < l.size(); ++i) {
            t.meioDe(l.get(i), meio, pw, H - 6 - (l.size() - i) * 7 + 1, -1, 0.6666667f, true);
        }
        t.ret(meio, 12, 1, H - 12, 0x55000000);
        t.ret(meio + 1, 12, 1, H - 12, 0x22000000);
    }

    void desenhar(Tela t, PodOS.Pagina p) {
        switch (p) {
            case LINK: {
                this.paginaLink(t);
                break;
            }
            case BUSCA: {
                this.paginaBusca(t);
                break;
            }
            case ARQUIVOS: {
                this.paginaArquivos(t);
                break;
            }
        }
    }

    void porCima(Tela t) {
        long agora;
        if (this.folha != null) {
            this.desenharFolha(t);
        }
        if ((agora = Util.m_137550_()) < this.avisoAte && !this.aviso.isEmpty()) {
            this.desenharAviso(t, Mth.m_14036_((float)((float)(this.avisoAte - agora) / 250.0f), (float)0.0f, (float)1.0f));
        }
    }

    private void campo(Tela t, Campo c, Glifo icone, String dica, boolean foco) {
        int x = 5;
        int y = 17;
        int w = CAMPO_W;
        int h = 13;
        if (foco) {
            t.arred(x - 1, y - 1, w + 2, h + 2, 4, -6504204);
        }
        t.arred(x, y, w, h, 3, foco ? -11566372 : -5328198);
        t.arred(x + 1, y + 1, w - 2, h - 2, 2, -1);
        t.ret(x + 3, y + 1, w - 6, 1, -1775894);
        icone.desenhar(t, (float)(x + 3), (float)y + (float)(h - 6) / 2.0f, 0.6666667f, foco ? -12948261 : -7433831);
        if (c.foco() != foco) {
            c.foco(foco);
        }
        c.desenhar(t, x + 11, y + 1, w - 14, h - 2, dica, -15198180, -12948261);
    }

    private static void acao(Tela t, int x, int y, int w, Glifo g, String s, boolean sel, boolean pode) {
        if (sel) {
            t.faixas(x, y, w, 12, -10643476, -14459960, 6);
        }
        int cor = !pode ? -7433831 : (sel ? -1 : -15198180);
        g.desenhar(t, (float)(x + 5), (float)(y + 3), 0.6666667f, !pode ? -7433831 : (sel ? -1 : -12948261));
        t.texto(s, x + 15, y + 2, cor, 1.0f);
        if (sel) {
            PodOS.seta(t, x + w - 7, y + 3, -1);
        }
    }

    private int linhaDasAcoes() {
        return 72;
    }

    private void paginaLink(Tela t) {
        int sel = this.os.sel(PodOS.Pagina.LINK);
        this.campo(t, this.link, Glifo.COLAR, PodAdicionar.txt("link_dica", new Object[0]), sel == 0 && this.folha == null);
        int y = 34;
        String texto = this.link.texto().strip();
        if (this.lendo != null) {
            t.carregando(W / 2, y + 22, -10723481);
            t.meio(PodAdicionar.txt("lendo", new Object[0]), y + 32, -10723481, 0.6666667f, false);
            MusicSource src = MusicSource.detect(this.lendoUrl);
            if (src != MusicSource.OTHER) {
                t.meio(src.label, y + 40, -7433831, 0.6666667f, false);
            }
        } else if (this.erroLink != null) {
            Glifo.FECHAR.desenhar(t, (float)W / 2.0f - 4.5f, (float)(y + 6), 1.0f, -2603717);
            t.meio(PodAdicionar.txt("link_erro", new Object[0]), y + 19, -15198180, 0.6666667f, false);
            List<String> l = t.quebrar(this.erroLink, W - 24, 0.6666667f, 4);
            for (int i = 0; i < l.size(); ++i) {
                t.meio(l.get(i), y + 28 + i * 7, -7433831, 0.6666667f, false);
            }
        } else if (this.cartao != null) {
            this.cartao(t, y);
            int ay = this.linhaDasAcoes();
            PodAdicionar.acao(t, 0, ay, W, Glifo.PLAY, PodAdicionar.txt("tocar_agora", new Object[0]), sel == 1, true);
            PodAdicionar.acao(t, 0, ay + 12, W, Glifo.FILA, PodAdicionar.txt("por_na_fila", new Object[0]), sel == 2, true);
            if (sel == 0) {
                t.meio(PodAdicionar.txt("enter_toca", new Object[0]), H - 9, -7433831, 0.6666667f, false);
            }
        } else if (!texto.isEmpty() && !PodAdicionar.pareceLink(texto)) {
            Glifo.BUSCA.desenhar(t, (float)W / 2.0f - 9.0f, (float)(y + 4), 2.0f, -7433831);
            t.meio(PodAdicionar.txt("nao_e_link", new Object[0]), y + 26, -10723481, 0.6666667f, false);
            t.meio(PodAdicionar.txt("enter_busca", new Object[0]), y + 34, -7433831, 0.6666667f, false);
        } else {
            Glifo.COLAR.desenhar(t, (float)W / 2.0f - 9.0f, (float)(y + 4), 2.0f, -7433831);
            t.meio(PodAdicionar.txt("link_vazio1", new Object[0]), y + 27, -10723481, 0.6666667f, false);
            t.meio(PodAdicionar.txt("link_vazio2", new Object[0]), y + 35, -10723481, 0.6666667f, false);
            t.meio(PodAdicionar.txt("fontes", new Object[0]), y + 50, -7433831, 0.6666667f, false);
        }
    }

    private void cartao(Tela t, int y) {
        String sub;
        String titulo;
        ImportResult r = this.cartao;
        if (r == null) {
            return;
        }
        int cx = 6;
        int cs = 32;
        float k = Mth.m_14036_((float)((float)(Util.m_137550_() - this.cartaoDesde) / 200.0f), (float)0.0f, (float)1.0f);
        k = 1.0f - (1.0f - k) * (1.0f - k);
        t.ret(cx - 1, y, cs + 2, cs + 2, 0x22000000);
        String capa = r.thumb().isEmpty() ? Capas.de(r.items().get(0)) : r.thumb();
        int lado = Math.round((float)cs * (0.9f + 0.1f * k));
        int off = (cs - lado) / 2;
        this.capas.desenhar(t, capa, cx + off, y + off, lado, lado, -12960442, r.collection() ? Glifo.FILA : Glifo.MUSICA);
        int tx = cx + cs + 6;
        int tl = W - tx - 6;
        if (r.collection()) {
            titulo = r.title().isBlank() ? Midia.titulo(r.items().get(0)) : r.title();
            sub = PodAdicionar.txt("playlist_n", Math.max(r.total(), r.items().size()));
        } else {
            String[] pt = PodOS.partes(r.items().get(0));
            titulo = pt[0];
            sub = pt[1];
        }
        PodAdicionar.letreiro(t, titulo, tx, y + 2, tl, 1.0f, -15198180, this.cartaoDesde);
        PodOS.negrito(t, t.cabe(sub, tl, 0.6666667f), tx, y + 13, -10723481, 0.6666667f);
        Object fonte = r.source().label;
        if (!r.collection() && r.items().get(0).hintMs() > 0L) {
            fonte = (String)fonte + " \u00b7 " + Midia.tempo(r.items().get(0).hintMs());
        }
        t.texto(t.cabe((String)fonte, tl, 0.6666667f), tx, y + 21, -7433831, 0.6666667f);
    }

    private static void letreiro(Tela t, String s, int x, int y, int larg, float k, int cor, long desde) {
        float sw = t.largura(s, k);
        if (sw <= (float)larg) {
            PodOS.negrito(t, s, x, y, cor, k);
            return;
        }
        float sobra = sw - (float)larg + 2.0f;
        float ciclo = 1.6f + sobra / 18.0f + 1.2f;
        float tt = (float)(Util.m_137550_() - desde) / 1000.0f % ciclo;
        float d = tt < 1.6f ? 0.0f : (tt < 1.6f + sobra / 18.0f ? (tt - 1.6f) * 18.0f : sobra);
        t.recortar(x, y - 1, larg, Math.round(10.0f * k) + 1);
        PodOS.negrito(t, s, (float)x - d, y, cor, k);
        t.soltar();
    }

    private void paginaBusca(Tela t) {
        int sel = this.os.sel(PodOS.Pagina.BUSCA);
        this.campo(t, this.busca, Glifo.BUSCA, PodAdicionar.txt("busca_dica", new Object[0]), sel == 0 && this.folha == null);
        int y = 34;
        if (this.buscando != null) {
            t.carregando(W / 2, y + 22, -10723481);
            t.meio(t.cabe(PodAdicionar.txt("buscando", this.buscaDe), W - 16, 0.6666667f), y + 32, -10723481, 0.6666667f, false);
        } else if (this.achados != null && !this.achados.isEmpty()) {
            this.resultados(t, 33, sel);
        } else if (this.erroBusca != null) {
            Glifo.BUSCA.desenhar(t, (float)W / 2.0f - 9.0f, (float)(y + 4), 2.0f, -7433831);
            List<String> l = t.quebrar(this.erroBusca, W - 24, 0.6666667f, 3);
            for (int i = 0; i < l.size(); ++i) {
                t.meio(l.get(i), y + 27 + i * 7, -10723481, 0.6666667f, false);
            }
        } else {
            Glifo.BUSCA.desenhar(t, (float)W / 2.0f - 9.0f, (float)(y + 4), 2.0f, -7433831);
            t.meio(PodAdicionar.txt("busca_vazio1", new Object[0]), y + 27, -10723481, 0.6666667f, false);
            t.meio(PodAdicionar.txt("busca_vazio2", new Object[0]), y + 35, -7433831, 0.6666667f, false);
        }
    }

    private void resultados(Tela t, int y0, int sel) {
        int primeira;
        List<YtDlp.SearchHit> l = this.achados;
        if (l == null) {
            return;
        }
        int n = l.size();
        int cabem = (H - y0) / 20;
        int i0 = sel - 1;
        if (i0 >= 0) {
            if (i0 < this.topoBusca) {
                this.topoBusca = i0;
            }
            if (i0 >= this.topoBusca + cabem) {
                this.topoBusca = i0 - cabem + 1;
            }
        }
        this.topoBusca = Mth.m_14045_((int)this.topoBusca, (int)0, (int)Math.max(0, n - cabem));
        this.rolBusca += ((float)this.topoBusca - this.rolBusca) * 0.45f;
        if (Math.abs((float)this.topoBusca - this.rolBusca) < 0.02f) {
            this.rolBusca = this.topoBusca;
        }
        boolean barra = n > cabem;
        int larg = barra ? W - 5 : W;
        t.recortar(0, y0, W, H - y0);
        for (int i = primeira = Math.max(0, (int)Math.floor(this.rolBusca)); i < Math.min(n, primeira + cabem + 1); ++i) {
            String sub;
            boolean s;
            int y = Math.round((float)y0 + ((float)i - this.rolBusca) * 20.0f);
            boolean bl = s = i == i0 && this.folha == null;
            if (s) {
                t.faixas(0, y, larg, 20, -10643476, -14459960, 6);
            } else if (i > primeira) {
                t.linhaH(32, y, larg - 32, -1446929);
            }
            YtDlp.SearchHit h = l.get(i);
            t.ret(3, y + 2, 27, 16, s ? 0x33FFFFFF : 0x22000000);
            this.capas.desenhar(t, YtDlp.knownThumb(h.url()), 4, y + 3, 25, 14, -12960442, Glifo.PLAY);
            int tx = 34;
            int tl = larg - tx - 3;
            if (s) {
                if (this.achadoMarcado != i) {
                    this.achadoMarcado = i;
                    this.achadoDesde = Util.m_137550_();
                }
                PodAdicionar.letreiro(t, h.title(), tx, y + 4, tl, 0.6666667f, -1, this.achadoDesde);
            } else {
                PodOS.negrito(t, t.cabe(h.title(), tl, 0.6666667f), tx, y + 4, -15198180, 0.6666667f);
            }
            String string = sub = h.channel() == null ? "" : h.channel();
            if (h.durationMs() > 0L) {
                sub = sub.isBlank() ? Midia.tempo(h.durationMs()) : sub + " \u00b7 " + Midia.tempo(h.durationMs());
            }
            t.texto(t.cabe(sub, tl, 0.6666667f), tx, y + 11, s ? -2299909 : -10723481, 0.6666667f);
        }
        t.soltar();
        if (barra) {
            int bx = W - 4;
            int bh = H - y0 - 2;
            t.ret(bx, y0 + 1, 3, bh, -1775894);
            int ph = Math.max(6, bh * cabem / n);
            int py = y0 + 1 + Math.round((float)(bh - ph) * (this.rolBusca / (float)Math.max(1, n - cabem)));
            t.faixas(bx, py, 3, ph, -7359248, -12619048, 3);
        }
    }

    private void paginaArquivos(Tela t) {
        boolean pode = ClientPolicy.canSendFiles();
        int y = 16;
        int zx = 5;
        int zw = W - 10;
        int zh = 40;
        t.arred(zx, y, zw, zh, 4, pode ? -1051395 : -723723);
        PodAdicionar.tracejado(t, zx, y, zw, zh, pode ? -7360278 : -3881010);
        if (pode) {
            Glifo.MUSICA.desenhar(t, (float)(zx + 8), (float)(y + 11), 2.0f, -12948261);
            int tx = zx + 32;
            int tl = zw - 36;
            PodOS.negrito(t, t.cabe(PodAdicionar.txt("arraste", new Object[0]), tl, 1.0f), tx, y + 7, -15198180, 1.0f);
            t.texto(t.cabe(PodAdicionar.txt("arraste2", new Object[0]), tl, 0.6666667f), tx, y + 18, -10723481, 0.6666667f);
            t.texto(t.cabe(PodAdicionar.txt("formatos", new Object[0]), tl, 0.6666667f), tx, y + 26, -7433831, 0.6666667f);
        } else {
            Glifo.FECHAR.desenhar(t, (float)(zx + 8), (float)(y + 15), 1.0f, -2603717);
            List<String> l = t.quebrar(Component.m_237115_((String)ClientPolicy.filesBlockedKey()).getString(), zw - 28, 0.6666667f, 4);
            for (int i = 0; i < l.size(); ++i) {
                t.texto(l.get(i), zx + 22, y + 6 + i * 7, -10723481, 0.6666667f);
            }
        }
        int ry = y + zh + 4;
        PodAdicionar.acao(t, 0, ry, W, Glifo.PASTA, PodAdicionar.txt("escolher", new Object[0]), this.folha == null, pode);
        this.listaDeEnvios(t, ry + 12 + 3);
    }

    private static void tracejado(Tela t, int x, int y, int w, int h, int cor) {
        int len;
        for (int i = x + 3; i < x + w - 3; i += 5) {
            len = Math.min(3, x + w - 3 - i);
            t.ret(i, y, len, 1, cor);
            t.ret(i, y + h - 1, len, 1, cor);
        }
        for (int j = y + 3; j < y + h - 3; j += 5) {
            len = Math.min(3, y + h - 3 - j);
            t.ret(x, j, 1, len, cor);
            t.ret(x + w - 1, j, 1, len, cor);
        }
    }

    private void listaDeEnvios(Tela t, int y0) {
        int de;
        if (this.envios.isEmpty()) {
            return;
        }
        int feitos = 0;
        int ativo = -1;
        for (int i = 0; i < this.envios.size(); ++i) {
            Envio e = this.envios.get(i);
            if (e.posto || e.erro != null) {
                ++feitos;
                continue;
            }
            if (ativo >= 0) continue;
            ativo = i;
        }
        String cab = feitos >= this.envios.size() ? PodAdicionar.txt("tudo_na_fila", new Object[0]) : PodAdicionar.txt("enviando", Math.min(this.envios.size(), feitos + 1), this.envios.size());
        PodOS.negrito(t, cab, 6.0f, y0, -10723481, 0.6666667f);
        int y = y0 + 8;
        int cabem = Math.max(1, (H - y - 1) / 9);
        int i = de = ativo < 0 ? Math.max(0, this.envios.size() - cabem) : Math.max(0, Math.min(ativo - 1, this.envios.size() - cabem));
        while (i < Math.min(this.envios.size(), de + cabem)) {
            Envio e = this.envios.get(i);
            int dir = W - 6;
            if (e.erro != null) {
                String s = PodAdicionar.txt("erro", new Object[0]);
                t.texto(s, (float)dir - t.largura(s, 0.6666667f), y, -2603717, 0.6666667f);
                dir -= (int)t.largura(s, 0.6666667f) + 4;
            } else if (e.posto) {
                String s = PodAdicionar.txt("na_fila", new Object[0]);
                float sw = t.largura(s, 0.6666667f);
                t.texto(s, (float)dir - sw, y, -10500265, 0.6666667f);
                Glifo.CHECK.desenhar(t, (float)dir - sw - 7.0f, (float)y - 0.5f, 0.6666667f, -10500265);
                dir -= (int)sw + 11;
            } else if (e.subida == null) {
                String s = PodAdicionar.txt("esperando", new Object[0]);
                t.texto(s, (float)dir - t.largura(s, 0.6666667f), y, -7433831, 0.6666667f);
                dir -= (int)t.largura(s, 0.6666667f) + 4;
            } else {
                int bw = 40;
                int bx = dir - bw;
                t.ret(bx - 1, y - 1, bw + 2, 7, -5065026);
                t.faixas(bx, y, bw, 5, -855051, -2301980, 3);
                int cheio = Math.round((float)bw * Mth.m_14036_((float)e.subida.progress(), (float)0.0f, (float)1.0f));
                if (cheio > 0) {
                    t.faixas(bx, y, cheio, 5, -8539915, -13999150, 3);
                }
                dir = bx - 5;
            }
            t.texto(t.cabe(e.nome, dir - 6, 0.6666667f), 6.0f, y, e.erro != null ? -7433831 : -15198180, 0.6666667f);
            ++i;
            y += 9;
        }
    }

    private static int[] caixaFolha() {
        int fw = 128;
        int fh = 53;
        return new int[]{(W - fw) / 2, 12 + (H - 12 - fh) / 2, fw, fh};
    }

    private void desenharFolha(Tela t) {
        Folha f = this.folha;
        if (f == null) {
            return;
        }
        float a = Mth.m_14036_((float)((float)(Util.m_137550_() - this.folhaEm) / 140.0f), (float)0.0f, (float)1.0f);
        t.ret(0, 12, W, H - 12, (int)(102.0f * a) << 24);
        int[] r = PodAdicionar.caixaFolha();
        int x = r[0];
        int y = r[1] + Math.round((1.0f - a) * 6.0f);
        int w = r[2];
        int h = r[3];
        t.arred(x - 1, y - 1, w + 2, h + 2, 5, -7433831);
        t.arred(x, y, w, h, 4, -328966);
        t.meioDe(t.cabe(f.titulo(), w - 12, 0.6666667f), x, w, y + 4, -10723481, 0.6666667f, false);
        t.linhaH(x + 4, y + 12, w - 8, -2433566);
        Glifo[] g = new Glifo[]{Glifo.PLAY, Glifo.FILA, Glifo.FECHAR};
        String[] s = new String[]{PodAdicionar.txt("tocar_agora", new Object[0]), PodAdicionar.txt("por_na_fila", new Object[0]), PodAdicionar.txt("cancelar", new Object[0])};
        for (int i = 0; i < 3; ++i) {
            PodAdicionar.acao(t, x + 1, y + 14 + i * 12, w - 2, g[i], s[i], i == this.folhaSel, true);
        }
    }

    private void desenharAviso(Tela t, float a) {
        String s = t.cabe(this.aviso, W - 34, 0.6666667f);
        int w = Math.round(t.largura(s, 0.6666667f)) + 18;
        int h = 12;
        int x = (W - w) / 2;
        int y = H - h - 4;
        int fundo = (int)(230.0f * a) << 24 | 0x26282E;
        t.arred(x, y, w, h, 5, fundo);
        int cor = (int)(255.0f * a) << 24 | (this.avisoBom ? 7067242 : 16741480);
        (this.avisoBom ? Glifo.CHECK : Glifo.FECHAR).desenhar(t, (float)(x + 5), (float)(y + 3), 0.6666667f, cor);
        t.texto(s, x + 13, (float)y + 3.5f, (int)(255.0f * a) << 24 | 0xFFFFFF, 0.6666667f);
    }

    void autotestDigitar(PodOS.Pagina p, String s) {
        Campo c = this.campo(p);
        if (c == null) {
            return;
        }
        this.os.sel(p, 0);
        c.foco(true);
        c.texto(s);
        if (p == PodOS.Pagina.LINK) {
            this.linkVisto = s.strip();
            if (PodAdicionar.pareceLink(s)) {
                this.ler(PodAdicionar.normalizado(s));
            }
        }
    }

    String estado() {
        return "link=" + (String)(this.lendo != null ? "lendo" : (this.cartao != null ? "cart\u00e3o(" + this.cartao.items().size() + ")" : (this.erroLink != null ? "erro" : "-"))) + " busca=" + (Serializable)(this.buscando != null ? "buscando" : (this.achados != null ? Integer.valueOf(this.achados.size()) : (this.erroBusca != null ? "erro" : "-"))) + " envios=" + this.envios.size() + (String)(this.folha != null ? " folha=" + this.folhaSel : "");
    }

    private static String txt(String k, Object ... a) {
        return Component.m_237110_((String)("cinebloco.perapod.add." + k), (Object[])a).getString();
    }

    private record Folha(String titulo, List<MediaItem> itens, boolean colecao) {
    }

    private static final class Envio {
        final Path arquivo;
        final String nome;
        @Nullable
        FileUpload subida;
        boolean posto;
        @Nullable
        String erro;

        Envio(Path p) {
            this.arquivo = p;
            this.nome = p.getFileName() == null ? p.toString() : p.getFileName().toString();
        }
    }
}

