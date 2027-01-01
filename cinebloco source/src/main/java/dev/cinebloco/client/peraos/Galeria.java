/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.mojang.blaze3d.platform.NativeImage
 *  javax.annotation.Nullable
 *  net.minecraft.Util
 *  net.minecraft.client.Minecraft
 *  net.minecraft.network.chat.Component
 *  net.minecraft.resources.ResourceLocation
 */
package dev.cinebloco.client.peraos;

import com.mojang.blaze3d.platform.NativeImage;
import dev.cinebloco.CineBloco;
import dev.cinebloco.client.media.ImageCache;
import dev.cinebloco.client.peraos.Preferencias;
import dev.cinebloco.client.peraos.Relogio;
import dev.cinebloco.client.peraos.Tela;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.Path;
import java.nio.file.attribute.FileAttribute;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Stream;
import javax.annotation.Nullable;
import net.minecraft.Util;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;

public final class Galeria {
    private static final String PREFIXO = "local:galeria/";
    private static final Pattern MUNDO = Pattern.compile("-d(\\d{1,9})-(\\d{4})\\.png$");
    @Nullable
    private static List<String> fotos;
    private static long lidoEm;
    private static final Map<String, Pega> PEGAS;

    private Galeria() {
    }

    public static Path pasta() {
        return Minecraft.m_91087_().f_91069_.toPath().resolve("cinebloco").resolve("galeria");
    }

    public static List<String> fotos() {
        if (fotos == null || Util.m_137550_() - lidoEm > 5000L) {
            ArrayList<String> l = new ArrayList<String>();
            Path p = Galeria.pasta();
            if (Files.isDirectory(p, new LinkOption[0])) {
                try (Stream<Path> s = Files.list(p);){
                    s.map(x -> x.getFileName().toString()).filter(n -> n.toLowerCase().endsWith(".png")).forEach(l::add);
                }
                catch (IOException e) {
                    CineBloco.LOG.warn("[CineBloco] n\u00e3o deu para ler a galeria: {}", (Object)e.toString());
                }
            }
            l.sort((a, b) -> b.compareTo((String)a));
            fotos = l;
            lidoEm = Util.m_137550_();
        }
        return fotos;
    }

    public static void mudou() {
        fotos = null;
    }

    @Nullable
    public static ImageCache.Entry imagem(String nome, int lado) {
        if (nome == null || nome.isBlank() || nome.contains("/") || nome.contains("\\")) {
            return null;
        }
        String k = lado + "|" + nome;
        Pega p = PEGAS.get(k);
        if (p == null) {
            p = new Pega(ImageCache.acquire(PREFIXO + nome, lado), new long[1]);
            PEGAS.put(k, p);
        }
        p.uso[0] = Util.m_137550_();
        return p.e;
    }

    @Nullable
    public static ResourceLocation textura(String nome, int lado) {
        ImageCache.Entry e = Galeria.imagem(nome, lado);
        return e != null && e.status() == ImageCache.Status.READY ? e.texture() : null;
    }

    @Nullable
    public static int[] tamanho(String nome, int lado) {
        int[] nArray;
        ImageCache.Entry e = Galeria.imagem(nome, lado);
        if (e != null && e.status() == ImageCache.Status.READY && e.width() > 0) {
            int[] nArray2 = new int[2];
            nArray2[0] = e.width();
            nArray = nArray2;
            nArray2[1] = e.height();
        } else {
            nArray = null;
        }
        return nArray;
    }

    @Nullable
    public static ResourceLocation texturaPapel(String arquivo) {
        return Galeria.textura(arquivo, 1024);
    }

    @Nullable
    public static int[] tamanho(String arquivo) {
        return Galeria.tamanho(arquivo, 1024);
    }

    public static boolean desenhar(Tela t, String nome, int lado, int x, int y, int w, int h) {
        ResourceLocation tex = Galeria.textura(nome, lado);
        int[] tam = Galeria.tamanho(nome, lado);
        if (tex == null || tam == null) {
            return false;
        }
        float iw = tam[0];
        float ih = tam[1];
        float alvo = (float)w / (float)h;
        float u = 0.0f;
        float v = 0.0f;
        float uw = iw;
        float vh = ih;
        if (iw / ih > alvo) {
            uw = ih * alvo;
            u = (iw - uw) / 2.0f;
        } else {
            vh = iw / alvo;
            v = (ih - vh) / 2.0f;
        }
        t.imgParte(tex, x, y, w, h, u, v, Math.max(1, Math.round(uw)), Math.max(1, Math.round(vh)), (int)iw, (int)ih);
        return true;
    }

    public static void tick() {
        long agora = Util.m_137550_();
        Iterator<Pega> it = PEGAS.values().iterator();
        while (it.hasNext()) {
            Pega p = it.next();
            if (agora - p.uso[0] <= 4000L) continue;
            ImageCache.release(p.e);
            it.remove();
        }
    }

    public static void soltarTudo() {
        for (Pega p : PEGAS.values()) {
            ImageCache.release(p.e);
        }
        PEGAS.clear();
    }

    public static void salvar(NativeImage img, @Nullable Consumer<String> pronto) {
        String nome = "foto-" + new SimpleDateFormat("yyyyMMdd-HHmmss-SSS").format(new Date()) + "-d" + Relogio.dia() + "-" + Relogio.hora().replace(":", "") + ".png";
        Path p = Galeria.pasta().resolve(nome);
        Util.m_183992_().execute(() -> {
            boolean ok = false;
            try {
                Files.createDirectories(p.getParent(), new FileAttribute[0]);
                img.m_85066_(p);
                ok = true;
            }
            catch (IOException e) {
                CineBloco.LOG.warn("[CineBloco] n\u00e3o deu para guardar a foto: {}", (Object)e.toString());
            }
            finally {
                img.close();
            }
            boolean salvou = ok;
            Minecraft.m_91087_().execute(() -> {
                Galeria.mudou();
                if (salvou && pronto != null) {
                    pronto.accept(nome);
                }
            });
        });
    }

    public static boolean apagar(String nome) {
        if (nome == null || nome.contains("/") || nome.contains("\\")) {
            return false;
        }
        try {
            boolean ok = Files.deleteIfExists(Galeria.pasta().resolve(nome));
            Iterator<Map.Entry<String, Pega>> it = PEGAS.entrySet().iterator();
            while (it.hasNext()) {
                Map.Entry<String, Pega> e = it.next();
                if (!e.getKey().endsWith("|" + nome)) continue;
                ImageCache.release(e.getValue().e);
                it.remove();
            }
            if (("foto:" + nome).equals(Preferencias.papel)) {
                Preferencias.papel = "noite";
                Preferencias.salvar();
            }
            Galeria.mudou();
            return ok;
        }
        catch (IOException e) {
            CineBloco.LOG.warn("[CineBloco] n\u00e3o deu para apagar a foto: {}", (Object)e.toString());
            return false;
        }
    }

    public static void abrirPasta() {
        try {
            Files.createDirectories(Galeria.pasta(), new FileAttribute[0]);
        }
        catch (IOException iOException) {
            // empty catch block
        }
        Util.m_137581_().m_137644_(Galeria.pasta().toFile());
    }

    public static String quando(String nome) {
        Matcher m = MUNDO.matcher(nome);
        if (m.find()) {
            long d = Long.parseLong(m.group(1));
            String h = m.group(2).substring(0, 2) + ":" + m.group(2).substring(2);
            return Component.m_237110_((String)"cinebloco.peraos.data", (Object[])new Object[]{Component.m_237115_((String)("cinebloco.peraos.semana_curta." + Relogio.semana(d))), d}).getString() + " \u00b7 " + h;
        }
        try {
            Date d = new SimpleDateFormat("yyyyMMdd-HHmmss").parse(nome.substring(5, 20));
            return new SimpleDateFormat("dd/MM HH:mm").format(d);
        }
        catch (Exception e) {
            return nome;
        }
    }

    static {
        PEGAS = new HashMap<String, Pega>();
    }

    private record Pega(ImageCache.Entry e, long[] uso) {
    }
}

