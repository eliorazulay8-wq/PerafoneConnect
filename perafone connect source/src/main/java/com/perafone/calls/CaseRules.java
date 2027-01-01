package com.perafone.calls;

import java.util.Locale;

/** Pure RGB and impact rules; no game dependencies. */
public final class CaseRules {
    public static final int DEFAULT_COLOR=0x354650;
    public static final int NO_CASE=-1;
    public static final int COLOR_COUNT=1<<24;
    public static int parse(String text){
        if(text==null)return NO_CASE;
        String t=text.strip();
        if(t.startsWith("#"))t=t.substring(1);
        if(!t.matches("[0-9a-fA-F]{6}"))return NO_CASE;
        return Integer.parseInt(t,16);
    }
    public static String hex(int rgb){return String.format(Locale.ROOT,"%06X",rgb&0xffffff);}
    public static int rgb(int r,int g,int b){
        return (channel(r)<<16)|(channel(g)<<8)|channel(b);
    }
    private static int channel(int n){return Math.max(0,Math.min(255,n));}
    public record Impact(int remaining,int condition,int absorbed){}
    public static Impact impact(int incoming,int condition){
        int damage=Math.max(0,incoming),health=Math.max(0,Math.min(100,condition));
        int absorbed=Math.min(health,(int)((long)damage*60/100));
        return new Impact(damage-absorbed,health-absorbed,absorbed);
    }
    private CaseRules(){}
}
