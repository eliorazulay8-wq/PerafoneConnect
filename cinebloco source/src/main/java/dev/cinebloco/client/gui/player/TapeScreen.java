/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  javax.annotation.Nullable
 *  net.minecraft.ChatFormatting
 *  net.minecraft.client.Minecraft
 *  net.minecraft.client.gui.Font
 *  net.minecraft.client.gui.GuiGraphics
 *  net.minecraft.client.gui.components.EditBox
 *  net.minecraft.client.gui.components.events.GuiEventListener
 *  net.minecraft.client.gui.screens.Screen
 *  net.minecraft.client.multiplayer.ClientLevel
 *  net.minecraft.network.chat.Component
 *  net.minecraft.network.chat.FormattedText
 *  net.minecraft.network.chat.MutableComponent
 *  net.minecraft.resources.ResourceLocation
 *  net.minecraft.sounds.SoundEvent
 *  net.minecraft.util.FormattedCharSequence
 *  net.minecraft.world.InteractionHand
 *  net.minecraft.world.item.Item
 *  net.minecraft.world.item.ItemStack
 */
package dev.cinebloco.client.gui.player;

import dev.cinebloco.CBSons;
import dev.cinebloco.CineBloco;
import dev.cinebloco.client.ClientPolicy;
import dev.cinebloco.client.files.FilePicker;
import dev.cinebloco.client.files.FileUpload;
import dev.cinebloco.client.gui.Draw;
import dev.cinebloco.client.gui.UiTheme;
import dev.cinebloco.client.gui.player.CbScreen;
import dev.cinebloco.client.gui.player.Covers;
import dev.cinebloco.client.gui.player.Escala;
import dev.cinebloco.client.gui.player.Mesa;
import dev.cinebloco.client.gui.player.PlayerScreen;
import dev.cinebloco.client.gui.player.Retro;
import dev.cinebloco.client.library.MediaLibrary;
import dev.cinebloco.client.media.ImageCache;
import dev.cinebloco.client.media.MediaUrls;
import dev.cinebloco.client.media.YtDlp;
import dev.cinebloco.client.media.imports.ImportResult;
import dev.cinebloco.client.media.imports.MediaImporter;
import dev.cinebloco.client.media.imports.MusicSource;
import dev.cinebloco.client.peraos.Glifo;
import dev.cinebloco.files.FileRef;
import dev.cinebloco.item.TapeItem;
import dev.cinebloco.net.C2STapeRecord;
import dev.cinebloco.net.CBNetwork;
import dev.cinebloco.screen.MediaItem;
import dev.cinebloco.security.UrlPolicy;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.CompletableFuture;
import java.util.regex.Pattern;
import javax.annotation.Nullable;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.FormattedText;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

public class TapeScreen
extends CbScreen {
    private static final int DW = 428;
    private static final int DH = 254;
    private static final ResourceLocation FUNDO_VHS = CineBloco.id("textures/gui/retro/fita_vhs.png");
    private static final ResourceLocation FUNDO_K7 = CineBloco.id("textures/gui/retro/fita_k7.png");
    private static final int CX0 = 96;
    private static final int CY0 = 8;
    private static final int CX1 = 368;
    private static final int CY1 = 24;
    private static final int FX0 = 234;
    private static final int FY0 = 46;
    private static final int FW = 174;
    private static final int FH = 98;
    private static final int INFO_X = 237;
    private static final int INFO_W = 168;
    private static final int VERDE_TINTA = -13735110;
    private static final long TYPE_DELAY_MS = 350L;
    private static final int RECENTS = 4;
    @Nullable
    private static FileUpload pendingUpload;
    @Nullable
    private static TapeScreen autotestLast;
    private final InteractionHand hand;
    private final boolean vhs;
    private final String initialUrl;
    private final String initialTitle;
    private final boolean recorded;
    private final Escala escala = new Escala(428, 254);
    private EditBox urlField;
    private EditBox titleField;
    private String teclaApertada = "";
    private String dicaDe = "";
    private long teclaApertadaEm;
    private long dicaDesde;
    private float vu;
    final Covers covers = new Covers();
    private String typed = "";
    private long typedAt;
    @Nullable
    private CompletableFuture<ImportResult> importing;
    private String importingUrl = "";
    @Nullable
    private ImportResult card;
    @Nullable
    private String cardError;
    @Nullable
    private CompletableFuture<List<YtDlp.SearchHit>> searching;
    private String searchQuery = "";
    @Nullable
    private List<YtDlp.SearchHit> hits;
    private int hit;
    private boolean searchFailed;
    @Nullable
    private FileUpload upload;
    @Nullable
    private FileRef keptFile;
    @Nullable
    private String dropError;
    private long dropErrorAt;
    @Nullable
    private ImageCache.Entry filePreview;
    @Nullable
    private FileRef filePreviewRef;
    private boolean titleTouched;
    private boolean settingTitle;
    private boolean pending;
    private long eraseArmedAt;
    private boolean finished;
    private boolean recentsArmed;
    private static final Pattern NOISE;

    public TapeScreen(InteractionHand hand) {
        super((Component)Component.m_237115_((String)"cinebloco.gui.tape.title"));
        TapeItem t;
        this.hand = hand;
        ItemStack s = this.held();
        Item item = s.m_41720_();
        this.vhs = !(item instanceof TapeItem) || (t = (TapeItem)item).isVhs();
        this.initialUrl = TapeItem.url(s);
        this.initialTitle = TapeItem.title(s);
        this.recorded = TapeItem.isRecorded(s);
        this.keptFile = FileRef.parse(this.initialUrl);
        UiTheme.accent = this.vhs ? -10777345 : -19129;
        FileUpload cur = FileUpload.current();
        if (cur != null && cur == pendingUpload && cur.phase().active()) {
            this.upload = cur;
            this.pending = true;
        }
        autotestLast = this;
    }

    private ItemStack held() {
        Minecraft mc = Minecraft.m_91087_();
        return mc.f_91074_ == null ? ItemStack.f_41583_ : mc.f_91074_.m_21120_(this.hand);
    }

    public boolean m_7043_() {
        return false;
    }

    protected void m_7856_() {
        String title;
        this.escala.medir(this.f_96543_, this.f_96544_);
        String url = this.urlField != null ? this.urlField.m_94155_() : (this.keptFile != null ? "" : this.initialUrl);
        String string = title = this.titleField != null ? this.titleField.m_94155_() : this.initialTitle;
        boolean urlFocus = this.urlField == null ? this.keptFile == null && this.upload == null : this.urlField.m_93696_();
        boolean titleFocus = this.titleField != null && this.titleField.m_93696_();
        this.urlField = new EditBox(this.f_96547_, 101, 12, 262, 10, (Component)Component.m_237115_((String)"cinebloco.gui.url"));
        this.urlField.m_94199_(2048);
        this.urlField.m_94182_(false);
        this.urlField.m_94144_(url);
        this.urlField.m_94151_(this::onTyped);
        this.urlField.f_93624_ = this.upload == null && this.keptFile == null;
        this.m_7787_((GuiEventListener)this.urlField);
        this.titleField = new EditBox(this.f_96547_, 42, 111, 138, 10, (Component)Component.m_237115_((String)"cinebloco.gui.tape.name"));
        this.titleField.m_94199_(32);
        this.titleField.m_94182_(false);
        this.settingTitle = true;
        this.titleField.m_94144_(title);
        this.settingTitle = false;
        this.titleField.m_94151_(s -> {
            if (!this.settingTitle) {
                this.titleTouched = true;
            }
        });
        this.m_7787_((GuiEventListener)this.titleField);
        if (this.typed.isEmpty() && !url.isBlank()) {
            this.typed = url.strip();
            this.typedAt = 0L;
        }
        if (titleFocus) {
            this.m_7522_((GuiEventListener)this.titleField);
        } else if (urlFocus && this.urlField.f_93624_) {
            this.m_7522_((GuiEventListener)this.urlField);
        }
    }

    private void onTyped(String s) {
        String t = s.strip();
        if (t.equals(this.typed)) {
            return;
        }
        this.typed = t;
        this.typedAt = System.currentTimeMillis();
        this.pending = false;
    }

    private static boolean looksLikeUrl(String s) {
        return PlayerScreen.looksLikeUrl(s);
    }

    private static String normalizedUrl(String s) {
        Object t = s.strip();
        if (((String)t).startsWith("www.") || !((String)t).contains("://") && !((String)t).startsWith("spotify:")) {
            t = "https://" + (String)t;
        }
        return t;
    }

    private void startImport(String url) {
        boolean importer;
        this.importingUrl = url;
        this.card = null;
        this.cardError = null;
        this.importing = null;
        UrlPolicy.Check c = ClientPolicy.check(url);
        MusicSource src = MusicSource.detect(url);
        boolean bl = importer = src == MusicSource.SPOTIFY || src == MusicSource.APPLE || src == MusicSource.DEEZER;
        if (!importer && !c.status().usable() && c.status() != UrlPolicy.Status.NOT_ALLOWED) {
            this.cardError = ClientPolicy.erro(c.status(), "fita");
            return;
        }
        this.importing = MediaImporter.load(url);
    }

    private void startSearch(String q) {
        this.searchQuery = q;
        this.hits = null;
        this.hit = 0;
        this.searchFailed = false;
        this.searching = YtDlp.search(q, 6);
    }

    void chooseFile(Path p) {
        if (!Files.isRegularFile(p, new LinkOption[0]) || FileRef.kindOf(FileRef.extOf(p.getFileName().toString())) == null) {
            this.dropError = Component.m_237115_((String)"cinebloco.gui.tape.bad_drop").getString();
            this.dropErrorAt = System.currentTimeMillis();
            return;
        }
        if (this.upload != null && this.upload.phase().active() && this.upload != pendingUpload) {
            this.upload.cancel();
        }
        pendingUpload = null;
        this.dropError = null;
        this.keptFile = null;
        this.pending = false;
        this.upload = FileUpload.start(p);
        this.urlField.f_93624_ = false;
        if (this.m_7222_() == this.urlField) {
            this.m_7522_(null);
        }
    }

    private void clearFile() {
        if (this.upload != null && this.upload.phase().active()) {
            this.upload.cancel();
        }
        if (this.upload == pendingUpload) {
            pendingUpload = null;
        }
        this.upload = null;
        this.keptFile = null;
        this.pending = false;
        this.releasePreview();
        this.urlField.f_93624_ = true;
        this.m_7522_((GuiEventListener)this.urlField);
    }

    private void pickFile() {
        if (FilePicker.isOpen()) {
            return;
        }
        String title = Component.m_237115_((String)(this.vhs ? "cinebloco.gui.tape.pick_title" : "cinebloco.gui.tape.pick_title_cassete")).getString();
        String filter = Component.m_237115_((String)(this.vhs ? "cinebloco.gui.tape.pick_filter" : "cinebloco.gui.tape.pick_filter_cassete")).getString();
        FilePicker.open(title, filter, this.vhs, p -> {
            if (Minecraft.m_91087_().f_91080_ == this) {
                this.chooseFile((Path)p);
            }
        });
    }

    public void m_7400_(List<Path> paths) {
        for (Path p : paths) {
            if (!Files.isRegularFile(p, new LinkOption[0]) || FileRef.kindOf(FileRef.extOf(p.getFileName().toString())) == null) continue;
            this.chooseFile(p);
            return;
        }
        this.dropError = Component.m_237115_((String)"cinebloco.gui.tape.bad_drop").getString();
        this.dropErrorAt = System.currentTimeMillis();
    }

    private void paste() {
        String clip = Minecraft.m_91087_().f_91068_.m_90876_().strip();
        if (clip.isEmpty()) {
            return;
        }
        if (this.upload != null || this.keptFile != null) {
            this.clearFile();
        }
        this.urlField.m_94144_(clip);
        this.m_7522_((GuiEventListener)this.urlField);
        this.typedAt = 0L;
    }

    @Nullable
    private Target target() {
        String title = this.titleValue();
        if (this.upload != null) {
            FileRef ref = this.upload.ref();
            return switch (this.upload.phase()) {
                case FileUpload.Phase.DONE -> {
                    if (ref == null) {
                        yield null;
                    }
                    yield new Target(ref.url(), title, true);
                }
                case FileUpload.Phase.HASHING, FileUpload.Phase.OFFERED, FileUpload.Phase.SENDING -> new Target("", title, false);
                default -> null;
            };
        }
        if (this.keptFile != null) {
            return new Target(this.keptFile.url(), title, true);
        }
        if (this.typed.isEmpty()) {
            return null;
        }
        if (FileRef.is(this.typed)) {
            FileRef r = FileRef.parse(this.typed);
            return r == null ? null : new Target(r.url(), title, true);
        }
        if (TapeScreen.looksLikeUrl(this.typed)) {
            boolean importer;
            String url = TapeScreen.normalizedUrl(this.typed);
            UrlPolicy.Check c = ClientPolicy.check(url);
            MusicSource src = MusicSource.detect(url);
            boolean bl = importer = src == MusicSource.SPOTIFY || src == MusicSource.APPLE || src == MusicSource.DEEZER;
            if (this.card != null && url.equals(this.importingUrl) && !this.card.items().isEmpty()) {
                return new Target(this.card.items().get(0).url(), title, true);
            }
            if (importer || MediaUrls.isPlaylist(url)) {
                return this.cardError != null && url.equals(this.importingUrl) ? null : new Target("", title, false);
            }
            if (!c.status().usable() && c.status() != UrlPolicy.Status.NOT_ALLOWED) {
                return null;
            }
            return new Target(c.url().isEmpty() ? url : c.url(), title, true);
        }
        if (this.hits != null && !this.hits.isEmpty() && this.typed.equals(this.searchQuery)) {
            return new Target(this.hits.get(this.hit % this.hits.size()).url(), title, true);
        }
        if (this.searchFailed && this.typed.equals(this.searchQuery)) {
            return null;
        }
        return this.typed.length() >= 2 ? new Target("", title, false) : null;
    }

    private String suggestedTitle() {
        if (this.upload != null) {
            String n = this.upload.name;
            int dot = n.lastIndexOf(46);
            return TapeScreen.clean(dot > 0 ? n.substring(0, dot) : n);
        }
        if (this.typed.isEmpty()) {
            return "";
        }
        if (TapeScreen.looksLikeUrl(this.typed) && this.card != null && TapeScreen.normalizedUrl(this.typed).equals(this.importingUrl)) {
            if (this.card.collection() && !this.card.items().isEmpty()) {
                return TapeScreen.clean(this.card.items().get(0).title());
            }
            return TapeScreen.clean(this.card.title());
        }
        if (this.hits != null && !this.hits.isEmpty() && this.typed.equals(this.searchQuery)) {
            return TapeScreen.clean(this.hits.get(this.hit % this.hits.size()).title());
        }
        return "";
    }

    private boolean sourceChanged() {
        if (this.upload != null) {
            return true;
        }
        if (this.keptFile != null) {
            return false;
        }
        return !this.typed.equals(this.initialUrl.strip()) && (!TapeScreen.looksLikeUrl(this.typed) || !TapeScreen.normalizedUrl(this.typed).equals(this.initialUrl.strip()));
    }

    public static String clean(String s) {
        String t = NOISE.matcher(s.replace('_', ' ')).replaceAll("").replaceAll("\\s+", " ").strip();
        int max = 32;
        if (t.length() <= max) {
            return t;
        }
        String cut = t.substring(0, max + 1);
        int sep = Math.max(cut.lastIndexOf(" - "), cut.lastIndexOf(" | "));
        int at = sep >= max / 2 ? sep : cut.lastIndexOf(32);
        String out = (at >= 8 ? t.substring(0, at) : t.substring(0, max)).strip();
        while (!out.isEmpty() && "-|:,(".indexOf(out.charAt(out.length() - 1)) >= 0) {
            out = out.substring(0, out.length() - 1).strip();
        }
        return out;
    }

    private String titleValue() {
        return this.titleField == null ? this.initialTitle : this.titleField.m_94155_().strip();
    }

    private void setTitle(String s) {
        this.settingTitle = true;
        this.titleField.m_94144_(s);
        this.settingTitle = false;
    }

    void record() {
        if (this.pending) {
            return;
        }
        Target t = this.target();
        if (t == null) {
            return;
        }
        if (t.ready()) {
            this.send(t.url(), t.title());
            return;
        }
        this.pending = true;
        if (this.upload != null) {
            FileUpload u;
            pendingUpload = u = this.upload;
            String titleNow = t.title();
            u.onFinish(done -> this.finishUpload((FileUpload)done, titleNow));
        }
    }

    private void finishUpload(FileUpload done, String titleAtClick) {
        String title;
        if (pendingUpload == done) {
            pendingUpload = null;
        }
        Minecraft mc = Minecraft.m_91087_();
        boolean open = mc.f_91080_ == this;
        String string = title = open ? this.titleValue() : titleAtClick;
        if (done.phase() != FileUpload.Phase.DONE || done.ref() == null) {
            if (open) {
                this.pending = false;
            } else if (mc.f_91074_ != null) {
                mc.f_91074_.m_5661_((Component)Component.m_237110_((String)"cinebloco.gui.tape.record_failed", (Object[])new Object[]{done.errorText()}).m_130940_(ChatFormatting.RED), false);
            }
            return;
        }
        if (mc.f_91074_ == null || !(mc.f_91074_.m_21120_(this.hand).m_41720_() instanceof TapeItem)) {
            if (mc.f_91074_ != null) {
                mc.f_91074_.m_5661_((Component)Component.m_237115_((String)"cinebloco.gui.tape.left_hand").m_130940_(ChatFormatting.YELLOW), false);
            }
            if (open) {
                this.m_7379_();
            }
            return;
        }
        CBNetwork.sendToServer(new C2STapeRecord(this.hand, title, done.ref().url()));
        this.finished = true;
        if (open) {
            this.m_7379_();
        } else {
            Screen screen = mc.f_91080_;
            if (screen instanceof TapeScreen) {
                TapeScreen other = (TapeScreen)screen;
                other.finished = true;
            }
        }
    }

    private void send(String url, String title) {
        UrlPolicy.Check c;
        if (!(url.isEmpty() || FileRef.is(url) || (c = ClientPolicy.check(url)).status().usable() || c.status() == UrlPolicy.Status.NOT_ALLOWED)) {
            return;
        }
        CBNetwork.sendToServer(new C2STapeRecord(this.hand, title, url));
        this.finished = true;
        this.m_7379_();
    }

    private void erase() {
        long now = System.currentTimeMillis();
        if (now - this.eraseArmedAt > 3000L) {
            this.eraseArmedAt = now;
            return;
        }
        this.send("", "");
    }

    public void m_86600_() {
        String s;
        this.urlField.m_94120_();
        this.titleField.m_94120_();
        this.covers.tick();
        if (this.finished) {
            this.m_7379_();
            return;
        }
        if (!(this.held().m_41720_() instanceof TapeItem)) {
            this.m_7379_();
            return;
        }
        long now = System.currentTimeMillis();
        if (this.upload == null && this.keptFile == null && !this.typed.isEmpty() && now - this.typedAt >= 350L && !FileRef.is(this.typed)) {
            if (TapeScreen.looksLikeUrl(this.typed)) {
                String url = TapeScreen.normalizedUrl(this.typed);
                if (!url.equals(this.importingUrl)) {
                    this.startImport(url);
                }
            } else if (this.typed.length() >= 2 && !this.typed.equals(this.searchQuery)) {
                this.startSearch(this.typed);
            }
        }
        if (this.importing != null && this.importing.isDone()) {
            try {
                ImportResult r = this.importing.join();
                this.card = r.items().isEmpty() ? null : r;
                this.cardError = this.card == null ? Component.m_237115_((String)"cinebloco.gui.tape.nothing").getString() : null;
            }
            catch (Exception e) {
                Throwable root = e.getCause() != null ? e.getCause() : e;
                this.card = null;
                this.cardError = root.getMessage() == null ? root.toString() : root.getMessage();
            }
            this.importing = null;
        }
        if (this.searching != null && this.searching.isDone()) {
            try {
                this.hits = this.searching.join();
                this.searchFailed = this.hits.isEmpty();
            }
            catch (Exception e) {
                this.hits = null;
                this.searchFailed = true;
            }
            this.searching = null;
        }
        if (!this.titleTouched && this.sourceChanged() && !(s = this.suggestedTitle()).isEmpty() && !s.equals(this.titleField.m_94155_())) {
            this.setTitle(s);
        }
        if (this.pending && this.upload == null) {
            Target t = this.target();
            if (t == null) {
                this.pending = false;
            } else if (t.ready()) {
                this.send(t.url(), t.title());
            }
        }
        if (this.dropError != null && now - this.dropErrorAt > 5000L) {
            this.dropError = null;
        }
    }

    public void m_7861_() {
        this.covers.releaseAll();
        this.releasePreview();
        if (this.upload != null && this.upload.phase().active() && this.upload != pendingUpload) {
            this.upload.cancel();
        }
        if (autotestLast == this) {
            autotestLast = null;
        }
        super.m_7861_();
    }

    private void releasePreview() {
        if (this.filePreview != null) {
            ImageCache.release(this.filePreview);
            this.filePreview = null;
            this.filePreviewRef = null;
        }
    }

    private static String tf(String chave, Object ... a) {
        return Component.m_237110_((String)("cinebloco.fita." + chave), (Object[])a).getString();
    }

    public void m_88315_(GuiGraphics g, int mx, int my, float pt) {
        this.beginFrame((int)Math.floor(this.escala.x(mx)), (int)Math.floor(this.escala.y(my)));
        this.m_280273_(g);
        g.m_280168_().m_85836_();
        this.escala.aplicar(g);
        Font f = this.f_96547_;
        long agora = System.currentTimeMillis();
        g.m_280509_(4, 6, 432, 260, 0x66000000);
        g.m_280163_(this.vhs ? FUNDO_VHS : FUNDO_K7, 0, 0, 0.0f, 0.0f, 428, 254, 428, 254);
        this.campo(g, f, agora);
        this.fita(g, f, agora);
        this.previa(g, f, agora);
        this.painel(g, f, agora);
        if (this.recentsOpen()) {
            this.recentes(g, f);
        }
        this.dica(g, f, agora);
        g.m_280168_().m_85849_();
    }

    private float zona(String id, int x0, int y0, int x1, int y1, Runnable acao, @Nullable Component dica, boolean pode) {
        boolean em = pode && this.mouseX >= x0 && this.mouseX < x1 && this.mouseY >= y0 && this.mouseY < y1;
        float a = this.hover(id).to(em ? 1.0f : 0.0f);
        this.zone(id, x0, y0, x1 - x0, y1 - y0, acao, dica, pode);
        return a;
    }

    private boolean apertada(String id, long agora) {
        return id.equals(this.teclaApertada) && agora - this.teclaApertadaEm < 160L;
    }

    private void campo(GuiGraphics g, Font f, long agora) {
        Retro.texto(g, f, TapeScreen.tf("o_que", new Object[0]), 16, 12, -13360622);
        if (this.urlField.f_93624_) {
            boolean foco = this.urlField.m_93696_();
            if (foco) {
                Retro.relevo(g, 95, 7, 369, 25, -2734532, -2734532);
            }
            this.escrito(g, f, this.urlField, 101, 12, 262, TapeScreen.tf("campo", new Object[0]));
            this.zone("url_box", 96.0f, 8.0f, 272.0f, 16.0f, () -> {
                this.recentsArmed = true;
                this.m_7522_((GuiEventListener)this.urlField);
            }, null, true);
        } else {
            FileRef.Kind k = this.upload != null ? this.upload.kind : (this.keptFile != null ? this.keptFile.kind() : null);
            Mesa.glifo(g, TapeScreen.glifoDe(k), 100, 11, -6939110);
            String nome = this.upload != null ? this.upload.name : Component.m_237115_((String)"cinebloco.gui.tape.kept_file").getString();
            String tamanho = this.upload != null && this.upload.size() > 0L ? "  " + FileRef.size(this.upload.size()) : "";
            String n = Retro.cortar(f, nome, 238 - f.m_92895_(tamanho));
            Retro.texto(g, f, n, 113, 12, -14141841);
            Retro.texto(g, f, tamanho, 113 + f.m_92895_(n), 12, -9541540);
            float a = this.zona("file_clear", 354, 10, 366, 22, this::clearFile, (Component)Component.m_237115_((String)"cinebloco.gui.tape.file_clear"), true);
            Retro.simbolo(g, 'x', 357, 13, Draw.mix(-9541540, -6939110, a));
        }
        this.teclinha(g, "paste", 373, Glifo.COLAR, this::paste, (Component)Component.m_237115_((String)"cinebloco.gui.paste"), true, agora);
        boolean arquivos = ClientPolicy.canSendFiles();
        this.teclinha(g, "pick", 393, Glifo.PASTA, this::pickFile, (Component)Component.m_237115_((String)(arquivos ? "cinebloco.gui.tape.pick" : ClientPolicy.filesBlockedKey())), arquivos, agora);
    }

    private void escrito(GuiGraphics g, Font f, EditBox campo, int x, int y, int w, String dica) {
        if (campo.m_93696_() || campo.m_94155_().isEmpty()) {
            Mesa.campoDeTexto(g, f, campo, x, y, w, dica, -14141841, -6646650);
            return;
        }
        campo.m_252865_(x);
        campo.m_253211_(y);
        campo.m_93674_(w);
        Retro.texto(g, f, Retro.cortar(f, campo.m_94155_(), w), x, y, -14141841);
    }

    private void corrido(GuiGraphics g, Font f, String texto, int x, int y, int w, int cor) {
        int tw = f.m_92895_(texto);
        if (tw <= w) {
            Retro.texto(g, f, texto, x, y, cor);
            return;
        }
        float sobra = tw - w + 4;
        long periodo = (long)(2600.0f + sobra * 45.0f);
        long tt = System.currentTimeMillis() % (periodo * 2L);
        float pp = tt < 1300L ? 0.0f : (tt < periodo ? (float)(tt - 1300L) / (float)(periodo - 1300L) : (tt < periodo + 1300L ? 1.0f : 1.0f - (float)(tt - periodo - 1300L) / (float)(periodo - 1300L)));
        int dx = -Math.round(Draw.ease(Math.max(0.0f, Math.min(1.0f, pp))) * sobra);
        this.escala.recortar(g, x, y - 1, x + w, y + 10);
        Retro.texto(g, f, texto, x + dx, y, cor);
        g.m_280618_();
    }

    private void teclinha(GuiGraphics g, String id, int x, Glifo gl, Runnable acao, Component dica, boolean pode, long agora) {
        boolean baixa = this.apertada(id, agora);
        float a = this.zona(id, x, 7, x + 17, 24, pode ? acao : () -> {}, dica, true);
        if (baixa) {
            g.m_280509_(x, 7, x + 17, 22, 0x38000000);
        } else if (a > 0.01f && pode) {
            g.m_280509_(x + 2, 9, x + 15, 20, Draw.alpha(-1, 0.3f * a));
        }
        Mesa.glifo(g, gl, x + 4, baixa ? 11 : 10, pode ? -14144976 : -7172996);
    }

    private static Glifo glifoDe(@Nullable FileRef.Kind k) {
        return k == FileRef.Kind.AUDIO ? Glifo.MUSICA : (k == FileRef.Kind.IMAGE ? Glifo.FOTO : Glifo.PLAY);
    }

    private String kindName(@Nullable FileRef.Kind k) {
        String key = k == FileRef.Kind.AUDIO ? "cinebloco.gui.tape.kind_audio" : (k == FileRef.Kind.IMAGE ? "cinebloco.gui.tape.kind_image" : "cinebloco.gui.tape.kind_video");
        return Component.m_237115_((String)key).getString();
    }

    private void fita(GuiGraphics g, Font f, long agora) {
        int tw;
        int ty;
        int tx;
        float angulo;
        boolean naGravar;
        float giro = 0.0f;
        float passou = 0.0f;
        boolean bl = naGravar = this.hovers.containsKey("record") && this.hover("record").get() > 0.5f;
        if (this.upload != null && this.upload.phase().active()) {
            giro = 1.1f;
            passou = this.upload.phase() == FileUpload.Phase.SENDING ? this.upload.progress() : 0.0f;
        } else if (this.pending || naGravar) {
            giro = 0.45f;
        }
        if (this.upload != null && this.upload.phase() == FileUpload.Phase.DONE) {
            passou = 1.0f;
        }
        float f2 = angulo = giro == 0.0f ? 0.3f : (float)(agora % 100000L) / 1000.0f * giro * ((float)Math.PI * 2);
        if (this.vhs) {
            this.carreteis(g, 56, 60, 172, 96, 81.0f, 147.0f, 80.0f, 5.0f, 16.0f, angulo, passou, -13884899);
            g.m_280509_(56, 60, 172, 70, 0x12FFFFFF);
            tx = 42;
            ty = 111;
            tw = 150;
            Retro.texto(g, f, "VHS", 42, 127, -6939110);
        } else {
            this.carreteis(g, 74, 94, 156, 116, 94.0f, 136.0f, 105.0f, 4.0f, 11.0f, angulo, passou, -10798554);
            tx = 42;
            ty = 72;
            tw = 146;
            Retro.texto(g, f, "A", 41, 57, -1);
        }
        if (this.titleField.m_93696_()) {
            g.m_280509_(tx - 2, ty - 2, tx + tw + 2, ty + 10, 416695868);
        }
        this.escrito(g, f, this.titleField, tx, ty, tw - 12, Component.m_237115_((String)"cinebloco.gui.tape.no_title").getString());
        this.zone("title_box", tx - 4, ty - 4, tw + 8, 16.0f, () -> this.m_7522_((GuiEventListener)this.titleField), (Component)Component.m_237115_((String)"cinebloco.gui.tape.name_label"), true);
        String conta = this.titleField.m_94155_().length() + "/32";
        if (this.vhs) {
            Retro.direita(g, f, conta, 192, 127, -6646650);
        } else {
            Retro.direita(g, f, conta, 189, 57, -13360622);
        }
        boolean auto = !this.titleTouched && this.sourceChanged() && !this.suggestedTitle().isEmpty();
        boolean volta = !auto && !this.suggestedTitle().isEmpty() && !this.suggestedTitle().equals(this.titleValue());
        int ax = tx + tw - 9;
        if (auto) {
            Mesa.glifo(g, Glifo.CHECK, ax, ty - 1, -6939110);
            this.zone("title_auto", ax - 2, ty - 3, 13.0f, 13.0f, () -> {}, (Component)Component.m_237115_((String)"cinebloco.gui.tape.auto"), true);
        } else if (volta) {
            float a = this.zona("title_reset", ax - 2, ty - 3, ax + 11, ty + 10, () -> {
                this.titleTouched = false;
                this.setTitle(this.suggestedTitle());
            }, (Component)Component.m_237110_((String)"cinebloco.gui.tape.auto_back", (Object[])new Object[]{this.suggestedTitle()}), true);
            Mesa.glifo(g, Glifo.VIRAR, ax, ty - 1, Draw.mix(-9541540, -6939110, a));
        }
        String toca = Component.m_237115_((String)(this.vhs ? "cinebloco.gui.tape.plays_vhs" : "cinebloco.gui.tape.plays_cassete")).getString();
        String estado = Component.m_237115_((String)(this.recorded ? "cinebloco.gui.tape.state_recorded" : "cinebloco.gui.tape.state_blank")).getString();
        if (this.vhs) {
            Retro.centro(g, f, Retro.cortar(f, toca, 200), 114, 158, -3226968);
            int ew = f.m_92895_(estado) + 10;
            Retro.peca(g, 114 - ew / 2, 169, this.recorded ? Retro.LUZ_VERMELHA : Retro.LUZ_APAGADA);
            Retro.texto(g, f, estado, 114 - ew / 2 + 10, 169, this.recorded ? -3226968 : -5990274);
        } else {
            int ly = 211;
            for (FormattedCharSequence linha : f.m_92923_((FormattedText)Component.m_237113_((String)toca), 98)) {
                if (ly > 223) break;
                g.m_280649_(f, linha, 112, ly, -13360622, false);
                ly += 9;
            }
            Retro.peca(g, 112, ly + 3, this.recorded ? Retro.LUZ_VERMELHA : Retro.LUZ_APAGADA);
            Retro.texto(g, f, estado, 122, ly + 3, this.recorded ? -13360622 : -9541540);
        }
    }

    private void carreteis(GuiGraphics g, int x0, int y0, int x1, int y1, float c1, float c2, float cy, float miolo, float cheio, float angulo, float passou, int corFita) {
        float r1 = (float)Math.sqrt(miolo * miolo * 1.1f + (cheio * cheio - miolo * miolo * 1.1f) * (1.0f - passou));
        float r2 = (float)Math.sqrt(miolo * miolo * 1.1f + (cheio * cheio - miolo * miolo * 1.1f) * passou);
        this.escala.recortar(g, x0, y0, x1, y1);
        Draw.disc(g, c1, cy, r1, corFita);
        Draw.disc(g, c2, cy, r2, corFita);
        g.m_280618_();
        for (float c : new float[]{c1, c2}) {
            Draw.disc(g, c, cy, miolo, -1448484);
            Draw.disc(g, c, cy, miolo * 0.55f, -15329510);
            for (int k = 0; k < 3; ++k) {
                float a = angulo + (float)k * ((float)Math.PI * 2) / 3.0f;
                Draw.line(g, c + (float)Math.cos(a) * miolo * 0.2f, cy + (float)Math.sin(a) * miolo * 0.2f, c + (float)Math.cos(a) * miolo * 0.6f, cy + (float)Math.sin(a) * miolo * 0.6f, 1.0f, -1448484);
            }
        }
    }

    private void previa(GuiGraphics g, Font f, long agora) {
        if (this.upload != null) {
            this.arquivoSubindo(g, f);
        } else if (this.keptFile != null) {
            this.semFoto(g, TapeScreen.glifoDe(this.keptFile.kind()));
            this.linhas(g, f, this.initialTitle.isEmpty() ? Component.m_237115_((String)"cinebloco.gui.tape.kept_file").getString() : this.initialTitle, this.kindName(this.keptFile.kind()) + " \u00b7 " + this.keptFile.ext().toUpperCase(Locale.ROOT), Glifo.CHECK, -13735110, TapeScreen.tf("ja_gravado", new Object[0]));
        } else if (this.typed.isEmpty() || FileRef.is(this.typed)) {
            this.soltar(g, f);
        } else if (TapeScreen.looksLikeUrl(this.typed)) {
            this.link(g, f, agora);
        } else {
            this.busca(g, f, agora);
        }
    }

    private boolean foto(GuiGraphics g, String url) {
        ImageCache.Entry e;
        ImageCache.Entry entry = e = url.isEmpty() ? null : this.covers.get(url, 320);
        if (e == null || e.status() != ImageCache.Status.READY) {
            return false;
        }
        float[] uv = Draw.coverUv(e.width(), e.height(), 174.0f, 98.0f);
        Draw.texRound(g, e.texture(), 234.0f, 46.0f, 174.0f, 98.0f, 0.0f, uv[0], uv[1], uv[2], uv[3], -1);
        return true;
    }

    private void semFoto(GuiGraphics g, Glifo gl) {
        g.m_280509_(234, 46, 408, 144, -15263716);
        g.m_280168_().m_85836_();
        g.m_280168_().m_252880_(307.5f, 81.5f, 0.0f);
        g.m_280168_().m_85841_(3.0f, 3.0f, 1.0f);
        Mesa.glifo(g, gl, 0, 0, -10723478);
        g.m_280168_().m_85849_();
    }

    private void linhas(GuiGraphics g, Font f, String nome, String sub, @Nullable Glifo sinal, int cor, String situacao) {
        Retro.texto(g, f, Retro.cortar(f, nome, 168), 237, 149, -14141841);
        Retro.texto(g, f, Retro.cortar(f, sub, 168), 237, 158, -9541540);
        int x = 237;
        if (sinal != null) {
            Mesa.glifo(g, sinal, x, 166, cor);
            x += 11;
        }
        this.corrido(g, f, situacao, x, 167, 405 - x, cor);
    }

    private void selo(GuiGraphics g, Font f, String s) {
        int w = f.m_92895_(s) + 5;
        g.m_280509_(408 - w - 2, 132, 406, 142, -654311424);
        Retro.texto(g, f, s, 408 - w + 1, 134, -1);
    }

    private void esperando(GuiGraphics g, Font f, String texto, long agora) {
        g.m_280509_(234, 46, 408, 144, -15263716);
        int cx = 321;
        int cy = 95;
        int vez = (int)(agora / 220L % 3L);
        for (int i = 0; i < 3; ++i) {
            g.m_280509_(cx - 10 + i * 8, cy - 2, cx - 6 + i * 8, cy + 2, i == vez ? -3226968 : -11908010);
        }
        this.linhas(g, f, texto, "", null, -9541540, "");
    }

    private void erro(GuiGraphics g, Font f, String msg) {
        this.semFoto(g, Glifo.AVISO);
        int ly = 149;
        for (FormattedCharSequence linha : f.m_92923_((FormattedText)Component.m_237113_((String)msg), 168)) {
            if (ly > 167) break;
            g.m_280649_(f, linha, 237, ly, -6939110, false);
            ly += 9;
        }
    }

    private void soltar(GuiGraphics g, Font f) {
        int ly;
        boolean arquivos = ClientPolicy.canSendFiles();
        boolean em = arquivos && this.mouseX >= 234 && this.mouseX < 408 && this.mouseY >= 46 && this.mouseY < 144;
        float a = this.hover("drop").to(em ? 1.0f : 0.0f);
        g.m_280509_(234, 46, 408, 144, Draw.mix(-15263716, -14276562, a));
        Mesa.tracejado(g, 239, 51, 164, 88, arquivos ? Draw.mix(-9802634, -3226968, a) : -12960700);
        int cx = 321;
        int cy = 95;
        g.m_280168_().m_85836_();
        g.m_280168_().m_252880_((float)(cx - 9), (float)(cy - 30), 0.0f);
        g.m_280168_().m_85841_(2.0f, 2.0f, 1.0f);
        Mesa.glifo(g, Glifo.PASTA, 0, 0, arquivos ? -3226968 : -10723478);
        g.m_280168_().m_85849_();
        if (this.dropError != null) {
            ly = cy - 4;
            for (FormattedCharSequence linha : f.m_92923_((FormattedText)Component.m_237113_((String)this.dropError), 154)) {
                if (ly <= 130) {
                    g.m_280649_(f, linha, cx - f.m_92724_(linha) / 2, ly, -30086, false);
                    ly += 9;
                    continue;
                }
                break;
            }
        } else {
            Retro.centro(g, f, Retro.cortar(f, arquivos ? TapeScreen.tf("solte", new Object[0]) : Component.m_237115_((String)"cinebloco.gui.tape.links_only").getString(), 158), cx, cy - 4, -3226968);
            if (arquivos) {
                Retro.centro(g, f, TapeScreen.tf("solte_sub", new Object[0]), cx, cy + 8, -7697258);
            }
        }
        Retro.texto(g, f, TapeScreen.tf("vazio", new Object[0]), 237, 149, -14141841);
        if (arquivos) {
            Retro.texto(g, f, Retro.cortar(f, TapeScreen.tf(this.vhs ? "tipos_vhs" : "tipos_k7", new Object[0]), 168), 237, 158, -9541540);
            if (ClientPolicy.maxFileBytes() > 0L) {
                Retro.texto(g, f, TapeScreen.tf("ate", FileRef.size(ClientPolicy.maxFileBytes())), 237, 167, -9541540);
            }
        } else {
            ly = 158;
            for (FormattedCharSequence linha : f.m_92923_((FormattedText)Component.m_237115_((String)ClientPolicy.filesBlockedKey()), 168)) {
                if (ly > 167) break;
                g.m_280649_(f, linha, 237, ly, -9541540, false);
                ly += 9;
            }
        }
        if (arquivos) {
            this.zone("drop", 234.0f, 46.0f, 174.0f, 98.0f, this::pickFile, (Component)Component.m_237115_((String)"cinebloco.gui.tape.pick"), true);
        }
    }

    private void link(GuiGraphics g, Font f, long agora) {
        long dur;
        String capa;
        MediaItem primeiro;
        boolean lendo;
        String url = TapeScreen.normalizedUrl(this.typed);
        boolean bl = lendo = this.importing != null || !url.equals(this.importingUrl) || this.card == null && this.cardError == null;
        if (lendo) {
            this.esperando(g, f, Component.m_237115_((String)"cinebloco.gui.tape.reading").getString(), agora);
            return;
        }
        if (this.card == null) {
            this.erro(g, f, this.cardError == null ? "" : this.cardError);
            return;
        }
        MediaItem mediaItem = primeiro = this.card.items().isEmpty() ? null : this.card.items().get(0);
        String string = !this.card.thumb().isEmpty() ? this.card.thumb() : (capa = primeiro != null ? Covers.thumbOf(primeiro) : "");
        if (!this.foto(g, capa)) {
            this.semFoto(g, this.card.collection() ? Glifo.FILA : Glifo.PLAY);
        }
        long l = dur = primeiro != null ? primeiro.hintMs() : 0L;
        if (dur > 0L && !this.card.collection()) {
            this.selo(g, f, PlayerScreen.fmt(dur));
        }
        String nome = this.card.collection() && primeiro != null ? primeiro.title() : this.card.title();
        String sub = this.card.collection() ? this.card.title() : this.card.subtitle();
        UrlPolicy.Check c = ClientPolicy.check(primeiro != null ? primeiro.url() : url);
        if (c.status() == UrlPolicy.Status.NOT_ALLOWED) {
            boolean op = Minecraft.m_91087_().f_91074_ != null && Minecraft.m_91087_().f_91074_.m_20310_(2);
            this.linhas(g, f, nome, sub, Glifo.AVISO, -6939110, op ? Component.m_237115_((String)"cinebloco.url.not_allowed_op").getString() : ClientPolicy.erro(UrlPolicy.Status.NOT_ALLOWED, "fita"));
        } else if (this.card.collection()) {
            this.linhas(g, f, nome, sub, Glifo.FILA, -5214178, TapeScreen.tf("playlist", Math.max(this.card.total(), this.card.items().size())));
        } else {
            this.linhas(g, f, nome, sub, Glifo.CHECK, -13735110, Component.m_237115_((String)"cinebloco.gui.tape.ready").getString());
        }
    }

    private void busca(GuiGraphics g, Font f, long agora) {
        if (this.searching != null || !this.typed.equals(this.searchQuery)) {
            this.esperando(g, f, Component.m_237110_((String)"cinebloco.gui.tape.searching", (Object[])new Object[]{this.typed}).getString(), agora);
            return;
        }
        if (this.hits == null || this.hits.isEmpty()) {
            this.erro(g, f, Component.m_237110_((String)"cinebloco.gui.tape.search_none", (Object[])new Object[]{this.searchQuery}).getString());
            return;
        }
        YtDlp.SearchHit sh = this.hits.get(this.hit % this.hits.size());
        if (!this.foto(g, YtDlp.knownThumb(sh.url()))) {
            this.semFoto(g, Glifo.PLAY);
        }
        if (sh.durationMs() > 0L) {
            this.selo(g, f, PlayerScreen.fmt(sh.durationMs()));
        }
        boolean outros = this.hits.size() > 1;
        Retro.texto(g, f, Retro.cortar(f, sh.title(), 168), 237, 149, -14141841);
        Retro.texto(g, f, Retro.cortar(f, sh.channel(), 168), 237, 158, -9541540);
        Mesa.glifo(g, Glifo.BUSCA, 237, 166, -9541540);
        Retro.texto(g, f, Component.m_237110_((String)"cinebloco.gui.tape.search_hit", (Object[])new Object[]{this.hit % this.hits.size() + 1, this.hits.size()}).getString(), 248, 167, -9541540);
        if (outros) {
            float a = this.zona("next_hit", 393, 164, 406, 177, () -> {
                this.hit = (this.hit + 1) % this.hits.size();
                this.titleTouchedReset();
            }, (Component)Component.m_237115_((String)"cinebloco.gui.tape.search_other"), true);
            Mesa.glifo(g, Glifo.VIRAR, 395, 166, Draw.mix(-9541540, -6939110, a));
        }
    }

    private void titleTouchedReset() {
        if (!this.titleTouched) {
            return;
        }
        String now = this.titleValue();
        if (now.isEmpty()) {
            this.titleTouched = false;
        }
    }

    private void arquivoSubindo(GuiGraphics g, Font f) {
        String n;
        int ponto;
        FileUpload u = this.upload;
        FileRef ref = u.ref();
        boolean mostrou = false;
        if (u.kind == FileRef.Kind.IMAGE && ref != null) {
            if (this.filePreview == null || !ref.equals(this.filePreviewRef)) {
                this.releasePreview();
                this.filePreview = ImageCache.acquire(ref.url(), 320);
                this.filePreviewRef = ref;
            }
            if (this.filePreview.status() == ImageCache.Status.READY && this.filePreview.texture() != null) {
                float[] uv = Draw.coverUv(this.filePreview.width(), this.filePreview.height(), 174.0f, 98.0f);
                Draw.texRound(g, this.filePreview.texture(), 234.0f, 46.0f, 174.0f, 98.0f, 0.0f, uv[0], uv[1], uv[2], uv[3], -1);
                mostrou = true;
            }
        }
        if (!mostrou) {
            this.semFoto(g, TapeScreen.glifoDe(u.kind));
        }
        String nome = (ponto = (n = u.name).lastIndexOf(46)) > 0 ? n.substring(0, ponto) : n;
        String sub = (String)(u.size() > 0L ? FileRef.size(u.size()) + " \u00b7 " : "") + this.kindName(u.kind) + " \u00b7 " + u.ext.toUpperCase(Locale.ROOT);
        int pct = Math.round(u.progress() * 100.0f);
        switch (u.phase()) {
            case HASHING: {
                this.linhas(g, f, nome, sub, null, -9541540, Component.m_237110_((String)"cinebloco.gui.tape.preparing", (Object[])new Object[]{pct + "%"}).getString());
                break;
            }
            case OFFERED: {
                this.linhas(g, f, nome, sub, null, -9541540, Component.m_237115_((String)"cinebloco.gui.tape.offering").getString());
                break;
            }
            case SENDING: {
                String taxa = u.rate() > 0.0 ? FileRef.size((long)u.rate()) : "";
                this.linhas(g, f, nome, sub, null, -6939110, taxa.isEmpty() ? Component.m_237110_((String)"cinebloco.gui.tape.sending", (Object[])new Object[]{pct + "%"}).getString() : TapeScreen.tf("enviando", pct + "%", taxa));
                break;
            }
            case DONE: {
                this.linhas(g, f, nome, sub, Glifo.CHECK, -13735110, TapeScreen.tf(u.already() ? "ja_tinha" : (this.vhs ? "no_servidor_vhs" : "no_servidor_k7"), new Object[0]));
                break;
            }
            case FAILED: {
                this.linhas(g, f, nome, sub, Glifo.AVISO, -6939110, u.errorText());
                break;
            }
            default: {
                this.linhas(g, f, nome, sub, null, -9541540, "");
            }
        }
        if (u.phase().active()) {
            float p = u.phase() == FileUpload.Phase.HASHING ? u.progress() * 0.15f : (u.phase() == FileUpload.Phase.SENDING ? 0.15f + 0.85f * u.progress() : 0.15f);
            g.m_280509_(234, 141, 408, 144, -14013390);
            g.m_280509_(234, 141, 234 + Math.max(2, Math.round(174.0f * p)), 144, -2734532);
        }
    }

    private String situacao(@Nullable Target t) {
        if (this.upload != null && this.upload.phase().active()) {
            return this.upload.phase() == FileUpload.Phase.SENDING ? TapeScreen.tf("st.enviando", Math.round(this.upload.progress() * 100.0f) + "%") : TapeScreen.tf("st.preparando", new Object[0]);
        }
        if (this.pending) {
            return TapeScreen.tf("st.lendo", new Object[0]);
        }
        if (t == null) {
            return TapeScreen.tf(this.typed.isEmpty() && this.upload == null && this.keptFile == null ? "st.escolha" : "st.nao", new Object[0]);
        }
        if (!t.ready()) {
            return TapeScreen.tf(TapeScreen.looksLikeUrl(this.typed) ? "st.lendo" : "st.buscando", new Object[0]);
        }
        return TapeScreen.tf("st.pronta", new Object[0]);
    }

    private void painel(GuiGraphics g, Font f, long agora) {
        String gravar;
        boolean armado;
        Target t = this.target();
        boolean podeGravar = t != null;
        boolean gravando = this.pending || this.upload != null && this.upload.phase().active();
        String st = this.situacao(t);
        boolean bl = armado = agora - this.eraseArmedAt < 3000L;
        MutableComponent dicaGravar = podeGravar ? null : Component.m_237115_((String)(this.typed.isEmpty() && this.upload == null && this.keptFile == null ? "cinebloco.gui.tape.record_empty" : "cinebloco.gui.tape.record_cant"));
        String string = gravar = this.pending ? TapeScreen.tf("st.gravando", new Object[0]) : TapeScreen.tf("gravar", new Object[0]);
        if (this.vhs) {
            int gy;
            float aa;
            float af;
            Retro.texto(g, f, Retro.cortar(f, st, 132), 21, 200, gravando && agora / 400L % 2L == 0L ? -20416 : -8847456);
            ClientLevel mundo = Minecraft.m_91087_().f_91073_;
            long dia = mundo == null ? 6000L : mundo.m_46468_() % 24000L;
            String hh = String.format(Locale.ROOT, "%02d", (dia / 1000L + 6L) % 24L);
            String mm = String.format(Locale.ROOT, "%02d", dia % 1000L * 60L / 1000L);
            Retro.texto(g, f, hh, 21, 212, -20416);
            if (agora / 500L % 2L == 0L) {
                Retro.texto(g, f, ":", 21 + f.m_92895_(hh) + 1, 212, -20416);
            }
            Retro.texto(g, f, mm, 21 + f.m_92895_(hh) + 4, 212, -20416);
            if (gravando) {
                Retro.direita(g, f, "REC", 152, 212, agora / 400L % 2L == 0L ? -2734532 : -10871270);
            }
            if ((af = this.zona("close_btn", 166, 196, 240, 208, () -> ((TapeScreen)this).m_7379_(), null, true)) > 0.01f) {
                g.m_280509_(167, 197, 239, 207, Draw.alpha(-1, 0.25f * af));
            }
            Retro.centro(g, f, TapeScreen.tf("fechar", new Object[0]), 203, 198, -13360622);
            float f2 = aa = this.recorded ? this.zona("erase", 166, 214, 240, 226, this::erase, null, true) : 0.0f;
            if (aa > 0.01f) {
                g.m_280509_(167, 215, 239, 225, Draw.alpha(-1, 0.25f * aa));
            }
            Retro.centro(g, f, TapeScreen.tf(armado ? "certeza" : "apagar", new Object[0]), 203, 216, !this.recorded ? Draw.mix(-13360622, -3891116, 0.6f) : (armado ? -6939110 : -13360622));
            boolean baixa = this.apertada("record", agora) || this.pending;
            float ag = this.zona("record", 332, 196, 412, 237, this::record, (Component)dicaGravar, true);
            if (baixa) {
                g.m_280509_(332, 196, 412, 234, 0x40000000);
            } else if (ag > 0.01f && podeGravar) {
                g.m_280509_(334, 198, 410, 232, Draw.alpha(-1, 0.14f * ag));
            }
            if (!podeGravar) {
                g.m_280509_(332, 196, 412, 234, 1881153572);
            }
            int gw = f.m_92895_(gravar) + 10;
            int gx = 372 - gw / 2;
            int n = gy = baixa ? 212 : 211;
            if (!this.pending) {
                Draw.disc(g, gx + 3, (float)gy + 3.5f, 3.0f, podeGravar ? -1 : -4945274);
            }
            Retro.texto(g, f, gravar, gx + (this.pending ? 5 : 10), gy, podeGravar ? -1 : -4945274);
            if (gravando && agora / 400L % 2L == 0L) {
                Retro.peca(g, 320, 213, Retro.LUZ_VERMELHA);
            }
        } else {
            float alvo = this.upload != null && this.upload.phase().active() ? 0.25f + 0.7f * this.upload.progress() + 0.05f * (float)Math.sin((double)agora / 90.0) : (this.pending ? 0.55f + 0.12f * (float)Math.sin((double)agora / 120.0) : (podeGravar && t.ready() ? 0.5f : 0.04f));
            this.vu += (alvo - this.vu) * 0.18f;
            double ang = Math.toRadians(-34.0f + 68.0f * this.vu - 90.0f);
            Draw.line(g, 60.0f, 236.0f, 60.0f + (float)Math.cos(ang) * 36.0f, 236.0f + (float)Math.sin(ang) * 36.0f, 1.0f, -15461354);
            Draw.disc(g, 60.0f, 236.0f, 1.5f, -15461354);
            Retro.etiqueta(g, f, 112, 196, Retro.cortar(f, st, 92), gravando ? -5625822 : -15461354, 0);
            if (gravando && agora / 400L % 2L == 0L) {
                Retro.peca(g, 213, 213, Retro.LUZ_VERMELHA);
            }
            this.tecla(g, f, "erase", 228, 58, TapeScreen.tf(armado ? "certeza" : "apagar", new Object[0]), this::erase, null, this.recorded, armado ? -6939110 : -13360622, false, agora);
            this.tecla(g, f, "close_btn", 290, 58, TapeScreen.tf("fechar", new Object[0]), () -> ((TapeScreen)this).m_7379_(), null, true, -13360622, false, agora);
            this.tecla(g, f, "record", 352, 60, gravar, this::record, (Component)dicaGravar, podeGravar, -6939110, this.pending, agora);
        }
    }

    private void tecla(GuiGraphics g, Font f, String id, int x, int w, String nome, Runnable acao, @Nullable Component dica, boolean pode, int cor, boolean presa, long agora) {
        boolean baixa = presa || this.apertada(id, agora);
        float a = this.zona(id, x, 196, x + w, 238, pode || dica != null ? acao : () -> {}, dica, pode || dica != null);
        if (baixa) {
            g.m_280509_(x, 196, x + w, 236, 0x30000000);
        } else if (a > 0.01f && pode) {
            g.m_280509_(x + 2, 198, x + w - 2, 234, Draw.alpha(-1, 0.22f * a));
        }
        Retro.centro(g, f, Retro.cortar(f, nome, w - 6), x + w / 2, baixa ? 215 : 213, pode ? cor : -7172996);
    }

    private boolean recentsOpen() {
        return this.recentsArmed && this.urlField.f_93624_ && this.urlField.m_93696_() && this.urlField.m_94155_().isBlank() && !this.recents().isEmpty();
    }

    private List<MediaLibrary.Entry> recents() {
        ArrayList<MediaLibrary.Entry> out = new ArrayList<MediaLibrary.Entry>();
        for (MediaLibrary.Entry e : MediaLibrary.history()) {
            if (e.kind != MediaLibrary.Kind.TRACK || FileRef.is(e.url)) continue;
            out.add(e);
            if (out.size() < 4) continue;
            break;
        }
        return out;
    }

    private void recentes(GuiGraphics g, Font f) {
        List<MediaLibrary.Entry> lista = this.recents();
        int x = 96;
        int y = 27;
        int w = 272;
        int linha = 20;
        int h = 14 + lista.size() * linha + 2;
        g.m_280168_().m_85836_();
        g.m_280168_().m_252880_(0.0f, 0.0f, 200.0f);
        g.m_280509_(x + 2, y + 2, x + w + 2, y + h + 2, 0x60000000);
        Retro.caixa(g, x, y, x + w, y + h, -988976, -1304, -3753316);
        Retro.texto(g, f, Component.m_237115_((String)"cinebloco.gui.tape.recents").getString(), x + 5, y + 3, -9541540);
        this.zone("recents_bg", x, y, w, h, () -> {}, null, true);
        int ry = y + 13;
        for (int i = 0; i < lista.size(); ++i) {
            ImageCache.Entry c;
            boolean em;
            MediaLibrary.Entry e = lista.get(i);
            boolean bl = em = this.mouseX >= x && this.mouseX < x + w && this.mouseY >= ry && this.mouseY < ry + linha;
            if (em) {
                g.m_280509_(x + 2, ry, x + w - 2, ry + linha - 1, 406069778);
            }
            String capa = !e.thumb.isEmpty() ? e.thumb : YtDlp.knownThumb(e.url);
            ImageCache.Entry entry = c = capa.isEmpty() ? null : this.covers.get(capa, 96);
            if (c != null && c.status() == ImageCache.Status.READY) {
                float[] uv = Draw.coverUv(c.width(), c.height(), 28.0f, 16.0f);
                Draw.texRound(g, c.texture(), x + 5, ry + 2, 28.0f, 16.0f, 0.0f, uv[0], uv[1], uv[2], uv[3], -1);
            } else {
                g.m_280509_(x + 5, ry + 2, x + 33, ry + 18, -14013390);
                Mesa.glifo(g, Glifo.MUSICA, x + 14, ry + 5, -7697258);
            }
            String sub = e.subtitle + (String)(e.durationMs > 0L ? (e.subtitle.isEmpty() ? "" : " \u00b7 ") + PlayerScreen.fmt(e.durationMs) : "");
            Retro.texto(g, f, Retro.cortar(f, e.title.isEmpty() ? e.url : e.title, w - 44), x + 38, ry + 2, -14141841);
            Retro.texto(g, f, Retro.cortar(f, sub, w - 44), x + 38, ry + 11, -9541540);
            this.zone("recent_" + i, x + 2, ry, w - 4, linha, () -> {
                this.urlField.m_94144_(e.url);
                this.typedAt = 0L;
                this.m_7522_(null);
            }, null, true);
            ry += linha;
        }
        g.m_280168_().m_85849_();
    }

    private void dica(GuiGraphics g, Font f, long agora) {
        String id;
        CbScreen.Zone z = this.zoneAt(this.mouseX, this.mouseY);
        String string = id = z == null ? "" : z.id();
        if (!id.equals(this.dicaDe)) {
            this.dicaDe = id;
            this.dicaDesde = agora;
        }
        if (z == null || z.tip() == null || agora - this.dicaDesde < 450L) {
            return;
        }
        String texto = z.tip().getString();
        int tw = f.m_92895_(texto) + 8;
        int tx = Math.max(2, Math.min(428 - tw - 2, this.mouseX - tw / 2));
        int ty = this.mouseY + 14 > 240 ? this.mouseY - 15 : this.mouseY + 12;
        g.m_280168_().m_85836_();
        g.m_280168_().m_252880_(0.0f, 0.0f, 400.0f);
        g.m_280509_(tx + 1, ty + 1, tx + tw + 1, ty + 13, 0x60000000);
        Retro.caixa(g, tx, ty, tx + tw, ty + 12, -988976, -1304, -3753316);
        Retro.texto(g, f, texto, tx + 4, ty + 2, -13360622);
        g.m_280168_().m_85849_();
    }

    private void som(String id) {
        this.teclaApertada = id;
        this.teclaApertadaEm = System.currentTimeMillis();
        if (this.vhs) {
            Retro.som((SoundEvent)CBSons.VCR_TECLA.get(), id.equals("record") ? 0.6f : 0.4f);
        } else {
            switch (id) {
                case "record": {
                    Retro.som((SoundEvent)CBSons.RADIO_TOCAR.get(), 0.55f);
                    break;
                }
                case "erase": {
                    Retro.som((SoundEvent)CBSons.RADIO_PARAR.get(), 0.5f);
                    break;
                }
                case "close_btn": {
                    Retro.som((SoundEvent)CBSons.RADIO_EJETAR.get(), 0.45f);
                    break;
                }
                default: {
                    Retro.som((SoundEvent)CBSons.RADIO_VOLUME.get(), 0.45f);
                }
            }
        }
    }

    public boolean m_6375_(double mxTela, double myTela, int button) {
        CbScreen.Zone z;
        double mx = this.escala.x(mxTela);
        double my = this.escala.y(myTela);
        if (this.recentsOpen() && (z = this.zoneAt(mx, my)) != null && (z.id().startsWith("recent_") || z.id().equals("recents_bg"))) {
            if (z.id().startsWith("recent_")) {
                this.som(z.id());
                z.action().run();
            }
            return true;
        }
        if (mx < 0.0 || mx >= 428.0 || my < 0.0 || my >= 254.0) {
            this.m_7379_();
            return true;
        }
        z = this.zoneAt(mx, my);
        if (button == 0 && z != null) {
            boolean tinhaFoco;
            boolean campo = z.id().endsWith("_box");
            EditBox f = !campo ? null : (z.id().equals("title_box") ? this.titleField : this.urlField);
            boolean bl = tinhaFoco = f != null && f.m_93696_();
            if (!campo) {
                this.m_7522_(null);
            }
            if (z.enabled()) {
                if (!campo && !z.id().equals("title_auto")) {
                    this.som(z.id());
                }
                z.action().run();
                if (f != null && f.f_93624_) {
                    if (!tinhaFoco) {
                        f.m_94198_();
                    }
                    f.m_6375_(Math.max(mx, (double)f.m_252754_()), (double)(f.m_252907_() + 2), button);
                }
            }
            return true;
        }
        this.m_7522_(null);
        return true;
    }

    public boolean m_7933_(int key, int scan, int mods) {
        if (key == 256 && this.recentsOpen()) {
            this.m_7522_(null);
            return true;
        }
        if (key == 257 || key == 335) {
            if (this.target() != null) {
                this.som("record");
            }
            this.record();
            return true;
        }
        if (Screen.m_96630_((int)key) && this.m_7222_() == null) {
            this.paste();
            return true;
        }
        return super.m_7933_(key, scan, mods);
    }

    public static void autotest(String action, String arg) {
        TapeScreen s = autotestLast;
        if (s == null || Minecraft.m_91087_().f_91080_ != s) {
            return;
        }
        switch (action) {
            case "link": {
                s.urlField.m_94144_(arg);
                s.typedAt = 0L;
                break;
            }
            case "arquivo": {
                s.chooseFile(Path.of(arg, new String[0]));
                break;
            }
            case "titulo": {
                s.titleField.m_94144_(arg);
                break;
            }
            case "gravar": {
                s.record();
                break;
            }
            case "foco": {
                s.recentsArmed = true;
                s.m_7522_((GuiEventListener)s.urlField);
                break;
            }
        }
    }

    public static String autotestState() {
        TapeScreen s = autotestLast;
        if (s == null) {
            return "tela fechada";
        }
        StringBuilder b = new StringBuilder();
        if (s.upload != null) {
            b.append("arquivo ").append(s.upload.name).append(' ').append((Object)s.upload.phase()).append(' ').append(Math.round(s.upload.progress() * 100.0f)).append('%');
            if (s.upload.phase() == FileUpload.Phase.FAILED) {
                b.append(" (").append(s.upload.errorText()).append(')');
            }
            if (s.upload.already()) {
                b.append(" (j\u00e1 estava no servidor)");
            }
        } else if (s.keptFile != null) {
            b.append("arquivo j\u00e1 gravado ").append(s.keptFile.shortHash());
        } else if (s.card != null) {
            b.append("link: \"").append(s.card.title()).append('\"');
        } else if (s.dropError != null) {
            b.append("arquivo recusado: ").append(s.dropError);
        } else if (s.cardError != null) {
            b.append("erro: ").append(s.cardError);
        } else if (s.hits != null && !s.hits.isEmpty()) {
            b.append("busca: \"").append(s.hits.get(s.hit % s.hits.size()).title()).append('\"');
        } else {
            b.append(s.typed.isEmpty() ? "vazio" : "lendo");
        }
        Target t = s.target();
        b.append(" | nome=\"").append(s.titleValue()).append('\"').append(" | gravar=").append(t == null ? "n\u00e3o" : (t.ready() ? "pronto" : "esperando")).append(s.pending ? " (apertado)" : "");
        return b.toString();
    }

    static {
        NOISE = Pattern.compile("\\s*[(\\[][^)\\]]*(official|oficial|video|v\u00eddeo|clipe|lyric|letra|audio|\u00e1udio|visuali[sz]er|hd|4k|1080p|remaster)[^)\\]]*[)\\]]", 2);
    }

    private record Target(String url, String title, boolean ready) {
    }
}

