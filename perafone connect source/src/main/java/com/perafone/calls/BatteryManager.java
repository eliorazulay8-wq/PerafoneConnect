package com.perafone.calls;

import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.neoforged.bus.api.SubscribeEvent;
import net.minecraft.core.registries.BuiltInRegistries;

public final class BatteryManager {
    public static final String BATTERY="perafone_calls_battery";
    public static final String CHARGING="perafone_calls_charging";
    public static final String CHARGER_POS="perafone_calls_charger_pos";
    public static final String APP_OPEN="perafone_calls_app_open";
    private static final String CHARGE_TICKS="perafone_calls_charge_ticks";
    private static final String DRAIN_TICKS="perafone_calls_drain_ticks";

    public static int battery(Player p){return p.getPersistentData().contains(BATTERY)?p.getPersistentData().getInt(BATTERY):100;}
    public static boolean charging(Player p){return p.getPersistentData().getBoolean(CHARGING);}
    public static boolean appOpen(Player p){return p.getPersistentData().getBoolean(APP_OPEN);}
    private static Item perafone(){
        Item item=BuiltInRegistries.ITEM.get(ResourceLocation.fromNamespaceAndPath("cinebloco","perafone"));
        return item==null?Items.AIR:item;
    }
    static boolean hasPhone(Player p){
        if(PhonePlacementManager.hasPlacedPhone(p))return true;
        for(ItemStack s:p.getInventory().items)if(PhoneHardware.isPhone(s))return true;
        for(ItemStack s:p.getInventory().offhand)if(PhoneHardware.isPhone(s))return true;
        return false;
    }

    public static boolean hasActiveChargeAt(net.minecraft.world.level.Level level, BlockPos chargerPos) {
        if (!(level instanceof ServerLevel serverLevel)) return false;
        for (ServerPlayer player : serverLevel.getServer().getPlayerList().getPlayers()) {
            if (player.serverLevel() != serverLevel || !charging(player) || battery(player) >= 100
                    || player.getPersistentData().getLong(CHARGER_POS) != chargerPos.asLong() || !hasPhone(player)) continue;
            return true;
        }
        return false;
    }
    private static boolean holdingPhone(Player p){
        return PhoneHardware.isPhone(p.getMainHandItem())||PhoneHardware.isPhone(p.getOffhandItem());
    }
    public static void setAppOpen(ServerPlayer player,boolean open){
        if(open&&battery(player)<=0){
            player.displayClientMessage(Component.literal("[Perafone] Battery empty. Use a charger first."),true);
            PerafoneCalls.syncBattery(player);return;
        }
        player.getPersistentData().putBoolean(APP_OPEN,open);
    }

    @SubscribeEvent public void onLogin(PlayerEvent.PlayerLoggedInEvent event){
        if(event.getEntity() instanceof ServerPlayer p){
            if(!p.getPersistentData().contains(BATTERY))p.getPersistentData().putInt(BATTERY,100);
            PerafoneCalls.syncBattery(p);
        }
    }

    @SubscribeEvent public void onChargerClick(PlayerInteractEvent.RightClickBlock event){
        if(!PerafoneContent.chargingBlock(event.getLevel().getBlockState(event.getPos()))||!hasPhone(event.getEntity()))return;
        event.setCanceled(true);event.setCancellationResult(InteractionResult.SUCCESS);
        if(event.getLevel().isClientSide||!(event.getEntity() instanceof ServerPlayer player))return;
        if (!PowerNetwork.isPowered(event.getLevel(), event.getPos())) {
            player.displayClientMessage(Component.literal("[Perafone] Charger has no power. Connect it to a running generator."),true);
            return;
        }
        ItemStack active=PhoneHardware.active(player);
        if(PhoneHardware.isPhone(active) && (PhoneHardware.health(active,"charging_port")==0 || !PhoneHardware.canOperate(active))){
            player.displayClientMessage(Component.literal("Repair and reassemble the phone before charging."),true);return;
        }
        int level=battery(player);
        if(level>=100){
            player.displayClientMessage(Component.literal("[Perafone] Battery is already full."),true);
            if(charging(player))player.getPersistentData().putBoolean(CHARGING,false);
        }else if(charging(player)){
            player.getPersistentData().putBoolean(CHARGING,false);
            player.displayClientMessage(Component.literal("[Perafone] Charger unplugged."),true);
        }else{
            player.getPersistentData().putBoolean(CHARGING,true);
            player.getPersistentData().putLong(CHARGER_POS,event.getPos().asLong());
            player.getPersistentData().putInt(CHARGE_TICKS,0);
            player.displayClientMessage(Component.literal("[Perafone] Charging started. Right-click the charger to unplug."),true);
        }
        PerafoneCalls.syncBattery(player);
    }

    @SubscribeEvent public void onPlayerTick(net.neoforged.neoforge.event.tick.PlayerTickEvent.Post event){
        if(!(event.getEntity() instanceof ServerPlayer player))return;
        if(!player.getPersistentData().contains(BATTERY))player.getPersistentData().putInt(BATTERY,100);
        boolean hasPhone=hasPhone(player);
        if(!hasPhone){
            if(charging(player)||appOpen(player)){
                player.getPersistentData().putBoolean(CHARGING,false);
                player.getPersistentData().putBoolean(APP_OPEN,false);
                PerafoneCalls.syncBattery(player);
            }
            return;
        }
        ItemStack active=PhoneHardware.active(player);
        if(player.tickCount%20==0&&PhoneHardware.isPhone(PhoneHardware.held(player))){
            PhoneHardware.simulateEnvironment(active,appOpen(player),charging(player),player.isInWater(),player.tickCount%200==0);
            player.getInventory().setChanged();
        }
        if(PhoneHardware.isPhone(active) && !PhoneHardware.canOperate(active)){
            if(charging(player)||appOpen(player)){
                player.getPersistentData().putBoolean(CHARGING,false);
                player.getPersistentData().putBoolean(APP_OPEN,false);
                PerafoneCalls.endForBattery(player);PerafoneCalls.syncBattery(player);
            }
            return;
        }
        int level=battery(player);
        boolean isCharging=charging(player);
        // Wireless pad: stand on it while holding the device. No cable to the phone.
        if(!isCharging&&level<100&&holdingPhone(player)&&player.tickCount%20==0){
            BlockPos pad=player.blockPosition();
            if(!player.level().getBlockState(pad).is(PerafoneContent.WIRELESS_PAD.get()))pad=pad.below();
            if(player.level().hasChunkAt(pad)&&player.level().getBlockState(pad).is(PerafoneContent.WIRELESS_PAD.get())&&PowerNetwork.isPowered(player.level(),pad)&&PhoneHardware.health(active,"charging_port")>0){
                player.getPersistentData().putBoolean(CHARGING,true);
                player.getPersistentData().putLong(CHARGER_POS,pad.asLong());
                player.getPersistentData().putInt(CHARGE_TICKS,0);
                isCharging=true;PerafoneCalls.syncBattery(player);
            }
        }
        if(isCharging){
            BlockPos pos=BlockPos.of(player.getPersistentData().getLong(CHARGER_POS));
            boolean chargerNearby=player.level().hasChunkAt(pos)&&(PhonePlacementManager.hasPlacedPhone(player)
                    ||player.distanceToSqr(pos.getX()+0.5,pos.getY()+0.5,pos.getZ()+0.5)<=(player.level().getBlockState(pos).is(PerafoneContent.WIRELESS_PAD.get())?2.25:16.0))
                    &&player.level().hasChunkAt(pos)
                    &&PerafoneContent.chargingBlock(player.level().getBlockState(pos))
                    &&PowerNetwork.isPowered(player.level(),pos);
            if(!chargerNearby || (PhoneHardware.isPhone(active)&&PhoneHardware.health(active,"charging_port")==0)){
                player.getPersistentData().putBoolean(CHARGING,false);
                player.displayClientMessage(Component.literal("[Perafone] Charging stopped: move closer or restore power."),true);
                PerafoneCalls.syncBattery(player);
                isCharging=false;
            }else if(level<100){
                int ticks=player.getPersistentData().getInt(CHARGE_TICKS)+1;
                if(ticks>=20){
                    ticks=0;level=Math.min(100,level+1);player.getPersistentData().putInt(BATTERY,level);
                    PhoneHardware.chargedPercent(active);
                    player.getInventory().setChanged();
                    PhonePlacementManager.markPlacedChanged(player);
                    if(level>=100){player.getPersistentData().putBoolean(CHARGING,false);player.displayClientMessage(Component.literal("[Perafone] Battery full."),true);}
                    PerafoneCalls.syncBattery(player);
                }
                player.getPersistentData().putInt(CHARGE_TICKS,ticks);
                return;
            }else{
                player.getPersistentData().putBoolean(CHARGING,false);
                PerafoneCalls.syncBattery(player);
                return;
            }
        }
        if(level<=0){
            if(appOpen(player)){
                player.getPersistentData().putBoolean(APP_OPEN,false);
                PerafoneCalls.endForBattery(player);
            }
            return;
        }
        int ticks=player.getPersistentData().getInt(DRAIN_TICKS)+1;
        int interval=RepairRules.drainInterval(AssemblyRules.batteryInterval(appOpen(player)?400:2400,PhoneHardware.capacity(active),PhoneHardware.cpu(active),PhoneHardware.displayKind(active)),PhoneHardware.health(active,"battery"));
        if(ticks>=interval){
            ticks=0;level=Math.max(0,level-1);player.getPersistentData().putInt(BATTERY,level);
            PerafoneCalls.syncBattery(player);
            if(level==0&&appOpen(player)){
                player.getPersistentData().putBoolean(APP_OPEN,false);
                PerafoneCalls.endForBattery(player);
            }
        }
        player.getPersistentData().putInt(DRAIN_TICKS,ticks);
    }
}
