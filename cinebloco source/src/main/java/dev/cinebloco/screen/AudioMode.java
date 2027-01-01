/*
 * Decompiled with CFR 0.152.
 */
package dev.cinebloco.screen;

public enum AudioMode {
    ESPACIAL,
    ESTEREO;


    public static AudioMode byIndex(int i) {
        AudioMode[] v = AudioMode.values();
        return i >= 0 && i < v.length ? v[i] : ESPACIAL;
    }
}

