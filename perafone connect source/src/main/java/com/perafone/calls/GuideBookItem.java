package com.perafone.calls;

import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.WrittenBookItem;
import net.minecraft.world.level.Level;

/** Vanilla's ServerPlayer.openItemGui only accepts Items.WRITTEN_BOOK, not mod books. */
final class GuideBookItem extends WrittenBookItem {
    GuideBookItem(Properties properties) { super(properties); }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (level.isClientSide()) {
            GuideBookClient.open();
            return InteractionResultHolder.sidedSuccess(stack, true);
        }
        // Preserve vanilla item-used statistics on the server. Its vanilla
        // book-open check does not match this item; the client already opened it.
        return super.use(level, player, hand);
    }
}
