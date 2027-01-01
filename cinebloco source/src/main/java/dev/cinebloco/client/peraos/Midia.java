/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.network.chat.Component
 *  net.minecraft.util.Mth
 */
package dev.cinebloco.client.peraos;

import dev.cinebloco.client.ClientPolicy;
import dev.cinebloco.client.media.YtDlp;
import dev.cinebloco.client.media.imports.MusicSource;
import dev.cinebloco.client.peraos.Tela;
import dev.cinebloco.files.FileRef;
import dev.cinebloco.screen.MediaItem;
import dev.cinebloco.security.UrlPolicy;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;

public final class Midia {
    private static final float K = 0.6666667f;
    private static final Map<String, String> CANAIS = new ConcurrentHashMap<String, String>();

    private Midia() {
    }

    public static void lembrarCanal(String url, String canal) {
        if (url != null && canal != null && !canal.isBlank() && CANAIS.size() < 4096) {
            CANAIS.put(url, canal.strip());
        }
    }

    public static String canal(String url) {
        return url == null ? "" : CANAIS.getOrDefault(url, "");
    }

    public static String tempo(long ms) {
        long s = Math.max(0L, ms) / 1000L;
        long hh = s / 3600L;
        long mm = s / 60L % 60L;
        long ss = s % 60L;
        return hh > 0L ? String.format(Locale.ROOT, "%d:%02d:%02d", hh, mm, ss) : String.format(Locale.ROOT, "%d:%02d", mm, ss);
    }

    public static String titulo(MediaItem it) {
        if (!it.title().isEmpty()) {
            return it.title();
        }
        if (FileRef.is(it.url())) {
            return Component.m_237115_((String)"cinebloco.pendrive.pc_file").getString();
        }
        String k = YtDlp.knownTitle(it.url());
        return k.isEmpty() ? it.url() : k;
    }

    public static void selo(Tela t, String s, int x1, int y1) {
        if (s == null || s.isEmpty()) {
            return;
        }
        int lw = (int)Math.ceil(t.largura(s, 0.6666667f));
        t.arred(x1 - lw - 6, y1 - 9, lw + 4, 7, 2, -872415232);
        t.texto(s, x1 - lw - 4, y1 - 8, -1, 0.6666667f);
    }

    public static void avatar(Tela t, String nome, int x, int y, int d) {
        String n = nome == null || nome.isBlank() ? "?" : nome.strip();
        float hue = (float)((n.hashCode() & Integer.MAX_VALUE) % 360) / 360.0f;
        int cor = 0xFF000000 | Mth.m_14169_((float)hue, (float)0.55f, (float)0.8f);
        t.arred(x, y, d, d, d / 2, cor);
        String c = n.substring(0, n.offsetByCodePoints(0, 1)).toUpperCase(Locale.ROOT);
        t.texto(c, (float)x + ((float)d - t.largura(c, 0.6666667f)) / 2.0f + 0.33333334f, (float)y + (float)(d - 5) / 2.0f - 0.33333334f, -1, 0.6666667f);
    }

    public static String fonte(MediaItem it) {
        if (FileRef.is(it.url())) {
            return Component.m_237115_((String)"cinebloco.pendrive.pc_file").getString();
        }
        MusicSource m = it.source().isEmpty() ? MusicSource.detect(it.url()) : MusicSource.byId(it.source());
        return m == null ? "" : m.label;
    }

    public static String subtitulo(MediaItem it, String canal) {
        return canal == null || canal.isBlank() ? Midia.fonte(it) : canal;
    }

    public static boolean pareceLink(String s) {
        String t = s.strip().toLowerCase(Locale.ROOT);
        return t.startsWith("http://") || t.startsWith("https://") || t.startsWith("spotify:") || t.startsWith("www.") || t.matches("^[a-z0-9.-]+\\.(com|be|tv|net|org|io|link|page\\.link|co|me|fm)(/.*)?$");
    }

    public static String normalizarLink(String s) {
        String t = s.strip();
        return t.startsWith("www.") || !t.contains("://") && !t.startsWith("spotify:") ? "https://" + t : t;
    }

    public static String bloqueio(String url) {
        return Midia.bloqueio(url, false);
    }

    public static String bloqueio(String url, boolean tablet) {
        if (FileRef.is(url)) {
            return null;
        }
        UrlPolicy.Check c = ClientPolicy.check(url);
        return c.status().usable() ? null : ClientPolicy.erro(c.status(), tablet ? "tablet" : "fone");
    }
}

