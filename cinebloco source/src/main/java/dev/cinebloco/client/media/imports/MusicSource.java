/*
 * Decompiled with CFR 0.152.
 */
package dev.cinebloco.client.media.imports;

import java.net.URI;
import java.util.Locale;

public enum MusicSource {
    YOUTUBE("youtube", "YouTube"),
    YTMUSIC("ytmusic", "YouTube Music"),
    SPOTIFY("spotify", "Spotify"),
    APPLE("applemusic", "Apple Music"),
    DEEZER("deezer", "Deezer"),
    SOUNDCLOUD("soundcloud", "SoundCloud"),
    TWITCH("twitch", "Twitch"),
    DIRECT("link", "Arquivo"),
    OTHER("site", "Site");

    public final String id;
    public final String label;

    private MusicSource(String id, String label) {
        this.id = id;
        this.label = label;
    }

    public static MusicSource byId(String id) {
        for (MusicSource s : MusicSource.values()) {
            if (!s.id.equals(id)) continue;
            return s;
        }
        return OTHER;
    }

    public static MusicSource detect(String url) {
        if (url == null) {
            return OTHER;
        }
        String u = url.strip();
        if (u.startsWith("spotify:")) {
            return SPOTIFY;
        }
        try {
            String ext;
            String path;
            URI uri = URI.create((String)(u.contains("://") ? u : "https://" + u));
            String host = uri.getHost() == null ? "" : uri.getHost().toLowerCase(Locale.ROOT);
            String string = path = uri.getPath() == null ? "" : uri.getPath().toLowerCase(Locale.ROOT);
            if (MusicSource.is(host, "music.youtube.com")) {
                return YTMUSIC;
            }
            if (MusicSource.is(host, "youtube.com") || MusicSource.is(host, "youtu.be")) {
                return YOUTUBE;
            }
            if (MusicSource.is(host, "spotify.com") || MusicSource.is(host, "spotify.link")) {
                return SPOTIFY;
            }
            if (MusicSource.is(host, "music.apple.com") || MusicSource.is(host, "itunes.apple.com")) {
                return APPLE;
            }
            if (MusicSource.is(host, "deezer.com") || MusicSource.is(host, "deezer.page.link")) {
                return DEEZER;
            }
            if (MusicSource.is(host, "soundcloud.com")) {
                return SOUNDCLOUD;
            }
            if (MusicSource.is(host, "twitch.tv")) {
                return TWITCH;
            }
            int dot = path.lastIndexOf(46);
            if (dot > path.lastIndexOf(47) && (ext = path.substring(dot + 1)).matches("mp4|webm|mkv|mov|m4v|avi|flv|m3u8|mp3|ogg|oga|opus|wav|flac|aac|m4a|png|jpg|jpeg|gif|bmp")) {
                return DIRECT;
            }
        }
        catch (Exception exception) {
            // empty catch block
        }
        return OTHER;
    }

    private static boolean is(String host, String domain) {
        return host.equals(domain) || host.endsWith("." + domain);
    }
}

