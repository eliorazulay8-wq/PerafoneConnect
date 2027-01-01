package com.perafone.calls;
import net.minecraft.Util;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import java.net.URI;
import java.nio.file.*;
import java.io.IOException;
final class PeraWebLaunch {
    static final String DEFAULT_URL="https://perafone-ai-studio.vercel.app/";
    static Path file(){return Minecraft.getInstance().gameDirectory.toPath().resolve("config").resolve("perafone-cloud-ai-url.txt");}
    static String configured(){try{String s=Files.readString(file()).strip();return s.isEmpty()?DEFAULT_URL:validated(s).toString();}catch(Exception e){return DEFAULT_URL;}}
    static URI validated(String url){
        if(url.length()>500)throw new IllegalArgumentException("URL too long");
        URI u=URI.create(url.strip());
        if(!"https".equalsIgnoreCase(u.getScheme())||u.getHost()==null||u.getUserInfo()!=null||u.getFragment()!=null||u.getQuery()!=null||u.getPort()!=-1)throw new IllegalArgumentException("Enter the HTTPS website URL without a query or password.");
        return u;
    }
    static void save(String url)throws IOException{URI u=validated(url);Files.createDirectories(file().getParent());Files.writeString(file(),u.toString()+"\n");}
    static void settings(){Minecraft.getInstance().setScreen(new PeraCloudUrlScreen(Minecraft.getInstance().screen));}
    static String open(){
        try{String url=configured();if(url.isEmpty()){settings();return "Set the shared AI website URL."; }Util.getPlatform().openUri(validated(url));return "Cloud AI website opened in browser.";}
        catch(Exception|LinkageError e){return "Cannot open cloud AI website. Check URL in AI Settings.";}
    }
}
