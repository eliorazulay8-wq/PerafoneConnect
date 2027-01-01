package com.perafone.calls;
import com.mojang.blaze3d.platform.NativeImage;
import dev.cinebloco.client.peraos.Tela;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.resources.ResourceLocation;
import java.nio.file.Path;
import java.util.List;

/** A small local-video panel, accessible only from the original Camera. */
public final class CameraVideoLibrary {
    public interface Zones {void add(int x,int y,int w,int h,Runnable action);}
    private List<Path> clips=List.of();
    private int selected,peerIndex;
    private boolean sharing;
    private CameraAudioPlayback audio;
    private CameraAvi.Reader reader;
    private ResourceLocation texture;
    private int tw,th,last=-1;
    private long start,update;
    private String status="";
    public void open(){close();clips=CameraRecording.clips();selected=0;peerIndex=0;sharing=false;status="";}
    public void close(){
        if(audio!=null){audio.close();audio=null;}
        if(reader!=null){try{reader.close();}catch(Exception ignored){}reader=null;}
        if(texture!=null){Minecraft.getInstance().getTextureManager().release(texture);texture=null;}
        last=-1;
    }
    private void play(){close();if(clips.isEmpty())return;try{reader=new CameraAvi.Reader(clips.get(selected));start=System.nanoTime();update=0;status="";if(reader.hasAudio()){audio=new CameraAudioPlayback();audio.play(clips.get(selected));}}catch(Exception ex){status="Cannot play clip";}}
    private void step(int dir){close();if(!clips.isEmpty())selected=Math.floorMod(selected+dir,clips.size());}
    private void frame(){
        if(reader==null)return;long now=System.nanoTime();if(now-update<83_000_000L)return;
        int n=(int)Math.min(reader.count()-1,(now-start)*reader.fps/1_000_000_000L);
        if(n==last)return;update=now;
        try{
            var img=reader.frame(n,Math.max(1,(reader.width+639)/640));tw=img.getWidth();th=img.getHeight();
            NativeImage nativeImage=new NativeImage(tw,th,false);
            for(int y=0;y<th;y++)for(int x=0;x<tw;x++){int v=img.getRGB(x,y);nativeImage.setPixelRGBA(x,y,(v&0xff00ff00)|((v>>>16)&255)|((v&255)<<16));}
            if(texture!=null)Minecraft.getInstance().getTextureManager().release(texture);
            texture=Minecraft.getInstance().getTextureManager().register("pera_camera_clip",new DynamicTexture(nativeImage));last=n;
        }catch(Exception ex){close();status="Playback error";}
    }
    public void draw(Tela t,int w,int h,Zones zones,Runnable back){
        t.ret(0,0,w,h,0xff111820);
        t.texto(sharing?"Camera / Share":"Camera / Videos",6,8,0xffffffff,0.9f);
        button(t,zones,5,23,w-10,18,sharing?"Back to videos":"Back to camera",sharing?()->{sharing=false;clips=CameraRecording.clips();selected=Math.min(selected,Math.max(0,clips.size()-1));}:back);
        if(sharing){drawShare(t,w,h,zones);return;}
        int half=(w-12)/2;
        button(t,zones,5,43,half,17,CameraShareClient.invited()?"Inbox!":"Share / Inbox",()->{close();sharing=true;});
        button(t,zones,7+half,43,half,17,"Refresh",()->{close();clips=CameraRecording.clips();selected=0;});
        if(clips.isEmpty()){t.meio("No saved videos",76,0xffdce6ee,0.8f,false);return;}
        t.meio((selected+1)+" / "+clips.size(),66,0xffdce6ee,0.8f,false);
        String name=clips.get(selected).getFileName().toString();
        t.meio(name.substring(5,20),78,0xffdce6ee,0.7f,false);
        frame();
        int ph=Math.min(h-147,(w-10)*9/16);
        if(texture!=null&&ph>0)t.img(texture,5,90,w-10,ph,tw,th);
        else if(ph>0){t.ret(5,90,w-10,ph,0xff293544);t.meio("Video preview",90+ph/2-4,0xffcbd5e1,0.75f,false);}
        int y=Math.max(80,h-47),bw=(w-14)/3;
        button(t,zones,5,y,bw,20,"Prev",()->step(-1));
        button(t,zones,7+bw,y,bw,20,"Play",this::play);
        button(t,zones,9+2*bw,y,bw,20,"Next",()->step(1));
        t.meio(status.isEmpty()?(reader!=null&&reader.hasAudio()?"AVI + audio":"AVI · local files"):status,h-19,0xffb9cad9,0.65f,false);
    }
    private void drawShare(Tela t,int w,int h,Zones zones){
        String message=CameraShareClient.status();
        t.meioDe(t.cabe(message,w-12,0.7f),6,47,w-12,0xffc7e1f5,0.7f,false);
        if(CameraShareClient.invited()){
            button(t,zones,5,66,w-10,20,"Accept video",CameraShareClient::accept);
            button(t,zones,5,90,w-10,20,"Decline",CameraShareClient::cancel);return;
        }
        if(CameraShareClient.busy()){button(t,zones,5,66,w-10,20,"Cancel transfer",CameraShareClient::cancel);return;}
        var peers=CameraShareClient.peers();
        if(clips.isEmpty()){t.meio("No video selected",75,0xffdce6ee,0.75f,false);return;}
        if(peers.isEmpty()){t.meio("No other players online",75,0xffdce6ee,0.7f,false);return;}
        peerIndex=Math.floorMod(peerIndex,peers.size());var peer=peers.get(peerIndex);
        t.meio("Send selected video to",70,0xffdce6ee,0.7f,false);
        t.meio(CameraShareClient.peerName(peer),84,0xffffffff,0.85f,false);
        button(t,zones,5,98,w-10,20,"Next player",()->peerIndex++);
        button(t,zones,5,122,w-10,20,"Send invitation",()->CameraShareClient.offer(clips.get(selected),peer));
        t.meio("Recipient must accept",149,0xffc7e1f5,0.7f,false);
        t.meio("64 MiB per video",161,0xffc7e1f5,0.7f,false);
    }
    private static void button(Tela t,Zones z,int x,int y,int w,int h,String text,Runnable action){
        t.arred(x,y,w,h,3,0xff31475e);t.meioDe(text,x,y+6,w,0xffffffff,0.7f,false);z.add(x,y,w,h,action);
    }
}
