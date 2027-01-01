/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.Util
 *  net.minecraft.util.Mth
 *  net.minecraftforge.api.distmarker.Dist
 *  net.minecraftforge.client.event.ViewportEvent$ComputeFov
 *  net.minecraftforge.eventbus.api.SubscribeEvent
 *  net.minecraftforge.fml.common.Mod$EventBusSubscriber
 *  net.minecraftforge.fml.common.Mod$EventBusSubscriber$Bus
 */
package dev.cinebloco.client.peraos;

import java.util.Locale;
import net.minecraft.Util;
import net.minecraft.util.Mth;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.ViewportEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid="cinebloco", value={Dist.CLIENT}, bus=Mod.EventBusSubscriber.Bus.FORGE)
public final class Zoom {
    public static final float MIN = 1.0f;
    public static final float MAX = 10.0f;
    private static float alvo = 1.0f;
    private static float atual = 1.0f;
    private static long pedidoEm = -4611686018427387904L;
    private static long nanos;

    private Zoom() {
    }

    public static void pedir(float z) {
        alvo = Mth.m_14036_((float)z, (float)1.0f, (float)10.0f);
        pedidoEm = Util.m_137550_();
    }

    public static float atual() {
        return atual;
    }

    public static String texto(float z) {
        String s;
        String string = s = z >= 9.95f ? "10" : String.format(Locale.ROOT, "%.1f", Float.valueOf(z));
        if (s.endsWith(".0")) {
            s = s.substring(0, s.length() - 2);
        }
        return s.replace('.', ',') + "\u00d7";
    }

    public static double sensibilidade() {
        return 1.0 / (double)atual;
    }

    private static void andar() {
        long agora = Util.m_137569_();
        float dt = nanos == 0L ? 0.0f : Math.min(0.1f, (float)(agora - nanos) / 1.0E9f);
        nanos = agora;
        float quer = Util.m_137550_() - pedidoEm < 200L ? alvo : 1.0f;
        double la = Math.log(atual);
        double lq = Math.log(quer);
        la += (lq - la) * (1.0 - Math.exp(-dt * 14.0f));
        atual = Math.abs(la - lq) < 0.002 ? quer : (float)Math.exp(la);
    }

    @SubscribeEvent
    public static void fov(ViewportEvent.ComputeFov e) {
        if (e.usedConfiguredFov()) {
            Zoom.andar();
        }
    }
}

