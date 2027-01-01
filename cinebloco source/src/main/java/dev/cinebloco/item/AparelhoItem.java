/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.world.item.BlockItem
 *  net.minecraft.world.item.Item$Properties
 *  net.minecraft.world.level.block.Block
 *  net.minecraftforge.client.extensions.common.IClientItemExtensions
 */
package dev.cinebloco.item;

import dev.cinebloco.client.mao.MaoTerceiraPessoa;
import java.util.function.Consumer;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraftforge.client.extensions.common.IClientItemExtensions;

public class AparelhoItem
extends BlockItem {
    public AparelhoItem(Block block, Item.Properties props) {
        super(block, props);
    }

    public void initializeClient(Consumer<IClientItemExtensions> consumer) {
        consumer.accept(MaoTerceiraPessoa.EXTENSOES);
    }
}

