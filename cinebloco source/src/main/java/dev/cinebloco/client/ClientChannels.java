/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  javax.annotation.Nullable
 */
package dev.cinebloco.client;

import dev.cinebloco.channel.Channel;
import dev.cinebloco.channel.Channels;
import dev.cinebloco.net.S2CChannelSync;
import java.util.Collection;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;
import javax.annotation.Nullable;

public final class ClientChannels {
    private static final Map<String, Channel> CHANNELS = new LinkedHashMap<String, Channel>();
    private static int version;

    private ClientChannels() {
    }

    public static void init() {
        Channels.clientLookup = ClientChannels::get;
    }

    public static void apply(S2CChannelSync m) {
        switch (m.op()) {
            case RESET: {
                CHANNELS.clear();
                break;
            }
            case PUT: {
                Channel c;
                Channel channel = c = m.data() == null ? null : Channel.load(m.data());
                if (c == null) break;
                CHANNELS.put(c.id, c);
                break;
            }
            case REMOVE: {
                CHANNELS.remove(m.id());
            }
        }
        ++version;
    }

    @Nullable
    public static Channel get(String id) {
        return id == null ? null : CHANNELS.get(id);
    }

    public static Collection<Channel> all() {
        return Collections.unmodifiableCollection(CHANNELS.values());
    }

    public static int version() {
        return version;
    }

    public static void reset() {
        CHANNELS.clear();
        ++version;
    }
}

