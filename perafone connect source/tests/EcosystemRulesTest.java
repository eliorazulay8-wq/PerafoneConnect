package com.perafone.calls;
import java.util.*;
public class EcosystemRulesTest {
    static void check(boolean v){if(!v)throw new AssertionError();}
    static void rejects(Runnable r){try{r.run();throw new AssertionError("Expected failure");}catch(IllegalArgumentException ok){}}
    public static void main(String[] args){
        var r=new EcosystemRules();var seller=UUID.randomUUID();var buyer=UUID.randomUUID();
        r.company(seller,"Nova Tech");r.note(seller,"private");check(r.profile(buyer).note.isEmpty());
        for(int i=0;i<100;i++)r.post("Jay","Post "+i);check(r.posts.size()==80);check(r.posts.peekFirst().body().equals("Post 99"));
        rejects(()->r.post("Jay","bad\ntext"));rejects(()->r.list(seller,"Jay","invalid",3,4));rejects(()->r.list(seller,"Jay","iron",65,4));rejects(()->r.list(seller,"Jay","iron",3,0));
        var offer=r.list(seller,"Jay","iron",8,3);
        rejects(()->r.checkPurchase(seller,offer.id()));rejects(()->r.cancel(buyer,offer.id()));
        r.completePurchase(buyer,offer.id());check(r.profile(seller).earnings==3);check(r.offers.isEmpty());rejects(()->r.completePurchase(buyer,offer.id()));
        var next=r.list(seller,"Jay","gold",1,2);r.cancel(seller,next.id());check(r.offers.isEmpty());
        for(int i=0;i<8;i++)r.list(seller,"Jay","iron",1,1);rejects(()->r.list(seller,"Jay","iron",1,1));
        check(EcosystemRules.signal(0,12)==5);check(EcosystemRules.signal(13,12)==0);check(EcosystemRules.signal(12,12)==1);
        int temp=24;for(int i=0;i<100;i++)temp=EcosystemRules.temperature(temp,true,true,false);check(temp==48);for(int i=0;i<100;i++)temp=EcosystemRules.temperature(temp,false,false,true);check(temp==23);
        System.out.println("PASS: ecosystem rule tests");
    }
}
