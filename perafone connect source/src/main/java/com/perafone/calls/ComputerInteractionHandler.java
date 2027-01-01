package com.perafone.calls;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionResult;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.neoforged.bus.api.SubscribeEvent;

public final class ComputerInteractionHandler {
    @SubscribeEvent
    public void onComputerClick(PlayerInteractEvent.RightClickBlock event) {
        boolean gaming = event.getLevel().getBlockState(event.getPos()).is(PerafoneContent.GAMING_PC.get());
        boolean office = event.getLevel().getBlockState(event.getPos()).is(PerafoneContent.OFFICE_PC.get());
        if (!gaming && !office) return;
        event.setCanceled(true);
        event.setCancellationResult(InteractionResult.SUCCESS);
        if (!event.getLevel().isClientSide() && event.getEntity() instanceof ServerPlayer player) {
            PerafoneCalls.openComputer(player, event.getPos(), gaming);
        }
    }
}
