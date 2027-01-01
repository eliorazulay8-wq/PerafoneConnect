package com.perafone.calls;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.nio.file.attribute.PosixFilePermissions;

/** Only the client reads this key. Never include it in packets, prompts, packages, or reports. */
final class LocalAiSettings {
    private static Path loaded;private static String secret="";private static boolean remember;
    static Path file(Path game){return game.resolve("config").resolve("perafone-ai.local.key");}
    static synchronized String key(Path game){load(game);return secret;}
    static synchronized boolean remembered(Path game){load(game);return remember;}
    private static void load(Path game){
        Path p=file(game).toAbsolutePath().normalize();if(p.equals(loaded))return;loaded=p;secret="";remember=false;
        try{if(Files.isRegularFile(p,LinkOption.NOFOLLOW_LINKS)&&Files.size(p)<=1024){String k=Files.readString(p,StandardCharsets.UTF_8).strip();if(valid(k)){secret=k;remember=true;}}}catch(IOException ignored){}
    }
    static boolean valid(String key){return key!=null&&key.length()>=16&&key.length()<=512&&key.matches("[A-Za-z0-9_-]+");}
    static synchronized void save(Path game,String key,boolean persist)throws IOException{
        if(!valid(key))throw new IllegalArgumentException("Enter a valid API key (no spaces)");
        Path p=file(game).toAbsolutePath().normalize();
        if(persist){
            Files.createDirectories(p.getParent());Path tmp;
            if(Files.getFileStore(p.getParent()).supportsFileAttributeView("posix"))tmp=Files.createTempFile(p.getParent(),"pera-ai-", ".tmp",PosixFilePermissions.asFileAttribute(PosixFilePermissions.fromString("rw-------")));
            else tmp=Files.createTempFile(p.getParent(),"pera-ai-", ".tmp");
            try{Files.writeString(tmp,key,StandardCharsets.UTF_8,StandardOpenOption.TRUNCATE_EXISTING);try{Files.move(tmp,p,StandardCopyOption.REPLACE_EXISTING,StandardCopyOption.ATOMIC_MOVE);}catch(AtomicMoveNotSupportedException e){Files.move(tmp,p,StandardCopyOption.REPLACE_EXISTING);}}finally{Files.deleteIfExists(tmp);}
        }else Files.deleteIfExists(p);
        loaded=p;secret=key;remember=persist;
    }
    static synchronized void clear(Path game)throws IOException{Path p=file(game).toAbsolutePath().normalize();Files.deleteIfExists(p);loaded=p;secret="";remember=false;}
}
