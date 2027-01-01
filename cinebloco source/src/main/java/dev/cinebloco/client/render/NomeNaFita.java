/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.mojang.blaze3d.vertex.PoseStack
 *  com.mojang.blaze3d.vertex.VertexConsumer
 *  com.mojang.math.Axis
 *  javax.annotation.Nullable
 *  net.minecraft.client.Minecraft
 *  net.minecraft.client.gui.Font
 *  net.minecraft.client.gui.Font$DisplayMode
 *  net.minecraft.client.model.HumanoidModel$ArmPose
 *  net.minecraft.client.multiplayer.ClientLevel
 *  net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer
 *  net.minecraft.client.renderer.MultiBufferSource
 *  net.minecraft.client.renderer.RenderType
 *  net.minecraft.client.renderer.block.model.ItemOverrides
 *  net.minecraft.client.renderer.entity.ItemRenderer
 *  net.minecraft.client.resources.model.BakedModel
 *  net.minecraft.client.resources.model.ModelResourceLocation
 *  net.minecraft.world.InteractionHand
 *  net.minecraft.world.entity.LivingEntity
 *  net.minecraft.world.item.Item
 *  net.minecraft.world.item.ItemDisplayContext
 *  net.minecraft.world.item.ItemStack
 *  net.minecraft.world.level.Level
 *  net.minecraftforge.api.distmarker.Dist
 *  net.minecraftforge.client.event.ModelEvent$ModifyBakingResult
 *  net.minecraftforge.client.extensions.common.IClientItemExtensions
 *  net.minecraftforge.client.model.BakedModelWrapper
 *  net.minecraftforge.eventbus.api.SubscribeEvent
 *  net.minecraftforge.fml.common.Mod$EventBusSubscriber
 *  net.minecraftforge.fml.common.Mod$EventBusSubscriber$Bus
 */
package dev.cinebloco.client.render;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import dev.cinebloco.CineBloco;
import dev.cinebloco.client.gui.Draw;
import dev.cinebloco.client.mao.MaoTerceiraPessoa;
import dev.cinebloco.item.TapeItem;
import java.util.IdentityHashMap;
import java.util.Map;
import javax.annotation.Nullable;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.block.model.ItemOverrides;
import net.minecraft.client.renderer.entity.ItemRenderer;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.client.resources.model.ModelResourceLocation;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.ModelEvent;
import net.minecraftforge.client.extensions.common.IClientItemExtensions;
import net.minecraftforge.client.model.BakedModelWrapper;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid="cinebloco", value={Dist.CLIENT}, bus=Mod.EventBusSubscriber.Bus.MOD)
public final class NomeNaFita {
    private static final float[] K7_ET = new float[]{3.4f, 6.35f, 12.6f, 10.75f};
    private static final float[] VHS_ET = new float[]{2.5f, 8.95f, 13.5f, 11.0f};
    private static final float K7_TW = 158.0f;
    private static final float K7_TH = 72.0f;
    private static final float VHS_TW = 168.0f;
    private static final float VHS_TH = 34.0f;
    private static final float K7_Z = 8.62f;
    private static final float VHS_Z = 8.82f;
    private static final float LOMBADA_Y = 11.52f;
    private static final float LOMBADA_Z = 8.0f;
    private static final float FOLGA = 0.012f;
    private static final int VHS_NOME_X = 12;
    private static final int VHS_NOME_Y = 5;
    private static final int VHS_NOME_W = 138;
    private static final int VHS_MARCA_Y = 21;
    private static final int K7_NOME_X = 6;
    private static final int K7_NOME_Y = 18;
    private static final int K7_NOME_W = 134;
    private static final int K7_LADO_X = 5;
    private static final int K7_LADO_Y = 3;
    private static final int AZUL = -14141841;
    private static final int VERMELHO = -6939110;
    private static final int BRANCO = -1;
    public static final IClientItemExtensions EXTENSOES = new IClientItemExtensions(){

        public HumanoidModel.ArmPose getArmPose(LivingEntity entity, InteractionHand hand, ItemStack stack) {
            return MaoTerceiraPessoa.EXTENSOES.getArmPose(entity, hand, stack);
        }

        public BlockEntityWithoutLevelRenderer getCustomRenderer() {
            if (desenho == null) {
                desenho = new Desenho(Minecraft.m_91087_());
            }
            return desenho;
        }
    };
    @Nullable
    private static Desenho desenho;

    private NomeNaFita() {
    }

    @SubscribeEvent
    public static void modelos(ModelEvent.ModifyBakingResult e) {
        for (String nome : new String[]{"fita_vhs", "fita_cassete"}) {
            ModelResourceLocation onde = new ModelResourceLocation(CineBloco.id(nome), "inventory");
            BakedModel m = (BakedModel)e.getModels().get(onde);
            if (m == null || m instanceof DaFita) continue;
            e.getModels().put(onde, new DaFita(m));
        }
    }

    private static void escrever(Font font, String nome, boolean vhs, PoseStack pose, MultiBufferSource buffers, int light) {
        pose.m_85836_();
        pose.m_85841_(0.0625f, 0.0625f, 0.0625f);
        if (vhs) {
            float ux = (VHS_ET[2] - VHS_ET[0]) / 168.0f;
            float uy = (VHS_ET[3] - VHS_ET[1]) / 34.0f;
            String visto = Draw.ellipsize(font, nome, 138);
            pose.m_85836_();
            pose.m_252880_(VHS_ET[0], VHS_ET[3], 8.832f);
            pose.m_85841_(ux, -uy, 1.0f);
            NomeNaFita.texto(font, visto, 12, 5, -14141841, pose, buffers, light);
            NomeNaFita.texto(font, "VHS", 12, 21, -6939110, pose, buffers, light);
            pose.m_85849_();
            if (!visto.isEmpty()) {
                pose.m_85836_();
                pose.m_252880_(0.0f, 11.532001f, 0.0f);
                pose.m_252781_(Axis.f_252529_.m_252977_(-90.0f));
                pose.m_252880_(VHS_ET[0] + 12.0f * ux, -8.0f + 4.0f * uy, 0.0f);
                pose.m_85841_(ux, -uy, 1.0f);
                NomeNaFita.texto(font, visto, 0, 0, -14141841, pose, buffers, light);
                pose.m_85849_();
            }
        } else {
            float ux = (K7_ET[2] - K7_ET[0]) / 158.0f;
            float uy = (K7_ET[3] - K7_ET[1]) / 72.0f;
            String visto = Draw.ellipsize(font, nome, 134);
            for (int lado = 0; lado < 2; ++lado) {
                pose.m_85836_();
                if (lado == 1) {
                    pose.m_252880_(8.0f, 0.0f, 8.0f);
                    pose.m_252781_(Axis.f_252436_.m_252977_(180.0f));
                    pose.m_252880_(-8.0f, 0.0f, -8.0f);
                }
                pose.m_252880_(K7_ET[0], K7_ET[3], 8.632f);
                pose.m_85841_(ux, -uy, 1.0f);
                NomeNaFita.texto(font, lado == 0 ? "A" : "B", 5, 3, -1, pose, buffers, light);
                NomeNaFita.texto(font, visto, 6, 18, -14141841, pose, buffers, light);
                pose.m_85849_();
            }
        }
        pose.m_85849_();
    }

    private static void texto(Font font, String s, int x, int y, int cor, PoseStack pose, MultiBufferSource buffers, int light) {
        if (s.isEmpty()) {
            return;
        }
        font.m_271703_(s, (float)x, (float)y, cor, false, pose.m_85850_().m_252922_(), buffers, Font.DisplayMode.POLYGON_OFFSET, 0, light);
    }

    private static final class DaFita
    extends BakedModelWrapper<BakedModel> {
        private final Map<BakedModel, Escrita> escritas = new IdentityHashMap<BakedModel, Escrita>();
        private final ItemOverrides escolha = new ItemOverrides(){

            public BakedModel m_173464_(BakedModel model, ItemStack stack, @Nullable ClientLevel level, @Nullable LivingEntity entity, int seed) {
                BakedModel r = originalModel.m_7343_().m_173464_(originalModel, stack, level, entity, seed);
                return r == null ? null : (BakedModel)escritas.computeIfAbsent(r, Escrita::new);
            }
        };

        DaFita(BakedModel m) {
            super(m);
        }

        public ItemOverrides m_7343_() {
            return this.escolha;
        }
    }

    private static final class Desenho
    extends BlockEntityWithoutLevelRenderer {
        private final Minecraft mc;

        Desenho(Minecraft mc) {
            super(mc.m_167982_(), mc.m_167973_());
            this.mc = mc;
        }

        public void m_108829_(ItemStack stack, ItemDisplayContext ctx, PoseStack pose, MultiBufferSource buffers, int light, int overlay) {
            ItemRenderer ir = this.mc.m_91291_();
            BakedModel m = ir.m_174264_(stack, (Level)this.mc.f_91073_, null, 0);
            if (m instanceof Escrita) {
                Escrita e = (Escrita)m;
                m = e.daVista(ctx);
            }
            if (m.m_7521_()) {
                return;
            }
            for (BakedModel passo : m.getRenderPasses(stack, true)) {
                for (RenderType tipo : passo.getRenderTypes(stack, true)) {
                    VertexConsumer vc = ItemRenderer.m_115222_((MultiBufferSource)buffers, (RenderType)tipo, (boolean)true, (boolean)stack.m_41790_());
                    ir.m_115189_(passo, stack, light, overlay, pose, vc);
                }
            }
            Item item = stack.m_41720_();
            if (item instanceof TapeItem) {
                TapeItem fita = (TapeItem)item;
                NomeNaFita.escrever(this.mc.f_91062_, TapeItem.title(stack).strip(), fita.isVhs(), pose, buffers, light);
            }
        }
    }

    private static final class Desenhada
    extends BakedModelWrapper<BakedModel> {
        Desenhada(BakedModel m) {
            super(m);
        }

        public boolean m_7521_() {
            return true;
        }

        public BakedModel applyTransform(ItemDisplayContext ctx, PoseStack pose, boolean leftHand) {
            BakedModel p = this.originalModel.applyTransform(ctx, pose, leftHand);
            return p == this.originalModel ? this : new Desenhada(p);
        }
    }

    private static final class Escrita
    extends BakedModelWrapper<BakedModel> {
        private final Map<BakedModel, Desenhada> desenhadas = new IdentityHashMap<BakedModel, Desenhada>();

        Escrita(BakedModel m) {
            super(m);
        }

        BakedModel daVista(ItemDisplayContext ctx) {
            return this.originalModel.applyTransform(ctx, new PoseStack(), false);
        }

        public BakedModel applyTransform(ItemDisplayContext ctx, PoseStack pose, boolean leftHand) {
            BakedModel p = this.originalModel.applyTransform(ctx, pose, leftHand);
            return ctx == ItemDisplayContext.GUI ? p : (BakedModel)this.desenhadas.computeIfAbsent(p, Desenhada::new);
        }
    }
}

