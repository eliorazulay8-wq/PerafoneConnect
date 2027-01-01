package com.perafone.calls;

import dev.cinebloco.client.peraos.App;
import dev.cinebloco.client.peraos.Tela;
import net.minecraft.resources.ResourceLocation;

/** The phone AI app is an entry point to the shared HTTPS studio. */
final class PerafoneAiApp extends App {
    private int x,y,w,h;
    private String status="";
    public String id(){return "perafone_ai";}
    public String nome(){return "Perafone AI";}
    public int fundo(){return 0xff132536;}
    public boolean barraEscura(){return true;}
    public ResourceLocation icone(){return ResourceLocation.fromNamespaceAndPath(PerafoneCalls.MOD_ID,"textures/app/icons/ai_chat.png");}
    public void abriu(){
        PerafoneCalls.sendAction(6,null,"");
        status=PeraWebLaunch.configured().isEmpty()?"Website not configured":PeraWebLaunch.open();
    }
    public void fechou(){PerafoneCalls.sendAction(7,null,"");}
    private void button(Tela t,int xx,int yy,int ww,int hh,String label){t.arred(xx,yy,ww,hh,3,0xff34536a);t.texto(label,xx+4,yy+5,0xffeff7ff,.75f);}
    public void desenhar(Tela t,int x,int y,int w,int h,int mx,int my,float pt){
        this.x=x;this.y=y;this.w=w;this.h=h;
        t.texto("Perafone AI",x+5,y+7,0xffeff7ff,1);
        t.texto("Cloud AI / No API key",x+5,y+25,0xff90e1d4,.75f);
        t.texto("Build PeraOS updates,",x+5,y+49,0xffecf5fc,.76f);
        t.texto("apps and games online.",x+5,y+61,0xffecf5fc,.76f);
        button(t,x+4,y+83,w-8,21,"Open AI website");
        button(t,x+4,y+109,w-8,21,"Website settings");
        int chars=Math.max(7,(w-10)/4);
        for(int i=0,yy=y+143;i<status.length()&&yy<y+h-10;i+=chars,yy+=11)t.texto(status.substring(i,Math.min(status.length(),i+chars)),x+5,yy,0xffffd49a,.72f);
    }
    public boolean toque(int mx,int my){
        if(mx<x||mx>=x+w||my<y||my>=y+h)return false;
        int dy=my-y;
        if(dy>=83&&dy<104){status=PeraWebLaunch.open();return true;}
        if(dy>=109&&dy<130){PeraWebLaunch.settings();return true;}
        return false;
    }
}
