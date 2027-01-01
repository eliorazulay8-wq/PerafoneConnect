/*
 * Decompiled with CFR 0.152.
 */
package dev.cinebloco.screen;

public enum RepeatMode {
    NENHUM,
    UM,
    TODOS;


    public static RepeatMode byIndex(int i) {
        RepeatMode[] v = RepeatMode.values();
        return i >= 0 && i < v.length ? v[i] : TODOS;
    }

    public RepeatMode next() {
        return RepeatMode.values()[(this.ordinal() + 1) % RepeatMode.values().length];
    }
}

