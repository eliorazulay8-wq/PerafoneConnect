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
import dev.cinebloco.client.media.imports.ImportHttp;
import dev.cinebloco.client.media.imports.ImportResult;
import dev.cinebloco.client.media.imports.Json;
import dev.cinebloco.client.media.imports.MusicSource;
import dev.cinebloco.screen.MediaItem;
import java.io.IOException;
import java.util.ArrayList;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

final class AppleMusicImporter {
    private static final Pattern DATA = Pattern.compile("<script type=\"application/json\" id=\"serialized-server-data\">(.*?)</script>", 32);
    private static final Pattern TRACK_ID = Pattern.compile("[?&]i=(\\d+)");

    private AppleMusicImporter() {
    }

    static ImportResult load(String url) throws IOException {
        Object u = url.strip();
        if (!((String)u).startsWith("http")) {
            u = "https://" + (String)u;
        }
        if (!((String)u).contains("music.apple.com/")) {
            throw new IOException("link do Apple Music n\u00e3o reconhecido");
        }
        Matcher ti = TRACK_ID.matcher((CharSequence)u);
        String onlyTrack = ti.find() ? ti.group(1) : null;
        String html = ImportHttp.get((String)u);
        Matcher m = DATA.matcher(html);
        if (!m.find()) {
            throw new IOException("o Apple Music n\u00e3o devolveu a lista (p\u00e1gina mudou?)");
        }
        JsonElement root = JsonParser.parseString((String)m.group(1));
        JsonArray sections = AppleMusicImporter.sections(root);
        if (sections == null) {
            throw new IOException("lista n\u00e3o encontrada na p\u00e1gina");
        }
        String title = "";
        String subtitle = "";
        String cover = "";
        ArrayList<MediaItem> items = new ArrayList<MediaItem>();
        for (JsonElement s : sections) {
            JsonArray its;
            if (!s.isJsonObject()) continue;
            JsonObject sec = s.getAsJsonObject();
            String kind = Json.str(sec, "itemKind");
            JsonArray jsonArray = its = sec.has("items") && sec.get("items").isJsonArray() ? sec.getAsJsonArray("items") : new JsonArray();
            if (kind.contains("HeaderLockup") && !its.isEmpty() && its.get(0).isJsonObject()) {
                JsonObject h = its.get(0).getAsJsonObject();
                title = Json.str(h, "title");
                subtitle = AppleMusicImporter.firstLink(h);
                cover = AppleMusicImporter.artwork(h);
                continue;
            }
            if (!kind.equals("trackLockup")) continue;
            for (JsonElement e : its) {
                if (!e.isJsonObject() || items.size() >= 500) continue;
                JsonObject t = e.getAsJsonObject();
                if (onlyTrack != null && !t.toString().contains(onlyTrack)) continue;
                String artist = Json.str(t, "artistName");
                if (artist.isEmpty()) {
                    artist = AppleMusicImporter.firstLink(t);
                }
                String thumb = AppleMusicImporter.artwork(t);
                items.add(ImportResult.searchItem(artist, Json.str(t, "title"), Json.num(t, "duration"), thumb.isEmpty() ? cover : thumb, MusicSource.APPLE));
            }
        }
        if (items.isEmpty()) {
            throw new IOException("nenhuma faixa encontrada (link privado?)");
        }
        if (onlyTrack != null && items.size() == 1) {
            MediaItem it = (MediaItem)items.get(0);
            return new ImportResult(MusicSource.APPLE, it.title(), subtitle, cover, items, 1);
        }
        return new ImportResult(MusicSource.APPLE, title, subtitle, cover, items, items.size());
    }

    private static JsonArray sections(JsonElement root) {
        try {
            JsonElement data = root.isJsonObject() ? root.getAsJsonObject().get("data") : root;
            JsonObject first = data.getAsJsonArray().get(0).getAsJsonObject();
            return first.getAsJsonObject("data").getAsJsonArray("sections");
        }
        catch (Exception e) {
            return null;
        }
    }

    private static String firstLink(JsonObject o) {
        if (!o.has("subtitleLinks") || !o.get("subtitleLinks").isJsonArray()) {
            return "";
        }
        ArrayList<String> names = new ArrayList<String>();
        for (JsonElement l : o.getAsJsonArray("subtitleLinks")) {
            if (!l.isJsonObject()) continue;
            names.add(Json.str(l.getAsJsonObject(), "title"));
        }
        return String.join((CharSequence)", ", names);
    }

    private static String artwork(JsonObject o) {
        String tpl;
        JsonObject art = Json.obj(o, "artwork");
        JsonObject dict = art == null ? null : Json.obj(art, "dictionary");
        String string = tpl = dict == null ? "" : Json.str(dict, "url");
        if (tpl.isEmpty()) {
            return "";
        }
        return tpl.replace("{w}", "300").replace("{h}", "300").replace("{c}", "bb").replace("{f}", "jpg");
    }
}

