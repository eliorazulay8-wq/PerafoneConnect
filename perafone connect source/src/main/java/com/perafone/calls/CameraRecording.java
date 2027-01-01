package com.perafone.calls;

import com.mojang.blaze3d.platform.NativeImage;
import dev.cinebloco.client.peraos.PeraScreen;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Screenshot;
import java.awt.image.BufferedImage;
import java.nio.file.*;
import java.time.*;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.concurrent.ArrayBlockingQueue;
import java.util.concurrent.TimeUnit;

/** Explicitly initiated client-local capture. The worker never touches the render thread. */
public final class CameraRecording {
    private static final int[] HEIGHTS={720,1080,1440}, FPS={30,60,120};
    private static int resolution=0, frameRate=0, audioMode=0;
    private static final String[] AUDIO={"Off","Mic","Voice chat","Mic + chat"};
    private static volatile Session session;
    private static volatile String status="Video ready";
    private static long lastVisible;
    private CameraRecording(){}
    public static Path directory(){
        return Minecraft.getInstance().gameDirectory.toPath().resolve("perafone_media").resolve("videos");
    }
    public static boolean permitted(){
        var mc=Minecraft.getInstance();
        return mc.screen instanceof PeraScreen&&mc.level!=null&&mc.player!=null&&!DeviceGate.locked()&&PhoneClientState.batteryPercent>0;
    }
    public static void visible(){if(permitted())lastVisible=System.nanoTime();}
    public static boolean running(){return session!=null&&session.accepting;}
    public static boolean busy(){return session!=null;}
    public static String status(){return status;}
    public static String audioSetting(){Session s=session;return AUDIO[s==null?audioMode:s.mode];}
    public static void cycleAudio(){if(!busy())audioMode=(audioMode+1)%AUDIO.length;}
    public static void voice(UUID channel,short[] pcm){Session s=session;if(s!=null&&s.accepting&&s.audio!=null&&(s.mode==2||s.mode==3&&!channel.equals(new UUID(0,2))))s.audio.mix(channel,pcm);}
    public static String settings(){return HEIGHTS[resolution]+"p / "+FPS[frameRate]+" fps";}
    public static void cycleResolution(){if(!busy())resolution=(resolution+1)%HEIGHTS.length;}
    public static void cycleFps(){if(!busy())frameRate=(frameRate+1)%FPS.length;}
    public static void toggle(){
        if(running()){stop();return;}if(busy()||!permitted()||System.nanoTime()-lastVisible>500_000_000L)return;
        if(audioMode>=2&&!net.neoforged.fml.ModList.get().isLoaded("voicechat")){status="Install Simple Voice Chat";return;}
        try{
            Files.createDirectories(directory());
            String name="Pera-"+DateTimeFormatter.ofPattern("yyyyMMdd-HHmmss").format(LocalDateTime.now())+"-"+UUID.randomUUID().toString().substring(0,8);
            Session s=new Session(directory().resolve(name+".avi"),HEIGHTS[resolution]*16/9,HEIGHTS[resolution],FPS[frameRate],audioMode);session=s;audioMode=0;status="REC 00:00";if(s.mode==1||s.mode==3)s.audio.startMic();
            Thread worker=new Thread(s::save,"Perafone-camera-encoder");worker.setDaemon(true);worker.start();
        }catch(Exception e){status="Cannot start recording";}
    }
    public static void stop(){Session s=session;if(s!=null&&s.accepting){s.accepting=false;if(s.audio!=null)s.audio.close();status="Saving video...";}}
    public static void tick(){if(running()&&(!permitted()||System.nanoTime()-lastVisible>750_000_000L))stop();}
    public static void afterWorld(){
        Session s=session;if(s==null||!s.accepting)return;
        long now=System.nanoTime();
        if(!permitted()||now-lastVisible>750_000_000L||now-s.start>600_000_000_000L){stop();return;}
        if(now-s.last<1_000_000_000L/s.fps||s.queue.remainingCapacity()==0)return;
        s.last=now;
        try{
            NativeImage img=Screenshot.takeScreenshot(Minecraft.getInstance().getMainRenderTarget());
            if(img.getWidth()<1||img.getHeight()<1||!s.accepting||!s.queue.offer(img))img.close();
            long sec=(now-s.start)/1_000_000_000L;status=String.format(Locale.ROOT,"REC %02d:%02d %s",sec/60,sec%60,s.mode==0?"":s.audio.error().isEmpty()?AUDIO[s.mode]:s.audio.error());
        }catch(RuntimeException ex){stop();status="Render capture failed";}
    }
    public static List<Path> clips(){
        try(var files=Files.list(directory())){return files.filter(p->Files.isRegularFile(p,LinkOption.NOFOLLOW_LINKS)&&p.getFileName().toString().matches("Pera-[0-9]{8}-[0-9]{6}-[a-f0-9]{8}\\.avi")).sorted(Comparator.reverseOrder()).limit(100).toList();}
        catch(Exception e){return List.of();}
    }
    private static final class Session{
        final Path target;final int w,h,fps,mode;final CameraAudio audio;final long start=System.nanoTime();long last;
        volatile boolean accepting=true;
        final ArrayBlockingQueue<NativeImage> queue=new ArrayBlockingQueue<>(2);
        Session(Path p,int w,int h,int fps,int mode){target=p;this.w=w;this.h=h;this.fps=fps;this.mode=mode;audio=mode==0?null:new CameraAudio();}
        void save(){
            Path tmp=target.resolveSibling(target.getFileName()+".part");int count=0;boolean capped=false;
            try{
                try(CameraAvi writer=new CameraAvi(tmp,w,h,fps,audio!=null)){
                    while(accepting||!queue.isEmpty()){
                        NativeImage img=queue.poll(100,TimeUnit.MILLISECONDS);if(img==null)continue;
                        try(img){
                            BufferedImage frame=new BufferedImage(w,h,BufferedImage.TYPE_INT_RGB);
                            int sw=img.getWidth(),sh=img.getHeight(),cw=Math.min(sw,sh*16/9),ch=Math.min(sh,sw*9/16),ox=(sw-cw)/2,oy=(sh-ch)/2;
                            if(cw<1||ch<1)continue;
                            int[] pixels=new int[w*h];
                            for(int y=0;y<h;y++)for(int x=0;x<w;x++){int v=img.getPixelRGBA(ox+x*cw/w,oy+y*ch/h);pixels[y*w+x]=((v&255)<<16)|(v&0xff00)|((v>>>16)&255);}
                            frame.setRGB(0,0,w,h,pixels,0,w);
                            if(!writer.append(frame)){accepting=false;capped=true;break;}
                            count++;
                        }
                    }
                    long duration=Math.max(1,last-start+1_000_000_000L/fps);writer.measuredDuration(duration);if(audio!=null){audio.close();writer.audio(audio.pcm(duration));}
                }
                if(count==0){Files.deleteIfExists(tmp);status="No video frames";}else{Files.move(tmp,target);status=audio!=null&&!audio.error().isEmpty()?"Saved: mic unavailable":capped?"Video saved (size limit)":"Video saved";}
            }catch(Exception ex){status="Video save failed";try{Files.deleteIfExists(tmp);}catch(Exception ignored){}}
            finally{accepting=false;if(audio!=null)audio.close();NativeImage image;while((image=queue.poll())!=null)image.close();session=null;}
        }
    }
}
