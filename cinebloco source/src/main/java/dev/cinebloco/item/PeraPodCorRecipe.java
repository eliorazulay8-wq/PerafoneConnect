/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.core.RegistryAccess
 *  net.minecraft.resources.ResourceLocation
 *  net.minecraft.world.inventory.CraftingContainer
 *  net.minecraft.world.item.ItemStack
 *  net.minecraft.world.item.Items
 *  net.minecraft.world.item.crafting.CraftingBookCategory
 *  net.minecraft.world.item.crafting.CustomRecipe
 *  net.minecraft.world.item.crafting.RecipeSerializer
 *  net.minecraft.world.level.Level
 */
package dev.cinebloco.item;

import dev.cinebloco.CBRegistry;
import dev.cinebloco.item.Mp3Item;
import net.minecraft.core.RegistryAccess;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.inventory.CraftingContainer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.CraftingBookCategory;
import net.minecraft.world.item.crafting.CustomRecipe;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.level.Level;

public class PeraPodCorRecipe
extends CustomRecipe {
    public PeraPodCorRecipe(ResourceLocation id, CraftingBookCategory category) {
        super(id, category);
    }

    private static ItemStack[] partes(CraftingContainer inv) {
        ItemStack pod = ItemStack.f_41583_;
        ItemStack corante = ItemStack.f_41583_;
        for (int i = 0; i < inv.m_6643_(); ++i) {
            ItemStack s = inv.m_8020_(i);
            if (s.m_41619_()) continue;
            if (Mp3Item.is(s) && pod.m_41619_()) {
                pod = s;
                continue;
            }
            if ((s.m_150930_(Items.f_42498_) || s.m_150930_(Items.f_42491_)) && corante.m_41619_()) {
                corante = s;
                continue;
            }
            return null;
        }
        if (pod.m_41619_() || corante.m_41619_() || Mp3Item.preto(pod) == corante.m_150930_(Items.f_42498_)) {
            return null;
        }
        return new ItemStack[]{pod, corante};
    }

    public boolean matches(CraftingContainer inv, Level level) {
        return PeraPodCorRecipe.partes(inv) != null;
    }

    public ItemStack assemble(CraftingContainer inv, RegistryAccess access) {
        ItemStack[] p = PeraPodCorRecipe.partes(inv);
        if (p == null) {
            return ItemStack.f_41583_;
        }
        ItemStack out = p[0].m_255036_(1);
        Mp3Item.setPreto(out, p[1].m_150930_(Items.f_42498_));
        return out;
    }

    public boolean m_8004_(int w, int h) {
        return w * h >= 2;
    }

    public RecipeSerializer<?> m_7707_() {
        return (RecipeSerializer)CBRegistry.PERAPOD_COR.get();
    }
}

