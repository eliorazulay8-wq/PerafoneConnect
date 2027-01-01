package com.perafone.calls;
import java.util.*;
public class ConnectedRulesTest {
    static void check(boolean expect){if(!expect)throw new AssertionError();}
    static void rejects(Runnable r){try{r.run();throw new AssertionError("Expected rejection");}catch(IllegalArgumentException ok){}}
    public static void main(String[] args){
        var r=new ConnectedRules();UUID a=UUID.randomUUID(),b=UUID.randomUUID(),c=UUID.randomUUID();
        r.save(a,"Doc1","first\nsecond");check(r.read(a,"Doc1").equals("first\nsecond"));rejects(()->r.read(b,"Doc1"));
        rejects(()->r.save(a,"../secret","x"));rejects(()->r.save(a,"bad.exe","x"));rejects(()->r.save(a,"big","x".repeat(1001)));
        rejects(()->r.offer(a,"Jay",b,"Doc1",9,true));rejects(()->r.offer(a,"Jay",b,"Doc1",1,false));rejects(()->r.offer(a,"Jay",b,"Doc1",Double.NaN,true));
        var o=r.offer(a,"Jay",b,"Doc1",8,true);rejects(()->r.accept(c,o.id()));check(r.account(b).files.isEmpty());
        r.save(a,"Doc1","changed after offer");r.accept(b,o.id());check(r.read(b,"Doc1").equals("first\nsecond"));rejects(()->r.accept(b,o.id()));
        r.account(b).shares=false;rejects(()->r.offer(a,"Jay",b,"Doc1",1,true));r.account(b).shares=true;
        var repeat=r.offer(a,"Jay",b,"Doc1",1,true);rejects(()->r.accept(b,repeat.id()));r.decline(b,repeat.id());
        for(int i=0;i<8;i++)r.offer(a,"Jay",b,"Doc1",1,true);rejects(()->r.offer(a,"Jay",b,"Doc1",1,true));
        int an=r.number(a),bn=r.number(b);check(an!=bn&&r.number(a)==an&&r.lookup(an).equals(a));rejects(()->r.lookup(123));
        check(ConnectedRules.theme(5)==5);rejects(()->ConnectedRules.theme(6));
        var biz=new BusinessRules();biz.register(a,"Nova Tech");rejects(()->biz.register(b,"nova tech"));rejects(()->biz.join(b,a));biz.invite(a,b);biz.join(b,a);check(biz.owned(a).staff.contains(b));rejects(()->biz.invite(c,b));biz.leave(b,a);check(biz.owned(a).staff.isEmpty());
        check(!LocalSpeech.supported()||System.getProperty("os.name").toLowerCase().startsWith("windows")); // no microphone activation
        System.out.println("PASS: private documents, sharing consent and bounds, SIM uniqueness, theme limits, business membership");
    }
}
