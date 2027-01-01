package com.perafone.calls;
import dev.cinebloco.client.peraos.*;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.ResourceLocation;

/** Original app UI, streams a licensed user-installed game; no game files included. */
final class MinecraftStreamApp extends App {
    private int x,y,w,h;
    static void register(PeraOS os,Tela.Modelo model){if(model==Tela.Modelo.CELULAR&&os.app("perafone_minecraft")==null)os.registrar(new MinecraftStreamApp());}
    static int extraIconIndex(String id){return "perafone_minecraft".equals(id)?17:-1;}
    public String id(){return "perafone_minecraft";}
    public String nome(){return "Minecraft Stream";}
    public ResourceLocation icone(){return ResourceLocation.fromNamespaceAndPath(PerafoneCalls.MOD_ID,"textures/app/icons/minecraft_stream.png");}
    public int fundo(){return 0xff13262d;}public boolean barraEscura(){return true;}
    public void abriu(){PerafoneCalls.sendAction(6,null,"");}
    public void fechou(){PerafoneCalls.sendAction(7,null,"");}
    public void desenhar(Tela t,int x,int y,int w,int h,int mx,int my,float pt){
        this.x=x;this.y=y;this.w=w;this.h=h;
        t.texto("Minecraft Stream",x+5,y+8,0xffe0faf3,.85f);
        t.texto("Java Edition 1.12.2",x+5,y+25,0xffa9cfc7,.75f);
        t.arred(x+5,y+43,w-10,40,5,0xff287b69);
        t.texto("Open game",x+12,y+58,0xffffffff,.9f);
        t.texto("Your installed game",x+5,y+95,0xffacd9d1,.75f);
        t.texto("PeraLink host required",x+5,y+109,0xffacd9d1,.75f);
        t.texto("Play on separate desktop",x+5,y+123,0xffacd9d1,.72f);
    }
    public boolean toque(int mx,int my){if(mx>=x+5&&mx<x+w-5&&my>=y+43&&my<y+83){Minecraft.getInstance().setScreen(new RemoteGameScreen(true));return true;}return false;}
}
