/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  javax.annotation.Nullable
 *  net.minecraft.nbt.CompoundTag
 *  net.minecraft.nbt.ListTag
 *  net.minecraft.nbt.Tag
 */
package dev.cinebloco.screen;

import dev.cinebloco.screen.AccessMode;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.UUID;
import javax.annotation.Nullable;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;

public final class ScreenAccess {
    public static final int MAX_TRUSTED = 32;
    @Nullable
    public UUID owner;
    public String ownerName = "";
    public AccessMode mode = AccessMode.SO_CONTROLE;
    public final Map<UUID, String> trusted = new LinkedHashMap<UUID, String>();

    public boolean isOwner(UUID id) {
        return this.owner != null && this.owner.equals(id);
    }

    public boolean isTrusted(UUID id) {
        return this.isOwner(id) || this.trusted.containsKey(id);
    }

    public CompoundTag save(CompoundTag t) {
        if (this.owner != null) {
            t.m_128362_("owner", this.owner);
            t.m_128359_("ownerName", this.ownerName);
        }
        t.m_128344_("mode", (byte)this.mode.ordinal());
        ListTag list = new ListTag();
        this.trusted.forEach((id, name) -> {
            CompoundTag e = new CompoundTag();
            e.m_128362_("id", id);
            e.m_128359_("name", name);
            list.add((Object)e);
        });
        t.m_128365_("trusted", (Tag)list);
        return t;
    }

    public ScreenAccess load(CompoundTag t) {
        this.owner = t.m_128403_("owner") ? t.m_128342_("owner") : null;
        this.ownerName = t.m_128461_("ownerName");
        this.mode = t.m_128441_("mode") ? AccessMode.byIndex(t.m_128445_("mode")) : AccessMode.SO_CONTROLE;
        this.trusted.clear();
        ListTag list = t.m_128437_("trusted", 10);
        for (int i = 0; i < list.size() && i < 32; ++i) {
            CompoundTag e = list.m_128728_(i);
            if (!e.m_128403_("id")) continue;
            this.trusted.put(e.m_128342_("id"), e.m_128461_("name"));
        }
        return this;
    }
}

