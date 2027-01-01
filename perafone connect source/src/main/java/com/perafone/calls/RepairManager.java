package com.perafone.calls;

import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.event.entity.player.ItemTooltipEvent;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.entity.living.LivingFallEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import java.util.*;

public final class RepairManager {
    private record Session(UUID token, UUID phone, BlockPos bench, String dimension, long expires) {}
    private static final Map<UUID,Session> SESSIONS=new HashMap<>();
    @SubscribeEvent public void bench(PlayerInteractEvent.RightClickBlock event) {
        Player player=event.getEntity();
        if(event.getHand()!=InteractionHand.MAIN_HAND || !PhoneHardware.isPhone(player.getMainHandItem())
            || !event.getLevel().getBlockState(event.getPos()).is(RepairContent.BENCH.get())) return;
        event.setCanceled(true);
        event.setCancellationResult(InteractionResult.SUCCESS);
        if(!(player instanceof ServerPlayer p) || p.isSpectator()) return;
        ItemStack phone=p.getMainHandItem();
        if(phone.getCount()!=1){p.displayClientMessage(Component.literal("Hold exactly one phone."),true);return;}
        UUID phoneId=PhoneHardware.ensureId(phone);
        Session session=new Session(UUID.randomUUID(),phoneId,event.getPos().immutable(),p.level().dimension().location().toString(),p.level().getGameTime()+12000);
        SESSIONS.put(p.getUUID(),session);
        p.getPersistentData().putBoolean(BatteryManager.APP_OPEN,false);
        p.getPersistentData().putBoolean(BatteryManager.CHARGING,false);
        PerafoneCalls.syncBattery(p);
        publish(p,session,phone,10,PhoneCases.color(phone)>=0?"Remove case before opening the phone.":"Select a repair step.");
    }
    @SubscribeEvent public void logout(PlayerEvent.PlayerLoggedOutEvent e){ SESSIONS.remove(e.getEntity().getUUID()); }
    private static boolean valid(ServerPlayer p,Session s,UUID token){
        return s!=null && s.token.equals(token) && !p.isSpectator() && p.isAlive() &&
            s.dimension.equals(p.level().dimension().location().toString()) && p.level().getGameTime()<=s.expires &&
            p.distanceToSqr(s.bench.getX()+.5,s.bench.getY()+.5,s.bench.getZ()+.5)<=36 &&
            p.level().hasChunkAt(s.bench) && p.level().getBlockState(s.bench).is(RepairContent.BENCH.get()) &&
            PhoneHardware.isPhone(p.getMainHandItem()) && p.getMainHandItem().getCount()==1 && PhoneHardware.hasId(p.getMainHandItem(),s.phone);
    }
    private static void publish(ServerPlayer p,Session s,ItemStack phone,int type,String msg){
        PerafoneCalls.sendRepairState(p,type,s.token,PhoneHardware.snapshot(phone,BatteryManager.battery(p),msg));
    }
    private static ItemStack find(Player p,Item item){
        for(ItemStack s:p.getInventory().items) if(s.is(item))return s;
        for(ItemStack s:p.getInventory().offhand) if(s.is(item))return s;
        return ItemStack.EMPTY;
    }
    private static boolean tool(Player p,String id){
        return id.isEmpty() || p.getAbilities().instabuild || (RepairContent.TOOLS.containsKey(id) && !find(p,RepairContent.TOOLS.get(id).get()).isEmpty());
    }
    static void act(ServerPlayer p,UUID token,String command) {
        Session s=SESSIONS.get(p.getUUID());
        if(!valid(p,s,token)) { if(s!=null&&s.token.equals(token))SESSIONS.remove(p.getUUID()); return; }
        if(command.equals("exit")){ SESSIONS.remove(p.getUUID());return; }
        ItemStack phone=p.getMainHandItem();
        var state=PhoneHardware.state(phone);
        String status;
        var step=RepairRules.next(state,command);
        if(command.equals("case:remove")){
            if(state.stage()!=RepairRules.SEALED)status="Seal the phone before removing a case.";
            else if(PhoneCases.color(phone)<0)status="No case fitted.";
            else {
                ItemStack removed=PhoneCases.remove(phone);
                if(!removed.isEmpty()&&!p.getInventory().add(removed))p.drop(removed,false);
                status="Case removed. Color and condition preserved.";
            }
        } else if(command.startsWith("case:apply:")){
            int rgb=CaseRules.parse(command.substring("case:apply:".length()));
            if(rgb<0)status="Enter six hexadecimal digits.";
            else if(state.stage()!=RepairRules.SEALED)status="Reassemble the phone before fitting a case.";
            else if(PhoneCases.color(phone)>=0){
                PhoneCases.set(phone,rgb,PhoneCases.condition(phone));
                status="Recolored case #"+CaseRules.hex(rgb)+".";
            }else {
                ItemStack blank=find(p,RepairContent.CASE_ITEM.get());
                if(blank.isEmpty()&&!p.getAbilities().instabuild)status="Craft a phone case first.";
                else {
                    int condition=blank.isEmpty()?100:PhoneCases.condition(blank);
                    PhoneCases.set(phone,rgb,condition);
                    if(!blank.isEmpty()&&!p.getAbilities().instabuild)blank.shrink(1);
                    status="Fitted case #"+CaseRules.hex(rgb)+".";
                }
            }
        } else if(command.equals("heat")&&PhoneCases.color(phone)>=0){
            status="Remove the case before disassembly.";
        } else if(step!=null){
            if(!tool(p,step.tool())) status="Need "+step.tool().replace('_',' ')+".";
            else {PhoneHardware.setState(phone,step.next());status=step.message();}
        } else if(command.startsWith("part:")) {
            String part=command.substring(5);
            if(!RepairContent.PARTS.containsKey(part)) status="Unknown component.";
            else if(!RepairRules.canReplace(state)) status="Disconnect battery first.";
            else if(!tool(p,"tweezers")) status="Need tweezers.";
            else if(!PhoneHardware.replaceable(phone,part)) status="Already in perfect condition.";
            else {
                ItemStack replacement=find(p,RepairContent.PARTS.get(part).get());
                if(replacement.isEmpty()&&!p.getAbilities().instabuild)status="Missing replacement "+part.replace('_',' ')+".";
                else {
                    if(!p.getAbilities().instabuild) replacement.shrink(1);
                    PhoneHardware.replace(phone,part);
                    if(part.equals("battery")){
                        p.getPersistentData().putInt(BatteryManager.BATTERY,50);
                        PerafoneCalls.syncBattery(p);
                    }
                    status="Installed "+part.replace('_',' ')+".";
                }
            }
        } else if(command.equals("clean")) {
            String needed=state.stage()==RepairRules.ISOLATED?"cleaning_brush":"cleaning_cloth";
            if(state.stage()!=RepairRules.SEALED && state.stage()!=RepairRules.ISOLATED)status="Seal phone or disconnect battery.";
            else if(!tool(p,needed))status="Need "+needed.replace('_',' ')+".";
            else {PhoneHardware.addDirt(phone,-100);status="Phone cleaned.";}
        } else status="Complete the previous repair steps first.";
        p.getInventory().setChanged();
        publish(p,s,phone,11,status);
    }
    @SubscribeEvent public void tooltip(ItemTooltipEvent e){
        ItemStack s=e.getItemStack();
        if(PhoneCases.isCase(s)){
            e.getToolTip().add(Component.literal("Color #"+CaseRules.hex(PhoneCases.color(s))+" | Condition "+PhoneCases.condition(s)+"%"));
            e.getToolTip().add(Component.literal("Use a Perafone repair bench to fit and recolor."));
            return;
        }
        if(!PhoneHardware.isPhone(s))return;
        if(PhoneCases.color(s)>=0)e.getToolTip().add(Component.literal("Case #"+CaseRules.hex(PhoneCases.color(s))+" | Condition "+PhoneCases.condition(s)+"%"));
        e.getToolTip().add(Component.literal("Hardware: "+PhoneHardware.ram(s)+" GB RAM / "+PhoneHardware.storage(s)+" GB storage"));
        e.getToolTip().add(Component.literal( "CPU tier "+PhoneHardware.cpu(s)+" | Board "+PhoneHardware.board(s)+" | Battery health "+PhoneHardware.health(s,"battery")+"%"));
        e.getToolTip().add(Component.literal(PhoneHardware.capacity(s)+" mAh | "+AssemblyRules.DISPLAY_NAMES[PhoneHardware.displayKind(s)]+" | Camera tier "+PhoneHardware.cameraTier(s)));
        if(PhoneHardware.bodyColor(s)>=0)e.getToolTip().add(Component.literal("Body #"+CaseRules.hex(PhoneHardware.bodyColor(s))));
        e.getToolTip().add(Component.literal("Display "+PhoneHardware.health(s,"display")+"% | Dirt "+PhoneHardware.dirt(s)+"%"));
        if(PhoneHardware.state(s).stage()!=RepairRules.SEALED)e.getToolTip().add(Component.literal("Disassembled — reassemble at repair bench"));
    }
    @SubscribeEvent public void fall(LivingFallEvent event){
        if(!(event.getEntity() instanceof ServerPlayer p) || p.isCreative() || p.isSpectator() || event.getDistance()<4)return;
        ItemStack phone=PhoneHardware.held(p);
        if(!PhoneHardware.isPhone(phone)||phone.getCount()!=1)return;
        int impact=Math.min(45,Math.max(5,(int)(event.getDistance()*2)));
        var padding=PhoneCases.protect(phone,impact);
        impact=padding.remaining();
        PhoneHardware.wear(phone,"display",impact);
        PhoneHardware.wear(phone,"back_cover",impact/2);
        String[] vulnerable={"mainboard","camera","speaker","charging_port","memory","storage"};
        PhoneHardware.wear(phone,vulnerable[p.getRandom().nextInt(vulnerable.length)],impact/3);
        p.getInventory().setChanged();
        p.displayClientMessage(Component.literal(padding.absorbed()>0?"Case absorbed "+padding.absorbed()+" impact; remaining damage "+impact+".":"Your Perafone was damaged in the fall."),true);
    }
    @SubscribeEvent public void tick(PlayerTickEvent.Post e){
        if(!(e.getEntity() instanceof ServerPlayer p)||p.tickCount%1200!=0)return;
        ItemStack s=PhoneHardware.held(p);
        if(PhoneHardware.isPhone(s)&&s.getCount()==1){
            PhoneHardware.addDirt(s,1);p.getInventory().setChanged();
        }
    }
}
