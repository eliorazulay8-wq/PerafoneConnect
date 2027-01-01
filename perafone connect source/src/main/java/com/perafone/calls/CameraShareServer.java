package com.perafone.calls;
import java.util.*;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

/** Only forwards accepted, bounded transfers. Never writes players' media to the server. */
final class CameraShareServer {
    private static final Map<MinecraftServer,Map<UUID,CameraShareRules.Transfer>> SERVERS=new WeakHashMap<>();
    private static Map<UUID,CameraShareRules.Transfer> state(ServerPlayer p){return SERVERS.computeIfAbsent(p.server,k->new HashMap<>());}
    private static ServerPlayer player(ServerPlayer p,UUID id){return p.server.getPlayerList().getPlayer(id);}
    private static void send(ServerPlayer p,CameraSharePacket packet){if(p!=null)PacketDistributor.sendToPlayer(p,packet);}
    private static long time(ServerPlayer p){return p.server.overworld().getGameTime();}
    static void receive(ServerPlayer p,CameraSharePacket packet){
        var map=state(p);UUID who=p.getUUID(),id=packet.id();long now=time(p);var t=map.get(id);
        if(packet.kind()==CameraSharePacket.OFFER){
            UUID target=packet.peer();if(t!=null||map.size()>=16||target.equals(who)||player(p,target)==null||!EcosystemManager.ready(p)||map.values().stream().anyMatch(x->x.member(who)||x.member(target))){
                send(p,CameraSharePacket.control(CameraSharePacket.CANCEL,id,who,0));return;
            }
            try{t=new CameraShareRules.Transfer(who,target,packet.value(),now);}catch(IllegalArgumentException ex){send(p,CameraSharePacket.control(CameraSharePacket.CANCEL,id,who,0));return;}
            map.put(id,t);send(player(p,target),CameraSharePacket.control(CameraSharePacket.INVITE,id,who,t.size));return;
        }
        if(t==null||!t.member(who))return;
        if(t.expired(now)||player(p,t.sender)==null||player(p,t.receiver)==null){cancel(p,id,t);return;}
        switch(packet.kind()){
            case CameraSharePacket.ACCEPT -> {
                if(!EcosystemManager.ready(p)||!t.accept(who,now)){cancel(p,id,t);return;}
                send(player(p,t.sender),CameraSharePacket.control(CameraSharePacket.START,id,t.receiver,t.size));
                send(player(p,t.receiver),CameraSharePacket.control(CameraSharePacket.START,id,t.sender,t.size));
            }
            case CameraSharePacket.CHUNK -> {
                if(!t.chunk(who,packet.value(),packet.data().length,now)){cancel(p,id,t);return;}
                send(player(p,t.receiver),new CameraSharePacket(CameraSharePacket.CHUNK,id,t.sender,packet.value(),packet.data()));
                if(t.complete())send(player(p,t.receiver),CameraSharePacket.control(CameraSharePacket.FINISH,id,t.sender,t.size));
            }
            case CameraSharePacket.ACK -> {
                if(!who.equals(t.receiver)||!t.complete()){cancel(p,id,t);return;}
                map.remove(id);send(player(p,t.sender),CameraSharePacket.control(CameraSharePacket.ACK,id,t.receiver,t.size));
            }
            case CameraSharePacket.CANCEL -> cancel(p,id,t);
            default -> {}
        }
    }
    private static void cancel(ServerPlayer p,UUID id,CameraShareRules.Transfer t){
        state(p).remove(id);var packet=CameraSharePacket.control(CameraSharePacket.CANCEL,id,p.getUUID(),0);send(player(p,t.sender),packet);send(player(p,t.receiver),packet);
    }
    static void logout(ServerPlayer p){for(var e:List.copyOf(state(p).entrySet()))if(e.getValue().member(p.getUUID()))cancel(p,e.getKey(),e.getValue());}
    @SubscribeEvent public void tick(PlayerTickEvent.Post event){if(event.getEntity() instanceof ServerPlayer p&&p.tickCount%20==0)for(var e:List.copyOf(state(p).entrySet()))if(e.getValue().member(p.getUUID())&&e.getValue().expired(time(p)))cancel(p,e.getKey(),e.getValue());}
}
