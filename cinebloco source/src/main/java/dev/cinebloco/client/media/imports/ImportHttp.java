/*
 * Decompiled with CFR 0.152.
 */
package dev.cinebloco.client.media.imports;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.Locale;
import java.util.Set;

final class ImportHttp {
    private static final int MAX_BYTES = 0x800000;
    private static final Set<String> HOSTS = Set.of("open.spotify.com", "api.spotify.com", "accounts.spotify.com", "spotify.link", "music.apple.com", "itunes.apple.com", "api.deezer.com", "www.deezer.com", "deezer.com", "link.deezer.com", "deezer.page.link");
    private static final String UA = "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/130.0 Safari/537.36";
    private static final HttpClient HTTP = HttpClient.newBuilder().followRedirects(HttpClient.Redirect.NORMAL).connectTimeout(Duration.ofSeconds(10L)).build();

    private ImportHttp() {
    }

    static String get(String url) throws IOException {
        return ImportHttp.get(url, null);
    }

    static String get(String url, String bearer) throws IOException {
        HttpResponse<InputStream> r = ImportHttp.send(HttpRequest.newBuilder(ImportHttp.check(url)), bearer);
        return ImportHttp.read(r);
    }

    static String postForm(String url, String body, String basicAuth) throws IOException {
        HttpRequest.Builder b = HttpRequest.newBuilder(ImportHttp.check(url)).header("Content-Type", "application/x-www-form-urlencoded").header("Authorization", "Basic " + basicAuth).POST(HttpRequest.BodyPublishers.ofString(body));
        return ImportHttp.read(ImportHttp.send(b, null));
    }

    static String finalUrl(String url) throws IOException {
        HttpResponse<InputStream> r = ImportHttp.send(HttpRequest.newBuilder(ImportHttp.check(url)), null);
        try (InputStream ignored = r.body();){
            String string = r.uri().toString();
            return string;
        }
    }

    private static URI check(String url) throws IOException {
        String host;
        URI uri = URI.create(url);
        String string = host = uri.getHost() == null ? "" : uri.getHost().toLowerCase(Locale.ROOT);
        if (!"https".equals(uri.getScheme()) || !HOSTS.contains(host)) {
            throw new IOException("site n\u00e3o permitido: " + host);
        }
        return uri;
    }

    private static HttpResponse<InputStream> send(HttpRequest.Builder b, String bearer) throws IOException {
        b.timeout(Duration.ofSeconds(20L)).header("User-Agent", UA).header("Accept-Language", "en-US,en;q=0.8");
        if (bearer != null) {
            b.header("Authorization", "Bearer " + bearer);
        }
        try {
            String host;
            HttpResponse<InputStream> r = HTTP.send(b.build(), HttpResponse.BodyHandlers.ofInputStream());
            String string = host = r.uri().getHost() == null ? "" : r.uri().getHost().toLowerCase(Locale.ROOT);
            if (!HOSTS.contains(host)) {
                r.body().close();
                throw new IOException("redirecionou para fora: " + host);
            }
            if (r.statusCode() >= 400) {
                r.body().close();
                throw new IOException("o site respondeu " + r.statusCode());
            }
            return r;
        }
        catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new IOException("interrompido");
        }
    }

    private static String read(HttpResponse<InputStream> r) throws IOException {
        try (InputStream in = r.body();){
            int n;
            ByteArrayOutputStream out = new ByteArrayOutputStream();
            byte[] buf = new byte[16384];
            while ((n = in.read(buf)) > 0) {
                out.write(buf, 0, n);
                if (out.size() <= 0x800000) continue;
                throw new IOException("resposta grande demais");
            }
            String string = out.toString(StandardCharsets.UTF_8);
            return string;
        }
    }
}

