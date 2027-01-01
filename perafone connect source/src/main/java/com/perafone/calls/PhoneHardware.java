package com.perafone.calls;

import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.server.level.ServerPlayer;
import java.util.UUID;
import java.util.function.Consumer;

public final class PhoneHardware {
    public static final String[] PARTS={"display","battery","mainboard","camera","speaker","charging_port","back_cover","memory","storage"};
    public static final String[] NAMES={"Display","Battery","Mainboard","Camera","Speaker","Charging port","Back cover","Memory","Storage"};
    private static final String KEY="NovaHardware";
    public static boolean isPhone(ItemStack s) {
        return !s.isEmpty() && (s.getItem() instanceof DeviceFormItem || ResourceLocation.fromNamespaceAndPath("cinebloco","perafone").equals(BuiltInRegistries.ITEM.getKey(s.getItem())));
    }
    public static ItemStack held(Player p) {
        if(isPhone(p.getMainHandItem())) return p.getMainHandItem();
        if(isPhone(p.getOffhandItem())) return p.getOffhandItem();
        return ItemStack.EMPTY;
    }
    public static ItemStack active(Player p) {
        ItemStack held=held(p);
        if(!held.isEmpty()) return held;
        if(p instanceof ServerPlayer sp){
            ItemStack placed=PhonePlacementManager.placedStack(sp);
            if(!placed.isEmpty()) return placed;
        }
        for(ItemStack s:p.getInventory().items) if(isPhone(s)) return s;
        return ItemStack.EMPTY;
    }
    private static CompoundTag read(ItemStack s) {
        return s.getOrDefault(DataComponents.CUSTOM_DATA,CustomData.EMPTY).copyTag().getCompound(KEY);
    }
    public static void mutate(ItemStack s, Consumer<CompoundTag> action) {
        if(!isPhone(s)) return;
        CustomData.update(DataComponents.CUSTOM_DATA,s,outer->{
            CompoundTag tag=outer.getCompound(KEY);
            action.accept(tag);
            outer.put(KEY,tag);
        });
    }
    public static UUID id(ItemStack s){CompoundTag t=read(s);return t.hasUUID("id")?t.getUUID("id"):null;}
    public static UUID ensureId(ItemStack s) {
        CompoundTag t=read(s);
        if(t.hasUUID("id")) return t.getUUID("id");
        UUID id=UUID.randomUUID();
        mutate(s,n->n.putUUID("id",id));
        return id;
    }
    public static boolean hasId(ItemStack s,UUID id) { CompoundTag t=read(s); return t.hasUUID("id")&&id.equals(t.getUUID("id")); }
    private static int value(ItemStack s,String key,int def) {
        CompoundTag t=read(s); return t.contains(key)?t.getInt(key):def;
    }
    public static boolean pinProtected(ItemStack s){return read(s).getBoolean("pinProtected");}
    public static boolean setupComplete(ItemStack s){return read(s).getBoolean("setupComplete");}
    public static int health(ItemStack s,String part) { return RepairRules.clamp(value(s,part,100)); }
    public static int ram(ItemStack s) { return Math.max(4,Math.min(24,value(s,"ramGb",s.getItem() instanceof DeviceFormItem f && !f.type.equals("watch")?8:4))); }
    public static int storage(ItemStack s) { return Math.max(64,Math.min(2048,value(s,"storageGb",s.getItem() instanceof DeviceFormItem f && !f.type.equals("watch")?128:64))); }
    public static int board(ItemStack s) { return Math.max(1,Math.min(3,value(s,"boardTier",1))); }
    public static int cpu(ItemStack s){return Math.min(board(s),Math.max(1,value(s,"cpuTier",board(s))));}
    public static int capacity(ItemStack s){return Math.max(3000,Math.min(10000,value(s,"capacity",s.getItem() instanceof DeviceFormItem f?switch(f.type){case "tablet"->8000;case "watch"->3000;default->5000;}:4000)));}
    public static int displayKind(ItemStack s){return Math.max(0,Math.min(2,value(s,"displayKind",0)));}
    public static int cameraTier(ItemStack s){return Math.max(1,Math.min(3,value(s,"cameraTier",1)));}
    public static int bodyColor(ItemStack s){int c=value(s,"bodyColor",-1);return c<0?-1:c&0xffffff;}
    public static void initialize(ItemStack s,AssemblyRules.Spec spec){
        mutate(s,t->{t.putUUID("id",UUID.randomUUID());t.putInt("cpuTier",spec.cpu());t.putInt("boardTier",spec.board());t.putInt("ramGb",spec.ram());t.putInt("storageGb",spec.storage());t.putInt("capacity",spec.capacity());t.putInt("displayKind",spec.display());t.putInt("cameraTier",spec.camera());t.putInt("bodyColor",spec.body());t.putBoolean("peraOS",true);});
    }
    public static int temperature(ItemStack s){return value(s,"temperature",24);}
    public static boolean environmentalWear(ItemStack s){return read(s).getBoolean("environmentalWear");}
    public static void setEnvironmentalWear(ItemStack s,boolean enabled){mutate(s,t->t.putBoolean("environmentalWear",enabled));}
    public static void simulateEnvironment(ItemStack s,boolean active,boolean charging,boolean wet,boolean wearNow){
        if(!isPhone(s))return;
        int old=temperature(s),next=EcosystemRules.temperature(old,active,charging,wet);
        if(next!=old)mutate(s,t->t.putInt("temperature",next));
        if(environmentalWear(s)&&wearNow){if(wet)wear(s,"charging_port",1);else if(next>=47)wear(s,"battery",1);}
    }
    public static int dirt(ItemStack s) { return RepairRules.clamp(value(s,"dirt",0)); }
    public static RepairRules.State state(ItemStack s) {
        try { return new RepairRules.State(value(s,"stage",0),value(s,"screws",15)); }
        catch(IllegalArgumentException ex) { return new RepairRules.State(0,15); }
    }
    public static void setState(ItemStack s,RepairRules.State state) { mutate(s,t->{t.putInt("stage",state.stage());t.putInt("screws",state.screws());}); }
    public static void wear(ItemStack s,String part,int amount) {
        int next=RepairRules.clamp(health(s,part)-Math.max(0,amount));
        mutate(s,t->t.putInt(part,next));
    }
    public static boolean replaceable(ItemStack s,String part) {
        return health(s,part)<100 || part.equals("memory")&&ram(s)<24 ||
            part.equals("storage")&&storage(s)<2048 || part.equals("mainboard")&&board(s)<3;
    }
    public static void replace(ItemStack s,String part) {
        int ram=ram(s),storage=storage(s),board=board(s);
        mutate(s,t->{
            t.putInt(part,100);
            if(part.equals("memory")) t.putInt("ramGb",RepairRules.nextRam(ram));
            if(part.equals("storage")) t.putInt("storageGb",RepairRules.nextStorage(storage));
            if(part.equals("mainboard")) t.putInt("boardTier",RepairRules.nextBoard(board));
            if(part.equals("battery")) t.putInt("chargeThroughput",0);
        });
    }
    public static void addDirt(ItemStack s,int amount) {
        int next=RepairRules.clamp(dirt(s)+amount);
        mutate(s,t->t.putInt("dirt",next));
    }
    public static void chargedPercent(ItemStack s) {
        if(!isPhone(s)) return;
        int total=value(s,"chargeThroughput",0)+1,health=health(s,"battery");
        mutate(s,t->{t.putInt("chargeThroughput",total%100); if(total>=100)t.putInt("battery",Math.max(1,health-1));});
    }
    public static boolean canOperate(ItemStack s) {
        return !isPhone(s) || (state(s).stage()==RepairRules.SEALED && health(s,"battery")>0 && health(s,"mainboard")>0 && health(s,"display")>0);
    }
    public static String snapshot(ItemStack s,int charge,String message) {
        var state=state(s);
        StringBuilder result=new StringBuilder(state.stage()+";"+state.screws()+";"+ram(s)+";"+storage(s)+";"+board(s)+";"+dirt(s)+";"+charge+";");
        for(String part:PARTS) result.append(health(s,part)).append(',');
        return result.append(';').append(PhoneCases.color(s)).append(';').append(PhoneCases.condition(s)).append(';').append(message.replace(';',':')).toString();
    }
    private PhoneHardware() {}
}
