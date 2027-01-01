package com.perafone.calls;
import java.nio.file.*;
import java.io.*;
import java.util.Properties;

/** Client-only non-secret connection preferences. Never stores credentials. */
record MinecraftStreamSettings(int port,int fps,boolean audio,boolean jpeg) {
    static final MinecraftStreamSettings DEFAULT=new MinecraftStreamSettings(5900,120,false,true);
    MinecraftStreamSettings {if(port<1||port>65535||fps<15||fps>240)throw new IllegalArgumentException("Invalid streaming preferences");}
    static Path path(Path game){return game.resolve("config").resolve("perafone-minecraft-stream.properties");}
    static MinecraftStreamSettings load(Path game){
        Path p=path(game);try{if(Files.size(p)>8192)return DEFAULT;Properties v=new Properties();try(var in=Files.newInputStream(p)){v.load(in);}
            return new MinecraftStreamSettings(Integer.parseInt(v.getProperty("port","5900")),Integer.parseInt(v.getProperty("fps","120")),Boolean.parseBoolean(v.getProperty("audio","false")),Boolean.parseBoolean(v.getProperty("jpeg","true")));
        }catch(Exception e){return DEFAULT;}
    }
    void save(Path game)throws IOException{
        Path p=path(game);Files.createDirectories(p.getParent());Properties v=new Properties();v.setProperty("port",Integer.toString(port));v.setProperty("fps",Integer.toString(fps));v.setProperty("audio",Boolean.toString(audio));v.setProperty("jpeg",Boolean.toString(jpeg));
        Path temp=Files.createTempFile(p.getParent(),"pera-stream-", ".tmp");
        try{try(var out=Files.newOutputStream(temp)){v.store(out,"Perafone Minecraft stream preferences (no credentials)");}try{Files.move(temp,p,StandardCopyOption.REPLACE_EXISTING,StandardCopyOption.ATOMIC_MOVE);}catch(AtomicMoveNotSupportedException e){Files.move(temp,p,StandardCopyOption.REPLACE_EXISTING);}}
        finally{Files.deleteIfExists(temp);}
    }
}
