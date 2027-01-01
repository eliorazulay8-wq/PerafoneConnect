/*
 * Decompiled with CFR 0.152.
 */
package dev.cinebloco.screen;

public enum ControlAction {
    PLAY,
    PAUSE,
    TOGGLE,
    STOP,
    RESTART,
    SEEK,
    SKIP,
    NEXT,
    PREV,
    JUMP,
    VOLUME,
    MUTE,
    POWER,
    REPEAT,
    SHUFFLE,
    POSICAO;


    public static ControlAction byIndex(int i) {
        ControlAction[] v = ControlAction.values();
        return i >= 0 && i < v.length ? v[i] : TOGGLE;
    }

    public boolean isEdit() {
        return this == REPEAT || this == SHUFFLE;
    }

    public boolean isDevice() {
        return this == VOLUME || this == MUTE || this == POWER;
    }
}

