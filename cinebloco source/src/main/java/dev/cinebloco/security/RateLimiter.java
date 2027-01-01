/*
 * Decompiled with CFR 0.152.
 */
package dev.cinebloco.security;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public final class RateLimiter {
    private final Map<UUID, Bucket> buckets = new ConcurrentHashMap<UUID, Bucket>();

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    public boolean tryAcquire(UUID player, int perSecond) {
        Bucket b;
        long now = System.nanoTime();
        Bucket bucket = b = this.buckets.computeIfAbsent(player, k -> {
            Bucket nb = new Bucket();
            nb.tokens = perSecond;
            nb.lastNanos = now;
            return nb;
        });
        synchronized (bucket) {
            double elapsed = (double)(now - b.lastNanos) / 1.0E9;
            b.lastNanos = now;
            b.tokens = Math.min((double)perSecond, b.tokens + elapsed * (double)perSecond);
            if (b.tokens >= 1.0) {
                b.tokens -= 1.0;
                return true;
            }
            return false;
        }
    }

    public void forget(UUID player) {
        this.buckets.remove(player);
    }

    public void clear() {
        this.buckets.clear();
    }

    private static final class Bucket {
        double tokens;
        long lastNanos;

        private Bucket() {
        }
    }
}

