package com.perafone.calls;

import com.mojang.blaze3d.platform.NativeImage;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import java.util.UUID;

/** Native world view for a security camera; remote game-frame monitor for doorbell calls. */
final class LiveVideoScreen extends Screen {
    final PeraWorkspaceScreen parent;
    final UUID session;
    final boolean camera;
    boolean visitor,active,voice,joined,ended,closing;
    String peer="",status="";
    LiveVideoClient.Lens lens;
    long serverAt=System.currentTimeMillis(),frameAt;
    int ticks;
    NativeImage frameImage;
    DynamicTexture frameTexture;
    ResourceLocation texture;
    LiveVideoScreen(PeraWorkspaceScreen parent,UUID id,boolean camera,boolean visitor,String name){
        super(Component.literal(camera?"PeraHome live camera":"PeraHome video call"));this.parent=parent;this.session=id;this.camera=camera;this.visitor=visitor;this.peer=name;
        status=camera?"Live camera | loaded world only":"Video and optional voice require both players to join.";
    }
    static LiveVideoScreen camera(PeraWorkspaceScreen parent,UUID id,LiveVideoClient.Lens lens){var s=new LiveVideoScreen(parent,id,true,false,"");s.lens=lens;s.active=true;s.joined=true;return s;}
    static LiveVideoScreen bell(PeraWorkspaceScreen parent,UUID id,boolean visitor,String name){return new LiveVideoScreen(parent,id,false,visitor,name);}
    boolean shouldUseLens(){return !ended&&active&&(camera||visitor);}
    boolean canCapture(){return !camera&&!ended&&active&&joined;}
    void waiting(String text){status=text;joined=true;alive();rebuildWidgets();}
    void error(String text){status=text;joined=false;alive();rebuildWidgets();}
    void alive(){serverAt=System.currentTimeMillis();}
    void start(boolean visitor,boolean voice,LiveVideoClient.Lens lens){
        this.visitor=visitor;this.voice=voice;this.lens=lens;active=true;joined=true;alive();status=voice?"Video + Simple Voice Chat":"Video only (voice chat unavailable)";rebuildWidgets();
    }
    void ended(String text){if(ended)return;ended=true;active=false;lens=null;status=text;disposeTexture();rebuildWidgets();}
    void captureFailed(){ended("Game framebuffer capture failed");}
    @Override protected void init(){
        int y=height-26;addRenderableWidget(Button.builder(Component.literal(ended?"Back":camera?"Close camera":"Leave call"),b->onClose()).bounds(width/2+4,y,Math.min(110,width/2-8),20).build());
        if(!camera&&!ended&&!joined)addRenderableWidget(Button.builder(Component.literal("Join call"),b->{joined=true;status="Joining…";LiveVideoClient.control(session,"join");rebuildWidgets();}).bounds(Math.max(4,width/2-114),y,Math.min(110,width/2-8),20).build());
    }
    @Override public void tick(){
        if(ended)return;
        if(++ticks%20==0)LiveVideoClient.control(session,"ping");
        if(System.currentTimeMillis()-serverAt>10000){ended("Server video lease timed out");LiveVideoClient.control(session,"close");}
        else if(shouldUseLens()&&(lens==null||!lens.loaded())){ended("Camera chunks unavailable");LiveVideoClient.control(session,"close");}
    }
    void receiveFrame(byte[] data){
        if(ended||data.length!=LiveVideoRules.BYTES)return;
        try{
            if(frameTexture==null){
                frameImage=new NativeImage(LiveVideoRules.WIDTH,LiveVideoRules.HEIGHT,false);
                frameTexture=new DynamicTexture(frameImage);
                texture=Minecraft.getInstance().getTextureManager().register("pera_video",frameTexture);
            }
            for(int y=0;y<LiveVideoRules.HEIGHT;y++)for(int x=0;x<LiveVideoRules.WIDTH;x++){
                int i=(y*LiveVideoRules.WIDTH+x)*2,v=(data[i]&255)<<8|(data[i+1]&255);
                frameImage.setPixelRGBA(x,y,LiveVideoRules.argbToAbgr(LiveVideoRules.unpack(v)));
            }
            frameTexture.upload();frameAt=System.currentTimeMillis();
        }catch(RuntimeException ex){disposeTexture();status="Could not display remote video frame";}
    }
    private void disposeTexture(){
        if(texture!=null){Minecraft.getInstance().getTextureManager().release(texture);texture=null;}
        else if(frameTexture!=null)frameTexture.close();
        else if(frameImage!=null)frameImage.close();
        frameTexture=null;frameImage=null;
    }
    @Override public void render(GuiGraphics g,int mx,int my,float pt){
        if(!camera||ended){
            g.fill(0,0,width,height,0xff111a25);
            int vw=Math.min(width-24,Math.max(1,(height-68)*16/9)),vh=Math.max(1,vw*9/16);
            int x=(width-vw)/2,y=Math.max(27,(height-vh)/2);
            boolean fresh=texture!=null&&active&&System.currentTimeMillis()-frameAt<3000;
            if(fresh){g.blit(texture,x,y,vw,vh,0f,0f,LiveVideoRules.WIDTH,LiveVideoRules.HEIGHT,LiveVideoRules.WIDTH,LiveVideoRules.HEIGHT);}
            else {g.fill(x,y,x+vw,y+vh,0xff050b14);
                if(!active&&!ended){
                    g.drawCenteredString(font,"Join to share Minecraft game view.",width/2,y+Math.max(3,vh/2-17),0xffc2d7e7);
                    g.drawCenteredString(font,"Optional Simple Voice Chat audio.",width/2,y+Math.max(14,vh/2-5),0xffc2d7e7);
                    g.drawCenteredString(font,"No webcam or desktop capture.",width/2,y+Math.max(25,vh/2+7),0xffc2d7e7);
                }else g.drawCenteredString(font,ended?"Session closed":"Waiting for live game frames",width/2,y+vh/2-4,0xffc2d7e7);
            }
        }
        g.fill(0,0,width,25,0xee101924);g.fill(0,height-30,width,height,0xee101924);
        g.drawCenteredString(font,camera?"PeraHome | LIVE CAMERA":("Doorbell video | "+peer),width/2,5,active?0xff79e9b5:0xffdbe7f4);
        g.drawCenteredString(font,font.plainSubstrByWidth(status,Math.max(10,width-8)),width/2,15,0xffcfdfeb);
        if(!camera&&active)g.drawString(font,"160x90 | up to 5 fps",6,height-40,0xffdbe7f4,false);
        super.render(g,mx,my,pt);
    }
    @Override public boolean isPauseScreen(){return false;}
    @Override public void onClose(){closing=true;LiveVideoClient.control(session,"close");LiveVideoClient.forget(session);if(minecraft!=null)minecraft.setScreen(parent);}
    @Override public void removed(){
        if(!closing){LiveVideoClient.control(session,"close");LiveVideoClient.forget(session);if(parent!=null){DeviceGate.removed();PerafoneCalls.sendAction(7,null,"");}}
        disposeTexture();
    }
}
