package com.perafone.calls;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.network.chat.Component;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import java.util.*;

final class SmartHomeManager {
    private static void message(ServerPlayer p,String text){p.displayClientMessage(Component.literal("[PeraHome] "+text),false);}
    private static boolean valid(ServerPlayer p,SmartHomeData.Device d){
        BlockPos pos=BlockPos.of(d.address.pos());
        return d.address.dimension().equals(p.level().dimension().location().toString())&&p.level().hasChunkAt(pos)&&p.level().getBlockState(pos).getBlock() instanceof SmartHomeBlock b&&b.kind.equals(d.kind);
    }
    static boolean nearby(ServerPlayer p,SmartHomeData.Device d){return valid(p,d)&&p.distanceToSqr(BlockPos.of(d.address.pos()).getX()+.5,BlockPos.of(d.address.pos()).getY()+.5,BlockPos.of(d.address.pos()).getZ()+.5)<=64*64;}
    static void interact(ServerPlayer p,BlockPos pos,String kind){
        var data=SmartHomeData.get(p);var d=data.devices.get(SmartHomeData.address(p,pos));
        if(d==null||!d.kind.equals(kind)){message(p,"Unregistered device. Break and place it yourself.");return;}
        if(kind.equals("bell")){
            if(!PowerNetwork.isPowered(p.level(),pos)){message(p,"Doorbell needs power");return;}
            long now=p.level().getGameTime();String key="perafone_bell_last";
            var pt=p.getPersistentData();if(pt.contains(key)&&now>=pt.getLong(key)&&now-pt.getLong(key)<40)return;pt.putLong(key,now);
            d.event("Doorbell: "+p.getGameProfile().getName()+" at "+now);data.setDirty();
            var owner=p.server.getPlayerList().getPlayer(d.owner);if(owner!=null)message(owner,p.getGameProfile().getName()+" rang your doorbell.");message(p,"Doorbell rang.");LiveVideoManager.ring(p,d);return;
        }
        if(!d.owner.equals(p.getUUID())){message(p,"Only the device owner can control it.");return;}
        if(kind.equals("lamp")||kind.equals("lock")){try{toggle(p,d);data.setDirty();message(p,"Device toggled.");}catch(IllegalArgumentException e){message(p,e.getMessage());}}
        else message(p,"Manage this camera in the PeraHome workspace.");
    }
    private static void toggle(ServerPlayer p,SmartHomeData.Device d){
        if(!nearby(p,d))throw new IllegalArgumentException("Device must be loaded and within 64 blocks");
        var pos=BlockPos.of(d.address.pos());var state=p.level().getBlockState(pos);boolean on=!state.getValue(SmartHomeBlock.ACTIVE);
        if(on&&!PowerNetwork.isPowered(p.level(),pos))throw new IllegalArgumentException("Device has no power");
        p.level().setBlock(pos,state.setValue(SmartHomeBlock.ACTIVE,on),3);
        d.event((on?"Activated":"Deactivated")+" at "+p.level().getGameTime());
    }
    static void act(ServerPlayer p,UUID token,String cmd){
        if(!EcosystemManager.ready(p)){ConnectedManager.send(p,token,"Hold one charged, unlocked device.");return;}
        long now=p.server.overworld().getGameTime();var tag=p.getPersistentData();String stamp="perafone_home_last";
        if(tag.contains(stamp)&&now>=tag.getLong(stamp)&&now-tag.getLong(stamp)<5){ConnectedManager.send(p,token,"Wait and refresh.");return;}tag.putLong(stamp,now);
        var data=SmartHomeData.get(p);try{
            String[] a=cmd.split(":",2);
            if(a[0].equals("home")){StringBuilder s=new StringBuilder("PeraHome | Owned devices");
                for(var d:data.owned(p.getUUID())){var pos=BlockPos.of(d.address.pos());s.append("\n").append(d.id).append(" ").append(d.kind).append(" ").append(pos.getX()).append(",").append(pos.getY()).append(",").append(pos.getZ()).append(nearby(p,d)?" nearby":" offline");}ConnectedManager.send(p,token,s.toString());return;}
            if(a.length!=2)throw new IllegalArgumentException("Select a device");
            var d=data.require(p.getUUID(),UUID.fromString(a[1]));
            switch(a[0]){
                case "toggle" -> {if(!d.kind.equals("lamp")&&!d.kind.equals("lock"))throw new IllegalArgumentException("Only lamps and smart lock relays can toggle");toggle(p,d);data.setDirty();ConnectedManager.send(p,token,"Device toggled.");}
                case "arm" -> {if(!d.kind.equals("camera"))throw new IllegalArgumentException("Select a camera");d.armed=!d.armed;data.setDirty();ConnectedManager.send(p,token,"Motion detector "+(d.armed?"armed":"disarmed"));}
                case "view" -> {LiveVideoManager.openCamera(p,d);ConnectedManager.send(p,token,"Opening live camera.");}
                case "events" -> {StringBuilder s=new StringBuilder(d.kind+" | Event log");for(String log:d.log)s.append("\n").append(log);ConnectedManager.send(p,token,s.toString());}
                default -> throw new IllegalArgumentException("Unknown home action");
            }
        }catch(IllegalArgumentException e){ConnectedManager.send(p,token,e.getMessage()==null?"Invalid home request":e.getMessage());}
    }
    @SubscribeEvent public void tick(PlayerTickEvent.Post event){
        if(!(event.getEntity() instanceof ServerPlayer p)||p.tickCount%40!=0)return;
        var data=SmartHomeData.get(p);
        for(var d:data.owned(p.getUUID())){
            if(!valid(p,d))continue;var pos=BlockPos.of(d.address.pos());var state=p.level().getBlockState(pos);
            boolean powered=PowerNetwork.isPowered(p.level(),pos);
            if((d.kind.equals("lamp")||d.kind.equals("lock"))&&state.getValue(SmartHomeBlock.ACTIVE)&&!powered){p.level().setBlock(pos,state.setValue(SmartHomeBlock.ACTIVE,false),3);continue;}
            if(!d.kind.equals("camera")||!d.armed||!powered)continue;
            Map<UUID,Long> positions=new HashMap<>();
            for(ServerPlayer q:p.server.getPlayerList().getPlayers())if(q.level()==p.level()&&!q.isSpectator()&&q.distanceToSqr(pos.getX()+.5,pos.getY()+.5,pos.getZ()+.5)<=12*12)positions.put(q.getUUID(),q.blockPosition().asLong());
            if(!d.lastPositions.equals(positions)){d.lastPositions.clear();d.lastPositions.putAll(positions);int count=positions.size();d.lastMotion=count;d.event("Motion: "+count+" player(s) nearby at "+p.level().getGameTime());data.setDirty();if(count>0)message(p,"Camera detected movement.");}
        }
    }
}
