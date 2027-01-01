/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  javax.annotation.Nullable
 *  net.minecraft.nbt.CompoundTag
 *  net.minecraft.nbt.Tag
 *  net.minecraft.util.Mth
 */
package dev.cinebloco.portable;

import dev.cinebloco.screen.MediaProgram;
import java.util.UUID;
import javax.annotation.Nullable;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.util.Mth;

public final class Mp3State {
    public static final int MIN_RANGE = 4;
    public static final int MAX_RANGE = 32;
    public static final int DEFAULT_RANGE = 12;
    public static final float DEFAULT_VOLUME = 0.7f;
    public final UUID id;
    public MediaProgram program = new MediaProgram();
    public float volume = 0.7f;
    public boolean muted;
    public boolean speaker;
    public int range = 12;
    public int fone = 0;
    public static final int FONE_GRANDE = 0;
    public static final int FONE_COMPACTO = 1;
    public static final int FONE_BUDS = 2;
    public static final int FONES = 3;
    public boolean autoPaused;
    public long lastUsed;

    public Mp3State(UUID id) {
        this.id = id;
    }

    public CompoundTag save(CompoundTag t) {
        t.m_128362_("id", this.id);
        t.m_128365_("programa", (Tag)this.program.save(new CompoundTag()));
        t.m_128350_("volume", this.volume);
        t.m_128379_("mudo", this.muted);
        t.m_128379_("altoFalante", this.speaker);
        t.m_128405_("alcance", this.range);
        t.m_128405_("estiloFone", this.fone);
        t.m_128379_("autoPausa", this.autoPaused);
        t.m_128356_("usado", this.lastUsed);
        return t;
    }

    @Nullable
    public static Mp3State load(CompoundTag t) {
        if (!t.m_128403_("id")) {
            return null;
        }
        Mp3State s = new Mp3State(t.m_128342_("id"));
        s.program = new MediaProgram().load(t.m_128469_("programa"));
        s.volume = t.m_128441_("volume") ? Mth.m_14036_((float)t.m_128457_("volume"), (float)0.0f, (float)1.0f) : 0.7f;
        s.muted = t.m_128471_("mudo");
        s.speaker = t.m_128471_("altoFalante");
        s.range = t.m_128441_("alcance") ? Mth.m_14045_((int)t.m_128451_("alcance"), (int)4, (int)32) : 12;
        s.fone = Mth.m_14045_((int)t.m_128451_("estiloFone"), (int)0, (int)2);
        s.autoPaused = t.m_128471_("autoPausa");
        s.lastUsed = t.m_128454_("usado");
        return s;
    }

    public Mp3State copy(UUID newId) {
        Mp3State c = new Mp3State(newId);
        c.program = this.program.copy();
        c.volume = this.volume;
        c.muted = this.muted;
        c.speaker = this.speaker;
        c.range = this.range;
        c.fone = this.fone;
        c.lastUsed = this.lastUsed;
        return c;
    }
}

