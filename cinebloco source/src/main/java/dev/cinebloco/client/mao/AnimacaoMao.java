/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.google.gson.JsonArray
 *  com.google.gson.JsonElement
 *  com.google.gson.JsonObject
 *  com.google.gson.JsonParser
 *  javax.annotation.Nullable
 *  net.minecraft.resources.ResourceLocation
 *  net.minecraft.server.packs.resources.Resource
 *  net.minecraft.server.packs.resources.ResourceManager
 *  net.minecraft.server.packs.resources.ResourceManagerReloadListener
 *  net.minecraft.world.item.Item
 *  net.minecraftforge.registries.ForgeRegistries
 *  org.joml.Quaternionf
 *  org.joml.Quaternionfc
 *  org.joml.Vector3f
 *  org.joml.Vector3fc
 */
package dev.cinebloco.client.mao;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import dev.cinebloco.CineBloco;
import java.io.BufferedReader;
import java.io.Reader;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import javax.annotation.Nullable;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.Resource;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.server.packs.resources.ResourceManagerReloadListener;
import net.minecraft.world.item.Item;
import net.minecraftforge.registries.ForgeRegistries;
import org.joml.Quaternionf;
import org.joml.Quaternionfc;
import org.joml.Vector3f;
import org.joml.Vector3fc;

public final class AnimacaoMao
implements ResourceManagerReloadListener {
    public static final AnimacaoMao INSTANCIA = new AnimacaoMao();
    private static final Quaternionf TMP = new Quaternionf();
    private static volatile Map<Item, Conjunto> porItem = Map.of();

    private AnimacaoMao() {
    }

    @Nullable
    public static Conjunto de(Item item) {
        return porItem.get(item);
    }

    public void m_6213_(ResourceManager manager) {
        HashMap<Item, Conjunto> novo = new HashMap<Item, Conjunto>();
        for (Map.Entry e : manager.m_214159_("animacoes", rl -> rl.m_135815_().endsWith(".json")).entrySet()) {
            try {
                BufferedReader r = ((Resource)e.getValue()).m_215508_();
                try {
                    JsonObject o = JsonParser.parseReader((Reader)r).getAsJsonObject();
                    Item item = (Item)ForgeRegistries.ITEMS.getValue(new ResourceLocation(o.get("item").getAsString()));
                    if (item == null) continue;
                    int fps = o.get("fps").getAsInt();
                    JsonObject p = o.getAsJsonObject("primeira");
                    JsonObject t = o.getAsJsonObject("terceira");
                    float e3 = t != null && t.has("escala") ? t.get("escala").getAsFloat() : 0.55f;
                    novo.put(item, new Conjunto(p.get("escala").getAsFloat(), e3, AnimacaoMao.clipes(p, fps), AnimacaoMao.clipes(t, fps), AnimacaoMao.conviver(p), AnimacaoMao.fisica(p), AnimacaoMao.uma3(t), AnimacaoMao.sons(o), AnimacaoMao.pecas(o), AnimacaoMao.semPecas(o)));
                }
                finally {
                    if (r == null) continue;
                    ((Reader)r).close();
                }
            }
            catch (Exception ex) {
                CineBloco.LOG.warn("[CineBloco] anima\u00e7\u00e3o da m\u00e3o com defeito: {} ({})", e.getKey(), (Object)ex.toString());
            }
        }
        porItem = Map.copyOf(novo);
    }

    private static Map<String, List<Som>> sons(JsonObject o) {
        if (!o.has("sons")) {
            return Map.of();
        }
        HashMap out = new HashMap();
        for (Map.Entry e : o.getAsJsonObject("sons").entrySet()) {
            ArrayList<Som> lista = new ArrayList<Som>();
            for (JsonElement x : ((JsonElement)e.getValue()).getAsJsonArray()) {
                JsonObject s = x.getAsJsonObject();
                ResourceLocation id = ResourceLocation.m_135820_((String)s.get("som").getAsString());
                if (id == null) continue;
                lista.add(new Som(s.get("t").getAsFloat(), id, AnimacaoMao.num(s, "vol", 1.0f), AnimacaoMao.num(s, "tom", 1.0f)));
            }
            lista.sort(Comparator.comparingDouble(Som::t));
            out.put((String)e.getKey(), List.copyOf(lista));
        }
        return Map.copyOf(out);
    }

    private static Map<String, Peca> pecas(JsonObject o) {
        if (!o.has("pecas")) {
            return Map.of();
        }
        HashMap<String, Peca> out = new HashMap<String, Peca>();
        for (Map.Entry e : o.getAsJsonObject("pecas").entrySet()) {
            JsonObject p = ((JsonElement)e.getValue()).getAsJsonObject();
            ResourceLocation m = ResourceLocation.m_135820_((String)p.get("modelo").getAsString());
            if (m == null) continue;
            out.put((String)e.getKey(), new Peca((String)e.getKey(), m, AnimacaoMao.vec(p, "pivo"), p.has("espelho") ? p.get("espelho").getAsString() : null));
        }
        return Map.copyOf(out);
    }

    private static List<ResourceLocation> semPecas(JsonObject o) {
        if (!o.has("sem_pecas")) {
            return List.of();
        }
        ArrayList<ResourceLocation> out = new ArrayList<ResourceLocation>();
        for (JsonElement x : o.getAsJsonArray("sem_pecas")) {
            ResourceLocation r = ResourceLocation.m_135820_((String)x.getAsString());
            if (r == null) continue;
            out.add(r);
        }
        return List.copyOf(out);
    }

    private static float num(@Nullable JsonObject o, String k, float padrao) {
        return o != null && o.has(k) ? o.get(k).getAsFloat() : padrao;
    }

    private static Conviver conviver(JsonObject p) {
        if (!p.has("conviver")) {
            return Conviver.PADRAO;
        }
        JsonObject c = p.getAsJsonObject("conviver");
        JsonObject o = c.has("ocupada") ? c.getAsJsonObject("ocupada") : null;
        JsonObject e = c.has("espaco") ? c.getAsJsonObject("espaco") : null;
        Conviver d = Conviver.PADRAO;
        return new Conviver(o != null, AnimacaoMao.num(o, "x", d.ox()), AnimacaoMao.num(o, "y", d.oy()), AnimacaoMao.num(o, "z", d.oz()), AnimacaoMao.num(o, "giro", d.giro()), AnimacaoMao.num(o, "arfa", d.arfa()), AnimacaoMao.num(e, "x", d.ex()), AnimacaoMao.num(e, "y", d.ey()), AnimacaoMao.num(e, "z", d.ez()));
    }

    private static Vector3f vec(JsonObject o, String k) {
        if (o == null || !o.has(k)) {
            return new Vector3f();
        }
        JsonArray a = o.getAsJsonArray(k);
        return new Vector3f(a.get(0).getAsFloat(), a.get(1).getAsFloat(), a.get(2).getAsFloat());
    }

    private static Quaternionf graus(Vector3f g) {
        return new Quaternionf().rotationZYX((float)Math.toRadians(g.z), (float)Math.toRadians(g.y), (float)Math.toRadians(g.x));
    }

    @Nullable
    private static Uma3 uma3(@Nullable JsonObject t) {
        if (t == null || !t.has("uma")) {
            return null;
        }
        JsonObject u = t.getAsJsonObject("uma");
        return new Uma3(AnimacaoMao.vec(u, "pos"), AnimacaoMao.graus(AnimacaoMao.vec(u, "giro")), AnimacaoMao.vec(u, "pega"), u.has("braco") ? AnimacaoMao.graus(AnimacaoMao.vec(u, "braco")) : null);
    }

    private static Fisica fisica(JsonObject p) {
        if (!p.has("fisica")) {
            return Fisica.LEVE;
        }
        JsonObject f = p.getAsJsonObject("fisica");
        return new Fisica(Math.max(0.0f, Math.min(1.0f, AnimacaoMao.num(f, "peso", 0.0f))), f.has("duas") && f.get("duas").getAsBoolean(), Math.max(0.0f, Math.min(1.0f, AnimacaoMao.num(f, "corre", 1.0f))));
    }

    private static Map<String, Clipe> clipes(@Nullable JsonObject lado, int fps) {
        HashMap<String, Clipe> out = new HashMap<String, Clipe>();
        if (lado == null) {
            return out;
        }
        for (Map.Entry c : lado.getAsJsonObject("clipes").entrySet()) {
            JsonObject j = ((JsonElement)c.getValue()).getAsJsonObject();
            int quadros = j.get("quadros").getAsInt();
            HashMap<String, float[]> ossos = new HashMap<String, float[]>();
            for (Map.Entry osso : j.getAsJsonObject("ossos").entrySet()) {
                JsonArray a = ((JsonElement)osso.getValue()).getAsJsonArray();
                if (a.size() != quadros * 7) {
                    throw new IllegalArgumentException("osso " + (String)osso.getKey() + " com " + a.size() + " n\u00fameros");
                }
                float[] d = new float[a.size()];
                for (int i = 0; i < d.length; ++i) {
                    d[i] = a.get(i).getAsFloat();
                }
                ossos.put((String)osso.getKey(), d);
            }
            byte[] luz = null;
            if (j.has("luz")) {
                JsonArray a = j.getAsJsonArray("luz");
                luz = new byte[quadros];
                for (int i = 0; i < quadros && i < a.size(); ++i) {
                    luz[i] = (byte)a.get(i).getAsInt();
                }
            }
            out.put((String)c.getKey(), new Clipe(j.get("duracao").getAsFloat(), j.get("laco").getAsBoolean(), fps, quadros, ossos, luz));
        }
        return out;
    }

    public record Conjunto(float escala, float escala3p, Map<String, Clipe> primeira, Map<String, Clipe> terceira, Conviver conviver, Fisica fisica, @Nullable Uma3 uma3, Map<String, List<Som>> sons, Map<String, Peca> pecas, List<ResourceLocation> semPecas) {
        public List<Som> sons(String clipe) {
            return this.sons.getOrDefault(clipe, List.of());
        }

        public boolean temPecas() {
            return !this.pecas.isEmpty() && !this.semPecas.isEmpty();
        }

        @Nullable
        public Clipe p(String nome) {
            return this.primeira.get(nome);
        }

        @Nullable
        public Clipe t(String nome) {
            return this.terceira.get(nome);
        }
    }

    public record Conviver(boolean temOcupada, float ox, float oy, float oz, float giro, float arfa, float ex, float ey, float ez) {
        public static final Conviver PADRAO = new Conviver(false, 5.5f, -2.0f, 1.5f, 30.0f, -16.0f, 1.5f, -4.5f, 0.5f);
    }

    public record Fisica(float peso, boolean duas, float corre) {
        public static final Fisica LEVE = new Fisica(0.0f, false, 1.0f);
    }

    public record Uma3(Vector3f pos, Quaternionf giro, Vector3f pega, @Nullable Quaternionf braco) {
    }

    public record Som(float t, ResourceLocation som, float vol, float tom) {
    }

    public record Peca(String nome, ResourceLocation modelo, Vector3f pivo, @Nullable String espelho) {
        public Vector3f repouso(float escala, Vector3f out) {
            return out.set((Vector3fc)this.pivo).sub(8.0f, 8.0f, 8.0f).mul(escala);
        }
    }

    public static final class Clipe {
        public final float duracao;
        public final boolean laco;
        private final int fps;
        private final int quadros;
        private final Map<String, float[]> ossos;
        @Nullable
        private final byte[] luz;

        Clipe(float duracao, boolean laco, int fps, int quadros, Map<String, float[]> ossos, @Nullable byte[] luz) {
            this.duracao = duracao;
            this.laco = laco;
            this.fps = fps;
            this.quadros = quadros;
            this.ossos = ossos;
            this.luz = luz;
        }

        private float indice(float t) {
            if (this.laco && this.duracao > 0.0f) {
                t %= this.duracao;
            }
            return Math.max(0.0f, Math.min((float)(this.quadros - 1), t * (float)this.fps));
        }

        public Pose osso(String nome, float t, Pose out) {
            float[] d = this.ossos.get(nome);
            if (d == null) {
                out.pos.zero();
                out.rot.identity();
                return out;
            }
            float f = this.indice(t);
            int i0 = (int)f;
            int i1 = Math.min(this.quadros - 1, i0 + 1);
            float a = f - (float)i0;
            int o0 = i0 * 7;
            int o1 = i1 * 7;
            out.pos.set(d[o0] + (d[o1] - d[o0]) * a, d[o0 + 1] + (d[o1 + 1] - d[o0 + 1]) * a, d[o0 + 2] + (d[o1 + 2] - d[o0 + 2]) * a);
            out.rot.set(d[o0 + 3], d[o0 + 4], d[o0 + 5], d[o0 + 6]);
            if (a > 0.0f) {
                out.rot.slerp((Quaternionfc)TMP.set(d[o1 + 3], d[o1 + 4], d[o1 + 5], d[o1 + 6]), a);
            }
            return out;
        }

        public boolean tem(String nome) {
            return this.ossos.containsKey(nome);
        }

        public boolean luz(float t) {
            return this.nivelLuz(t) != 0;
        }

        public int nivelLuz(float t) {
            return this.luz == null ? 1 : this.luz[(int)this.indice(t)];
        }
    }

    public static final class Pose {
        public final Vector3f pos = new Vector3f();
        public final Quaternionf rot = new Quaternionf();

        public Pose set(Pose o) {
            this.pos.set((Vector3fc)o.pos);
            this.rot.set((Quaternionfc)o.rot);
            return this;
        }

        public Pose mistura(Pose o, float a) {
            this.pos.lerp((Vector3fc)o.pos, a);
            this.rot.slerp((Quaternionfc)o.rot, a);
            return this;
        }
    }
}

