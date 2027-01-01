/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.client.resources.language.I18n
 */
package dev.cinebloco.client;

import dev.cinebloco.files.FileRef;
import dev.cinebloco.security.UrlPolicy;
import java.util.List;
import net.minecraft.client.resources.language.I18n;

public final class ClientPolicy {
    private static volatile boolean enabled = false;
    private static volatile List<String> entries = List.of();
    private static volatile int files = 0;
    private static volatile long maxFileBytes = 0L;
    private static final List<String> ART_HOSTS = List.of("ytimg.com", "ggpht.com", "googleusercontent.com", "scdn.co", "spotifycdn.com", "mzstatic.com", "dzcdn.net", "sndcdn.com", "jtvnw.net", "vimeocdn.com");

    private ClientPolicy() {
    }

    public static void update(boolean on, List<String> list, int filesMode, long maxFile) {
        enabled = on;
        entries = List.copyOf(list);
        files = filesMode;
        maxFileBytes = maxFile;
    }

    public static boolean canSendFiles() {
        return files == 2;
    }

    public static String filesBlockedKey() {
        return switch (files) {
            case 2 -> "";
            case 1 -> "cinebloco.files.ops_only";
            default -> "cinebloco.files.off";
        };
    }

    public static long maxFileBytes() {
        return maxFileBytes;
    }

    public static UrlPolicy.Check check(String url) {
        return UrlPolicy.check(url, enabled, entries, false);
    }

    public static boolean hostAllowed(String host) {
        return !enabled || UrlPolicy.hostAllowed(host, entries);
    }

    public static String erro(UrlPolicy.Status s, String aparelho) {
        String k = s.key + "." + aparelho;
        return I18n.m_118938_((String)(I18n.m_118936_((String)k) ? k : s.key), (Object[])new Object[0]);
    }

    public static boolean isArtHost(String host) {
        return host != null && UrlPolicy.hostAllowed(host, ART_HOSTS);
    }

    public static boolean artAllowed(String url) {
        if (url == null || url.isBlank() || FileRef.is(url)) {
            return false;
        }
        UrlPolicy.Check c = UrlPolicy.checkSyntax(url);
        return c.status() == UrlPolicy.Status.OK && (ClientPolicy.isArtHost(c.host()) || ClientPolicy.hostAllowed(c.host()));
    }

    public static void reset() {
        enabled = false;
        entries = List.of();
        files = 0;
        maxFileBytes = 0L;
    }
}

