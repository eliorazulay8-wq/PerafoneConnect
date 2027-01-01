package com.perafone.calls;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.*;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.*;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.state.*;
import net.minecraft.world.phys.BlockHitResult;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;
import net.neoforged.neoforge.registries.DeferredHolder;
final class AssemblyContent {
    static final DeferredHolder<Block,Block> STATION=PerafoneContent.BLOCKS.register("assembly_station",()->new TerminalBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.IRON_BLOCK).strength(3)));
    static final DeferredHolder<Item,Item> STATION_ITEM=PerafoneContent.ITEMS.register("assembly_station",()->new BlockItem(STATION.get(),new Item.Properties()));
    static final DeferredHolder<Item,Item> CPU=PerafoneContent.ITEMS.register("part_processor",()->new Item(new Item.Properties().stacksTo(16)));
    static final DeferredHolder<Item,Item> OS=PerafoneContent.ITEMS.register("os_module",()->new Item(new Item.Properties().stacksTo(16)));
    static void init(){}
    static void creative(BuildCreativeModeTabContentsEvent e){if(e.getTabKey().equals(CreativeModeTabs.TOOLS_AND_UTILITIES)){e.accept(STATION_ITEM.get());e.accept(CPU.get());e.accept(OS.get());}}
    private static final class TerminalBlock extends Block {
        TerminalBlock(Properties p){super(p);}
        private InteractionResult use(Level l,BlockPos pos,Player player){if(player instanceof ServerPlayer sp)AssemblyManager.open(sp,pos);return InteractionResult.sidedSuccess(l.isClientSide);}
        @Override protected InteractionResult useWithoutItem(BlockState s,Level l,BlockPos pos,Player p,BlockHitResult hit){return use(l,pos,p);}
        @Override protected ItemInteractionResult useItemOn(ItemStack stack,BlockState s,Level l,BlockPos pos,Player p,InteractionHand h,BlockHitResult hit){use(l,pos,p);return ItemInteractionResult.sidedSuccess(l.isClientSide);}
    }
}
