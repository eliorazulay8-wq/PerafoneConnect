/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.google.gson.Gson
 *  com.google.gson.GsonBuilder
 *  com.google.gson.reflect.TypeToken
 *  javax.annotation.Nullable
 *  net.minecraft.server.MinecraftServer
 *  net.minecraft.server.level.ServerPlayer
 *  net.minecraft.world.level.storage.LevelResource
 */
package dev.cinebloco.server;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.reflect.TypeToken;
import dev.cinebloco.CineBloco;
import dev.cinebloco.config.CBConfig;
import dev.cinebloco.files.FileRef;
import dev.cinebloco.files.FlowWindow;
import dev.cinebloco.net.CBNetwork;
import dev.cinebloco.net.S2CFileChunk;
import dev.cinebloco.net.S2CFileStatus;
import dev.cinebloco.security.Permissions;
import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.channels.FileChannel;
import java.nio.charset.StandardCharsets;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.DirectoryStream;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.OpenOption;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.nio.file.StandardOpenOption;
import java.nio.file.attribute.FileAttribute;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.ArrayDeque;
import java.util.Arrays;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.ScheduledFuture;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicLong;
import javax.annotation.Nullable;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.storage.LevelResource;

public final class FileStore {
    private static final long UPLOAD_IDLE_MS = 60000L;
    private static final long DOWNLOAD_IDLE_MS = 60000L;
    private static final int MAX_QUEUE = 16;
    private static final long MAX_PENDING = 0x4000000L;
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final ScheduledExecutorService IO = Executors.newSingleThreadScheduledExecutor(r -> {
        Thread t = new Thread(r, "CineBloco-arquivos");
        t.setDaemon(true);
        return t;
    });
    @Nullable
    private static volatile FileStore instance;
    private final MinecraftServer server;
    private final Path dir;
    private final Map<String, Entry> index = new ConcurrentHashMap<String, Entry>();
    private final AtomicLong pending = new AtomicLong();
    private final Map<UUID, Upload> uploads = new HashMap<UUID, Upload>();
    private final Map<UUID, ArrayDeque<Download>> downloads = new HashMap<UUID, ArrayDeque<Download>>();
    private long used;
    private boolean closed;
    private final ScheduledFuture<?> sweeper;

    private FileStore(MinecraftServer server) {
        this.server = server;
        this.dir = server.m_129843_(LevelResource.f_78182_).resolve("cinebloco").resolve("arquivos").normalize();
        this.load();
        this.sweeper = IO.scheduleWithFixedDelay(this::sweep, 10L, 10L, TimeUnit.SECONDS);
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    public static FileStore get(MinecraftServer server) {
        FileStore s = instance;
        if (s != null && s.server == server) {
            return s;
        }
        Class<FileStore> clazz = FileStore.class;
        synchronized (FileStore.class) {
            s = instance;
            if (s == null || s.server != server) {
                if (s != null) {
                    s.close();
                }
                instance = s = new FileStore(server);
            }
            // ** MonitorExit[var2_2] (shouldn't be in output)
            return s;
        }
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    public static void stopped(MinecraftServer server) {
        Class<FileStore> clazz = FileStore.class;
        synchronized (FileStore.class) {
            FileStore s = instance;
            if (s != null && s.server == server) {
                s.close();
                instance = null;
            }
            // ** MonitorExit[var1_1] (shouldn't be in output)
            return;
        }
    }

    @Nullable
    public static Path peek(@Nullable MinecraftServer server, FileRef ref) {
        FileStore s = instance;
        if (s == null || server == null || s.server != server) {
            return null;
        }
        Path p = s.dir.resolve(ref.fileName());
        return Files.isRegularFile(p, new LinkOption[0]) ? p : null;
    }

    public boolean has(FileRef ref) {
        return this.index.containsKey(ref.fileName()) && Files.isRegularFile(this.dir.resolve(ref.fileName()), new LinkOption[0]);
    }

    @Nullable
    public Entry entry(FileRef ref) {
        return this.index.get(ref.fileName());
    }

    public int count() {
        return this.index.size();
    }

    public long usedBytes() {
        long u = 0L;
        for (Entry e : this.index.values()) {
            u += e.size();
        }
        return u;
    }

    public static long maxFileBytes() {
        return (long)((Integer)CBConfig.FILES_MAX_MB.get()).intValue() * 1024L * 1024L;
    }

    public static long quotaBytes() {
        return (long)((Integer)CBConfig.FILES_TOTAL_MB.get()).intValue() * 1024L * 1024L;
    }

    public static boolean canSend(ServerPlayer p) {
        return switch ((CBConfig.FileSenders)((Object)CBConfig.FILES_WHO.get())) {
            default -> throw new IncompatibleClassChangeError();
            case CBConfig.FileSenders.TODOS -> {
                if (!p.m_5833_()) {
                    yield true;
                }
                yield false;
            }
            case CBConfig.FileSenders.OPS -> Permissions.isAdmin(p);
            case CBConfig.FileSenders.NINGUEM -> false;
        };
    }

    public void offer(ServerPlayer p, byte[] hash, String rawExt, long size, String rawName) {
        String ext = rawExt.toLowerCase(Locale.ROOT);
        if (hash.length != 32) {
            return;
        }
        if (CBConfig.FILES_WHO.get() == CBConfig.FileSenders.NINGUEM) {
            FileStore.reply(p, hash, S2CFileStatus.Kind.FAILED, 0L, "cinebloco.files.off");
            return;
        }
        if (!FileStore.canSend(p)) {
            FileStore.reply(p, hash, S2CFileStatus.Kind.FAILED, 0L, "cinebloco.files.ops_only");
            return;
        }
        if (FileRef.kindOf(ext) == null) {
            FileStore.reply(p, hash, S2CFileStatus.Kind.FAILED, 0L, "cinebloco.files.bad_type");
            return;
        }
        long max = FileStore.maxFileBytes();
        if (size <= 0L || size > max) {
            FileStore.reply(p, hash, S2CFileStatus.Kind.FAILED, max, "cinebloco.files.too_big");
            return;
        }
        FileRef ref = FileRef.of(hash, ext);
        String name = FileStore.cleanName(rawName);
        UUID who = p.m_20148_();
        String whoName = p.m_36316_().getName();
        long quota = FileStore.quotaBytes();
        IO.execute(() -> this.offerIo(p, ref, size, name, who, whoName, quota));
    }

    private void offerIo(ServerPlayer p, FileRef ref, long size, String name, UUID who, String whoName, long quota) {
        if (this.closed) {
            return;
        }
        this.abortUpload(who);
        if (this.has(ref)) {
            FileStore.reply(p, ref.hashBytes(), S2CFileStatus.Kind.HAVE, size, "");
            return;
        }
        long reserved = 0L;
        for (Upload u : this.uploads.values()) {
            reserved += u.size;
        }
        if (this.used + reserved + size > quota) {
            FileStore.reply(p, ref.hashBytes(), S2CFileStatus.Kind.FAILED, quota, "cinebloco.files.full");
            return;
        }
        try {
            Files.createDirectories(this.dir, new FileAttribute[0]);
            Path part = this.dir.resolve(ref.fileName() + "." + who + ".part");
            FileChannel ch = FileChannel.open(part, StandardOpenOption.CREATE, StandardOpenOption.TRUNCATE_EXISTING, StandardOpenOption.WRITE);
            this.uploads.put(who, new Upload(who, whoName, ref, size, name, part, ch, FileStore.sha256()));
            FileStore.reply(p, ref.hashBytes(), S2CFileStatus.Kind.SEND, 0L, "");
        }
        catch (IOException e) {
            CineBloco.LOG.warn("[CineBloco/arquivos] n\u00e3o deu para receber {}: {}", (Object)name, (Object)e.toString());
            FileStore.reply(p, ref.hashBytes(), S2CFileStatus.Kind.FAILED, 0L, "cinebloco.files.server_error");
        }
    }

    public void chunk(ServerPlayer p, byte[] hash, long offset, byte[] data) {
        if (this.pending.addAndGet(data.length) > 0x4000000L) {
            this.pending.addAndGet(-data.length);
            return;
        }
        UUID who = p.m_20148_();
        IO.execute(() -> {
            this.pending.addAndGet(-data.length);
            this.chunkIo(p, who, hash, offset, data);
        });
    }

    private void chunkIo(ServerPlayer p, UUID who, byte[] hash, long offset, byte[] data) {
        Upload u = this.uploads.get(who);
        if (this.closed || u == null || !Arrays.equals(u.hash, hash)) {
            return;
        }
        if (offset != u.received || data.length == 0 || u.received + (long)data.length > u.size) {
            this.failUpload(p, u, "cinebloco.files.broken");
            return;
        }
        try {
            ByteBuffer buf = ByteBuffer.wrap(data);
            while (buf.hasRemaining()) {
                u.ch.write(buf);
            }
        }
        catch (IOException e) {
            CineBloco.LOG.warn("[CineBloco/arquivos] erro gravando {}: {}", (Object)u.name, (Object)e.toString());
            this.failUpload(p, u, "cinebloco.files.server_error");
            return;
        }
        u.md.update(data);
        u.received += (long)data.length;
        u.lastAt = System.currentTimeMillis();
        FileStore.reply(p, hash, S2CFileStatus.Kind.ACK, u.received, "");
        if (u.received < u.size) {
            return;
        }
        this.uploads.remove(who);
        FileStore.closeQuietly(u.ch);
        if (!Arrays.equals(u.md.digest(), u.hash)) {
            FileStore.deleteQuietly(u.part);
            CineBloco.LOG.warn("[CineBloco/arquivos] {} de {} chegou diferente do anunciado: descartado", (Object)u.name, (Object)u.whoName);
            FileStore.reply(p, hash, S2CFileStatus.Kind.FAILED, 0L, "cinebloco.files.corrupt");
            return;
        }
        Path fin = this.dir.resolve(u.ref.fileName());
        try {
            if (Files.isRegularFile(fin, new LinkOption[0])) {
                FileStore.deleteQuietly(u.part);
            } else {
                try {
                    Files.move(u.part, fin, StandardCopyOption.ATOMIC_MOVE);
                }
                catch (AtomicMoveNotSupportedException e) {
                    Files.move(u.part, fin, StandardCopyOption.REPLACE_EXISTING);
                }
            }
        }
        catch (IOException e) {
            FileStore.deleteQuietly(u.part);
            CineBloco.LOG.warn("[CineBloco/arquivos] n\u00e3o deu para guardar {}: {}", (Object)u.name, (Object)e.toString());
            FileStore.reply(p, hash, S2CFileStatus.Kind.FAILED, 0L, "cinebloco.files.server_error");
            return;
        }
        if (!this.index.containsKey(u.ref.fileName())) {
            this.index.put(u.ref.fileName(), new Entry(u.ref.ext(), u.size, u.name, u.who.toString(), u.whoName, System.currentTimeMillis()));
            this.used += u.size;
            this.saveIndex();
        }
        CineBloco.LOG.info("[CineBloco/arquivos] \"{}\" ({}) de {} guardado ({})", new Object[]{u.name, FileRef.size(u.size), u.whoName, u.ref.shortHash()});
        FileStore.reply(p, hash, S2CFileStatus.Kind.DONE, u.size, "");
    }

    public void cancelUpload(ServerPlayer p, byte[] hash) {
        UUID who = p.m_20148_();
        IO.execute(() -> {
            Upload u = this.uploads.get(who);
            if (u != null && Arrays.equals(u.hash, hash)) {
                this.abortUpload(who);
            }
        });
    }

    private void failUpload(ServerPlayer p, Upload u, String key) {
        this.abortUpload(u.who);
        FileStore.reply(p, u.hash, S2CFileStatus.Kind.FAILED, 0L, key);
    }

    private void abortUpload(UUID who) {
        Upload u = this.uploads.remove(who);
        if (u == null) {
            return;
        }
        FileStore.closeQuietly(u.ch);
        FileStore.deleteQuietly(u.part);
    }

    public void request(ServerPlayer p, byte[] hash, String ext) {
        if (hash.length != 32 || FileRef.kindOf(ext) == null) {
            return;
        }
        FileRef ref = FileRef.of(hash, ext);
        UUID who = p.m_20148_();
        IO.execute(() -> this.requestIo(p, who, ref));
    }

    private void requestIo(ServerPlayer p, UUID who, FileRef ref) {
        if (this.closed) {
            return;
        }
        Path path = this.dir.resolve(ref.fileName());
        if (!this.has(ref)) {
            FileStore.reply(p, ref.hashBytes(), S2CFileStatus.Kind.MISSING, 0L, "cinebloco.files.missing");
            return;
        }
        ArrayDeque q = this.downloads.computeIfAbsent(who, k -> new ArrayDeque());
        for (Download d : q) {
            if (!d.ref.equals(ref)) continue;
            d.player = p;
            return;
        }
        if (q.size() >= 16) {
            return;
        }
        q.add(new Download(p, ref, path));
        if (q.size() == 1) {
            this.startDownload(who, q);
        }
    }

    private void startDownload(UUID who, ArrayDeque<Download> q) {
        while (!q.isEmpty()) {
            Download d = q.peekFirst();
            try {
                d.ch = FileChannel.open(d.path, StandardOpenOption.READ);
                d.size = d.ch.size();
                d.flow = new FlowWindow();
                d.lastAt = System.currentTimeMillis();
                CineBloco.LOG.debug("[CineBloco/arquivos] mandando {} ({}) para {}", new Object[]{d.ref.shortHash(), FileRef.size(d.size), d.player.m_36316_().getName()});
                this.pump(who, d);
                return;
            }
            catch (IOException e) {
                q.pollFirst();
                FileStore.reply(d.player, d.hash, S2CFileStatus.Kind.MISSING, 0L, "cinebloco.files.missing");
            }
        }
        this.downloads.remove(who);
    }

    private void pump(UUID who, Download d) {
        if (d.player.m_9232_()) {
            this.dropDownloads(who);
            return;
        }
        try {
            while (d.flow.canSend() && d.sent < d.size) {
                int n = (int)Math.min(30720L, d.size - d.sent);
                ByteBuffer buf = ByteBuffer.allocate(n);
                while (buf.hasRemaining()) {
                    if (d.ch.read(buf, d.sent + (long)buf.position()) >= 0) continue;
                    throw new IOException("arquivo encurtou");
                }
                CBNetwork.sendTo(d.player, new S2CFileChunk(d.hash, d.sent, d.size, buf.array()));
                d.sent += (long)n;
                d.flow.sent(d.sent);
            }
        }
        catch (Exception e) {
            CineBloco.LOG.warn("[CineBloco/arquivos] c\u00f3pia de {} parou: {}", (Object)d.ref.shortHash(), (Object)e.toString());
            FileStore.reply(d.player, d.hash, S2CFileStatus.Kind.MISSING, 0L, "cinebloco.files.missing");
            this.finishDownload(who, d);
        }
    }

    public void ack(ServerPlayer p, byte[] hash, long received) {
        UUID who = p.m_20148_();
        IO.execute(() -> {
            Download d;
            ArrayDeque<Download> q = this.downloads.get(who);
            Download download = d = q == null ? null : q.peekFirst();
            if (this.closed || d == null || d.ch == null || !Arrays.equals(d.hash, hash)) {
                return;
            }
            d.player = p;
            d.lastAt = System.currentTimeMillis();
            d.flow.ack(received);
            if (received >= d.size) {
                this.finishDownload(who, d);
            } else {
                this.pump(who, d);
            }
        });
    }

    public void stop(ServerPlayer p, byte[] hash) {
        UUID who = p.m_20148_();
        IO.execute(() -> {
            ArrayDeque<Download> q = this.downloads.get(who);
            if (q == null) {
                return;
            }
            Download first = q.peekFirst();
            if (first != null && Arrays.equals(first.hash, hash)) {
                this.finishDownload(who, first);
                return;
            }
            q.removeIf(d -> Arrays.equals(d.hash, hash));
        });
    }

    private void finishDownload(UUID who, Download d) {
        FileStore.closeQuietly(d.ch);
        d.ch = null;
        ArrayDeque<Download> q = this.downloads.get(who);
        if (q == null) {
            return;
        }
        q.remove(d);
        if (q.isEmpty()) {
            this.downloads.remove(who);
        } else {
            this.startDownload(who, q);
        }
    }

    private void dropDownloads(UUID who) {
        ArrayDeque<Download> q = this.downloads.remove(who);
        if (q != null) {
            for (Download d : q) {
                FileStore.closeQuietly(d.ch);
            }
        }
    }

    public void forget(ServerPlayer p) {
        UUID who = p.m_20148_();
        IO.execute(() -> {
            this.abortUpload(who);
            this.dropDownloads(who);
        });
    }

    private void sweep() {
        if (this.closed) {
            return;
        }
        long now = System.currentTimeMillis();
        Iterator<Object> it = this.uploads.values().iterator();
        while (it.hasNext()) {
            Upload u = it.next();
            if (now - u.lastAt <= 60000L) continue;
            it.remove();
            FileStore.closeQuietly(u.ch);
            FileStore.deleteQuietly(u.part);
            CineBloco.LOG.info("[CineBloco/arquivos] envio de \"{}\" ({}) parado: cancelado", (Object)u.name, (Object)u.whoName);
        }
        it = this.downloads.entrySet().iterator();
        while (it.hasNext()) {
            ArrayDeque q = (ArrayDeque)((Map.Entry)it.next()).getValue();
            Download d = (Download)q.peekFirst();
            if (d != null && !d.player.m_9232_() && now - d.lastAt <= 60000L) continue;
            for (Download x : q) {
                FileStore.closeQuietly(x.ch);
            }
            it.remove();
        }
    }

    private void close() {
        this.sweeper.cancel(false);
        IO.execute(() -> {
            this.closed = true;
            for (UUID who : this.uploads.keySet().toArray(new UUID[0])) {
                this.abortUpload(who);
            }
            for (UUID who : this.downloads.keySet().toArray(new UUID[0])) {
                this.dropDownloads(who);
            }
        });
    }

    private void load() {
        try {
            Map m;
            Files.createDirectories(this.dir, new FileAttribute[0]);
            Path idx = this.dir.resolve("indice.json");
            if (Files.isRegularFile(idx, new LinkOption[0]) && (m = (Map)GSON.fromJson(Files.readString(idx, StandardCharsets.UTF_8), new TypeToken<Map<String, Entry>>(){}.getType())) != null) {
                this.index.putAll(m);
            }
            boolean changed = false;
            try (DirectoryStream<Path> ds = Files.newDirectoryStream(this.dir);){
                for (Path f : ds) {
                    String n2 = f.getFileName().toString();
                    if (n2.endsWith(".part")) {
                        FileStore.deleteQuietly(f);
                        continue;
                    }
                    FileRef ref = FileRef.parse("cinebloco://arquivo/" + n2);
                    if (ref == null || this.index.containsKey(n2) || !Files.isRegularFile(f, new LinkOption[0])) continue;
                    this.index.put(n2, new Entry(ref.ext(), Files.size(f), n2, "", "", Files.getLastModifiedTime(f, new LinkOption[0]).toMillis()));
                    changed = true;
                }
            }
            this.used = this.usedBytes();
            if (changed |= this.index.keySet().removeIf(n -> !Files.isRegularFile(this.dir.resolve((String)n), new LinkOption[0]))) {
                this.saveIndex();
            }
            if (!this.index.isEmpty()) {
                CineBloco.LOG.info("[CineBloco/arquivos] {} arquivos do PC dos jogadores ({})", (Object)this.index.size(), (Object)FileRef.size(this.used));
            }
        }
        catch (Exception e) {
            CineBloco.LOG.warn("[CineBloco/arquivos] n\u00e3o deu para ler {}: {}", (Object)this.dir, (Object)e.toString());
        }
    }

    private void saveIndex() {
        try {
            Path tmp = this.dir.resolve("indice.json.tmp");
            Files.writeString(tmp, (CharSequence)GSON.toJson(this.index), StandardCharsets.UTF_8, new OpenOption[0]);
            try {
                Files.move(tmp, this.dir.resolve("indice.json"), StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
            }
            catch (AtomicMoveNotSupportedException e) {
                Files.move(tmp, this.dir.resolve("indice.json"), StandardCopyOption.REPLACE_EXISTING);
            }
        }
        catch (IOException e) {
            CineBloco.LOG.warn("[CineBloco/arquivos] n\u00e3o deu para salvar o \u00edndice: {}", (Object)e.toString());
        }
    }

    public void autotestWipe() {
        IO.execute(() -> {
            for (String n : this.index.keySet()) {
                FileStore.deleteQuietly(this.dir.resolve(n));
            }
            this.index.clear();
            this.used = 0L;
            this.saveIndex();
        });
    }

    private static void reply(ServerPlayer p, byte[] hash, S2CFileStatus.Kind kind, long value, String key) {
        try {
            if (!p.m_9232_()) {
                CBNetwork.sendTo(p, new S2CFileStatus(hash, kind, value, key));
            }
        }
        catch (Exception exception) {
            // empty catch block
        }
    }

    private static String cleanName(String raw) {
        StringBuilder b = new StringBuilder();
        for (char ch : (raw == null ? "" : raw).toCharArray()) {
            if (ch == '/' || ch == '\\' || ch == '\u00a7' || Character.isISOControl(ch)) continue;
            b.append(ch);
        }
        String s = b.toString().strip();
        return s.length() > 120 ? s.substring(0, 120) : s;
    }

    private static MessageDigest sha256() {
        try {
            return MessageDigest.getInstance("SHA-256");
        }
        catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException(e);
        }
    }

    private static void closeQuietly(@Nullable FileChannel ch) {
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

    private static void deleteQuietly(Path p) {
        try {
            Files.deleteIfExists(p);
        }
        catch (IOException iOException) {
            // empty catch block
        }
    }

    public record Entry(String ext, long size, String name, String by, String byName, long at) {
    }

    private static final class Upload {
        final UUID who;
        final String whoName;
        final FileRef ref;
        final byte[] hash;
        final long size;
        final String name;
        final Path part;
        final FileChannel ch;
        final MessageDigest md;
        long received;
        long lastAt = System.currentTimeMillis();

        Upload(UUID who, String whoName, FileRef ref, long size, String name, Path part, FileChannel ch, MessageDigest md) {
            this.who = who;
            this.whoName = whoName;
            this.ref = ref;
            this.hash = ref.hashBytes();
            this.size = size;
            this.name = name;
            this.part = part;
            this.ch = ch;
            this.md = md;
        }
    }

    private static final class Download {
        ServerPlayer player;
        final FileRef ref;
        final byte[] hash;
        final Path path;
        long size;
        long sent;
        long lastAt = System.currentTimeMillis();
        FileChannel ch;
        FlowWindow flow;

        Download(ServerPlayer player, FileRef ref, Path path) {
            this.player = player;
            this.ref = ref;
            this.hash = ref.hashBytes();
            this.path = path;
        }
    }
}

