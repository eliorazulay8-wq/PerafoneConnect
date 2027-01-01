/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.mojang.blaze3d.vertex.PoseStack
 *  com.mojang.math.Axis
 *  net.minecraft.client.Minecraft
 *  net.minecraft.client.renderer.MultiBufferSource
 *  net.minecraft.client.renderer.entity.ItemRenderer
 *  net.minecraft.client.renderer.texture.OverlayTexture
 *  net.minecraft.client.resources.model.BakedModel
 *  net.minecraft.client.resources.model.ModelManager
 *  net.minecraft.world.item.ItemDisplayContext
 *  net.minecraft.world.item.ItemStack
 *  net.minecraftforge.api.distmarker.Dist
 *  net.minecraftforge.client.event.ModelEvent$RegisterAdditional
 *  net.minecraftforge.eventbus.api.SubscribeEvent
 *  net.minecraftforge.fml.common.Mod$EventBusSubscriber
 *  net.minecraftforge.fml.common.Mod$EventBusSubscriber$Bus
 */
package dev.cinebloco.client.mao;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import dev.cinebloco.CineBloco;
import dev.cinebloco.client.mao.Espelho;
import dev.cinebloco.client.mao.Pod3D;
import dev.cinebloco.client.perapod.RodaClique;
import dev.cinebloco.item.TabletItem;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.ItemRenderer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.client.resources.model.ModelManager;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.ModelEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid="cinebloco", value={Dist.CLIENT}, bus=Mod.EventBusSubscriber.Bus.MOD)
public final class Aparelho3D {
    private static final String[] PARTES = new String[]{"corpo", "corpo_ligado", "botao_liga", "botao_vol"};
    private static final float AFUNDA = 0.11f;

    private Aparelho3D() {
    }

    @SubscribeEvent
    public static void modelos(ModelEvent.RegisterAdditional e) {
        for (String nome : new String[]{"perafone", "tablet"}) {
            for (String string : PARTES) {
                e.register(CineBloco.id("item/" + nome + "_" + string));
            }
        }
        e.register(Pod3D.APAGADO);
        e.register(Pod3D.APAGADO_PRETO);
        for (boolean preto : new boolean[]{false, true}) {
            for (RodaClique.Zona zona : RodaClique.Zona.values()) {
                if (zona == RodaClique.Zona.NADA) continue;
                e.register(Pod3D.rodaApertada(preto, zona));
            }
        }
    }

    private static BakedModel parte(ModelManager mm, String nome, String parte) {
        return mm.getModel(CineBloco.id("item/" + nome + "_" + parte));
    }

    public static boolean desenhar(ItemStack stack, boolean aceso, PoseStack ps, MultiBufferSource buf, int luz, boolean esquerda, float liga, float vol) {
        Minecraft mc = Minecraft.m_91087_();
        ModelManager mm = mc.m_91304_();
        boolean tablet = TabletItem.is(stack);
        String nome = tablet ? "tablet" : "perafone";
        BakedModel corpo = Aparelho3D.parte(mm, nome, aceso ? "corpo_ligado" : "corpo");
        BakedModel bl = Aparelho3D.parte(mm, nome, "botao_liga");
        BakedModel bv = Aparelho3D.parte(mm, nome, "botao_vol");
        BakedModel falta = mm.m_119409_();
        if (corpo == falta || bl == falta || bv == falta) {
            return false;
        }
        if (esquerda) {
            ps.m_85836_();
            Espelho.aplicar(ps);
            buf = Espelho.buffers(buf);
        }
        ItemRenderer ir = mc.m_91291_();
        ir.m_115143_(stack, ItemDisplayContext.NONE, esquerda, ps, buf, luz, OverlayTexture.f_118083_, corpo);
        Aparelho3D.botao(ps, buf, luz, esquerda, stack, bl, tablet ? 0.0f : liga, tablet ? -liga : 0.0f);
        Aparelho3D.gangorra(ps, buf, luz, esquerda, stack, bv, vol, tablet);
        if (esquerda) {
            ps.m_85849_();
        }
        return true;
    }

    private static void gangorra(PoseStack ps, MultiBufferSource buf, int luz, boolean esquerda, ItemStack stack, BakedModel m, float v, boolean tablet) {
        float a = Math.abs(v);
        if (a < 0.001f) {
            Aparelho3D.botao(ps, buf, luz, esquerda, stack, m, 0.0f, 0.0f);
            return;
        }
        float cx = (tablet ? -6.5625f : -3.0625f) / 16.0f;
        float cy = (tablet ? 2.5f : 4.125f) / 16.0f;
        float meia = tablet ? 1.0f : 0.875f;
        ps.m_85836_();
        ps.m_252880_(a * 0.11f * 0.25f / 16.0f, 0.0f, 0.0f);
        ps.m_252880_(cx, cy, 0.0f);
        ps.m_252781_(Axis.f_252403_.m_252961_(-Math.signum(v) * a * 0.11f * 0.75f / meia));
        ps.m_252880_(-cx, -cy, 0.0f);
        Minecraft.m_91087_().m_91291_().m_115143_(stack, ItemDisplayContext.NONE, esquerda, ps, buf, luz, OverlayTexture.f_118083_, m);
        ps.m_85849_();
    }

    private static void botao(PoseStack ps, MultiBufferSource buf, int luz, boolean esquerda, ItemStack stack, BakedModel m, float x, float y) {
        ps.m_85836_();
        if (x != 0.0f || y != 0.0f) {
            ps.m_252880_(x * 0.11f / 16.0f, y * 0.11f / 16.0f, 0.0f);
        }
        Minecraft.m_91087_().m_91291_().m_115143_(stack, ItemDisplayContext.NONE, esquerda, ps, buf, luz, OverlayTexture.f_118083_, m);
        ps.m_85849_();
    }
}

