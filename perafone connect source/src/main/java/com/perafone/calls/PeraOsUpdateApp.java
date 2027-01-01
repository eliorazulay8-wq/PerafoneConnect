package com.perafone.calls;
import com.google.gson.*;
import dev.cinebloco.client.peraos.*;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.ResourceLocation;
import java.util.*;

final class PeraOsUpdateApp extends App {
    private int x,y,w,h,mode,field,accentIndex,notePage,backMode;
    private long seen=-1;private JsonObject state;private MiniRuntime runtime;
    private String version="2.0",notes="",script="",error="";
    private boolean confirm;
    private static final int[] ACCENTS={0x35556b,0x287b69,0x7253a2,0x9b542a,0x2c579d,0x983f65,0x424a54,0x9c7626};
    static void register(PeraOS os,Tela.Modelo model){if(model==Tela.Modelo.CELULAR&&os.app("perafone_os_update")==null)os.registrar(new PeraOsUpdateApp());}
    static int extraIconIndex(String id){return "perafone_os_update".equals(id)?18:MinecraftStreamApp.extraIconIndex(id);}
    public String id(){return "perafone_os_update";}public String nome(){return "Software Update";}
    public ResourceLocation icone(){return ResourceLocation.fromNamespaceAndPath(PerafoneCalls.MOD_ID,"textures/app/icons/os_update.png");}
    public int fundo(){return 0xff14232e;}public boolean barraEscura(){return true;}
    public void abriu(){mode=0;runtime=null;state=null;confirm=false;notePage=0;error="";PeraOsUpdateClient.reset();request("os:status");PerafoneCalls.sendAction(6,null,"");}
    public void fechou(){runtime=null;PeraOsUpdateClient.reset();PerafoneCalls.sendAction(7,null,"");}
    private void request(String cmd){error="";PeraOsUpdateClient.send(cmd);}
    private static String clip(String s,int n){return s.length()<=n?s:s.substring(0,Math.max(1,n-1))+"…";}
    private JsonObject latest(){return state.getAsJsonObject("latest");}
    private JsonObject installed(){return state.getAsJsonObject("installed");}
    private String str(JsonObject j,String k){return j.get(k).getAsString();}
    private boolean flag(String k){return state!=null&&state.get(k).getAsBoolean();}
    private int accent(){return state==null?ACCENTS[0]:installed().get("accent").getAsInt();}
    private void line(Tela t,String s,int yy,int color){t.texto(clip(s,Math.max(6,(w-10)/4)),x+5,y+yy,color,.76f);}
    private void button(Tela t,int yy,String s,int rgb){t.arred(x+4,y+yy,w-8,19,4,0xff000000|rgb);line(t,s,yy+5,0xffffffff);}
    private void update(){
        PeraOsUpdateClient.waiting();
        if(seen==PeraOsUpdateClient.revision)return;seen=PeraOsUpdateClient.revision;
        try{if(PeraOsUpdateClient.kind.equals("os_state")){state=PeraOsUpdateClient.data.getAsJsonObject();error=str(state,"message");confirm=false;}
            else if(PeraOsUpdateClient.kind.equals("os_run")){runtime=new MiniRuntime(PeraScript.parse(PeraOsUpdateClient.data.getAsString()));backMode=0;mode=2;}
            else if(PeraOsUpdateClient.kind.equals("error")){error=PeraOsUpdateClient.message;confirm=false;}
        }catch(RuntimeException e){error="Invalid update response";}
    }
    private List<String> wrapped(String text,int n){List<String> lines=new ArrayList<>();for(String s:text.split("\\R",-1)){if(s.isEmpty())lines.add("");for(int i=0;i<s.length();i+=n)lines.add(s.substring(i,Math.min(s.length(),i+n)));}return lines;}
    public void desenhar(Tela t,int x,int y,int w,int h,int mx,int my,float pt){
        this.x=x;this.y=y;this.w=w;this.h=h;update();
        if(mode==2&&runtime!=null){runtime.draw(t,x,y,w,h);return;}
        t.arred(x+3,y+3,w-6,25,4,0xff000000|accent());line(t,mode==1?"PeraOS Release Studio":"PeraOS Software Update",10,0xffffffff);
        if(mode==0){
            if(state!=null){
                line(t,"Installed: "+str(installed(),"version"),36,0xffe1f5ff);
                line(t,"Available: "+str(latest(),"version"),50,0xffb8e9dc);
                line(t,flag("available")?"New release available":"You're up to date",64,0xffa2d2ea);
                var lines=wrapped(str(latest(),"notes"),Math.max(6,(w-10)/4));int per=Math.max(1,Math.min(6,(h-178)/10));int pages=Math.max(1,(lines.size()+per-1)/per);notePage=Math.floorMod(notePage,pages);
                for(int i=notePage*per;i<Math.min(lines.size(),(notePage+1)*per);i++)line(t,lines.get(i),81+(i-notePage*per)*10,0xffe3edf4);
                if(pages>1)line(t,"Tap notes: "+(notePage+1)+"/"+pages,81+per*10,0xff9ccdd8);
            }else line(t,"Check your phone's release",40,0xffe0eef4);
            button(t,h-107,flag("available")?"Install update":"Check for updates",accent());
            if(state!=null&&installed().get("hasApp").getAsBoolean())button(t,h-84,"Open bundled system app",accent());
            if(flag("publisher"))button(t,h-61,"Create PeraOS update",0x7253a2);
            button(t,h-38,"Refresh",0x35556b);
        }else if(mode==1){
            line(t,"Version (tap to edit)",35,0xffbedbe8);button(t,47,(field==0?"> ":"")+version,field==0?0x287b69:0x35556b);
            line(t,"Release notes",70,0xffbedbe8);button(t,82,(field==1?"> ":"")+notes,field==1?0x287b69:0x35556b);
            line(t,"System theme (tap to cycle)",105,0xffbedbe8);button(t,117,String.format("#%06X",ACCENTS[accentIndex]),ACCENTS[accentIndex]);
            line(t,"Optional .pera app (paste)",140,0xffbedbe8);button(t,152,(field==2?"> ":"")+script.length()+" chars / Ctrl+V",field==2?0x287b69:0x35556b);
            button(t,175,"Preview / sample app",0x35556b);
            if(h>=256){button(t,h-59,confirm?"Confirm publish to server":"Publish update",0x7253a2);button(t,h-36,"Back",0x35556b);}
            else{button(t,h-43,confirm?"Confirm publish":"Publish update",0x7253a2);button(t,h-22,"Back",0x35556b);}
        }
        if(!error.isEmpty())line(t,error,h-15,0xffffc58b);else if(!PeraOsUpdateClient.message.isEmpty())line(t,PeraOsUpdateClient.message,h-15,0xffffc58b);
    }
    private boolean row(int dy,int yy){return dy>=yy&&dy<yy+19;}
    public boolean toque(int mx,int my){
        if(mx<x||mx>=x+w||my<y||my>=y+h)return false;int dy=my-y;if(mode==2&&runtime!=null){if(runtime.touch(mx,my)){runtime=null;mode=backMode;}return true;}if(PeraOsUpdateClient.waiting())return true;
        if(mode==0){
            if(row(dy,h-107)){if(flag("available"))request("os:install:"+str(state,"phone")+":"+str(latest(),"id"));else request("os:status");return true;}
            if(row(dy,h-84)&&state!=null&&installed().get("hasApp").getAsBoolean()){request("os:run:"+str(state,"phone"));return true;}
            if(row(dy,h-61)&&flag("publisher")){mode=1;field=0;error="";return true;}
            if(row(dy,h-38)){request("os:status");return true;}
            if(dy>=81&&dy<h-107){notePage++;return true;}
        }else if(mode==1){
            if(row(dy,47))field=0;else if(row(dy,82))field=1;else if(row(dy,117))accentIndex=(accentIndex+1)%ACCENTS.length;else if(row(dy,152))field=2;else if(row(dy,175)){try{if(script.isBlank())script=PeraScript.COUNTER;runtime=new MiniRuntime(PeraScript.parse(script));mode=2;backMode=1;error="";}catch(RuntimeException e){error=e.getMessage();}}
            else if(row(dy,h>=256?h-59:h-43)){if(!confirm){confirm=true;return true;}try{JsonObject j=new JsonObject();j.addProperty("version",version);j.addProperty("notes",notes);j.addProperty("accent",ACCENTS[accentIndex]);j.addProperty("script",script);PeraOsRelease.build(j);request("os:publish:"+j);mode=0;}catch(RuntimeException e){error=Objects.toString(e.getMessage(),"Invalid release");}confirm=false;return true;}
            else if(row(dy,h>=256?h-36:h-22)){mode=0;confirm=false;return true;}else return false;
            confirm=false;return true;
        }return false;
    }
    private String value(){return field==0?version:field==1?notes:script;}
    private void value(String s){int max=field==0?32:field==1?PeraOsRelease.MAX_NOTES:PeraOsRelease.MAX_SCRIPT;if(s.length()>max)s=s.substring(0,max);if(field==0)version=s;else if(field==1)notes=s;else script=s;confirm=false;}
    public boolean digitando(){return mode==1||mode==2&&runtime!=null&&runtime.advanced!=null;}
    public boolean tecla(int key,int scan,int mods){if(mode==2&&runtime!=null)return runtime.key(key);if(mode!=1)return false;
        if(key==259){String s=value();if(!s.isEmpty())value(s.substring(0,s.length()-1));return true;}
        if(key==65&&(mods&2)!=0){value("");return true;}
        if(key==86&&(mods&2)!=0){value(value()+Minecraft.getInstance().keyboardHandler.getClipboard().replace("\r",""));return true;}
        if(key==67&&(mods&2)!=0){Minecraft.getInstance().keyboardHandler.setClipboard(value());return true;}
        if(key==257&&field!=0){value(value()+"\n");return true;}return false;}
    public boolean caractere(char c,int mods){if(mode!=1||Character.isISOControl(c)||Character.isSurrogate(c))return false;value(value()+c);return true;}
}
