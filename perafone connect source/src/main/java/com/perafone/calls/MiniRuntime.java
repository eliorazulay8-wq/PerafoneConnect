package com.perafone.calls;
import dev.cinebloco.client.peraos.Tela;
import java.util.*;
/** A tiny renderer/interpreter. All state is local to this running app. */
final class MiniRuntime {
    final PeraScript.Program program;private final Random random=new Random();
    int counter,score,target,qIndex;String message="";long started,next;
    ArcadeRules.Memory memory;ArcadeRules.Meteor meteor;
    int x,y,w,h,bx,by,cell,body;boolean running;PeraAdvanced.VM advanced;long nextScript;int sx,sy,sw,sh;
    MiniRuntime(PeraScript.Program p){program=p;reset();}
    void reset(){advanced=program.script()==null?null:new PeraAdvanced.VM(program.script(),random);nextScript=0;counter=program.initial();score=qIndex=0;message="";target=random.nextInt(16);started=0;next=0;running=false;memory=new ArcadeRules.Memory(random);meteor=new ArcadeRules.Meteor(random);}
    private static String clip(String s,int n){return s.length()<=n?s:s.substring(0,Math.max(1,n-1))+"…";}
    private void button(Canvas t,int xx,int yy,int ww,int hh,String s){t.arred(xx,yy,ww,hh,3,0xff34556c);t.texto(clip(s,Math.max(4,(ww-8)/4)),xx+4,yy+5,0xffffffff,.75f);}
    private int wrap(Canvas t,String s,int yy,int max){int chars=Math.max(6,(w-12)/4);for(int i=0;i<s.length()&&yy<max;i+=chars){t.texto(s.substring(i,Math.min(s.length(),i+chars)),x+5,yy,0xffedf5fb,.75f);yy+=10;}return yy;}
    interface Canvas {void ret(int x,int y,int w,int h,int color);void arred(int x,int y,int w,int h,int radius,int color);void texto(String text,int x,int y,int color,float scale);}
    void draw(Tela t,int x,int y,int w,int h){draw(new Canvas(){public void ret(int x,int y,int w,int h,int c){t.ret(x,y,w,h,c);}public void arred(int x,int y,int w,int h,int r,int c){t.arred(x,y,w,h,r,c);}public void texto(String s,int x,int y,int c,float scale){t.texto(s,x,y,c,scale);}},x,y,w,h);}
    void draw(Canvas t,int x,int y,int w,int h){
        this.x=x;this.y=y;this.w=w;this.h=h;long now=System.currentTimeMillis();
        t.ret(x,y,w,h,0xff152838);t.arred(x+3,y+3,w-6,30,4,0xff000000|program.theme());
        t.texto(clip(program.name(),Math.max(6,(w-10)/5)),x+6,y+11,0xffffffff,.95f);
        body=y+40;
        if(program.kind()==PeraScript.Kind.SCRIPT){
            sx=x+4;sy=y+37;sw=w-8;sh=h-63;t.ret(sx,sy,sw,sh,0xff102031);
            if(now>=nextScript){advanced.event("tick");advanced.event("draw");nextScript=now+100;}
            for(var d:advanced.draws){if(d.text()){if(d.x()>=0&&d.x()<140&&d.y()>=0&&d.y()<192){int avail=Math.max(1,(140-d.x())/4);t.texto(clip(d.value(),avail),sx+d.x()*sw/140,sy+d.y()*sh/200,0xff000000|d.rgb(),.73f);}}
                else{int l=Math.max(0,Math.min(140,d.x())),r=Math.max(0,Math.min(140,d.x()+d.w())),top=Math.max(0,Math.min(200,d.y())),bottom=Math.max(0,Math.min(200,d.y()+d.h()));if(r>l&&bottom>top)t.ret(sx+l*sw/140,sy+top*sh/200,Math.max(1,(r-l)*sw/140),Math.max(1,(bottom-top)*sh/200),0xff000000|d.rgb());}}
            if(!advanced.error.isEmpty()){t.texto("Script paused",sx+4,sy+5,0xffffb6a6,.85f);wrap(t,advanced.error,sy+20,sy+sh);}
        }else if(program.kind()==PeraScript.Kind.APP){
            for(String s:program.text())body=wrap(t,s,body,y+94);
            t.texto("Value: "+counter,x+5,y+96,0xffaedfdc,.9f);
            int i=0;for(var b:program.buttons())button(t,x+4,y+111+i++*21,w-8,19,b.label());
            if(!message.isEmpty())wrap(t,message,y+h-48,y+h-24);
        }else if(program.kind()==PeraScript.Kind.QUIZ){
            if(qIndex>=program.quiz().size()){t.texto("Quiz complete",x+5,y+52,0xffeaf6ff,1);t.texto("Score "+score+"/"+program.quiz().size(),x+5,y+68,0xffb0e3d0,.85f);}
            else{var q=program.quiz().get(qIndex);t.texto("Question "+(qIndex+1)+"/"+program.quiz().size(),x+5,y+43,0xffb0e3d0,.75f);wrap(t,q.prompt(),y+61,y+99);
                for(int i=0;i<3;i++)button(t,x+4,y+103+i*27,w-8,23,q.choices().get(i));wrap(t,message,y+190,y+h-24);}
        }else{
            int cols=program.kind()==PeraScript.Kind.MEMORY?3:program.kind()==PeraScript.Kind.DODGE?5:4;
            int rows=program.kind()==PeraScript.Kind.MEMORY?4:program.kind()==PeraScript.Kind.DODGE?7:4;
            cell=Math.max(4,Math.min((w-12)/cols,Math.max(4,(h-120)/rows)));bx=x+(w-cell*cols)/2;by=y+64;
            if(program.kind()==PeraScript.Kind.TAP){
                int left=running?Math.max(0,program.seconds()-(int)((now-started)/1000)):program.seconds();
                t.texto("Score "+score+"  Time "+left,x+5,y+43,0xffb1e5d1,.77f);
                boolean over=running&&left==0;
                for(int i=0;i<16;i++)t.ret(bx+i%4*cell,by+i/4*cell,cell-2,cell-2,running&&!over&&i==target?0xfff8c369:0xff34556c);
                if(!running)button(t,x+4,y+h-48,w-8,19,"Start game");else if(over)t.texto("Time up!",x+5,y+h-43,0xffffdb9b,.85f);
            }else if(program.kind()==PeraScript.Kind.MEMORY){
                memory.tick(now);t.texto("Pairs "+memory.pairs+"/6  Tries "+memory.attempts,x+5,y+43,0xffb1e5d1,.75f);
                int[] colors={0xffe98663,0xff69d5ab,0xff7c9ded,0xffd77cbb,0xffe3d46d,0xffa0d9ee};
                for(int i=0;i<12;i++){t.ret(bx+i%3*cell,by+i/3*cell,cell-2,cell-2,memory.shown(i)?colors[memory.cells[i]]:0xff34556c);if(memory.shown(i))t.texto(""+(memory.cells[i]+1),bx+i%3*cell+cell/3,by+i/3*cell+cell/3,0xff16283b,.8f);}
            }else{
                if(running&&!meteor.over&&now>=next){meteor.step();next=now+350;}
                t.texto("Score "+meteor.score,x+5,y+43,0xffb1e5d1,.75f);
                for(int j=0;j<7;j++)for(int i=0;i<5;i++)t.ret(bx+i*cell,by+j*cell,cell-1,cell-1,j==6&&i==meteor.lane?0xff8fe3ec:meteor.rocks[j]==i?0xffe08057:0xff34556c);
                if(!running)button(t,x+4,y+h-48,w-8,19,"Start game");
                else if(meteor.over)t.texto("Game over",x+5,y+h-43,0xffffdb9b,.85f);
                else{int half=(w-12)/2;button(t,x+4,y+h-48,half,19,"Left");button(t,x+8+half,y+h-48,half,19,"Right");}
            }
        }
        int half=(w-12)/2;button(t,x+4,y+h-22,half,19,"Back");button(t,x+8+half,y+h-22,half,19,"Reset");
    }
    boolean key(int k){if(advanced==null)return false;advanced.key(k);advanced.event("draw");return true;}
    // Returns true if user tapped Back.
    boolean touch(int mx,int my){if(mx<x||mx>=x+w||my<y||my>=y+h)return false;int dy=my-y;long now=System.currentTimeMillis();
        if(dy>=h-22){if(mx<x+w/2)return true;reset();return false;}
        switch(program.kind()){
            case SCRIPT->{if(mx>=sx&&mx<sx+sw&&my>=sy&&my<sy+sh){advanced.tap((mx-sx)*140/sw,(my-sy)*200/sh);advanced.event("draw");}}
            case APP->{if(dy>=111){int i=(dy-111)/21;if(i<program.buttons().size()&&dy<111+program.buttons().size()*21){var b=program.buttons().get(i);switch(b.op()){case ADD->counter=PeraScript.add(counter,b.amount());case RESET->{counter=program.initial();message="";}case SAY->message=b.message();}}}}
            case QUIZ->{if(qIndex<program.quiz().size()&&dy>=103&&dy<184){int selected=(dy-103)/27;boolean correct=selected==program.quiz().get(qIndex).correct();if(correct)score++;qIndex++;message=correct?"Correct!":"Not quite";}}
            case TAP->{if(!running&&dy>=h-48&&dy<h-29){running=true;started=now;return false;}if(running&&now-started<program.seconds()*1000L&&mx>=bx&&mx<bx+4*cell&&my>=by&&my<by+4*cell){int i=(my-by)/cell*4+(mx-bx)/cell;if(i==target){score++;target=(target+1+random.nextInt(15))%16;}}}
            case MEMORY->{if(mx>=bx&&mx<bx+3*cell&&my>=by&&my<by+4*cell)memory.tap((my-by)/cell*3+(mx-bx)/cell,now);}
            case DODGE->{if(dy>=h-48&&dy<h-29){if(!running){running=true;next=now+350;}else if(!meteor.over)meteor.move(mx<x+w/2?-1:1);}}
        }return false;
    }
}
