/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.mojang.blaze3d.platform.NativeImage
 *  com.mojang.blaze3d.systems.RenderSystem
 *  net.minecraft.client.Minecraft
 *  net.minecraft.client.renderer.texture.MipmapGenerator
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
 *  org.lwjgl.opengl.GL11
 */
package dev.cinebloco.client.peraos;

import com.mojang.blaze3d.platform.NativeImage;
import com.mojang.blaze3d.systems.RenderSystem;
import dev.cinebloco.CineBloco;
import dev.cinebloco.client.peraos.Relogio;
import java.io.InputStream;
import java.util.Optional;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.MipmapGenerator;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.Resource;
import net.minecraft.world.inventory.InventoryMenu;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import org.lwjgl.opengl.GL11;

@Mod.EventBusSubscriber(modid="cinebloco", value={Dist.CLIENT}, bus=Mod.EventBusSubscriber.Bus.FORGE)
public final class RelogioDoItem {
    private static final Tela[] TELAS = new Tela[]{new Tela(CineBloco.id("item/perafone_tela"), CineBloco.id("textures/item/perafone_tela.png"), 48, 112, 11, 24), new Tela(CineBloco.id("item/tablet_tela"), CineBloco.id("textures/item/tablet_tela.png"), 112, 80, 39, 18)};
    private static final String[][] FONTE = new String[][]{{".XXX.", "X...X", "X...X", "X...X", "X...X", "X...X", "X...X", "X...X", ".XXX."}, {"..X..", ".XX..", "..X..", "..X..", "..X..", "..X..", "..X..", "..X..", ".XXX."}, {".XXX.", "X...X", "....X", "....X", "...X.", "..X..", ".X...", "X....", "XXXXX"}, {".XXX.", "X...X", "....X", "....X", "..XX.", "....X", "....X", "X...X", ".XXX."}, {"...X.", "..XX.", ".X.X.", "X..X.", "X..X.", "XXXXX", "...X.", "...X.", "...X."}, {"XXXXX", "X....", "X....", "XXXX.", "....X", "....X", "....X", "X...X", ".XXX."}, {".XXX.", "X...X", "X....", "X....", "XXXX.", "X...X", "X...X", "X...X", ".XXX."}, {"XXXXX", "....X", "....X", "...X.", "...X.", "..X..", "..X..", "..X..", "..X.."}, {".XXX.", "X...X", "X...X", "X...X", ".XXX.", "X...X", "X...X", "X...X", ".XXX."}, {".XXX.", "X...X", "X...X", "X...X", ".XXXX", "....X", "....X", "X...X", ".XXX."}};
    private static final String[] DOIS_PONTOS = new String[]{".", ".", "X", ".", ".", ".", "X", ".", "."};
    private static final int BRANCO = -329738;
    private static final TextureAtlasSprite[] feito = new TextureAtlasSprite[TELAS.length];
    private static final NativeImage[] base = new NativeImage[TELAS.length];
    private static final boolean[] semJeito = new boolean[TELAS.length];
    private static String hora = "";

    private RelogioDoItem() {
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
        boolean mudouHora = !h.equals(hora);
        hora = h;
        try {
            atlas = mc.m_91304_().m_119428_(InventoryMenu.f_39692_);
        }
        catch (Exception ex) {
            return;
        }
        for (int i = 0; i < TELAS.length; ++i) {
            boolean novo;
            TextureAtlasSprite sp = atlas.m_118316_(TELAS[i].sprite());
            boolean bl = novo = sp != feito[i];
            if (!novo && !mudouHora) continue;
            if (novo) {
                RelogioDoItem.feito[i] = sp;
                RelogioDoItem.semJeito[i] = false;
                if (base[i] != null) {
                    base[i].close();
                    RelogioDoItem.base[i] = null;
                }
                if (!sp.m_245424_().m_246162_().equals((Object)TELAS[i].sprite())) {
                    RelogioDoItem.semJeito[i] = true;
                    continue;
                }
                RelogioDoItem.base[i] = RelogioDoItem.ler(mc, TELAS[i]);
                if (base[i] == null) {
                    RelogioDoItem.semJeito[i] = true;
                }
            }
            if (semJeito[i]) continue;
            try {
                RelogioDoItem.enviar(atlas, sp, RelogioDoItem.desenhar(base[i], TELAS[i], h));
                continue;
            }
            catch (Exception ex) {
                RelogioDoItem.semJeito[i] = true;
                CineBloco.LOG.warn("[CineBloco] n\u00e3o deu para p\u00f4r a hora na tela do item: {}", (Object)ex.toString());
            }
        }
    }

    /*
     * Enabled aggressive block sorting
     * Enabled unnecessary exception pruning
     * Enabled aggressive exception aggregation
     */
    private static NativeImage ler(Minecraft mc, Tela t) {
        Optional r = mc.m_91098_().m_213713_(t.arquivo());
        if (r.isEmpty()) {
            return null;
        }
        try (InputStream in = ((Resource)r.get()).m_215507_();){
            NativeImage img = NativeImage.m_85058_((InputStream)in);
            if (img.m_84982_() != t.w() || img.m_85084_() != t.h()) {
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

    private static NativeImage desenhar(NativeImage b, Tela t, String hora) {
        NativeImage img = new NativeImage(b.m_84982_(), b.m_85084_(), false);
        img.m_85054_(b);
        for (int yy = 0; yy < 9; ++yy) {
            int fundo = b.m_84985_(2, t.y() + yy);
            for (int xx = 0; xx < 25; ++xx) {
                img.m_84988_(t.x() + xx, t.y() + yy, fundo);
            }
        }
        int x = t.x();
        for (int i = 0; i < hora.length(); ++i) {
            String[] g;
            char c = hora.charAt(i);
            Object object = c == ':' ? DOIS_PONTOS : (g = c >= '0' && c <= '9' ? FONTE[c - 48] : null);
            if (g == null) continue;
            for (int gy = 0; gy < g.length; ++gy) {
                for (int gx = 0; gx < g[gy].length(); ++gx) {
                    if (g[gy].charAt(gx) != 'X') continue;
                    img.m_84988_(x + gx, t.y() + gy, -329738);
                }
            }
            x += g[0].length() + 1;
        }
        return img;
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    public static void enviar(TextureAtlas atlas, TextureAtlasSprite sp, NativeImage img) {
        int niveis;
        RenderSystem.bindTexture((int)atlas.m_117963_());
        for (niveis = Math.max(0, Math.min(4, GL11.glGetTexParameteri((int)3553, (int)33085))); niveis > 0 && (img.m_84982_() >> niveis << niveis != img.m_84982_() || img.m_85084_() >> niveis << niveis != img.m_85084_()); --niveis) {
        }
        NativeImage[] mips = MipmapGenerator.m_246246_((NativeImage[])new NativeImage[]{img}, (int)niveis);
        try {
            for (int n = 0; n < mips.length; ++n) {
                mips[n].m_85003_(n, sp.m_174743_() >> n, sp.m_174744_() >> n, 0, 0, mips[n].m_84982_(), mips[n].m_85084_(), mips.length > 1, false);
            }
        }
        finally {
            for (NativeImage m : mips) {
                m.close();
            }
        }
    }

    private record Tela(ResourceLocation sprite, ResourceLocation arquivo, int w, int h, int x, int y) {
    }
}

