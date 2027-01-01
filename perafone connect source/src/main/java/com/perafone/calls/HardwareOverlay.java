package com.perafone.calls;
import dev.cinebloco.client.peraos.Tela;
import net.minecraft.client.Minecraft;
public final class HardwareOverlay {
    public static void draw(Tela tela){
        var player=Minecraft.getInstance().player;
        if(player==null)return;
        var phone=PhoneHardware.held(player);
        if(!PhoneHardware.isPhone(phone))return;
        if(!PhoneHardware.canOperate(phone))tela.ret(0,0,tela.w,tela.h,0xff080b0e);
        int rgb=PhoneCases.color(phone);
        if(rgb>=0){
            int frame=0xff000000|rgb;
            tela.ret(0,0,tela.w,2,frame);
            tela.ret(0,tela.h-2,tela.w,2,frame);
            tela.ret(0,2,2,tela.h-4,frame);
            tela.ret(tela.w-2,2,2,tela.h-4,frame);
        }
        int condition=PhoneHardware.health(phone,"display");
        if(condition>=90)return;
        int x=tela.w/3,y=tela.h/3;
        crack(tela,x,y,0,4*tela.h/5);
        crack(tela,x,y,tela.w-1,tela.h/9);
        crack(tela,x,y,tela.w/2,tela.h-1);
        if(condition<60){crack(tela,x,y,tela.w-1,3*tela.h/4);crack(tela,x/2,y+tela.h/6,tela.w-1,tela.h-1);}
        if(condition<30){crack(tela,x,y,0,0);crack(tela,tela.w/2,tela.h/2,tela.w-1,tela.h/2);crack(tela,x,y,tela.w-1,0);}
    }
    private static void crack(Tela t,int x,int y,int ex,int ey){
        int steps=Math.max(Math.abs(ex-x),Math.abs(ey-y));
        for(int i=0;i<=steps;i++){int px=x+(ex-x)*i/Math.max(1,steps),py=y+(ey-y)*i/Math.max(1,steps); t.ret(px,py,1,1,0xafc8dce0);}
    }
    private HardwareOverlay(){}
}
