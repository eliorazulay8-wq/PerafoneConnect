/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  javax.annotation.Nullable
 */
package dev.cinebloco.screen;

import javax.annotation.Nullable;

public enum RetroFilter {
    NENHUM(null),
    VHS("vhs"),
    FILME_ANTIGO("oldmovie");

    @Nullable
    public final String vlcFilter;

    private RetroFilter(String vlcFilter) {
        this.vlcFilter = vlcFilter;
    }

    public static RetroFilter byIndex(int i) {
        RetroFilter[] v = RetroFilter.values();
        return i >= 0 && i < v.length ? v[i] : NENHUM;
    }
}

