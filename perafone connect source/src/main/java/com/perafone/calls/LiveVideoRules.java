package com.perafone.calls;

import java.util.UUID;

/** Fixed-size wire format and consent/rate rules; independent of Minecraft. */
public final class LiveVideoRules {
    public static final int WIDTH=160,HEIGHT=90,BYTES=WIDTH*HEIGHT*2;
    static final long INVITE_TICKS=1200, LEASE_TICKS=80, FRAME_TICKS=4;
    private LiveVideoRules(){}
    public static int pack(int argb){return ((argb>>>19)&31)<<11|((argb>>>10)&63)<<5|((argb>>>3)&31);}
    public static int unpack(int rgb565){int r=(rgb565>>>11)&31,g=(rgb565>>>5)&63,b=rgb565&31;return 0xff000000|((r<<3|r>>>2)<<16)|((g<<2|g>>>4)<<8)|(b<<3|b>>>2);}
    public static int abgrToArgb(int rgba){return rgba&0xff00ff00|(rgba&0xff)<<16|(rgba>>>16)&0xff;}
    public static int argbToAbgr(int rgba){return abgrToArgb(rgba);}
    static final class Call {
        final UUID id=UUID.randomUUID(),visitor,owner;
        final long created;
        boolean visitorJoined,ownerJoined,active,closed;
        long visitorPing,ownerPing,visitorFrame=Long.MIN_VALUE,ownerFrame=Long.MIN_VALUE;
        Call(UUID visitor,UUID owner,long now){if(visitor.equals(owner))throw new IllegalArgumentException("Cannot call yourself");this.visitor=visitor;this.owner=owner;created=now;visitorPing=ownerPing=now;}
        boolean member(UUID id){return visitor.equals(id)||owner.equals(id);}
        UUID peer(UUID id){if(!member(id))throw new IllegalArgumentException("Not a call member");return visitor.equals(id)?owner:visitor;}
        boolean join(UUID who,long now){if(closed||active||!member(who)||now-created>INVITE_TICKS)return false;if(visitor.equals(who)){visitorJoined=true;visitorPing=now;}else{ownerJoined=true;ownerPing=now;}if(visitorJoined&&ownerJoined){active=true;visitorPing=ownerPing=now;return true;}return false;}
        boolean ping(UUID who,long now){if(closed||!member(who))return false;if(visitor.equals(who))visitorPing=now;else ownerPing=now;return true;}
        boolean expired(long now){return closed||(!active?now-created>INVITE_TICKS:now-visitorPing>LEASE_TICKS||now-ownerPing>LEASE_TICKS);}
        boolean frame(UUID who,int bytes,long now){
            if(!active||expired(now)||!member(who)||bytes!=BYTES)return false;
            long last=visitor.equals(who)?visitorFrame:ownerFrame;
            if(last!=Long.MIN_VALUE&&now-last<FRAME_TICKS)return false;
            if(visitor.equals(who))visitorFrame=now;else ownerFrame=now;return true;
        }
    }
}
