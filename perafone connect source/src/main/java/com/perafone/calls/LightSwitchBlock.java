package com.perafone.calls;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.DirectionProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.Nullable;

public final class LightSwitchBlock extends Block {
    public static final DirectionProperty FACING = BlockStateProperties.HORIZONTAL_FACING;
    public static final BooleanProperty ON = BooleanProperty.create("on");
    private static final int RANGE = 16;
    private static final VoxelShape PLATE = Block.box(2, 2, 0, 14, 14, 3);

    public LightSwitchBlock(Properties properties) {
        super(properties);
        registerDefaultState(defaultBlockState().setValue(FACING, Direction.NORTH).setValue(ON, false));
    }

    @Nullable
    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        return defaultBlockState().setValue(FACING, context.getHorizontalDirection().getOpposite()).setValue(ON, false);
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING, ON);
    }

    @Override
    public VoxelShape getShape(BlockState state, net.minecraft.world.level.BlockGetter level, BlockPos pos,
                               CollisionContext context) {
        return PLATE;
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
        boolean turnOn = !state.getValue(ON);
        int changed = 0;
        BlockPos.MutableBlockPos lampPos = new BlockPos.MutableBlockPos();
        for (int x = -RANGE; x <= RANGE; x++) {
            for (int y = -RANGE; y <= RANGE; y++) {
                for (int z = -RANGE; z <= RANGE; z++) {
                    if (x * x + y * y + z * z > RANGE * RANGE) continue;
                    lampPos.set(pos.getX() + x, pos.getY() + y, pos.getZ() + z);
                    if (!level.hasChunkAt(lampPos)) continue;
                    BlockState lampState = level.getBlockState(lampPos);
                    if (!lampState.is(PerafoneContent.CEILING_LIGHT.get())) continue;
                    if (turnOn) {
                        if (!PowerNetwork.isPowered(level, lampPos)) continue;
                        if (!lampState.getValue(CeilingLightBlock.LIT)) {
                            level.setBlock(lampPos, lampState.setValue(CeilingLightBlock.LIT, true), 3);
                            changed++;
                        }
                    } else if (lampState.getValue(CeilingLightBlock.LIT)) {
                        level.setBlock(lampPos, lampState.setValue(CeilingLightBlock.LIT, false), 3);
                        changed++;
                    }
                }
            }
        }
        if (turnOn && changed == 0) {
            player.displayClientMessage(Component.literal("[Power] No powered ceiling lights nearby."), true);
            return InteractionResult.CONSUME;
        }
        level.setBlock(pos, state.setValue(ON, turnOn), 3);
        player.displayClientMessage(Component.literal("[Power] Switch " + (turnOn ? "on" : "off")
                + "; changed " + changed + " ceiling light(s)."), true);
        return InteractionResult.CONSUME;
    }
}
