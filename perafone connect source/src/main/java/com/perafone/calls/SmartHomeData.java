package com.perafone.calls;

import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.*;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.saveddata.SavedData;
import java.util.*;

final class SmartHomeData extends SavedData {
    static final int LIMIT=16, WORLD_LIMIT=4096;
    record Address(String dimension,long pos){}
    static final class Device {
        final UUID id,owner;final Address address;final String kind;
        final ArrayDeque<String> log=new ArrayDeque<>();
        int lastMotion;boolean armed=true;final Map<UUID,Long> lastPositions=new HashMap<>();
        Device(UUID id,UUID owner,Address address,String kind){this.id=id;this.owner=owner;this.address=address;this.kind=kind;}
        void event(String value){log.addFirst(value);while(log.size()>16)log.removeLast();}
    }
    final LinkedHashMap<Address,Device> devices=new LinkedHashMap<>();
    static SmartHomeData get(ServerPlayer p){return get(p.serverLevel());}
    static SmartHomeData get(net.minecraft.server.level.ServerLevel level){return level.getServer().overworld().getDataStorage().computeIfAbsent(new Factory<>(SmartHomeData::new,SmartHomeData::load),"perafone_smart_home");}
    static Address address(ServerPlayer p,BlockPos pos){return new Address(p.level().dimension().location().toString(),pos.asLong());}
    List<Device> owned(UUID id){return devices.values().stream().filter(d->d.owner.equals(id)).toList();}
    void add(ServerPlayer p,BlockPos pos,String kind){
        Address a=address(p,pos);
        // A placed replacement may never inherit the old owner's privileges.
        devices.remove(a);
        if(devices.size()>=WORLD_LIMIT||owned(p.getUUID()).size()>=LIMIT){setDirty();p.displayClientMessage(net.minecraft.network.chat.Component.literal("[PeraHome] Device limit reached; this block is unregistered."),false);return;}
        devices.put(a,new Device(UUID.randomUUID(),p.getUUID(),a,kind));setDirty();
    }
    Device require(UUID owner,UUID id){return devices.values().stream().filter(d->d.owner.equals(owner)&&d.id.equals(id)).findFirst().orElseThrow(()->new IllegalArgumentException("Unknown device or not yours"));}
    static SmartHomeData load(CompoundTag t,HolderLookup.Provider r){
        var d=new SmartHomeData();
        for(Tag x:t.getList("Devices",Tag.TAG_COMPOUND)){
            if(!(x instanceof CompoundTag a)||!a.hasUUID("Id")||!a.hasUUID("Owner")||d.devices.size()>=WORLD_LIMIT)continue;
            String kind=a.getString("Kind");if(!Set.of("camera","bell","lamp","lock").contains(kind)||d.owned(a.getUUID("Owner")).size()>=LIMIT)continue;
            var address=new Address(a.getString("Dimension"),a.getLong("Pos"));var v=new Device(a.getUUID("Id"),a.getUUID("Owner"),address,kind);v.armed=!a.contains("Armed")||a.getBoolean("Armed");
            for(Tag log:a.getList("Log",Tag.TAG_STRING))if(v.log.size()<16)v.log.addLast(log.getAsString());d.devices.put(address,v);
        }return d;
    }
    @Override public CompoundTag save(CompoundTag t,HolderLookup.Provider r){
        ListTag list=new ListTag();for(var d:devices.values()){CompoundTag a=new CompoundTag();a.putUUID("Id",d.id);a.putUUID("Owner",d.owner);a.putString("Dimension",d.address.dimension());a.putLong("Pos",d.address.pos());a.putString("Kind",d.kind);a.putBoolean("Armed",d.armed);ListTag logs=new ListTag();d.log.forEach(l->logs.add(StringTag.valueOf(l)));a.put("Log",logs);list.add(a);}t.put("Devices",list);return t;
    }
}
