/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.mojang.math.Axis
 *  javax.annotation.Nullable
 *  net.minecraft.client.Minecraft
 *  net.minecraft.client.gui.Font
 *  net.minecraft.client.gui.GuiGraphics
 *  net.minecraft.client.gui.components.EditBox
 *  net.minecraft.client.gui.components.events.GuiEventListener
 *  net.minecraft.client.gui.screens.Screen
 *  net.minecraft.network.chat.Component
 *  net.minecraft.network.chat.FormattedText
 *  net.minecraft.util.FormattedCharSequence
 *  net.minecraft.world.InteractionHand
 *  net.minecraft.world.item.DyeableLeatherItem
 *  net.minecraft.world.item.Item
 *  net.minecraft.world.item.ItemStack
 */
package dev.cinebloco.client.gui.player;

import com.mojang.math.Axis;
import dev.cinebloco.client.ClientPolicy;
import dev.cinebloco.client.PlaylistUploader;
import dev.cinebloco.client.files.FilePicker;
import dev.cinebloco.client.files.FileUpload;
import dev.cinebloco.client.gui.Anim;
import dev.cinebloco.client.gui.Draw;
import dev.cinebloco.client.gui.UiTheme;
import dev.cinebloco.client.gui.player.CbScreen;
import dev.cinebloco.client.gui.player.Covers;
import dev.cinebloco.client.gui.player.Escala;
import dev.cinebloco.client.gui.player.Mesa;
import dev.cinebloco.client.gui.player.PlayerScreen;
import dev.cinebloco.client.gui.player.TapeScreen;
import dev.cinebloco.client.media.ImageCache;
import dev.cinebloco.client.media.YtDlp;
import dev.cinebloco.client.media.imports.ImportResult;
import dev.cinebloco.client.media.imports.MediaImporter;
import dev.cinebloco.client.media.imports.MusicSource;
import dev.cinebloco.client.peraos.Glifo;
import dev.cinebloco.files.FileRef;
import dev.cinebloco.item.PendriveItem;
import dev.cinebloco.net.C2SPendriveName;
import dev.cinebloco.net.CBNetwork;
import dev.cinebloco.screen.MediaItem;
import dev.cinebloco.security.UrlPolicy;
import java.net.URI;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.CompletableFuture;
import javax.annotation.Nullable;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.FormattedText;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.DyeableLeatherItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

public class PendriveScreen
extends CbScreen {
    private static final int W = 456;
    private static final int H = 268;
    private static final int JX = 6;
    private static final int JY = 4;
    private static final int JW = 444;
    private static final int JH = 256;
    private static final int LATERAL = 110;
    private static final int LX = 124;
    private static final int LW = 318;
    private static final int CAMPO_W = 218;
    private static final int LISTA_Y = 41;
    private static final int LISTA_FIM = 236;
    private static final int ROW = 22;
    private static final long SAVE_DELAY_MS = 400L;
    private static final long NAME_DELAY_MS = 700L;
    @Nullable
    private static PendriveScreen autotestLast;
    private final InteractionHand hand;
    private final Escala escala = new Escala(456, 268);
    private final Mesa m;
    private EditBox field;
    private EditBox nameField;
    final Covers covers = new Covers();
    private final List<Row> rows = new ArrayList<Row>();
    private boolean dirty;
    private long dirtyAt;
    private String sentName;
    private long nameAt;
    private final Anim scroll = new Anim(14.0f);
    private float scrollTarget;
    private int dragIndex = -1;
    private double dragGrabY;
    @Nullable
    private String full;
    private long fullAt;
    private String dicaDe = "";
    private long dicaDesde;

    public PendriveScreen(InteractionHand hand) {
        super((Component)Component.m_237115_((String)"item.cinebloco.pendrive"));
        this.hand = hand;
        ItemStack s = this.held();
        this.m = new Mesa(this, false, PendriveScreen.realceDo(s));
        for (MediaItem it : PendriveItem.items(s)) {
            Row r = new Row();
            r.item = it;
            this.rows.add(r);
        }
        this.sentName = PendriveItem.name(s);
        autotestLast = this;
    }

    private static int realceDo(ItemStack s) {
        int b;
        int g;
        DyeableLeatherItem d;
        Item item = s.m_41720_();
        if (!(item instanceof DyeableLeatherItem) || !(d = (DyeableLeatherItem)item).m_41113_(s)) {
            return 0;
        }
        int c = d.m_41121_(s);
        int r = c >> 16 & 0xFF;
        float luz = (0.299f * (float)r + 0.587f * (float)(g = c >> 8 & 0xFF) + 0.114f * (float)(b = c & 0xFF)) / 255.0f;
        if (luz < 0.16f) {
            return 0;
        }
        int cor = 0xFF000000 | c & 0xFFFFFF;
        return luz > 0.62f ? Draw.mix(cor, -16777216, (luz - 0.62f) * 1.6f + 0.12f) : cor;
    }

    private ItemStack held() {
        Minecraft mc = Minecraft.m_91087_();
        return mc.f_91074_ == null ? ItemStack.f_41583_ : mc.f_91074_.m_21120_(this.hand);
    }

    public boolean m_7043_() {
        return false;
    }

    private static String t(String chave, Object ... a) {
        return Component.m_237110_((String)("cinebloco.pc.pen." + chave), (Object[])a).getString();
    }

    protected void m_7856_() {
        this.escala.medir(this.f_96543_, this.f_96544_);
        String text = this.field != null ? this.field.m_94155_() : "";
        String name = this.nameField != null ? this.nameField.m_94155_() : this.sentName;
        boolean noNome = this.nameField != null && this.nameField.m_93696_();
        this.field = new EditBox(this.f_96547_, 0, 0, 200, 10, (Component)Component.m_237115_((String)"cinebloco.gui.url"));
        this.field.m_94199_(2048);
        this.field.m_94182_(false);
        this.field.m_94144_(text);
        this.field.m_94151_(s -> Mesa.somTecla());
        this.m_7787_((GuiEventListener)this.field);
        this.nameField = new EditBox(this.f_96547_, 0, 0, 86, 10, (Component)Component.m_237115_((String)"cinebloco.pendrive.name"));
        this.nameField.m_94199_(32);
        this.nameField.m_94182_(false);
        this.nameField.m_94144_(name);
        this.nameField.m_94151_(s -> {
            this.nameAt = System.currentTimeMillis();
            Mesa.somTecla();
        });
        this.m_7787_((GuiEventListener)this.nameField);
        this.focar(noNome ? this.nameField : this.field);
    }

    private void focar(@Nullable EditBox qual) {
        this.field.m_93692_(qual == this.field);
        this.nameField.m_93692_(qual == this.nameField);
        this.m_7522_((GuiEventListener)qual);
    }

    private int used() {
        return this.rows.size();
    }

    private boolean roomFor(int n) {
        if (this.used() + n <= 32) {
            return true;
        }
        this.warnFull();
        return false;
    }

    private void warnFull() {
        this.full = Component.m_237110_((String)"cinebloco.pendrive.full", (Object[])new Object[]{32}).getString();
        this.fullAt = System.currentTimeMillis();
    }

    void add() {
        String t = this.field.m_94155_().strip();
        if (t.isEmpty() || !this.roomFor(1)) {
            return;
        }
        Row r = new Row();
        r.label = t;
        if (FileRef.is(t)) {
            FileRef ref = FileRef.parse(t);
            if (ref == null) {
                return;
            }
            r.item = new MediaItem(ref.url(), "", 0L, "", MusicSource.DIRECT.id);
            this.markDirty();
        } else if (PlayerScreen.looksLikeUrl(t)) {
            boolean importer;
            String url = t.startsWith("www.") || !t.contains("://") && !t.startsWith("spotify:") ? "https://" + t : t;
            UrlPolicy.Check c = ClientPolicy.check(url);
            MusicSource src = MusicSource.detect(url);
            boolean bl = importer = src == MusicSource.SPOTIFY || src == MusicSource.APPLE || src == MusicSource.DEEZER;
            if (!importer && !c.status().usable() && c.status() != UrlPolicy.Status.NOT_ALLOWED) {
                r.error = ClientPolicy.erro(c.status(), "pendrive");
            } else {
                r.importing = MediaImporter.load(url);
            }
        } else {
            r.searching = YtDlp.search(t, 1);
        }
        this.rows.add(r);
        this.field.m_94144_("");
        this.scrollToEnd();
    }

    void addFiles(List<Path> paths) {
        boolean bad = false;
        for (Path p : paths) {
            if (!Files.isRegularFile(p, new LinkOption[0]) || FileRef.kindOf(FileRef.extOf(p.getFileName().toString())) == null) {
                bad = true;
                continue;
            }
            if (!this.roomFor(1)) break;
            Row r = new Row();
            r.file = p;
            r.label = p.getFileName().toString();
            this.rows.add(r);
        }
        if (bad) {
            this.full = Component.m_237115_((String)"cinebloco.gui.tape.bad_drop").getString();
            this.fullAt = System.currentTimeMillis();
        }
        this.scrollToEnd();
    }

    private void pickFiles() {
        if (FilePicker.isOpen()) {
            return;
        }
        if (!ClientPolicy.canSendFiles()) {
            this.full = Component.m_237115_((String)ClientPolicy.filesBlockedKey()).getString();
            this.fullAt = System.currentTimeMillis();
            return;
        }
        FilePicker.openMany(Component.m_237115_((String)"cinebloco.gui.tape.pick_title").getString(), Component.m_237115_((String)"cinebloco.gui.tape.pick_filter").getString(), true, paths -> {
            if (Minecraft.m_91087_().f_91080_ == this) {
                this.addFiles((List<Path>)paths);
            }
        });
    }

    public void m_7400_(List<Path> paths) {
        this.addFiles(paths);
    }

    private void paste() {
        String clip = Minecraft.m_91087_().f_91068_.m_90876_().strip();
        if (clip.isEmpty()) {
            return;
        }
        this.field.m_94144_(clip);
        this.focar(this.field);
    }

    private void remove(int i) {
        if (i < 0 || i >= this.rows.size()) {
            return;
        }
        Row r = this.rows.remove(i);
        if (r.upload != null && r.upload.phase().active()) {
            r.upload.cancel();
        }
        if (r.ready()) {
            this.markDirty();
        }
    }

    private void markDirty() {
        this.dirty = true;
        this.dirtyAt = System.currentTimeMillis();
    }

    private void scrollToEnd() {
        this.scrollTarget = Math.max(0, this.rows.size() * 22 - 195);
    }

    public void m_86600_() {
        String n;
        this.field.m_94120_();
        this.nameField.m_94120_();
        this.covers.tick();
        if (!PendriveItem.is(this.held())) {
            this.m_7379_();
            return;
        }
        long now = System.currentTimeMillis();
        for (int i = 0; i < this.rows.size(); ++i) {
            Row r = this.rows.get(i);
            if (r.importing != null && r.importing.isDone()) {
                try {
                    ImportResult res = r.importing.join();
                    r.importing = null;
                    List<MediaItem> got = res.items();
                    if (got.isEmpty()) {
                        r.error = Component.m_237115_((String)"cinebloco.gui.tape.nothing").getString();
                    } else {
                        int room = 32 - this.rows.size() + 1;
                        this.rows.remove(i);
                        for (int k = 0; k < Math.min(room, got.size()); ++k) {
                            Row nr = new Row();
                            nr.item = got.get(k);
                            this.rows.add(i + k, nr);
                        }
                        if (got.size() > room) {
                            this.warnFull();
                        }
                        this.markDirty();
                    }
                }
                catch (Exception e) {
                    Throwable root = e.getCause() != null ? e.getCause() : e;
                    r.importing = null;
                    String string = r.error = root.getMessage() == null ? root.toString() : root.getMessage();
                }
            }
            if (r.searching == null || !r.searching.isDone()) continue;
            try {
                List<YtDlp.SearchHit> hits = r.searching.join();
                r.searching = null;
                if (hits.isEmpty()) {
                    r.error = Component.m_237110_((String)"cinebloco.gui.tape.search_none", (Object[])new Object[]{r.label}).getString();
                    continue;
                }
                YtDlp.SearchHit h = hits.get(0);
                r.item = new MediaItem(h.url(), h.title(), h.durationMs(), YtDlp.knownThumb(h.url()), "youtube");
                this.markDirty();
                continue;
            }
            catch (Exception e) {
                r.searching = null;
                r.error = Component.m_237110_((String)"cinebloco.gui.tape.search_none", (Object[])new Object[]{r.label}).getString();
            }
        }
        FileUpload cur = FileUpload.current();
        boolean busy = cur != null && cur.phase().active();
        for (Row r : this.rows) {
            if (r.upload != null && r.upload.phase() == FileUpload.Phase.DONE && r.upload.ref() != null && !r.ready()) {
                String n2 = r.upload.name;
                int dot = n2.lastIndexOf(46);
                r.item = new MediaItem(r.upload.ref().url(), TapeScreen.clean(dot > 0 ? n2.substring(0, dot) : n2), 0L, "", MusicSource.DIRECT.id);
                this.markDirty();
                continue;
            }
            if (r.upload == null || r.upload.phase() != FileUpload.Phase.FAILED || r.error != null) continue;
            r.error = r.upload.errorText();
        }
        if (!busy) {
            for (Row r : this.rows) {
                if (r.file == null || r.upload != null || r.error != null) continue;
                r.upload = FileUpload.start(r.file);
                break;
            }
        }
        if (this.dirty && now - this.dirtyAt >= 400L && this.dragIndex < 0) {
            this.save();
        }
        if (!(n = PendriveItem.cleanName(this.nameField.m_94155_())).equals(this.sentName) && now - this.nameAt >= 700L) {
            this.sendName(n);
        }
        if (this.full != null && now - this.fullAt > 4500L) {
            this.full = null;
        }
    }

    private void save() {
        this.dirty = false;
        ArrayList<MediaItem> items = new ArrayList<MediaItem>();
        for (Row r : this.rows) {
            if (!r.ready()) continue;
            items.add(r.item);
        }
        PlaylistUploader.sendPendrive(this.hand, items);
    }

    private void sendName(String n) {
        this.sentName = n;
        CBNetwork.sendToServer(new C2SPendriveName(this.hand, n));
    }

    public void m_7861_() {
        String n;
        if (this.dirty) {
            this.save();
        }
        if (!(n = PendriveItem.cleanName(this.nameField.m_94155_())).equals(this.sentName)) {
            this.sendName(n);
        }
        for (Row r : this.rows) {
            if (r.upload == null || !r.upload.phase().active()) continue;
            r.upload.cancel();
        }
        this.covers.releaseAll();
        if (autotestLast == this) {
            autotestLast = null;
        }
        super.m_7861_();
    }

    public void m_88315_(GuiGraphics g, int mx, int my, float pt) {
        this.beginFrame((int)Math.floor(this.escala.x(mx)), (int)Math.floor(this.escala.y(my)));
        this.m_280273_(g);
        g.m_280168_().m_85836_();
        this.escala.aplicar(g);
        Font f = this.f_96547_;
        String nome = this.nameField.m_94155_().strip();
        this.m.janela(g, f, 6, 4, 444, 256, nome.isEmpty() ? PendriveScreen.t("arquivos", new Object[0]) : PendriveScreen.t("titulo", nome));
        this.m.semaforo(g, "j", 11, 7, () -> ((PendriveScreen)this).m_7379_(), null, null, (Component)Component.m_237115_((String)"cinebloco.gui.close"), null);
        this.zone("janela", 6.0f, 4.0f, 444.0f, 256.0f, () -> {}, null, true);
        this.lateral(g, f);
        this.barra(g, f);
        this.lista(g, f);
        this.rodape(g, f);
        this.dica(g, f);
        g.m_280168_().m_85849_();
    }

    private void lateral(GuiGraphics g, Font f) {
        int x = 6;
        int y = 16;
        Mesa.redondo(g, x, y, 110, 244, 4, this.m.lateral, false, true);
        g.m_280509_(x + 110 - 4, y, x + 110, 256, this.m.lateral);
        g.m_280509_(x + 110, y, x + 110 + 1, 260, this.m.fio);
        float tt = (float)(System.currentTimeMillis() % 6000L) / 6000.0f * ((float)Math.PI * 2);
        Mesa.disco(g, x + 55, y + 40, 15, Draw.alpha(this.m.realce, 0.14f));
        g.m_280168_().m_85836_();
        g.m_280168_().m_252880_((float)x + 55.0f, (float)(y + 40), 120.0f);
        g.m_280168_().m_252781_(Axis.f_252436_.m_252977_((float)Math.sin(tt) * 18.0f));
        g.m_280168_().m_252781_(Axis.f_252529_.m_252977_((float)Math.cos(tt) * 6.0f));
        g.m_280168_().m_85841_(3.6f, 3.6f, 3.6f);
        g.m_280168_().m_252880_(0.0f, 0.0f, -150.0f);
        g.m_280480_(this.held(), -8, -8);
        g.m_280168_().m_85849_();
        int ny = y + 78;
        this.m.campo(g, x + 8, ny, 94, 13, this.nameField.m_93696_());
        Mesa.campoDeTexto(g, f, this.nameField, x + 12, ny + 3, 86, Component.m_237115_((String)"cinebloco.pendrive.name_hint").getString(), this.m.texto, this.m.apagado);
        this.zone("nome_box", x + 8, ny, 94.0f, 13.0f, () -> this.focar(this.nameField), (Component)Component.m_237115_((String)"cinebloco.pendrive.rename"), true);
        int usado = this.used();
        int cabe = 32;
        boolean cheio = usado >= cabe;
        Mesa.texto(g, f, PendriveScreen.t("usado", usado, cabe), x + 8, ny + 20, this.m.texto);
        Mesa.redondo(g, x + 8, ny + 31, 94, 5, 2, this.m.trilho);
        int larg = Math.round(94.0f * Math.min(1.0f, (float)usado / (float)cabe));
        if (larg > 0) {
            Mesa.redondo(g, x + 8, ny + 31, Math.max(4, larg), 5, 2, cheio ? this.m.perigo : this.m.realce);
        }
        Mesa.texto(g, f, cheio ? PendriveScreen.t("cheio", new Object[0]) : PendriveScreen.t("livres", cabe - usado), x + 8, ny + 39, cheio ? this.m.perigo : this.m.fraco);
        g.m_280509_(x + 8, ny + 52, x + 110 - 8, ny + 53, this.m.fio);
        int ly = ny + 58;
        for (FormattedCharSequence linha : f.m_92923_((FormattedText)Component.m_237113_((String)PendriveScreen.t("toca", new Object[0])), 94)) {
            g.m_280649_(f, linha, x + 8, ly, this.m.fraco, false);
            ly += 10;
        }
        ly = 234;
        for (FormattedCharSequence linha : f.m_92923_((FormattedText)Component.m_237115_((String)"cinebloco.pendrive.dye"), 94)) {
            g.m_280649_(f, linha, x + 8, ly, this.m.apagado, false);
            ly += 10;
        }
    }

    private void barra(GuiGraphics g, Font f) {
        int y = 21;
        this.m.campo(g, 124, y, 218, 13, this.field.m_93696_());
        String texto = this.field.m_94155_().strip();
        if (!texto.isEmpty() && PlayerScreen.looksLikeUrl(texto)) {
            Mesa.disco(g, 132, y + 6, 3, 0xFF000000 | UiTheme.brandColor(MusicSource.detect(texto)) & 0xFFFFFF);
        } else {
            Mesa.glifo(g, Glifo.BUSCA, 128, y + 2, this.m.fraco);
        }
        Mesa.campoDeTexto(g, f, this.field, 139, y + 3, 198, PendriveScreen.t("campo", new Object[0]), this.m.texto, this.m.apagado);
        this.zone("campo_box", 124.0f, y, 218.0f, 13.0f, () -> this.focar(this.field), null, true);
        int bx = 348;
        this.m.botaoGlifo(g, "colar", Glifo.COLAR, bx, y + 2, this::paste, (Component)Component.m_237115_((String)"cinebloco.gui.paste"), true, false, this.m.fraco);
        boolean arquivos = ClientPolicy.canSendFiles();
        this.m.botaoGlifo(g, "escolher", Glifo.PASTA, bx + 15, y + 2, this::pickFiles, (Component)Component.m_237115_((String)(arquivos ? "cinebloco.pendrive.pick" : ClientPolicy.filesBlockedKey())), arquivos, false, this.m.fraco);
        this.m.botao(g, f, "adicionar", 380, y, 62, Component.m_237115_((String)"cinebloco.pendrive.add").getString(), 1, this::add, null, !this.field.m_94155_().isBlank());
    }

    private void lista(GuiGraphics g, Font f) {
        int h = 195;
        if (this.rows.isEmpty()) {
            this.soltar(g, f, 124, 41, 318, h);
            return;
        }
        float maxScroll = Math.max(0, this.rows.size() * 22 - h);
        this.scrollTarget = Math.max(0.0f, Math.min(maxScroll, this.scrollTarget));
        float sc = this.scroll.to(this.scrollTarget);
        this.escala.recortar(g, 122, 41, 444, 236);
        for (int i = 0; i < this.rows.size(); ++i) {
            int ry = Math.round((float)(41 + i * 22) - sc);
            if (ry + 22 < 41 || ry > 236) continue;
            this.linha(g, f, i, this.rows.get(i), 124, ry, 312);
        }
        g.m_280618_();
        if (maxScroll > 0.0f) {
            int alto = Math.max(14, Math.round((float)(h * h) / (float)(this.rows.size() * 22)));
            Mesa.redondo(g, 439, 41 + Math.round((float)(h - alto) * (sc / maxScroll)), 3, alto, 1, this.m.apagado);
        }
    }

    private void linha(GuiGraphics g, Font f, int i, Row r, int x, int y, int w) {
        String sub;
        ImageCache.Entry e;
        String id = "row_" + i;
        boolean hv = this.dragIndex < 0 && this.mouseX >= x && this.mouseX < x + w && this.mouseY >= y && this.mouseY < y + 22 && this.mouseY >= 41 && this.mouseY < 236;
        float a = this.hover(id).to(hv || this.dragIndex == i ? 1.0f : 0.0f);
        if (this.dragIndex == i) {
            Mesa.redondo(g, x, y, w, 21, 3, Draw.alpha(this.m.realce, 0.18f));
        } else if (a > 0.01f) {
            Mesa.redondo(g, x, y, w, 21, 3, this.m.linhaMouse);
        }
        for (int k = 0; k < 3; ++k) {
            int cor = Draw.mix(this.m.apagado, this.m.fraco, a);
            g.m_280509_(x + 3, y + 7 + k * 3, x + 4, y + 8 + k * 3, cor);
            g.m_280509_(x + 6, y + 7 + k * 3, x + 7, y + 8 + k * 3, cor);
        }
        int tx = x + 11;
        int ty = y + 3;
        FileRef ref = r.item != null ? FileRef.parse(r.item.url()) : null;
        ImageCache.Entry entry = e = r.item != null && ref == null ? this.covers.get(Covers.thumbOf(r.item), 96) : null;
        if (e != null && e.status() == ImageCache.Status.READY) {
            float[] uv = Draw.coverUv(e.width(), e.height(), 27.0f, 15.0f);
            Draw.texRound(g, e.texture(), tx, ty, 27.0f, 15.0f, 0.0f, uv[0], uv[1], uv[2], uv[3], -1);
        } else {
            FileRef.Kind k = ref != null ? ref.kind() : (r.file != null ? FileRef.kindOf(FileRef.extOf(r.file.getFileName().toString())) : null);
            Mesa.redondo(g, tx, ty, 27, 15, 2, Draw.mix(this.m.realce, this.m.escuro ? -16777216 : -1, 0.25f));
            Glifo gl = r.searching != null ? Glifo.BUSCA : (r.importing != null ? Glifo.TRANSMITIR : (k == FileRef.Kind.AUDIO ? Glifo.MUSICA : (k == FileRef.Kind.IMAGE ? Glifo.FOTO : Glifo.PLAY)));
            Mesa.glifo(g, gl, tx + 9, ty + 3, -1);
        }
        int nx = tx + 32;
        int direita = x + w - 20;
        String titulo = r.item != null ? (r.item.title().isEmpty() ? (r.label.isEmpty() ? r.item.url() : r.label) : r.item.title()) : r.label;
        Mesa.texto(g, f, Mesa.cortar(f, titulo, direita - nx), nx, y + 2, r.error != null ? this.m.fraco : this.m.texto);
        int corSub = this.m.fraco;
        if (r.error != null) {
            sub = r.error;
            corSub = this.m.perigo;
        } else if (r.importing != null) {
            sub = Component.m_237115_((String)"cinebloco.gui.tape.reading").getString();
        } else if (r.searching != null) {
            sub = Component.m_237110_((String)"cinebloco.gui.tape.searching", (Object[])new Object[]{r.label}).getString();
        } else if (r.file != null && !r.ready()) {
            FileUpload u = r.upload;
            sub = u == null ? Component.m_237115_((String)"cinebloco.pendrive.waiting").getString() : (u.phase() == FileUpload.Phase.HASHING ? Component.m_237110_((String)"cinebloco.gui.tape.preparing", (Object[])new Object[]{Math.round(u.progress() * 100.0f) + "%"}).getString() : Component.m_237110_((String)"cinebloco.gui.tape.sending", (Object[])new Object[]{Math.round(u.progress() * 100.0f) + "%"}).getString());
            corSub = this.m.realce;
        } else {
            String dur = r.item.hintMs() > 0L ? PlayerScreen.fmt(r.item.hintMs()) : "";
            MusicSource ms = MusicSource.detect(r.item.url());
            String src = ref != null ? Component.m_237115_((String)"cinebloco.pendrive.pc_file").getString() : (ms == MusicSource.DIRECT || ms == MusicSource.OTHER ? PendriveScreen.host(r.item.url()) : ms.label);
            sub = dur.isEmpty() ? src : dur + " \u00b7 " + src;
        }
        Mesa.texto(g, f, Mesa.cortar(f, sub, direita - nx), nx, y + 11, corSub);
        if (!(r.ready() || r.error != null || r.importing == null && r.searching == null)) {
            Mesa.esperando(g, x + w - 10, y + 10, this.m.fraco);
        }
        if (r.upload != null && r.upload.phase().active()) {
            g.m_280509_(nx, y + 22 - 2, direita, y + 22 - 1, this.m.trilho);
            g.m_280509_(nx, y + 22 - 2, nx + Math.max(1, Math.round((float)(direita - nx) * r.upload.progress())), y + 22 - 1, this.m.realce);
        }
        int zy0 = Math.max(y, 41);
        int zy1 = Math.min(y + 22, 236);
        if (zy1 - zy0 < 4) {
            return;
        }
        this.zone(id, x, zy0, w - 18, zy1 - zy0, () -> {}, null, true);
        if (a > 0.01f && y + 4 >= 41 && y + 17 <= 236 && (r.ready() || r.error != null || r.file != null)) {
            this.m.botaoGlifo(g, "del_" + i, Glifo.FECHAR, x + w - 14, y + 6, () -> this.remove(i), (Component)Component.m_237115_((String)"cinebloco.pendrive.remove"), true, false, this.m.fraco);
        }
    }

    private void soltar(GuiGraphics g, Font f, int x, int y, int w, int h) {
        boolean arquivos = ClientPolicy.canSendFiles();
        boolean em = arquivos && this.mouseX >= x && this.mouseX < x + w && this.mouseY >= y && this.mouseY < y + h;
        float a = this.hover("soltar").to(em ? 1.0f : 0.0f);
        Mesa.redondo(g, x, y, w, h, 5, Draw.alpha(this.m.realce, 0.05f + 0.05f * a));
        Mesa.tracejado(g, x, y, w, h, arquivos ? Draw.alpha(this.m.realce, 0.55f + 0.35f * a) : this.m.apagado);
        int cx = x + w / 2;
        int cy = y + h / 2;
        g.m_280168_().m_85836_();
        g.m_280168_().m_252880_((float)(cx - 13), (float)(cy - 38), 0.0f);
        g.m_280168_().m_85841_(3.0f, 3.0f, 1.0f);
        Mesa.glifo(g, Glifo.PASTA, 0, 0, arquivos ? this.m.realce : this.m.apagado);
        g.m_280168_().m_85849_();
        Mesa.centro(g, f, Component.m_237115_((String)(arquivos ? "cinebloco.pendrive.empty_drop" : "cinebloco.gui.tape.links_only")).getString(), cx, cy + 2, this.m.texto);
        Mesa.centro(g, f, Component.m_237110_((String)"cinebloco.pendrive.empty_sub", (Object[])new Object[]{32}).getString(), cx, cy + 14, this.m.fraco);
        if (arquivos) {
            this.zone("soltar", x, y, w, h, this::pickFiles, (Component)Component.m_237115_((String)"cinebloco.pendrive.pick"), true);
        }
    }

    private void rodape(GuiGraphics g, Font f) {
        int y = 241;
        g.m_280509_(117, y, 450, y + 1, this.m.fio);
        String texto = this.full != null ? this.full : Component.m_237115_((String)"cinebloco.pendrive.footer").getString();
        Mesa.texto(g, f, Mesa.cortar(f, texto, 252), 124, y + 6, this.full != null ? this.m.perigo : this.m.fraco);
        this.m.botao(g, f, "pronto", 386, y + 4, 56, Component.m_237115_((String)"cinebloco.pendrive.done").getString(), 1, () -> ((PendriveScreen)this).m_7379_(), null, true);
    }

    private void dica(GuiGraphics g, Font f) {
        CbScreen.Zone z = this.zoneAt(this.mouseX, this.mouseY);
        String id = z == null ? "" : z.id();
        long agora = System.currentTimeMillis();
        if (!id.equals(this.dicaDe)) {
            this.dicaDe = id;
            this.dicaDesde = agora;
        }
        if (z != null && z.tip() != null && agora - this.dicaDesde >= 450L && this.dragIndex < 0) {
            this.m.dica(g, f, z.tip().getString(), 6, 4, 450, 260);
        }
    }

    private int rowAt(double my) {
        if (my < 41.0 || my >= 236.0) {
            return -1;
        }
        int i = (int)((my - 41.0 + (double)this.scroll.get()) / 22.0);
        return i >= 0 && i < this.rows.size() ? i : -1;
    }

    public boolean m_6375_(double mxTela, double myTela, int button) {
        double mx = this.escala.x(mxTela);
        double my = this.escala.y(myTela);
        if (mx < 6.0 || mx >= 450.0 || my < 4.0 || my >= 260.0) {
            this.m_7379_();
            return true;
        }
        CbScreen.Zone z = this.zoneAt(mx, my);
        if (button != 0 || z == null || z.id().equals("janela")) {
            this.focar(null);
            return true;
        }
        if (z.id().startsWith("row_")) {
            int i = this.rowAt(my);
            if (i >= 0) {
                this.dragIndex = i;
                this.dragGrabY = my - (double)((float)(41 + i * 22) - this.scroll.get());
            }
            this.focar(null);
            return true;
        }
        boolean campo = z.id().endsWith("_box");
        if (!campo) {
            this.focar(null);
        }
        if (z.enabled()) {
            if (!campo) {
                Mesa.somMouse();
            }
            z.action().run();
            if (campo) {
                EditBox f = z.id().equals("nome_box") ? this.nameField : this.field;
                f.m_6375_(Math.max(mx, (double)f.m_252754_()), (double)(f.m_252907_() + 2), button);
            }
        }
        return true;
    }

    public boolean m_7979_(double mxTela, double myTela, int button, double dx, double dy) {
        if (this.dragIndex >= 0) {
            double my = this.escala.y(myTela);
            int to = Math.max(0, Math.min(this.rows.size() - 1, (int)((my - this.dragGrabY - 41.0 + (double)this.scroll.get() + 11.0) / 22.0)));
            if (to != this.dragIndex) {
                Row r = this.rows.remove(this.dragIndex);
                this.rows.add(to, r);
                this.dragIndex = to;
            }
            return true;
        }
        return super.m_7979_(mxTela, myTela, button, dx, dy);
    }

    public boolean m_6348_(double mx, double my, int button) {
        if (this.dragIndex >= 0) {
            this.dragIndex = -1;
            this.markDirty();
            return true;
        }
        return super.m_6348_(mx, my, button);
    }

    public boolean m_6050_(double mxTela, double myTela, double delta) {
        double mx = this.escala.x(mxTela);
        double my = this.escala.y(myTela);
        if (mx >= 124.0 && mx < 442.0 && my >= 41.0 && my < 236.0) {
            this.scrollTarget -= (float)delta * 22.0f;
            return true;
        }
        return super.m_6050_(mxTela, myTela, delta);
    }

    public boolean m_7933_(int key, int scan, int mods) {
        if (key == 257 || key == 335) {
            if (this.m_7222_() == this.nameField) {
                this.focar(this.field);
                return true;
            }
            this.add();
            return true;
        }
        if (Screen.m_96630_((int)key) && this.m_7222_() == null) {
            this.paste();
            return true;
        }
        return super.m_7933_(key, scan, mods);
    }

    public static void autotest(String action, String arg) {
        PendriveScreen s = autotestLast;
        if (s == null || Minecraft.m_91087_().f_91080_ != s) {
            return;
        }
        switch (action) {
            case "link": {
                s.field.m_94144_(arg);
                s.add();
                break;
            }
            case "arquivo": {
                s.addFiles(List.of(Path.of(arg, new String[0])));
                break;
            }
            case "nome": {
                s.nameField.m_94144_(arg);
                break;
            }
            case "tirar": {
                s.remove(Integer.parseInt(arg));
                break;
            }
        }
    }

    public static String autotestState() {
        PendriveScreen s = autotestLast;
        if (s == null) {
            return "tela fechada";
        }
        StringBuilder b = new StringBuilder();
        b.append(s.rows.size()).append(" na lista | nome=\"").append(s.nameField.m_94155_()).append("\"");
        for (Row r : s.rows) {
            b.append(" | ");
            if (r.ready()) {
                b.append(r.item.title().isEmpty() ? r.item.url() : r.item.title());
                continue;
            }
            if (r.error != null) {
                b.append("ERRO ").append(r.error);
                continue;
            }
            if (r.upload != null) {
                b.append("subindo ").append((Object)r.upload.phase()).append(' ').append(Math.round(r.upload.progress() * 100.0f)).append('%');
                continue;
            }
            b.append("chegando: ").append(r.label);
        }
        return b.toString();
    }

    private static String host(String url) {
        try {
            String h = URI.create(url).getHost();
            return h == null ? url : (h.startsWith("www.") ? h.substring(4) : h);
        }
        catch (Exception e) {
            return url;
        }
    }

    String shownName() {
        String n = this.nameField.m_94155_().strip();
        return n.isEmpty() ? Component.m_237115_((String)"item.cinebloco.pendrive").getString() : n.toLowerCase(Locale.ROOT);
    }

    private static final class Row {
        @Nullable
        MediaItem item;
        String label = "";
        @Nullable
        CompletableFuture<ImportResult> importing;
        @Nullable
        CompletableFuture<List<YtDlp.SearchHit>> searching;
        @Nullable
        Path file;
        @Nullable
        FileUpload upload;
        @Nullable
        String error;

        private Row() {
        }

        boolean ready() {
            return this.item != null;
        }
    }
}

