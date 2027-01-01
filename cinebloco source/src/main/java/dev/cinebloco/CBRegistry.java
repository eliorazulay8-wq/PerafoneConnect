/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.mojang.serialization.Codec
 *  net.minecraft.core.registries.Registries
 *  net.minecraft.network.chat.Component
 *  net.minecraft.resources.ResourceKey
 *  net.minecraft.world.item.CreativeModeTab
 *  net.minecraft.world.item.Item
 *  net.minecraft.world.item.Item$Properties
 *  net.minecraft.world.item.ItemStack
 *  net.minecraft.world.item.crafting.RecipeSerializer
 *  net.minecraft.world.item.crafting.SimpleCraftingRecipeSerializer
 *  net.minecraft.world.level.ItemLike
 *  net.minecraft.world.level.block.Block
 *  net.minecraft.world.level.block.entity.BlockEntityType
 *  net.minecraft.world.level.block.entity.BlockEntityType$Builder
 *  net.minecraft.world.level.block.state.BlockBehaviour$Properties
 *  net.minecraft.world.level.block.state.properties.Property
 *  net.minecraft.world.level.material.MapColor
 *  net.minecraft.world.level.material.PushReaction
 *  net.minecraftforge.common.loot.IGlobalLootModifier
 *  net.minecraftforge.eventbus.api.IEventBus
 *  net.minecraftforge.registries.DeferredRegister
 *  net.minecraftforge.registries.ForgeRegistries
 *  net.minecraftforge.registries.ForgeRegistries$Keys
 *  net.minecraftforge.registries.IForgeRegistry
 *  net.minecraftforge.registries.RegistryObject
 */
package dev.cinebloco;

import com.mojang.serialization.Codec;
import dev.cinebloco.CBSons;
import dev.cinebloco.CineBloco;
import dev.cinebloco.block.ScreenBlock;
import dev.cinebloco.block.ScreenBlockEntity;
import dev.cinebloco.block.TelaoParte;
import dev.cinebloco.block.TvParte;
import dev.cinebloco.item.AparelhoItem;
import dev.cinebloco.item.Mp3Item;
import dev.cinebloco.item.PendriveItem;
import dev.cinebloco.item.PeraPodCorRecipe;
import dev.cinebloco.item.PhoneItem;
import dev.cinebloco.item.PintarAparelhoRecipe;
import dev.cinebloco.item.RemoteItem;
import dev.cinebloco.phone.SimCardItem;
import dev.cinebloco.item.TabletItem;
import dev.cinebloco.item.TapeItem;
import dev.cinebloco.loot.TapeLootModifier;
import dev.cinebloco.screen.ScreenType;
import java.util.EnumMap;
import java.util.HashSet;
import java.util.Map;
import java.util.function.Consumer;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.SimpleCraftingRecipeSerializer;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.material.PushReaction;
import net.minecraftforge.common.loot.IGlobalLootModifier;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.IForgeRegistry;
import net.minecraftforge.registries.RegistryObject;

public final class CBRegistry {
    public static final DeferredRegister<Block> BLOCKS = DeferredRegister.create((IForgeRegistry)ForgeRegistries.BLOCKS, (String)"cinebloco");
    public static final DeferredRegister<Item> ITEMS = DeferredRegister.create((IForgeRegistry)ForgeRegistries.ITEMS, (String)"cinebloco");
    public static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITIES = DeferredRegister.create((IForgeRegistry)ForgeRegistries.BLOCK_ENTITY_TYPES, (String)"cinebloco");
    public static final DeferredRegister<CreativeModeTab> TABS = DeferredRegister.create((ResourceKey)Registries.f_279569_, (String)"cinebloco");
    public static final DeferredRegister<Codec<? extends IGlobalLootModifier>> LOOT_MODIFIERS = DeferredRegister.create((ResourceKey)ForgeRegistries.Keys.GLOBAL_LOOT_MODIFIER_SERIALIZERS, (String)"cinebloco");
    public static final DeferredRegister<RecipeSerializer<?>> RECIPE_SERIALIZERS = DeferredRegister.create((IForgeRegistry)ForgeRegistries.RECIPE_SERIALIZERS, (String)"cinebloco");
    public static final RegistryObject<SimpleCraftingRecipeSerializer<PeraPodCorRecipe>> PERAPOD_COR = RECIPE_SERIALIZERS.register("perapod_cor", () -> new SimpleCraftingRecipeSerializer(PeraPodCorRecipe::new));
    public static final RegistryObject<SimpleCraftingRecipeSerializer<PintarAparelhoRecipe>> PINTAR_APARELHO = RECIPE_SERIALIZERS.register("pintar_aparelho", () -> new SimpleCraftingRecipeSerializer(PintarAparelhoRecipe::new));
    private static final Map<ScreenType, RegistryObject<ScreenBlock>> SCREENS = new EnumMap<ScreenType, RegistryObject<ScreenBlock>>(ScreenType.class);
    private static final float QUEBRA = 0.3f;
    public static final RegistryObject<Block> TELAO_PARTE;
    public static final RegistryObject<Block> TV_PARTE;
    public static final RegistryObject<Item> REMOTE;
    public static final RegistryObject<TapeItem> TAPE_VHS;
    public static final RegistryObject<TapeItem> TAPE_CASSETTE;
    public static final RegistryObject<Mp3Item> MP3;
    public static final RegistryObject<PendriveItem> PENDRIVE;
    public static final RegistryObject<PhoneItem> PERAFONE;
    public static final RegistryObject<SimCardItem> SIM_CARD;
    public static final RegistryObject<TabletItem> TABLET;
    public static final RegistryObject<BlockEntityType<ScreenBlockEntity>> SCREEN_BE;
    public static final RegistryObject<CreativeModeTab> TAB;

    private CBRegistry() {
    }

    public static ScreenBlock block(ScreenType type) {
        return (ScreenBlock)((Object)SCREENS.get((Object)type).get());
    }

    public static void register(IEventBus modBus) {
        BLOCKS.register(modBus);
        ITEMS.register(modBus);
        BLOCK_ENTITIES.register(modBus);
        TABS.register(modBus);
        LOOT_MODIFIERS.register(modBus);
        RECIPE_SERIALIZERS.register(modBus);
        CBSons.SONS.register(modBus);
    }

    private static ScreenBlock createBlock(ScreenType t) {
        boolean retro = t.line == ScreenType.Line.RETRO;
        int lit = switch (t) {
            case ScreenType.TV, ScreenType.TELAO, ScreenType.TV_CRT, ScreenType.MONITOR, ScreenType.MONITOR_PRETO -> 6;
            case ScreenType.PROJETOR -> 4;
            case ScreenType.RADIO -> 3;
            case ScreenType.CAIXA_SOM -> 2;
            default -> 0;
        };
        BlockBehaviour.Properties p = BlockBehaviour.Properties.m_284310_().m_284180_(retro ? MapColor.f_283825_ : MapColor.f_283927_).m_60913_(0.3f, 3.0f).m_60918_(CBSons.doAparelho(t)).m_60955_().m_60924_((s, l, pos) -> false).m_60960_((s, l, pos) -> false).m_60971_((s, l, pos) -> false).m_60953_(s -> (Boolean)s.m_61143_((Property)ScreenBlock.LIT) != false ? lit : 0);
        if (t == ScreenType.TV) {
            p.m_60988_();
        }
        if (t == ScreenType.CAIXA_SOM) {
            return new ScreenBlock.Caixa(t, p);
        }
        if (t == ScreenType.PROJETOR) {
            return new ScreenBlock.Projetor(t, p);
        }
        return t.mount == ScreenType.Mount.ALL ? new ScreenBlock.Omni(t, p) : new ScreenBlock.Horizontal(t, p);
    }

    static {
        for (ScreenType t : ScreenType.values()) {
            RegistryObject block = BLOCKS.register(t.id, () -> CBRegistry.createBlock(t));
            SCREENS.put(t, (RegistryObject<ScreenBlock>)block);
            ITEMS.register(t.id, () -> new AparelhoItem((Block)block.get(), new Item.Properties()));
        }
        TELAO_PARTE = BLOCKS.register("telao_parte", () -> new TelaoParte(BlockBehaviour.Properties.m_284310_().m_284180_(MapColor.f_283927_).m_60913_(0.3f, 3.0f).m_60918_(CBSons.BLOCO_PEDACO).m_60955_().m_222994_().m_278166_(PushReaction.BLOCK).m_60924_((s, l, pos) -> false).m_60960_((s, l, pos) -> false).m_60971_((s, l, pos) -> false)));
        TV_PARTE = BLOCKS.register("tv_parte", () -> new TvParte(BlockBehaviour.Properties.m_284310_().m_284180_(MapColor.f_283927_).m_60913_(0.3f, 3.0f).m_60918_(CBSons.BLOCO_PEDACO).m_60955_().m_60988_().m_222994_().m_278166_(PushReaction.BLOCK).m_60924_((s, l, pos) -> false).m_60960_((s, l, pos) -> false).m_60971_((s, l, pos) -> false)));
        REMOTE = ITEMS.register("controle", () -> new RemoteItem(new Item.Properties().m_41487_(1)));
        TAPE_VHS = ITEMS.register("fita_vhs", () -> new TapeItem(TapeItem.Kind.VHS, new Item.Properties().m_41487_(16)));
        TAPE_CASSETTE = ITEMS.register("fita_cassete", () -> new TapeItem(TapeItem.Kind.CASSETE, new Item.Properties().m_41487_(16)));
        MP3 = ITEMS.register("mp3", () -> new Mp3Item(new Item.Properties().m_41487_(1)));
        PENDRIVE = ITEMS.register("pendrive", () -> new PendriveItem(new Item.Properties().m_41487_(1)));
        PERAFONE = ITEMS.register("perafone", () -> new PhoneItem(new Item.Properties().m_41487_(1)));
        SIM_CARD = ITEMS.register("sim_card", () -> new SimCardItem(new Item.Properties().m_41487_(1)));
        TABLET = ITEMS.register("tablet", () -> new TabletItem(new Item.Properties().m_41487_(1)));
        LOOT_MODIFIERS.register("fitas", TapeLootModifier.CODEC);
        SCREEN_BE = BLOCK_ENTITIES.register("tela", () -> BlockEntityType.Builder.m_155273_(ScreenBlockEntity::new, (Block[])((Block[])SCREENS.values().stream().map(RegistryObject::get).toArray(Block[]::new))).m_58966_(null));
        TAB = TABS.register("principal", () -> CreativeModeTab.builder().m_257941_((Component)Component.m_237115_((String)"itemGroup.cinebloco")).m_257737_(() -> new ItemStack((ItemLike)CBRegistry.block(ScreenType.TV))).withBackgroundLocation(CineBloco.id("textures/gui/criativo/tab_cinebloco.png")).withTabsImage(CineBloco.id("textures/gui/criativo/tabs_cinebloco.png")).m_257809_().withSlotColor(1358928448).m_257501_((params, out) -> {
            HashSet postos = new HashSet();
            Consumer<ItemStack> poe = s -> {
                postos.add(s.m_41720_());
                out.m_246342_(s);
            };
            for (ScreenType t : new ScreenType[]{ScreenType.TV, ScreenType.TELAO, ScreenType.QUADRO, ScreenType.MONITOR, ScreenType.MONITOR_PRETO, ScreenType.PROJETOR, ScreenType.CAIXA_SOM, ScreenType.SUPORTE}) {
                poe.accept(new ItemStack((ItemLike)CBRegistry.block(t)));
            }
            poe.accept(new ItemStack((ItemLike)PENDRIVE.get()));
            poe.accept(new ItemStack((ItemLike)PERAFONE.get()));
            poe.accept(new ItemStack((ItemLike)SIM_CARD.get()));
            poe.accept(new ItemStack((ItemLike)TABLET.get()));
            poe.accept(new ItemStack((ItemLike)MP3.get()));
            ItemStack podPreto = new ItemStack((ItemLike)MP3.get());
            Mp3Item.setPreto(podPreto, true);
            poe.accept(podPreto);
            poe.accept(new ItemStack((ItemLike)CBRegistry.block(ScreenType.TV_CRT)));
            poe.accept(new ItemStack((ItemLike)CBRegistry.block(ScreenType.RADIO)));
            poe.accept(new ItemStack((ItemLike)REMOTE.get()));
            poe.accept(new ItemStack((ItemLike)TAPE_VHS.get()));
            poe.accept(new ItemStack((ItemLike)TAPE_CASSETTE.get()));
            for (ScreenType t : ScreenType.values()) {
                if (postos.contains(CBRegistry.block(t).m_5456_())) continue;
                poe.accept(new ItemStack((ItemLike)CBRegistry.block(t)));
            }
        }).m_257652_());
    }
}

