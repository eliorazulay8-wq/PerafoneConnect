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
final class BankContent {
    static final DeferredHolder<Block,Block> ATM=PerafoneContent.BLOCKS.register("bank_atm",()->new TerminalBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.IRON_BLOCK).strength(3)));
    static final DeferredHolder<Item,Item> ATM_ITEM=PerafoneContent.ITEMS.register("bank_atm",()->new BlockItem(ATM.get(),new Item.Properties()));
    static void init(){}
    static void creative(BuildCreativeModeTabContentsEvent e){if(e.getTabKey().equals(CreativeModeTabs.TOOLS_AND_UTILITIES))e.accept(ATM_ITEM.get());}
    private static final class TerminalBlock extends Block {
        TerminalBlock(Properties p){super(p);}
        private InteractionResult use(Level l,BlockPos pos,Player player){if(player instanceof ServerPlayer sp)BankManager.openTerminal(sp,pos);return InteractionResult.sidedSuccess(l.isClientSide);}
        @Override protected InteractionResult useWithoutItem(BlockState s,Level l,BlockPos pos,Player p,BlockHitResult hit){return use(l,pos,p);}
        @Override protected ItemInteractionResult useItemOn(ItemStack stack,BlockState s,Level l,BlockPos pos,Player p,InteractionHand h,BlockHitResult hit){use(l,pos,p);return ItemInteractionResult.sidedSuccess(l.isClientSide);}
    }
}
