package com.perafone.calls;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import org.jetbrains.annotations.Nullable;

public final class FuelHopperBlock extends BaseEntityBlock {
    @Override protected com.mojang.serialization.MapCodec<? extends BaseEntityBlock> codec() { return simpleCodec(FuelHopperBlock::new); }
    public FuelHopperBlock(Properties properties) {
        super(properties);
    }

    @Override
    public RenderShape getRenderShape(BlockState state) {
        return RenderShape.MODEL;
    }

    @Nullable
    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new FuelHopperBlockEntity(pos, state);
    }

    @Override
    protected net.minecraft.world.ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
        InteractionResult result = interact(state, level, pos, player, hand, hit);
        return result == InteractionResult.PASS ? net.minecraft.world.ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION : net.minecraft.world.ItemInteractionResult.sidedSuccess(level.isClientSide);
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        return interact(state, level, pos, player, InteractionHand.MAIN_HAND, hit);
    }

    private InteractionResult interact(BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
        if (level.isClientSide) return InteractionResult.SUCCESS;
        if (!(level.getBlockEntity(pos) instanceof FuelHopperBlockEntity hopper)) return InteractionResult.PASS;
        ItemStack held = player.getItemInHand(hand);
        if (held.is(PerafoneContent.IRON_COAL.get())) {
            int inserted = hopper.insertIronCoal(held);
            if (inserted > 0 && !player.getAbilities().instabuild) held.shrink(inserted);
            player.displayClientMessage(Component.literal(inserted > 0
                    ? "[Power] Fuel Hopper stored " + inserted + " Iron Coal. Total: " + hopper.storedCount() + "."
                    : "[Power] Fuel Hopper is full."), true);
            return InteractionResult.CONSUME;
        }
        if (held.isEmpty() && player.isShiftKeyDown()) {
            ItemStack extracted = hopper.extractIronCoal(64);
            if (!extracted.isEmpty()) {
                if (!player.getInventory().add(extracted)) player.drop(extracted, false);
                player.displayClientMessage(Component.literal("[Power] Removed Iron Coal from the Fuel Hopper."), true);
            }
            return InteractionResult.CONSUME;
        }
        if (player instanceof ServerPlayer) {
            player.displayClientMessage(Component.literal("[Power] Fuel Hopper: " + hopper.storedCount()
                    + " Iron Coal. Insert Iron Coal; sneak-right-click empty-handed to remove a stack."), true);
        }
        return InteractionResult.CONSUME;
    }
}
