package com.perafone.calls;
import dev.cinebloco.client.peraos.App;
import dev.cinebloco.client.peraos.Tela;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.PlayerInfo;
import net.minecraft.resources.ResourceLocation;
import java.util.*;

public final class PerafoneBankApp extends App {
    private static final int WHITE=0xffeefaf5,MUTED=0xff9bc3b6,PANEL=0xff21443d,ACCENT=0xff16856a;
    private int x,y,w,h,selected;
    private String amount="1";
    private boolean history,editing;
    public String id(){return "perafone_bank";}
    public String nome(){return "PeraBank";}
    public int fundo(){return 0xff102b26;}
    public ResourceLocation icone(){return ResourceLocation.fromNamespaceAndPath(PerafoneCalls.MOD_ID,"textures/app/icons/bank.png");}
    public boolean barraEscura(){return true;}
    public void abriu(){BankClient.balance=0;BankClient.cash=0;BankClient.history=List.of();BankClient.action("status",null);PerafoneCalls.sendAction(6,null,"");}
    public void fechou(){PerafoneCalls.sendAction(7,null,"");}
    private List<PlayerInfo> peers(){var m=Minecraft.getInstance();if(m.getConnection()==null||m.player==null)return List.of();var p=new ArrayList<>(m.getConnection().getOnlinePlayers());p.removeIf(i->i.getProfile().getId().equals(m.player.getUUID()));p.sort(Comparator.comparing(i->i.getProfile().getName()));return p;}
    private String trim(String s,int max){return s.length()<=max?s:s.substring(0,Math.max(0,max-1))+"…";}
    private void button(Tela t,int xx,int yy,int ww,int hh,String text){t.arred(xx,yy,ww,hh,3,PANEL);t.texto(text,xx+4,yy+5,WHITE,.76f);}
    public void desenhar(Tela t,int x,int y,int w,int h,int mx,int my,float pt){
        this.x=x;this.y=y;this.w=w;this.h=h;
        t.texto("PeraBank",x+5,y+4,WHITE,.95f);button(t,x+w-36,y,32,16,"Sync");
        t.arred(x+4,y+20,w-8,44,5,ACCENT);t.texto("AVAILABLE BALANCE",x+9,y+25,WHITE,.67f);t.texto(BankClient.balance+" credits",x+9,y+39,WHITE,1.15f);
        t.texto("Cash: "+BankClient.cash+" emeralds",x+5,y+69,MUTED,.78f);
        button(t,x+4,y+84,w-8,20,"Amount: "+amount+(editing?"|":""));int half=(w-12)/2;
        button(t,x+4,y+108,half,20,"Deposit");button(t,x+8+half,y+108,half,20,"Withdraw");
        var peers=peers();if(!peers.isEmpty())selected=Math.floorMod(selected,peers.size());
        button(t,x+4,y+133,w-8,20,peers.isEmpty()?"No player online":trim(peers.get(selected).getProfile().getName(),Math.max(5,(w-20)/5))+" >");
        button(t,x+4,y+157,w-8,20,"Send credits");
        button(t,x+4,y+181,w-8,18,history?"Hide activity":"Transactions");
        t.texto(trim(BankClient.status,Math.max(5,(w-8)/4)),x+5,y+204,MUTED,.7f);
        if(history){int i=0;for(String s:BankClient.history){if(y+219+i*11>=y+h-5)break;t.texto(trim(s,Math.max(5,(w-8)/4)),x+5,y+219+i++*11,WHITE,.65f);}}
    }
    public boolean toque(int mx,int my){if(mx<x||mx>=x+w)return false;int dy=my-y;
        if(dy>=0&&dy<16){BankClient.action("status",null);return true;}
        if(dy>=84&&dy<104){editing=true;amount="";return true;}
        if(dy>=108&&dy<128){editing=false;BankClient.action((mx<x+w/2?"deposit:":"withdraw:")+amount,null);return true;}
        if(dy>=133&&dy<153){selected++;return true;}
        if(dy>=157&&dy<177){var p=peers();if(!p.isEmpty())BankClient.action("transfer:"+amount,p.get(Math.floorMod(selected,p.size())).getProfile().getId());return true;}
        if(dy>=181&&dy<199){history=!history;return true;}return false;
    }
    public boolean digitando(){return editing;}
    public boolean tecla(int key,int scan,int mods){if(!editing)return false;if(key==257)editing=false;else if(key==259&&!amount.isEmpty())amount=amount.substring(0,amount.length()-1);return true;}
    public boolean caractere(char c,int mods){if(!editing)return false;if(c>='0'&&c<='9'&&amount.length()<4)amount+=c;return true;}
}
