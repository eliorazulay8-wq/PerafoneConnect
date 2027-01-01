package com.perafone.calls;

import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.minecraft.core.registries.BuiltInRegistries;
import net.neoforged.neoforge.registries.DeferredHolder;

public final class PerafoneContent {
    public static final DeferredRegister<Block> BLOCKS = DeferredRegister.create(net.minecraft.core.registries.Registries.BLOCK, PerafoneCalls.MOD_ID);
    public static final DeferredRegister<Item> ITEMS = DeferredRegister.create(net.minecraft.core.registries.Registries.ITEM, PerafoneCalls.MOD_ID);
    public static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITIES = DeferredRegister.create(net.minecraft.core.registries.Registries.BLOCK_ENTITY_TYPE, PerafoneCalls.MOD_ID);

    public static final DeferredHolder<Block, Block> CHARGER = BLOCKS.register("perafone_charger",
            () -> new Block(BlockBehaviour.Properties.ofFullCopy(Blocks.IRON_BLOCK).strength(2.0F)));
    public static final DeferredHolder<Item, Item> CHARGER_ITEM = blockItem("perafone_charger", CHARGER);
    public static final DeferredHolder<Block, WirelessPadBlock> WIRELESS_PAD = BLOCKS.register("wireless_pad", () -> new WirelessPadBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.IRON_BLOCK).strength(1.5F).noOcclusion()));
    public static final DeferredHolder<Item, Item> WIRELESS_PAD_ITEM = blockItem("wireless_pad", WIRELESS_PAD);
    public static final DeferredHolder<Block, Block> CELL_TOWER = simpleBlock("cell_tower", Blocks.IRON_BLOCK);
    public static final DeferredHolder<Item, Item> CELL_TOWER_ITEM = blockItem("cell_tower", CELL_TOWER);
    public static final DeferredHolder<Item,DeviceFormItem> FOLDABLE=ITEMS.register("pera_fold",()->new DeviceFormItem("fold"));
    public static final DeferredHolder<Item,DeviceFormItem> SMARTWATCH=ITEMS.register("pera_watch",()->new DeviceFormItem("watch"));
    public static final DeferredHolder<Item,DeviceFormItem> TABLET=ITEMS.register("pera_tablet",()->new DeviceFormItem("tablet"));
    public static final DeferredHolder<Block,SmartHomeBlock> SMART_CAMERA=smart("smart_camera","camera");
    public static final DeferredHolder<Block,SmartHomeBlock> SMART_BELL=smart("smart_doorbell","bell");
    public static final DeferredHolder<Block,SmartHomeBlock> SMART_LAMP=smart("smart_lamp","lamp");
    public static final DeferredHolder<Block,SmartHomeBlock> SMART_LOCK=smart("smart_lock_relay","lock");
    public static final DeferredHolder<Item,Item> SMART_CAMERA_ITEM=blockItem("smart_camera",SMART_CAMERA);
    public static final DeferredHolder<Item,Item> SMART_BELL_ITEM=blockItem("smart_doorbell",SMART_BELL);
    public static final DeferredHolder<Item,Item> SMART_LAMP_ITEM=blockItem("smart_lamp",SMART_LAMP);
    public static final DeferredHolder<Item,Item> SMART_LOCK_ITEM=blockItem("smart_lock_relay",SMART_LOCK);
    private static DeferredHolder<Block,SmartHomeBlock> smart(String id,String kind){
        return BLOCKS.register(id,()->new SmartHomeBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.IRON_BLOCK).strength(1.5F).noOcclusion().pushReaction(net.minecraft.world.level.material.PushReaction.BLOCK).lightLevel(s->kind.equals("lamp")&&s.getValue(SmartHomeBlock.ACTIVE)?15:0),kind));
    }
    static boolean chargingBlock(net.minecraft.world.level.block.state.BlockState state){return state.is(CHARGER.get())||state.is(WIRELESS_PAD.get());}

    public static final DeferredHolder<Item, Item> IRON_COAL = ITEMS.register("iron_coal",
            () -> new Item(new Item.Properties()));
    public static final DeferredHolder<Block, PowerGeneratorBlock> POWER_GENERATOR = BLOCKS.register("power_generator",
            () -> new PowerGeneratorBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.IRON_BLOCK).strength(3.0F)));
    public static final DeferredHolder<Item, Item> POWER_GENERATOR_ITEM = blockItem("power_generator", POWER_GENERATOR);
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<PerafoneGeneratorBlockEntity>> POWER_GENERATOR_ENTITY = BLOCK_ENTITIES.register(
            "power_generator", () -> BlockEntityType.Builder.of(PerafoneGeneratorBlockEntity::new, POWER_GENERATOR.get()).build(null));
    public static final DeferredHolder<Block, FuelHopperBlock> FUEL_HOPPER = BLOCKS.register("fuel_hopper",
            () -> new FuelHopperBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.HOPPER).strength(2.0F).noOcclusion()));
    public static final DeferredHolder<Item, Item> FUEL_HOPPER_ITEM = blockItem("fuel_hopper", FUEL_HOPPER);
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<FuelHopperBlockEntity>> FUEL_HOPPER_ENTITY = BLOCK_ENTITIES.register(
            "fuel_hopper", () -> BlockEntityType.Builder.of(FuelHopperBlockEntity::new, FUEL_HOPPER.get()).build(null));
    public static final DeferredHolder<Block, WallOutletBlock> WALL_OUTLET = BLOCKS.register("wall_outlet",
            () -> new WallOutletBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.IRON_BLOCK).strength(2.0F)));
    public static final DeferredHolder<Item, Item> WALL_OUTLET_ITEM = blockItem("wall_outlet", WALL_OUTLET);
    public static final DeferredHolder<Block, Block> POWER_CABLE = simpleBlock("power_cable", Blocks.REDSTONE_BLOCK);
    public static final DeferredHolder<Item, Item> POWER_CABLE_ITEM = blockItem("power_cable", POWER_CABLE);

    public static final DeferredHolder<Block, Block> INTERNET_NODE = simpleBlock("internet_node", Blocks.LAPIS_BLOCK);
    public static final DeferredHolder<Item, Item> INTERNET_NODE_ITEM = blockItem("internet_node", INTERNET_NODE);
    public static final DeferredHolder<Block, Block> HOME_ROUTER = simpleBlock("home_router", Blocks.COPPER_BLOCK);
    public static final DeferredHolder<Item, Item> HOME_ROUTER_ITEM = blockItem("home_router", HOME_ROUTER);
    public static final DeferredHolder<Block, Block> ETHERNET_CABLE = simpleBlock("ethernet_cable", Blocks.BLACK_CONCRETE);
    public static final DeferredHolder<Item, Item> ETHERNET_CABLE_ITEM = blockItem("ethernet_cable", ETHERNET_CABLE);

    public static final DeferredHolder<Block, Block> OFFICE_PC = simpleBlock("office_pc", Blocks.IRON_BLOCK);
    public static final DeferredHolder<Item, Item> OFFICE_PC_ITEM = blockItem("office_pc", OFFICE_PC);
    public static final DeferredHolder<Block, Block> GAMING_PC = simpleBlock("gaming_pc", Blocks.OBSIDIAN);
    public static final DeferredHolder<Item, Item> GAMING_PC_ITEM = blockItem("gaming_pc", GAMING_PC);
    public static final DeferredHolder<Block, Block> COMPUTER_MONITOR = simpleBlock("computer_monitor", Blocks.BLACK_CONCRETE);
    public static final DeferredHolder<Item, Item> COMPUTER_MONITOR_ITEM = blockItem("computer_monitor", COMPUTER_MONITOR);

    public static final DeferredHolder<Block, CeilingLightBlock> CEILING_LIGHT = BLOCKS.register("ceiling_light",
            () -> new CeilingLightBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.IRON_BLOCK).strength(1.0F).noOcclusion()
                    .lightLevel(state -> state.getValue(CeilingLightBlock.LIT) ? 15 : 0)));
    public static final DeferredHolder<Item, Item> CEILING_LIGHT_ITEM = blockItem("ceiling_light", CEILING_LIGHT);
    public static final DeferredHolder<Block, LightSwitchBlock> LIGHT_SWITCH = BLOCKS.register("light_switch",
            () -> new LightSwitchBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.IRON_BLOCK).strength(0.8F).noOcclusion()));
    public static final DeferredHolder<Item, Item> LIGHT_SWITCH_ITEM = blockItem("light_switch", LIGHT_SWITCH);

    public static final DeferredHolder<Block, PlacedPerafoneBlock> PLACED_PHONE = BLOCKS.register("placed_perafone",
            () -> new PlacedPerafoneBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.IRON_BLOCK).strength(0.4F).noOcclusion()));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<PlacedPerafoneBlockEntity>> PLACED_PHONE_ENTITY = BLOCK_ENTITIES.register(
            "placed_perafone", () -> BlockEntityType.Builder.of(PlacedPerafoneBlockEntity::new, PLACED_PHONE.get()).build(null));

    private static DeferredHolder<Block, Block> simpleBlock(String id, Block base) {
        return BLOCKS.register(id, () -> new Block(BlockBehaviour.Properties.ofFullCopy(base).strength(2.0F)));
    }

    private static DeferredHolder<Item, Item> blockItem(String id, DeferredHolder<Block, ? extends Block> block) {
        return ITEMS.register(id, () -> new BlockItem(block.get(), new Item.Properties()));
    }

    public static void addCreativeContents(BuildCreativeModeTabContentsEvent event) {
        var tab = event.getTabKey().location();
        if ("cinebloco".equals(tab.getNamespace()) && "principal".equals(tab.getPath())) {
            event.accept(CHARGER_ITEM.get());
            event.accept(WIRELESS_PAD_ITEM.get());
            event.accept(CELL_TOWER_ITEM.get());
            event.accept(FOLDABLE.get());event.accept(SMARTWATCH.get());event.accept(TABLET.get());
            event.accept(SMART_CAMERA_ITEM.get());event.accept(SMART_BELL_ITEM.get());event.accept(SMART_LAMP_ITEM.get());event.accept(SMART_LOCK_ITEM.get());
            event.accept(IRON_COAL.get());
            event.accept(POWER_GENERATOR_ITEM.get());
            event.accept(FUEL_HOPPER_ITEM.get());
            event.accept(POWER_CABLE_ITEM.get());
            event.accept(WALL_OUTLET_ITEM.get());
            event.accept(INTERNET_NODE_ITEM.get());
            event.accept(HOME_ROUTER_ITEM.get());
            event.accept(ETHERNET_CABLE_ITEM.get());
            event.accept(OFFICE_PC_ITEM.get());
            event.accept(GAMING_PC_ITEM.get());
            event.accept(COMPUTER_MONITOR_ITEM.get());
            event.accept(CEILING_LIGHT_ITEM.get());
            event.accept(LIGHT_SWITCH_ITEM.get());
        }
    }

    private PerafoneContent() { }
}
