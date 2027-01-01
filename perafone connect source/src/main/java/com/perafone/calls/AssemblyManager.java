package com.perafone.calls;
import java.util.*;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.*;
import net.minecraft.world.phys.Vec3;
import net.minecraft.network.chat.Component;

final class AssemblyManager {
    private static final Map<UUID,Session> sessions=new HashMap<>();
    private static final String[] TOOLS={"precision_driver","tweezers","spudger","opening_kit"};
    private static final class Session {
        final UUID token=UUID.randomUUID();final BlockPos pos;final net.minecraft.resources.ResourceKey<net.minecraft.world.level.Level> dimension;
        final long expires;int stage=0;AssemblyRules.Spec spec=AssemblyRules.defaults();
        Session(ServerPlayer p,BlockPos pos){this.pos=pos.immutable();dimension=p.level().dimension();expires=p.level().getGameTime()+12000;}
    }
    static void open(ServerPlayer p,BlockPos pos){if(p.isSpectator())return;Session s=new Session(p,pos);sessions.put(p.getUUID(),s);publish(p,s,15,"Choose components and colors.");}
    static void logout(ServerPlayer p){sessions.remove(p.getUUID());}
    private static void publish(ServerPlayer p,Session s,int type,String msg){PerafoneCalls.sendRepairState(p,type,s.token,s.stage+";"+s.spec.encode()+";"+msg.replace(';',':'));}
    private static Item item(String id){return switch(id){case "processor"->AssemblyContent.CPU.get();case "os_module"->AssemblyContent.OS.get();case "phone_case"->RepairContent.CASE_ITEM.get();default->RepairContent.PARTS.get(id).get();};}
    private static int count(ServerPlayer p,Item item){int n=0;for(ItemStack s:p.getInventory().items)if(s.is(item))n+=s.getCount();return n;}
    private static String missing(ServerPlayer p,Map<String,Integer> cost){if(p.isCreative())return null;for(var e:cost.entrySet()){int n=count(p,item(e.getKey()));if(n<e.getValue())return "Missing "+(e.getValue()-n)+" "+AssemblyRules.label(e.getKey());}return null;}
    private static void consume(ServerPlayer p,Item item,int n){for(ItemStack stack:p.getInventory().items){if(n<=0)break;if(stack.is(item)){int amount=Math.min(n,stack.getCount());stack.shrink(amount);n-=amount;}}}
    static void act(ServerPlayer p,UUID token,String action){
        Session s=sessions.get(p.getUUID());if(s==null||!s.token.equals(token))return;
        if(action.equals("close")){logout(p);return;}
        if(!p.isAlive()||p.isSpectator()||!p.level().dimension().equals(s.dimension)||p.level().getGameTime()>s.expires||p.distanceToSqr(Vec3.atCenterOf(s.pos))>36||!p.level().getBlockState(s.pos).is(AssemblyContent.STATION.get())){
            logout(p);publish(p,s,16,"Session ended. Reopen the assembly station.");return;}
        if(action.startsWith("start:")&&s.stage==0){try{s.spec=AssemblyRules.Spec.decode(action.substring(6));}catch(IllegalArgumentException ex){publish(p,s,16,"Invalid specifications or CPU/board combination.");return;}s.stage=1;publish(p,s,16,"Fit the first components.");return;}
        if(action.equals("next")&&s.stage>=1&&s.stage<=5){String m=missing(p,AssemblyRules.costs(s.spec,s.stage));if(m!=null){publish(p,s,16,m);return;}s.stage++;publish(p,s,16,"Step checked. Parts consumed only when completed.");return;}
        if(action.equals("build")&&s.stage==6){
            if(!p.isCreative())for(String t:TOOLS)if(count(p,RepairContent.TOOLS.get(t).get())==0){publish(p,s,16,"Required tool: "+AssemblyRules.label(t));return;}
            var cost=AssemblyRules.costs(s.spec,0);String m=missing(p,cost);if(m!=null){publish(p,s,16,m);return;}
            Item phone=BuiltInRegistries.ITEM.get(ResourceLocation.fromNamespaceAndPath("cinebloco","perafone"));
            if(phone==Items.AIR){publish(p,s,16,"CineBloco Perafone item unavailable.");return;}
            ItemStack output=new ItemStack(phone);PhoneHardware.initialize(output,s.spec);
            if(s.spec.phoneCase()>=0){int condition=100;if(!p.isCreative())for(ItemStack stack:p.getInventory().items){if(stack.is(RepairContent.CASE_ITEM.get())){condition=PhoneCases.condition(stack);break;}}PhoneCases.set(output,s.spec.phoneCase(),condition);}
            if(!p.isCreative())cost.forEach((id,n)->consume(p,item(id),n));
            logout(p);s.stage=7;if(!p.getInventory().add(output)&&!output.isEmpty())p.drop(output,false);
            p.getInventory().setChanged();publish(p,s,16,"PeraOS installed. Your new Perafone is ready!");
            p.displayClientMessage(Component.literal("New Perafone assembled!"),true);
        }
    }
}
