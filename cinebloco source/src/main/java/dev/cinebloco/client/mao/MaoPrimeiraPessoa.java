/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.mojang.blaze3d.vertex.PoseStack
 *  com.mojang.math.Axis
 *  net.minecraft.Util
 *  net.minecraft.client.Minecraft
 *  net.minecraft.client.model.HumanoidModel$ArmPose
 *  net.minecraft.client.model.PlayerModel
 *  net.minecraft.client.model.geom.ModelPart
 *  net.minecraft.client.player.AbstractClientPlayer
 *  net.minecraft.client.player.LocalPlayer
 *  net.minecraft.client.renderer.MultiBufferSource
 *  net.minecraft.client.renderer.entity.EntityRenderer
 *  net.minecraft.client.renderer.entity.player.PlayerRenderer
 *  net.minecraft.client.renderer.texture.OverlayTexture
 *  net.minecraft.client.resources.model.BakedModel
 *  net.minecraft.client.resources.sounds.SimpleSoundInstance
 *  net.minecraft.client.resources.sounds.SoundInstance
 *  net.minecraft.sounds.SoundEvent
 *  net.minecraft.sounds.SoundEvents
 *  net.minecraft.util.Mth
 *  net.minecraft.world.InteractionHand
 *  net.minecraft.world.entity.Entity
 *  net.minecraft.world.entity.HumanoidArm
 *  net.minecraft.world.entity.LivingEntity
 *  net.minecraft.world.item.ItemDisplayContext
 *  net.minecraft.world.item.ItemStack
 *  net.minecraftforge.api.distmarker.Dist
 *  net.minecraftforge.client.event.RenderGuiOverlayEvent$Pre
 *  net.minecraftforge.client.event.RenderHandEvent
 *  net.minecraftforge.client.gui.overlay.VanillaGuiOverlay
 *  net.minecraftforge.eventbus.api.SubscribeEvent
 *  net.minecraftforge.fml.common.Mod$EventBusSubscriber
 *  net.minecraftforge.fml.common.Mod$EventBusSubscriber$Bus
 *  org.joml.Quaternionf
 *  org.joml.Vector3f
 *  org.joml.Vector3fc
 */
package dev.cinebloco.client.mao;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import dev.cinebloco.client.mao.AnimacaoMao;
import dev.cinebloco.client.mao.Aparelho3D;
import dev.cinebloco.client.mao.Celular3D;
import dev.cinebloco.client.mao.MaoAdiada;
import dev.cinebloco.client.mao.MaoEstado;
import dev.cinebloco.client.mao.MaoFisica;
import dev.cinebloco.client.mao.MaoTerceiraPessoa;
import dev.cinebloco.client.mao.PecasSoltas;
import dev.cinebloco.client.mao.Pod3D;
import dev.cinebloco.client.peraos.PeraOS;
import dev.cinebloco.client.peraos.Tela;
import dev.cinebloco.client.peraos.TelaViva;
import dev.cinebloco.client.peraos.Visor;
import dev.cinebloco.client.peraos.ZoomRapido;
import dev.cinebloco.client.perapod.PodTela;
import dev.cinebloco.client.perapod.PodViva;
import dev.cinebloco.item.AparelhoItem;
import dev.cinebloco.item.Mp3Item;
import dev.cinebloco.item.PhoneItem;
import dev.cinebloco.item.TabletItem;
import net.minecraft.Util;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.player.PlayerRenderer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RenderGuiOverlayEvent;
import net.minecraftforge.client.event.RenderHandEvent;
import net.minecraftforge.client.gui.overlay.VanillaGuiOverlay;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import org.joml.Quaternionf;
import org.joml.Vector3f;
import org.joml.Vector3fc;

@Mod.EventBusSubscriber(modid="cinebloco", value={Dist.CLIENT}, bus=Mod.EventBusSubscriber.Bus.FORGE)
public final class MaoPrimeiraPessoa {
    private static final AnimacaoMao.Pose BRACO = new AnimacaoMao.Pose();
    private static final AnimacaoMao.Pose BRACO2 = new AnimacaoMao.Pose();
    private static final AnimacaoMao.Pose ITEM = new AnimacaoMao.Pose();
    private static final AnimacaoMao.Pose TMP = new AnimacaoMao.Pose();
    private static int acendendo;
    private static final Quaternionf Q;
    private static final float FIRME_OLHANDO = 0.8f;

    private MaoPrimeiraPessoa() {
    }

    public static int acendendo() {
        return acendendo;
    }

    static void acender(int nivel) {
        acendendo = nivel;
    }

    @SubscribeEvent
    public static void mao(RenderHandEvent e) {
        float liga;
        AnimacaoMao.Conjunto c;
        Minecraft mc = Minecraft.m_91087_();
        LocalPlayer p = mc.f_91074_;
        if (p == null) {
            return;
        }
        if (Celular3D.zoomVisivel()) {
            if (e.getHand() == ZoomRapido.mao()) {
                e.setCanceled(true);
                if (Visor.adiarAparelho()) {
                    MaoAdiada.guardar(e.getPoseStack(), e.getPackedLight(), true);
                } else {
                    Celular3D.desenharZoom(e.getPoseStack(), e.getMultiBufferSource(), e.getPackedLight(), p);
                }
                return;
            }
            if (Celular3D.zoomDuasMaos()) {
                e.setCanceled(true);
                return;
            }
        }
        if (Pod3D.naCara(e.getHand())) {
            e.setCanceled(true);
            Pod3D.desenharNaMao(e.getPoseStack(), e.getMultiBufferSource(), e.getPackedLight(), p);
            return;
        }
        if (Pod3D.escondeOutra(e.getHand())) {
            e.setCanceled(true);
            return;
        }
        if (Celular3D.naCara(e.getHand())) {
            e.setCanceled(true);
            if (Visor.adiarAparelho()) {
                MaoAdiada.guardar(e.getPoseStack(), e.getPackedLight(), false);
            } else {
                Celular3D.desenharNaMao(e.getPoseStack(), e.getMultiBufferSource(), e.getPackedLight(), p);
            }
            return;
        }
        if (Celular3D.escondeOutra(e.getHand())) {
            e.setCanceled(true);
            return;
        }
        MaoEstado.Lado l = MaoEstado.lado(e.getHand());
        if (!l.ativo && e.getHand() == InteractionHand.MAIN_HAND && p.m_21205_().m_41619_() && MaoEstado.duasMaos(InteractionHand.OFF_HAND)) {
            e.setCanceled(true);
            return;
        }
        if (!l.ativo) {
            AnimacaoMao.Conjunto c2;
            ItemStack mostra = e.getItemStack();
            AnimacaoMao.Conjunto conjunto = c2 = mostra.m_41619_() ? null : AnimacaoMao.de(mostra.m_41720_());
            if (c2 != null && !c2.primeira().isEmpty()) {
                e.setCanceled(true);
            }
            return;
        }
        e.setCanceled(true);
        AnimacaoMao.Conjunto conjunto = c = l.item == null ? null : AnimacaoMao.de(l.item);
        if (c == null) {
            return;
        }
        boolean direita = e.getHand() == InteractionHand.MAIN_HAND == (p.m_5737_() == HumanoidArm.RIGHT);
        MaoEstado.Primeira r = MaoEstado.posePrimeira(l, c, BRACO, BRACO2, ITEM);
        if (!r.visivel()) {
            return;
        }
        if (!direita) {
            MaoEstado.espelho(BRACO);
            MaoEstado.espelho(BRACO2);
            MaoEstado.espelho(ITEM);
        }
        if ((liga = MaoPrimeiraPessoa.botaoLigar(l)) > 0.0f) {
            float m = direita ? 1.0f : -1.0f;
            MaoPrimeiraPessoa.BRACO.pos.add(-0.55f * m * liga, 1.1f * liga, 0.15f * liga);
            MaoPrimeiraPessoa.ITEM.pos.add(-0.22f * m * liga, 0.05f * liga, 0.0f);
            MaoPrimeiraPessoa.ITEM.rot.rotateY(-m * 4.0f * ((float)Math.PI / 180) * liga);
        }
        InteractionHand outra = e.getHand() == InteractionHand.MAIN_HAND ? InteractionHand.OFF_HAND : InteractionHand.MAIN_HAND;
        boolean ocupada = !p.m_21120_(outra).m_41619_();
        boolean esquerdo = r.esquerdo() && !ocupada;
        long agora = Util.m_137569_();
        float dt = (float)(agora - l.nanosConviver) / 1.0E9f;
        l.nanosConviver = agora;
        float uma = l.umaMao.passo(dt, ocupada && (MaoEstado.duasMaosNoMeio(c) || c.conviver().temOcupada()) ? 1.0f : 0.0f);
        float esp = l.espaco.passo(dt, MaoEstado.inspecionando(outra) ? 1.0f : 0.0f);
        float olha = l.olhando.passo(dt, MaoEstado.inspecionando(e.getHand()) ? 1.0f : 0.0f);
        PoseStack ps = e.getPoseStack();
        MultiBufferSource buf = e.getMultiBufferSource();
        int light = e.getPackedLight();
        ps.m_85836_();
        MaoFisica.aplicar(ps, direita, MaoPrimeiraPessoa.ITEM.pos, 0.8f * olha, c.fisica());
        MaoPrimeiraPessoa.conviver(ps, c, direita, uma, esp);
        MaoPrimeiraPessoa.soco(ps, e.getSwingProgress(), direita);
        MaoPrimeiraPessoa.braco(ps, buf, light, p, BRACO, direita);
        if (esquerdo) {
            MaoPrimeiraPessoa.braco(ps, buf, light, p, BRACO2, !direita);
        }
        int luz = PhoneItem.is(l.stack) ? (l.ligou ? 1 : 0) : r.luz();
        MaoPrimeiraPessoa.item(ps, buf, light, p, l, c, direita, luz, liga);
        ps.m_85849_();
    }

    private static float botaoLigar(MaoEstado.Lado l) {
        long d = Util.m_137550_() - l.ligarEm;
        if (d < 0L || d > 420L || !PhoneItem.is(l.stack)) {
            return 0.0f;
        }
        if (!l.ligou && d >= 100L) {
            l.ligou = true;
            Minecraft.m_91087_().m_91106_().m_120367_((SoundInstance)SimpleSoundInstance.m_119755_((SoundEvent)((SoundEvent)SoundEvents.f_12490_.m_203334_()), (float)2.0f, (float)0.16f));
            PeraOS.de(TabletItem.is(l.stack) ? Tela.Modelo.TABLET : Tela.Modelo.CELULAR).acender();
        }
        if (d < 100L) {
            return MaoPrimeiraPessoa.suave((float)d / 100.0f);
        }
        if (d < 190L) {
            return 1.0f;
        }
        return 1.0f - MaoPrimeiraPessoa.suave((float)(d - 190L) / 230.0f);
    }

    private static float suave(float x) {
        x = Math.max(0.0f, Math.min(1.0f, x));
        return x * x * (3.0f - 2.0f * x);
    }

    static void conviver(PoseStack ps, AnimacaoMao.Conjunto c, boolean direita, float uma, float esp) {
        float m = direita ? 1.0f : -1.0f;
        AnimacaoMao.Conviver cv = c.conviver();
        if (esp > 0.001f) {
            ps.m_252880_(m * cv.ex() * esp / 16.0f, cv.ey() * esp / 16.0f, cv.ez() * esp / 16.0f);
        }
        if (uma > 0.001f) {
            AnimacaoMao.Clipe pa = c.p("parado");
            if (pa == null) {
                return;
            }
            pa.osso("braco", 0.0f, TMP);
            Vector3f g = MaoPrimeiraPessoa.TMP.rot.transform(new Vector3f(1.0f, -10.0f, 0.0f)).add((Vector3fc)MaoPrimeiraPessoa.TMP.pos);
            g.x *= m;
            ps.m_252880_((m * cv.ox() * uma + g.x) / 16.0f, (cv.oy() * uma + g.y) / 16.0f, (cv.oz() * uma + g.z) / 16.0f);
            ps.m_252781_(Axis.f_252403_.m_252977_(-m * cv.giro() * uma));
            ps.m_252781_(Axis.f_252529_.m_252977_(cv.arfa() * uma));
            ps.m_252880_(-g.x / 16.0f, -g.y / 16.0f, -g.z / 16.0f);
        }
    }

    @SubscribeEvent
    public static void mira(RenderGuiOverlayEvent.Pre e) {
        if ((Celular3D.ativo() || Celular3D.zoomVisivel() || Pod3D.ativo()) && e.getOverlay().id().equals((Object)VanillaGuiOverlay.CROSSHAIR.id())) {
            e.setCanceled(true);
        }
    }

    private static void soco(PoseStack ps, float sw, boolean direita) {
        if (sw <= 0.0f) {
            return;
        }
        float r = Mth.m_14116_((float)sw);
        float s = direita ? 1.0f : -1.0f;
        ps.m_252880_(s * -0.4f * Mth.m_14031_((float)(r * (float)Math.PI)), 0.2f * Mth.m_14031_((float)(r * ((float)Math.PI * 2))), -0.2f * Mth.m_14031_((float)(sw * (float)Math.PI)));
        float px = MaoPrimeiraPessoa.ITEM.pos.x / 16.0f;
        float py = MaoPrimeiraPessoa.ITEM.pos.y / 16.0f;
        float pz = MaoPrimeiraPessoa.ITEM.pos.z / 16.0f;
        ps.m_252880_(px, py, pz);
        ps.m_252781_(Axis.f_252529_.m_252977_(-35.0f * Mth.m_14031_((float)(r * (float)Math.PI))));
        ps.m_252781_(Axis.f_252403_.m_252977_(s * -12.0f * Mth.m_14031_((float)(r * (float)Math.PI))));
        ps.m_252880_(-px, -py, -pz);
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    static void braco(PoseStack ps, MultiBufferSource buf, int light, LocalPlayer p, AnimacaoMao.Pose pose, boolean direito) {
        EntityRenderer entityRenderer = Minecraft.m_91087_().m_91290_().m_114382_((Entity)p);
        if (!(entityRenderer instanceof PlayerRenderer)) {
            return;
        }
        PlayerRenderer r = (PlayerRenderer)entityRenderer;
        PlayerModel m = (PlayerModel)r.m_7200_();
        MaoTerceiraPessoa.primeiraPessoa = true;
        try {
            m.f_102608_ = 0.0f;
            m.f_102817_ = false;
            m.f_102818_ = 0.0f;
            m.f_102816_ = HumanoidModel.ArmPose.EMPTY;
            m.f_102815_ = HumanoidModel.ArmPose.EMPTY;
            m.m_6973_((LivingEntity)p, 0.0f, 0.0f, 0.0f, 0.0f, 0.0f);
            ModelPart arm = direito ? m.f_102811_ : m.f_102812_;
            ps.m_85836_();
            ps.m_252880_(pose.pos.x / 16.0f, pose.pos.y / 16.0f, pose.pos.z / 16.0f);
            ps.m_252781_(pose.rot);
            ps.m_252781_(Axis.f_252403_.m_252977_(180.0f));
            if ("slim".equals(p.m_108564_())) {
                ps.m_252880_((direito ? -0.5f : 0.5f) / 16.0f, 0.0f, 0.0f);
            }
            ps.m_252781_(Q.rotationZYX(arm.f_104205_, arm.f_104204_, 0.0f).conjugate());
            ps.m_252880_(-arm.f_104200_ / 16.0f, -arm.f_104201_ / 16.0f, -arm.f_104202_ / 16.0f);
            if (direito) {
                r.m_117770_(ps, buf, light, (AbstractClientPlayer)p);
            } else {
                r.m_117813_(ps, buf, light, (AbstractClientPlayer)p);
            }
            ps.m_85849_();
        }
        finally {
            MaoTerceiraPessoa.primeiraPessoa = false;
        }
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    private static void item(PoseStack ps, MultiBufferSource buf, int light, LocalPlayer p, MaoEstado.Lado l, AnimacaoMao.Conjunto c, boolean direita, int luz, float liga) {
        BakedModel podApagado;
        Minecraft mc = Minecraft.m_91087_();
        ItemStack stack = l.stack;
        float escala = c.escala();
        ps.m_85836_();
        ps.m_252880_(MaoPrimeiraPessoa.ITEM.pos.x / 16.0f, MaoPrimeiraPessoa.ITEM.pos.y / 16.0f, MaoPrimeiraPessoa.ITEM.pos.z / 16.0f);
        ps.m_252781_(MaoPrimeiraPessoa.ITEM.rot);
        ps.m_85841_(escala, escala, escala);
        boolean viva = luz != 0 && PhoneItem.is(stack) && TelaViva.vivaPara(stack) && Celular3D.telaVivaPronta(TabletItem.is(stack));
        BakedModel bakedModel = podApagado = Mp3Item.is(stack) ? Pod3D.apagado(stack) : null;
        if (podApagado != null) {
            mc.m_91291_().m_115143_(stack, ItemDisplayContext.NONE, !direita, ps, buf, light, OverlayTexture.f_118083_, podApagado);
            float bp = PodTela.brilho();
            if (bp > 0.01f && PodViva.viva()) {
                Pod3D.telaNoItem(ps, buf, bp);
            }
        } else if (!(PhoneItem.is(stack) && Aparelho3D.desenhar(stack, luz != 0 && !viva, ps, buf, light, !direita, liga, 0.0f) || c.temPecas() && PecasSoltas.desenhar(stack, c, luz, ps, buf, light, !direita, c.escala(), osso -> MaoEstado.pecaPrimeira(l, c, osso, new AnimacaoMao.Pose())))) {
            BakedModel model;
            acendendo = stack.m_41720_() instanceof AparelhoItem ? luz : 0;
            try {
                model = mc.m_91291_().m_174264_(stack, p.m_9236_(), (LivingEntity)(luz != 0 ? p : null), p.m_19879_());
            }
            finally {
                acendendo = 0;
            }
            mc.m_91291_().m_115143_(stack, ItemDisplayContext.NONE, !direita, ps, buf, light, OverlayTexture.f_118083_, model);
        }
        if (viva) {
            Celular3D.telaNoItem(ps, buf, TabletItem.is(stack));
        }
        ps.m_85849_();
    }

    static {
        Q = new Quaternionf();
    }
}

