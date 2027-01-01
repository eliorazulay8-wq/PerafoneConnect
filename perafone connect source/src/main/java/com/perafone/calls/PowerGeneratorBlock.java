package com.perafone.calls;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import org.jetbrains.annotations.Nullable;

public final class PowerGeneratorBlock extends BaseEntityBlock {
    @Override protected com.mojang.serialization.MapCodec<? extends BaseEntityBlock> codec() { return simpleCodec(PowerGeneratorBlock::new); }
    public PowerGeneratorBlock(Properties properties) {
        super(properties);
    }

    @Override
    public RenderShape getRenderShape(BlockState state) {
        return RenderShape.MODEL;
    }

    @Nullable
    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new PerafoneGeneratorBlockEntity(pos, state);
    }

    @Nullable
    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state,
                                                                   BlockEntityType<T> type) {
        return level.isClientSide ? null : createTickerHelper(type, PerafoneContent.POWER_GENERATOR_ENTITY.get(),
                PerafoneGeneratorBlockEntity::serverTick);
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
        BlockEntity blockEntity = level.getBlockEntity(pos);
        if (!(blockEntity instanceof PerafoneGeneratorBlockEntity generator)) return InteractionResult.PASS;
        ItemStack held = player.getItemInHand(hand);
        if (held.is(PerafoneContent.IRON_COAL.get())) {
            if (generator.addFuel()) {
                if (!player.getAbilities().instabuild) held.shrink(1);
                player.displayClientMessage(Component.literal("[Power] Generator fueled for 60 seconds. Fuel: "
                        + generator.fuelSeconds() + " seconds."), true);
            } else {
                player.displayClientMessage(Component.literal("[Power] Generator fuel storage is full."), true);
            }
            return InteractionResult.CONSUME;
        }
        if (!generator.isGenerating()) {
            player.displayClientMessage(Component.literal("[Power] Generator is empty. Insert Iron Coal or attach a Fuel Hopper."), true);
        } else {
            boolean active = PowerNetwork.hasActiveDemand(level, pos);
            player.displayClientMessage(Component.literal(active
                    ? "[Power] Generator is powering a device. Stored fuel: " + generator.fuelSeconds() + " seconds."
                    : "[Power] Generator is idle; fuel is conserved. Stored fuel: " + generator.fuelSeconds() + " seconds."), true);
        }
        return InteractionResult.CONSUME;
    }
}
