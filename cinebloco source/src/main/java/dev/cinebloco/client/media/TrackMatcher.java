/*
 * Decompiled with CFR 0.152.
 */
package dev.cinebloco.client.media;

import java.net.URI;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.text.Normalizer;
import java.util.HashSet;
import java.util.Locale;
import java.util.Set;

final class TrackMatcher {
    private static final Set<String> OTHER_VERSION = Set.of("live", "vivo", "cover", "covers", "karaoke", "instrumental", "remix", "acoustic", "acustico", "acustica", "slowed", "sped", "reverb", "nightcore", "8d", "reaction", "react", "tutorial", "lesson", "aula", "hour", "hours", "hora", "horas", "loop", "mashup", "boosted", "parody", "parodia", "concert", "concerto", "show", "teaser", "trailer", "preview", "snippet", "remake", "piano", "violin");
    private static final Set<String> NOISE = Set.of("feat", "ft", "featuring", "with", "com", "part", "pt", "remaster", "remastered", "remasterizado", "remasterizada", "version", "versao", "edit", "radio", "mono", "stereo", "deluxe", "edition", "edicao", "original", "mix", "single", "album", "explicit", "clean", "bonus", "track", "from", "the", "de", "do", "da", "of", "soundtrack", "trilha", "sonora", "and", "y", "official", "oficial", "audio");
    private static final Set<String> ARTIST_STOP = Set.of("the", "de", "da", "do", "dos", "das", "los", "las", "el", "la", "and", "y", "mc", "dj");

    private TrackMatcher() {
    }

    static Query parse(String searchUrl) {
        int dash;
        String q = "";
        long sec = 0L;
        try {
            for (String part : URI.create(searchUrl).getRawQuery().split("&")) {
                if (part.startsWith("q=")) {
                    q = URLDecoder.decode(part.substring(2), StandardCharsets.UTF_8);
                    continue;
                }
                if (!part.startsWith("cbd=")) continue;
                sec = Long.parseLong(part.substring(4));
            }
        }
        catch (Exception exception) {
            // empty catch block
        }
        String artist = (dash = q.indexOf(" - ")) >= 0 ? q.substring(0, dash) : "";
        String title = dash >= 0 ? q.substring(dash + 3) : q;
        String mainArtist = artist.split(",|\\s(?:x|X|feat\\.?|ft\\.?|featuring|with)\\s")[0].strip();
        String core = title.replaceAll("[\\(\\[][^\\)\\]]*[\\)\\]]", " ");
        int cut = core.indexOf(" - ");
        if (cut > 0) {
            core = core.substring(0, cut);
        }
        if ((core = core.replaceAll("\\s+", " ").strip()).isEmpty()) {
            core = title.strip();
        }
        Set<String> coreWords = TrackMatcher.words(core);
        Set<String> all = TrackMatcher.words(title);
        HashSet<String> extra = new HashSet<String>(all);
        extra.removeAll(coreWords);
        extra.removeAll(NOISE);
        extra.removeIf(TrackMatcher::digits);
        Set<String> artistWords = TrackMatcher.words(mainArtist);
        artistWords.removeAll(ARTIST_STOP);
        HashSet<String> known = new HashSet<String>(all);
        known.addAll(TrackMatcher.words(artist));
        String text = (String)(mainArtist.isEmpty() ? "" : mainArtist + " ") + core;
        return new Query(text.strip(), coreWords, all, extra, artistWords, known, Math.max(0L, sec));
    }

    static double titleScore(Query q, String title) {
        Set<String> got = TrackMatcher.words(title);
        double s = TrackMatcher.coverage(q.core(), got);
        if (!q.extra().isEmpty()) {
            s += 0.2 * TrackMatcher.coverage(q.extra(), got);
        }
        int other = 0;
        for (String w : got) {
            if (!OTHER_VERSION.contains(w) || q.all().contains(w)) continue;
            ++other;
        }
        return s - 0.5 * (double)Math.min(2, other);
    }

    static double songScore(Query q, String title) {
        int strange = 0;
        for (String w : TrackMatcher.words(title)) {
            if (q.known().contains(w) || NOISE.contains(w) || TrackMatcher.digits(w)) continue;
            ++strange;
        }
        return TrackMatcher.titleScore(q, title) - 0.08 * (double)Math.min(3, strange);
    }

    static double score(Query q, String title, long seconds, String channel) {
        double s = TrackMatcher.titleScore(q, title);
        if (q.seconds() > 0L && seconds > 0L) {
            long diff = Math.abs(seconds - q.seconds());
            if (diff <= TrackMatcher.tolerance(q.seconds())) {
                s += 0.6;
            } else if (diff <= Math.max(10L, q.seconds() / 8L)) {
                s += 0.2;
            } else if (diff > TrackMatcher.farOff(q.seconds())) {
                s -= 0.6;
            }
        }
        if (TrackMatcher.artistMatch(q, title, channel)) {
            s += 0.25;
        }
        if (channel.toLowerCase(Locale.ROOT).endsWith(" - topic")) {
            s += 0.1;
        }
        return s;
    }

    static boolean acceptable(Query q, String title, long seconds, String channel) {
        boolean similar;
        Set<String> got = TrackMatcher.words(title);
        double cov = TrackMatcher.coverage(q.core(), got);
        boolean bl = similar = cov >= 0.5 && TrackMatcher.titleScore(q, title) >= 0.3;
        if (similar && cov < 1.0 && q.seconds() > 0L && seconds > 0L && Math.abs(seconds - q.seconds()) > TrackMatcher.farOff(q.seconds())) {
            similar = false;
        }
        return similar || TrackMatcher.durationOk(seconds, q.seconds()) && TrackMatcher.artistMatch(q, title, channel);
    }

    static boolean durationOk(long seconds, long wanted) {
        return wanted > 0L && seconds > 0L && Math.abs(seconds - wanted) <= TrackMatcher.tolerance(wanted);
    }

    private static long tolerance(long wanted) {
        return Math.max(3L, wanted / 40L);
    }

    private static long farOff(long wanted) {
        return Math.max(30L, wanted / 4L);
    }

    private static boolean artistMatch(Query q, String title, String channel) {
        return !q.artist().isEmpty() && TrackMatcher.words(channel + " " + title).containsAll(q.artist());
    }

    private static double coverage(Set<String> want, Set<String> got) {
        if (want.isEmpty()) {
            return 0.0;
        }
        int hit = 0;
        for (String w : want) {
            if (!got.contains(w)) continue;
            ++hit;
        }
        return (double)hit / (double)want.size();
    }

    private static boolean digits(String w) {
        return w.chars().allMatch(Character::isDigit);
    }

    static Set<String> words(String s) {
        String n = Normalizer.normalize(s == null ? "" : s.toLowerCase(Locale.ROOT), Normalizer.Form.NFD).replaceAll("\\p{M}+", "");
        HashSet<String> out = new HashSet<String>();
        for (String w : n.split("[^\\p{L}\\p{N}]+")) {
            if (w.length() <= 1) continue;
            out.add(w);
        }
        return out;
    }

    record Query(String searchText, Set<String> core, Set<String> all, Set<String> extra, Set<String> artist, Set<String> known, long seconds) {
    }
}

