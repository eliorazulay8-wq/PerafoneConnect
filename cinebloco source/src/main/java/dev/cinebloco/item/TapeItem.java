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

import dev.cinebloco.client.ClientPackets;
import dev.cinebloco.client.render.NomeNaFita;
import dev.cinebloco.files.FileRef;
import java.net.URI;
import java.util.List;
import java.util.Locale;
import java.util.function.Consumer;
import javax.annotation.Nullable;
import net.minecraft.ChatFormatting;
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

public class TapeItem
extends Item {
    private static final String TAG_URL = "cbUrl";
    private static final String TAG_TITLE = "cbTitulo";
    private static final String TAG_POS = "cbPos";
    public static final int MAX_TITLE = 32;
    public final Kind kind;

    public TapeItem(Kind kind, Item.Properties props) {
        super(props);
        this.kind = kind;
    }

    public boolean isVhs() {
        return this.kind == Kind.VHS;
    }

    public static String url(ItemStack s) {
        CompoundTag t = s.m_41783_();
        return t == null ? "" : t.m_128461_(TAG_URL);
    }

    public static String title(ItemStack s) {
        CompoundTag t = s.m_41783_();
        return t == null ? "" : t.m_128461_(TAG_TITLE);
    }

    public static long position(ItemStack s) {
        CompoundTag t = s.m_41783_();
        return t == null ? 0L : Math.max(0L, t.m_128454_(TAG_POS));
    }

    public static boolean isRecorded(ItemStack s) {
        return !TapeItem.url(s).isBlank();
    }

    public static void record(ItemStack s, String url, String title) {
        String clean;
        CompoundTag t = s.m_41784_();
        t.m_128359_(TAG_URL, url);
        String string = clean = title == null ? "" : title.strip();
        if (clean.length() > 32) {
            clean = clean.substring(0, 32);
        }
        if (clean.isEmpty()) {
            t.m_128473_(TAG_TITLE);
        } else {
            t.m_128359_(TAG_TITLE, clean);
        }
        t.m_128473_(TAG_POS);
    }

    public static void erase(ItemStack s) {
        CompoundTag t = s.m_41783_();
        if (t == null) {
            return;
        }
        t.m_128473_(TAG_URL);
        t.m_128473_(TAG_TITLE);
        t.m_128473_(TAG_POS);
        if (t.m_128456_()) {
            s.m_41751_(null);
        }
    }

    public static void setPosition(ItemStack s, long ms) {
        if (ms > 0L) {
            s.m_41784_().m_128356_(TAG_POS, ms);
        } else if (s.m_41783_() != null) {
            s.m_41783_().m_128473_(TAG_POS);
        }
    }

    public void initializeClient(Consumer<IClientItemExtensions> consumer) {
        consumer.accept(NomeNaFita.EXTENSOES);
    }

    public InteractionResultHolder<ItemStack> m_7203_(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.m_21120_(hand);
        if (level.f_46443_) {
            DistExecutor.unsafeRunWhenOn((Dist)Dist.CLIENT, () -> () -> ClientPackets.openTapeRecorder(hand));
        }
        return InteractionResultHolder.m_19092_((Object)stack, (boolean)level.f_46443_);
    }

    public Component m_7626_(ItemStack stack) {
        String t = TapeItem.title(stack);
        if (!t.isBlank()) {
            return Component.m_237110_((String)(this.m_5524_() + ".gravada"), (Object[])new Object[]{t});
        }
        if (TapeItem.isRecorded(stack)) {
            return Component.m_237115_((String)(this.m_5524_() + ".sem_titulo"));
        }
        return super.m_7626_(stack);
    }

    public boolean m_5812_(ItemStack stack) {
        return false;
    }

    public void m_7373_(ItemStack stack, @Nullable Level level, List<Component> tooltip, TooltipFlag flag) {
        if (!TapeItem.isRecorded(stack)) {
            tooltip.add((Component)Component.m_237115_((String)"cinebloco.tape.blank").m_130940_(ChatFormatting.GRAY));
            return;
        }
        String url = TapeItem.url(stack);
        tooltip.add((Component)(FileRef.is(url) ? Component.m_237115_((String)"cinebloco.tape.source_file") : Component.m_237110_((String)"cinebloco.tape.source", (Object[])new Object[]{TapeItem.host(url)})).m_130940_(ChatFormatting.DARK_GRAY));
        long pos = TapeItem.position(stack);
        if (pos > 0L) {
            long sec = pos / 1000L;
            tooltip.add((Component)Component.m_237110_((String)"cinebloco.tape.stopped_at", (Object[])new Object[]{String.format(Locale.ROOT, "%d:%02d", sec / 60L, sec % 60L)}).m_130940_(ChatFormatting.GRAY));
        }
        tooltip.add((Component)Component.m_237115_((String)(this.isVhs() ? "cinebloco.tape.hint_vhs" : "cinebloco.tape.hint_cassete")).m_130940_(ChatFormatting.GRAY));
    }

    private static String host(String url) {
        try {
            String h = URI.create(url).getHost();
            return h == null ? "?" : h;
        }
        catch (Exception e) {
            return "?";
        }
    }

    public static enum Kind {
        VHS,
        CASSETE;

    }
}

