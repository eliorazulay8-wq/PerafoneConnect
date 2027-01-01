/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.google.gson.JsonArray
 *  com.google.gson.JsonElement
 *  com.google.gson.JsonObject
 *  com.google.gson.JsonParser
 */
package dev.cinebloco.client.media.imports;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import dev.cinebloco.CineBloco;
import dev.cinebloco.client.media.imports.ImportHttp;
import dev.cinebloco.client.media.imports.ImportResult;
import dev.cinebloco.client.media.imports.Json;
import dev.cinebloco.client.media.imports.MusicSource;
import dev.cinebloco.config.CBConfig;
import dev.cinebloco.screen.MediaItem;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Base64;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

final class SpotifyImporter {
    private static final Pattern LINK = Pattern.compile("(?:open\\.spotify\\.com/(?:intl-[a-zA-Z-]+/)?(?:embed/)?|spotify:)(track|album|playlist|artist)[/:]([A-Za-z0-9]{10,40})");
    private static final Pattern NEXT_DATA = Pattern.compile("<script id=\"__NEXT_DATA__\" type=\"application/json\">(.*?)</script>", 32);
    private static volatile String token;
    private static volatile long tokenExpires;

    private SpotifyImporter() {
    }

    static ImportResult load(String url) throws IOException {
        Matcher m;
        String u = url.strip();
        if (u.contains("spotify.link/")) {
            u = ImportHttp.finalUrl((String)(u.startsWith("http") ? u : "https://" + u));
        }
        if (!(m = LINK.matcher(u)).find()) {
            throw new IOException("link do Spotify n\u00e3o reconhecido");
        }
        String type = m.group(1);
        String id = m.group(2);
        if (SpotifyImporter.hasApiKeys() && (type.equals("playlist") || type.equals("album"))) {
            try {
                return SpotifyImporter.api(type, id);
            }
            catch (Exception e) {
                CineBloco.LOG.warn("[CineBloco] API do Spotify falhou ({}); usando a p\u00e1gina p\u00fablica", (Object)e.getMessage());
            }
        }
        return SpotifyImporter.embed(type, id);
    }

    private static ImportResult embed(String type, String id) throws IOException {
        String html = ImportHttp.get("https://open.spotify.com/embed/" + type + "/" + id);
        Matcher m = NEXT_DATA.matcher(html);
        if (!m.find()) {
            throw new IOException("o Spotify n\u00e3o devolveu a lista (p\u00e1gina mudou?)");
        }
        JsonObject ent = JsonParser.parseString((String)m.group(1)).getAsJsonObject().getAsJsonObject("props").getAsJsonObject("pageProps").getAsJsonObject("state").getAsJsonObject("data").getAsJsonObject("entity");
        String name = Json.str(ent, "name");
        if (name.isEmpty()) {
            name = Json.str(ent, "title");
        }
        String cover = SpotifyImporter.cover(ent);
        ArrayList<MediaItem> items = new ArrayList<MediaItem>();
        if (type.equals("track")) {
            String artists = SpotifyImporter.artists(ent);
            items.add(ImportResult.searchItem(artists, name, Json.num(ent, "duration"), cover, MusicSource.SPOTIFY));
            return new ImportResult(MusicSource.SPOTIFY, name, artists, cover, items, 1);
        }
        JsonArray list = ent.has("trackList") && ent.get("trackList").isJsonArray() ? ent.getAsJsonArray("trackList") : new JsonArray();
        for (JsonElement e : list) {
            if (!e.isJsonObject() || items.size() >= 500) continue;
            JsonObject t = e.getAsJsonObject();
            items.add(ImportResult.searchItem(Json.str(t, "subtitle"), Json.str(t, "title"), Json.num(t, "duration"), type.equals("album") ? cover : "", MusicSource.SPOTIFY));
        }
        if (items.isEmpty()) {
            throw new IOException("lista vazia (playlist privada?)");
        }
        String sub = type.equals("artist") ? "Top m\u00fasicas" : SpotifyImporter.artists(ent);
        return new ImportResult(MusicSource.SPOTIFY, name, sub, cover, items, items.size());
    }

    private static String artists(JsonObject ent) {
        if (ent.has("artists") && ent.get("artists").isJsonArray()) {
            ArrayList<String> names = new ArrayList<String>();
            for (JsonElement a : ent.getAsJsonArray("artists")) {
                if (!a.isJsonObject()) continue;
                names.add(Json.str(a.getAsJsonObject(), "name"));
            }
            if (!names.isEmpty()) {
                return String.join((CharSequence)", ", names);
            }
        }
        return Json.str(ent, "subtitle");
    }

    private static String cover(JsonObject ent) {
        JsonArray list = null;
        String widthKey = "width";
        JsonObject ca = Json.obj(ent, "coverArt");
        if (ca != null && ca.has("sources") && ca.get("sources").isJsonArray()) {
            list = ca.getAsJsonArray("sources");
        } else {
            JsonObject vi = Json.obj(ent, "visualIdentity");
            if (vi != null && vi.has("image") && vi.get("image").isJsonArray()) {
                list = vi.getAsJsonArray("image");
                widthKey = "maxWidth";
            }
        }
        if (list == null) {
            return "";
        }
        String best = "";
        long bestDiff = Long.MAX_VALUE;
        for (JsonElement s : list) {
            if (!s.isJsonObject()) continue;
            String url = Json.str(s.getAsJsonObject(), "url");
            long w = Json.num(s.getAsJsonObject(), widthKey);
            long diff = Math.abs((w <= 0L ? 300L : w) - 300L);
            if (url.isEmpty() || diff >= bestDiff) continue;
            best = url;
            bestDiff = diff;
        }
        return best;
    }

    private static boolean hasApiKeys() {
        return !CBConfig.safe(CBConfig.SPOTIFY_CLIENT_ID, "").isBlank() && !CBConfig.safe(CBConfig.SPOTIFY_CLIENT_SECRET, "").isBlank();
    }

    private static synchronized String token() throws IOException {
        if (token != null && System.currentTimeMillis() < tokenExpires) {
            return token;
        }
        String creds = ((String)CBConfig.SPOTIFY_CLIENT_ID.get()).strip() + ":" + ((String)CBConfig.SPOTIFY_CLIENT_SECRET.get()).strip();
        String auth = Base64.getEncoder().encodeToString(creds.getBytes(StandardCharsets.UTF_8));
        JsonObject o = JsonParser.parseString((String)ImportHttp.postForm("https://accounts.spotify.com/api/token", "grant_type=client_credentials", auth)).getAsJsonObject();
        token = Json.str(o, "access_token");
        tokenExpires = System.currentTimeMillis() + Math.max(60L, Json.num(o, "expires_in") - 60L) * 1000L;
        if (token.isEmpty()) {
            throw new IOException("Spotify recusou o Client ID/Secret");
        }
        return token;
    }

    private static ImportResult api(String type, String id) throws IOException {
        String tok = SpotifyImporter.token();
        JsonObject head = JsonParser.parseString((String)ImportHttp.get("https://api.spotify.com/v1/" + type + "s/" + id + "?fields=name,images,owner(display_name),artists(name),tracks(total)", tok)).getAsJsonObject();
        String name = Json.str(head, "name");
        String cover = "";
        if (head.has("images") && head.get("images").isJsonArray() && !head.getAsJsonArray("images").isEmpty()) {
            JsonArray imgs = head.getAsJsonArray("images");
            cover = Json.str(imgs.get(Math.min(1, imgs.size() - 1)).getAsJsonObject(), "url");
        }
        ArrayList<MediaItem> items = new ArrayList<MediaItem>();
        String next = "https://api.spotify.com/v1/" + type + "s/" + id + "/tracks?limit=" + (type.equals("album") ? 50 : 100);
        int total = 0;
        while (next != null && !next.isEmpty() && items.size() < 500) {
            JsonObject page = JsonParser.parseString((String)ImportHttp.get(next, tok)).getAsJsonObject();
            total = (int)Json.num(page, "total");
            for (JsonElement e : page.getAsJsonArray("items")) {
                JsonObject t;
                if (!e.isJsonObject() || items.size() >= 500) continue;
                JsonObject jsonObject = t = e.getAsJsonObject().has("track") ? e.getAsJsonObject().getAsJsonObject("track") : e.getAsJsonObject();
                if (t == null) continue;
                items.add(ImportResult.searchItem(SpotifyImporter.artists(t), Json.str(t, "name"), Json.num(t, "duration_ms"), type.equals("album") ? cover : "", MusicSource.SPOTIFY));
            }
            next = page.has("next") && !page.get("next").isJsonNull() ? page.get("next").getAsString() : null;
        }
        if (items.isEmpty()) {
            throw new IOException("lista vazia");
        }
        String sub = head.has("owner") && head.get("owner").isJsonObject() ? Json.str(head.getAsJsonObject("owner"), "display_name") : SpotifyImporter.artists(head);
        return new ImportResult(MusicSource.SPOTIFY, name, sub, cover, items, Math.max(total, items.size()));
    }
}

