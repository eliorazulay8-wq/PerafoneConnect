/*
 * Decompiled with CFR 0.152.
 */
package dev.cinebloco.block;

public final class FitaAnim {
    public static final int VHS_CHEGA = 380;
    public static final int VHS_EMPURRA = 700;
    public static final int VHS_PUXA0 = 760;
    public static final int VHS_CLUNK = 900;
    public static final int VHS_ENTRA = 1500;
    public static final int VHS_EMPURRA_FORA = 120;
    public static final int VHS_PUXADA = 420;
    public static final int VHS_SAI = 900;
    public static final int K7_ABRE = 220;
    public static final int K7_CHEGA0 = 150;
    public static final int K7_CHEGA = 650;
    public static final int K7_ENCAIXA = 850;
    public static final int K7_FECHA0 = 950;
    public static final int K7_FECHA = 1150;
    public static final int K7_TECLA = 1300;
    public static final int K7_ENTRA = 1450;
    public static final int K7_SAI_ABRE = 200;
    public static final int K7_SOBE0 = 250;
    public static final int K7_SOBE = 450;
    public static final int K7_VOA = 850;
    public static final int K7_SAI_FECHA0 = 700;
    public static final int K7_SAI = 1000;

    private FitaAnim() {
    }

    public static int entra(boolean vhs) {
        return vhs ? 1500 : 1450;
    }

    public static int sai(boolean vhs) {
        return vhs ? 900 : 1000;
    }
}

