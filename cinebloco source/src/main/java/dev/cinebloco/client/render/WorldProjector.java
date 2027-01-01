/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.mojang.blaze3d.platform.Window
 *  javax.annotation.Nullable
 *  net.minecraft.client.Minecraft
 *  net.minecraft.world.phys.Vec3
 *  org.joml.Matrix4f
 *  org.joml.Matrix4fc
 *  org.joml.Vector4f
 */
package dev.cinebloco.client.render;

import com.mojang.blaze3d.platform.Window;
import javax.annotation.Nullable;
import net.minecraft.client.Minecraft;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;
import org.joml.Matrix4fc;
import org.joml.Vector4f;

public final class WorldProjector {
    private static final Matrix4f VIEW_PROJ = new Matrix4f();
    private static final Matrix4f INVERSE = new Matrix4f();
    private static Vec3 camera = Vec3.f_82478_;
    private static boolean ready;

    private WorldProjector() {
    }

    public static void capture(Matrix4f projection, Matrix4f view, Vec3 cameraPos) {
        VIEW_PROJ.set((Matrix4fc)projection).mul((Matrix4fc)view);
        VIEW_PROJ.invert(INVERSE);
        camera = cameraPos;
        ready = Float.isFinite(INVERSE.m00()) && Float.isFinite(INVERSE.m33());
    }

    public static void reset() {
        ready = false;
    }

    public static boolean ready() {
        return ready;
    }

    private static double guiWidth() {
        Window w = Minecraft.m_91087_().m_91268_();
        return (double)w.m_85441_() / w.m_85449_();
    }

    private static double guiHeight() {
        Window w = Minecraft.m_91087_().m_91268_();
        return (double)w.m_85442_() / w.m_85449_();
    }

    @Nullable
    public static float[] toGui(Vec3 p) {
        if (!ready) {
            return null;
        }
        Vector4f v = new Vector4f((float)(p.f_82479_ - WorldProjector.camera.f_82479_), (float)(p.f_82480_ - WorldProjector.camera.f_82480_), (float)(p.f_82481_ - WorldProjector.camera.f_82481_), 1.0f);
        VIEW_PROJ.transform(v);
        if (v.w <= 0.05f) {
            return null;
        }
        double nx = v.x / v.w;
        double ny = v.y / v.w;
        return new float[]{(float)((nx + 1.0) * 0.5 * WorldProjector.guiWidth()), (float)((1.0 - ny) * 0.5 * WorldProjector.guiHeight())};
    }

    @Nullable
    public static Vec3[] ray(double gx, double gy) {
        if (!ready) {
            return null;
        }
        float nx = (float)(gx / WorldProjector.guiWidth() * 2.0 - 1.0);
        float ny = (float)(1.0 - gy / WorldProjector.guiHeight() * 2.0);
        Vector4f near = INVERSE.transform(new Vector4f(nx, ny, -1.0f, 1.0f));
        Vector4f far = INVERSE.transform(new Vector4f(nx, ny, 1.0f, 1.0f));
        if (Math.abs(near.w) < 1.0E-9f || Math.abs(far.w) < 1.0E-9f) {
            return null;
        }
        Vec3 b = new Vec3((double)(far.x / far.w), (double)(far.y / far.w), (double)(far.z / far.w));
        Vec3 a = new Vec3((double)(near.x / near.w), (double)(near.y / near.w), (double)(near.z / near.w));
        Vec3 dir = b.m_82546_(a);
        if (!(dir.m_82556_() > 1.0E-12)) {
            return null;
        }
        return new Vec3[]{camera.m_82549_(a), dir.m_82541_()};
    }
}

