/*
 * Decompiled with CFR 0.152.
 */
package dev.cinebloco.client.media;

import dev.cinebloco.client.media.MediaUrls;
import dev.cinebloco.client.media.SafeHttp;
import java.io.InputStream;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ConcurrentHashMap;

public final class MediaProbe {
    private static final Map<String, CompletableFuture<MediaUrls.Kind>> CACHE = new ConcurrentHashMap<String, CompletableFuture<MediaUrls.Kind>>();

    private MediaProbe() {
    }

    public static CompletableFuture<MediaUrls.Kind> classify(String url) {
        MediaUrls.Kind guess = MediaUrls.guess(url);
        if (guess != null) {
            return CompletableFuture.completedFuture(guess);
        }
        return CACHE.computeIfAbsent(url, u -> CompletableFuture.supplyAsync(() -> MediaProbe.probe(u), SafeHttp.IO));
    }

    private static MediaUrls.Kind probe(String url) {
        try {
            int n;
            SafeHttp.Opened o = SafeHttp.open(url);
            String ct = o.contentType();
            byte[] head = new byte[16];
            try (InputStream in = o.response().body();){
                n = in.readNBytes(head, 0, head.length);
            }
            if (ct.startsWith("image/") && !ct.contains("webp") && !ct.contains("svg")) {
                return MediaUrls.Kind.IMAGE;
            }
            if (n >= 4 && MediaProbe.isImageMagic(head)) {
                return MediaUrls.Kind.IMAGE;
            }
        }
        catch (Exception exception) {
            // empty catch block
        }
        return MediaUrls.Kind.VIDEO;
    }

    private static boolean isImageMagic(byte[] b) {
        boolean png = (b[0] & 0xFF) == 137 && b[1] == 80 && b[2] == 78 && b[3] == 71;
        boolean jpg = (b[0] & 0xFF) == 255 && (b[1] & 0xFF) == 216;
        boolean gif = b[0] == 71 && b[1] == 73 && b[2] == 70;
        boolean bmp = b[0] == 66 && b[1] == 77;
        return png || jpg || gif || bmp;
    }

    public static void clear() {
        CACHE.clear();
    }
}

