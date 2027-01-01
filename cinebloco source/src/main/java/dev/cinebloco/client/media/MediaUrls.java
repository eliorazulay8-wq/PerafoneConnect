/*
 * Decompiled with CFR 0.152.
 */
package dev.cinebloco.client.media;

import dev.cinebloco.files.FileRef;
import java.net.URI;
import java.util.Locale;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public final class MediaUrls {
    private static final Set<String> IMAGE_EXT = Set.of("png", "jpg", "jpeg", "gif", "bmp");
    private static final Set<String> VIDEO_EXT = Set.of("mp4", "webm", "mkv", "mov", "m4v", "avi", "flv", "m3u8", "mpd", "ts", "mp3", "ogg", "oga", "opus", "wav", "flac", "aac", "m4a", "webp", "gifv");
    private static final Set<String> VIDEO_HOSTS = Set.of("youtube.com", "youtu.be", "twitch.tv", "kick.com", "vimeo.com", "soundcloud.com", "streamable.com", "dailymotion.com");
    private static final Pattern DRIVE = Pattern.compile("drive\\.google\\.com/file/d/([A-Za-z0-9_-]+)");

    private MediaUrls() {
    }

    public static String rewrite(String url) {
        Matcher m;
        Object u = url;
        String low = ((String)u).toLowerCase(Locale.ROOT);
        if (low.contains("i.imgur.com/") && low.endsWith(".gifv")) {
            u = ((String)u).substring(0, ((String)u).length() - 5) + ".mp4";
        }
        if (low.contains("dropbox.com/") && low.contains("dl=0")) {
            u = ((String)u).replace("dl=0", "dl=1");
        }
        if ((m = DRIVE.matcher((CharSequence)u)).find()) {
            u = "https://drive.google.com/uc?export=download&id=" + m.group(1);
        }
        return u;
    }

    public static boolean isPlaylist(String url) {
        try {
            String query;
            URI uri = new URI(url.strip());
            String host = uri.getHost() == null ? "" : uri.getHost().toLowerCase(Locale.ROOT);
            String path = uri.getPath() == null ? "" : uri.getPath().toLowerCase(Locale.ROOT);
            String string = query = uri.getRawQuery() == null ? "" : uri.getRawQuery();
            if (host.equals("youtube.com") || host.endsWith(".youtube.com")) {
                boolean list = ("&" + query).contains("&list=");
                boolean video = ("&" + query).contains("&v=") || path.startsWith("/shorts/") || path.startsWith("/live/");
                return list && !video;
            }
            if (host.equals("soundcloud.com") || host.endsWith(".soundcloud.com")) {
                return path.contains("/sets/");
            }
            if (host.endsWith(".bandcamp.com")) {
                return path.startsWith("/album/");
            }
        }
        catch (Exception exception) {
            // empty catch block
        }
        return false;
    }

    public static Kind guess(String url) {
        FileRef file = FileRef.parse(url);
        if (file != null) {
            return file.kind() == FileRef.Kind.IMAGE ? Kind.IMAGE : Kind.VIDEO;
        }
        try {
            URI uri = new URI(url);
            String host = uri.getHost() == null ? "" : uri.getHost().toLowerCase(Locale.ROOT);
            for (String h : VIDEO_HOSTS) {
                if (!host.equals(h) && !host.endsWith("." + h)) continue;
                return Kind.VIDEO;
            }
            String path = uri.getPath() == null ? "" : uri.getPath().toLowerCase(Locale.ROOT);
            int dot = path.lastIndexOf(46);
            if (dot >= 0 && dot > path.lastIndexOf(47)) {
                String ext = path.substring(dot + 1);
                if (IMAGE_EXT.contains(ext)) {
                    return Kind.IMAGE;
                }
                if (VIDEO_EXT.contains(ext)) {
                    return Kind.VIDEO;
                }
            }
        }
        catch (Exception exception) {
            // empty catch block
        }
        return null;
    }

    public static enum Kind {
        IMAGE,
        VIDEO;

    }
}

