package com.perafone.calls;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.util.*;
/** Explicit user-operated file picker, separate from the script runtime. */
final class PeraFiles {
    static String filename(String input){String s=input.strip();if(s.toLowerCase(Locale.ROOT).endsWith(".pera"))s=s.substring(0,s.length()-5);if(!s.matches("[A-Za-z0-9][A-Za-z0-9 _-]{0,39}"))throw new IllegalArgumentException("Use 1-40 letters, numbers, spaces, _ or -");return s+".pera";}
    static Path root(Path game)throws IOException{Path root=game.resolve("perafone_scripts");Files.createDirectories(root);if(Files.isSymbolicLink(root)||!Files.isDirectory(root,LinkOption.NOFOLLOW_LINKS))throw new IOException("Invalid scripts folder");return root;}
    static List<String> list(Path root)throws IOException{try(var files=Files.list(root)){return files.filter(p->Files.isRegularFile(p,LinkOption.NOFOLLOW_LINKS)&&p.getFileName().toString().toLowerCase(Locale.ROOT).endsWith(".pera")).map(p->p.getFileName().toString()).filter(n->{try{return filename(n).equals(n);}catch(Exception e){return false;}}).sorted(String.CASE_INSENSITIVE_ORDER).limit(200).toList();}}
    static String read(Path root,String input)throws IOException{Path path=root.resolve(filename(input));if(!Files.isRegularFile(path,LinkOption.NOFOLLOW_LINKS))throw new IOException("File unavailable");try(var in=Files.newInputStream(path,LinkOption.NOFOLLOW_LINKS)){byte[] data=in.readNBytes(PeraScript.MAX_SOURCE*4+1);if(data.length>PeraScript.MAX_SOURCE*4)throw new IOException("File too large");String s=new String(data,StandardCharsets.UTF_8);if(s.length()>PeraScript.MAX_SOURCE)throw new IOException("File too large");return s;}}
    static void save(Path root,String name,String code)throws IOException{if(code.length()>PeraScript.MAX_SOURCE)throw new IOException("File too large");Files.writeString(root.resolve(filename(name)),code,StandardCharsets.UTF_8,StandardOpenOption.CREATE_NEW,StandardOpenOption.WRITE,LinkOption.NOFOLLOW_LINKS);}
}
