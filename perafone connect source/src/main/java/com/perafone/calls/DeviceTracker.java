package com.perafone.calls;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import java.util.UUID;

/** Owner-controlled last-known position. Never follows another player's inventory. */
final class DeviceTracker {
    @SubscribeEvent public void tick(PlayerTickEvent.Post event){
        if(!(event.getEntity() instanceof ServerPlayer p)||p.tickCount%100!=0)return;
        var data=ConnectedData.get(p);var a=data.docs.accounts.get(p.getUUID());
        if(a==null||a.trackedDevice==null)return;
        UUID id=a.trackedDevice;net.minecraft.core.BlockPos pos=null;
        for(ItemStack s:p.getInventory().items)if(PhoneHardware.isPhone(s)&&id.equals(PhoneHardware.id(s))){pos=p.blockPosition();break;}
        if(pos==null)for(ItemStack s:p.getInventory().offhand)if(PhoneHardware.isPhone(s)&&id.equals(PhoneHardware.id(s))){pos=p.blockPosition();break;}
        if(pos==null)for(ItemEntity entity:p.level().getEntitiesOfClass(ItemEntity.class,p.getBoundingBox().inflate(24),e->PhoneHardware.isPhone(e.getItem())&&id.equals(PhoneHardware.id(e.getItem())))){pos=entity.blockPosition();break;}
        if(pos!=null){var now=new EcosystemRules.Location(p.level().dimension().location().toString(),pos.getX(),pos.getY(),pos.getZ());if(!now.equals(a.lastLocation)){a.lastLocation=now;data.setDirty();}}
    }
}
