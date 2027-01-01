/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  javax.annotation.Nullable
 *  net.minecraft.ChatFormatting
 *  net.minecraft.nbt.CompoundTag
 *  net.minecraft.nbt.ListTag
 *  net.minecraft.nbt.Tag
 *  net.minecraft.network.chat.Component
 *  net.minecraft.world.InteractionHand
 *  net.minecraft.world.InteractionResultHolder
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
import dev.cinebloco.screen.MediaItem;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.function.Consumer;
import javax.annotation.Nullable;
import net.minecraft.ChatFormatting;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.DyeableLeatherItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.extensions.common.IClientItemExtensions;
import net.minecraftforge.fml.DistExecutor;

public class PendriveItem
extends Item
implements DyeableLeatherItem {
    public static final int MAX_ITEMS = 32;
    public static final int MAX_NAME = 32;
    public static final int DEFAULT_COLOR = 3948100;
    private static final String TAG_ITEMS = "cbItens";
    private static final String TAG_NAME = "cbNome";
    private static final String TAG_INDEX = "cbIndice";
    private static final String TAG_POS = "cbPos";

    public PendriveItem(Item.Properties props) {
        super(props);
    }

    public static boolean is(ItemStack s) {
        return s.m_41720_() instanceof PendriveItem;
    }

    public static List<MediaItem> items(ItemStack s) {
        CompoundTag t = s.m_41783_();
        ArrayList<MediaItem> out = new ArrayList<MediaItem>();
        if (t == null || !t.m_128425_(TAG_ITEMS, 9)) {
            return out;
        }
        ListTag list = t.m_128437_(TAG_ITEMS, 10);
        for (int i = 0; i < list.size() && out.size() < 32; ++i) {
            CompoundTag c = list.m_128728_(i);
            String url = c.m_128461_("u");
            if (url.isBlank()) continue;
            out.add(new MediaItem(url, c.m_128461_("t"), c.m_128454_("d"), c.m_128461_("c"), c.m_128461_("s")));
        }
        return out;
    }

    public static void setItems(ItemStack s, List<MediaItem> items) {
        CompoundTag t = s.m_41784_();
        ListTag list = new ListTag();
        for (MediaItem it : items) {
            if (list.size() >= 32) break;
            if (it == null || it.url().isBlank()) continue;
            CompoundTag c = new CompoundTag();
            c.m_128359_("u", it.url());
            if (!it.title().isEmpty()) {
                c.m_128359_("t", it.title());
            }
            if (it.hintMs() > 0L) {
                c.m_128356_("d", it.hintMs());
            }
            if (!it.thumb().isEmpty()) {
                c.m_128359_("c", it.thumb());
            }
            if (!it.source().isEmpty()) {
                c.m_128359_("s", it.source());
            }
            list.add((Object)c);
        }
        if (list.isEmpty()) {
            t.m_128473_(TAG_ITEMS);
        } else {
            t.m_128365_(TAG_ITEMS, (Tag)list);
        }
        t.m_128473_(TAG_INDEX);
        t.m_128473_(TAG_POS);
    }

    public static int count(ItemStack s) {
        CompoundTag t = s.m_41783_();
        return t == null ? 0 : Math.min(32, t.m_128437_(TAG_ITEMS, 10).size());
    }

    public static String name(ItemStack s) {
        CompoundTag t = s.m_41783_();
        return t == null ? "" : t.m_128461_(TAG_NAME);
    }

    public static void setName(ItemStack s, String name) {
        String clean = PendriveItem.cleanName(name);
        if (clean.isEmpty()) {
            if (s.m_41783_() != null) {
                s.m_41783_().m_128473_(TAG_NAME);
            }
        } else {
            s.m_41784_().m_128359_(TAG_NAME, clean);
        }
    }

    public static String cleanName(String raw) {
        StringBuilder b = new StringBuilder();
        for (char ch : (raw == null ? "" : raw).toCharArray()) {
            if (ch == '\u00a7' || Character.isISOControl(ch)) continue;
            b.append(ch);
        }
        String out = b.toString().strip();
        return out.length() > 32 ? out.substring(0, 32).strip() : out;
    }

    public static int lastIndex(ItemStack s) {
        CompoundTag t = s.m_41783_();
        return t == null ? 0 : Math.max(0, t.m_128451_(TAG_INDEX));
    }

    public static long lastPosition(ItemStack s) {
        CompoundTag t = s.m_41783_();
        return t == null ? 0L : Math.max(0L, t.m_128454_(TAG_POS));
    }

    public static void setPosition(ItemStack s, int index, long ms) {
        CompoundTag t = s.m_41784_();
        if (index > 0) {
            t.m_128405_(TAG_INDEX, index);
        } else {
            t.m_128473_(TAG_INDEX);
        }
        if (ms > 0L && index >= 0) {
            t.m_128356_(TAG_POS, ms);
        } else {
            t.m_128473_(TAG_POS);
        }
    }

    public void initializeClient(Consumer<IClientItemExtensions> consumer) {
        consumer.accept(MaoTerceiraPessoa.EXTENSOES);
    }

    public int m_41121_(ItemStack stack) {
        CompoundTag d = stack.m_41737_("display");
        return d != null && d.m_128425_("color", 99) ? d.m_128451_("color") : 3948100;
    }

    public InteractionResultHolder<ItemStack> m_7203_(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.m_21120_(hand);
        if (level.f_46443_) {
            DistExecutor.unsafeRunWhenOn((Dist)Dist.CLIENT, () -> () -> ClientPackets.openPendrive(hand));
        }
        return InteractionResultHolder.m_19092_((Object)stack, (boolean)level.f_46443_);
    }

    public Component m_7626_(ItemStack stack) {
        String n = PendriveItem.name(stack);
        return n.isBlank() ? super.m_7626_(stack) : Component.m_237110_((String)(this.m_5524_() + ".nomeado"), (Object[])new Object[]{n});
    }

    public void m_7373_(ItemStack stack, @Nullable Level level, List<Component> tooltip, TooltipFlag flag) {
        int n = PendriveItem.count(stack);
        tooltip.add((Component)(n == 0 ? Component.m_237115_((String)"cinebloco.pendrive.empty") : Component.m_237110_((String)(n == 1 ? "cinebloco.pendrive.one" : "cinebloco.pendrive.count"), (Object[])new Object[]{n})).m_130940_(ChatFormatting.GRAY));
        long pos = PendriveItem.lastPosition(stack);
        if (n > 0 && pos > 0L) {
            long sec = pos / 1000L;
            tooltip.add((Component)Component.m_237110_((String)"cinebloco.pendrive.stopped_at", (Object[])new Object[]{PendriveItem.lastIndex(stack) + 1, String.format(Locale.ROOT, "%d:%02d", sec / 60L, sec % 60L)}).m_130940_(ChatFormatting.DARK_GRAY));
        }
        tooltip.add((Component)Component.m_237115_((String)"cinebloco.pendrive.plays").m_130940_(ChatFormatting.DARK_GRAY));
        tooltip.add((Component)Component.m_237115_((String)"cinebloco.pendrive.hint").m_130940_(ChatFormatting.DARK_GRAY));
    }
}

