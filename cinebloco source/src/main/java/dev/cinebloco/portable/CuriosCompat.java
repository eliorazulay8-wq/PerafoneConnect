/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.world.entity.LivingEntity
 *  net.minecraft.world.item.ItemStack
 *  net.minecraftforge.common.util.LazyOptional
 *  net.minecraftforge.fml.ModList
 *  net.minecraftforge.items.IItemHandler
 */
package dev.cinebloco.portable;

import dev.cinebloco.CineBloco;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.common.util.LazyOptional;
import net.minecraftforge.fml.ModList;
import net.minecraftforge.items.IItemHandler;

final class CuriosCompat {
    private static boolean tried;
    private static Method getInventory;
    private static Method getEquipped;

    private CuriosCompat() {
    }

    static List<ItemStack> equipped(LivingEntity e) {
        if (!ModList.get().isLoaded("curios")) {
            return List.of();
        }
        try {
            if (!tried) {
                tried = true;
                Class<?> api = Class.forName("top.theillusivec4.curios.api.CuriosApi");
                getInventory = api.getMethod("getCuriosInventory", LivingEntity.class);
                getEquipped = Class.forName("top.theillusivec4.curios.api.type.capability.ICuriosItemHandler").getMethod("getEquippedCurios", new Class[0]);
                CineBloco.LOG.info("[CineBloco] Curios encontrado: o MP3 tamb\u00e9m toca no cinto");
            }
            if (getInventory == null) {
                return List.of();
            }
            Object handler = ((LazyOptional)getInventory.invoke(null, e)).resolve().orElse(null);
            if (handler == null) {
                return List.of();
            }
            IItemHandler items = (IItemHandler)getEquipped.invoke(handler, new Object[0]);
            ArrayList<ItemStack> out = new ArrayList<ItemStack>(items.getSlots());
            for (int i = 0; i < items.getSlots(); ++i) {
                out.add(items.getStackInSlot(i));
            }
            return out;
        }
        catch (Throwable t) {
            CineBloco.LOG.warn("[CineBloco] N\u00e3o deu para ler o Curios (o MP3 segue funcionando no invent\u00e1rio): {}", (Object)t.toString());
            getInventory = null;
            return List.of();
        }
    }
}

