/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.google.gson.JsonArray
 *  com.google.gson.JsonElement
 *  com.google.gson.JsonObject
 *  com.google.gson.JsonParser
 *  com.google.gson.stream.JsonReader
 *  javax.annotation.Nullable
 */
package dev.cinebloco.client.media;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.google.gson.stream.JsonReader;
import dev.cinebloco.client.media.SafeHttp;
import dev.cinebloco.client.media.YtDlp;
import java.io.IOException;
import java.io.InputStream;
import java.io.Reader;
import java.io.StringReader;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.zip.GZIPInputStream;
import javax.annotation.Nullable;

final class PaginaDoVideo {
    private static final HttpClient WEB = HttpClient.newBuilder().followRedirects(HttpClient.Redirect.NEVER).connectTimeout(Duration.ofSeconds(8L)).build();
    private static final Pattern ID = Pattern.compile("[A-Za-z0-9_-]{11}");
    private static final Pattern DURACAO = Pattern.compile("\\d{1,2}(:\\d{2}){1,2}");
    private static final Pattern CATEGORIA = Pattern.compile("\"category\":\"([^\"]+)\"");
    private static final String VIDEO = "https://www.youtube.com/watch?v=";

    private PaginaDoVideo() {
    }

    static Lida ler(String id, String lang, String region) throws IOException {
        HttpResponse<InputStream> res;
        if (!ID.matcher(id).matches()) {
            throw new IOException("v\u00eddeo inv\u00e1lido");
        }
        String l = lang.isEmpty() ? "en" : lang;
        String hl = region.isEmpty() ? l : l + "-" + region;
        HttpRequest req = HttpRequest.newBuilder(URI.create(VIDEO + id + "&hl=" + hl + (String)(region.isEmpty() ? "" : "&gl=" + region))).timeout(Duration.ofSeconds(15L)).header("User-Agent", "CineBloco/1.0 (Minecraft)").header("Accept-Language", hl + "," + l + ";q=0.9").header("Accept-Encoding", "gzip").GET().build();
        try {
            res = WEB.send(req, HttpResponse.BodyHandlers.ofInputStream());
        }
        catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new IOException("interrompido");
        }
        if (res.statusCode() != 200) {
            res.body().close();
            throw new IOException("HTTP " + res.statusCode());
        }
        InputStream in = res.body();
        if (res.headers().firstValue("content-encoding").orElse("").toLowerCase(Locale.ROOT).contains("gzip")) {
            in = new GZIPInputStream(in);
        }
        return PaginaDoVideo.ler(new String(SafeHttp.readAll(in, 0x1000000), StandardCharsets.UTF_8), id);
    }

    static Lida ler(String html, String id) throws IOException {
        JsonElement dados = PaginaDoVideo.json(html, "ytInitialData");
        if (dados == null) {
            throw new IOException("a p\u00e1gina do v\u00eddeo veio sem os dados");
        }
        ArrayList<YtDlp.SearchHit> out = new ArrayList<YtDlp.SearchHit>();
        HashSet<String> vistos = new HashSet<String>();
        vistos.add(id);
        boolean[] mix = new boolean[]{false};
        JsonElement lado = PaginaDoVideo.caminho(dados, "contents", "twoColumnWatchNextResults", "secondaryResults");
        if (lado != null) {
            PaginaDoVideo.coletar(lado, id, out, vistos, mix, 0);
        }
        int p = html.indexOf("ytInitialPlayerResponse");
        Matcher m = CATEGORIA.matcher(html);
        String cat = p >= 0 && m.find(p) ? m.group(1) : "";
        return new Lida("Music".equals(cat) || mix[0], out);
    }

    @Nullable
    private static JsonElement json(String html, String nome) {
        int i = html.indexOf("var " + nome + " = ");
        if (i < 0) {
            i = html.indexOf("window[\"" + nome + "\"] = ");
        }
        if (i < 0) {
            return null;
        }
        if ((i = html.indexOf(123, i)) < 0) {
            return null;
        }
        try {
            JsonReader r = new JsonReader((Reader)new StringReader(html.substring(i)));
            r.setLenient(true);
            return JsonParser.parseReader((JsonReader)r);
        }
        catch (RuntimeException e) {
            return null;
        }
    }

    private static void coletar(JsonElement e, String id, List<YtDlp.SearchHit> out, Set<String> vistos, boolean[] mix, int prof) {
        if (prof > 40 || out.size() >= 40) {
            return;
        }
        if (e.isJsonArray()) {
            for (JsonElement f : e.getAsJsonArray()) {
                PaginaDoVideo.coletar(f, id, out, vistos, mix, prof + 1);
            }
            return;
        }
        if (!e.isJsonObject()) {
            return;
        }
        JsonObject o = e.getAsJsonObject();
        JsonElement l = o.get("lockupViewModel");
        if (l != null && l.isJsonObject()) {
            PaginaDoVideo.lockup(l.getAsJsonObject(), id, out, vistos, mix);
            return;
        }
        JsonElement c = o.get("compactVideoRenderer");
        if (c != null && c.isJsonObject()) {
            PaginaDoVideo.compacto(c.getAsJsonObject(), out, vistos);
            return;
        }
        for (Map.Entry f : o.entrySet()) {
            PaginaDoVideo.coletar((JsonElement)f.getValue(), id, out, vistos, mix, prof + 1);
        }
    }

    private static void lockup(JsonObject l, String id, List<YtDlp.SearchHit> out, Set<String> vistos, boolean[] mix) {
        JsonArray partes;
        JsonElement jsonElement;
        JsonArray a;
        String tipo = PaginaDoVideo.texto((JsonElement)l, "contentType");
        String cid = PaginaDoVideo.texto((JsonElement)l, "contentId");
        if (tipo.equals("LOCKUP_CONTENT_TYPE_PLAYLIST") && cid.equals("RD" + id)) {
            mix[0] = true;
            return;
        }
        if (!(tipo.equals("LOCKUP_CONTENT_TYPE_VIDEO") && ID.matcher(cid).matches() && vistos.add(cid))) {
            return;
        }
        JsonElement md = PaginaDoVideo.caminho((JsonElement)l, "metadata", "lockupMetadataViewModel");
        String titulo = PaginaDoVideo.texto(PaginaDoVideo.caminho(md, "title"), "content");
        String canal = "";
        JsonElement linhas = PaginaDoVideo.caminho(md, "metadata", "contentMetadataViewModel", "metadataRows");
        if (linhas instanceof JsonArray && !(a = (JsonArray)linhas).isEmpty() && (jsonElement = PaginaDoVideo.caminho(a.get(0), "metadataParts")) instanceof JsonArray && !(partes = (JsonArray)jsonElement).isEmpty()) {
            canal = PaginaDoVideo.texto(PaginaDoVideo.caminho(partes.get(0), "text"), "content");
        }
        ArrayList<JsonObject> etiquetas = new ArrayList<JsonObject>();
        PaginaDoVideo.achar(l.get("contentImage"), "thumbnailBadgeViewModel", etiquetas, 0);
        long ms = 0L;
        for (JsonObject b : etiquetas) {
            if (PaginaDoVideo.texto((JsonElement)b, "badgeStyle").contains("LIVE")) {
                return;
            }
            String t = PaginaDoVideo.texto((JsonElement)b, "text");
            if (ms != 0L || !DURACAO.matcher(t).matches()) continue;
            ms = PaginaDoVideo.duracao(t);
        }
        if (ms > 0L && !titulo.isBlank()) {
            out.add(new YtDlp.SearchHit(VIDEO + cid, titulo.strip(), ms, canal.strip()));
        }
    }

    private static void compacto(JsonObject c, List<YtDlp.SearchHit> out, Set<String> vistos) {
        String dur;
        String cid = PaginaDoVideo.texto((JsonElement)c, "videoId");
        if (!ID.matcher(cid).matches() || !vistos.add(cid)) {
            return;
        }
        String titulo = PaginaDoVideo.runs(c.get("title"), false);
        String canal = PaginaDoVideo.runs(c.get("longBylineText"), true);
        if (canal.isBlank()) {
            canal = PaginaDoVideo.runs(c.get("shortBylineText"), true);
        }
        if (DURACAO.matcher(dur = PaginaDoVideo.runs(c.get("lengthText"), false)).matches() && !titulo.isBlank()) {
            out.add(new YtDlp.SearchHit(VIDEO + cid, titulo.strip(), PaginaDoVideo.duracao(dur), canal.strip()));
        }
    }

    private static long duracao(String t) {
        long s = 0L;
        for (String p : t.split(":")) {
            s = s * 60L + (long)Integer.parseInt(p);
        }
        return s * 1000L;
    }

    private static String runs(@Nullable JsonElement e, boolean primeiro) {
        if (!(e instanceof JsonObject)) {
            return "";
        }
        JsonObject o = (JsonObject)e;
        String s = PaginaDoVideo.texto((JsonElement)o, "simpleText");
        if (!s.isEmpty()) {
            return s;
        }
        JsonElement jsonElement = o.get("runs");
        if (!(jsonElement instanceof JsonArray)) {
            return "";
        }
        JsonArray a = (JsonArray)jsonElement;
        StringBuilder b = new StringBuilder();
        for (JsonElement r : a) {
            b.append(PaginaDoVideo.texto(r, "text"));
            if (!primeiro) continue;
            break;
        }
        return b.toString();
    }

    @Nullable
    private static JsonElement caminho(@Nullable JsonElement e, String ... chaves) {
        for (String k : chaves) {
            if (!(e instanceof JsonObject)) {
                return null;
            }
            JsonObject o = (JsonObject)e;
            e = o.get(k);
        }
        return e;
    }

    private static String texto(@Nullable JsonElement e, String k) {
        JsonElement jsonElement;
        if (e instanceof JsonObject) {
            JsonObject o = (JsonObject)e;
            jsonElement = o.get(k);
        } else {
            jsonElement = null;
        }
        JsonElement v = jsonElement;
        return v != null && v.isJsonPrimitive() ? v.getAsString() : "";
    }

    private static void achar(@Nullable JsonElement e, String chave, List<JsonObject> out, int prof) {
        block5: {
            block4: {
                if (e == null || prof > 30) {
                    return;
                }
                if (!e.isJsonArray()) break block4;
                for (JsonElement f : e.getAsJsonArray()) {
                    PaginaDoVideo.achar(f, chave, out, prof + 1);
                }
                break block5;
            }
            if (!e.isJsonObject()) break block5;
            for (Map.Entry f : e.getAsJsonObject().entrySet()) {
                if (((String)f.getKey()).equals(chave) && ((JsonElement)f.getValue()).isJsonObject()) {
                    out.add(((JsonElement)f.getValue()).getAsJsonObject());
                    continue;
                }
                PaginaDoVideo.achar((JsonElement)f.getValue(), chave, out, prof + 1);
            }
        }
    }

    record Lida(boolean musica, List<YtDlp.SearchHit> videos) {
    }
}

