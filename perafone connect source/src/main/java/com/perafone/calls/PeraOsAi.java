package com.perafone.calls;
import java.util.*;
import java.nio.file.*;
import java.nio.charset.StandardCharsets;
import java.io.IOException;

/** Local chat prompts and strict data-only package generation. */
final class PeraOsAi {
    static final String CHAT="You are the PeraOS update assistant for a Minecraft mod. Help plan updates, answer questions, and refine releases. A .peraos update supports version, release notes, RGB accent color and one optional PeraScript app. It cannot change native Java, Minecraft blocks, external systems or engine code. Keep replies concise. Never request API keys or secrets. No actions are taken automatically.";
    static final String BUILD="""
        Generate ONLY a valid JSON object for a .peraos release. No markdown, no commentary. Exact fields:
        {"format":"peraos-1","version":"2.1","notes":"Describe actual changes","accent":2653033,"script":"app My Tools\\ncolor #287B69\\ntext Count items.\\ncounter 0\\nbutton Add|add 1"}
        version 1-32 ASCII letters, digits, spaces, . _ + -; notes max 360 chars. Accent decimal 0-16777215. Script empty or valid PeraScript, max 4500 chars. Do not promise changes beyond the version, notes, theme and bundled sandboxed app. No executable Java, packages, native code, networking, OS commands or game assets.
        """+"The following language instructions apply only to the JSON script field, not the outer response. "+PeraScript.AI_INSTRUCTIONS.replace("Output one original PeraScript program, no markdown.","Write one original PeraScript program as the script string.");
    static PeraOsRelease decode(String raw){
        String s=raw.strip();if(s.startsWith("```")){int first=s.indexOf('\n'),last=s.lastIndexOf("```");if(first<0||last<=first)throw new IllegalArgumentException("Incomplete package");s=s.substring(first+1,last).strip();}
        return PeraOsPackage.parse(s);
    }
    static Path save(Path game,PeraOsRelease release)throws IOException{
        Path folder=PeraOsPackage.folder(game);String stem="PeraOS-"+release.version().replaceAll("[^A-Za-z0-9._-]","-");
        for(int i=0;i<100;i++){Path p=folder.resolve(stem+(i==0?"":"-"+i)+".peraos");try{Files.writeString(p,PeraOsPackage.encode(release)+"\n",StandardCharsets.UTF_8,StandardOpenOption.CREATE_NEW);return p;}catch(FileAlreadyExistsException ignored){}}
        throw new IOException("Too many files with the same release name");
    }
}
