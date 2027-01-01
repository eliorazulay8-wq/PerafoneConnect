/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  javax.annotation.Nullable
 *  net.minecraft.client.Minecraft
 *  net.minecraft.world.phys.Vec3
 *  net.minecraftforge.fml.loading.FMLPaths
 */
package dev.cinebloco.client.media;

import dev.cinebloco.block.ScreenBlockEntity;
import dev.cinebloco.client.ClientClock;
import dev.cinebloco.client.ClientMp3s;
import dev.cinebloco.client.media.ImageCache;
import dev.cinebloco.client.media.MediaDevice;
import dev.cinebloco.client.media.MediaProbe;
import dev.cinebloco.client.media.MediaSession;
import dev.cinebloco.client.media.MediaUrls;
import dev.cinebloco.client.media.Mp3Runtime;
import dev.cinebloco.client.media.PhoneRuntime;
import dev.cinebloco.client.media.ScreenRuntime;
import dev.cinebloco.client.media.SourceRef;
import dev.cinebloco.client.media.YtDlp;
import dev.cinebloco.client.vlc.VlcEngine;
import dev.cinebloco.config.CBConfig;
import dev.cinebloco.server.ServerClock;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import javax.annotation.Nullable;
import net.minecraft.client.Minecraft;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.fml.loading.FMLPaths;

public final class MediaManager {
    private static final int MAX_SOUNDS = 5;
    private static final int MAX_AUDIO_ONLY = 8;
    private static final int IDLE_TICKS = 40;
    private static final int MAX_WARM = 3;
    private static final Set<ScreenBlockEntity> SCREENS = new LinkedHashSet<ScreenBlockEntity>();
    private static final Map<String, MediaSession> SESSIONS = new LinkedHashMap<String, MediaSession>();
    private static final Map<Integer, Mp3Runtime> MP3S = new HashMap<Integer, Mp3Runtime>();
    private static int lastActiveVideos;

    private MediaManager() {
    }

    public static void onScreenLoaded(ScreenBlockEntity be) {
        SCREENS.add(be);
    }

    public static void onScreenUnloaded(ScreenBlockEntity be) {
        SCREENS.remove((Object)be);
        Object object = be.clientData;
        if (object instanceof ScreenRuntime) {
            ScreenRuntime r = (ScreenRuntime)object;
            r.dispose();
        }
        be.clientData = null;
    }

    public static ScreenRuntime runtime(ScreenBlockEntity be) {
        Object object = be.clientData;
        if (object instanceof ScreenRuntime) {
            ScreenRuntime r = (ScreenRuntime)object;
            return r;
        }
        ScreenRuntime r = new ScreenRuntime(be);
        be.clientData = r;
        return r;
    }

    /*
     * WARNING - void declaration
     */
    public static void clientTick() {
        void var8_10;
        Minecraft mc = Minecraft.m_91087_();
        if (mc.f_91073_ == null || mc.f_91074_ == null) {
            if (!SCREENS.isEmpty() || !SESSIONS.isEmpty()) {
                MediaManager.releaseAll();
            }
            return;
        }
        if (mc.m_91091_()) {
            ServerClock.setSingleplayerPaused(mc.m_91104_());
        }
        ImageCache.tick();
        Vec3 cam = mc.f_91063_.m_109153_().m_90583_();
        long serverNow = ClientClock.serverNow();
        ArrayList<PhoneRuntime> screens = new ArrayList<PhoneRuntime>();
        ArrayList<MediaDevice> radios = new ArrayList<MediaDevice>();
        ScreenBlockEntity[] screenBlockEntityArray = (ScreenBlockEntity[])SCREENS.toArray(ScreenBlockEntity[]::new);
        int n = screenBlockEntityArray.length;
        boolean bl = false;
        while (var8_10 < n) {
            ScreenBlockEntity be = screenBlockEntityArray[var8_10];
            if (be.m_58901_() || be.m_58904_() != mc.f_91073_) {
                MediaManager.onScreenUnloaded(be);
            } else {
                ScreenRuntime r = MediaManager.runtime(be);
                r.measure(cam);
                (be.type().audioOnly() ? radios : screens).add(r);
            }
            ++var8_10;
        }
        MediaManager.syncMp3s(mc, cam, radios);
        PhoneRuntime phone = PhoneRuntime.get();
        phone.tickLocal(mc);
        if (phone.program().hasMedia()) {
            phone.measure(cam);
            screens.add(phone);
        } else if (phone.session() != null) {
            phone.dispose();
        }
        for (MediaSession mediaSession : SESSIONS.values()) {
            mediaSession.beginTick();
        }
        for (MediaDevice mediaDevice : screens) {
            MediaManager.join(mediaDevice, false);
        }
        for (MediaDevice mediaDevice : radios) {
            MediaManager.join(mediaDevice, true);
        }
        MediaManager.warmUp();
        int maxVideos = CBConfig.safe(CBConfig.MAX_ACTIVE_VIDEOS, 6);
        ArrayList<MediaSession> arrayList = new ArrayList<MediaSession>();
        ArrayList<MediaSession> audioCands = new ArrayList<MediaSession>();
        for (MediaSession s3 : SESSIONS.values()) {
            if (s3.viewers.isEmpty() || !s3.wantsPlayer()) continue;
            (s3.wantVideo ? arrayList : audioCands).add(s3);
        }
        Comparator<MediaSession> byScore = Comparator.comparingDouble(s -> s.score).reversed();
        arrayList.sort(byScore);
        audioCands.sort(byScore);
        HashSet<MediaSession> allowed = new HashSet<MediaSession>(arrayList.subList(0, Math.min(maxVideos, arrayList.size())));
        allowed.addAll(audioCands.subList(0, Math.min(8, audioCands.size())));
        for (int i = maxVideos; i < Math.min(maxVideos + 3, arrayList.size()); ++i) {
            ((MediaSession)arrayList.get(i)).preResolve();
        }
        ArrayList<MediaDevice> soundCands = new ArrayList<MediaDevice>();
        for (MediaDevice mediaDevice : screens) {
            if (!MediaManager.wantsSound(mediaDevice, allowed)) continue;
            soundCands.add(mediaDevice);
        }
        for (MediaDevice mediaDevice : radios) {
            if (!MediaManager.wantsSound(mediaDevice, allowed)) continue;
            soundCands.add(mediaDevice);
        }
        soundCands.sort(Comparator.comparingDouble(MediaDevice::soundDistance).thenComparingDouble(MediaDevice::distance));
        HashSet<MediaDevice> soundAllowed = new HashSet<MediaDevice>(soundCands.subList(0, Math.min(5, soundCands.size())));
        ArrayList<MediaSession> arrayList2 = new ArrayList<MediaSession>();
        for (MediaSession s4 : allowed) {
            if (!s4.anyVisible && !s4.anyAudible) continue;
            arrayList2.add(s4);
        }
        arrayList2.sort(byScore);
        HashSet warmAllowed = new HashSet(arrayList2.subList(0, Math.min(3, arrayList2.size())));
        Iterator<MediaSession> it = SESSIONS.values().iterator();
        while (it.hasNext()) {
            MediaSession mediaSession = it.next();
            if (mediaSession.viewers.isEmpty()) {
                if (++mediaSession.idleTicks <= 40) continue;
                mediaSession.dispose();
                it.remove();
                continue;
            }
            mediaSession.tick(serverNow, allowed.contains(mediaSession), warmAllowed.contains(mediaSession));
        }
        for (MediaDevice mediaDevice : screens) {
            MediaManager.tickSound(mediaDevice, soundAllowed);
        }
        for (MediaDevice mediaDevice : radios) {
            MediaManager.tickSound(mediaDevice, soundAllowed);
        }
        lastActiveVideos = Math.min(maxVideos, arrayList.size());
    }

    private static void warmUp() {
        boolean vlc = false;
        boolean ytdlp = false;
        for (MediaSession s : SESSIONS.values()) {
            if (s.viewers.isEmpty() || !s.anyInRange) continue;
            String u = s.program.currentUrl();
            if (MediaUrls.guess(u) != MediaUrls.Kind.IMAGE) {
                vlc = true;
            }
            if (!s.needsResolver()) continue;
            ytdlp = true;
        }
        if (vlc && VlcEngine.state() == VlcEngine.State.NOT_STARTED) {
            VlcEngine.startAsync(FMLPaths.GAMEDIR.get());
        }
        if (ytdlp) {
            YtDlp.warmUp();
        }
    }

    private static void join(MediaDevice d, boolean audioOnly) {
        SourceRef ref = d.resolveSource();
        if (ref == null) {
            d.attach(null);
            return;
        }
        MediaSession s = null;
        if (audioOnly) {
            for (MediaSession other : SESSIONS.values()) {
                if (other.viewers.isEmpty() || !other.key.startsWith(ref.base() + "|")) continue;
                s = other;
                break;
            }
        }
        if (s == null) {
            s = SESSIONS.computeIfAbsent(ref.key(), MediaSession::new);
        }
        s.addViewer(d, ref);
        d.attach(s);
    }

    private static boolean wantsSound(MediaDevice d, Set<MediaSession> allowed) {
        MediaSession s = d.session();
        return s != null && allowed.contains(s) && d.audible() && !d.muted();
    }

    private static void tickSound(MediaDevice d, Set<MediaDevice> soundAllowed) {
        MediaSession s = d.session();
        d.sink.tick(s == null ? null : s.video, soundAllowed.contains(d));
    }

    private static void syncMp3s(Minecraft mc, Vec3 cam, List<MediaDevice> radios) {
        long now = System.currentTimeMillis();
        int me = mc.f_91074_.m_19879_();
        for (ClientMp3s.View v : new ArrayList<ClientMp3s.View>(ClientMp3s.all())) {
            if (v.entityId() != me && mc.f_91073_.m_6815_(v.entityId()) == null && now - v.receivedAt() > 10000L) {
                ClientMp3s.remove(v.entityId());
                continue;
            }
            Mp3Runtime r = MP3S.get(v.entityId());
            if (r != null && !r.mp3Id().equals(v.state().id)) {
                r.dispose();
                r = null;
            }
            if (r == null) {
                r = new Mp3Runtime(v);
                MP3S.put(v.entityId(), r);
            }
            r.view = v;
        }
        Iterator<Map.Entry<Integer, Mp3Runtime>> it = MP3S.entrySet().iterator();
        while (it.hasNext()) {
            Map.Entry<Integer, Mp3Runtime> e = it.next();
            if (ClientMp3s.get(e.getKey()) == null) {
                e.getValue().dispose();
                it.remove();
                continue;
            }
            e.getValue().measure(cam);
            radios.add(e.getValue());
        }
    }

    @Nullable
    public static MediaDevice myMp3() {
        Minecraft mc = Minecraft.m_91087_();
        return mc.f_91074_ == null ? null : (MediaDevice)MP3S.get(mc.f_91074_.m_19879_());
    }

    @Nullable
    public static MediaDevice mp3Device(int entityId) {
        return MP3S.get(entityId);
    }

    public static void releaseAll() {
        for (ScreenBlockEntity be : SCREENS) {
            Object object = be.clientData;
            if (object instanceof ScreenRuntime) {
                ScreenRuntime r = (ScreenRuntime)object;
                r.dispose();
            }
            be.clientData = null;
        }
        SCREENS.clear();
        for (Mp3Runtime r : MP3S.values()) {
            r.dispose();
        }
        MP3S.clear();
        PhoneRuntime.get().dispose();
        for (MediaSession s : SESSIONS.values()) {
            s.dispose();
        }
        SESSIONS.clear();
        ImageCache.clear();
        MediaProbe.clear();
        lastActiveVideos = 0;
    }

    public static Collection<ScreenBlockEntity> loaded() {
        return Collections.unmodifiableCollection(SCREENS);
    }

    public static int loadedScreens() {
        return SCREENS.size();
    }

    public static int activeVideos() {
        return lastActiveVideos;
    }

    public static int sessions() {
        return SESSIONS.size();
    }
}

