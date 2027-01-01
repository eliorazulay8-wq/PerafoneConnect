/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.sun.jna.Platform
 *  com.sun.jna.Pointer
 *  javax.annotation.Nullable
 */
package dev.cinebloco.client.vlc;

import com.sun.jna.Platform;
import com.sun.jna.Pointer;
import dev.cinebloco.CineBloco;
import dev.cinebloco.client.vlc.LibVlc;
import dev.cinebloco.client.vlc.SerialExecutor;
import dev.cinebloco.client.vlc.VlcNatives;
import dev.cinebloco.config.CBConfig;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;
import javax.annotation.Nullable;

public final class VlcEngine {
    private static volatile State state = State.NOT_STARTED;
    private static volatile String failure = "";
    private static volatile String hint = "";
    private static volatile String version = "";
    private static volatile String source = "";
    private static LibVlc lib;
    private static Pointer instance;
    private static volatile boolean closing;
    private static final AtomicInteger THREADS;
    static final ExecutorService POOL;
    private static final SerialExecutor ENGINE_QUEUE;

    private VlcEngine() {
    }

    private static ExecutorService createPool() {
        ThreadPoolExecutor ex = new ThreadPoolExecutor(6, 6, 30L, TimeUnit.SECONDS, new LinkedBlockingQueue<Runnable>(), r -> {
            Thread t = new Thread(r, "CineBloco-VLC-" + THREADS.incrementAndGet());
            t.setDaemon(true);
            return t;
        });
        ex.allowCoreThreadTimeOut(true);
        return ex;
    }

    public static State state() {
        return state;
    }

    public static boolean ready() {
        return state == State.READY;
    }

    public static String failure() {
        return failure;
    }

    public static String hintKey() {
        String h = hint;
        return h.isEmpty() ? "cinebloco.screen.no_vlc" : "cinebloco.screen.no_vlc." + h;
    }

    public static String version() {
        return version;
    }

    public static String source() {
        return source;
    }

    @Nullable
    static LibVlc lib() {
        return lib;
    }

    @Nullable
    static Pointer instance() {
        return instance;
    }

    public static synchronized void startAsync(Path gameDir) {
        if (state != State.NOT_STARTED || closing) {
            return;
        }
        state = State.STARTING;
        ENGINE_QUEUE.execute(() -> {
            try {
                VlcNatives.Loaded loaded = VlcNatives.load(gameDir);
                LibVlc l = loaded.lib();
                String[] args = VlcEngine.buildArgs(loaded.fresh());
                Pointer inst = l.libvlc_new(args.length, args);
                if (inst == null) {
                    throw new IllegalStateException("libvlc_new falhou: " + l.libvlc_errmsg());
                }
                lib = l;
                instance = inst;
                version = l.libvlc_get_version();
                source = loaded.source();
                state = State.READY;
                CineBloco.LOG.info("[CineBloco] VLC {} pronto ({})", (Object)version, (Object)source);
            }
            catch (Throwable t) {
                String string;
                failure = VlcNatives.readable(t);
                if (t instanceof VlcNatives.Missing) {
                    VlcNatives.Missing m = (VlcNatives.Missing)t;
                    string = m.reason;
                } else {
                    string = "";
                }
                hint = string;
                state = State.FAILED;
                CineBloco.LOG.error("[CineBloco] N\u00e3o foi poss\u00edvel iniciar o VLC: {}", (Object)failure);
            }
        });
    }

    private static String[] buildArgs(boolean freshPlugins) {
        String extra;
        ArrayList<String> a = new ArrayList<String>(List.of("--intf=dummy", "--ignore-config", "--no-video-title-show", "--no-snapshot-preview", "--no-osd", "--no-stats", "--no-spu", "--no-sub-autodetect-file", "--no-media-library", "--quiet", "--http-reconnect", "--network-caching=1200"));
        if (freshPlugins) {
            a.add("--reset-plugins-cache");
        }
        if (Platform.isLinux()) {
            a.add("--no-xlib");
        }
        if (!(extra = CBConfig.safe(CBConfig.VLC_EXTRA_ARGS, "")).isBlank()) {
            for (String s : extra.strip().split("\\s+")) {
                if (s.isBlank()) continue;
                a.add(s);
            }
        }
        return (String[])a.toArray(String[]::new);
    }

    static SerialExecutor newQueue() {
        return new SerialExecutor(POOL);
    }

    public static synchronized void shutdown() {
        closing = true;
        if (state == State.NOT_STARTED || state == State.FAILED) {
            return;
        }
        ENGINE_QUEUE.execute(() -> {
            try {
                if (instance != null) {
                    lib.libvlc_release(instance);
                }
            }
            catch (Throwable throwable) {
                // empty catch block
            }
            instance = null;
            if (state == State.READY) {
                state = State.NOT_STARTED;
            }
        });
    }

    static {
        THREADS = new AtomicInteger();
        POOL = VlcEngine.createPool();
        ENGINE_QUEUE = new SerialExecutor(POOL);
    }

    public static enum State {
        NOT_STARTED,
        STARTING,
        READY,
        FAILED;

    }
}

