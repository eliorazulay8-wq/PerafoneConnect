/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  javax.annotation.Nullable
 *  net.minecraft.core.BlockPos
 *  net.minecraft.core.Direction
 *  net.minecraft.core.Vec3i
 *  net.minecraft.world.phys.AABB
 *  net.minecraft.world.phys.Vec3
 */
package dev.cinebloco.screen;

import dev.cinebloco.screen.ScreenSettings;
import dev.cinebloco.screen.ScreenType;
import dev.cinebloco.screen.TvTamanho;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Vec3i;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

public final class ScreenGeometry {
    private ScreenGeometry() {
    }

    @Nullable
    public static ScreenType.Rect rect(ScreenType type, ScreenSettings s) {
        return switch (type.kind) {
            default -> throw new IncompatibleClassChangeError();
            case ScreenType.Kind.FIXED -> {
                if (type == ScreenType.TV) {
                    yield TvTamanho.rect(type.fixedRect, s.width);
                }
                yield type.fixedRect;
            }
            case ScreenType.Kind.RESIZABLE -> ScreenGeometry.centered(s, s.showFrame ? 15.25f : 16.0f);
            case ScreenType.Kind.PROJECTOR -> ScreenGeometry.centered(s, 2.0f - s.projectionDistance * 16.0f);
            case ScreenType.Kind.AUDIO -> null;
        };
    }

    @Nullable
    public static ScreenType.Rect drawRect(ScreenType type, ScreenSettings s) {
        return type == ScreenType.TV ? type.fixedRect : ScreenGeometry.rect(type, s);
    }

    public static float escala(ScreenType type, ScreenSettings s) {
        return type == ScreenType.TV ? s.width : 1.0f;
    }

    private static ScreenType.Rect centered(ScreenSettings s, float z) {
        float w = s.width * 16.0f;
        float h = s.height * 16.0f;
        float cx = 8.0f + s.offsetX * 16.0f;
        float cy = 8.0f + s.offsetY * 16.0f;
        return new ScreenType.Rect(cx - w / 2.0f, cy - h / 2.0f, cx + w / 2.0f, cy + h / 2.0f, z);
    }

    public static double[] tilt(ScreenType type, double px, double py, double pz) {
        if (type.tilt == 0.0f) {
            return new double[]{px, py, pz};
        }
        double a = Math.toRadians(type.tilt);
        double c = Math.cos(a);
        double s = Math.sin(a);
        double y = py - (double)type.tiltY;
        double z = pz - (double)type.tiltZ;
        return new double[]{px, (double)type.tiltY + y * c - z * s, (double)type.tiltZ + y * s + z * c};
    }

    public static Vec3 screenToWorld(BlockPos pos, Direction facing, ScreenType type, double px, double py, double pz) {
        double[] t = ScreenGeometry.tilt(type, px, py, pz);
        return ScreenGeometry.toWorld(pos, facing, t[0], t[1], t[2]);
    }

    public static Vec3 toWorld(BlockPos pos, Direction facing, double px, double py, double pz) {
        double ry;
        double rx;
        double x = px / 16.0 - 0.5;
        double y = py / 16.0 - 0.5;
        double z = pz / 16.0 - 0.5;
        return new Vec3((double)pos.m_123341_() + 0.5 + rx, (double)pos.m_123342_() + 0.5 + ry, (double)pos.m_123343_() + 0.5 + (switch (facing) {
            case Direction.SOUTH -> {
                rx = -x;
                ry = y;
                yield -z;
            }
            case Direction.EAST -> {
                rx = -z;
                ry = y;
                yield x;
            }
            case Direction.WEST -> {
                rx = z;
                ry = y;
                yield -x;
            }
            case Direction.UP -> {
                rx = x;
                ry = -z;
                yield y;
            }
            case Direction.DOWN -> {
                rx = x;
                ry = z;
                yield -y;
            }
            default -> {
                rx = x;
                ry = y;
                yield z;
            }
        }));
    }

    public static Vec3 center(BlockPos pos, Direction facing, ScreenType type, ScreenSettings s) {
        ScreenType.Rect r = ScreenGeometry.rect(type, s);
        if (r == null) {
            return Vec3.m_82512_((Vec3i)pos);
        }
        return ScreenGeometry.screenToWorld(pos, facing, type, (double)(r.x0() + r.x1()) / 2.0, (double)(r.y0() + r.y1()) / 2.0, r.z());
    }

    public static AABB bounds(BlockPos pos, Direction facing, ScreenType type, ScreenSettings s) {
        double[][] corners;
        AABB box = new AABB(pos);
        ScreenType.Rect r = ScreenGeometry.rect(type, s);
        if (r == null) {
            return box;
        }
        double cx = (double)(r.x0() + r.x1()) / 2.0;
        double cy = (double)(r.y0() + r.y1()) / 2.0;
        double rad = Math.hypot(r.width(), r.height()) / 2.0;
        for (double[] c : corners = new double[][]{{cx - rad, cy - rad}, {cx + rad, cy - rad}, {cx - rad, cy + rad}, {cx + rad, cy + rad}}) {
            Vec3 w = ScreenGeometry.screenToWorld(pos, facing, type, c[0], c[1], r.z());
            box = box.m_82367_(new AABB(w, w));
        }
        return box.m_82400_(0.1);
    }

    public static double distance(AABB box, Vec3 p) {
        double dx = Math.max(Math.max(box.f_82288_ - p.f_82479_, 0.0), p.f_82479_ - box.f_82291_);
        double dy = Math.max(Math.max(box.f_82289_ - p.f_82480_, 0.0), p.f_82480_ - box.f_82292_);
        double dz = Math.max(Math.max(box.f_82290_ - p.f_82481_, 0.0), p.f_82481_ - box.f_82293_);
        return Math.sqrt(dx * dx + dy * dy + dz * dz);
    }
}

