package com.perafone.calls;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import java.util.UUID;

/** Original repair workbench UI. The server owns all state and inventory changes. */
public final class RepairScreen extends Screen {
    private final UUID token;
    private int stage,screws,ram,storage,board,dirt,charge,caseColor=CaseRules.NO_CASE,caseHealth=100;
    private final int[] health=new int[PhoneHardware.PARTS.length];
    private String status="";
    private int left,top,panelW;
    RepairScreen(UUID token,String snapshot){ super(Component.literal("Perafone Service Bench"));this.token=token;update(snapshot); }
    UUID token(){return token;}
    int caseColor(){return caseColor;}
    int caseHealth(){return caseHealth;}
    int stage(){return stage;}
    String status(){return status;}
    void update(String snapshot){
        try{
            String[] data=snapshot.split(";",11);
            if(data.length!=11)return;
            int[] h=new int[health.length];String[] parts=data[7].split(",");
            if(parts.length!=h.length)return;
            for(int i=0;i<h.length;i++)h[i]=RepairRules.clamp(Integer.parseInt(parts[i]));
            stage=Integer.parseInt(data[0]);screws=Integer.parseInt(data[1]);ram=Integer.parseInt(data[2]);storage=Integer.parseInt(data[3]);board=Integer.parseInt(data[4]);dirt=Integer.parseInt(data[5]);charge=Integer.parseInt(data[6]);
            System.arraycopy(h,0,health,0,h.length);caseColor=Integer.parseInt(data[8]);caseHealth=Integer.parseInt(data[9]);status=data[10];
            if(minecraft!=null){clearWidgets();init();}
        }catch(RuntimeException ignored){}
    }
    void action(String command){PerafoneCalls.sendAction(13,token,command);}
    private void button(String label,int x,int y,int w,String cmd,boolean active){
        Button b=Button.builder(Component.literal(label),v->action(cmd)).bounds(x,y,w,18).build();
        b.active=active;addRenderableWidget(b);
    }
    @Override protected void init(){
        panelW=Math.min(326,width-12);left=(width-panelW)/2;top=Math.max(4,(height-232)/2);
        int x=left+82,w=panelW-90;
        int a=w/2-2;
        button("Warm adhesive",x,top+32,a,"heat",stage==0 && caseColor<0);
        button("Lift back",x+a+4,top+32,a,"lift",stage==1);
        for(int i=0;i<4;i++){
            int sw=(w-12)/4;
            button("S"+(i+1)+(((screws&(1<<i))!=0)?" -":" +"),x+i*(sw+4),top+54,sw,"screw"+i,stage==2);
        }
        button("Disconnect",x,top+76,a,"disconnect",stage==2&&screws==0);
        button("Reconnect",x+a+4,top+76,a,"connect",stage==3);
        for(int i=0;i<health.length;i++){
            int xx=x+(i%2)*(a+4),yy=top+99+(i/2)*20;
            String part=PhoneHardware.PARTS[i];
            String label=PhoneHardware.NAMES[i]+" "+health[i]+"%";
            if(part.equals("storage"))label="Storage "+storage+"G";
            if(part.equals("memory"))label="RAM "+ram+"G";
            boolean upgrade=part.equals("memory")&&ram<24||part.equals("storage")&&storage<2048||part.equals("mainboard")&&board<3;
            button(label,xx,yy,a,"part:"+part,stage==3&&(health[i]<100||upgrade));
        }
        button(stage==1?"Cool":"Reseal",x+a+4,top+179,a,stage==1?"cool":"seal",stage==1||stage==2&&screws==15);
        Button cases=Button.builder(Component.literal("Case studio"),v->minecraft.setScreen(new CaseColorScreen(this))).bounds(left+8,top+164,66,18).build();
        cases.active=stage==0;addRenderableWidget(cases);
        button("Clean",left+8,top+184,66,"clean",stage==0||stage==3);
    }
    @Override public void render(GuiGraphics g,int mouseX,int mouseY,float partialTick){
        renderBackground(g,mouseX,mouseY,partialTick);
        g.fill(left,top,left+panelW,top+232,0xff15202a);
        g.fill(left,top,left+panelW,top+2,0xff67d7ba);
        g.drawString(font,"PERAFONE / SERVICE BENCH",left+8,top+7,0xffe4f7f1,false);
        g.drawString(font,"CPU/GPU tier "+board+" | "+ram+" GB RAM | "+storage+" GB",left+8,top+20,0xffa4c5cb,false);
        int px=left+15,py=top+39;
        g.fill(px,py,px+54,py+124,caseColor>=0?0xff000000|caseColor:0xff62727d);g.fill(px+2,py+2,px+52,py+122,0xff11181f);
        if(stage<=1){
            g.fill(px+5,py+5,px+49,py+119,0xff264659);
            g.drawCenteredString(font,"Pera",px+27,py+53,0xffe0f4ed);
            if(health[0]<90){
                for(int i=0;i<35;i++){int xx=px+9+i,yy=py+18+i*2;g.fill(xx,yy,xx+1,yy+2,0xffc0e3e9);}
                if(health[0]<60)for(int i=0;i<30;i++)g.fill(px+44-i,py+28+i,px+45-i,py+29+i,0xffc0e3e9);
            }
        } else {
            g.fill(px+6,py+8,px+48,py+35,0xff28694e);
            g.fill(px+7,py+40,px+47,py+88,0xffb68b39);
            g.fill(px+7,py+94,px+47,py+112,0xff28694e);
            g.drawCenteredString(font,"BAT",px+27,py+58,0xff202324);
            g.fill(px+25,py+35,px+29,py+40,stage==3?0xffca5656:0xff73e0ac);
            for(int i=0;i<4;i++){
                int sx=px+5+(i%2)*41,sy=py+6+(i/2)*108;
                g.fill(sx,sy,sx+3,sy+3,(screws&(1<<i))!=0?0xffc6cbd0:0xff30363d);
            }
        }
        
        super.render(g,mouseX,mouseY,partialTick);
        g.fill(left+8,top+204,left+panelW-8,top+205,0xff3e5864);
        String step=switch(stage){case 0->"SEALED";case 1->"WARM";case 2->"OPEN";default->"BATTERY ISOLATED";};
        g.drawString(font,step+" | Dirt "+dirt+"% | Charge "+charge+"%",left+8,top+208,0xff6de0b8,false);
        g.drawString(font,font.plainSubstrByWidth(status,panelW-16),left+8,top+219,0xfff0e2bc,false);
    }
    @Override public boolean isPauseScreen(){return false;}
    @Override public void onClose(){action("exit");super.onClose();}
}
