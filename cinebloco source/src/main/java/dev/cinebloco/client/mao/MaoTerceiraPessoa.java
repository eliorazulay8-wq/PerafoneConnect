/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.mojang.blaze3d.vertex.PoseStack
 *  com.mojang.math.Axis
 *  javax.annotation.Nullable
 *  net.minecraft.Util
 *  net.minecraft.client.Minecraft
 *  net.minecraft.client.model.EntityModel
 *  net.minecraft.client.model.HumanoidModel
 *  net.minecraft.client.model.HumanoidModel$ArmPose
 *  net.minecraft.client.model.PlayerModel
 *  net.minecraft.client.model.geom.ModelPart
 *  net.minecraft.client.player.AbstractClientPlayer
 *  net.minecraft.client.renderer.ItemInHandRenderer
 *  net.minecraft.client.renderer.MultiBufferSource
 *  net.minecraft.client.renderer.entity.LivingEntityRenderer
 *  net.minecraft.client.renderer.entity.RenderLayerParent
 *  net.minecraft.client.renderer.entity.layers.PlayerItemInHandLayer
 *  net.minecraft.client.renderer.entity.layers.RenderLayer
 *  net.minecraft.client.renderer.entity.player.PlayerRenderer
 *  net.minecraft.client.renderer.texture.OverlayTexture
 *  net.minecraft.client.resources.model.BakedModel
 *  net.minecraft.util.Mth
 *  net.minecraft.world.InteractionHand
 *  net.minecraft.world.entity.HumanoidArm
 *  net.minecraft.world.entity.LivingEntity
 *  net.minecraft.world.entity.player.Player
 *  net.minecraft.world.item.ItemDisplayContext
 *  net.minecraft.world.item.ItemStack
 *  net.minecraftforge.api.distmarker.Dist
 *  net.minecraftforge.client.event.EntityRenderersEvent$AddLayers
 *  net.minecraftforge.client.event.RenderLivingEvent$Pre
 *  net.minecraftforge.client.event.RenderPlayerEvent$Pre
 *  net.minecraftforge.client.extensions.common.IClientItemExtensions
 *  net.minecraftforge.eventbus.api.SubscribeEvent
 *  net.minecraftforge.fml.common.Mod$EventBusSubscriber
 *  net.minecraftforge.fml.common.Mod$EventBusSubscriber$Bus
 *  net.minecraftforge.fml.util.ObfuscationReflectionHelper
 *  org.joml.Matrix3f
 *  org.joml.Quaternionf
 *  org.joml.Quaternionfc
 */
package dev.cinebloco.client.mao;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import dev.cinebloco.CineBloco;
import dev.cinebloco.client.mao.AnimacaoMao;
import dev.cinebloco.client.mao.Celular3D;
import dev.cinebloco.client.mao.MaoEstado;
import dev.cinebloco.client.mao.MaoPrimeiraPessoa;
import dev.cinebloco.client.mao.PecasSoltas;
import dev.cinebloco.client.mao.Pod3D;
import dev.cinebloco.client.peraos.Selfie;
import dev.cinebloco.client.peraos.TelaViva;
import dev.cinebloco.client.perapod.PodTela;
import dev.cinebloco.client.perapod.PodViva;
import dev.cinebloco.item.AparelhoItem;
import dev.cinebloco.item.Mp3Item;
import dev.cinebloco.item.PhoneItem;
import dev.cinebloco.item.TabletItem;
import java.util.List;
import javax.annotation.Nullable;
import net.minecraft.Util;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.ItemInHandRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.PlayerItemInHandLayer;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.entity.player.PlayerRenderer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.client.event.RenderLivingEvent;
import net.minecraftforge.client.event.RenderPlayerEvent;
import net.minecraftforge.client.extensions.common.IClientItemExtensions;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.util.ObfuscationReflectionHelper;
import org.joml.Matrix3f;
import org.joml.Quaternionf;
import org.joml.Quaternionfc;

@Mod.EventBusSubscriber(modid="cinebloco", value={Dist.CLIENT}, bus=Mod.EventBusSubscriber.Bus.MOD)
public final class MaoTerceiraPessoa {
    static boolean primeiraPessoa;
    @Nullable
    private static HumanoidModel.ArmPose pose;
    public static final IClientItemExtensions EXTENSOES;
    private static final MaoEstado.Terceira POSE;
    private static final Quaternionf Q;
    private static final Matrix3f M;
    private static final float[] POSE_SELFIE;
    private static float forca;
    private static long poseNanos;

    private MaoTerceiraPessoa() {
    }

    public static HumanoidModel.ArmPose pose() {
        if (pose == null) {
            pose = HumanoidModel.ArmPose.create((String)"CINEBLOCO_SEGURAR", (boolean)false, MaoTerceiraPessoa::posar);
        }
        return pose;
    }

    private static void posar(HumanoidModel<?> model, LivingEntity e, HumanoidArm arm) {
        ItemStack outro;
        ItemStack outro2;
        ItemStack stack;
        if (primeiraPessoa) {
            return;
        }
        boolean principal = arm == e.m_5737_();
        ItemStack itemStack = stack = principal ? e.m_21205_() : e.m_21206_();
        if (e == Minecraft.m_91087_().f_91074_ && Selfie.visivel()) {
            ItemStack itemStack2 = outro2 = principal ? e.m_21206_() : e.m_21205_();
            if (PhoneItem.is(stack)) {
                MaoTerceiraPessoa.bracoDoCelular(model, e, arm);
                return;
            }
            if (stack.m_41619_() && PhoneItem.is(outro2)) {
                MaoTerceiraPessoa.bracoLivre(model, e, arm);
                return;
            }
        }
        if (stack.m_41619_()) {
            boolean esquerdaItem;
            AnimacaoMao.Conjunto co;
            outro2 = principal ? e.m_21206_() : e.m_21205_();
            AnimacaoMao.Conjunto conjunto = co = outro2.m_41619_() ? null : AnimacaoMao.de(outro2.m_41720_());
            if (co == null) {
                return;
            }
            MaoEstado.poseTerceira(e, co, !principal, POSE);
            boolean bl = esquerdaItem = arm != HumanoidArm.LEFT;
            if (MaoTerceiraPessoa.POSE.esquerdo) {
                MaoTerceiraPessoa.girar(arm == HumanoidArm.LEFT ? model.f_102812_ : model.f_102811_, Q.set((Quaternionfc)MaoTerceiraPessoa.POSE.braco2), esquerdaItem);
            }
            return;
        }
        AnimacaoMao.Conjunto c = AnimacaoMao.de(stack.m_41720_());
        if (c == null) {
            return;
        }
        MaoEstado.poseTerceira(e, c, principal, POSE);
        boolean esquerda = arm == HumanoidArm.LEFT;
        MaoTerceiraPessoa.girar(esquerda ? model.f_102812_ : model.f_102811_, Q.set((Quaternionfc)MaoTerceiraPessoa.POSE.braco), esquerda);
        ItemStack itemStack3 = outro = principal ? e.m_21206_() : e.m_21205_();
        if (MaoTerceiraPessoa.POSE.esquerdo && outro.m_41619_()) {
            MaoTerceiraPessoa.girar(esquerda ? model.f_102811_ : model.f_102812_, Q.set((Quaternionfc)MaoTerceiraPessoa.POSE.braco2), esquerda);
        }
        if (!principal && AnimacaoMao.de(e.m_21205_().m_41720_()) != null) {
            return;
        }
        float[] h = MaoTerceiraPessoa.euler(MaoTerceiraPessoa.jogo(Q.set((Quaternionfc)MaoTerceiraPessoa.POSE.cabeca), esquerda));
        model.f_102808_.f_104203_ += h[0];
        model.f_102808_.f_104204_ += h[1];
        model.f_102808_.f_104205_ = h[2];
    }

    static boolean selfie(LivingEntity e, ItemStack stack) {
        return e == Minecraft.m_91087_().f_91074_ && Selfie.visivel() && PhoneItem.is(stack);
    }

    @Nullable
    private static float[] alvoDa(Selfie.Pose p) {
        float[] fArray;
        switch (p) {
            case TCHAU: {
                float[] fArray2 = new float[7];
                fArray2[0] = -2.85f;
                fArray2[1] = 0.0f;
                fArray2[2] = -0.15f;
                fArray2[3] = 0.0f;
                fArray2[4] = 0.0f;
                fArray2[5] = 0.0f;
                fArray = fArray2;
                fArray2[6] = 0.32f;
                break;
            }
            case PAZ: {
                float[] fArray3 = new float[7];
                fArray3[0] = -2.65f;
                fArray3[1] = 0.15f;
                fArray3[2] = 0.3f;
                fArray3[3] = 0.0f;
                fArray3[4] = 0.0f;
                fArray3[5] = -0.08f;
                fArray = fArray3;
                fArray3[6] = 0.0f;
                break;
            }
            case JOINHA: {
                float[] fArray4 = new float[7];
                fArray4[0] = -2.3f;
                fArray4[1] = -0.2f;
                fArray4[2] = -0.3f;
                fArray4[3] = 0.0f;
                fArray4[4] = 0.0f;
                fArray4[5] = 0.05f;
                fArray = fArray4;
                fArray4[6] = 0.0f;
                break;
            }
            case PENSANDO: {
                float[] fArray5 = new float[7];
                fArray5[0] = -2.0f;
                fArray5[1] = 0.38f;
                fArray5[2] = 0.05f;
                fArray5[3] = 0.12f;
                fArray5[4] = 0.0f;
                fArray5[5] = 0.12f;
                fArray = fArray5;
                fArray5[6] = 0.0f;
                break;
            }
            case DAB: {
                float[] fArray6 = new float[7];
                fArray6[0] = -2.25f;
                fArray6[1] = 0.95f;
                fArray6[2] = 0.2f;
                fArray6[3] = 0.45f;
                fArray6[4] = -0.35f;
                fArray6[5] = 0.0f;
                fArray = fArray6;
                fArray6[6] = 0.0f;
                break;
            }
            default: {
                fArray = null;
            }
        }
        return fArray;
    }

    private static void andarPose() {
        float dt;
        long agora = Util.m_137569_();
        float f = dt = poseNanos == 0L ? 1.0f : Math.min(0.1f, (float)(agora - poseNanos) / 1.0E9f);
        if (dt < 0.002f) {
            return;
        }
        poseNanos = agora;
        float[] alvo = MaoTerceiraPessoa.alvoDa(Selfie.pose);
        float a = 1.0f - (float)Math.exp(-dt * 11.0f);
        if (alvo != null) {
            if (forca < 0.02f) {
                System.arraycopy(alvo, 0, POSE_SELFIE, 0, 7);
            } else {
                for (int i = 0; i < 7; ++i) {
                    int n = i;
                    POSE_SELFIE[n] = POSE_SELFIE[n] + (alvo[i] - POSE_SELFIE[i]) * a;
                }
            }
        }
        forca += ((float)(alvo != null ? 1 : 0) - forca) * a;
    }

    private static float naSelfie() {
        return Math.min(1.0f, Selfie.giro() * 2.0f);
    }

    private static void bracoDoCelular(HumanoidModel<?> model, LivingEntity e, HumanoidArm arm) {
        MaoTerceiraPessoa.andarPose();
        float k = MaoTerceiraPessoa.naSelfie();
        boolean esquerda = arm == HumanoidArm.LEFT;
        ModelPart b = esquerda ? model.f_102812_ : model.f_102811_;
        float m = esquerda ? -1.0f : 1.0f;
        float[] mira = Selfie.miraDoBraco(e.m_5686_(Minecraft.m_91087_().m_91296_()));
        b.f_104203_ = Mth.m_14179_((float)k, (float)b.f_104203_, (float)mira[0]);
        b.f_104204_ = Mth.m_14179_((float)k, (float)b.f_104204_, (float)(mira[1] * m));
        b.f_104205_ = Mth.m_14179_((float)k, (float)b.f_104205_, (float)0.0f);
        float f = forca * k;
        float l = m;
        model.f_102808_.f_104203_ += POSE_SELFIE[3] * f;
        model.f_102808_.f_104204_ += POSE_SELFIE[4] * l * f;
        model.f_102808_.f_104205_ = POSE_SELFIE[5] * l * f;
    }

    private static void bracoLivre(HumanoidModel<?> model, LivingEntity e, HumanoidArm arm) {
        MaoTerceiraPessoa.andarPose();
        float f = forca * MaoTerceiraPessoa.naSelfie();
        if (f < 0.001f) {
            return;
        }
        boolean esquerda = arm == HumanoidArm.LEFT;
        ModelPart b = esquerda ? model.f_102812_ : model.f_102811_;
        float l = esquerda ? 1.0f : -1.0f;
        float t = ((float)e.f_19797_ + Minecraft.m_91087_().m_91296_()) / 20.0f;
        float z = POSE_SELFIE[2] - POSE_SELFIE[6] * (float)Math.sin(t * 11.0f);
        b.f_104203_ = Mth.m_14179_((float)f, (float)b.f_104203_, (float)POSE_SELFIE[0]);
        b.f_104204_ = Mth.m_14179_((float)f, (float)b.f_104204_, (float)(POSE_SELFIE[1] * l));
        b.f_104205_ = Mth.m_14179_((float)f, (float)b.f_104205_, (float)(z * l));
    }

    private static void girar(ModelPart parte, Quaternionf q, boolean esquerda) {
        float[] g = MaoTerceiraPessoa.euler(MaoTerceiraPessoa.jogo(q, esquerda));
        parte.f_104203_ = g[0];
        parte.f_104204_ = g[1];
        parte.f_104205_ = g[2];
    }

    private static Quaternionf jogo(Quaternionf q, boolean esquerda) {
        q.set(-q.x, -q.y, q.z, q.w);
        if (esquerda) {
            q.set(q.x, -q.y, -q.z, q.w);
        }
        return q;
    }

    private static float[] euler(Quaternionf q) {
        q.get(M);
        float y = (float)Math.asin(-Math.max(-1.0f, Math.min(1.0f, M.m02())));
        float x = (float)Math.atan2(M.m12(), M.m22());
        float z = (float)Math.atan2(M.m01(), M.m00());
        return new float[]{x, y, z};
    }

    @SubscribeEvent
    public static void camadas(EntityRenderersEvent.AddLayers e) {
        for (String skin : e.getSkins()) {
            LivingEntityRenderer livingEntityRenderer = e.getSkin(skin);
            if (!(livingEntityRenderer instanceof PlayerRenderer)) continue;
            PlayerRenderer r = (PlayerRenderer)livingEntityRenderer;
            try {
                List layers = (List)ObfuscationReflectionHelper.getPrivateValue(LivingEntityRenderer.class, (Object)r, (String)"f_115291_");
                if (layers == null) continue;
                for (int i = 0; i < layers.size(); ++i) {
                    if (((RenderLayer)layers.get(i)).getClass() != PlayerItemInHandLayer.class) continue;
                    layers.set(i, new Camada((RenderLayerParent<AbstractClientPlayer, PlayerModel<AbstractClientPlayer>>)r, e.getContext().m_234598_()));
                }
            }
            catch (RuntimeException ex) {
                CineBloco.LOG.warn("[CineBloco] sem a camada do item na m\u00e3o (3\u00aa pessoa fica com o encaixe do jogo): {}", (Object)ex.toString());
            }
        }
    }

    static {
        EXTENSOES = new IClientItemExtensions(){

            public HumanoidModel.ArmPose getArmPose(LivingEntity entity, InteractionHand hand, ItemStack stack) {
                AnimacaoMao.Conjunto c = stack.m_41619_() ? null : AnimacaoMao.de(stack.m_41720_());
                return c != null && !c.terceira().isEmpty() ? MaoTerceiraPessoa.pose() : null;
            }
        };
        POSE = new MaoEstado.Terceira();
        Q = new Quaternionf();
        M = new Matrix3f();
        POSE_SELFIE = new float[7];
    }

    static final class Camada
    extends PlayerItemInHandLayer<AbstractClientPlayer, PlayerModel<AbstractClientPlayer>> {
        Camada(RenderLayerParent<AbstractClientPlayer, PlayerModel<AbstractClientPlayer>> pai, ItemInHandRenderer mao) {
            super(pai, mao);
        }

        /*
         * WARNING - Removed try catching itself - possible behaviour change.
         */
        protected void m_117184_(LivingEntity e, ItemStack stack, ItemDisplayContext ctx, HumanoidArm arm, PoseStack ps, MultiBufferSource buf, int light) {
            float bp;
            BakedModel podApagado;
            boolean viva;
            block15: {
                BakedModel model;
                Minecraft mc;
                boolean esquerda;
                block14: {
                    ItemStack outroItem;
                    AnimacaoMao.Conjunto c;
                    AnimacaoMao.Conjunto conjunto = c = stack.m_41619_() ? null : AnimacaoMao.de(stack.m_41720_());
                    if (c == null || c.terceira().isEmpty()) {
                        super.m_117184_(e, stack, ctx, arm, ps, buf, light);
                        return;
                    }
                    if (MaoTerceiraPessoa.selfie(e, stack)) {
                        return;
                    }
                    esquerda = arm == HumanoidArm.LEFT;
                    MaoEstado.poseTerceira(e, c, arm == e.m_5737_(), POSE);
                    AnimacaoMao.Pose it = MaoTerceiraPessoa.POSE.item;
                    if (esquerda) {
                        it.pos.x = -it.pos.x;
                        it.rot.set(it.rot.x, -it.rot.y, -it.rot.z, it.rot.w);
                    }
                    mc = Minecraft.m_91087_();
                    ps.m_85836_();
                    ((PlayerModel)this.m_117386_()).m_6002_(arm, ps);
                    ps.m_252781_(Axis.f_252529_.m_252977_(-90.0f));
                    ps.m_252781_(Axis.f_252436_.m_252977_(180.0f));
                    ps.m_252880_((float)(esquerda ? -1 : 1) / 16.0f, 0.125f, -0.625f);
                    viva = e == mc.f_91074_ && PhoneItem.is(stack) && TelaViva.vivaPara(stack) && Celular3D.telaVivaPronta(TabletItem.is(stack));
                    BakedModel bakedModel = podApagado = e == mc.f_91074_ && Mp3Item.is(stack) ? Pod3D.apagado(stack) : null;
                    int luz = stack.m_41720_() instanceof AparelhoItem ? MaoEstado.luzTerceira(e, c, arm == e.m_5737_()) : 0;
                    MaoPrimeiraPessoa.acender(luz);
                    try {
                        model = podApagado != null ? podApagado : (viva ? mc.m_91291_().m_115103_().m_109406_(stack) : mc.m_91291_().m_174264_(stack, e.m_9236_(), e, e.m_19879_() + ctx.ordinal()));
                    }
                    finally {
                        MaoPrimeiraPessoa.acender(0);
                    }
                    model = model.applyTransform(ctx, ps, esquerda);
                    float k = 1.0f / (16.0f * c.escala3p());
                    AnimacaoMao.Uma3 uma = c.uma3();
                    ItemStack itemStack = outroItem = arm == e.m_5737_() ? e.m_21206_() : e.m_21205_();
                    if (uma != null && !outroItem.m_41619_()) {
                        float sx = esquerda ? -1.0f : 1.0f;
                        ps.m_252880_(sx * (uma.pos().x + uma.pega().x) * k, (uma.pos().y + uma.pega().y) * k, (uma.pos().z + uma.pega().z) * k);
                        Quaternionf g = new Quaternionf((Quaternionfc)uma.giro());
                        if (esquerda) {
                            g.set(g.x, -g.y, -g.z, g.w);
                        }
                        ps.m_252781_(g);
                        ps.m_252880_(-sx * uma.pega().x * k, -uma.pega().y * k, -uma.pega().z * k);
                    }
                    ps.m_252880_(it.pos.x * k, it.pos.y * k, it.pos.z * k);
                    ps.m_252781_(it.rot);
                    if (podApagado != null || viva || !c.temPecas()) break block14;
                    if (PecasSoltas.desenhar(stack, c, luz, ps, buf, light, esquerda, c.escala3p(), MaoTerceiraPessoa.POSE.pecas::get)) break block15;
                }
                mc.m_91291_().m_115143_(stack, ItemDisplayContext.NONE, esquerda, ps, buf, light, OverlayTexture.f_118083_, model);
            }
            if (viva) {
                Celular3D.telaNoItem(ps, buf, TabletItem.is(stack));
            }
            if (podApagado != null && (bp = PodTela.brilho()) > 0.01f && PodViva.viva()) {
                Pod3D.telaNoItem(ps, buf, bp);
            }
            ps.m_85849_();
        }
    }

    @Mod.EventBusSubscriber(modid="cinebloco", value={Dist.CLIENT}, bus=Mod.EventBusSubscriber.Bus.FORGE)
    public static final class CabecaReta {
        private CabecaReta() {
        }

        @SubscribeEvent
        public static void antes(RenderLivingEvent.Pre<?, ?> e) {
            EntityModel entityModel = e.getRenderer().m_7200_();
            if (entityModel instanceof HumanoidModel) {
                HumanoidModel m = (HumanoidModel)entityModel;
                m.f_102808_.f_104205_ = 0.0f;
            }
        }
    }

    @Mod.EventBusSubscriber(modid="cinebloco", value={Dist.CLIENT}, bus=Mod.EventBusSubscriber.Bus.FORGE)
    public static final class BracoLivre {
        private BracoLivre() {
        }

        @SubscribeEvent
        public static void antes(RenderPlayerEvent.Pre e) {
            Player p = e.getEntity();
            PlayerModel model = (PlayerModel)e.getRenderer().m_7200_();
            boolean selfie = p == Minecraft.m_91087_().f_91074_ && Selfie.visivel();
            for (InteractionHand h : InteractionHand.values()) {
                HumanoidArm braco;
                boolean usaOs2;
                AnimacaoMao.Conjunto co;
                InteractionHand oh = h == InteractionHand.MAIN_HAND ? InteractionHand.OFF_HAND : InteractionHand.MAIN_HAND;
                ItemStack aqui = p.m_21120_(h);
                ItemStack outro = p.m_21120_(oh);
                if (!aqui.m_41619_() || outro.m_41619_() || (co = AnimacaoMao.de(outro.m_41720_())) == null || co.terceira().isEmpty()) continue;
                AnimacaoMao.Clipe seg = co.t("segurar");
                boolean bl = usaOs2 = seg != null && seg.tem("braco2") || MaoEstado.emFoco((LivingEntity)p) || selfie && PhoneItem.is(outro);
                if (!usaOs2) continue;
                HumanoidArm humanoidArm = braco = h == InteractionHand.MAIN_HAND ? p.m_5737_() : p.m_5737_().m_20828_();
                if (braco == HumanoidArm.RIGHT) {
                    model.f_102816_ = MaoTerceiraPessoa.pose();
                    continue;
                }
                model.f_102815_ = MaoTerceiraPessoa.pose();
            }
        }
    }
}

