/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  javax.annotation.Nullable
 */
package dev.cinebloco.files;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import javax.annotation.Nullable;

public record FileRef(String hash, String ext) {
    public static final String PREFIX = "cinebloco://arquivo/";
    public static final int HASH_BYTES = 32;
    private static final Set<String> VIDEO = Set.of("mp4", "m4v", "webm", "mkv", "mov", "avi", "wmv", "flv", "mpg", "mpeg", "ts", "3gp", "ogv");
    private static final Set<String> AUDIO = Set.of("mp3", "ogg", "oga", "opus", "wav", "flac", "aac", "m4a", "wma");
    private static final Set<String> IMAGE = Set.of("png", "jpg", "jpeg", "gif", "bmp");

    public static boolean is(@Nullable String url) {
        return url != null && url.regionMatches(true, 0, PREFIX, 0, PREFIX.length());
    }

    @Nullable
    public static FileRef parse(@Nullable String url) {
        if (!FileRef.is(url)) {
            return null;
        }
        String rest = url.strip().substring(PREFIX.length());
        int dot = rest.indexOf(46);
        if (dot != 64) {
            return null;
        }
        String hash = rest.substring(0, dot).toLowerCase(Locale.ROOT);
        String ext = rest.substring(dot + 1).toLowerCase(Locale.ROOT);
        if (!FileRef.isHash(hash) || FileRef.kindOf(ext) == null) {
            return null;
        }
        return new FileRef(hash, ext);
    }

    public static FileRef of(byte[] hash, String ext) {
        return new FileRef(FileRef.hex(hash), ext.toLowerCase(Locale.ROOT));
    }

    public String url() {
        return PREFIX + this.hash + "." + this.ext;
    }

    public String fileName() {
        return this.hash + "." + this.ext;
    }

    public Kind kind() {
        Kind k = FileRef.kindOf(this.ext);
        return k == null ? Kind.VIDEO : k;
    }

    public byte[] hashBytes() {
        return FileRef.bytes(this.hash);
    }

    public String shortHash() {
        return this.hash.substring(0, 10);
    }

    @Nullable
    public static Kind kindOf(@Nullable String ext) {
        if (ext == null) {
            return null;
        }
        String e = ext.toLowerCase(Locale.ROOT);
        if (VIDEO.contains(e)) {
            return Kind.VIDEO;
        }
        if (AUDIO.contains(e)) {
            return Kind.AUDIO;
        }
        if (IMAGE.contains(e)) {
            return Kind.IMAGE;
        }
        return null;
    }

    public static String extOf(String fileName) {
        int dot = fileName.lastIndexOf(46);
        return dot < 0 || dot == fileName.length() - 1 ? "" : fileName.substring(dot + 1).toLowerCase(Locale.ROOT);
    }

    public static List<String> extensions(boolean images) {
        ArrayList<String> out = new ArrayList<String>(VIDEO);
        out.addAll(AUDIO);
        if (images) {
            out.addAll(IMAGE);
        }
        out.sort(null);
        return out;
    }

    public static boolean isHash(String s) {
        if (s.length() != 64) {
            return false;
        }
        for (int i = 0; i < s.length(); ++i) {
            char c = s.charAt(i);
            if (c >= '0' && c <= '9' || c >= 'a' && c <= 'f') continue;
            return false;
        }
        return true;
    }

    public static String hex(byte[] b) {
        StringBuilder s = new StringBuilder(b.length * 2);
        for (byte x : b) {
            s.append(Character.forDigit(x >> 4 & 0xF, 16)).append(Character.forDigit(x & 0xF, 16));
        }
        return s.toString();
    }

    public static byte[] bytes(String hex) {
        byte[] out = new byte[hex.length() / 2];
        for (int i = 0; i < out.length; ++i) {
            out[i] = (byte)Integer.parseInt(hex.substring(i * 2, i * 2 + 2), 16);
        }
        return out;
    }

    public static String size(long bytes) {
        if (bytes < 0x100000L) {
            return Math.max(1L, Math.round((double)bytes / 1024.0)) + " KB";
        }
        double mb = (double)bytes / 1048576.0;
        if (mb < 10.0) {
            return String.format(Locale.ROOT, "%.1f MB", mb).replace('.', ',');
        }
        if (mb < 1000.0) {
            return Math.round(mb) + " MB";
        }
        return String.format(Locale.ROOT, "%.1f GB", mb / 1024.0).replace('.', ',');
    }

    public static enum Kind {
        VIDEO,
        AUDIO,
        IMAGE;

    }
}

