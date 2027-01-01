/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  javax.annotation.Nullable
 *  net.minecraft.Util
 *  net.minecraft.client.Minecraft
 */
package dev.cinebloco.client.peraos.apps;

import dev.cinebloco.block.ScreenBlockEntity;
import dev.cinebloco.client.ClientPolicy;
import dev.cinebloco.client.files.FilePicker;
import dev.cinebloco.client.files.FileUpload;
import dev.cinebloco.client.gui.player.TapeScreen;
import dev.cinebloco.client.library.MediaLibrary;
import dev.cinebloco.client.media.PhoneRuntime;
import dev.cinebloco.client.media.YtDlp;
import dev.cinebloco.client.media.imports.ImportResult;
import dev.cinebloco.client.media.imports.MediaImporter;
import dev.cinebloco.client.media.imports.MusicSource;
import dev.cinebloco.client.peraos.Aparelhos;
import dev.cinebloco.client.peraos.AppComum;
import dev.cinebloco.client.peraos.Campo;
import dev.cinebloco.client.peraos.Capas;
import dev.cinebloco.client.peraos.Glifo;
import dev.cinebloco.client.peraos.Midia;
import dev.cinebloco.client.peraos.PeraOS;
import dev.cinebloco.client.peraos.Rolagem;
import dev.cinebloco.client.peraos.Tela;
import dev.cinebloco.net.C2SPhoneCast;
import dev.cinebloco.net.CBNetwork;
import dev.cinebloco.screen.ControlAction;
import dev.cinebloco.screen.MediaItem;
import dev.cinebloco.security.UrlPolicy;
import java.io.Serializable;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.CompletableFuture;
import javax.annotation.Nullable;
import net.minecraft.Util;
import net.minecraft.client.Minecraft;

public final class Transmitir
extends AppComum {
    private static final int FUNDO = -15659766;
    private static final int LARANJA = -30147;
    private static final int ERRO = -38037;
    private static final long DIGITAR_MS = 600L;
    private final Campo campo = new Campo(300);
    private final Rolagem rolOque = new Rolagem();
    private final Rolagem rolPara = new Rolagem();
    @Nullable
    private Escolha escolha;
    @Nullable
    private Escolha ultima;
    private boolean saindoPara;
    private String digitado = "";
    private String buscaDe = "";
    private String importDe = "";
    private long digitadoEm;
    @Nullable
    private CompletableFuture<List<YtDlp.SearchHit>> buscando;
    @Nullable
    private List<Escolha> achados;
    @Nullable
    private List<Escolha> importados;
    @Nullable
    private CompletableFuture<ImportResult> importando;
    @Nullable
    private String erro;
    @Nullable
    private FileUpload envio;

    public Transmitir() {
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
        return "transmitir";
    }

    @Override
    public int fundo() {
        return -15659766;
    }

    @Override
    public void fechou() {
        this.escolha = null;
        this.campo.foco(false);
        if (this.envio != null && this.envio.phase().active()) {
            this.envio.cancel();
        }
        this.envio = null;
    }

    @Override
    public boolean digitando() {
        return this.escolha == null && this.campo.foco() && !this.trocando();
    }

    @Override
    protected Runnable paginaDeTras() {
        return this.escolha != null ? this::oque : null;
    }

    @Override
    public boolean voltar() {
        if (this.escolha != null) {
            this.voltarParaOque();
            return true;
        }
        if (this.campo.foco() && !this.campo.texto().isBlank()) {
            this.campo.foco(false);
            return true;
        }
        return false;
    }

    public void transmitirDeFora(MediaItem item, String canal, long inicio) {
        this.ultima = this.escolha = new Escolha(item, canal, inicio);
        this.saindoPara = false;
        this.campo.foco(false);
        this.rolPara.topo();
    }

    public void enviarArquivo(Path p) {
        this.escolha = null;
        this.ultima = null;
        this.saindoPara = false;
        if (!ClientPolicy.canSendFiles()) {
            this.avisoErro(Transmitir.txt(ClientPolicy.filesBlockedKey(), new Object[0]));
            return;
        }
        this.enviar(p);
    }

    private void escolher(Escolha e) {
        String bloq = Midia.bloqueio(e.item().url(), this.tablet());
        if (bloq != null) {
            this.avisoErro(bloq);
            return;
        }
        this.escolha = e;
        this.campo.foco(false);
        this.saindoPara = false;
        this.rolPara.topo();
        this.deslizar(1);
    }

    private void voltarParaOque() {
        this.ultima = this.escolha;
        this.escolha = null;
        this.saindoPara = true;
        this.deslizar(-1);
    }

    @Override
    public void tick() {
        ArrayList<Escolha> l;
        String q = this.campo.texto().strip();
        if (!q.equals(this.digitado)) {
            this.digitado = q;
            this.digitadoEm = Util.m_137550_();
        }
        if (this.escolha == null && !q.isEmpty() && Util.m_137550_() - this.digitadoEm >= 600L) {
            this.comecar(q);
        }
        if (this.buscando != null && this.buscando.isDone()) {
            try {
                l = new ArrayList<Escolha>();
                for (YtDlp.SearchHit h : this.buscando.join()) {
                    Midia.lembrarCanal(h.url(), h.channel());
                    l.add(new Escolha(new MediaItem(h.url(), h.title(), h.durationMs(), YtDlp.knownThumb(h.url()), MusicSource.YOUTUBE.id), h.channel()));
                }
                this.achados = l;
            }
            catch (Exception e) {
                this.achados = List.of();
                this.erro = Transmitir.txt("cinebloco.peraos.pt.erro_busca", new Object[0]);
            }
            this.buscando = null;
        }
        if (this.importando != null && this.importando.isDone()) {
            try {
                l = new ArrayList();
                for (MediaItem it : this.importando.join().items()) {
                    l.add(new Escolha(it, Midia.canal(it.url())));
                    if (l.size() < 50) continue;
                    break;
                }
                this.importados = l;
                if (l.isEmpty()) {
                    this.erro = Transmitir.txt("cinebloco.gui.tape.nothing", new Object[0]);
                }
            }
            catch (Exception e) {
                Throwable c = e.getCause() != null ? e.getCause() : e;
                this.erro = c.getMessage() == null ? c.toString() : c.getMessage();
                this.importados = List.of();
            }
            this.importando = null;
        }
        if (this.envio != null && this.envio.phase() == FileUpload.Phase.DONE && this.envio.ref() != null) {
            MediaItem it;
            String n = this.envio.name;
            int ponto = n.lastIndexOf(46);
            it = new MediaItem(this.envio.ref().url(), TapeScreen.clean(ponto > 0 ? n.substring(0, ponto) : n), 0L, "", MusicSource.DIRECT.id);
            this.envio = null;
            if (this.escolha == null) {
                this.escolher(new Escolha(it, ""));
            }
        } else if (this.envio != null && (this.envio.phase() == FileUpload.Phase.FAILED || this.envio.phase() == FileUpload.Phase.CANCELLED)) {
            this.erro = this.envio.phase() == FileUpload.Phase.FAILED ? this.envio.errorText() : null;
            this.envio = null;
        }
    }

    private void comecar(String q) {
        if (Midia.pareceLink(q)) {
            boolean importa;
            if (q.equals(this.importDe)) {
                return;
            }
            this.importDe = q;
            this.importados = null;
            this.erro = null;
            String url = Midia.normalizarLink(q);
            UrlPolicy.Check c = ClientPolicy.check(url);
            MusicSource src = MusicSource.detect(url);
            boolean bl = importa = src == MusicSource.SPOTIFY || src == MusicSource.APPLE || src == MusicSource.DEEZER;
            if (!importa && !c.status().usable() && c.status() != UrlPolicy.Status.NOT_ALLOWED) {
                this.erro = ClientPolicy.erro(c.status(), this.tablet() ? "tablet" : "fone");
                this.importados = List.of();
                return;
            }
            this.importando = MediaImporter.load(url);
            return;
        }
        if (q.length() < 2 || q.equalsIgnoreCase(this.buscaDe)) {
            return;
        }
        this.buscaDe = q;
        this.achados = null;
        this.erro = null;
        this.buscando = YtDlp.search(q, 20);
        this.rolOque.topo();
    }

    private void colar() {
        String c = Minecraft.m_91087_().f_91068_.m_90876_().strip();
        if (c.isEmpty()) {
            return;
        }
        this.campo.texto(c);
        this.campo.foco(false);
        this.comecar(c);
    }

    private void escolherArquivo() {
        if (FilePicker.isOpen()) {
            return;
        }
        if (!ClientPolicy.canSendFiles()) {
            this.avisoErro(Transmitir.txt(ClientPolicy.filesBlockedKey(), new Object[0]));
            return;
        }
        FilePicker.open(Transmitir.txt("cinebloco.gui.tape.pick_title", new Object[0]), Transmitir.txt("cinebloco.gui.tape.pick_filter", new Object[0]), true, this::enviar);
    }

    private void enviar(Path p) {
        if (this.envio != null && this.envio.phase().active()) {
            this.envio.cancel();
        }
        this.envio = FileUpload.start(p);
        this.erro = null;
    }

    @Override
    public boolean arquivos(List<Path> paths) {
        if (this.escolha != null || paths.isEmpty()) {
            return false;
        }
        if (!ClientPolicy.canSendFiles()) {
            this.avisoErro(Transmitir.txt(ClientPolicy.filesBlockedKey(), new Object[0]));
            return true;
        }
        this.enviar(paths.get(0));
        return true;
    }

    @Nullable
    private List<Escolha> lista(String s) {
        if (s.isEmpty()) {
            ArrayList<Escolha> l = new ArrayList<Escolha>();
            for (MediaLibrary.Entry e : MediaLibrary.history()) {
                if (e.kind != MediaLibrary.Kind.TRACK) continue;
                String c = Midia.canal(e.url);
                l.add(new Escolha(e.toItem(), c.isEmpty() ? e.subtitle : c));
                if (l.size() < 30) continue;
                break;
            }
            return l;
        }
        if (Midia.pareceLink(s)) {
            return s.equals(this.importDe) ? this.importados : null;
        }
        return s.equalsIgnoreCase(this.buscaDe) ? this.achados : null;
    }

    @Override
    public void autotest(String acao, String arg) {
        switch (acao) {
            case "digitar": {
                this.campo.texto(arg);
                this.comecar(arg.strip());
                break;
            }
            case "escolher": {
                List<Escolha> l = this.lista(this.campo.texto().strip());
                int i = Integer.parseInt(arg);
                if (l == null || i < 0 || i >= l.size()) break;
                this.escolher(l.get(i));
                break;
            }
            case "transmitir": {
                List<ScreenBlockEntity> perto = Aparelhos.perto();
                int i = Integer.parseInt(arg);
                if (this.escolha == null || i < 0 || i >= perto.size()) break;
                this.transmitirPara(this.escolha, perto.get(i));
                break;
            }
        }
    }

    @Override
    public String autotestEstado() {
        List<Escolha> l = this.lista(this.campo.texto().strip());
        return (this.escolha != null ? "para: " + Midia.titulo(this.escolha.item()) : "campo=\"" + this.campo.texto() + "\"") + " resultados=" + (Serializable)(l == null ? "(buscando)" : Integer.valueOf(l.size())) + (String)(this.erro != null ? " erro=" + this.erro : "");
    }

    @Override
    protected void quadro(float pt) {
        Escolha e = this.escolha;
        if (e != null) {
            this.ultima = e;
            this.paginas(this.saindoPara ? null : this::oque, () -> this.para(e));
        } else {
            Escolha u = this.ultima;
            this.paginas(this.saindoPara && u != null ? () -> this.para(u) : null, this::oque);
        }
    }

    private void oque() {
        List<Escolha> l;
        this.t.ret(0, 0, this.W, this.telaH, -15659766);
        this.t.texto(Transmitir.txt("cinebloco.peraos.app.transmitir", new Object[0]), 8.0f, this.Y0 + 5, -1, 1.0f);
        this.t.texto(Transmitir.txt("cinebloco.peraos.tr.sub", new Object[0]), 8.0f, this.Y0 + 16, -5592406, 0.6666667f);
        int fw = this.tablet() ? 180 : this.W - 12;
        int fy = this.Y0 + 26;
        String q = this.campo.texto();
        this.t.arred(6, fy, fw, 13, 6, this.campo.foco() ? -14013910 : -14606047);
        this.campo.desenhar(this.t, 13, fy, fw - 7 - (q.isEmpty() ? 7 : 17), 13, Transmitir.txt("cinebloco.peraos.tr.dica", new Object[0]), -1, -30147);
        this.zona(6, fy - 1, fw, 15, () -> this.campo.tocar(this.t, this.toqueX));
        if (!q.isEmpty()) {
            this.t.xis(6 + fw - 11, fy + 4, 5, -5592406);
            this.zona(6 + fw - 16, fy - 1, 16, 15, () -> {
                this.campo.texto("");
                this.campo.foco(true);
            });
        }
        int px = this.tablet() ? 6 + fw + 6 : 6;
        int py = this.tablet() ? fy - 1 : fy + 17;
        px += this.pilula(px, py, Glifo.COLAR, Transmitir.txt("cinebloco.peraos.tr.colar", new Object[0]), false, true, this::colar) + 4;
        boolean arquivo = ClientPolicy.canSendFiles();
        int aw = this.pilula(px, py, Glifo.PASTA, Transmitir.txt("cinebloco.peraos.tr.arquivo", new Object[0]), false, arquivo, this::escolherArquivo);
        if (!arquivo) {
            this.zona(px, py - 1, aw, 16, () -> this.avisoErro(Transmitir.txt(ClientPolicy.filesBlockedKey(), new Object[0])));
        }
        int y0 = this.tablet() ? fy + 18 : py + 19;
        int ly1 = this.Y0 + this.H;
        String s = q.strip();
        String secao = s.isEmpty() ? "cinebloco.phone.recent" : (Midia.pareceLink(s) ? "cinebloco.phone.from_link" : "cinebloco.phone.results");
        this.t.texto(Transmitir.txt(secao, new Object[0]).toUpperCase(Locale.ROOT), 8.0f, y0, -5592406, 0.6666667f);
        y0 += 9;
        FileUpload up = this.envio;
        if (up != null) {
            this.t.arred(6, y0, this.W - 12, 24, 5, 0x12FFFFFF);
            Glifo.PASTA.desenhar(this.t, 11.0f, y0 + 4, -30147);
            this.t.texto(this.t.cabe(up.name, this.W - 12 - 26, 0.6666667f), 26.0f, y0 + 4, -1, 0.6666667f);
            this.t.texto(Transmitir.txt("cinebloco.gui.tape.sending", Math.round(up.progress() * 100.0f) + "%"), 26.0f, y0 + 12, -5592406, 0.6666667f);
            this.t.ret(26, y0 + 20, Math.round((float)(this.W - 38) * Math.max(0.0f, Math.min(1.0f, up.progress()))), 1, -30147);
            y0 += 28;
        }
        if (this.erro != null) {
            List<String> ls = this.t.quebrar(this.erro, this.W - 16, 0.6666667f, 2);
            for (String l2 : ls) {
                this.t.texto(l2, 8.0f, y0, -38037, 0.6666667f);
                y0 += 8;
            }
            y0 += 3;
        }
        if ((l = this.lista(s)) == null) {
            boolean anda;
            boolean bl = anda = this.buscando != null && s.equalsIgnoreCase(this.buscaDe) || this.importando != null && s.equals(this.importDe);
            if (anda) {
                this.t.carregando(this.W / 2, y0 + 24, -5592406);
            }
            return;
        }
        if (l.isEmpty()) {
            if (this.erro == null) {
                this.vazio(y0, ly1, s.isEmpty() ? Transmitir.txt("cinebloco.phone.pick_empty", new Object[0]) : (Midia.pareceLink(s) ? Transmitir.txt("cinebloco.gui.tape.nothing", new Object[0]) : Transmitir.txt("cinebloco.gui.tape.search_none", s)), Glifo.TRANSMITIR);
            }
            return;
        }
        int cols = this.tablet() ? 2 : 1;
        int rh = 38;
        int cw = (this.W - 12 - (cols - 1) * 8) / cols;
        int n = (l.size() + cols - 1) / cols;
        this.t.recortar(0, y0 - 1, this.W, ly1 - y0 + 1);
        this.cortarZonas(0, y0 - 1, this.W, ly1 - y0 + 1);
        float sc = this.rolOque.pos(Math.max(0, n * rh + 4 - (ly1 - y0)));
        for (int i = 0; i < l.size(); ++i) {
            int x = 6 + i % cols * (cw + 8);
            int y = Math.round((float)(y0 + i / cols * rh) - sc);
            if (y + rh < y0 || y > ly1) continue;
            this.linha(l.get(i), x, y, cw);
        }
        this.soltarZonas();
        this.t.soltar();
        this.area(0, y0 - 1, this.W, ly1 - y0 + 1, this.rolOque, false);
    }

    private void linha(Escolha e, int x, int y, int w) {
        this.capas().desenhar(this.t, Capas.de(e.item()), x, y + 3, 56, 32, -14606047, Glifo.PLAY);
        this.t.cantos(x, y + 3, 56, 32, 3, -15659766);
        if (e.item().hintMs() > 0L) {
            Midia.selo(this.t, Midia.tempo(e.item().hintMs()), x + 54, y + 33);
        }
        int tx = x + 61;
        int tw = w - 61 - 2;
        List<String> ls = this.t.quebrar(Midia.titulo(e.item()), tw, 0.6666667f, 2);
        for (int j = 0; j < ls.size(); ++j) {
            this.t.texto(ls.get(j), tx, y + 5 + j * 7, -1, 0.6666667f);
        }
        this.t.texto(this.t.cabe(Midia.subtitulo(e.item(), e.canal()), tw, 0.6666667f), tx, y + 7 + ls.size() * 7, -5592406, 0.6666667f);
        if (this.apertado(x, y, w, 38)) {
            this.t.arred(x - 3, y, w + 6, 38, 4, 0x17FFFFFF);
        }
        this.zona(x, y, w, 38, () -> this.escolher(e));
    }

    private void para(Escolha e) {
        int lw;
        int ly;
        int lx;
        String sub;
        this.t.ret(0, 0, this.W, this.telaH, -15659766);
        Glifo.VOLTAR.desenhar(this.t, 5.0f, this.Y0 + 5, -1);
        this.zona(0, this.Y0, 17, 22, this::voltarParaOque);
        this.t.texto(Transmitir.txt("cinebloco.phone.cast_to", new Object[0]), 18.0f, this.Y0 + 4, -1, 1.0f);
        String string = sub = e.inicio() > 0L ? Transmitir.txt("cinebloco.phone.cast_from", Midia.tempo(e.inicio())) : Midia.subtitulo(e.item(), e.canal());
        if (this.tablet()) {
            cx = 10;
            cy = this.Y0 + 24;
            cw = 128;
            int ch = 72;
            this.capas().desenhar(this.t, Capas.de(e.item()), cx, cy, cw, ch, -14606047, Glifo.PLAY);
            this.t.cantos(cx, cy, cw, ch, 4, -15659766);
            if (e.item().hintMs() > 0L) {
                Midia.selo(this.t, Midia.tempo(e.item().hintMs()), cx + cw - 2, cy + ch - 2);
            }
            List<String> ls = this.t.quebrar(Midia.titulo(e.item()), cw, 1.0f, 2);
            for (int j = 0; j < ls.size(); ++j) {
                this.t.texto(ls.get(j), cx, cy + ch + 6 + j * 10, -1, 1.0f);
            }
            this.t.texto(this.t.cabe(sub, cw, 0.6666667f), cx, cy + ch + 8 + ls.size() * 10, -5592406, 0.6666667f);
            lx = 150;
            ly = this.Y0 + 22;
            lw = this.W - 156;
        } else {
            cx = 6;
            cy = this.Y0 + 22;
            cw = this.W - 12;
            this.t.arred(cx, cy, cw, 34, 6, 0x12FFFFFF);
            this.capas().desenhar(this.t, Capas.de(e.item()), cx + 4, cy + 4, 46, 26, -14606047, Glifo.PLAY);
            this.t.cantos(cx + 4, cy + 4, 46, 26, 2, Tela.mistura(-15659766, -1, 0.07058824f));
            if (e.item().hintMs() > 0L) {
                Midia.selo(this.t, Midia.tempo(e.item().hintMs()), cx + 48, cy + 28);
            }
            List<String> ls = this.t.quebrar(Midia.titulo(e.item()), cw - 60, 0.6666667f, 2);
            for (int j = 0; j < ls.size(); ++j) {
                this.t.texto(ls.get(j), cx + 55, cy + 6 + j * 7, -1, 0.6666667f);
            }
            this.t.texto(this.t.cabe(sub, cw - 60, 0.6666667f), cx + 55, cy + 8 + ls.size() * 7, -5592406, 0.6666667f);
            lx = 6;
            ly = cy + 42;
            lw = cw;
        }
        this.t.texto(Transmitir.txt("cinebloco.peraos.tr.telas", new Object[0]), lx + 2, ly, -5592406, 0.6666667f);
        List<ScreenBlockEntity> l = Aparelhos.perto();
        int y0 = ly + 9;
        int ly1 = this.Y0 + this.H;
        if (l.isEmpty()) {
            List<String> ls = this.t.quebrar(Transmitir.txt("cinebloco.phone.none", new Object[0]) + ". " + Transmitir.txt("cinebloco.phone.none_sub", new Object[0]), lw - 4, 0.6666667f, 3);
            for (int j = 0; j < ls.size(); ++j) {
                this.t.texto(ls.get(j), lx + 2, y0 + 6 + j * 8, -5592406, 0.6666667f);
            }
            return;
        }
        this.t.recortar(lx - 3, y0, lw + 6, ly1 - y0);
        this.cortarZonas(lx - 3, y0, lw + 6, ly1 - y0);
        float sc = this.rolPara.pos(Math.max(0, l.size() * 30 + 4 - (ly1 - y0)));
        for (int i = 0; i < l.size(); ++i) {
            int y = Math.round((float)(y0 + i * 30) - sc);
            if (y + 30 < y0 || y > ly1) continue;
            ScreenBlockEntity be = l.get(i);
            this.linhaAparelho(be, lx, y, lw, () -> this.transmitirPara(e, be));
        }
        this.soltarZonas();
        this.t.soltar();
        this.area(lx - 3, y0, lw + 6, ly1 - y0, this.rolPara, false);
    }

    private void transmitirPara(Escolha e, ScreenBlockEntity be) {
        String bloq = Midia.bloqueio(e.item().url(), this.tablet());
        if (bloq != null) {
            this.avisoErro(bloq);
            return;
        }
        CBNetwork.sendToServer(new C2SPhoneCast(be.m_58899_(), e.item(), e.inicio()));
        MediaLibrary.recordTrack(e.item());
        PhoneRuntime pr = PhoneRuntime.get();
        if (e.inicio() > 0L && pr.playing() && e.item().url().equals(pr.program().currentUrl())) {
            pr.control(ControlAction.PAUSE, 0L);
        }
        this.aviso(Glifo.TRANSMITIR, -16087809, be.displayName().getString());
        this.abrirOutro("controle", a -> {
            if (a instanceof PeraOS.AbreAparelho) {
                PeraOS.AbreAparelho ab = (PeraOS.AbreAparelho)((Object)a);
                ab.abrirAparelho(be);
            }
        });
    }

    private record Escolha(MediaItem item, String canal, long inicio) {
        Escolha(MediaItem item, String canal) {
            this(item, canal, 0L);
        }
    }
}

