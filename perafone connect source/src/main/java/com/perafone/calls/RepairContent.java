package com.perafone.calls;

import java.util.LinkedHashMap;
import java.util.Map;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;

public final class RepairContent {
    public static final Map<String,DeferredHolder<Item,Item>> PARTS=new LinkedHashMap<>(),TOOLS=new LinkedHashMap<>();
    public static final DeferredHolder<Block,Block> BENCH=PerafoneContent.BLOCKS.register("repair_bench",()->new Block(BlockBehaviour.Properties.ofFullCopy(Blocks.IRON_BLOCK).strength(2.5F)));
    public static final DeferredHolder<Item,Item> BENCH_ITEM=PerafoneContent.ITEMS.register("repair_bench",()->new BlockItem(BENCH.get(),new Item.Properties()));
    public static final DeferredHolder<Item,Item> CASE_ITEM=PerafoneContent.ITEMS.register("phone_case",()->new Item(new Item.Properties().stacksTo(1)));
    static {
        for(String part:PhoneHardware.PARTS) PARTS.put(part,PerafoneContent.ITEMS.register("part_"+part,()->new Item(new Item.Properties().stacksTo(16))));
        for(String tool:new String[]{"heat_pad","opening_kit","precision_driver","spudger","tweezers","cleaning_cloth","cleaning_brush"})
            TOOLS.put(tool,PerafoneContent.ITEMS.register(tool,()->new Item(new Item.Properties().stacksTo(1))));
    }
    public static void init() {}
    public static void creative(BuildCreativeModeTabContentsEvent event) {
        if(event.getTabKey().equals(CreativeModeTabs.TOOLS_AND_UTILITIES)){
            event.accept(BENCH_ITEM.get());
            event.accept(CASE_ITEM.get());
            PARTS.values().forEach(x->event.accept(x.get()));
            TOOLS.values().forEach(x->event.accept(x.get()));
        }
    }
    private RepairContent() {}
}
