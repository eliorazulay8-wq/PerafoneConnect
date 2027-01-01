package dev.cinebloco.phone;

import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import net.minecraft.nbt.CompoundTag;

/** SIM card item. The server assigns and persists the player's unique number on first use. */
public final class SimCardItem extends Item {
    private static final String NUMBER_TAG = "CineBlocoPhoneNumber";
    public SimCardItem(Properties properties) { super(properties); }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (!level.isClientSide && player instanceof ServerPlayer serverPlayer) {
            String number = PhoneNetworkData.get(serverPlayer.getServer()).numberFor(serverPlayer.getUUID());
            CompoundTag tag = stack.getOrCreateTag();
            tag.putString(NUMBER_TAG, number);
            player.displayClientMessage(Component.literal("Pera Mobile SIM activated: " + number)
                    .withStyle(ChatFormatting.GREEN), true);
        }
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
    }

    @Override
    public void appendHoverText(ItemStack stack, Level level, List<Component> tooltip, TooltipFlag flag) {
        CompoundTag tag = stack.getTag();
        if (tag != null && tag.contains(NUMBER_TAG)) {
            tooltip.add(Component.literal("Number: " + tag.getString(NUMBER_TAG)).withStyle(ChatFormatting.GREEN));
            tooltip.add(Component.literal("Network: Pera Mobile").withStyle(ChatFormatting.GRAY));
        } else {
            tooltip.add(Component.literal("Right-click to activate").withStyle(ChatFormatting.GRAY));
            tooltip.add(Component.literal("Pera Mobile SIM").withStyle(ChatFormatting.DARK_GRAY));
        }
    }
}
