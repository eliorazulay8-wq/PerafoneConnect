/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.google.common.net.InetAddresses
 */
package dev.cinebloco.security;

import com.google.common.net.InetAddresses;
import dev.cinebloco.files.FileRef;
import java.net.IDN;
import java.net.InetAddress;
import java.net.URI;
import java.net.URL;
import java.util.List;
import java.util.Locale;

public final class UrlPolicy {
    private UrlPolicy() {
    }

    public static Check checkSyntax(String raw) {
        String scheme;
        if (raw == null) {
            return Check.of(Status.EMPTY);
        }
        String s = raw.strip();
        if (s.isEmpty()) {
            return Check.of(Status.EMPTY);
        }
        if (s.length() > 2048) {
            return Check.of(Status.TOO_LONG);
        }
        for (int i = 0; i < s.length(); ++i) {
            char c = s.charAt(i);
            if (c >= ' ' && c != '\u007f' && c != '\\') continue;
            return Check.of(Status.INVALID);
        }
        if (s.startsWith("//")) {
            return Check.of(Status.INVALID);
        }
        if (FileRef.is(s)) {
            FileRef ref = FileRef.parse(s);
            return ref == null ? Check.of(Status.INVALID) : new Check(Status.OK, ref.url(), "");
        }
        URI uri = UrlPolicy.parseLenient(s);
        if (uri == null) {
            return Check.of(Status.INVALID);
        }
        String string = scheme = uri.getScheme() == null ? "" : uri.getScheme().toLowerCase(Locale.ROOT);
        if (scheme.isEmpty() && !s.contains("://")) {
            uri = UrlPolicy.parseLenient("https://" + s);
            if (uri == null) {
                return Check.of(Status.INVALID);
            }
            scheme = "https";
        }
        if (!scheme.equals("http") && !scheme.equals("https")) {
            return Check.of(Status.SCHEME);
        }
        if (uri.getRawUserInfo() != null) {
            return Check.of(Status.INVALID);
        }
        String host = UrlPolicy.normalizeHost(uri.getHost());
        if (host.isEmpty()) {
            return Check.of(Status.INVALID);
        }
        return new Check(Status.OK, uri.toASCIIString(), host);
    }

    public static Check check(String raw, boolean whitelistEnabled, List<? extends String> entries, boolean bypass) {
        Check c = UrlPolicy.checkSyntax(raw);
        if (c.status() != Status.OK || FileRef.is(c.url())) {
            return c;
        }
        if (whitelistEnabled && !bypass && !UrlPolicy.hostAllowed(c.host(), entries)) {
            return new Check(Status.NOT_ALLOWED, c.url(), c.host());
        }
        return c;
    }

    public static boolean hostAllowed(String host, List<? extends String> entries) {
        String h = UrlPolicy.normalizeHost(host);
        if (h.isEmpty()) {
            return false;
        }
        InetAddress ip = UrlPolicy.parseIp(h);
        for (String string : entries) {
            String d;
            String e = string.strip().toLowerCase(Locale.ROOT);
            if (e.isEmpty() || !(e.startsWith("=") ? h.equals(UrlPolicy.normalizeHost(e.substring(1))) : (e.contains("/") ? ip != null && UrlPolicy.inCidr(ip, e) : (UrlPolicy.parseIp(e) != null ? ip != null && ip.equals(UrlPolicy.parseIp(e)) : !(d = UrlPolicy.normalizeHost(e)).isEmpty() && (h.equals(d) || h.endsWith("." + d)))))) continue;
            return true;
        }
        return false;
    }

    public static boolean isValidEntry(String raw) {
        if (raw == null) {
            return false;
        }
        String e = raw.strip().toLowerCase(Locale.ROOT);
        if (e.isEmpty() || e.length() > 253) {
            return false;
        }
        if (e.startsWith("=")) {
            e = e.substring(1);
        }
        if (e.contains("/")) {
            String[] p = e.split("/", 2);
            if (UrlPolicy.parseIp(p[0]) == null) {
                return false;
            }
            try {
                int bits = Integer.parseInt(p[1]);
                return bits >= 0 && bits <= UrlPolicy.parseIp(p[0]).getAddress().length * 8;
            }
            catch (NumberFormatException ex) {
                return false;
            }
        }
        if (UrlPolicy.parseIp(e) != null) {
            return true;
        }
        String h = UrlPolicy.normalizeHost(e);
        return !h.isEmpty() && h.matches("[a-z0-9]([a-z0-9-]{0,61}[a-z0-9])?(\\.[a-z0-9]([a-z0-9-]{0,61}[a-z0-9])?)*");
    }

    static URI parseLenient(String s) {
        try {
            return new URI(s);
        }
        catch (Exception exception) {
            try {
                URL u = new URL(s);
                return new URI(u.getProtocol(), u.getUserInfo(), u.getHost(), u.getPort(), u.getPath(), u.getQuery(), u.getRef());
            }
            catch (Exception ignored) {
                return null;
            }
        }
    }

    static String normalizeHost(String host) {
        if (host == null) {
            return "";
        }
        String h = host.strip();
        if (h.startsWith("[") && h.endsWith("]")) {
            h = h.substring(1, h.length() - 1);
        }
        while (h.endsWith(".")) {
            h = h.substring(0, h.length() - 1);
        }
        if (h.isEmpty()) {
            return "";
        }
        try {
            h = IDN.toASCII(h, 1);
        }
        catch (Exception e) {
            return "";
        }
        return h.toLowerCase(Locale.ROOT);
    }

    static InetAddress parseIp(String s) {
        String t;
        String string = t = s.startsWith("[") && s.endsWith("]") ? s.substring(1, s.length() - 1) : s;
        if (!InetAddresses.isInetAddress((String)t)) {
            return null;
        }
        try {
            return InetAddresses.forString((String)t);
        }
        catch (IllegalArgumentException e) {
            return null;
        }
    }

    static boolean inCidr(InetAddress ip, String cidr) {
        int bits;
        byte[] b;
        String[] p = cidr.split("/", 2);
        InetAddress net = UrlPolicy.parseIp(p[0]);
        if (net == null) {
            return false;
        }
        byte[] a = ip.getAddress();
        if (a.length != (b = net.getAddress()).length) {
            return false;
        }
        try {
            bits = Integer.parseInt(p[1]);
        }
        catch (NumberFormatException e) {
            return false;
        }
        if (bits < 0 || bits > a.length * 8) {
            return false;
        }
        int full = bits / 8;
        int rest = bits % 8;
        for (int i = 0; i < full; ++i) {
            if (a[i] == b[i]) continue;
            return false;
        }
        if (rest == 0) {
            return true;
        }
        int mask = 255 << 8 - rest & 0xFF;
        return (a[full] & mask) == (b[full] & mask);
    }

    public static enum Status {
        OK("cinebloco.url.ok"),
        EMPTY("cinebloco.url.empty"),
        INVALID("cinebloco.url.invalid"),
        TOO_LONG("cinebloco.url.too_long"),
        SCHEME("cinebloco.url.scheme"),
        NOT_ALLOWED("cinebloco.url.not_allowed"),
        FILE_MISSING("cinebloco.url.file_missing");

        public final String key;

        private Status(String key) {
            this.key = key;
        }

        public boolean usable() {
            return this == OK || this == EMPTY;
        }
    }

    public record Check(Status status, String url, String host) {
        static Check of(Status s) {
            return new Check(s, "", "");
        }
    }
}

