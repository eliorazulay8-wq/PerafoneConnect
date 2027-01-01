/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.mojang.blaze3d.platform.NativeImage
 *  com.mojang.blaze3d.platform.NativeImage$Format
 *  net.minecraft.client.Minecraft
 *  net.minecraft.client.renderer.texture.AbstractTexture
 *  net.minecraft.client.renderer.texture.DynamicTexture
 *  net.minecraft.resources.ResourceLocation
 */
package dev.cinebloco.client.render;

import com.mojang.blaze3d.platform.NativeImage;
import dev.cinebloco.CineBloco;
import java.util.concurrent.ThreadLocalRandom;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.AbstractTexture;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.resources.ResourceLocation;

public final class NoiseTexture {
    public static final ResourceLocation ID = CineBloco.id("dynamic/chiado");
    private static final int W = 80;
    private static final int H = 60;
    private static DynamicTexture texture;
    private static long lastUpdate;

    private NoiseTexture() {
    }

    public static ResourceLocation get() {
        long now;
        if (texture == null) {
            texture = new DynamicTexture(new NativeImage(NativeImage.Format.RGBA, 80, 60, false));
            Minecraft.m_91087_().m_91097_().m_118495_(ID, (AbstractTexture)texture);
        }
        if ((now = System.currentTimeMillis()) - lastUpdate > 60L) {
            lastUpdate = now;
            NativeImage img = texture.m_117991_();
            ThreadLocalRandom rnd = ThreadLocalRandom.current();
            for (int y = 0; y < 60; ++y) {
                int band = rnd.nextInt(100) < 4 ? 40 : 0;
                for (int x = 0; x < 80; ++x) {
                    int v = Math.min(255, rnd.nextInt(170) + 40 + band);
                    img.m_84988_(x, y, 0xFF000000 | v << 16 | v << 8 | v);
                }
            }
            texture.m_117985_();
        }
        return ID;
    }
}

