/*
 * Decompiled with CFR 0.152.
 */
package dev.cinebloco.client.gui;

public final class Anim {
    private float value;
    private long last;
    private boolean started;
    private final float speed;

    public Anim(float speed) {
        this.speed = speed;
    }

    public Anim(float speed, float initial) {
        this(speed);
        this.value = initial;
        this.started = true;
        this.last = System.nanoTime();
    }

    public float to(float target) {
        long now = System.nanoTime();
        if (!this.started) {
            this.started = true;
            this.value = target;
        } else {
            float dt = Math.min(0.1f, (float)(now - this.last) / 1.0E9f);
            this.value += (target - this.value) * (1.0f - (float)Math.exp(-this.speed * dt));
            if (Math.abs(target - this.value) < 5.0E-4f) {
                this.value = target;
            }
        }
        this.last = now;
        return this.value;
    }

    public float get() {
        return this.value;
    }

    public void snap(float v) {
        this.value = v;
        this.started = true;
        this.last = System.nanoTime();
    }
}

