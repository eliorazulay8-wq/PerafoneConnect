package com.perafone.calls;

import java.util.*;
import java.io.*;
import com.mojang.blaze3d.platform.NativeImage;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.Style;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.FormattedCharSequence;
import org.lwjgl.glfw.GLFW;

/** Display and control an explicitly authorized separate desktop, within Minecraft. */
final class RemoteGameScreen extends Screen {
    private RemoteFramebuffer remote;
    private EditBox portBox,passwordBox;
    private Button controlButton,padButton,lookButton,launchButton;private final boolean minecraftMode;
    private boolean look,haveLookPoint;private double lookX,lookY;private int lookDX,lookDY;private int oldCursorMode=GLFW.GLFW_CURSOR_NORMAL;
    private RemoteAudio audio;private char[] pendingAudio;private boolean audioRequested,padEnabled;private int targetFps=120,padMask;private boolean fastVideo=true;
    private long meterStart,meterRevision,padTime;private double padCarryX,padCarryY;private int presented,receivedRate,presentedRate;
    private String port="5900",status="";
    private boolean control=false;
    private DynamicTexture texture;
    private ResourceLocation textureId;
    private long uploaded=-1;
    private int tw,th,dx,dy,dw,dh,mask,lastX,lastY;
    private final Set<Integer> pressed=new HashSet<>(),padKeys=new HashSet<>();
    RemoteGameScreen(){this(false);}
    RemoteGameScreen(boolean minecraftMode){super(Component.literal(minecraftMode?"Minecraft Stream":"Pera Remote Games"));this.minecraftMode=minecraftMode;
        if(minecraftMode){var prefs=MinecraftStreamSettings.load(Minecraft.getInstance().gameDirectory.toPath());port=Integer.toString(prefs.port());targetFps=prefs.fps();audioRequested=prefs.audio();fastVideo=prefs.jpeg();}
    }
    private void btn(String text,int x,int y,int w,Runnable r){addRenderableWidget(Button.builder(Component.literal(text),b->r.run()).bounds(x,y,w,20).build());}
    private void rebuild(){clearWidgets();init();}
    @Override protected void init(){
        int right=width-10;
        btn("Back",right-55,5,55,this::onClose);
        if(remote==null){
            int w=Math.min(240,width-24),x=(width-w)/2,shift=Math.min(0,height-206);
            portBox=new EditBox(font,x,67+shift,w,20,Component.literal("VNC port"));portBox.setMaxLength(5);portBox.setFilter(s->s.matches("[0-9]*"));portBox.setValue(port);addRenderableWidget(portBox);
            passwordBox=new EditBox(font,x,101+shift,w,20,Component.literal("VNC password"));passwordBox.setMaxLength(8);passwordBox.setFormatter((s,i)->FormattedCharSequence.forward("*".repeat(s.length()),Style.EMPTY));addRenderableWidget(passwordBox);
            addRenderableWidget(Button.builder(Component.literal(audioRequested?"Audio: ON":"Audio: OFF"),b->{audioRequested=!audioRequested;b.setMessage(Component.literal(audioRequested?"Audio: ON":"Audio: OFF"));}).bounds(x,124+shift,w/2-2,20).build());
            addRenderableWidget(Button.builder(Component.literal("Target FPS: "+targetFps),b->{targetFps=switch(targetFps){case 15->30;case 30->60;case 60->90;case 90->120;case 120->144;case 144->165;case 165->240;default->15;};b.setMessage(Component.literal("Target FPS: "+targetFps));}).bounds(x+w/2+2,124+shift,w/2-2,20).build());
            addRenderableWidget(Button.builder(Component.literal(fastVideo?"Video: Fast JPEG":"Video: Standard VNC"),b->{fastVideo=!fastVideo;b.setMessage(Component.literal(fastVideo?"Video: Fast JPEG":"Video: Standard VNC"));}).bounds(x,148+shift,w,20).build());
            btn(minecraftMode?"Connect to Minecraft":"Connect to local game session",x,172+shift,w,this::connect);
        }else{
            controlButton=addRenderableWidget(Button.builder(Component.literal(control?"Control: ON":"Control: OFF"),b->toggle()).bounds(7,5,88,20).build());
            btn("Remote Esc",99,5,72,()->{if(control&&remote.ready()){remote.key(0xff1b,true);remote.key(0xff1b,false);}});
            btn("Disconnect",right-132,5,72,this::disconnect);
            lookButton=addRenderableWidget(Button.builder(Component.literal(look?"Look: ON":"Look: OFF"),b->toggleLook()).bounds(right-144,height-24,70,20).build());
            if(minecraftMode)launchButton=addRenderableWidget(Button.builder(Component.literal("Open launcher"),b->{if(controlling()&&remote.supportsLauncher()){remote.openMinecraftLauncher();b.active=false;b.setMessage(Component.literal("Requested"));}}).bounds(7,height-24,90,20).build());
            padButton=addRenderableWidget(Button.builder(Component.literal(padEnabled?"Pad: ON":"Pad: OFF"),b->{if(padEnabled)releasePad();padEnabled=!padEnabled;b.setMessage(Component.literal(padEnabled?"Pad: ON":"Pad: OFF"));}).bounds(right-70,height-24,70,20).build());
        }
    }
    private void connect(){
        port=portBox.getValue();char[] secret=passwordBox.getValue().toCharArray();passwordBox.setValue("");
        try{int number=Integer.parseInt(port);if(audioRequested&&number>=65535)throw new IllegalArgumentException("Audio needs port below 65535");remote=new RemoteFramebuffer(number,secret,targetFps,fastVideo);meterStart=System.nanoTime();meterRevision=0;presented=receivedRate=presentedRate=0;pendingAudio=audioRequested?secret.clone():null;status="";control=false;padEnabled=false;if(minecraftMode)try{new MinecraftStreamSettings(number,targetFps,audioRequested,fastVideo).save(Minecraft.getInstance().gameDirectory.toPath());}catch(IOException ignored){}rebuild();}
        catch(Exception e){status=Objects.toString(e.getMessage(),"Invalid connection");}
        finally{Arrays.fill(secret,'\0');}
    }
    private void toggle(){if(remote==null||!remote.ready())return;if(control){release();stopLook();}control=!control;controlButton.setMessage(Component.literal(control?"Control: ON":"Control: OFF"));}
    private void toggleLook(){if(!controlling()||!remote.supportsRelative())return;if(look){stopLook();return;}long window=Minecraft.getInstance().getWindow().getWindow();oldCursorMode=GLFW.glfwGetInputMode(window,GLFW.GLFW_CURSOR);GLFW.glfwSetInputMode(window,GLFW.GLFW_CURSOR,GLFW.GLFW_CURSOR_DISABLED);look=true;haveLookPoint=false;lookDX=lookDY=0;lookButton.setMessage(Component.literal("Look: ON"));}
    private void stopLook(){if(look){GLFW.glfwSetInputMode(Minecraft.getInstance().getWindow().getWindow(),GLFW.GLFW_CURSOR,oldCursorMode);look=false;haveLookPoint=false;lookDX=lookDY=0;if(lookButton!=null)lookButton.setMessage(Component.literal("Look: OFF"));}}
    private void release(){
        if(remote!=null){Set<Integer> all=new HashSet<>(pressed);all.addAll(padKeys);for(int k:all)remote.key(k,false);if((mask|padMask)!=0){if(look&&remote.supportsRelative())remote.relative(0,0,0);else remote.pointer(0,lastX,lastY);}}
        pressed.clear();padKeys.clear();mask=padMask=0;padTime=0;padCarryX=padCarryY=0;
    }
    private void closeAudio(){if(pendingAudio!=null){Arrays.fill(pendingAudio,'\0');pendingAudio=null;}if(audio!=null){audio.close();audio=null;}}
    private void disconnect(){release();stopLook();closeAudio();control=false;padEnabled=false;if(remote!=null)remote.close();remote=null;disposeTexture();rebuild();}
    private void disposeTexture(){if(textureId!=null)Minecraft.getInstance().getTextureManager().release(textureId);textureId=null;texture=null;uploaded=-1;tw=th=0;}
    private void upload(RemoteFramebuffer.Frame f){
        if(f==null||f.revision()==uploaded)return;
        if(f.jpeg()!=null){
            NativeImage decoded;
            try{decoded=NativeImage.read(new ByteArrayInputStream(f.jpeg()));}catch(IOException e){throw new IllegalStateException("JPEG decode failed",e);}
            if(decoded.getWidth()!=f.width()||decoded.getHeight()!=f.height()){decoded.close();throw new IllegalStateException("Unexpected JPEG dimensions");}
            if(texture==null||tw!=f.width()||th!=f.height()){
                disposeTexture();tw=f.width();th=f.height();texture=new DynamicTexture(decoded);textureId=Minecraft.getInstance().getTextureManager().register("pera_remote",texture);
            }else{texture.setPixels(decoded);texture.upload();}
            uploaded=f.revision();presented++;return;
        }
        if(texture==null||tw!=f.width()||th!=f.height()){
            disposeTexture();tw=f.width();th=f.height();texture=new DynamicTexture(tw,th,false);textureId=Minecraft.getInstance().getTextureManager().register("pera_remote",texture);
        }
        var image=texture.getPixels();if(image==null)return;
        int[] p=f.abgr();for(int y=0;y<th;y++)for(int x=0;x<tw;x++)image.setPixelRGBA(x,y,p[y*tw+x]);
        texture.upload();uploaded=f.revision();presented++;
    }
    @Override public void render(GuiGraphics g,int mx,int my,float pt){
        g.fill(0,0,width,height,0xff101c2a);if(controlling()&&padEnabled)pollPad();flushLook();
        if(remote==null){
            g.drawCenteredString(font,minecraftMode?"Minecraft Stream / Java Edition":"PERA / Remote Game Session",width/2,10,0xffa6e5d6);
            g.drawCenteredString(font,minecraftMode?"Run 1.12.2 on your PeraLink host.":"Connect to a separate desktop via VNC.",width/2,34,0xffd6e4f1);
            g.drawCenteredString(font,"Address: 127.0.0.1 (local tunnel only)",width/2,46,0xffa9c5d6);
            if(portBox!=null){g.drawString(font,"Port",portBox.getX(),portBox.getY()-10,0xffdceaf4);g.drawString(font,"VNC password (1-8 chars)",portBox.getX(),91,0xffdceaf4);}
            if(!status.isEmpty())g.drawCenteredString(font,font.plainSubstrByWidth(status,width-16),width/2,194,0xffffc58b);
            if(height>226)g.drawCenteredString(font,"Fast video: PeraLink 1.3 / up to 4K source.",width/2,height-17,0xffb5c4d5);
        }else{
            try{var latest=remote.latest();upload(latest);long now=System.nanoTime();long elapsed=now-meterStart;if(elapsed>=1_000_000_000L){long revision=latest==null?0:latest.revision();receivedRate=(int)Math.round((revision-meterRevision)*1e9/elapsed);presentedRate=(int)Math.round(presented*1e9/elapsed);meterRevision=revision;presented=0;meterStart=now;}}catch(RuntimeException e){status="Video decode or texture error";disconnect();return;}
            if(textureId!=null&&tw>0&&th>0){
                double scale=Math.min((width-12)/(double)tw,Math.max(1,height-70)/(double)th);
                dw=Math.max(1,(int)(tw*scale));dh=Math.max(1,(int)(th*scale));dx=(width-dw)/2;dy=40+(height-70-dh)/2;
                g.blit(textureId,dx,dy,dw,dh,0f,0f,tw,th,tw,th);
            }
            if(!remote.ready()&&control){stopLook();control=false;pressed.clear();padKeys.clear();mask=padMask=0;padTime=0;padCarryX=padCarryY=0;controlButton.setMessage(Component.literal("Control: OFF"));}
            if(lookButton!=null)lookButton.active=controlling()&&remote.supportsRelative();
            if(minecraftMode&&launchButton!=null&&!launchButton.getMessage().getString().equals("Requested"))launchButton.active=controlling()&&remote.supportsLauncher();
            if(tw>0)g.drawString(font,font.plainSubstrByWidth(tw+"x"+th+" | "+remote.videoMode()+" | RX "+receivedRate+" FPS / Display "+presentedRate+" / Target "+targetFps,width-12),6,27,0xffa6e5d6);
            String label=(audio!=null?audio.status()+" / ":"")+remote.status()+(control?" / F10 releases input":" / View only");
            g.drawString(font,font.plainSubstrByWidth(label,Math.max(1,width-(minecraftMode?256:165))),minecraftMode?100:6,height-16,0xffbfd6e2);
        }
        super.render(g,mx,my,pt);
    }
    private boolean inside(double x,double y){return texture!=null&&x>=dx&&y>=dy&&x<dx+dw&&y<dy+dh;}
    private void position(double x,double y){
        lastX=Math.max(0,Math.min(tw-1,(int)((x-dx)*tw/dw)));lastY=Math.max(0,Math.min(th-1,(int)((y-dy)*th/dh)));
        remote.pointer(mask|padMask,lastX,lastY);
    }
    private boolean controlling(){return control&&remote!=null&&remote.ready();}
    private static int bit(int b){return b==0?1:b==1?4:b==2?2:0;}
    @Override public boolean mouseClicked(double x,double y,int button){
        if(look&&controlling()){flushLook();mask|=bit(button);remote.relative(mask|padMask,0,0);return true;}
        if(super.mouseClicked(x,y,button))return true;
        if(controlling()&&inside(x,y)){mask|=bit(button);position(x,y);return true;}return false;
    }
    @Override public boolean mouseReleased(double x,double y,int button){
        if(controlling()&&(mask&bit(button))!=0){flushLook();mask&=~bit(button);if(look)remote.relative(mask|padMask,0,0);else position(x,y);return true;}return super.mouseReleased(x,y,button);
    }
    @Override public void mouseMoved(double x,double y){if(look&&controlling()){if(haveLookPoint){int a=(int)Math.round(x-lookX),b=(int)Math.round(y-lookY);lookDX=Math.max(-2048,Math.min(2048,lookDX+a));lookDY=Math.max(-2048,Math.min(2048,lookDY+b));}haveLookPoint=true;lookX=x;lookY=y;return;}if(controlling()&&(inside(x,y)||mask!=0))position(x,y);else super.mouseMoved(x,y);}
    @Override public boolean mouseDragged(double x,double y,int b,double dx,double dy){if(look&&controlling()){mouseMoved(x,y);return true;}if(controlling()&&mask!=0){position(x,y);return true;}return super.mouseDragged(x,y,b,dx,dy);}
    @Override public boolean mouseScrolled(double x,double y,double a,double b){
        if(controlling()&&(look||inside(x,y))&&b!=0){int step=b>0?8:16;if(look){remote.relative(mask|padMask|step,0,0);remote.relative(mask|padMask,0,0);}else{position(x,y);remote.pointer(mask|padMask|step,lastX,lastY);remote.pointer(mask|padMask,lastX,lastY);}return true;}return super.mouseScrolled(x,y,a,b);
    }
    @Override public boolean keyPressed(int k,int s,int m){
        if(k==299&&controlling()){toggle();return true;} // F10 releases input locally.
        if(k==256)return super.keyPressed(k,s,m);
        if(controlling()){int sym=RemoteKeys.keysym(k);if(sym!=0){if(!padKeys.contains(sym))remote.key(sym,true);pressed.add(sym);return true;}}
        return super.keyPressed(k,s,m);
    }
    @Override public boolean keyReleased(int k,int s,int m){int sym=RemoteKeys.keysym(k);if(controlling()&&pressed.remove(sym)){if(!padKeys.contains(sym))remote.key(sym,false);return true;}return super.keyReleased(k,s,m);}
    private void flushLook(){if(look&&controlling()&&(lookDX!=0||lookDY!=0)){remote.relative(mask|padMask,lookDX,lookDY);lookDX=lookDY=0;}}
    private void releasePad(){if(remote!=null){for(int k:padKeys)if(!pressed.contains(k))remote.key(k,false);if(padMask!=0){if(look)remote.relative(mask,0,0);else remote.pointer(mask,lastX,lastY);}}padKeys.clear();padMask=0;padTime=0;padCarryX=padCarryY=0;}
    private void pollPad(){
        if(texture==null||tw<1||th<1)return;
        long now=System.nanoTime();if(padTime!=0&&now-padTime<8_000_000L)return;
        double factor=padTime==0?1:Math.min(2,(now-padTime)/50_000_000.0);padTime=now;
        GamepadControls.State state=GamepadControls.read();
        padCarryX+=state.dx()*factor;padCarryY+=state.dy()*factor;
        int moveX=(int)padCarryX,moveY=(int)padCarryY;padCarryX-=moveX;padCarryY-=moveY;
        for(int k:new HashSet<>(padKeys))if(!state.keys().contains(k)){padKeys.remove(k);if(!pressed.contains(k))remote.key(k,false);}
        for(int k:state.keys())if(padKeys.add(k)&&!pressed.contains(k))remote.key(k,true);
        if(padMask!=state.buttons()||moveX!=0||moveY!=0){
            padMask=state.buttons();if(look){remote.relative(mask|padMask,moveX,moveY);return;}lastX=Math.max(0,Math.min(tw-1,lastX+moveX));lastY=Math.max(0,Math.min(th-1,lastY+moveY));remote.pointer(mask|padMask,lastX,lastY);
        }
    }
    @Override public void tick(){
        if(remote!=null&&remote.ready()&&pendingAudio!=null){char[] secret=pendingAudio;pendingAudio=null;try{audio=new RemoteAudio(Integer.parseInt(port)+1,secret);}finally{Arrays.fill(secret,'\0');}}
        if(remote!=null&&remote.finished())closeAudio();
        if(controlling()&&!Minecraft.getInstance().isWindowActive()){release();stopLook();control=false;controlButton.setMessage(Component.literal("Control: OFF"));}
    }
    @Override public boolean isPauseScreen(){return false;}
    @Override public void onClose(){release();stopLook();closeAudio();if(remote!=null){remote.close();remote=null;}disposeTexture();Minecraft.getInstance().setScreen(minecraftMode?null:new NativeRuntimeScreen());}
    @Override public void removed(){release();stopLook();closeAudio();if(remote!=null){remote.close();remote=null;}disposeTexture();super.removed();}
}
