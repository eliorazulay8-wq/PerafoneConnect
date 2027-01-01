/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.Util
 *  net.minecraft.client.Minecraft
 *  net.minecraft.client.player.LocalPlayer
 */
package dev.cinebloco.client.perapod;

import dev.cinebloco.client.mao.Pod3D;
import dev.cinebloco.item.Mp3Item;
import net.minecraft.Util;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;

public final class PodTela {
    private static final long ACESA = 30000L;
    private static boolean acesa;
    private static long apagaEm;
    private static float brilho;
    private static long nanos;

    private PodTela() {
    }

    public static boolean acesa() {
        return acesa;
    }

    public static void acender() {
        acesa = true;
        apagaEm = Long.MAX_VALUE;
    }

    public static void abaixou() {
        if (acesa) {
            apagaEm = Util.m_137550_() + 30000L;
        }
    }

    public static void apagar() {
        acesa = false;
        apagaEm = Long.MAX_VALUE;
    }

    public static float brilho() {
        long agora = Util.m_137569_();
        float dt = Math.min(0.1f, (float)(agora - nanos) / 1.0E9f);
        nanos = agora;
        float alvo = acesa ? 1.0f : 0.0f;
        if (Math.abs(alvo - (brilho += (alvo - brilho) * (1.0f - (float)Math.exp(-dt * (float)(acesa ? 14 : 9))))) < 0.004f) {
            brilho = alvo;
        }
        return brilho;
    }

    static void tick() {
        if (acesa && !Pod3D.ativo() && Util.m_137550_() >= apagaEm) {
            PodTela.apagar();
        }
        LocalPlayer p = Minecraft.m_91087_().f_91074_;
        if (acesa && !Pod3D.ativo() && (p == null || !Mp3Item.is(p.m_21205_()) && !Mp3Item.is(p.m_21206_()))) {
            PodTela.apagar();
        }
    }

    static {
        apagaEm = Long.MAX_VALUE;
        nanos = Util.m_137569_();
    }
}

