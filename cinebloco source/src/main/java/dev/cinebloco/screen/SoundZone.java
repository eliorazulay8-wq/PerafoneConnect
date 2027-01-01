/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.nbt.CompoundTag
 *  net.minecraft.network.FriendlyByteBuf
 *  net.minecraft.util.Mth
 */
package dev.cinebloco.screen;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.util.Mth;

public final class SoundZone {
    public static final float MIN_SIZE = 1.0f;
    public static final float MAX_FEATHER = 16.0f;
    public boolean custom;
    public Shape shape = Shape.ESFERA;
    public float cx;
    public float cy;
    public float cz;
    public float sx = 16.0f;
    public float sy = 8.0f;
    public float sz = 16.0f;
    public float hardness = 0.75f;
    public float yaw;
    public float pitch;
    public float roll;
    private transient float mYaw = Float.NaN;
    private transient float mPitch;
    private transient float mRoll;
    private transient double[] mat;

    public SoundZone copy() {
        SoundZone z = new SoundZone();
        z.custom = this.custom;
        z.shape = this.shape;
        z.cx = this.cx;
        z.cy = this.cy;
        z.cz = this.cz;
        z.sx = this.sx;
        z.sy = this.sy;
        z.sz = this.sz;
        z.hardness = this.hardness;
        z.yaw = this.yaw;
        z.pitch = this.pitch;
        z.roll = this.roll;
        return z;
    }

    public boolean sameAs(SoundZone o) {
        return o != null && this.custom == o.custom && this.shape == o.shape && this.cx == o.cx && this.cy == o.cy && this.cz == o.cz && this.sx == o.sx && this.sy == o.sy && this.sz == o.sz && this.hardness == o.hardness && this.yaw == o.yaw && this.pitch == o.pitch && this.roll == o.roll;
    }

    public boolean rotated() {
        return this.yaw != 0.0f || this.pitch != 0.0f || this.roll != 0.0f;
    }

    public double[] rotation() {
        if (this.mat == null || this.mYaw != this.yaw || this.mPitch != this.pitch || this.mRoll != this.roll) {
            double y = Math.toRadians(this.yaw);
            double p = Math.toRadians(this.pitch);
            double r = Math.toRadians(this.roll);
            double cyw = Math.cos(y);
            double syw = Math.sin(y);
            double cp = Math.cos(p);
            double sp = Math.sin(p);
            double cr = Math.cos(r);
            double sr = Math.sin(r);
            this.mat = new double[]{cyw * cr + syw * sp * sr, -cyw * sr + syw * sp * cr, syw * cp, cp * sr, cp * cr, -sp, -syw * cr + cyw * sp * sr, syw * sr + cyw * sp * cr, cyw * cp};
            this.mYaw = this.yaw;
            this.mPitch = this.pitch;
            this.mRoll = this.roll;
        }
        return this.mat;
    }

    public double[] toLocal(double dx, double dy, double dz) {
        if (!this.rotated()) {
            return new double[]{dx, dy, dz};
        }
        double[] m = this.rotation();
        return new double[]{m[0] * dx + m[3] * dy + m[6] * dz, m[1] * dx + m[4] * dy + m[7] * dz, m[2] * dx + m[5] * dy + m[8] * dz};
    }

    public double[] toWorld(double lx, double ly, double lz) {
        if (!this.rotated()) {
            return new double[]{lx, ly, lz};
        }
        double[] m = this.rotation();
        return new double[]{m[0] * lx + m[1] * ly + m[2] * lz, m[3] * lx + m[4] * ly + m[5] * lz, m[6] * lx + m[7] * ly + m[8] * lz};
    }

    public double[] axis(int a) {
        if (!this.rotated()) {
            return new double[]{a == 0 ? 1.0 : 0.0, a == 1 ? 1.0 : 0.0, a == 2 ? 1.0 : 0.0};
        }
        double[] m = this.rotation();
        return new double[]{m[a], m[3 + a], m[6 + a]};
    }

    public double halfHeight() {
        double hx = (double)this.sx / 2.0;
        double hy = (double)this.sy / 2.0;
        double hz = (double)this.sz / 2.0;
        if (!this.rotated()) {
            return hy;
        }
        double[] m = this.rotation();
        return switch (this.shape) {
            default -> throw new IncompatibleClassChangeError();
            case Shape.CAIXA -> Math.abs(m[3]) * hx + Math.abs(m[4]) * hy + Math.abs(m[5]) * hz;
            case Shape.ESFERA -> Math.sqrt(SoundZone.sq(m[3] * hx) + SoundZone.sq(m[4] * hy) + SoundZone.sq(m[5] * hz));
            case Shape.CILINDRO -> Math.sqrt(SoundZone.sq(m[3] * hx) + SoundZone.sq(m[5] * hz)) + Math.abs(m[4]) * hy;
        };
    }

    private static double sq(double v) {
        return v * v;
    }

    public float featherBlocks() {
        return (1.0f - this.hardness) * 16.0f;
    }

    public double normalized(double dx, double dy, double dz) {
        if (this.rotated()) {
            double[] l = this.toLocal(dx, dy, dz);
            return this.normalizedLocal(l[0], l[1], l[2]);
        }
        return this.normalizedLocal(dx, dy, dz);
    }

    public double normalizedLocal(double dx, double dy, double dz) {
        double hx = Math.max(0.001, (double)this.sx / 2.0);
        double hy = Math.max(0.001, (double)this.sy / 2.0);
        double hz = Math.max(0.001, (double)this.sz / 2.0);
        double ax = dx / hx;
        double ay = dy / hy;
        double az = dz / hz;
        return switch (this.shape) {
            default -> throw new IncompatibleClassChangeError();
            case Shape.CAIXA -> Math.max(Math.abs(ax), Math.max(Math.abs(ay), Math.abs(az)));
            case Shape.ESFERA -> Math.sqrt(ax * ax + ay * ay + az * az);
            case Shape.CILINDRO -> Math.max(Math.sqrt(ax * ax + az * az), Math.abs(ay));
        };
    }

    public double distanceOutside(double dx, double dy, double dz) {
        double t = this.normalized(dx, dy, dz);
        if (t <= 1.0) {
            return 0.0;
        }
        double len = Math.sqrt(dx * dx + dy * dy + dz * dz);
        return len * (1.0 - 1.0 / t);
    }

    public float factor(double dx, double dy, double dz) {
        if (this.rotated()) {
            double[] l = this.toLocal(dx, dy, dz);
            return this.factorLocal(l[0], l[1], l[2]);
        }
        return this.factorLocal(dx, dy, dz);
    }

    public float factorLocal(double dx, double dy, double dz) {
        double out;
        double t = this.normalizedLocal(dx, dy, dz);
        double d = out = t <= 1.0 ? 0.0 : Math.sqrt(dx * dx + dy * dy + dz * dz) * (1.0 - 1.0 / t);
        if (out <= 0.0) {
            return 1.0f;
        }
        float f = this.featherBlocks();
        if (f <= 0.01f || out >= (double)f) {
            return 0.0f;
        }
        return (float)(1.0 - out / (double)f);
    }

    public double reach() {
        double hx = (double)this.sx / 2.0;
        double hy = (double)this.sy / 2.0;
        double hz = (double)this.sz / 2.0;
        double r = switch (this.shape) {
            default -> throw new IncompatibleClassChangeError();
            case Shape.CAIXA -> Math.sqrt(hx * hx + hy * hy + hz * hz);
            case Shape.ESFERA -> Math.max(Math.max(hx, hy), hz);
            case Shape.CILINDRO -> Math.sqrt(Math.max(hx, hz) * Math.max(hx, hz) + hy * hy);
        };
        return r + (double)this.featherBlocks();
    }

    public SoundZone sanitize(int maxRange) {
        float lim = Math.max(2, maxRange);
        if (this.shape == null) {
            this.shape = Shape.ESFERA;
        }
        this.yaw = Float.isFinite(this.yaw) ? Mth.m_14177_((float)this.yaw) : 0.0f;
        this.pitch = SoundZone.clamp(this.pitch, -90.0f, 90.0f, 0.0f);
        this.roll = SoundZone.clamp(this.roll, -90.0f, 90.0f, 0.0f);
        this.cx = SoundZone.clamp(this.cx, -lim, lim, 0.0f);
        this.cy = SoundZone.clamp(this.cy, -lim, lim, 0.0f);
        this.cz = SoundZone.clamp(this.cz, -lim, lim, 0.0f);
        this.sx = SoundZone.clamp(this.sx, 1.0f, lim * 2.0f, 16.0f);
        this.sy = SoundZone.clamp(this.sy, 1.0f, lim * 2.0f, 8.0f);
        this.sz = SoundZone.clamp(this.sz, 1.0f, lim * 2.0f, 16.0f);
        this.hardness = SoundZone.clamp(this.hardness, 0.0f, 1.0f, 0.75f);
        return this;
    }

    private static float clamp(float v, float min, float max, float fallback) {
        if (!Float.isFinite(v)) {
            return fallback;
        }
        return Mth.m_14036_((float)v, (float)min, (float)max);
    }

    public CompoundTag save(CompoundTag t) {
        t.m_128379_("ativa", this.custom);
        t.m_128344_("forma", (byte)this.shape.ordinal());
        t.m_128350_("cx", this.cx);
        t.m_128350_("cy", this.cy);
        t.m_128350_("cz", this.cz);
        t.m_128350_("sx", this.sx);
        t.m_128350_("sy", this.sy);
        t.m_128350_("sz", this.sz);
        t.m_128350_("dureza", this.hardness);
        t.m_128350_("giro", this.yaw);
        t.m_128350_("inclX", this.pitch);
        t.m_128350_("inclZ", this.roll);
        return t;
    }

    public static SoundZone load(CompoundTag t) {
        SoundZone z = new SoundZone();
        z.custom = t.m_128471_("ativa");
        z.shape = Shape.byIndex(t.m_128445_("forma"));
        z.cx = t.m_128457_("cx");
        z.cy = t.m_128457_("cy");
        z.cz = t.m_128457_("cz");
        z.sx = t.m_128441_("sx") ? t.m_128457_("sx") : z.sx;
        z.sy = t.m_128441_("sy") ? t.m_128457_("sy") : z.sy;
        z.sz = t.m_128441_("sz") ? t.m_128457_("sz") : z.sz;
        z.hardness = t.m_128441_("dureza") ? t.m_128457_("dureza") : z.hardness;
        z.yaw = t.m_128457_("giro");
        z.pitch = t.m_128457_("inclX");
        z.roll = t.m_128457_("inclZ");
        return z;
    }

    public void write(FriendlyByteBuf b) {
        b.writeBoolean(this.custom);
        b.writeByte(this.shape.ordinal());
        b.writeFloat(this.cx);
        b.writeFloat(this.cy);
        b.writeFloat(this.cz);
        b.writeFloat(this.sx);
        b.writeFloat(this.sy);
        b.writeFloat(this.sz);
        b.writeFloat(this.hardness);
        b.writeFloat(this.yaw);
        b.writeFloat(this.pitch);
        b.writeFloat(this.roll);
    }

    public static SoundZone read(FriendlyByteBuf b) {
        SoundZone z = new SoundZone();
        z.custom = b.readBoolean();
        z.shape = Shape.byIndex(b.readByte());
        z.cx = b.readFloat();
        z.cy = b.readFloat();
        z.cz = b.readFloat();
        z.sx = b.readFloat();
        z.sy = b.readFloat();
        z.sz = b.readFloat();
        z.hardness = b.readFloat();
        z.yaw = b.readFloat();
        z.pitch = b.readFloat();
        z.roll = b.readFloat();
        return z;
    }

    public static enum Shape {
        ESFERA,
        CAIXA,
        CILINDRO;


        public static Shape byIndex(int i) {
            Shape[] v = Shape.values();
            return i >= 0 && i < v.length ? v[i] : ESFERA;
        }
    }
}

