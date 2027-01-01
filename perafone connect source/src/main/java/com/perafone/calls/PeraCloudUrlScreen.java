package com.perafone.calls;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.*;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
final class PeraCloudUrlScreen extends Screen{
    private final Screen parent;private EditBox url;private String status="";
    PeraCloudUrlScreen(Screen parent){super(Component.literal("Pera AI Cloud Website"));this.parent=parent;}
    protected void init(){
        int w=Math.min(width-20,360),x=(width-w)/2,y=Math.max(35,height/2-58);
        url=new EditBox(font,x,y+21,w,20,Component.literal("Cloud website URL"));url.setMaxLength(500);url.setValue(PeraWebLaunch.configured());addRenderableWidget(url);
        addRenderableWidget(Button.builder(Component.literal("Save and open website"),b->{try{PeraWebLaunch.save(url.getValue());status=PeraWebLaunch.open();}catch(Exception e){status=font.plainSubstrByWidth("Invalid URL or could not save.",w);}}).bounds(x,y+46,w,20).build());
        addRenderableWidget(Button.builder(Component.literal("Back"),b->onClose()).bounds(x,y+73,w,20).build());
    }
    public void render(GuiGraphics g,int mx,int my,float pt){g.fill(0,0,width,height,0xff14232e);int w=Math.min(width-20,360),x=(width-w)/2,y=Math.max(35,height/2-58);g.drawCenteredString(font,"Pera AI Cloud Website",width/2,13,0xffa5e8d6);g.drawString(font,font.plainSubstrByWidth("Paste your deployed HTTPS website URL.",w),x,y+4,0xffd3ece7,false);g.drawString(font,font.plainSubstrByWidth(status.isEmpty()?"No AI API key or local server required.":status,w),x,y+98,0xffffd09b,false);super.render(g,mx,my,pt);}
    @Override public void onClose(){Minecraft.getInstance().setScreen(parent);}
    @Override public boolean isPauseScreen(){return false;}
}
