/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  javax.annotation.Nullable
 *  net.minecraft.ChatFormatting
 *  net.minecraft.network.chat.Component
 *  net.minecraft.world.item.Item$Properties
 *  net.minecraft.world.item.ItemStack
 *  net.minecraft.world.item.TooltipFlag
 *  net.minecraft.world.level.Level
 */
package dev.cinebloco.item;

import dev.cinebloco.item.PhoneItem;
import java.util.List;
import javax.annotation.Nullable;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;

public class TabletItem
extends PhoneItem {
    public TabletItem(Item.Properties props) {
        super(props);
    }

    public static boolean is(ItemStack s) {
        return s.m_41720_() instanceof TabletItem;
    }

    @Override
    public void m_7373_(ItemStack stack, @Nullable Level level, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add((Component)Component.m_237115_((String)"cinebloco.phone.apps").m_130940_(ChatFormatting.GRAY));
        tooltip.add((Component)Component.m_237115_((String)"cinebloco.tablet.stand").m_130940_(ChatFormatting.GRAY));
        tooltip.add((Component)Component.m_237115_((String)"cinebloco.phone.hint").m_130940_(ChatFormatting.DARK_GRAY));
    }
}

