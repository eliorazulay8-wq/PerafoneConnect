/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  javax.annotation.Nullable
 *  net.minecraft.client.Minecraft
 *  net.minecraft.client.gui.Font
 *  net.minecraft.client.gui.GuiGraphics
 *  net.minecraft.client.gui.screens.ChatScreen
 *  net.minecraft.network.chat.Component
 */
package dev.cinebloco.client.gui.player;

import dev.cinebloco.client.ClientClock;
import dev.cinebloco.client.ClientMp3s;
import dev.cinebloco.client.gui.Anim;
import dev.cinebloco.client.gui.Draw;
import dev.cinebloco.client.gui.UiTheme;
import dev.cinebloco.client.gui.player.Covers;
import dev.cinebloco.client.gui.player.PlayerScreen;
import dev.cinebloco.client.media.MediaDevice;
import dev.cinebloco.client.media.MediaManager;
import dev.cinebloco.client.media.ScreenRuntime;
import dev.cinebloco.client.media.YtDlp;
import dev.cinebloco.client.media.imports.MusicSource;
import dev.cinebloco.config.CBConfig;
import dev.cinebloco.item.Mp3Item;
import dev.cinebloco.portable.Mp3State;
import dev.cinebloco.screen.MediaItem;
import dev.cinebloco.screen.MediaProgram;
import java.util.UUID;
import javax.annotation.Nullable;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.ChatScreen;
import net.minecraft.network.chat.Component;

public final class Mp3Hud {
    private static final int W = 180;
    private static final int H = 44;
    private static final int MARGIN = 6;
    private static final long SHOW_MS = 4000L;
    private static final long TRACK_MS = 6000L;
    private static final long VOLUME_MS = 1600L;
    private static final int TXT = -920587;
    private static final int DIM = -6643284;
    private static final Covers COVERS = new Covers();
    private static final Anim SHOWN = new Anim(9.0f, 0.0f);
    private static final float[] LEVELS = new float[4];
    private static long showUntil;
    private static long volumeAt;
    @Nullable
    private static UUID lastId;
    private static int lastSerial;
    private static boolean lastPlaying;
    private static boolean lastMuted;
    private static boolean lastSpeaker;
    private static float lastVolume;

    private Mp3Hud() {
    }

    public static void tick() {
        boolean playing;
        COVERS.tick();
        ClientMp3s.View v = ClientMp3s.mine();
        long now = System.currentTimeMillis();
        if (v == null) {
            lastId = null;
            return;
        }
        Mp3State st = v.state();
        MediaProgram p = st.program;
        boolean bl = playing = p.hasMedia() && p.clock().playing();
        if (!st.id.equals(lastId)) {
            Mp3Hud.show(now, 6000L);
        } else {
            if (p.serial() != lastSerial) {
                Mp3Hud.show(now, 6000L);
            }
            if (playing != lastPlaying || st.speaker != lastSpeaker) {
                Mp3Hud.show(now, 4000L);
            }
            if (Math.abs(st.volume - lastVolume) > 0.001f || st.muted != lastMuted) {
                Mp3Hud.show(now, 4000L);
                volumeAt = now;
            }
        }
        lastId = st.id;
        lastSerial = p.serial();
        lastPlaying = playing;
        lastMuted = st.muted;
        lastSpeaker = st.speaker;
        lastVolume = st.volume;
    }

    private static void show(long now, long ms) {
        showUntil = Math.max(showUntil, now + ms);
    }

    public static void volumeTouched() {
        long now = System.currentTimeMillis();
        Mp3Hud.show(now, 4000L);
        volumeAt = now;
    }

    public static void reset() {
        COVERS.releaseAll();
        lastId = null;
        showUntil = 0L;
    }

    private static boolean holding(Minecraft mc) {
        return mc.f_91074_ != null && (Mp3Item.is(mc.f_91074_.m_21205_()) || Mp3Item.is(mc.f_91074_.m_21206_()));
    }

    public static void render(GuiGraphics g, float partialTick, int sw, int sh) {
        Minecraft mc = Minecraft.m_91087_();
        ClientMp3s.View v = ClientMp3s.mine();
        CBConfig.Mp3HudMode mode = CBConfig.safe(CBConfig.MP3_HUD, CBConfig.Mp3HudMode.AUTO);
        boolean want = !(v == null || mode == CBConfig.Mp3HudMode.NUNCA || mc.f_91066_.f_92062_ || mc.f_91080_ != null && !(mc.f_91080_ instanceof ChatScreen) || mode != CBConfig.Mp3HudMode.SEMPRE && System.currentTimeMillis() >= showUntil && !Mp3Hud.holding(mc));
        float a = SHOWN.to(want ? 1.0f : 0.0f);
        if (a < 0.02f || v == null) {
            return;
        }
        CBConfig.HudCorner corner = CBConfig.safe(CBConfig.MP3_HUD_CORNER, CBConfig.HudCorner.CIMA_ESQUERDA);
        boolean right = corner == CBConfig.HudCorner.CIMA_DIREITA || corner == CBConfig.HudCorner.BAIXO_DIREITA;
        boolean bottom = corner == CBConfig.HudCorner.BAIXO_ESQUERDA || corner == CBConfig.HudCorner.BAIXO_DIREITA;
        float e = Draw.ease(a);
        float x = right ? (float)(sw - 180 - 6) : 6.0f;
        float y = bottom ? (float)(sh - 44 - 6) : 6.0f;
        int n = right ? 1 : -1;
        g.m_280168_().m_85836_();
        g.m_280168_().m_252880_(x += (float)(n * 192) * (1.0f - e), y, 0.0f);
        Mp3Hud.draw(g, mc.f_91062_, v.state(), a);
        g.m_280168_().m_85849_();
    }

    private static void draw(GuiGraphics g, Font font, Mp3State st, float a) {
        String line2;
        String[] parts;
        MediaProgram p = st.program;
        MediaDevice rt = MediaManager.myMp3();
        MediaItem cur = Mp3Hud.current(p);
        boolean playing = p.hasMedia() && p.clock().playing();
        boolean loading = rt != null && rt.status() == ScreenRuntime.Status.LOADING && playing;
        Draw.shadow(g, 0.0f, 0.0f, 180.0f, 44.0f, 10.0f, 4, Math.round(16.0f * a));
        Draw.round(g, 0.0f, 0.0f, 180.0f, 44.0f, 10.0f, Draw.alpha(-267382250, a), Draw.alpha(-267711473, a));
        Draw.outline(g, 0.0f, 0.0f, 180.0f, 44.0f, 10.0f, 1.0f, Draw.alpha(0x1FFFFFFF, a));
        float cs = 32.0f;
        float cx = 6.0f;
        float cy = 6.0f;
        int alpha = Math.round(255.0f * a);
        COVERS.draw(g, cur == null ? "" : Covers.thumbOf(cur), cx, cy, cs, cs, 7.0f, 128, alpha, UiTheme.Icon.MUSIC, Draw.mix(-15065821, -10777345, 0.18f));
        if (loading) {
            Draw.round(g, cx, cy, cs, cs, 7.0f, Draw.alpha(-1946157056, a));
            Draw.spinner(g, cx + cs / 2.0f, cy + cs / 2.0f, 7.0f, 2.0f, Draw.alpha(-1, a));
        } else if (!playing && cur != null) {
            Draw.round(g, cx, cy, cs, cs, 7.0f, Draw.alpha(0x73000000, a));
            UiTheme.icon(g, UiTheme.Icon.PAUSE, cx + cs / 2.0f - 7.0f, cy + cs / 2.0f - 7.0f, 14.0f, Draw.alpha(-419430401, a));
        }
        float tx = cx + cs + 7.0f;
        int tw = (int)(180.0f - tx - 8.0f);
        UiTheme.icon(g, st.speaker ? UiTheme.Icon.SPEAKER : UiTheme.Icon.HEADPHONES, 163.0f, 5.0f, 11.0f, Draw.alpha(st.speaker ? -10777345 : -6643284, a));
        if (playing && rt != null) {
            boolean real = rt.spectrum(LEVELS);
            Draw.bars(g, 148.0f, 15.0f, 11.0f, 9.0f, 4, 1.2f, Draw.alpha(-10777345, a), (float[])(real ? LEVELS : null), !real);
        }
        String title = (parts = Mp3Hud.split(cur, rt))[0].isEmpty() ? Component.m_237115_((String)"cinebloco.mp3.empty").getString() : parts[0];
        g.m_280056_(font, Draw.ellipsize(font, title, tw - 28), (int)tx, 7, Draw.alpha(-920587, a), false);
        long now = System.currentTimeMillis();
        boolean vol = now - volumeAt < 1600L;
        int sx = (int)tx;
        if (cur != null && !vol) {
            MusicSource src = cur.source().isEmpty() ? MusicSource.detect(cur.url()) : MusicSource.byId(cur.source());
            UiTheme.icon(g, UiTheme.brand(src), sx, 18.0f, 9.0f, Draw.alpha(-1, a));
            sx += 12;
        }
        long dur = rt != null ? rt.durationMs() : p.effectiveDuration();
        long pos = p.hasMedia() ? p.position(ClientClock.serverNow()) : 0L;
        int room = (int)(tx + (float)tw) - sx;
        if (vol) {
            int v = Math.round(st.volume * 100.0f);
            line2 = st.muted ? Component.m_237115_((String)"cinebloco.wheel.mute").getString() : Component.m_237110_((String)"cinebloco.wheel.volume", (Object[])new Object[]{v}).getString();
        } else {
            Object time = dur > 0L ? PlayerScreen.fmt(pos) + " / " + PlayerScreen.fmt(dur) : (dur == 0L && playing ? Component.m_237115_((String)"cinebloco.player.live").getString() : "");
            String who = Draw.ellipsize(font, parts[1], Math.max(20, room - (((String)time).isEmpty() ? 0 : font.m_92895_(" \u00b7 " + (String)time))));
            line2 = ((String)time).isEmpty() ? who : (who.isEmpty() ? time : who + " \u00b7 " + (String)time);
        }
        g.m_280056_(font, Draw.ellipsize(font, line2, room), sx, 19, Draw.alpha(-6643284, a), false);
        float by = 33.0f;
        Draw.round(g, tx, by, tw, 3.0f, 1.5f, Draw.alpha(0x33FFFFFF, a));
        if (vol) {
            int v = Math.round(st.volume * 100.0f);
            if (!st.muted && v > 0) {
                Draw.round(g, tx, by, Math.max(3.0f, (float)(tw * v) / 100.0f), 3.0f, 1.5f, Draw.alpha(-10777345, a));
            }
        } else if (dur > 0L) {
            float frac = Math.max(0.0f, Math.min(1.0f, (float)pos / (float)dur));
            if (frac > 0.0f) {
                Draw.round(g, tx, by, Math.max(3.0f, (float)tw * frac), 3.0f, 1.5f, Draw.alpha(-1, a));
            }
        } else if (dur == 0L && playing) {
            Draw.round(g, tx, by, tw, 3.0f, 1.5f, Draw.alpha(-50340, a * (0.55f + 0.45f * (float)Math.sin((double)now / 320.0))));
        }
    }

    @Nullable
    private static MediaItem current(MediaProgram p) {
        if (!p.hasMedia()) {
            return null;
        }
        int i = p.index();
        return i >= 0 && i < p.items().size() ? p.items().get(i) : null;
    }

    private static String[] split(@Nullable MediaItem it, @Nullable MediaDevice rt) {
        int dash;
        if (it == null) {
            return new String[]{"", ""};
        }
        String t = it.title();
        if (t.isEmpty()) {
            t = YtDlp.knownTitle(it.url());
        }
        if (t.isEmpty() && rt != null) {
            t = rt.title();
        }
        if ((dash = t.lastIndexOf(" \u2014 ")) > 0) {
            return new String[]{t.substring(0, dash), t.substring(dash + 3)};
        }
        if (t.isEmpty()) {
            t = PlayerScreen.pretty(it.url());
        }
        return new String[]{t, PlayerScreen.host(it.url())};
    }

    static {
        lastSerial = Integer.MIN_VALUE;
        lastVolume = -1.0f;
    }
}

