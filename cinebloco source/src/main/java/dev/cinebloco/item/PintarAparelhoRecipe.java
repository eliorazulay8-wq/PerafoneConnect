/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.core.RegistryAccess
 *  net.minecraft.resources.ResourceLocation
 *  net.minecraft.world.inventory.CraftingContainer
 *  net.minecraft.world.item.BlockItem
 *  net.minecraft.world.item.DyeColor
 *  net.minecraft.world.item.DyeItem
 *  net.minecraft.world.item.Item
 *  net.minecraft.world.item.ItemStack
 *  net.minecraft.world.item.crafting.CraftingBookCategory
 *  net.minecraft.world.item.crafting.CustomRecipe
 *  net.minecraft.world.item.crafting.RecipeSerializer
 *  net.minecraft.world.level.Level
 */
package dev.cinebloco.item;

import dev.cinebloco.CBRegistry;
import dev.cinebloco.block.Pintura;
import dev.cinebloco.block.ScreenBlock;
import dev.cinebloco.screen.ScreenType;
import net.minecraft.core.RegistryAccess;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.inventory.CraftingContainer;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.DyeItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.CraftingBookCategory;
import net.minecraft.world.item.crafting.CustomRecipe;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.level.Level;

public class PintarAparelhoRecipe
extends CustomRecipe {
    public PintarAparelhoRecipe(ResourceLocation id, CraftingBookCategory category) {
        super(id, category);
    }

    private static Object[] partes(CraftingContainer inv) {
        ItemStack aparelho = ItemStack.f_41583_;
        DyeColor cor = null;
        for (int i = 0; i < inv.m_6643_(); ++i) {
            BlockItem bi;
            ItemStack s = inv.m_8020_(i);
            if (s.m_41619_()) continue;
            Item item = s.m_41720_();
            if (item instanceof BlockItem && (item = (bi = (BlockItem)item).m_40614_()) instanceof ScreenBlock) {
                ScreenBlock sb = (ScreenBlock)item;
                if (Pintura.pintavel(sb.type) && aparelho.m_41619_()) {
                    aparelho = s;
                    continue;
                }
            }
            if ((item = s.m_41720_()) instanceof DyeItem) {
                DyeItem d = (DyeItem)item;
                if (cor == null) {
                    cor = d.m_41089_();
                    continue;
                }
            }
            return null;
        }
        if (aparelho.m_41619_() || cor == null) {
            return null;
        }
        ScreenType t = ((ScreenBlock)((BlockItem)aparelho.m_41720_()).m_40614_()).type;
        if (t == ScreenType.MONITOR && cor == DyeColor.BLACK) {
            return null;
        }
        if (Pintura.doItem(aparelho) == Pintura.de(cor)) {
            return null;
        }
        return new Object[]{aparelho, cor};
    }

    public boolean matches(CraftingContainer inv, Level level) {
        return PintarAparelhoRecipe.partes(inv) != null;
    }

    public ItemStack assemble(CraftingContainer inv, RegistryAccess access) {
        Object[] p = PintarAparelhoRecipe.partes(inv);
        if (p == null) {
            return ItemStack.f_41583_;
        }
        ItemStack out = ((ItemStack)p[0]).m_255036_(1);
        Pintura.noItem(out, Pintura.de((DyeColor)p[1]));
        return out;
    }

    public boolean m_8004_(int w, int h) {
        return w * h >= 2;
    }

    public RecipeSerializer<?> m_7707_() {
        return (RecipeSerializer)CBRegistry.PINTAR_APARELHO.get();
    }
}

