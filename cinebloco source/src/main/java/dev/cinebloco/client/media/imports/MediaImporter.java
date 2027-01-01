/*
 * Decompiled with CFR 0.152.
 */
package dev.cinebloco.client.media.imports;

import dev.cinebloco.client.media.MediaUrls;
import dev.cinebloco.client.media.YtDlp;
import dev.cinebloco.client.media.imports.AppleMusicImporter;
import dev.cinebloco.client.media.imports.DeezerImporter;
import dev.cinebloco.client.media.imports.ImportResult;
import dev.cinebloco.client.media.imports.MusicSource;
import dev.cinebloco.client.media.imports.SpotifyImporter;
import dev.cinebloco.screen.MediaItem;
import java.io.IOException;
import java.net.URI;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CompletionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public final class MediaImporter {
    private static final ExecutorService EXEC = Executors.newFixedThreadPool(2, r -> {
        Thread t = new Thread(r, "CineBloco-importar");
        t.setDaemon(true);
        return t;
    });

    private MediaImporter() {
    }

    public static CompletableFuture<ImportResult> load(String url) {
        MusicSource src = MusicSource.detect(url);
        return CompletableFuture.supplyAsync(() -> {
            try {
                return MediaImporter.loadNow(url.strip(), src);
            }
            catch (IOException e) {
                throw new CompletionException(e);
            }
        }, EXEC);
    }

    private static ImportResult loadNow(String url, MusicSource src) throws IOException {
        switch (src) {
            case SPOTIFY: {
                return SpotifyImporter.load(url);
            }
            case APPLE: {
                return AppleMusicImporter.load(url);
            }
            case DEEZER: {
                return DeezerImporter.load(url);
            }
        }
        if (YtDlp.needsResolver(url)) {
            return MediaImporter.fromYtDlp(url, src);
        }
        String name = MediaImporter.fileName(url);
        return new ImportResult(src, name, MediaImporter.host(url), "", List.of(new MediaItem(url, name, 0L, "", src.id)), 1);
    }

    private static ImportResult fromYtDlp(String url, MusicSource src) throws IOException {
        try {
            if (MediaUrls.isPlaylist(url) || MediaImporter.isCollection(url)) {
                List<YtDlp.PlaylistEntry> entries = YtDlp.expandPlaylist(url, 500).join();
                ArrayList<MediaItem> items = new ArrayList<MediaItem>(entries.size());
                for (YtDlp.PlaylistEntry e : entries) {
                    items.add(new MediaItem(e.url(), e.title(), e.durationMs(), YtDlp.knownThumb(e.url()), src.id));
                }
                YtDlp.PlaylistEntry first = entries.get(0);
                String title = first.playlistTitle().isBlank() ? src.label : first.playlistTitle();
                String thumb = ((MediaItem)items.get(0)).thumb();
                return new ImportResult(src, title, src.label, thumb, items, Math.max(first.playlistCount(), items.size()));
            }
            YtDlp.Meta m = YtDlp.metadata(url).join();
            String title = m.title().isBlank() ? MediaImporter.fileName(url) : m.title();
            MediaItem it = new MediaItem(url, title, m.durationMs(), m.thumb(), src.id);
            return new ImportResult(src, title, m.live() ? "AO VIVO" : src.label, m.thumb(), List.of(it), 1);
        }
        catch (CompletionException e) {
            Throwable c = e.getCause() != null ? e.getCause() : e;
            throw new IOException(c.getMessage() == null ? c.toString() : c.getMessage());
        }
    }

    private static boolean isCollection(String url) {
        String low = url.toLowerCase(Locale.ROOT);
        return low.contains("music.youtube.com/browse/") || low.contains("/sets/") || low.contains(".bandcamp.com/album/");
    }

    private static String fileName(String url) {
        try {
            String path = URI.create(url).getPath();
            String n = path == null ? "" : path.substring(path.lastIndexOf(47) + 1);
            n = URLDecoder.decode(n, StandardCharsets.UTF_8);
            int dot = n.lastIndexOf(46);
            if (dot > 0) {
                n = n.substring(0, dot);
            }
            return (n = n.replace('_', ' ').strip()).isEmpty() ? MediaImporter.host(url) : n;
        }
        catch (Exception e) {
            return url;
        }
    }

    private static String host(String url) {
        try {
            String h = URI.create(url).getHost();
            return h == null ? "" : h.replaceFirst("^www\\.", "");
        }
        catch (Exception e) {
            return "";
        }
    }
}

