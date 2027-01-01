/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.mojang.blaze3d.platform.NativeImage
 *  com.mojang.blaze3d.platform.NativeImage$Format
 *  com.mojang.blaze3d.systems.RenderSystem
 *  javax.annotation.Nullable
 *  net.minecraft.client.Minecraft
 *  net.minecraft.client.renderer.texture.AbstractTexture
 *  net.minecraft.client.renderer.texture.DynamicTexture
 *  net.minecraft.resources.ResourceLocation
 */
package dev.cinebloco.client.media;

import com.mojang.blaze3d.platform.NativeImage;
import com.mojang.blaze3d.systems.RenderSystem;
import dev.cinebloco.CineBloco;
import dev.cinebloco.client.files.ClientFiles;
import dev.cinebloco.client.media.ImageDecoder;
import dev.cinebloco.client.media.MediaUrls;
import dev.cinebloco.client.media.SafeHttp;
import dev.cinebloco.client.render.CBRenderTypes;
import dev.cinebloco.files.FileRef;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.atomic.AtomicInteger;
import javax.annotation.Nullable;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.AbstractTexture;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.resources.ResourceLocation;

public final class ImageCache {
    private static final int MAX_SIDE = 2048;
    private static final long KEEP_MS = 30000L;
    private static final int MAX_BYTES = 0x1800000;
    private static final AtomicInteger IDS = new AtomicInteger();
    private static final Map<String, Entry> MAP = new HashMap<String, Entry>();
    public static final String LOCAL = "local:";

    private ImageCache() {
    }

    public static Entry acquire(String url) {
        return ImageCache.acquire(url, 2048);
    }

    public static Entry acquire(String url, int maxSide) {
        int side = Math.max(16, Math.min(2048, maxSide));
        String key = side == 2048 ? url : side + "|" + url;
        Entry e = MAP.computeIfAbsent(key, k -> new Entry(url, side));
        ++e.refs;
        e.lastUse = System.currentTimeMillis();
        if (e.future == null) {
            e.load();
        }
        return e;
    }

    public static void release(Entry e) {
        e.refs = Math.max(0, e.refs - 1);
        e.lastUse = System.currentTimeMillis();
    }

    public static void tick() {
        long now = System.currentTimeMillis();
        Iterator<Entry> it = MAP.values().iterator();
        while (it.hasNext()) {
            Entry e = it.next();
            if (e.refs > 0 || now - e.lastUse <= 30000L) continue;
            e.free();
            it.remove();
        }
    }

    public static void clear() {
        MAP.values().forEach(Entry::free);
        MAP.clear();
    }

    public static int size() {
        return MAP.size();
    }

    public static final class Entry {
        final String url;
        final int maxSide;
        int refs;
        long lastUse;
        CompletableFuture<ImageDecoder.ImageData> future;
        private volatile Status status = Status.LOADING;
        private volatile String error = "";
        private ImageDecoder.ImageData data;
        private DynamicTexture texture;
        private ResourceLocation id;
        private int shownFrame = -1;
        private final long startMs = System.currentTimeMillis();
        private volatile int color;

        Entry(String url, int maxSide) {
            this.url = url;
            this.maxSide = maxSide;
        }

        void load() {
            this.future = CompletableFuture.supplyAsync(() -> {
                try {
                    byte[] bytes;
                    FileRef file = FileRef.parse(this.url);
                    if (file != null) {
                        Path p = ClientFiles.local(file);
                        if (p == null) {
                            throw new IOException("o arquivo ainda n\u00e3o chegou do servidor");
                        }
                        if (Files.size(p) > 0x1800000L) {
                            throw new IOException("imagem grande demais (m\u00e1x. 24 MB)");
                        }
                        bytes = Files.readAllBytes(p);
                    } else if (this.url.startsWith(ImageCache.LOCAL)) {
                        Path base = Minecraft.m_91087_().f_91069_.toPath().resolve("cinebloco").toAbsolutePath().normalize();
                        Path p = base.resolve(this.url.substring(ImageCache.LOCAL.length())).normalize();
                        if (!p.startsWith(base)) {
                            throw new IOException("fora da pasta do CineBloco");
                        }
                        if (Files.size(p) > 0x1800000L) {
                            throw new IOException("imagem grande demais (m\u00e1x. 24 MB)");
                        }
                        bytes = Files.readAllBytes(p);
                    } else {
                        SafeHttp.Opened o = SafeHttp.open(MediaUrls.rewrite(this.url));
                        bytes = SafeHttp.readAll(o.response().body(), 0x1800000);
                    }
                    ImageDecoder.ImageData d = ImageDecoder.decode(bytes, this.maxSide);
                    this.color = Entry.averageColor(d);
                    return d;
                }
                catch (Exception ex) {
                    throw new RuntimeException(ex.getMessage() == null ? ex.toString() : ex.getMessage(), ex);
                }
            }, SafeHttp.IO);
            this.future.whenComplete((d, ex) -> {
                if (ex != null) {
                    Throwable root = ex.getCause() != null ? ex.getCause() : ex;
                    this.error = root.getMessage() == null ? root.toString() : root.getMessage();
                    this.status = Status.ERROR;
                    CineBloco.LOG.debug("[CineBloco] Imagem falhou {}: {}", (Object)this.url, (Object)this.error);
                } else {
                    Minecraft.m_91087_().execute(() -> {
                        this.data = d;
                        this.status = Status.READY;
                    });
                }
            });
        }

        public Status status() {
            return this.status;
        }

        public int color() {
            return this.color;
        }

        public String error() {
            return this.error;
        }

        public int width() {
            return this.data == null ? 0 : this.data.width();
        }

        public int height() {
            return this.data == null ? 0 : this.data.height();
        }

        @Nullable
        public ResourceLocation texture() {
            int frame;
            if (this.status != Status.READY || this.data == null) {
                return null;
            }
            RenderSystem.assertOnRenderThreadOrInit();
            if (this.texture == null) {
                this.texture = new DynamicTexture(new NativeImage(NativeImage.Format.RGBA, this.data.width(), this.data.height(), false));
                this.id = CineBloco.id("image/" + IDS.incrementAndGet());
                Minecraft.m_91087_().m_91097_().m_118495_(this.id, (AbstractTexture)this.texture);
                this.shownFrame = -1;
            }
            if ((frame = this.currentFrame()) != this.shownFrame) {
                this.texture.m_117991_().m_85054_(this.data.frames()[frame]);
                this.texture.m_117966_();
                this.texture.m_117991_().m_85013_(0, 0, 0, 0, 0, this.data.width(), this.data.height(), false, true, false, false);
                this.shownFrame = frame;
            }
            return this.id;
        }

        private int currentFrame() {
            if (!this.data.animated()) {
                return 0;
            }
            long t = (System.currentTimeMillis() - this.startMs) % (long)this.data.totalMs();
            int[] d = this.data.delaysMs();
            for (int i = 0; i < d.length; ++i) {
                if (t < (long)d[i]) {
                    return i;
                }
                t -= (long)d[i];
            }
            return d.length - 1;
        }

        private static int averageColor(ImageDecoder.ImageData d) {
            if (d.frames().length == 0) {
                return 0;
            }
            NativeImage img = d.frames()[0];
            int w = img.m_84982_();
            int h = img.m_85084_();
            double r = 0.0;
            double g = 0.0;
            double b = 0.0;
            double wsum = 0.0;
            for (int yy = 0; yy < 12; ++yy) {
                for (int xx = 0; xx < 12; ++xx) {
                    int abgr = img.m_84985_(Math.min(w - 1, (xx * w + w / 2) / 12), Math.min(h - 1, (yy * h + h / 2) / 12));
                    int pr = abgr & 0xFF;
                    int pg = abgr >> 8 & 0xFF;
                    int pb = abgr >> 16 & 0xFF;
                    int max = Math.max(pr, Math.max(pg, pb));
                    int min = Math.min(pr, Math.min(pg, pb));
                    double sat = max == 0 ? 0.0 : (double)(max - min) / (double)max;
                    double wt = 0.08 + sat * sat * ((double)max / 255.0);
                    r += (double)pr * wt;
                    g += (double)pg * wt;
                    b += (double)pb * wt;
                    wsum += wt;
                }
            }
            if (wsum <= 0.0) {
                return 0;
            }
            int ir = (int)(r / wsum);
            int ig = (int)(g / wsum);
            int ib = (int)(b / wsum);
            return 0xFF000000 | Math.min(255, ir) << 16 | Math.min(255, ig) << 8 | Math.min(255, ib);
        }

        void free() {
            if (this.id != null) {
                ResourceLocation rl = this.id;
                RenderSystem.recordRenderCall(() -> {
                    CBRenderTypes.forget(rl);
                    Minecraft.m_91087_().m_91097_().m_118513_(rl);
                });
                this.id = null;
                this.texture = null;
            }
            if (this.data != null) {
                ImageDecoder.ImageData d2 = this.data;
                this.data = null;
                RenderSystem.recordRenderCall(d2::close);
            } else if (this.future != null) {
                this.future.thenAccept(d -> RenderSystem.recordRenderCall(d::close));
            }
        }
    }

    public static enum Status {
        LOADING,
        READY,
        ERROR;

    }
}

