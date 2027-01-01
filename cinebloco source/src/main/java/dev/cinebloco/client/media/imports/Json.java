/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.google.gson.JsonElement
 *  com.google.gson.JsonObject
 */
package dev.cinebloco.client.media.imports;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;

final class Json {
    private Json() {
    }

    static String str(JsonObject o, String key) {
        if (o == null) {
            return "";
        }
        JsonElement e = o.get(key);
        if (e == null || e.isJsonNull() || !e.isJsonPrimitive()) {
            return "";
        }
        return e.getAsString();
    }

    static long num(JsonObject o, String key) {
        if (o == null) {
            return 0L;
        }
        JsonElement e = o.get(key);
        if (e == null || e.isJsonNull() || !e.isJsonPrimitive()) {
            return 0L;
        }
        try {
            return (long)e.getAsDouble();
        }
        catch (NumberFormatException ex) {
            return 0L;
        }
    }

    static JsonObject obj(JsonObject o, String key) {
        if (o == null) {
            return null;
        }
        JsonElement e = o.get(key);
        return e != null && e.isJsonObject() ? e.getAsJsonObject() : null;
    }
}

