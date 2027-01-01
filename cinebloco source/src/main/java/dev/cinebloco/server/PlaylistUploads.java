/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  javax.annotation.Nullable
 *  net.minecraft.server.level.ServerPlayer
 */
package dev.cinebloco.server;

import dev.cinebloco.screen.MediaItem;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import javax.annotation.Nullable;
import net.minecraft.server.level.ServerPlayer;

public final class PlaylistUploads {
    private static final long EXPIRE_MS = 30000L;
    private static final Map<UUID, Pending> PENDING = new HashMap<UUID, Pending>();

    private PlaylistUploads() {
    }

    @Nullable
    public static List<MediaItem> accept(ServerPlayer p, long id, int part, int parts, List<MediaItem> items) {
        if (parts < 1 || parts > 64 || part < 0 || part >= parts) {
            return null;
        }
        UUID who = p.m_20148_();
        long now = System.currentTimeMillis();
        Pending pd = PENDING.get(who);
        if (pd == null || pd.id != id || pd.parts != parts || now - pd.createdAt > 30000L) {
            pd = new Pending(id, parts);
            PENDING.put(who, pd);
        }
        if (pd.got.get(part) == null) {
            pd.items += items.size();
            if (pd.items > 500) {
                PENDING.remove(who);
                return null;
            }
            pd.got.set(part, List.copyOf(items));
            ++pd.received;
        }
        if (pd.received < pd.parts) {
            return null;
        }
        PENDING.remove(who);
        ArrayList<MediaItem> all = new ArrayList<MediaItem>(pd.items);
        for (List<MediaItem> chunk : pd.got) {
            all.addAll(chunk);
        }
        return all;
    }

    public static void forget(ServerPlayer p) {
        PENDING.remove(p.m_20148_());
    }

    private static final class Pending {
        final long id;
        final int parts;
        final List<List<MediaItem>> got;
        final long createdAt = System.currentTimeMillis();
        int received;
        int items;

        Pending(long id, int parts) {
            this.id = id;
            this.parts = parts;
            this.got = new ArrayList<List<MediaItem>>(parts);
            for (int i = 0; i < parts; ++i) {
                this.got.add(null);
            }
        }
    }
}

