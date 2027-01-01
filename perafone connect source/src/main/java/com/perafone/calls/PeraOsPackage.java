package com.perafone.calls;
import com.google.gson.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.io.*;
import java.util.*;

/** Portable .peraos version 1: explicit data schema, no archive, JAR or native code. */
final class PeraOsPackage {
    static final String FORMAT="peraos-1";
    static final int MAX_BYTES=65536,MAX_WIRE=32000;
    static final Set<String> FIELDS=Set.of("format","version","notes","accent","script");
    static PeraOsRelease parse(String wire){
        if(wire==null||wire.length()>MAX_WIRE||wire.getBytes(StandardCharsets.UTF_8).length>MAX_BYTES)throw new IllegalArgumentException("Package too large");
        JsonElement root;try{root=JsonParser.parseString(wire);}catch(JsonParseException e){throw new IllegalArgumentException("Invalid PeraOS JSON");}
        if(!root.isJsonObject())throw new IllegalArgumentException("Expected PeraOS package");
        JsonObject j=root.getAsJsonObject();
        if(!j.keySet().equals(FIELDS)||!j.get("format").isJsonPrimitive()||!j.get("format").getAsJsonPrimitive().isString()||!FORMAT.equals(j.get("format").getAsString()))throw new IllegalArgumentException("Unsupported .peraos format or fields");
        for(String k:List.of("version","notes","script"))if(!j.get(k).isJsonPrimitive()||!j.get(k).getAsJsonPrimitive().isString())throw new IllegalArgumentException("Expected text: "+k);
        if(!j.get("accent").isJsonPrimitive()||!j.get("accent").getAsJsonPrimitive().isNumber()||!j.get("accent").getAsString().matches("[0-9]{1,8}"))throw new IllegalArgumentException("Accent must be a decimal RGB integer");
        return PeraOsRelease.build(j);
    }
    static String encode(PeraOsRelease r){JsonObject j=new JsonObject();j.addProperty("format",FORMAT);j.addProperty("version",r.version());j.addProperty("notes",r.notes());j.addProperty("accent",r.accent());j.addProperty("script",r.script());return j.toString();}
    static boolean sameContents(PeraOsRelease a,PeraOsRelease b){return a.version().equals(b.version())&&a.notes().equals(b.notes())&&a.accent()==b.accent()&&a.script().equals(b.script());}
    static Path folder(Path game)throws IOException {Path root=game.resolve("perafone_os_updates");Files.createDirectories(root);return root;}
    static PeraOsRelease read(Path p)throws IOException{
        if(p.getFileName()==null||!p.getFileName().toString().toLowerCase(Locale.ROOT).endsWith(".peraos")||!Files.isRegularFile(p,LinkOption.NOFOLLOW_LINKS))throw new IOException("Choose a regular .peraos file");
        if(Files.size(p)>MAX_BYTES)throw new IOException("Package file too large");
        try(InputStream in=Files.newInputStream(p,LinkOption.NOFOLLOW_LINKS)){byte[] b=in.readNBytes(MAX_BYTES+1);if(b.length>MAX_BYTES)throw new IOException("Package file too large");return parse(new String(b,StandardCharsets.UTF_8));}
    }
    static List<Path> files(Path game)throws IOException{try(var stream=Files.list(folder(game))){return stream.filter(p->p.getFileName().toString().toLowerCase(Locale.ROOT).endsWith(".peraos")&&Files.isRegularFile(p,LinkOption.NOFOLLOW_LINKS)).sorted().limit(256).toList();}}
}
