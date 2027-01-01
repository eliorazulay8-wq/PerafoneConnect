/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.mojang.brigadier.CommandDispatcher
 *  net.minecraft.commands.CommandSourceStack
 *  net.minecraft.server.MinecraftServer
 *  net.minecraft.server.level.ServerPlayer
 *  net.minecraft.world.entity.player.Player
 *  net.minecraftforge.event.RegisterCommandsEvent
 *  net.minecraftforge.event.TickEvent$Phase
 *  net.minecraftforge.event.TickEvent$ServerTickEvent
 *  net.minecraftforge.event.entity.player.PlayerEvent$PlayerChangedDimensionEvent
 *  net.minecraftforge.event.entity.player.PlayerEvent$PlayerLoggedInEvent
 *  net.minecraftforge.event.entity.player.PlayerEvent$PlayerLoggedOutEvent
 *  net.minecraftforge.event.entity.player.PlayerEvent$PlayerRespawnEvent
 *  net.minecraftforge.event.entity.player.PlayerEvent$StartTracking
 *  net.minecraftforge.event.server.ServerStartedEvent
 *  net.minecraftforge.event.server.ServerStoppedEvent
 *  net.minecraftforge.eventbus.api.SubscribeEvent
 *  net.minecraftforge.server.ServerLifecycleHooks
 */
package dev.cinebloco.server;

import com.mojang.brigadier.CommandDispatcher;
import dev.cinebloco.channel.ChannelManager;
import dev.cinebloco.config.CBConfig;
import dev.cinebloco.net.C2SFoco;
import dev.cinebloco.net.CBNetwork;
import dev.cinebloco.net.S2CClockSync;
import dev.cinebloco.net.S2CPolicySync;
import dev.cinebloco.net.ServerGuard;
import dev.cinebloco.portable.PortableManager;
import dev.cinebloco.server.CBCommands;
import dev.cinebloco.phone.PhoneCommands;
import dev.cinebloco.server.FileStore;
import dev.cinebloco.server.MediaRules;
import dev.cinebloco.server.PlaylistUploads;
import dev.cinebloco.server.ServerClock;
import java.util.ArrayList;
import java.util.Collection;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.event.RegisterCommandsEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.event.server.ServerStartedEvent;
import net.minecraftforge.event.server.ServerStoppedEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.server.ServerLifecycleHooks;

public final class ServerEvents {
    private static final int HEARTBEAT_TICKS = 40;
    private static int tick;

    private ServerEvents() {
    }

    @SubscribeEvent
    public static void onServerTick(TickEvent.ServerTickEvent e) {
        if (e.phase != TickEvent.Phase.END) {
            return;
        }
        if (++tick % 40 == 0 && e.getServer().m_7416_() > 0) {
            CBNetwork.sendToAll(new S2CClockSync(ServerClock.now()));
        }
        if (tick % 2 == 0) {
            ChannelManager.get(e.getServer()).tick();
        }
        if (tick % 10 == 0 && e.getServer().m_7416_() > 0) {
            PortableManager.get(e.getServer()).tick(e.getServer());
        }
    }

    @SubscribeEvent
    public static void onLogin(PlayerEvent.PlayerLoggedInEvent e) {
        Player player = e.getEntity();
        if (player instanceof ServerPlayer) {
            ServerPlayer sp = (ServerPlayer)player;
            CBNetwork.sendTo(sp, new S2CClockSync(ServerClock.now()));
            CBNetwork.sendTo(sp, ServerEvents.policyPacket(sp));
            ChannelManager.get(sp.f_8924_).sendAll(sp);
        }
    }

    @SubscribeEvent
    public static void onLogout(PlayerEvent.PlayerLoggedOutEvent e) {
        Player player = e.getEntity();
        if (player instanceof ServerPlayer) {
            ServerPlayer sp = (ServerPlayer)player;
            PortableManager.get(sp.f_8924_).onLogout(sp);
            C2SFoco.esquecer(sp);
            ServerGuard.forget(sp);
            PlaylistUploads.forget(sp);
            FileStore.get(sp.f_8924_).forget(sp);
        }
    }

    @SubscribeEvent
    public static void onServerStarted(ServerStartedEvent e) {
        FileStore.get(e.getServer());
    }

    @SubscribeEvent
    public static void onServerStopped(ServerStoppedEvent e) {
        FileStore.stopped(e.getServer());
    }

    @SubscribeEvent
    public static void onStartTracking(PlayerEvent.StartTracking e) {
        Player player = e.getEntity();
        if (player instanceof ServerPlayer) {
            ServerPlayer watcher = (ServerPlayer)player;
            player = e.getTarget();
            if (player instanceof ServerPlayer) {
                ServerPlayer carrier = (ServerPlayer)player;
                PortableManager.get(watcher.f_8924_).onStartTracking(watcher, carrier);
                C2SFoco.aoComecarAVer(watcher, carrier);
            }
        }
    }

    @SubscribeEvent
    public static void onRespawn(PlayerEvent.PlayerRespawnEvent e) {
        Player player = e.getEntity();
        if (player instanceof ServerPlayer) {
            ServerPlayer sp = (ServerPlayer)player;
            PortableManager.get(sp.f_8924_).resend(sp);
        }
    }

    @SubscribeEvent
    public static void onDimension(PlayerEvent.PlayerChangedDimensionEvent e) {
        Player player = e.getEntity();
        if (player instanceof ServerPlayer) {
            ServerPlayer sp = (ServerPlayer)player;
            PortableManager.get(sp.f_8924_).resend(sp);
        }
    }

    @SubscribeEvent
    public static void onCommands(RegisterCommandsEvent e) {
        CBCommands.register((CommandDispatcher<CommandSourceStack>)e.getDispatcher());
        PhoneCommands.register(e.getDispatcher());
    }

    public static S2CPolicySync policyPacket(ServerPlayer p) {
        int files = CBConfig.FILES_WHO.get() == CBConfig.FileSenders.NINGUEM ? 0 : (FileStore.canSend(p) ? 2 : 1);
        boolean lista = (Boolean)CBConfig.WHITELIST_ENABLED.get() != false && !MediaRules.bypass(p);
        return new S2CPolicySync(lista, new ArrayList<String>((Collection)CBConfig.WHITELIST.get()), files, FileStore.maxFileBytes());
    }

    public static void broadcastPolicy() {
        MinecraftServer srv = ServerLifecycleHooks.getCurrentServer();
        if (srv == null) {
            return;
        }
        for (ServerPlayer p : srv.m_6846_().m_11314_()) {
            CBNetwork.sendTo(p, ServerEvents.policyPacket(p));
        }
    }
}

