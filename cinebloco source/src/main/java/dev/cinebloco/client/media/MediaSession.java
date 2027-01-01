/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  javax.annotation.Nullable
 *  net.minecraft.resources.ResourceLocation
 *  net.minecraftforge.fml.loading.FMLPaths
 */
package dev.cinebloco.client.media;

import dev.cinebloco.CineBloco;
import dev.cinebloco.client.files.ClientFiles;
import dev.cinebloco.client.media.ImageCache;
import dev.cinebloco.client.media.MediaDevice;
import dev.cinebloco.client.media.MediaProbe;
import dev.cinebloco.client.media.MediaUrls;
import dev.cinebloco.client.media.ScreenRuntime;
import dev.cinebloco.client.media.SourceRef;
import dev.cinebloco.client.media.SyncController;
import dev.cinebloco.client.media.VideoSession;
import dev.cinebloco.client.media.YtDlp;
import dev.cinebloco.client.vlc.VlcEngine;
import dev.cinebloco.client.vlc.VlcPlayer;
import dev.cinebloco.files.FileRef;
import dev.cinebloco.screen.MediaProgram;
import dev.cinebloco.security.UrlPolicy;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import javax.annotation.Nullable;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.fml.loading.FMLPaths;

final class MediaSession {
    private static final long HIDE_VIDEO_AFTER_MS = 5000L;
    private static final long PREFETCH_AFTER_MS = 2000L;
    private static final long WARM_WINDOW_MS = 480000L;
    private static final long WARM_MAX_AGE_MS = 1200000L;
    private static final long WARM_TIMEOUT_MS = 25000L;
    private static final long WARM_GRACE_MS = 10000L;
    private static final boolean DEBUG = Boolean.getBoolean("cinebloco.debugvlc");
    final String key;
    MediaProgram program = new MediaProgram();
    SourceRef.Reporter reporter = (serial, ms, image) -> {};
    @Nullable
    String filter;
    final List<MediaDevice> viewers = new ArrayList<MediaDevice>();
    boolean wantVideo;
    boolean anyVisible;
    boolean anyAudible;
    boolean anyInRange;
    double score;
    int maxHeight = 240;
    int idleTicks;
    private String url = "";
    private int serial = Integer.MIN_VALUE;
    private CompletableFuture<MediaUrls.Kind> probe;
    private CompletableFuture<YtDlp.Resolved> resolving;
    private boolean resolvedForVideo;
    private MediaUrls.Kind kind;
    private ImageCache.Entry image;
    VideoSession video;
    private ResourceLocation posterId;
    private int posterW;
    private int posterH;
    private boolean reported;
    private String title = "";
    private boolean live;
    private long playingSince;
    private long hiddenSince;
    private long itemSince;
    private boolean waiting;
    @Nullable
    private FileRef file;
    @Nullable
    private Path fileLocal;
    private float download = -1.0f;
    private int prefetchedSerial = Integer.MIN_VALUE;
    @Nullable
    private CompletableFuture<MediaUrls.Kind> prefetchProbe;
    private String prefetchUrl = "";
    @Nullable
    private ImageCache.Entry prefetchImage;
    @Nullable
    private Warm warm;
    @Nullable
    private CompletableFuture<YtDlp.Resolved> warmResolving;
    private String warmResolvingUrl = "";
    private boolean warmResolvedForVideo;
    private String warmFailedUrl = "";
    private long warmAllowedAt;
    private long switchAt;
    private long switchPlayingAt;
    private boolean switchWarm;
    private boolean seamless;
    private ScreenRuntime.Status status = ScreenRuntime.Status.LOADING;
    private boolean holding;
    private boolean avStarted;
    @Nullable
    private VideoSession avFor;
    private String message = "";
    private int retries;
    private long retryAt;
    private long releaseAt;

    MediaSession(String key) {
        this.key = key;
    }

    ScreenRuntime.Status status() {
        return this.status;
    }

    String message() {
        return this.message;
    }

    boolean isImage() {
        return this.kind == MediaUrls.Kind.IMAGE;
    }

    String title() {
        return this.title;
    }

    float downloadProgress() {
        return this.download;
    }

    boolean isLive() {
        return this.live || this.video != null && this.video.state() == 3 && !this.video.player.seekable();
    }

    long playerLengthMs() {
        return this.video != null ? this.video.player.lengthMs() : 0L;
    }

    String debug() {
        return this.key + " " + (this.kind == null ? "?" : this.kind.name()) + (String)(this.file != null ? " arquivo=" + this.file.shortHash() + (String)(this.fileLocal != null ? "" : " baixando " + Math.round(this.download * 100.0f) + "%") : "") + (String)(this.video != null ? " [" + this.video.debug() + (this.video.player.videoOff() ? " img=desligada" : "") + "]" : "") + (this.posterId != null ? " p\u00f4ster" : "") + (String)(this.image != null ? " img=" + this.image.status() : "") + " v\u00ea=" + this.viewers.size() + (this.prefetchedSerial == this.serial ? " pr\u00f3x=pr\u00e9-carregado" : "") + (String)(this.warm != null ? " pr\u00f3x=aquecido(" + this.warm.player().state() + ")" : "");
    }

    void beginTick() {
        this.viewers.clear();
        this.anyInRange = false;
        this.anyAudible = false;
        this.anyVisible = false;
        this.wantVideo = false;
        this.score = Double.NEGATIVE_INFINITY;
        this.maxHeight = 240;
    }

    void addViewer(MediaDevice d, SourceRef ref) {
        if (this.viewers.isEmpty()) {
            this.program = ref.program();
            this.reporter = ref.reporter();
            this.filter = ref.filter();
        }
        this.viewers.add(d);
        this.idleTicks = 0;
        boolean screen = d.hasScreen();
        if (screen && (d.visible() || d.audible())) {
            this.wantVideo = true;
        }
        this.anyVisible |= screen && d.visible();
        this.anyAudible |= d.audible();
        this.anyInRange |= d.inRange();
        this.score = Math.max(this.score, d.score() + (double)(this.video != null ? 150 : 0));
        if (screen) {
            this.maxHeight = Math.max(this.maxHeight, d.wantedHeight());
        }
    }

    boolean wantsPlayer() {
        if (!this.anyInRange || this.kind == MediaUrls.Kind.IMAGE) {
            return false;
        }
        if (this.status == ScreenRuntime.Status.BLOCKED || this.status == ScreenRuntime.Status.NO_VLC) {
            return false;
        }
        return this.wantVideo || this.anyAudible;
    }

    void preResolve() {
        if (this.video != null || this.resolving != null || this.kind == MediaUrls.Kind.IMAGE) {
            return;
        }
        String u = this.program.currentUrl();
        if (u.isEmpty() || !u.equals(this.url) || !YtDlp.needsResolver(u) || MediaUrls.isPlaylist(u)) {
            return;
        }
        this.resolving = YtDlp.resolve(u, this.maxHeight, !this.wantVideo);
        this.resolvedForVideo = this.wantVideo;
    }

    boolean needsResolver() {
        String u = this.program.currentUrl();
        return !u.isEmpty() && YtDlp.needsResolver(u);
    }

    void tick(long serverNow, boolean videoAllowed, boolean warmAllowed) {
        boolean resolver;
        String u = this.program.currentUrl();
        if (!u.equals(this.url) || this.program.serial() != this.serial) {
            boolean hadItem = this.serial != Integer.MIN_VALUE && !this.url.isEmpty();
            Warm w = this.takeWarm(u);
            this.dropAll(w != null);
            this.url = u;
            this.serial = this.program.serial();
            this.kind = null;
            this.probe = null;
            this.resolving = null;
            this.reported = false;
            this.title = this.program.currentTitle();
            this.live = false;
            this.playingSince = 0L;
            this.itemSince = System.currentTimeMillis();
            this.retries = 0;
            this.retryAt = 0L;
            this.message = "";
            this.status = ScreenRuntime.Status.LOADING;
            this.seamless = false;
            this.switchAt = hadItem ? this.itemSince : 0L;
            this.switchPlayingAt = 0L;
            this.switchWarm = w != null;
            this.file = FileRef.parse(u);
            this.fileLocal = null;
            this.download = -1.0f;
            UrlPolicy.Check c = UrlPolicy.checkSyntax(u);
            if (c.status() != UrlPolicy.Status.OK) {
                if (w != null) {
                    w.player().release(null);
                }
                this.status = ScreenRuntime.Status.BLOCKED;
                this.message = c.status().key;
                return;
            }
            if (w != null) {
                this.kind = MediaUrls.Kind.VIDEO;
                if (!w.title().isEmpty()) {
                    this.title = w.title();
                }
                this.video = VideoSession.adopt(w.player(), w.direct());
                this.seamless = true;
                if (DEBUG) {
                    CineBloco.LOG.info("[CineBloco/troca] pr\u00f3ximo j\u00e1 estava aberto (h\u00e1 {} s): soltando o pause | {}", (Object)((this.itemSince - w.openedAt()) / 1000L), (Object)(this.title.isEmpty() ? this.url : this.title));
                }
            }
        }
        if (this.status == ScreenRuntime.Status.BLOCKED) {
            this.dropWarm();
            return;
        }
        if (!this.anyInRange) {
            this.dropAll(false);
            this.dropWarm();
            this.switchAt = 0L;
            this.status = ScreenRuntime.Status.STANDBY;
            return;
        }
        if (this.file != null) {
            ClientFiles.State fs = ClientFiles.ensure(this.file);
            if (this.fileLocal == null) {
                switch (fs.phase()) {
                    case READY: {
                        this.fileLocal = fs.path();
                        this.download = -1.0f;
                        break;
                    }
                    case DOWNLOADING: {
                        this.download = fs.progress();
                        this.status = ScreenRuntime.Status.LOADING;
                        return;
                    }
                    case FAILED: {
                        this.download = -1.0f;
                        this.status = ScreenRuntime.Status.ERROR;
                        this.message = fs.error();
                        return;
                    }
                }
            }
        }
        if (this.kind == null) {
            if (this.probe == null) {
                this.probe = MediaProbe.classify(this.url);
            }
            if (!this.probe.isDone()) {
                this.status = ScreenRuntime.Status.LOADING;
                return;
            }
            this.kind = this.probe.isCompletedExceptionally() ? MediaUrls.Kind.VIDEO : this.probe.join();
        }
        long now = System.currentTimeMillis();
        if (this.kind == MediaUrls.Kind.IMAGE) {
            this.report(0L, true);
            if (this.image == null) {
                this.image = ImageCache.acquire(this.url);
            }
            switch (this.image.status()) {
                case READY: {
                    this.status = ScreenRuntime.Status.PLAYING;
                    if (this.playingSince != 0L) break;
                    this.playingSince = now;
                    break;
                }
                case LOADING: {
                    this.status = ScreenRuntime.Status.LOADING;
                    break;
                }
                case ERROR: {
                    this.status = ScreenRuntime.Status.ERROR;
                    this.message = this.image.error();
                }
            }
            this.prefetchNext(now);
            return;
        }
        if (!videoAllowed) {
            this.waiting = true;
            this.dropWarm();
            this.switchAt = 0L;
            if (this.video != null) {
                this.video.tick(this.program, serverNow);
                if (this.releaseAt == 0L) {
                    this.releaseAt = now + 4000L;
                } else if (now >= this.releaseAt) {
                    this.releaseVideo(true);
                }
            }
            if (this.video == null && this.status != ScreenRuntime.Status.ERROR) {
                this.status = ScreenRuntime.Status.STANDBY;
            }
            return;
        }
        this.releaseAt = 0L;
        if (this.waiting) {
            this.waiting = false;
            if (this.video == null) {
                this.itemSince = now;
            }
        }
        if ((resolver = YtDlp.needsResolver(this.url)) && MediaUrls.isPlaylist(this.url)) {
            this.status = ScreenRuntime.Status.ERROR;
            this.message = "isto \u00e9 um link de playlist: cole de novo na tela para importar os v\u00eddeos";
            return;
        }
        if (resolver && this.video == null && now >= this.retryAt && (this.resolving == null || this.resolvedForVideo != this.wantVideo)) {
            this.resolving = YtDlp.resolve(this.url, this.maxHeight, !this.wantVideo);
            this.resolvedForVideo = this.wantVideo;
        }
        switch (VlcEngine.state()) {
            case NOT_STARTED: 
            case STARTING: {
                VlcEngine.startAsync(FMLPaths.GAMEDIR.get());
                this.status = ScreenRuntime.Status.LOADING;
                return;
            }
            case FAILED: {
                this.status = ScreenRuntime.Status.NO_VLC;
                this.message = VlcEngine.failure();
                return;
            }
        }
        if (this.video != null && this.wantVideo && !this.video.video) {
            this.releaseVideo(false);
            this.resolving = null;
            return;
        }
        if (this.video == null) {
            if (now < this.retryAt) {
                this.status = ScreenRuntime.Status.ERROR;
                return;
            }
            String direct = this.fileLocal != null ? ClientFiles.mrl(this.fileLocal) : MediaUrls.rewrite(this.url);
            String slave = null;
            if (resolver) {
                if (this.resolving == null || !this.resolving.isDone()) {
                    this.status = ScreenRuntime.Status.LOADING;
                    return;
                }
                try {
                    YtDlp.Resolved r = this.resolving.join();
                    direct = r.video();
                    slave = r.audio();
                    this.live = r.live();
                    if (!r.title().isEmpty()) {
                        this.title = r.title();
                    }
                }
                catch (Exception ex) {
                    Throwable root = ex.getCause() != null ? ex.getCause() : ex;
                    this.message = root.getMessage() == null ? root.toString() : root.getMessage();
                    this.resolving = null;
                    YtDlp.invalidate(this.url);
                    this.scheduleRetry(now);
                    return;
                }
            }
            long start = this.program.clock().positionAt(serverNow, this.program.durationMs(), this.program.loopsCurrent());
            if (this.program.clock().playing() && !this.live) {
                long lead = SyncController.openLead(SyncController.slow(direct));
                long dur = this.program.durationMs();
                start = dur > 0L ? Math.min(start + lead, Math.max(start, dur - 3000L)) : start + lead;
            }
            this.video = new VideoSession(direct, slave, start, this.wantVideo, this.maxHeight, this.program.loopsCurrent(), this.wantVideo ? this.filter : null);
            this.status = ScreenRuntime.Status.LOADING;
        }
        this.video.tick(this.program, serverNow);
        if (this.video.failed) {
            this.message = this.video.failure;
            this.releaseVideo(false);
            this.resolving = null;
            YtDlp.invalidate(this.url);
            this.scheduleRetry(now);
            return;
        }
        if (this.video.restartRequested) {
            this.releaseVideo(true);
            return;
        }
        long len = this.video.player.lengthMs();
        if (len > 0L && this.video.player.seekable()) {
            this.report(len, false);
        }
        if (this.video.video) {
            if (this.anyVisible) {
                this.hiddenSince = 0L;
                this.video.player.requestVideo(true);
            } else {
                if (this.hiddenSince == 0L) {
                    this.hiddenSince = now;
                }
                if (now - this.hiddenSince > 5000L) {
                    this.video.player.requestVideo(false);
                }
            }
        }
        int st = this.video.state();
        this.status = switch (st) {
            case 3 -> ScreenRuntime.Status.PLAYING;
            case 4, 6 -> ScreenRuntime.Status.PAUSED;
            default -> ScreenRuntime.Status.LOADING;
        };
        this.holding = this.holdPicture();
        if (this.holding) {
            this.status = ScreenRuntime.Status.LOADING;
        }
        if (this.seamless) {
            boolean shown;
            boolean bl = shown = st == 3 && !this.holding && (!this.video.video || this.video.hasFrame());
            if (shown || !this.program.clock().playing() || now - this.itemSince > 1500L) {
                this.seamless = false;
            } else {
                this.status = ScreenRuntime.Status.PLAYING;
            }
        }
        this.logSwitch(now, st);
        if (st == 3) {
            this.retries = 0;
            if (this.playingSince == 0L) {
                this.playingSince = now;
                if (DEBUG) {
                    Object[] objectArray = new Object[3];
                    objectArray[0] = now - this.itemSince;
                    Object object = objectArray[1] = this.title.isEmpty() ? this.url : this.title;
                    objectArray[2] = this.video.warm ? "(aquecido)" : (resolver ? "(yt-dlp)" : "");
                    CineBloco.LOG.info("[CineBloco] tocando em {} ms: {} {}", objectArray);
                }
            }
            if (this.video.hasFrame() && !this.holding) {
                this.freePoster();
            }
            this.prefetchNext(now);
        }
        this.warmNext(now, serverNow, warmAllowed);
    }

    private void logSwitch(long now, int st) {
        boolean shown;
        if (this.switchAt == 0L || this.video == null) {
            return;
        }
        if (st == 3 && this.switchPlayingAt == 0L) {
            this.switchPlayingAt = now;
        }
        boolean listening = false;
        boolean sounding = false;
        for (MediaDevice d : this.viewers) {
            if (!d.audible() || d.muted() || !d.sink.wantsAudio()) continue;
            listening = true;
            sounding |= d.sink.soundStartedFor(this.video) && this.video.fade() > 0.3f;
        }
        boolean bl = shown = !this.video.video || !this.anyVisible || this.video.hasFrame() && !this.holding;
        if (st != 3 || !shown || listening && !sounding) {
            if (now - this.switchAt > 15000L) {
                this.switchAt = 0L;
            }
            return;
        }
        if (DEBUG) {
            CineBloco.LOG.info("[CineBloco/troca] {} em {} ms ({}; o VLC tocando em {} ms): {}", new Object[]{listening ? "som saindo" : "imagem na tela", now - this.switchAt, this.switchWarm ? "pr\u00f3ximo aquecido" : "abrindo do zero", this.switchPlayingAt - this.switchAt, this.title.isEmpty() ? this.url : this.title});
        }
        this.switchAt = 0L;
    }

    private void warmNext(long now, long serverNow, boolean allowed) {
        long dur;
        String next;
        if (allowed) {
            this.warmAllowedAt = now;
        } else if (this.warm != null && now - this.warmAllowedAt < 10000L) {
            allowed = true;
        }
        String string = next = this.program.upNext() >= 0 ? this.program.urlAt(this.program.upNext()) : "";
        if (!next.equals(this.warmFailedUrl)) {
            this.warmFailedUrl = "";
        }
        boolean near = (dur = this.program.durationMs()) <= 0L || dur - this.program.position(serverNow) <= 480000L;
        boolean want = allowed && this.playingSince != 0L && now - this.playingSince >= 2000L && near && !next.isEmpty() && !next.equals(this.url) && this.warmFailedUrl.isEmpty() && VlcEngine.ready();
        Warm w = this.warm;
        if (w != null) {
            boolean broken;
            boolean stale = !want || !w.url().equals(next) || this.wantVideo && !w.video() || now - w.openedAt() > 1200000L;
            int st = w.player().state();
            boolean bl = broken = st == 7 || st != 4 && now - w.openedAt() > 25000L;
            if (broken) {
                this.warmFailedUrl = w.url();
            }
            if (stale || broken) {
                this.dropWarm();
            } else {
                w.player().tick();
            }
            return;
        }
        if (!want) {
            this.warmResolving = null;
            return;
        }
        if (UrlPolicy.checkSyntax(next).status() != UrlPolicy.Status.OK || MediaUrls.isPlaylist(next)) {
            this.warmFailedUrl = next;
            return;
        }
        MediaUrls.Kind k = MediaUrls.guess(next);
        if (k == null) {
            CompletableFuture<MediaUrls.Kind> pr = MediaProbe.classify(next);
            if (!pr.isDone()) {
                return;
            }
            MediaUrls.Kind kind = k = pr.isCompletedExceptionally() ? MediaUrls.Kind.VIDEO : pr.join();
        }
        if (k == MediaUrls.Kind.IMAGE) {
            return;
        }
        String direct = MediaUrls.rewrite(next);
        String slave = null;
        String t = "";
        FileRef nextFile = FileRef.parse(next);
        if (nextFile != null) {
            Path lp = ClientFiles.local(nextFile);
            if (lp == null) {
                ClientFiles.prefetch(nextFile);
                return;
            }
            direct = ClientFiles.mrl(lp);
        }
        if (YtDlp.needsResolver(next)) {
            if (this.warmResolving == null || !this.warmResolvingUrl.equals(next) || this.warmResolvedForVideo != this.wantVideo) {
                this.warmResolving = YtDlp.resolve(next, this.maxHeight, !this.wantVideo);
                this.warmResolvingUrl = next;
                this.warmResolvedForVideo = this.wantVideo;
            }
            if (!this.warmResolving.isDone()) {
                return;
            }
            try {
                YtDlp.Resolved r = this.warmResolving.join();
                if (r.live()) {
                    this.warmFailedUrl = next;
                    return;
                }
                direct = r.video();
                slave = r.audio();
                t = r.title();
            }
            catch (Exception ex) {
                this.warmFailedUrl = next;
                this.warmResolving = null;
                return;
            }
        }
        this.warm = new Warm(next, direct, VlcPlayer.openPaused(direct, slave, this.wantVideo, this.maxHeight, this.wantVideo ? this.filter : null), this.wantVideo, t == null ? "" : t, now);
        if (DEBUG) {
            CineBloco.LOG.info("[CineBloco/troca] abrindo o pr\u00f3ximo pausado no come\u00e7o: {}", (Object)next);
        }
    }

    @Nullable
    private Warm takeWarm(String u) {
        boolean ok;
        Warm w = this.warm;
        this.warm = null;
        this.warmResolving = null;
        if (w == null) {
            return null;
        }
        boolean bl = ok = w.url().equals(u) && !this.program.loopsCurrent() && (w.video() || !this.wantVideo) && !w.player().released() && w.player().state() == 4;
        if (ok) {
            return w;
        }
        w.player().release(null);
        return null;
    }

    private void dropWarm() {
        if (this.warm != null) {
            this.warm.player().release(null);
            this.warm = null;
        }
        this.warmResolving = null;
    }

    private boolean holdPicture() {
        long maxWait;
        VideoSession v = this.video;
        if (v == null || !v.video) {
            return false;
        }
        if (this.avFor != v) {
            this.avFor = v;
            this.avStarted = false;
        }
        if (this.avStarted) {
            return false;
        }
        if (!v.startupDone()) {
            return true;
        }
        long first = v.player.firstFrameAt();
        if (first == 0L) {
            return false;
        }
        boolean listening = false;
        for (MediaDevice d : this.viewers) {
            if (!d.audible() || d.muted() || !d.sink.wantsAudio()) continue;
            listening = true;
            if (!d.sink.soundStartedFor(v)) continue;
            this.avStarted = true;
            this.logStart(first, "som saindo");
            return false;
        }
        long l = maxWait = v.player.hasAudioSlave() ? 4000L : 1500L;
        if (!listening || System.currentTimeMillis() - first > maxWait) {
            this.avStarted = true;
            this.logStart(first, listening ? "cansou de esperar o som" : "ningu\u00e9m ouvindo");
            return false;
        }
        return true;
    }

    private void logStart(long firstFrame, String why) {
        if (Boolean.getBoolean("cinebloco.debugvlc")) {
            CineBloco.LOG.info("[CineBloco/av] imagem liberada {} ms depois do 1\u00ba quadro ({}): {}", new Object[]{System.currentTimeMillis() - firstFrame, why, this.title.isEmpty() ? this.url : this.title});
        }
    }

    private void prefetchNext(long now) {
        if (this.playingSince == 0L || now - this.playingSince < 2000L) {
            return;
        }
        String next = this.program.urlAt(this.program.upNext());
        if (this.prefetchedSerial != this.serial) {
            this.prefetchedSerial = this.serial;
            if (next.isEmpty() || next.equals(this.url) || UrlPolicy.checkSyntax(next).status() != UrlPolicy.Status.OK) {
                return;
            }
            FileRef nextFile = FileRef.parse(next);
            if (nextFile != null) {
                ClientFiles.prefetch(nextFile);
                return;
            }
            if (YtDlp.needsResolver(next)) {
                if (!MediaUrls.isPlaylist(next)) {
                    YtDlp.resolve(next, this.maxHeight, !this.wantVideo);
                }
            } else if (!next.equals(this.prefetchUrl)) {
                this.releasePrefetchImage();
                this.prefetchUrl = next;
                this.prefetchProbe = MediaProbe.classify(next);
            }
        }
        if (this.prefetchProbe != null && this.prefetchProbe.isDone() && this.prefetchImage == null && next.equals(this.prefetchUrl)) {
            if (!this.prefetchProbe.isCompletedExceptionally() && this.prefetchProbe.join() == MediaUrls.Kind.IMAGE) {
                this.prefetchImage = ImageCache.acquire(this.prefetchUrl);
            }
            this.prefetchProbe = null;
        }
    }

    private void releasePrefetchImage() {
        if (this.prefetchImage != null) {
            ImageCache.release(this.prefetchImage);
            this.prefetchImage = null;
        }
        this.prefetchProbe = null;
        this.prefetchUrl = "";
    }

    private void report(long durationMs, boolean isImage) {
        if (this.reported) {
            return;
        }
        this.reported = true;
        this.reporter.report(this.serial, durationMs, isImage);
    }

    private void scheduleRetry(long now) {
        ++this.retries;
        this.retryAt = now + (switch (Math.min(this.retries, 4)) {
            case 1 -> 5000L;
            case 2 -> 15000L;
            case 3 -> 45000L;
            default -> 120000L;
        });
        this.status = ScreenRuntime.Status.ERROR;
    }

    @Nullable
    ScreenRuntime.Content content() {
        ResourceLocation id;
        if (this.video != null) {
            this.video.upload();
            if (!this.holding && this.video.hasFrame() && this.video.textureId != null && this.video.texture != null) {
                return new ScreenRuntime.Content(this.video.textureId, this.video.texture.width(), this.video.texture.height());
            }
        }
        if (this.image != null && this.image.status() == ImageCache.Status.READY && (id = this.image.texture()) != null) {
            return new ScreenRuntime.Content(id, this.image.width(), this.image.height());
        }
        if (this.posterId != null) {
            return new ScreenRuntime.Content(this.posterId, this.posterW, this.posterH);
        }
        return null;
    }

    private void releaseVideo(boolean keepPoster) {
        if (this.video == null) {
            return;
        }
        VideoSession v = this.video;
        this.video = null;
        this.hiddenSince = 0L;
        if (keepPoster && v.hasFrame() && v.textureId != null && v.texture != null) {
            this.freePoster();
            this.posterId = v.textureId;
            this.posterW = v.texture.width();
            this.posterH = v.texture.height();
            v.release(true);
        } else {
            v.release(false);
        }
    }

    private void freePoster() {
        if (this.posterId != null) {
            VideoSession.freeTexture(this.posterId);
            this.posterId = null;
        }
    }

    private void dropAll(boolean keepPoster) {
        this.releaseVideo(keepPoster);
        if (this.image != null) {
            ImageCache.release(this.image);
            this.image = null;
        }
        if (!keepPoster) {
            this.freePoster();
        }
        this.releaseAt = 0L;
        if (this.prefetchImage != null && !this.prefetchUrl.equals(this.program.currentUrl())) {
            this.releasePrefetchImage();
        }
    }

    void dispose() {
        this.dropAll(false);
        this.dropWarm();
        this.releasePrefetchImage();
        this.kind = null;
        this.probe = null;
        this.resolving = null;
        this.url = "";
        this.serial = Integer.MIN_VALUE;
    }

    private record Warm(String url, String direct, VlcPlayer player, boolean video, String title, long openedAt) {
    }
}

