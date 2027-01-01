package com.perafone.calls;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.*;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.saveddata.SavedData;
import java.util.*;

final class ConnectedData extends SavedData {
    final ConnectedRules docs=new ConnectedRules();
    final BusinessRules businesses=new BusinessRules();
    static ConnectedData get(ServerPlayer p){return p.server.overworld().getDataStorage().computeIfAbsent(new Factory<>(ConnectedData::new,ConnectedData::load),"perafone_connected");}
    static ConnectedData load(CompoundTag t,HolderLookup.Provider registries){
        var d=new ConnectedData();
        for(Tag it:t.getList("Accounts",Tag.TAG_COMPOUND)){
            if(!(it instanceof CompoundTag a)||!a.hasUUID("Id")||d.docs.accounts.size()>=10000)continue;
            UUID id=a.getUUID("Id");var account=d.docs.account(id);
            account.theme=Math.max(0,Math.min(5,a.getInt("Theme")));
            int number=a.getInt("Number");if(number>=7000000&&number<7010000&&d.docs.accounts.values().stream().noneMatch(q->q.number==number))account.number=number;
            if(a.hasUUID("Tracker"))account.trackedDevice=a.getUUID("Tracker");
            if(a.contains("TrackDimension"))account.lastLocation=new EcosystemRules.Location(a.getString("TrackDimension"),a.getInt("TrackX"),a.getInt("TrackY"),a.getInt("TrackZ"));account.shares=!a.contains("Shares")||a.getBoolean("Shares");
            for(Tag f:a.getList("Files",Tag.TAG_COMPOUND))if(f instanceof CompoundTag v){try{d.docs.save(id,v.getString("Name"),v.getString("Text"));}catch(IllegalArgumentException ignored){}}
            for(Tag f:a.getList("Inbox",Tag.TAG_COMPOUND))if(f instanceof CompoundTag v&&v.hasUUID("Id")&&v.hasUUID("Sender")&&account.inbox.size()<ConnectedRules.INBOX){
                try{var o=new ConnectedRules.Offer(v.getUUID("Id"),v.getUUID("Sender"),EcosystemRules.text(v.getString("Author"),32),ConnectedRules.filename(v.getString("Name")),ConnectedRules.content(v.getString("Text")));account.inbox.put(o.id(),o);}catch(IllegalArgumentException ignored){}
            }
        }
        for(Tag it:t.getList("Companies",Tag.TAG_COMPOUND)){
            if(!(it instanceof CompoundTag a)||!a.hasUUID("Owner"))continue;
            try{var c=d.businesses.register(a.getUUID("Owner"),a.getString("Name"));
                for(Tag member:a.getList("Staff",Tag.TAG_STRING))if(c.staff.size()<16)try{UUID id=UUID.fromString(member.getAsString());if(!id.equals(c.owner))c.staff.add(id);}catch(IllegalArgumentException ignored){}
                for(Tag member:a.getList("Invites",Tag.TAG_STRING))if(c.invites.size()<16)try{UUID id=UUID.fromString(member.getAsString());if(!id.equals(c.owner)&&!c.staff.contains(id))c.invites.add(id);}catch(IllegalArgumentException ignored){}
            }catch(IllegalArgumentException ignored){}
        }
        return d;
    }
    @Override public CompoundTag save(CompoundTag t,HolderLookup.Provider registries){
        ListTag accounts=new ListTag();
        docs.accounts.forEach((id,a)->{CompoundTag v=new CompoundTag();v.putUUID("Id",id);v.putInt("Theme",a.theme);v.putInt("Number",a.number);if(a.trackedDevice!=null)v.putUUID("Tracker",a.trackedDevice);if(a.lastLocation!=null){v.putString("TrackDimension",a.lastLocation.dimension());v.putInt("TrackX",a.lastLocation.x());v.putInt("TrackY",a.lastLocation.y());v.putInt("TrackZ",a.lastLocation.z());}v.putBoolean("Shares",a.shares);
            ListTag files=new ListTag(),inbox=new ListTag();
            a.files.forEach((name,text)->{CompoundTag f=new CompoundTag();f.putString("Name",name);f.putString("Text",text);files.add(f);});
            a.inbox.values().forEach(o->{CompoundTag f=new CompoundTag();f.putUUID("Id",o.id());f.putUUID("Sender",o.sender());f.putString("Author",o.senderName());f.putString("Name",o.filename());f.putString("Text",o.text());inbox.add(f);});
            v.put("Files",files);v.put("Inbox",inbox);accounts.add(v);
        });t.put("Accounts",accounts);
        ListTag companies=new ListTag();businesses.companies.values().forEach(c->{CompoundTag v=new CompoundTag();v.putUUID("Owner",c.owner);v.putString("Name",c.name);ListTag staff=new ListTag(),invites=new ListTag();c.staff.forEach(id->staff.add(StringTag.valueOf(id.toString())));c.invites.forEach(id->invites.add(StringTag.valueOf(id.toString())));v.put("Staff",staff);v.put("Invites",invites);companies.add(v);});t.put("Companies",companies);return t;
    }
}
