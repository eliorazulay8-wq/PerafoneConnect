/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  javax.annotation.Nullable
 *  net.minecraft.resources.ResourceLocation
 */
package dev.cinebloco.client.peraos;

import dev.cinebloco.client.ClientPolicy;
import dev.cinebloco.client.media.ImageCache;
import dev.cinebloco.client.media.YtDlp;
import dev.cinebloco.client.peraos.Glifo;
import dev.cinebloco.client.peraos.Tela;
import dev.cinebloco.screen.MediaItem;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;
import javax.annotation.Nullable;
import net.minecraft.resources.ResourceLocation;

public final class Capas {
    private final Map<String, Pega> pegas = new HashMap<String, Pega>();
    private final Map<String, Boolean> pode = new HashMap<String, Boolean>();

    public static String de(@Nullable MediaItem it) {
        if (it == null) {
            return "";
        }
        if (!it.thumb().isEmpty()) {
            return it.thumb();
        }
        return YtDlp.knownThumb(it.url());
    }

    @Nullable
    private ImageCache.Entry pegar(String url, int lado) {
        if (url == null || url.isEmpty()) {
            return null;
        }
        if (this.pode.size() > 2048) {
            this.pode.clear();
        }
        if (!this.pode.computeIfAbsent(url, ClientPolicy::artAllowed).booleanValue()) {
            return null;
        }
        String k = lado + "|" + url;
        Pega p = this.pegas.get(k);
        if (p == null) {
            p = new Pega(ImageCache.acquire(url, lado), new long[1]);
            this.pegas.put(k, p);
        }
        p.uso[0] = System.currentTimeMillis();
        return p.e;
    }

    public void desenhar(Tela t, String url, int x, int y, int w, int h, int fundo, @Nullable Glifo glifo) {
        if (!this.desenharSePronta(t, url, x, y, w, h)) {
            t.ret(x, y, w, h, fundo);
            if (glifo != null) {
                float k = Math.max(1, Math.min(w, h) / 18);
                glifo.desenhar(t, (float)x + ((float)w - 9.0f * k) / 2.0f, (float)y + ((float)h - 9.0f * k) / 2.0f, k, -1711276033);
            }
        }
    }

    public boolean desenharSePronta(Tela t, String url, int x, int y, int w, int h) {
        ResourceLocation tex;
        ImageCache.Entry e = this.pegar(url, Math.max(64, Math.max(w, h) * 3));
        ResourceLocation resourceLocation = tex = e != null && e.status() == ImageCache.Status.READY ? e.texture() : null;
        if (tex == null || e.width() <= 0 || e.height() <= 0) {
            return false;
        }
        float iw = e.width();
        float ih = e.height();
        float alvo = (float)w / (float)h;
        float prop = iw / ih;
        float u = 0.0f;
        float v = 0.0f;
        float uw = iw;
        float vh = ih;
        if (prop > alvo) {
            uw = ih * alvo;
            u = (iw - uw) / 2.0f;
        } else {
            vh = iw / alvo;
            v = (ih - vh) / 2.0f;
        }
        t.imgParte(tex, x, y, w, h, u, v, Math.max(1, Math.round(uw)), Math.max(1, Math.round(vh)), (int)iw, (int)ih);
        return true;
    }

    @Nullable
    public Recorte recorte(String url, float alvo, int lado) {
        ResourceLocation tex;
        ImageCache.Entry e = this.pegar(url, Math.max(64, lado * 3));
        ResourceLocation resourceLocation = tex = e != null && e.status() == ImageCache.Status.READY ? e.texture() : null;
        if (tex == null || e.width() <= 0 || e.height() <= 0) {
            return null;
        }
        float prop = (float)e.width() / (float)e.height();
        float u0 = 0.0f;
        float v0 = 0.0f;
        float u1 = 1.0f;
        float v1 = 1.0f;
        if (prop > alvo) {
            float uw = alvo / prop;
            u0 = (1.0f - uw) / 2.0f;
            u1 = u0 + uw;
        } else {
            float vh = prop / alvo;
            v0 = (1.0f - vh) / 2.0f;
            v1 = v0 + vh;
        }
        return new Recorte(tex, u0, v0, u1, v1);
    }

    public int cor(String url) {
        ImageCache.Entry e = this.pegar(url, 192);
        return e != null && e.status() == ImageCache.Status.READY ? e.color() : 0;
    }

    public void tick() {
        long agora = System.currentTimeMillis();
        Iterator<Pega> it = this.pegas.values().iterator();
        while (it.hasNext()) {
            Pega p = it.next();
            if (agora - p.uso[0] <= 4000L) continue;
            ImageCache.release(p.e);
            it.remove();
        }
    }

    public void soltarTudo() {
        for (Pega p : this.pegas.values()) {
            ImageCache.release(p.e);
        }
        this.pegas.clear();
    }

    private record Pega(ImageCache.Entry e, long[] uso) {
    }

    public record Recorte(ResourceLocation tex, float u0, float v0, float u1, float v1) {
    }
}

