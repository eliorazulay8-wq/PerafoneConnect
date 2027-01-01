package com.perafone.calls;
import com.google.gson.*;
import java.util.*;

/** Immutable, data-only OS release. No Java, native code, or remote commands. */
record PeraOsRelease(UUID id,String version,String notes,int accent,String script) {
    static final int MAX_NOTES=360,MAX_SCRIPT=12000;
    static final UUID BASE_ID=new UUID(0,0);
    static final PeraOsRelease BASE=new PeraOsRelease(BASE_ID,"1.0","Factory PeraOS",0x35556b,"");
    PeraOsRelease{
        Objects.requireNonNull(id);Objects.requireNonNull(version);Objects.requireNonNull(notes);Objects.requireNonNull(script);
        version=version.strip();notes=notes.strip();
        if(!version.matches("[A-Za-z0-9][A-Za-z0-9 ._+-]{0,31}"))throw new IllegalArgumentException("Version must be 1-32 letters, digits or . _ + -");
        if(notes.length()>MAX_NOTES||notes.chars().anyMatch(c->Character.isISOControl(c)&&c!='\n'&&c!='\t'))throw new IllegalArgumentException("Release notes must be 360 characters or fewer");
        if(accent<0||accent>0xffffff)throw new IllegalArgumentException("Invalid theme color");
        if(script.length()>MAX_SCRIPT)throw new IllegalArgumentException("App code too long");
        if(!script.isBlank())PeraScript.parse(script);else script="";
        if(new JsonPrimitive(script).toString().length()>28000)throw new IllegalArgumentException("App exceeds network packet limit");
    }
    static PeraOsRelease build(JsonObject j){return new PeraOsRelease(UUID.randomUUID(),j.get("version").getAsString(),j.get("notes").getAsString(),j.get("accent").getAsInt(),j.get("script").getAsString());}
    JsonObject summary(){JsonObject j=new JsonObject();j.addProperty("id",id.toString());j.addProperty("version",version);j.addProperty("notes",notes);j.addProperty("accent",accent);j.addProperty("hasApp",!script.isEmpty());return j;}
    JsonObject payload(){JsonObject j=summary();j.addProperty("script",script);return j;}
    static PeraOsRelease read(String text){JsonObject j=JsonParser.parseString(text).getAsJsonObject();return new PeraOsRelease(UUID.fromString(j.get("id").getAsString()),j.get("version").getAsString(),j.get("notes").getAsString(),j.get("accent").getAsInt(),j.get("script").getAsString());}
    boolean differs(PeraOsRelease current){return !id.equals(BASE_ID)&&!id.equals(current.id);}
}
