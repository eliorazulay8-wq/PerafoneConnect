package com.perafone.calls;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.*;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.Style;
import net.minecraft.util.FormattedCharSequence;
import java.nio.file.Path;
import java.io.IOException;

final class PeraAiConfigScreen extends Screen {
    private final Screen parent;private EditBox key;private boolean remember;private String status="";
    PeraAiConfigScreen(Screen parent){super(Component.literal("Perafone Connect / AI Settings"));this.parent=parent;remember=LocalAiSettings.remembered(game());}
    private Path game(){return Minecraft.getInstance().gameDirectory.toPath();}
    @Override protected void init(){
        int w=Math.min(330,width-20),x=(width-w)/2,y=Math.max(30,height/2-90);
        key=new EditBox(font,x,y+20,w,20,Component.literal("OpenAI API key")){
            @Override public boolean keyPressed(int k,int scan,int mods){if((mods&2)!=0&&(k==67||k==88))return true;return super.keyPressed(k,scan,mods);}
        };key.setMaxLength(512);key.setFormatter((s,i)->FormattedCharSequence.forward("*".repeat(s.length()),Style.EMPTY));addRenderableWidget(key);
        addRenderableWidget(Button.builder(Component.literal(remember?"Remember on this device: ON":"Remember on this device: OFF"),b->{remember=!remember;b.setMessage(Component.literal(remember?"Remember on this device: ON":"Remember on this device: OFF"));}).bounds(x,y+44,w,20).build());
        addRenderableWidget(Button.builder(Component.literal("Save key"),b->{String value=key.getValue().strip();try{LocalAiSettings.save(game(),value,remember);key.setValue("");status="API key configured locally.";}catch(IOException e){status="Could not write local configuration.";}catch(IllegalArgumentException e){status=e.getMessage();}}).bounds(x,y+68,w/2-2,20).build());
        addRenderableWidget(Button.builder(Component.literal("Remove key"),b->{try{LocalAiSettings.clear(game());key.setValue("");remember=false;status="Key removed.";clearWidgets();init();}catch(IOException e){status="Could not remove saved key.";}}).bounds(x+w/2+2,y+68,w/2-2,20).build());
        addRenderableWidget(Button.builder(Component.literal("Cloud AI website (no key)"),b->PeraWebLaunch.settings()).bounds(x,y+116,w,20).build());
        addRenderableWidget(Button.builder(Component.literal("Done"),b->onClose()).bounds(x,Math.min(height-25,y+140),w,20).build());
    }
    @Override public void render(GuiGraphics g,int mx,int my,float pt){
        g.fill(0,0,width,height,0xff14232e);int w=Math.min(330,width-20),x=(width-w)/2,y=Math.max(30,height/2-90);
        g.drawCenteredString(font,"Perafone Connect / AI Settings",width/2,8,0xffa5e8d6);
        g.drawString(font,"OpenAI API key / "+(LocalAiSettings.key(game()).isEmpty()?"Not configured":"Configured"),x,y+8,0xffe4eef0,false);
        g.drawString(font,font.plainSubstrByWidth("PeraStore + PeraOS AI | GPT-6.2 Sol High",w),x,y-4,0xffa9d8d2,false);
        g.drawString(font,font.plainSubstrByWidth(status.isEmpty()?"API usage may cost money. Saved keys are local plaintext.":status,w),x,y+93,0xffffd09b,false);
        g.drawString(font,font.plainSubstrByWidth("Never shared with the Minecraft server.",w),x,y+104,0xffa8ced0,false);
        super.render(g,mx,my,pt);
    }
    @Override public void onClose(){if(key!=null)key.setValue("");Minecraft.getInstance().setScreen(parent);}
    @Override public void removed(){if(key!=null)key.setValue("");super.removed();}
}
