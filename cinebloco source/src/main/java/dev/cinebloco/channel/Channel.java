/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  javax.annotation.Nullable
 *  net.minecraft.nbt.CompoundTag
 *  net.minecraft.nbt.Tag
 */
package dev.cinebloco.channel;

import dev.cinebloco.screen.AccessMode;
import dev.cinebloco.screen.MediaProgram;
import java.util.Locale;
import java.util.UUID;
import java.util.regex.Pattern;
import javax.annotation.Nullable;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;

public final class Channel {
    private static final Pattern ID = Pattern.compile("[a-z0-9_-]{1,24}");
    public final String id;
    public String name;
    @Nullable
    public UUID owner;
    public String ownerName = "";
    public AccessMode mode = AccessMode.SO_CONTROLE;
    public final MediaProgram program;

    public Channel(String id, String name, MediaProgram program) {
        this.id = id;
        this.name = name;
        this.program = program;
    }

    @Nullable
    public static String normalizeId(String raw) {
        if (raw == null) {
            return null;
        }
        String s = raw.strip().toLowerCase(Locale.ROOT).replace(' ', '-');
        StringBuilder b = new StringBuilder();
        for (char c : s.toCharArray()) {
            if (!(c >= 'a' && c <= 'z' || c >= '0' && c <= '9' || c == '-') && c != '_') continue;
            b.append(c);
        }
        String id = b.length() > 24 ? b.substring(0, 24) : b.toString();
        return ID.matcher(id).matches() ? id : null;
    }

    public static String cleanName(String raw) {
        String s = raw == null ? "" : raw.strip();
        return s.length() > 32 ? s.substring(0, 32) : s;
    }

    public boolean isOwner(UUID id) {
        return this.owner != null && this.owner.equals(id);
    }

    public CompoundTag save(CompoundTag t) {
        t.m_128359_("id", this.id);
        t.m_128359_("name", this.name);
        if (this.owner != null) {
            t.m_128362_("owner", this.owner);
        }
        t.m_128359_("ownerName", this.ownerName);
        t.m_128344_("mode", (byte)this.mode.ordinal());
        t.m_128365_("program", (Tag)this.program.save(new CompoundTag()));
        return t;
    }

    @Nullable
    public static Channel load(CompoundTag t) {
        String id = Channel.normalizeId(t.m_128461_("id"));
        if (id == null) {
            return null;
        }
        Channel c = new Channel(id, Channel.cleanName(t.m_128461_("name")), new MediaProgram().load(t.m_128469_("program")));
        c.owner = t.m_128403_("owner") ? t.m_128342_("owner") : null;
        c.ownerName = t.m_128461_("ownerName");
        c.mode = AccessMode.byIndex(t.m_128445_("mode"));
        return c;
    }
}

