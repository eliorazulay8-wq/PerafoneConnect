/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  javax.annotation.Nullable
 *  net.minecraft.ChatFormatting
 *  net.minecraft.nbt.CompoundTag
 *  net.minecraft.network.chat.Component
 *  net.minecraft.world.InteractionHand
 *  net.minecraft.world.InteractionResultHolder
 *  net.minecraft.world.entity.LivingEntity
 *  net.minecraft.world.entity.player.Player
 *  net.minecraft.world.item.DyeableLeatherItem
 *  net.minecraft.world.item.Item
 *  net.minecraft.world.item.Item$Properties
 *  net.minecraft.world.item.ItemStack
 *  net.minecraft.world.item.TooltipFlag
 *  net.minecraft.world.level.Level
 *  net.minecraftforge.api.distmarker.Dist
 *  net.minecraftforge.client.extensions.common.IClientItemExtensions
 *  net.minecraftforge.fml.DistExecutor
 */
package dev.cinebloco.item;

import dev.cinebloco.client.ClientPackets;
import dev.cinebloco.client.mao.MaoTerceiraPessoa;
import java.util.List;
import java.util.function.Consumer;
import javax.annotation.Nullable;
import net.minecraft.ChatFormatting;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.DyeableLeatherItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.extensions.common.IClientItemExtensions;
import net.minecraftforge.fml.DistExecutor;

public class PhoneItem
extends Item
implements DyeableLeatherItem {
    public static final int DEFAULT_COLOR = 4606550;

    public PhoneItem(Item.Properties props) {
        super(props);
    }

    public static boolean is(ItemStack s) {
        return s.m_41720_() instanceof PhoneItem;
    }

    public static boolean holds(Player p) {
        for (InteractionHand hand : InteractionHand.values()) {
            if (!PhoneItem.is(p.m_21120_(hand))) continue;
            return true;
        }
        return false;
    }

    public static boolean screenOn(ItemStack stack, @Nullable LivingEntity holder) {
        return holder != null && (holder.m_21205_() == stack || holder.m_21206_() == stack);
    }

    public void initializeClient(Consumer<IClientItemExtensions> consumer) {
        consumer.accept(MaoTerceiraPessoa.EXTENSOES);
    }

    public int m_41121_(ItemStack stack) {
        CompoundTag d = stack.m_41737_("display");
        return d != null && d.m_128425_("color", 99) ? d.m_128451_("color") : 4606550;
    }

    public InteractionResultHolder<ItemStack> m_7203_(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.m_21120_(hand);
        if (level.f_46443_) {
            DistExecutor.unsafeRunWhenOn((Dist)Dist.CLIENT, () -> () -> ClientPackets.openPhone(hand));
        }
        return InteractionResultHolder.m_19092_((Object)stack, (boolean)level.f_46443_);
    }

    public void m_7373_(ItemStack stack, @Nullable Level level, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add((Component)Component.m_237115_((String)"cinebloco.phone.apps").m_130940_(ChatFormatting.GRAY));
        tooltip.add((Component)Component.m_237115_((String)"cinebloco.phone.hint").m_130940_(ChatFormatting.DARK_GRAY));
    }
}

