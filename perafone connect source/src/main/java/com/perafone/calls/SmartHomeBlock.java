package com.perafone.calls;

import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.server.level.ServerPlayer;

final class SmartHomeBlock extends Block {
    static final BooleanProperty ACTIVE=BooleanProperty.create("active");
    static final net.minecraft.world.level.block.state.properties.DirectionProperty FACING=net.minecraft.world.level.block.state.properties.BlockStateProperties.HORIZONTAL_FACING;
    final String kind;
    SmartHomeBlock(Properties props,String kind){super(props);this.kind=kind;registerDefaultState(defaultBlockState().setValue(ACTIVE,false).setValue(FACING,net.minecraft.core.Direction.SOUTH));}
    @Override protected void createBlockStateDefinition(StateDefinition.Builder<Block,BlockState> builder){builder.add(ACTIVE,FACING);}
    @Override public BlockState getStateForPlacement(net.minecraft.world.item.context.BlockPlaceContext ctx){return defaultBlockState().setValue(FACING,ctx.getHorizontalDirection().getOpposite());}
    @Override public void setPlacedBy(Level level,BlockPos pos,BlockState state,LivingEntity placer,ItemStack stack){
        super.setPlacedBy(level,pos,state,placer,stack);if(placer instanceof ServerPlayer p)SmartHomeData.get(p).add(p,pos,kind);
    }
    @Override protected InteractionResult useWithoutItem(BlockState state,Level level,BlockPos pos,Player player,BlockHitResult hit){
        if(player instanceof ServerPlayer p)SmartHomeManager.interact(p,pos,kind);return InteractionResult.sidedSuccess(level.isClientSide);
    }
    @Override public net.minecraft.world.phys.shapes.VoxelShape getShape(BlockState s,net.minecraft.world.level.BlockGetter level,BlockPos pos,net.minecraft.world.phys.shapes.CollisionContext ctx){
        return switch(kind){case "camera"->Block.box(2,0,3,14,14,14);case "bell"->Block.box(4,1,5,12,15,12);case "lamp"->Block.box(1,0,1,15,6,15);default->Block.box(2,1,3,14,15,14);};
    }
    @Override protected void onRemove(BlockState oldState,Level level,BlockPos pos,BlockState newState,boolean moving){
        if(!oldState.is(newState.getBlock())&&level instanceof net.minecraft.server.level.ServerLevel server){var data=SmartHomeData.get(server);if(data.devices.remove(new SmartHomeData.Address(server.dimension().location().toString(),pos.asLong()))!=null)data.setDirty();}
        super.onRemove(oldState,level,pos,newState,moving);
    }
    @Override public int getSignal(BlockState state,net.minecraft.world.level.BlockGetter level,BlockPos pos,net.minecraft.core.Direction direction){
        return kind.equals("lock")&&state.getValue(ACTIVE)?15:0;
    }
    @Override public boolean isSignalSource(BlockState state){return kind.equals("lock");}
}
