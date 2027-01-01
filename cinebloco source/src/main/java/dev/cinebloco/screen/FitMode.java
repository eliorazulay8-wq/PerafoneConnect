/*
 * Decompiled with CFR 0.152.
 */
package dev.cinebloco.screen;

public enum FitMode {
    AJUSTAR,
    PREENCHER,
    ESTICAR;


    public static FitMode byIndex(int i) {
        FitMode[] v = FitMode.values();
        return i >= 0 && i < v.length ? v[i] : AJUSTAR;
    }
}

