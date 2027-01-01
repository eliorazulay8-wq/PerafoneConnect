package com.perafone.calls;
public class AssemblyRulesTest {
    static void check(boolean ok){if(!ok)throw new AssertionError();}
    public static void main(String[] args){
        var s=new AssemblyRules.Spec(3,3,24,2048,10000,2,3,0xffffff,0);
        check(s.equals(AssemblyRules.Spec.decode(s.encode())));
        var cost=AssemblyRules.costs(s,0);check(cost.get("memory")==6&&cost.get("storage")==32&&cost.get("battery")==4&&cost.get("phone_case")==1);
        check(!AssemblyRules.costs(AssemblyRules.defaults(),0).containsKey("phone_case"));
        check(AssemblyRules.batteryInterval(400,10000,1,0)>AssemblyRules.batteryInterval(400,3000,1,0));
        check(AssemblyRules.batteryInterval(400,4000,3,0)<AssemblyRules.batteryInterval(400,4000,1,0));
        try{new AssemblyRules.Spec(3,1,4,64,4000,0,1,0,-1);throw new AssertionError();}catch(IllegalArgumentException expected){}
        try{AssemblyRules.Spec.decode("1,1,4,64,4000,0,1,16777216,-1");throw new AssertionError();}catch(IllegalArgumentException expected){}
        System.out.println("AssemblyRules tests passed.");
    }
}
