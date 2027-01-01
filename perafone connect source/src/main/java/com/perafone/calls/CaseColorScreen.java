package com.perafone.calls;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractSliderButton;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

final class CaseColorScreen extends Screen {
    private final RepairScreen parent;
    private int color;
    private boolean editing;
    private EditBox hex;
    private final ChannelSlider[] sliders=new ChannelSlider[3];
    private int left,top,panelWidth;
    private Button apply,remove;
    CaseColorScreen(RepairScreen parent){
        super(Component.literal("Perafone Case Studio"));
        this.parent=parent;
        color=parent.caseColor()>=0?parent.caseColor():CaseRules.DEFAULT_COLOR;
    }
    RepairScreen parent(){return parent;}
    @Override protected void init(){
        panelWidth=Math.min(300,width-12);left=(width-panelWidth)/2;top=Math.max(4,(height-220)/2);
        int controlX=left+100,controlW=panelWidth-110;
        hex=new EditBox(font,controlX,top+32,controlW,20,Component.literal("HEX color"));
        hex.setMaxLength(7);hex.setValue("#"+CaseRules.hex(color));
        hex.setResponder(value->{
            if(editing)return;
            int parsed=CaseRules.parse(value);
            if(parsed<0){if(apply!=null)apply.active=false;return;}
            color=parsed;
            sync(false);
        });
        addRenderableWidget(hex);
        for(int i=0;i<3;i++){
            sliders[i]=new ChannelSlider(controlX,top+57+25*i,controlW,i);
            addRenderableWidget(sliders[i]);
        }
        int half=(panelWidth-24)/2;
        apply=addRenderableWidget(Button.builder(Component.literal("Apply color / fit"),b->parent.action("case:apply:"+CaseRules.hex(color))).bounds(left+8,top+149,half,20).build());
        remove=addRenderableWidget(Button.builder(Component.literal("Remove case"),b->parent.action("case:remove")).bounds(left+12+half,top+149,half,20).build());
        addRenderableWidget(Button.builder(Component.literal("Back to repairs"),b->onClose()).bounds(left+8,top+178,panelWidth-16,20).build());
        refresh();
    }
    void refresh(){if(apply!=null)apply.active=CaseRules.parse(hex.getValue())>=0&&parent.stage()==RepairRules.SEALED;
        if(remove!=null)remove.active=parent.caseColor()>=0&&parent.stage()==RepairRules.SEALED;}
    private int channel(int i){return color>>(16-8*i)&255;}
    private void sync(boolean updateText){
        editing=true;
        if(updateText)hex.setValue("#"+CaseRules.hex(color));
        for(ChannelSlider s:sliders)if(s!=null)s.sync();
        editing=false;refresh();
    }
    private class ChannelSlider extends AbstractSliderButton {
        private final int index;
        ChannelSlider(int x,int y,int width,int i){
            super(x,y,width,20,Component.empty(),CaseColorScreen.this.channel(i)/255.0);
            index=i;updateMessage();
        }
        void sync(){value=channel(index)/255.0;updateMessage();}
        @Override protected void updateMessage(){
            setMessage(Component.literal(new String[]{"Red","Green","Blue"}[index]+": "+Math.round(value*255)));
        }
        @Override protected void applyValue(){
            if(editing)return;
            int shift=16-index*8;
            color=(color&~(255<<shift))|((int)Math.round(value*255)<<shift);
            CaseColorScreen.this.sync(true);
        }
    }
    @Override public void render(GuiGraphics g,int mouseX,int mouseY,float partialTick){
        renderBackground(g,mouseX,mouseY,partialTick);
        g.fill(left,top,left+panelWidth,top+220,0xff15202a);
        g.fill(left,top,left+panelWidth,top+2,0xff67d7ba);
        g.drawString(font,"CASE STUDIO",left+8,top+9,0xffe4f7f1,false);
        g.drawString(font,"HEX / 24-bit RGB",left+100,top+21,0xffb9c9cc,false);
        // Original case silhouette and a live color swatch.
        int px=left+19,py=top+30;
        g.fill(px-2,py-2,px+60,py+112,0xff080b0e);
        g.fill(px,py,px+58,py+110,0xff000000|color);
        g.fill(px+5,py+5,px+53,py+105,0xff1b252e);
        g.fill(px+9,py+10,px+22,py+25,0xff0c1218);g.fill(px+12,py+13,px+18,py+19,0xff425260);
        g.fill(px+9,py+39,px+49,py+91,0xff000000|color);
        g.drawString(font,"#"+CaseRules.hex(color),left+15,top+137,0xffe0f5ec,false);
        g.drawString(font,parent.caseColor()<0?"No case fitted":"Fitted: "+parent.caseHealth()+"%",left+100,top+137,0xffb9c9cc,false);
        super.render(g,mouseX,mouseY,partialTick);
        g.drawString(font,font.plainSubstrByWidth(parent.status(),panelWidth-16),left+8,top+207,0xfff0e2bc,false);
    }
    @Override public boolean isPauseScreen(){return false;}
    @Override public void onClose(){if(minecraft!=null)minecraft.setScreen(parent);}
}
