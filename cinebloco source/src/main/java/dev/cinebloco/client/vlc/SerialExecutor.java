/*
 * Decompiled with CFR 0.152.
 */
package dev.cinebloco.client.vlc;

import java.util.ArrayDeque;
import java.util.Queue;
import java.util.concurrent.Executor;

final class SerialExecutor
implements Executor {
    private final Executor backing;
    private final Queue<Runnable> tasks = new ArrayDeque<Runnable>();
    private Runnable active;

    SerialExecutor(Executor backing) {
        this.backing = backing;
    }

    @Override
    public synchronized void execute(Runnable r) {
        this.tasks.add(() -> {
            try {
                r.run();
            }
            finally {
                this.scheduleNext();
            }
        });
        if (this.active == null) {
            this.scheduleNext();
        }
    }

    private synchronized void scheduleNext() {
        this.active = this.tasks.poll();
        if (this.active != null) {
            this.backing.execute(this.active);
        }
    }

    synchronized int pending() {
        return this.tasks.size() + (this.active != null ? 1 : 0);
    }
}

