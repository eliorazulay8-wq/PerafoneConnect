package com.perafone.calls;

import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

final class DeviceFormItem extends Item {
    final String type;
    DeviceFormItem(String type){super(new Properties().stacksTo(1));this.type=type;}
    @Override public InteractionResultHolder<ItemStack> use(Level level,Player player,InteractionHand hand){
        if(hand==InteractionHand.OFF_HAND&&PhoneHardware.isPhone(player.getMainHandItem()))return InteractionResultHolder.pass(player.getItemInHand(hand));
        if(level.isClientSide())DeviceFormClient.open(type);
        return InteractionResultHolder.sidedSuccess(player.getItemInHand(hand),level.isClientSide());
    }
}
