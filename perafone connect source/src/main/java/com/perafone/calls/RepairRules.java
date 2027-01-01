package com.perafone.calls;

/** Server-side repair sequence, independent of Minecraft classes. */
public final class RepairRules {
    public static final int SEALED=0, WARM=1, OPEN=2, ISOLATED=3;
    public static final int SCREWS=15;
    public record State(int stage, int screws) {
        public State {
            if(stage<SEALED || stage>ISOLATED || screws<0 || screws>SCREWS ||
                (stage<=WARM && screws!=SCREWS) || (stage==ISOLATED && screws!=0))
                throw new IllegalArgumentException("invalid repair state");
        }
    }
    public record Transition(State next, String tool, String message) {}
    public static Transition next(State s, String action) {
        if(action.equals("heat") && s.stage==SEALED) return new Transition(new State(WARM,SCREWS),"heat_pad","Adhesive softened.");
        if(action.equals("lift") && s.stage==WARM) return new Transition(new State(OPEN,SCREWS),"opening_kit","Back lifted.");
        if(action.equals("cool") && s.stage==WARM) return new Transition(new State(SEALED,SCREWS),"","Phone cooled.");
        if(action.startsWith("screw") && action.length()==6 && s.stage==OPEN) {
            int index=action.charAt(5)-'0';
            if(index>=0 && index<4) return new Transition(new State(OPEN,s.screws^(1<<index)),"precision_driver",
                (s.screws&(1<<index))!=0?"Screw removed.":"Screw refitted.");
        }
        if(action.equals("disconnect") && s.stage==OPEN && s.screws==0)
            return new Transition(new State(ISOLATED,0),"spudger","Battery disconnected. Parts are safe to service.");
        if(action.equals("connect") && s.stage==ISOLATED)
            return new Transition(new State(OPEN,0),"spudger","Battery reconnected.");
        if(action.equals("seal") && s.stage==OPEN && s.screws==SCREWS)
            return new Transition(new State(SEALED,SCREWS),"opening_kit","Phone reassembled.");
        return null;
    }
    public static boolean canReplace(State s) { return s.stage==ISOLATED; }
    public static int clamp(int value) { return Math.max(0,Math.min(100,value)); }
    public static int nextRam(int value) { for(int n:new int[]{4,8,12,16,24})if(n>value)return n;return 24; }
    public static int nextStorage(int value) { return Math.min(2048, Math.max(64,value)*2); }
    public static int nextBoard(int value) { return Math.min(3, Math.max(1,value)+1); }
    public static int drainInterval(int nominal,int health) { return Math.max(1,nominal*Math.max(10,clamp(health))/100); }
    private RepairRules() {}
}
