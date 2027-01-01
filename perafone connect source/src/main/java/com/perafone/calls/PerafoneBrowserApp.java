package com.perafone.calls;
import dev.cinebloco.client.peraos.App;
import dev.cinebloco.client.peraos.PeraScreen;
import dev.cinebloco.client.peraos.Tela;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.ResourceLocation;
import java.util.*;

/** Original browser interface rendered into PeraOS's native display. */
public final class PerafoneBrowserApp extends App {
    private static final int INK=0xffe9f5f7,MUTE=0xff9cb0b9,PANEL=0xff182932,ACCENT=0xff2b8c96;
    private static final int MAX_TABS=4, SCALE=2;
    private static final LinkedHashSet<String> history=new LinkedHashSet<>(), bookmarks=new LinkedHashSet<>();
    private final List<BrowserEngine> tabs=new ArrayList<>();
    private int active,x,y,w,h,px,py,pw,ph;
    private boolean editing,pressed,activeApp; private int list; // 1 history, 2 bookmarks
    private String draft="",error="",lastRecorded="";
    public String id(){return "perafone_browser";}
    public String nome(){return "PeraBrowser";}
    public ResourceLocation icone(){return ResourceLocation.fromNamespaceAndPath(PerafoneCalls.MOD_ID,"textures/app/icons/browser.png");}
    public int fundo(){return 0xff101e25;}
    public boolean barraEscura(){return true;}
    public void abriu(){activeApp=true;PerafoneCalls.sendAction(6,null,"");}
    public void fechou(){activeApp=false;PerafoneCalls.sendAction(7,null,"");dispose();}
    public void tick(){if(!(Minecraft.getInstance().screen instanceof PeraScreen)&&!tabs.isEmpty())dispose();}
    private void dispose(){for(var b:tabs)try{b.close();}catch(RuntimeException|LinkageError ignored){}tabs.clear();active=0;pressed=false;editing=false;list=0;}
    private BrowserEngine current(){return tabs.isEmpty()?null:tabs.get(active);}
    private boolean readyToLaunch(){
        try { Class.forName("de.keksuccino.rinku.Rinku",false,getClass().getClassLoader());return RinkuBrowserEngine.available(); }
        catch(ClassNotFoundException|LinkageError|RuntimeException e){return false;}
    }
    private void newTab(){
        if(tabs.size()>=MAX_TABS){error="Four tabs maximum";return;}
        if(!readyToLaunch()){error="Install Rinku 3.0.4 for NeoForge";return;}
        try{if(current()!=null)current().focus(false);tabs.add(new RinkuBrowserEngine(BrowserAddress.HOME,Math.max(64,pw*SCALE),Math.max(64,ph*SCALE)));active=tabs.size()-1;error="";list=0;editing=false;}
        catch(RuntimeException|LinkageError e){error="Chromium unavailable; restart PC client";}
    }
    private void remember(String url){if(!BrowserAddress.web(url))return;history.remove(url);history.add(url);while(history.size()>40)history.remove(history.iterator().next());}
    private void nav(String text){String url=BrowserAddress.normalize(text);if(url==null){error="Invalid web address";return;}if(current()!=null){current().load(url);remember(url);editing=false;list=0;error="";}}
    private void button(Tela t,int xx,int yy,int ww,int hh,String s){t.arred(xx,yy,ww,hh,3,PANEL);t.texto(s,xx+3,yy+4,INK,.72f);}
    private String shortText(String s,int n){if(s==null)return "";return s.length()>n?s.substring(0,Math.max(0,n-1))+"…":s;}
    private boolean inside(int mx,int my,int a,int b,int c,int d){return mx>=a&&my>=b&&mx<a+c&&my<b+d;}
    private boolean webHit(int mx,int my){return list==0&&current()!=null&&inside(mx,my,px,py,pw,ph);}
    public void desenhar(Tela t,int x,int y,int w,int h,int mx,int my,float partial){
        this.x=x;this.y=y;this.w=w;this.h=h;px=x+3;py=y+66;pw=Math.max(1,w-6);ph=Math.max(1,h-70);
        t.texto("PeraBrowser",x+5,y+3,INK,.95f);
        if(!activeApp)return;
        if(!(Minecraft.getInstance().screen instanceof PeraScreen)){if(!tabs.isEmpty())dispose();t.texto("Open phone to browse",x+5,y+25,MUTE,.7f);return;}
        if(tabs.isEmpty()&&error.isEmpty()&&PhoneClientState.batteryPercent>0)newTab();
        BrowserEngine b=current();
        int tw=Math.max(14,(w-36)/MAX_TABS);
        for(int i=0;i<tabs.size();i++){t.arred(x+3+i*tw,y+15,tw-2,12,2,i==active?ACCENT:PANEL);t.texto(""+(i+1),x+7+i*tw,y+18,INK,.65f);}
        button(t,x+w-30,y+15,12,12,"+");button(t,x+w-16,y+15,12,12,"x");
        int bw=Math.max(17,(w-8)/7);
        String[] buttons={"<",">","R","H","*","His","Fav"};
        for(int i=0;i<buttons.length;i++)button(t,x+3+i*bw,y+29,bw-1,13,buttons[i]);
        t.arred(x+3,y+44,w-29,18,3,PANEL);button(t,x+w-24,y+44,21,18,"Go");
        String url=b==null?"":b.url();if(!editing)draft=BrowserAddress.web(url)?url:BrowserAddress.HOME;
        t.texto(shortText(draft,Math.max(4,(w-36)/4)),x+6,y+49,editing?0xff7de9eb:INK,.69f);
        if(b==null){t.texto("Browser requires Rinku",x+5,py+5,INK,.78f);t.texto("on a supported PC.",x+5,py+17,MUTE,.75f);button(t,x+5,py+34,w-10,20,"Retry");return;}
        if(b.ready()&&!Objects.equals(url,lastRecorded)){remember(url);lastRecorded=url;}
        if(list!=0){
            t.ret(px,py,pw,ph,PANEL);t.texto(list==1?"Recent websites":"Bookmarks",px+4,py+4,INK,.8f);
            var entries=entries();int max=Math.min(entries.size(),Math.max(0,(ph-23)/14));
            for(int i=0;i<max;i++)t.texto(shortText(entries.get(i),Math.max(8,pw/4)),px+4,py+19+i*14,MUTE,.7f);
            return;
        }
        b.resize(Math.max(64,pw*SCALE),Math.max(64,ph*SCALE));
        t.ret(px,py,pw,ph,0xfff3f3f3);
        if(b.ready()){b.draw(t.g(),px,py,pw,ph);if(webHit(mx,my))b.move(bx(mx),by(my));}
        else t.texto("Loading Chromium…",px+4,py+8,0xff24333c,.72f);
        if(b.loading())t.ret(px,py-2,pw,2,ACCENT);
        if(!error.isBlank())t.texto(shortText(error,Math.max(8,pw/4)),px+2,py+2,0xffffc17d,.7f);
    }
    private List<String> entries(){var a=new ArrayList<>(list==1?history:bookmarks);Collections.reverse(a);return a;}
    private int bx(int mx){return Math.max(0,Math.min(Math.max(64,pw*SCALE)-1,(mx-px)*Math.max(64,pw*SCALE)/Math.max(1,pw)));}
    private int by(int my){return Math.max(0,Math.min(Math.max(64,ph*SCALE)-1,(my-py)*Math.max(64,ph*SCALE)/Math.max(1,ph)));}
    public boolean apertou(int mx,int my){if(!webHit(mx,my))return false;editing=false;current().focus(true);current().press(bx(mx),by(my));pressed=true;return true;}
    public boolean arrastou(int mx,int my,float dx,float dy){if(pressed&&current()!=null){current().move(bx(mx),by(my));return true;}return false;}
    public boolean soltou(int mx,int my,float vy){if(pressed&&current()!=null){current().release(bx(mx),by(my));pressed=false;return true;}return false;}
    public boolean toque(int mx,int my){
        BrowserEngine b=current();
        if(b==null){if(inside(mx,my,x+5,py+34,w-10,20)){error="";newTab();return true;}return false;}
        if(inside(mx,my,x+w-30,y+15,12,12)){newTab();return true;}
        if(inside(mx,my,x+w-16,y+15,12,12)){b.close();tabs.remove(active);active=Math.max(0,Math.min(active,tabs.size()-1));if(tabs.isEmpty())newTab();return true;}
        int tw=Math.max(14,(w-36)/MAX_TABS);
        if(my>=y+15&&my<y+27&&mx>=x+3){int i=(mx-x-3)/tw;if(i<tabs.size()){b.focus(false);active=i;list=0;editing=false;return true;}}
        int bw=Math.max(17,(w-8)/7);
        if(my>=y+29&&my<y+42&&mx>=x+3){int i=(mx-x-3)/bw;
            switch(i){case 0->b.back();case 1->b.forward();case 2->b.reload();case 3->nav(BrowserAddress.HOME);case 4->{if(BrowserAddress.web(b.url())){if(!bookmarks.remove(b.url())){bookmarks.add(b.url());while(bookmarks.size()>40)bookmarks.remove(bookmarks.iterator().next());}}}case 5->list=list==1?0:1;case 6->list=list==2?0:2;default->{return false;}}return true;}
        if(inside(mx,my,x+3,y+44,w-29,18)){editing=true;b.focus(false);draft="";return true;}
        if(inside(mx,my,x+w-24,y+44,21,18)){nav(draft);return true;}
        if(list!=0&&inside(mx,my,px,py+19,pw,ph-19)){int i=(my-py-19)/14;var entries=entries();if(i<entries.size())nav(entries.get(i));return true;}
        return false;
    }
    public boolean rolou(int mx,int my,double delta){if(webHit(mx,my)){current().wheel(bx(mx),by(my),delta);return true;}return false;}
    public boolean digitando(){return current()!=null;}
    public boolean tecla(int key,int scan,int mods){
        if(current()==null)return false;
        if((mods&2)!=0&&key==76){editing=true;draft="";current().focus(false);return true;}
        if(editing){if(key==257||key==335){nav(draft);return true;}if(key==259&&!draft.isEmpty()){draft=draft.substring(0,draft.length()-1);return true;}if((mods&2)!=0&&key==86){String clip=Minecraft.getInstance().keyboardHandler.getClipboard();draft=(draft+clip).substring(0,Math.min(2048,draft.length()+clip.length()));return true;}return true;}
        current().key(key,scan,mods);return true;
    }
    public boolean caractere(char c,int mods){if(current()==null)return false;if(editing){if(!Character.isISOControl(c)&&draft.length()<2048)draft+=c;}else current().typed(c,mods);return true;}
    public boolean voltar(){if(list!=0){list=0;return true;}if(editing){editing=false;return true;}return false;}
}
