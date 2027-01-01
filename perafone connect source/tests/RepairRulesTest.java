package com.perafone.calls;
public class RepairRulesTest {
    static void check(boolean ok){if(!ok)throw new AssertionError();}
    public static void main(String[] args){
        var s=new RepairRules.State(RepairRules.SEALED,15);
        check(RepairRules.next(s,"disconnect")==null);
        check(!RepairRules.canReplace(s));
        s=RepairRules.next(s,"heat").next();
        s=RepairRules.next(s,"lift").next();
        check(RepairRules.next(s,"disconnect")==null);
        for(int i=0;i<4;i++)s=RepairRules.next(s,"screw"+i).next();
        check(s.screws()==0&&RepairRules.next(s,"seal")==null);
        s=RepairRules.next(s,"disconnect").next();
        check(RepairRules.canReplace(s)&&RepairRules.next(s,"screw0")==null);
        s=RepairRules.next(s,"connect").next();
        for(int i=3;i>=0;i--)s=RepairRules.next(s,"screw"+i).next();
        s=RepairRules.next(s,"seal").next();
        check(s.stage()==RepairRules.SEALED&&s.screws()==15);
        check(RepairRules.nextRam(16)==24&&RepairRules.nextRam(24)==24&&RepairRules.nextStorage(1024)==2048&&RepairRules.nextStorage(256)==512&&RepairRules.nextBoard(3)==3);
        check(RepairRules.drainInterval(400,50)==200&&RepairRules.clamp(-1)==0&&RepairRules.clamp(200)==100);
        System.out.println("RepairRules tests passed.");
    }
}
