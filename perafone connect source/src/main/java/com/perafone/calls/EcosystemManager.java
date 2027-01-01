package com.perafone.calls;

import java.util.*;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.*;
import net.minecraft.world.phys.BlockHitResult;

final class EcosystemManager {
    private static final String LAST="perafone_eco_last";
    static boolean ready(ServerPlayer p){
        var s=PhoneHardware.held(p);
        return p.isAlive()&&!p.isSpectator()&&PhoneHardware.isPhone(s)&&s.getCount()==1&&PhoneHardware.canOperate(s)&&BatteryManager.battery(p)>0&&DeviceManager.allowed(p,s);
    }
    static void reply(ServerPlayer p,UUID token,String s){PerafoneCalls.sendRepairState(p,24,token,s.substring(0,Math.min(s.length(),16384)));}
    private static Item item(String id){return switch(id){case "iron"->Items.IRON_INGOT;case "gold"->Items.GOLD_INGOT;case "diamond"->Items.DIAMOND;case "redstone"->Items.REDSTONE;case "copper"->Items.COPPER_INGOT;default->throw new IllegalArgumentException("Unknown commodity");};}
    private static int count(ServerPlayer p,Item i){int n=0;var plain=new ItemStack(i);for(var s:p.getInventory().items)if(ItemStack.isSameItemSameComponents(s,plain))n+=s.getCount();return n;}
    private static void remove(ServerPlayer p,Item i,int n){var plain=new ItemStack(i);for(var s:p.getInventory().items){if(n<=0)break;if(ItemStack.isSameItemSameComponents(s,plain)){int k=Math.min(n,s.getCount());s.shrink(k);n-=k;}}p.getInventory().setChanged();}
    private static int emptySlot(ServerPlayer p){for(int i=0;i<p.getInventory().items.size();i++)if(p.getInventory().items.get(i).isEmpty())return i;throw new IllegalArgumentException("Free an inventory slot first");}
    private static void give(ServerPlayer p,int slot,Item i,int count){p.getInventory().setItem(slot,new ItemStack(i,count));p.getInventory().setChanged();}
    static void act(ServerPlayer p,UUID token,String cmd){
        if(!ready(p)){reply(p,token,"Hold one working, charged and unlocked phone.");return;}
        long now=p.server.overworld().getGameTime();
        var tag=p.getPersistentData();if(tag.contains(LAST)&&now>=tag.getLong(LAST)&&now-tag.getLong(LAST)<8){reply(p,token,"Please wait a moment.");return;}tag.putLong(LAST,now);
        var d=EcosystemData.get(p);var r=d.data;UUID who=p.getUUID();String name=p.getGameProfile().getName();
        try{
            var profile=r.profile(who);String[] a=cmd.split(":",2);String value=a.length==2?a[1]:"";
            switch(a[0]){
                case "social" -> {StringBuilder s=new StringBuilder("PeraSocial | Latest posts");int n=0;for(var post:r.posts){if(n++>=15)break;s.append("\n").append(post.author()).append(": ").append(post.body());}reply(p,token,s.toString());}
                case "post" -> {r.post(name,value);d.setDirty();reply(p,token,"Post published. Refresh to see the feed.");}
                case "drive" -> reply(p,token,"PeraDrive | Private world backup\n"+(profile.note.isEmpty()?"No note saved.":profile.note));
                case "backup" -> {r.note(who,value);d.setDirty();reply(p,token,"Private note synced to this world.");}
                case "company" -> {StringBuilder s=new StringBuilder("Your company: "+(profile.company.isEmpty()?"None":profile.company));int n=0;for(var e:r.profiles.entrySet()){if(e.getValue().company.isEmpty()||n++>=20)continue;s.append("\n").append(e.getValue().company);}reply(p,token,s.toString());}
                case "register" -> {r.company(who,value);d.setDirty();reply(p,token,"Company saved: "+profile.company);}
                case "market" -> {StringBuilder s=new StringBuilder("PeraMarket | Earned: "+profile.earnings+" emeralds");int n=0;for(var o:r.offers.values()){if(n++>=100)break;s.append("\n").append(o.id()).append(" ").append(o.count()).append(" ").append(o.item()).append(" / ").append(o.price()).append(" emeralds by ").append(o.sellerName());}reply(p,token,s.toString());}
                case "sell" -> {if(p.isCreative())throw new IllegalArgumentException("Trading requires survival or adventure mode");String[] f=value.trim().split(" +");if(f.length!=3)throw new IllegalArgumentException("Enter item quantity price");String id=f[0];int n=Integer.parseInt(f[1]),price=Integer.parseInt(f[2]);EcosystemRules.validateOffer(id,n,price);Item i=item(id);if(count(p,i)<n)throw new IllegalArgumentException("Not enough plain items");var o=r.list(who,name,id,n,price);remove(p,i,n);d.setDirty();reply(p,token,"Listed: "+o.count()+" "+o.item()+" for "+o.price()+" emeralds.");}
                case "buy" -> {if(p.isCreative())throw new IllegalArgumentException("Trading requires survival or adventure mode");UUID id=UUID.fromString(value);var o=r.checkPurchase(who,id);if(count(p,Items.EMERALD)<o.price())throw new IllegalArgumentException("Not enough emeralds");int slot=emptySlot(p);r.completePurchase(who,id);remove(p,Items.EMERALD,o.price());give(p,slot,item(o.item()),o.count());d.setDirty();reply(p,token,"Purchase completed.");}
                case "cancel" -> {UUID id=UUID.fromString(value);var o=r.require(id);if(!o.seller().equals(who))throw new IllegalArgumentException("Not your listing");int slot=emptySlot(p);r.cancel(who,id);give(p,slot,item(o.item()),o.count());d.setDirty();reply(p,token,"Listing removed. Items returned.");}
                case "claim" -> {if(profile.earnings==0)throw new IllegalArgumentException("No earnings");int slot=emptySlot(p),n=(int)Math.min(64,profile.earnings);profile.earnings-=n;give(p,slot,Items.EMERALD,n);d.setDirty();reply(p,token,"Claimed "+n+" emeralds.");}
                case "find" -> {var l=profile.location;reply(p,token,l==null?"No saved device waypoint. Use Record position.":"Last recorded position\n"+l.dimension()+"\n"+l.x()+", "+l.y()+", "+l.z());}
                case "record" -> {var pos=p.blockPosition();profile.location=new EcosystemRules.Location(p.level().dimension().location().toString(),pos.getX(),pos.getY(),pos.getZ());d.setDirty();reply(p,token,"Private device waypoint recorded.");}
                case "network" -> network(p,token);
                case "realism" -> hardware(p,token);
                case "wear" -> {var phone=PhoneHardware.held(p);PhoneHardware.setEnvironmentalWear(phone,!PhoneHardware.environmentalWear(phone));p.getInventory().setChanged();hardware(p,token);}
                case "light" -> toggleLight(p,token);
                default -> reply(p,token,"Unknown ecosystem request.");
            }
        }catch(IllegalArgumentException e){reply(p,token,e.getMessage()==null?"Invalid request":e.getMessage());}
    }
    private static void hardware(ServerPlayer p,UUID token){
        var s=PhoneHardware.held(p);
        reply(p,token,"Phone environment\nTemperature: "+PhoneHardware.temperature(s)+" C\nWater/heat damage: "+(PhoneHardware.environmentalWear(s)?"Enabled":"Disabled")+"\nOptional: water wears charging port; sustained heat wears battery.");
    }
    private static void network(ServerPlayer p,UUID token){
        var level=p.level();BlockPos origin=p.blockPosition();int nearest=99;String kind="None";
        for(int x=-12;x<=12;x++)for(int z=-12;z<=12;z++)for(int y=-6;y<=6;y++){
            int distance=(int)Math.ceil(Math.sqrt(x*x+y*y+z*z));if(distance>12||distance>=nearest)continue;BlockPos pos=origin.offset(x,y,z);if(!level.hasChunkAt(pos))continue;
            var state=level.getBlockState(pos);boolean tower=state.is(PerafoneContent.CELL_TOWER.get());
            if((tower||state.is(PerafoneContent.HOME_ROUTER.get()))&&PowerNetwork.isPowered(level,pos)){nearest=distance;kind=tower?"Cell tower":"Wi-Fi router";}
        }
        reply(p,token,"Network diagnostics\n"+kind+" | "+EcosystemRules.signal(nearest,12)+"/5 bars\nLocal coverage only; internet not guaranteed.\nSIM: "+p.getUUID().toString().substring(0,8)+"\nBattery: "+BatteryManager.battery(p)+"%");
    }
    private static void toggleLight(ServerPlayer p,UUID token){
        if(!p.hasPermissions(2))throw new IllegalArgumentException("Remote light control requires operator permission");
        if(!(p.pick(6.0D,0.0F,false) instanceof BlockHitResult hit))throw new IllegalArgumentException("Look at a nearby ceiling light");
        var pos=hit.getBlockPos();var state=p.level().getBlockState(pos);
        if(!state.is(PerafoneContent.CEILING_LIGHT.get()))throw new IllegalArgumentException("Look at a nearby ceiling light");
        boolean on=!state.getValue(CeilingLightBlock.LIT);if(on&&!PowerNetwork.isPowered(p.level(),pos))throw new IllegalArgumentException("Light has no power");
        p.level().setBlock(pos,state.setValue(CeilingLightBlock.LIT,on),3);reply(p,token,on?"Light on":"Light off");
    }
}
