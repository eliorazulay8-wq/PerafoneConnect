/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.Util
 *  net.minecraft.client.Minecraft
 *  net.minecraft.client.resources.sounds.SimpleSoundInstance
 *  net.minecraft.client.resources.sounds.SoundInstance
 *  net.minecraft.resources.ResourceLocation
 *  net.minecraft.sounds.SoundEvent
 */
package dev.cinebloco.client.perapod;

import dev.cinebloco.CineBloco;
import net.minecraft.Util;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;

public final class PodSom {
    private static final SoundEvent TIQUE = SoundEvent.m_262824_((ResourceLocation)CineBloco.id("perapod.tique"));
    private static final SoundEvent CLIQUE = SoundEvent.m_262824_((ResourceLocation)CineBloco.id("perapod.clique"));
    private static long tiqueEm;

    private PodSom() {
    }

    public static void tique() {
        long agora = Util.m_137550_();
        if (agora - tiqueEm < 22L) {
            return;
        }
        tiqueEm = agora;
        Minecraft.m_91087_().m_91106_().m_120367_((SoundInstance)SimpleSoundInstance.m_119755_((SoundEvent)TIQUE, (float)1.0f, (float)0.5f));
    }

    public static void clique() {
        Minecraft.m_91087_().m_91106_().m_120367_((SoundInstance)SimpleSoundInstance.m_119755_((SoundEvent)CLIQUE, (float)1.0f, (float)0.65f));
    }
}

