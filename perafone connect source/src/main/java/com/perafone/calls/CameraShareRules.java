package com.perafone.calls;
import java.util.UUID;

/** Transport limits and ordering independent of Minecraft. */
public final class CameraShareRules {
    public static final int CHUNK=24576, MAX=64*1024*1024;
    public static final long OFFER_TICKS=1200, TRANSFER_TICKS=12000, IDLE_TICKS=200;
    public static final class Transfer{
        public final UUID sender,receiver;public final int size;
        public int offset;public boolean accepted;public long last,started;private long packetTick=-1;private int packets;
        public Transfer(UUID sender,UUID receiver,int size,long now){if(sender.equals(receiver)||size<224||size>MAX)throw new IllegalArgumentException("Invalid transfer");this.sender=sender;this.receiver=receiver;this.size=size;this.last=now;started=now;}
        public boolean member(UUID id){return sender.equals(id)||receiver.equals(id);}
        public boolean accept(UUID id,long now){if(accepted||!receiver.equals(id)||expired(now))return false;accepted=true;last=started=now;return true;}
        public boolean chunk(UUID id,int position,int length,long now){
            if(!accepted||!sender.equals(id)||expired(now)||position!=offset||length<=0||length>CHUNK||length>size-offset)return false;
            if(packetTick!=now){packetTick=now;packets=0;}if(++packets>2)return false;
            offset+=length;last=now;return true;
        }
        public boolean complete(){return accepted&&offset==size;}
        public boolean expired(long now){return accepted?now-started>TRANSFER_TICKS||now-last>IDLE_TICKS:now-started>OFFER_TICKS;}
    }
}
