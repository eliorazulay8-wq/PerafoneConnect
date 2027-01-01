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
 *  net.minecraft.client.gui.screens.Screen
 *  net.minecraft.client.player.Input
 *  net.minecraft.client.player.LocalPlayer
 *  net.minecraft.client.renderer.MultiBufferSource
 *  net.minecraft.client.renderer.texture.AbstractTexture
 *  net.minecraft.client.renderer.texture.OverlayTexture
 *  net.minecraft.client.renderer.texture.TextureManager
 *  net.minecraft.client.resources.model.BakedModel
 *  net.minecraft.resources.ResourceLocation
 *  net.minecraft.server.packs.resources.ResourceManager
 *  net.minecraft.util.Mth
 *  net.minecraft.world.InteractionHand
 *  net.minecraft.world.entity.HumanoidArm
 *  net.minecraft.world.entity.LivingEntity
 *  net.minecraft.world.item.ItemDisplayContext
 *  net.minecraft.world.item.ItemStack
 *  org.joml.Matrix3f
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
import dev.cinebloco.client.mao.Aparelho3D;
import dev.cinebloco.client.mao.CorpoVivo;
import dev.cinebloco.client.mao.MaoEstado;
import dev.cinebloco.client.mao.MaoFisica;
import dev.cinebloco.client.mao.MaoPrimeiraPessoa;
import dev.cinebloco.client.mao.Mola;
import dev.cinebloco.client.peraos.PeraScreen;
import dev.cinebloco.client.peraos.Selfie;
import dev.cinebloco.client.peraos.Tela;
import dev.cinebloco.client.peraos.ZoomRapido;
import dev.cinebloco.client.render.CBRenderTypes;
import dev.cinebloco.config.CBConfig;
import dev.cinebloco.item.TabletItem;
import java.util.ArrayDeque;
import java.util.function.Consumer;
import java.util.function.IntSupplier;
import javax.annotation.Nullable;
import net.minecraft.Util;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Options;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.player.Input;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.texture.AbstractTexture;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.renderer.texture.TextureManager;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import org.joml.Matrix3f;
import org.joml.Matrix4f;
import org.joml.Matrix4fc;
import org.joml.Quaternionf;
import org.joml.Quaternionfc;
import org.joml.Vector3f;
import org.joml.Vector3fc;
import org.joml.Vector4f;

public final class Celular3D {
    private static final Tela PERAFONE = new Tela(5.75f, 12.25f, 0.27f);
    private static final Tela TABLET = new Tela(12.75f, 9.25f, 0.27f);
    private static final Levantado PERAFONE_CARA = new Levantado(0.5f, 0.2f, -10.0f, -6.0f, -4.0f, -2.0f, 1.75f);
    private static final Levantado TABLET_CARA = new Levantado(0.0f, 0.3f, -11.0f, -6.0f, 0.0f, 0.0f, 1.9f);
    private static final Levantado PERAFONE_DEITADO = new Levantado(0.0f, 0.6f, -10.0f, -6.0f, 0.0f, 90.0f, 2.7f);
    private static final float[] PERAFONE_DIREITA = new float[]{-2.4f, -6.7f, 0.8f, -0.35f, -0.8f, -0.5f};
    private static final float[] TABLET_DIREITA = new float[]{-5.6f, -5.2f, 0.8f, -0.2f, -0.85f, -0.5f};
    private static final float[] TABLET_ESQUERDA = new float[]{5.6f, -5.2f, 0.8f, 0.2f, -0.85f, -0.5f};
    private static final float[] PERAFONE_DEITADO_DIREITA = new float[]{3.4f, -5.6f, 0.8f, 0.85f, -0.15f, -0.5f};
    private static final float[] PERAFONE_DEITADO_ESQUERDA = new float[]{3.4f, 5.6f, 0.8f, 0.85f, 0.15f, -0.5f};
    private static final ResourceLocation TEXTURA = CineBloco.id("aparelho/tela");
    private static final ResourceLocation TEXTURA_CELULAR = CineBloco.id("aparelho/tela_celular");
    private static final ResourceLocation TEXTURA_TABLET = CineBloco.id("aparelho/tela_tablet");
    private static boolean ativo;
    private static boolean fechando;
    private static boolean duasMaos;
    private static boolean temTela;
    private static boolean registrada;
    private static InteractionHand mao;
    @Nullable
    private static Runnable aoFechar;
    private static final Mola ABRE;
    private static float abre;
    private static final Mola DEITA;
    private static boolean querDeitar;
    private static boolean naDireita;
    private static float deita;
    private static long nanos;
    private static long abriuEm;
    private static long ultimoQuadro;
    private static int texturaAtual;
    static float botaoLiga;
    static float botaoVol;
    private static final Vector3f C0;
    private static final Vector3f CU;
    private static final Vector3f CV;
    private static final Vector3f N;
    private static final Vector3f BOTAO_LIGA;
    private static final Vector3f BOTAO_VOL;
    private static final Vector3f FORA_LIGA;
    private static final Vector3f FORA_VOL;
    private static final Vector3f E0;
    private static final Vector3f EU;
    private static final Vector3f EV;
    private static final Matrix4f PROJ;
    private static final AnimacaoMao.Pose BRACO;
    private static final AnimacaoMao.Pose BRACO2;
    private static final AnimacaoMao.Pose ITEM;
    private static final AnimacaoMao.Pose AGORA;
    private static final AnimacaoMao.Pose CARA;
    private static final Vector3f V;
    private static final Vector3f W;
    private static final Mola ZOOM;
    private static float zoomA;
    private static long zoomNanos;
    private static boolean zoomDuas;
    private static final Vector3f LIGA_A;
    private static final Vector3f LIGA_B;
    private static final Vector3f VOL_A;
    private static final Vector3f VOL_B;

    private Celular3D() {
    }

    public static boolean ligado() {
        return CBConfig.safe(CBConfig.PHONE_3D, true);
    }

    public static boolean temAparelho(InteractionHand h) {
        Minecraft mc = Minecraft.m_91087_();
        LocalPlayer p = mc.f_91074_;
        if (p == null || !mc.f_91066_.m_92176_().m_90612_()) {
            return false;
        }
        ItemStack s = p.m_21120_(h);
        AnimacaoMao.Conjunto c = s.m_41619_() ? null : AnimacaoMao.de(s.m_41720_());
        return c != null && c.p("parado") != null;
    }

    public static boolean temAnimacao(InteractionHand h) {
        LocalPlayer p = Minecraft.m_91087_().f_91074_;
        if (p == null) {
            return false;
        }
        ItemStack s = p.m_21120_(h);
        AnimacaoMao.Conjunto c = s.m_41619_() ? null : AnimacaoMao.de(s.m_41720_());
        return c != null && c.p("parado") != null;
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
        DEITA.zerar();
        DEITA.passo(1.0f, 0.0f);
        deita = 0.0f;
        querDeitar = false;
        nanos = Util.m_137569_();
        abriuEm = ultimoQuadro = Util.m_137550_();
        Toque.cancelar();
    }

    public static boolean fechar(Runnable fim) {
        if (!ativo) {
            return false;
        }
        if (!fechando) {
            fechando = true;
            aoFechar = fim;
            if (Toque.ocupado()) {
                Toque.cancelar();
            }
        }
        return true;
    }

    public static void parar() {
        ativo = false;
        fechando = false;
        aoFechar = null;
        temTela = false;
        duasMaos = false;
        Toque.cancelar();
    }

    public static boolean ativo() {
        return ativo;
    }

    public static boolean naCara(InteractionHand h) {
        return ativo && h == mao;
    }

    public static boolean escondeOutra(InteractionHand h) {
        if (!ativo || h == mao || !duasMaos) {
            return false;
        }
        LocalPlayer p = Minecraft.m_91087_().f_91074_;
        return p != null && p.m_21120_(h).m_41619_();
    }

    public static void deitar(boolean sim) {
        querDeitar = sim;
    }

    public static float deitado() {
        return deita;
    }

    public static int sentido() {
        return naDireita ? 1 : -1;
    }

    public static boolean pronto() {
        return ativo && !fechando && temTela && abre > 0.9f && !Toque.ocupado();
    }

    public static boolean semMao() {
        long agora = Util.m_137550_();
        return ativo && agora - abriuEm > 600L && agora - ultimoQuadro > 500L && !Selfie.recente();
    }

    public static void usarTela(int texturaId) {
        texturaAtual = texturaId;
        Celular3D.registrarTelas();
    }

    public static void registrarTelas() {
        if (registrada) {
            return;
        }
        TextureManager tm = Minecraft.m_91087_().m_91097_();
        tm.m_118495_(TEXTURA, (AbstractTexture)new TelaTextura(() -> texturaAtual));
        tm.m_118495_(TEXTURA_CELULAR, (AbstractTexture)new TelaTextura(() -> Celular3D.telaDo(false)));
        tm.m_118495_(TEXTURA_TABLET, (AbstractTexture)new TelaTextura(() -> Celular3D.telaDo(true)));
        registrada = true;
    }

    private static int telaDo(boolean tablet) {
        return dev.cinebloco.client.peraos.Tela.de(tablet ? Tela.Modelo.TABLET : Tela.Modelo.CELULAR).texturaId();
    }

    public static void andar(Input in) {
        PeraScreen s;
        Screen screen;
        Minecraft mc = Minecraft.m_91087_();
        if (ativo && !fechando && mc.m_91302_() && Selfie.visivel()) {
            in.f_108573_ = Celular3D.tecla(mc.f_91066_.f_92090_);
        }
        if (!(ativo && !fechando && mc.m_91302_() && (screen = mc.f_91080_) instanceof PeraScreen && (s = (PeraScreen)screen).podeAndar())) {
            return;
        }
        Options o = mc.f_91066_;
        in.f_108568_ = Celular3D.tecla(o.f_92085_);
        in.f_108569_ = Celular3D.tecla(o.f_92087_);
        in.f_108570_ = Celular3D.tecla(o.f_92086_);
        in.f_108571_ = Celular3D.tecla(o.f_92088_);
        float f = in.f_108568_ == in.f_108569_ ? 0.0f : (in.f_108567_ = in.f_108568_ ? 1.0f : -1.0f);
        float f2 = in.f_108570_ == in.f_108571_ ? 0.0f : (in.f_108566_ = in.f_108570_ ? 1.0f : -1.0f);
        if (s.podePular()) {
            in.f_108572_ = Celular3D.tecla(o.f_92089_);
        }
    }

    private static boolean tecla(KeyMapping k) {
        InputConstants.Key key = k.getKey();
        int v = key.m_84873_();
        if (key.m_84868_() != InputConstants.Type.KEYSYM || v < 0 || v >= 262 && v <= 265) {
            return false;
        }
        return InputConstants.m_84830_((long)Minecraft.m_91087_().m_91268_().m_85439_(), (int)v);
    }

    static void desenharNaMao(PoseStack ps, MultiBufferSource buf, int luz, LocalPlayer p) {
        boolean outraSobe;
        boolean duas;
        PeraScreen pera;
        float m;
        MaoEstado.Primeira r;
        boolean direita;
        AnimacaoMao.Conjunto c;
        Minecraft mc = Minecraft.m_91087_();
        ItemStack stack = p.m_21120_(mao);
        AnimacaoMao.Conjunto conjunto = c = stack.m_41619_() ? null : AnimacaoMao.de(stack.m_41720_());
        if (c == null || c.p("parado") == null) {
            return;
        }
        boolean tablet = TabletItem.is(stack);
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
        naDireita = direita = mao == InteractionHand.MAIN_HAND == (p.m_5737_() == HumanoidArm.RIGHT);
        deita = tablet ? 0.0f : DEITA.passo(dt, querDeitar && !fechando ? 1.0f : 0.0f);
        float d = Math.max(-0.1f, deita);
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
        aj.m_252880_(Celular3D.ITEM.pos.x / 16.0f, Celular3D.ITEM.pos.y / 16.0f, Celular3D.ITEM.pos.z / 16.0f);
        aj.m_252781_(Celular3D.ITEM.rot);
        Matrix4f mh = aj.m_85850_().m_252922_();
        mh.getTranslation(Celular3D.AGORA.pos).mul(16.0f);
        mh.getNormalizedRotation(Celular3D.AGORA.rot);
        Levantado lv = tablet ? TABLET_CARA : PERAFONE_CARA;
        Levantado ld = PERAFONE_DEITADO;
        Celular3D.CARA.pos.set(Mth.m_14179_((float)d, (float)lv.x(), (float)ld.x()), Mth.m_14179_((float)d, (float)lv.y(), (float)ld.y()), Mth.m_14179_((float)d, (float)lv.z(), (float)ld.z()));
        Celular3D.CARA.rot.rotationX(Mth.m_14179_((float)d, (float)lv.inclina(), (float)ld.inclina()) * ((float)Math.PI / 180)).rotateZ(Mth.m_14179_((float)d, (float)lv.rola(), (float)ld.rola()) * ((float)Math.PI / 180)).rotateY((180.0f + Mth.m_14179_((float)d, (float)lv.guinada(), (float)ld.guinada())) * ((float)Math.PI / 180));
        if (!direita) {
            MaoEstado.espelho(CARA);
        }
        Vector3f pos = new Vector3f((Vector3fc)Celular3D.AGORA.pos).lerp((Vector3fc)Celular3D.CARA.pos, a);
        Quaternionf rot = new Quaternionf((Quaternionfc)Celular3D.AGORA.rot).slerp((Quaternionfc)Celular3D.CARA.rot, k);
        float zoom = lv.zoom() * (float)Math.pow(ld.zoom() / lv.zoom(), d);
        float e = esc * (float)Math.pow(zoom, a);
        Toque.quadro();
        float f = m = direita ? 1.0f : -1.0f;
        if (Toque.noVolume()) {
            rot.premul((Quaternionfc)new Quaternionf().rotationZ(m * 1.6f * ((float)Math.PI / 180) * Toque.aperto() * Mth.m_14036_((float)Toque.pontaVol(), (float)-1.0f, (float)1.0f)));
        }
        rot.transform((Vector3fc)(tablet ? V.set(0.0f, 1.0f, 0.0f) : V.set(-m, 0.0f, 0.0f)), FORA_LIGA);
        rot.transform((Vector3fc)V.set(-m, 0.0f, 0.0f), FORA_VOL);
        if (Toque.botao != 0) {
            pos.add((Vector3fc)new Vector3f((Vector3fc)(Toque.botao == 1 ? FORA_LIGA : FORA_VOL)).mul(-Toque.aperto() * 0.1f));
        } else {
            pos.add((Vector3fc)rot.transform(V.set(0.0f, 0.0f, Toque.aperto() * 0.12f)));
        }
        float ponta = Toque.pontaVol();
        if (tablet) {
            Celular3D.canto(pos, rot, e, -4.5f * m, 4.8125f, 0.0f, BOTAO_LIGA);
            Celular3D.canto(pos, rot, e, -6.5625f * m, 2.5f + 0.7f * ponta, 0.0f, BOTAO_VOL);
        } else {
            Celular3D.canto(pos, rot, e, -3.0625f * m, 2.125f, 0.0f, BOTAO_LIGA);
            Celular3D.canto(pos, rot, e, -3.0625f * m, 4.125f + 0.6f * ponta, 0.0f, BOTAO_VOL);
        }
        float f2 = botaoLiga = Toque.botao == 1 ? Toque.aperto() : 0.0f;
        botaoVol = Toque.botao == 2 ? Toque.aperto() * (Toque.noVolume() ? Mth.m_14036_((float)ponta, (float)-1.0f, (float)1.0f) : 1.0f) : 0.0f;
        Tela t = tablet ? TABLET : PERAFONE;
        float hx = t.largura() / 2.0f;
        float hy = t.altura() / 2.0f;
        float zq = -t.frente() - 0.01f;
        Celular3D.canto(pos, rot, e, hx, hy, zq, C0);
        Celular3D.canto(pos, rot, e, -hx, hy, zq, W);
        CU.set((Vector3fc)W).sub((Vector3fc)C0);
        Celular3D.canto(pos, rot, e, hx, -hy, zq, W);
        CV.set((Vector3fc)W).sub((Vector3fc)C0);
        N.set((Vector3fc)CV).cross((Vector3fc)CU).normalize();
        ps.m_85836_();
        Screen screen = mc.f_91080_;
        boolean naCamera = screen instanceof PeraScreen && (pera = (PeraScreen)screen).naCamera();
        float firme = k * (naCamera ? 1.0f : 0.8f);
        CorpoVivo.quadro(p, k, naCamera, !Toque.ativo() && !mc.f_91067_.m_91560_());
        CorpoVivo.firmar(ps, p, firme);
        MaoFisica.aplicar(ps, direita, pos, firme);
        CorpoVivo.aplicar(ps, pos);
        Matrix4f olho = new Matrix4f((Matrix4fc)RenderSystem.getModelViewMatrix()).mul((Matrix4fc)ps.m_85850_().m_252922_());
        olho.transformPosition((Vector3fc)V.set((Vector3fc)C0).div(16.0f), E0);
        olho.transformPosition((Vector3fc)V.set((Vector3fc)C0).add((Vector3fc)CU).div(16.0f), EU).sub((Vector3fc)E0);
        olho.transformPosition((Vector3fc)V.set((Vector3fc)C0).add((Vector3fc)CV).div(16.0f), EV).sub((Vector3fc)E0);
        PROJ.set((Matrix4fc)RenderSystem.getProjectionMatrix());
        temTela = true;
        if (tablet) {
            Celular3D.noOlho(olho, pos, rot, e, -5.25f * m, 4.8125f, LIGA_A);
            Celular3D.noOlho(olho, pos, rot, e, -3.75f * m, 4.8125f, LIGA_B);
            Celular3D.noOlho(olho, pos, rot, e, -6.5625f * m, 1.5f, VOL_A);
            Celular3D.noOlho(olho, pos, rot, e, -6.5625f * m, 3.5f, VOL_B);
        } else {
            Celular3D.noOlho(olho, pos, rot, e, -3.0625f * m, 1.5f, LIGA_A);
            Celular3D.noOlho(olho, pos, rot, e, -3.0625f * m, 2.75f, LIGA_B);
            Celular3D.noOlho(olho, pos, rot, e, -3.0625f * m, 3.25f, VOL_A);
            Celular3D.noOlho(olho, pos, rot, e, -3.0625f * m, 5.0f, VOL_B);
        }
        InteractionHand outra = mao == InteractionHand.MAIN_HAND ? InteractionHand.OFF_HAND : InteractionHand.MAIN_HAND;
        duasMaos = duas = r != null && r.esquerdo() && p.m_21120_(outra).m_41619_();
        float lado1 = direita ? 1.0f : -1.0f;
        boolean toca1 = Toque.ativo() && (!tablet || !duas || Toque.lado() == lado1);
        Celular3D.bracoPreso(ps, buf, luz, p, BRACO, esc, pos, rot, e, direita, tablet ? TABLET_DIREITA : PERAFONE_DIREITA, a, !direita, toca1, tablet ? null : PERAFONE_DEITADO_DIREITA, Mth.m_14036_((float)d, (float)0.0f, (float)1.0f), 0.0f, 1);
        if (duas) {
            Celular3D.bracoPreso(ps, buf, luz, p, BRACO2, esc, pos, rot, e, !direita, (float[])(tablet ? TABLET_ESQUERDA : null), a, !direita, Toque.ativo() && !toca1, null, 0.0f, 0.0f, 2);
        }
        boolean bl = outraSobe = !tablet && !duas && d > 0.3f && p.m_21120_(outra).m_41619_();
        if (outraSobe) {
            AnimacaoMao.Pose esp = new AnimacaoMao.Pose().set(BRACO);
            MaoEstado.espelho(esp);
            float sobe = Mth.m_14036_((float)((d - 0.3f) / 0.7f), (float)0.0f, (float)1.0f);
            Celular3D.bracoPreso(ps, buf, luz, p, esp, esc, pos, rot, e, !direita, PERAFONE_DEITADO_ESQUERDA, 1.0f, !direita, false, null, 0.0f, (1.0f - sobe * sobe * (3.0f - 2.0f * sobe)) * 16.0f, 2);
        }
        duasMaos = duas || outraSobe;
        boolean viva = texturaAtual != 0 && registrada && texturaAtual == Celular3D.telaDo(tablet);
        ps.m_85836_();
        ps.m_252880_(pos.x / 16.0f, pos.y / 16.0f, pos.z / 16.0f);
        ps.m_252781_(rot);
        ps.m_85841_(e, e, e);
        if (!Aparelho3D.desenhar(stack, !viva, ps, buf, luz, !direita, botaoLiga, botaoVol)) {
            BakedModel model = mc.m_91291_().m_174264_(stack, p.m_9236_(), (LivingEntity)p, p.m_19879_());
            mc.m_91291_().m_115143_(stack, ItemDisplayContext.NONE, !direita, ps, buf, luz, OverlayTexture.f_118083_, model);
        }
        ps.m_85849_();
        if (viva) {
            Celular3D.tela(ps, buf, 1.0f);
        }
        ps.m_85849_();
    }

    public static boolean zoomVisivel() {
        return zoomA > 0.01f || ZoomRapido.ativo();
    }

    public static boolean zoomDuasMaos() {
        return Celular3D.zoomVisivel() && zoomDuas;
    }

    static void desenharZoom(PoseStack ps, MultiBufferSource buf, int luz, LocalPlayer p) {
        float brilho;
        boolean duas;
        float pega;
        float e;
        Quaternionf rot;
        Vector3f pos;
        AnimacaoMao.Conjunto c;
        long agora = Util.m_137569_();
        float dt = zoomNanos == 0L ? 0.0f : Math.min(0.1f, (float)(agora - zoomNanos) / 1.0E9f);
        zoomNanos = agora;
        zoomA = ZOOM.passo(dt, ZoomRapido.ativo() ? 1.0f : 0.0f);
        ItemStack stack = ZoomRapido.item();
        AnimacaoMao.Conjunto conjunto = c = stack.m_41619_() ? null : AnimacaoMao.de(stack.m_41720_());
        if (c == null || c.p("parado") == null || zoomA <= 0.005f) {
            return;
        }
        float a = Math.max(0.0f, zoomA);
        float k = Mth.m_14036_((float)a, (float)0.0f, (float)1.0f);
        boolean tablet = TabletItem.is(stack);
        InteractionHand mz = ZoomRapido.mao();
        boolean direita = mz == InteractionHand.MAIN_HAND == (p.m_5737_() == HumanoidArm.RIGHT);
        AnimacaoMao.Clipe pa = c.p("parado");
        pa.osso("braco", 0.0f, BRACO);
        pa.osso("braco2", 0.0f, BRACO2);
        pa.osso("item", 0.0f, ITEM);
        if (!direita) {
            MaoEstado.espelho(BRACO);
            MaoEstado.espelho(BRACO2);
            MaoEstado.espelho(ITEM);
        }
        Levantado lv = tablet ? TABLET_CARA : PERAFONE_CARA;
        Celular3D.CARA.pos.set(lv.x(), lv.y(), lv.z());
        Celular3D.CARA.rot.rotationX(lv.inclina() * ((float)Math.PI / 180)).rotateZ(lv.rola() * ((float)Math.PI / 180)).rotateY((180.0f + lv.guinada()) * ((float)Math.PI / 180));
        if (!direita) {
            MaoEstado.espelho(CARA);
        }
        float esc = c.escala();
        if (ZoomRapido.naMao()) {
            pos = new Vector3f((Vector3fc)Celular3D.ITEM.pos).lerp((Vector3fc)Celular3D.CARA.pos, a);
            rot = new Quaternionf((Quaternionfc)Celular3D.ITEM.rot).slerp((Quaternionfc)Celular3D.CARA.rot, k);
            e = esc * (float)Math.pow(lv.zoom(), a);
            pega = a;
        } else {
            pos = new Vector3f((Vector3fc)Celular3D.CARA.pos).add(0.0f, -13.0f * (1.0f - a), 3.0f * (1.0f - a));
            rot = new Quaternionf().rotationX(0.6f * (1.0f - k)).mul((Quaternionfc)Celular3D.CARA.rot);
            e = esc * lv.zoom();
            pega = 1.0f;
        }
        Tela t = tablet ? TABLET : PERAFONE;
        float hx = t.largura() / 2.0f;
        float hy = t.altura() / 2.0f;
        float zq = -t.frente() - 0.01f;
        Celular3D.canto(pos, rot, e, hx, hy, zq, C0);
        Celular3D.canto(pos, rot, e, -hx, hy, zq, W);
        CU.set((Vector3fc)W).sub((Vector3fc)C0);
        Celular3D.canto(pos, rot, e, hx, -hy, zq, W);
        CV.set((Vector3fc)W).sub((Vector3fc)C0);
        N.set((Vector3fc)CV).cross((Vector3fc)CU).normalize();
        ps.m_85836_();
        CorpoVivo.quadro(p, k, true, false);
        CorpoVivo.firmar(ps, p, k);
        MaoFisica.aplicar(ps, direita, pos, k);
        CorpoVivo.aplicar(ps, pos);
        InteractionHand outra = mz == InteractionHand.MAIN_HAND ? InteractionHand.OFF_HAND : InteractionHand.MAIN_HAND;
        zoomDuas = duas = tablet && p.m_21120_(outra).m_41619_();
        Celular3D.bracoPreso(ps, buf, luz, p, BRACO, esc, pos, rot, e, direita, tablet ? TABLET_DIREITA : PERAFONE_DIREITA, pega, !direita, false, null, 0.0f, 0.0f, 0);
        if (duas) {
            Celular3D.bracoPreso(ps, buf, luz, p, BRACO2, esc, pos, rot, e, !direita, TABLET_ESQUERDA, pega, !direita, false, null, 0.0f, 0.0f, 0);
        }
        Minecraft mc = Minecraft.m_91087_();
        boolean viva = texturaAtual != 0 && registrada && texturaAtual == Celular3D.telaDo(tablet);
        ps.m_85836_();
        ps.m_252880_(pos.x / 16.0f, pos.y / 16.0f, pos.z / 16.0f);
        ps.m_252781_(rot);
        ps.m_85841_(e, e, e);
        if (!Aparelho3D.desenhar(stack, !viva, ps, buf, luz, !direita, 0.0f, 0.0f)) {
            BakedModel model = mc.m_91291_().m_174264_(stack, p.m_9236_(), (LivingEntity)p, p.m_19879_());
            mc.m_91291_().m_115143_(stack, ItemDisplayContext.NONE, !direita, ps, buf, luz, OverlayTexture.f_118083_, model);
        }
        ps.m_85849_();
        float f = brilho = ZoomRapido.naMao() ? 1.0f : Mth.m_14036_((float)((a - 0.15f) / 0.3f), (float)0.0f, (float)1.0f);
        if (brilho > 0.004f && viva) {
            Celular3D.tela(ps, buf, brilho);
        }
        ps.m_85849_();
    }

    static boolean telaVivaPronta(boolean tablet) {
        return registrada && Celular3D.telaDo(tablet) != 0;
    }

    static void telaNoItem(PoseStack ps, MultiBufferSource buf, boolean tablet) {
        if (!registrada || Celular3D.telaDo(tablet) == 0) {
            return;
        }
        Tela t = tablet ? TABLET : PERAFONE;
        float hx = t.largura() / 32.0f;
        float hy = t.altura() / 32.0f;
        float z = (-t.frente() - 0.01f) / 16.0f;
        VertexConsumer vc = buf.m_6299_(CBRenderTypes.screen(tablet ? TEXTURA_TABLET : TEXTURA_CELULAR, true, true));
        Matrix4f m = ps.m_85850_().m_252922_();
        Matrix3f nm = ps.m_85850_().m_252943_();
        Celular3D.pontoItem(vc, m, nm, hx, hy, z, 0.0f, 1.0f);
        Celular3D.pontoItem(vc, m, nm, hx, -hy, z, 0.0f, 0.0f);
        Celular3D.pontoItem(vc, m, nm, -hx, -hy, z, 1.0f, 0.0f);
        Celular3D.pontoItem(vc, m, nm, -hx, hy, z, 1.0f, 1.0f);
    }

    private static void pontoItem(VertexConsumer vc, Matrix4f m, Matrix3f nm, float x, float y, float z, float u, float v) {
        vc.m_252986_(m, x, y, z).m_85950_(1.0f, 1.0f, 1.0f, 1.0f).m_7421_(u, v).m_86008_(OverlayTexture.f_118083_).m_85969_(0xF000F0).m_252939_(nm, 0.0f, 0.0f, -1.0f).m_5752_();
    }

    private static Vector3f canto(Vector3f pos, Quaternionf rot, float e, float x, float y, float z, Vector3f out) {
        return rot.transform(out.set(x * e, y * e, z * e)).add((Vector3fc)pos);
    }

    private static void bracoPreso(PoseStack ps, MultiBufferSource buf, int luz, LocalPlayer p, AnimacaoMao.Pose braco, float esc, Vector3f pos, Quaternionf rot, float e, boolean direito, @Nullable float[] cara, float a, boolean espelho, boolean toca, @Nullable float[] deitada, float d, float queda, int qual) {
        if (cara != null && deitada != null && d > 0.0f) {
            float[] g = new float[6];
            for (int i = 0; i < 6; ++i) {
                g[i] = Mth.m_14179_((float)d, (float)cara[i], (float)deitada[i]);
            }
            cara = g;
        }
        Quaternionf inv = new Quaternionf((Quaternionfc)Celular3D.ITEM.rot).conjugate();
        float lado = direito ? 1.0f : -1.0f;
        Vector3f ponta = new Vector3f(lado, -10.0f, 0.0f);
        braco.rot.transform(ponta).add((Vector3fc)braco.pos);
        Vector3f pega = inv.transform(ponta.sub((Vector3fc)Celular3D.ITEM.pos)).div(esc);
        Quaternionf rel = inv.mul((Quaternionfc)braco.rot, new Quaternionf());
        if (cara != null) {
            float k = Mth.m_14036_((float)a, (float)0.0f, (float)1.0f);
            float m = espelho ? -1.0f : 1.0f;
            Vector3f eixo = new Vector3f(cara[3] * m, cara[4], cara[5]).normalize();
            Quaternionf rel1 = new Quaternionf().rotationTo((Vector3fc)rel.transform(new Vector3f(0.0f, 1.0f, 0.0f)), (Vector3fc)eixo).mul((Quaternionfc)rel);
            pega.lerp((Vector3fc)new Vector3f(cara[0] * m, cara[1], cara[2]), k);
            pega.add(CorpoVivo.pegaX(qual) * m * k, CorpoVivo.pegaY(qual) * k, 0.0f);
            rel.slerp((Quaternionfc)rel1, k);
        }
        Quaternionf giro = new Quaternionf((Quaternionfc)rot).mul((Quaternionfc)rel);
        Vector3f fim = rot.transform(pega.mul(e)).add((Vector3fc)pos);
        fim.y -= queda;
        if (toca) {
            Toque.pose(fim, giro, lado);
        }
        AnimacaoMao.Pose b = new AnimacaoMao.Pose();
        b.rot.set((Quaternionfc)giro);
        b.pos.set((Vector3fc)fim).sub((Vector3fc)giro.transform(new Vector3f(lado, -10.0f, 0.0f)));
        MaoPrimeiraPessoa.braco(ps, buf, luz, p, b, direito);
    }

    private static void tela(PoseStack ps, MultiBufferSource buf, float alfa) {
        float u0 = 0.0f;
        float u1 = 1.0f;
        float v0 = 1.0f;
        float v1 = 0.0f;
        VertexConsumer vc = buf.m_6299_(CBRenderTypes.screen(TEXTURA, true, true));
        Matrix4f m = ps.m_85850_().m_252922_();
        Matrix3f nm = ps.m_85850_().m_252943_();
        Vector3f n = new Vector3f((Vector3fc)N);
        Celular3D.ponto(vc, m, nm, n, 0.0f, 0.0f, u0, v0, alfa);
        Celular3D.ponto(vc, m, nm, n, 0.0f, 1.0f, u0, v1, alfa);
        Celular3D.ponto(vc, m, nm, n, 1.0f, 1.0f, u1, v1, alfa);
        Celular3D.ponto(vc, m, nm, n, 1.0f, 0.0f, u1, v0, alfa);
    }

    private static void ponto(VertexConsumer vc, Matrix4f m, Matrix3f nm, Vector3f n, float u, float v, float tu, float tv, float alfa) {
        float x = Celular3D.C0.x + Celular3D.CU.x * u + Celular3D.CV.x * v;
        float y = Celular3D.C0.y + Celular3D.CU.y * u + Celular3D.CV.y * v;
        float z = Celular3D.C0.z + Celular3D.CU.z * u + Celular3D.CV.z * v;
        vc.m_252986_(m, x / 16.0f, y / 16.0f, z / 16.0f).m_85950_(1.0f, 1.0f, 1.0f, alfa).m_7421_(tu, tv).m_86008_(OverlayTexture.f_118083_).m_85969_(0xF000F0).m_252939_(nm, n.x, n.y, n.z).m_5752_();
    }

    @Nullable
    public static float[] naTela(double mx, double my) {
        if (!temTela) {
            return null;
        }
        Vector3f d = Celular3D.raioDoMouse(PROJ, mx, my);
        Matrix3f m = new Matrix3f(d.x, d.y, d.z, -Celular3D.EU.x, -Celular3D.EU.y, -Celular3D.EU.z, -Celular3D.EV.x, -Celular3D.EV.y, -Celular3D.EV.z);
        if (Math.abs(m.determinant()) < 1.0E-12f) {
            return null;
        }
        Vector3f tuv = m.invert().transform(new Vector3f((Vector3fc)E0));
        if (tuv.x <= 0.0f) {
            return null;
        }
        return new float[]{tuv.y, tuv.z};
    }

    static Vector3f raioDoMouse(Matrix4f proj, double mx, double my) {
        Window w = Minecraft.m_91087_().m_91268_();
        double s = w.m_85449_();
        float nx = (float)(2.0 * mx * s / (double)w.m_85441_() - 1.0);
        float ny = (float)(1.0 - 2.0 * my * s / (double)w.m_85442_());
        return new Vector3f((nx + proj.m20()) / proj.m00(), (ny + proj.m21()) / proj.m11(), -1.0f);
    }

    private static void noOlho(Matrix4f olho, Vector3f pos, Quaternionf rot, float e, float x, float y, Vector3f out) {
        Celular3D.canto(pos, rot, e, x, y, 0.0f, out);
        olho.transformPosition(out.div(16.0f));
    }

    public static int botaoNoMouse(double mx, double my) {
        if (!ativo || fechando || !temTela || abre < 0.9f || deita > 0.05f || Util.m_137550_() - ultimoQuadro > 200L || Selfie.visivel()) {
            return 0;
        }
        float[] la = Celular3D.naGui(LIGA_A);
        float[] lb = Celular3D.naGui(LIGA_B);
        float[] va = Celular3D.naGui(VOL_A);
        float[] vb = Celular3D.naGui(VOL_B);
        if (la == null || lb == null || va == null || vb == null) {
            return 0;
        }
        float tl = Celular3D.noSegmento(mx, my, la, lb);
        float tv = Celular3D.noSegmento(mx, my, va, vb);
        if (tl < 0.0f && tv < 0.0f) {
            return 0;
        }
        if (tv < 0.0f) {
            return 1;
        }
        if (tl < 0.0f) {
            return tv >= 0.5f ? 2 : 3;
        }
        return Celular3D.distancia(mx, my, la, lb) <= Celular3D.distancia(mx, my, va, vb) ? 1 : (tv >= 0.5f ? 2 : 3);
    }

    @Nullable
    private static float[] naGui(Vector3f p) {
        Vector4f c = new Matrix4f((Matrix4fc)PROJ).transform(new Vector4f((Vector3fc)p, 1.0f));
        if (c.w <= 1.0E-6f) {
            return null;
        }
        Window w = Minecraft.m_91087_().m_91268_();
        double s = w.m_85449_();
        return new float[]{(float)((double)((c.x / c.w + 1.0f) / 2.0f * (float)w.m_85441_()) / s), (float)((double)((1.0f - c.y / c.w) / 2.0f * (float)w.m_85442_()) / s)};
    }

    private static float noSegmento(double mx, double my, float[] a, float[] b) {
        float dx = b[0] - a[0];
        float dy = b[1] - a[1];
        float l2 = dx * dx + dy * dy;
        if (l2 < 1.0E-4f) {
            return -1.0f;
        }
        float t = (float)(((mx - (double)a[0]) * (double)dx + (my - (double)a[1]) * (double)dy) / (double)l2);
        if (t < -0.15f || t > 1.15f) {
            return -1.0f;
        }
        return Celular3D.distancia(mx, my, a, b) <= 6.0f ? Mth.m_14036_((float)t, (float)0.0f, (float)1.0f) : -1.0f;
    }

    private static float distancia(double mx, double my, float[] a, float[] b) {
        float dx = b[0] - a[0];
        float dy = b[1] - a[1];
        float l2 = Math.max(1.0E-4f, dx * dx + dy * dy);
        float t = Mth.m_14036_((float)((float)(((mx - (double)a[0]) * (double)dx + (my - (double)a[1]) * (double)dy) / (double)l2)), (float)0.0f, (float)1.0f);
        float px = a[0] + dx * t - (float)mx;
        float py = a[1] + dy * t - (float)my;
        return (float)Math.sqrt(px * px + py * py);
    }

    public static boolean apertarBotao(boolean liga, Runnable acao) {
        if (!ativo || fechando || !temTela || abre < 0.9f || Toque.ocupado() || deita > 0.05f || Util.m_137550_() - ultimoQuadro > 200L || Selfie.visivel()) {
            return false;
        }
        Toque.apertarBotao(liga ? 1 : 2, naDireita ? 1.0f : -1.0f, acao);
        return true;
    }

    public static boolean apertarVolume(int sentido, Runnable acao) {
        if (ativo && !fechando && Toque.noVolume()) {
            Toque.maisVolume(sentido, acao);
            return true;
        }
        if (!ativo || fechando || !temTela || abre < 0.9f || Toque.ocupado() || deita > 0.05f || Util.m_137550_() - ultimoQuadro > 200L || Selfie.visivel()) {
            return false;
        }
        Toque.apertarVolume(sentido, naDireita ? 1.0f : -1.0f, acao);
        return true;
    }

    public static boolean dedoComecar(float u, float v) {
        if (!ativo || fechando || !temTela || abre < 0.9f || Toque.ocupado()) {
            return false;
        }
        Toque.seguir(Mth.m_14036_((float)u, (float)0.0f, (float)1.0f), Mth.m_14036_((float)v, (float)0.0f, (float)1.0f));
        return true;
    }

    public static void dedoMover(float u, float v) {
        Toque.mover(Mth.m_14036_((float)u, (float)0.0f, (float)1.0f), Mth.m_14036_((float)v, (float)0.0f, (float)1.0f));
    }

    public static void dedoSoltar() {
        Toque.soltarSeguir();
    }

    public static boolean puxarBarrinha(Consumer<Float> puxando, Runnable soltou) {
        if (!ativo || fechando || !temTela || abre < 0.9f || Toque.ativo() || deita > 0.05f) {
            return false;
        }
        Toque.deslizar(0.5f, 0.968f, 0.6f, puxando, soltou);
        return true;
    }

    public static boolean tocarApp(float u, float v, Runnable acao) {
        if (!ativo || fechando || !temTela || abre < 0.9f || Toque.ocupado()) {
            return false;
        }
        if (u < 0.0f || u > 1.0f || v < 0.0f || v > 1.0f) {
            return false;
        }
        Toque.comecar(u, v, acao);
        return true;
    }

    static {
        mao = InteractionHand.MAIN_HAND;
        ABRE = new Mola(2.4f, 0.82f, 0.0f);
        DEITA = new Mola(2.2f, 0.86f, 0.0f);
        naDireita = true;
        C0 = new Vector3f();
        CU = new Vector3f();
        CV = new Vector3f();
        N = new Vector3f();
        BOTAO_LIGA = new Vector3f();
        BOTAO_VOL = new Vector3f();
        FORA_LIGA = new Vector3f();
        FORA_VOL = new Vector3f();
        E0 = new Vector3f();
        EU = new Vector3f();
        EV = new Vector3f();
        PROJ = new Matrix4f();
        BRACO = new AnimacaoMao.Pose();
        BRACO2 = new AnimacaoMao.Pose();
        ITEM = new AnimacaoMao.Pose();
        AGORA = new AnimacaoMao.Pose();
        CARA = new AnimacaoMao.Pose();
        V = new Vector3f();
        W = new Vector3f();
        ZOOM = new Mola(3.6f, 0.92f, 0.0f);
        LIGA_A = new Vector3f();
        LIGA_B = new Vector3f();
        VOL_A = new Vector3f();
        VOL_B = new Vector3f();
    }

    private static final class Toque {
        private static final float IDA = 0.2f;
        private static final float APERTA = 0.07f;
        private static final float VOLTA = 0.26f;
        private static final float DESLIZA = 0.22f;
        private static final float EIXO_X = 0.3f;
        private static final float EIXO_Y = -0.45f;
        private static final float EIXO_Z = 0.84f;
        private static boolean ativo;
        private static boolean desliza;
        private static boolean seguindo;
        private static boolean soltouDedo;
        private static long inicio;
        private static long nanosDedo;
        private static float u;
        private static float v;
        private static float v1;
        private static float t;
        private static float alvoU;
        private static float alvoV;
        private static float soltouEm;
        private static float ladoDedo;
        private static final float IDA_DEDO = 0.12f;
        private static final float VOLTA_DEDO = 0.22f;
        private static final float IDA_BOTAO = 0.13f;
        private static final float APERTA_BOTAO = 0.09f;
        private static final float VOLTA_BOTAO = 0.2f;
        static int botao;
        private static float ladoBotao;
        private static final long FICA_VOL = 380L;
        private static final long APERTO_VOL = 90L;
        private static final Mola CAMINHO_VOL;
        private static boolean volume;
        private static float sVol;
        private static float fundoVol;
        private static float pontaVol;
        private static float pontaAlvo;
        private static long ficaAte;
        private static long apertaAte;
        private static long nanosVol;
        private static final ArrayDeque<Runnable> FILA_VOL;
        @Nullable
        private static Runnable acao;
        @Nullable
        private static Consumer<Float> puxando;

        private Toque() {
        }

        static void comecar(float uu, float vv, Runnable a) {
            Toque.soltarFilaVol();
            ativo = true;
            desliza = false;
            seguindo = false;
            volume = false;
            botao = 0;
            inicio = Util.m_137550_();
            u = uu;
            v = vv;
            t = 0.0f;
            acao = a;
            puxando = null;
        }

        static void deslizar(float uu, float de, float ate, Consumer<Float> p, Runnable a) {
            Toque.comecar(uu, de, a);
            desliza = true;
            v1 = ate;
            puxando = p;
        }

        static void cancelar() {
            Toque.soltarFilaVol();
            ativo = false;
            seguindo = false;
            volume = false;
            botao = 0;
            acao = null;
            puxando = null;
        }

        static void apertarBotao(int b, float lado, Runnable a) {
            Toque.comecar(0.5f, 0.5f, a);
            botao = b;
            ladoBotao = lado;
        }

        static void apertarVolume(int sentido, float lado, Runnable a) {
            Toque.comecar(0.5f, 0.5f, null);
            botao = 2;
            ladoBotao = lado;
            volume = true;
            CAMINHO_VOL.zerar();
            CAMINHO_VOL.passo(1.0f, 0.0f);
            fundoVol = 0.0f;
            sVol = 0.0f;
            pontaVol = pontaAlvo = (float)sentido;
            FILA_VOL.add(a);
            ficaAte = Util.m_137550_() + 380L;
            apertaAte = 0L;
            nanosVol = Util.m_137569_();
        }

        static void maisVolume(int sentido, Runnable a) {
            long agora = Util.m_137550_();
            pontaAlvo = sentido;
            if (sVol >= 1.9f && agora < ficaAte) {
                apertaAte = agora + 90L;
                a.run();
            } else {
                FILA_VOL.add(a);
            }
            ficaAte = agora + 380L;
        }

        static boolean noVolume() {
            return ativo && volume;
        }

        static float pontaVol() {
            return ativo && volume ? pontaVol : 0.0f;
        }

        private static void soltarFilaVol() {
            while (!FILA_VOL.isEmpty()) {
                Minecraft.m_91087_().m_6937_(FILA_VOL.poll());
            }
        }

        static void seguir(float uu, float vv) {
            Toque.comecar(uu, vv, null);
            seguindo = true;
            ladoDedo = uu >= 0.5f ? 1.0f : -1.0f;
            soltouDedo = false;
            alvoU = uu;
            alvoV = vv;
            nanosDedo = Util.m_137569_();
        }

        static void mover(float uu, float vv) {
            if (!seguindo) {
                return;
            }
            alvoU = uu;
            alvoV = vv;
        }

        static void soltarSeguir() {
            if (!seguindo || soltouDedo) {
                return;
            }
            soltouDedo = true;
            soltouEm = Math.max(t, 0.12f);
        }

        private static float contato() {
            return desliza ? 0.22f : 0.07f;
        }

        static boolean ativo() {
            return ativo;
        }

        static boolean ocupado() {
            return ativo && (acao != null || seguindo && !soltouDedo || volume && (Util.m_137550_() < ficaAte || !FILA_VOL.isEmpty()));
        }

        static float lado() {
            if (seguindo) {
                return ladoDedo;
            }
            if (botao != 0) {
                return ladoBotao;
            }
            return u >= 0.5f ? 1.0f : -1.0f;
        }

        static void quadro() {
            if (!ativo) {
                return;
            }
            t = (float)(Util.m_137550_() - inicio) / 1000.0f;
            if (seguindo) {
                long agora = Util.m_137569_();
                float dt = Math.min(0.1f, (float)(agora - nanosDedo) / 1.0E9f);
                nanosDedo = agora;
                float k = 1.0f - (float)Math.exp(-dt * 30.0f);
                u += (alvoU - u) * k;
                v += (alvoV - v) * k;
                if (soltouDedo && t >= soltouEm + 0.22f) {
                    ativo = false;
                    seguindo = false;
                }
                return;
            }
            if (volume) {
                long agoraN = Util.m_137569_();
                float dt = Math.min(0.1f, (float)(agoraN - nanosVol) / 1.0E9f);
                nanosVol = agoraN;
                long agora = Util.m_137550_();
                boolean fica = agora < ficaAte || !FILA_VOL.isEmpty();
                sVol = Mth.m_14036_((float)CAMINHO_VOL.passo(dt, fica ? 2.0f : 0.0f), (float)0.0f, (float)2.0f);
                if (sVol >= 1.9f && !FILA_VOL.isEmpty()) {
                    Toque.soltarFilaVol();
                    apertaAte = agora + 90L;
                    ficaAte = agora + 380L;
                }
                pontaVol += (pontaAlvo - pontaVol) * (1.0f - (float)Math.exp(-dt * 22.0f));
                boolean aperta = agora < apertaAte && sVol >= 1.8f;
                fundoVol += ((float)(aperta ? 1 : 0) - fundoVol) * (1.0f - (float)Math.exp(-dt * (float)(aperta ? 45 : 30)));
                if (!fica && sVol < 0.02f) {
                    ativo = false;
                    volume = false;
                    botao = 0;
                }
                return;
            }
            if (botao != 0) {
                if (t >= 0.13f && acao != null) {
                    Runnable a = acao;
                    acao = null;
                    Minecraft.m_91087_().m_6937_(a);
                }
                if (t >= 0.42000002f) {
                    ativo = false;
                    botao = 0;
                }
                return;
            }
            if (desliza) {
                if (t >= 0.2f && puxando != null) {
                    puxando.accept(Float.valueOf(Toque.suave(Math.min(1.0f, (t - 0.2f) / 0.22f))));
                }
                if (t >= 0.42000002f && acao != null) {
                    Runnable a = acao;
                    acao = null;
                    puxando = null;
                    Minecraft.m_91087_().m_6937_(a);
                }
            } else if (t >= 0.2f && acao != null) {
                Runnable a = acao;
                acao = null;
                Minecraft.m_91087_().m_6937_(a);
            }
            if (t >= 0.2f + Toque.contato() + 0.26f) {
                ativo = false;
            }
        }

        static float aperto() {
            if (!ativo) {
                return 0.0f;
            }
            if (volume) {
                return fundoVol;
            }
            if (botao != 0) {
                return Toque.morro(t, 0.099999994f, 0.14999999f, 0.27f);
            }
            if (seguindo) {
                float e = Toque.suave(Math.min(1.0f, Math.max(0.0f, (t - 0.12f + 0.04f) / 0.06f)));
                if (soltouDedo) {
                    e *= 1.0f - Toque.suave(Math.min(1.0f, (t - soltouEm) / 0.06f));
                }
                return 0.55f * e;
            }
            if (desliza) {
                if (t < 0.22f) {
                    return Toque.morro(t, 0.16f, 0.22f, 0.28f) > 0.0f ? Toque.suave((t - 0.2f + 0.04f) / 0.06f) : 0.0f;
                }
                return t < 0.42000002f ? 1.0f : 1.0f - Toque.suave((t - 0.2f - 0.22f) / 0.05f);
            }
            return Toque.morro(t, 0.16f, 0.22f, 0.32000002f);
        }

        static void pose(Vector3f fim, Quaternionf giro, float lado) {
            float s;
            if (!ativo) {
                return;
            }
            if (volume) {
                if (sVol <= 0.001f) {
                    return;
                }
                float pv = Mth.m_14036_((float)pontaVol, (float)-1.0f, (float)1.0f);
                Toque.ateBotao(BOTAO_VOL, FORA_VOL, lado, pv, fundoVol, sVol, fim);
                Toque.virarParaBotao(giro, BOTAO_VOL, FORA_VOL, lado, pv, Toque.suave(Math.min(1.0f, sVol / 2.0f)));
                return;
            }
            if (botao != 0) {
                float s2 = t < 0.13f ? 2.0f * Toque.suave(t / 0.13f) : (t < 0.22f ? 2.0f : 2.0f * (1.0f - Toque.suave((t - 0.13f - 0.09f) / 0.2f)));
                if (s2 <= 0.0f) {
                    return;
                }
                Vector3f b = botao == 1 ? BOTAO_LIGA : BOTAO_VOL;
                Vector3f fora = botao == 1 ? FORA_LIGA : FORA_VOL;
                Toque.ateBotao(b, fora, lado, 0.0f, Toque.aperto(), s2, fim);
                Toque.virarParaBotao(giro, b, fora, lado, 0.0f, Toque.suave(Math.min(1.0f, s2 / 2.0f)));
                return;
            }
            float vv = v;
            if (seguindo) {
                s = t < 0.12f ? 3.0f * Toque.suave(t / 0.12f) : (!soltouDedo || t < soltouEm ? 3.0f : 3.0f * (1.0f - Toque.suave((t - soltouEm) / 0.22f)));
            } else if (t < 0.2f) {
                s = 3.0f * Toque.suave(t / 0.2f);
            } else if (t < 0.2f + Toque.contato()) {
                s = 3.0f;
                if (desliza) {
                    vv = Mth.m_14179_((float)Toque.suave((t - 0.2f) / 0.22f), (float)v, (float)v1);
                }
            } else {
                s = 3.0f * (1.0f - Toque.suave((t - 0.2f - Toque.contato()) / 0.26f));
                if (desliza) {
                    vv = v1;
                }
            }
            if (s <= 0.0f) {
                return;
            }
            Vector3f eixo = new Vector3f(0.3f * lado, -0.45f, 0.84f).normalize();
            float inclina = (float)Math.sqrt(Math.max(0.0f, 1.0f - eixo.z * eixo.z));
            Vector3f app = new Vector3f((Vector3fc)C0).add((Vector3fc)new Vector3f((Vector3fc)CU).mul(u)).add((Vector3fc)new Vector3f((Vector3fc)CV).mul(vv)).add((Vector3fc)new Vector3f((Vector3fc)N).mul(0.05f + 2.0f * inclina));
            float fundo = -new Vector3f((Vector3fc)fim).sub((Vector3fc)C0).dot((Vector3fc)N);
            Vector3f borda = new Vector3f((Vector3fc)fim).add((Vector3fc)new Vector3f((Vector3fc)N).mul(fundo + 2.0f)).add((Vector3fc)new Vector3f((Vector3fc)CU).normalize().mul(1.2f * lado));
            Vector3f emCima = new Vector3f((Vector3fc)app).add((Vector3fc)new Vector3f((Vector3fc)N).mul(2.2f));
            Vector3f[] p = new Vector3f[]{new Vector3f((Vector3fc)fim), borda, emCima, app};
            Toque.caminho(p, s, fim);
            Quaternionf noToque = new Quaternionf().rotationTo((Vector3fc)giro.transform(new Vector3f(0.0f, 1.0f, 0.0f)), (Vector3fc)eixo).mul((Quaternionfc)giro);
            giro.slerp((Quaternionfc)noToque, Toque.suave(Math.min(1.0f, s / 2.0f)));
        }

        private static Vector3f cimaDoAparelho() {
            return new Vector3f((Vector3fc)CV).normalize().negate();
        }

        private static void geometriaBotao(Vector3f b, Vector3f fora, float lado, float pv, Vector3f ponta, Vector3f eixo) {
            boolean doLado;
            Vector3f cima = Toque.cimaDoAparelho();
            Vector3f olho = new Vector3f((Vector3fc)N);
            Vector3f direita = new Vector3f((Vector3fc)CU).normalize();
            boolean lateral = Math.abs(fora.dot((Vector3fc)cima)) < 0.5f;
            boolean bl = doLado = fora.dot((Vector3fc)new Vector3f((Vector3fc)direita).mul(lado)) > -0.2f;
            if (!lateral) {
                ponta.set((Vector3fc)b).add((Vector3fc)new Vector3f((Vector3fc)fora).mul(0.9f)).add((Vector3fc)new Vector3f((Vector3fc)olho).mul(-3.0f));
                eixo.set((Vector3fc)direita).mul(0.8f).add((Vector3fc)new Vector3f((Vector3fc)cima).mul(0.2f)).add((Vector3fc)new Vector3f((Vector3fc)olho).mul(0.45f));
            } else if (doLado) {
                ponta.set((Vector3fc)b).add((Vector3fc)new Vector3f((Vector3fc)fora).mul(0.9f)).add((Vector3fc)new Vector3f((Vector3fc)olho).mul(-2.3f)).add((Vector3fc)new Vector3f((Vector3fc)cima).mul(0.3f + 0.4f * pv));
                eixo.set((Vector3fc)fora).mul(0.75f).add((Vector3fc)new Vector3f((Vector3fc)cima).mul(-(0.45f - 0.2f * pv))).add((Vector3fc)new Vector3f((Vector3fc)olho).mul(0.5f));
            } else {
                ponta.set((Vector3fc)b).add((Vector3fc)new Vector3f((Vector3fc)fora).mul(0.4f)).add((Vector3fc)new Vector3f((Vector3fc)olho).mul(-2.6f)).add((Vector3fc)new Vector3f((Vector3fc)cima).mul(0.3f + 0.4f * pv));
                eixo.set((Vector3fc)fora).mul(-0.85f).add((Vector3fc)new Vector3f((Vector3fc)cima).mul(-0.3f)).add((Vector3fc)new Vector3f((Vector3fc)olho).mul(0.12f));
            }
            eixo.normalize();
        }

        private static void ateBotao(Vector3f b, Vector3f fora, float lado, float pv, float fundo, float s, Vector3f fim) {
            Vector3f ponta = new Vector3f();
            Vector3f eixo = new Vector3f();
            Toque.geometriaBotao(b, fora, lado, pv, ponta, eixo);
            Vector3f encosta = ponta.add((Vector3fc)new Vector3f((Vector3fc)fora).mul(-0.35f * fundo)).add((Vector3fc)Toque.cimaDoAparelho().mul(0.35f * pv * fundo));
            Vector3f chega = new Vector3f((Vector3fc)encosta).add((Vector3fc)new Vector3f((Vector3fc)N).mul(-1.0f)).add((Vector3fc)new Vector3f((Vector3fc)fora).mul(0.6f));
            Toque.caminho(new Vector3f[]{new Vector3f((Vector3fc)fim), chega, encosta}, s, fim);
        }

        private static void virarParaBotao(Quaternionf giro, Vector3f b, Vector3f fora, float lado, float pv, float k) {
            if (k <= 0.001f) {
                return;
            }
            Vector3f ponta = new Vector3f();
            Vector3f eixo = new Vector3f();
            Toque.geometriaBotao(b, fora, lado, pv, ponta, eixo);
            Quaternionf noBotao = new Quaternionf().rotationTo((Vector3fc)giro.transform(new Vector3f(0.0f, 1.0f, 0.0f)), (Vector3fc)eixo).mul((Quaternionfc)giro);
            giro.slerp((Quaternionfc)noBotao, k);
        }

        private static void caminho(Vector3f[] p, float s, Vector3f out) {
            int n = p.length;
            int i = Math.min((int)s, n - 2);
            float x = s - (float)i;
            Vector3f p0 = p[Math.max(0, i - 1)];
            Vector3f p1 = p[i];
            Vector3f p2 = p[Math.min(n - 1, i + 1)];
            Vector3f p3 = p[Math.min(n - 1, i + 2)];
            float x2 = x * x;
            float x3 = x2 * x;
            out.set(Toque.cr(p0.x, p1.x, p2.x, p3.x, x, x2, x3), Toque.cr(p0.y, p1.y, p2.y, p3.y, x, x2, x3), Toque.cr(p0.z, p1.z, p2.z, p3.z, x, x2, x3));
        }

        private static float cr(float a, float b, float c, float d, float x, float x2, float x3) {
            return 0.5f * (2.0f * b + (-a + c) * x + (2.0f * a - 5.0f * b + 4.0f * c - d) * x2 + (-a + 3.0f * b - 3.0f * c + d) * x3);
        }

        private static float suave(float x) {
            x = Mth.m_14036_((float)x, (float)0.0f, (float)1.0f);
            return x * x * (3.0f - 2.0f * x);
        }

        private static float morro(float x, float a, float b, float c) {
            if (x <= a || x >= c) {
                return 0.0f;
            }
            return x < b ? Toque.suave((x - a) / (b - a)) : 1.0f - Toque.suave((x - b) / (c - b));
        }

        static {
            ladoDedo = 1.0f;
            ladoBotao = 1.0f;
            CAMINHO_VOL = new Mola(4.2f, 0.9f, 0.0f);
            FILA_VOL = new ArrayDeque();
        }
    }

    private static final class TelaTextura
    extends AbstractTexture {
        private final IntSupplier id;

        TelaTextura(IntSupplier id) {
            this.id = id;
        }

        public void m_6704_(ResourceManager manager) {
        }

        public int m_117963_() {
            int i = this.id.getAsInt();
            return i != 0 ? i : super.m_117963_();
        }

        public void m_117964_() {
        }

        public void close() {
        }
    }

    private record Levantado(float x, float y, float z, float inclina, float guinada, float rola, float zoom) {
    }

    private record Tela(float largura, float altura, float frente) {
    }
}

