/*
 * Decompiled with CFR 0.152.
 */
package dev.cinebloco.screen;

public enum AccessMode {
    PUBLICO,
    SO_CONTROLE,
    PRIVADO;


    public static AccessMode byIndex(int i) {
        AccessMode[] v = AccessMode.values();
        return i >= 0 && i < v.length ? v[i] : SO_CONTROLE;
    }
}

