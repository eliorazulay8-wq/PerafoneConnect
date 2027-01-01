package com.perafone.calls;
import dev.cinebloco.client.peraos.*;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
final class PerafoneSpecsApp extends App {
    public String id(){return "perafone_specs";}
    public String nome(){return "Specs";}
    public ResourceLocation icone(){return ResourceLocation.fromNamespaceAndPath(PerafoneCalls.MOD_ID,"textures/app/icons/specs.png");}
    public int fundo(){return 0xff14232e;}
    public boolean barraEscura(){return true;}
    public void abriu(){PerafoneCalls.sendAction(6,null,"");}
    public void fechou(){PerafoneCalls.sendAction(7,null,"");}
    public void desenhar(Tela t,int x,int y,int w,int h,int mx,int my,float pt){
        var p=Minecraft.getInstance().player;if(p==null)return;ItemStack s=PhoneHardware.active(p);
        t.arred(x+3,y+3,w-6,18,3,0xff000000|PeraOsUpdateData.installed(s).accent());
        t.texto("DEVICE SPECS",x+5,y+7,0xffffffff,.9f);
        if(s.isEmpty()){t.texto("Hold your Perafone",x+5,y+23,0xffffffff,.8f);return;}
        String[] rows={"PeraOS "+PeraOsUpdateData.version(s),"CPU tier "+PhoneHardware.cpu(s),"Mainboard tier "+PhoneHardware.board(s),PhoneHardware.ram(s)+" GB RAM",PhoneHardware.storage(s)+" GB storage",PhoneHardware.capacity(s)+" mAh battery","Charge "+PhoneClientState.batteryPercent+"%","Health "+PhoneHardware.health(s,"battery")+"%",AssemblyRules.DISPLAY_NAMES[PhoneHardware.displayKind(s)]+" display","Camera tier "+PhoneHardware.cameraTier(s),"Body "+(PhoneHardware.bodyColor(s)<0?"original":"#"+CaseRules.hex(PhoneHardware.bodyColor(s))),"Case "+(PhoneCases.color(s)<0?"none":"#"+CaseRules.hex(PhoneCases.color(s)))};
        int yy=y+24;int row=Math.min(14,Math.max(9,(h-27)/rows.length));for(String text:rows){t.texto(text,x+5,yy,0xffe5eef4,.78f);yy+=row;}
    }
}
