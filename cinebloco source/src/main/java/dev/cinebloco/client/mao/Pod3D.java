/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.mojang.blaze3d.platform.InputConstants
 *  com.mojang.blaze3d.platform.InputConstants$Key
 *  com.mojang.blaze3d.platform.InputConstants$Type
 *  com.mojang.blaze3d.platform.Window
 *  com.mojang.blaze3d.systems.RenderSystem
 *  com.mojang.blaze3d.vertex.PoseStack
 *  com.mojang.blaze3d.vertex.VertexConsumer
 *  javax.annotation.Nullable
 *  net.minecraft.Util
 *  net.minecraft.client.KeyMapping
 *  net.minecraft.client.Minecraft
 *  net.minecraft.client.Options
 *  net.minecraft.client.player.Input
 *  net.minecraft.client.player.LocalPlayer
 *  net.minecraft.client.renderer.MultiBufferSource
 *  net.minecraft.client.renderer.texture.OverlayTexture
 *  net.minecraft.client.resources.model.BakedModel
 *  net.minecraft.client.resources.model.ModelManager
 *  net.minecraft.resources.ResourceLocation
 *  net.minecraft.util.Mth
 *  net.minecraft.world.InteractionHand
 *  net.minecraft.world.entity.HumanoidArm
 *  net.minecraft.world.entity.LivingEntity
 *  net.minecraft.world.item.ItemDisplayContext
 *  net.minecraft.world.item.ItemStack
 *  org.joml.Matrix3f
 *  org.joml.Matrix3fc
 *  org.joml.Matrix4f
 *  org.joml.Matrix4fc
 *  org.joml.Quaternionf
 *  org.joml.Quaternionfc
 *  org.joml.Vector3f
 *  org.joml.Vector3fc
 *  org.joml.Vector4f
 */
package dev.cinebloco.client.mao;

import com.mojang.blaze3d.platform.InputConstants;
import com.mojang.blaze3d.platform.Window;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import dev.cinebloco.CineBloco;
import dev.cinebloco.client.mao.AnimacaoMao;
import dev.cinebloco.client.mao.Celular3D;
import dev.cinebloco.client.mao.CorpoVivo;
import dev.cinebloco.client.mao.MaoEstado;
import dev.cinebloco.client.mao.MaoFisica;
import dev.cinebloco.client.mao.MaoPrimeiraPessoa;
import dev.cinebloco.client.mao.Mola;
import dev.cinebloco.client.perapod.PodOS;
import dev.cinebloco.client.perapod.PodRoda;
import dev.cinebloco.client.perapod.PodScreen;
import dev.cinebloco.client.perapod.PodSom;
import dev.cinebloco.client.perapod.PodTela;
import dev.cinebloco.client.perapod.PodViva;
import dev.cinebloco.client.perapod.RodaClique;
import dev.cinebloco.client.render.CBRenderTypes;
import dev.cinebloco.item.Mp3Item;
import java.util.Locale;
import javax.annotation.Nullable;
import net.minecraft.Util;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Options;
import net.minecraft.client.player.Input;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.client.resources.model.ModelManager;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import org.joml.Matrix3f;
import org.joml.Matrix3fc;
import org.joml.Matrix4f;
import org.joml.Matrix4fc;
import org.joml.Quaternionf;
import org.joml.Quaternionfc;
import org.joml.Vector3f;
import org.joml.Vector3fc;
import org.joml.Vector4f;

public final class Pod3D {
    public static final float FRENTE = 0.47f;
    public static final float TELA_X0 = -2.45f;
    public static final float TELA_X1 = 2.45f;
    public static final float TELA_Y0 = 0.775f;
    public static final float TELA_Y1 = 4.45f;
    public static final float RODA_X = 0.0f;
    public static final float RODA_Y = -2.0f;
    public static final float RODA_R = 1.85f;
    public static final float MEIO_R = 0.62f;
    private static final float CARA_X = 0.6f;
    private static final float CARA_Y = 0.3f;
    private static final float CARA_Z = -10.0f;
    private static final float CARA_INCLINA = -9.0f;
    private static final float CARA_GUINADA = -7.0f;
    private static final float CARA_ROLA = -1.5f;
    private static final float CARA_ZOOM = 1.85f;
    private static final float[] PEGA = new float[]{2.3f, -5.7f, -0.8f, 0.35f, -0.8f, 0.5f};
    private static final float FOCO_ALTURA = 0.58f;
    private static final float FOCO_ACIMA = 0.09f;
    private static final float FOCO_Z = -10.0f;
    private static final Mola FOCO = new Mola(2.6f, 0.9f, 0.0f);
    private static float foco;
    static final ResourceLocation APAGADO;
    static final ResourceLocation APAGADO_PRETO;
    private static boolean ativo;
    private static boolean fechando;
    private static boolean temTela;
    private static InteractionHand mao;
    @Nullable
    private static Runnable aoFechar;
    private static final Mola ABRE;
    private static float abre;
    private static long nanos;
    private static long abriuEm;
    private static long ultimoQuadro;
    private static final Vector3f E0;
    private static final Vector3f EX;
    private static final Vector3f EY;
    private static final Matrix4f PROJ;
    private static final AnimacaoMao.Pose BRACO;
    private static final AnimacaoMao.Pose BRACO2;
    private static final AnimacaoMao.Pose ITEM;
    private static final AnimacaoMao.Pose AGORA;
    private static final AnimacaoMao.Pose CARA;
    private static boolean acordando;
    private static long soltarAcordarEm;

    private Pod3D() {
    }

    static ResourceLocation rodaApertada(boolean preto, RodaClique.Zona z) {
        return CineBloco.id("item/mp3_roda_" + (preto ? "preto" : "prata") + "_" + z.name().toLowerCase(Locale.ROOT));
    }

    public static void abrir(InteractionHand h) {
        if (ativo) {
            return;
        }
        ativo = true;
        fechando = false;
        mao = h;
        aoFechar = null;
        temTela = false;
        ABRE.zerar();
        ABRE.passo(1.0f, 0.0f);
        abre = 0.0f;
        FOCO.zerar();
        FOCO.passo(1.0f, 0.0f);
        foco = 0.0f;
        nanos = Util.m_137569_();
        abriuEm = ultimoQuadro = Util.m_137550_();
        Toque.parar();
        acordando = false;
        soltarAcordarEm = 0L;
        if (PodTela.acesa()) {
            PodTela.acender();
        }
    }

    public static boolean fechar(Runnable fim) {
        if (!ativo) {
            return false;
        }
        if (!fechando) {
            fechando = true;
            aoFechar = fim;
        }
        return true;
    }

    public static void parar() {
        ativo = false;
        fechando = false;
        aoFechar = null;
        temTela = false;
        Toque.parar();
        acordando = false;
        PodTela.abaixou();
    }

    public static boolean ativo() {
        return ativo;
    }

    public static boolean naCara(InteractionHand h) {
        return ativo && h == mao;
    }

    public static boolean escondeOutra(InteractionHand h) {
        LocalPlayer p = Minecraft.m_91087_().f_91074_;
        return ativo && h != mao && p != null && p.m_21120_(h).m_41619_();
    }

    public static boolean pronto() {
        return ativo && !fechando && temTela && abre > 0.85f;
    }

    public static boolean semMao() {
        long agora = Util.m_137550_();
        return ativo && agora - abriuEm > 600L && agora - ultimoQuadro > 500L;
    }

    public static boolean temAnimacao(InteractionHand h) {
        LocalPlayer p = Minecraft.m_91087_().f_91074_;
        if (p == null) {
            return false;
        }
        ItemStack s = p.m_21120_(h);
        AnimacaoMao.Conjunto c = s.m_41619_() ? null : AnimacaoMao.de(s.m_41720_());
        return Mp3Item.is(s) && c != null && c.p("parado") != null;
    }

    public static void andar(Input in) {
        Minecraft mc = Minecraft.m_91087_();
        boolean roda = mc.f_91080_ instanceof PodRoda;
        if (!(mc.m_91302_() && (roda || ativo && !fechando && mc.f_91080_ instanceof PodScreen))) {
            return;
        }
        if (!roda && PodOS.get().digitando()) {
            return;
        }
        Options o = mc.f_91066_;
        in.f_108568_ = Pod3D.tecla(o.f_92085_);
        in.f_108569_ = Pod3D.tecla(o.f_92087_);
        in.f_108570_ = Pod3D.tecla(o.f_92086_);
        in.f_108571_ = Pod3D.tecla(o.f_92088_);
        float f = in.f_108568_ == in.f_108569_ ? 0.0f : (in.f_108567_ = in.f_108568_ ? 1.0f : -1.0f);
        in.f_108566_ = in.f_108570_ == in.f_108571_ ? 0.0f : (in.f_108570_ ? 1.0f : -1.0f);
    }

    private static boolean tecla(KeyMapping k) {
        InputConstants.Key key = k.getKey();
        int v = key.m_84873_();
        if (key.m_84868_() != InputConstants.Type.KEYSYM || v < 0 || v == 32 || v >= 262 && v <= 265) {
            return false;
        }
        return InputConstants.m_84830_((long)Minecraft.m_91087_().m_91268_().m_85439_(), (int)v);
    }

    static void desenharNaMao(PoseStack ps, MultiBufferSource buf, int luz, LocalPlayer p) {
        BakedModel rz;
        RodaClique.Zona z;
        MaoEstado.Primeira r;
        AnimacaoMao.Conjunto c;
        Minecraft mc = Minecraft.m_91087_();
        ItemStack stack = p.m_21120_(mao);
        AnimacaoMao.Conjunto conjunto = c = stack.m_41619_() ? null : AnimacaoMao.de(stack.m_41720_());
        if (c == null || c.p("parado") == null || !Mp3Item.is(stack)) {
            return;
        }
        long agora = Util.m_137569_();
        float dt = Math.min(0.1f, (float)(agora - nanos) / 1.0E9f);
        nanos = agora;
        ultimoQuadro = Util.m_137550_();
        abre = ABRE.passo(dt, fechando ? 0.0f : 1.0f);
        if (fechando && abre < 0.01f && aoFechar != null) {
            Runnable fim = aoFechar;
            aoFechar = null;
            mc.m_6937_(fim);
        }
        float a = Math.max(0.0f, abre);
        float k = Mth.m_14036_((float)a, (float)0.0f, (float)1.0f);
        boolean direita = mao == InteractionHand.MAIN_HAND == (p.m_5737_() == HumanoidArm.RIGHT);
        MaoEstado.Lado l = MaoEstado.lado(mao);
        MaoEstado.Primeira primeira = r = l.ativo && l.item == stack.m_41720_() ? MaoEstado.posePrimeira(l, c, BRACO, BRACO2, ITEM) : null;
        if (r == null || !r.visivel()) {
            AnimacaoMao.Clipe pa = c.p("parado");
            pa.osso("braco", 0.0f, BRACO);
            pa.osso("braco2", 0.0f, BRACO2);
            pa.osso("item", 0.0f, ITEM);
        }
        if (!direita) {
            MaoEstado.espelho(BRACO);
            MaoEstado.espelho(BRACO2);
            MaoEstado.espelho(ITEM);
        }
        float esc = c.escala();
        PoseStack aj = new PoseStack();
        MaoPrimeiraPessoa.conviver(aj, c, direita, l.umaMao.valor(), l.espaco.valor());
        aj.m_252880_(Pod3D.ITEM.pos.x / 16.0f, Pod3D.ITEM.pos.y / 16.0f, Pod3D.ITEM.pos.z / 16.0f);
        aj.m_252781_(Pod3D.ITEM.rot);
        Matrix4f mh = aj.m_85850_().m_252922_();
        mh.getTranslation(Pod3D.AGORA.pos).mul(16.0f);
        mh.getNormalizedRotation(Pod3D.AGORA.rot);
        Pod3D.CARA.pos.set(0.6f, 0.3f, -10.0f);
        Pod3D.CARA.rot.rotationX(-0.15707964f).rotateZ(-0.02617994f).rotateY(-0.12217305f);
        if (!direita) {
            MaoEstado.espelho(CARA);
        }
        Vector3f pos = new Vector3f((Vector3fc)Pod3D.AGORA.pos).lerp((Vector3fc)Pod3D.CARA.pos, a);
        Quaternionf rot = new Quaternionf((Quaternionfc)Pod3D.AGORA.rot).slerp((Quaternionfc)Pod3D.CARA.rot, k);
        float e = esc * (float)Math.pow(1.85f, a);
        foco = FOCO.passo(dt, !fechando && PodOS.get().querFoco() ? 1.0f : 0.0f);
        float f = Mth.m_14036_((float)foco, (float)0.0f, (float)1.0f) * k;
        if (f > 0.001f) {
            float tan = 1.0f / Math.max(0.05f, RenderSystem.getProjectionMatrix().m11());
            float alto = 20.0f * tan;
            float eF = 0.58f * alto / 3.6749997f;
            float meio = 2.6125f;
            Vector3f posF = new Vector3f(0.0f, 0.09f * alto - meio * eF, -10.0f - 0.47f * eF);
            pos.lerp((Vector3fc)posF, foco * k);
            rot.slerp((Quaternionfc)new Quaternionf(), f);
            e = Mth.m_14179_((float)(foco * k), (float)e, (float)eF);
        }
        InteractionHand outra = mao == InteractionHand.MAIN_HAND ? InteractionHand.OFF_HAND : InteractionHand.MAIN_HAND;
        boolean maoLivre = p.m_21120_(outra).m_41619_();
        Toque.quadro(dt, k > 0.85f && !fechando && f < 0.35f, maoLivre);
        Pod3D.acordar();
        pos.add((Vector3fc)rot.transform(new Vector3f(0.0f, 0.0f, -Toque.aperto * 0.2f)));
        ps.m_85836_();
        float firme = k * (0.85f + 0.15f * f);
        CorpoVivo.quadro(p, k, false, !Toque.visivel() && !mc.f_91067_.m_91560_());
        CorpoVivo.firmar(ps, p, firme);
        MaoFisica.aplicar(ps, direita, pos, firme);
        CorpoVivo.aplicar(ps, pos);
        Matrix4f olho = new Matrix4f((Matrix4fc)RenderSystem.getModelViewMatrix()).mul((Matrix4fc)ps.m_85850_().m_252922_()).translate(pos.x / 16.0f, pos.y / 16.0f, pos.z / 16.0f).rotate((Quaternionfc)rot).scale(e / 16.0f);
        olho.transformPosition((Vector3fc)new Vector3f(0.0f, 0.0f, 0.47f), E0);
        olho.transformPosition((Vector3fc)new Vector3f(1.0f, 0.0f, 0.47f), EX).sub((Vector3fc)E0);
        olho.transformPosition((Vector3fc)new Vector3f(0.0f, 1.0f, 0.47f), EY).sub((Vector3fc)E0);
        PROJ.set((Matrix4fc)RenderSystem.getProjectionMatrix());
        temTela = true;
        Pod3D.bracoPreso(ps, buf, luz, p, BRACO, esc, pos, rot, e, direita, a, !direita);
        if (maoLivre) {
            Pod3D.bracoToque(ps, buf, luz, p, pos, rot, e, direita);
        }
        ps.m_85836_();
        ps.m_252880_(pos.x / 16.0f, pos.y / 16.0f, pos.z / 16.0f);
        ps.m_252781_(rot);
        ps.m_85841_(e, e, e);
        ModelManager mm = mc.m_91304_();
        boolean preto = Mp3Item.preto(stack);
        BakedModel model = mm.getModel(preto ? APAGADO_PRETO : APAGADO);
        if (model == mm.m_119409_()) {
            model = mc.m_91291_().m_174264_(stack, p.m_9236_(), (LivingEntity)p, p.m_19879_());
        }
        mc.m_91291_().m_115143_(stack, ItemDisplayContext.NONE, !direita, ps, buf, luz, OverlayTexture.f_118083_, model);
        float brilho = PodTela.brilho();
        if (PodViva.viva() && brilho > 0.01f) {
            Pod3D.telaNoItem(ps, buf, brilho);
        }
        if ((z = Toque.zonaApertada()) != null && (rz = mm.getModel(Pod3D.rodaApertada(preto, z))) != mm.m_119409_()) {
            mc.m_91291_().m_115143_(stack, ItemDisplayContext.NONE, !direita, ps, buf, luz, OverlayTexture.f_118083_, rz);
        }
        ps.m_85849_();
        ps.m_85849_();
    }

    public static void telaNoItem(PoseStack ps, MultiBufferSource buf, float brilho) {
        PodViva.registrar();
        VertexConsumer vc = buf.m_6299_(CBRenderTypes.screen(PodViva.TEXTURA, true, true));
        Matrix4f m = ps.m_85850_().m_252922_();
        Matrix3f nm = ps.m_85850_().m_252943_();
        float z = 0.030125f;
        float x0 = -0.153125f;
        float x1 = 0.153125f;
        float y0 = 0.0484375f;
        float y1 = 0.278125f;
        float b = Mth.m_14036_((float)brilho, (float)0.0f, (float)1.0f);
        float pitch = Minecraft.m_91087_().f_91063_.m_109153_().m_90589_() * ((float)Math.PI / 180);
        Vector3f n = new Matrix3f((Matrix3fc)nm).transpose().transform(new Vector3f(0.0f, Mth.m_14089_((float)pitch), Mth.m_14031_((float)pitch)));
        Pod3D.ponto(vc, m, nm, n, x0, y1, z, 0.0f, 1.0f, b);
        Pod3D.ponto(vc, m, nm, n, x0, y0, z, 0.0f, 0.0f, b);
        Pod3D.ponto(vc, m, nm, n, x1, y0, z, 1.0f, 0.0f, b);
        Pod3D.ponto(vc, m, nm, n, x1, y1, z, 1.0f, 1.0f, b);
    }

    private static void ponto(VertexConsumer vc, Matrix4f m, Matrix3f nm, Vector3f n, float x, float y, float z, float u, float v, float b) {
        vc.m_252986_(m, x, y, z).m_85950_(b, b, b, 1.0f).m_7421_(u, v).m_86008_(OverlayTexture.f_118083_).m_85969_(0xF000F0).m_252939_(nm, n.x, n.y, n.z).m_5752_();
    }

    private static void acordar() {
        long agora = Util.m_137550_();
        if (acordando) {
            if (soltarAcordarEm == 0L && Toque.zonaApertada() == RodaClique.Zona.MEIO) {
                PodTela.acender();
                PodSom.clique();
                soltarAcordarEm = agora + 110L;
            } else if (soltarAcordarEm > 0L && agora >= soltarAcordarEm) {
                acordando = false;
                soltarAcordarEm = 0L;
                Toque.soltar();
            }
            return;
        }
        if (!PodTela.acesa() && Pod3D.pronto()) {
            acordando = true;
            soltarAcordarEm = 0L;
            Pod3D.tocar(0.0f, 0.0f, true);
        }
    }

    @Nullable
    public static BakedModel apagado(ItemStack stack) {
        ModelManager mm = Minecraft.m_91087_().m_91304_();
        BakedModel m = mm.getModel(Mp3Item.preto(stack) ? APAGADO_PRETO : APAGADO);
        return m == mm.m_119409_() ? null : m;
    }

    private static void bracoPreso(PoseStack ps, MultiBufferSource buf, int luz, LocalPlayer p, AnimacaoMao.Pose braco, float esc, Vector3f pos, Quaternionf rot, float e, boolean direito, float a, boolean espelho) {
        Quaternionf inv = new Quaternionf((Quaternionfc)Pod3D.ITEM.rot).conjugate();
        float lado = direito ? 1.0f : -1.0f;
        Vector3f ponta = new Vector3f(lado, -10.0f, 0.0f);
        braco.rot.transform(ponta).add((Vector3fc)braco.pos);
        Vector3f pega = inv.transform(ponta.sub((Vector3fc)Pod3D.ITEM.pos)).div(esc);
        Quaternionf rel = inv.mul((Quaternionfc)braco.rot, new Quaternionf());
        float k = Mth.m_14036_((float)a, (float)0.0f, (float)1.0f);
        float m = espelho ? -1.0f : 1.0f;
        Vector3f eixo = new Vector3f(PEGA[3] * m, PEGA[4], PEGA[5]).normalize();
        Quaternionf rel1 = new Quaternionf().rotationTo((Vector3fc)rel.transform(new Vector3f(0.0f, 1.0f, 0.0f)), (Vector3fc)eixo).mul((Quaternionfc)rel);
        pega.lerp((Vector3fc)new Vector3f(PEGA[0] * m, PEGA[1], PEGA[2]), k);
        pega.add(CorpoVivo.pegaX(1) * m * k, CorpoVivo.pegaY(1) * k, 0.0f);
        rel.slerp((Quaternionfc)rel1, k);
        Quaternionf giro = new Quaternionf((Quaternionfc)rot).mul((Quaternionfc)rel);
        Vector3f fim = rot.transform(pega.mul(e)).add((Vector3fc)pos);
        AnimacaoMao.Pose b = new AnimacaoMao.Pose();
        b.rot.set((Quaternionfc)giro);
        b.pos.set((Vector3fc)fim).sub((Vector3fc)giro.transform(new Vector3f(lado, -10.0f, 0.0f)));
        MaoPrimeiraPessoa.braco(ps, buf, luz, p, b, direito);
    }

    @Nullable
    public static float[] naFrente(double mx, double my) {
        if (!temTela) {
            return null;
        }
        Vector3f d = Celular3D.raioDoMouse(PROJ, mx, my);
        Matrix3f mm = new Matrix3f(d.x, d.y, d.z, -Pod3D.EX.x, -Pod3D.EX.y, -Pod3D.EX.z, -Pod3D.EY.x, -Pod3D.EY.y, -Pod3D.EY.z);
        if (Math.abs(mm.determinant()) < 1.0E-14f) {
            return null;
        }
        Vector3f txy = mm.invert().transform(new Vector3f((Vector3fc)E0));
        if (txy.x <= 0.0f) {
            return null;
        }
        return new float[]{txy.y, txy.z};
    }

    @Nullable
    public static float[] naGui(float x, float y) {
        if (!temTela) {
            return null;
        }
        Vector3f p = new Vector3f((Vector3fc)E0).add((Vector3fc)new Vector3f((Vector3fc)EX).mul(x)).add((Vector3fc)new Vector3f((Vector3fc)EY).mul(y));
        Vector4f c = new Matrix4f((Matrix4fc)PROJ).transform(new Vector4f((Vector3fc)p, 1.0f));
        if (c.w <= 1.0E-6f) {
            return null;
        }
        Window w = Minecraft.m_91087_().m_91268_();
        double s = w.m_85449_();
        return new float[]{(float)((double)((c.x / c.w + 1.0f) / 2.0f * (float)w.m_85441_()) / s), (float)((double)((1.0f - c.y / c.w) / 2.0f * (float)w.m_85442_()) / s)};
    }

    public static void tocar(float dx, float dy, boolean aperta) {
        RodaClique.Zona z = aperta ? RodaClique.zona(dx, dy, 1.0f, 0.33513513f) : null;
        Toque.tocar(0.0f + dx * 1.85f, -2.0f - dy * 1.85f, aperta, z == RodaClique.Zona.NADA ? null : z);
    }

    public static void soltar() {
        Toque.soltar();
    }

    private static void bracoToque(PoseStack ps, MultiBufferSource buf, int luz, LocalPlayer p, Vector3f pos, Quaternionf rot, float e, boolean direita) {
        float s = Mth.m_14036_((float)Toque.sobe, (float)0.0f, (float)1.0f);
        if (s <= 0.01f) {
            return;
        }
        boolean direito = !direita;
        float lado = direito ? 1.0f : -1.0f;
        AnimacaoMao.Pose esp = new AnimacaoMao.Pose().set(BRACO);
        MaoEstado.espelho(esp);
        Quaternionf rel = new Quaternionf((Quaternionfc)Pod3D.ITEM.rot).conjugate().mul((Quaternionfc)esp.rot);
        float px = 0.4f * Toque.PONTA.x;
        float py = -3.4f + 0.06f * (Toque.PONTA.y - -3.2395f);
        Vector3f ponta = new Vector3f(px, py, 0.47f);
        Vector3f eixo = new Vector3f(1.2f * lado, -20.0f, 6.0f).sub((Vector3fc)ponta).normalize();
        Quaternionf rel1 = new Quaternionf().rotationTo((Vector3fc)rel.transform(new Vector3f(0.0f, 1.0f, 0.0f)), (Vector3fc)eixo).mul((Quaternionfc)rel);
        Vector3f bx = rel1.transform(new Vector3f(1.0f, 0.0f, 0.0f));
        Vector3f bz = rel1.transform(new Vector3f(0.0f, 0.0f, 1.0f));
        float meia = 2.0f / e;
        ponta.z += meia * (Math.abs(bx.z) + Math.abs(bz.z)) + 0.04f - Toque.aperto * 0.12f;
        Quaternionf giro = new Quaternionf((Quaternionfc)rot).mul((Quaternionfc)rel1);
        Vector3f fim = rot.transform(ponta.mul(e)).add((Vector3fc)pos);
        fim.y -= (1.0f - s * s * (3.0f - 2.0f * s)) * 11.0f;
        AnimacaoMao.Pose b = new AnimacaoMao.Pose();
        b.rot.set((Quaternionfc)giro);
        b.pos.set((Vector3fc)fim).sub((Vector3fc)giro.transform(new Vector3f(lado, -10.0f, 0.0f)));
        MaoPrimeiraPessoa.braco(ps, buf, luz, p, b, direito);
    }

    static {
        APAGADO = CineBloco.id("item/mp3_apagado");
        APAGADO_PRETO = CineBloco.id("item/mp3_preto_apagado");
        mao = InteractionHand.MAIN_HAND;
        ABRE = new Mola(2.4f, 0.84f, 0.0f);
        E0 = new Vector3f();
        EX = new Vector3f();
        EY = new Vector3f();
        PROJ = new Matrix4f();
        BRACO = new AnimacaoMao.Pose();
        BRACO2 = new AnimacaoMao.Pose();
        ITEM = new AnimacaoMao.Pose();
        AGORA = new AnimacaoMao.Pose();
        CARA = new AnimacaoMao.Pose();
    }

    private static final class Toque {
        private static final long FICA = 700L;
        private static final long APERTO_MIN = 90L;
        private static final float BASE_Y = -3.4f;
        private static final float LADO = 0.4f;
        private static final float SOBE_Y = 0.06f;
        private static final float OMBRO_X = 1.2f;
        private static final float OMBRO_Y = -20.0f;
        private static final float OMBRO_Z = 6.0f;
        private static final float QUEDA = 11.0f;
        private static final Mola SOBE = new Mola(3.4f, 0.92f, 0.0f);
        static final Vector3f PONTA = new Vector3f();
        private static final Vector3f ALVO = new Vector3f();
        static float sobe;
        static float aperto;
        private static float apertoAlvo;
        private static boolean encostado;
        private static boolean comMao;
        private static boolean soltarPendente;
        private static boolean mostrou;
        private static long soltouEm;
        private static long apertouEm;
        @Nullable
        private static RodaClique.Zona zona;

        private Toque() {
        }

        static void parar() {
            mostrou = false;
            soltarPendente = false;
            encostado = false;
            apertoAlvo = 0.0f;
            aperto = 0.0f;
            sobe = 0.0f;
            SOBE.zerar();
            SOBE.passo(1.0f, 0.0f);
            zona = null;
            soltouEm = -4611686018427387904L;
        }

        static void tocar(float x, float y, boolean aperta, @Nullable RodaClique.Zona z) {
            ALVO.set(x, y, 0.0f);
            if (sobe < 0.05f) {
                PONTA.set((Vector3fc)ALVO);
            }
            apertoAlvo = aperta ? 1.0f : 0.0f;
            RodaClique.Zona zona = Toque.zona = aperta ? z : null;
            if (aperta) {
                apertouEm = Util.m_137550_();
                mostrou = false;
            }
            soltarPendente = false;
            encostado = true;
        }

        static void soltar() {
            if (!encostado) {
                return;
            }
            if (zona != null && !mostrou) {
                soltarPendente = true;
                return;
            }
            Toque.soltarJa();
        }

        private static void soltarJa() {
            soltarPendente = false;
            encostado = false;
            apertoAlvo = 0.0f;
            zona = null;
            soltouEm = Util.m_137550_();
        }

        static boolean visivel() {
            return sobe > 0.01f;
        }

        @Nullable
        static RodaClique.Zona zonaApertada() {
            return zona != null && aperto > 0.35f && (!comMao || sobe > 0.8f) ? zona : null;
        }

        static void quadro(float dt, boolean pode, boolean maoLivre) {
            comMao = maoLivre;
            long agora = Util.m_137550_();
            boolean mostra = pode && maoLivre && (encostado || agora - soltouEm < 700L);
            sobe = SOBE.passo(dt, mostra ? 1.0f : 0.0f);
            if (!pode) {
                sobe = Math.min(sobe, 1.0f);
            }
            PONTA.lerp((Vector3fc)ALVO, 1.0f - (float)Math.exp(-dt * 26.0f));
            aperto += (apertoAlvo - aperto) * (1.0f - (float)Math.exp(-dt * (float)(apertoAlvo > aperto ? 60 : 24)));
            if (Toque.zonaApertada() != null && !mostrou) {
                mostrou = true;
                apertouEm = agora;
            }
            if (soltarPendente && mostrou && agora - apertouEm >= 90L) {
                Toque.soltarJa();
            }
            if (!pode && encostado) {
                Toque.soltarJa();
            }
        }

        static {
            soltouEm = -4611686018427387904L;
        }
    }
}

