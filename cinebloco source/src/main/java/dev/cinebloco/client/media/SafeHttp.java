/*
 * Decompiled with CFR 0.152.
 */
package dev.cinebloco.client.media;

import dev.cinebloco.client.ClientPolicy;
import dev.cinebloco.files.FileRef;
import dev.cinebloco.security.UrlPolicy;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.Locale;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicInteger;

public final class SafeHttp {
    public static final String USER_AGENT = "CineBloco/1.0 (Minecraft)";
    private static final AtomicInteger THREADS = new AtomicInteger();
    public static final ExecutorService IO = Executors.newFixedThreadPool(3, r -> {
        Thread t = new Thread(r, "CineBloco-IO-" + THREADS.incrementAndGet());
        t.setDaemon(true);
        return t;
    });
    private static final HttpClient CLIENT = HttpClient.newBuilder().followRedirects(HttpClient.Redirect.NEVER).connectTimeout(Duration.ofSeconds(8L)).build();

    private SafeHttp() {
    }

    public static Opened open(String url) throws IOException {
        if (FileRef.is(url)) {
            throw new IOException("arquivo do servidor n\u00e3o vem por HTTP");
        }
        String current = url;
        boolean art = false;
        for (int hop = 0; hop < 6; ++hop) {
            String loc;
            HttpResponse<InputStream> res;
            UrlPolicy.Check c = UrlPolicy.checkSyntax(current);
            if (c.status() != UrlPolicy.Status.OK) {
                throw new IOException("link recusado (" + c.status() + ")");
            }
            if (hop == 0) {
                art = ClientPolicy.isArtHost(c.host());
            }
            if (!(hop <= 0 || ClientPolicy.hostAllowed(c.host()) || art && ClientPolicy.isArtHost(c.host()))) {
                throw new IOException("redirecionou para um site fora da whitelist: " + c.host());
            }
            HttpRequest req = HttpRequest.newBuilder(URI.create(c.url())).timeout(Duration.ofSeconds(20L)).header("User-Agent", USER_AGENT).header("Accept", "image/*,video/*,audio/*;q=0.9,*/*;q=0.5").GET().build();
            try {
                res = CLIENT.send(req, HttpResponse.BodyHandlers.ofInputStream());
            }
            catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                throw new IOException("interrompido");
            }
            int code = res.statusCode();
            if (code >= 300 && code < 400) {
                loc = res.headers().firstValue("location").orElse(null);
                res.body().close();
                if (loc == null) {
                    throw new IOException("redirecionamento sem destino");
                }
            } else {
                if (code >= 400) {
                    res.body().close();
                    throw new IOException("HTTP " + code);
                }
                return new Opened(res, current);
            }
            current = URI.create(c.url()).resolve(loc).toString();
        }
        throw new IOException("redirecionamentos demais");
    }

    public static byte[] readAll(InputStream in, int maxBytes) throws IOException {
        try (InputStream inputStream = in;){
            int n;
            ByteArrayOutputStream out = new ByteArrayOutputStream(65536);
            byte[] buf = new byte[65536];
            int total = 0;
            while ((n = in.read(buf)) > 0) {
                if ((total += n) > maxBytes) {
                    throw new IOException("arquivo grande demais (m\u00e1x. " + (maxBytes >> 20) + " MB)");
                }
                out.write(buf, 0, n);
            }
            byte[] byArray = out.toByteArray();
            return byArray;
        }
    }

    public record Opened(HttpResponse<InputStream> response, String finalUrl) {
        public String contentType() {
            return this.response.headers().firstValue("content-type").orElse("").toLowerCase(Locale.ROOT);
        }
    }
}

