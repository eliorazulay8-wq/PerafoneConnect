package com.perafone.calls;

import com.mojang.blaze3d.platform.NativeImage;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Screenshot;
import net.minecraft.core.BlockPos;
import java.util.UUID;

/** Client only. No capture until both players explicitly join a doorbell call. */
public final class LiveVideoClient {
    public record Lens(String dimension,double x,double y,double z,float yaw,float pitch){
        boolean loaded(){var mc=Minecraft.getInstance();return mc.level!=null&&mc.level.dimension().location().toString().equals(dimension)&&mc.level.hasChunkAt(BlockPos.containing(x,y,z));}
        static Lens parse(String[] s,int index){
            Lens lens=new Lens(s[index],Double.parseDouble(s[index+1]),Double.parseDouble(s[index+2]),Double.parseDouble(s[index+3]),Float.parseFloat(s[index+4]),Float.parseFloat(s[index+5]));
            if(!Double.isFinite(lens.x)||!Double.isFinite(lens.y)||!Double.isFinite(lens.z)||!Float.isFinite(lens.yaw)||!Float.isFinite(lens.pitch)||Math.abs(lens.x)>30000000||Math.abs(lens.z)>30000000||Math.abs(lens.y)>4096)throw new IllegalArgumentException("Invalid lens");
            return lens;
        }
    }
    private record Invitation(UUID id,boolean visitor,String name,long at){}
    private static Invitation invite;
    private static Object connection;
    private static long lastFrame;
    private static boolean currentConnection(){
        var c=Minecraft.getInstance().getConnection();
        if(c!=connection){connection=c;invite=null;lastFrame=0;}
        return c!=null;
    }
    static void receive(UUID id,String text){
        if(!currentConnection())return;
        Minecraft mc=Minecraft.getInstance();String[] s=text.split("\\|",-1);
        try{
            if(s[0].equals("invite")&&s.length==3){
                invite=new Invitation(id,s[1].equals("visitor"),s[2],System.currentTimeMillis());
                // The visitor directly interacted with a doorbell; open the consent prompt only if not already in another UI.
                if(invite.visitor&&mc.screen==null)openBell(null);
                return;
            }
            if(s[0].equals("camera")){
                if(mc.screen instanceof PeraWorkspaceScreen ws&&ws.allowCamera()){
                    Lens lens=Lens.parse(s,1);if(!lens.loaded()){control(id,"close");return;}
                    ws.handoffToVideo(LiveVideoScreen.camera(ws,id,lens));
                }else control(id,"close");return;
            }
            if(s[0].equals("end")&&invite!=null&&invite.id.equals(id))invite=null;
            if(!(mc.screen instanceof LiveVideoScreen screen)||!screen.session.equals(id))return;
            switch(s[0]){
                case "wait" -> screen.waiting(s.length>1?s[1]:"Waiting");
                case "error" -> screen.error(s.length>1?s[1]:"Unavailable");
                case "alive" -> screen.alive();
                case "end" -> screen.ended(s.length>1?s[1]:"Closed");
                case "start" -> {
                    boolean visitor=s[1].equals("visitor");
                    Lens lens=visitor?Lens.parse(s,3):null;
                    if(lens!=null&&!lens.loaded()){control(id,"close");screen.ended("Doorbell chunks not loaded");return;}
                    screen.start(visitor,Boolean.parseBoolean(s[2]),lens);
                }
            }
        }catch(RuntimeException ex){control(id,"close");if(mc.screen instanceof LiveVideoScreen screen&&screen.session.equals(id))screen.ended("Invalid session");}
    }
    static boolean openBell(PeraWorkspaceScreen parent){
        if(!currentConnection()||invite==null||System.currentTimeMillis()-invite.at>60000)return false;
        Invitation i=invite;var screen=LiveVideoScreen.bell(parent,i.id,i.visitor,i.name);
        if(parent!=null)parent.handoffToVideo(screen);else Minecraft.getInstance().setScreen(screen);return true;
    }
    static void control(UUID id,String cmd){if(currentConnection())PerafoneCalls.sendAction(23,id,cmd);}
    static void forget(UUID id){if(invite!=null&&invite.id.equals(id))invite=null;}
    public static Lens lens(){
        var mc=Minecraft.getInstance();
        if(mc.screen instanceof LiveVideoScreen screen&&screen.shouldUseLens()&&screen.lens!=null&&screen.lens.loaded())return screen.lens;
        return null;
    }
    static void receiveFrame(UUID id,byte[] data){
        if(currentConnection()&&Minecraft.getInstance().screen instanceof LiveVideoScreen screen&&screen.session.equals(id)&&screen.active&&!screen.camera)screen.receiveFrame(data);
    }
    /** Called at NeoForge pre-HUD render event, after world rendering. */
    public static void afterWorld(){
        if(!currentConnection())return;
        Minecraft mc=Minecraft.getInstance();
        if(!(mc.screen instanceof LiveVideoScreen s)||!s.canCapture()||mc.level==null||mc.player==null)return;
        if(s.visitor&&(s.lens==null||!s.lens.loaded()))return;
        long now=System.nanoTime();if(lastFrame!=0&&now-lastFrame<200_000_000L)return;lastFrame=now;
        try(NativeImage image=Screenshot.takeScreenshot(mc.getMainRenderTarget())){
            int sw=image.getWidth(),sh=image.getHeight();if(sw<1||sh<1)return;
            // Keep 16:9 without distortion by cropping the source to its center.
            int cropW=Math.min(sw,sh*16/9),cropH=Math.min(sh,sw*9/16),ox=(sw-cropW)/2,oy=(sh-cropH)/2;
            if(cropW<1||cropH<1)return;
            byte[] data=new byte[LiveVideoRules.BYTES];
            for(int y=0;y<LiveVideoRules.HEIGHT;y++)for(int x=0;x<LiveVideoRules.WIDTH;x++){
                int px=ox+x*cropW/LiveVideoRules.WIDTH,py=oy+y*cropH/LiveVideoRules.HEIGHT;
                int rgb=LiveVideoRules.pack(LiveVideoRules.abgrToArgb(image.getPixelRGBA(px,py)));int i=(y*LiveVideoRules.WIDTH+x)*2;data[i]=(byte)(rgb>>>8);data[i+1]=(byte)rgb;
            }
            LiveVideoPacket.sendToServer(s.session,data);
        }catch(RuntimeException ex){s.captureFailed();control(s.session,"close");}
    }
}
