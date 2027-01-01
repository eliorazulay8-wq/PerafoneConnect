/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  javax.annotation.Nullable
 *  net.minecraft.nbt.CompoundTag
 *  net.minecraft.network.chat.Component
 *  net.minecraft.world.InteractionHand
 *  net.minecraft.world.InteractionResultHolder
 *  net.minecraft.world.entity.player.Player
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

import dev.cinebloco.client.ClientMp3s;
import dev.cinebloco.client.ClientPackets;
import dev.cinebloco.client.mao.MaoTerceiraPessoa;
import java.util.List;
import java.util.UUID;
import java.util.function.Consumer;
import javax.annotation.Nullable;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.extensions.common.IClientItemExtensions;
import net.minecraftforge.fml.DistExecutor;

public class Mp3Item
extends Item {
    private static final String TAG_ID = "cbMp3";
    private static final String TAG_COR = "cbCor";

    public Mp3Item(Item.Properties props) {
        super(props);
    }

    @Nullable
    public static UUID id(ItemStack s) {
        CompoundTag t = s.m_41783_();
        return t != null && t.m_128403_(TAG_ID) ? t.m_128342_(TAG_ID) : null;
    }

    public static void setId(ItemStack s, UUID id) {
        s.m_41784_().m_128362_(TAG_ID, id);
    }

    public static boolean preto(ItemStack s) {
        CompoundTag t = s.m_41783_();
        return t != null && "preto".equals(t.m_128461_(TAG_COR));
    }

    public static void setPreto(ItemStack s, boolean preto) {
        if (preto) {
            s.m_41784_().m_128359_(TAG_COR, "preto");
        } else if (s.m_41783_() != null) {
            s.m_41783_().m_128473_(TAG_COR);
        }
    }

    public static boolean is(ItemStack s) {
        return !s.m_41619_() && s.m_41720_() instanceof Mp3Item;
    }

    public void initializeClient(Consumer<IClientItemExtensions> consumer) {
        consumer.accept(MaoTerceiraPessoa.EXTENSOES);
    }

    public InteractionResultHolder<ItemStack> m_7203_(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.m_21120_(hand);
        if (level.f_46443_) {
            DistExecutor.unsafeRunWhenOn((Dist)Dist.CLIENT, () -> () -> ClientPackets.useMp3(hand));
        }
        return InteractionResultHolder.m_19092_((Object)stack, (boolean)level.f_46443_);
    }

    public boolean m_5812_(ItemStack stack) {
        return false;
    }

    public void m_7373_(ItemStack stack, @Nullable Level level, List<Component> tooltip, TooltipFlag flag) {
        if (level != null && level.f_46443_) {
            DistExecutor.unsafeRunWhenOn((Dist)Dist.CLIENT, () -> () -> ClientMp3s.tooltip(stack, tooltip));
        }
    }
}

