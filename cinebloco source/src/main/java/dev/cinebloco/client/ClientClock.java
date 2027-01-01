/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.client.Minecraft
 *  net.minecraft.client.multiplayer.PlayerInfo
 */
package dev.cinebloco.client;

import dev.cinebloco.server.ServerClock;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.PlayerInfo;

public final class ClientClock {
    private static final double JUMP_MS = 1500.0;
    private static volatile boolean synced = false;
    private static volatile double offsetMs = 0.0;
    private static int lowStreak;

    private ClientClock() {
    }

    public static synchronized void onSync(long serverNowMs, long arrivedAtMs) {
        double sample = (double)serverNowMs + ClientClock.halfPing() - (double)(arrivedAtMs > 0L ? arrivedAtMs : System.currentTimeMillis());
        double diff = sample - offsetMs;
        if (!synced || diff > 1500.0) {
            offsetMs = sample;
            synced = true;
            lowStreak = 0;
        } else if (diff >= 0.0) {
            offsetMs += diff * 0.7;
            lowStreak = 0;
        } else if (diff < -1500.0) {
            if (++lowStreak >= 2) {
                offsetMs = sample;
                lowStreak = 0;
            }
        } else {
            offsetMs += diff * 0.1;
            lowStreak = 0;
        }
    }

    public static long serverNow() {
        if (ClientClock.integrated()) {
            return ServerClock.now();
        }
        return System.currentTimeMillis() + Math.round(offsetMs);
    }

    public static boolean synced() {
        return synced || ClientClock.integrated();
    }

    public static synchronized void reset() {
        synced = false;
        offsetMs = 0.0;
        lowStreak = 0;
    }

    private static boolean integrated() {
        Minecraft mc = Minecraft.m_91087_();
        return mc != null && mc.m_91091_();
    }

    private static double halfPing() {
        Minecraft mc = Minecraft.m_91087_();
        if (mc.m_91403_() == null || mc.f_91074_ == null) {
            return 0.0;
        }
        PlayerInfo info = mc.m_91403_().m_104949_(mc.f_91074_.m_20148_());
        return info == null ? 0.0 : (double)Math.max(0, Math.min(1000, info.m_105330_())) / 2.0;
    }
}

