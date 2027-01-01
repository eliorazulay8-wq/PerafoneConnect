package com.perafone.calls;
import dev.cinebloco.client.peraos.*;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.PlayerInfo;
import net.minecraft.resources.ResourceLocation;
import java.util.*;
final class PerafoneMailApp extends App {
    private int x,y,w,h,pick,field;private boolean composing,addressMode=true;private String subject="",body="",address="";
    public String id(){return "perafone_mail";}public String nome(){return "PeraMail";}
    public ResourceLocation icone(){return ResourceLocation.fromNamespaceAndPath(PerafoneCalls.MOD_ID,"textures/app/icons/mail.png");}
    public int fundo(){return 0xff162b3f;}public boolean barraEscura(){return true;}
    public void abriu(){composing=false;MailClient.account="";PerafoneCalls.sendAction(17,null,"account");MailClient.sender=MailClient.subject=MailClient.body="";MailClient.total=0;MailClient.status="Loading inbox";MailClient.read(0);PerafoneCalls.sendAction(6,null,"");}
    public void fechou(){PerafoneCalls.sendAction(7,null,"");}
    private List<PlayerInfo> peers(){var m=Minecraft.getInstance();if(m.player==null||m.getConnection()==null)return List.of();var list=new ArrayList<>(m.getConnection().getOnlinePlayers());list.removeIf(p->p.getProfile().getId().equals(m.player.getUUID()));list.sort(Comparator.comparing(p->p.getProfile().getName()));return list;}
    private String clip(String s,int n){return s.substring(0,Math.min(n,s.length()));}
    private void line(Tela t,String text,int xx,int yy,int color){t.texto(clip(text,Math.max(5,(w-10)/4)),xx,yy,color,.8f);}
    private void button(Tela t,int xx,int yy,int ww,int hh,String s){t.arred(xx,yy,ww,hh,3,0xff35566d);t.texto(s,xx+4,yy+5,0xffffffff,.76f);}
    private void wrap(Tela t,String s,int top,int end){int max=Math.max(10,(w-12)/4);for(int i=0;i<s.length()&&top<end;i+=max){t.texto(s.substring(i,Math.min(i+max,s.length())),x+5,top,0xffe9f5ff,.8f);top+=11;}}
    public void desenhar(Tela t,int x,int y,int w,int h,int mx,int my,float pt){
        this.x=x;this.y=y;this.w=w;this.h=h;if(composing&&MailClient.status.equals("Email sent")){subject="";body="";composing=false;MailClient.read(0);}t.texto("PeraMail",x+5,y+5,0xffffffff,1);
        line(t,composing?"New email":MailClient.account.isEmpty()?"In-game inbox":MailClient.account,x+5,y+20,0xffa7d5ec);
        int half=(w-12)/2;
        if(!composing){
            button(t,x+4,y+34,half,20,"Refresh");button(t,x+8+half,y+34,half,20,"Compose");
            if(MailClient.total>0){line(t,"From: "+MailClient.sender,x+5,y+64,0xffaddcf3);line(t,MailClient.subject,x+5,y+79,0xffffffff);wrap(t,MailClient.body,y+96,y+h-51);}
            else line(t,"No emails yet",x+5,y+67,0xffaddcf3);
            button(t,x+4,y+h-42,half,18,"Previous");button(t,x+8+half,y+h-42,half,18,"Next");
            line(t,MailClient.total==0?"0 emails":(MailClient.index+1)+" / "+MailClient.total,x+5,y+h-20,0xffa7d5ec);
        }else{
            var ps=peers();if(!ps.isEmpty())pick=Math.floorMod(pick,ps.size());
            button(t,x+4,y+34,w-48,20,addressMode?"To: "+clip(address,Math.max(3,(w-65)/4))+(field==2?" |":""):ps.isEmpty()?"No player":clip(ps.get(pick).getProfile().getName(),Math.max(3,(w-60)/4))+" >");
            button(t,x+w-42,y+34,38,20,addressMode?"Player":"Email");
            button(t,x+4,y+58,w-8,20,"Subject"+(field==0?" |":""));line(t,subject,x+5,y+81,0xffffffff);
            button(t,x+4,y+94,w-8,20,"Message"+(field==1?" |":""));wrap(t,body,y+118,y+h-57);
            button(t,x+4,y+h-47,half,20,"Inbox");button(t,x+8+half,y+h-47,half,20,"Send");
            line(t,MailClient.status,x+5,y+h-20,0xffffd29c);
        }
    }
    public boolean toque(int mx,int my){if(mx<x||mx>=x+w)return false;int dy=my-y;
        if(!composing){if(dy>=34&&dy<54){if(mx<x+w/2)MailClient.read(0);else{composing=true;field=addressMode?2:0;MailClient.status="";}return true;}if(dy>=h-42&&dy<h-24){MailClient.read(MailClient.index+(mx<x+w/2?-1:1));return true;}}
        else{if(dy>=34&&dy<54){if(mx>=x+w-42){addressMode=!addressMode;field=addressMode?2:0;}else if(addressMode){field=2;}else pick++;return true;}if(dy>=58&&dy<94){field=0;return true;}if(dy>=94&&dy<h-47){field=1;return true;}
            if(dy>=h-47&&dy<h-27){if(mx<x+w/2){composing=false;MailClient.read(0);}else{var ps=peers();if(subject.isBlank()||body.isBlank()){MailClient.status="Enter subject and message";return true;}String content=subject.replace('|','/')+"|"+body;
                if(addressMode){String alias=MailAccounts.normalize(address);if(alias==null){MailClient.status="Enter a valid PeraMail address";return true;}PerafoneCalls.sendAction(17,null,"sendto:"+alias+"|"+content);}
                else if(!ps.isEmpty())PerafoneCalls.sendAction(17,ps.get(Math.floorMod(pick,ps.size())).getProfile().getId(),"send:"+content);else{MailClient.status="No player online";return true;}
                MailClient.status="Sending...";}return true;}}
        return false;
    }
    public boolean digitando(){return composing;}public boolean tecla(int key,int scan,int mods){if(!composing)return false;if(key==259){if(field==2&&!address.isEmpty())address=address.substring(0,address.length()-1);else if(field==0&&!subject.isEmpty())subject=subject.substring(0,subject.length()-1);else if(field==1&&!body.isEmpty())body=body.substring(0,body.length()-1);return true;}if(key==257||key==258){field=addressMode?(field==2?0:field==0?1:2):1-field;return true;}return false;}
    public boolean caractere(char c,int mods){if(!composing||Character.isISOControl(c)||Character.isSurrogate(c))return false;if(field==2&&address.length()<36)address+=c;else if(field==0&&subject.length()<36)subject+=c;else if(field==1&&body.length()<180)body+=c;return true;}
}
