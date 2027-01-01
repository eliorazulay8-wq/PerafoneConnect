/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.network.FriendlyByteBuf
 */
package dev.cinebloco.screen;

import java.util.Locale;
import net.minecraft.network.FriendlyByteBuf;

public record MediaItem(String url, String title, long hintMs, String thumb, String source) {
    public static final int MAX_TITLE = 80;
    public static final int MAX_THUMB = 512;
    public static final int MAX_SOURCE = 16;

    public MediaItem {
        url = url == null ? "" : url.strip();
        title = MediaItem.cleanTitle(title);
        hintMs = Math.max(0L, Math.min(172800000L, hintMs));
        thumb = MediaItem.cleanThumb(thumb);
        source = MediaItem.cleanSource(source);
    }

    public MediaItem(String url, String title, long hintMs) {
        this(url, title, hintMs, "", "");
    }

    public static MediaItem of(String url) {
        return new MediaItem(url, "", 0L, "", "");
    }

    public MediaItem withUrl(String newUrl) {
        return new MediaItem(newUrl, this.title, this.hintMs, this.thumb, this.source);
    }

    public MediaItem withTitle(String newTitle) {
        return new MediaItem(this.url, newTitle, this.hintMs, this.thumb, this.source);
    }

    public static String cleanTitle(String raw) {
        if (raw == null || raw.isEmpty()) {
            return "";
        }
        StringBuilder b = new StringBuilder(Math.min(raw.length(), 80));
        for (int i = 0; i < raw.length() && b.length() < 80; ++i) {
            char ch = raw.charAt(i);
            if (ch == '\u00a7' || Character.isISOControl(ch)) continue;
            b.append(ch == '\u00a0' ? (char)' ' : (char)ch);
        }
        return b.toString().strip();
    }

    private static String cleanThumb(String raw) {
        if (raw == null) {
            return "";
        }
        String t = raw.strip();
        if (t.length() > 512 || !t.startsWith("https://")) {
            return "";
        }
        for (int i = 0; i < t.length(); ++i) {
            char ch = t.charAt(i);
            if (ch > ' ' && ch != '\\' && ch != '\u007f') continue;
            return "";
        }
        return t;
    }

    private static String cleanSource(String raw) {
        if (raw == null) {
            return "";
        }
        String s = raw.strip().toLowerCase(Locale.ROOT);
        if (s.length() > 16) {
            return "";
        }
        for (int i = 0; i < s.length(); ++i) {
            char ch = s.charAt(i);
            if (ch >= 'a' && ch <= 'z' || ch >= '0' && ch <= '9') continue;
            return "";
        }
        return s;
    }

    public void write(FriendlyByteBuf b) {
        b.m_130072_(this.url, 2048);
        b.m_130072_(this.title, 320);
        b.m_130103_(this.hintMs);
        b.m_130072_(this.thumb, 512);
        b.m_130072_(this.source, 16);
    }

    public static MediaItem read(FriendlyByteBuf b) {
        return new MediaItem(b.m_130136_(2048), b.m_130136_(320), b.m_130258_(), b.m_130136_(512), b.m_130136_(16));
    }

    public int wireSize() {
        return this.url.length() * 3 + this.title.length() * 3 + this.thumb.length() + this.source.length() + 24;
    }
}

