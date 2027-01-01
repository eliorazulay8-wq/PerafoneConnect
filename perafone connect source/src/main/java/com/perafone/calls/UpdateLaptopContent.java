package com.perafone.calls;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.*;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.*;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.*;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.state.*;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.*;
import net.neoforged.neoforge.registries.DeferredHolder;

/** Separate physical publisher laptop; only server-authorized users can publish. */
final class UpdateLaptopContent {
    static final DeferredHolder<Block,Block> BLOCK=PerafoneContent.BLOCKS.register("os_update_laptop",()->new PublisherBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.IRON_BLOCK).strength(2).noOcclusion()));
    static final DeferredHolder<Item,Item> ITEM=PerafoneContent.ITEMS.register("os_update_laptop",()->new BlockItem(BLOCK.get(),new Item.Properties()));
    static void init(){} // force registration before the existing deferred registers attach to the event bus
    private static final class PublisherBlock extends Block {
        PublisherBlock(Properties p){super(p);registerDefaultState(stateDefinition.any().setValue(BlockStateProperties.HORIZONTAL_FACING,Direction.NORTH));}
        @Override protected void createBlockStateDefinition(StateDefinition.Builder<Block,BlockState> b){b.add(BlockStateProperties.HORIZONTAL_FACING);}
        @Override public BlockState getStateForPlacement(BlockPlaceContext c){return defaultBlockState().setValue(BlockStateProperties.HORIZONTAL_FACING,c.getHorizontalDirection().getOpposite());}
        @Override protected VoxelShape getShape(BlockState s,BlockGetter l,BlockPos pos,CollisionContext c){return Shapes.or(box(1,0,1,15,2,15),switch(s.getValue(BlockStateProperties.HORIZONTAL_FACING)){case NORTH->box(1,2,13,15,12,15);case SOUTH->box(1,2,1,15,12,3);case EAST->box(1,2,1,3,12,15);default->box(13,2,1,15,12,15);});}
        private InteractionResult use(Level l,BlockPos pos,Player p){if(p instanceof ServerPlayer sp)LaptopManager.openUpdate(sp,pos);return InteractionResult.sidedSuccess(l.isClientSide);}
        @Override protected InteractionResult useWithoutItem(BlockState s,Level l,BlockPos pos,Player p,BlockHitResult hit){return use(l,pos,p);}
        @Override protected ItemInteractionResult useItemOn(ItemStack stack,BlockState s,Level l,BlockPos pos,Player p,InteractionHand hand,BlockHitResult hit){use(l,pos,p);return ItemInteractionResult.sidedSuccess(l.isClientSide);}
    }
}
