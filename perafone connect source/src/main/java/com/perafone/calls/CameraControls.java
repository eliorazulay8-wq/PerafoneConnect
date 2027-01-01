package com.perafone.calls;

import dev.cinebloco.client.peraos.PeraOS;
import dev.cinebloco.client.peraos.Tela;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import java.util.ArrayList;
import java.util.List;

/** Non-mixin UI controller. Only the native app with id camera can expose this panel. */
public final class CameraControls {
    public interface ScreenAccess { PeraOS perafoneCameraOS(); }
    private record Hit(int x,int y,int w,int h,Runnable action){
        boolean contains(double px,double py){return px>=x&&py>=y&&px<x+w&&py<y+h;}
    }
    private static final List<Hit> hits=new ArrayList<>();
    private static CameraVideoLibrary library;
    private static boolean gallery,overlay;
    private static long nativeAt;
    private static PeraOS owner;
    private CameraControls(){}
    public static boolean active(PeraOS os){
        if(os==null||!CameraRecording.permitted()||!os.acesa())return false;
        var app=os.aberto();
        return app!=null&&"camera".equals(app.id())&&Minecraft.getInstance().screen instanceof ScreenAccess access&&access.perafoneCameraOS()==os;
    }
    private static boolean begin(PeraOS os){
        if(!active(os))return false;
        if(owner!=os){close();owner=os;}
        CameraRecording.visible();return true;
    }
    public static void draw(PeraOS os,Tela t){
        if(!begin(os))return;
        nativeAt=System.nanoTime();overlay=false;hits.clear();
        if(gallery){library.draw(t,t.w,t.h,CameraControls::hit,CameraControls::closeGallery);return;}
        int y=48,bw=(t.w-12)/3;
        if(bw<16||t.h<115)return;
        button(t,4,y,bw,recordLabel(),CameraRecording::toggle,CameraRecording.running()?0xffb82635:0xff202830);
        button(t,6+bw,y,bw,"Quality",CameraRecording::cycleResolution,0xff202830);
        button(t,8+2*bw,y,bw,"FPS",CameraRecording::cycleFps,0xff202830);
        t.ret(4,y+20,t.w-8,22,0xbb101820);
        t.meio(CameraRecording.settings(),y+23,0xffffffff,0.66f,false);
        t.meio(CameraRecording.status(),y+33,CameraRecording.running()?0xffff7070:0xffffffff,0.65f,false);
        int half=(t.w-10)/2;
        button(t,4,y+45,half,"Audio: "+CameraRecording.audioSetting(),CameraRecording::cycleAudio,0xff202830);
        button(t,6+half,y+45,half,"Videos",CameraControls::openGallery,0xff202830);
    }
    private static String recordLabel(){return CameraRecording.running()?"Stop":CameraRecording.busy()?"Saving":"Record";}
    private static void button(Tela t,int x,int y,int w,String label,Runnable action,int color){
        t.arred(x,y,w,17,3,color);t.meioDe(label,x,y+5,w,0xffffffff,0.65f,false);hit(x,y,w,17,action);
    }
    private static void hit(int x,int y,int w,int h,Runnable action){hits.add(new Hit(x,y,w,h,action));}
    /** Native selfie can bypass the Tela view. Show controls on that same Camera screen. */
    public static void afterScreen(net.minecraft.client.gui.screens.Screen screen,GuiGraphics g){
        if(!(screen instanceof ScreenAccess a)||!begin(a.perafoneCameraOS())){if(owner!=null)close();return;}
        if(System.nanoTime()-nativeAt<150_000_000L)return;
        if(gallery)closeGallery();
        hits.clear();overlay=true;
        int x=8,y=8,w=Math.min(142,screen.width-16);
        if(w<55)return;
        var font=Minecraft.getInstance().font;
        g.fill(x,y,x+w,y+64,0xdd111820);
        g.drawString(font,"Camera video",x+5,y+4,0xffffffff,false);
        g.drawString(font,font.plainSubstrByWidth(CameraRecording.status(),w-10),x+5,y+16,CameraRecording.running()?0xffff7777:0xffd5e2eb,false);
        int bw=(w-12)/2;
        overlayButton(g,x+4,y+30,bw,recordLabel(),CameraRecording::toggle);
        overlayButton(g,x+6+bw,y+30,bw,"Audio",CameraRecording::cycleAudio);
        g.drawString(font,"R: start / stop",x+5,y+51,0xffd5e2eb,false);
    }
    private static void overlayButton(GuiGraphics g,int x,int y,int w,String label,Runnable action){
        g.fill(x,y,x+w,y+17,0xff31475e);g.drawCenteredString(Minecraft.getInstance().font,label,x+w/2,y+5,0xffffffff);hit(x,y,w,17,action);
    }
    public static boolean usesOverlay(){return overlay;}
    public static boolean click(PeraOS os,double sx,double sy,float[] uv,boolean aiming){
        if(!active(os)||owner!=os||aiming)return false;
        if(!overlay&&System.nanoTime()-nativeAt>250_000_000L)return false;
        if(!overlay&&(uv==null||uv.length<2))return false;
        double x=overlay?sx:uv[0],y=overlay?sy:uv[1];
        for(Hit b:List.copyOf(hits))if(b.contains(x,y)){b.action.run();return true;}
        return gallery&&!overlay;
    }
    public static boolean key(PeraOS os,int key){
        if(!active(os))return false;
        if(gallery){if(key==256)closeGallery();return true;}
        if(key==82){begin(os);CameraRecording.toggle();return true;}
        return false;
    }
    private static void openGallery(){
        if(CameraRecording.busy())return;
        if(library==null)library=new CameraVideoLibrary();
        library.open();gallery=true;
    }
    private static void closeGallery(){gallery=false;if(library!=null)library.close();hits.clear();}
    public static void close(){CameraRecording.stop();closeGallery();owner=null;overlay=false;nativeAt=0;}
    public static void closed(PeraOS os){if(owner==os)close();}
}
