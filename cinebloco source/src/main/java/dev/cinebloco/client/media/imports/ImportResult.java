/*
 * Decompiled with CFR 0.152.
 */
package dev.cinebloco.client.media.imports;

import dev.cinebloco.client.media.imports.MusicSource;
import dev.cinebloco.screen.MediaItem;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.List;

public record ImportResult(MusicSource source, String title, String subtitle, String thumb, List<MediaItem> items, int total) {
    public boolean collection() {
        return this.items.size() > 1 || this.total > 1;
    }

    public static MediaItem searchItem(String artist, String title, long durationMs, String thumb, MusicSource source) {
        String a = artist == null ? "" : artist.replace('\u00a0', ' ').strip();
        String t = title == null ? "" : title.replace('\u00a0', ' ').strip();
        String q = a.isEmpty() ? t : a + " - " + t;
        String url = "https://music.youtube.com/search?q=" + URLEncoder.encode(q, StandardCharsets.UTF_8).replace("+", "%20") + (String)(durationMs > 0L ? "&cbd=" + Math.round((double)durationMs / 1000.0) : "");
        return new MediaItem(url, ImportResult.display(t, a), durationMs, thumb, source.id);
    }

    public static String display(String title, String artist) {
        return artist == null || artist.isBlank() ? title : title + " \u2014 " + artist;
    }
}

