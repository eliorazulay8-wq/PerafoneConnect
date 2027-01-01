package com.perafone.calls;
import java.util.*;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.*;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.saveddata.SavedData;
final class DeviceData extends SavedData {
    static final int MAX_MAIL=60;
    record Pin(String salt,String hash){boolean enabled(){return !hash.isEmpty();}}
    record Mail(UUID from,String name,String subject,String body,long time){}
    final Map<UUID,Pin> phones=new HashMap<>();
    final MailAccounts accounts=new MailAccounts();
    final Map<UUID,Deque<Mail>> boxes=new HashMap<>();
    static DeviceData get(ServerPlayer p){return p.server.overworld().getDataStorage().computeIfAbsent(new Factory<>(DeviceData::new,DeviceData::load),"perafone_devices");}
    Deque<Mail> inbox(UUID id){return boxes.computeIfAbsent(id,k->new ArrayDeque<>());}
    void deliver(UUID to,Mail mail){Deque<Mail> q=inbox(to);q.addFirst(mail);while(q.size()>MAX_MAIL)q.removeLast();setDirty();}
    static DeviceData load(CompoundTag t,HolderLookup.Provider r){
        DeviceData d=new DeviceData();
        for(Tag item:t.getList("EmailAccounts",Tag.TAG_COMPOUND)){if(item instanceof CompoundTag a&&a.hasUUID("Id"))d.accounts.register(a.getUUID("Id"),a.getString("Alias"));}
        for(Tag item:t.getList("Phones",Tag.TAG_COMPOUND)){if(item instanceof CompoundTag a&&a.hasUUID("Id"))d.phones.put(a.getUUID("Id"),new Pin(a.getString("Salt"),a.getString("Hash")));}
        for(Tag item:t.getList("Boxes",Tag.TAG_COMPOUND)){if(!(item instanceof CompoundTag a)||!a.hasUUID("Id"))continue;var q=d.inbox(a.getUUID("Id"));for(Tag m:a.getList("Mail",Tag.TAG_COMPOUND)){if(m instanceof CompoundTag b&&b.hasUUID("From")&&q.size()<MAX_MAIL)q.addLast(new Mail(b.getUUID("From"),b.getString("Name"),b.getString("Subject"),b.getString("Body"),b.getLong("Time")));}}
        return d;
    }
    @Override public CompoundTag save(CompoundTag t,HolderLookup.Provider r){
        ListTag accountsList=new ListTag();accounts.snapshot().forEach((id,alias)->{CompoundTag a=new CompoundTag();a.putUUID("Id",id);a.putString("Alias",alias);accountsList.add(a);});t.put("EmailAccounts",accountsList);
        ListTag pins=new ListTag();phones.forEach((id,p)->{CompoundTag a=new CompoundTag();a.putUUID("Id",id);a.putString("Salt",p.salt());a.putString("Hash",p.hash());pins.add(a);});t.put("Phones",pins);
        ListTag all=new ListTag();boxes.forEach((id,q)->{CompoundTag a=new CompoundTag();a.putUUID("Id",id);ListTag list=new ListTag();for(Mail m:q){CompoundTag b=new CompoundTag();b.putUUID("From",m.from());b.putString("Name",m.name());b.putString("Subject",m.subject());b.putString("Body",m.body());b.putLong("Time",m.time());list.add(b);}a.put("Mail",list);all.add(a);});t.put("Boxes",all);return t;
    }
}
