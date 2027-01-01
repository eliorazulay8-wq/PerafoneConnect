/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.client.Minecraft
 *  net.minecraft.client.resources.sounds.SimpleSoundInstance
 *  net.minecraft.client.resources.sounds.SoundInstance
 *  net.minecraft.network.chat.Component
 *  net.minecraft.sounds.SoundEvent
 *  net.minecraft.sounds.SoundEvents
 *  net.minecraft.world.entity.player.Inventory
 *  net.minecraftforge.api.distmarker.Dist
 *  net.minecraftforge.event.TickEvent$ClientTickEvent
 *  net.minecraftforge.event.TickEvent$Phase
 *  net.minecraftforge.eventbus.api.SubscribeEvent
 *  net.minecraftforge.fml.common.Mod$EventBusSubscriber
 *  net.minecraftforge.fml.common.Mod$EventBusSubscriber$Bus
 */
package dev.cinebloco.client.peraos;

import dev.cinebloco.client.peraos.Glifo;
import dev.cinebloco.client.peraos.PeraOS;
import dev.cinebloco.client.peraos.Preferencias;
import dev.cinebloco.client.peraos.Relogio;
import dev.cinebloco.client.peraos.Tela;
import dev.cinebloco.item.PhoneItem;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.player.Inventory;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid="cinebloco", value={Dist.CLIENT}, bus=Mod.EventBusSubscriber.Bus.FORGE)
public final class Alarmes {
    public static final long NOITE = 18500L;
    public static final long DIA = 5500L;
    private static long antes = -1L;
    private static int toques;
    private static long proximoToque;

    private Alarmes() {
    }

    @SubscribeEvent
    public static void tick(TickEvent.ClientTickEvent e) {
        if (e.phase != TickEvent.Phase.END) {
            return;
        }
        Minecraft mc = Minecraft.m_91087_();
        if (mc.f_91073_ == null || mc.f_91074_ == null) {
            antes = -1L;
            return;
        }
        Preferencias.carregar();
        long agora = Relogio.relogio();
        long gt = mc.f_91073_.m_46467_();
        if (toques > 0 && gt >= proximoToque) {
            mc.m_91106_().m_120367_((SoundInstance)SimpleSoundInstance.m_119755_((SoundEvent)((SoundEvent)SoundEvents.f_12210_.m_203334_()), (float)(toques == 2 ? 1.19f : 1.0f), (float)0.7f));
            --toques;
            proximoToque = gt + 6L;
        }
        if (antes >= 0L) {
            if (Preferencias.alarmeNoite && Alarmes.passou(antes, agora, 18500L)) {
                Alarmes.tocar(mc, (Component)Component.m_237115_((String)"cinebloco.peraos.rl.anoitecendo"), Glifo.LUA, -5917441, Relogio.hhmm(18500L));
            }
            if (Preferencias.alarmeDia && Alarmes.passou(antes, agora, 5500L)) {
                Alarmes.tocar(mc, (Component)Component.m_237115_((String)"cinebloco.peraos.rl.amanhecendo"), Glifo.SOL, -10742, Relogio.hhmm(5500L));
            }
            for (Preferencias.Alarme a : Preferencias.alarmes) {
                if (!a.ligado || !Alarmes.passou(antes, agora, Relogio.ticks(a.minuto))) continue;
                Alarmes.tocar(mc, (Component)Component.m_237110_((String)"cinebloco.peraos.rl.alarme_tocou", (Object[])new Object[]{Relogio.hhmm(a.minuto)}), Glifo.RELOGIO, -24822, Relogio.hhmm(a.minuto));
                break;
            }
        }
        antes = agora;
    }

    private static boolean passou(long de, long ate, long alvo) {
        long anda = Math.floorMod(ate - de, 24000L);
        return anda > 0L && anda < 200L && Math.floorMod(alvo - de, 24000L) <= anda && Math.floorMod(alvo - de, 24000L) > 0L;
    }

    private static void tocar(Minecraft mc, Component msg, Glifo icone, int cor, String hora) {
        Inventory inv = mc.f_91074_.m_150109_();
        boolean tem = false;
        for (int i = 0; i < inv.m_6643_() && !tem; ++i) {
            tem = PhoneItem.is(inv.m_8020_(i));
        }
        if (!tem) {
            return;
        }
        toques = 3;
        proximoToque = mc.f_91073_.m_46467_();
        mc.f_91065_.m_93063_(msg, false);
        PeraOS.de(Tela.Modelo.CELULAR).alarme(icone, cor, hora);
        PeraOS.de(Tela.Modelo.TABLET).alarme(icone, cor, hora);
    }
}

