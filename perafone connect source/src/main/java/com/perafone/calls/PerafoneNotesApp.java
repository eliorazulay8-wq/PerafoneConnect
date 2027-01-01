package com.perafone.calls;

import dev.cinebloco.client.peraos.App;
import dev.cinebloco.client.peraos.Tela;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.ResourceLocation;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

public final class PerafoneNotesApp extends App {
    private static final int WHITE=0xFFFFFFFF, MUTED=0xFF9EB0C2, BLUE=0xFF347DB5;
    private static String contents;
    private static boolean loaded;
    private int x,y,w,h;

    @Override public String id(){return "perafone_notes";}
    @Override public String nome(){return "Notes";}
    @Override public ResourceLocation icone(){return ResourceLocation.fromNamespaceAndPath(PerafoneCalls.MOD_ID,"textures/app/icons/notes.png");}
    @Override public int fundo(){return 0xFF111A24;}
    @Override public boolean barraEscura(){return true;}

    private static Path file(){
        return Minecraft.getInstance().gameDirectory.toPath().resolve("config").resolve("perafone_connect_notes.txt");
    }
    private static void load(){
        if(loaded)return;
        loaded=true;
        try{Path p=file();if(Files.exists(p))contents=Files.readString(p,StandardCharsets.UTF_8);}
        catch(Exception ignored){}
        if(contents==null)contents="";
    }
    private static void save(){
        try{Path p=file();Files.createDirectories(p.getParent());Files.writeString(p,contents,StandardCharsets.UTF_8);}
        catch(Exception ignored){}
    }

    @Override public void desenhar(Tela t,int x,int y,int w,int h,int mx,int my,float partial){
        this.x=x;this.y=y;this.w=w;this.h=h;load();
        int pad=Math.max(4,w/22);
        t.texto("Notes",x+pad,y+8,WHITE,1F);
        t.texto("Saved on this computer",x+pad,y+20,MUTED,0.72F);
        t.ret(x+pad,y+31,w-pad*2,1,0xFF344657);
        int maxLines=Math.max(1,(h-86)/13);
        String[] lines=contents.split("\\n",-1);
        int first=Math.max(0,lines.length-maxLines);
        int yy=y+42;
        for(int i=first;i<lines.length;i++){
            String line=lines[i];
            int chars=Math.max(8,(w-pad*2)/5);
            for(int start=0;start<line.length();start+=chars){
                if(yy>y+h-37)break;
                t.texto(line.substring(start,Math.min(line.length(),start+chars)),x+pad,yy,WHITE,0.75F);
                yy+=13;
            }
            if(line.isEmpty())yy+=13;
        }
        t.arred(x+pad,y+h-31,w-pad*2,22,4,BLUE);
        t.meio("Tap here to clear notes",y+h-24,WHITE,0.72F,false);
    }

    @Override public boolean toque(int tx,int ty){
        if(tx>=x+4&&tx<x+w-4&&ty>=y+h-31&&ty<y+h-9){contents="";save();return true;}
        return false;
    }
    @Override public boolean tecla(int key,int scan,int modifiers){
        load();
        if(key==259&&!contents.isEmpty()){
            contents=contents.substring(0,contents.length()-1);save();return true;
        }
        if(key==257&&contents.length()<4000){contents+="\n";save();return true;}
        return key==257;
    }
    @Override public boolean caractere(char c,int modifiers){
        load();
        if(!Character.isISOControl(c)&&contents.length()<4000){contents+=c;save();}
        return true;
    }
    @Override public boolean digitando(){return true;}
}
