/*
 * Decompiled with CFR 0.152.
 */
package dev.cinebloco.server;

public final class ServerClock {
    private static volatile long pausedTotalMs = 0L;
    private static volatile long pausedSinceMs = 0L;

    private ServerClock() {
    }

    public static long now() {
        long wall = System.currentTimeMillis();
        long since = pausedSinceMs;
        long paused = pausedTotalMs + (since != 0L ? wall - since : 0L);
        return wall - paused;
    }

    public static synchronized void setSingleplayerPaused(boolean paused) {
        long wall = System.currentTimeMillis();
        if (paused && pausedSinceMs == 0L) {
            pausedSinceMs = wall;
        } else if (!paused && pausedSinceMs != 0L) {
            pausedTotalMs += wall - pausedSinceMs;
            pausedSinceMs = 0L;
        }
    }

    public static boolean isSingleplayerPaused() {
        return pausedSinceMs != 0L;
    }
}

