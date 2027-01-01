/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  javax.annotation.Nullable
 *  net.minecraft.ChatFormatting
 *  net.minecraft.client.Minecraft
 *  net.minecraft.client.gui.GuiGraphics
 *  net.minecraft.client.gui.components.EditBox
 *  net.minecraft.client.gui.components.events.GuiEventListener
 *  net.minecraft.client.gui.screens.Screen
 *  net.minecraft.network.chat.Component
 *  net.minecraft.network.chat.FormattedText
 *  net.minecraft.network.chat.MutableComponent
 *  net.minecraft.resources.ResourceLocation
 *  net.minecraft.util.FormattedCharSequence
 *  net.minecraft.world.item.ItemStack
 *  net.minecraft.world.level.ItemLike
 */
package dev.cinebloco.client.gui.player;

import dev.cinebloco.CBRegistry;
import dev.cinebloco.block.ScreenBlockEntity;
import dev.cinebloco.channel.Channel;
import dev.cinebloco.client.ClientChannels;
import dev.cinebloco.client.ClientClock;
import dev.cinebloco.client.ClientMp3s;
import dev.cinebloco.client.ClientPolicy;
import dev.cinebloco.client.PlaylistUploader;
import dev.cinebloco.client.gui.Anim;
import dev.cinebloco.client.gui.Draw;
import dev.cinebloco.client.gui.UiTheme;
import dev.cinebloco.client.gui.player.AjustesCaixa;
import dev.cinebloco.client.gui.player.AjustesComputador;
import dev.cinebloco.client.gui.player.AjustesProjetor;
import dev.cinebloco.client.gui.player.AjustesQuadro;
import dev.cinebloco.client.gui.player.AjustesRadio;
import dev.cinebloco.client.gui.player.AjustesTV;
import dev.cinebloco.client.gui.player.AjustesTelao;
import dev.cinebloco.client.gui.player.AjustesTubo;
import dev.cinebloco.client.gui.player.CbScreen;
import dev.cinebloco.client.gui.player.Covers;
import dev.cinebloco.client.gui.player.Pele;
import dev.cinebloco.client.gui.player.PlayerList;
import dev.cinebloco.client.gui.player.SettingsScreen;
import dev.cinebloco.client.gui.player.TvTamanhoScreen;
import dev.cinebloco.client.gui.player.UsbScreen;
import dev.cinebloco.client.gui.player.ZoneEditorScreen;
import dev.cinebloco.client.library.MediaLibrary;
import dev.cinebloco.client.library.Recommendations;
import dev.cinebloco.client.media.ImageCache;
import dev.cinebloco.client.media.MediaDevice;
import dev.cinebloco.client.media.MediaManager;
import dev.cinebloco.client.media.ScreenRuntime;
import dev.cinebloco.client.media.YtDlp;
import dev.cinebloco.client.media.imports.ImportResult;
import dev.cinebloco.client.media.imports.MediaImporter;
import dev.cinebloco.client.media.imports.MusicSource;
import dev.cinebloco.client.render.UsbMenu;
import dev.cinebloco.client.vlc.VlcEngine;
import dev.cinebloco.item.TapeItem;
import dev.cinebloco.net.C2SChannelOp;
import dev.cinebloco.net.C2SControl;
import dev.cinebloco.net.C2SEditScreen;
import dev.cinebloco.net.C2SMp3Control;
import dev.cinebloco.net.C2SMp3Mode;
import dev.cinebloco.net.C2STapeOp;
import dev.cinebloco.net.CBNetwork;
import dev.cinebloco.screen.AccessMode;
import dev.cinebloco.screen.ControlAction;
import dev.cinebloco.screen.MediaItem;
import dev.cinebloco.screen.MediaProgram;
import dev.cinebloco.screen.RepeatMode;
import dev.cinebloco.screen.ScreenSettings;
import dev.cinebloco.screen.ScreenType;
import dev.cinebloco.security.UrlPolicy;
import java.net.URI;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import javax.annotation.Nullable;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.FormattedText;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ItemLike;

public class PlayerScreen
extends CbScreen {
    @Nullable
    final ScreenBlockEntity be;
    MediaDevice rt;
    @Nullable
    final ScreenType type;
    final boolean mp3;
    @Nullable
    private UUID mp3Id;
    final int permissions;
    final boolean viaRemote;
    final boolean canControl;
    final boolean canEdit;
    final boolean canManage;
    final boolean bypass;
    final boolean admin;
    final UUID me;
    final Covers covers = new Covers();
    @Nullable
    final Pele pele;
    final PlayerList list;
    final List<MediaItem> queue = new ArrayList<MediaItem>();
    @Nullable
    private MediaProgram queueRef;
    private String sourceKey = "";
    private long uploadAt;
    private int uploadPlay = -1;
    int left;
    int top;
    int W;
    int H;
    float pvX;
    float pvY;
    float pvW;
    float pvH;
    int colX;
    int colW;
    int infoY;
    int listX;
    int listY;
    int listW;
    int listH;
    int barY;
    EditBox field;
    int artY;
    int artH;
    int titleY;
    int seekY;
    int transY;
    int volY;
    int upY;
    int upRows;
    private static boolean mp3ListView;
    private boolean modeMenu;
    private final Anim modeMenuA = new Anim(16.0f, 0.0f);
    private boolean speakerLocal;
    private int rangeLocal;
    private long modeTouchedAt;
    private float volX0;
    private float volX1;
    @Nullable
    EditBox nameField;
    boolean renaming;
    private long esperaFonte;
    private boolean irParaUsb;
    @Nullable
    private CompletableFuture<ImportResult> importing;
    private String importingUrl = "";
    @Nullable
    ImportResult card;
    String cardUrl = "";
    @Nullable
    String cardError;
    private int cardIntent;
    private long typedAt;
    private String typed = "";
    @Nullable
    private CompletableFuture<List<YtDlp.SearchHit>> searching;
    String searchQuery = "";
    @Nullable
    List<YtDlp.SearchHit> searchHits;
    @Nullable
    String searchError;
    private int volumeLocal = -1;
    private long volumeTouchedAt;
    private int volumeSent = -1;
    private long volumeSentAt;
    private boolean dragVolume;
    boolean dragSeek;
    float seekPreview = -1.0f;
    private long volumeOsdAt;
    private final Anim open = new Anim(14.0f, 0.0f);
    private final Anim tintT = new Anim(3.0f, 1.0f);
    private int tintFrom = -15065821;
    private int tintTo = -15065821;
    private final Anim playMorph = new Anim(16.0f, 0.0f);
    private final Anim heartPop = new Anim(9.0f, 1.0f);
    private final float[] spectrum = new float[16];
    private final float[] spectrumShown = new float[16];
    @Nullable
    Component toast;
    boolean toastOk;
    long toastAt;

    public PlayerScreen(ScreenBlockEntity be, int permissions, boolean viaRemote) {
        super((Component)be.m_58900_().m_60734_().m_49954_());
        this.be = be;
        this.rt = MediaManager.runtime(be);
        this.type = be.type();
        this.mp3 = false;
        this.permissions = permissions;
        this.viaRemote = viaRemote;
        this.canControl = (permissions & 1) != 0;
        this.canEdit = (permissions & 2) != 0;
        this.canManage = (permissions & 4) != 0;
        this.bypass = (permissions & 8) != 0;
        this.admin = (permissions & 0x10) != 0;
        Minecraft mc = Minecraft.m_91087_();
        this.me = mc.f_91074_ != null ? mc.f_91074_.m_20148_() : new UUID(0L, 0L);
        this.pele = Pele.para(this, this.type);
        this.list = new PlayerList(this);
        UiTheme.accent = this.type.line == ScreenType.Line.RETRO ? -19129 : -10777345;
        this.reloadQueue();
    }

    private PlayerScreen(MediaDevice mp3Runtime, UUID id) {
        super((Component)Component.m_237115_((String)"item.cinebloco.mp3"));
        this.be = null;
        this.rt = mp3Runtime;
        this.type = null;
        this.mp3 = true;
        this.mp3Id = id;
        this.permissions = 3;
        this.viaRemote = false;
        this.canControl = true;
        this.canEdit = true;
        this.canManage = false;
        this.bypass = false;
        this.admin = false;
        Minecraft mc = Minecraft.m_91087_();
        this.me = mc.f_91074_ != null ? mc.f_91074_.m_20148_() : new UUID(0L, 0L);
        this.pele = null;
        this.list = new PlayerList(this);
        UiTheme.accent = -10777345;
        this.reloadQueue();
    }

    @Nullable
    public static PlayerScreen mp3() {
        ClientMp3s.View v = ClientMp3s.mine();
        MediaDevice d = MediaManager.myMp3();
        return v == null || d == null ? null : new PlayerScreen(d, v.state().id);
    }

    @Nullable
    private ClientMp3s.View mp3View() {
        return this.mp3 ? ClientMp3s.mine() : null;
    }

    public boolean m_7043_() {
        return false;
    }

    @Nullable
    Channel channel() {
        return this.be == null || this.be.channelId().isEmpty() ? null : ClientChannels.get(this.be.channelId());
    }

    private boolean ownsChannel(Channel c) {
        return c.owner != null && c.owner.equals(this.me);
    }

    boolean canEditQueue() {
        if (this.mp3) {
            return true;
        }
        return switch (this.be.source()) {
            default -> throw new IncompatibleClassChangeError();
            case ScreenBlockEntity.Source.SELF -> this.canEdit;
            case ScreenBlockEntity.Source.CHANNEL -> {
                Channel c = this.channel();
                if (c != null && (this.admin || this.ownsChannel(c) || c.mode == AccessMode.PUBLICO)) {
                    yield true;
                }
                yield false;
            }
            case ScreenBlockEntity.Source.TAPE -> this.be.hasPendrive() && this.canEdit;
        };
    }

    boolean canControlPlayback() {
        if (this.mp3) {
            return true;
        }
        if (this.be.source() == ScreenBlockEntity.Source.CHANNEL) {
            Channel c = this.channel();
            return c != null && (this.admin || this.ownsChannel(c) || c.mode != AccessMode.PRIVADO);
        }
        return this.canControl;
    }

    @Nullable
    MediaProgram editableProgram() {
        if (this.mp3) {
            ClientMp3s.View v = this.mp3View();
            return v == null ? null : v.state().program;
        }
        return switch (this.be.source()) {
            default -> throw new IncompatibleClassChangeError();
            case ScreenBlockEntity.Source.SELF -> this.be.program();
            case ScreenBlockEntity.Source.CHANNEL -> {
                Channel c = this.channel();
                if (c == null) {
                    yield null;
                }
                yield c.program;
            }
            case ScreenBlockEntity.Source.TAPE -> this.be.hasPendrive() ? this.be.program() : null;
        };
    }

    private void usarFilaPropria() {
        if (!this.pendrive()) {
            return;
        }
        this.queueRef = this.be.program();
        this.queue.clear();
        this.queue.addAll(this.queueRef.items());
        this.uploadAt = 0L;
        this.uploadPlay = -1;
        this.esperaFonte = System.currentTimeMillis() + 2000L;
    }

    boolean tape() {
        return this.be != null && this.be.source() == ScreenBlockEntity.Source.TAPE;
    }

    boolean fita() {
        return this.tape() && !this.be.hasPendrive();
    }

    boolean pendrive() {
        return this.tape() && this.be.hasPendrive();
    }

    @Nullable
    MediaProgram viewProgram() {
        return this.pendrive() ? this.be.tapeProgram() : this.editableProgram();
    }

    private String sourceKeyNow() {
        if (!this.mp3) {
            return this.be.sourceKey();
        }
        ClientMp3s.View v = this.mp3View();
        return v == null ? "mp3:-" : "mp3:" + v.state().id;
    }

    private void reloadQueue() {
        this.queueRef = this.viewProgram();
        this.sourceKey = this.sourceKeyNow();
        this.queue.clear();
        if (this.queueRef != null) {
            this.queue.addAll(this.queueRef.items());
        }
        this.uploadAt = 0L;
        this.uploadPlay = -1;
    }

    boolean queueDirty() {
        return this.uploadAt != 0L;
    }

    void queueChanged(int playIndex) {
        if (playIndex >= 0) {
            this.uploadPlay = playIndex;
        }
        this.uploadAt = System.currentTimeMillis() + (long)(playIndex >= 0 ? 0 : 350);
    }

    private void flushQueue() {
        if (this.uploadAt == 0L || !this.canEditQueue()) {
            this.uploadAt = 0L;
            return;
        }
        MediaProgram p = this.queueRef;
        boolean shuffle = p != null && p.shuffle();
        RepeatMode repeat = p != null ? p.repeat() : RepeatMode.TODOS;
        int slide = p != null ? p.slideSeconds() : 10;
        ArrayList<MediaItem> items = new ArrayList<MediaItem>(this.queue.size());
        for (MediaItem it : this.queue) {
            items.add(it.title().isEmpty() ? it.withTitle(YtDlp.knownTitle(it.url())) : it);
        }
        MediaProgram.Edit edit = new MediaProgram.Edit(items, shuffle, repeat, slide, this.uploadPlay);
        if (this.mp3) {
            PlaylistUploader.sendMp3(edit, true);
        } else {
            PlaylistUploader.send(this.be.m_58899_(), this.be.source() == ScreenBlockEntity.Source.CHANNEL ? this.be.channelId() : "", edit, true);
        }
        this.uploadAt = 0L;
        this.uploadPlay = -1;
    }

    int currentIndex() {
        MediaProgram live = this.rt.program();
        if (live == null || this.fita() || this.pendrive() && this.be.usbMenu()) {
            return -1;
        }
        int idx = live.index();
        if (!this.queueDirty() && idx >= 0 && idx < this.queue.size()) {
            return idx;
        }
        String url = live.currentUrl();
        for (int i = 0; i < this.queue.size(); ++i) {
            if (!this.queue.get(i).url().equals(url)) continue;
            return i;
        }
        return -1;
    }

    @Nullable
    MediaItem currentItem() {
        if (this.fita()) {
            ItemStack t = this.be.tape();
            String url = TapeItem.url(t);
            return url.isEmpty() ? null : new MediaItem(url, TapeItem.title(t), 0L);
        }
        MediaProgram live = this.rt.program();
        if (live == null || !live.hasMedia()) {
            return null;
        }
        int i = live.index();
        return i >= 0 && i < live.items().size() ? live.items().get(i) : null;
    }

    boolean playing() {
        MediaProgram p = this.rt.program();
        if (this.mp3) {
            return p != null && p.hasMedia() && p.clock().playing();
        }
        ScreenBlockEntity c = this.be.controller();
        return p != null && p.hasMedia() && p.clock().playing() && c != null && c.isOn();
    }

    void send(ControlAction a, long value) {
        if (this.mp3) {
            CBNetwork.sendToServer(new C2SMp3Control(a, value));
        } else {
            CBNetwork.sendToServer(new C2SControl(this.be.m_58899_(), a, value));
        }
    }

    private float deviceVolume() {
        if (!this.mp3) {
            return this.be.settings().volume;
        }
        ClientMp3s.View v = this.mp3View();
        return v == null ? 0.0f : v.state().volume;
    }

    boolean deviceMuted() {
        if (!this.mp3) {
            return this.be.settings().muted;
        }
        ClientMp3s.View v = this.mp3View();
        return v != null && v.state().muted;
    }

    private void setMp3Mode(boolean speaker, int range) {
        this.speakerLocal = speaker;
        this.rangeLocal = Math.max(4, Math.min(32, range));
        this.modeTouchedAt = System.currentTimeMillis();
        CBNetwork.sendToServer(new C2SMp3Mode(this.speakerLocal, this.rangeLocal));
    }

    private boolean mp3Speaker() {
        if (System.currentTimeMillis() - this.modeTouchedAt < 1500L) {
            return this.speakerLocal;
        }
        ClientMp3s.View v = this.mp3View();
        return v != null && v.state().speaker;
    }

    private int mp3Range() {
        if (System.currentTimeMillis() - this.modeTouchedAt < 1500L) {
            return this.rangeLocal;
        }
        ClientMp3s.View v = this.mp3View();
        return v == null ? 12 : v.state().range;
    }

    private void toggleMp3List() {
        boolean bl = mp3ListView = !mp3ListView;
        if (mp3ListView) {
            this.list.nextTabTo(this.list.tab() == null ? PlayerList.Tab.QUEUE : this.list.tab());
        }
    }

    void togglePlay() {
        if (!this.canControlPlayback() && !this.canControl) {
            return;
        }
        this.send(ControlAction.TOGGLE, 0L);
        this.playMorph.snap(this.playing() ? 1.0f : 0.0f);
    }

    void playAt(int i) {
        if (i < 0 || i >= this.queue.size()) {
            return;
        }
        if (this.queueDirty()) {
            this.queueChanged(i);
            this.flushQueue();
        } else {
            this.send(ControlAction.JUMP, i);
        }
        MediaLibrary.recordTrack(this.queue.get(i));
    }

    void playNow(List<MediaItem> items, boolean collection) {
        if (!this.canEditQueue() || items.isEmpty()) {
            if (!this.canEditQueue()) {
                this.showToast(false, (Component)Component.m_237115_((String)"cinebloco.player.no_edit"));
            }
            return;
        }
        this.usarFilaPropria();
        if (collection) {
            this.queue.clear();
            for (MediaItem it : items) {
                if (this.queue.size() >= 500) continue;
                this.queue.add(it);
            }
            this.queueChanged(0);
        } else {
            int cur = this.currentIndex();
            int at = cur < 0 ? this.queue.size() : cur + 1;
            MediaItem it = items.get(0);
            if (this.queue.size() >= 500) {
                this.queue.remove(this.queue.size() - 1);
            }
            this.queue.add(Math.min(at, this.queue.size()), it);
            this.queueChanged(Math.min(at, this.queue.size() - 1));
            MediaLibrary.recordTrack(it);
        }
        this.flushQueue();
        this.list.showQueue();
    }

    void enqueue(List<MediaItem> items) {
        if (!this.canEditQueue()) {
            this.showToast(false, (Component)Component.m_237115_((String)"cinebloco.player.no_edit"));
            return;
        }
        this.usarFilaPropria();
        int added = 0;
        for (MediaItem it : items) {
            if (this.queue.size() >= 500) break;
            this.queue.add(it);
            ++added;
        }
        if (added == 0) {
            this.showToast(false, (Component)Component.m_237110_((String)"cinebloco.gui.playlist.full", (Object[])new Object[]{500}));
            return;
        }
        if (items.size() == 1) {
            MediaLibrary.recordTrack(items.get(0));
        }
        this.queueChanged(-1);
        this.showToast(true, (Component)(added == 1 ? Component.m_237115_((String)"cinebloco.player.added_one") : Component.m_237110_((String)"cinebloco.player.added_many", (Object[])new Object[]{added})));
    }

    void removeAt(int i) {
        if (i < 0 || i >= this.queue.size() || !this.canEditQueue()) {
            return;
        }
        boolean wasCurrent = i == this.currentIndex();
        this.queue.remove(i);
        this.queueChanged(wasCurrent && !this.queue.isEmpty() ? Math.min(i, this.queue.size() - 1) : -1);
    }

    void move(int from, int to) {
        if (from == to || from < 0 || to < 0 || from >= this.queue.size() || to >= this.queue.size() || !this.canEditQueue()) {
            return;
        }
        MediaItem it = this.queue.remove(from);
        this.queue.add(to, it);
        this.queueChanged(-1);
    }

    void clearQueue() {
        if (!this.canEditQueue()) {
            return;
        }
        this.queue.clear();
        this.queueChanged(-1);
    }

    void toggleFavorite(MediaItem it) {
        boolean fav = MediaLibrary.toggleFavorite(it);
        this.heartPop.snap(0.4f);
        this.showToast(true, (Component)Component.m_237115_((String)(fav ? "cinebloco.player.fav_on" : "cinebloco.player.fav_off")));
    }

    int volume() {
        if (this.volumeLocal >= 0 && System.currentTimeMillis() - this.volumeTouchedAt < 1500L) {
            return this.volumeLocal;
        }
        return Math.round(this.deviceVolume() * 100.0f);
    }

    void setVolume(int v) {
        if (!this.canControl) {
            this.showToast(false, (Component)Component.m_237115_((String)"cinebloco.gui.no_control"));
            return;
        }
        this.volumeLocal = Math.max(0, Math.min(100, v));
        this.volumeOsdAt = this.volumeTouchedAt = System.currentTimeMillis();
    }

    void openSettings() {
        if (this.mp3) {
            return;
        }
        this.flushQueue();
        Minecraft.m_91087_().m_91152_((Screen)(this.type == ScreenType.RADIO ? new AjustesRadio(this.be, this.permissions, this.viaRemote, this) : (this.type == ScreenType.TV_CRT ? new AjustesTubo(this.be, this.permissions, this.viaRemote, this) : (this.type.isMonitor() ? new AjustesComputador(this.be, this.permissions, this.viaRemote, this, this.type == ScreenType.MONITOR_PRETO) : (this.type == ScreenType.PROJETOR ? new AjustesProjetor(this.be, this.permissions, this.viaRemote, this) : (this.type == ScreenType.TV ? new AjustesTV(this.be, this.permissions, this.viaRemote, this) : (this.type == ScreenType.TELAO ? new AjustesTelao(this.be, this.permissions, this.viaRemote, this) : (this.type == ScreenType.QUADRO ? new AjustesQuadro(this.be, this.permissions, this.viaRemote, this) : (this.type == ScreenType.CAIXA_SOM ? new AjustesCaixa(this.be, this.permissions, this.viaRemote, this) : new SettingsScreen(this.be, this.permissions, this.viaRemote, this))))))))));
    }

    void voltarAoUsb() {
        if (this.be.type().hasScreen()) {
            this.irParaUsb = true;
            CBNetwork.sendToServer(new C2STapeOp(this.be.m_58899_(), 3, 0));
        } else {
            CBNetwork.sendToServer(new C2STapeOp(this.be.m_58899_(), 2, 0));
        }
    }

    void showToast(boolean ok, Component msg) {
        this.toast = msg;
        this.toastOk = ok;
        this.toastAt = System.currentTimeMillis();
    }

    public void showFeedback(boolean ok, Component msg) {
        this.showToast(ok, msg);
    }

    public boolean isEditing(ScreenBlockEntity other) {
        return other == this.be;
    }

    private void onTyped(String s) {
        this.typed = s.strip();
        this.typedAt = System.currentTimeMillis();
        if (this.typed.isEmpty()) {
            this.card = null;
            this.cardError = null;
            this.importing = null;
            this.importingUrl = "";
            this.cardIntent = 0;
        }
    }

    static boolean looksLikeUrl(String s) {
        String t = s.strip().toLowerCase(Locale.ROOT);
        return t.startsWith("http://") || t.startsWith("https://") || t.startsWith("spotify:") || t.startsWith("www.") || t.matches("^[a-z0-9.-]+\\.(com|be|tv|net|org|io|link|page\\.link|co|me|fm)(/.*)?$");
    }

    private String normalizedUrl(String s) {
        Object t = s.strip();
        if (((String)t).startsWith("www.") || !((String)t).contains("://") && !((String)t).startsWith("spotify:")) {
            t = "https://" + (String)t;
        }
        return t;
    }

    private void startImport(String url, int intent) {
        if (!url.equals(this.importingUrl) || this.importing == null && this.card == null && this.cardError == null) {
            boolean importer;
            UrlPolicy.Check c = ClientPolicy.check(url);
            MusicSource src = MusicSource.detect(url);
            boolean bl = importer = src == MusicSource.SPOTIFY || src == MusicSource.APPLE || src == MusicSource.DEEZER;
            if (!(importer || c.status().usable() || c.status() == UrlPolicy.Status.NOT_ALLOWED && this.bypass)) {
                this.card = null;
                this.importing = null;
                this.importingUrl = url;
                this.cardError = ClientPolicy.erro(c.status(), "aparelho");
                this.cardIntent = 0;
                return;
            }
            this.importingUrl = url;
            this.card = null;
            this.cardError = null;
            this.importing = MediaImporter.load(url);
        }
        if (intent != 0) {
            this.cardIntent = intent;
        }
    }

    void submit(int intent) {
        String text = this.field.m_94155_().strip();
        if (text.isEmpty()) {
            if (this.card != null) {
                this.useCard(intent);
            }
            return;
        }
        if (!PlayerScreen.looksLikeUrl(text)) {
            this.startSearch(text);
            return;
        }
        if (!this.canEditQueue()) {
            this.showToast(false, (Component)Component.m_237115_((String)"cinebloco.player.no_edit"));
            return;
        }
        String url = this.normalizedUrl(text);
        if (this.card != null && url.equals(this.cardUrl)) {
            this.useCard(intent);
        } else {
            this.startImport(url, intent);
        }
    }

    void submitCard(int intent) {
        if (this.card != null) {
            this.useCard(intent);
        }
    }

    String cardUrlPending() {
        return this.importingUrl;
    }

    private void useCard(int intent) {
        ImportResult r = this.card;
        if (r == null) {
            return;
        }
        List<MediaItem> items = r.items();
        if (r.collection()) {
            MediaLibrary.recordCollection(this.cardUrl, r);
        }
        if (intent == 2) {
            this.enqueue(items);
        } else {
            this.playNow(items, r.collection());
        }
        this.field.m_94144_("");
        this.onTyped("");
    }

    void startSearch(String q) {
        this.searchQuery = q;
        this.searchHits = null;
        this.searchError = null;
        this.searching = YtDlp.search(q, 15);
        this.list.showSearch();
        if (this.mp3) {
            mp3ListView = true;
        }
    }

    void openEntry(MediaLibrary.Entry e, int intent) {
        if (e.kind == MediaLibrary.Kind.COLLECTION) {
            this.field.m_94144_(e.url);
            this.onTyped(e.url);
            this.startImport(e.url, intent);
            return;
        }
        MediaItem it = e.toItem();
        if (intent == 2) {
            this.enqueue(List.of(it));
        } else {
            this.playNow(List.of(it), false);
        }
    }

    public void autotest(String action, String arg) {
        block11 : switch (action) {
            case "digitar": {
                this.m_7522_((GuiEventListener)this.field);
                this.field.m_93692_(true);
                this.field.m_94144_(arg);
                this.onTyped(arg);
                this.typedAt = 0L;
                break;
            }
            case "enter": {
                this.submit(1);
                break;
            }
            case "aba": {
                switch (arg) {
                    case "historico": {
                        this.list.nextTabTo(PlayerList.Tab.HISTORY);
                        break block11;
                    }
                    case "favoritos": {
                        this.list.nextTabTo(PlayerList.Tab.FAVORITES);
                        break block11;
                    }
                }
                this.list.nextTabTo(PlayerList.Tab.QUEUE);
                break;
            }
            case "ajustes": {
                this.openSettings();
                break;
            }
            case "tamanho": {
                this.openResize();
                break;
            }
            case "renomear": {
                this.startRename();
                if (this.nameField != null) {
                    this.nameField.m_94144_(arg);
                }
                this.commitRename();
                break;
            }
            case "fila": {
                if (mp3ListView) break;
                this.toggleMp3List();
                break;
            }
            case "capa": {
                mp3ListView = false;
                break;
            }
            case "som": {
                this.modeMenu = !this.modeMenu;
                break;
            }
        }
    }

    protected void m_7856_() {
        Object hintKey;
        int fieldW;
        int fieldY;
        int fieldX;
        if (this.pele != null) {
            this.pele.escalar(this.f_96543_, this.f_96544_);
            this.pele.layout();
            fieldX = this.pele.campoX;
            fieldY = this.pele.campoY;
            fieldW = this.pele.campoW;
        } else if (this.mp3) {
            this.layoutMp3();
            fieldX = this.left + 34;
            fieldY = this.barY + 7;
            fieldW = this.W - 92;
        } else {
            this.layoutWide();
            fieldX = this.left + 36;
            fieldY = this.barY + 7;
            fieldW = this.W - 36 - 158;
        }
        String keep = this.field != null ? this.field.m_94155_() : "";
        boolean focused = this.field != null && this.field.m_93696_();
        this.field = new EditBox(this.f_96547_, fieldX, fieldY, fieldW, 12, (Component)Component.m_237115_((String)"cinebloco.player.field"));
        this.field.m_94199_(1024);
        this.field.m_94182_(false);
        this.field.m_94202_(this.pele != null ? this.pele.corDoCampo() : -920587);
        Object object = this.mp3 ? "cinebloco.mp3.field_hint" : (this.pendrive() ? "cinebloco.player.field_pendrive" : (hintKey = this.tape() ? "cinebloco.player.field_tape" : "cinebloco.player.field_hint"));
        if (this.pele != null) {
            hintKey = this.tape() ? "cinebloco.retro.campo_fita" : "cinebloco.retro.campo";
        } else if (!this.mp3 && this.f_96547_.m_92852_((FormattedText)Component.m_237115_((String)hintKey)) > fieldW) {
            hintKey = (String)hintKey + "_short";
        }
        this.field.m_257771_((Component)Component.m_237115_((String)hintKey).m_130940_(this.pele != null ? ChatFormatting.GRAY : ChatFormatting.DARK_GRAY));
        this.field.m_94144_(keep);
        this.field.m_94151_(this::onTyped);
        this.field.m_94186_(!this.fita());
        this.m_142416_((GuiEventListener)this.field);
        if (focused) {
            this.m_7522_((GuiEventListener)this.field);
        }
        if (!this.mp3) {
            String keepName = this.nameField != null ? this.nameField.m_94155_() : "";
            this.nameField = new EditBox(this.f_96547_, this.left + 28, this.top + 10, Math.min(170, this.W / 3), 10, (Component)Component.m_237115_((String)"cinebloco.player.rename"));
            this.nameField.m_94199_(32);
            this.nameField.m_94182_(false);
            this.nameField.m_94202_(this.pele != null ? -13360622 : -920587);
            this.nameField.m_257771_((Component)this.be.m_58900_().m_60734_().m_49954_().m_6881_().m_130940_(ChatFormatting.DARK_GRAY));
            this.nameField.m_94144_(keepName);
            this.nameField.m_93692_(this.renaming);
        }
        this.list.layout();
    }

    private void layoutWide() {
        this.W = Math.min(this.f_96543_ - 12, 640);
        this.H = Math.min(this.f_96544_ - 12, 360);
        this.left = (this.f_96543_ - this.W) / 2;
        this.top = (this.f_96544_ - this.H) / 2;
        int contentTop = this.top + 28;
        int contentBottom = this.top + this.H - 36;
        int infoH = 84;
        float maxPh = contentBottom - contentTop - infoH;
        float maxPw = (float)this.W * 0.6f - 16.0f;
        this.pvW = Math.min(maxPw, maxPh * 16.0f / 9.0f);
        this.pvH = this.pvW * 9.0f / 16.0f;
        this.colW = (int)Math.max(this.pvW, 226.0f);
        this.colX = this.left + 10;
        this.pvX = (float)this.colX + ((float)this.colW - this.pvW) / 2.0f;
        this.pvY = contentTop;
        this.infoY = (int)(this.pvY + this.pvH + 6.0f);
        this.listX = this.colX + this.colW + 12;
        this.listW = this.left + this.W - 10 - this.listX;
        this.listY = contentTop;
        this.listH = contentBottom - contentTop;
        this.barY = this.top + this.H - 30;
    }

    private void layoutMp3() {
        float side;
        int titleH = (int)Math.ceil(9.0f * Draw.titleScale());
        int fixed = 35 + titleH + 16 + 11 + 3 + 26 + 3 + 12 + 7 + 22 + 8;
        int room = this.f_96544_ - 12 - fixed - 192 - 21;
        this.upRows = room >= 44 ? Math.min(3, room / 22) : 0;
        int upH = this.upRows > 0 ? 21 + this.upRows * 22 : 0;
        this.H = Math.min(this.f_96544_ - 12, fixed + 192 + upH);
        this.W = Math.min(this.f_96543_ - 12, Math.max(184, Math.min(216, Math.round((float)this.H * 0.62f))));
        this.left = (this.f_96543_ - this.W) / 2;
        this.top = (this.f_96544_ - this.H) / 2;
        this.colX = this.left + 12;
        this.colW = this.W - 24;
        this.artY = this.top + 28;
        this.artH = Math.max(32, this.H - fixed - upH);
        this.pvW = this.pvH = (side = (float)Math.min(this.colW, this.artH));
        this.pvX = (float)this.colX + ((float)this.colW - side) / 2.0f;
        this.pvY = (float)this.artY + ((float)this.artH - side) / 2.0f;
        this.infoY = this.titleY = this.artY + this.artH + 7;
        this.seekY = this.titleY + titleH + 16;
        this.transY = this.seekY + 11 + 3;
        this.volY = this.transY + 26 + 3;
        this.upY = this.volY + 12 + 7;
        this.barY = this.upY + upH;
        this.listX = this.colX;
        this.listY = this.artY;
        this.listW = this.colW;
        this.listH = this.seekY - 6 - this.artY;
    }

    public void m_86600_() {
        Throwable root;
        CompletableFuture<Object> f;
        String url;
        if (this.mp3 ? !this.refreshMp3() : this.be.m_58901_()) {
            this.m_7379_();
            return;
        }
        this.rt.focus();
        if (this.irParaUsb && this.pendrive() && this.be.type().hasScreen()) {
            this.irParaUsb = false;
            this.f_96541_.m_91152_(UsbScreen.nova(this.be, this.permissions, this.viaRemote));
            return;
        }
        this.field.m_94120_();
        if (this.renaming && this.nameField != null) {
            this.nameField.m_94120_();
        }
        this.covers.tick();
        MediaProgram cur = this.viewProgram();
        if (!this.sourceKeyNow().equals(this.sourceKey)) {
            this.reloadQueue();
            this.list.showQueue();
            this.esperaFonte = 0L;
        } else if (cur != this.queueRef && !this.queueDirty() && System.currentTimeMillis() > this.esperaFonte) {
            this.reloadQueue();
        } else if (cur != this.queueRef) {
            this.queueRef = cur;
        }
        long now = System.currentTimeMillis();
        if (this.uploadAt != 0L && now >= this.uploadAt) {
            this.flushQueue();
        }
        if (this.volumeLocal >= 0 && this.volumeLocal != this.volumeSent && now - this.volumeSentAt >= 140L) {
            this.send(ControlAction.VOLUME, this.volumeLocal);
            this.volumeSent = this.volumeLocal;
            this.volumeSentAt = now;
        }
        if (!this.typed.isEmpty() && PlayerScreen.looksLikeUrl(this.typed) && now - this.typedAt > 450L && this.canEditQueue() && !(url = this.normalizedUrl(this.typed)).equals(this.importingUrl)) {
            this.startImport(url, 0);
        }
        if (this.importing != null && this.importing.isDone()) {
            f = this.importing;
            this.importing = null;
            try {
                this.card = (ImportResult)f.join();
                this.cardUrl = this.importingUrl;
                this.cardError = null;
                if (this.cardIntent != 0) {
                    int intent = this.cardIntent;
                    this.cardIntent = 0;
                    this.useCard(intent);
                }
            }
            catch (Exception ex) {
                root = ex.getCause() != null ? ex.getCause() : ex;
                this.cardError = root.getMessage() == null ? root.toString() : root.getMessage();
                this.card = null;
                this.cardIntent = 0;
            }
        }
        if (this.searching != null && this.searching.isDone()) {
            f = this.searching;
            this.searching = null;
            try {
                this.searchHits = (List)f.join();
                this.searchError = this.searchHits.isEmpty() ? Component.m_237115_((String)"cinebloco.player.search_empty").getString() : null;
            }
            catch (Exception ex) {
                root = ex.getCause() != null ? ex.getCause() : ex;
                this.searchError = root.getMessage() == null ? root.toString() : root.getMessage();
            }
        }
        this.list.tick();
    }

    boolean importBusy() {
        return this.importing != null;
    }

    boolean searchBusy() {
        return this.searching != null;
    }

    public void m_7861_() {
        this.flushQueue();
        this.covers.releaseAll();
        super.m_7861_();
    }

    public void m_7379_() {
        this.flushQueue();
        super.m_7379_();
    }

    public void m_88315_(GuiGraphics g, int mx, int my, float pt) {
        if (this.pele != null) {
            this.renderPele(g, mx, my, pt);
            return;
        }
        this.beginFrame(mx, my);
        this.m_280273_(g);
        float o = Draw.ease(this.open.to(1.0f));
        g.m_280168_().m_85836_();
        float sc = 0.96f + 0.04f * o;
        g.m_280168_().m_252880_((float)this.f_96543_ / 2.0f, (float)this.f_96544_ / 2.0f, 0.0f);
        g.m_280168_().m_85841_(sc, sc, 1.0f);
        g.m_280168_().m_252880_((float)(-this.f_96543_) / 2.0f, (float)(-this.f_96544_) / 2.0f, 0.0f);
        this.drawPanel(g);
        if (this.mp3) {
            this.drawMp3Header(g);
            if (mp3ListView) {
                this.list.render(g);
            } else {
                this.drawMp3Cover(g);
                this.drawTitleBlock(g, this.colX, this.titleY - 2, this.colW);
            }
            this.drawSeek(g, this.colX, this.seekY, this.colW);
            this.drawTransportButtons(g, this.colX + this.colW / 2, this.transY);
            this.drawMp3Volume(g, this.colX, this.volY, this.colW);
            this.drawUpNext(g);
            this.drawMp3Bar(g);
        } else {
            this.drawHeader(g);
            this.drawPreview(g);
            this.drawInfo(g);
            this.list.render(g);
            this.drawBar(g);
        }
        g.m_280588_(this.field.m_252754_() - 2, this.barY, this.field.m_252754_() + this.field.m_5711_() + 2, this.barY + 22);
        super.m_88315_(g, mx, my, pt);
        g.m_280618_();
        this.list.renderCard(g);
        if (this.mp3) {
            this.drawModeMenu(g);
        }
        this.drawToast(g);
        g.m_280168_().m_85849_();
        this.drawTooltip(g);
    }

    private void renderPele(GuiGraphics g, int mx, int my, float pt) {
        int dmx = (int)Math.floor(this.pele.mx(mx));
        int dmy = (int)Math.floor(this.pele.my(my));
        this.beginFrame(dmx, dmy);
        this.m_280273_(g);
        float o = Draw.ease(this.open.to(1.0f));
        g.m_280168_().m_85836_();
        float sc = 0.96f + 0.04f * o;
        g.m_280168_().m_252880_((float)this.f_96543_ / 2.0f, (float)this.f_96544_ / 2.0f, 0.0f);
        g.m_280168_().m_85841_(sc, sc, 1.0f);
        g.m_280168_().m_252880_((float)(-this.f_96543_) / 2.0f, (float)(-this.f_96544_) / 2.0f, 0.0f);
        this.pele.aplicar(g);
        this.pele.desenhar(g);
        if (this.pele.listaVisivel()) {
            this.list.render(g);
        }
        this.pele.porCima(g);
        g.m_280168_().m_85849_();
    }

    @Override
    void click() {
        if (this.pele != null) {
            this.pele.clique(null);
        } else {
            super.click();
        }
    }

    private void drawPanel(GuiGraphics g) {
        int target;
        MediaItem cur = this.currentItem();
        ImageCache.Entry art = cur == null ? null : this.covers.get(Covers.thumbOf(cur), 320);
        int n = target = art != null && art.color() != 0 ? art.color() : -15065821;
        if (target != this.tintTo) {
            this.tintFrom = Draw.mix(this.tintFrom, this.tintTo, this.tintT.get());
            this.tintTo = target;
            this.tintT.snap(0.0f);
        }
        int tint = Draw.mix(this.tintFrom, this.tintTo, this.tintT.to(1.0f));
        if (this.mp3) {
            Draw.shadow(g, this.left, this.top, this.W, this.H, 14.0f, 8, 14);
            Draw.round(g, this.left, this.top, this.W, this.H, 14.0f, Draw.mix(-15921390, tint, 0.36f), Draw.mix(-16119026, tint, 0.06f));
            Draw.outline(g, this.left, this.top, this.W, this.H, 14.0f, 1.0f, 0x1FFFFFFF);
            if (!mp3ListView) {
                Draw.glow(g, this.pvX + this.pvW / 2.0f, this.pvY + this.pvH / 2.0f, this.pvW * 0.9f, Draw.alpha(tint, 0.3f));
            }
            return;
        }
        Draw.shadow(g, this.left, this.top, this.W, this.H, 10.0f, 8, 14);
        Draw.round(g, this.left, this.top, this.W, this.H, 10.0f, Draw.mix(-15921390, tint, 0.22f), -16052976);
        Draw.outline(g, this.left, this.top, this.W, this.H, 10.0f, 1.0f, 0x1FFFFFFF);
        Draw.glow(g, this.pvX + this.pvW / 2.0f, this.pvY + this.pvH / 2.0f, Math.max(this.pvW, this.pvH) * 0.85f, Draw.alpha(tint, 0.2f));
    }

    private void drawHeader(GuiGraphics g) {
        UiTheme.Icon icon;
        int y = this.top + 6;
        g.m_280480_(new ItemStack((ItemLike)CBRegistry.block(this.type)), this.left + 8, y);
        int x = this.drawName(g, this.left + 28, y);
        String label = switch (this.be.source()) {
            case ScreenBlockEntity.Source.TAPE -> {
                String t = TapeItem.title(this.be.tape());
                UiTheme.Icon v0 = icon = this.be.hasPendrive() ? UiTheme.Icon.USB : UiTheme.Icon.TAPE;
                yield this.be.hasPendrive() ? UsbMenu.nameOf(this.be) : (t.isBlank() ? Component.m_237115_((String)"cinebloco.gui.source.tape_untitled").getString() : t);
            }
            case ScreenBlockEntity.Source.CHANNEL -> {
                Channel c = this.channel();
                icon = UiTheme.Icon.CHANNEL;
                yield c == null ? Component.m_237115_((String)"cinebloco.gui.source.channel_missing").getString() : c.name;
            }
            default -> {
                icon = UiTheme.Icon.QUEUE;
                yield Component.m_237115_((String)"cinebloco.player.source_self").getString();
            }
        };
        int maxChip = this.left + this.W - 96 - x - (this.resizable() ? this.resizePillW() + 6 : (!this.mp3 ? this.zonePillW() + 6 : 0));
        String shown = Draw.ellipsize(this.f_96547_, label, Math.max(30, maxChip - 60));
        int cw = this.f_96547_.m_92895_(shown) + 22;
        Draw.round(g, x, y + 1, cw, 14.0f, 7.0f, 0x22FFFFFF);
        UiTheme.icon(g, icon, x + 4, y + 3, 10.0f, UiTheme.accent);
        g.m_280056_(this.f_96547_, shown, x + 17, y + 4, -6051406, false);
        if (this.pendrive() && this.be.type().hasScreen()) {
            this.zone("usb_view", x, y + 1, cw, 14.0f, () -> this.f_96541_.m_91152_(UsbScreen.nova(this.be, this.permissions, this.viaRemote)), (Component)Component.m_237115_((String)"cinebloco.usb.open_usb"), true);
        }
        x += cw + 4;
        if (this.be.source() == ScreenBlockEntity.Source.CHANNEL) {
            boolean zapOk = this.canControl;
            this.iconButton(g, "zap_prev", x, y + 1, 14.0f, 14.0f, UiTheme.Icon.PREV, 9.0f, () -> CBNetwork.sendToServer(C2SChannelOp.zap(this.be.m_58899_(), -1)), (Component)Component.m_237115_((String)"cinebloco.gui.zap_prev"), zapOk, false);
            this.iconButton(g, "zap_next", x + 16, y + 1, 14.0f, 14.0f, UiTheme.Icon.NEXT, 9.0f, () -> CBNetwork.sendToServer(C2SChannelOp.zap(this.be.m_58899_(), 1)), (Component)Component.m_237115_((String)"cinebloco.gui.zap_next"), zapOk, false);
        } else if (this.tape() || this.be.hasTablet()) {
            this.iconButton(g, "eject", x, y + 1, 14.0f, 14.0f, UiTheme.Icon.EJECT, 9.0f, () -> CBNetwork.sendToServer(new C2STapeOp(this.be.m_58899_())), (Component)Component.m_237115_((String)(this.be.hasTablet() ? "cinebloco.stand.take" : "cinebloco.gui.eject")), this.canEdit, false);
            if (this.pendrive() && this.be.type().hasScreen()) {
                this.iconButton(g, "usb_menu", x + 16, y + 1, 14.0f, 14.0f, UiTheme.Icon.PLAYLIST, 9.0f, () -> CBNetwork.sendToServer(new C2STapeOp(this.be.m_58899_(), 3, 0)), (Component)Component.m_237115_((String)"cinebloco.buttons.usb_menu"), this.canControl && !this.be.usbMenu(), this.be.usbMenu());
            }
        }
        if (this.be.hasPendrive() && !this.pendrive()) {
            float ux = this.be.source() == ScreenBlockEntity.Source.CHANNEL ? (float)(x + 34) : (float)x;
            this.iconButton(g, "usb_voltar", ux, y + 1, 14.0f, 14.0f, UiTheme.Icon.USB, 9.0f, () -> {
                if (this.be.type().hasScreen()) {
                    this.irParaUsb = true;
                    CBNetwork.sendToServer(new C2STapeOp(this.be.m_58899_(), 3, 0));
                } else {
                    CBNetwork.sendToServer(new C2STapeOp(this.be.m_58899_(), 2, 0));
                }
            }, (Component)Component.m_237115_((String)"cinebloco.usb.back_to_usb"), this.canControl, false);
            this.iconButton(g, "usb_ejetar", ux + 16.0f, y + 1, 14.0f, 14.0f, UiTheme.Icon.EJECT, 9.0f, () -> CBNetwork.sendToServer(new C2STapeOp(this.be.m_58899_())), (Component)Component.m_237115_((String)"cinebloco.gui.eject"), this.canEdit, false);
        }
        int rx = this.left + this.W - 24;
        this.iconButton(g, "close", rx, y - 1, 18.0f, 18.0f, UiTheme.Icon.CLOSE, 11.0f, this::m_7379_, (Component)Component.m_237115_((String)"cinebloco.gui.close"), true, false);
        boolean on = this.be.isOn();
        this.iconButton(g, "power", rx - 22, y - 1, 18.0f, 18.0f, UiTheme.Icon.POWER, 11.0f, () -> this.send(ControlAction.POWER, 0L), (Component)Component.m_237115_((String)(on ? "cinebloco.player.power_off" : "cinebloco.player.power_on")), this.canControl, !on);
        this.iconButton(g, "settings", rx - 44, y - 1, 18.0f, 18.0f, UiTheme.Icon.GEAR, 11.0f, this::openSettings, (Component)Component.m_237115_((String)"cinebloco.player.settings"), true, false);
        if (this.resizable()) {
            this.drawResizePill(g, rx - 50, y - 1);
        } else {
            this.drawZonePill(g, rx - 50, y - 1);
        }
    }

    private int zonePillW() {
        return this.f_96547_.m_92852_((FormattedText)Component.m_237115_((String)"cinebloco.zone.title")) + 30;
    }

    private void drawZonePill(GuiGraphics g, int right, int y) {
        MutableComponent label = Component.m_237115_((String)"cinebloco.zone.title");
        int w = this.zonePillW();
        int x = right - w;
        boolean hv = this.mouseX >= x && this.mouseX < x + w && this.mouseY >= y && this.mouseY < y + 18;
        float a = this.hover("zone").to(hv ? 1.0f : 0.0f);
        Draw.round(g, x, y, w, 18.0f, 9.0f, Draw.alpha(UiTheme.accent, 0.22f + 0.16f * a));
        Draw.outline(g, x, y, w, 18.0f, 9.0f, 1.0f, Draw.alpha(UiTheme.accent, 0.55f + 0.3f * a));
        UiTheme.icon(g, UiTheme.Icon.SOUND_AREA, x + 8, y + 3, 12.0f, Draw.mix(UiTheme.accent, -1, 0.25f * a));
        g.m_280614_(this.f_96547_, (Component)label, x + 24, y + 5, -920587, false);
        this.zone("zone", x, y, w, 18.0f, this::openZone, (Component)Component.m_237115_((String)"cinebloco.player.zone_tip"), true);
    }

    void openZone() {
        if (this.mp3) {
            return;
        }
        this.flushQueue();
        Minecraft mc = Minecraft.m_91087_();
        mc.m_91152_((Screen)new ZoneEditorScreen(this.be, this.be.settings(), this.canEdit, (dev, latest) -> mc.m_91152_((Screen)this)));
    }

    private int drawName(GuiGraphics g, int x, int y) {
        if (this.renaming && this.nameField != null) {
            int fw = this.nameField.m_5711_();
            Draw.round(g, x - 5, y - 1, fw + 10, 18.0f, 9.0f, -14868184);
            Draw.outline(g, x - 5, y - 1, fw + 10, 18.0f, 9.0f, 1.0f, Draw.alpha(UiTheme.accent, 0.8f));
            this.nameField.m_252865_(x);
            this.nameField.m_253211_(y + 4);
            this.nameField.m_88315_(g, this.mouseX, this.mouseY, 0.0f);
            return x + fw + 12;
        }
        String name = Draw.ellipsize(this.f_96547_, this.be.displayName().getString(), Math.min(170, this.W / 3));
        int nw = this.f_96547_.m_92895_(name);
        if (!this.canEdit) {
            Draw.text(g, this.f_96547_, name, x, y + 4, -920587, 1.0f, false);
            return x + nw + 8;
        }
        boolean hv = this.mouseX >= x - 5 && this.mouseX < x + nw + 18 && this.mouseY >= y - 1 && this.mouseY < y + 17;
        float a = this.hover("rename").to(hv ? 1.0f : 0.0f);
        if (a > 0.01f) {
            Draw.round(g, x - 5, y - 1, nw + 23, 18.0f, 9.0f, Draw.alpha(0x1FFFFFFF, a));
        }
        Draw.text(g, this.f_96547_, name, x, y + 4, -920587, 1.0f, false);
        UiTheme.icon(g, UiTheme.Icon.PENCIL, x + nw + 4, y + 3, 10.0f, Draw.alpha(Draw.mix(-10196107, -920587, a), 0.6f + 0.4f * a));
        this.zone("rename", x - 5, y - 1, nw + 23, 18.0f, this::startRename, (Component)Component.m_237115_((String)"cinebloco.player.rename"), true);
        return x + nw + 22;
    }

    void startRename() {
        if (this.mp3 || this.nameField == null || !this.canEdit) {
            return;
        }
        this.renaming = true;
        this.nameField.m_94144_(this.be.displayName().getString());
        this.nameField.m_94201_();
        this.nameField.m_94208_(0);
        this.nameField.m_93692_(true);
        this.field.m_93692_(false);
        this.m_7522_(null);
    }

    private void commitRename() {
        ScreenBlockEntity c;
        if (!this.renaming || this.nameField == null) {
            return;
        }
        this.renaming = false;
        this.nameField.m_93692_(false);
        String n = ScreenSettings.cleanName(this.nameField.m_94155_());
        if (n.equals(this.be.m_58900_().m_60734_().m_49954_().getString())) {
            n = "";
        }
        ScreenBlockEntity screenBlockEntity = c = this.be.controller() != null ? this.be.controller() : this.be;
        if (n.equals(c.settings().name)) {
            return;
        }
        ScreenSettings s = c.settings().copy();
        s.name = n;
        CBNetwork.sendToServer(new C2SEditScreen(c.m_58899_(), s));
        this.showToast(true, (Component)(n.isEmpty() ? Component.m_237115_((String)"cinebloco.player.rename_reset") : Component.m_237110_((String)"cinebloco.player.renamed", (Object[])new Object[]{n})));
    }

    private void cancelRename() {
        this.renaming = false;
        if (this.nameField != null) {
            this.nameField.m_93692_(false);
        }
    }

    private boolean resizable() {
        return !this.mp3 && (this.type.resizable() || this.type == ScreenType.TV) && !this.be.inWall();
    }

    private Component resizeLabel() {
        return Component.m_237115_((String)(this.type == ScreenType.TV ? "cinebloco.tv.tam.pill" : "cinebloco.player.resize"));
    }

    private int resizePillW() {
        return this.f_96547_.m_92852_((FormattedText)this.resizeLabel()) + 30;
    }

    private void drawResizePill(GuiGraphics g, int right, int y) {
        Component label = this.resizeLabel();
        int w = this.resizePillW();
        int x = right - w;
        boolean hv = this.canEdit && this.mouseX >= x && this.mouseX < x + w && this.mouseY >= y && this.mouseY < y + 18;
        float a = this.hover("resize").to(hv ? 1.0f : 0.0f);
        Draw.round(g, x, y, w, 18.0f, 9.0f, this.canEdit ? Draw.alpha(UiTheme.accent, 0.22f + 0.16f * a) : 0x14FFFFFF);
        if (this.canEdit) {
            Draw.outline(g, x, y, w, 18.0f, 9.0f, 1.0f, Draw.alpha(UiTheme.accent, 0.55f + 0.3f * a));
        }
        UiTheme.icon(g, this.type == ScreenType.TV ? UiTheme.Icon.TV : UiTheme.Icon.RATIO, x + 8, y + 3, 12.0f, this.canEdit ? Draw.mix(UiTheme.accent, -1, 0.25f * a) : -10196107);
        g.m_280614_(this.f_96547_, label, x + 24, y + 5, this.canEdit ? -920587 : -10196107, false);
        this.zone("resize", x, y, w, 18.0f, this::openResize, (Component)Component.m_237115_((String)(this.type == ScreenType.TV ? "cinebloco.tv.tam.pill_tip" : "cinebloco.player.resize_tip")), this.canEdit);
    }

    void openResize() {
        if (!this.resizable() || !this.canEdit) {
            return;
        }
        this.flushQueue();
        if (this.type == ScreenType.TV) {
            Minecraft.m_91087_().m_91152_((Screen)new TvTamanhoScreen(this.be, this.permissions, this.viaRemote, () -> this));
            return;
        }
        SettingsScreen s = new SettingsScreen(this.be, this.permissions, this.viaRemote, this);
        s.resizeOnly();
        Minecraft.m_91087_().m_91152_((Screen)s);
    }

    private void drawMp3Header(GuiGraphics g) {
        int y = this.top + 7;
        g.m_280480_(new ItemStack((ItemLike)CBRegistry.MP3.get()), this.left + 10, y);
        boolean speaker = this.mp3Speaker();
        String label = Component.m_237115_((String)(speaker ? "cinebloco.mp3.chip_speaker" : "cinebloco.mp3.chip_phones")).getString();
        int x = this.left + 30;
        int cw = this.f_96547_.m_92895_(label) + 32;
        boolean hv = this.mouseX >= x && this.mouseX < x + cw && this.mouseY >= y && this.mouseY < y + 16;
        Draw.round(g, x, y, cw, 16.0f, 8.0f, hv || this.modeMenu ? 0x3DFFFFFF : 0x22FFFFFF);
        UiTheme.icon(g, speaker ? UiTheme.Icon.SPEAKER : UiTheme.Icon.HEADPHONES, x + 5, y + 3, 10.0f, speaker ? UiTheme.accent : -920587);
        g.m_280056_(this.f_96547_, label, x + 18, y + 4, hv || this.modeMenu ? -920587 : -6051406, false);
        UiTheme.icon(g, this.modeMenu ? UiTheme.Icon.UP : UiTheme.Icon.DOWN, x + cw - 13, y + 4, 8.0f, -6051406);
        this.zone("mp3_mode", x, y, cw, 16.0f, () -> {
            this.modeMenu = !this.modeMenu;
        }, (Component)(this.modeMenu ? null : Component.m_237115_((String)"cinebloco.mp3.tip_mode")), true);
        int rx = this.left + this.W - 28;
        this.iconButton(g, "close", rx, y - 1, 18.0f, 18.0f, UiTheme.Icon.CLOSE, 11.0f, this::m_7379_, (Component)Component.m_237115_((String)"cinebloco.gui.close"), true, false);
        this.iconButton(g, "mp3_list", rx - 20, y - 1, 18.0f, 18.0f, UiTheme.Icon.QUEUE, 12.0f, this::toggleMp3List, (Component)Component.m_237115_((String)(mp3ListView ? "cinebloco.mp3.show_cover" : "cinebloco.mp3.show_queue")), true, mp3ListView);
    }

    private void drawModeMenu(GuiGraphics g) {
        if (!this.modeMenu) {
            this.modeMenuA.snap(0.0f);
            return;
        }
        float a = Draw.ease(this.modeMenuA.to(1.0f));
        boolean speaker = this.mp3Speaker();
        int range = this.mp3Range();
        float x = this.left + 10;
        float w = this.W - 20;
        float y = (float)(this.top + 27) - 5.0f * (1.0f - a);
        float h = 56 + (speaker ? 23 : 0) + 4;
        this.ui = a;
        this.zone("mm_bg", x, y, w, h, () -> {}, null, true);
        Draw.shadow(g, x, y, w, h, 9.0f, 6, Math.round(22.0f * a));
        Draw.round(g, x, y, w, h, 9.0f, this.col(-98951644));
        Draw.outline(g, x, y, w, h, 9.0f, 1.0f, this.col(0x1FFFFFFF));
        this.modeOption(g, "mm_phones", x + 3.0f, y + 4.0f, w - 6.0f, UiTheme.Icon.HEADPHONES, "cinebloco.mp3.chip_phones", "cinebloco.mp3.phones_desc", !speaker, () -> this.setMp3Mode(false, range));
        this.modeOption(g, "mm_speaker", x + 3.0f, y + 30.0f, w - 6.0f, UiTheme.Icon.SPEAKER, "cinebloco.mp3.chip_speaker", "cinebloco.mp3.speaker_desc", speaker, () -> this.setMp3Mode(true, range));
        if (speaker) {
            float ry = y + 59.0f;
            Draw.round(g, x + 8.0f, ry, w - 16.0f, 1.0f, 0.0f, this.col(0x22FFFFFF));
            UiTheme.icon(g, UiTheme.Icon.RANGE, x + 9.0f, ry + 6.0f, 11.0f, this.col(-6051406));
            this.text(g, Component.m_237115_((String)"cinebloco.mp3.range_label").getString(), x + 24.0f, ry + 8.0f, -6051406);
            String r = Component.m_237110_((String)"cinebloco.mp3.range", (Object[])new Object[]{range}).getString();
            float px = x + w - 22.0f;
            this.iconButton(g, "mm_range_up", px, ry + 4.0f, 16.0f, 16.0f, UiTheme.Icon.PLUS, 9.0f, () -> this.setMp3Mode(true, range + 4), (Component)Component.m_237115_((String)"cinebloco.mp3.range_up"), range < 32, false);
            float tx = px - 3.0f - (float)this.f_96547_.m_92895_(r);
            this.text(g, r, tx, ry + 8.0f, -920587);
            this.iconButton(g, "mm_range_down", tx - 19.0f, ry + 4.0f, 16.0f, 16.0f, UiTheme.Icon.MINUS, 9.0f, () -> this.setMp3Mode(true, range - 4), (Component)Component.m_237115_((String)"cinebloco.mp3.range_down"), range > 4, false);
        }
        this.ui = 1.0f;
    }

    private void modeOption(GuiGraphics g, String id, float x, float y, float w, UiTheme.Icon icon, String labelKey, String descKey, boolean active, Runnable action) {
        boolean hv = (float)this.mouseX >= x && (float)this.mouseX < x + w && (float)this.mouseY >= y && (float)this.mouseY < y + 24.0f;
        float h = this.hover(id).to(hv ? 1.0f : 0.0f);
        if (active) {
            Draw.round(g, x, y, w, 24.0f, 6.0f, this.col(Draw.alpha(UiTheme.accent, 0.18f)));
        } else if (h > 0.01f) {
            Draw.round(g, x, y, w, 24.0f, 6.0f, this.col(Draw.alpha(0x14FFFFFF, h)));
        }
        UiTheme.icon(g, icon, x + 6.0f, y + 6.0f, 12.0f, this.col(active ? UiTheme.accent : Draw.mix(-6051406, -920587, h)));
        this.text(g, Component.m_237115_((String)labelKey).getString(), x + 24.0f, y + 3.0f, active ? -920587 : Draw.mix(-6051406, -920587, h));
        this.text(g, Draw.ellipsize(this.f_96547_, Component.m_237115_((String)descKey).getString(), (int)w - 42), x + 24.0f, y + 13.0f, active ? -6051406 : -10196107);
        if (active) {
            UiTheme.icon(g, UiTheme.Icon.CHECK, x + w - 17.0f, y + 7.0f, 10.0f, this.col(UiTheme.accent));
        }
        this.zone(id, x, y, w, 24.0f, action, null, true);
    }

    private boolean refreshMp3() {
        ClientMp3s.View v = ClientMp3s.mine();
        MediaDevice d = MediaManager.myMp3();
        if (v == null || d == null) {
            return false;
        }
        this.rt = d;
        if (!v.state().id.equals(this.mp3Id)) {
            this.mp3Id = v.state().id;
            this.reloadQueue();
            this.list.showQueue();
        }
        return true;
    }

    private void drawPreview(GuiGraphics g) {
        float x = this.pvX;
        float y = this.pvY;
        float w = this.pvW;
        float h = this.pvH;
        float r = 8.0f;
        Draw.shadow(g, x, y, w, h, r, 5, 16);
        Draw.round(g, x, y, w, h, r, -16447993);
        ScreenRuntime.Status st = this.rt.status();
        boolean screen = this.type != null && this.type.hasScreen();
        ScreenRuntime.Content content = screen ? this.rt.content() : null;
        MediaItem cur = this.currentItem();
        boolean audioOnly = !screen || content == null;
        boolean hasSpectrum = this.rt.spectrum(this.spectrum);
        for (int i = 0; i < this.spectrum.length; ++i) {
            float target = hasSpectrum ? this.spectrum[i] : 0.0f;
            float k2 = target > this.spectrumShown[i] ? 0.55f : 0.12f;
            int n = i;
            this.spectrumShown[n] = this.spectrumShown[n] + (target - this.spectrumShown[i]) * k2;
        }
        if (!audioOnly) {
            float ta = (float)content.width() / (float)Math.max(1, content.height());
            float bw = w;
            float bh = w / ta;
            if (bh > h) {
                bh = h;
                bw = h * ta;
            }
            Draw.texRound(g, content.texture(), x + (w - bw) / 2.0f, y + (h - bh) / 2.0f, bw, bh, Math.min(r, Math.min(bw, bh) / 2.0f), 0.0f, 0.0f, 1.0f, 1.0f, -1);
        } else if (cur != null) {
            this.drawNowPlayingArt(g, cur, x, y, w, h, r);
        }
        boolean hover = (float)this.mouseX >= x && (float)this.mouseX < x + w && (float)this.mouseY >= y && (float)this.mouseY < y + h;
        float cx = x + w / 2.0f;
        float cy = y + h / 2.0f;
        block0 : switch (st) {
            case LOADING: {
                Draw.round(g, x, y, w, h, r, audioOnly ? 0x55000000 : -2013265920);
                Draw.spinner(g, cx, cy - 6.0f, 13.0f, 3.0f, UiTheme.accent);
                String lab = this.loadingText(cur, this.rt);
                g.m_280056_(this.f_96547_, lab, (int)(cx - (float)this.f_96547_.m_92895_(lab) / 2.0f), (int)(cy + 14.0f), -6051406, false);
                break;
            }
            case ERROR: 
            case BLOCKED: 
            case NO_VLC: {
                Draw.round(g, x, y, w, h, r, -1442840576);
                UiTheme.icon(g, UiTheme.Icon.WARNING, cx - 10.0f, cy - 26.0f, 20.0f, -19129);
                String msg = st == ScreenRuntime.Status.NO_VLC ? Component.m_237115_((String)VlcEngine.hintKey()).getString() : (st == ScreenRuntime.Status.BLOCKED ? Component.m_237115_((String)"cinebloco.status.blocked").getString() : this.rt.message());
                int ly = (int)cy;
                for (FormattedCharSequence line : this.f_96547_.m_92923_((FormattedText)Component.m_237113_((String)msg), (int)w - 24)) {
                    if ((float)ly > y + h - 12.0f) break block0;
                    g.m_280649_(this.f_96547_, line, (int)(cx - (float)this.f_96547_.m_92724_(line) / 2.0f), ly, -920587, false);
                    ly += 10;
                }
                break;
            }
            case OFF: {
                Draw.round(g, x, y, w, h, r, -805306368);
                float pr = 16.0f;
                boolean hv = Math.hypot((float)this.mouseX - cx, (float)this.mouseY - (cy - 6.0f)) < (double)pr;
                Draw.disc(g, cx, cy - 6.0f, pr, hv ? 0x33FFFFFF : 0x1FFFFFFF);
                UiTheme.icon(g, UiTheme.Icon.POWER, cx - 9.0f, cy - 15.0f, 18.0f, hv ? -920587 : -6051406);
                this.zone("pv_power", cx - pr, cy - 6.0f - pr, pr * 2.0f, pr * 2.0f, () -> this.send(ControlAction.POWER, 0L), (Component)Component.m_237115_((String)"cinebloco.player.power_on"), this.canControl);
                String lab = Component.m_237115_((String)"cinebloco.status.off").getString();
                g.m_280056_(this.f_96547_, lab, (int)(cx - (float)this.f_96547_.m_92895_(lab) / 2.0f), (int)(cy + 16.0f), -6051406, false);
                break;
            }
            case IDLE: 
            case OFF_AIR: {
                if (cur != null && st != ScreenRuntime.Status.OFF_AIR) break;
                this.drawEmpty(g, x, y, w, h, st == ScreenRuntime.Status.OFF_AIR);
                break;
            }
            case PAUSED: {
                Draw.round(g, x, y, w, h, r, 0x66000000);
                this.bigPlayButton(g, cx, cy, false, true);
                break;
            }
        }
        if (st == ScreenRuntime.Status.PLAYING || st == ScreenRuntime.Status.PAUSED || st == ScreenRuntime.Status.STANDBY) {
            float a = this.hovers.computeIfAbsent("pv_hover", k -> new Anim(10.0f)).to(hover ? 1.0f : 0.0f);
            if (a > 0.01f && st != ScreenRuntime.Status.PAUSED) {
                Draw.round(g, x, y, w, h, r, Draw.alpha(0x55000000, a));
                g.m_280168_().m_85836_();
                float s = 0.9f + 0.1f * a;
                g.m_280168_().m_252880_(cx, cy, 0.0f);
                g.m_280168_().m_85841_(s, s, 1.0f);
                g.m_280168_().m_252880_(-cx, -cy, 0.0f);
                this.bigPlayButton(g, cx, cy, this.playing(), a > 0.5f);
                g.m_280168_().m_85849_();
            }
            if (a > 0.01f) {
                String hint = Component.m_237115_((String)"cinebloco.player.wheel_volume").getString();
                g.m_280056_(this.f_96547_, hint, (int)(x + w - 8.0f - (float)this.f_96547_.m_92895_(hint)), (int)(y + h - 13.0f), Draw.alpha(-855638017, a), false);
            }
            this.zone("pv_toggle", x, y, w, h, this::togglePlay, null, this.canControlPlayback() || this.canControl);
        }
        if (this.rt.durationMs() == 0L && st == ScreenRuntime.Status.PLAYING) {
            String live = Component.m_237115_((String)"cinebloco.player.live").getString();
            int lw = this.f_96547_.m_92895_(live) + 16;
            Draw.round(g, x + 8.0f, y + 8.0f, lw, 13.0f, 6.5f, -50340);
            float pulse = 0.6f + 0.4f * (float)Math.abs(Math.sin((double)System.currentTimeMillis() / 400.0));
            Draw.disc(g, x + 14.0f, y + 14.5f, 2.5f, Draw.alpha(-1, pulse));
            g.m_280056_(this.f_96547_, live, (int)x + 20, (int)y + 11, -1, false);
        }
        this.drawVolumeOsd(g, x, y, w, h);
    }

    private void drawMp3Cover(GuiGraphics g) {
        float x = this.pvX;
        float y = this.pvY;
        float s = this.pvW;
        float r = 9.0f;
        boolean hasSpectrum = this.rt.spectrum(this.spectrum);
        for (int i = 0; i < this.spectrum.length; ++i) {
            float target = hasSpectrum ? this.spectrum[i] : 0.0f;
            int n = i;
            this.spectrumShown[n] = this.spectrumShown[n] + (target - this.spectrumShown[i]) * (target > this.spectrumShown[i] ? 0.55f : 0.12f);
        }
        MediaItem cur = this.currentItem();
        Draw.shadow(g, x, y, s, s, r, 7, 22);
        if (cur == null) {
            Draw.round(g, x, y, s, s, r, Draw.mix(-15065821, UiTheme.accent, 0.22f), -15658217);
            Draw.outline(g, x, y, s, s, r, 1.0f, 0x14FFFFFF);
            float is = Math.min(40.0f, s * 0.36f);
            float bob = (float)Math.sin((double)System.currentTimeMillis() / 700.0) * 1.5f;
            Draw.glow(g, x + s / 2.0f, y + s / 2.0f, is * 1.3f, Draw.alpha(UiTheme.accent, 0.28f));
            UiTheme.icon(g, UiTheme.Icon.MUSIC, x + (s - is) / 2.0f, y + (s - is) / 2.0f + bob, is, -637534209);
            this.drawVolumeOsd(g, x, y, s, s);
            return;
        }
        this.covers.draw(g, Covers.thumbOf(cur), x, y, s, s, r, 320, 255, UiTheme.Icon.MUSIC, Draw.mix(-15065821, UiTheme.accent, 0.2f));
        ScreenRuntime.Status st = this.rt.status();
        boolean pl = this.playing();
        boolean hover = (float)this.mouseX >= x && (float)this.mouseX < x + s && (float)this.mouseY >= y && (float)this.mouseY < y + s;
        float cx = x + s / 2.0f;
        float cy = y + s / 2.0f;
        float hA = this.hovers.computeIfAbsent("pv_hover", k -> new Anim(10.0f)).to(hover ? 1.0f : 0.0f);
        if (st == ScreenRuntime.Status.LOADING && pl) {
            Draw.round(g, x, y, s, s, r, -1946157056);
            boolean label = s >= 80.0f;
            Draw.spinner(g, cx, cy - (float)(label ? 6 : 0), Math.min(13.0f, s / 6.0f), 3.0f, UiTheme.accent);
            if (label) {
                String lab = Draw.ellipsize(this.f_96547_, this.loadingText(cur, this.rt), (int)s - 10);
                g.m_280056_(this.f_96547_, lab, (int)(cx - (float)this.f_96547_.m_92895_(lab) / 2.0f), (int)(cy + 14.0f), -6051406, false);
            }
        } else if (st == ScreenRuntime.Status.ERROR || st == ScreenRuntime.Status.BLOCKED || st == ScreenRuntime.Status.NO_VLC) {
            Draw.round(g, x, y, s, s, r, -1275068416);
            String msg = st == ScreenRuntime.Status.NO_VLC ? Component.m_237115_((String)VlcEngine.hintKey()).getString() : (st == ScreenRuntime.Status.BLOCKED ? Component.m_237115_((String)"cinebloco.status.blocked").getString() : this.rt.message());
            List lines = this.f_96547_.m_92923_((FormattedText)Component.m_237113_((String)msg), (int)s - 12);
            int shown = Math.max(0, Math.min(lines.size(), (int)((s - 30.0f) / 10.0f)));
            float ly = cy - (float)(shown * 10 + 18) / 2.0f;
            UiTheme.icon(g, UiTheme.Icon.WARNING, cx - 7.0f, ly, 14.0f, -19129);
            for (int i = 0; i < shown; ++i) {
                FormattedCharSequence line = (FormattedCharSequence)lines.get(i);
                g.m_280649_(this.f_96547_, line, (int)(cx - (float)this.f_96547_.m_92724_(line) / 2.0f), (int)ly + 18 + i * 10, -920587, false);
            }
        } else {
            float veil;
            float f = veil = pl ? hA : 1.0f;
            if (veil > 0.01f) {
                Draw.round(g, x, y, s, s, r, Draw.alpha(0x66000000, veil));
                float sc = Math.min(1.0f, s / 110.0f) * (pl ? 0.9f + 0.1f * hA : 1.0f);
                g.m_280168_().m_85836_();
                g.m_280168_().m_252880_(cx, cy, 0.0f);
                g.m_280168_().m_85841_(sc, sc, 1.0f);
                g.m_280168_().m_252880_(-cx, -cy, 0.0f);
                this.bigPlayButton(g, cx, cy, pl, hA > 0.5f || !pl);
                g.m_280168_().m_85849_();
            }
            if (pl && hA < 0.5f) {
                float bw = 24.0f;
                float bh = 15.0f;
                float bx = x + s - bw - 5.0f;
                float by = y + s - bh - 5.0f;
                Draw.round(g, bx, by, bw, bh, 7.5f, -1291845632);
                Draw.bars(g, bx + 6.0f, by + bh - 4.0f, bw - 12.0f, 8.0f, 4, 1.2f, -1, PlayerScreen.anyAbove(this.spectrumShown, 0.01f) ? this.spectrumShown : null, true);
            }
            if (hA > 0.01f && s >= 110.0f) {
                String hint = Component.m_237115_((String)"cinebloco.player.wheel_volume").getString();
                g.m_280056_(this.f_96547_, hint, (int)(cx - (float)this.f_96547_.m_92895_(hint) / 2.0f), (int)(y + s - 13.0f), Draw.alpha(-855638017, hA), false);
            }
        }
        if (this.rt.durationMs() == 0L && pl) {
            String live = Component.m_237115_((String)"cinebloco.player.live").getString();
            int lw = this.f_96547_.m_92895_(live) + 16;
            Draw.round(g, x + 6.0f, y + 6.0f, lw, 13.0f, 6.5f, -50340);
            float pulse = 0.6f + 0.4f * (float)Math.abs(Math.sin((double)System.currentTimeMillis() / 400.0));
            Draw.disc(g, x + 12.0f, y + 12.5f, 2.5f, Draw.alpha(-1, pulse));
            g.m_280056_(this.f_96547_, live, (int)x + 18, (int)y + 9, -1, false);
        }
        this.zone("pv_toggle", x, y, s, s, this::togglePlay, null, true);
        this.drawVolumeOsd(g, x, y, s, s);
    }

    private String loadingText(@Nullable MediaItem cur, MediaDevice rt) {
        float dl = rt.downloadProgress();
        if (dl >= 0.0f) {
            return Component.m_237110_((String)"cinebloco.player.loading_file", (Object[])new Object[]{Math.round(dl * 100.0f) + "%"}).getString();
        }
        return Component.m_237115_((String)this.loadingKey(cur)).getString();
    }

    private String loadingKey(@Nullable MediaItem cur) {
        if (cur == null) {
            return "cinebloco.player.loading";
        }
        if (YtDlp.isSearch(cur.url())) {
            return "cinebloco.player.loading_search";
        }
        return YtDlp.needsResolver(cur.url()) ? "cinebloco.player.loading_site" : "cinebloco.player.loading";
    }

    private void drawNowPlayingArt(GuiGraphics g, MediaItem cur, float x, float y, float w, float h, float r) {
        ResourceLocation tex;
        String thumb = Covers.thumbOf(cur);
        ImageCache.Entry e = this.covers.get(thumb, 320);
        ResourceLocation resourceLocation = tex = e != null && e.status() == ImageCache.Status.READY ? e.texture() : null;
        if (tex != null) {
            float[] uv = Draw.coverUv(e.width(), e.height(), w, h);
            float du = (uv[2] - uv[0]) * 0.18f;
            float dv = (uv[3] - uv[1]) * 0.18f;
            Draw.texRound(g, tex, x, y, w, h, r, uv[0] + du, uv[1] + dv, uv[2] - du, uv[3] - dv, -9803158);
            Draw.round(g, x, y, w, h, r, -1728053248, -587202560);
        } else {
            int c = e != null && e.color() != 0 ? e.color() : UiTheme.accent;
            Draw.round(g, x, y, w, h, r, Draw.mix(-16052976, c, 0.35f), -16316406);
        }
        float side = Math.min(h - 34.0f, w * 0.42f);
        float ax = x + (w - side) / 2.0f;
        float ay = y + 10.0f;
        Draw.shadow(g, ax, ay, side, side, 6.0f, 6, 24);
        this.covers.draw(g, thumb, ax, ay, side, side, 6.0f, 320, 255, UiTheme.Icon.MUSIC, -14473426);
        int n = 16;
        float bw = Math.min(w - 40.0f, side * 1.6f);
        Draw.bars(g, x + (w - bw) / 2.0f, y + h - 8.0f, bw, 16.0f, n, 2.0f, Draw.alpha(-1, 0.85f), PlayerScreen.anyAbove(this.spectrumShown, 0.01f) ? this.spectrumShown : null, this.playing());
    }

    private static boolean anyAbove(float[] a, float v) {
        for (float f : a) {
            if (!(f > v)) continue;
            return true;
        }
        return false;
    }

    private void drawEmpty(GuiGraphics g, float x, float y, float w, float h, boolean offAir) {
        if (!offAir && !this.mp3 && this.canEditQueue() && this.drawRecommendations(g, x, y, w, h)) {
            return;
        }
        float cx = x + w / 2.0f;
        float cy = y + h / 2.0f;
        Draw.glow(g, cx, cy - 10.0f, 46.0f, Draw.alpha(UiTheme.accent, 0.25f));
        float bob = (float)Math.sin((double)System.currentTimeMillis() / 700.0) * 2.0f;
        UiTheme.icon(g, offAir ? UiTheme.Icon.CHANNEL : UiTheme.Icon.SPARKLE, cx - 14.0f, cy - 30.0f + bob, 28.0f, offAir ? -6051406 : UiTheme.accent);
        String a = Component.m_237115_((String)(offAir ? "cinebloco.status.off_air" : "cinebloco.player.empty_title")).getString();
        String b = Component.m_237115_((String)(offAir ? "cinebloco.player.offair_hint" : (this.canEditQueue() ? "cinebloco.player.empty_hint" : "cinebloco.player.empty_ro"))).getString();
        Draw.text(g, this.f_96547_, a, cx - (float)this.f_96547_.m_92895_(a) * 0.5f * Draw.titleScale(), cy + 4.0f, -920587, Draw.titleScale(), false);
        int ly = (int)(cy + 20.0f);
        for (FormattedCharSequence line : this.f_96547_.m_92923_((FormattedText)Component.m_237113_((String)b), (int)w - 30)) {
            g.m_280649_(this.f_96547_, line, (int)(cx - (float)this.f_96547_.m_92724_(line) / 2.0f), ly, -6051406, false);
            ly += 10;
        }
    }

    private boolean drawRecommendations(GuiGraphics g, float x, float y, float w, float h) {
        List<Recommendations.Rec> recs = Recommendations.get();
        boolean loading = Recommendations.loading();
        if (!(!recs.isEmpty() || loading && Recommendations.hasSeeds())) {
            return false;
        }
        float pad = 10.0f;
        float top = y + 8.0f;
        UiTheme.icon(g, UiTheme.Icon.SPARKLE, x + pad, top, 10.0f, UiTheme.accent);
        String title = Draw.ellipsize(this.f_96547_, Component.m_237115_((String)"cinebloco.player.recs_title").getString(), (int)(w - 2.0f * pad - 14.0f - 24.0f - (float)(loading ? 16 : 0)));
        g.m_280056_(this.f_96547_, title, (int)(x + pad + 14.0f), (int)top + 1, -920587, false);
        if (loading) {
            Draw.spinner(g, x + pad + 14.0f + (float)this.f_96547_.m_92895_(title) + 9.0f, top + 5.0f, 4.5f, 1.5f, UiTheme.accent);
        }
        this.iconButton(g, "recs_refresh", x + w - pad - 18.0f, top - 3.0f, 18.0f, 15.0f, UiTheme.Icon.LOOP, 10.0f, Recommendations::refresh, (Component)Component.m_237115_((String)"cinebloco.player.recs_refresh"), !loading, false);
        float gy = top + 17.0f;
        float gap = 8.0f;
        int cols = Math.max(2, Math.min(4, (int)((w - 2.0f * pad + gap) / 112.0f)));
        float cw = (w - 2.0f * pad - gap * (float)(cols - 1)) / (float)cols;
        float th = cw * 9.0f / 16.0f;
        float ch = th + 24.0f;
        int rows = Math.max(1, (int)((y + h - 4.0f - gy + gap) / (ch + gap)));
        int n = Math.min(cols * rows, recs.isEmpty() ? cols * rows : recs.size());
        for (int i = 0; i < n; ++i) {
            float cx = x + pad + (float)(i % cols) * (cw + gap);
            float cy = gy + (float)(i / cols) * (ch + gap);
            if (i < recs.size()) {
                this.recCard(g, recs.get(i), i, cx, cy, cw, th);
                continue;
            }
            this.covers.draw(g, "", cx, cy, cw, th, 6.0f, 1, 255, UiTheme.Icon.FILM, -15328994);
            Draw.round(g, cx, cy + th + 5.0f, cw * 0.85f, 6.0f, 3.0f, -15000029);
            Draw.round(g, cx, cy + th + 15.0f, cw * 0.5f, 5.0f, 2.5f, -15328994);
        }
        return true;
    }

    private void recCard(GuiGraphics g, Recommendations.Rec rec, int i, float x, float y, float w, float th) {
        String id = "rec_" + i;
        boolean hv = (float)this.mouseX >= x - 2.0f && (float)this.mouseX < x + w + 2.0f && (float)this.mouseY >= y - 2.0f && (float)this.mouseY < y + th + 22.0f;
        float a = this.hover(id).to(hv ? 1.0f : 0.0f);
        if (a > 0.01f) {
            Draw.round(g, x - 3.0f, y - 3.0f, w + 6.0f, th + 26.0f, 7.0f, Draw.alpha(0x14FFFFFF, a));
        }
        this.covers.draw(g, rec.thumb(), x, y, w, th, 6.0f, 320, 255, UiTheme.Icon.FILM, -15000029);
        if (rec.durationMs() > 0L) {
            String d = PlayerScreen.fmt(rec.durationMs());
            float dw = (float)this.f_96547_.m_92895_(d) * 0.75f + 6.0f;
            Draw.round(g, x + w - dw - 3.0f, y + th - 11.0f, dw, 9.0f, 3.0f, -654311424);
            Draw.text(g, this.f_96547_, d, x + w - dw, y + th - 9.5f, -1, 0.75f, false);
        }
        if (a > 0.01f) {
            Draw.round(g, x, y, w, th, 6.0f, Draw.alpha(0x59000000, a));
            Draw.disc(g, x + w / 2.0f, y + th / 2.0f, 11.0f, Draw.alpha(-419430401, a));
            UiTheme.icon(g, UiTheme.Icon.PLAY, x + w / 2.0f - 5.0f, y + th / 2.0f - 6.0f, 12.0f, Draw.alpha(-15724011, a));
        }
        g.m_280056_(this.f_96547_, Draw.ellipsize(this.f_96547_, rec.title(), (int)w), (int)x, (int)(y + th + 4.0f), -920587, false);
        if (!rec.channel().isEmpty()) {
            Draw.text(g, this.f_96547_, Draw.ellipsize(this.f_96547_, rec.channel(), (int)(w / 0.75f)), x, y + th + 14.0f, -6051406, 0.75f, false);
        }
        this.zone(id, x - 2.0f, y - 2.0f, w + 4.0f, th + 24.0f, () -> this.playNow(List.of(rec.toItem()), false), (Component)Component.m_237110_((String)"cinebloco.player.recs_play", (Object[])new Object[]{rec.title()}), this.canEditQueue());
        if (a > 0.01f) {
            float bx = x + w - 17.0f;
            float by = y + 3.0f;
            boolean ph = (float)this.mouseX >= bx && (float)this.mouseX < bx + 14.0f && (float)this.mouseY >= by && (float)this.mouseY < by + 14.0f;
            Draw.disc(g, bx + 7.0f, by + 7.0f, 7.5f, Draw.alpha(ph ? UiTheme.accent : -435154411, a));
            UiTheme.icon(g, UiTheme.Icon.PLUS, bx + 2.5f, by + 2.5f, 9.0f, Draw.alpha(-1, a));
            this.zone(id + "_add", bx, by, 14.0f, 14.0f, () -> this.enqueue(List.of(rec.toItem())), (Component)Component.m_237115_((String)"cinebloco.player.recs_add"), this.canEditQueue());
        }
    }

    public static String autotestRecs() {
        List<Recommendations.Rec> r = Recommendations.get();
        return "n=" + r.size() + " buscando=" + Recommendations.loading() + " sementes=" + Recommendations.hasSeeds() + (String)(r.isEmpty() ? "" : " 1\u00aa=\"" + r.get(0).title() + "\" (" + r.get(0).channel() + ")");
    }

    private void bigPlayButton(GuiGraphics g, float cx, float cy, boolean playingNow, boolean strong) {
        Draw.disc(g, cx, cy, 20.0f, strong ? -419430401 : -1275068417);
        UiTheme.icon(g, playingNow ? UiTheme.Icon.PAUSE : UiTheme.Icon.PLAY, cx - 10.0f + (float)(!playingNow ? 1 : 0), cy - 10.0f, 20.0f, -15921390);
    }

    private void drawVolumeOsd(GuiGraphics g, float x, float y, float w, float h) {
        long since = System.currentTimeMillis() - this.volumeOsdAt;
        if (since > 1400L) {
            return;
        }
        float a = since < 1100L ? 1.0f : 1.0f - (float)(since - 1100L) / 300.0f;
        int v = this.volume();
        float ow = 120.0f;
        float oh = 22.0f;
        float ox = x + (w - ow) / 2.0f;
        float oy = y + h - oh - 10.0f;
        Draw.round(g, ox, oy, ow, oh, 11.0f, Draw.alpha(-535817707, a));
        UiTheme.Icon ic = v == 0 || this.deviceMuted() ? UiTheme.Icon.MUTE : (v < 50 ? UiTheme.Icon.VOL_LOW : UiTheme.Icon.VOL_HIGH);
        UiTheme.icon(g, ic, ox + 7.0f, oy + 4.0f, 14.0f, Draw.alpha(-920587, a));
        float bx = ox + 26.0f;
        float bw = 62.0f;
        Draw.round(g, bx, oy + 9.5f, bw, 3.0f, 1.5f, Draw.alpha(0x33FFFFFF, a));
        Draw.round(g, bx, oy + 9.5f, bw * (float)v / 100.0f, 3.0f, 1.5f, Draw.alpha(-1, a));
        String t = v + "%";
        g.m_280056_(this.f_96547_, t, (int)(ox + ow - 8.0f - (float)this.f_96547_.m_92895_(t)), (int)oy + 7, Draw.alpha(-920587, a), false);
    }

    private void drawInfo(GuiGraphics g) {
        int y3 = this.drawTitleBlock(g, this.colX, this.infoY, this.colW);
        this.drawSeek(g, this.colX, y3, this.colW);
        this.drawTransport(g, this.colX, y3 + 14, this.colW);
    }

    private int drawTitleBlock(GuiGraphics g, int x, int y, int w) {
        MediaItem cur = this.currentItem();
        float ts = Draw.titleScale();
        String[] parts = this.splitTitle(cur);
        String main = parts[0].isEmpty() ? Component.m_237115_((String)"cinebloco.player.nothing").getString() : parts[0];
        Draw.marquee(g, this.f_96547_, main, x, y + 2, w - 24, cur == null ? -10196107 : -920587, ts);
        if (cur != null && !this.fita()) {
            boolean fav = MediaLibrary.isFavorite(cur.url());
            float pop = this.heartPop.to(1.0f);
            float s = 16.0f * (0.7f + 0.3f * Draw.easeOutBack(pop));
            boolean hv = this.mouseX >= x + w - 18 && this.mouseX < x + w && this.mouseY >= y && this.mouseY < y + 16;
            UiTheme.icon(g, fav ? UiTheme.Icon.HEART_FULL : UiTheme.Icon.HEART, (float)(x + w - 9) - s / 2.0f, (float)(y + 8) - s / 2.0f, s, fav ? -45715 : (hv ? -920587 : -6051406));
            this.zone("fav_cur", x + w - 18, y, 18.0f, 16.0f, () -> this.toggleFavorite(cur), (Component)Component.m_237115_((String)(fav ? "cinebloco.player.unfav" : "cinebloco.player.fav")), true);
        }
        int y2 = y + (int)Math.ceil(9.0f * ts) + 5;
        int sx = x;
        if (cur != null) {
            MusicSource src = cur.source().isEmpty() ? MusicSource.detect(cur.url()) : MusicSource.byId(cur.source());
            UiTheme.icon(g, UiTheme.brand(src), sx, y2 - 1, 10.0f, -1);
            sx += 13;
        }
        String sub = parts[1];
        MediaProgram live = this.rt.program();
        if (live != null && live.size() > 1 && !this.fita()) {
            String pos = Component.m_237110_((String)"cinebloco.player.position", (Object[])new Object[]{live.index() + 1, live.size()}).getString();
            String string = sub.isEmpty() ? pos : (sub = sub + (this.mp3 ? " \u00b7 " : "  \u00b7  ") + pos);
        }
        if (cur == null && this.mp3) {
            sub = Component.m_237115_((String)"cinebloco.mp3.empty_hint").getString();
        }
        g.m_280056_(this.f_96547_, Draw.ellipsize(this.f_96547_, sub, x + w - sx), sx, y2, -6051406, false);
        return y2 + 14;
    }

    String[] splitTitle(@Nullable MediaItem it) {
        int dash;
        if (it == null) {
            return new String[]{"", ""};
        }
        String t = it.title();
        if (t.isEmpty()) {
            t = YtDlp.knownTitle(it.url());
        }
        if (t.isEmpty() && it == this.currentItem()) {
            t = this.rt.title();
        }
        if ((dash = t.lastIndexOf(" \u2014 ")) > 0) {
            return new String[]{t.substring(0, dash), t.substring(dash + 3)};
        }
        if (t.isEmpty()) {
            t = PlayerScreen.pretty(it.url());
        }
        return new String[]{t, PlayerScreen.host(it.url())};
    }

    static String host(String url) {
        try {
            String h = URI.create(url).getHost();
            return h == null ? "" : h.replaceFirst("^(www|m|music)\\.", "");
        }
        catch (Exception e) {
            return "";
        }
    }

    static String pretty(String url) {
        try {
            URI u = URI.create(url);
            String path = u.getPath() == null ? "" : u.getPath();
            String tail = path.substring(path.lastIndexOf(47) + 1);
            tail = URLDecoder.decode(tail, StandardCharsets.UTF_8);
            return tail.isEmpty() ? PlayerScreen.host(url) : tail;
        }
        catch (Exception e) {
            return url;
        }
    }

    private void drawSeek(GuiGraphics g, int x, int y, int w) {
        float frac;
        long dur = this.rt.durationMs();
        long pos = this.rt.positionMs(ClientClock.serverNow());
        boolean ctl = this.canControlPlayback();
        if (dur == 0L) {
            String live = Component.m_237115_((String)"cinebloco.player.live").getString();
            Draw.round(g, x, y + 1, this.f_96547_.m_92895_(live) + 14, 11.0f, 5.5f, 872364892);
            Draw.disc(g, x + 6, (float)y + 6.5f, 2.0f, -50340);
            g.m_280056_(this.f_96547_, live, x + 11, y + 3, -50340, false);
            return;
        }
        String a = dur < 0L ? PlayerScreen.fmt(0L) : PlayerScreen.fmt(this.dragSeek && this.seekPreview >= 0.0f ? (long)(this.seekPreview * (float)Math.max(0L, dur)) : pos);
        String b = dur > 0L ? PlayerScreen.fmt(dur) : "--:--";
        int bwid = this.f_96547_.m_92895_(b);
        int tx0 = x + 30;
        int tx1 = x + w - 30;
        g.m_280056_(this.f_96547_, a, x, y + 2, -6051406, false);
        g.m_280056_(this.f_96547_, b, x + w - bwid, y + 2, -6051406, false);
        boolean hv = this.mouseX >= tx0 - 2 && this.mouseX < tx1 + 2 && this.mouseY >= y - 2 && this.mouseY < y + 12 && dur > 0L;
        float hA = this.hovers.computeIfAbsent("seek", k -> new Anim(12.0f)).to(hv || this.dragSeek ? 1.0f : 0.0f);
        float th = 3.0f + hA * 2.0f;
        float ty = (float)y + 5.5f - th / 2.0f;
        Draw.round(g, tx0, ty, tx1 - tx0, th, th / 2.0f, 0x2EFFFFFF);
        float f = frac = dur > 0L ? Math.max(0.0f, Math.min(1.0f, (float)pos / (float)dur)) : 0.0f;
        if (this.dragSeek && this.seekPreview >= 0.0f) {
            frac = this.seekPreview;
        } else if (hv) {
            float hf = (float)(this.mouseX - tx0) / (float)(tx1 - tx0);
            Draw.round(g, tx0, ty, (float)(tx1 - tx0) * Math.max(0.0f, Math.min(1.0f, hf)), th, th / 2.0f, 0x1FFFFFFF);
        }
        Draw.round(g, tx0, ty, (float)(tx1 - tx0) * frac, th, th / 2.0f, hv || this.dragSeek ? UiTheme.accent : -1512723);
        if (hA > 0.01f) {
            Draw.disc(g, (float)tx0 + (float)(tx1 - tx0) * frac, (float)y + 5.5f, 4.5f * hA, -1);
        }
        this.zone("seekbar", tx0 - 2, y - 2, tx1 - tx0 + 4, 14.0f, () -> {}, null, ctl && dur > 0L);
    }

    static String fmt(long ms) {
        long s = Math.max(0L, ms) / 1000L;
        long hh = s / 3600L;
        long mm = s / 60L % 60L;
        long ss = s % 60L;
        return hh > 0L ? String.format(Locale.ROOT, "%d:%02d:%02d", hh, mm, ss) : String.format(Locale.ROOT, "%d:%02d", mm, ss);
    }

    private void drawTransport(GuiGraphics g, int x, int y, int w) {
        int volW = 84;
        this.drawTransportButtons(g, x + (w - volW) / 2, y);
        int vx = x + w - volW;
        int v = this.volume();
        boolean muted = this.deviceMuted();
        UiTheme.Icon vi = muted || v == 0 ? UiTheme.Icon.MUTE : (v < 50 ? UiTheme.Icon.VOL_LOW : UiTheme.Icon.VOL_HIGH);
        this.iconButton(g, "mute", vx, y + 5, 16.0f, 16.0f, vi, 12.0f, () -> this.send(ControlAction.MUTE, 0L), (Component)Component.m_237115_((String)(muted ? "cinebloco.player.unmute" : "cinebloco.player.mute")), this.canControl, muted);
        this.drawVolumeSlider(g, vx + 20, x + w - 4, y + 13, muted);
    }

    private void drawTransportButtons(GuiGraphics g, int cx, int y) {
        boolean ctl = this.canControlPlayback();
        boolean edit = this.canEditQueue();
        MediaProgram p = this.rt.program();
        boolean shuffle = p != null && p.shuffle();
        RepeatMode rep = p != null ? p.repeat() : RepeatMode.TODOS;
        boolean many = !this.fita() && this.queue.size() > 1;
        boolean modes = edit || this.pendrive() && this.canEdit;
        float pr = 13.0f;
        this.iconButton(g, "shuffle", cx - 74, y + 4, 18.0f, 18.0f, UiTheme.Icon.SHUFFLE, 12.0f, () -> this.send(ControlAction.SHUFFLE, 0L), (Component)Component.m_237115_((String)(shuffle ? "cinebloco.player.shuffle_on" : "cinebloco.player.shuffle_off")), modes && many, shuffle);
        this.iconButton(g, "prev", cx - 48, y + 3, 20.0f, 20.0f, UiTheme.Icon.PREV, 14.0f, () -> this.send(ControlAction.PREV, 0L), (Component)Component.m_237115_((String)"cinebloco.gui.prev"), ctl, false);
        boolean hv = Math.hypot(this.mouseX - cx, this.mouseY - (y + 13)) <= (double)pr;
        float hA = this.hovers.computeIfAbsent("play", k -> new Anim(12.0f)).to(hv ? 1.0f : 0.0f);
        Draw.disc(g, cx, y + 13, pr + hA, ctl || this.canControl ? Draw.mix(-920587, -1, hA) : -12959929);
        boolean pl = this.playing();
        float m = this.playMorph.to(pl ? 1.0f : 0.0f);
        float s = 14.0f;
        UiTheme.icon(g, m > 0.5f ? UiTheme.Icon.PAUSE : UiTheme.Icon.PLAY, (float)cx - s / 2.0f + (float)(!(m > 0.5f) ? 1 : 0), (float)(y + 13) - s / 2.0f, s, -15921390);
        this.zone("toggle", (float)cx - pr, (float)(y + 13) - pr, pr * 2.0f, pr * 2.0f, this::togglePlay, (Component)Component.m_237115_((String)(pl ? "cinebloco.player.pause" : "cinebloco.player.play")), ctl || this.canControl);
        this.iconButton(g, "next", cx + 28, y + 3, 20.0f, 20.0f, UiTheme.Icon.NEXT, 14.0f, () -> this.send(ControlAction.NEXT, 0L), (Component)Component.m_237115_((String)"cinebloco.gui.next"), ctl, false);
        UiTheme.Icon repIcon = rep == RepeatMode.UM ? UiTheme.Icon.REPEAT_ONE : UiTheme.Icon.REPEAT;
        this.iconButton(g, "repeat", cx + 56, y + 4, 18.0f, 18.0f, repIcon, 12.0f, () -> this.send(ControlAction.REPEAT, 0L), (Component)Component.m_237115_((String)("cinebloco.player.repeat_" + rep.name().toLowerCase(Locale.ROOT))), modes && !this.fita(), rep != RepeatMode.NENHUM);
    }

    private void drawVolumeSlider(GuiGraphics g, float sx0, float sx1, float cy, boolean muted) {
        int v = this.volume();
        boolean vh = (float)this.mouseX >= sx0 - 3.0f && (float)this.mouseX < sx1 + 3.0f && (float)this.mouseY >= cy - 7.0f && (float)this.mouseY < cy + 7.0f;
        float vA = this.hovers.computeIfAbsent("vol", k -> new Anim(12.0f)).to(vh || this.dragVolume ? 1.0f : 0.0f);
        float th = 3.0f + vA;
        float ty = cy - th / 2.0f;
        Draw.round(g, sx0, ty, sx1 - sx0, th, th / 2.0f, 0x2EFFFFFF);
        Draw.round(g, sx0, ty, (sx1 - sx0) * (float)v / 100.0f, th, th / 2.0f, muted ? -10196107 : (vh || this.dragVolume ? UiTheme.accent : -1512723));
        Draw.disc(g, sx0 + (sx1 - sx0) * (float)v / 100.0f, cy, 3.0f + 1.5f * vA, -1);
        this.volX0 = sx0;
        this.volX1 = sx1;
        this.zone("volbar", sx0 - 3.0f, cy - 7.0f, sx1 - sx0 + 6.0f, 14.0f, () -> {}, null, this.canControl);
    }

    private void drawMp3Volume(GuiGraphics g, int x, int y, int w) {
        int v = this.volume();
        boolean muted = this.deviceMuted();
        UiTheme.Icon vi = muted || v == 0 ? UiTheme.Icon.MUTE : (v < 50 ? UiTheme.Icon.VOL_LOW : UiTheme.Icon.VOL_HIGH);
        this.iconButton(g, "mute", x - 3, y - 2, 16.0f, 16.0f, vi, 11.0f, () -> this.send(ControlAction.MUTE, 0L), (Component)Component.m_237115_((String)(muted ? "cinebloco.player.unmute" : "cinebloco.player.mute")), this.canControl, muted);
        Object pct = muted ? "\u2014" : v + "%";
        this.drawVolumeSlider(g, x + 19, x + w - this.f_96547_.m_92895_("100%") - 7, y + 6, muted);
        g.m_280056_(this.f_96547_, (String)pct, x + w - this.f_96547_.m_92895_((String)pct), y + 2, -6051406, false);
    }

    private void drawUpNext(GuiGraphics g) {
        if (this.upRows <= 0) {
            return;
        }
        int x = this.colX;
        int w = this.colW;
        int y = this.upY;
        MediaProgram p = this.rt.program();
        boolean shuffle = p != null && p.shuffle();
        UiTheme.icon(g, UiTheme.Icon.QUEUE, x, y + 1, 10.0f, -6051406);
        String head = Component.m_237110_((String)"cinebloco.mp3.up_next", (Object[])new Object[]{this.remaining(shuffle)}).getString();
        g.m_280056_(this.f_96547_, head, x + 14, y + 2, -6051406, false);
        if (shuffle) {
            UiTheme.icon(g, UiTheme.Icon.SHUFFLE, x + 18 + this.f_96547_.m_92895_(head), y + 1, 10.0f, UiTheme.accent);
        }
        String more = Component.m_237115_((String)(mp3ListView ? "cinebloco.mp3.show_cover" : "cinebloco.mp3.show_queue")).getString();
        int mw = this.f_96547_.m_92895_(more);
        boolean mh = this.mouseX >= x + w - mw - 4 && this.mouseX < x + w + 4 && this.mouseY >= y - 2 && this.mouseY < y + 12;
        g.m_280056_(this.f_96547_, more, x + w - mw, y + 2, mh ? -920587 : -10196107, false);
        this.zone("up_more", x + w - mw - 4, y - 2, mw + 8, 14.0f, this::toggleMp3List, null, true);
        List<Integer> next = this.upcoming(this.upRows, shuffle);
        if (next.isEmpty()) {
            String hint = Component.m_237115_((String)(this.queue.isEmpty() ? "cinebloco.mp3.empty_hint" : "cinebloco.mp3.up_next_end")).getString();
            g.m_280056_(this.f_96547_, Draw.ellipsize(this.f_96547_, hint, w), x, y + 20, -10196107, false);
            return;
        }
        for (int k = 0; k < next.size(); ++k) {
            int i = next.get(k);
            MediaItem it = this.queue.get(i);
            float ry = y + 15 + k * 22;
            boolean hv = this.mouseX >= x - 4 && this.mouseX < x + w + 4 && (float)this.mouseY >= ry && (float)this.mouseY < ry + 21.0f;
            float a = this.hover("up_" + k).to(hv ? 1.0f : 0.0f);
            if (a > 0.01f) {
                Draw.round(g, x - 4, ry, w + 8, 21.0f, 6.0f, Draw.alpha(0x14FFFFFF, a));
            }
            this.covers.draw(g, Covers.thumbOf(it), x, ry + 2.0f, 17.0f, 17.0f, 3.0f, 96, 255, UiTheme.Icon.MUSIC, -14473426);
            String[] parts = this.splitTitle(it);
            String dur = it.hintMs() > 0L ? PlayerScreen.fmt(it.hintMs()) : "";
            int tx = x + 23;
            int tw = x + w - tx - (dur.isEmpty() ? 0 : this.f_96547_.m_92895_(dur) + 6);
            g.m_280056_(this.f_96547_, Draw.ellipsize(this.f_96547_, parts[0], tw), tx, (int)ry + 2, Draw.mix(-2499360, -920587, a), false);
            g.m_280056_(this.f_96547_, Draw.ellipsize(this.f_96547_, parts[1], tw), tx, (int)ry + 12, -6051406, false);
            if (!dur.isEmpty()) {
                g.m_280056_(this.f_96547_, dur, x + w - this.f_96547_.m_92895_(dur), (int)ry + 7, -10196107, false);
            }
            this.zone("up_" + k, x - 4, ry, w + 8, 21.0f, () -> this.playAt(i), (Component)Component.m_237115_((String)"cinebloco.mp3.up_next_play"), true);
        }
    }

    private int remaining(boolean shuffle) {
        int size = this.queue.size();
        int cur = this.currentIndex();
        if (cur < 0) {
            return size;
        }
        MediaProgram p = this.rt.program();
        boolean all = shuffle || p == null || p.repeat() == RepeatMode.TODOS;
        return all ? size - 1 : size - 1 - cur;
    }

    private List<Integer> upcoming(int n, boolean shuffle) {
        ArrayList<Integer> out = new ArrayList<Integer>();
        int size = this.queue.size();
        if (size == 0) {
            return out;
        }
        MediaProgram p = this.rt.program();
        int cur = this.currentIndex();
        if (shuffle) {
            int up;
            int n2 = up = p == null || this.queueDirty() ? -1 : p.upNext();
            if (up >= 0 && up < size && up != cur) {
                out.add(up);
            }
            return out;
        }
        boolean wrap = p == null || p.repeat() == RepeatMode.TODOS;
        for (int k = 1; out.size() < n && k < size + 1; ++k) {
            int i = cur + k;
            if (i >= size) {
                if (!wrap || cur < 0) break;
                i -= size;
            }
            if (i == cur) break;
            out.add(i);
        }
        return out;
    }

    private void drawBar(GuiGraphics g) {
        UiTheme.Icon badge;
        boolean focus;
        int x = this.left + 10;
        int w = this.W - 20;
        int y = this.barY;
        int h = 22;
        float fA = this.hovers.computeIfAbsent("bar", k -> new Anim(10.0f)).to((focus = this.field.m_93696_()) ? 1.0f : 0.0f);
        Draw.round(g, x, y, w, h, 11.0f, Draw.mix(-15394787, -14868184, fA));
        if (fA > 0.01f) {
            Draw.outline(g, x, y, w, h, 11.0f, 1.0f, Draw.alpha(UiTheme.accent, 0.7f * fA));
        }
        String text = this.field.m_94155_().strip();
        int badgeColor = -1;
        if (this.importing != null || this.searching != null) {
            Draw.spinner(g, x + 13, y + 11, 6.0f, 2.0f, UiTheme.accent);
            badge = null;
        } else if (text.isEmpty()) {
            badge = UiTheme.Icon.LINK;
            badgeColor = -10196107;
        } else if (PlayerScreen.looksLikeUrl(text)) {
            badge = UiTheme.brand(MusicSource.detect(this.normalizedUrl(text)));
        } else {
            badge = UiTheme.Icon.SEARCH;
            badgeColor = -6051406;
        }
        if (badge != null) {
            UiTheme.icon(g, badge, x + 6, y + 4, 14.0f, badgeColor);
        }
        boolean edit = this.canEditQueue();
        int bx = x + w - 140;
        String hint = "";
        if (!text.isEmpty() && focus) {
            String string = hint = PlayerScreen.looksLikeUrl(text) ? Component.m_237115_((String)"cinebloco.player.enter_play").getString() : Component.m_237115_((String)"cinebloco.player.enter_search").getString();
        }
        if (!hint.isEmpty() && this.f_96547_.m_92895_(text) < this.field.m_5711_() - this.f_96547_.m_92895_(hint) - 12) {
            g.m_280056_(this.f_96547_, hint, bx - 6 - this.f_96547_.m_92895_(hint), y + 7, -10196107, false);
        }
        this.iconButton(g, "paste", bx, y + 2, 18.0f, 18.0f, UiTheme.Icon.PASTE, 12.0f, this::pasteClipboard, (Component)Component.m_237115_((String)"cinebloco.gui.paste"), !this.fita(), false);
        this.pillButton(g, "bar_play", bx + 22, y + 2, 58.0f, 18.0f, UiTheme.Icon.PLAY, (Component)Component.m_237115_((String)"cinebloco.player.play_now"), true, () -> this.submit(1), !this.fita() && (edit || !text.isEmpty() && !PlayerScreen.looksLikeUrl(text)));
        this.pillButton(g, "bar_queue", bx + 84, y + 2, 52.0f, 18.0f, UiTheme.Icon.PLUS, (Component)Component.m_237115_((String)"cinebloco.player.queue_add"), false, () -> this.submit(2), edit);
    }

    void pasteClipboard() {
        String clip = Minecraft.m_91087_().f_91068_.m_90876_().strip();
        if (!clip.isEmpty()) {
            this.field.m_94144_(clip);
            this.m_7522_((GuiEventListener)this.field);
            this.field.m_93692_(true);
            this.onTyped(clip);
            this.typedAt = 0L;
        }
    }

    private void drawMp3Bar(GuiGraphics g) {
        boolean focus;
        int x = this.left + 10;
        int w = this.W - 20;
        int y = this.barY;
        int h = 22;
        float fA = this.hovers.computeIfAbsent("bar", k -> new Anim(10.0f)).to((focus = this.field.m_93696_()) ? 1.0f : 0.0f);
        Draw.round(g, x, y, w, h, 11.0f, Draw.mix(0x55000000, Integer.MIN_VALUE, fA));
        Draw.outline(g, x, y, w, h, 11.0f, 1.0f, fA > 0.01f ? Draw.alpha(UiTheme.accent, 0.7f * fA) : 0x14FFFFFF);
        String text = this.field.m_94155_().strip();
        if (this.importing != null || this.searching != null) {
            Draw.spinner(g, x + 13, y + 11, 6.0f, 2.0f, UiTheme.accent);
        } else if (text.isEmpty()) {
            this.iconButton(g, "paste", x + 3, y + 2, 18.0f, 18.0f, UiTheme.Icon.PASTE, 12.0f, this::pasteClipboard, (Component)Component.m_237115_((String)"cinebloco.gui.paste"), true, false);
        } else if (PlayerScreen.looksLikeUrl(text)) {
            UiTheme.icon(g, UiTheme.brand(MusicSource.detect(this.normalizedUrl(text))), x + 5, y + 4, 14.0f, -1);
        } else {
            UiTheme.icon(g, UiTheme.Icon.SEARCH, x + 5, y + 4, 14.0f, -6051406);
        }
        boolean edit = this.canEditQueue();
        this.playDisc(g, "bar_play", x + w - 42, y + 2, 18.0f, () -> this.submit(1), (Component)Component.m_237115_((String)"cinebloco.player.play_now"), edit || !text.isEmpty() && !PlayerScreen.looksLikeUrl(text));
        this.iconButton(g, "bar_queue", x + w - 21, y + 2, 18.0f, 18.0f, UiTheme.Icon.PLUS, 12.0f, () -> this.submit(2), (Component)Component.m_237115_((String)"cinebloco.player.queue_add_tip"), edit, false);
    }

    void playDisc(GuiGraphics g, String id, float x, float y, float size, Runnable action, @Nullable Component tip, boolean enabled) {
        boolean hv = enabled && (float)this.mouseX >= x && (float)this.mouseX < x + size && (float)this.mouseY >= y && (float)this.mouseY < y + size;
        float a = this.hover(id).to(hv ? 1.0f : 0.0f);
        float r = size / 2.0f;
        float is = size * 0.6f;
        Draw.disc(g, x + r, y + r, r, !enabled ? -14012875 : Draw.mix(UiTheme.accent, -1, 0.15f * a));
        UiTheme.icon(g, UiTheme.Icon.PLAY, x + r - is / 2.0f + 0.5f, y + r - is / 2.0f, is, enabled ? -1 : -10196107);
        this.zone(id, x, y, size, size, action, tip, enabled);
    }

    private void drawToast(GuiGraphics g) {
        if (this.toast == null) {
            return;
        }
        long since = System.currentTimeMillis() - this.toastAt;
        if (since > 3200L) {
            this.toast = null;
            return;
        }
        float in = Draw.easeOutBack(Math.min(1.0f, (float)since / 220.0f));
        float out = since > 2800L ? 1.0f - (float)(since - 2800L) / 400.0f : 1.0f;
        String s = this.toast.getString();
        int tw = this.f_96547_.m_92895_(s) + 30;
        float x = (float)this.left + (float)(this.W - tw) / 2.0f;
        float y = (float)(this.top + 30) - 10.0f * (1.0f - in);
        Draw.shadow(g, x, y, tw, 18.0f, 9.0f, 4, (int)(20.0f * out));
        Draw.round(g, x, y, tw, 18.0f, 9.0f, Draw.alpha(-233103579, out));
        UiTheme.icon(g, this.toastOk ? UiTheme.Icon.CHECK : UiTheme.Icon.WARNING, x + 6.0f, y + 3.0f, 12.0f, Draw.alpha(this.toastOk ? -12723068 : -19129, out));
        g.m_280056_(this.f_96547_, s, (int)x + 22, (int)y + 5, Draw.alpha(-920587, out), false);
    }

    @Override
    protected String denyKey(String id) {
        if (id.startsWith("q_") || id.equals("bar_play") || id.equals("bar_queue") || id.equals("shuffle") || id.equals("repeat")) {
            return "cinebloco.player.no_edit";
        }
        if (id.equals("mm_range_up")) {
            return "cinebloco.mp3.range_max";
        }
        if (id.equals("mm_range_down")) {
            return "cinebloco.mp3.range_min";
        }
        if (id.equals("resize")) {
            return "cinebloco.gui.no_edit";
        }
        return "cinebloco.gui.no_control";
    }

    private boolean listShown() {
        return !(this.mp3 && !mp3ListView || this.pele != null && !this.pele.listaVisivel());
    }

    public boolean m_6375_(double mx, double my, int button) {
        boolean inField;
        int fieldEnd;
        CbScreen.Zone z;
        if (this.pele != null) {
            mx = this.pele.mx(mx);
            my = this.pele.my(my);
        }
        if (this.modeMenu && ((z = this.zoneAt(mx, my)) == null || !z.id().startsWith("mm_") && !z.id().equals("mp3_mode"))) {
            this.modeMenu = false;
            return true;
        }
        if (this.renaming && this.nameField != null) {
            int ny1;
            int ny0 = this.pele != null ? this.nameField.m_252907_() - 3 : this.top + 5;
            int n = ny1 = this.pele != null ? this.nameField.m_252907_() + 11 : this.top + 23;
            if (mx >= (double)(this.nameField.m_252754_() - 5) && mx < (double)(this.nameField.m_252754_() + this.nameField.m_5711_() + 5) && my >= (double)ny0 && my < (double)ny1) {
                this.nameField.m_6375_(mx, my, button);
                return true;
            }
            this.commitRename();
        }
        if (mx < (double)this.left || mx >= (double)(this.left + this.W) || my < (double)this.top || my >= (double)(this.top + this.H)) {
            this.m_7379_();
            return true;
        }
        if (this.pele != null && this.pele.mouseClicked(mx, my, button)) {
            return true;
        }
        if (this.listShown() && this.list.mouseClicked(mx, my, button)) {
            return true;
        }
        z = this.zoneAt(mx, my);
        if (button == 0 && z != null) {
            if (!(!this.field.m_93696_() || mx >= (double)this.field.m_252754_() && mx < (double)(this.field.m_252754_() + this.field.m_5711_()))) {
                this.field.m_93692_(false);
                this.m_7522_(null);
            }
            if (!z.enabled()) {
                return true;
            }
            if (z.id().equals("seekbar")) {
                this.dragSeek = true;
                this.seekPreview = this.seekFrac(mx);
                return true;
            }
            if (z.id().equals("volbar")) {
                this.dragVolume = true;
                this.setVolume(this.volFrac(mx));
                return true;
            }
            if (this.pele != null) {
                this.pele.clique(z.id());
            } else {
                this.click();
            }
            z.action().run();
            return true;
        }
        int n = fieldEnd = this.mp3 ? this.field.m_252754_() + this.field.m_5711_() + 4 : this.left + this.W - 150;
        boolean bl = this.pele != null ? this.pele.noCampo(mx, my) : (inField = mx >= (double)(this.left + 10) && mx < (double)fieldEnd && my >= (double)this.barY && my < (double)(this.barY + 22));
        if (inField && !this.fita()) {
            this.m_7522_((GuiEventListener)this.field);
            this.field.m_93692_(true);
            if (!this.field.m_6375_(Math.max(mx, (double)this.field.m_252754_()), (double)(this.field.m_252907_() + 2), button)) {
                // empty if block
            }
            return true;
        }
        if (this.field.m_93696_()) {
            this.field.m_93692_(false);
            this.m_7522_(null);
        }
        return super.m_6375_(mx, my, button);
    }

    public boolean m_7979_(double mx, double my, int button, double dx, double dy) {
        if (this.pele != null && this.pele.mouseDragged(mx = this.pele.mx(mx), my = this.pele.my(my), button)) {
            return true;
        }
        if (this.dragSeek) {
            this.seekPreview = this.seekFrac(mx);
            return true;
        }
        if (this.dragVolume) {
            this.setVolume(this.volFrac(mx));
            return true;
        }
        if (this.listShown() && this.list.mouseDragged(mx, my, button)) {
            return true;
        }
        return super.m_7979_(mx, my, button, dx, dy);
    }

    public boolean m_6348_(double mx, double my, int button) {
        if (this.pele != null && this.pele.mouseReleased(mx = this.pele.mx(mx), my = this.pele.my(my), button)) {
            return true;
        }
        if (this.dragSeek) {
            this.dragSeek = false;
            long dur = this.rt.durationMs();
            if (dur > 0L) {
                this.send(ControlAction.SEEK, (long)(this.seekFrac(mx) * (float)dur));
            }
            this.seekPreview = -1.0f;
            return true;
        }
        if (this.dragVolume) {
            this.dragVolume = false;
            return true;
        }
        if (this.listShown() && this.list.mouseReleased(mx, my, button)) {
            return true;
        }
        return super.m_6348_(mx, my, button);
    }

    private float seekFrac(double mx) {
        if (this.pele != null) {
            return this.pele.parteDoTempo(mx);
        }
        int tx0 = this.colX + 30;
        int tx1 = this.colX + this.colW - 30;
        return (float)Math.max(0.0, Math.min(1.0, (mx - (double)tx0) / (double)(tx1 - tx0)));
    }

    private int volFrac(double mx) {
        if (this.volX1 <= this.volX0) {
            return this.volume();
        }
        return (int)Math.round(Math.max(0.0, Math.min(1.0, (mx - (double)this.volX0) / (double)(this.volX1 - this.volX0))) * 100.0);
    }

    public boolean m_6050_(double mx, double my, double delta) {
        boolean overVol;
        boolean overPreview;
        if (this.pele != null) {
            return this.pele.mouseScrolled(mx = this.pele.mx(mx), my = this.pele.my(my), delta) || this.listShown() && this.list.mouseScrolled(mx, my, delta) || super.m_6050_(mx, my, delta);
        }
        if (this.listShown() && this.list.mouseScrolled(mx, my, delta)) {
            return true;
        }
        boolean bl = overPreview = (!this.mp3 || !mp3ListView) && mx >= (double)this.pvX && mx < (double)(this.pvX + this.pvW) && my >= (double)this.pvY && my < (double)(this.pvY + this.pvH);
        boolean bl2 = this.mp3 ? mx >= (double)(this.colX - 4) && mx < (double)(this.colX + this.colW + 4) && my >= (double)(this.volY - 4) && my < (double)(this.volY + 16) : (overVol = mx >= (double)(this.colX + this.colW - 90) && mx < (double)(this.colX + this.colW) && my >= (double)(this.infoY + 30));
        if (overPreview || overVol) {
            this.setVolume(this.volume() + (delta > 0.0 ? 5 : -5));
            return true;
        }
        CbScreen.Zone z = this.zoneAt(mx, my);
        if (z != null && z.id().equals("seekbar") && this.rt.durationMs() > 0L) {
            this.send(ControlAction.SKIP, delta > 0.0 ? 5000L : -5000L);
            return true;
        }
        return super.m_6050_(mx, my, delta);
    }

    public boolean m_7933_(int key, int scan, int mods) {
        if (this.renaming && this.nameField != null) {
            if (key == 256) {
                this.cancelRename();
            } else if (key == 257 || key == 335) {
                this.commitRename();
            } else {
                this.nameField.m_7933_(key, scan, mods);
            }
            return true;
        }
        boolean typing = this.field.m_93696_();
        if (this.pele != null) {
            if (typing && (key == 259 || key == 261 || key == 257)) {
                this.pele.digitou();
            }
            if (!typing && this.pele.tecla(key, mods)) {
                return true;
            }
        }
        if (key == 256) {
            if (this.modeMenu) {
                this.modeMenu = false;
                return true;
            }
            if (typing && !this.field.m_94155_().isEmpty()) {
                this.field.m_94144_("");
                this.onTyped("");
                return true;
            }
            if (typing) {
                this.field.m_93692_(false);
                this.m_7522_(null);
                return true;
            }
            this.m_7379_();
            return true;
        }
        if (typing) {
            if (key == 257 || key == 335) {
                this.submit(PlayerScreen.m_96638_() ? 2 : 1);
                return true;
            }
            return super.m_7933_(key, scan, mods);
        }
        if (PlayerScreen.m_96637_() && key == 86 && !this.fita()) {
            String clip = Minecraft.m_91087_().f_91068_.m_90876_().strip();
            this.m_7522_((GuiEventListener)this.field);
            this.field.m_93692_(true);
            if (!clip.isEmpty()) {
                this.field.m_94144_(clip);
                this.onTyped(clip);
                this.typedAt = 0L;
            }
            return true;
        }
        if (PlayerScreen.m_96637_() && (key == 70 || key == 76) || key == 47) {
            this.m_7522_((GuiEventListener)this.field);
            this.field.m_93692_(true);
            return true;
        }
        switch (key) {
            case 32: 
            case 75: {
                this.togglePlay();
                return true;
            }
            case 262: {
                this.send(PlayerScreen.m_96638_() ? ControlAction.NEXT : ControlAction.SKIP, 10000L);
                return true;
            }
            case 263: {
                if (PlayerScreen.m_96638_()) {
                    this.send(ControlAction.PREV, 0L);
                } else {
                    this.send(ControlAction.SKIP, -10000L);
                }
                return true;
            }
            case 265: {
                this.setVolume(this.volume() + 5);
                return true;
            }
            case 264: {
                this.setVolume(this.volume() - 5);
                return true;
            }
            case 258: {
                if (!this.listShown()) {
                    this.toggleMp3List();
                } else {
                    this.list.nextTab(PlayerScreen.m_96638_() ? -1 : 1);
                }
                return true;
            }
        }
        if (this.listShown() && this.list.keyPressed(key)) {
            return true;
        }
        return super.m_7933_(key, scan, mods);
    }

    public boolean m_5534_(char c, int mods) {
        if (this.pele != null && (this.renaming || !this.fita())) {
            this.pele.digitou();
        }
        if (this.renaming && this.nameField != null) {
            return this.nameField.m_5534_(c, mods);
        }
        if (!this.field.m_93696_() && !this.fita() && c > ' ' && c != '/') {
            this.m_7522_((GuiEventListener)this.field);
            this.field.m_93692_(true);
            this.field.m_94201_();
        }
        return super.m_5534_(c, mods);
    }
}

