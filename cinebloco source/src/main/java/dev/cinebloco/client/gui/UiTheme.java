/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.mojang.blaze3d.systems.RenderSystem
 *  net.minecraft.client.gui.GuiGraphics
 *  net.minecraft.resources.ResourceLocation
 */
package dev.cinebloco.client.gui;

import com.mojang.blaze3d.systems.RenderSystem;
import dev.cinebloco.CineBloco;
import dev.cinebloco.client.media.imports.MusicSource;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.resources.ResourceLocation;

public final class UiTheme {
    public static final int PANEL = -233630440;
    public static final int PANEL_BORDER = -14012875;
    public static final int HEADER = -15131615;
    public static final int SURFACE = -14670806;
    public static final int SURFACE_HOVER = -14012617;
    public static final int SURFACE_ACTIVE = -13486012;
    public static final int TEXT = -1512723;
    public static final int TEXT_DIM = -6643546;
    public static final int TEXT_OFF = -10525848;
    public static final int SUCCESS = -12723068;
    public static final int DANGER = -42401;
    public static final int WARNING = -19129;
    public static final int ACCENT_MODERN = -10777345;
    public static final int ACCENT_RETRO = -19129;
    public static int accent = -10777345;
    public static final ResourceLocation ICONS = CineBloco.id("textures/gui/icones.png");
    public static final int ICON_COLS = 8;
    public static final int ICON_CELL = 64;
    public static final int ATLAS_W = 512;
    public static final int ATLAS_H = 768;

    private UiTheme() {
    }

    public static void icon(GuiGraphics g, Icon icon, int x, int y, int color) {
        UiTheme.icon(g, icon, x, y, 16.0f, color);
    }

    public static void icon(GuiGraphics g, Icon icon, float x, float y, float size, int color) {
        int u = icon.ordinal() % 8 * 64;
        int v = icon.ordinal() / 8 * 64;
        RenderSystem.enableBlend();
        float a = (float)(color >>> 24 & 0xFF) / 255.0f;
        if (icon.colored()) {
            g.m_280246_(1.0f, 1.0f, 1.0f, a);
        } else {
            g.m_280246_((float)(color >> 16 & 0xFF) / 255.0f, (float)(color >> 8 & 0xFF) / 255.0f, (float)(color & 0xFF) / 255.0f, a);
        }
        g.m_280168_().m_85836_();
        g.m_280168_().m_252880_(x, y, 0.0f);
        g.m_280168_().m_85841_(size / 64.0f, size / 64.0f, 1.0f);
        g.m_280163_(ICONS, 0, 0, (float)u, (float)v, 64, 64, 512, 768);
        g.m_280168_().m_85849_();
        g.m_280246_(1.0f, 1.0f, 1.0f, 1.0f);
    }

    public static Icon brand(MusicSource s) {
        return switch (s) {
            case MusicSource.YOUTUBE -> Icon.B_YOUTUBE;
            case MusicSource.YTMUSIC -> Icon.B_YTMUSIC;
            case MusicSource.SPOTIFY -> Icon.B_SPOTIFY;
            case MusicSource.APPLE -> Icon.B_APPLE;
            case MusicSource.DEEZER -> Icon.B_DEEZER;
            case MusicSource.SOUNDCLOUD -> Icon.B_SOUNDCLOUD;
            case MusicSource.TWITCH -> Icon.B_TWITCH;
            case MusicSource.DIRECT -> Icon.B_FILE;
            default -> Icon.B_WEB;
        };
    }

    public static int brandColor(MusicSource s) {
        return switch (s) {
            case MusicSource.YOUTUBE, MusicSource.YTMUSIC -> -53931;
            case MusicSource.SPOTIFY -> -14756000;
            case MusicSource.APPLE -> -374172;
            case MusicSource.DEEZER -> -6145793;
            case MusicSource.SOUNDCLOUD -> -38374;
            case MusicSource.TWITCH -> -7256321;
            default -> -10777345;
        };
    }

    public static void round(GuiGraphics g, int x, int y, int w, int h, int r, int color) {
        if (w <= 0 || h <= 0) {
            return;
        }
        if ((r = Math.min(r, Math.min(w, h) / 2)) <= 0) {
            g.m_280509_(x, y, x + w, y + h, color);
            return;
        }
        g.m_280509_(x, y + r, x + w, y + h - r, color);
        for (int i = 0; i < r; ++i) {
            int dy = r - i;
            int inset = r - (int)Math.round(Math.sqrt((double)(r * r) - ((double)dy - 0.5) * ((double)dy - 0.5)));
            g.m_280509_(x + inset, y + i, x + w - inset, y + i + 1, color);
            g.m_280509_(x + inset, y + h - 1 - i, x + w - inset, y + h - i, color);
        }
    }

    public static void outline(GuiGraphics g, int x, int y, int w, int h, int r, int color) {
        UiTheme.round(g, x, y, w, h, r, color);
    }

    public static void panel(GuiGraphics g, int x, int y, int w, int h) {
        UiTheme.round(g, x - 3, y - 2, w + 6, h + 6, 8, 0x22000000);
        UiTheme.round(g, x - 2, y - 1, w + 4, h + 4, 7, 0x33000000);
        UiTheme.round(g, x - 1, y - 1, w + 2, h + 2, 6, -14012875);
        UiTheme.round(g, x, y, w, h, 6, -233630440);
    }

    public static int withAlpha(int color, int alpha) {
        return alpha << 24 | color & 0xFFFFFF;
    }

    public static int mix(int a, int b, float t) {
        int aa = a >>> 24;
        int ar = a >> 16 & 0xFF;
        int ag = a >> 8 & 0xFF;
        int ab = a & 0xFF;
        int ba = b >>> 24;
        int br = b >> 16 & 0xFF;
        int bg = b >> 8 & 0xFF;
        int bb = b & 0xFF;
        return (int)((float)aa + (float)(ba - aa) * t) << 24 | (int)((float)ar + (float)(br - ar) * t) << 16 | (int)((float)ag + (float)(bg - ag) * t) << 8 | (int)((float)ab + (float)(bb - ab) * t);
    }

    public static enum Icon {
        PLAY,
        PAUSE,
        STOP,
        RESTART,
        REWIND,
        FORWARD,
        LOOP,
        POWER,
        VOLUME,
        MUTE,
        PASTE,
        CHECK,
        CROSS,
        WARNING,
        LOCK,
        USER,
        FILM,
        IMAGE,
        MUSIC,
        PLUS,
        MINUS,
        TRASH,
        CLOSE,
        GEAR,
        CENTER,
        RATIO,
        EYE,
        REMOTE,
        NEXT,
        PREV,
        SHUFFLE,
        REPEAT,
        REPEAT_ONE,
        UP,
        DOWN,
        CHANNEL,
        TAPE,
        WALL,
        EJECT,
        HEART,
        HEART_FULL,
        HISTORY,
        QUEUE,
        SEARCH,
        LINK,
        BACK,
        DRAG,
        VOL_LOW,
        VOL_HIGH,
        DISC,
        PLAYLIST,
        CLOCK,
        MORE,
        REPLAY10,
        FORWARD10,
        CHAN_UP,
        CHAN_DOWN,
        INFO,
        WHEEL,
        SPARKLE,
        TV,
        RADIO,
        SPEAKER,
        B_YOUTUBE,
        B_YTMUSIC,
        B_SPOTIFY,
        B_APPLE,
        B_DEEZER,
        B_SOUNDCLOUD,
        B_TWITCH,
        B_FILE,
        B_WEB,
        SUN,
        OPACITY,
        MOVE,
        WIDTH,
        HEIGHT,
        FLIP_H,
        FLIP_V,
        RANGE,
        HEADPHONES,
        MP3,
        PENCIL,
        Z_SPHERE,
        Z_BOX,
        Z_CYLINDER,
        CAMERA,
        BRUSH,
        RESIZE,
        ROTATE,
        SOUND_AREA,
        RESET,
        FOLDER,
        UPLOAD,
        USB;


        public boolean colored() {
            return this.name().startsWith("B_");
        }
    }
}

