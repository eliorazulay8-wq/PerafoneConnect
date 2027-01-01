/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.mojang.blaze3d.vertex.PoseStack
 *  javax.annotation.Nullable
 *  net.minecraft.Util
 *  net.minecraft.client.Minecraft
 *  net.minecraft.network.chat.Component
 *  net.minecraft.util.Mth
 */
package dev.cinebloco.client.peraos.apps;

import com.mojang.blaze3d.vertex.PoseStack;
import dev.cinebloco.block.ScreenBlockEntity;
import dev.cinebloco.client.ClientClock;
import dev.cinebloco.client.ClientPolicy;
import dev.cinebloco.client.library.MediaLibrary;
import dev.cinebloco.client.library.Recommendations;
import dev.cinebloco.client.media.PhoneRuntime;
import dev.cinebloco.client.media.ScreenRuntime;
import dev.cinebloco.client.media.YtDlp;
import dev.cinebloco.client.media.imports.ImportResult;
import dev.cinebloco.client.media.imports.MediaImporter;
import dev.cinebloco.client.media.imports.MusicSource;
import dev.cinebloco.client.peraos.Aparelhos;
import dev.cinebloco.client.peraos.App;
import dev.cinebloco.client.peraos.Campo;
import dev.cinebloco.client.peraos.Capas;
import dev.cinebloco.client.peraos.Glifo;
import dev.cinebloco.client.peraos.Midia;
import dev.cinebloco.client.peraos.Mola;
import dev.cinebloco.client.peraos.Preferencias;
import dev.cinebloco.client.peraos.Rolagem;
import dev.cinebloco.client.peraos.Tela;
import dev.cinebloco.client.peraos.TrocaPagina;
import dev.cinebloco.client.peraos.Zonas;
import dev.cinebloco.net.C2SPhoneCast;
import dev.cinebloco.net.CBNetwork;
import dev.cinebloco.screen.ControlAction;
import dev.cinebloco.screen.MediaItem;
import dev.cinebloco.security.UrlPolicy;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import javax.annotation.Nullable;
import net.minecraft.Util;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;

public final class PeraTube
extends App {
    private static final int FUNDO = -15790321;
    private static final int CARTAO = -14606047;
    private static final int CINZA = -5592406;
    private static final int LINHA = -13750738;
    private static final int BRANCO = -1;
    private static final int ESCURO = -15790321;
    private static final int VERMELHO = -52416;
    private static final int FOLHA_COR = -14803423;
    private static final int CLARAO = 0x17FFFFFF;
    private static final float K = 0.6666667f;
    private static final long DIGITAR_MS = 600L;
    private static final long CONTROLES_MS = 3000L;
    private static final String[] FICHAS = new String[]{"para_voce", "historico", "musica", "minecraft", "jogos", "humor", "podcasts"};
    private static final Map<String, Pedido> BUSCAS = new HashMap<String, Pedido>();
    private static final Map<String, Pedido> PARECIDOS = new LinkedHashMap<String, Pedido>(16, 0.75f, true){

        @Override
        protected boolean removeEldestEntry(Map.Entry<String, Pedido> e) {
            return this.size() > 48;
        }
    };
    private static final String SEMANA = "EgQIAxAB";
    private static final String MES = "EgQIBBAB";
    private Pagina pagina = Pagina.INICIO;
    private Pagina voltarPara = Pagina.INICIO;
    @Nullable
    private Pagina saindo;
    private int trocaDir;
    private final TrocaPagina troca = new TrocaPagina();
    private Tela t;
    private int W;
    private int Y0;
    private int H;
    private int telaH;
    private int mx;
    private int my;
    private boolean vivo;
    private final Zonas zonas = new Zonas();
    private final List<Area> areas = new ArrayList<Area>();
    private long vistoEm;
    private int toqueX = -1;
    private int toqueY = -1;
    private int ultimoX;
    private boolean toqueVivo;
    private boolean toqueParou;
    @Nullable
    private Area rolando;
    private int ficha = -1;
    private final Rolagem rolFichas = new Rolagem();
    private final Rolagem rolInicio = new Rolagem();
    private int miniFechado = -1;
    private final Campo campo = new Campo(100);
    private final Rolagem rolBusca = new Rolagem();
    private String digitado = "";
    private String buscaDe = "";
    private String importDe = "";
    private long digitadoEm;
    @Nullable
    private Pedido pedidoBusca;
    @Nullable
    private CompletableFuture<ImportResult> importando;
    @Nullable
    private List<Video> importados;
    @Nullable
    private String erroLink;
    private final Rolagem rolAssistindo = new Rolagem();
    private final Rolagem rolSeguir = new Rolagem();
    private float maxAssistindo;
    private long controlesAte;
    private boolean telaCheia;
    private boolean arrastandoTempo;
    private boolean arrastandoVolume;
    private float fracTempo;
    @Nullable
    private int[] barraTempo;
    @Nullable
    private int[] barraVolume;
    private final Mola aberta = new Mola(0.38f, 0.86f, 1.0f);
    private boolean morfando;
    private boolean puxandoJanela;
    private boolean semPlayer;
    private float puxaY0;
    private float puxaP0;
    private boolean toqueNoVideo;
    private boolean toqueNoMini;
    private boolean subiuVideo;
    private boolean desceuCheia;
    private boolean descendoMini;
    private boolean fechandoMini;
    @Nullable
    private int[] videoRect;
    @Nullable
    private int[] miniRect;
    private final Mola miniSai = new Mola(0.3f, 1.0f, 0.0f);
    private static final int MINI_TAB_W = 160;
    private static final int MINI_TAB_H = 34;
    private long ultimoToqueVideo;
    private long puloEm = -4611686018427387904L;
    private int ladoToqueVideo;
    private int puloLado;
    private int puloSeg;
    private Folha folha = Folha.NENHUMA;
    private Folha ultimaFolha = Folha.ACOES;
    private final Mola folhaMola = new Mola(0.36f, 1.0f, 0.0f);
    @Nullable
    private Video folhaVideo;
    private int folhaFila = -1;
    private long folhaInicio;
    private final Rolagem rolFolha = new Rolagem();
    private boolean arrastandoFolha;
    private float arrastoFolha;
    @Nullable
    private int[] alcaFolha;
    private long atualizandoEm = -4611686018427387904L;
    private int volX;
    private int volW;

    private static Video video(YtDlp.SearchHit h) {
        Midia.lembrarCanal(h.url(), h.channel());
        return new Video(new MediaItem(h.url(), h.title(), h.durationMs(), YtDlp.knownThumb(h.url()), MusicSource.YOUTUBE.id), h.channel());
    }

    private static String[] idioma() {
        String c = Minecraft.m_91087_().m_91102_().m_264236_();
        String[] p = (c == null ? "en_us" : c).split("_");
        String lang = switch (p[0]) {
            case "pt", "es", "fr", "de", "it", "ru", "ja", "ko", "pl", "tr", "nl", "uk", "sv", "cs" -> p[0];
            default -> "en";
        };
        return new String[]{lang, p.length > 1 ? p[1].toUpperCase(Locale.ROOT) : "US"};
    }

    private static Pedido buscar(String q) {
        return PeraTube.buscar(q, null, 20);
    }

    private static Pedido buscar(String q, @Nullable String sp, int max) {
        String[] l = PeraTube.idioma();
        String k = q.strip().toLowerCase(Locale.ROOT) + "|" + sp + "|" + l[0];
        Pedido p = BUSCAS.get(k);
        long agora = Util.m_137550_();
        if (p == null || p.pronto() && (agora - p.em > 900000L || p.erro != null && agora - p.em > 20000L)) {
            p = new Pedido(YtDlp.searchPage(q.strip(), sp, max, l[0], l[1]));
            BUSCAS.put(k, p);
        }
        return p;
    }

    private static void esquecer(String q, @Nullable String sp) {
        BUSCAS.remove(q.strip().toLowerCase(Locale.ROOT) + "|" + sp + "|" + PeraTube.idioma()[0]);
    }

    @Nullable
    private static Pedido parecidos(MediaItem it) {
        String id = YtDlp.knownVideoId(it.url());
        if (id.isEmpty()) {
            return null;
        }
        Pedido p = PARECIDOS.get(id);
        if (p == null || p.pronto() && p.erro != null && Util.m_137550_() - p.em > 60000L) {
            String[] l = PeraTube.idioma();
            p = new Pedido(YtDlp.aSeguir(id, 20, l[0], l[1]));
            PARECIDOS.put(id, p);
        }
        return p;
    }

    private static String chave(String url) {
        String id = YtDlp.knownVideoId(url);
        return id.isEmpty() ? url : id;
    }

    @Nullable
    private static MediaItem automatico(@Nullable MediaItem atual, boolean agora) {
        Preferencias.carregar();
        if (atual == null || !Preferencias.automatico) {
            return null;
        }
        Pedido p = PeraTube.parecidos(atual);
        if (!agora || p == null || !p.pronto() || p.res == null) {
            return null;
        }
        HashSet<String> ja = new HashSet<String>();
        for (MediaItem m : PhoneRuntime.get().items()) {
            ja.add(PeraTube.chave(m.url()));
        }
        int n = 0;
        for (MediaLibrary.Entry e : MediaLibrary.history()) {
            if (e.kind == MediaLibrary.Kind.TRACK) {
                ja.add(PeraTube.chave(e.url));
            }
            if (++n < 40) continue;
            break;
        }
        for (Video v : p.res) {
            if (ja.contains(PeraTube.chave(v.url())) || Midia.bloqueio(v.url()) != null) continue;
            MediaLibrary.recordTrack(v.item());
            return v.item();
        }
        return null;
    }

    public PeraTube() {
        this.campo.enviar = () -> {
            String q = this.campo.texto().strip();
            if (!q.isEmpty()) {
                this.pesquisarAgora(q);
            }
        };
    }

    @Override
    public String id() {
        return "peratube";
    }

    @Override
    public int fundo() {
        return -15790321;
    }

    @Override
    public boolean telaCheia() {
        return this.telaCheia || this.deitadoAgora();
    }

    @Override
    public boolean deitado() {
        return this.telaCheia && !this.tablet();
    }

    @Override
    public void abriu() {
        Preferencias.carregar();
        if (this.pagina == Pagina.ASSISTINDO && PeraTube.atual() == null) {
            this.pagina = Pagina.INICIO;
        }
        this.saindo = null;
        this.troca.acabar();
        this.puxandoJanela = false;
        this.morfando = false;
        this.controlesAte = Util.m_137550_() + 3000L;
    }

    @Override
    public void fechou() {
        PhoneRuntime.setWatching(false);
        this.folha = Folha.NENHUMA;
        this.folhaMola.ir(0.0f);
        this.telaCheia = false;
        this.campo.foco(false);
        this.arrastandoFolha = false;
        this.arrastandoVolume = false;
        this.arrastandoTempo = false;
        this.rolando = null;
        this.fechandoMini = false;
        this.descendoMini = false;
        this.puxandoJanela = false;
        this.morfando = false;
        this.miniSai.ir(0.0f);
    }

    @Override
    public void tick() {
        if (Util.m_137550_() - this.vistoEm > 400L) {
            PhoneRuntime.setWatching(false);
        }
        if (this.pagina == Pagina.BUSCA) {
            String q = this.campo.texto().strip();
            if (!q.equals(this.digitado)) {
                this.digitado = q;
                this.digitadoEm = Util.m_137550_();
            }
            if (!q.isEmpty() && Util.m_137550_() - this.digitadoEm >= 600L) {
                this.comecar(q);
            }
        }
        if (this.importando != null && this.importando.isDone()) {
            try {
                ImportResult r = this.importando.join();
                ArrayList<Video> l = new ArrayList<Video>();
                for (MediaItem it : r.items()) {
                    l.add(new Video(it, Midia.canal(it.url())));
                    if (l.size() < 50) continue;
                    break;
                }
                this.importados = l;
                this.erroLink = l.isEmpty() ? Component.m_237115_((String)"cinebloco.gui.tape.nothing").getString() : null;
            }
            catch (Exception e) {
                Throwable c = e.getCause() != null ? e.getCause() : e;
                this.erroLink = c.getMessage() == null ? c.toString() : c.getMessage();
                this.importados = null;
            }
            this.importando = null;
        }
        if (this.telaCheia && PeraTube.atual() == null) {
            this.telaCheia = false;
        }
    }

    @Override
    public boolean digitando() {
        return this.pagina == Pagina.BUSCA && this.saindo == null && this.campo.foco() && this.folha == Folha.NENHUMA && !this.telaCheia;
    }

    private void irPara(Pagina p, int dir) {
        if (p == this.pagina) {
            return;
        }
        this.puxandoJanela = false;
        this.morfando = false;
        this.saindo = this.pagina;
        this.pagina = p;
        this.trocaDir = dir;
        this.troca.comecar(dir);
        this.rolando = null;
        this.arrastandoVolume = false;
        this.arrastandoTempo = false;
        this.campo.foco(p == Pagina.BUSCA);
        if (p == Pagina.ASSISTINDO) {
            this.rolAssistindo.topo();
            this.rolSeguir.topo();
            this.controlesAte = Util.m_137550_() + 3000L;
        }
    }

    public void abrirAssistindo() {
        if (PeraTube.atual() == null) {
            return;
        }
        this.pagina = Pagina.ASSISTINDO;
        this.voltarPara = Pagina.INICIO;
        this.saindo = null;
        this.puxandoJanela = false;
        this.morfando = false;
        this.telaCheia = false;
        this.controlesAte = Util.m_137550_() + 3000L;
    }

    private void abrirAssistindoAgora() {
        if (this.pagina == Pagina.ASSISTINDO) {
            this.rolAssistindo.topo();
            this.rolSeguir.topo();
            return;
        }
        this.voltarPara = this.pagina;
        this.irPara(Pagina.ASSISTINDO, 2);
    }

    @Override
    public boolean voltar() {
        if (this.folha != Folha.NENHUMA) {
            this.fecharFolha();
            return true;
        }
        if (this.telaCheia) {
            this.telaCheia = false;
            return true;
        }
        if (this.pagina == Pagina.BUSCA && this.campo.foco() && !this.campo.texto().isBlank()) {
            this.campo.foco(false);
            return true;
        }
        switch (this.pagina) {
            case ASSISTINDO: {
                this.minimizar();
                break;
            }
            case BUSCA: {
                this.irPara(Pagina.INICIO, -1);
                break;
            }
            default: {
                return false;
            }
        }
        return true;
    }

    @Nullable
    private static MediaItem atual() {
        PhoneRuntime pr = PhoneRuntime.get();
        if (!pr.program().hasMedia()) {
            return null;
        }
        int i = pr.program().index();
        return i >= 0 && i < pr.items().size() ? pr.items().get(i) : null;
    }

    private void tocar(Video v) {
        String bloq = Midia.bloqueio(v.url(), this.tablet());
        if (bloq != null) {
            this.avisoErro(bloq);
            return;
        }
        Midia.lembrarCanal(v.url(), v.canal());
        PhoneRuntime.get().setPocket(false);
        PhoneRuntime.get().addNext(v.item(), true);
        MediaLibrary.recordTrack(v.item());
        if (this.pagina == Pagina.BUSCA && !this.campo.texto().isBlank()) {
            Preferencias.lembrarBusca(this.campo.texto());
        }
        this.campo.foco(false);
        this.miniFechado = -1;
        this.abrirAssistindoAgora();
    }

    private void pular(int i, String url) {
        PhoneRuntime pr = PhoneRuntime.get();
        if (i < 0 || i >= pr.items().size() || !pr.items().get(i).url().equals(url)) {
            return;
        }
        pr.control(ControlAction.JUMP, i);
        pr.control(ControlAction.PLAY, 0L);
        this.rolAssistindo.topo();
        this.rolSeguir.topo();
    }

    private void pesquisarAgora(String q) {
        this.campo.texto(q);
        this.campo.foco(false);
        this.digitado = q;
        this.digitadoEm = 0L;
        this.comecar(q);
        if (!Midia.pareceLink(q)) {
            Preferencias.lembrarBusca(q);
        }
        this.rolBusca.topo();
    }

    private void comecar(String q) {
        if (Midia.pareceLink(q)) {
            boolean importa;
            if (q.equals(this.importDe)) {
                return;
            }
            this.importDe = q;
            this.importados = null;
            this.erroLink = null;
            String url = Midia.normalizarLink(q);
            UrlPolicy.Check c = ClientPolicy.check(url);
            MusicSource src = MusicSource.detect(url);
            boolean bl = importa = src == MusicSource.SPOTIFY || src == MusicSource.APPLE || src == MusicSource.DEEZER;
            if (!importa && !c.status().usable() && c.status() != UrlPolicy.Status.NOT_ALLOWED) {
                this.erroLink = ClientPolicy.erro(c.status(), this.tablet() ? "tablet" : "fone");
                return;
            }
            this.importando = MediaImporter.load(url);
            return;
        }
        if (q.length() < 2 || q.equalsIgnoreCase(this.buscaDe)) {
            return;
        }
        this.buscaDe = q;
        this.pedidoBusca = PeraTube.buscar(q);
        this.rolBusca.topo();
    }

    @Override
    public void autotest(String acao, String arg) {
        switch (acao) {
            case "adicionar": {
                this.irPara(Pagina.BUSCA, 1);
                break;
            }
            case "digitar": {
                if (this.pagina != Pagina.BUSCA) {
                    this.irPara(Pagina.BUSCA, 1);
                }
                this.pesquisarAgora(arg);
                break;
            }
            case "escolher": {
                String q = this.campo.texto().strip();
                List<Video> l = Midia.pareceLink(q) ? this.importados : (this.pedidoBusca != null && this.pedidoBusca.pronto() ? this.pedidoBusca.res : null);
                int i = Integer.parseInt(arg);
                if (l == null || i < 0 || i >= l.size()) break;
                this.tocar(l.get(i));
                break;
            }
            case "cheia": {
                this.telaCheia = !this.telaCheia;
                break;
            }
            case "transmitir_este": {
                MediaItem cur = PeraTube.atual();
                if (cur == null) {
                    return;
                }
                this.folhaVideo = new Video(cur, Midia.canal(cur.url()));
                this.folhaFila = -1;
                this.folhaInicio = Math.max(1L, PhoneRuntime.get().positionMs(ClientClock.serverNow()));
                this.abrirFolha(Folha.TRANSMITIR);
                break;
            }
            case "transmitir": {
                List<ScreenBlockEntity> perto = Aparelhos.perto();
                int i = Integer.parseInt(arg);
                if (this.folha != Folha.TRANSMITIR || i < 0 || i >= perto.size()) break;
                this.transmitirPara(perto.get(i));
                break;
            }
        }
    }

    @Override
    public String autotestEstado() {
        return "p\u00e1gina=" + this.pagina + (this.telaCheia ? " (tela cheia)" : "") + (String)(this.folha != Folha.NENHUMA ? " folha=" + this.folha : "") + " busca=\"" + this.campo.texto() + "\"";
    }

    @Override
    public void desenhar(Tela t, int x0, int y0, int w, int h, int mx, int my, float pt) {
        this.t = t;
        this.W = w;
        this.Y0 = y0;
        this.H = h;
        this.telaH = this.alturaTela();
        this.mx = mx;
        this.my = my;
        this.zonas.limpar();
        this.areas.clear();
        this.alcaFolha = null;
        this.barraVolume = null;
        this.barraTempo = null;
        this.miniRect = null;
        this.videoRect = null;
        PhoneRuntime.setWatching(true);
        this.vistoEm = Util.m_137550_();
        if (this.telaCheia || this.deitadoAgora()) {
            this.vivo = this.folha == Folha.NENHUMA;
            MediaItem cur = PeraTube.atual();
            if (cur != null) {
                t.ret(0, 0, this.W, this.telaH, -16777216);
                this.player(cur, 0, 0, this.W, this.telaH, true);
            }
            this.folha();
            return;
        }
        if (this.morfando) {
            if (PeraTube.atual() == null) {
                this.terminarMorfe(false);
            } else if (!this.puxandoJanela && this.aberta.chegou(0.004f)) {
                this.terminarMorfe(this.aberta.alvo() >= 0.5f);
            }
        }
        if (this.morfando) {
            this.vivo = false;
            this.pagina(this.pagina == Pagina.ASSISTINDO ? this.voltarPara : this.pagina, 0, 0);
            this.morfe();
            this.folha();
            return;
        }
        if (this.saindo != null && this.troca.andando()) {
            Pagina velha = this.saindo;
            Pagina nova = this.pagina;
            this.vivo = false;
            TrocaPagina.desenhar(t, this.troca.dir(), this.troca.andamento(), this.W, this.telaH, (dx, dy) -> this.pagina(velha, dx, dy), (dx, dy) -> this.pagina(nova, dx, dy));
        } else {
            this.saindo = null;
            this.vivo = this.folha == Folha.NENHUMA;
            this.pagina(this.pagina, 0, 0);
        }
        this.folha();
    }

    private void pagina(Pagina p, int dx, int dy) {
        boolean mexe;
        boolean bl = mexe = dx != 0 || dy != 0;
        if (mexe) {
            this.t.g().m_280168_().m_85836_();
            this.t.g().m_280168_().m_252880_((float)dx, (float)dy, 0.0f);
        }
        this.t.ret(0, 0, this.W, this.telaH, -15790321);
        switch (p) {
            case INICIO: {
                this.inicio();
                break;
            }
            case BUSCA: {
                this.busca();
                break;
            }
            case ASSISTINDO: {
                this.assistindo();
            }
        }
        if (mexe) {
            this.t.g().m_280168_().m_85849_();
        }
    }

    private void zona(int x, int y, int w, int h, Runnable acao) {
        if (this.vivo) {
            this.zonas.zona(x, y, w, h, acao);
        }
    }

    private void area(int x, int y, int w, int h, Rolagem rol, boolean deitada) {
        if (this.vivo) {
            this.areas.add(new Area(x, y, w, h, rol, deitada));
        }
    }

    private boolean apertado(int x, int y, int w, int h) {
        return this.vivo && this.toqueVivo && this.toqueX >= x && this.toqueX < x + w && this.toqueY >= y && this.toqueY < y + h;
    }

    private void logo(int x, int y) {
        this.t.arred(x, y, 13, 9, 3, -52416);
        for (int j = 0; j < 5; ++j) {
            this.t.ret(x + 5, y + 2 + j, Math.min(j, 4 - j) + 1, 1, -1);
        }
        this.t.texto("PeraTube", x + 16, y + 1, -1, 1.0f);
    }

    private void pontos(int x, int y) {
        for (int j = 0; j < 3; ++j) {
            this.t.ret(x, y + j * 3, 1, 1, -5592406);
        }
    }

    private static String txt(String chave, Object ... args) {
        return Component.m_237110_((String)("cinebloco.peraos.pt." + chave), (Object[])args).getString();
    }

    private static String nomeFicha(String id) {
        return PeraTube.txt("ficha." + id, new Object[0]);
    }

    private static String sub(Video v) {
        return Midia.subtitulo(v.item(), v.canal());
    }

    private void imagem(MediaItem it, int x, int y, int w, int h, boolean video) {
        ScreenRuntime.Content c;
        ScreenRuntime.Content content = c = video ? PhoneRuntime.get().content() : null;
        if (c != null && c.width() > 0 && c.height() > 0) {
            this.t.ret(x, y, w, h, -16777216);
            float ma = (float)c.width() / (float)c.height();
            float fw = w;
            float fh = h;
            if (ma > (float)w / (float)h) {
                fh = (float)w / ma;
            } else {
                fw = (float)h * ma;
            }
            this.t.imgParte(c.texture(), (float)x + ((float)w - fw) / 2.0f, (float)y + ((float)h - fh) / 2.0f, fw, fh, 0.0f, 0.0f, c.width(), c.height(), c.width(), c.height());
        } else {
            this.capas().desenhar(this.t, Capas.de(it), x, y, w, h, -14606047, Glifo.PLAY);
        }
    }

    private void vazio(int ly0, int ly1, String msg, Glifo g) {
        int cy = ly0 + Math.max(16, (ly1 - ly0) / 2 - 30);
        g.desenhar(this.t, (float)this.W / 2.0f - 9.0f, (float)cy, 2.0f, 0x59FFFFFF);
        List<String> ls = this.t.quebrar(msg, this.W - 36, 0.6666667f, 3);
        for (int i = 0; i < ls.size(); ++i) {
            this.t.texto(ls.get(i), ((float)this.W - this.t.largura(ls.get(i), 0.6666667f)) / 2.0f, cy + 26 + i * 8, -5592406, 0.6666667f);
        }
    }

    private void esqueletos(int ly0) {
        int a = 34 + Math.round(22.0f * (0.5f + 0.5f * (float)Math.sin((double)Util.m_137550_() / 240.0)));
        int cor = a << 24 | 0xFFFFFF;
        if (this.tablet()) {
            for (int i = 0; i < 6; ++i) {
                int x = 8 + i % 3 * 104;
                int y = ly0 + 4 + i / 3 * 92;
                this.t.arred(x, y, 96, 54, 4, cor);
                this.t.arred(x, y + 58, 12, 12, 6, cor);
                this.t.ret(x + 16, y + 59, 70, 5, cor);
                this.t.ret(x + 16, y + 67, 44, 5, cor);
            }
        } else {
            int cw = this.W - 12;
            int th = Math.round((float)(cw * 9) / 16.0f);
            for (int i = 0; i < 3; ++i) {
                int y = ly0 + 4 + i * (th + 36);
                this.t.arred(6, y, cw, th, 4, cor);
                this.t.arred(6, y + th + 4, 12, 12, 6, cor);
                this.t.ret(22, y + th + 5, cw - 34, 5, cor);
                this.t.ret(22, y + th + 13, cw / 2, 5, cor);
            }
        }
    }

    private int fichaAtual() {
        if (this.ficha < 0) {
            this.ficha = 0;
        }
        return this.ficha;
    }

    private void atualizarInicio() {
        String f = FICHAS[this.fichaAtual()];
        if (f.equals("para_voce")) {
            Feed.atualizar();
        } else if (!f.equals("historico")) {
            PeraTube.esquecer(PeraTube.nomeFicha(f), SEMANA);
        }
        this.atualizandoEm = Util.m_137550_();
        this.clique();
    }

    private void inicio() {
        boolean girando;
        String f;
        this.logo(8, this.Y0 + 5);
        Glifo.BUSCA.desenhar(this.t, this.W - 17, this.Y0 + 4, -1);
        this.zona(this.W - 26, this.Y0, 26, 19, () -> this.irPara(Pagina.BUSCA, 1));
        this.fichas(this.Y0 + 21);
        boolean mini = this.temMini();
        int ly0 = this.Y0 + 35;
        int ly1 = this.Y0 + this.H - (mini && !this.tablet() ? 28 : 0);
        this.t.recortar(0, ly0, this.W, ly1 - ly0);
        this.zonas.cortar(0, ly0, this.W, ly1 - ly0);
        switch (f = FICHAS[this.fichaAtual()]) {
            case "para_voce": {
                this.paraVoce(ly0, ly1);
                break;
            }
            case "historico": {
                this.historico(ly0, ly1);
                break;
            }
            default: {
                this.topico(f, ly0, ly1);
            }
        }
        float puxado = -this.rolInicio.agora();
        boolean bl = girando = Util.m_137550_() - this.atualizandoEm < 900L;
        if (!f.equals("historico") && (puxado > 3.0f || girando)) {
            int a = girando ? 230 : Math.round(Math.min(1.0f, puxado / 24.0f) * 230.0f);
            this.t.carregando(this.W / 2, ly0 + Math.round(Math.max(8.0f, Math.min(puxado, 30.0f) / 2.0f)), a << 24 | 0xFFFFFF);
        }
        this.zonas.soltar();
        this.t.soltar();
        this.area(0, ly0, this.W, ly1 - ly0, this.rolInicio, false);
        if (mini) {
            this.mini();
        }
    }

    private void fichas(int y) {
        int sel = this.fichaAtual();
        int[] larg = new int[FICHAS.length];
        int total = 8;
        for (int i = 0; i < FICHAS.length; ++i) {
            larg[i] = (int)Math.ceil(this.t.largura(PeraTube.nomeFicha(FICHAS[i]), 0.6666667f)) + 10;
            total += larg[i] + 4;
        }
        float sc = this.rolFichas.pos(Math.max(0, (total += 4) - this.W));
        this.t.recortar(0, y - 1, this.W, 13);
        this.zonas.cortar(0, y - 1, this.W, 13);
        int x = 8 - Math.round(sc);
        for (int i = 0; i < FICHAS.length; ++i) {
            boolean s = i == sel;
            this.t.arred(x, y, larg[i], 11, 4, s ? -1 : (this.apertado(x, y, larg[i], 11) ? -12961222 : -14606047));
            this.t.texto(PeraTube.nomeFicha(FICHAS[i]), x + 5, y + 3, s ? -15790321 : -1, 0.6666667f);
            int fi = i;
            this.zona(x, y - 1, larg[i], 13, () -> {
                this.ficha = fi;
                this.rolInicio.topo();
            });
            x += larg[i] + 4;
        }
        this.zonas.soltar();
        this.t.soltar();
        this.area(0, y - 2, this.W, 15, this.rolFichas, true);
    }

    private void paraVoce(int ly0, int ly1) {
        if (!Feed.algumaPronta()) {
            if (Feed.tudoComErro()) {
                this.vazio(ly0, ly1, PeraTube.txt("erro_busca", new Object[0]), Glifo.BUSCA);
            } else {
                this.esqueletos(ly0);
            }
            return;
        }
        this.cartoes(Feed.videos(), ly0, ly1);
    }

    private void historico(int ly0, int ly1) {
        ArrayList<Video> l = new ArrayList<Video>();
        for (MediaLibrary.Entry e : MediaLibrary.history()) {
            if (e.kind != MediaLibrary.Kind.TRACK) continue;
            String c = Midia.canal(e.url);
            l.add(new Video(e.toItem(), c.isEmpty() ? e.subtitle : c));
            if (l.size() < 50) continue;
            break;
        }
        if (l.isEmpty()) {
            this.vazio(ly0, ly1, PeraTube.txt("vazio_historico", new Object[0]), Glifo.RELOGIO);
            return;
        }
        this.linhas(l, ly0, ly1, this.rolInicio);
    }

    private void topico(String f, int ly0, int ly1) {
        Pedido p = PeraTube.buscar(PeraTube.nomeFicha(f), SEMANA, 20);
        if (!p.pronto()) {
            this.esqueletos(ly0);
            return;
        }
        if (p.res == null || p.res.isEmpty()) {
            this.vazio(ly0, ly1, p.erro != null ? PeraTube.txt("erro_busca", new Object[0]) : Component.m_237110_((String)"cinebloco.gui.tape.search_none", (Object[])new Object[]{PeraTube.nomeFicha(f)}).getString(), Glifo.BUSCA);
            return;
        }
        this.cartoes(p.res, ly0, ly1);
    }

    private void cartoes(List<Video> l, int ly0, int ly1) {
        if (this.tablet()) {
            int rowH = 92;
            int linhas = (l.size() + 2) / 3;
            float sc = this.rolInicio.pos(Math.max(0, linhas * rowH + 4 - (ly1 - ly0)));
            for (int i = 0; i < l.size(); ++i) {
                int x = 8 + i % 3 * 104;
                int y = Math.round((float)(ly0 + 4 + i / 3 * rowH) - sc);
                if (y + rowH < ly0 || y > ly1) continue;
                this.cartao(l.get(i), x, y, 96);
            }
        } else {
            int cw = this.W - 12;
            int ch = Math.round((float)(cw * 9) / 16.0f) + 36;
            float sc = this.rolInicio.pos(Math.max(0, l.size() * ch + 4 - (ly1 - ly0)));
            for (int i = 0; i < l.size(); ++i) {
                int y = Math.round((float)(ly0 + 4 + i * ch) - sc);
                if (y + ch < ly0 || y > ly1) continue;
                this.cartao(l.get(i), 6, y, cw);
            }
        }
    }

    private void cartao(Video v, int x, int y, int cw) {
        int th = Math.round((float)(cw * 9) / 16.0f);
        this.capas().desenhar(this.t, Capas.de(v.item()), x, y, cw, th, -14606047, Glifo.PLAY);
        this.t.cantos(x, y, cw, th, 4, -15790321);
        if (v.item().hintMs() > 0L) {
            Midia.selo(this.t, Midia.tempo(v.item().hintMs()), x + cw - 2, y + th - 2);
        }
        Midia.avatar(this.t, PeraTube.sub(v), x, y + th + 4, 12);
        int tx = x + 16;
        int tw = cw - 16 - 8;
        List<String> ls = this.t.quebrar(Midia.titulo(v.item()), tw, 0.6666667f, 2);
        for (int j = 0; j < ls.size(); ++j) {
            this.t.texto(ls.get(j), tx, y + th + 4 + j * 7, -1, 0.6666667f);
        }
        this.t.texto(this.t.cabe(PeraTube.sub(v), tw, 0.6666667f), tx, y + th + 5 + ls.size() * 7, -5592406, 0.6666667f);
        this.pontos(x + cw - 2, y + th + 5);
        if (this.apertado(x, y, cw, th + 28)) {
            this.t.arred(x - 2, y - 2, cw + 4, th + 32, 5, 0x17FFFFFF);
        }
        this.zona(x, y, cw, th + 28, () -> this.tocar(v));
        this.zona(x + cw - 9, y + th + 1, 11, 14, () -> this.menu(v, -1));
    }

    private void linhas(List<Video> l, int ly0, int ly1, Rolagem rol) {
        int cols = this.tablet() ? 2 : 1;
        int rh = 38;
        int cw = (this.W - 12 - (cols - 1) * 8) / cols;
        int n = (l.size() + cols - 1) / cols;
        float sc = rol.pos(Math.max(0, n * rh + 4 - (ly1 - ly0)));
        for (int i = 0; i < l.size(); ++i) {
            int x = 6 + i % cols * (cw + 8);
            int y = Math.round((float)(ly0 + 2 + i / cols * rh) - sc);
            if (y + rh < ly0 || y > ly1) continue;
            Video v = l.get(i);
            this.linha(v, x, y, cw, () -> this.tocar(v), () -> this.menu(v, -1));
        }
    }

    private void linha(Video v, int x, int y, int w, Runnable tocar, Runnable menu) {
        this.capas().desenhar(this.t, Capas.de(v.item()), x, y + 3, 56, 32, -14606047, Glifo.PLAY);
        this.t.cantos(x, y + 3, 56, 32, 3, -15790321);
        if (v.item().hintMs() > 0L) {
            Midia.selo(this.t, Midia.tempo(v.item().hintMs()), x + 54, y + 33);
        }
        int tx = x + 61;
        int tw = w - 61 - 8;
        List<String> ls = this.t.quebrar(Midia.titulo(v.item()), tw, 0.6666667f, 2);
        for (int j = 0; j < ls.size(); ++j) {
            this.t.texto(ls.get(j), tx, y + 5 + j * 7, -1, 0.6666667f);
        }
        this.t.texto(this.t.cabe(PeraTube.sub(v), tw, 0.6666667f), tx, y + 7 + ls.size() * 7, -5592406, 0.6666667f);
        this.pontos(x + w - 3, y + 6);
        if (this.apertado(x, y, w, 38)) {
            this.t.arred(x - 3, y, w + 6, 38, 4, 0x17FFFFFF);
        }
        this.zona(x, y, w - 10, 38, tocar);
        this.zona(x + w - 10, y, 13, 38, menu);
    }

    private void linhaPequena(Video v, int x, int y, int w, Runnable tocar, Runnable menu) {
        this.capas().desenhar(this.t, Capas.de(v.item()), x, y + 2, 44, 25, -14606047, Glifo.PLAY);
        this.t.cantos(x, y + 2, 44, 25, 2, -15790321);
        if (v.item().hintMs() > 0L) {
            Midia.selo(this.t, Midia.tempo(v.item().hintMs()), x + 42, y + 25);
        }
        int tx = x + 48;
        int tw = w - 48 - 6;
        List<String> ls = this.t.quebrar(Midia.titulo(v.item()), tw, 0.6666667f, 2);
        for (int j = 0; j < ls.size(); ++j) {
            this.t.texto(ls.get(j), tx, y + 3 + j * 7, -1, 0.6666667f);
        }
        this.t.texto(this.t.cabe(PeraTube.sub(v), tw, 0.6666667f), tx, y + 4 + ls.size() * 7, -5592406, 0.6666667f);
        this.pontos(x + w - 2, y + 4);
        if (this.apertado(x, y, w, 31)) {
            this.t.arred(x - 2, y, w + 4, 31, 4, 0x17FFFFFF);
        }
        this.zona(x, y, w - 8, 31, tocar);
        this.zona(x + w - 8, y, 10, 31, menu);
    }

    private boolean temMini() {
        PhoneRuntime pr = PhoneRuntime.get();
        if (PeraTube.atual() == null || this.morfando) {
            return false;
        }
        if (pr.playing()) {
            this.miniFechado = -1;
        }
        return this.miniFechado != pr.program().serial();
    }

    private int[] videoCheio() {
        int[] nArray;
        if (this.tablet()) {
            int[] nArray2 = new int[4];
            nArray2[0] = 6;
            nArray2[1] = this.Y0 + 2;
            nArray2[2] = 192;
            nArray = nArray2;
            nArray2[3] = 108;
        } else {
            int[] nArray3 = new int[4];
            nArray3[0] = 0;
            nArray3[1] = this.Y0;
            nArray3[2] = this.W;
            nArray = nArray3;
            nArray3[3] = 84;
        }
        return nArray;
    }

    private int[] miniRet() {
        int[] nArray;
        if (this.tablet()) {
            int[] nArray2 = new int[4];
            nArray2[0] = this.W - 160 - 6;
            nArray2[1] = this.Y0 + this.H - 34 - 6;
            nArray2[2] = 160;
            nArray = nArray2;
            nArray2[3] = 34;
        } else {
            int[] nArray3 = new int[4];
            nArray3[0] = 0;
            nArray3[1] = this.Y0 + this.H - 28;
            nArray3[2] = this.W;
            nArray = nArray3;
            nArray3[3] = 28;
        }
        return nArray;
    }

    private int[] videoMini() {
        int[] nArray;
        int[] m = this.miniRet();
        if (this.tablet()) {
            int[] nArray2 = new int[4];
            nArray2[0] = m[0] + 3;
            nArray2[1] = m[1] + 3;
            nArray2[2] = 50;
            nArray = nArray2;
            nArray2[3] = 28;
        } else {
            int[] nArray3 = new int[4];
            nArray3[0] = m[0] + 4;
            nArray3[1] = m[1] + 3;
            nArray3[2] = 40;
            nArray = nArray3;
            nArray3[3] = 22;
        }
        return nArray;
    }

    private void mini() {
        MediaItem cur = PeraTube.atual();
        if (cur == null) {
            return;
        }
        int[] m = this.miniRet();
        float sai = Math.max(0.0f, this.miniSai.get());
        if (this.fechandoMini && sai >= (float)(m[3] + 7)) {
            this.miniFechado = PhoneRuntime.get().program().serial();
            this.fechandoMini = false;
            this.miniSai.ir(0.0f);
            return;
        }
        this.t.recortar(0, this.Y0, this.W, this.H);
        this.miniDesenho(cur, m[0], Math.round((float)m[1] + sai), m[2], m[3], 1.0f, true, true, !this.fechandoMini && !this.descendoMini && sai < 0.5f);
        this.t.soltar();
        if (this.vivo && !this.fechandoMini) {
            this.miniRect = m;
        }
    }

    private void miniDesenho(MediaItem cur, int x, int y, int w, int h, float a, boolean fundo, boolean comVideo, boolean comZonas) {
        int vh;
        PhoneRuntime pr = PhoneRuntime.get();
        boolean tab = this.tablet();
        if (fundo) {
            if (tab) {
                this.t.arred(x + 1, y + 2, w, h, 6, 0x66000000);
                this.t.arred(x, y, w, h, 6, this.apertado(x, y, w - 32, h) && comZonas ? -13882324 : -14606047);
            } else {
                this.t.ret(x, y, w, h, -14606047);
                this.t.ret(x, y, w, 1, -13750738);
                if (comZonas && this.apertado(x, y, w - 32, h)) {
                    this.t.ret(x, y + 1, w - 32, h - 1, 0x17FFFFFF);
                }
            }
        }
        int a8 = Math.round(255.0f * Mth.m_14036_((float)a, (float)0.0f, (float)1.0f));
        long dur = pr.durationMs();
        long pos = Math.max(0L, pr.positionMs(ClientClock.serverNow()));
        if (dur > 0L && a8 > 8) {
            float fr = Mth.m_14036_((float)((float)pos / (float)dur), (float)0.0f, (float)1.0f);
            if (tab) {
                this.t.ret(x + 6, y + h - 1, Math.round((float)(w - 12) * fr), 1, PeraTube.alfa(-52416, a8));
            } else {
                this.t.ret(x, y, Math.round((float)w * fr), 1, PeraTube.alfa(-52416, a8));
            }
        }
        int vx = x + (tab ? 3 : 4);
        int vy = y + 3;
        int vw = tab ? 50 : 40;
        int n = vh = tab ? 28 : 22;
        if (comVideo) {
            this.imagem(cur, vx, vy, vw, vh, true);
            this.t.cantos(vx, vy, vw, vh, 2, -14606047);
        }
        int meio = y + h / 2;
        int tx = vx + vw + 6;
        int tw = x + w - tx - 32;
        if (a8 > 8) {
            this.t.texto(this.t.cabe(Midia.titulo(cur), tw, 0.6666667f), tx, meio - 7, PeraTube.alfa(-1, a8), 0.6666667f);
            this.t.texto(this.t.cabe(Midia.subtitulo(cur, Midia.canal(cur.url())), tw, 0.6666667f), tx, meio + 1, PeraTube.alfa(-5592406, a8), 0.6666667f);
            if (pr.status() == ScreenRuntime.Status.LOADING && pr.playing()) {
                this.t.carregando(x + w - 23, meio, PeraTube.alfa(-1, a8));
            } else {
                (pr.playing() ? Glifo.PAUSA : Glifo.PLAY).desenhar(this.t, x + w - 27, meio - 4, PeraTube.alfa(-1, a8));
            }
            Glifo.FECHAR.desenhar(this.t, x + w - 14, meio - 4, PeraTube.alfa(-5592406, a8));
        }
        if (!comZonas) {
            return;
        }
        this.zona(x, y, w - 32, h, this::expandir);
        this.zona(x + w - 32, y, 16, h, () -> pr.control(ControlAction.TOGGLE, 0L));
        this.zona(x + w - 16, y, 16, h, this::fecharMini);
    }

    private static int alfa(int argb, int a8) {
        return (argb >>> 24) * a8 / 255 << 24 | argb & 0xFFFFFF;
    }

    private static int misturar(int a, int b, float f) {
        int r = Math.round(Mth.m_14179_((float)f, (float)(a >> 16 & 0xFF), (float)(b >> 16 & 0xFF)));
        int g = Math.round(Mth.m_14179_((float)f, (float)(a >> 8 & 0xFF), (float)(b >> 8 & 0xFF)));
        return 0xFF000000 | r << 16 | g << 8 | Math.round(Mth.m_14179_((float)f, (float)(a & 0xFF), (float)(b & 0xFF)));
    }

    private void fecharMini() {
        PhoneRuntime.get().control(ControlAction.PAUSE, 0L);
        this.fechandoMini = true;
        this.miniSai.alvo(this.miniRet()[3] + 8);
    }

    private void expandir() {
        if (PeraTube.atual() == null || this.morfando) {
            return;
        }
        if (this.pagina != Pagina.ASSISTINDO) {
            this.voltarPara = this.pagina;
        }
        this.campo.foco(false);
        this.morfando = true;
        this.aberta.ir(0.0f).alvo(1.0f);
    }

    private void minimizar() {
        if (this.morfando) {
            return;
        }
        if (this.pagina != Pagina.ASSISTINDO || PeraTube.atual() == null) {
            if (this.pagina == Pagina.ASSISTINDO) {
                this.irPara(this.voltarPara, -2);
            }
            return;
        }
        this.miniFechado = -1;
        this.morfando = true;
        this.aberta.ir(1.0f).alvo(0.0f);
    }

    private void comecarPuxar(int y0, float p0) {
        this.morfando = true;
        this.puxandoJanela = true;
        this.puxaY0 = y0;
        this.puxaP0 = p0;
        this.miniFechado = -1;
        this.aberta.segurar(p0);
    }

    private float distanciaJanela() {
        return Math.max(40, this.videoMini()[1] - this.videoCheio()[1]);
    }

    private void terminarMorfe(boolean abriu) {
        this.puxandoJanela = false;
        this.morfando = false;
        this.aberta.ir(abriu ? 1.0f : 0.0f);
        if (abriu && this.pagina != Pagina.ASSISTINDO) {
            this.pagina = Pagina.ASSISTINDO;
            this.rolAssistindo.topo();
            this.rolSeguir.topo();
            this.controlesAte = Util.m_137550_() + 3000L;
        } else if (!abriu && this.pagina == Pagina.ASSISTINDO) {
            this.pagina = this.voltarPara;
        }
    }

    private void morfe() {
        float ma;
        MediaItem cur = PeraTube.atual();
        if (cur == null) {
            return;
        }
        float p = Mth.m_14036_((float)this.aberta.get(), (float)0.0f, (float)1.0f);
        int[] m = this.miniRet();
        int[] vf = this.videoCheio();
        int[] vm = this.videoMini();
        if (p > 0.002f) {
            this.t.ret(0, this.Y0, this.W, this.H, Math.round(0.6f * p * 255.0f) << 24);
        }
        int jx = Math.round(Mth.m_14179_((float)p, (float)m[0], (float)0.0f));
        int jy = Math.round(Mth.m_14179_((float)p, (float)m[1], (float)this.Y0));
        int jw = Math.round(Mth.m_14179_((float)p, (float)m[2], (float)this.W));
        int jh = Math.round(Mth.m_14179_((float)p, (float)m[3], (float)this.H));
        int cor = PeraTube.misturar(-14606047, -15790321, p);
        int r = Math.round((float)(this.tablet() ? 6 : 0) * (1.0f - p));
        if (this.tablet() && p < 0.6f) {
            this.t.arred(jx + 1, jy + 2, jw, jh, r, Math.round(102.0f * (1.0f - p / 0.6f)) << 24);
        }
        this.t.arred(jx, jy, jw, jh, r, cor);
        float da = Mth.m_14036_((float)((p - 0.4f) / 0.6f), (float)0.0f, (float)1.0f);
        if (da > 0.01f) {
            this.t.recortar(jx, jy, jw, jh);
            PoseStack ps = this.t.g().m_280168_();
            ps.m_85836_();
            ps.m_252880_((float)jx, (float)(jy - this.Y0), 0.0f);
            this.semPlayer = true;
            this.assistindo();
            this.semPlayer = false;
            ps.m_85849_();
            if (da < 0.999f) {
                this.t.ret(jx, jy, jw, jh, Math.round((1.0f - da) * 255.0f) << 24 | cor & 0xFFFFFF);
            }
            this.t.soltar();
        }
        int ix = Math.round(Mth.m_14179_((float)p, (float)vm[0], (float)vf[0]));
        int iy = Math.round(Mth.m_14179_((float)p, (float)vm[1], (float)vf[1]));
        int iw = Math.round(Mth.m_14179_((float)p, (float)vm[2], (float)vf[2]));
        int ih = Math.round(Mth.m_14179_((float)p, (float)vm[3], (float)vf[3]));
        this.imagem(cur, ix, iy, iw, ih, true);
        if (p < 0.5f) {
            this.t.cantos(ix, iy, iw, ih, 2, cor);
        }
        if ((ma = Mth.m_14036_((float)((0.35f - p) / 0.35f), (float)0.0f, (float)1.0f)) > 0.01f) {
            this.miniDesenho(cur, jx, jy, jw, jh, ma, false, false, false);
        }
    }

    private void busca() {
        Glifo.VOLTAR.desenhar(this.t, 5.0f, this.Y0 + 5, -1);
        this.zona(0, this.Y0, 17, 19, () -> this.irPara(Pagina.INICIO, -1));
        int fx = 18;
        int fw = this.W - 24;
        String q = this.campo.texto();
        this.t.arred(fx, this.Y0 + 3, fw, 13, 6, this.campo.foco() ? -14013910 : -14606047);
        int cw = fw - 7 - (q.isEmpty() ? 7 : 17);
        this.campo.desenhar(this.t, fx + 7, this.Y0 + 3, cw, 13, PeraTube.txt("pesquisar", new Object[0]), -1, -52416);
        this.zona(fx, this.Y0 + 2, fw, 15, () -> this.campo.tocar(this.t, this.ultimoX));
        if (!q.isEmpty()) {
            this.t.xis(fx + fw - 11, this.Y0 + 7, 5, -5592406);
            this.zona(fx + fw - 16, this.Y0 + 2, 16, 15, () -> {
                this.campo.texto("");
                this.campo.foco(true);
            });
        }
        boolean mini = this.temMini();
        int ly0 = this.Y0 + 20;
        int ly1 = this.Y0 + this.H - (mini && !this.tablet() ? 28 : 0);
        this.t.recortar(0, ly0, this.W, ly1 - ly0);
        this.zonas.cortar(0, ly0, this.W, ly1 - ly0);
        String s = q.strip();
        if (s.isEmpty()) {
            this.recentes(ly0, ly1);
        } else {
            this.resultados(s, ly0, ly1);
        }
        this.zonas.soltar();
        this.t.soltar();
        this.area(0, ly0, this.W, ly1 - ly0, this.rolBusca, false);
        if (mini) {
            this.mini();
        }
    }

    private void recentes(int ly0, int ly1) {
        int y;
        List<String> b = Preferencias.buscas;
        if (b.isEmpty()) {
            this.vazio(ly0, ly1, PeraTube.txt("dica_busca", new Object[0]), Glifo.BUSCA);
            return;
        }
        this.t.texto(PeraTube.txt("recentes", new Object[0]), 8.0f, ly0 + 4, -5592406, 0.6666667f);
        for (int i = 0; i < b.size() && (y = ly0 + 13 + i * 16) <= ly1; ++i) {
            String q = b.get(i);
            if (this.apertado(0, y, this.W - 22, 16)) {
                this.t.ret(0, y, this.W, 16, 0x17FFFFFF);
            }
            Glifo.RELOGIO.desenhar(this.t, 8.0f, y + 3, -5592406);
            this.t.texto(this.t.cabe(q, this.W - 24 - 24, 0.6666667f), 24.0f, y + 5, -1, 0.6666667f);
            int ax = this.W - 13;
            int ay = y + 5;
            this.t.ret(ax, ay, 3, 1, -5592406);
            this.t.ret(ax, ay, 1, 3, -5592406);
            for (int j = 1; j < 4; ++j) {
                this.t.ret(ax + j, ay + j, 1, 1, -5592406);
            }
            this.zona(0, y, this.W - 22, 16, () -> this.pesquisarAgora(q));
            this.zona(this.W - 22, y, 22, 16, () -> {
                this.campo.texto(q + " ");
                this.campo.foco(true);
            });
        }
    }

    private void resultados(String s, int ly0, int ly1) {
        Pedido p;
        if (Midia.pareceLink(s)) {
            if (s.equals(this.importDe) && this.importados != null && !this.importados.isEmpty()) {
                this.linhas(this.importados, ly0, ly1, this.rolBusca);
            } else if (s.equals(this.importDe) && this.erroLink != null) {
                this.vazio(ly0, ly1, this.erroLink, Glifo.FECHAR);
            } else if (s.equals(this.importDe) && this.importando != null) {
                this.t.carregando(this.W / 2, ly0 + 30, -5592406);
            } else {
                this.pesquisarPor(s, ly0);
            }
            return;
        }
        Pedido pedido = p = this.pedidoBusca != null && this.buscaDe.equalsIgnoreCase(s) ? this.pedidoBusca : null;
        if (p == null) {
            this.pesquisarPor(s, ly0);
            return;
        }
        if (!p.pronto()) {
            this.t.carregando(this.W / 2, ly0 + 30, -5592406);
            return;
        }
        if (p.res == null || p.res.isEmpty()) {
            this.vazio(ly0, ly1, p.erro != null ? PeraTube.txt("erro_busca", new Object[0]) : Component.m_237110_((String)"cinebloco.gui.tape.search_none", (Object[])new Object[]{s}).getString(), Glifo.BUSCA);
            return;
        }
        this.linhas(p.res, ly0, ly1, this.rolBusca);
    }

    private void pesquisarPor(String s, int y) {
        if (this.apertado(0, y + 2, this.W, 16)) {
            this.t.ret(0, y + 2, this.W, 16, 0x17FFFFFF);
        }
        Glifo.BUSCA.desenhar(this.t, 8.0f, y + 5, -5592406);
        this.t.texto(this.t.cabe(PeraTube.txt("pesquisar_por", s), this.W - 30, 0.6666667f), 24.0f, y + 7, -1, 0.6666667f);
        this.zona(0, y + 2, this.W, 16, () -> this.pesquisarAgora(s));
    }

    private void assistindo() {
        MediaItem cur = PeraTube.atual();
        if (cur == null) {
            this.vazio(this.Y0, this.Y0 + this.H, PeraTube.txt("nada_tocando", new Object[0]), Glifo.PLAY);
            this.zona(0, this.Y0, this.W, this.H, () -> this.irPara(this.voltarPara, -2));
            return;
        }
        if (this.tablet()) {
            int vx = 6;
            int vy = this.Y0 + 2;
            int vw = 192;
            int vh = 108;
            this.info(cur, 6, vy + vh + 4, vw);
            int rx = 206;
            int rw = this.W - 6 - rx;
            this.aSeguirCabecalho(rx, this.Y0 + 4, rw);
            int ly0 = this.Y0 + 14;
            int ly1 = this.Y0 + this.H;
            this.t.recortar(rx - 3, ly0, rw + 6, ly1 - ly0);
            this.zonas.cortar(rx - 3, ly0, rw + 6, ly1 - ly0);
            float sc = this.rolSeguir.pos(this.maxAssistindo);
            int alt = this.aSeguir(cur, rx, Math.round((float)(ly0 + 1) - sc), rw, ly0, ly1, true);
            this.maxAssistindo = Math.max(0, alt + 4 - (ly1 - ly0));
            this.zonas.soltar();
            this.t.soltar();
            this.area(rx - 3, ly0, rw + 6, ly1 - ly0, this.rolSeguir, false);
            if (!this.semPlayer) {
                this.player(cur, vx, vy, vw, vh, false);
            }
            if (this.vivo) {
                this.videoRect = new int[]{vx, vy, vw, vh};
            }
        } else {
            int y0;
            int vh = 84;
            int ly0 = this.Y0 + vh;
            int ly1 = this.Y0 + this.H;
            this.t.recortar(0, ly0, this.W, ly1 - ly0);
            this.zonas.cortar(0, ly0, this.W, ly1 - ly0);
            float sc = this.rolAssistindo.pos(this.maxAssistindo);
            int y = y0 = Math.round((float)(ly0 + 4) - sc);
            y += this.info(cur, 8, y, this.W - 16);
            this.t.ret(0, y + 2, this.W, 1, -13750738);
            this.aSeguirCabecalho(8, y + 7, this.W - 16);
            y += 16;
            y += this.aSeguir(cur, 6, y, this.W - 12, ly0, ly1, false);
            this.maxAssistindo = Math.max(0, y + 4 - y0 - (ly1 - ly0));
            this.zonas.soltar();
            this.t.soltar();
            this.area(0, ly0, this.W, ly1 - ly0, this.rolAssistindo, false);
            if (!this.semPlayer) {
                this.player(cur, 0, this.Y0, this.W, vh, false);
            }
            if (this.vivo) {
                this.videoRect = new int[]{0, this.Y0, this.W, vh};
            }
        }
    }

    private int info(MediaItem cur, int x, int y, int w) {
        PhoneRuntime pr = PhoneRuntime.get();
        List<String> ls = this.t.quebrar(Midia.titulo(cur), w, 1.0f, 2);
        for (int j = 0; j < ls.size(); ++j) {
            this.t.texto(ls.get(j), x, y + j * 10, -1, 1.0f);
        }
        int yy = y + ls.size() * 10 + 2;
        long dur = pr.durationMs();
        String sub = Midia.subtitulo(cur, Midia.canal(cur.url())) + (String)(dur > 0L ? " \u00b7 " + Midia.tempo(dur) : "");
        this.t.texto(this.t.cabe(sub, w, 0.6666667f), x, yy, -5592406, 0.6666667f);
        int px = x;
        px += this.pilula(px, yy += 10, Glifo.TRANSMITIR, PeraTube.txt("transmitir", new Object[0]), false, () -> {
            this.folhaVideo = new Video(cur, Midia.canal(cur.url()));
            this.folhaFila = -1;
            this.folhaInicio = Math.max(1L, pr.positionMs(ClientClock.serverNow()));
            this.abrirFolha(Folha.TRANSMITIR);
        }) + 4;
        boolean rep = pr.repeating();
        this.pilula(px, yy, Glifo.REPETIR, PeraTube.txt("repetir", new Object[0]), rep, () -> {
            pr.setRepeating(!rep);
            if (rep) {
                this.aviso(Glifo.REPETIR, -7434605, Glifo.FECHAR, -7434605);
            } else {
                this.aviso(Glifo.REPETIR, -16087809, Glifo.CHECK, -13577896);
            }
        });
        this.volume(x, yy += 20, w);
        return (yy += 13) - y;
    }

    private int pilula(int x, int y, Glifo g, String texto, boolean ativo, Runnable acao) {
        int w = (int)Math.ceil(this.t.largura(texto, 0.6666667f)) + 22;
        boolean ap = this.apertado(x, y, w, 14);
        this.t.arred(x, y, w, 14, 6, ativo ? -1 : (ap ? -12961222 : -14606047));
        int cor = ativo ? -15790321 : -1;
        g.desenhar(this.t, x + 4, y + 3, cor);
        this.t.texto(texto, x + 16, y + 5, cor, 0.6666667f);
        this.zona(x, y - 1, w, 16, acao);
        return w;
    }

    private void volume(int x, int y, int w) {
        PhoneRuntime pr = PhoneRuntime.get();
        boolean mudo = pr.isMuted();
        (mudo ? Glifo.MUDO : Glifo.VOLUME).desenhar(this.t, x, y, -5592406);
        this.zona(x - 3, y - 3, 15, 15, () -> pr.control(ControlAction.MUTE, 0L));
        int bx = x + 14;
        int bw = w - 16;
        float f = mudo ? 0.0f : pr.volume();
        this.t.ret(bx, y + 4, bw, 1, 0x40FFFFFF);
        this.t.ret(bx, y + 4, Math.round((float)bw * f), 1, -1);
        this.t.arred(bx + Math.round((float)bw * f) - 2, y + 2, 5, 5, 2, -1);
        this.volX = bx;
        this.volW = bw;
        if (this.vivo) {
            this.barraVolume = new int[]{bx - 4, y - 3, bw + 8, 15};
        }
    }

    private void mudarVolume(int px) {
        float f = Mth.m_14036_((float)((float)(px - this.volX) / (float)Math.max(1, this.volW)), (float)0.0f, (float)1.0f);
        PhoneRuntime.get().control(ControlAction.VOLUME, Math.round(f * 100.0f));
    }

    private void aSeguirCabecalho(int x, int y, int w) {
        this.t.texto(PeraTube.txt("a_seguir", new Object[0]), x, y, -5592406, 0.6666667f);
        boolean on = Preferencias.automatico;
        String a = PeraTube.txt("automatico", new Object[0]);
        int sx = x + w - 14;
        int lw = (int)Math.ceil(this.t.largura(a, 0.6666667f));
        this.t.texto(a, sx - 4 - lw, y, -5592406, 0.6666667f);
        this.t.arred(sx, y - 1, 14, 7, 3, on ? -52416 : -11908534);
        this.t.arred(on ? sx + 8 : sx + 1, y, 5, 5, 2, -1);
        this.zona(sx - 6 - lw, y - 4, lw + 22, 13, () -> {
            Preferencias.automatico = !Preferencias.automatico;
            Preferencias.salvar();
        });
    }

    private int aSeguir(MediaItem cur, int x, int y, int w, int ly0, int ly1, boolean pequena) {
        int ry;
        PhoneRuntime pr = PhoneRuntime.get();
        List<MediaItem> fila = pr.items();
        int idx = pr.program().index();
        int rh = pequena ? 31 : 38;
        int n = 0;
        HashSet<String> ja = new HashSet<String>();
        for (MediaItem m : fila) {
            ja.add(PeraTube.chave(m.url()));
        }
        for (int i = idx + 1; i < fila.size(); ++i) {
            MediaItem m;
            m = fila.get(i);
            Video v = new Video(m, Midia.canal(m.url()));
            ry = y + n * rh;
            int fi = i;
            if (ry + rh >= ly0 && ry <= ly1) {
                if (pequena) {
                    this.linhaPequena(v, x, ry, w, () -> this.pular(fi, m.url()), () -> this.menu(v, fi));
                } else {
                    this.linha(v, x, ry, w, () -> this.pular(fi, m.url()), () -> this.menu(v, fi));
                }
            }
            ++n;
        }
        Pedido p = PeraTube.parecidos(cur);
        if (p != null && !p.pronto()) {
            this.t.carregando(x + w / 2, y + n * rh + 12, -5592406);
            return n * rh + 24;
        }
        if (p != null && p.res != null) {
            for (Video v : p.res) {
                if (ja.contains(PeraTube.chave(v.url()))) continue;
                ry = y + n * rh;
                if (ry + rh >= ly0 && ry <= ly1) {
                    if (pequena) {
                        this.linhaPequena(v, x, ry, w, () -> this.tocar(v), () -> this.menu(v, -1));
                    } else {
                        this.linha(v, x, ry, w, () -> this.tocar(v), () -> this.menu(v, -1));
                    }
                }
                ++n;
            }
        }
        return n * rh;
    }

    private boolean controles(PhoneRuntime pr) {
        return !pr.playing() || Util.m_137550_() < this.controlesAte || this.arrastandoTempo;
    }

    private void player(MediaItem cur, int x, int y, int w, int h, boolean cheia) {
        int by;
        float frac;
        PhoneRuntime pr = PhoneRuntime.get();
        if (!cheia) {
            this.t.ret(x, y, w, h, -16777216);
        }
        this.imagem(cur, x, y, w, h, true);
        this.pulo(x, y, w, h);
        ScreenRuntime.Status st = pr.status();
        boolean ctl = this.controles(pr);
        boolean carregando = st == ScreenRuntime.Status.LOADING && pr.playing();
        long dur = pr.durationMs();
        long pos = Math.max(0L, pr.positionMs(ClientClock.serverNow()));
        float f = this.arrastandoTempo ? this.fracTempo : (frac = dur > 0L ? Mth.m_14036_((float)((float)pos / (float)dur), (float)0.0f, (float)1.0f) : 0.0f);
        int n = cheia ? y + h - (this.deitadoAgora() ? 14 : 22) : (by = y + h - 2);
        if (ctl) {
            this.t.ret(x, y, w, h, 0x73000000);
            this.zona(x, y, w, h, () -> this.tocouVideo(x, w, true));
            int cx = x + w / 2;
            int cy = y + h / 2;
            Glifo.ANTERIOR.desenhar(this.t, cx - 34, cy - 4, -1);
            this.zona(cx - 40, cy - 10, 22, 20, () -> {
                pr.control(ControlAction.PREV, 0L);
                this.controlesAte = Util.m_137550_() + 3000L;
            });
            this.t.arred(cx - 12, cy - 12, 24, 24, 12, this.apertado(cx - 12, cy - 12, 24, 24) ? Integer.MIN_VALUE : 0x59000000);
            if (carregando) {
                this.t.carregando(cx, cy, -1);
            } else {
                (pr.playing() ? Glifo.PAUSA : Glifo.PLAY).desenhar(this.t, (float)(cx - 9), (float)(cy - 9), 2.0f, -1);
            }
            this.zona(cx - 13, cy - 13, 26, 26, () -> {
                pr.control(ControlAction.TOGGLE, 0L);
                this.controlesAte = Util.m_137550_() + 3000L;
            });
            boolean temProx = pr.program().index() < pr.items().size() - 1;
            Glifo.PROXIMO.desenhar(this.t, cx + 25, cy - 4, temProx ? -1 : 0x59FFFFFF);
            if (temProx) {
                this.zona(cx + 18, cy - 10, 22, 20, () -> {
                    pr.control(ControlAction.NEXT, 0L);
                    this.controlesAte = Util.m_137550_() + 3000L;
                });
            }
            if (cheia) {
                this.t.texto(this.t.cabe(Midia.titulo(cur), w - 40, 1.0f), x + 10, y + 8, -1, 1.0f);
            } else {
                Glifo.BAIXO.desenhar(this.t, x + 5, y + 4, -1);
                this.zona(x, y, 20, 18, this::minimizar);
            }
            String tempo = Midia.tempo(this.arrastandoTempo ? (long)(frac * (float)dur) : pos) + (String)(dur > 0L ? " / " + Midia.tempo(dur) : "");
            this.t.texto(tempo, x + (cheia ? 10 : 6), by - 10, -1, 0.6666667f);
            (cheia ? Glifo.SAIR_TELA_CHEIA : Glifo.TELA_CHEIA).desenhar(this.t, x + w - (cheia ? 19 : 14), by - 12, -1);
            this.zona(x + w - (cheia ? 24 : 18), by - 16, 20, 16, () -> {
                this.telaCheia = !this.telaCheia;
                this.controlesAte = Util.m_137550_() + 3000L;
            });
        } else {
            if (carregando) {
                this.t.carregando(x + w / 2, y + h / 2, -1);
            }
            this.zona(x, y, w, h, () -> this.tocouVideo(x, w, false));
        }
        if (st == ScreenRuntime.Status.ERROR) {
            String m = Component.m_237110_((String)"cinebloco.screen.error", (Object[])new Object[]{""}).getString();
            this.t.texto(this.t.cabe(m, w - 12, 0.6666667f), x + 6, (float)y + (float)h / 2.0f + 16.0f, -38037, 0.6666667f);
        }
        if (!cheia || ctl) {
            int bx = x + (cheia ? 10 : 0);
            int bw = w - (cheia ? 20 : 0);
            this.t.ret(bx, by, bw, 2, 0x40FFFFFF);
            this.t.ret(bx, by, Math.round((float)bw * frac), 2, -52416);
            if (ctl && dur > 0L) {
                this.t.arred(bx + Math.round((float)bw * frac) - 2, by - 1, 5, 4, 2, -52416);
                if (this.vivo) {
                    this.barraTempo = new int[]{bx, by - 6, bw, 11};
                }
            }
        }
        if (this.arrastandoTempo && dur > 0L) {
            String s = Midia.tempo((long)(frac * (float)dur));
            int lw = (int)Math.ceil(this.t.largura(s, 1.0f));
            this.t.arred(x + (w - lw) / 2 - 5, y + h / 2 - 22, lw + 10, 12, 5, -1291845632);
            this.t.texto(s, (float)x + (float)(w - lw) / 2.0f, (float)y + (float)h / 2.0f - 20.0f, -1, 1.0f);
        }
    }

    private void tocouVideo(int x, int w, boolean ctl) {
        int lado;
        long agora = Util.m_137550_();
        int n = this.ultimoX < x + w / 3 ? -1 : (lado = this.ultimoX >= x + w - w / 3 ? 1 : 0);
        if (lado != 0 && lado == this.ladoToqueVideo && agora - this.ultimoToqueVideo < 320L) {
            PhoneRuntime pr = PhoneRuntime.get();
            long dur = pr.durationMs();
            long pos = Math.max(0L, pr.positionMs(ClientClock.serverNow()));
            long alvo = Math.max(0L, pos + (long)lado * 10000L);
            if (dur > 0L) {
                alvo = Math.min(alvo, Math.max(0L, dur - 500L));
            }
            pr.control(ControlAction.SEEK, alvo);
            this.puloSeg = this.puloLado == lado && agora - this.puloEm < 900L ? this.puloSeg + 10 : 10;
            this.puloLado = lado;
            this.puloEm = agora;
            this.ultimoToqueVideo = agora;
            this.controlesAte = 0L;
            return;
        }
        this.ultimoToqueVideo = agora;
        this.ladoToqueVideo = lado;
        this.controlesAte = ctl ? 0L : agora + 3000L;
    }

    private void pulo(int x, int y, int w, int h) {
        long d = Util.m_137550_() - this.puloEm;
        if (d < 0L || d > 700L) {
            return;
        }
        float a = d < 120L ? (float)d / 120.0f : 1.0f - (float)Math.max(0L, d - 450L) / 250.0f;
        int lw = w / 3;
        int ex = lw / 2;
        this.t.recortar(x, y, w, h);
        this.t.arred(this.puloLado < 0 ? x - ex : x + w - lw, y - h / 6, lw + ex, h + h / 3, h, Math.round(64.0f * a) << 24 | 0xFFFFFF);
        this.t.soltar();
        int ta = Math.round(240.0f * a);
        if (ta < 9) {
            return;
        }
        String s = (this.puloLado < 0 ? "\u00ab " : "") + this.puloSeg + " s" + (this.puloLado > 0 ? " \u00bb" : "");
        float cx = this.puloLado < 0 ? (float)x + (float)lw / 2.0f : (float)(x + w) - (float)lw / 2.0f;
        this.t.texto(s, cx - this.t.largura(s, 0.6666667f) / 2.0f, (float)y + (float)h / 2.0f - 2.0f, ta << 24 | 0xFFFFFF, 0.6666667f);
    }

    private void menu(Video v, int fila) {
        this.folhaVideo = v;
        this.folhaFila = fila;
        this.folhaInicio = 0L;
        this.abrirFolha(Folha.ACOES);
    }

    private void abrirFolha(Folha f) {
        this.folha = f;
        this.ultimaFolha = f;
        this.arrastoFolha = 0.0f;
        this.folhaMola.alvo(1.0f);
        this.rolFolha.topo();
        this.campo.foco(false);
    }

    private void fecharFolha() {
        this.folha = Folha.NENHUMA;
        this.arrastandoFolha = false;
        this.folhaMola.soltar(0.0f);
    }

    private int alturaFolha(Folha f) {
        if (f == Folha.TRANSMITIR) {
            int n = Math.max(1, Math.min(4, Aparelhos.perto().size()));
            return 52 + n * 24 + 16;
        }
        return 116;
    }

    private void folha() {
        float s = Math.max(0.0f, this.folhaMola.get());
        Video v = this.folhaVideo;
        if (s < 0.01f || v == null) {
            if (s < 0.01f) {
                this.arrastoFolha = 0.0f;
            }
            return;
        }
        boolean viva = this.folha != Folha.NENHUMA && s > 0.6f;
        this.t.ret(0, 0, this.W, this.telaH, Math.round(s * 140.0f) << 24);
        int sw = this.tablet() ? 220 : this.W;
        int sx = (this.W - sw) / 2;
        int sh = this.alturaFolha(this.ultimaFolha);
        int sy = this.telaH - Math.round((float)sh * s);
        this.t.arred(sx, sy, sw, sh + 10, 8, -14803423);
        this.t.arred(sx + sw / 2 - 12, sy + 4, 24, 2, 1, 0x4DFFFFFF);
        boolean antes = this.vivo;
        this.vivo = viva;
        if (viva) {
            this.zona(0, 0, this.W, this.telaH, this::fecharFolha);
            this.zona(sx, sy, sw, sh + 10, () -> {});
            this.alcaFolha = new int[]{sx, sy, sw, 12};
        }
        if (this.ultimaFolha == Folha.TRANSMITIR) {
            this.folhaTransmitir(v, sx, sy, sw, sh);
        } else {
            this.folhaAcoes(v, sx, sy, sw);
        }
        this.vivo = antes;
    }

    private void cabecaFolha(Video v, int sx, int y, int sw, String linha2) {
        this.capas().desenhar(this.t, Capas.de(v.item()), sx + 8, y, 32, 18, -14606047, Glifo.PLAY);
        this.t.cantos(sx + 8, y, 32, 18, 2, -14803423);
        this.t.texto(this.t.cabe(Midia.titulo(v.item()), sw - 56, 0.6666667f), sx + 46, y + 3, -1, 0.6666667f);
        this.t.texto(this.t.cabe(linha2, sw - 56, 0.6666667f), sx + 46, y + 11, -5592406, 0.6666667f);
    }

    private void folhaAcoes(Video v, int sx, int sy, int sw) {
        this.cabecaFolha(v, sx, sy + 12, sw, PeraTube.sub(v));
        this.t.ret(sx + 8, sy + 35, sw - 16, 1, -13750738);
        int y = sy + 38;
        this.acao(sx, y, sw, Glifo.PLAY, PeraTube.txt("tocar_agora", new Object[0]), () -> {
            this.fecharFolha();
            if (this.folhaFila >= 0) {
                this.pular(this.folhaFila, v.url());
            } else {
                this.tocar(v);
            }
        });
        y += 20;
        if (this.folhaFila >= 0) {
            int fi = this.folhaFila;
            this.acao(sx, y, sw, Glifo.LIXO, PeraTube.txt("tirar_da_fila", new Object[0]), () -> {
                PhoneRuntime pr = PhoneRuntime.get();
                if (fi < pr.items().size() && pr.items().get(fi).url().equals(v.url())) {
                    pr.remove(fi);
                }
                this.fecharFolha();
                this.aviso(Glifo.FILA, -1, Glifo.LIXO, -47814);
            });
        } else {
            this.acao(sx, y, sw, Glifo.FILA, PeraTube.txt("tocar_a_seguir", new Object[0]), () -> {
                String bloq = Midia.bloqueio(v.url(), this.tablet());
                this.fecharFolha();
                if (bloq != null) {
                    this.avisoErro(bloq);
                    return;
                }
                Midia.lembrarCanal(v.url(), v.canal());
                PhoneRuntime.get().addNext(v.item(), false);
                this.miniFechado = -1;
                this.aviso(Glifo.FILA, -1, Glifo.CHECK, -13577896);
            });
        }
        this.acao(sx, y += 20, sw, Glifo.TRANSMITIR, PeraTube.txt("transmitir", new Object[0]), () -> {
            MediaItem cur = PeraTube.atual();
            PhoneRuntime pr = PhoneRuntime.get();
            this.folhaInicio = cur != null && cur.url().equals(v.url()) ? Math.max(1L, pr.positionMs(ClientClock.serverNow())) : 0L;
            this.abrirFolha(Folha.TRANSMITIR);
        });
    }

    private void acao(int sx, int y, int sw, Glifo g, String texto, Runnable run) {
        if (this.apertado(sx, y, sw, 20)) {
            this.t.ret(sx, y, sw, 20, 0x17FFFFFF);
        }
        g.desenhar(this.t, sx + 10, y + 5, -1);
        this.t.texto(texto, sx + 26, y + 7, -1, 0.6666667f);
        this.zona(sx, y, sw, 20, run);
    }

    private void folhaTransmitir(Video v, int sx, int sy, int sw, int sh) {
        this.t.texto(Component.m_237115_((String)"cinebloco.phone.cast_to").getString(), sx + 8, sy + 11, -1, 1.0f);
        String l2 = this.folhaInicio > 0L ? Component.m_237110_((String)"cinebloco.phone.cast_from", (Object[])new Object[]{Midia.tempo(this.folhaInicio)}).getString() : PeraTube.sub(v);
        this.cabecaFolha(v, sx, sy + 24, sw, l2);
        this.t.ret(sx + 8, sy + 47, sw - 16, 1, -13750738);
        List<ScreenBlockEntity> l = Aparelhos.perto();
        int ly0 = sy + 50;
        int ly1 = sy + sh - 14;
        if (l.isEmpty()) {
            this.t.texto(this.t.cabe(Component.m_237115_((String)"cinebloco.phone.none").getString(), sw - 16, 0.6666667f), sx + 8, ly0 + 8, -5592406, 0.6666667f);
            return;
        }
        this.t.recortar(sx, ly0, sw, ly1 - ly0);
        this.zonas.cortar(sx, ly0, sw, ly1 - ly0);
        float sc = this.rolFolha.pos(Math.max(0, l.size() * 24 + 2 - (ly1 - ly0)));
        for (int i = 0; i < l.size(); ++i) {
            int y = Math.round((float)(ly0 + 1 + i * 24) - sc);
            if (y + 24 < ly0 || y > ly1) continue;
            ScreenBlockEntity be = l.get(i);
            if (this.apertado(sx, y, sw, 24)) {
                this.t.ret(sx, y, sw, 24, 0x17FFFFFF);
            }
            this.t.arred(sx + 8, y + 3, 18, 18, 5, Aparelhos.cor(be.type()));
            Aparelhos.glifo(be.type()).desenhar(this.t, (float)(sx + 8) + 4.6666665f, (float)(y + 3) + 4.6666665f, -1);
            String d = Math.round(Aparelhos.distancia(be)) + " m";
            int dw = (int)Math.ceil(this.t.largura(d, 0.6666667f));
            this.t.texto(this.t.cabe(be.displayName().getString(), sw - 32 - dw - 14, 0.6666667f), sx + 32, y + 5, -1, 0.6666667f);
            this.t.texto(this.t.cabe(Aparelhos.status(be), sw - 32 - 10, 0.6666667f), sx + 32, y + 13, -5592406, 0.6666667f);
            this.t.texto(d, sx + sw - 8 - dw, y + 5, -5592406, 0.6666667f);
            this.zona(sx, y, sw, 24, () -> this.transmitirPara(be));
        }
        this.zonas.soltar();
        this.t.soltar();
        if (this.vivo) {
            this.areas.add(new Area(sx, ly0, sw, ly1 - ly0, this.rolFolha, false));
        }
    }

    private void transmitirPara(ScreenBlockEntity be) {
        Video v = this.folhaVideo;
        if (v == null) {
            return;
        }
        String bloq = Midia.bloqueio(v.url(), this.tablet());
        if (bloq != null) {
            this.avisoErro(bloq);
            return;
        }
        long inicio = this.folhaInicio;
        CBNetwork.sendToServer(new C2SPhoneCast(be.m_58899_(), v.item(), inicio));
        MediaLibrary.recordTrack(v.item());
        PhoneRuntime pr = PhoneRuntime.get();
        if (inicio > 0L && pr.playing() && v.url().equals(pr.program().currentUrl())) {
            pr.control(ControlAction.PAUSE, 0L);
        }
        this.fecharFolha();
        this.aviso(Glifo.TRANSMITIR, -16087809, be.displayName().getString());
    }

    @Override
    public boolean apertou(int x, int y) {
        this.toqueX = x;
        this.toqueY = y;
        this.toqueVivo = true;
        this.toqueParou = false;
        this.rolando = null;
        this.descendoMini = false;
        this.desceuCheia = false;
        this.subiuVideo = false;
        this.toqueNoMini = false;
        this.toqueNoVideo = false;
        if (this.folha != Folha.NENHUMA) {
            if (this.alcaFolha != null && x >= this.alcaFolha[0] && x < this.alcaFolha[0] + this.alcaFolha[2] && y >= this.alcaFolha[1] - 4 && y < this.alcaFolha[1] + this.alcaFolha[3]) {
                this.arrastandoFolha = true;
                return true;
            }
        } else {
            if (this.barraTempo != null && PeraTube.dentro(this.barraTempo, x, y)) {
                this.arrastandoTempo = true;
                this.fracTempo = Mth.m_14036_((float)((float)(x - this.barraTempo[0]) / (float)Math.max(1, this.barraTempo[2])), (float)0.0f, (float)1.0f);
                return true;
            }
            if (this.barraVolume != null && PeraTube.dentro(this.barraVolume, x, y)) {
                this.arrastandoVolume = true;
                this.mudarVolume(x);
                return true;
            }
            if (!this.morfando) {
                if (this.telaCheia || this.deitadoAgora() || this.videoRect != null && PeraTube.dentro(this.videoRect, x, y)) {
                    this.toqueNoVideo = true;
                } else if (this.miniRect != null && PeraTube.dentro(this.miniRect, x, y)) {
                    this.toqueNoMini = true;
                    return false;
                }
            }
        }
        for (int i = this.areas.size() - 1; i >= 0; --i) {
            Area a = this.areas.get(i);
            if (!a.tem(x, y)) continue;
            this.rolando = a;
            this.toqueParou = a.rol.pegar();
            break;
        }
        return false;
    }

    private static boolean dentro(int[] r, int x, int y) {
        return x >= r[0] && x < r[0] + r[2] && y >= r[1] && y < r[1] + r[3];
    }

    @Override
    public boolean arrastou(int x, int y, float dx, float dy) {
        this.toqueVivo = false;
        if (this.arrastandoTempo && this.barraTempo != null) {
            this.fracTempo = Mth.m_14036_((float)((float)(x - this.barraTempo[0]) / (float)Math.max(1, this.barraTempo[2])), (float)0.0f, (float)1.0f);
            return true;
        }
        if (this.arrastandoVolume) {
            this.mudarVolume(x);
            return true;
        }
        if (this.arrastandoFolha) {
            this.arrastoFolha = Math.max(0.0f, this.arrastoFolha + dy);
            this.folhaMola.segurar(1.0f - this.arrastoFolha / (float)Math.max(1, this.alturaFolha(this.ultimaFolha)));
            return true;
        }
        if (this.puxandoJanela) {
            this.aberta.segurar(Mth.m_14036_((float)(this.puxaP0 - ((float)y - this.puxaY0) / this.distanciaJanela()), (float)0.0f, (float)1.0f));
            return true;
        }
        if (this.descendoMini) {
            this.miniSai.segurar(Math.max(0, y - this.toqueY));
            return true;
        }
        if (this.toqueNoVideo || this.toqueNoMini) {
            int ddx = x - this.toqueX;
            int ddy = y - this.toqueY;
            if (Math.abs(ddy) > 5 && Math.abs(ddy) > Math.abs(ddx)) {
                boolean video = this.toqueNoVideo;
                this.toqueNoMini = false;
                this.toqueNoVideo = false;
                if (video) {
                    if (this.telaCheia || this.deitadoAgora()) {
                        this.desceuCheia = ddy > 0;
                    } else if (ddy > 0) {
                        this.comecarPuxar(this.toqueY, 1.0f);
                    } else {
                        this.subiuVideo = true;
                    }
                } else if (ddy < 0) {
                    if (this.pagina != Pagina.ASSISTINDO) {
                        this.voltarPara = this.pagina;
                    }
                    this.comecarPuxar(this.toqueY, 0.0f);
                } else {
                    this.descendoMini = true;
                }
                if (this.puxandoJanela) {
                    this.aberta.segurar(Mth.m_14036_((float)(this.puxaP0 - ((float)y - this.puxaY0) / this.distanciaJanela()), (float)0.0f, (float)1.0f));
                }
                if (this.descendoMini) {
                    this.miniSai.segurar(Math.max(0, y - this.toqueY));
                }
            }
            return true;
        }
        if (this.rolando != null) {
            this.rolando.rol.arrastar(this.rolando.deitada ? dx : dy);
            if (!this.rolando.deitada && this.pagina == Pagina.BUSCA) {
                this.campo.foco(false);
            }
            return true;
        }
        return false;
    }

    @Override
    public boolean soltou(int x, int y, float vy) {
        this.toqueVivo = false;
        if (this.arrastandoTempo) {
            this.arrastandoTempo = false;
            PhoneRuntime pr = PhoneRuntime.get();
            long dur = pr.durationMs();
            if (dur > 0L) {
                pr.control(ControlAction.SEEK, (long)(this.fracTempo * (float)dur));
            }
            this.controlesAte = Util.m_137550_() + 3000L;
            return true;
        }
        if (this.arrastandoVolume) {
            this.arrastandoVolume = false;
            return true;
        }
        if (this.arrastandoFolha) {
            this.arrastandoFolha = false;
            if (this.arrastoFolha > 26.0f || vy > 300.0f) {
                this.fecharFolha();
            } else {
                this.folhaMola.soltar(1.0f);
            }
            this.arrastoFolha = 0.0f;
            return true;
        }
        if (this.puxandoJanela) {
            this.puxandoJanela = false;
            boolean abrir = vy < -300.0f || vy <= 300.0f && this.aberta.valor() > 0.5f;
            this.aberta.soltar(abrir ? 1.0f : 0.0f, -vy / this.distanciaJanela());
            return true;
        }
        if (this.descendoMini) {
            this.descendoMini = false;
            if (this.miniSai.valor() > 10.0f || vy > 300.0f) {
                this.fecharMini();
            } else {
                this.miniSai.soltar(0.0f);
            }
            return true;
        }
        if (this.subiuVideo || this.desceuCheia) {
            this.telaCheia = this.subiuVideo;
            this.desceuCheia = false;
            this.subiuVideo = false;
            this.controlesAte = Util.m_137550_() + 3000L;
            return true;
        }
        this.toqueNoMini = false;
        this.toqueNoVideo = false;
        if (this.rolando != null) {
            if (this.rolando.rol == this.rolInicio && this.pagina == Pagina.INICIO && this.rolInicio.agora() < -24.0f) {
                this.atualizarInicio();
            }
            this.rolando.rol.soltar(this.rolando.deitada ? 0.0f : vy);
            this.rolando = null;
            return true;
        }
        return false;
    }

    @Override
    public boolean toque(int x, int y) {
        this.toqueVivo = false;
        this.toqueNoMini = false;
        this.toqueNoVideo = false;
        Area r = this.rolando;
        this.rolando = null;
        if (r != null) {
            r.rol.soltar(0.0f);
        }
        if (this.toqueParou) {
            return false;
        }
        this.ultimoX = x;
        if (this.pagina == Pagina.BUSCA && this.campo.foco() && !this.dentroCampo(x, y)) {
            this.campo.foco(false);
        }
        return this.zonas.tocar(x, y);
    }

    private boolean dentroCampo(int x, int y) {
        return y >= this.Y0 && y < this.Y0 + 19 && x >= 18;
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

    @Override
    public boolean tecla(int key, int scan, int mods) {
        if (this.folha != Folha.NENHUMA) {
            return false;
        }
        if (this.pagina == Pagina.BUSCA && this.campo.foco()) {
            return this.campo.tecla(key, mods);
        }
        if (this.pagina == Pagina.ASSISTINDO || this.telaCheia) {
            PhoneRuntime pr = PhoneRuntime.get();
            switch (key) {
                case 32: 
                case 75: {
                    pr.control(ControlAction.TOGGLE, 0L);
                    break;
                }
                case 74: 
                case 263: {
                    pr.control(ControlAction.SKIP, -5000L);
                    break;
                }
                case 76: 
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
                case 77: {
                    pr.control(ControlAction.MUTE, 0L);
                    break;
                }
                case 70: {
                    this.telaCheia = !this.telaCheia;
                    break;
                }
                default: {
                    return false;
                }
            }
            this.controlesAte = Util.m_137550_() + 3000L;
            return true;
        }
        return false;
    }

    @Override
    public boolean caractere(char c, int mods) {
        return this.pagina == Pagina.BUSCA && this.folha == Folha.NENHUMA && this.campo.caractere(c);
    }

    static {
        PhoneRuntime.automatico = PeraTube::automatico;
    }

    private record Video(MediaItem item, String canal) {
        String url() {
            return this.item.url();
        }
    }

    private static final class Pedido {
        final CompletableFuture<List<YtDlp.SearchHit>> f;
        final long em = Util.m_137550_();
        @Nullable
        List<Video> res;
        @Nullable
        String erro;

        Pedido(CompletableFuture<List<YtDlp.SearchHit>> f) {
            this.f = f;
        }

        boolean pronto() {
            if (this.res == null && this.erro == null && this.f.isDone()) {
                try {
                    ArrayList<Video> l = new ArrayList<Video>();
                    for (YtDlp.SearchHit h : this.f.join()) {
                        l.add(PeraTube.video(h));
                    }
                    this.res = l;
                }
                catch (Exception e) {
                    Throwable c = e.getCause() != null ? e.getCause() : e;
                    this.erro = c.getMessage() == null ? c.toString() : c.getMessage();
                }
            }
            return this.res != null || this.erro != null;
        }
    }

    private static enum Pagina {
        INICIO,
        BUSCA,
        ASSISTINDO;

    }

    private static enum Folha {
        NENHUMA,
        ACOES,
        TRANSMITIR;

    }

    private record Area(int x, int y, int w, int h, Rolagem rol, boolean deitada) {
        boolean tem(int px, int py) {
            return px >= this.x && px < this.x + this.w && py >= this.y && py < this.y + this.h;
        }
    }

    private static final class Feed {
        private static final String[] ASSUNTOS_PT = new String[]{"minecraft", "jogos", "humor", "futebol", "receitas", "tecnologia", "curiosidades", "animais", "desafio", "vlog", "filmes", "m\u00fasica"};
        private static final String[] ASSUNTOS_EN = new String[]{"minecraft", "gaming", "funny", "football", "recipes", "tech", "facts", "animals", "challenge", "vlog", "movies", "music"};
        private static int semente = (int)(System.currentTimeMillis() / 1800000L);
        private static long feitoEm = -4611686018427387904L;
        private static final List<Pedido> FONTES = new ArrayList<Pedido>();
        private static final List<String[]> CHAVES = new ArrayList<String[]>();

        private Feed() {
        }

        private static void preparar() {
            long agora = Util.m_137550_();
            if (!FONTES.isEmpty() && agora - feitoEm < 1800000L) {
                return;
            }
            if (FONTES.isEmpty() || agora - feitoEm >= 1800000L) {
                semente += FONTES.isEmpty() ? 0 : 1;
            }
            FONTES.clear();
            CHAVES.clear();
            feitoEm = agora;
            HashSet<String> canais = new HashSet<String>();
            for (MediaLibrary.Entry e : MediaLibrary.history()) {
                if (e.kind != MediaLibrary.Kind.TRACK) continue;
                String c = Midia.canal(e.url);
                if (c.isBlank()) {
                    String string = c = e.subtitle == null ? "" : e.subtitle;
                }
                if ((c = c.strip()).isEmpty() || !canais.add(c.toLowerCase(Locale.ROOT))) continue;
                Feed.fonte("\"" + c + "\"", PeraTube.MES, 10);
                if (canais.size() < 3) continue;
                break;
            }
            String[] a = PeraTube.idioma()[0].equals("pt") ? ASSUNTOS_PT : ASSUNTOS_EN;
            Feed.fonte(a[0], PeraTube.SEMANA, 14);
            for (int i = 0; i < 5; ++i) {
                Feed.fonte(a[1 + Math.floorMod(semente * 5 + i, a.length - 1)], PeraTube.SEMANA, 14);
            }
        }

        private static void fonte(String q, String sp, int max) {
            FONTES.add(PeraTube.buscar(q, sp, max));
            CHAVES.add(new String[]{q, sp});
        }

        private static void atualizar() {
            for (String[] k : CHAVES) {
                PeraTube.esquecer(k[0], k[1]);
            }
            FONTES.clear();
            CHAVES.clear();
            ++semente;
            feitoEm = -4611686018427387904L;
        }

        private static boolean algumaPronta() {
            Feed.preparar();
            for (Pedido p : FONTES) {
                if (!p.pronto() || p.res == null || p.res.isEmpty()) continue;
                return true;
            }
            return !Recommendations.get().isEmpty();
        }

        private static boolean tudoComErro() {
            Feed.preparar();
            if (FONTES.isEmpty() || !Recommendations.get().isEmpty()) {
                return false;
            }
            for (Pedido p : FONTES) {
                if (p.pronto() && p.erro != null) continue;
                return false;
            }
            return true;
        }

        private static List<Video> videos() {
            Feed.preparar();
            ArrayList<List<Video>> listas = new ArrayList<List<Video>>();
            ArrayList<Video> musica = new ArrayList<Video>();
            for (Recommendations.Rec r : Recommendations.get()) {
                Midia.lembrarCanal(r.url(), r.channel());
                musica.add(new Video(r.toItem(), r.channel()));
            }
            for (int i = 0; i < FONTES.size(); ++i) {
                Pedido p = FONTES.get(i);
                if (p.pronto() && p.res != null && !p.res.isEmpty()) {
                    listas.add(p.res);
                }
                if (i != Math.min(2, FONTES.size() - 1) || musica.isEmpty()) continue;
                listas.add(musica);
            }
            if (FONTES.isEmpty() && !musica.isEmpty()) {
                listas.add(musica);
            }
            ArrayList<Video> out = new ArrayList<Video>();
            HashSet<String> vistos = new HashSet<String>();
            HashMap<String, Integer> porCanal = new HashMap<String, Integer>();
            int[] idx = new int[listas.size()];
            boolean andou = true;
            while (out.size() < 60 && andou) {
                andou = false;
                block3: for (int j = 0; j < listas.size() && out.size() < 60; ++j) {
                    List l = (List)listas.get(j);
                    while (idx[j] < l.size()) {
                        String canal;
                        int n = j;
                        int n2 = idx[n];
                        idx[n] = n2 + 1;
                        Video v = (Video)l.get(n2);
                        long d = v.item().hintMs();
                        if (d > 10800000L) continue;
                        String string = canal = v.canal() == null ? "" : v.canal().toLowerCase(Locale.ROOT);
                        if (!vistos.add(PeraTube.chave(v.item().url())) || !canal.isEmpty() && porCanal.merge(canal, 1, Integer::sum) > 2) continue;
                        out.add(v);
                        andou = true;
                        continue block3;
                    }
                }
            }
            return out;
        }
    }
}

