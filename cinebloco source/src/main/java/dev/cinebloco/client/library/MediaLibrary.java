/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.google.gson.Gson
 *  com.google.gson.GsonBuilder
 *  com.google.gson.JsonArray
 *  com.google.gson.JsonElement
 *  com.google.gson.JsonObject
 *  com.google.gson.JsonParser
 *  net.minecraftforge.fml.loading.FMLPaths
 */
package dev.cinebloco.client.library;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import dev.cinebloco.CineBloco;
import dev.cinebloco.client.media.imports.ImportResult;
import dev.cinebloco.client.media.imports.MusicSource;
import dev.cinebloco.screen.MediaItem;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.OpenOption;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.nio.file.attribute.FileAttribute;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.ScheduledFuture;
import java.util.concurrent.TimeUnit;
import net.minecraftforge.fml.loading.FMLPaths;

public final class MediaLibrary {
    public static final int MAX_HISTORY = 300;
    private static final Map<String, Entry> ENTRIES = new LinkedHashMap<String, Entry>();
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().disableHtmlEscaping().create();
    private static final ScheduledExecutorService IO = Executors.newSingleThreadScheduledExecutor(r -> {
        Thread t = new Thread(r, "CineBloco-biblioteca");
        t.setDaemon(true);
        return t;
    });
    private static boolean loaded;
    private static int version;
    private static ScheduledFuture<?> pendingSave;

    private MediaLibrary() {
    }

    public static int version() {
        MediaLibrary.ensureLoaded();
        return version;
    }

    public static List<Entry> history() {
        MediaLibrary.ensureLoaded();
        ArrayList<Entry> l = new ArrayList<Entry>(ENTRIES.values());
        l.removeIf(e -> e.lastUsed <= 0L);
        l.sort(Comparator.comparingLong(e -> e.lastUsed).reversed());
        return l;
    }

    public static List<Entry> favorites() {
        MediaLibrary.ensureLoaded();
        ArrayList<Entry> l = new ArrayList<Entry>();
        for (Entry e2 : ENTRIES.values()) {
            if (!e2.favorite) continue;
            l.add(e2);
        }
        l.sort(Comparator.comparingLong(e -> e.favoritedAt).reversed());
        return l;
    }

    public static boolean isFavorite(String url) {
        MediaLibrary.ensureLoaded();
        Entry e = url == null ? null : ENTRIES.get(url);
        return e != null && e.favorite;
    }

    public static void recordTrack(MediaItem it) {
        if (it == null || it.url().isBlank()) {
            return;
        }
        Entry e = MediaLibrary.entry(it.url(), Kind.TRACK);
        MediaLibrary.fill(e, it);
        e.lastUsed = System.currentTimeMillis();
        ++e.plays;
        MediaLibrary.changed();
    }

    public static void recordCollection(String url, ImportResult r) {
        if (url == null || url.isBlank() || r == null) {
            return;
        }
        Entry e = MediaLibrary.entry(url, Kind.COLLECTION);
        e.title = r.title();
        e.subtitle = r.subtitle();
        e.thumb = r.thumb();
        e.source = r.source().id;
        e.count = Math.max(r.total(), r.items().size());
        e.lastUsed = System.currentTimeMillis();
        ++e.plays;
        MediaLibrary.changed();
    }

    public static boolean toggleFavorite(MediaItem it) {
        MediaLibrary.ensureLoaded();
        Entry e = ENTRIES.get(it.url());
        if (e == null) {
            e = MediaLibrary.entry(it.url(), Kind.TRACK);
            MediaLibrary.fill(e, it);
        }
        return MediaLibrary.toggle(e);
    }

    public static boolean toggleFavorite(Entry e) {
        MediaLibrary.ensureLoaded();
        Entry real = ENTRIES.get(e.url);
        return MediaLibrary.toggle(real != null ? real : e);
    }

    private static boolean toggle(Entry e) {
        e.favorite = !e.favorite;
        e.favoritedAt = e.favorite ? System.currentTimeMillis() : 0L;
        ENTRIES.putIfAbsent(e.url, e);
        if (!e.favorite && e.lastUsed <= 0L) {
            ENTRIES.remove(e.url);
        }
        MediaLibrary.changed();
        return e.favorite;
    }

    public static void forget(Entry e) {
        MediaLibrary.ensureLoaded();
        Entry real = ENTRIES.get(e.url);
        if (real == null) {
            return;
        }
        if (real.favorite) {
            real.lastUsed = 0L;
        } else {
            ENTRIES.remove(e.url);
        }
        MediaLibrary.changed();
    }

    public static void clearHistory() {
        MediaLibrary.ensureLoaded();
        ENTRIES.values().removeIf(e -> !e.favorite);
        for (Entry e2 : ENTRIES.values()) {
            e2.lastUsed = 0L;
        }
        MediaLibrary.changed();
    }

    private static Entry entry(String url, Kind kind) {
        MediaLibrary.ensureLoaded();
        Entry e = ENTRIES.get(url);
        if (e == null || e.kind != kind) {
            Entry fresh = new Entry(url, kind);
            if (e != null) {
                fresh.favorite = e.favorite;
                fresh.favoritedAt = e.favoritedAt;
            }
            ENTRIES.put(url, fresh);
            e = fresh;
        }
        return e;
    }

    private static void fill(Entry e, MediaItem it) {
        if (!it.title().isBlank()) {
            e.title = it.title();
        }
        if (!it.thumb().isBlank()) {
            e.thumb = it.thumb();
        }
        if (!it.source().isBlank()) {
            e.source = it.source();
        }
        if (it.hintMs() > 0L) {
            e.durationMs = it.hintMs();
        }
    }

    private static void changed() {
        ++version;
        MediaLibrary.trim();
        MediaLibrary.scheduleSave();
    }

    private static void trim() {
        long kept = ENTRIES.values().stream().filter(e -> !e.favorite).count();
        if (kept <= 300L) {
            return;
        }
        ArrayList<Entry> old = new ArrayList<Entry>();
        for (Entry e2 : ENTRIES.values()) {
            if (e2.favorite) continue;
            old.add(e2);
        }
        old.sort(Comparator.comparingLong(e -> e.lastUsed));
        int i = 0;
        while ((long)i < kept - 300L) {
            ENTRIES.remove(((Entry)old.get((int)i)).url);
            ++i;
        }
    }

    private static Path file() {
        return FMLPaths.GAMEDIR.get().resolve("cinebloco").resolve("biblioteca.json");
    }

    private static void ensureLoaded() {
        if (loaded) {
            return;
        }
        loaded = true;
        Path f = MediaLibrary.file();
        if (!Files.isRegularFile(f, new LinkOption[0])) {
            return;
        }
        try {
            JsonObject root = JsonParser.parseString((String)Files.readString(f, StandardCharsets.UTF_8)).getAsJsonObject();
            JsonArray arr = root.has("itens") && root.get("itens").isJsonArray() ? root.getAsJsonArray("itens") : new JsonArray();
            for (JsonElement el : arr) {
                JsonObject o;
                String url;
                if (!el.isJsonObject() || (url = MediaLibrary.str(o = el.getAsJsonObject(), "url")).isBlank() || url.length() > 2048) continue;
                Kind kind = "colecao".equals(MediaLibrary.str(o, "tipo")) ? Kind.COLLECTION : Kind.TRACK;
                Entry e = new Entry(url, kind);
                e.title = MediaLibrary.clip(MediaLibrary.str(o, "titulo"), 200);
                e.subtitle = MediaLibrary.clip(MediaLibrary.str(o, "subtitulo"), 200);
                e.thumb = MediaLibrary.clip(MediaLibrary.str(o, "capa"), 512);
                e.source = MediaLibrary.clip(MediaLibrary.str(o, "servico"), 16);
                e.durationMs = MediaLibrary.num(o, "duracaoMs");
                e.count = (int)MediaLibrary.num(o, "faixas");
                e.lastUsed = MediaLibrary.num(o, "usadoEm");
                e.plays = (int)MediaLibrary.num(o, "vezes");
                e.favorite = o.has("favorito") && o.get("favorito").getAsBoolean();
                e.favoritedAt = MediaLibrary.num(o, "favoritadoEm");
                ENTRIES.put(url, e);
            }
            ++version;
        }
        catch (Exception ex) {
            CineBloco.LOG.warn("[CineBloco] biblioteca.json ileg\u00edvel ({}); come\u00e7ando vazia", (Object)ex.getMessage());
        }
    }

    private static void scheduleSave() {
        if (pendingSave != null) {
            pendingSave.cancel(false);
        }
        String json = MediaLibrary.serialize();
        pendingSave = IO.schedule(() -> MediaLibrary.write(json), 600L, TimeUnit.MILLISECONDS);
    }

    private static String serialize() {
        JsonArray arr = new JsonArray();
        for (Entry e : ENTRIES.values()) {
            JsonObject o = new JsonObject();
            o.addProperty("url", e.url);
            o.addProperty("tipo", e.kind == Kind.COLLECTION ? "colecao" : "faixa");
            o.addProperty("titulo", e.title);
            if (!e.subtitle.isEmpty()) {
                o.addProperty("subtitulo", e.subtitle);
            }
            if (!e.thumb.isEmpty()) {
                o.addProperty("capa", e.thumb);
            }
            if (!e.source.isEmpty()) {
                o.addProperty("servico", e.source);
            }
            if (e.durationMs > 0L) {
                o.addProperty("duracaoMs", (Number)e.durationMs);
            }
            if (e.count > 0) {
                o.addProperty("faixas", (Number)e.count);
            }
            if (e.lastUsed > 0L) {
                o.addProperty("usadoEm", (Number)e.lastUsed);
            }
            if (e.plays > 0) {
                o.addProperty("vezes", (Number)e.plays);
            }
            if (e.favorite) {
                o.addProperty("favorito", Boolean.valueOf(true));
                o.addProperty("favoritadoEm", (Number)e.favoritedAt);
            }
            arr.add((JsonElement)o);
        }
        JsonObject root = new JsonObject();
        root.addProperty("versao", (Number)1);
        root.add("itens", (JsonElement)arr);
        return GSON.toJson((JsonElement)root);
    }

    private static void write(String json) {
        Path f = MediaLibrary.file();
        try {
            Files.createDirectories(f.getParent(), new FileAttribute[0]);
            Path tmp = f.resolveSibling("biblioteca.json.tmp");
            Files.writeString(tmp, (CharSequence)json, StandardCharsets.UTF_8, new OpenOption[0]);
            Files.move(tmp, f, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
        }
        catch (Exception ex) {
            CineBloco.LOG.warn("[CineBloco] n\u00e3o consegui salvar a biblioteca: {}", (Object)ex.getMessage());
        }
    }

    private static String str(JsonObject o, String k) {
        JsonElement e = o.get(k);
        return e != null && e.isJsonPrimitive() ? e.getAsString() : "";
    }

    private static long num(JsonObject o, String k) {
        try {
            JsonElement e = o.get(k);
            return e != null && e.isJsonPrimitive() ? e.getAsLong() : 0L;
        }
        catch (Exception ex) {
            return 0L;
        }
    }

    private static String clip(String s, int max) {
        return s.length() > max ? s.substring(0, max) : s;
    }

    public static final class Entry {
        public final String url;
        public final Kind kind;
        public String title = "";
        public String subtitle = "";
        public String thumb = "";
        public String source = "";
        public long durationMs;
        public int count;
        public long lastUsed;
        public int plays;
        public boolean favorite;
        public long favoritedAt;

        Entry(String url, Kind kind) {
            this.url = url;
            this.kind = kind;
        }

        public MediaItem toItem() {
            return new MediaItem(this.url, this.title, this.durationMs, this.thumb, this.source);
        }

        public MusicSource musicSource() {
            return this.source.isEmpty() ? MusicSource.detect(this.url) : MusicSource.byId(this.source);
        }
    }

    public static enum Kind {
        TRACK,
        COLLECTION;

    }
}

