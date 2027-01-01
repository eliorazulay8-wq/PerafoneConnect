/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  javax.annotation.Nullable
 *  net.minecraft.server.level.ServerLevel
 *  net.minecraft.world.level.Level
 */
package dev.cinebloco.channel;

import dev.cinebloco.channel.Channel;
import dev.cinebloco.channel.ChannelManager;
import java.util.function.Function;
import javax.annotation.Nullable;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;

public final class Channels {
    public static volatile Function<String, Channel> clientLookup = id -> null;

    private Channels() {
    }

    @Nullable
    public static Channel find(@Nullable Level level, String id) {
        if (level == null || id == null || id.isEmpty()) {
            return null;
        }
        if (level instanceof ServerLevel) {
            ServerLevel sl = (ServerLevel)level;
            return ChannelManager.get(sl.m_7654_()).get(id);
        }
        return clientLookup.apply(id);
    }
}

