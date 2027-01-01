/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.google.gson.Gson
 *  com.google.gson.GsonBuilder
 *  net.minecraft.client.Minecraft
 *  net.minecraftforge.fml.loading.FMLPaths
 */
package dev.cinebloco.client.library;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import dev.cinebloco.CineBloco;
import dev.cinebloco.client.library.MediaLibrary;
import dev.cinebloco.client.media.YtDlp;
import dev.cinebloco.screen.MediaItem;
import java.io.IOException;
import java.net.URI;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.OpenOption;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.nio.file.attribute.FileAttribute;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.TimeUnit;
import net.minecraft.client.Minecraft;
import net.minecraftforge.fml.loading.FMLPaths;

public final class Recommendations {
    private static final long TTL_MS = 21600000L;
    private static final long RETRY_MS = 60000L;
    private static final int SEEDS = 3;
    private static final int PER_SEED = 25;
    private static final int KEEP = 12;
    private static final int MAX_PER_CHANNEL = 2;
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().disableHtmlEscaping().create();
    private static volatile List<Rec> current = List.of();
    private static volatile boolean loading;
    private static String seedKey;
    private static long fetchedAt;
    private static long lastAttempt;
    private static boolean loaded;
    private static CompletableFuture<?> job;

    private Recommendations() {
    }

    public static List<Rec> get() {
        Recommendations.ensureLoaded();
        Recommendations.refreshIfNeeded(false);
        return current;
    }

    public static boolean loading() {
        return loading;
    }

    public static boolean hasSeeds() {
        return !Recommendations.seeds().isEmpty();
    }

    public static void refresh() {
        Recommendations.ensureLoaded();
        Recommendations.refreshIfNeeded(true);
    }

    private static void refreshIfNeeded(boolean force) {
        boolean stale;
        List<Seed> seeds = Recommendations.seeds();
        if (seeds.isEmpty()) {
            return;
        }
        ArrayList<String> keys = new ArrayList<String>();
        for (Seed sd : seeds) {
            keys.add(sd.key());
        }
        String key = String.join((CharSequence)",", keys);
        long now = System.currentTimeMillis();
        boolean bl = stale = !key.equals(seedKey) || now - fetchedAt > 21600000L || current.isEmpty();
        if (!force && !stale) {
            return;
        }
        if (job != null && !job.isDone()) {
            return;
        }
        if (!force && now - lastAttempt < 60000L) {
            return;
        }
        lastAttempt = now;
        loading = true;
        Set<String> skip = Recommendations.recentIds(60);
        if (force) {
            for (Rec r : current) {
                skip.add(r.videoId());
            }
        }
        ConcurrentHashMap.KeySetView seedIds = ConcurrentHashMap.newKeySet();
        ArrayList<CompletableFuture<List<YtDlp.SearchHit>>> calls = new ArrayList<CompletableFuture<List<YtDlp.SearchHit>>>();
        for (Seed sd : seeds) {
            calls.add(Recommendations.fetch(sd, seedIds));
        }
        job = CompletableFuture.allOf(calls.toArray(new CompletableFuture[0])).orTimeout(90L, TimeUnit.SECONDS).whenComplete((v, e) -> {
            ArrayList<List<YtDlp.SearchHit>> lists = new ArrayList<List<YtDlp.SearchHit>>();
            for (CompletableFuture c : calls) {
                lists.add(c.getNow(List.of()));
            }
            List<Rec> merged = Recommendations.merge(lists, seedIds, skip);
            CineBloco.LOG.info("[CineBloco/recomenda\u00e7\u00f5es] {} a partir de {} ({} listas, {} itens)", new Object[]{merged.size(), key, lists.size(), lists.stream().mapToInt(List::size).sum()});
            Minecraft.m_91087_().execute(() -> {
                loading = false;
                if (merged.isEmpty()) {
                    return;
                }
                current = List.copyOf(merged);
                seedKey = key;
                fetchedAt = System.currentTimeMillis();
                Recommendations.save();
            });
        });
    }

    private static CompletableFuture<List<YtDlp.SearchHit>> fetch(Seed sd, Set<String> seedIds) {
        CompletableFuture<String> id = !sd.id().isEmpty() ? CompletableFuture.completedFuture(sd.id()) : YtDlp.search(sd.query(), 1).thenApply(l -> l.isEmpty() ? "" : YtDlp.youtubeId(((YtDlp.SearchHit)l.get(0)).url()));
        return ((CompletableFuture)((CompletableFuture)id.thenCompose(v -> {
            if (v.isEmpty()) {
                return CompletableFuture.completedFuture(List.of());
            }
            seedIds.add((String)v);
            return YtDlp.related(v, 25);
        })).exceptionally(e -> List.of())).thenCompose(l -> l.size() > 2 || sd.query().isBlank() ? CompletableFuture.completedFuture(l) : YtDlp.search(sd.query(), 15).exceptionally(e -> List.of()));
    }

    private static List<Seed> seeds() {
        ArrayList<Seed> out = new ArrayList<Seed>();
        HashSet<String> seen = new HashSet<String>();
        for (MediaLibrary.Entry e : MediaLibrary.history()) {
            if (e.kind != MediaLibrary.Kind.TRACK) continue;
            String id = YtDlp.knownVideoId(e.url);
            String q = Recommendations.query(e);
            if (id.isEmpty() && q.isBlank()) continue;
            Seed sd = new Seed(id, q);
            if (seen.add(sd.key())) {
                out.add(sd);
            }
            if (out.size() < 3) continue;
            break;
        }
        return out;
    }

    private static String query(MediaLibrary.Entry e) {
        String a;
        if (YtDlp.isSearch(e.url)) {
            try {
                String raw = URI.create(e.url).getRawQuery();
                for (String part : raw.split("&")) {
                    if (!part.startsWith("q=")) continue;
                    return URLDecoder.decode(part.substring(2), StandardCharsets.UTF_8).strip();
                }
            }
            catch (Exception raw) {
                // empty catch block
            }
        }
        String t = e.title == null ? "" : e.title.strip();
        String string = a = e.subtitle == null ? "" : e.subtitle.strip();
        if (t.isEmpty()) {
            return "";
        }
        return a.isEmpty() || t.toLowerCase(Locale.ROOT).contains(a.toLowerCase(Locale.ROOT)) ? t : a + " - " + t;
    }

    private static Set<String> recentIds(int n) {
        HashSet<String> out = new HashSet<String>();
        int i = 0;
        for (MediaLibrary.Entry e : MediaLibrary.history()) {
            if (i++ >= n) break;
            String id = YtDlp.knownVideoId(e.url);
            if (id.isEmpty()) continue;
            out.add(id);
        }
        return out;
    }

    static List<Rec> merge(List<List<YtDlp.SearchHit>> lists, Set<String> seeds, Set<String> skip) {
        LinkedHashMap<String, double[]> score = new LinkedHashMap<String, double[]>();
        HashMap<String, YtDlp.SearchHit> hits = new HashMap<String, YtDlp.SearchHit>();
        for (List<YtDlp.SearchHit> l : lists) {
            for (int i = 0; i < l.size(); ++i) {
                long d;
                YtDlp.SearchHit h = l.get(i);
                String id = YtDlp.youtubeId(h.url());
                if (id.isEmpty() || seeds.contains(id) || skip.contains(id) || (d = h.durationMs()) > 0L && (d < 30000L || d > 0x6DDD00L)) continue;
                double[] dArray = score.computeIfAbsent(id, k -> new double[1]);
                dArray[0] = dArray[0] + 1.0 / (1.0 + (double)i * 0.12);
                hits.putIfAbsent(id, h);
            }
        }
        ArrayList ids = new ArrayList(score.keySet());
        ids.sort((a, b) -> Double.compare(((double[])score.get(b))[0], ((double[])score.get(a))[0]));
        ArrayList<Rec> out = new ArrayList<Rec>();
        HashMap<String, Integer> perChannel = new HashMap<String, Integer>();
        HashSet<String> used = new HashSet<String>();
        block2: for (int pass = 0; pass < 2 && out.size() < 12; ++pass) {
            for (String id : ids) {
                String ch;
                if (out.size() >= 12) continue block2;
                if (used.contains(id)) continue;
                YtDlp.SearchHit h = (YtDlp.SearchHit)hits.get(id);
                String string = ch = h.channel() == null ? "" : h.channel().toLowerCase(Locale.ROOT);
                if (pass == 0 && !ch.isEmpty() && perChannel.getOrDefault(ch, 0) >= 2) continue;
                perChannel.merge(ch, 1, Integer::sum);
                used.add(id);
                out.add(new Rec("https://www.youtube.com/watch?v=" + id, h.title(), h.channel() == null ? "" : h.channel(), Math.max(0L, h.durationMs())));
            }
        }
        return out;
    }

    private static Path file() {
        return FMLPaths.GAMEDIR.get().resolve("cinebloco").resolve("recomendacoes.json");
    }

    private static void ensureLoaded() {
        if (loaded) {
            return;
        }
        loaded = true;
        Path f = Recommendations.file();
        if (!Files.isRegularFile(f, new LinkOption[0])) {
            return;
        }
        try {
            Saved s = (Saved)GSON.fromJson(Files.readString(f, StandardCharsets.UTF_8), Saved.class);
            if (s != null && s.items != null) {
                ArrayList<Rec> ok = new ArrayList<Rec>();
                for (Rec r : s.items) {
                    if (r == null || r.url() == null || YtDlp.youtubeId(r.url()).isEmpty()) continue;
                    ok.add(r);
                }
                current = List.copyOf(ok);
                seedKey = s.seeds == null ? "" : s.seeds;
                fetchedAt = s.fetchedAt;
            }
        }
        catch (Exception ex) {
            CineBloco.LOG.warn("[CineBloco] recomendacoes.json ileg\u00edvel ({}); busca de novo", (Object)ex.getMessage());
        }
    }

    private static void save() {
        Saved s = new Saved();
        s.seeds = seedKey;
        s.fetchedAt = fetchedAt;
        s.items = new ArrayList<Rec>(current);
        String json = GSON.toJson((Object)s);
        CompletableFuture.runAsync(() -> {
            try {
                Path f = Recommendations.file();
                Files.createDirectories(f.getParent(), new FileAttribute[0]);
                Path tmp = f.resolveSibling("recomendacoes.json.tmp");
                Files.writeString(tmp, (CharSequence)json, StandardCharsets.UTF_8, new OpenOption[0]);
                Files.move(tmp, f, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
            }
            catch (IOException ex) {
                CineBloco.LOG.warn("[CineBloco] n\u00e3o deu para guardar as recomenda\u00e7\u00f5es: {}", (Object)ex.getMessage());
            }
        });
    }

    static {
        seedKey = "";
    }

    private record Seed(String id, String query) {
        String key() {
            return this.id.isEmpty() ? "q:" + this.query.toLowerCase(Locale.ROOT) : this.id;
        }
    }

    public record Rec(String url, String title, String channel, long durationMs) {
        public String videoId() {
            return YtDlp.youtubeId(this.url);
        }

        public String thumb() {
            return "https://i.ytimg.com/vi/" + this.videoId() + "/mqdefault.jpg";
        }

        public MediaItem toItem() {
            return new MediaItem(this.url, this.title, this.durationMs, this.thumb(), "youtube");
        }
    }

    private static final class Saved {
        String seeds = "";
        long fetchedAt;
        List<Rec> items = new ArrayList<Rec>();

        private Saved() {
        }
    }
}

