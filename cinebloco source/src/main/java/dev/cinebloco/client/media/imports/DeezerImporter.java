/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.google.gson.JsonElement
 *  com.google.gson.JsonObject
 *  com.google.gson.JsonParser
 */
package dev.cinebloco.client.media.imports;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import dev.cinebloco.client.media.imports.ImportHttp;
import dev.cinebloco.client.media.imports.ImportResult;
import dev.cinebloco.client.media.imports.Json;
import dev.cinebloco.client.media.imports.MusicSource;
import dev.cinebloco.screen.MediaItem;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

final class DeezerImporter {
    private static final Pattern LINK = Pattern.compile("deezer\\.com/(?:[a-z]{2}(?:-[a-z]{2})?/)?(track|album|playlist)/(\\d+)");

    private DeezerImporter() {
    }

    static ImportResult load(String url) throws IOException {
        String id;
        Matcher m;
        Object u = url.strip();
        if (!((String)u).startsWith("http")) {
            u = "https://" + (String)u;
        }
        if (((String)u).contains("link.deezer.com") || ((String)u).contains("deezer.page.link")) {
            u = ImportHttp.finalUrl((String)u);
        }
        if (!(m = LINK.matcher((CharSequence)u)).find()) {
            throw new IOException("link do Deezer n\u00e3o reconhecido");
        }
        String type = m.group(1);
        JsonObject o = JsonParser.parseString((String)ImportHttp.get("https://api.deezer.com/" + type + "/" + (id = m.group(2)))).getAsJsonObject();
        if (o.has("error")) {
            throw new IOException("o Deezer n\u00e3o achou esse link");
        }
        if (type.equals("track")) {
            JsonObject album = Json.obj(o, "album");
            String cover = album == null ? "" : Json.str(album, "cover_medium");
            String artist = DeezerImporter.artist(o);
            MediaItem it = ImportResult.searchItem(artist, Json.str(o, "title"), Json.num(o, "duration") * 1000L, cover, MusicSource.DEEZER);
            return new ImportResult(MusicSource.DEEZER, Json.str(o, "title"), artist, cover, List.of(it), 1);
        }
        String cover = type.equals("album") ? Json.str(o, "cover_medium") : Json.str(o, "picture_medium");
        ArrayList<MediaItem> items = new ArrayList<MediaItem>();
        JsonObject tracks = Json.obj(o, "tracks");
        int guard = 0;
        while (tracks != null && items.size() < 500 && guard++ < 20) {
            for (JsonElement e : tracks.getAsJsonArray("data")) {
                if (!e.isJsonObject() || items.size() >= 500) continue;
                JsonObject t = e.getAsJsonObject();
                JsonObject alb = Json.obj(t, "album");
                String thumb = alb != null ? Json.str(alb, "cover_medium") : (type.equals("album") ? cover : "");
                items.add(ImportResult.searchItem(DeezerImporter.artist(t), Json.str(t, "title"), Json.num(t, "duration") * 1000L, thumb, MusicSource.DEEZER));
            }
            String next = Json.str(tracks, "next");
            tracks = next.isEmpty() ? null : JsonParser.parseString((String)ImportHttp.get(next)).getAsJsonObject();
        }
        if (items.isEmpty()) {
            throw new IOException("lista vazia");
        }
        JsonObject creator = Json.obj(o, "creator");
        String sub = type.equals("album") ? DeezerImporter.artist(o) : (creator == null ? "" : Json.str(creator, "name"));
        long total = Json.num(o, "nb_tracks");
        return new ImportResult(MusicSource.DEEZER, Json.str(o, "title"), sub, cover, items, (int)Math.max(total, (long)items.size()));
    }

    private static String artist(JsonObject o) {
        JsonObject a = Json.obj(o, "artist");
        return a == null ? "" : Json.str(a, "name");
    }
}

