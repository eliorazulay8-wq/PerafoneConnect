/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.client.Minecraft
 *  net.minecraft.core.BlockPos
 *  net.minecraft.network.chat.Component
 *  net.minecraft.world.level.biome.Biome
 */
package dev.cinebloco.client.peraos;

import java.util.Locale;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.level.biome.Biome;

public final class Relogio {
    private Relogio() {
    }

    public static long relogio() {
        Minecraft mc = Minecraft.m_91087_();
        return mc.f_91073_ == null ? 6000L : Math.floorMod(mc.f_91073_.m_46468_() + 6000L, 24000L);
    }

    public static String hora() {
        return Relogio.hhmm(Relogio.relogio());
    }

    public static String hhmm(long t) {
        t = Math.floorMod(t, 24000L);
        return String.format(Locale.ROOT, "%02d:%02d", t / 1000L, t % 1000L * 60L / 1000L);
    }

    public static String hhmm(int minuto) {
        minuto = Math.floorMod(minuto, 1440);
        return String.format(Locale.ROOT, "%02d:%02d", minuto / 60, minuto % 60);
    }

    public static long ticks(int minuto) {
        return (long)Math.ceil((double)(Math.floorMod(minuto, 1440) * 1000) / 60.0);
    }

    public static int minuto() {
        long t = Relogio.relogio();
        return (int)(t / 1000L * 60L + t % 1000L * 60L / 1000L);
    }

    public static long dia() {
        Minecraft mc = Minecraft.m_91087_();
        return mc.f_91073_ == null ? 1L : Math.floorDiv(mc.f_91073_.m_46468_() + 6000L, 24000L) + 1L;
    }

    public static int semana(long d) {
        return (int)Math.floorMod(d - 1L, 7L);
    }

    public static String data() {
        long d = Relogio.dia();
        return Component.m_237110_((String)"cinebloco.peraos.data", (Object[])new Object[]{Component.m_237115_((String)("cinebloco.peraos.semana." + Relogio.semana(d))), d}).getString();
    }

    public static String dataCurta() {
        long d = Relogio.dia();
        return Component.m_237110_((String)"cinebloco.peraos.data", (Object[])new Object[]{Component.m_237115_((String)("cinebloco.peraos.semana_curta." + Relogio.semana(d))), d}).getString();
    }

    public static String tempo() {
        Minecraft mc = Minecraft.m_91087_();
        if (mc.f_91073_ == null) {
            return "";
        }
        String k = mc.f_91073_.m_46470_() ? "cinebloco.phone.storm" : (mc.f_91073_.m_46471_() ? "cinebloco.phone.rain" : "cinebloco.phone.clear");
        return Component.m_237115_((String)k).getString();
    }

    public static int temperatura() {
        Minecraft mc = Minecraft.m_91087_();
        if (mc.f_91073_ == null || mc.f_91074_ == null) {
            return 21;
        }
        BlockPos p = mc.f_91074_.m_20183_();
        float b = ((Biome)mc.f_91073_.m_204166_(p).m_203334_()).m_47554_();
        int c = Math.round(5.0f + b * 20.0f);
        if (mc.f_91073_.m_46471_()) {
            c -= 4;
        }
        return Math.max(-20, Math.min(48, c));
    }

    public static String fase() {
        long h = Relogio.relogio() / 1000L;
        String k = h < 6L ? "madrugada" : (h < 12L ? "manha" : (h < 18L ? "tarde" : "noite"));
        return Component.m_237115_((String)("cinebloco.peraos.rl.fase." + k)).getString();
    }

    public static String lua() {
        Minecraft mc = Minecraft.m_91087_();
        int f = mc.f_91073_ == null ? 0 : mc.f_91073_.m_46941_();
        return Component.m_237115_((String)("cinebloco.peraos.rl.lua." + Math.floorMod(f, 8))).getString();
    }

    public static long faltam(long alvo) {
        return Math.floorMod(alvo - Relogio.relogio(), 24000L);
    }

    public static String emMinutos(long ticks) {
        long min = ticks / 1200L;
        return min < 1L ? Component.m_237115_((String)"cinebloco.peraos.rl.em_menos").getString() : Component.m_237110_((String)"cinebloco.peraos.rl.em_min", (Object[])new Object[]{min}).getString();
    }

    public static String minutosCurto(long ticks) {
        long min = ticks / 1200L;
        return min < 1L ? "<1 min" : min + " min";
    }

    public static boolean noite() {
        Minecraft mc = Minecraft.m_91087_();
        if (mc.f_91073_ == null) {
            return false;
        }
        long t = Math.floorMod(mc.f_91073_.m_46468_(), 24000L);
        return t > 12800L && t < 23200L;
    }
}

