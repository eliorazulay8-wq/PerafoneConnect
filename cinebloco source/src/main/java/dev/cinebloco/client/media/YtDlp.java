/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.google.gson.JsonElement
 *  com.google.gson.JsonObject
 *  com.google.gson.JsonParser
 *  com.sun.jna.Platform
 *  javax.annotation.Nullable
 *  net.minecraftforge.fml.loading.FMLPaths
 */
package dev.cinebloco.client.media;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.sun.jna.Platform;
import dev.cinebloco.CineBloco;
import dev.cinebloco.client.FileUtil;
import dev.cinebloco.client.media.PaginaDoVideo;
import dev.cinebloco.client.media.SafeHttp;
import dev.cinebloco.client.media.TrackMatcher;
import dev.cinebloco.config.CBConfig;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.lang.invoke.CallSite;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.nio.file.FileVisitOption;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.OpenOption;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.nio.file.attribute.FileAttribute;
import java.nio.file.attribute.FileTime;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.time.Duration;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HexFormat;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CompletionException;
import java.util.concurrent.CompletionStage;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.Executor;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;
import java.util.stream.Stream;
import java.util.zip.ZipEntry;
import java.util.zip.ZipInputStream;
import javax.annotation.Nullable;
import net.minecraftforge.fml.loading.FMLPaths;

public final class YtDlp {
    private static final Set<String> HOSTS = Set.of("youtube.com", "youtu.be", "twitch.tv", "kick.com", "vimeo.com", "soundcloud.com", "dailymotion.com", "twitter.com", "x.com", "tiktok.com", "instagram.com", "reddit.com", "streamable.com", "bilibili.com", "facebook.com", "fb.watch", "rumble.com", "odysee.com", "bandcamp.com", "mixcloud.com");
    private static final long CACHE_MS = 10800000L;
    private static final long UPDATE_EVERY_MS = 86400000L;
    private static final long UPDATE_SOON_MIN_MS = 21600000L;
    private static final int RESOLVE_TIMEOUT_S = 30;
    private static final int PLAYLIST_TIMEOUT_S = 45;
    private static final String RELEASES = "https://github.com/yt-dlp/yt-dlp/releases/latest/download/";
    private static final String POINTER = "yt-dlp-atual.txt";
    static final String AV_DELETED = "antiv\u00edrus apagou o yt-dlp: libere a pasta cinebloco";
    static final String AV_DELETED_PART = "antiv\u00edrus apagou parte do yt-dlp: libere a pasta cinebloco";
    static final String AV_BLOCKED = "antiv\u00edrus bloqueou o yt-dlp: libere a pasta cinebloco";
    private static final Map<String, Entry> CACHE = new ConcurrentHashMap<String, Entry>();
    private static final Map<String, String> TITLES = new ConcurrentHashMap<String, String>();
    private static final Map<String, String> SEARCHES = new ConcurrentHashMap<String, String>();
    private static volatile CompletableFuture<Path> binary;
    @Nullable
    private static volatile Path installed;
    private static volatile boolean warmed;
    private static volatile boolean updating;
    private static volatile boolean reinstalled;
    private static volatile long lastUpdateCheck;
    private static final ExecutorService RUNNER;
    private static final ExecutorService DRAIN;
    private static volatile long blockedUntil;

    private YtDlp() {
    }

    public static boolean needsResolver(String url) {
        try {
            String host = URI.create(url).getHost();
            if (host == null) {
                return false;
            }
            host = host.toLowerCase(Locale.ROOT);
            for (String h : HOSTS) {
                if (!host.equals(h) && !host.endsWith("." + h)) continue;
                return true;
            }
        }
        catch (Exception exception) {
            // empty catch block
        }
        return false;
    }

    public static CompletableFuture<Resolved> resolve(String url, int maxHeight, boolean audioOnly) {
        String key = url + "|" + maxHeight + "|" + audioOnly;
        Entry e = CACHE.get(key);
        long now = System.currentTimeMillis();
        if (e != null && !e.future.isCompletedExceptionally() && now - e.createdAt < 10800000L) {
            return e.future;
        }
        if (CACHE.size() > 256) {
            CACHE.values().removeIf(x -> now - x.createdAt >= 10800000L || x.future.isCompletedExceptionally());
        }
        CompletionStage f = YtDlp.binary().thenApplyAsync(bin -> YtDlp.isSearch(url) ? YtDlp.runSearch(bin, url, maxHeight, audioOnly) : YtDlp.run(bin, url, maxHeight, audioOnly), (Executor)RUNNER);
        CACHE.put(key, new Entry((CompletableFuture<Resolved>)f, now));
        return f;
    }

    public static boolean isSearch(String url) {
        try {
            URI u = URI.create(url);
            String host = u.getHost() == null ? "" : u.getHost().toLowerCase(Locale.ROOT);
            return host.equals("music.youtube.com") && "/search".equals(u.getPath()) && u.getRawQuery() != null && u.getRawQuery().contains("q=");
        }
        catch (Exception e) {
            return false;
        }
    }

    public static String youtubeId(String url) {
        if (url == null) {
            return "";
        }
        try {
            String path;
            URI u = URI.create(url);
            String host = u.getHost() == null ? "" : u.getHost().toLowerCase(Locale.ROOT);
            String string = path = u.getPath() == null ? "" : u.getPath();
            if (host.equals("youtu.be")) {
                return path.length() > 1 ? path.substring(1) : "";
            }
            if (!host.equals("youtube.com") && !host.endsWith(".youtube.com")) {
                return "";
            }
            if (path.startsWith("/shorts/") || path.startsWith("/live/")) {
                return path.substring(path.indexOf(47, 1) + 1);
            }
            String q = u.getRawQuery() == null ? "" : u.getRawQuery();
            for (String part : q.split("&")) {
                if (!part.startsWith("v=")) continue;
                return part.substring(2);
            }
        }
        catch (Exception exception) {
            // empty catch block
        }
        return "";
    }

    public static String knownVideoId(String url) {
        String id = YtDlp.youtubeId(url);
        if (!id.isEmpty()) {
            return id;
        }
        String picked = url == null ? null : SEARCHES.get(url);
        return picked == null ? "" : YtDlp.youtubeId(picked);
    }

    public static String knownThumb(String url) {
        String id = YtDlp.youtubeId(url);
        if (id.isEmpty()) {
            String picked = url == null ? null : SEARCHES.get(url);
            id = picked == null ? "" : YtDlp.youtubeId(picked);
        }
        return id.isEmpty() ? "" : "https://i.ytimg.com/vi/" + id + "/mqdefault.jpg";
    }

    public static CompletableFuture<Meta> metadata(String url) {
        return YtDlp.binary().thenApplyAsync(bin -> YtDlp.runMeta(bin, url), (Executor)RUNNER);
    }

    public static String knownTitle(String url) {
        return url == null ? "" : TITLES.getOrDefault(url, "");
    }

    static void rememberTitle(String url, String title) {
        if (url != null && title != null && !title.isBlank() && TITLES.size() < 4096) {
            TITLES.put(url, title.strip());
        }
    }

    public static void invalidate(String url) {
        CACHE.keySet().removeIf(k -> k.startsWith(url + "|"));
    }

    public static CompletableFuture<List<SearchHit>> search(String query, int max) {
        String q = query.replaceAll("[\r\n]+", " ").strip();
        return YtDlp.binary().thenApplyAsync(bin -> {
            Exec r = YtDlp.exec(List.of(bin.toString(), "--flat-playlist", "--no-warnings", "--no-progress", "--no-config", "--socket-timeout", "15", "--print", "%(.{url,title,duration,channel,live_status})j", "--", "ytsearch" + Math.max(1, Math.min(30, max)) + ":" + q), 30);
            ArrayList<SearchHit> out = new ArrayList<SearchHit>();
            for (JsonObject o : YtDlp.jsonLines(r.out)) {
                String u = YtDlp.str(o, "url");
                String t = YtDlp.str(o, "title");
                if (!u.contains("/watch?v=") && !u.contains("/shorts/")) continue;
                YtDlp.rememberTitle(u, t);
                out.add(new SearchHit(u, t, (long)(YtDlp.num(o, "duration") * 1000.0), YtDlp.str(o, "channel")));
            }
            if (out.isEmpty() && !r.err.isBlank()) {
                throw new IllegalStateException(YtDlp.friendlyError(r.err));
            }
            return out;
        }, (Executor)RUNNER);
    }

    public static CompletableFuture<List<SearchHit>> searchPage(String query, @Nullable String sp, int max, String lang, String region) {
        String q = query.replaceAll("[\r\n]+", " ").strip();
        String url = "https://www.youtube.com/results?search_query=" + URLEncoder.encode(q, StandardCharsets.UTF_8) + (String)(sp == null || sp.isEmpty() ? "" : "&sp=" + sp) + (String)(region.isEmpty() ? "" : "&gl=" + region);
        return YtDlp.binary().thenApplyAsync(bin -> {
            ArrayList<CallSite> cmd = new ArrayList<CallSite>(List.of(bin.toString(), "--flat-playlist", "--no-warnings", "--no-progress", "--no-config", "--socket-timeout", "15", "-I", "1:" + Math.max(1, Math.min(40, max))));
            if (!lang.isEmpty()) {
                cmd.addAll(List.of("--extractor-args", "youtube:lang=" + lang));
            }
            cmd.addAll(List.of("--print", "%(.{url,title,duration,channel,live_status})j", "--", url));
            Exec r = YtDlp.exec(cmd, 30);
            ArrayList<SearchHit> out = new ArrayList<SearchHit>();
            for (JsonObject o : YtDlp.jsonLines(r.out)) {
                String u = YtDlp.str(o, "url");
                String t = YtDlp.str(o, "title");
                String live = YtDlp.str(o, "live_status");
                if (!u.contains("/watch?v=") || t.isBlank() || live.equals("is_live") || live.equals("is_upcoming")) continue;
                YtDlp.rememberTitle(u, t);
                out.add(new SearchHit(u, t, (long)(YtDlp.num(o, "duration") * 1000.0), YtDlp.str(o, "channel")));
            }
            if (out.isEmpty() && !r.err.isBlank()) {
                throw new IllegalStateException(YtDlp.friendlyError(r.err));
            }
            return out;
        }, (Executor)RUNNER);
    }

    public static CompletableFuture<List<SearchHit>> related(String videoId, int max) {
        String url = "https://www.youtube.com/watch?v=" + videoId + "&list=RD" + videoId;
        return YtDlp.binary().thenApplyAsync(bin -> {
            Exec r = YtDlp.exec(List.of(bin.toString(), "--flat-playlist", "--no-warnings", "--no-progress", "--no-config", "--socket-timeout", "15", "-I", "1:" + Math.max(1, Math.min(50, max)), "--print", "%(.{url,title,duration,channel,uploader})j", "--", url), 45);
            ArrayList<SearchHit> out = new ArrayList<SearchHit>();
            for (JsonObject o : YtDlp.jsonLines(r.out)) {
                String u = YtDlp.str(o, "url");
                String t = YtDlp.str(o, "title");
                if (!u.contains("/watch?v=") || t.isBlank()) continue;
                YtDlp.rememberTitle(u, t);
                String ch = YtDlp.str(o, "channel");
                out.add(new SearchHit(u, t, (long)(YtDlp.num(o, "duration") * 1000.0), ch.isBlank() ? YtDlp.str(o, "uploader") : ch));
            }
            if (out.isEmpty() && !r.err.isBlank()) {
                throw new IllegalStateException(YtDlp.friendlyError(r.err));
            }
            return out;
        }, (Executor)RUNNER);
    }

    public static CompletableFuture<List<SearchHit>> aSeguir(String videoId, int max, String lang, String region) {
        return ((CompletableFuture)CompletableFuture.supplyAsync(() -> {
            try {
                return PaginaDoVideo.ler(videoId, lang, region);
            }
            catch (IOException e) {
                throw new UncheckedIOException(e);
            }
        }, SafeHttp.IO).handle((pg, erro) -> {
            if (erro != null) {
                CineBloco.LOG.debug("[CineBloco] a p\u00e1gina do v\u00eddeo {} n\u00e3o veio: {}", (Object)videoId, (Object)erro.toString());
            }
            return pg;
        })).thenCompose(pg -> {
            if (pg != null && !pg.musica() && !pg.videos().isEmpty()) {
                return CompletableFuture.completedFuture(YtDlp.primeiros(pg, max));
            }
            return YtDlp.related(videoId, max).handle((mix, erro) -> {
                if (mix != null && !mix.isEmpty()) {
                    return mix;
                }
                if (pg != null && !pg.videos().isEmpty()) {
                    return YtDlp.primeiros(pg, max);
                }
                if (erro != null) {
                    CompletionException ce;
                    throw erro instanceof CompletionException ? (ce = (CompletionException)erro) : new CompletionException((Throwable)erro);
                }
                return List.of();
            });
        });
    }

    private static List<SearchHit> primeiros(PaginaDoVideo.Lida pg, int max) {
        List<SearchHit> l = pg.videos().size() > max ? pg.videos().subList(0, max) : pg.videos();
        for (SearchHit h : l) {
            YtDlp.rememberTitle(h.url(), h.title());
        }
        return List.copyOf(l);
    }

    public static CompletableFuture<List<PlaylistEntry>> expandPlaylist(String url, int max) {
        return YtDlp.binary().thenApplyAsync(bin -> YtDlp.runPlaylist(bin, url, max), (Executor)RUNNER);
    }

    public static void warmUp() {
        if (warmed) {
            return;
        }
        warmed = true;
        if (CBConfig.safe(CBConfig.YTDLP_PATH, "").isBlank() && !CBConfig.safe(CBConfig.YTDLP_AUTO_DOWNLOAD, true).booleanValue() && !Files.exists(YtDlp.baseDir().resolve(POINTER), new LinkOption[0]) && !Files.exists(YtDlp.baseDir().resolve(YtDlp.singleAsset()), new LinkOption[0])) {
            return;
        }
        YtDlp.binary().thenAcceptAsync(bin -> {
            try {
                Exec r = YtDlp.exec(List.of(bin.toString(), "--version", "--no-config"), 20);
                CineBloco.LOG.info("[CineBloco] yt-dlp {} pronto ({})", (Object)r.out.strip(), (Object)bin.getParent().getFileName());
            }
            catch (Exception ex) {
                CineBloco.LOG.warn("[CineBloco] yt-dlp n\u00e3o respondeu no aquecimento: {}", (Object)ex.getMessage());
            }
        }, (Executor)SafeHttp.IO);
    }

    private static Resolved run(Path bin, String url, int maxHeight, boolean audioOnly) {
        String format = audioOnly ? "ba/b" : "bv*[height<=" + maxHeight + "][vcodec^=avc1]+ba[acodec^=mp4a]/bv*[height<=" + maxHeight + "]+ba/b[height<=" + maxHeight + "]/b";
        List<String> cmd = List.of(bin.toString(), "--no-playlist", "--no-warnings", "--no-progress", "--no-config", "--socket-timeout", "15", "-f", format, "--print", "%(.{title,duration,is_live})j", "--print", "urls", "--", url);
        Exec r = YtDlp.exec(cmd, 30);
        ArrayList<String> urls = new ArrayList<String>();
        String title = "";
        long durationMs = 0L;
        boolean live = false;
        for (String line : r.out.split("\\R")) {
            JsonObject o;
            String l = line.strip();
            if (l.startsWith("http://") || l.startsWith("https://")) {
                urls.add(l);
                continue;
            }
            if (!l.startsWith("{") || (o = YtDlp.parse(l)) == null) continue;
            title = YtDlp.str(o, "title");
            durationMs = (long)(YtDlp.num(o, "duration") * 1000.0);
            live = o.has("is_live") && o.get("is_live").isJsonPrimitive() && o.get("is_live").getAsBoolean();
        }
        if (urls.isEmpty()) {
            throw new IllegalStateException(YtDlp.friendlyError(r.err));
        }
        YtDlp.rememberTitle(url, title);
        return new Resolved((String)urls.get(0), urls.size() > 1 ? (String)urls.get(1) : null, live, title, (live |= ((String)urls.get(0)).contains(".m3u8") || ((String)urls.get(0)).contains("/manifest/")) ? 0L : durationMs);
    }

    private static Resolved runSearch(Path bin, String searchUrl, int maxHeight, boolean audioOnly) {
        Resolved kept;
        String video;
        String music;
        block16: {
            double best;
            String cached = SEARCHES.get(searchUrl);
            if (cached != null) {
                return YtDlp.run(bin, cached, maxHeight, audioOnly);
            }
            TrackMatcher.Query q = TrackMatcher.parse(searchUrl);
            if (q.searchText().isBlank()) {
                throw new IllegalStateException("faixa sem nome");
            }
            Running yt = YtDlp.start(List.of(bin.toString(), "--flat-playlist", "--no-warnings", "--no-progress", "--no-config", "--socket-timeout", "15", "--print", "%(.{url,title,duration,channel})j", "--", "ytsearch6:" + q.searchText()));
            String songs = "https://music.youtube.com/search?q=" + URLEncoder.encode(q.searchText(), StandardCharsets.UTF_8).replace("+", "%20") + "#songs";
            music = null;
            video = null;
            boolean videoDurationOk = false;
            try {
                Exec m = YtDlp.exec(List.of(bin.toString(), "--flat-playlist", "--no-warnings", "--no-progress", "--no-config", "--socket-timeout", "15", "-I", "1:5", "--print", "%(.{url,title})j", "--", songs), 30);
                best = 0.75;
                for (JsonObject o : YtDlp.jsonLines(m.out)) {
                    double s = TrackMatcher.songScore(q, YtDlp.str(o, "title"));
                    if (!(s >= best) || music != null && !(s > best)) continue;
                    music = YtDlp.str(o, "url");
                    best = s;
                }
            }
            catch (RuntimeException ex) {
                CineBloco.LOG.debug("[CineBloco] busca no YouTube Music falhou: {}", (Object)ex.getMessage());
            }
            try {
                Exec y = YtDlp.finish(yt, 30);
                best = Double.NEGATIVE_INFINITY;
                for (JsonObject o : YtDlp.jsonLines(y.out)) {
                    double s;
                    String t = YtDlp.str(o, "title");
                    String ch = YtDlp.str(o, "channel");
                    long d = (long)YtDlp.num(o, "duration");
                    if (!TrackMatcher.acceptable(q, t, d, ch) || !((s = TrackMatcher.score(q, t, d, ch)) > best)) continue;
                    video = YtDlp.str(o, "url");
                    best = s;
                    videoDurationOk = TrackMatcher.durationOk(d, q.seconds());
                }
            }
            catch (RuntimeException ex) {
                CineBloco.LOG.debug("[CineBloco] busca no YouTube falhou: {}", (Object)ex.getMessage());
            }
            if (music == null && video == null) {
                throw new IllegalStateException("m\u00fasica n\u00e3o encontrada no YouTube");
            }
            kept = null;
            if (music != null) {
                try {
                    Resolved r = YtDlp.run(bin, music, maxHeight, audioOnly);
                    long got = r.durationMs() / 1000L;
                    if (video == null || !videoDurationOk || got <= 0L || q.seconds() <= 0L || TrackMatcher.durationOk(got, q.seconds())) {
                        SEARCHES.put(searchUrl, music);
                        return r;
                    }
                    CineBloco.LOG.info("[CineBloco] '{}': YouTube Music tem {} s, a faixa tem {} s; tocando o v\u00eddeo do YouTube que bate", new Object[]{q.searchText(), got, q.seconds()});
                    kept = r;
                }
                catch (RuntimeException ex) {
                    if (video != null) break block16;
                    throw ex;
                }
            }
        }
        try {
            Resolved r = YtDlp.run(bin, video, maxHeight, audioOnly);
            SEARCHES.put(searchUrl, video);
            return r;
        }
        catch (RuntimeException ex) {
            if (kept == null) {
                throw ex;
            }
            SEARCHES.put(searchUrl, music);
            return kept;
        }
    }

    private static List<JsonObject> jsonLines(String out) {
        ArrayList<JsonObject> list = new ArrayList<JsonObject>();
        for (String line : out.split("\\R")) {
            JsonObject o;
            String l = line.strip();
            JsonObject jsonObject = o = l.startsWith("{") ? YtDlp.parse(l) : null;
            if (o == null || !YtDlp.str(o, "url").startsWith("https://")) continue;
            list.add(o);
        }
        return list;
    }

    private static Meta runMeta(Path bin, String url) {
        List<String> cmd = List.of(bin.toString(), "--no-playlist", "--skip-download", "--no-warnings", "--no-progress", "--no-config", "--socket-timeout", "15", "--print", "%(.{title,duration,thumbnail,is_live,webpage_url})j", "--", url);
        Exec r = YtDlp.exec(cmd, 30);
        for (String line : r.out.split("\\R")) {
            JsonObject o;
            JsonObject jsonObject = o = line.strip().startsWith("{") ? YtDlp.parse(line.strip()) : null;
            if (o == null) continue;
            String title = YtDlp.str(o, "title");
            YtDlp.rememberTitle(url, title);
            boolean live = o.has("is_live") && o.get("is_live").isJsonPrimitive() && o.get("is_live").getAsBoolean();
            String thumb = YtDlp.knownThumb(url);
            if (thumb.isEmpty()) {
                thumb = YtDlp.str(o, "thumbnail");
            }
            return new Meta(url, title, live ? 0L : (long)(YtDlp.num(o, "duration") * 1000.0), thumb, live);
        }
        throw new IllegalStateException(YtDlp.friendlyError(r.err));
    }

    private static List<PlaylistEntry> runPlaylist(Path bin, String url, int max) {
        List<String> cmd = List.of(bin.toString(), "--flat-playlist", "--no-warnings", "--no-progress", "--no-config", "--socket-timeout", "15", "-I", "1:" + Math.max(1, max), "--print", "%(.{url,title,duration,playlist_title,playlist_count})j", "--", url);
        Exec r = YtDlp.exec(cmd, max > 100 ? 90 : 45);
        ArrayList<PlaylistEntry> out = new ArrayList<PlaylistEntry>();
        for (String line : r.out.split("\\R")) {
            String u;
            JsonObject o;
            JsonObject jsonObject = o = line.strip().startsWith("{") ? YtDlp.parse(line.strip()) : null;
            if (o == null || !(u = YtDlp.str(o, "url")).startsWith("https://") && !u.startsWith("http://")) continue;
            String t = YtDlp.str(o, "title");
            YtDlp.rememberTitle(u, t);
            out.add(new PlaylistEntry(u, t, (long)(YtDlp.num(o, "duration") * 1000.0), YtDlp.str(o, "playlist_title"), (int)YtDlp.num(o, "playlist_count")));
            if (out.size() >= max) break;
        }
        if (out.isEmpty()) {
            throw new IllegalStateException(YtDlp.friendlyError(r.err));
        }
        return out;
    }

    private static Exec exec(List<String> cmd, int timeoutSeconds) {
        return YtDlp.finish(YtDlp.start(cmd), timeoutSeconds);
    }

    private static Running start(List<String> cmd) {
        Process p;
        Path exe = Path.of(cmd.get(0), new String[0]);
        try {
            p = new ProcessBuilder(cmd).start();
        }
        catch (IOException ex) {
            throw new IllegalStateException(YtDlp.cannotStart(exe, ex), ex);
        }
        return new Running(exe, p, CompletableFuture.supplyAsync(() -> YtDlp.readAll(p.getInputStream()), DRAIN), CompletableFuture.supplyAsync(() -> YtDlp.readAll(p.getErrorStream()), DRAIN));
    }

    private static String cannotStart(Path exe, IOException ex) {
        String m = String.valueOf(ex.getMessage());
        CineBloco.LOG.warn("[CineBloco] O yt-dlp n\u00e3o abriu ({}): {}", (Object)exe, (Object)m);
        if (!Files.exists(exe, new LinkOption[0]) || m.contains("error=193,")) {
            YtDlp.brokenInstall(exe);
            return AV_DELETED;
        }
        for (String code : new String[]{"error=5,", "error=225,", "error=1260,", "error=4551,"}) {
            if (!m.contains(code)) continue;
            return AV_BLOCKED;
        }
        return "n\u00e3o foi poss\u00edvel rodar o yt-dlp: " + m;
    }

    private static Exec finish(Running r, int timeoutSeconds) {
        Process p = r.process();
        try {
            if (!p.waitFor(timeoutSeconds, TimeUnit.SECONDS)) {
                p.destroyForcibly();
                throw new IllegalStateException("o site demorou demais para responder");
            }
            Exec e = new Exec(p.exitValue(), r.out().get(5L, TimeUnit.SECONDS), r.err().get(5L, TimeUnit.SECONDS));
            if (e.code != 0) {
                YtDlp.inspectFailure(r.exe(), e);
                if (e.out.isBlank() && e.err.isBlank()) {
                    throw new IllegalStateException("o yt-dlp fechou sem responder (antiv\u00edrus?)");
                }
            }
            return e;
        }
        catch (InterruptedException ex) {
            p.destroyForcibly();
            Thread.currentThread().interrupt();
            throw new IllegalStateException("interrompido");
        }
        catch (ExecutionException | TimeoutException ex) {
            throw new IllegalStateException("falha ao ler a resposta do yt-dlp", ex);
        }
    }

    private static String readAll(InputStream in) {
        String string;
        block8: {
            InputStream inputStream = in;
            try {
                string = new String(in.readAllBytes(), StandardCharsets.UTF_8);
                if (inputStream == null) break block8;
            }
            catch (Throwable throwable) {
                try {
                    if (inputStream != null) {
                        try {
                            inputStream.close();
                        }
                        catch (Throwable throwable2) {
                            throwable.addSuppressed(throwable2);
                        }
                    }
                    throw throwable;
                }
                catch (IOException e) {
                    return "";
                }
            }
            inputStream.close();
        }
        return string;
    }

    private static void inspectFailure(Path exe, Exec r) {
        if (YtDlp.brokenRuntime(r.err.toLowerCase(Locale.ROOT))) {
            CineBloco.LOG.warn("[CineBloco] yt-dlp incompleto (antiv\u00edrus?): {}", (Object)r.err.lines().findFirst().orElse(""));
            YtDlp.brokenInstall(exe);
        } else if (r.err.contains("yt-dlp -U")) {
            YtDlp.updateSoon();
        } else if (r.out.isBlank() && r.err.isBlank()) {
            CineBloco.LOG.warn("[CineBloco] yt-dlp fechou sem dizer nada (c\u00f3digo {}); antiv\u00edrus? Pasta: {}", (Object)r.code, (Object)exe.getParent());
        }
    }

    private static boolean brokenRuntime(String low) {
        return low.contains("failed to load python dll") || low.contains("[pyi-") || low.contains("failed to execute script") || low.contains("dll load failed");
    }

    static String friendlyError(String stderr) {
        String err = stderr == null ? "" : stderr;
        String low = err.toLowerCase(Locale.ROOT);
        if (YtDlp.brokenRuntime(low)) {
            return AV_DELETED_PART;
        }
        if (low.contains("private video")) {
            return "v\u00eddeo privado";
        }
        if (low.contains("confirm your age") || low.contains("age-restricted")) {
            return "v\u00eddeo com restri\u00e7\u00e3o de idade (precisa de login)";
        }
        if (low.contains("not a bot")) {
            return "o YouTube pediu verifica\u00e7\u00e3o; tentando de novo daqui a pouco";
        }
        if (low.contains("live event will begin") || low.contains("premieres in")) {
            return "a transmiss\u00e3o ainda n\u00e3o come\u00e7ou";
        }
        if (low.contains("video unavailable") || low.contains("this video is not available")) {
            return "v\u00eddeo indispon\u00edvel";
        }
        if (low.contains("unsupported url")) {
            return "site ou link n\u00e3o suportado";
        }
        if (low.contains("http error 404")) {
            return "n\u00e3o encontrado (404)";
        }
        if (low.contains("http error 403")) {
            return "o site recusou o acesso (403)";
        }
        String line = err.lines().filter(s -> s.contains("ERROR")).findFirst().orElse(err.strip()).replace("ERROR: ", "");
        if (line.isBlank()) {
            return "o yt-dlp n\u00e3o achou a m\u00eddia";
        }
        return line.length() > 140 ? line.substring(0, 137) + "..." : line;
    }

    @Nullable
    private static JsonObject parse(String json) {
        try {
            JsonElement e = JsonParser.parseString((String)json);
            return e.isJsonObject() ? e.getAsJsonObject() : null;
        }
        catch (Exception ex) {
            return null;
        }
    }

    private static String str(JsonObject o, String k) {
        JsonElement e = o.get(k);
        return e != null && e.isJsonPrimitive() ? e.getAsString() : "";
    }

    private static double num(JsonObject o, String k) {
        JsonElement e = o.get(k);
        try {
            return e != null && e.isJsonPrimitive() ? e.getAsDouble() : 0.0;
        }
        catch (NumberFormatException ex) {
            return 0.0;
        }
    }

    private static synchronized CompletableFuture<Path> binary() {
        if (binary == null || binary.isCompletedExceptionally() && System.currentTimeMillis() >= blockedUntil) {
            binary = CompletableFuture.supplyAsync(YtDlp::locateOrInstall, SafeHttp.IO);
        }
        return binary;
    }

    private static Path baseDir() {
        return FMLPaths.GAMEDIR.get().resolve("cinebloco").resolve("bin");
    }

    @Nullable
    private static String zipAsset() {
        if (!Platform.isWindows()) {
            return null;
        }
        if (Platform.isARM()) {
            return "yt-dlp_win_arm64.zip";
        }
        return Platform.is64Bit() ? "yt-dlp_win.zip" : "yt-dlp_win_x86.zip";
    }

    private static String singleAsset() {
        if (Platform.isWindows()) {
            return "yt-dlp.exe";
        }
        if (Platform.isMac()) {
            return "yt-dlp_macos";
        }
        return Platform.isARM() ? "yt-dlp_linux_aarch64" : "yt-dlp_linux";
    }

    private static Path locateOrInstall() {
        String custom = CBConfig.safe(CBConfig.YTDLP_PATH, "").strip();
        if (!custom.isEmpty()) {
            Path p = Path.of(custom, new String[0]);
            if (Files.isRegularFile(p, new LinkOption[0])) {
                return p;
            }
            throw new IllegalStateException("yt-dlp n\u00e3o encontrado em " + custom);
        }
        try {
            Path exe;
            String zip = YtDlp.zipAsset();
            installed = exe = zip != null ? YtDlp.locateFolderBuild(zip) : YtDlp.locateSingleFile();
            return exe;
        }
        catch (Blocked b) {
            blockedUntil = System.currentTimeMillis() + 600000L;
            throw new IllegalStateException(b.getMessage(), b);
        }
        catch (IOException e) {
            throw new IllegalStateException("falha ao preparar o yt-dlp: " + e.getMessage(), e);
        }
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    private static void brokenInstall(Path exe) {
        if (reinstalled || !exe.toAbsolutePath().startsWith(YtDlp.baseDir().toAbsolutePath())) {
            return;
        }
        reinstalled = true;
        try {
            Files.deleteIfExists(exe.resolveSibling(".ok"));
        }
        catch (IOException iOException) {
            // empty catch block
        }
        Class<YtDlp> clazz = YtDlp.class;
        synchronized (YtDlp.class) {
            binary = null;
            // ** MonitorExit[var1_2] (shouldn't be in output)
            return;
        }
    }

    private static void updateSoon() {
        Path exe = installed;
        if (exe == null || updating || System.currentTimeMillis() - lastUpdateCheck < 21600000L) {
            return;
        }
        String zip = YtDlp.zipAsset();
        if (zip != null) {
            YtDlp.checkFolderUpdate(zip, exe.getParent().getFileName().toString());
        } else {
            YtDlp.selfUpdateAsync(exe);
        }
    }

    private static Path locateFolderBuild(String asset) throws IOException {
        Path base = YtDlp.baseDir();
        Path pointer = base.resolve(POINTER);
        if (Files.isRegularFile(pointer, new LinkOption[0])) {
            String dir = Files.readString(pointer, StandardCharsets.UTF_8).strip();
            Path folder = base.resolve(dir);
            Path exe = folder.resolve("yt-dlp.exe");
            Path ok = folder.resolve(".ok");
            if (!dir.isEmpty() && !dir.contains("..") && Files.isRegularFile(exe, new LinkOption[0]) && Files.isRegularFile(ok, new LinkOption[0])) {
                List<String> gone = FileUtil.missing(folder, FileUtil.readManifest(ok));
                if (gone.isEmpty()) {
                    long age = System.currentTimeMillis() - Files.getLastModifiedTime(pointer, new LinkOption[0]).toMillis();
                    if (age > 86400000L && !updating) {
                        YtDlp.checkFolderUpdate(asset, dir);
                    }
                    return exe;
                }
                CineBloco.LOG.warn("[CineBloco] Sumiram {} arquivo(s) do yt-dlp (antiv\u00edrus?), ex.: {}; reinstalando", (Object)gone.size(), (Object)gone.get(0));
                Files.deleteIfExists(ok);
            }
        }
        if (!CBConfig.safe(CBConfig.YTDLP_AUTO_DOWNLOAD, true).booleanValue()) {
            throw new IllegalStateException("yt-dlp ausente (download autom\u00e1tico desligado na config)");
        }
        return YtDlp.installFolder(asset, YtDlp.fetchExpectedHash(asset));
    }

    private static void checkFolderUpdate(String asset, String currentDir) {
        updating = true;
        lastUpdateCheck = System.currentTimeMillis();
        CompletableFuture.runAsync(() -> {
            try {
                String expected = YtDlp.fetchExpectedHash(asset);
                Path base = YtDlp.baseDir();
                if (currentDir.equals(YtDlp.folderName(expected))) {
                    Files.setLastModifiedTime(base.resolve(POINTER), FileTime.fromMillis(System.currentTimeMillis()));
                    CineBloco.LOG.info("[CineBloco] yt-dlp j\u00e1 \u00e9 a vers\u00e3o mais nova.");
                    return;
                }
                Path exe = YtDlp.installFolder(asset, expected);
                Class<YtDlp> clazz = YtDlp.class;
                synchronized (YtDlp.class) {
                    binary = CompletableFuture.completedFuture(exe);
                    installed = exe;
                    // ** MonitorExit[var5_6] (shouldn't be in output)
                    CineBloco.LOG.info("[CineBloco] yt-dlp atualizado.");
                }
            }
            catch (Exception e) {
                CineBloco.LOG.warn("[CineBloco] N\u00e3o deu para verificar atualiza\u00e7\u00e3o do yt-dlp: {}", (Object)e.toString());
            }
            finally {
                updating = false;
            }
            {
                return;
            }
        }, SafeHttp.IO);
    }

    private static String folderName(String sha256) {
        return "yt-dlp-" + sha256.substring(0, 12).toLowerCase(Locale.ROOT);
    }

    private static synchronized Path installFolder(String asset, String expected) throws IOException {
        Path base = YtDlp.baseDir();
        Files.createDirectories(base, new FileAttribute[0]);
        String dirName = YtDlp.folderName(expected);
        Path target = base.resolve(dirName);
        Path exe = target.resolve("yt-dlp.exe");
        if (!Files.isRegularFile(target.resolve(".ok"), new LinkOption[0]) || !Files.isRegularFile(exe, new LinkOption[0])) {
            CineBloco.LOG.info("[CineBloco] Baixando yt-dlp oficial ({}) para {}", (Object)asset, (Object)base);
            byte[] data = YtDlp.download(asset, expected);
            YtDlp.deleteTree(target);
            List<String> list = YtDlp.extract(data, target);
            FileUtil.sleepQuietly(1000L);
            List<String> gone = FileUtil.missing(target, list);
            if (!gone.isEmpty()) {
                CineBloco.LOG.warn("[CineBloco] O antiv\u00edrus apagou {} arquivo(s) do yt-dlp logo depois de gravados (ex.: {}). Libere a pasta {}", new Object[]{gone.size(), gone.get(0), target});
                throw new Blocked(gone.contains("yt-dlp.exe") ? AV_DELETED : AV_DELETED_PART);
            }
            list.add(0, expected);
            FileUtil.writeWithRetry(target.resolve(".ok"), String.join((CharSequence)"\n", list).getBytes(StandardCharsets.UTF_8));
        }
        FileUtil.writeWithRetry(base.resolve(POINTER), dirName.getBytes(StandardCharsets.UTF_8));
        YtDlp.cleanupOld(base, dirName);
        CineBloco.LOG.info("[CineBloco] yt-dlp pronto (SHA-256 conferido, vers\u00e3o em pasta).");
        return exe;
    }

    private static List<String> extract(byte[] zip, Path dest) throws IOException {
        Files.createDirectories(dest, new FileAttribute[0]);
        Path root = dest.toAbsolutePath().normalize();
        ArrayList<String> list = new ArrayList<String>();
        try (ZipInputStream in = new ZipInputStream(new ByteArrayInputStream(zip));){
            ZipEntry e;
            while ((e = in.getNextEntry()) != null) {
                Path out = root.resolve(e.getName()).normalize();
                if (!out.startsWith(root)) {
                    throw new IOException("zip com caminho inv\u00e1lido: " + e.getName());
                }
                if (e.isDirectory()) {
                    Files.createDirectories(out, new FileAttribute[0]);
                    continue;
                }
                Files.createDirectories(out.getParent(), new FileAttribute[0]);
                byte[] data = in.readAllBytes();
                FileUtil.writeWithRetry(out, data);
                list.add(FileUtil.manifestLine(root, out, data.length));
            }
        }
        if (!Files.isRegularFile(root.resolve("yt-dlp.exe"), new LinkOption[0])) {
            throw new IOException("zip do yt-dlp sem yt-dlp.exe");
        }
        return list;
    }

    private static void cleanupOld(Path base, String keep) {
        try (Stream<Path> s = Files.list(base);){
            s.filter(p -> {
                String n = p.getFileName().toString();
                return n.startsWith("yt-dlp-") && !n.equals(keep) && Files.isDirectory(p, new LinkOption[0]) || n.equals("yt-dlp.exe");
            }).forEach(YtDlp::deleteTree);
        }
        catch (IOException iOException) {
            // empty catch block
        }
    }

    private static void deleteTree(Path p) {
        try (Stream<Path> s = Files.walk(p, new FileVisitOption[0]);){
            s.sorted(Comparator.reverseOrder()).forEach(f -> {
                try {
                    Files.deleteIfExists(f);
                }
                catch (IOException iOException) {
                    // empty catch block
                }
            });
        }
        catch (IOException iOException) {
            // empty catch block
        }
    }

    private static Path locateSingleFile() throws IOException {
        Path bin = YtDlp.baseDir().resolve(YtDlp.singleAsset());
        if (Files.isRegularFile(bin, new LinkOption[0])) {
            long age = System.currentTimeMillis() - Files.getLastModifiedTime(bin, new LinkOption[0]).toMillis();
            if (age > 86400000L) {
                YtDlp.selfUpdateAsync(bin);
            }
            return bin;
        }
        if (!CBConfig.safe(CBConfig.YTDLP_AUTO_DOWNLOAD, true).booleanValue()) {
            throw new IllegalStateException("yt-dlp ausente (download autom\u00e1tico desligado na config)");
        }
        String asset = YtDlp.singleAsset();
        byte[] data = YtDlp.download(asset, YtDlp.fetchExpectedHash(asset));
        Files.createDirectories(bin.getParent(), new FileAttribute[0]);
        Path tmp = bin.resolveSibling(asset + ".tmp");
        Files.write(tmp, data, new OpenOption[0]);
        Files.move(tmp, bin, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
        bin.toFile().setExecutable(true);
        CineBloco.LOG.info("[CineBloco] yt-dlp pronto (SHA-256 conferido).");
        return bin;
    }

    private static void selfUpdateAsync(Path bin) {
        if (updating) {
            return;
        }
        updating = true;
        lastUpdateCheck = System.currentTimeMillis();
        CompletableFuture.runAsync(() -> {
            try {
                Exec r = YtDlp.exec(List.of(bin.toString(), "-U", "--no-config"), 90);
                Files.setLastModifiedTime(bin, FileTime.fromMillis(System.currentTimeMillis()));
                CineBloco.LOG.info("[CineBloco] yt-dlp verificado/atualizado ({}).", (Object)r.code);
            }
            catch (Exception e) {
                CineBloco.LOG.warn("[CineBloco] N\u00e3o deu para atualizar o yt-dlp: {}", (Object)e.toString());
            }
            finally {
                updating = false;
            }
        }, SafeHttp.IO);
    }

    private static HttpClient http() {
        return HttpClient.newBuilder().followRedirects(HttpClient.Redirect.NORMAL).connectTimeout(Duration.ofSeconds(15L)).build();
    }

    private static String fetchExpectedHash(String asset) throws IOException {
        try {
            String sums = YtDlp.http().send(HttpRequest.newBuilder(URI.create("https://github.com/yt-dlp/yt-dlp/releases/latest/download/SHA2-256SUMS")).timeout(Duration.ofSeconds(30L)).build(), HttpResponse.BodyHandlers.ofString()).body();
            return sums.lines().filter(l -> l.endsWith(" " + asset)).map(l -> l.split("\\s+")[0]).findFirst().orElseThrow(() -> new IOException("hash do yt-dlp n\u00e3o encontrado"));
        }
        catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new IOException("download interrompido");
        }
    }

    private static byte[] download(String asset, String expected) throws IOException {
        try {
            byte[] data = YtDlp.http().send(HttpRequest.newBuilder(URI.create(RELEASES + asset)).timeout(Duration.ofMinutes(3L)).build(), HttpResponse.BodyHandlers.ofByteArray()).body();
            String got = HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(data));
            if (!got.equalsIgnoreCase(expected)) {
                throw new IOException("hash do yt-dlp n\u00e3o confere (download corrompido?)");
            }
            return data;
        }
        catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new IOException("download interrompido");
        }
        catch (NoSuchAlgorithmException e) {
            throw new IOException(e);
        }
    }

    static {
        RUNNER = Executors.newFixedThreadPool(4, r -> {
            Thread t = new Thread(r, "CineBloco-ytdlp");
            t.setDaemon(true);
            return t;
        });
        DRAIN = Executors.newCachedThreadPool(r -> {
            Thread t = new Thread(r, "CineBloco-ytdlp-io");
            t.setDaemon(true);
            return t;
        });
    }

    private record Entry(CompletableFuture<Resolved> future, long createdAt) {
    }

    public record SearchHit(String url, String title, long durationMs, String channel) {
    }

    private record Exec(int code, String out, String err) {
    }

    public record Resolved(String video, @Nullable String audio, boolean live, String title, long durationMs) {
    }

    private record Running(Path exe, Process process, CompletableFuture<String> out, CompletableFuture<String> err) {
    }

    public record Meta(String url, String title, long durationMs, String thumb, boolean live) {
    }

    public record PlaylistEntry(String url, String title, long durationMs, String playlistTitle, int playlistCount) {
    }

    private static final class Blocked
    extends IOException {
        Blocked(String message) {
            super(message);
        }
    }
}

