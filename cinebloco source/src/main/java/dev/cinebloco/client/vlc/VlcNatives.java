/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.sun.jna.Library
 *  com.sun.jna.Native
 *  com.sun.jna.NativeLibrary
 *  com.sun.jna.Platform
 *  com.sun.jna.Pointer
 *  com.sun.jna.WString
 *  com.sun.jna.win32.StdCallLibrary
 *  javax.annotation.Nullable
 */
package dev.cinebloco.client.vlc;

import com.sun.jna.Library;
import com.sun.jna.Native;
import com.sun.jna.NativeLibrary;
import com.sun.jna.Platform;
import com.sun.jna.Pointer;
import com.sun.jna.WString;
import com.sun.jna.win32.StdCallLibrary;
import dev.cinebloco.CineBloco;
import dev.cinebloco.client.FileUtil;
import dev.cinebloco.client.vlc.LibVlc;
import dev.cinebloco.config.CBConfig;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.FileVisitOption;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.Path;
import java.nio.file.attribute.FileAttribute;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Stream;
import java.util.zip.ZipEntry;
import java.util.zip.ZipInputStream;
import javax.annotation.Nullable;

final class VlcNatives {
    private static final String BUNDLE_DIR = "/natives/windows-x64/";
    private static final Map<String, Object> UTF8 = Map.of("string-encoding", "UTF-8");

    private VlcNatives() {
    }

    static Loaded load(Path gameDir) {
        String custom;
        ArrayList<Object> errors = new ArrayList<Object>();
        ArrayList<Candidate> candidates = new ArrayList<Candidate>();
        String reason = Platform.isWindows() ? "windows" : (Platform.isMac() ? "mac" : "linux");
        Path already = VlcNatives.loadedLibVlc();
        if (already != null) {
            boolean ours = already.toAbsolutePath().startsWith(gameDir.resolve("cinebloco").toAbsolutePath());
            if (!ours) {
                CineBloco.LOG.info("[CineBloco] J\u00e1 existe uma libVLC carregada por outro mod ({}); usando ela", (Object)already);
            }
            candidates.add(new Candidate(already.getParent(), (String)(ours ? "embutido" : "de outro mod: " + already.getParent()), false));
        }
        if (!(custom = CBConfig.safe(CBConfig.VLC_PATH, "")).isBlank()) {
            candidates.add(new Candidate(Path.of(custom.strip(), new String[0]), "config", false));
        }
        if (Platform.isWindows() && already == null) {
            Object pf;
            if ("x86-64".equals(Platform.ARCH)) {
                try {
                    Candidate bundled = VlcNatives.extractBundled(gameDir);
                    if (bundled != null) {
                        candidates.add(bundled);
                    }
                }
                catch (Missing m) {
                    errors.add(m.getMessage());
                    reason = m.reason;
                }
                catch (IOException e) {
                    errors.add("extrair natives: " + e);
                    reason = "extract";
                }
            }
            candidates.add(new Candidate(Path.of((String)((pf = System.getenv("ProgramFiles")) == null || ((String)pf).isBlank() ? "C:/Program Files" : pf), "VideoLAN", "VLC"), "sistema", false));
        } else if (Platform.isMac()) {
            candidates.add(new Candidate(Path.of("/Applications/VLC.app/Contents/MacOS/lib", new String[0]), "sistema", false));
        }
        for (Candidate c : candidates) {
            try {
                Loaded l = VlcNatives.loadFrom(c);
                if (l == null) continue;
                if (!errors.isEmpty()) {
                    CineBloco.LOG.warn("[CineBloco] VLC carregado de '{}' depois de falhas: {}", (Object)c.source, (Object)String.join((CharSequence)" | ", errors));
                }
                return l;
            }
            catch (Throwable t) {
                errors.add(c.source + " (" + c.dir + "): " + t);
            }
        }
        try {
            return new Loaded((LibVlc)Native.load((String)(Platform.isWindows() ? "libvlc" : "vlc"), LibVlc.class, UTF8), "sistema (busca padr\u00e3o)", null, false);
        }
        catch (Throwable t) {
            errors.add("busca padr\u00e3o: " + t);
            throw new Missing(reason, "VLC n\u00e3o encontrado. Tentativas: " + String.join((CharSequence)" | ", errors));
        }
    }

    @Nullable
    private static Path loadedLibVlc() {
        if (!Platform.isWindows()) {
            return null;
        }
        try {
            Kernel32Min k = (Kernel32Min)Native.load((String)"kernel32", Kernel32Min.class);
            Pointer h = k.GetModuleHandleW(new WString("libvlc.dll"));
            if (h == null) {
                return null;
            }
            char[] buf = new char[1024];
            int n = k.GetModuleFileNameW(h, buf, buf.length);
            return n > 0 ? Path.of(new String(buf, 0, n), new String[0]) : null;
        }
        catch (Throwable t) {
            CineBloco.LOG.warn("[CineBloco] N\u00e3o deu para ver se j\u00e1 h\u00e1 uma libVLC carregada: {}", (Object)t.toString());
            return null;
        }
    }

    @Nullable
    private static Loaded loadFrom(Candidate c) {
        Path dir = c.dir;
        if (!Files.isDirectory(dir, new LinkOption[0])) {
            return null;
        }
        if (Platform.isWindows()) {
            Path lib = dir.toAbsolutePath().resolve("libvlc.dll");
            if (!Files.isRegularFile(lib, new LinkOption[0])) {
                return null;
            }
            NativeLibrary.getInstance((String)dir.toAbsolutePath().resolve("libvlccore.dll").toString());
            return new Loaded((LibVlc)Native.load((String)lib.toString(), LibVlc.class, UTF8), c.source, dir.resolve("plugins"), c.fresh);
        }
        if (Platform.isMac()) {
            Path plugins = dir.getParent().resolve("plugins");
            VlcNatives.setEnv("VLC_PLUGIN_PATH", plugins.toString());
            String d = dir.toAbsolutePath().toString();
            NativeLibrary.addSearchPath((String)"vlccore", (String)d);
            NativeLibrary.addSearchPath((String)"vlc", (String)d);
            NativeLibrary.getInstance((String)"vlccore");
            return new Loaded((LibVlc)Native.load((String)"vlc", LibVlc.class, UTF8), c.source, plugins, false);
        }
        NativeLibrary.addSearchPath((String)"vlc", (String)dir.toAbsolutePath().toString());
        return new Loaded((LibVlc)Native.load((String)"vlc", LibVlc.class, UTF8), c.source, null, false);
    }

    @Nullable
    private static Candidate extractBundled(Path gameDir) throws IOException {
        String version;
        try (InputStream v = VlcNatives.class.getResourceAsStream("/natives/windows-x64/vlc.version");){
            if (v == null) {
                Candidate candidate = null;
                return candidate;
            }
            version = new String(v.readAllBytes(), StandardCharsets.UTF_8).strip();
        }
        Path target = gameDir.resolve("cinebloco").resolve("vlc").resolve(version).toAbsolutePath().normalize();
        Path ok = target.resolve(".ok");
        boolean noCache = !Files.isRegularFile(target.resolve("plugins").resolve("plugins.dat"), new LinkOption[0]);
        List<String> listed = FileUtil.readManifest(ok);
        if (listed.size() > 1 && FileUtil.missing(target, listed).isEmpty()) {
            return new Candidate(target, "embutido", noCache);
        }
        VlcNatives.deleteQuietly(target.resolveSibling(version + ".tmp"));
        Files.createDirectories(target, new FileAttribute[0]);
        ArrayList<String> list = new ArrayList<String>();
        list.add(version);
        int written = 0;
        try (InputStream in = VlcNatives.class.getResourceAsStream("/natives/windows-x64/vlc.zip");){
            if (in == null) {
                Candidate candidate = null;
                return candidate;
            }
            try (ZipInputStream zip = new ZipInputStream(in);){
                ZipEntry e;
                while ((e = zip.getNextEntry()) != null) {
                    Path out = target.resolve(e.getName()).normalize();
                    if (!out.startsWith(target)) {
                        throw new IOException("entrada inv\u00e1lida no zip: " + e.getName());
                    }
                    if (e.isDirectory()) {
                        Files.createDirectories(out, new FileAttribute[0]);
                        continue;
                    }
                    byte[] data = zip.readAllBytes();
                    list.add(FileUtil.manifestLine(target, out, data.length));
                    if (FileUtil.sizeOrMinus(out) == (long)data.length) continue;
                    if (written++ == 0) {
                        CineBloco.LOG.info("[CineBloco] Extraindo VLC {} para {}", (Object)version, (Object)target);
                    }
                    Files.createDirectories(out.getParent(), new FileAttribute[0]);
                    FileUtil.writeWithRetry(out, data);
                }
            }
        }
        if (written > 0) {
            FileUtil.sleepQuietly(1000L);
            List<String> gone = FileUtil.missing(target, list);
            if (gone.contains("libvlc.dll") || gone.contains("libvlccore.dll")) {
                throw new Missing("antivirus", "o antiv\u00edrus apagou a libVLC logo depois de gravada (" + String.join((CharSequence)", ", gone) + "); libere a pasta " + target);
            }
            if (!gone.isEmpty()) {
                CineBloco.LOG.warn("[CineBloco] O antiv\u00edrus apagou {} plugin(s) do VLC (ex.: {}); o resto funciona. Para voltar, libere a pasta {}", new Object[]{gone.size(), gone.get(0), target});
                list.removeIf(l -> gone.contains(l.substring(l.indexOf(32) + 1)));
            }
        }
        FileUtil.writeWithRetry(ok, String.join((CharSequence)"\n", list).getBytes(StandardCharsets.UTF_8));
        return new Candidate(target, "embutido", written > 0 || noCache);
    }

    private static void deleteQuietly(Path p) {
        try {
            VlcNatives.deleteRecursive(p);
        }
        catch (IOException iOException) {
            // empty catch block
        }
    }

    private static void deleteRecursive(Path p) throws IOException {
        if (!Files.exists(p, new LinkOption[0])) {
            return;
        }
        try (Stream<Path> walk = Files.walk(p, new FileVisitOption[0]);){
            for (Path x : walk.sorted((a, b) -> b.getNameCount() - a.getNameCount()).toList()) {
                Files.deleteIfExists(x);
            }
        }
    }

    private static void setEnv(String name, String value) {
        try {
            ((CLib)Native.load((String)"c", CLib.class)).setenv(name, value, 1);
        }
        catch (Throwable t) {
            CineBloco.LOG.warn("[CineBloco] N\u00e3o deu para definir {}: {}", (Object)name, (Object)t.toString());
        }
    }

    static String readable(Throwable t) {
        String m = t.getMessage();
        return m == null ? t.getClass().getSimpleName() : m;
    }

    private record Candidate(Path dir, String source, boolean fresh) {
    }

    static final class Missing
    extends IllegalStateException {
        final String reason;

        Missing(String reason, String message) {
            super(message);
            this.reason = reason;
        }
    }

    record Loaded(LibVlc lib, String source, @Nullable Path pluginDir, boolean fresh) {
    }

    private static interface Kernel32Min
    extends StdCallLibrary {
        public Pointer GetModuleHandleW(WString var1);

        public int GetModuleFileNameW(Pointer var1, char[] var2, int var3);
    }

    private static interface CLib
    extends Library {
        public int setenv(String var1, String var2, int var3);
    }
}

