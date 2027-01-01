package com.perafone.calls;

import dev.cinebloco.client.peraos.App;
import dev.cinebloco.client.peraos.Tela;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.ResourceLocation;
import java.util.*;

/** One home-grid icon opens the ecosystem apps without overflowing the existing launcher. */
public final class PeraEcosystemApp extends App {
    private enum Page {
        SOCIAL("PeraSocial","social","Post","post","Type a public post"),
        DRIVE("PeraDrive","drive","Save note","backup","Type a private note"),
        MARKET("PeraMarket","market","Sell","sell","iron 8 3"),
        COMPANY("Companies","company","Register","register","Company name"),
        FIND("PeraFind","find","Record position","record",""),
        NETWORK("Networks","network","","",""),
        HOME("PeraHome","","Toggle light","light",""),
        HARDWARE("Device care","realism","Toggle wear","wear","");
        final String title,refresh,button,action,hint;
        Page(String t,String r,String b,String a,String h){title=t;refresh=r;button=b;action=a;hint=h;}
    }
    private static String reply="";
    private int x,y,w,h,offset;
    private Page page;
    private String draft="",secondary="";
    private boolean composing;
    private final List<String> offerIds=new ArrayList<>();
    private List<String> lines=List.of();
    static void receive(String s){reply=s;}
    public String id(){return "perafone_ecosystem";}
    public String nome(){return "PeraLife";}
    public ResourceLocation icone(){return ResourceLocation.fromNamespaceAndPath(PerafoneCalls.MOD_ID,"textures/app/icons/ecosystem.png");}
    public int fundo(){return 0xff101c29;}
    public boolean barraEscura(){return true;}
    public void abriu(){page=null;offset=0;draft="";composing=false;reply="";PerafoneCalls.sendAction(6,null,"");}
    public void fechou(){PerafoneCalls.sendAction(7,null,"");}
    private void request(String action){if(action.isEmpty())return;reply="Loading...";offset=0;PerafoneCalls.sendAction(20,null,action);}
    private void select(Page p){page=p;composing=false;offset=0;reply=p==Page.HOME?"Look at a nearby powered ceiling light before opening the phone. Operator only.":"Loading...";request(p.refresh);}
    private void label(Tela t,String s,int xx,int yy,int max){t.texto(s.substring(0,Math.min(s.length(),Math.max(1,max))),xx,yy,0xffeef6ff,.75f);}
    private void button(Tela t,int bx,int by,int bw,String text){t.arred(bx,by,bw,19,4,0xff2e4e70);label(t,text,bx+4,by+5,Math.max(1,(bw-8)/4));}
    private boolean hit(int tx,int ty,int bx,int by,int bw,int bh){return tx>=bx&&tx<bx+bw&&ty>=by&&ty<by+bh;}
    private List<String> wrap(String text,int chars){List<String> out=new ArrayList<>();for(String raw:text.split("\\R",-1)){if(raw.isEmpty())out.add("");for(int i=0;i<raw.length();i+=chars)out.add(raw.substring(i,Math.min(raw.length(),i+chars)));}return out;}
    private String marketText(){
        offerIds.clear();StringBuilder out=new StringBuilder();
        for(String line:reply.split("\\R")){
            if(line.length()>37&&line.charAt(36)==' '){try{UUID.fromString(line.substring(0,36));offerIds.add(line.substring(0,36));line=offerIds.size()+". "+line.substring(37);}catch(IllegalArgumentException ignored){}}
            out.append(line).append('\n');
        }return out.toString();
    }
    public void desenhar(Tela t,int x,int y,int w,int h,int mx,int my,float pt){
        this.x=x;this.y=y;this.w=w;this.h=h;
        t.arred(x+3,y+3,w-6,25,5,0xff245c70);
        label(t,page==null?"PeraLife":page.title,x+8,y+11,(w-12)/4);
        if(page==null)button(t,x+w-66,y+5,60,"Workspace");
        if(page==null){int row=0;for(Page p:Page.values())button(t,x+5,y+34+(row++)*Math.max(20,Math.min(23,(h-37)/Page.values().length)),w-10,p.title);return;}
        if(composing){
            label(t,secondary,x+6,y+34,(w-12)/4);int row=0;for(String line:wrap(draft+"_",Math.max(8,(w-12)/4))){if(y+54+row*11>y+h-35)break;label(t,line,x+6,y+54+row++*11,(w-12)/4);}
            button(t,x+5,y+h-28,(w-14)/2,"Cancel");button(t,x+9+(w-14)/2,y+h-28,(w-14)/2,"Send");return;
        }
        button(t,x+5,y+31,(w-14)/2,"Back");button(t,x+9+(w-14)/2,y+31,(w-14)/2,"Refresh");
        int bottom=page==Page.MARKET?75:50,max=Math.max(1,(h-62-bottom)/11);
        String body=page==Page.MARKET?marketText():reply;
        lines=wrap(body,Math.max(8,(w-12)/4));offset=Math.max(0,Math.min(offset,Math.max(0,lines.size()-max)));
        for(int i=0;i<max&&offset+i<lines.size();i++)label(t,lines.get(offset+i),x+6,y+55+i*11,(w-12)/4);
        int half=(w-14)/2,by=y+h-bottom;
        button(t,x+5,by,half,"Prev");button(t,x+9+half,by,half,"Next");
        if(page==Page.MARKET){button(t,x+5,y+h-52,half,"Buy");button(t,x+9+half,y+h-52,half,"Cancel offer");button(t,x+5,y+h-28,half,"Sell");button(t,x+9+half,y+h-28,half,"Claim");}
        else if(!page.button.isEmpty())button(t,x+5,y+h-28,w-10,page.button);
    }
    private String pending="";
    private void compose(String action,String hint){pending=action;secondary=hint;draft="";composing=true;}
    private void submit(){
        if(draft.isBlank())return;
        String value=draft.strip();
        if(pending.equals("buy")||pending.equals("cancel")){try{int n=Integer.parseInt(value);value=offerIds.get(n-1);}catch(RuntimeException e){composing=false;reply="Select a valid listing number.";return;}}
        composing=false;request(pending+":"+value);
    }
    public boolean toque(int tx,int ty){
        if(page==null){if(hit(tx,ty,x+w-66,y+5,60,19)){DeviceFormClient.open("phone");return true;}for(int i=0;i<Page.values().length;i++)if(hit(tx,ty,x+5,y+34+i*Math.max(20,Math.min(23,(h-37)/Page.values().length)),w-10,19)){select(Page.values()[i]);return true;}return false;}
        int half=(w-14)/2,right=x+9+half;
        if(composing){if(hit(tx,ty,x+5,y+h-28,half,19)){composing=false;return true;}if(hit(tx,ty,right,y+h-28,half,19)){submit();return true;}return true;}
        if(hit(tx,ty,x+5,y+31,half,19)){page=null;return true;}
        if(hit(tx,ty,right,y+31,half,19)){request(page.refresh);return true;}
        int by=y+h-(page==Page.MARKET?75:50);if(hit(tx,ty,x+5,by,half,19)){offset=Math.max(0,offset-5);return true;}if(hit(tx,ty,right,by,half,19)){offset+=5;return true;}
        if(page==Page.MARKET){if(hit(tx,ty,x+5,y+h-52,half,19)){compose("buy","Enter listing number");return true;}if(hit(tx,ty,right,y+h-52,half,19)){compose("cancel","Your listing number");return true;}if(hit(tx,ty,x+5,y+h-28,half,19)){compose("sell","Item quantity price");return true;}if(hit(tx,ty,right,y+h-28,half,19)){request("claim");return true;}}
        else if(!page.button.isEmpty()&&hit(tx,ty,x+5,y+h-28,w-10,19)){if(page.hint.isEmpty())request(page.action);else compose(page.action,page.hint);return true;}
        return false;
    }
    public boolean digitando(){return composing;}
    public boolean caractere(char c,int modifiers){if(!composing)return false;if(!Character.isISOControl(c)&&draft.length()<180)draft+=c;return true;}
    public boolean tecla(int key,int scan,int modifiers){if(!composing)return false;if(key==259&&!draft.isEmpty())draft=draft.substring(0,draft.length()-1);else if(key==257)submit();else if(key==86&&(modifiers&2)!=0){String copy=Minecraft.getInstance().keyboardHandler.getClipboard().replaceAll("[\\p{Cntrl}]","");draft=(draft+copy).substring(0,Math.min(180,draft.length()+copy.length()));}return true;}
    public boolean voltar(){if(composing){composing=false;return true;}if(page!=null){page=null;return true;}return false;}
}
