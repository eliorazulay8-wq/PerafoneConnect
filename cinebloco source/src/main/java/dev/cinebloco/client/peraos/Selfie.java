/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  javax.annotation.Nullable
 *  net.minecraft.Util
 *  net.minecraft.client.Camera
 *  net.minecraft.client.CameraType
 *  net.minecraft.client.Minecraft
 *  net.minecraft.network.chat.Component
 *  net.minecraft.util.Mth
 *  net.minecraft.world.entity.Entity
 *  net.minecraft.world.entity.LivingEntity
 *  net.minecraft.world.level.ClipContext
 *  net.minecraft.world.level.ClipContext$Block
 *  net.minecraft.world.level.ClipContext$Fluid
 *  net.minecraft.world.phys.BlockHitResult
 *  net.minecraft.world.phys.HitResult$Type
 *  net.minecraft.world.phys.Vec3
 *  net.minecraftforge.api.distmarker.Dist
 *  net.minecraftforge.client.event.ClientPlayerNetworkEvent$LoggingOut
 *  net.minecraftforge.client.event.ViewportEvent$ComputeCameraAngles
 *  net.minecraftforge.client.event.ViewportEvent$ComputeFov
 *  net.minecraftforge.event.TickEvent$ClientTickEvent
 *  net.minecraftforge.event.TickEvent$Phase
 *  net.minecraftforge.eventbus.api.EventPriority
 *  net.minecraftforge.eventbus.api.SubscribeEvent
 *  net.minecraftforge.fml.common.Mod$EventBusSubscriber
 *  net.minecraftforge.fml.common.Mod$EventBusSubscriber$Bus
 *  net.minecraftforge.fml.util.ObfuscationReflectionHelper
 */
package dev.cinebloco.client.peraos;

import dev.cinebloco.CineBloco;
import java.lang.reflect.Method;
import java.util.Locale;
import javax.annotation.Nullable;
import net.minecraft.Util;
import net.minecraft.client.Camera;
import net.minecraft.client.CameraType;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.ClientPlayerNetworkEvent;
import net.minecraftforge.client.event.ViewportEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.util.ObfuscationReflectionHelper;

@Mod.EventBusSubscriber(modid="cinebloco", value={Dist.CLIENT}, bus=Mod.EventBusSubscriber.Bus.FORGE)
public final class Selfie {
    private static final float TROCA = 0.36f;
    private static boolean pedida;
    private static long pedidaEm;
    private static long acabouEm;
    private static long nanos;
    private static float s;
    private static final float DIST = 1.3f;
    private static final float ALCANCE = 0.6f;
    private static float perto;
    private static float fovAtual;
    private static float fovAlvo;
    private static float aspecto;
    public static Pose pose;
    @Nullable
    private static CameraType antes;
    @Nullable
    private static Method setPosition;

    private Selfie() {
    }

    public static void pedir(float zoom, float aspecto) {
        pedida = true;
        pedidaEm = Util.m_137550_();
        float l = (float)(Math.log(Math.max(0.25f, zoom)) / Math.log(2.0));
        fovAlvo = Mth.m_14036_((float)(l < 0.0f ? 70.0f - 25.0f * l : 70.0f - 30.0f * l), (float)30.0f, (float)100.0f);
        Selfie.aspecto = aspecto;
    }

    public static void parar() {
        pedida = false;
        if (s > 0.0f) {
            s = 0.0f;
            if (antes != null) {
                Selfie.restaurar();
            }
        }
    }

    public static boolean visivel() {
        return s > 0.001f;
    }

    public static boolean deFrente() {
        return s >= 0.5f;
    }

    public static boolean recente() {
        return Selfie.visivel() || Util.m_137550_() - acabouEm < 900L;
    }

    public static float giro() {
        return s;
    }

    public static float escuro() {
        if (s <= 0.0f || s >= 1.0f) {
            return 0.0f;
        }
        float x = Mth.m_14036_((float)((1.0f - Math.abs(2.0f * s - 1.0f)) * 1.7f), (float)0.0f, (float)1.0f);
        return x * x * (3.0f - 2.0f * x);
    }

    public static float[] miraDoBraco(float pitchGraus) {
        float ph = pitchGraus * 0.5f * ((float)Math.PI / 180);
        float d = 1.3f * perto;
        float frente = Math.max(0.3f, d * Mth.m_14089_((float)ph));
        float alto = 0.36f - d * Mth.m_14031_((float)ph);
        float prof = Math.max(0.15f, frente - 0.6f);
        float meia = prof * (float)Math.tan(fovAtual * 0.5f * ((float)Math.PI / 180)) * aspecto;
        float fora = (float)Math.asin(Mth.m_14036_((float)((meia + 0.21f - 0.375f) / 0.6f), (float)0.0f, (float)0.8f));
        return new float[]{-(1.5707964f + (float)Math.atan2(alto, frente)), fora};
    }

    @SubscribeEvent
    public static void lente(ViewportEvent.ComputeFov e) {
        if (Selfie.deFrente() && e.usedConfiguredFov()) {
            e.setFOV((double)fovAtual);
        }
    }

    @SubscribeEvent
    public static void tick(TickEvent.ClientTickEvent e) {
        if (e.phase != TickEvent.Phase.END) {
            return;
        }
        if (pedida && Util.m_137550_() - pedidaEm > 250L) {
            pedida = false;
        }
    }

    @SubscribeEvent
    public static void saiu(ClientPlayerNetworkEvent.LoggingOut e) {
        Selfie.parar();
    }

    private static void restaurar() {
        Minecraft mc = Minecraft.m_91087_();
        if (antes != null) {
            mc.f_91066_.m_92157_(antes);
        }
        antes = null;
        acabouEm = Util.m_137550_();
    }

    @SubscribeEvent(priority=EventPriority.LOWEST)
    public static void camera(ViewportEvent.ComputeCameraAngles e) {
        long agora = Util.m_137569_();
        float dt = nanos == 0L ? 0.0f : Math.min(0.1f, (float)(agora - nanos) / 1.0E9f);
        nanos = agora;
        Minecraft mc = Minecraft.m_91087_();
        float alvo = pedida ? 1.0f : 0.0f;
        s += Math.signum(alvo - s) * Math.min(Math.abs(alvo - s), dt / 0.36f);
        fovAtual += (fovAlvo - fovAtual) * (1.0f - (float)Math.exp(-dt * 10.0f));
        Camera cam = e.getCamera();
        Entity ent = cam.m_90592_();
        if (s < 0.5f) {
            if (antes != null) {
                if (ent != null && mc.f_91066_.m_92176_() == CameraType.THIRD_PERSON_FRONT) {
                    float pt = (float)e.getPartialTick();
                    e.setYaw(ent.m_5675_(pt));
                    e.setPitch(ent.m_5686_(pt));
                    e.setRoll(0.0f);
                    Selfie.posicionar(cam, ent.m_20299_(pt));
                }
                Selfie.restaurar();
            }
            return;
        }
        if (antes == null) {
            antes = mc.f_91066_.m_92176_();
        }
        if (mc.f_91066_.m_92176_() != CameraType.THIRD_PERSON_FRONT) {
            mc.f_91066_.m_92157_(CameraType.THIRD_PERSON_FRONT);
        }
        if (ent == null) {
            return;
        }
        float pt = (float)e.getPartialTick();
        if (ent instanceof LivingEntity) {
            LivingEntity le = (LivingEntity)ent;
            le.f_20883_ = le.f_20885_;
            le.f_20884_ = le.f_20886_;
        }
        Vec3 olho = ent.m_20299_(pt);
        float yaw = ent.m_5675_(pt);
        float pitch = ent.m_5686_(pt);
        float x = Mth.m_14036_((float)((s - 0.5f) * 2.0f), (float)0.0f, (float)1.0f);
        perto = 0.84f + 0.16f * (1.0f - (1.0f - x) * (1.0f - x));
        Vec3 dir = Vec3.m_82498_((float)(pitch * 0.5f), (float)yaw);
        Vec3 pos = olho.m_82549_(dir.m_82490_((double)(1.3f * perto))).m_82520_(0.0, 0.12, 0.0);
        BlockHitResult hit = ent.m_9236_().m_45547_(new ClipContext(olho, pos, ClipContext.Block.VISUAL, ClipContext.Fluid.NONE, ent));
        if (hit.m_6662_() != HitResult.Type.MISS) {
            pos = hit.m_82450_().m_82549_(pos.m_82546_(olho).m_82541_().m_82490_(-0.15));
        }
        Vec3 paraRosto = olho.m_82546_(pos);
        e.setYaw((float)(Mth.m_14136_((double)paraRosto.f_82481_, (double)paraRosto.f_82479_) * 57.2957763671875) - 90.0f);
        e.setPitch((float)(-Mth.m_14136_((double)paraRosto.f_82480_, (double)Math.sqrt(paraRosto.f_82479_ * paraRosto.f_82479_ + paraRosto.f_82481_ * paraRosto.f_82481_)) * 57.2957763671875));
        e.setRoll(0.0f);
        Selfie.posicionar(cam, pos);
    }

    private static void posicionar(Camera cam, Vec3 pos) {
        try {
            if (setPosition == null) {
                setPosition = ObfuscationReflectionHelper.findMethod(Camera.class, (String)"m_90581_", (Class[])new Class[]{Vec3.class});
            }
            setPosition.invoke((Object)cam, pos);
        }
        catch (Exception ex) {
            CineBloco.LOG.warn("[CineBloco] a c\u00e2mera da selfie n\u00e3o deu para posicionar: {}", (Object)ex.toString());
            pedida = false;
        }
    }

    static {
        pedidaEm = -4611686018427387904L;
        acabouEm = -4611686018427387904L;
        perto = 1.0f;
        fovAtual = 70.0f;
        fovAlvo = 70.0f;
        aspecto = 0.46875f;
        pose = Pose.NORMAL;
    }

    public static enum Pose {
        NORMAL,
        TCHAU,
        PAZ,
        JOINHA,
        PENSANDO,
        DAB;


        public String nome() {
            return Component.m_237115_((String)("cinebloco.peraos.ca.pose." + this.name().toLowerCase(Locale.ROOT))).getString();
        }
    }
}

