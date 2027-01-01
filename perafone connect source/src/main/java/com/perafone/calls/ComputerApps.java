package com.perafone.calls;

import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import net.minecraft.client.Minecraft;

import java.io.IOException;
import java.lang.reflect.Type;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public final class ComputerApps {
    private static final Gson GSON = new Gson();
    private static final Type MAP_TYPE = new TypeToken<LinkedHashMap<String, String>>() { }.getType();
    private static final Pattern TITLE = Pattern.compile("(?is)<title[^>]*>(.*?)</title>");

    private ComputerApps() { }

    private static Path file() {
        return Minecraft.getInstance().gameDirectory.toPath().resolve("config/perafone_connect/pc_apps.json");
    }

    public static Map<String, String> load() {
        Path file = file();
        if (!Files.isRegularFile(file)) return new LinkedHashMap<>();
        try {
            Map<String, String> apps = GSON.fromJson(Files.readString(file), MAP_TYPE);
            return apps == null ? new LinkedHashMap<>() : new LinkedHashMap<>(apps);
        } catch (IOException | RuntimeException ignored) {
            return new LinkedHashMap<>();
        }
    }

    public static String save(String source) {
        Map<String, String> apps = load();
        Matcher matcher = TITLE.matcher(source);
        String name = matcher.find() ? plainText(matcher.group(1)).strip() : "";
        if (name.isBlank()) name = "My Web App " + (apps.size() + 1);
        if (name.length() > 40) name = name.substring(0, 40);
        apps.put(name, source);
        Path file = file();
        try {
            Files.createDirectories(file.getParent());
            Files.writeString(file, GSON.toJson(apps));
        } catch (IOException ignored) { }
        return name;
    }

    public static String plainText(String html) {
        return html.replaceAll("(?is)<script[^>]*>.*?</script>", " ")
                .replaceAll("(?is)<style[^>]*>.*?</style>", " ")
                .replaceAll("(?i)</(p|h[1-6]|div|br|li|button)\\s*>", "\n")
                .replaceAll("<[^>]*>", " ")
                .replace("&nbsp;", " ").replace("&lt;", "<").replace("&gt;", ">")
                .replace("&amp;", "&").replace("&quot;", "\"")
                .replaceAll("[ \\t]+", " ").replaceAll(" *\\n+ *", "\n").strip();
    }
}
