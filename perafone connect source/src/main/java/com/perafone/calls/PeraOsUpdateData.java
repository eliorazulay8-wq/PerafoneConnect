package com.perafone.calls;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.level.saveddata.SavedData;

/** One release channel per save/server; installed snapshots travel with each individual phone. */
final class PeraOsUpdateData extends SavedData {
    private static final String KEY="PeraOSRelease";
    PeraOsRelease latest=PeraOsRelease.BASE;
    static PeraOsUpdateData get(ServerPlayer p){return p.server.overworld().getDataStorage().computeIfAbsent(new Factory<>(PeraOsUpdateData::new,PeraOsUpdateData::load),"perafone_os_updates");}
    static PeraOsUpdateData load(CompoundTag t,HolderLookup.Provider r){var data=new PeraOsUpdateData();data.latest=decode(t.getString(KEY));return data;}
    @Override public CompoundTag save(CompoundTag t,HolderLookup.Provider r){t.putString(KEY,latest.payload().toString());return t;}
    void publish(PeraOsRelease release){latest=release;setDirty();}
    static PeraOsRelease decode(String s){if(s.isEmpty()||s.length()>32767)return PeraOsRelease.BASE;try{return PeraOsRelease.read(s);}catch(RuntimeException e){return PeraOsRelease.BASE;}}
    static PeraOsRelease installed(ItemStack stack){return decode(stack.getOrDefault(DataComponents.CUSTOM_DATA,CustomData.EMPTY).copyTag().getCompound("NovaHardware").getString(KEY));}
    static String version(ItemStack stack){return installed(stack).version();}
    static void install(ItemStack stack,PeraOsRelease release){PhoneHardware.mutate(stack,t->t.putString(KEY,release.payload().toString()));}
}
