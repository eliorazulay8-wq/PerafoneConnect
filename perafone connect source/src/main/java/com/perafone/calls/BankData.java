package com.perafone.calls;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.*;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.server.level.ServerPlayer;

/** Persistent account ledger in the overworld save, shared across dimensions and respawns. */
final class BankData extends SavedData {
    final BankLedger ledger=new BankLedger();
    static BankData get(ServerPlayer p){
        return p.server.overworld().getDataStorage().computeIfAbsent(new Factory<>(BankData::new,BankData::load),"perafone_bank");
    }
    static BankData load(CompoundTag tag,HolderLookup.Provider registries){
        BankData d=new BankData();
        for(Tag entry:tag.getList("Accounts",Tag.TAG_COMPOUND)){
            if(!(entry instanceof CompoundTag a)||!a.hasUUID("Id"))continue;
            var acct=d.ledger.account(a.getUUID("Id"));
            acct.balance=Math.max(0,Math.min(BankLedger.LIMIT,a.getLong("Balance")));
            for(Tag h:a.getList("History",Tag.TAG_STRING))if(acct.history.size()<BankLedger.MAX_HISTORY)acct.history.addLast(h.getAsString());
        }
        return d;
    }
    @Override public CompoundTag save(CompoundTag tag,HolderLookup.Provider registries){
        ListTag all=new ListTag();
        ledger.accounts.forEach((id,acct)->{
            CompoundTag a=new CompoundTag();a.putUUID("Id",id);a.putLong("Balance",acct.balance);
            ListTag hs=new ListTag();for(String h:acct.history)hs.add(StringTag.valueOf(h));a.put("History",hs);all.add(a);
        });tag.put("Accounts",all);return tag;
    }
}
