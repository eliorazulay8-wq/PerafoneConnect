package com.perafone.calls;
public class CaseRulesTest {
    static void check(boolean ok){if(!ok)throw new AssertionError();}
    public static void main(String[] args){
        check(CaseRules.COLOR_COUNT==16777216);
        int[] vals={0,1,16,127,128,254,255};
        for(int r:vals)for(int g:vals)for(int b:vals){
            int rgb=CaseRules.rgb(r,g,b);
            check(CaseRules.parse("#"+CaseRules.hex(rgb))==rgb);
        }
        check(CaseRules.parse("#000000")==0);
        check(CaseRules.parse("ffffff")==0xffffff);
        for(String invalid:new String[]{"","##123456","#ff00","1234567","abcdefg","-1","0x123456"})check(CaseRules.parse(invalid)==-1);
        check(CaseRules.impact(40,100).remaining()==16);
        check(CaseRules.impact(40,100).condition()==76);
        check(CaseRules.impact(40,2).remaining()==38);
        check(CaseRules.impact(40,0).absorbed()==0);
        check(CaseRules.impact(10,4).condition()==0);
        System.out.println("CaseRules tests passed: RGB round trips, valid boundaries, rejected invalid HEX, protection and wear.");
    }
}
