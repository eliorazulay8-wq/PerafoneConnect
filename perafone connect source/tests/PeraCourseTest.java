package com.perafone.calls;
import java.util.*;
public class PeraCourseTest {
    static void check(boolean ok,String msg){if(!ok)throw new AssertionError(msg);}
    static PeraAdvanced.VM vm(int example){return new PeraAdvanced.VM(PeraScript.parse(PeraCourse.EXAMPLES[example]).script(),new Random(42));}
    static int n(PeraAdvanced.VM v,String name){return PeraAdvanced.number(v.get(name));}
    public static void main(String[] args){
        check(PeraCourse.PAGES.length==100,"Course page count");
        check(PeraScript.TEMPLATES.length==11,"Template count");
        for(String p:PeraCourse.PAGES)check(!p.isBlank()&&p.length()<=1024,"Written book page limit");
        for(String s:PeraScript.TEMPLATES)PeraScript.parse(s);
        var first=PeraScript.parse(PeraCourse.EXAMPLES[0]);check(first.buttons().size()==4&&first.initial()==0,"Counter");
        var tap=vm(1);tap.event("draw");check(tap.draws.size()==3,"Tap draw");
        tap.tap(1,1);check(n(tap,"score")==0,"Outside target");tap.tap(45,75);check(n(tap,"score")==1,"Inside target");tap.tap(95,115);check(n(tap,"score")==1,"Exclusive right/bottom");
        var timed=vm(2);timed.event("draw");check(timed.error.isEmpty(),"Timed draw: "+timed.error);
        timed.tap(n(timed,"x")+1,n(timed,"y")+1);check(n(timed,"score")==1,"Timed hit");
        for(int i=0;i<100;i++)timed.event("tick");check(n(timed,"left")==0,"Countdown finished");
        timed.tap(n(timed,"x")+1,n(timed,"y")+1);check(n(timed,"score")==1,"No score after timeout");
        timed.event("draw");check(timed.error.isEmpty()&&timed.draws.stream().anyMatch(d->d.value().equals("TIME UP")),"End screen");
        var runner=vm(3);runner.event("draw");check(runner.error.isEmpty(),"Runner draw: "+runner.error);
        runner.tap(0,160);check(n(runner,"px")==0,"Left bound");runner.tap(139,160);check(n(runner,"px")==120,"Right bound");
        runner.key(263);check(n(runner,"px")==108,"Left arrow");runner.key(68);check(n(runner,"px")==120,"D key");
        runner.set("ex",0);runner.set("ey",199);runner.event("tick");check(n(runner,"score")==1&&n(runner,"best")==1,"Pass obstacle");
        for(int i=0;i<3;i++){runner.set("ex",n(runner,"px"));runner.set("ey",n(runner,"py"));runner.event("tick");}
        check(n(runner,"hp")==0,"Three hits ends game");runner.event("draw");check(runner.draws.stream().anyMatch(d->d.value().equals("GAME OVER")),"Game-over screen");
        runner.tap(50,110);check(n(runner,"hp")==3&&n(runner,"score")==0&&n(runner,"best")==1,"Restart preserves best");
        var grid=vm(4);grid.event("draw");check(grid.draws.size()==51&&grid.error.isEmpty(),"Grid draw");
        grid.tap(77,92);grid.event("draw");check(n(grid,"mark_x")==60&&n(grid,"mark_y")==60,"Grid snapping");
        for(var v:List.of(tap,timed,runner,grid))check(v.error.isEmpty(),"VM error "+v.error);
        StoreRegistry r=new StoreRegistry();r.seed();check(r.list(UUID.randomUUID(),false).size()==11,"All templates visible in PeraStore");
        System.out.println("100 course pages, 11 templates, all five lesson programs, timer, touch, keys, collision, game over, restart, grid and catalog tests passed.");
    }
}
