package com.perafone.calls;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.*;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.saveddata.SavedData;
import java.util.*;
final class StoreData extends SavedData {
    final Set<UUID> guidePlayers=new HashSet<>();
    final StoreRegistry registry=new StoreRegistry();
    StoreData(){registry.seed();}
    static StoreData get(ServerPlayer p){return p.server.overworld().getDataStorage().computeIfAbsent(new Factory<>(StoreData::new,StoreData::load),"perafone_store");}
    static StoreData load(CompoundTag t,HolderLookup.Provider r){
        StoreData d=new StoreData();
        for(Tag tag:t.getList("Apps",Tag.TAG_COMPOUND)){
            if(!(tag instanceof CompoundTag a)||!a.hasUUID("Id")||!a.hasUUID("Owner")||d.registry.apps.size()>=StoreRegistry.MAX_WORLD)continue;
            UUID id=a.getUUID("Id"),owner=a.getUUID("Owner");if(owner.equals(StoreRegistry.SYSTEM))continue;
            try{String code=a.getString("Code");PeraScript.parse(code);d.registry.apps.put(id,new StoreRegistry.Listing(id,owner,a.getString("Author"),code,a.getBoolean("Public")));}catch(IllegalArgumentException ignored){}
        }
        for(Tag tag:t.getList("Installed",Tag.TAG_COMPOUND)){if(!(tag instanceof CompoundTag a)||!a.hasUUID("Player"))continue;UUID player=a.getUUID("Player");for(Tag item:a.getList("Ids",Tag.TAG_STRING)){try{d.registry.install(player,UUID.fromString(item.getAsString()));}catch(IllegalArgumentException ignored){}}}
        for(Tag item:t.getList("CourseGuidePlayers",Tag.TAG_STRING)){try{d.guidePlayers.add(UUID.fromString(item.getAsString()));}catch(IllegalArgumentException ignored){}}
        return d;
    }
    @Override public CompoundTag save(CompoundTag t,HolderLookup.Provider r){
        ListTag apps=new ListTag();for(var l:registry.apps.values()){if(l.owner().equals(StoreRegistry.SYSTEM))continue;CompoundTag a=new CompoundTag();a.putUUID("Id",l.id());a.putUUID("Owner",l.owner());a.putString("Code",l.source());a.putString("Author",l.author());a.putBoolean("Public",l.published());apps.add(a);}t.put("Apps",apps);
        ListTag installs=new ListTag();registry.installed.forEach((player,set)->{CompoundTag a=new CompoundTag();a.putUUID("Player",player);ListTag ids=new ListTag();for(UUID id:set)ids.add(StringTag.valueOf(id.toString()));a.put("Ids",ids);installs.add(a);});t.put("Installed",installs);ListTag guides=new ListTag();for(UUID id:guidePlayers)guides.add(StringTag.valueOf(id.toString()));t.put("CourseGuidePlayers",guides);return t;
    }
}
