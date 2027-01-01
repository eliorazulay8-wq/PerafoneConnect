package dev.cinebloco.phone;

import com.mojang.brigadier.CommandDispatcher;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;

/** Small administrative/player-facing entry point for the first phone-network milestone. */
public final class PhoneCommands {
    private PhoneCommands() {}

    public static void register(CommandDispatcher<CommandSourceStack> dispatcher) {
        dispatcher.register(Commands.literal("cinephone")
                .then(Commands.literal("number").executes(context -> {
                    ServerPlayer player = context.getSource().getPlayerOrException();
                    String number = PhoneNetworkData.get(player.getServer()).numberFor(player.getUUID());
                    context.getSource().sendSuccess(() -> Component.literal(
                            "Pera Mobile number: " + number + " | Network: Pera Mobile"), false);
                    return 1;
                }))
                .then(Commands.literal("help").executes(context -> {
                    context.getSource().sendSuccess(() -> Component.literal(
                            "CineBloco Phone: /cinephone number - show or register your persistent number"), false);
                    return 1;
                })));
    }
}
