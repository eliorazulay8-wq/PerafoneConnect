/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  javax.annotation.Nullable
 *  net.minecraft.nbt.CompoundTag
 *  net.minecraft.nbt.ListTag
 *  net.minecraft.nbt.Tag
 *  net.minecraft.server.MinecraftServer
 *  net.minecraft.server.level.ServerPlayer
 *  net.minecraft.world.level.saveddata.SavedData
 */
package dev.cinebloco.channel;

import dev.cinebloco.channel.Channel;
import dev.cinebloco.net.CBNetwork;
import dev.cinebloco.net.S2CChannelSync;
import dev.cinebloco.screen.MediaProgram;
import dev.cinebloco.server.ServerClock;
import java.util.ArrayList;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.UUID;
import javax.annotation.Nullable;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.saveddata.SavedData;

public final class ChannelManager
extends SavedData {
    public static final int MAX_CHANNELS = 64;
    public static final int MAX_PER_PLAYER = 8;
    private static final String FILE = "cinebloco_canais";
    private final Map<String, Channel> channels = new LinkedHashMap<String, Channel>();

    public static ChannelManager get(MinecraftServer server) {
        return (ChannelManager)server.m_129783_().m_8895_().m_164861_(ChannelManager::load, ChannelManager::new, FILE);
    }

    @Nullable
    public Channel get(String id) {
        return id == null ? null : this.channels.get(id);
    }

    public Collection<Channel> all() {
        return this.channels.values();
    }

    public int countOwnedBy(UUID player) {
        int n = 0;
        for (Channel c : this.channels.values()) {
            if (!c.isOwner(player)) continue;
            ++n;
        }
        return n;
    }

    @Nullable
    public Channel create(String id, String name, @Nullable ServerPlayer owner, MediaProgram initial) {
        if (id == null || this.channels.containsKey(id) || this.channels.size() >= 64) {
            return null;
        }
        Channel c = new Channel(id, name.isBlank() ? id : name, initial);
        if (owner != null) {
            c.owner = owner.m_20148_();
            c.ownerName = owner.m_36316_().getName();
        }
        this.channels.put(id, c);
        this.m_77762_();
        return c;
    }

    public boolean delete(String id) {
        if (this.channels.remove(id) == null) {
            return false;
        }
        this.m_77762_();
        CBNetwork.sendToAll(S2CChannelSync.removed(id));
        return true;
    }

    public void changed(Channel c) {
        this.m_77762_();
        CBNetwork.sendToAll(S2CChannelSync.put(c));
    }

    public void tick() {
        long now = ServerClock.now();
        for (Channel c : this.channels.values()) {
            if (!c.program.tick(now)) continue;
            this.changed(c);
        }
    }

    public void sendAll(ServerPlayer player) {
        CBNetwork.sendTo(player, S2CChannelSync.reset());
        for (Channel c : this.channels.values()) {
            CBNetwork.sendTo(player, S2CChannelSync.put(c));
        }
    }

    @Nullable
    public Channel neighbor(String current, int dir) {
        ArrayList<String> ids = new ArrayList<String>(this.channels.keySet());
        if (ids.isEmpty()) {
            return null;
        }
        int i = ids.indexOf(current);
        int n = i < 0 ? 0 : Math.floorMod(i + dir, ids.size());
        return this.channels.get(ids.get(n));
    }

    public CompoundTag m_7176_(CompoundTag tag) {
        ListTag list = new ListTag();
        for (Channel c : this.channels.values()) {
            list.add((Object)c.save(new CompoundTag()));
        }
        tag.m_128365_("canais", (Tag)list);
        return tag;
    }

    private static ChannelManager load(CompoundTag tag) {
        ChannelManager m = new ChannelManager();
        ListTag list = tag.m_128437_("canais", 10);
        for (int i = 0; i < list.size() && m.channels.size() < 64; ++i) {
            Channel c = Channel.load(list.m_128728_(i));
            if (c == null) continue;
            m.channels.put(c.id, c);
        }
        return m;
    }
}

