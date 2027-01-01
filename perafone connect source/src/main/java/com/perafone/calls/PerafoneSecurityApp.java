package com.perafone.calls;
import dev.cinebloco.client.peraos.*;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.ResourceLocation;
final class PerafoneSecurityApp extends App {
    private int x,y,w,h,field;private String oldPin="",newPin="";
    public String id(){return "perafone_security";}public String nome(){return "Security";}
    public ResourceLocation icone(){return ResourceLocation.fromNamespaceAndPath(PerafoneCalls.MOD_ID,"textures/app/icons/security.png");}
    public int fundo(){return 0xff17283c;}public boolean barraEscura(){return true;}
    public void abriu(){oldPin=newPin="";field=0;DeviceGate.settingsStatus="Choose a new PIN";PerafoneCalls.sendAction(6,null,"");}
    public void fechou(){oldPin=newPin="";PerafoneCalls.sendAction(7,null,"");}
    private void box(Tela t,int xx,int yy,int ww,int hh,String s){t.arred(xx,yy,ww,hh,3,0xff2e485d);t.texto(s,xx+4,yy+5,0xffffffff,.8f);}
    public void desenhar(Tela t,int x,int y,int w,int h,int mx,int my,float pt){
        this.x=x;this.y=y;this.w=w;this.h=h;t.texto("Security",x+5,y+5,0xffffffff,1);
        var p=Minecraft.getInstance().player;boolean pin=p!=null&&PhoneHardware.pinProtected(PhoneHardware.held(p));
        t.texto(pin?"PIN protection enabled":"No PIN set",x+5,y+20,0xff9cdbdb,.76f);
        box(t,x+4,y+35,w-8,20,"Current: "+"*".repeat(oldPin.length())+(field==0?" |":""));
        box(t,x+4,y+58,w-8,20,"New: "+"*".repeat(newPin.length())+(field==1?" |":""));
        int bw=(w-16)/3;for(int i=0;i<12;i++)box(t,x+4+i%3*(bw+4),y+82+i/3*21,bw,19,i<9?""+(i+1):i==9?"DEL":i==10?"0":"OK");
        box(t,x+4,y+169,w-8,20,"Remove PIN");box(t,x+4,y+192,w-8,20,"Lock now");
        t.texto(DeviceGate.settingsStatus.substring(0,Math.min(DeviceGate.settingsStatus.length(),Math.max(8,w/4))),x+5,y+217,0xffffd396,.72f);
    }
    private void input(char c){if(field==0&&oldPin.length()<8)oldPin+=c;else if(field==1&&newPin.length()<8)newPin+=c;}
    private void erase(){if(field==0&&!oldPin.isEmpty())oldPin=oldPin.substring(0,oldPin.length()-1);else if(field==1&&!newPin.isEmpty())newPin=newPin.substring(0,newPin.length()-1);}
    private void change(boolean remove){if(!remove&&!DeviceRules.validPin(newPin)){DeviceGate.settingsStatus="Use 4-8 digits";return;}PerafoneCalls.sendAction(16,null,"change:"+oldPin+":"+(remove?"":newPin));oldPin=newPin="";}
    public boolean toque(int mx,int my){if(mx<x||mx>=x+w)return false;int dy=my-y;if(dy>=35&&dy<55){field=0;return true;}if(dy>=58&&dy<78){field=1;return true;}
        if(dy>=82&&dy<166){int col=(mx-x-4)/Math.max(1,(w-16)/3+4);int idx=(dy-82)/21*3+col;if(col<0||col>2||idx<0||idx>11)return false;if(idx==9)erase();else if(idx==11)change(false);else input(idx==10?'0':(char)('1'+idx));return true;}
        if(dy>=169&&dy<189){change(true);return true;}if(dy>=192&&dy<212){var p=Minecraft.getInstance().player;if(p!=null&&PhoneHardware.pinProtected(PhoneHardware.held(p))){DeviceGate.removed();DeviceGate.reopen();}else DeviceGate.settingsStatus="Set a PIN first";return true;}return false;}
    public boolean digitando(){return true;}public boolean tecla(int key,int scan,int mods){if(key==259){erase();return true;}if(key==257){change(false);return true;}return false;}public boolean caractere(char c,int mods){if(c>='0'&&c<='9'){input(c);return true;}return false;}
}
