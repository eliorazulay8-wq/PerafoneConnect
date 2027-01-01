package com.perafone.calls;

import java.util.*;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.network.chat.Component;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import net.neoforged.neoforge.network.PacketDistributor;

final class LiveVideoManager {
    static final int MAX_SESSIONS=32;
    record Lens(String dimension,double x,double y,double z,float yaw,float pitch) {
        String wire(){return dimension+"|"+x+"|"+y+"|"+z+"|"+yaw+"|"+pitch;}
    }
    static final class Camera {
        final UUID id=UUID.randomUUID(),owner,device;
        long ping;
        Camera(UUID owner,UUID device,long now){this.owner=owner;this.device=device;ping=now;}
    }
    static final class Bell {
        final LiveVideoRules.Call call;
        final SmartHomeData.Address address;
        final UUID device;
        boolean voice;
        Bell(UUID visitor,UUID owner,SmartHomeData.Device d,long now){call=new LiveVideoRules.Call(visitor,owner,now);address=d.address;device=d.id;}
    }
    static final class State {
        final Map<UUID,Camera> cameras=new HashMap<>();
        final Map<UUID,Bell> bells=new HashMap<>();
        final Map<UUID,Long> lastControl=new HashMap<>();
        boolean busy(UUID id){return cameras.containsKey(id)||bells.values().stream().anyMatch(b->b.call.member(id));}
        int size(){return cameras.size()+bells.size();}
    }
    private static final Map<MinecraftServer,State> STATES=new WeakHashMap<>();
    private static State state(ServerPlayer p){return STATES.computeIfAbsent(p.server,k->new State());}
    static boolean busy(ServerPlayer p){return state(p).busy(p.getUUID());}
    private static long now(ServerPlayer p){return p.server.overworld().getGameTime();}
    private static void send(ServerPlayer p,UUID id,String text){if(p!=null)PerafoneCalls.sendRepairState(p,26,id,text);}
    private static void msg(ServerPlayer p,String text){p.displayClientMessage(Component.literal("[PeraVideo] "+text),false);}
    private static Lens lens(ServerPlayer p,SmartHomeData.Device d){
        BlockPos pos=BlockPos.of(d.address.pos());
        var state=p.level().getBlockState(pos);
        Direction facing=state.getValue(SmartHomeBlock.FACING);
        return new Lens(d.address.dimension(),pos.getX()+.5+facing.getStepX()*.85,pos.getY()+.68,pos.getZ()+.5+facing.getStepZ()*.85,facing.toYRot(),0);
    }
    private static boolean clearLens(ServerPlayer p,SmartHomeData.Device d){
        BlockPos pos=BlockPos.of(d.address.pos());
        if(!p.level().hasChunkAt(pos))return false;
        var state=p.level().getBlockState(pos);
        if(!(state.getBlock() instanceof SmartHomeBlock))return false;
        BlockPos front=pos.relative(state.getValue(SmartHomeBlock.FACING));
        return p.level().hasChunkAt(front)&&p.level().getBlockState(front).getCollisionShape(p.level(),front).isEmpty();
    }
    private static boolean powered(ServerPlayer p,SmartHomeData.Device d){
        BlockPos pos=BlockPos.of(d.address.pos());
        return SmartHomeManager.nearby(p,d)&&clearLens(p,d)&&PowerNetwork.isPowered(p.level(),pos);
    }
    static void openCamera(ServerPlayer p,SmartHomeData.Device d){
        if(!EcosystemManager.ready(p)||!d.owner.equals(p.getUUID())||!d.kind.equals("camera")||!d.armed||!powered(p,d))throw new IllegalArgumentException("Camera must be yours, armed, powered and loaded within 64 blocks.");
        State s=state(p);
        if(s.busy(p.getUUID())||s.size()>=MAX_SESSIONS)throw new IllegalArgumentException("Video service busy; close an existing session.");
        var c=new Camera(p.getUUID(),d.id,now(p));s.cameras.put(p.getUUID(),c);
        send(p,c.id,"camera|"+lens(p,d).wire());
    }
    static void ring(ServerPlayer visitor,SmartHomeData.Device d){
        var owner=visitor.server.getPlayerList().getPlayer(d.owner);State s=state(visitor);
        if(owner==null||owner==visitor||PerafoneCalls.busy(owner.getUUID())||PerafoneCalls.busy(visitor.getUUID())||s.busy(owner.getUUID())||s.busy(visitor.getUUID())||s.size()>=MAX_SESSIONS){msg(visitor,"Owner unavailable for video.");return;}
        if(!bellReach(visitor,d))return;
        var b=new Bell(visitor.getUUID(),owner.getUUID(),d,now(visitor));s.bells.put(b.call.id,b);
        send(visitor,b.call.id,"invite|visitor|"+owner.getGameProfile().getName());
        send(owner,b.call.id,"invite|owner|"+visitor.getGameProfile().getName());
        msg(owner,"Video doorbell invitation. Open PeraHome > Doorbell calls within 60 seconds.");
        msg(visitor,"Choose Join video to share the doorbell game view. Nothing is streamed yet.");
    }
    private static boolean bellReach(ServerPlayer visitor,SmartHomeData.Device d){
        if(visitor==null||visitor.isSpectator()||!visitor.isAlive()||!d.kind.equals("bell")||!SmartHomeManager.nearby(visitor,d))return false;
        BlockPos pos=BlockPos.of(d.address.pos());
        return visitor.distanceToSqr(pos.getX()+.5,pos.getY()+.5,pos.getZ()+.5)<=64&&clearLens(visitor,d)&&PowerNetwork.isPowered(visitor.level(),pos);
    }
    private static SmartHomeData.Device bellDevice(ServerPlayer any,Bell b){
        var d=SmartHomeData.get(any).devices.get(b.address);return d!=null&&d.id.equals(b.device)&&d.owner.equals(b.call.owner)?d:null;
    }
    private static boolean validBell(ServerPlayer p,Bell b){
        var visitor=p.server.getPlayerList().getPlayer(b.call.visitor);var owner=p.server.getPlayerList().getPlayer(b.call.owner);
        var d=bellDevice(p,b);
        return d!=null&&owner!=null&&visitor!=null&&bellReach(visitor,d)&&owner.isAlive()&&!owner.isSpectator()&&(!b.call.ownerJoined||EcosystemManager.ready(owner));
    }
    private static boolean validCamera(ServerPlayer p,Camera c){
        try{var d=SmartHomeData.get(p).require(p.getUUID(),c.device);return d.kind.equals("camera")&&d.armed&&EcosystemManager.ready(p)&&powered(p,d);}catch(IllegalArgumentException e){return false;}
    }
    static void control(ServerPlayer p,UUID session,String command){
        State s=state(p);long time=now(p);UUID who=p.getUUID();
        if(command.equals("ping")){Long last=s.lastControl.get(who);if(last!=null&&time-last<3)return;s.lastControl.put(who,time);}
        Camera cam=s.cameras.get(who);
        if(cam!=null&&cam.id.equals(session)){
            if(command.equals("close")||!validCamera(p,cam)){s.cameras.remove(who);send(p,session,"end|Camera closed or unavailable");return;}
            if(command.equals("ping")){cam.ping=time;send(p,session,"alive");}return;
        }
        Bell b=s.bells.get(session);
        if(b==null||!b.call.member(who))return;
        if(command.equals("close")){end(p,s,b,"Call ended");return;}
        if(b.call.expired(time)||!validBell(p,b)){end(p,s,b,"Doorbell or player unavailable");return;}
        if(command.equals("ping")){b.call.ping(who,time);send(p,session,"alive");return;}
        if(!command.equals("join")||b.call.active)return;
        if(who.equals(b.call.owner)&&!EcosystemManager.ready(p)){send(p,session,"error|Hold your unlocked, charged phone");return;}
        boolean start=b.call.join(who,time);
        if(!start){send(p,session,"wait|Waiting for the other player to join");return;}
        var visitor=p.server.getPlayerList().getPlayer(b.call.visitor);var owner=p.server.getPlayerList().getPlayer(b.call.owner);var device=bellDevice(p,b);
        if(visitor==null||owner==null||device==null){end(p,s,b,"Doorbell unavailable");return;}
        // Both explicitly joined the video call. Voice is optional and uses the existing voice chat integration.
        b.voice=!PerafoneCalls.busy(b.call.owner)&&!PerafoneCalls.busy(b.call.visitor)&&VoiceBridgeAccess.connect(b.call.visitor,b.call.owner);
        send(visitor,session,"start|visitor|"+b.voice+"|"+lens(visitor,device).wire());
        send(owner,session,"start|owner|"+b.voice);
    }
    static void frame(ServerPlayer p,LiveVideoPacket packet){
        State s=state(p);Bell b=s.bells.get(packet.call());long time=now(p);
        if(b==null||!b.call.member(p.getUUID())||!b.call.frame(p.getUUID(),packet.pixels().length,time))return;
        if(!validBell(p,b)){end(p,s,b,"Doorbell or player unavailable");return;}
        var other=p.server.getPlayerList().getPlayer(b.call.peer(p.getUUID()));
        if(other!=null)PacketDistributor.sendToPlayer(other,packet);
    }
    private static void end(ServerPlayer reference,State s,Bell b,String reason){
        if(s.bells.remove(b.call.id)==null)return;b.call.closed=true;
        if(b.voice)VoiceBridgeAccess.disconnect(b.call.visitor,b.call.owner);
        send(reference.server.getPlayerList().getPlayer(b.call.visitor),b.call.id,"end|"+reason);
        send(reference.server.getPlayerList().getPlayer(b.call.owner),b.call.id,"end|"+reason);
    }
    static void logout(ServerPlayer p){
        State s=state(p);s.cameras.remove(p.getUUID());s.lastControl.remove(p.getUUID());
        for(Bell b:List.copyOf(s.bells.values()))if(b.call.member(p.getUUID()))end(p,s,b,"Player disconnected");
    }
    @SubscribeEvent public void tick(PlayerTickEvent.Post event){
        if(!(event.getEntity() instanceof ServerPlayer p)||p.tickCount%20!=0)return;State s=state(p);long time=now(p);
        Camera cam=s.cameras.get(p.getUUID());
        if(cam!=null&&(time-cam.ping>LiveVideoRules.LEASE_TICKS||!validCamera(p,cam))){s.cameras.remove(p.getUUID());send(p,cam.id,"end|Camera unavailable");}
        for(Bell b:List.copyOf(s.bells.values()))if(b.call.member(p.getUUID())&&(b.call.expired(time)||!validBell(p,b)))end(p,s,b,"Video call expired or device unavailable");
    }
}
