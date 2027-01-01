/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.mojang.blaze3d.vertex.PoseStack
 *  javax.annotation.Nullable
 *  net.minecraft.Util
 *  net.minecraft.network.chat.Component
 *  net.minecraft.resources.ResourceLocation
 *  net.minecraft.util.Mth
 */
package dev.cinebloco.client.perapod;

import com.mojang.blaze3d.vertex.PoseStack;
import dev.cinebloco.CineBloco;
import dev.cinebloco.client.ClientClock;
import dev.cinebloco.client.ClientMp3s;
import dev.cinebloco.client.Mp3Keys;
import dev.cinebloco.client.media.MediaDevice;
import dev.cinebloco.client.media.MediaManager;
import dev.cinebloco.client.media.ScreenRuntime;
import dev.cinebloco.client.peraos.Capas;
import dev.cinebloco.client.peraos.Glifo;
import dev.cinebloco.client.peraos.Midia;
import dev.cinebloco.client.peraos.Tela;
import dev.cinebloco.client.perapod.PodAdicionar;
import dev.cinebloco.client.perapod.PodSom;
import dev.cinebloco.net.C2SMp3Control;
import dev.cinebloco.net.C2SMp3Mode;
import dev.cinebloco.net.CBNetwork;
import dev.cinebloco.portable.Mp3State;
import dev.cinebloco.screen.ControlAction;
import dev.cinebloco.screen.MediaItem;
import dev.cinebloco.screen.MediaProgram;
import dev.cinebloco.screen.RepeatMode;
import java.nio.file.Path;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Deque;
import java.util.EnumMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Random;
import javax.annotation.Nullable;
import net.minecraft.Util;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;

public final class PodOS {
    private static final PodOS INSTANCIA = new PodOS();
    private static final String[] MODELOS_FONE = new String[]{"fone_grande", "fone_compacto", "fone_buds"};
    public static final int W = Tela.Modelo.POD.w;
    public static final int H = Tela.Modelo.POD.h;
    static final int TOPO = 12;
    static final int LINHA = 12;
    static final int LINHAS = (H - 12) / 12;
    static final int FUNDO = -328966;
    static final int TEXTO = -15198180;
    static final int CINZA = -10723481;
    static final int CLARO = -7433831;
    private static final int TOPO_CIMA = -1117964;
    private static final int TOPO_BAIXO = -4209717;
    private static final int TOPO_LINHA = -6644058;
    static final int AZUL_CIMA = -10643476;
    static final int AZUL_BAIXO = -14459960;
    static final int AZUL = -12948261;
    static final int TRILHO = -2894115;
    static final int TRILHO_BORDA = -5065026;
    static final int VERDE = -10500265;
    public static final ResourceLocation CAPA = CineBloco.id("textures/perapod/capa.png");
    private static final int CAPA_LADO = 128;
    private final Deque<Pagina> pilha = new ArrayDeque<Pagina>();
    private final Map<Pagina, Lista> listas = new EnumMap<Pagina, Lista>(Pagina.class);
    private final Capas capas = new Capas();
    private final Random sorteio = new Random();
    @Nullable
    private Pagina saindo;
    private int sentido;
    private long trocouEm = -4611686018427387904L;
    private static final float DESLIZA = 0.17f;
    private long volumeAte;
    private boolean buscando;
    private long buscaMs;
    private long buscaMexeuEm;
    private String ultimaUrl = "";
    private long letreiroDesde;
    private boolean soTocando;
    final PodAdicionar add = new PodAdicionar(this);
    private long esperaTocandoAte;
    private static final int CAPA_X = 5;
    private static final int CAPA_Y = 19;
    private static final int CAPA_TAM = 64;
    private static final int CAPA_RECUO = 3;
    private static final int REFLEXO = 13;
    private static final int LINHA_TEMPO = H - 14;
    private static final int BARRA_ALT = 6;
    private int barraX0 = 24;
    private int barraX1 = W - 24;

    public static PodOS get() {
        return INSTANCIA;
    }

    private PodOS() {
        for (Pagina p : Pagina.values()) {
            this.listas.put(p, new Lista());
        }
        this.pilha.push(Pagina.MENU);
    }

    private static Ajuste[] ajustes() {
        return (Ajuste[])Arrays.stream(Ajuste.values()).filter(a -> a != Ajuste.FONE).toArray(Ajuste[]::new);
    }

    @Nullable
    static Mp3State estado() {
        ClientMp3s.View v = ClientMp3s.mine();
        return v == null ? null : v.state();
    }

    @Nullable
    private static MediaProgram programa() {
        Mp3State st = PodOS.estado();
        return st == null ? null : st.program;
    }

    private static boolean temMusica() {
        MediaProgram p = PodOS.programa();
        return p != null && p.hasMedia();
    }

    public static boolean tocando() {
        MediaProgram p = PodOS.programa();
        return p != null && p.hasMedia() && p.clock().playing();
    }

    private static void mandar(ControlAction a, long valor) {
        if (PodOS.estado() != null) {
            CBNetwork.sendToServer(new C2SMp3Control(a, valor));
        }
    }

    private static long duracao(MediaProgram p) {
        MediaDevice rt = MediaManager.myMp3();
        long d = rt != null ? rt.durationMs() : 0L;
        return d > 0L ? d : p.effectiveDuration();
    }

    private static long posicao(MediaProgram p, long dur) {
        long pos = p.hasMedia() ? p.position(ClientClock.serverNow()) : 0L;
        return dur > 0L ? Math.min(Math.max(pos, 0L), dur) : Math.max(0L, pos);
    }

    public Pagina pagina() {
        return this.pilha.peek();
    }

    void entrar(Pagina p) {
        if (this.pagina() == p) {
            return;
        }
        this.saindo = this.pagina();
        this.sentido = 1;
        this.trocouEm = Util.m_137550_();
        this.pilha.push(p);
        if (p == Pagina.MUSICAS) {
            MediaProgram pr = PodOS.programa();
            Lista l = this.listas.get((Object)p);
            l.sel = pr != null && pr.hasMedia() ? Math.max(0, pr.index()) : 0;
            l.topo = Math.max(0, l.sel - LINHAS / 2);
            l.rol = l.topo;
        }
        if (PodAdicionar.minha(p)) {
            this.add.entrou(p);
        }
    }

    private void voltar() {
        Pagina p;
        if (this.pilha.size() <= 1) {
            return;
        }
        this.saindo = this.pilha.pop();
        this.sentido = -1;
        this.trocouEm = Util.m_137550_();
        if (PodAdicionar.minha(this.saindo)) {
            this.add.saiu();
        }
        if ((p = this.pagina()) == Pagina.LINK || p == Pagina.BUSCA) {
            this.add.voltouPara(p);
        }
    }

    void trocarPara(Pagina p) {
        if (this.pagina() == p) {
            return;
        }
        this.saindo = this.pilha.pop();
        if (PodAdicionar.minha(this.saindo)) {
            this.add.saiu();
        }
        this.sentido = 1;
        this.trocouEm = Util.m_137550_();
        this.pilha.push(p);
        if (PodAdicionar.minha(p)) {
            this.add.entrou(p);
        }
    }

    void mostrarTocando() {
        this.esperaTocandoAte = Util.m_137550_() + 2500L;
        this.buscando = false;
        this.entrar(Pagina.TOCANDO);
    }

    int sel(Pagina p) {
        return this.listas.get((Object)((Object)p)).sel;
    }

    void sel(Pagina p, int i) {
        int n = this.quantos(p);
        this.listas.get((Object)((Object)p)).sel = n <= 0 ? 0 : Mth.m_14045_((int)i, (int)0, (int)(n - 1));
    }

    public boolean querFoco() {
        return !this.soTocando && PodAdicionar.minha(this.pagina());
    }

    public boolean digitando() {
        return !this.soTocando && this.add.digitando(this.pagina());
    }

    public boolean tecla(int key, int mods) {
        return this.digitando() && this.add.tecla(this.pagina(), key, mods);
    }

    public boolean caractere(char c) {
        return this.digitando() && this.add.caractere(this.pagina(), c);
    }

    public void arquivos(List<Path> paths) {
        if (this.pagina() != Pagina.ARQUIVOS) {
            if (this.pagina() == Pagina.LINK || this.pagina() == Pagina.BUSCA) {
                this.add.saiu();
                this.pilha.pop();
            }
            if (this.pagina() != Pagina.ADICIONAR) {
                this.pilha.push(Pagina.ADICIONAR);
            }
            this.listas.get((Object)((Object)Pagina.ADICIONAR)).sel = 2;
            this.entrar(Pagina.ARQUIVOS);
        }
        this.add.arquivos(paths);
    }

    public void tickSempre() {
        this.add.tick();
    }

    public void levantou() {
        this.buscando = false;
        this.add.saiu();
        this.pilha.clear();
        this.pilha.push(Pagina.MENU);
        if (PodOS.temMusica()) {
            this.pilha.push(Pagina.TOCANDO);
        }
        this.saindo = null;
    }

    public void soTocando(boolean sim) {
        this.soTocando = sim;
    }

    private List<Item> itensMenu() {
        ArrayList<Item> l = new ArrayList<Item>(List.of(Item.MUSICAS, Item.EMBARALHAR, Item.AJUSTES, Item.ADICIONAR));
        if (PodOS.temMusica()) {
            l.add(Item.TOCANDO);
        }
        return l;
    }

    private int quantos(Pagina p) {
        return switch (p) {
            default -> throw new IncompatibleClassChangeError();
            case Pagina.MENU -> this.itensMenu().size();
            case Pagina.MUSICAS -> {
                MediaProgram pr = PodOS.programa();
                if (pr == null) {
                    yield 0;
                }
                yield pr.items().size();
            }
            case Pagina.AJUSTES -> PodOS.ajustes().length;
            case Pagina.TOCANDO -> 0;
            case Pagina.ADICIONAR, Pagina.LINK, Pagina.BUSCA, Pagina.ARQUIVOS -> this.add.quantos(p);
        };
    }

    public void girar(int n) {
        Pagina p;
        if (n == 0) {
            return;
        }
        if (!this.soTocando && this.add.girar(n)) {
            return;
        }
        Pagina pagina = p = this.soTocando ? Pagina.TOCANDO : this.pagina();
        if (p == Pagina.TOCANDO) {
            MediaProgram pr = PodOS.programa();
            if (this.buscando && pr != null && pr.hasMedia()) {
                long dur = PodOS.duracao(pr);
                long passo = Math.max(2000L, dur / 60L);
                this.buscaMs = Math.min(Math.max(this.buscaMs + (long)n * passo, 0L), Math.max(0L, dur - 500L));
                this.buscaMexeuEm = Util.m_137550_();
                PodSom.tique();
                return;
            }
            int antes = Mp3Keys.volumeAgora();
            if (Mp3Keys.mudarVolume(n * 3)) {
                this.volumeAte = Util.m_137550_() + 1600L;
                if (Mp3Keys.volumeAgora() != antes) {
                    PodSom.tique();
                }
            }
            return;
        }
        Lista l = this.listas.get((Object)p);
        int total = this.quantos(p);
        if (total <= 0) {
            return;
        }
        int novo = Mth.m_14045_((int)(l.sel + n), (int)0, (int)(total - 1));
        if (novo != l.sel) {
            l.sel = novo;
            PodSom.tique();
        }
    }

    public int rolar(int n) {
        Pagina p = this.soTocando ? Pagina.TOCANDO : this.pagina();
        int g = p == Pagina.TOCANDO ? n : -n;
        this.girar(g);
        return g;
    }

    public void tocarTela(float x, float y) {
        Pagina p = this.pagina();
        if (p == Pagina.LINK || p == Pagina.BUSCA || p == Pagina.ARQUIVOS || this.add.folhaAberta()) {
            this.add.tocar(p, x, y);
            return;
        }
        if (p == Pagina.TOCANDO) {
            MediaProgram pr = PodOS.programa();
            if (pr == null || !pr.hasMedia() || y < (float)(LINHA_TEMPO - 4) || y > (float)(LINHA_TEMPO + 6 + 4)) {
                return;
            }
            long dur = PodOS.duracao(pr);
            if (dur <= 0L) {
                return;
            }
            PodSom.clique();
            this.buscando = false;
            PodOS.mandar(ControlAction.SEEK, (long)((float)dur * Mth.m_14036_((float)((x - (float)this.barraX0) / Math.max(1.0f, (float)(this.barraX1 - this.barraX0))), (float)0.0f, (float)1.0f)));
            return;
        }
        if (y < 12.0f || (p == Pagina.MENU || p == Pagina.ADICIONAR) && x > (float)W / 2.0f) {
            return;
        }
        Lista l = this.listas.get((Object)p);
        int i = (int)Math.floor(l.rol + (y - 12.0f) / 12.0f);
        if (i < 0 || i >= this.quantos(p)) {
            return;
        }
        l.sel = i;
        this.centro();
    }

    public void girarVolume(int delta) {
        if (Mp3Keys.mudarVolume(delta)) {
            this.volumeAte = Util.m_137550_() + 1600L;
            PodSom.tique();
        }
    }

    public void centro() {
        PodSom.clique();
        if (!this.soTocando && this.add.folhaAberta()) {
            this.add.centroFolha();
            return;
        }
        Pagina p = this.soTocando ? Pagina.TOCANDO : this.pagina();
        switch (p) {
            case ADICIONAR: 
            case LINK: 
            case BUSCA: 
            case ARQUIVOS: {
                this.add.centro(p, this.listas.get((Object)((Object)p)).sel);
                break;
            }
            case MENU: {
                this.escolherMenu();
                break;
            }
            case MUSICAS: {
                MediaProgram pr = PodOS.programa();
                if (pr == null || pr.items().isEmpty()) {
                    return;
                }
                PodOS.mandar(ControlAction.JUMP, this.listas.get((Object)((Object)p)).sel);
                this.entrar(Pagina.TOCANDO);
                break;
            }
            case AJUSTES: {
                this.mudarAjuste(PodOS.ajustes()[Mth.m_14045_((int)this.listas.get((Object)((Object)p)).sel, (int)0, (int)(PodOS.ajustes().length - 1))]);
                break;
            }
            case TOCANDO: {
                MediaProgram pr = PodOS.programa();
                if (pr == null || !pr.hasMedia()) {
                    return;
                }
                if (!this.buscando) {
                    this.buscando = true;
                    this.buscaMs = PodOS.posicao(pr, PodOS.duracao(pr));
                    this.buscaMexeuEm = Util.m_137550_();
                    break;
                }
                this.confirmarBusca();
            }
        }
    }

    private void escolherMenu() {
        List<Item> itens = this.itensMenu();
        Item it = itens.get(Mth.m_14045_((int)this.listas.get((Object)((Object)Pagina.MENU)).sel, (int)0, (int)(itens.size() - 1)));
        switch (it) {
            case MUSICAS: {
                this.entrar(Pagina.MUSICAS);
                break;
            }
            case AJUSTES: {
                this.entrar(Pagina.AJUSTES);
                break;
            }
            case TOCANDO: {
                this.entrar(Pagina.TOCANDO);
                break;
            }
            case ADICIONAR: {
                this.entrar(Pagina.ADICIONAR);
                break;
            }
            case EMBARALHAR: {
                int n;
                MediaProgram pr = PodOS.programa();
                if (pr == null || pr.items().isEmpty()) {
                    this.entrar(Pagina.MUSICAS);
                    return;
                }
                if (!pr.shuffle()) {
                    PodOS.mandar(ControlAction.SHUFFLE, 0L);
                }
                int i = (n = pr.items().size()) <= 1 ? 0 : (pr.index() + 1 + this.sorteio.nextInt(n - 1)) % n;
                PodOS.mandar(ControlAction.JUMP, i);
                if (!PodOS.tocando()) {
                    PodOS.mandar(ControlAction.PLAY, 0L);
                }
                this.entrar(Pagina.TOCANDO);
            }
        }
    }

    private void mudarAjuste(Ajuste a) {
        Mp3State st = PodOS.estado();
        if (st == null) {
            return;
        }
        switch (a) {
            case ALEATORIO: {
                PodOS.mandar(ControlAction.SHUFFLE, 0L);
                break;
            }
            case REPETIR: {
                PodOS.mandar(ControlAction.REPEAT, 0L);
                break;
            }
            case SAIDA: {
                CBNetwork.sendToServer(new C2SMp3Mode(!st.speaker, st.range));
                break;
            }
            case ALCANCE: {
                int r = st.range + 4 > 32 ? 4 : st.range + 4;
                CBNetwork.sendToServer(new C2SMp3Mode(st.speaker, r));
                break;
            }
            case FONE: {
                CBNetwork.sendToServer(new C2SMp3Mode(st.speaker, st.range, (st.fone + 1) % 3));
            }
        }
    }

    private void confirmarBusca() {
        if (!this.buscando) {
            return;
        }
        this.buscando = false;
        PodOS.mandar(ControlAction.SEEK, this.buscaMs);
    }

    public void menu() {
        PodSom.clique();
        if (this.buscando) {
            this.confirmarBusca();
            return;
        }
        if (!this.soTocando && this.add.menu()) {
            return;
        }
        if (!this.soTocando) {
            this.voltar();
        }
    }

    public void proxima() {
        PodSom.clique();
        this.buscando = false;
        PodOS.mandar(ControlAction.NEXT, 0L);
    }

    public void anterior() {
        PodSom.clique();
        this.buscando = false;
        PodOS.mandar(ControlAction.PREV, 0L);
    }

    public void tocarPausar() {
        PodSom.clique();
        PodOS.mandar(ControlAction.TOGGLE, 0L);
    }

    public void avancar(int dir) {
        PodOS.mandar(ControlAction.SKIP, (long)dir * 4000L);
    }

    public void tick() {
        this.capas.tick();
        if (this.buscando && Util.m_137550_() - this.buscaMexeuEm > 1800L) {
            this.confirmarBusca();
        }
        if (this.pagina() == Pagina.TOCANDO && !PodOS.temMusica() && PodOS.estado() != null && Util.m_137550_() > this.esperaTocandoAte) {
            this.voltar();
        }
        for (Pagina p : Pagina.values()) {
            Lista l = this.listas.get((Object)p);
            int n = this.quantos(p);
            if (n <= 0 || l.sel < n) continue;
            l.sel = n - 1;
        }
    }

    public void desenhar(Tela t) {
        Pagina atual;
        t.ret(0, 0, W, H, -328966);
        Mp3State st = PodOS.estado();
        if (st == null) {
            this.barraDeCima(t, Component.m_237115_((String)"cinebloco.perapod.titulo").getString(), null);
            t.meio(Component.m_237115_((String)"cinebloco.perapod.ligando").getString(), (float)H / 2.0f - 2.0f, -7433831, 1.0f, false);
            return;
        }
        Pagina pagina = atual = this.soTocando ? Pagina.TOCANDO : this.pagina();
        if (atual == Pagina.TOCANDO && !st.program.hasMedia() && (this.soTocando || Util.m_137550_() > this.esperaTocandoAte)) {
            atual = Pagina.MENU;
        }
        this.barraDeCima(t, Component.m_237115_((String)atual.titulo).getString(), st);
        float k = this.soTocando || this.saindo == null ? 1.0f : Mth.m_14036_((float)((float)(Util.m_137550_() - this.trocouEm) / 1000.0f / 0.17f), (float)0.0f, (float)1.0f);
        k = 1.0f - (1.0f - k) * (1.0f - k) * (1.0f - k);
        t.recortar(0, 12, W, H - 12);
        if (k < 1.0f && this.saindo != null) {
            this.pagina(t, this.saindo, st, (float)(-this.sentido * W) * k);
            this.pagina(t, atual, st, (float)(this.sentido * W) * (1.0f - k));
        } else {
            this.saindo = null;
            this.pagina(t, atual, st, 0.0f);
        }
        t.soltar();
        if (!this.soTocando) {
            this.add.porCima(t);
        }
    }

    private void pagina(Tela t, Pagina p, Mp3State st, float ox) {
        PoseStack ps = t.g().m_280168_();
        ps.m_85836_();
        ps.m_252880_(ox, 0.0f, 0.0f);
        switch (p) {
            case MENU: {
                this.menu(t, st);
                break;
            }
            case MUSICAS: {
                this.musicas(t, st);
                break;
            }
            case AJUSTES: {
                this.ajustes(t, st);
                break;
            }
            case TOCANDO: {
                this.tocandoAgora(t, st);
                break;
            }
            case ADICIONAR: {
                this.add.desenharMenu(t);
                break;
            }
            case LINK: 
            case BUSCA: 
            case ARQUIVOS: {
                this.add.desenhar(t, p);
            }
        }
        ps.m_85849_();
    }

    private void barraDeCima(Tela t, String titulo, @Nullable Mp3State st) {
        t.faixas(0, 0, W, 12, -1117964, -4209717, 6);
        t.linhaH(0, 11, W, -6644058);
        int bx = W - 17;
        t.ret(bx, 3, 13, 1, -10723481);
        t.ret(bx, 9, 13, 1, -10723481);
        t.ret(bx, 3, 1, 7, -10723481);
        t.ret(bx + 12, 3, 1, 7, -10723481);
        t.ret(bx + 13, 5, 1, 3, -10723481);
        t.faixas(bx + 1, 4, 11, 5, -7610241, -10500265, 3);
        int ate = bx - 2;
        if (st != null && st.program.hasMedia()) {
            (st.program.clock().playing() ? Glifo.PLAY : Glifo.PAUSA).desenhar(t, (float)(ate -= 6), 3.0f, 0.6666667f, -12948261);
        }
        if (st != null && st.speaker) {
            Glifo.VOLUME.desenhar(t, (float)(ate -= 8), 3.0f, 0.6666667f, -10723481);
        }
        PodOS.negrito(t, t.cabe(titulo, ate - 9, 1.0f), 4.0f, 2.0f, -15198180, 1.0f);
    }

    static void negrito(Tela t, String s, float x, float y, int cor, float k) {
        t.texto(s, x, y, cor, k);
        t.texto(s, x + 0.33333334f, y, cor, k);
    }

    private void menu(Tela t, Mp3State st) {
        List<Item> itens = this.itensMenu();
        ArrayList<String> nomes = new ArrayList<String>();
        ArrayList<Boolean> setas = new ArrayList<Boolean>();
        for (Item it : itens) {
            nomes.add(Component.m_237115_((String)it.nome).getString());
            setas.add(it.seta);
        }
        int meio = W / 2;
        this.lista(t, Pagina.MENU, nomes, null, setas, -1, 0, meio);
        MediaItem cur = st.program.hasMedia() ? st.program.currentItem() : null;
        this.capa(t, cur, meio, 12, W - meio, H - 12);
        t.ret(meio, 12, 1, H - 12, 0x55000000);
        t.ret(meio + 1, 12, 1, H - 12, 0x22000000);
    }

    private void musicas(Tela t, Mp3State st) {
        List<MediaItem> itens = st.program.items();
        if (itens.isEmpty()) {
            t.meio(Component.m_237115_((String)"cinebloco.perapod.vazio").getString(), 46.0f, -10723481, 1.0f, false);
            t.meio(Component.m_237115_((String)"cinebloco.perapod.vazio_dica").getString(), 60.0f, -7433831, 0.6666667f, false);
            return;
        }
        ArrayList<String> nomes = new ArrayList<String>(itens.size());
        for (MediaItem it : itens) {
            nomes.add(PodOS.partes(it)[0]);
        }
        this.lista(t, Pagina.MUSICAS, nomes, null, null, st.program.hasMedia() ? st.program.index() : -1, 0, W);
    }

    private void ajustes(Tela t, Mp3State st) {
        ArrayList<String> nomes = new ArrayList<String>();
        ArrayList<String> valores = new ArrayList<String>();
        block7: for (Ajuste a : PodOS.ajustes()) {
            switch (a) {
                case ALEATORIO: {
                    nomes.add(PodOS.txt("aleatorio"));
                    valores.add(PodOS.txt(st.program.shuffle() ? "sim" : "nao"));
                    continue block7;
                }
                case REPETIR: {
                    nomes.add(PodOS.txt("repetir"));
                    RepeatMode r = st.program.repeat();
                    valores.add(PodOS.txt(r == RepeatMode.UM ? "repetir_uma" : (r == RepeatMode.TODOS ? "repetir_todas" : "nao")));
                    continue block7;
                }
                case SAIDA: {
                    nomes.add(PodOS.txt("saida"));
                    valores.add(PodOS.txt(st.speaker ? "alto_falante" : "fone"));
                    continue block7;
                }
                case ALCANCE: {
                    nomes.add(PodOS.txt("alcance"));
                    valores.add(Component.m_237110_((String)"cinebloco.perapod.blocos", (Object[])new Object[]{st.range}).getString());
                    continue block7;
                }
                case FONE: {
                    nomes.add(PodOS.txt("modelo_fone"));
                    valores.add(PodOS.txt(MODELOS_FONE[Mth.m_14045_((int)st.fone, (int)0, (int)(MODELOS_FONE.length - 1))]));
                }
            }
        }
        this.lista(t, Pagina.AJUSTES, nomes, valores, null, -1, 0, W);
    }

    void lista(Tela t, Pagina p, List<String> nomes, @Nullable List<String> valores, @Nullable List<Boolean> setas, int tocandoIdx, int x0, int larg) {
        int primeira;
        Lista l = this.listas.get((Object)p);
        int n = nomes.size();
        if (n == 0) {
            return;
        }
        l.sel = Mth.m_14045_((int)l.sel, (int)0, (int)(n - 1));
        if (l.sel < l.topo) {
            l.topo = l.sel;
        }
        if (l.sel >= l.topo + LINHAS) {
            l.topo = l.sel - LINHAS + 1;
        }
        l.topo = Mth.m_14045_((int)l.topo, (int)0, (int)Math.max(0, n - LINHAS));
        l.rol += ((float)l.topo - l.rol) * 0.45f;
        if (Math.abs((float)l.topo - l.rol) < 0.02f) {
            l.rol = l.topo;
        }
        boolean barra = n > LINHAS;
        int largLinha = barra ? larg - 5 : larg;
        for (int i = primeira = Math.max(0, (int)Math.floor(l.rol)); i < Math.min(n, primeira + LINHAS + 1); ++i) {
            boolean sel;
            int y = Math.round(12.0f + ((float)i - l.rol) * 12.0f);
            boolean bl = sel = i == l.sel;
            if (sel) {
                t.faixas(x0, y, largLinha, 12, -10643476, -14459960, 6);
            }
            int cor = sel ? -1 : -15198180;
            int direita = x0 + largLinha - 4;
            if (setas != null && setas.get(i).booleanValue()) {
                PodOS.seta(t, direita - 3, y + 3, sel ? -1 : -7433831);
                direita -= 7;
            }
            if (valores != null) {
                String v = valores.get(i);
                float vw = t.largura(v, 0.6666667f);
                t.texto(v, (float)direita - vw, y + 4, sel ? -1 : -10723481, 0.6666667f);
                direita -= (int)vw + 4;
            }
            if (i == tocandoIdx) {
                Glifo.VOLUME.desenhar(t, (float)(direita - 6), (float)(y + 3), 0.6666667f, sel ? -1 : -12948261);
                direita -= 9;
            }
            t.texto(t.cabe(nomes.get(i), direita - x0 - 4, 1.0f), x0 + 4, y + 2, cor, 1.0f);
        }
        if (barra) {
            int bx = x0 + larg - 4;
            int bh = H - 12 - 2;
            t.ret(bx, 13, 3, bh, -1775894);
            int ph = Math.max(6, bh * LINHAS / n);
            int py = 13 + Math.round((float)(bh - ph) * (l.rol / (float)Math.max(1, n - LINHAS)));
            t.faixas(bx, py, 3, ph, -7359248, -12619048, 3);
        }
    }

    static void seta(Tela t, int x, int y, int cor) {
        t.ret(x, y, 1, 1, cor);
        t.ret(x + 1, y + 1, 1, 1, cor);
        t.ret(x + 2, y + 2, 1, 1, cor);
        t.ret(x + 1, y + 3, 1, 1, cor);
        t.ret(x, y + 4, 1, 1, cor);
    }

    private void tocandoAgora(Tela t, Mp3State st) {
        MediaItem cur;
        MediaProgram pr = st.program;
        MediaItem mediaItem = cur = pr.hasMedia() ? pr.currentItem() : null;
        if (cur == null) {
            t.carregando(W / 2, (12 + H) / 2, -10723481);
            return;
        }
        int ix = W - 4;
        if (pr.repeat() != RepeatMode.NENHUM) {
            Glifo.REPETIR.desenhar(t, (float)(ix -= 7), 14.0f, 0.6666667f, -15198180);
            if (pr.repeat() == RepeatMode.UM) {
                t.texto("1", ix + 5, 17.0f, -15198180, 0.33333334f);
            }
            ix -= 2;
        }
        if (pr.shuffle()) {
            Glifo.ALEATORIO.desenhar(t, (float)(ix -= 7), 14.0f, 0.6666667f, -15198180);
        }
        this.capaInclinada(t, cur);
        String[] pt = PodOS.partes(cur);
        int tx = 75;
        int tl = W - tx - 4;
        if (!cur.url().equals(this.ultimaUrl)) {
            this.ultimaUrl = cur.url();
            this.letreiroDesde = Util.m_137550_();
        }
        int ty = 32;
        this.letreiro(t, pt[0], tx, ty, tl, -15198180, 1.0f);
        PodOS.negrito(t, t.cabe(pt[1], tl, 0.6666667f), tx, ty + 11, -10723481, 0.6666667f);
        PodOS.negrito(t, t.cabe(Midia.fonte(cur), tl, 0.6666667f), tx, ty + 19, -10723481, 0.6666667f);
        PodOS.negrito(t, Component.m_237110_((String)"cinebloco.perapod.de", (Object[])new Object[]{pr.index() + 1, pr.items().size()}).getString(), tx, ty + 30, -10723481, 0.6666667f);
        long agora = Util.m_137550_();
        long dur = PodOS.duracao(pr);
        long pos = PodOS.posicao(pr, dur);
        if (this.buscando) {
            this.linhaDoTempo(t, dur, this.buscaMs, true, false);
        } else if (agora < this.volumeAte) {
            this.barraVolume(t, (float)Mp3Keys.volumeAgora() / 100.0f);
        } else {
            MediaDevice rt = MediaManager.myMp3();
            boolean carregando = rt != null && rt.status() == ScreenRuntime.Status.LOADING && pr.clock().playing();
            this.linhaDoTempo(t, dur, pos, false, carregando);
        }
    }

    private void capaInclinada(Tela t, MediaItem it) {
        String url = Capas.de(it);
        Capas.Recorte r = url.isEmpty() ? null : this.capas.recorte(url, 1.0f, 64);
        ResourceLocation tex = r != null ? r.tex() : CAPA;
        float u0 = r != null ? r.u0() : 0.0f;
        float v0 = r != null ? r.v0() : 0.0f;
        float u1 = r != null ? r.u1() : 1.0f;
        float v1 = r != null ? r.v1() : 1.0f;
        float x0 = 5.0f;
        float x1 = 69.0f;
        float y0 = 19.0f;
        float y1 = 83.0f;
        float[] capa = new float[]{x0, y0, x0, y1, x1, y1 - 3.0f, x1, y0 + 3.0f};
        t.imgQuad(tex, capa, u0, v0, u1, v1, 1.0f, 1.0f, 8);
        float fr = 0.203125f;
        float encolhe = 0.90625f;
        float[] reflexo = new float[]{x0, y1, x0, y1 + 13.0f, x1, y1 - 3.0f + 13.0f * encolhe, x1, y1 - 3.0f};
        t.imgQuad(tex, reflexo, u0, v1, u1, v1 - (v1 - v0) * fr, 0.32f, 0.0f, 8);
    }

    private void letreiro(Tela t, String s, int x, int y, int larg, int cor, float k) {
        float sw = t.largura(s, k);
        if (sw <= (float)larg) {
            PodOS.negrito(t, s, x, y, cor, k);
            return;
        }
        float sobra = sw - (float)larg + 2.0f;
        float ciclo = 1.6f + sobra / 18.0f + 1.2f;
        float tt = (float)(Util.m_137550_() - this.letreiroDesde) / 1000.0f % ciclo;
        float d = tt < 1.6f ? 0.0f : (tt < 1.6f + sobra / 18.0f ? (tt - 1.6f) * 18.0f : sobra);
        t.recortar(x, y - 1, larg, 10);
        PodOS.negrito(t, s, (float)x - d, y, cor, k);
        t.soltar();
    }

    private void linhaDoTempo(Tela t, long dur, long pos, boolean buscando, boolean carregando) {
        float k = 0.6666667f;
        int y = LINHA_TEMPO;
        float ty = (float)y + (6.0f - 8.0f * k) / 2.0f + 0.4f;
        String ja = Midia.tempo(pos);
        String resta = dur > 0L ? "-" + Midia.tempo(Math.max(0L, dur - pos)) : "";
        float wr = t.largura(resta.isEmpty() ? "-0:00" : resta, k);
        int x0 = 5 + (int)Math.ceil(t.largura(ja, k)) + 4;
        int x1 = W - 5 - (int)Math.ceil(wr) - 4;
        PodOS.negrito(t, ja, 5.0f, ty, -15198180, k);
        if (carregando) {
            t.carregando(W - 5 - (int)(wr / 2.0f), y + 3, -10723481);
        } else if (!resta.isEmpty()) {
            PodOS.negrito(t, resta, (float)(W - 5) - t.largura(resta, k), ty, -15198180, k);
        }
        int larg = Math.max(8, x1 - x0);
        this.barraX0 = x0;
        this.barraX1 = x0 + larg;
        t.ret(x0 - 1, y - 1, larg + 2, 8, -5065026);
        t.faixas(x0, y, larg, 6, -855051, -2301980, 3);
        float f = dur > 0L ? Mth.m_14036_((float)((float)pos / (float)dur), (float)0.0f, (float)1.0f) : 0.0f;
        int cheio = Math.round((float)larg * f);
        if (cheio > 0) {
            t.faixas(x0, y, cheio, 6, buscando ? -6504204 : -8539915, buscando ? -10645792 : -13999150, 3);
        }
        if (buscando) {
            int i;
            int mx = x0 + cheio;
            for (i = 0; i < 4; ++i) {
                t.ret(mx - i, y - 1 + i, 2 * i + 1, 1, -12948261);
            }
            for (i = 0; i < 4; ++i) {
                t.ret(mx - 3 + i, y + 3 + i, 7 - 2 * i, 1, -12948261);
            }
        }
    }

    private void barraVolume(Tela t, float v) {
        int y = LINHA_TEMPO;
        Glifo.MUDO.desenhar(t, 5.0f, (float)y, 0.6666667f, -10723481);
        Glifo.VOLUME.desenhar(t, (float)(W - 5 - 6), (float)y, 0.6666667f, -10723481);
        int x0 = 14;
        int larg = W - 10 - 18;
        t.ret(x0 - 1, y - 1, larg + 2, 8, -5065026);
        t.faixas(x0, y, larg, 6, -855051, -2301980, 3);
        int cheio = Math.round((float)larg * Mth.m_14036_((float)v, (float)0.0f, (float)1.0f));
        if (cheio > 0) {
            t.faixas(x0, y, cheio, 6, -8539915, -13999150, 3);
        }
        String pct = Math.round(v * 100.0f) + "%";
        PodOS.negrito(t, pct, ((float)W - t.largura(pct, 0.6666667f)) / 2.0f, y - 7, -10723481, 0.6666667f);
    }

    private void capa(Tela t, @Nullable MediaItem it, int x, int y, int w, int h) {
        String url;
        String string = url = it == null ? "" : Capas.de(it);
        if (!url.isEmpty() && this.capas.desenharSePronta(t, url, x, y, w, h)) {
            return;
        }
        float alvo = (float)w / (float)h;
        float uw = alvo >= 1.0f ? 128.0f : 128.0f * alvo;
        float vh = alvo >= 1.0f ? 128.0f / alvo : 128.0f;
        t.imgParte(CAPA, x, y, w, h, (128.0f - uw) / 2.0f, (128.0f - vh) / 2.0f, Math.round(uw), Math.round(vh), 128, 128);
    }

    static String[] partes(MediaItem it) {
        String s = Midia.titulo(it).strip();
        int i = s.indexOf(" \u2014 ");
        if (i > 0) {
            return new String[]{s.substring(i + 3).isBlank() ? s : s.substring(0, i), s.substring(i + 3)};
        }
        i = s.indexOf(" - ");
        if (i > 0 && i < s.length() - 3) {
            return new String[]{s.substring(i + 3), s.substring(0, i)};
        }
        String canal = Midia.canal(it.url());
        return new String[]{s, canal.isBlank() ? Midia.fonte(it) : canal};
    }

    private static String txt(String k) {
        return Component.m_237115_((String)("cinebloco.perapod." + k)).getString();
    }

    public void autotestPagina(String nome) {
        Pagina p = Pagina.valueOf(nome.toUpperCase(Locale.ROOT));
        this.pilha.clear();
        this.pilha.push(Pagina.MENU);
        this.listas.get((Object)((Object)Pagina.MENU)).sel = Math.max(0, this.itensMenu().indexOf((Object)Item.ADICIONAR));
        if (p == Pagina.MENU) {
            return;
        }
        this.pilha.push(Pagina.ADICIONAR);
        this.add.entrou(Pagina.ADICIONAR);
        if (p == Pagina.ADICIONAR) {
            return;
        }
        this.listas.get((Object)((Object)Pagina.ADICIONAR)).sel = p == Pagina.LINK ? 0 : (p == Pagina.BUSCA ? 1 : 2);
        this.entrar(p);
    }

    public void autotestDigitar(String s) {
        this.add.autotestDigitar(this.pagina(), s);
    }

    public String autotestEstado() {
        Lista l = this.listas.get((Object)this.pagina());
        return "p\u00e1gina=" + this.pagina().name().toLowerCase(Locale.ROOT) + " escolha=" + l.sel + (this.buscando ? " (avan\u00e7ando)" : "") + (String)(PodAdicionar.minha(this.pagina()) ? " " + this.add.estado() : "");
    }

    public static enum Pagina {
        MENU("cinebloco.perapod.titulo"),
        MUSICAS("cinebloco.perapod.musicas"),
        AJUSTES("cinebloco.perapod.ajustes"),
        TOCANDO("cinebloco.perapod.tocando_agora"),
        ADICIONAR("cinebloco.perapod.adicionar"),
        LINK("cinebloco.perapod.add.link"),
        BUSCA("cinebloco.perapod.add.busca"),
        ARQUIVOS("cinebloco.perapod.add.arquivos");

        final String titulo;

        private Pagina(String titulo) {
            this.titulo = titulo;
        }
    }

    static final class Lista {
        int sel;
        int topo;
        float rol;

        Lista() {
        }
    }

    private static enum Ajuste {
        ALEATORIO,
        REPETIR,
        SAIDA,
        ALCANCE,
        FONE;

    }

    private static enum Item {
        MUSICAS("cinebloco.perapod.musicas", true),
        EMBARALHAR("cinebloco.perapod.embaralhar", false),
        AJUSTES("cinebloco.perapod.ajustes", true),
        ADICIONAR("cinebloco.perapod.adicionar", true),
        TOCANDO("cinebloco.perapod.tocando", true);

        final String nome;
        final boolean seta;

        private Item(String nome, boolean seta) {
            this.nome = nome;
            this.seta = seta;
        }
    }
}

