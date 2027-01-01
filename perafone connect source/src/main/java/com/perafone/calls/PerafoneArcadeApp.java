package com.perafone.calls;
import dev.cinebloco.client.peraos.*;
import net.minecraft.resources.ResourceLocation;
import java.util.Random;
final class PerafoneArcadeApp extends App {
    private int x,y,w,h,mode,bx,by,cell;private long next;private boolean paused;
    private final Random random=new Random();private ArcadeRules.Trail trail;private ArcadeRules.Meteor meteor;private ArcadeRules.Memory memory;
    private static final int[] COLORS={0xffe9a15f,0xff75dbb0,0xff7d9df5,0xffe376a7,0xffe7d879,0xff9fd8ef};
    public String id(){return "perafone_arcade";}public String nome(){return "Arcade";}
    public ResourceLocation icone(){return ResourceLocation.fromNamespaceAndPath(PerafoneCalls.MOD_ID,"textures/app/icons/arcade.png");}
    public int fundo(){return 0xff172638;}public boolean barraEscura(){return true;}
    public void abriu(){mode=0;PerafoneCalls.sendAction(6,null,"");}public void fechou(){mode=0;PerafoneCalls.sendAction(7,null,"");}
    private void start(int m){mode=m;paused=false;next=System.currentTimeMillis()+500;switch(m){case 1->trail=new ArcadeRules.Trail(random);case 2->meteor=new ArcadeRules.Meteor(random);case 3->memory=new ArcadeRules.Memory(random);}}
    private void button(Tela t,int xx,int yy,int ww,int hh,String s){t.arred(xx,yy,ww,hh,4,0xff385873);t.texto(s,xx+4,yy+5,0xffffffff,.8f);}
    private boolean over(){return mode==1?trail.over:mode==2?meteor.over:mode==3&&memory.pairs==6;}
    public void desenhar(Tela t,int x,int y,int w,int h,int mx,int my,float pt){
        this.x=x;this.y=y;this.w=w;this.h=h;long now=System.currentTimeMillis();
        if(mode==0){t.texto("Arcade",x+5,y+5,0xffffffff,1);t.texto("Choose a game",x+5,y+21,0xffaedcf1,.8f);button(t,x+4,y+39,w-8,30,"Trail Miner");button(t,x+4,y+78,w-8,30,"Meteor Dodge");button(t,x+4,y+117,w-8,30,"Memory Tiles");return;}
        if(!paused&&now>=next){if(mode==1)trail.step();else if(mode==2)meteor.step();next=now+(mode==1?240:360);}
        if(mode==3)memory.tick(now);
        String title=mode==1?"Trail Miner":mode==2?"Meteor Dodge":"Memory Tiles";
        t.texto(title,x+5,y+5,0xffffffff,.9f);t.texto(mode==1?"Ore "+trail.score:mode==2?"Score "+meteor.score:"Pairs "+memory.pairs+"/6",x+5,y+19,0xffa6e5c8,.8f);
        int cols=mode==1?9:mode==2?5:3,rows=mode==1?9:mode==2?7:4;
        cell=Math.max(4,Math.min((w-12)/cols,Math.max(4,(h-96)/rows)));bx=x+(w-cell*cols)/2;by=y+33;
        for(int j=0;j<rows;j++)for(int i=0;i<cols;i++){int n=j*cols+i,color=0xff243d51;
            if(mode==1){if(trail.path.contains(n))color=n==trail.path.getFirst()?0xffb5f2cf:0xff43b489;else if(n==trail.ore)color=0xffffca64;}
            else if(mode==2){if(meteor.rocks[j]==i)color=0xffdc825d;if(j==rows-1&&i==meteor.lane)color=0xff70d7f1;}
            else if(memory.shown(n))color=COLORS[memory.cells[n]];
            t.ret(bx+i*cell,by+j*cell,cell-1,cell-1,color);
            if(mode==3&&memory.shown(n))t.texto(""+(memory.cells[n]+1),bx+i*cell+cell/3,by+j*cell+cell/3,0xff172638,.8f);
        }
        int half=(w-12)/2;
        if(mode==1){int b=(w-20)/4;for(int i=0;i<4;i++)button(t,x+4+i*(b+4),y+h-63,b,18,new String[]{"<","^","v",">"}[i]);}
        else if(mode==2){button(t,x+4,y+h-63,half,18,"Left");button(t,x+8+half,y+h-63,half,18,"Right");}
        if(over())t.texto(mode==3?"All pairs matched!":"Game over",x+5,y+h-42,0xffffd38c,.8f);
        else if(paused)t.texto("Paused",x+5,y+h-42,0xffffd38c,.8f);
        button(t,x+4,y+h-25,half,19,"Games");button(t,x+8+half,y+h-25,half,19,over()?"Retry":mode==3?"Reset":paused?"Resume":"Pause");
    }
    public boolean toque(int mx,int my){if(mx<x||mx>=x+w||my<y||my>=y+h)return false;int dy=my-y;if(mode==0){if(dy>=39&&dy<69)start(1);else if(dy>=78&&dy<108)start(2);else if(dy>=117&&dy<147)start(3);return true;}
        if(dy>=h-25){if(mx<x+w/2)mode=0;else if(over()||mode==3)start(mode);else{paused=!paused;next=System.currentTimeMillis()+350;}return true;}
        if(mode==3&&mx>=bx&&mx<bx+3*cell&&my>=by&&my<by+4*cell){memory.tap((my-by)/cell*3+(mx-bx)/cell,System.currentTimeMillis());return true;}
        if(!over()&&!paused&&dy>=h-63&&dy<h-45){if(mode==1){int i=Math.min(3,Math.max(0,(mx-x-4)/Math.max(1,(w-20)/4+4)));trail.turn(new int[]{-1,0,0,1}[i],new int[]{0,-1,1,0}[i]);}else if(mode==2)meteor.move(mx<x+w/2?-1:1);return true;}return false;}
    public boolean tecla(int key,int scan,int mods){if(over()||paused)return false;if(mode==1){switch(key){case 263->trail.turn(-1,0);case 265->trail.turn(0,-1);case 264->trail.turn(0,1);case 262->trail.turn(1,0);default->{return false;}}return true;}if(mode==2&&(key==263||key==262)){meteor.move(key==263?-1:1);return true;}return false;}
}
