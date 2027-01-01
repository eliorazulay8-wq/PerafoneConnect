/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  javax.annotation.Nullable
 *  net.minecraft.client.Minecraft
 *  net.minecraft.network.chat.Component
 *  net.minecraft.server.MinecraftServer
 *  net.minecraftforge.fml.loading.FMLPaths
 */
package dev.cinebloco.client.files;

import dev.cinebloco.CineBloco;
import dev.cinebloco.client.files.FileUpload;
import dev.cinebloco.config.CBConfig;
import dev.cinebloco.files.FileRef;
import dev.cinebloco.net.C2SFileAck;
import dev.cinebloco.net.C2SFileRequest;
import dev.cinebloco.net.CBNetwork;
import dev.cinebloco.net.S2CFileChunk;
import dev.cinebloco.net.S2CFileStatus;
import dev.cinebloco.server.FileStore;
import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.channels.FileChannel;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.DirectoryStream;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.nio.file.StandardOpenOption;
import java.nio.file.attribute.FileAttribute;
import java.nio.file.attribute.FileTime;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import javax.annotation.Nullable;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraftforge.fml.loading.FMLPaths;

public final class ClientFiles {
    static final boolean NETWORK_ONLY = Boolean.getBoolean("cinebloco.arquivosPelaRede");
    private static final long STALL_MS = 30000L;
    private static final long RETRY_MS = 15000L;
    private static final long MISSING_RETRY_MS = 60000L;
    private static final long KEEP_RECENT_MS = 600000L;
    static final ExecutorService IO = Executors.newSingleThreadExecutor(r -> {
        Thread t = new Thread(r, "CineBloco-arquivos-cliente");
        t.setDaemon(true);
        return t;
    });
    private static final Map<String, Download> DOWNLOADS = new ConcurrentHashMap<String, Download>();
    private static final Map<String, Long> RETRY_AT = new ConcurrentHashMap<String, Long>();
    private static final Map<String, String> ERRORS = new ConcurrentHashMap<String, String>();
    private static final Map<String, Source> SOURCES = new ConcurrentHashMap<String, Source>();
    private static final Map<Path, Long> TOUCHED = new ConcurrentHashMap<Path, Long>();

    private ClientFiles() {
    }

    public static Path dir() {
        return FMLPaths.GAMEDIR.get().resolve("cinebloco").resolve("arquivos");
    }

    @Nullable
    public static Path local(FileRef ref) {
        Path p = ClientFiles.dir().resolve(ref.fileName());
        if (Files.isRegularFile(p, new LinkOption[0])) {
            return p;
        }
        if (NETWORK_ONLY) {
            return null;
        }
        Source s = SOURCES.get(ref.hash());
        if (s != null) {
            if (s.intact()) {
                return s.path();
            }
            SOURCES.remove(ref.hash());
        }
        return FileStore.peek((MinecraftServer)Minecraft.m_91087_().m_91092_(), ref);
    }

    public static String mrl(Path p) {
        return p.toAbsolutePath().toUri().toASCIIString();
    }

    static void rememberSource(FileRef ref, Path path, long size, long modified) {
        SOURCES.put(ref.hash(), new Source(path, size, modified));
    }

    public static State ensure(FileRef ref) {
        Path p = ClientFiles.local(ref);
        if (p != null) {
            ClientFiles.touch(p);
            return new State(Phase.READY, p, 1.0f, "");
        }
        String key = ref.hash();
        long now = System.currentTimeMillis();
        Download d = DOWNLOADS.get(key);
        if (d != null) {
            if (now - d.lastAt > 30000L && !d.stopping) {
                d.stopping = true;
                CineBloco.LOG.info("[CineBloco/arquivos] c\u00f3pia de {} parada h\u00e1 30 s: tento de novo depois", (Object)ref.shortHash());
                IO.execute(() -> ClientFiles.fail(d, "cinebloco.files.stalled", 15000L));
                ClientFiles.send(new C2SFileRequest(d.hash, ref.ext(), 1));
                return new State(Phase.DOWNLOADING, null, d.progress(), "");
            }
            return new State(Phase.DOWNLOADING, null, d.progress(), "");
        }
        Long retry = RETRY_AT.get(key);
        if (retry != null && now < retry) {
            return new State(Phase.FAILED, null, 0.0f, Component.m_237115_((String)ERRORS.getOrDefault(key, "cinebloco.files.missing")).getString());
        }
        RETRY_AT.remove(key);
        ClientFiles.start(ref);
        return new State(Phase.DOWNLOADING, null, 0.0f, "");
    }

    public static void prefetch(FileRef ref) {
        if (ClientFiles.local(ref) == null && !DOWNLOADS.containsKey(ref.hash()) && !RETRY_AT.containsKey(ref.hash())) {
            ClientFiles.start(ref);
        }
    }

    private static void start(FileRef ref) {
        Download d = new Download(ref);
        if (DOWNLOADS.putIfAbsent(ref.hash(), d) != null) {
            return;
        }
        IO.execute(() -> {
            try {
                Files.createDirectories(ClientFiles.dir(), new FileAttribute[0]);
                d.ch = FileChannel.open(d.part, StandardOpenOption.CREATE, StandardOpenOption.TRUNCATE_EXISTING, StandardOpenOption.WRITE);
                d.md = ClientFiles.sha256();
            }
            catch (IOException e) {
                CineBloco.LOG.warn("[CineBloco/arquivos] n\u00e3o deu para criar {}: {}", (Object)d.part, (Object)e.toString());
                ClientFiles.fail(d, "cinebloco.files.disk_error", 15000L);
                return;
            }
            d.lastAt = System.currentTimeMillis();
            ClientFiles.send(new C2SFileRequest(d.hash, ref.ext(), 0));
        });
    }

    public static void onChunk(S2CFileChunk m) {
        IO.execute(() -> ClientFiles.chunkIo(m));
    }

    private static void chunkIo(S2CFileChunk m) {
        Download d = DOWNLOADS.get(FileRef.hex(m.hash()));
        if (d == null || d.ch == null) {
            return;
        }
        if (m.offset() != d.received || m.total() <= 0L || m.offset() + (long)m.data().length > m.total()) {
            ClientFiles.fail(d, "cinebloco.files.broken", 15000L);
            ClientFiles.send(new C2SFileRequest(d.hash, d.ref.ext(), 1));
            return;
        }
        try {
            ByteBuffer buf = ByteBuffer.wrap(m.data());
            while (buf.hasRemaining()) {
                d.ch.write(buf);
            }
        }
        catch (IOException e) {
            ClientFiles.fail(d, "cinebloco.files.disk_error", 15000L);
            ClientFiles.send(new C2SFileRequest(d.hash, d.ref.ext(), 1));
            return;
        }
        d.md.update(m.data());
        d.total = m.total();
        d.received += (long)m.data().length;
        d.lastAt = System.currentTimeMillis();
        ClientFiles.send(new C2SFileAck(d.hash, d.received));
        if (d.received >= d.total) {
            ClientFiles.finish(d);
        }
    }

    private static void finish(Download d) {
        ClientFiles.closeQuietly(d.ch);
        d.ch = null;
        if (!Arrays.equals(d.md.digest(), d.hash)) {
            CineBloco.LOG.warn("[CineBloco/arquivos] a c\u00f3pia de {} chegou diferente: descartada", (Object)d.ref.shortHash());
            ClientFiles.fail(d, "cinebloco.files.corrupt", 15000L);
            return;
        }
        Path fin = ClientFiles.dir().resolve(d.ref.fileName());
        try {
            try {
                Files.move(d.part, fin, StandardCopyOption.ATOMIC_MOVE, StandardCopyOption.REPLACE_EXISTING);
            }
            catch (AtomicMoveNotSupportedException e) {
                Files.move(d.part, fin, StandardCopyOption.REPLACE_EXISTING);
            }
        }
        catch (IOException e) {
            ClientFiles.fail(d, "cinebloco.files.disk_error", 15000L);
            return;
        }
        DOWNLOADS.remove(d.ref.hash(), d);
        long ms = System.currentTimeMillis() - d.startedAt;
        CineBloco.LOG.info("[CineBloco/arquivos] c\u00f3pia de {} pronta: {} em {} s", new Object[]{d.ref.shortHash(), FileRef.size(d.total), String.format(Locale.ROOT, "%.1f", (double)ms / 1000.0)});
        ClientFiles.evict();
    }

    private static void fail(Download d, String key, long retryMs) {
        ClientFiles.closeQuietly(d.ch);
        d.ch = null;
        ClientFiles.deleteQuietly(d.part);
        if (DOWNLOADS.remove(d.ref.hash(), d)) {
            ERRORS.put(d.ref.hash(), key);
            RETRY_AT.put(d.ref.hash(), System.currentTimeMillis() + retryMs);
        }
    }

    public static void onStatus(S2CFileStatus m) {
        if (m.kind() == S2CFileStatus.Kind.MISSING) {
            IO.execute(() -> {
                Download d = DOWNLOADS.get(FileRef.hex(m.hash()));
                if (d != null) {
                    ClientFiles.fail(d, m.key().isEmpty() ? "cinebloco.files.missing" : m.key(), 60000L);
                }
            });
            return;
        }
        FileUpload.onStatus(m);
    }

    private static void touch(Path p) {
        long now = System.currentTimeMillis();
        Long last = TOUCHED.get(p);
        if (last != null && now - last < 60000L) {
            return;
        }
        TOUCHED.put(p, now);
        if (!p.startsWith(ClientFiles.dir())) {
            return;
        }
        IO.execute(() -> {
            try {
                Files.setLastModifiedTime(p, FileTime.fromMillis(now));
            }
            catch (IOException iOException) {
                // empty catch block
            }
        });
    }

    private static void evict() {
        long max = (long)CBConfig.safe(CBConfig.FILES_CACHE_MB, 4096).intValue() * 1024L * 1024L;
        ArrayList<Path> files = new ArrayList<Path>();
        long total = 0L;
        try (DirectoryStream<Path> ds = Files.newDirectoryStream(ClientFiles.dir());){
            for (Path f : ds) {
                if (f.getFileName().toString().endsWith(".part") || !Files.isRegularFile(f, new LinkOption[0])) continue;
                files.add(f);
                total += Files.size(f);
            }
        }
        catch (IOException e) {
            return;
        }
        if (total <= max) {
            return;
        }
        long now = System.currentTimeMillis();
        files.sort(Comparator.comparingLong(ClientFiles::modified));
        for (Path f : files) {
            if (total <= max) break;
            if (now - ClientFiles.modified(f) < 600000L) continue;
            try {
                long sz = Files.size(f);
                Files.delete(f);
                total -= sz;
                CineBloco.LOG.info("[CineBloco/arquivos] c\u00f3pia antiga apagada (espa\u00e7o): {}", (Object)f.getFileName());
            }
            catch (IOException iOException) {}
        }
    }

    private static long modified(Path f) {
        try {
            return Files.getLastModifiedTime(f, new LinkOption[0]).toMillis();
        }
        catch (IOException e) {
            return 0L;
        }
    }

    public static void tick() {
        FileUpload.tickHud();
    }

    public static void reset() {
        FileUpload.cancelCurrent();
        IO.execute(() -> {
            for (Download d : DOWNLOADS.values()) {
                ClientFiles.closeQuietly(d.ch);
                d.ch = null;
                ClientFiles.deleteQuietly(d.part);
            }
            DOWNLOADS.clear();
        });
        RETRY_AT.clear();
        ERRORS.clear();
    }

    public static void autotestClearCache() {
        IO.execute(() -> {
            try (DirectoryStream<Path> ds = Files.newDirectoryStream(ClientFiles.dir());){
                for (Path f : ds) {
                    ClientFiles.deleteQuietly(f);
                }
            }
            catch (IOException iOException) {
                // empty catch block
            }
        });
        RETRY_AT.clear();
        ERRORS.clear();
    }

    public static String debug() {
        StringBuilder b = new StringBuilder();
        for (Download d : DOWNLOADS.values()) {
            b.append(d.ref.shortHash()).append(' ').append(Math.round(d.progress() * 100.0f)).append("% ");
        }
        return b.length() == 0 ? "nenhuma c\u00f3pia descendo" : b.toString().strip();
    }

    static void send(Object msg) {
        try {
            if (Minecraft.m_91087_().m_91403_() != null) {
                CBNetwork.sendToServer(msg);
            }
        }
        catch (Exception exception) {
            // empty catch block
        }
    }

    static MessageDigest sha256() {
        try {
            return MessageDigest.getInstance("SHA-256");
        }
        catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException(e);
        }
    }

    static void closeQuietly(@Nullable FileChannel ch) {
        if (ch == null) {
            return;
        }
        try {
            ch.close();
        }
        catch (IOException iOException) {
            // empty catch block
        }
    }

    static void deleteQuietly(Path p) {
        try {
            Files.deleteIfExists(p);
        }
        catch (IOException iOException) {
            // empty catch block
        }
    }

    record Source(Path path, long size, long modified) {
        boolean intact() {
            try {
                return Files.isRegularFile(this.path, new LinkOption[0]) && Files.size(this.path) == this.size && Files.getLastModifiedTime(this.path, new LinkOption[0]).toMillis() == this.modified;
            }
            catch (IOException e) {
                return false;
            }
        }
    }

    public record State(Phase phase, @Nullable Path path, float progress, String error) {
    }

    public static enum Phase {
        READY,
        DOWNLOADING,
        FAILED;

    }

    private static final class Download {
        final FileRef ref;
        final byte[] hash;
        final Path part;
        final long startedAt = System.currentTimeMillis();
        volatile long received;
        volatile long total = -1L;
        volatile long lastAt = System.currentTimeMillis();
        volatile boolean stopping;
        FileChannel ch;
        MessageDigest md;

        Download(FileRef ref) {
            this.ref = ref;
            this.hash = ref.hashBytes();
            this.part = ClientFiles.dir().resolve(ref.fileName() + ".part");
        }

        float progress() {
            long t = this.total;
            return t > 0L ? Math.min(1.0f, (float)this.received / (float)t) : 0.0f;
        }
    }
}

