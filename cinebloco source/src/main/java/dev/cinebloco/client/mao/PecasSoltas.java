/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.mojang.blaze3d.vertex.PoseStack
 *  net.minecraft.client.Minecraft
 *  net.minecraft.client.renderer.MultiBufferSource
 *  net.minecraft.client.renderer.entity.ItemRenderer
 *  net.minecraft.client.renderer.texture.OverlayTexture
 *  net.minecraft.client.resources.model.BakedModel
 *  net.minecraft.client.resources.model.ModelManager
 *  net.minecraft.resources.ResourceLocation
 *  net.minecraft.world.item.ItemDisplayContext
 *  net.minecraft.world.item.ItemStack
 *  net.minecraftforge.api.distmarker.Dist
 *  net.minecraftforge.client.event.ModelEvent$RegisterAdditional
 *  net.minecraftforge.eventbus.api.SubscribeEvent
 *  net.minecraftforge.fml.common.Mod$EventBusSubscriber
 *  net.minecraftforge.fml.common.Mod$EventBusSubscriber$Bus
 *  org.joml.Quaternionf
 *  org.joml.Quaternionfc
 *  org.joml.Vector3f
 *  org.joml.Vector3fc
 */
package dev.cinebloco.client.mao;

import com.mojang.blaze3d.vertex.PoseStack;
import dev.cinebloco.CineBloco;
import dev.cinebloco.client.mao.AnimacaoMao;
import java.util.function.Function;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.ItemRenderer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.client.resources.model.ModelManager;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.ModelEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import org.joml.Quaternionf;
import org.joml.Quaternionfc;
import org.joml.Vector3f;
import org.joml.Vector3fc;

@Mod.EventBusSubscriber(modid="cinebloco", value={Dist.CLIENT}, bus=Mod.EventBusSubscriber.Bus.MOD)
public final class PecasSoltas {
    private static final Quaternionf Q = new Quaternionf();
    private static final Vector3f V = new Vector3f();
    private static final Vector3f R = new Vector3f();

    private PecasSoltas() {
    }

    @SubscribeEvent
    public static void modelos(ModelEvent.RegisterAdditional e) {
        try {
            for (ResourceLocation arq : Minecraft.m_91087_().m_91098_().m_214159_("models/item/pecas", rl -> rl.m_135815_().endsWith(".json")).keySet()) {
                String p = arq.m_135815_();
                e.register(new ResourceLocation(arq.m_135827_(), p.substring("models/".length(), p.length() - ".json".length())));
            }
        }
        catch (RuntimeException ex) {
            CineBloco.LOG.warn("[CineBloco] sem as pe\u00e7as soltas da m\u00e3o (o item vai inteiro): {}", (Object)ex.toString());
        }
    }

    public static boolean desenhar(ItemStack stack, AnimacaoMao.Conjunto c, int luz, PoseStack ps, MultiBufferSource buf, int light, boolean esquerda, float escala, Function<String, AnimacaoMao.Pose> pose) {
        Minecraft mc = Minecraft.m_91087_();
        ModelManager mm = mc.m_91304_();
        BakedModel falta = mm.m_119409_();
        BakedModel sem = mm.getModel(c.semPecas().get(Math.max(0, Math.min(c.semPecas().size() - 1, luz))));
        if (sem == falta) {
            return false;
        }
        for (AnimacaoMao.Peca p : c.pecas().values()) {
            if (mm.getModel(p.modelo()) != falta) continue;
            return false;
        }
        ItemRenderer ir = mc.m_91291_();
        ir.m_115143_(stack, ItemDisplayContext.NONE, esquerda, ps, buf, light, OverlayTexture.f_118083_, sem);
        for (AnimacaoMao.Peca p : c.pecas().values()) {
            AnimacaoMao.Peca de = esquerda && p.espelho() != null && c.pecas().containsKey(p.espelho()) ? c.pecas().get(p.espelho()) : p;
            AnimacaoMao.Pose o = pose.apply("peca_" + de.nome());
            ps.m_85836_();
            if (o != null) {
                o.rot.transformInverse(V.set((Vector3fc)o.pos).sub((Vector3fc)de.repouso(escala, R))).div(escala);
                Q.set((Quaternionfc)o.rot);
                if (esquerda) {
                    Q.set(PecasSoltas.Q.x, -PecasSoltas.Q.y, -PecasSoltas.Q.z, PecasSoltas.Q.w);
                    PecasSoltas.V.x = -PecasSoltas.V.x;
                }
                float x = p.pivo().x / 16.0f - 0.5f;
                float y = p.pivo().y / 16.0f - 0.5f;
                float z = p.pivo().z / 16.0f - 0.5f;
                ps.m_252880_(x, y, z);
                ps.m_252781_(Q);
                ps.m_252880_(PecasSoltas.V.x / 16.0f, PecasSoltas.V.y / 16.0f, PecasSoltas.V.z / 16.0f);
                ps.m_252880_(-x, -y, -z);
            }
            ir.m_115143_(stack, ItemDisplayContext.NONE, esquerda, ps, buf, light, OverlayTexture.f_118083_, mm.getModel(p.modelo()));
            ps.m_85849_();
        }
        return true;
    }
}

