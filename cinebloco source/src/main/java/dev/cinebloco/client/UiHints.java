/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.google.gson.JsonObject
 *  com.google.gson.JsonParser
 *  javax.annotation.Nullable
 *  net.minecraftforge.fml.loading.FMLPaths
 */
package dev.cinebloco.client;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import dev.cinebloco.CineBloco;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.OpenOption;
import java.nio.file.Path;
import java.nio.file.attribute.FileAttribute;
import javax.annotation.Nullable;
import net.minecraftforge.fml.loading.FMLPaths;

public final class UiHints {
    private static final int WHEEL_LEARNED = 3;
    private static final int VOLUME_CONFLICT_MAX = 3;
    private static final int BUTTONS_LEARNED = 3;
    @Nullable
    private static JsonObject data;

    private UiHints() {
    }

    public static boolean showWheelHint() {
        return UiHints.count("rodaAberta") < 3;
    }

    public static void wheelOpened() {
        int n = UiHints.count("rodaAberta");
        if (n < 3) {
            UiHints.put("rodaAberta", n + 1);
        }
    }

    public static boolean showScreenButtonsHint() {
        return UiHints.count("botoesTela") < 3;
    }

    public static void screenButtonsUsed() {
        int n = UiHints.count("botoesTela");
        if (n < 3) {
            UiHints.put("botoesTela", n + 1);
        }
    }

    public static boolean volumeConflictHint() {
        int n = UiHints.count("avisoTeclasVolume");
        if (n >= 3) {
            return false;
        }
        UiHints.put("avisoTeclasVolume", n + 1);
        return true;
    }

    private static int count(String key) {
        JsonObject o = UiHints.load();
        try {
            return o.has(key) ? Math.max(0, o.get(key).getAsInt()) : 0;
        }
        catch (Exception e) {
            return 0;
        }
    }

    private static void put(String key, int value) {
        JsonObject o = UiHints.load();
        o.addProperty(key, (Number)value);
        try {
            Files.createDirectories(UiHints.file().getParent(), new FileAttribute[0]);
            Files.writeString(UiHints.file(), (CharSequence)o.toString(), StandardCharsets.UTF_8, new OpenOption[0]);
        }
        catch (Exception ex) {
            CineBloco.LOG.debug("[CineBloco] dicas.json: {}", (Object)ex.getMessage());
        }
    }

    private static JsonObject load() {
        if (data != null) {
            return data;
        }
        data = new JsonObject();
        try {
            if (Files.isRegularFile(UiHints.file(), new LinkOption[0])) {
                data = JsonParser.parseString((String)Files.readString(UiHints.file(), StandardCharsets.UTF_8)).getAsJsonObject();
            }
        }
        catch (Exception exception) {
            // empty catch block
        }
        return data;
    }

    private static Path file() {
        return FMLPaths.GAMEDIR.get().resolve("cinebloco").resolve("dicas.json");
    }
}

