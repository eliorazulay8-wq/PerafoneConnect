/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.mojang.brigadier.CommandDispatcher
 *  com.mojang.brigadier.arguments.ArgumentType
 *  com.mojang.brigadier.arguments.StringArgumentType
 *  com.mojang.brigadier.builder.LiteralArgumentBuilder
 *  com.mojang.brigadier.context.CommandContext
 *  com.mojang.brigadier.exceptions.CommandSyntaxException
 *  com.mojang.brigadier.suggestion.SuggestionsBuilder
 *  net.minecraft.ChatFormatting
 *  net.minecraft.commands.CommandSourceStack
 *  net.minecraft.commands.Commands
 *  net.minecraft.commands.SharedSuggestionProvider
 *  net.minecraft.network.chat.Component
 *  net.minecraft.server.level.ServerPlayer
 *  net.minecraft.world.entity.Entity
 *  net.minecraft.world.item.ItemStack
 *  net.minecraft.world.level.ClipContext
 *  net.minecraft.world.level.ClipContext$Block
 *  net.minecraft.world.level.ClipContext$Fluid
 *  net.minecraft.world.level.block.entity.BlockEntity
 *  net.minecraft.world.phys.BlockHitResult
 *  net.minecraft.world.phys.HitResult$Type
 *  net.minecraft.world.phys.Vec3
 */
package dev.cinebloco.server;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.ArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.suggestion.SuggestionsBuilder;
import dev.cinebloco.block.ScreenBlockEntity;
import dev.cinebloco.channel.Channel;
import dev.cinebloco.channel.ChannelManager;
import dev.cinebloco.config.CBConfig;
import dev.cinebloco.loot.TapeLootModifier;
import dev.cinebloco.screen.MediaProgram;
import dev.cinebloco.security.UrlPolicy;
import dev.cinebloco.server.ServerClock;
import dev.cinebloco.server.ServerEvents;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Locale;
import net.minecraft.ChatFormatting;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.SharedSuggestionProvider;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

public final class CBCommands {
    private CBCommands() {
    }

    public static void register(CommandDispatcher<CommandSourceStack> d) {
        d.register((LiteralArgumentBuilder)((LiteralArgumentBuilder)((LiteralArgumentBuilder)((LiteralArgumentBuilder)((LiteralArgumentBuilder)Commands.m_82127_((String)"cinebloco").requires(s -> s.m_6761_(2))).then(((LiteralArgumentBuilder)((LiteralArgumentBuilder)((LiteralArgumentBuilder)((LiteralArgumentBuilder)Commands.m_82127_((String)"whitelist").then(Commands.m_82127_((String)"listar").executes(CBCommands::list))).then(Commands.m_82127_((String)"adicionar").then(Commands.m_82129_((String)"site", (ArgumentType)StringArgumentType.greedyString()).executes(CBCommands::add)))).then(Commands.m_82127_((String)"remover").then(Commands.m_82129_((String)"site", (ArgumentType)StringArgumentType.greedyString()).suggests((c, b) -> SharedSuggestionProvider.m_82981_(((List)CBConfig.WHITELIST.get()).stream().map(String::valueOf), (SuggestionsBuilder)b)).executes(CBCommands::remove)))).then(Commands.m_82127_((String)"ligar").executes(c -> CBCommands.toggle((CommandContext<CommandSourceStack>)c, true)))).then(Commands.m_82127_((String)"desligar").executes(c -> CBCommands.toggle((CommandContext<CommandSourceStack>)c, false))))).then(Commands.m_82127_((String)"info").executes(CBCommands::info))).then(((LiteralArgumentBuilder)Commands.m_82127_((String)"canal").then(Commands.m_82127_((String)"listar").executes(CBCommands::channels))).then(Commands.m_82127_((String)"apagar").then(Commands.m_82129_((String)"id", (ArgumentType)StringArgumentType.word()).suggests((c, b) -> SharedSuggestionProvider.m_82981_(ChannelManager.get(((CommandSourceStack)c.getSource()).m_81377_()).all().stream().map(ch -> ch.id), (SuggestionsBuilder)b)).executes(CBCommands::deleteChannel))))).then(Commands.m_82127_((String)"fita").executes(CBCommands::giveTape)));
    }

    private static int list(CommandContext<CommandSourceStack> c) {
        List l = (List)CBConfig.WHITELIST.get();
        String state = (Boolean)CBConfig.WHITELIST_ENABLED.get() != false ? "ligada" : "DESLIGADA";
        ((CommandSourceStack)c.getSource()).m_288197_(() -> Component.m_237110_((String)"cinebloco.cmd.whitelist.list", (Object[])new Object[]{state, l.size(), String.join((CharSequence)", ", l)}), false);
        return l.size();
    }

    private static int add(CommandContext<CommandSourceStack> c) {
        String site = StringArgumentType.getString(c, (String)"site").strip().toLowerCase(Locale.ROOT);
        if (!UrlPolicy.isValidEntry(site)) {
            ((CommandSourceStack)c.getSource()).m_81352_((Component)Component.m_237110_((String)"cinebloco.cmd.whitelist.invalid", (Object[])new Object[]{site}));
            return 0;
        }
        ArrayList<String> l = new ArrayList<String>((Collection)CBConfig.WHITELIST.get());
        if (!l.contains(site)) {
            l.add(site);
        }
        CBConfig.WHITELIST.set(l);
        CBConfig.WHITELIST.save();
        ServerEvents.broadcastPolicy();
        ((CommandSourceStack)c.getSource()).m_288197_(() -> Component.m_237110_((String)"cinebloco.cmd.whitelist.added", (Object[])new Object[]{site}), true);
        return 1;
    }

    private static int remove(CommandContext<CommandSourceStack> c) {
        String site = StringArgumentType.getString(c, (String)"site").strip().toLowerCase(Locale.ROOT);
        ArrayList<String> l = new ArrayList<String>((Collection)CBConfig.WHITELIST.get());
        boolean removed = l.removeIf(s -> s.equalsIgnoreCase(site));
        CBConfig.WHITELIST.set(l);
        CBConfig.WHITELIST.save();
        ServerEvents.broadcastPolicy();
        ((CommandSourceStack)c.getSource()).m_288197_(() -> Component.m_237110_((String)(removed ? "cinebloco.cmd.whitelist.removed" : "cinebloco.cmd.whitelist.missing"), (Object[])new Object[]{site}), true);
        return removed ? 1 : 0;
    }

    private static int toggle(CommandContext<CommandSourceStack> c, boolean on) {
        CBConfig.WHITELIST_ENABLED.set((Object)on);
        CBConfig.WHITELIST_ENABLED.save();
        ServerEvents.broadcastPolicy();
        ((CommandSourceStack)c.getSource()).m_288197_(() -> Component.m_237115_((String)(on ? "cinebloco.cmd.whitelist.on" : "cinebloco.cmd.whitelist.off")).m_130940_(on ? ChatFormatting.GREEN : ChatFormatting.RED), true);
        return 1;
    }

    private static int info(CommandContext<CommandSourceStack> c) throws CommandSyntaxException {
        BlockEntity blockEntity;
        ServerPlayer p = ((CommandSourceStack)c.getSource()).m_81375_();
        Vec3 eye = p.m_146892_();
        Vec3 end = eye.m_82549_(p.m_20154_().m_82490_(32.0));
        BlockHitResult hit = p.m_9236_().m_45547_(new ClipContext(eye, end, ClipContext.Block.OUTLINE, ClipContext.Fluid.NONE, (Entity)p));
        if (hit.m_6662_() != HitResult.Type.BLOCK || !((blockEntity = p.m_9236_().m_7702_(hit.m_82425_())) instanceof ScreenBlockEntity)) {
            ((CommandSourceStack)c.getSource()).m_81352_((Component)Component.m_237115_((String)"cinebloco.cmd.info.none"));
            return 0;
        }
        ScreenBlockEntity be = (ScreenBlockEntity)blockEntity;
        ScreenBlockEntity target = be.controller() != null ? be.controller() : be;
        MediaProgram prog = target.effectiveProgram();
        String source = switch (target.source()) {
            default -> throw new IncompatibleClassChangeError();
            case ScreenBlockEntity.Source.TAPE -> "fita";
            case ScreenBlockEntity.Source.CHANNEL -> "canal " + target.channelId();
            case ScreenBlockEntity.Source.SELF -> "pr\u00f3pria";
        };
        long now = ServerClock.now();
        String url = prog == null || !prog.hasMedia() ? "-" : (prog.currentTitle().isEmpty() ? prog.currentUrl() : prog.currentTitle() + " (" + prog.currentUrl() + ")");
        String item = prog == null ? "-" : prog.index() + 1 + "/" + prog.size();
        String pos = prog == null ? "-" : CBCommands.fmt(prog.position(now));
        String dur = prog == null || prog.effectiveDuration() <= 0L ? "?" : CBCommands.fmt(prog.effectiveDuration());
        String state = prog != null && prog.clock().playing() ? "\u25b6" : "\u23f8";
        ((CommandSourceStack)c.getSource()).m_288197_(() -> Component.m_237110_((String)"cinebloco.cmd.info", (Object[])new Object[]{target.type().id, source, item, url, target.access().ownerName.isEmpty() ? "-" : target.access().ownerName, target.access().mode.name(), pos, dur, state}), false);
        return 1;
    }

    private static int channels(CommandContext<CommandSourceStack> c) {
        Collection<Channel> all = ChannelManager.get(((CommandSourceStack)c.getSource()).m_81377_()).all();
        if (all.isEmpty()) {
            ((CommandSourceStack)c.getSource()).m_288197_(() -> Component.m_237115_((String)"cinebloco.cmd.channel.none"), false);
            return 0;
        }
        for (Channel ch : all) {
            ((CommandSourceStack)c.getSource()).m_288197_(() -> Component.m_237110_((String)"cinebloco.cmd.channel.line", (Object[])new Object[]{ch.id, ch.name, ch.ownerName.isEmpty() ? "-" : ch.ownerName, ch.mode.name(), ch.program.size()}), false);
        }
        return all.size();
    }

    private static int deleteChannel(CommandContext<CommandSourceStack> c) {
        String id = StringArgumentType.getString(c, (String)"id");
        boolean ok = ChannelManager.get(((CommandSourceStack)c.getSource()).m_81377_()).delete(id);
        if (!ok) {
            ((CommandSourceStack)c.getSource()).m_81352_((Component)Component.m_237115_((String)"cinebloco.channel.missing"));
            return 0;
        }
        ((CommandSourceStack)c.getSource()).m_288197_(() -> Component.m_237110_((String)"cinebloco.channel.deleted", (Object[])new Object[]{id}), true);
        return 1;
    }

    private static int giveTape(CommandContext<CommandSourceStack> c) throws CommandSyntaxException {
        ServerPlayer p = ((CommandSourceStack)c.getSource()).m_81375_();
        ArrayList<TapeLootModifier.Recording> all = new ArrayList<TapeLootModifier.Recording>();
        for (String line : (List)CBConfig.TAPE_RECORDINGS.get()) {
            TapeLootModifier.Recording r = TapeLootModifier.Recording.parse(line);
            if (r == null) continue;
            all.add(r);
        }
        if (all.isEmpty()) {
            ((CommandSourceStack)c.getSource()).m_81352_((Component)Component.m_237115_((String)"cinebloco.cmd.tape.none"));
            return 0;
        }
        ItemStack stack = TapeLootModifier.recorded((TapeLootModifier.Recording)all.get(p.m_217043_().m_188503_(all.size())));
        Component name = stack.m_41786_();
        if (!p.m_150109_().m_36054_(stack)) {
            p.m_36176_(stack, false);
        }
        ((CommandSourceStack)c.getSource()).m_288197_(() -> Component.m_237110_((String)"cinebloco.cmd.tape.given", (Object[])new Object[]{name}), false);
        return 1;
    }

    private static String fmt(long ms) {
        long s = ms / 1000L;
        return String.format(Locale.ROOT, "%d:%02d", s / 60L, s % 60L);
    }
}

