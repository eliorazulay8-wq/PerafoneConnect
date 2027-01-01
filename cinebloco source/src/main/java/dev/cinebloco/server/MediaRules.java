/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  javax.annotation.Nullable
 *  net.minecraft.server.MinecraftServer
 *  net.minecraft.server.level.ServerPlayer
 *  net.minecraftforge.server.ServerLifecycleHooks
 */
package dev.cinebloco.server;

import dev.cinebloco.config.CBConfig;
import dev.cinebloco.files.FileRef;
import dev.cinebloco.screen.MediaItem;
import dev.cinebloco.security.Permissions;
import dev.cinebloco.security.UrlPolicy;
import dev.cinebloco.server.FileStore;
import java.util.ArrayList;
import java.util.List;
import javax.annotation.Nullable;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.server.ServerLifecycleHooks;

public final class MediaRules {
    private MediaRules() {
    }

    public static boolean bypass(@Nullable ServerPlayer p) {
        return p != null && Permissions.isAdmin(p) && (Boolean)CBConfig.OPS_BYPASS_WHITELIST.get() != false;
    }

    public static UrlPolicy.Check check(String url, @Nullable ServerPlayer by) {
        FileRef file = FileRef.parse(url);
        if (file != null) {
            MinecraftServer srv = by != null ? by.f_8924_ : ServerLifecycleHooks.getCurrentServer();
            boolean ok = srv != null && FileStore.get(srv).has(file);
            return new UrlPolicy.Check(ok ? UrlPolicy.Status.OK : UrlPolicy.Status.FILE_MISSING, file.url(), "");
        }
        return UrlPolicy.check(url, (Boolean)CBConfig.WHITELIST_ENABLED.get(), (List)CBConfig.WHITELIST.get(), MediaRules.bypass(by));
    }

    public static Validated validate(List<MediaItem> items, @Nullable ServerPlayer by) {
        ArrayList<MediaItem> out = new ArrayList<MediaItem>(items.size());
        for (int i = 0; i < items.size(); ++i) {
            MediaItem it = items.get(i);
            if (it == null || it.url().isBlank()) continue;
            UrlPolicy.Check c = MediaRules.check(it.url(), by);
            if (c.status() != UrlPolicy.Status.OK) {
                return new Validated(List.of(), c.status(), i);
            }
            out.add(it.withUrl(c.url()));
        }
        return new Validated(out, null, -1);
    }

    public static List<MediaItem> filter(List<MediaItem> items, @Nullable ServerPlayer by) {
        ArrayList<MediaItem> out = new ArrayList<MediaItem>(items.size());
        for (MediaItem it : items) {
            UrlPolicy.Check c = MediaRules.check(it.url(), by);
            if (c.status() != UrlPolicy.Status.OK) continue;
            out.add(it.withUrl(c.url()));
        }
        return out;
    }

    public record Validated(List<MediaItem> items, @Nullable UrlPolicy.Status error, int errorIndex) {
        public boolean ok() {
            return this.error == null;
        }
    }
}

