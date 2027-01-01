package com.perafone.calls;
import java.util.*;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.*;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.network.Filterable;
import net.minecraft.world.*;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.*;
import net.minecraft.world.item.component.WrittenBookContent;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.state.*;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.*;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.core.Direction;
import net.neoforged.neoforge.registries.*;
import net.neoforged.bus.api.IEventBus;
final class DeveloperContent {
    static final String[] PAGES=PeraCourse.PAGES;
    static final DeferredHolder<Item,Item> GUIDE=PerafoneContent.ITEMS.register("perascript_guide",()->new GuideBookItem(new Item.Properties().stacksTo(1).component(DataComponents.WRITTEN_BOOK_CONTENT,new WrittenBookContent(Filterable.passThrough("PeraScript Guide"),"Perafone",0,Arrays.stream(PAGES).map(p->Filterable.<Component>passThrough(Component.literal(p))).toList(),true))));
    static final DeferredHolder<Block,Block> LAPTOP=PerafoneContent.BLOCKS.register("developer_laptop",()->new LaptopBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.IRON_BLOCK).strength(2).noOcclusion()));
    static final DeferredHolder<Item,Item> LAPTOP_ITEM=PerafoneContent.ITEMS.register("developer_laptop",()->new BlockItem(LAPTOP.get(),new Item.Properties()));
    static final DeferredRegister<CreativeModeTab> TABS=DeferredRegister.create(Registries.CREATIVE_MODE_TAB,PerafoneCalls.MOD_ID);
    static final DeferredHolder<CreativeModeTab,CreativeModeTab> TAB=TABS.register("perafone",()->CreativeModeTab.builder().title(Component.translatable("itemGroup.perafone_calls.perafone")).icon(()->new ItemStack(LAPTOP_ITEM.get())).withTabsAfter(CreativeModeTabs.BUILDING_BLOCKS,CreativeModeTabs.COLORED_BLOCKS,CreativeModeTabs.NATURAL_BLOCKS,CreativeModeTabs.FUNCTIONAL_BLOCKS,CreativeModeTabs.REDSTONE_BLOCKS,CreativeModeTabs.TOOLS_AND_UTILITIES,CreativeModeTabs.COMBAT,CreativeModeTabs.FOOD_AND_DRINKS,CreativeModeTabs.INGREDIENTS,CreativeModeTabs.SPAWN_EGGS,ResourceKey.create(Registries.CREATIVE_MODE_TAB,ResourceLocation.fromNamespaceAndPath("cinebloco","principal"))).displayItems((params,out)->{
        out.accept(GUIDE.get());out.accept(LAPTOP_ITEM.get());
        for(var e:BuiltInRegistries.ITEM.entrySet()){var key=e.getKey().location();if(key.getNamespace().equals("cinebloco")&&(key.getPath().equals("perafone")||key.getPath().equals("tablet")))out.accept(e.getValue());}
        for(var h:PerafoneContent.ITEMS.getEntries())if(h.get()!=GUIDE.get()&&h.get()!=LAPTOP_ITEM.get())out.accept(h.get());
    }).build());
    static void init(IEventBus bus){TABS.register(bus);UpdateLaptopContent.init();}
    static void giveGuide(ServerPlayer p){StoreData d=StoreData.get(p);if(d.guidePlayers.add(p.getUUID())){d.setDirty();ItemStack s=new ItemStack(GUIDE.get());if(!p.getInventory().add(s))p.drop(s,false);}}
    private static final class LaptopBlock extends Block {
        LaptopBlock(Properties p){super(p);registerDefaultState(stateDefinition.any().setValue(BlockStateProperties.HORIZONTAL_FACING,Direction.NORTH));}
        @Override protected void createBlockStateDefinition(StateDefinition.Builder<Block,BlockState> b){b.add(BlockStateProperties.HORIZONTAL_FACING);}
        @Override public BlockState getStateForPlacement(BlockPlaceContext c){return defaultBlockState().setValue(BlockStateProperties.HORIZONTAL_FACING,c.getHorizontalDirection().getOpposite());}
        @Override protected VoxelShape getShape(BlockState s,BlockGetter l,BlockPos pos,CollisionContext c){return Shapes.or(box(1,0,1,15,2,15),switch(s.getValue(BlockStateProperties.HORIZONTAL_FACING)){case NORTH->box(1,2,13,15,12,15);case SOUTH->box(1,2,1,15,12,3);case EAST->box(1,2,1,3,12,15);default->box(13,2,1,15,12,15);});}
        private InteractionResult use(Level l,BlockPos pos,Player p){if(p instanceof ServerPlayer sp)LaptopManager.open(sp,pos);return InteractionResult.sidedSuccess(l.isClientSide);}
        @Override protected InteractionResult useWithoutItem(BlockState s,Level l,BlockPos pos,Player p,BlockHitResult hit){return use(l,pos,p);}
        @Override protected ItemInteractionResult useItemOn(ItemStack stack,BlockState s,Level l,BlockPos pos,Player p,InteractionHand hand,BlockHitResult hit){use(l,pos,p);return ItemInteractionResult.sidedSuccess(l.isClientSide);}
    }
}
