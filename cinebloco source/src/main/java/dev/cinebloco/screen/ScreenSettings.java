/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.nbt.CompoundTag
 *  net.minecraft.nbt.Tag
 *  net.minecraft.network.FriendlyByteBuf
 *  net.minecraft.util.Mth
 */
package dev.cinebloco.screen;

import dev.cinebloco.screen.AudioMode;
import dev.cinebloco.screen.FitMode;
import dev.cinebloco.screen.RetroFilter;
import dev.cinebloco.screen.ScreenType;
import dev.cinebloco.screen.SoundZone;
import dev.cinebloco.screen.TvTamanho;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.util.Mth;

public final class ScreenSettings {
    public static final int MAX_URL_LENGTH = 2048;
    public static final int MAX_NAME = 32;
    public static final float MIN_PROJECTION = 0.1f;
    public String name = "";
    public float width = 1.0f;
    public float height = 1.0f;
    public float offsetX = 0.0f;
    public float offsetY = 0.0f;
    public float rotation = 0.0f;
    public float projectionDistance = 6.0f;
    public boolean autoFoco = true;
    public FitMode fit = FitMode.AJUSTAR;
    public float brightness = 1.0f;
    public float opacity = 1.0f;
    public boolean smooth = true;
    public boolean flipX = false;
    public boolean flipY = false;
    public boolean showFrame = true;
    public boolean bothSides = false;
    public int renderDistance = 64;
    public RetroFilter retroFilter = RetroFilter.NENHUM;
    public float volume = 0.8f;
    public int audioRange = 24;
    public AudioMode audioMode = AudioMode.ESPACIAL;
    public boolean muted = false;
    public SoundZone zone = new SoundZone();

    public static ScreenSettings defaultsFor(ScreenType type) {
        ScreenSettings s = new ScreenSettings();
        if (type.resizable()) {
            s.width = type.defaultWidth;
            s.height = type.defaultHeight;
        }
        if (type == ScreenType.TV) {
            s.width = s.height = TvTamanho.padrao();
        }
        if (type.audioOnly()) {
            s.audioRange = 32;
        }
        if (type == ScreenType.TV_CRT) {
            s.retroFilter = RetroFilter.VHS;
        }
        return s;
    }

    public ScreenSettings copy() {
        ScreenSettings c = new ScreenSettings();
        c.load(this.save(new CompoundTag()));
        return c;
    }

    public ScreenSettings sanitize(ScreenType type, Limits l) {
        this.width = ScreenSettings.clampF(this.width, 0.25f, l.maxWidth(), type.defaultWidth > 0.0f ? type.defaultWidth : 1.0f);
        this.height = ScreenSettings.clampF(this.height, 0.25f, l.maxHeight(), type.defaultHeight > 0.0f ? type.defaultHeight : 1.0f);
        this.offsetX = ScreenSettings.clampF(this.offsetX, -l.maxWidth(), l.maxWidth(), 0.0f);
        this.offsetY = ScreenSettings.clampF(this.offsetY, -l.maxHeight(), l.maxHeight(), 0.0f);
        this.rotation = Float.isFinite(this.rotation) ? Mth.m_14177_((float)this.rotation) : 0.0f;
        this.projectionDistance = ScreenSettings.clampF(this.projectionDistance, 0.1f, l.maxProjection(), 6.0f);
        this.brightness = ScreenSettings.clampF(this.brightness, 0.05f, 1.0f, 1.0f);
        this.opacity = ScreenSettings.clampF(this.opacity, 0.05f, 1.0f, 1.0f);
        this.renderDistance = Mth.m_14045_((int)this.renderDistance, (int)8, (int)Math.max(8, l.maxRenderDistance()));
        this.volume = ScreenSettings.clampF(this.volume, 0.0f, 1.0f, 0.8f);
        this.audioRange = Mth.m_14045_((int)this.audioRange, (int)2, (int)Math.max(2, l.maxAudioRange()));
        if (this.zone == null) {
            this.zone = new SoundZone();
        }
        this.zone.sanitize(l.maxAudioRange());
        if (this.fit == null) {
            this.fit = FitMode.AJUSTAR;
        }
        if (this.audioMode == null) {
            this.audioMode = AudioMode.ESPACIAL;
        }
        if (this.retroFilter == null) {
            this.retroFilter = RetroFilter.NENHUM;
        }
        this.name = ScreenSettings.cleanName(this.name);
        if (type == ScreenType.TV) {
            this.width = this.height = TvTamanho.ajustar(this.width);
            this.offsetX = 0.0f;
            this.offsetY = 0.0f;
            this.rotation = 0.0f;
        } else if (!type.resizable()) {
            this.width = 1.0f;
            this.height = 1.0f;
            this.offsetX = 0.0f;
            this.offsetY = 0.0f;
        }
        return this;
    }

    public static String cleanName(String raw) {
        if (raw == null) {
            return "";
        }
        StringBuilder b = new StringBuilder();
        for (int i = 0; i < raw.length(); ++i) {
            char c = raw.charAt(i);
            if (c == '\u00a7') {
                ++i;
                continue;
            }
            if (Character.isISOControl(c)) continue;
            b.append(Character.isWhitespace(c) ? (char)' ' : (char)c);
        }
        String n = b.toString().strip().replaceAll(" {2,}", " ");
        return n.length() > 32 ? n.substring(0, 32).strip() : n;
    }

    private static float clampF(float v, float min, float max, float fallback) {
        if (!Float.isFinite(v)) {
            return fallback;
        }
        return Mth.m_14036_((float)v, (float)min, (float)max);
    }

    public CompoundTag save(CompoundTag t) {
        t.m_128350_("w", this.width);
        t.m_128350_("h", this.height);
        t.m_128350_("ox", this.offsetX);
        t.m_128350_("oy", this.offsetY);
        t.m_128350_("rot", this.rotation);
        t.m_128350_("proj", this.projectionDistance);
        if (!this.autoFoco) {
            t.m_128379_("foco", false);
        }
        t.m_128344_("fit", (byte)this.fit.ordinal());
        t.m_128350_("bright", this.brightness);
        t.m_128350_("alpha", this.opacity);
        t.m_128379_("smooth", this.smooth);
        t.m_128379_("flipX", this.flipX);
        t.m_128379_("flipY", this.flipY);
        t.m_128379_("frame", this.showFrame);
        t.m_128379_("both", this.bothSides);
        t.m_128405_("render", this.renderDistance);
        t.m_128344_("retro", (byte)this.retroFilter.ordinal());
        t.m_128350_("vol", this.volume);
        t.m_128405_("range", this.audioRange);
        t.m_128344_("amode", (byte)this.audioMode.ordinal());
        t.m_128379_("muted", this.muted);
        t.m_128365_("zona", (Tag)this.zone.save(new CompoundTag()));
        if (!this.name.isEmpty()) {
            t.m_128359_("nome", this.name);
        }
        return t;
    }

    public ScreenSettings load(CompoundTag t) {
        this.width = t.m_128441_("w") ? t.m_128457_("w") : this.width;
        this.height = t.m_128441_("h") ? t.m_128457_("h") : this.height;
        this.offsetX = t.m_128457_("ox");
        this.offsetY = t.m_128457_("oy");
        this.rotation = t.m_128457_("rot");
        this.projectionDistance = t.m_128441_("proj") ? t.m_128457_("proj") : this.projectionDistance;
        this.autoFoco = !t.m_128441_("foco") || t.m_128471_("foco");
        this.fit = FitMode.byIndex(t.m_128445_("fit"));
        this.brightness = t.m_128441_("bright") ? t.m_128457_("bright") : 1.0f;
        this.opacity = t.m_128441_("alpha") ? t.m_128457_("alpha") : 1.0f;
        this.smooth = !t.m_128441_("smooth") || t.m_128471_("smooth");
        this.flipX = t.m_128471_("flipX");
        this.flipY = t.m_128471_("flipY");
        this.showFrame = !t.m_128441_("frame") || t.m_128471_("frame");
        this.bothSides = t.m_128471_("both");
        this.renderDistance = t.m_128441_("render") ? t.m_128451_("render") : this.renderDistance;
        this.retroFilter = t.m_128441_("retro") ? RetroFilter.byIndex(t.m_128445_("retro")) : this.retroFilter;
        this.volume = t.m_128441_("vol") ? t.m_128457_("vol") : this.volume;
        this.audioRange = t.m_128441_("range") ? t.m_128451_("range") : this.audioRange;
        this.audioMode = AudioMode.byIndex(t.m_128445_("amode"));
        this.muted = t.m_128471_("muted");
        this.zone = t.m_128441_("zona") ? SoundZone.load(t.m_128469_("zona")) : new SoundZone();
        this.name = t.m_128461_("nome");
        return this;
    }

    public void write(FriendlyByteBuf b) {
        b.writeFloat(this.width);
        b.writeFloat(this.height);
        b.writeFloat(this.offsetX);
        b.writeFloat(this.offsetY);
        b.writeFloat(this.rotation);
        b.writeFloat(this.projectionDistance);
        b.writeBoolean(this.autoFoco);
        b.writeByte(this.fit.ordinal());
        b.writeFloat(this.brightness);
        b.writeFloat(this.opacity);
        b.writeBoolean(this.smooth);
        b.writeBoolean(this.flipX);
        b.writeBoolean(this.flipY);
        b.writeBoolean(this.showFrame);
        b.writeBoolean(this.bothSides);
        b.m_130130_(this.renderDistance);
        b.writeByte(this.retroFilter.ordinal());
        b.writeFloat(this.volume);
        b.m_130130_(this.audioRange);
        b.writeByte(this.audioMode.ordinal());
        b.writeBoolean(this.muted);
        this.zone.write(b);
        b.m_130072_(this.name, 128);
    }

    public static ScreenSettings read(FriendlyByteBuf b) {
        ScreenSettings s = new ScreenSettings();
        s.width = b.readFloat();
        s.height = b.readFloat();
        s.offsetX = b.readFloat();
        s.offsetY = b.readFloat();
        s.rotation = b.readFloat();
        s.projectionDistance = b.readFloat();
        s.autoFoco = b.readBoolean();
        s.fit = FitMode.byIndex(b.readByte());
        s.brightness = b.readFloat();
        s.opacity = b.readFloat();
        s.smooth = b.readBoolean();
        s.flipX = b.readBoolean();
        s.flipY = b.readBoolean();
        s.showFrame = b.readBoolean();
        s.bothSides = b.readBoolean();
        s.renderDistance = b.m_130242_();
        s.retroFilter = RetroFilter.byIndex(b.readByte());
        s.volume = b.readFloat();
        s.audioRange = b.m_130242_();
        s.audioMode = AudioMode.byIndex(b.readByte());
        s.muted = b.readBoolean();
        s.zone = SoundZone.read(b);
        s.name = b.m_130136_(128);
        return s;
    }

    public record Limits(float maxWidth, float maxHeight, float maxProjection, int maxRenderDistance, int maxAudioRange) {
        public static final Limits SAFE_DEFAULT = new Limits(32.0f, 32.0f, 32.0f, 128, 96);
    }
}

