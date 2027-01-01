/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  javax.annotation.Nullable
 *  net.minecraft.client.CameraType
 *  net.minecraft.client.Minecraft
 *  net.minecraft.nbt.CompoundTag
 *  net.minecraft.network.protocol.Packet
 *  net.minecraft.network.protocol.game.ClientGamePacketListener
 *  net.minecraft.network.protocol.game.ClientboundAddEntityPacket
 *  net.minecraft.util.Mth
 *  net.minecraft.world.entity.Entity
 *  net.minecraft.world.entity.EntityDimensions
 *  net.minecraft.world.entity.EntityType
 *  net.minecraft.world.entity.Pose
 *  net.minecraft.world.level.Level
 *  net.minecraft.world.phys.Vec3
 */
package dev.cinebloco.client.gui.player;

import javax.annotation.Nullable;
import net.minecraft.client.CameraType;
import net.minecraft.client.Minecraft;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundAddEntityPacket;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

final class ZoneCamera {
    static final double MAX_DISTANCE = 64.0;
    @Nullable
    private static Body body;
    private static CameraType savedCamera;
    private static boolean savedHideGui;
    private static double x;
    private static double y;
    private static double z;
    private static float yaw;
    private static float pitch;
    private static boolean flying;
    private static long flyStart;
    private static long flyMs;
    private static double ax;
    private static double ay;
    private static double az;
    private static double bx;
    private static double by;
    private static double bz;
    private static float ayaw;
    private static float apitch;
    private static float byaw;
    private static float bpitch;
    @Nullable
    private static Runnable afterFly;
    static boolean fwd;
    static boolean back;
    static boolean left;
    static boolean right;
    static boolean up;
    static boolean down;
    static boolean fast;
    static double speed;
    private static double vx;
    private static double vy;
    private static double vz;
    private static long lastFrame;
    private static boolean userMoved;

    private ZoneCamera() {
    }

    static boolean active() {
        return body != null;
    }

    static Vec3 eye() {
        return new Vec3(x, y, z);
    }

    static float yaw() {
        return yaw;
    }

    static float pitch() {
        return pitch;
    }

    static boolean flying() {
        return flying;
    }

    static boolean consumeUserMoved() {
        boolean m = userMoved;
        userMoved = false;
        return m;
    }

    static void start(Vec3 to, float toYaw, float toPitch) {
        Minecraft mc = Minecraft.m_91087_();
        if (mc.f_91074_ == null || mc.f_91073_ == null) {
            return;
        }
        if (body == null) {
            Vec3 e = mc.f_91074_.m_146892_();
            x = e.f_82479_;
            y = e.f_82480_;
            z = e.f_82481_;
            yaw = mc.f_91074_.m_146908_();
            pitch = mc.f_91074_.m_146909_();
            body = new Body((Level)mc.f_91073_);
            ZoneCamera.place();
            savedCamera = mc.f_91066_.m_92176_();
            savedHideGui = mc.f_91066_.f_92062_;
            mc.f_91066_.m_92157_(CameraType.FIRST_PERSON);
            mc.f_91066_.f_92062_ = true;
            mc.m_91118_((Entity)body);
        }
        ZoneCamera.flyTo(to, toYaw, toPitch, 650L, null);
        lastFrame = System.nanoTime();
    }

    static void stop(@Nullable Runnable then) {
        Minecraft mc = Minecraft.m_91087_();
        if (body == null) {
            if (then != null) {
                then.run();
            }
            return;
        }
        if (mc.f_91074_ == null) {
            ZoneCamera.release();
            if (then != null) {
                then.run();
            }
            return;
        }
        ZoneCamera.flyTo(mc.f_91074_.m_146892_(), mc.f_91074_.m_146908_(), mc.f_91074_.m_146909_(), 450L, () -> {
            ZoneCamera.release();
            if (then != null) {
                then.run();
            }
        });
    }

    static void release() {
        Minecraft mc = Minecraft.m_91087_();
        if (body == null) {
            return;
        }
        body = null;
        flying = false;
        afterFly = null;
        vz = 0.0;
        vy = 0.0;
        vx = 0.0;
        fast = false;
        down = false;
        up = false;
        right = false;
        left = false;
        back = false;
        fwd = false;
        if (mc.f_91074_ != null) {
            mc.m_91118_((Entity)mc.f_91074_);
        }
        mc.f_91066_.m_92157_(savedCamera);
        mc.f_91066_.f_92062_ = savedHideGui;
    }

    static void flyTo(Vec3 to, float toYaw, float toPitch, long ms, @Nullable Runnable after) {
        ax = x;
        ay = y;
        az = z;
        ayaw = yaw;
        apitch = pitch;
        bx = to.f_82479_;
        by = to.f_82480_;
        bz = to.f_82481_;
        byaw = ayaw + Mth.m_14177_((float)(toYaw - ayaw));
        bpitch = Mth.m_14036_((float)toPitch, (float)-89.9f, (float)89.9f);
        flyStart = System.nanoTime();
        flyMs = Math.max(1L, ms);
        afterFly = after;
        flying = true;
        vz = 0.0;
        vy = 0.0;
        vx = 0.0;
    }

    static void turn(double dYaw, double dPitch) {
        if (flying) {
            return;
        }
        yaw = (float)((double)yaw + dYaw);
        pitch = (float)Mth.m_14008_((double)((double)pitch + dPitch), (double)-89.9, (double)89.9);
        if (Math.abs(dYaw) + Math.abs(dPitch) > 0.05) {
            userMoved = true;
        }
        ZoneCamera.place();
    }

    static void frame() {
        Minecraft mc = Minecraft.m_91087_();
        if (body == null) {
            return;
        }
        if (mc.f_91074_ == null || mc.f_91073_ == null || mc.f_91074_.m_213877_() || body.m_9236_() != mc.f_91073_) {
            ZoneCamera.release();
            return;
        }
        long now = System.nanoTime();
        double dt = Mth.m_14008_((double)((double)(now - lastFrame) / 1.0E9), (double)0.0, (double)0.1);
        lastFrame = now;
        if (flying) {
            double t = Mth.m_14008_((double)((double)(now - flyStart) / 1000000.0 / (double)flyMs), (double)0.0, (double)1.0);
            double e = t < 0.5 ? 4.0 * t * t * t : 1.0 - Math.pow(-2.0 * t + 2.0, 3.0) / 2.0;
            x = ax + (bx - ax) * e;
            y = ay + (by - ay) * e;
            z = az + (bz - az) * e;
            yaw = (float)((double)ayaw + (double)(byaw - ayaw) * e);
            pitch = (float)((double)apitch + (double)(bpitch - apitch) * e);
            ZoneCamera.place();
            if (t >= 1.0) {
                flying = false;
                Runnable r = afterFly;
                afterFly = null;
                if (r != null) {
                    r.run();
                }
            }
            return;
        }
        double sp = speed * (double)(fast ? 3 : 1);
        double yr = Math.toRadians(yaw);
        double pr = Math.toRadians(pitch);
        double lx = -Math.sin(yr) * Math.cos(pr);
        double ly = -Math.sin(pr);
        double lz = Math.cos(yr) * Math.cos(pr);
        double rx = -Math.cos(yr);
        double rz = -Math.sin(yr);
        double f = (fwd ? 1 : 0) - (back ? 1 : 0);
        double s = (right ? 1 : 0) - (left ? 1 : 0);
        double u = (up ? 1 : 0) - (down ? 1 : 0);
        if (f != 0.0 || s != 0.0 || u != 0.0) {
            userMoved = true;
        }
        double tx = (lx * f + rx * s) * sp;
        double ty = (ly * f + u) * sp;
        double tz = (lz * f + rz * s) * sp;
        double k = Math.min(1.0, dt * 9.0);
        vx += (tx - vx) * k;
        vy += (ty - vy) * k;
        vz += (tz - vz) * k;
        if (Math.abs(vx) + Math.abs(vy) + Math.abs(vz) < 1.0E-4) {
            return;
        }
        x += vx * dt;
        y += vy * dt;
        z += vz * dt;
        Vec3 p = mc.f_91074_.m_146892_();
        double hx = x - p.f_82479_;
        double hz = z - p.f_82481_;
        double hd = Math.sqrt(hx * hx + hz * hz);
        if (hd > 64.0) {
            x = p.f_82479_ + hx / hd * 64.0;
            z = p.f_82481_ + hz / hd * 64.0;
        }
        y = Mth.m_14008_((double)y, (double)(mc.f_91073_.m_141937_() - 8), (double)(mc.f_91073_.m_151558_() + 48));
        ZoneCamera.place();
    }

    private static void place() {
        Body b = body;
        if (b == null) {
            return;
        }
        double by = y - (double)1.62f;
        b.m_6034_(x, by, z);
        b.f_19854_ = b.f_19790_ = x;
        b.f_19855_ = b.f_19791_ = by;
        b.f_19856_ = b.f_19792_ = z;
        b.m_146922_(yaw);
        b.m_146926_(pitch);
        b.f_19859_ = yaw;
        b.f_19860_ = pitch;
    }

    static float[] lookAt(Vec3 from, Vec3 to) {
        Vec3 d = to.m_82546_(from);
        double h = Math.sqrt(d.f_82479_ * d.f_82479_ + d.f_82481_ * d.f_82481_);
        float yw = (float)Math.toDegrees(Math.atan2(-d.f_82479_, d.f_82481_));
        float pt = (float)Math.toDegrees(Math.atan2(-d.f_82480_, Math.max(1.0E-6, h)));
        return new float[]{yw, pt};
    }

    static {
        savedCamera = CameraType.FIRST_PERSON;
        speed = 8.0;
    }

    static final class Body
    extends Entity {
        static final float EYE = 1.62f;

        Body(Level level) {
            super(EntityType.f_147036_, level);
            this.f_19794_ = true;
        }

        protected void m_8097_() {
        }

        protected void m_7378_(CompoundTag t) {
        }

        protected void m_7380_(CompoundTag t) {
        }

        public Packet<ClientGamePacketListener> m_5654_() {
            return new ClientboundAddEntityPacket((Entity)this);
        }

        protected float m_6380_(Pose pose, EntityDimensions dims) {
            return 1.62f;
        }
    }
}

