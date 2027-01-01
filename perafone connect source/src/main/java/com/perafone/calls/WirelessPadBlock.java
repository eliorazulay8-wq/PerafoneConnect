package com.perafone.calls;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

final class WirelessPadBlock extends Block {
    private static final VoxelShape SHAPE=Block.box(2,0,2,14,3.5,14);
    WirelessPadBlock(Properties properties){super(properties);}
    @Override public VoxelShape getShape(BlockState s,BlockGetter level,BlockPos pos,CollisionContext ctx){return SHAPE;}
}
