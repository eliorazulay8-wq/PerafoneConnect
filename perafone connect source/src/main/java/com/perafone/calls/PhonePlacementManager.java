package com.perafone.calls;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.neoforged.neoforge.event.level.BlockEvent;
import net.neoforged.bus.api.SubscribeEvent;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.level.ServerPlayer;

public final class PhonePlacementManager {
    public static final String PHONE_PLACED = "perafone_calls_phone_placed";
    private static final String PHONE_POS = "perafone_calls_phone_pos";
    private static final String PHONE_DIMENSION = "perafone_calls_phone_dimension";

    public PhonePlacementManager() { }

    public static boolean hasPlacedPhone(Player player) {
        return player.getPersistentData().getBoolean(PHONE_PLACED);
    }

    public static ItemStack placedStack(ServerPlayer player) {
        var tag=player.getPersistentData();
        if(!hasPlacedPhone(player)||!player.level().dimension().location().toString().equals(tag.getString(PHONE_DIMENSION)))return ItemStack.EMPTY;
        BlockPos pos=BlockPos.of(tag.getLong(PHONE_POS));
        if(player.level().hasChunkAt(pos)&&player.level().getBlockEntity(pos) instanceof PlacedPerafoneBlockEntity be && player.getUUID().equals(be.getOwner())){
            if(be.phone().isEmpty())be.setPhone(new ItemStack(phoneItem()));
            return be.phone();
        }
        return ItemStack.EMPTY;
    }
    static void markPlacedChanged(ServerPlayer player) {
        if(!hasPlacedPhone(player))return;
        var tag=player.getPersistentData();
        if(!player.level().dimension().location().toString().equals(tag.getString(PHONE_DIMENSION)))return;
        BlockPos pos=BlockPos.of(tag.getLong(PHONE_POS));
        if(player.level().hasChunkAt(pos)&&player.level().getBlockEntity(pos) instanceof PlacedPerafoneBlockEntity be && player.getUUID().equals(be.getOwner()))be.setChanged();
    }
    private static Item phoneItem() {
        Item item = BuiltInRegistries.ITEM.get(ResourceLocation.fromNamespaceAndPath("cinebloco", "perafone"));
        return item == null ? Items.AIR : item;
    }

    private static ItemStack phoneStack(Player player) {
        Item phone = phoneItem();
        if (phone == Items.AIR) return ItemStack.EMPTY;
        for (ItemStack stack : player.getInventory().items) if (stack.is(phone)) return stack;
        for (ItemStack stack : player.getInventory().offhand) if (stack.is(phone)) return stack;
        return ItemStack.EMPTY;
    }

    public static void placeOrMove(ServerPlayer player) {
        if (player.isSpectator()) return;
        var level = player.serverLevel();
        var tag = player.getPersistentData();
        String dimension = level.dimension().location().toString();
        BlockPos oldPos = null;
        if (hasPlacedPhone(player)) {
            if (!dimension.equals(tag.getString(PHONE_DIMENSION))) {
                player.displayClientMessage(Component.literal("[Perafone] Your phone is placed in another dimension."), true);
                return;
            }
            BlockPos savedPos = BlockPos.of(tag.getLong(PHONE_POS));
            if(!level.hasChunkAt(savedPos)){
                player.displayClientMessage(Component.literal("Return to your placed phone first."),true);return;
            }
            if (level.getBlockEntity(savedPos) instanceof PlacedPerafoneBlockEntity be
                    && player.getUUID().equals(be.getOwner())) {
                oldPos = savedPos;
            } else {
                clearPlacedFlag(player);
            }
        }

        HitResult result = player.pick(6.0D, 0.0F, false);
        if (!(result instanceof BlockHitResult hit) || hit.getType() != HitResult.Type.BLOCK) {
            player.displayClientMessage(Component.literal("[Perafone] Aim at the top of a block to place your phone."), true);
            return;
        }
        BlockPos hitPos = hit.getBlockPos();
        if (level.getBlockState(hitPos).is(PerafoneContent.PLACED_PHONE.get())) {
            pickUp(player, hitPos);
            return;
        }
        if (hit.getDirection() != Direction.UP) {
            player.displayClientMessage(Component.literal("[Perafone] Aim at the top of a block to place your phone."), true);
            return;
        }
        BlockPos placePos = level.getBlockState(hitPos).canBeReplaced() ? hitPos : hitPos.above();
        if (!level.isInWorldBounds(placePos) || !level.getWorldBorder().isWithinBounds(placePos)
                || !level.getBlockState(placePos).canBeReplaced()) {
            player.displayClientMessage(Component.literal("[Perafone] There isn't room to place the phone there."), true);
            return;
        }

        boolean moving = oldPos != null;
        ItemStack stack = moving ? placedStack(player) : phoneStack(player);
        if (stack.isEmpty()) {
            player.displayClientMessage(Component.literal("[Perafone] Carry a Perafone to place it."), true);
            return;
        }
        if (!player.mayUseItemAt(placePos, Direction.UP, stack)) return;
        if (moving && oldPos.equals(placePos)) {
            player.displayClientMessage(Component.literal("[Perafone] Your phone is already there."), true);
            return;
        }

        ItemStack saved=stack.copyWithCount(1);
        if (!level.setBlock(placePos, PerafoneContent.PLACED_PHONE.get().defaultBlockState(), 3)) {
            player.displayClientMessage(Component.literal("[Perafone] Couldn't place the phone there."), true);
            return;
        }
        if (!(level.getBlockEntity(placePos) instanceof PlacedPerafoneBlockEntity be)) {
            level.removeBlock(placePos,false);return;
        }
        be.setOwner(player.getUUID());
        be.setPhone(saved);
        if(moving)level.removeBlock(oldPos,false);
        else if(!player.getAbilities().instabuild) stack.shrink(1);
        tag.putBoolean(PHONE_PLACED, true);
        tag.putLong(PHONE_POS, placePos.asLong());
        tag.putString(PHONE_DIMENSION, dimension);
        player.displayClientMessage(Component.literal(moving ? "[Perafone] Phone moved." : "[Perafone] Phone placed. Use the key again to move it; right-click it to pick it up."), true);
        PerafoneCalls.syncBattery(player);
    }

    public static boolean pickUp(ServerPlayer player, BlockPos pos) {
        var level = player.serverLevel();
        if (!(level.getBlockEntity(pos) instanceof PlacedPerafoneBlockEntity be)) return false;
        if (!player.getUUID().equals(be.getOwner())) {
            player.displayClientMessage(Component.literal("[Perafone] This phone belongs to another player."), true);
            return false;
        }
        if (!player.mayUseItemAt(pos, Direction.UP, new ItemStack(phoneItem()))) return false;
        ItemStack saved=be.phone().isEmpty()?new ItemStack(phoneItem()):be.phone().copyWithCount(1);
        level.removeBlock(pos, false);
        clearPlacedFlag(player);
        if (!player.getAbilities().instabuild) {
            Item phone = phoneItem();
            if (phone != Items.AIR) {
                ItemStack stack = saved;
                if (!player.getInventory().add(stack)) player.drop(stack, false);
            }
        }
        player.displayClientMessage(Component.literal("[Perafone] Phone picked up."), true);
        PerafoneCalls.syncBattery(player);
        return true;
    }

    private static void restorePhone(net.minecraft.server.level.ServerLevel level, BlockPos pos, ServerPlayer owner) {
        level.setBlock(pos, PerafoneContent.PLACED_PHONE.get().defaultBlockState(), 3);
        if (level.getBlockEntity(pos) instanceof PlacedPerafoneBlockEntity be) be.setOwner(owner.getUUID());
    }

    private static void clearPlacedFlag(ServerPlayer player) {
        var tag = player.getPersistentData();
        tag.putBoolean(PHONE_PLACED, false);
        tag.remove(PHONE_POS);
        tag.remove(PHONE_DIMENSION);
    }

    @SubscribeEvent
    public void onBreak(BlockEvent.BreakEvent event) {
        if (event.getLevel().isClientSide() || !event.getState().is(PerafoneContent.PLACED_PHONE.get())) return;
        event.setCanceled(true);
        event.getPlayer().displayClientMessage(Component.literal("Right-click the placed phone to pick it up without losing parts."),true);
    }
}
