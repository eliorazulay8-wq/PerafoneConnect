package com.perafone.calls;
import java.util.UUID;
public class LiveVideoRulesTest {
    static void check(boolean b){if(!b)throw new AssertionError();}
    public static void main(String[] args){
        check(LiveVideoRules.BYTES==28800);
        check(LiveVideoRules.unpack(LiveVideoRules.pack(0xffff0000))==0xffff0000);
        check(LiveVideoRules.unpack(LiveVideoRules.pack(0xff00ff00))==0xff00ff00);
        check(LiveVideoRules.unpack(LiveVideoRules.pack(0xff0000ff))==0xff0000ff);
        check(LiveVideoRules.abgrToArgb(0xff112233)==0xff332211);
        UUID visitor=UUID.randomUUID(),owner=UUID.randomUUID(),other=UUID.randomUUID();
        var c=new LiveVideoRules.Call(visitor,owner,100);
        check(!c.frame(visitor,28800,101));check(!c.join(other,110));check(!c.join(visitor,120));check(!c.active);check(!c.frame(visitor,28800,130));
        check(c.join(owner,140));check(c.active);check(c.peer(visitor).equals(owner));check(!c.frame(other,28800,140));
        check(!c.frame(visitor,28799,140));check(!c.frame(visitor,28801,140));check(c.frame(visitor,28800,140));check(!c.frame(visitor,28800,141));check(c.frame(visitor,28800,144));check(c.frame(owner,28800,144));
        check(!c.expired(220));check(c.expired(221));check(!c.frame(visitor,28800,221));
        var fresh=new LiveVideoRules.Call(visitor,owner,0);check(fresh.expired(1201));check(!fresh.join(owner,1201));
        var active=new LiveVideoRules.Call(visitor,owner,0);active.join(visitor,0);active.join(owner,0);active.ping(visitor,60);check(active.expired(81));active.closed=true;check(!active.ping(owner,82));
        System.out.println("PASS: fixed frame bounds, RGB565 colors, participant checks, mutual consent, frame throttling and expiry.");
    }
}
