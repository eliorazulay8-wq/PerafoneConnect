/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.mojang.blaze3d.vertex.PoseStack
 *  com.mojang.math.Axis
 *  net.minecraft.Util
 *  net.minecraft.client.Minecraft
 *  net.minecraft.client.player.LocalPlayer
 *  net.minecraft.util.Mth
 *  net.minecraftforge.api.distmarker.Dist
 *  net.minecraftforge.client.event.ViewportEvent$ComputeCameraAngles
 *  net.minecraftforge.event.TickEvent$ClientTickEvent
 *  net.minecraftforge.event.TickEvent$Phase
 *  net.minecraftforge.event.TickEvent$RenderTickEvent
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
import com.mojang.math.Axis;
import dev.cinebloco.client.mao.AnimacaoMao;
import dev.cinebloco.client.mao.MaoEstado;
import dev.cinebloco.client.mao.Mola;
import net.minecraft.Util;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.util.Mth;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.ViewportEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import org.joml.Quaternionf;
import org.joml.Quaternionfc;
import org.joml.Vector3f;
import org.joml.Vector3fc;

@Mod.EventBusSubscriber(modid="cinebloco", value={Dist.CLIENT}, bus=Mod.EventBusSubscriber.Bus.FORGE)
public final class MaoFisica {
    private static final float ATRASO = 0.014f;
    private static final float ATRASO_MAX = 6.0f;
    private static final float PESO = 6.0f;
    private static final float PESO_MAX = 4.0f;
    private static final float COSTUME = 0.22f;
    private static final float POUSO = 85.0f;
    private static final float POUSO_MAX = 60.0f;
    private static final float POUSO_MIN = 0.15f;
    private static final float SEGUE = 0.3f;
    private static final float SEGUE_MAX = 3.0f;
    private static final float INCLINA = 0.04f;
    private static final float INCLINA_MAX = 1.5f;
    private static final Mola GUINADA = new Mola(2.4f, 0.45f, 0.0f);
    private static final Mola ARFAGEM = new Mola(2.4f, 0.45f, 0.0f);
    private static final Mola CX = new Mola(3.0f, 0.35f, 0.0f);
    private static final Mola CY = new Mola(3.0f, 0.35f, 0.0f);
    private static final Mola CZ = new Mola(3.0f, 0.35f, 0.0f);
    private static final Mola CORRIDA = new Mola(1.5f, 0.8f, 0.0f);
    private static final Mola VOO = new Mola(1.4f, 0.85f, 0.0f);
    private static final Mola VENTO = new Mola(1.2f, 0.8f, 0.0f);
    private static final float VOO_Y = 0.6f;
    private static final float VOO_Z = 0.9f;
    private static final float VENTO_MAX = 6.0f;
    private static final float VENTO_VEL = 0.3f;
    private static final Mola CAM_G = new Mola(1.3f, 0.75f, 0.0f);
    private static final Mola CAM_A = new Mola(1.3f, 0.75f, 0.0f);
    private static final Mola CAM_R = new Mola(1.3f, 0.75f, 0.0f);
    private static final Vector3f V = new Vector3f();
    private static final Vector3f V0 = new Vector3f();
    private static final Vector3f COSTUMADA = new Vector3f();
    private static boolean noChao = true;
    private static float pouso;
    private static long nanos;
    private static long nanosCamera;
    private static float yaw0;
    private static float pitch0;
    private static float guinada;
    private static float arfagem;
    private static float ix;
    private static float iy;
    private static float iz;
    private static float corrida;
    private static float passoRola;
    private static float passoGira;
    private static float passoX;
    private static float passoY;
    private static float voo;
    private static float vento;
    private static final AnimacaoMao.Pose AGORA;
    private static final AnimacaoMao.Pose DESCANSO;
    private static final Quaternionf REL;

    private MaoFisica() {
    }

    @SubscribeEvent
    public static void tick(TickEvent.ClientTickEvent e) {
        if (e.phase != TickEvent.Phase.END) {
            return;
        }
        LocalPlayer p = Minecraft.m_91087_().f_91074_;
        if (p == null) {
            V.zero();
            V0.zero();
            COSTUMADA.zero();
            return;
        }
        V0.set((Vector3fc)V);
        float dx = (float)(p.m_20185_() - p.f_19854_);
        float dy = (float)(p.m_20186_() - p.f_19855_);
        float dz = (float)(p.m_20189_() - p.f_19856_);
        if (dx * dx + dy * dy + dz * dz > 4.0f) {
            V.zero();
            V0.zero();
            COSTUMADA.zero();
            return;
        }
        V.set(dx, dy, dz);
        boolean chao = p.m_20096_();
        if (chao && !noChao && MaoFisica.V0.y < -0.15f) {
            pouso = Math.min(60.0f, -MaoFisica.V0.y * 85.0f);
        }
        noChao = chao;
    }

    @SubscribeEvent
    public static void quadro(TickEvent.RenderTickEvent e) {
        if (e.phase != TickEvent.Phase.START) {
            return;
        }
        Minecraft mc = Minecraft.m_91087_();
        LocalPlayer p = mc.f_91074_;
        long agora = Util.m_137569_();
        float dt = (float)(agora - nanos) / 1.0E9f;
        nanos = agora;
        if (p == null) {
            for (Mola m : new Mola[]{GUINADA, ARFAGEM, CX, CY, CZ, CORRIDA, VOO, VENTO}) {
                m.zerar();
            }
            return;
        }
        if (dt < 1.0E-5f) {
            return;
        }
        float pt = e.renderTickTime;
        float yaw = p.m_5675_(pt);
        float pitch = p.m_5686_(pt);
        float wy = dt > 0.25f ? 0.0f : (yaw - yaw0) / dt;
        float wp = dt > 0.25f ? 0.0f : (pitch - pitch0) / dt;
        yaw0 = yaw;
        pitch0 = pitch;
        guinada = GUINADA.passo(dt, Mth.m_14036_((float)(wy * 0.014f), (float)-6.0f, (float)6.0f));
        arfagem = ARFAGEM.passo(dt, Mth.m_14036_((float)(wp * 0.014f), (float)-6.0f, (float)6.0f));
        float vx = Mth.m_14179_((float)pt, (float)MaoFisica.V0.x, (float)MaoFisica.V.x);
        float vy = Mth.m_14179_((float)pt, (float)MaoFisica.V0.y, (float)MaoFisica.V.y);
        float vz = Mth.m_14179_((float)pt, (float)MaoFisica.V0.z, (float)MaoFisica.V.z);
        float a = 1.0f - (float)Math.exp(-dt / 0.22f);
        COSTUMADA.add((vx - MaoFisica.COSTUMADA.x) * a, (vy - MaoFisica.COSTUMADA.y) * a, (vz - MaoFisica.COSTUMADA.z) * a);
        float dx = vx - MaoFisica.COSTUMADA.x;
        float dy = vy - MaoFisica.COSTUMADA.y;
        float dz = vz - MaoFisica.COSTUMADA.z;
        float sy = Mth.m_14031_((float)(yaw * ((float)Math.PI / 180)));
        float cy = Mth.m_14089_((float)(yaw * ((float)Math.PI / 180)));
        float sp = Mth.m_14031_((float)(pitch * ((float)Math.PI / 180)));
        float cp = Mth.m_14089_((float)(pitch * ((float)Math.PI / 180)));
        float camX = -dx * cy - dz * sy;
        float camY = -dx * sy * sp + dy * cp + dz * cy * sp;
        float camZ = dx * sy * cp + dy * sp - dz * cy * cp;
        ix = CX.passo(dt, Mth.m_14036_((float)(-camX * 6.0f), (float)-4.0f, (float)4.0f));
        iy = CY.passo(dt, Mth.m_14036_((float)(-camY * 6.0f), (float)-4.0f, (float)4.0f));
        iz = CZ.passo(dt, Mth.m_14036_((float)(-camZ * 6.0f * 0.5f), (float)-4.0f, (float)4.0f));
        if (pouso > 0.0f) {
            CY.empurrar(-pouso * cp);
            pouso = 0.0f;
        }
        boolean noAr = p.m_21255_() || p.m_6069_() || p.m_150110_().f_35935_ && !p.m_20096_();
        voo = VOO.passo(dt, noAr ? 1.0f : 0.0f);
        corrida = CORRIDA.passo(dt, p.m_20142_() && !noAr ? 1.0f : 0.0f);
        float rapido = (float)Math.sqrt(vx * vx + vz * vz) / 0.3f;
        vento = VENTO.passo(dt, noAr ? Mth.m_14036_((float)rapido, (float)0.0f, (float)1.0f) : 0.0f);
        if (((Boolean)mc.f_91066_.m_231830_().m_231551_()).booleanValue()) {
            float w = -(p.f_19787_ + (p.f_19787_ - p.f_19867_) * pt);
            float b = Mth.m_14036_((float)(Mth.m_14179_((float)pt, (float)p.f_36099_, (float)p.f_36100_) / 0.1f), (float)0.0f, (float)1.0f);
            float s = Mth.m_14031_((float)(w * (float)Math.PI));
            float c = Math.abs(Mth.m_14089_((float)(w * (float)Math.PI)));
            passoRola = 1.6f * s * b;
            passoGira = -1.0f * s * b;
            passoX = 0.8f * s * b * corrida;
            passoY = -1.0f * c * b * corrida;
        } else {
            passoY = 0.0f;
            passoX = 0.0f;
            passoGira = 0.0f;
            passoRola = 0.0f;
        }
    }

    static void aplicar(PoseStack ps, boolean direita, Vector3f item) {
        MaoFisica.aplicar(ps, direita, item, 0.0f, AnimacaoMao.Fisica.LEVE);
    }

    static void aplicar(PoseStack ps, boolean direita, Vector3f item, float firme) {
        MaoFisica.aplicar(ps, direita, item, firme, AnimacaoMao.Fisica.LEVE);
    }

    static void aplicar(PoseStack ps, boolean direita, Vector3f item, float firme, AnimacaoMao.Fisica f) {
        float m = direita ? 1.0f : -1.0f;
        float peso = f.peso();
        float lado = f.duas() ? 0.0f : 1.0f;
        float gi = (1.0f - 0.65f * firme) * (1.0f + 0.3f * peso);
        float co = (1.0f - 0.6f * firme) * (1.0f + 0.35f * peso);
        float pa = 1.0f - 0.85f * firme;
        float bal = pa * (1.0f - 0.6f * peso);
        float cr = corrida;
        float baixa = 1.8f * (1.0f - 0.45f * peso) * f.corre();
        float perto = 0.6f + 1.2f * peso;
        float deita = 14.0f * (1.0f - 0.6f * peso);
        float sobe = 0.6f * (1.0f - peso);
        ps.m_252781_(Axis.f_252436_.m_252977_(guinada * gi));
        ps.m_252781_(Axis.f_252529_.m_252977_(arfagem * gi));
        ps.m_252781_(Axis.f_252403_.m_252977_(guinada * 0.6f * gi));
        ps.m_252880_((ix * co + passoX * bal + m * 1.2f * cr * lado * pa) / 16.0f, (iy * co + passoY * pa * (1.0f + 0.3f * peso) * f.corre() - baixa * cr * pa + sobe * voo * pa) / 16.0f, (iz * co + perto * cr * pa + 0.9f * voo * pa) / 16.0f);
        ps.m_252880_(item.x / 16.0f, item.y / 16.0f, item.z / 16.0f);
        ps.m_252781_(Axis.f_252403_.m_252977_(passoRola * bal + m * 8.0f * (1.0f - 0.5f * peso) * cr * lado * pa));
        ps.m_252781_(Axis.f_252529_.m_252977_(-deita * cr * pa - 1.2f * iy * co + 6.0f * vento * voo * pa));
        ps.m_252781_(Axis.f_252436_.m_252977_(passoGira * bal + m * 6.0f * cr * lado * pa));
        ps.m_252880_(-item.x / 16.0f, -item.y / 16.0f, -item.z / 16.0f);
    }

    @SubscribeEvent
    public static void camera(ViewportEvent.ComputeCameraAngles e) {
        Minecraft mc = Minecraft.m_91087_();
        long agora = Util.m_137569_();
        float dt = (float)(agora - nanosCamera) / 1.0E9f;
        nanosCamera = agora;
        boolean primeira = mc.f_91066_.m_92176_().m_90612_();
        float g = 0.0f;
        float a = 0.0f;
        float r = 0.0f;
        if (mc.f_91074_ != null && primeira && MaoEstado.inspecao(mc.f_91074_, AGORA, DESCANSO)) {
            Vector3f n = MaoFisica.AGORA.pos;
            Vector3f d = MaoFisica.DESCANSO.pos;
            g = MaoFisica.direcao(n) - MaoFisica.direcao(d);
            a = MaoFisica.altura(n) - MaoFisica.altura(d);
            MaoFisica.AGORA.rot.mul((Quaternionfc)REL.set((Quaternionfc)MaoFisica.DESCANSO.rot).conjugate(), REL);
            r = (float)Math.toDegrees(2.0 * Math.atan2(MaoFisica.REL.z, MaoFisica.REL.w));
            if (r > 180.0f) {
                r -= 360.0f;
            } else if (r < -180.0f) {
                r += 360.0f;
            }
        }
        float cg = CAM_G.passo(dt, Mth.m_14036_((float)(g * 0.3f), (float)-3.0f, (float)3.0f));
        float ca = CAM_A.passo(dt, Mth.m_14036_((float)(-a * 0.3f), (float)-3.0f, (float)3.0f));
        float cr = CAM_R.passo(dt, Mth.m_14036_((float)(-r * 0.04f), (float)-1.5f, (float)1.5f));
        if (!primeira || !((Boolean)mc.f_91066_.m_231830_().m_231551_()).booleanValue()) {
            return;
        }
        e.setYaw(e.getYaw() + cg);
        e.setPitch(e.getPitch() + ca);
        e.setRoll(e.getRoll() + cr);
    }

    private static float direcao(Vector3f p) {
        return (float)Math.toDegrees(Math.atan2(p.x, -p.z));
    }

    private static float altura(Vector3f p) {
        return (float)Math.toDegrees(Math.atan2(p.y, Math.sqrt(p.x * p.x + p.z * p.z)));
    }

    static {
        AGORA = new AnimacaoMao.Pose();
        DESCANSO = new AnimacaoMao.Pose();
        REL = new Quaternionf();
    }
}

