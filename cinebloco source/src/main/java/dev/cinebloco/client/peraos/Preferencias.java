/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.google.gson.Gson
 *  com.google.gson.GsonBuilder
 *  com.google.gson.JsonArray
 *  com.google.gson.JsonElement
 *  com.google.gson.JsonObject
 *  com.google.gson.JsonParser
 *  net.minecraft.client.Minecraft
 */
package dev.cinebloco.client.peraos;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import dev.cinebloco.CineBloco;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.OpenOption;
import java.nio.file.Path;
import java.nio.file.attribute.FileAttribute;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import net.minecraft.client.Minecraft;

public final class Preferencias {
    public static String papel = "noite";
    public static float brilho = 1.0f;
    public static int bloqueio = 120;
    public static boolean somToque = true;
    public static boolean alarmeNoite;
    public static boolean alarmeDia;
    public static final List<Alarme> alarmes;
    private static final int MAX_ALARMES = 24;
    public static boolean automatico;
    public static final List<String> buscas;
    private static final int MAX_BUSCAS = 8;
    private static boolean carregado;
    private static final Gson GSON;

    private Preferencias() {
    }

    public static boolean novoAlarme(int minuto) {
        for (Alarme a : alarmes) {
            if (a.minuto != minuto) continue;
            a.ligado = true;
            Preferencias.salvar();
            return true;
        }
        if (alarmes.size() >= 24) {
            return false;
        }
        alarmes.add(new Alarme(minuto, true));
        Preferencias.ordenarAlarmes();
        Preferencias.salvar();
        return true;
    }

    public static void ordenarAlarmes() {
        alarmes.sort((a, b) -> Integer.compare(a.minuto, b.minuto));
    }

    private static Path arquivo() {
        return Minecraft.m_91087_().f_91069_.toPath().resolve("cinebloco").resolve("peraos.json");
    }

    public static void carregar() {
        if (carregado) {
            return;
        }
        carregado = true;
        try {
            Path p = Preferencias.arquivo();
            if (!Files.exists(p, new LinkOption[0])) {
                return;
            }
            JsonObject o = JsonParser.parseString((String)Files.readString(p, StandardCharsets.UTF_8)).getAsJsonObject();
            if (o.has("papel")) {
                papel = o.get("papel").getAsString();
            }
            if (o.has("brilho")) {
                brilho = Math.max(0.35f, Math.min(1.0f, o.get("brilho").getAsFloat()));
            }
            if (o.has("bloqueio")) {
                bloqueio = Math.max(0, o.get("bloqueio").getAsInt());
            }
            if (o.has("somToque")) {
                somToque = o.get("somToque").getAsBoolean();
            }
            if (o.has("automatico")) {
                automatico = o.get("automatico").getAsBoolean();
            }
            alarmeNoite = o.has("alarmeNoite") && o.get("alarmeNoite").getAsBoolean();
            alarmeDia = o.has("alarmeDia") && o.get("alarmeDia").getAsBoolean();
            alarmes.clear();
            if (o.has("alarmes")) {
                for (JsonElement e : o.getAsJsonArray("alarmes")) {
                    JsonObject a = e.getAsJsonObject();
                    if (alarmes.size() >= 24 || !a.has("minuto")) continue;
                    alarmes.add(new Alarme(a.get("minuto").getAsInt(), !a.has("ligado") || a.get("ligado").getAsBoolean()));
                }
                Preferencias.ordenarAlarmes();
            }
            buscas.clear();
            if (o.has("buscas")) {
                for (JsonElement e : o.getAsJsonArray("buscas")) {
                    if (buscas.size() >= 8) continue;
                    buscas.add(e.getAsString());
                }
            }
        }
        catch (Exception e) {
            CineBloco.LOG.warn("[CineBloco] prefer\u00eancias do PeraOS com defeito: {}", (Object)e.toString());
        }
    }

    public static void lembrarBusca(String q) {
        String t = q.strip();
        if (t.isEmpty()) {
            return;
        }
        buscas.removeIf(x -> x.toLowerCase(Locale.ROOT).equals(t.toLowerCase(Locale.ROOT)));
        buscas.add(0, t);
        while (buscas.size() > 8) {
            buscas.remove(buscas.size() - 1);
        }
        Preferencias.salvar();
    }

    public static void esquecerBusca(String q) {
        if (buscas.remove(q)) {
            Preferencias.salvar();
        }
    }

    public static void salvar() {
        try {
            JsonObject o = new JsonObject();
            o.addProperty("papel", papel);
            o.addProperty("brilho", (Number)Float.valueOf(brilho));
            o.addProperty("bloqueio", (Number)bloqueio);
            o.addProperty("somToque", Boolean.valueOf(somToque));
            o.addProperty("automatico", Boolean.valueOf(automatico));
            o.addProperty("alarmeNoite", Boolean.valueOf(alarmeNoite));
            o.addProperty("alarmeDia", Boolean.valueOf(alarmeDia));
            JsonArray al = new JsonArray();
            for (Alarme alarme : alarmes) {
                JsonObject j = new JsonObject();
                j.addProperty("minuto", (Number)alarme.minuto);
                j.addProperty("ligado", Boolean.valueOf(alarme.ligado));
                al.add((JsonElement)j);
            }
            o.add("alarmes", (JsonElement)al);
            JsonArray b = new JsonArray();
            for (String q : buscas) {
                b.add(q);
            }
            o.add("buscas", (JsonElement)b);
            Path path = Preferencias.arquivo();
            Files.createDirectories(path.getParent(), new FileAttribute[0]);
            Files.writeString(path, (CharSequence)GSON.toJson((JsonElement)o), StandardCharsets.UTF_8, new OpenOption[0]);
        }
        catch (Exception e) {
            CineBloco.LOG.warn("[CineBloco] n\u00e3o deu para salvar as prefer\u00eancias do PeraOS: {}", (Object)e.toString());
        }
    }

    static {
        alarmes = new ArrayList<Alarme>();
        automatico = true;
        buscas = new ArrayList<String>();
        GSON = new GsonBuilder().setPrettyPrinting().create();
    }

    public static final class Alarme {
        public int minuto;
        public boolean ligado;

        public Alarme(int minuto, boolean ligado) {
            this.minuto = Math.floorMod(minuto, 1440);
            this.ligado = ligado;
        }
    }
}

