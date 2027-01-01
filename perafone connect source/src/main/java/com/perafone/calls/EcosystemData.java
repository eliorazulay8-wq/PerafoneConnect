package com.perafone.calls;

import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.*;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.saveddata.SavedData;
import java.util.*;

final class EcosystemData extends SavedData {
    final EcosystemRules data=new EcosystemRules();
    static EcosystemData get(ServerPlayer p){
        return p.server.overworld().getDataStorage().computeIfAbsent(new Factory<>(EcosystemData::new,EcosystemData::load),"perafone_ecosystem");
    }
    static EcosystemData load(CompoundTag t,HolderLookup.Provider r){
        var d=new EcosystemData();
        for(Tag e:t.getList("Profiles",Tag.TAG_COMPOUND)){
            if(!(e instanceof CompoundTag a)||!a.hasUUID("Owner")||d.data.profiles.size()>=EcosystemRules.MAX_ACCOUNTS)continue;
            var q=d.data.profile(a.getUUID("Owner"));q.company=a.getString("Company");q.note=a.getString("Note");q.earnings=Math.max(0,Math.min(1000000,a.getLong("Earnings")));q.plan=a.getString("Plan");
            if(a.contains("Dimension"))q.location=new EcosystemRules.Location(a.getString("Dimension"),a.getInt("X"),a.getInt("Y"),a.getInt("Z"));
        }
        for(Tag e:t.getList("Posts",Tag.TAG_COMPOUND)){
            if(e instanceof CompoundTag a&&d.data.posts.size()<EcosystemRules.MAX_POSTS)
                d.data.posts.addLast(new EcosystemRules.Post(a.getString("Author"),a.getString("Body")));
        }
        for(Tag e:t.getList("Offers",Tag.TAG_COMPOUND)){
            if(!(e instanceof CompoundTag a)||!a.hasUUID("Id")||!a.hasUUID("Seller")||d.data.offers.size()>=EcosystemRules.MAX_LISTINGS)continue;
            try{String item=a.getString("Item");int count=a.getInt("Count"),price=a.getInt("Price");EcosystemRules.validateOffer(item,count,price);
                UUID id=a.getUUID("Id");d.data.offers.put(id,new EcosystemRules.Offer(id,a.getUUID("Seller"),a.getString("Name"),item,count,price));
            }catch(IllegalArgumentException ignored){}
        }
        return d;
    }
    @Override public CompoundTag save(CompoundTag t,HolderLookup.Provider r){
        ListTag profiles=new ListTag(),posts=new ListTag(),offers=new ListTag();
        data.profiles.forEach((id,q)->{var a=new CompoundTag();a.putUUID("Owner",id);a.putString("Company",q.company);a.putString("Note",q.note);a.putLong("Earnings",q.earnings);a.putString("Plan",q.plan);
            if(q.location!=null){a.putString("Dimension",q.location.dimension());a.putInt("X",q.location.x());a.putInt("Y",q.location.y());a.putInt("Z",q.location.z());}profiles.add(a);});
        for(var p:data.posts){var a=new CompoundTag();a.putString("Author",p.author());a.putString("Body",p.body());posts.add(a);}
        for(var o:data.offers.values()){var a=new CompoundTag();a.putUUID("Id",o.id());a.putUUID("Seller",o.seller());a.putString("Name",o.sellerName());a.putString("Item",o.item());a.putInt("Count",o.count());a.putInt("Price",o.price());offers.add(a);}
        t.put("Profiles",profiles);t.put("Posts",posts);t.put("Offers",offers);return t;
    }
}
