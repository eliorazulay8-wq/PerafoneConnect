/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  javax.annotation.Nullable
 *  net.minecraft.client.Minecraft
 *  net.minecraft.network.chat.Component
 */
package dev.cinebloco.client.files;

import dev.cinebloco.client.ClientPolicy;
import dev.cinebloco.client.files.ClientFiles;
import dev.cinebloco.files.FileRef;
import dev.cinebloco.files.FlowWindow;
import dev.cinebloco.net.C2SFileChunk;
import dev.cinebloco.net.C2SFileOffer;
import dev.cinebloco.net.C2SFileRequest;
import dev.cinebloco.net.S2CFileStatus;
import java.io.IOException;
import java.io.InputStream;
import java.nio.ByteBuffer;
import java.nio.channels.FileChannel;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.OpenOption;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.security.MessageDigest;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.function.Consumer;
import javax.annotation.Nullable;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;

public final class FileUpload {
    private static final ExecutorService HASH = Executors.newSingleThreadExecutor(r -> {
        Thread t = new Thread(r, "CineBloco-arquivos-hash");
        t.setDaemon(true);
        return t;
    });
    @Nullable
    private static volatile FileUpload current;
    public final Path source;
    public final String name;
    public final String ext;
    @Nullable
    public final FileRef.Kind kind;
    private volatile long size;
    private volatile long modified;
    private volatile Phase phase = Phase.HASHING;
    private volatile long hashed;
    private volatile long acked;
    private volatile double rate;
    @Nullable
    private volatile FileRef ref;
    private volatile boolean already;
    private volatile String failKey = "";
    private volatile long failValue;
    private final List<Consumer<FileUpload>> listeners = new ArrayList<Consumer<FileUpload>>();
    private FileChannel ch;
    private long sent;
    private FlowWindow flow;
    private long hudAt;

    private FileUpload(Path source) {
        this.source = source;
        this.name = source.getFileName() == null ? source.toString() : source.getFileName().toString();
        this.ext = FileRef.extOf(this.name);
        this.kind = FileRef.kindOf(this.ext);
    }

    public static FileUpload start(Path file) {
        FileUpload u;
        FileUpload.cancelCurrent();
        current = u = new FileUpload(file);
        u.begin();
        return u;
    }

    @Nullable
    public static FileUpload current() {
        return current;
    }

    public static void cancelCurrent() {
        FileUpload u = current;
        if (u != null) {
            u.cancel();
        }
    }

    private void begin() {
        if (this.kind == null) {
            this.fail("cinebloco.files.bad_type", 0L);
            return;
        }
        try {
            this.size = Files.size(this.source);
            this.modified = Files.getLastModifiedTime(this.source, new LinkOption[0]).toMillis();
        }
        catch (IOException e) {
            this.fail("cinebloco.files.unreadable", 0L);
            return;
        }
        if (this.size <= 0L) {
            this.fail("cinebloco.files.unreadable", 0L);
            return;
        }
        if (!ClientPolicy.canSendFiles()) {
            this.fail(ClientPolicy.filesBlockedKey(), 0L);
            return;
        }
        long max = ClientPolicy.maxFileBytes();
        if (max > 0L && this.size > max) {
            this.fail("cinebloco.files.too_big", max);
            return;
        }
        HASH.execute(this::hash);
    }

    private void hash() {
        FileRef r;
        MessageDigest md = ClientFiles.sha256();
        byte[] buf = new byte[0x100000];
        try (InputStream in = Files.newInputStream(this.source, new OpenOption[0]);){
            int n;
            while ((n = in.read(buf)) > 0) {
                if (this.phase == Phase.CANCELLED) {
                    return;
                }
                md.update(buf, 0, n);
                this.hashed += (long)n;
            }
        }
        catch (IOException e) {
            this.fail("cinebloco.files.unreadable", 0L);
            return;
        }
        if (this.phase != Phase.HASHING) {
            return;
        }
        if (this.hashed != this.size) {
            this.fail("cinebloco.files.unreadable", 0L);
            return;
        }
        this.ref = r = FileRef.of(md.digest(), this.ext);
        ClientFiles.rememberSource(r, this.source, this.size, this.modified);
        this.phase = Phase.OFFERED;
        ClientFiles.send(new C2SFileOffer(r.hashBytes(), this.ext, this.size, this.name));
    }

    static void onStatus(S2CFileStatus m) {
        FileRef r;
        FileUpload u = current;
        FileRef fileRef = r = u == null ? null : u.ref;
        if (r == null || !Arrays.equals(r.hashBytes(), m.hash())) {
            return;
        }
        ClientFiles.IO.execute(() -> u.statusIo(m));
    }

    private void statusIo(S2CFileStatus m) {
        if (!this.phase.active()) {
            return;
        }
        switch (m.kind()) {
            case HAVE: {
                this.already = true;
                this.acked = this.size;
                this.finish();
                break;
            }
            case SEND: {
                try {
                    this.ch = FileChannel.open(this.source, StandardOpenOption.READ);
                }
                catch (IOException e) {
                    this.fail("cinebloco.files.unreadable", 0L);
                    ClientFiles.send(new C2SFileRequest(m.hash(), this.ext, 2));
                    return;
                }
                this.flow = new FlowWindow();
                this.sent = 0L;
                this.phase = Phase.SENDING;
                this.pump();
                break;
            }
            case ACK: {
                if (this.flow == null) {
                    return;
                }
                this.flow.ack(m.value());
                this.acked = m.value();
                this.rate = this.flow.rate();
                this.pump();
                break;
            }
            case DONE: {
                this.acked = this.size;
                this.finish();
                break;
            }
            case FAILED: {
                this.fail(m.key(), m.value());
                break;
            }
        }
    }

    private void pump() {
        FileRef r = this.ref;
        if (r == null) {
            return;
        }
        try {
            while (this.phase == Phase.SENDING && this.flow.canSend() && this.sent < this.size) {
                int n = (int)Math.min(30720L, this.size - this.sent);
                ByteBuffer buf = ByteBuffer.allocate(n);
                while (buf.hasRemaining()) {
                    if (this.ch.read(buf, this.sent + (long)buf.position()) >= 0) continue;
                    throw new IOException("o arquivo encurtou");
                }
                ClientFiles.send(new C2SFileChunk(r.hashBytes(), this.sent, buf.array()));
                this.sent += (long)n;
                this.flow.sent(this.sent);
            }
        }
        catch (IOException e) {
            this.fail("cinebloco.files.unreadable", 0L);
            ClientFiles.send(new C2SFileRequest(r.hashBytes(), this.ext, 2));
        }
    }

    private void finish() {
        ClientFiles.closeQuietly(this.ch);
        this.ch = null;
        this.phase = Phase.DONE;
        this.fire();
    }

    private void fail(String key, long value) {
        ClientFiles.closeQuietly(this.ch);
        this.ch = null;
        this.failKey = key == null || key.isEmpty() ? "cinebloco.files.server_error" : key;
        this.failValue = value;
        this.phase = Phase.FAILED;
        this.fire();
    }

    public void cancel() {
        Phase was = this.phase;
        if (!was.active()) {
            return;
        }
        this.phase = Phase.CANCELLED;
        if (current == this) {
            current = null;
        }
        ClientFiles.IO.execute(() -> {
            ClientFiles.closeQuietly(this.ch);
            this.ch = null;
        });
        FileRef r = this.ref;
        if (r != null && was != Phase.HASHING) {
            ClientFiles.send(new C2SFileRequest(r.hashBytes(), this.ext, 2));
        }
    }

    private void fire() {
        Minecraft.m_91087_().execute(() -> {
            ArrayList<Consumer<FileUpload>> l = new ArrayList<Consumer<FileUpload>>(this.listeners);
            this.listeners.clear();
            for (Consumer consumer : l) {
                consumer.accept(this);
            }
        });
    }

    public void onFinish(Consumer<FileUpload> c) {
        Phase p = this.phase;
        if (p == Phase.DONE || p == Phase.FAILED) {
            c.accept(this);
        } else if (p.active()) {
            this.listeners.add(c);
        }
    }

    public Phase phase() {
        return this.phase;
    }

    public float progress() {
        long s = this.size;
        if (s <= 0L) {
            return 0.0f;
        }
        return switch (this.phase) {
            case Phase.HASHING -> Math.min(1.0f, (float)this.hashed / (float)s);
            case Phase.OFFERED -> 0.0f;
            case Phase.SENDING -> Math.min(1.0f, (float)this.acked / (float)s);
            case Phase.DONE -> 1.0f;
            default -> 0.0f;
        };
    }

    public double rate() {
        return this.rate;
    }

    public long size() {
        return this.size;
    }

    @Nullable
    public FileRef ref() {
        return this.ref;
    }

    public boolean already() {
        return this.already;
    }

    public String errorText() {
        String k = this.failKey;
        if (k.equals("cinebloco.files.too_big") || k.equals("cinebloco.files.full")) {
            return Component.m_237110_((String)k, (Object[])new Object[]{FileRef.size(this.failValue)}).getString();
        }
        return Component.m_237115_((String)k).getString();
    }

    static void tickHud() {
        FileUpload u = current;
        if (u == null || !u.phase.active()) {
            return;
        }
        Minecraft mc = Minecraft.m_91087_();
        if (mc.f_91080_ != null || mc.f_91074_ == null) {
            return;
        }
        long now = System.currentTimeMillis();
        if (now - u.hudAt < 500L) {
            return;
        }
        u.hudAt = now;
        int pct = Math.round(u.progress() * 100.0f);
        String key = u.phase == Phase.HASHING ? "cinebloco.files.hud_preparing" : "cinebloco.files.hud_sending";
        mc.f_91065_.m_93063_((Component)Component.m_237110_((String)key, (Object[])new Object[]{u.name, pct + "%"}), false);
    }

    public static enum Phase {
        HASHING,
        OFFERED,
        SENDING,
        DONE,
        FAILED,
        CANCELLED;


        public boolean active() {
            return this == HASHING || this == OFFERED || this == SENDING;
        }
    }
}

