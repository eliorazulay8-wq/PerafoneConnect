/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.google.common.base.Suppliers
 *  com.mojang.datafixers.kinds.Applicative
 *  com.mojang.serialization.Codec
 *  com.mojang.serialization.codecs.RecordCodecBuilder
 *  com.mojang.serialization.codecs.RecordCodecBuilder$Instance
 *  it.unimi.dsi.fastutil.objects.ObjectArrayList
 *  javax.annotation.Nullable
 *  net.minecraft.resources.ResourceLocation
 *  net.minecraft.util.RandomSource
 *  net.minecraft.world.item.ItemStack
 *  net.minecraft.world.level.ItemLike
 *  net.minecraft.world.level.storage.loot.LootContext
 *  net.minecraft.world.level.storage.loot.predicates.LootItemCondition
 *  net.minecraftforge.common.loot.IGlobalLootModifier
 *  net.minecraftforge.common.loot.LootModifier
 */
package dev.cinebloco.loot;

import com.google.common.base.Suppliers;
import com.mojang.datafixers.kinds.Applicative;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import dev.cinebloco.CBRegistry;
import dev.cinebloco.config.CBConfig;
import dev.cinebloco.item.TapeItem;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.function.Supplier;
import javax.annotation.Nullable;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;
import net.minecraftforge.common.loot.IGlobalLootModifier;
import net.minecraftforge.common.loot.LootModifier;

public final class TapeLootModifier
extends LootModifier {
    public static final Supplier<Codec<TapeLootModifier>> CODEC = Suppliers.memoize(() -> RecordCodecBuilder.create(inst -> TapeLootModifier.codecStart((RecordCodecBuilder.Instance)inst).apply((Applicative)inst, TapeLootModifier::new)));

    public TapeLootModifier(LootItemCondition[] conditions) {
        super(conditions);
    }

    protected ObjectArrayList<ItemStack> doApply(ObjectArrayList<ItemStack> loot, LootContext ctx) {
        if (!CBConfig.safe(CBConfig.TAPE_LOOT, false).booleanValue()) {
            return loot;
        }
        ResourceLocation table = ctx.getQueriedLootTableId();
        if (table == null || !TapeLootModifier.matches(table.m_135815_())) {
            return loot;
        }
        RandomSource rnd = ctx.m_230907_();
        if (rnd.m_188500_() >= CBConfig.safe(CBConfig.TAPE_CHANCE, 0.0)) {
            return loot;
        }
        loot.add((Object)TapeLootModifier.roll(rnd));
        return loot;
    }

    private static boolean matches(String path) {
        for (String prefix : CBConfig.safe(CBConfig.TAPE_LOOT_TABLES, List.of())) {
            if (!path.startsWith(prefix)) continue;
            return true;
        }
        return false;
    }

    public static ItemStack roll(RandomSource rnd) {
        if (rnd.m_188500_() < CBConfig.safe(CBConfig.TAPE_RECORDED_CHANCE, 0.0)) {
            ArrayList<Recording> all = new ArrayList<Recording>();
            for (String line : CBConfig.safe(CBConfig.TAPE_RECORDINGS, List.of())) {
                Recording r = Recording.parse(line);
                if (r == null) continue;
                all.add(r);
            }
            if (!all.isEmpty()) {
                return TapeLootModifier.recorded((Recording)all.get(rnd.m_188503_(all.size())));
            }
        }
        boolean vhs = rnd.m_188501_() < 0.7f;
        return new ItemStack(vhs ? (ItemLike)CBRegistry.TAPE_VHS.get() : (ItemLike)CBRegistry.TAPE_CASSETTE.get());
    }

    public static ItemStack recorded(Recording r) {
        ItemStack s = new ItemStack(r.vhs() ? (ItemLike)CBRegistry.TAPE_VHS.get() : (ItemLike)CBRegistry.TAPE_CASSETTE.get());
        TapeItem.record(s, r.url(), r.title());
        return s;
    }

    public Codec<? extends IGlobalLootModifier> codec() {
        return CODEC.get();
    }

    public record Recording(boolean vhs, String title, String url) {
        @Nullable
        public static Recording parse(String line) {
            int b;
            if (line == null) {
                return null;
            }
            int a = line.indexOf(124);
            int n = b = a < 0 ? -1 : line.indexOf(124, a + 1);
            if (a < 0 || b < 0) {
                return null;
            }
            String kind = line.substring(0, a).strip().toLowerCase(Locale.ROOT);
            String title = line.substring(a + 1, b).strip();
            String url = line.substring(b + 1).strip();
            if (url.isEmpty()) {
                return null;
            }
            boolean vhs = !kind.startsWith("cass");
            return new Recording(vhs, title, url);
        }
    }
}

