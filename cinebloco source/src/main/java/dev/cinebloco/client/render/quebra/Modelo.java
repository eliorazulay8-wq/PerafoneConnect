/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.google.gson.JsonArray
 *  com.google.gson.JsonElement
 *  com.google.gson.JsonObject
 *  com.google.gson.JsonParser
 *  javax.annotation.Nullable
 *  net.minecraft.client.Minecraft
 *  net.minecraft.client.renderer.texture.TextureAtlasSprite
 *  net.minecraft.resources.ResourceLocation
 *  net.minecraft.server.packs.resources.Resource
 *  net.minecraft.world.inventory.InventoryMenu
 *  net.minecraft.world.level.block.state.BlockState
 *  net.minecraft.world.level.block.state.properties.Property
 *  net.minecraftforge.registries.ForgeRegistries
 *  org.joml.Quaternionf
 *  org.joml.Vector3f
 *  org.joml.Vector3fc
 */
package dev.cinebloco.client.render.quebra;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import dev.cinebloco.CineBloco;
import dev.cinebloco.client.render.quebra.Solido;
import java.io.BufferedReader;
import java.io.Reader;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import javax.annotation.Nullable;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.Resource;
import net.minecraft.world.inventory.InventoryMenu;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraftforge.registries.ForgeRegistries;
import org.joml.Quaternionf;
import org.joml.Vector3f;
import org.joml.Vector3fc;

final class Modelo {
    private static final Montado VAZIO = new Montado(List.of(), new Quaternionf(), null);
    private static final Map<BlockState, Montado> GUARDADOS = new HashMap<BlockState, Montado>();
    private static final Map<String, Montado> ARQUIVOS = new HashMap<String, Montado>();
    private static final String[] FACES = new String[]{"down", "up", "north", "south", "west", "east"};

    private Modelo() {
    }

    static TextureAtlasSprite folha(String nome) {
        return (TextureAtlasSprite)Minecraft.m_91087_().m_91258_(InventoryMenu.f_39692_).apply(CineBloco.id("block/" + nome));
    }

    static Montado de(BlockState state) {
        Montado m = GUARDADOS.get(state);
        if (m != null && m.folha != null && m.folha != Minecraft.m_91087_().m_91258_(InventoryMenu.f_39692_).apply(m.folha.m_245424_().m_246162_())) {
            GUARDADOS.clear();
            ARQUIVOS.clear();
            m = null;
        }
        if (m == null) {
            try {
                m = Modelo.ler(state);
            }
            catch (Exception e) {
                CineBloco.LOG.warn("CineBloco: n\u00e3o deu para ler as pe\u00e7as de {}: {}", (Object)state, (Object)e.toString());
                m = VAZIO;
            }
            GUARDADOS.put(state, m);
        }
        return m;
    }

    static Montado doArquivo(String nome) {
        Montado m = ARQUIVOS.get(nome);
        if (m != null && m.folha != null && m.folha != Minecraft.m_91087_().m_91258_(InventoryMenu.f_39692_).apply(m.folha.m_245424_().m_246162_())) {
            GUARDADOS.clear();
            ARQUIVOS.clear();
            m = null;
        }
        if (m == null) {
            try {
                m = Modelo.montar(CineBloco.id("block/" + nome), new Quaternionf());
            }
            catch (Exception e) {
                CineBloco.LOG.warn("CineBloco: n\u00e3o deu para ler as pe\u00e7as de {}: {}", (Object)nome, (Object)e.toString());
                m = VAZIO;
            }
            ARQUIVOS.put(nome, m);
        }
        return m;
    }

    private static JsonObject json(ResourceLocation arquivo) throws Exception {
        Optional r = Minecraft.m_91087_().m_91098_().m_213713_(arquivo);
        if (r.isEmpty()) {
            throw new IllegalStateException("sem " + arquivo);
        }
        try (BufferedReader in = ((Resource)r.get()).m_215508_();){
            JsonObject jsonObject = JsonParser.parseReader((Reader)in).getAsJsonObject();
            return jsonObject;
        }
    }

    private static Montado ler(BlockState state) throws Exception {
        ResourceLocation id = ForgeRegistries.BLOCKS.getKey((Object)state.m_60734_());
        if (id == null) {
            return VAZIO;
        }
        JsonObject bs = Modelo.json(new ResourceLocation(id.m_135827_(), "blockstates/" + id.m_135815_() + ".json"));
        if (!bs.has("variants")) {
            return VAZIO;
        }
        for (Map.Entry v : bs.getAsJsonObject("variants").entrySet()) {
            if (!Modelo.vale(state, (String)v.getKey())) continue;
            JsonObject o = ((JsonElement)v.getValue()).isJsonArray() ? ((JsonElement)v.getValue()).getAsJsonArray().get(0).getAsJsonObject() : ((JsonElement)v.getValue()).getAsJsonObject();
            int x = o.has("x") ? o.get("x").getAsInt() : 0;
            int y = o.has("y") ? o.get("y").getAsInt() : 0;
            Quaternionf giro = new Quaternionf().rotateYXZ((float)Math.toRadians(-y), (float)Math.toRadians(-x), 0.0f);
            return Modelo.montar(new ResourceLocation(o.get("model").getAsString()), giro);
        }
        return VAZIO;
    }

    private static boolean vale(BlockState state, String chave) {
        if (chave.isEmpty()) {
            return true;
        }
        for (String par : chave.split(",")) {
            int i = par.indexOf(61);
            if (i < 0) {
                return false;
            }
            Property p = state.m_60734_().m_49965_().m_61081_(par.substring(0, i));
            if (p != null && Modelo.nome(state, p).equals(par.substring(i + 1))) continue;
            return false;
        }
        return true;
    }

    private static <T extends Comparable<T>> String nome(BlockState state, Property<T> p) {
        return p.m_6940_(state.m_61143_(p));
    }

    private static Montado montar(ResourceLocation modelo, Quaternionf giro) throws Exception {
        JsonObject m = Modelo.json(new ResourceLocation(modelo.m_135827_(), "models/" + modelo.m_135815_() + ".json"));
        if (!m.has("elements") || !m.has("textures")) {
            return VAZIO;
        }
        JsonObject tex = m.getAsJsonObject("textures");
        HashMap<String, TextureAtlasSprite> folhas = new HashMap<String, TextureAtlasSprite>();
        TextureAtlasSprite primeira = null;
        for (Map.Entry t : tex.entrySet()) {
            if (((String)t.getKey()).equals("particle")) continue;
            TextureAtlasSprite sp = (TextureAtlasSprite)Minecraft.m_91087_().m_91258_(InventoryMenu.f_39692_).apply(new ResourceLocation(((JsonElement)t.getValue()).getAsString()));
            folhas.put("#" + (String)t.getKey(), sp);
            if (primeira != null) continue;
            primeira = sp;
        }
        if (primeira == null) {
            return VAZIO;
        }
        ArrayList<Solido> pecas = new ArrayList<Solido>();
        for (JsonElement el : m.getAsJsonArray("elements")) {
            Solido s = Modelo.peca(el.getAsJsonObject(), folhas, primeira);
            if (s == null) continue;
            pecas.add(s);
        }
        return new Montado(List.copyOf(pecas), giro, primeira);
    }

    @Nullable
    private static Solido peca(JsonObject e, Map<String, TextureAtlasSprite> folhas, TextureAtlasSprite primeira) {
        if (!e.has("faces")) {
            return null;
        }
        float[] de = Modelo.tres(e.getAsJsonArray("from"));
        float[] ate = Modelo.tres(e.getAsJsonArray("to"));
        Vector3f centro = new Vector3f((de[0] + ate[0]) / 32.0f, (de[1] + ate[1]) / 32.0f, (de[2] + ate[2]) / 32.0f);
        float hx = Math.max(0.0015f, (ate[0] - de[0]) / 32.0f);
        float hy = Math.max(0.0015f, (ate[1] - de[1]) / 32.0f);
        float hz = Math.max(0.0015f, (ate[2] - de[2]) / 32.0f);
        Quaternionf giro = new Quaternionf();
        if (e.has("rotation")) {
            JsonObject r = e.getAsJsonObject("rotation");
            float ang = (float)Math.toRadians(r.get("angle").getAsFloat());
            String eixo = r.get("axis").getAsString();
            giro.rotationAxis(ang, eixo.equals("x") ? 1.0f : 0.0f, eixo.equals("y") ? 1.0f : 0.0f, eixo.equals("z") ? 1.0f : 0.0f);
            float[] o = Modelo.tres(r.getAsJsonArray("origin"));
            Vector3f origem = new Vector3f(o[0] / 16.0f, o[1] / 16.0f, o[2] / 16.0f);
            giro.transform(centro.sub((Vector3fc)origem)).add((Vector3fc)origem);
        }
        float[][] uv = new float[6][];
        int[] tinta = new int[]{-1, -1, -1, -1, -1, -1};
        TextureAtlasSprite folha = primeira;
        JsonObject faces = e.getAsJsonObject("faces");
        for (int f = 0; f < 6; ++f) {
            JsonObject face;
            if (!faces.has(FACES[f]) || !(face = faces.getAsJsonObject(FACES[f])).has("uv")) continue;
            JsonArray a = face.getAsJsonArray("uv");
            float u1 = a.get(0).getAsFloat();
            float v1 = a.get(1).getAsFloat();
            float u2 = a.get(2).getAsFloat();
            float v2 = a.get(3).getAsFloat();
            float[][] cantos = new float[][]{{u1, v1}, {u1, v2}, {u2, v2}, {u2, v1}};
            int vira = face.has("rotation") ? face.get("rotation").getAsInt() / 90 : 0;
            uv[f] = new float[8];
            for (int k = 0; k < 4; ++k) {
                float[] c = cantos[(k + vira) % 4];
                uv[f][k * 2] = c[0];
                uv[f][k * 2 + 1] = c[1];
            }
            if (face.has("tintindex")) {
                tinta[f] = face.get("tintindex").getAsInt();
            }
            if (!face.has("texture") || !folhas.containsKey(face.get("texture").getAsString())) continue;
            folha = folhas.get(face.get("texture").getAsString());
        }
        return new Solido(e.has("name") ? e.get("name").getAsString() : "", centro, giro, hx, hy, hz, uv, tinta, folha);
    }

    private static float[] tres(JsonArray a) {
        return new float[]{a.get(0).getAsFloat(), a.get(1).getAsFloat(), a.get(2).getAsFloat()};
    }

    record Montado(List<Solido> pecas, Quaternionf giro, @Nullable TextureAtlasSprite folha) {
        @Nullable
        Solido peca(String nome) {
            for (Solido s : this.pecas) {
                if (!s.nome.equals(nome)) continue;
                return s;
            }
            return null;
        }
    }
}

