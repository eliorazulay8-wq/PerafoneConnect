/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.mojang.blaze3d.platform.NativeImage
 *  net.minecraft.client.Minecraft
 *  net.minecraft.client.renderer.texture.TextureAtlas
 *  net.minecraft.client.renderer.texture.TextureAtlasSprite
 *  net.minecraft.resources.ResourceLocation
 *  net.minecraft.server.packs.resources.Resource
 *  net.minecraft.world.inventory.InventoryMenu
 *  net.minecraftforge.api.distmarker.Dist
 *  net.minecraftforge.event.TickEvent$ClientTickEvent
 *  net.minecraftforge.event.TickEvent$Phase
 *  net.minecraftforge.eventbus.api.SubscribeEvent
 *  net.minecraftforge.fml.common.Mod$EventBusSubscriber
 *  net.minecraftforge.fml.common.Mod$EventBusSubscriber$Bus
 */
package dev.cinebloco.client.render;

import com.mojang.blaze3d.platform.NativeImage;
import dev.cinebloco.CineBloco;
import dev.cinebloco.client.peraos.Relogio;
import dev.cinebloco.client.peraos.RelogioDoItem;
import java.io.InputStream;
import java.util.Optional;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.Resource;
import net.minecraft.world.inventory.InventoryMenu;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid="cinebloco", value={Dist.CLIENT}, bus=Mod.EventBusSubscriber.Bus.FORGE)
public final class VisorDoItem {
    private static final ResourceLocation[] SPRITES = new ResourceLocation[]{CineBloco.id("item/mao/tv_crt_apagado"), CineBloco.id("block/tv_tubo_icone")};
    private static final int VX = 108;
    private static final int VY = 124;
    private static final int VW = 96;
    private static final int VH = 32;
    private static final int DX = 112;
    private static final int DY = 127;
    private static final int DW = 88;
    private static final int DH = 26;
    private static final int FUNDO = VisorDoItem.abgr(10, 18, 14);
    private static final int AMBAR = VisorDoItem.abgr(255, 176, 64);
    private static final TextureAtlasSprite[] feito = new TextureAtlasSprite[SPRITES.length];
    private static final NativeImage[] base = new NativeImage[SPRITES.length];
    private static final boolean[] semJeito = new boolean[SPRITES.length];
    private static String hora = "";

    private VisorDoItem() {
    }

    @SubscribeEvent
    public static void tick(TickEvent.ClientTickEvent e) {
        TextureAtlas atlas;
        if (e.phase != TickEvent.Phase.END) {
            return;
        }
        Minecraft mc = Minecraft.m_91087_();
        if (mc.f_91073_ == null) {
            return;
        }
        String h = Relogio.hora();
        boolean mudou = !h.equals(hora);
        hora = h;
        try {
            atlas = mc.m_91304_().m_119428_(InventoryMenu.f_39692_);
        }
        catch (Exception ex) {
            return;
        }
        for (int i = 0; i < SPRITES.length; ++i) {
            boolean novo;
            TextureAtlasSprite sp = atlas.m_118316_(SPRITES[i]);
            boolean bl = novo = sp != feito[i];
            if (!novo && !mudou) continue;
            if (novo) {
                VisorDoItem.feito[i] = sp;
                boolean bl2 = VisorDoItem.semJeito[i] = !sp.m_245424_().m_246162_().equals((Object)SPRITES[i]);
                if (base[i] != null) {
                    base[i].close();
                    VisorDoItem.base[i] = null;
                }
                if (!semJeito[i]) {
                    VisorDoItem.base[i] = VisorDoItem.ler(mc, SPRITES[i]);
                }
                if (base[i] == null) {
                    VisorDoItem.semJeito[i] = true;
                }
            }
            if (semJeito[i]) continue;
            try {
                NativeImage img = new NativeImage(base[i].m_84982_(), base[i].m_85084_(), false);
                img.m_85054_(base[i]);
                VisorDoItem.pintar(img, h);
                RelogioDoItem.enviar(atlas, sp, img);
                img.close();
                continue;
            }
            catch (Exception ex) {
                VisorDoItem.semJeito[i] = true;
                CineBloco.LOG.warn("[CineBloco] n\u00e3o deu para p\u00f4r a hora no visor da TV de tubo: {}", (Object)ex.toString());
            }
        }
    }

    /*
     * Enabled aggressive block sorting
     * Enabled unnecessary exception pruning
     * Enabled aggressive exception aggregation
     */
    private static NativeImage ler(Minecraft mc, ResourceLocation sprite) {
        ResourceLocation arq = new ResourceLocation(sprite.m_135827_(), "textures/" + sprite.m_135815_() + ".png");
        Optional r = mc.m_91098_().m_213713_(arq);
        if (r.isEmpty()) {
            return null;
        }
        try (InputStream in = ((Resource)r.get()).m_215507_();){
            NativeImage img = NativeImage.m_85058_((InputStream)in);
            if (img.m_84982_() != 256 || img.m_85084_() != 256) {
                img.close();
                NativeImage nativeImage2 = null;
                return nativeImage2;
            }
            NativeImage nativeImage = img;
            return nativeImage;
        }
        catch (Exception ex) {
            return null;
        }
    }

    private static void pintar(NativeImage img, String hora) {
        for (int y = 124; y < 156; ++y) {
            for (int x = 108; x < 204; ++x) {
                img.m_84988_(x, y, FUNDO);
            }
        }
        float dw = 20.0f;
        float cx = 112.0f;
        int k = Math.max(1, Math.round(3.3799999f));
        float t = 127.0f;
        float mid = 140.0f;
        float bt = 152.0f;
        for (char ch : hora.toCharArray()) {
            if (ch == ':') {
                VisorDoItem.caixa(img, cx + dw * 0.05f, t + 7.8f, cx + dw * 0.2f, t + 9.88f);
                VisorDoItem.caixa(img, cx + dw * 0.05f, t + 16.12f, cx + dw * 0.2f, t + 18.199999f);
                cx += dw * 0.4f;
                continue;
            }
            float a = cx + dw * 0.15f;
            float b = cx + dw * 0.8f;
            String on = switch (ch) {
                case '0' -> "abcdef";
                case '1' -> "bc";
                case '2' -> "abged";
                case '3' -> "abgcd";
                case '4' -> "fgbc";
                case '5' -> "afgcd";
                case '6' -> "afgedc";
                case '7' -> "abc";
                case '8' -> "abcdefg";
                case '9' -> "abcdfg";
                default -> "";
            };
            block24: for (char s : on.toCharArray()) {
                switch (s) {
                    case 'a': {
                        VisorDoItem.caixa(img, a, t, b, t + (float)k);
                        continue block24;
                    }
                    case 'g': {
                        VisorDoItem.caixa(img, a, mid - (float)k / 2.0f, b, mid + (float)k / 2.0f);
                        continue block24;
                    }
                    case 'd': {
                        VisorDoItem.caixa(img, a, bt - (float)k, b, bt);
                        continue block24;
                    }
                    case 'f': {
                        VisorDoItem.caixa(img, a, t, a + (float)k, mid);
                        continue block24;
                    }
                    case 'b': {
                        VisorDoItem.caixa(img, b - (float)k, t, b, mid);
                        continue block24;
                    }
                    case 'e': {
                        VisorDoItem.caixa(img, a, mid, a + (float)k, bt);
                        continue block24;
                    }
                    case 'c': {
                        VisorDoItem.caixa(img, b - (float)k, mid, b, bt);
                        continue block24;
                    }
                }
            }
            cx += dw;
        }
    }

    private static void caixa(NativeImage img, float x0, float y0, float x1, float y1) {
        int a = Math.round(x0);
        int b = Math.round(x1);
        int c = Math.round(y0);
        int d = Math.round(y1);
        for (int y = c; y <= d; ++y) {
            for (int x = a; x <= b; ++x) {
                if (x < 108 || x >= 204 || y < 124 || y >= 156) continue;
                img.m_84988_(x, y, AMBAR);
            }
        }
    }

    private static int abgr(int r, int g, int b) {
        return 0xFF000000 | b << 16 | g << 8 | r;
    }
}

