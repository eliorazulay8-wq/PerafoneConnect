/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.mojang.blaze3d.vertex.PoseStack
 *  com.mojang.blaze3d.vertex.VertexConsumer
 *  com.mojang.math.Axis
 *  javax.annotation.Nullable
 *  net.minecraft.client.Minecraft
 *  net.minecraft.client.renderer.MultiBufferSource
 *  net.minecraft.client.renderer.texture.OverlayTexture
 *  net.minecraft.core.BlockPos
 *  net.minecraft.core.Direction
 *  net.minecraft.core.Vec3i
 *  net.minecraft.world.item.ItemDisplayContext
 *  net.minecraft.world.item.ItemStack
 *  net.minecraft.world.level.BlockGetter
 *  net.minecraft.world.level.block.state.BlockState
 *  net.minecraft.world.level.block.state.properties.Property
 *  net.minecraft.world.phys.Vec3
 *  org.joml.Matrix3f
 *  org.joml.Matrix3fc
 *  org.joml.Matrix4f
 *  org.joml.Quaternionf
 *  org.joml.Vector3f
 *  org.joml.Vector3fc
 */
package dev.cinebloco.client.render;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import dev.cinebloco.block.ScreenBlock;
import dev.cinebloco.block.ScreenBlockEntity;
import dev.cinebloco.block.WallManager;
import dev.cinebloco.client.media.MediaManager;
import dev.cinebloco.client.render.CBRenderTypes;
import dev.cinebloco.client.render.ScreenRenderer;
import dev.cinebloco.screen.MediaProgram;
import dev.cinebloco.screen.ScreenGeometry;
import dev.cinebloco.screen.ScreenSettings;
import dev.cinebloco.screen.ScreenType;
import dev.cinebloco.screen.TvTamanho;
import dev.cinebloco.screen.WallInfo;
import javax.annotation.Nullable;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Vec3i;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix3f;
import org.joml.Matrix3fc;
import org.joml.Matrix4f;
import org.joml.Quaternionf;
import org.joml.Vector3f;
import org.joml.Vector3fc;

final class UsbPort {
    private static final Vector3f WEST = new Vector3f(-1.0f, 0.0f, 0.0f);
    private static final Vector3f DOWN = new Vector3f(0.0f, -1.0f, 0.0f);
    private static final Vector3f FRONT = new Vector3f(0.0f, 0.0f, -1.0f);
    private static final Vector3f UP = new Vector3f(0.0f, 1.0f, 0.0f);
    private static final Vector3f BACK = new Vector3f(0.0f, 0.0f, 1.0f);
    private static final Vector3f DOWN_LOGO = new Vector3f(0.0f, -1.0f, 0.0f);
    private static final float SCALE = 0.4f;
    private static final float PLUG_Z = 4.25f;
    private static final double MAX_DISTANCE = 40.0;

    private UsbPort() {
    }

    @Nullable
    private static Spot spot(ScreenBlockEntity be, ScreenType t) {
        if (t == ScreenType.QUADRO) {
            ScreenType.Rect r = ScreenGeometry.rect(t, MediaManager.runtime(be).settings());
            return r == null ? null : new Spot(r.x0() + 2.5f, r.y0(), 15.5f, DOWN, FRONT);
        }
        if (t == ScreenType.TV) {
            float k = ScreenGeometry.escala(t, MediaManager.runtime(be).settings());
            return new Spot(TvTamanho.x(0.0f, k), TvTamanho.y(2.25f, k), TvTamanho.z(7.875f, k), WEST, FRONT);
        }
        return switch (t) {
            case ScreenType.MONITOR, ScreenType.MONITOR_PRETO -> new Spot(0.75f, 3.75f, 6.875f, WEST, FRONT);
            case ScreenType.TELAO -> new Spot(-16.0f, 3.0f, 15.375f, WEST, FRONT);
            case ScreenType.PROJETOR -> {
                if (ScreenBlock.Projetor.pendurado(be.m_58900_())) {
                    yield new Spot(6.875f, 14.25f, 13.5f, BACK, DOWN_LOGO);
                }
                yield new Spot(9.125f, 1.75f, 13.5f, BACK, UP);
            }
            case ScreenType.CAIXA_SOM -> {
                if (UsbPort.deitada(be)) {
                    yield new Spot(1.0f, 2.0f, 13.0f, WEST, FRONT);
                }
                yield new Spot(3.5f, 2.0f, 13.0f, WEST, FRONT);
            }
            default -> null;
        };
    }

    static void render(ScreenBlockEntity be, PoseStack pose, MultiBufferSource buffers, int light, boolean emissive) {
        ScreenType type = be.type();
        Spot sp = UsbPort.spot(be, type);
        if (sp == null) {
            return;
        }
        WallInfo w = be.wall();
        if (w != null && !UsbPort.portTile(be, w)) {
            return;
        }
        if (type == ScreenType.QUADRO && !MediaManager.runtime((ScreenBlockEntity)be).lookSettings().showFrame) {
            return;
        }
        Minecraft mc = Minecraft.m_91087_();
        Vec3 cam = mc.f_91063_.m_109153_().m_90583_();
        if (Vec3.m_82512_((Vec3i)be.m_58899_()).m_82557_(cam) > 1600.0) {
            return;
        }
        ScreenBlockEntity ctl = be.controller();
        ItemStack stick = ctl != null && ctl.hasPendrive() ? ctl.tape() : ItemStack.f_41583_;
        pose.m_85836_();
        ScreenRenderer.orient(pose, be.facing());
        ScreenSettings own = MediaManager.runtime(be).settings();
        if (type == ScreenType.QUADRO && w == null && own.rotation != 0.0f) {
            ScreenType.Rect r = ScreenGeometry.rect(type, own);
            float cx = (r.x0() + r.x1()) / 32.0f;
            float cy = (r.y0() + r.y1()) / 32.0f;
            pose.m_252880_(cx, cy, 0.0f);
            pose.m_252781_(Axis.f_252403_.m_252977_(own.rotation));
            pose.m_252880_(-cx, -cy, 0.0f);
        }
        pose.m_252880_(sp.x() / 16.0f, sp.y() / 16.0f, sp.z() / 16.0f);
        Vector3f x = new Vector3f((Vector3fc)sp.logo()).cross((Vector3fc)sp.out());
        pose.m_252781_(new Quaternionf().setFromNormalized((Matrix3fc)new Matrix3f(x.x, x.y, x.z, sp.logo().x, sp.logo().y, sp.logo().z, sp.out().x, sp.out().y, sp.out().z)));
        float hw = 0.02875f;
        float hh = 0.0125f;
        Vector3f n = pose.m_85850_().m_252943_().transform(new Vector3f(0.0f, 0.0f, 1.0f));
        VertexConsumer vc = buffers.m_6299_(CBRenderTypes.screen(ScreenRenderer.WHITE, false, false));
        Matrix4f m = pose.m_85850_().m_252922_();
        UsbPort.quadZ(vc, m, n, -hw, -hh, hw, hh, 0.0025f, -16250613, light);
        if (!stick.m_41619_()) {
            pose.m_85836_();
            pose.m_85841_(0.4f, 0.4f, 0.4f);
            pose.m_252880_(0.0f, 0.0f, 0.234375f);
            mc.m_91291_().m_269128_(stick, ItemDisplayContext.NONE, light, OverlayTexture.f_118083_, pose, buffers, be.m_58904_(), (int)be.m_58899_().m_121878_());
            if (UsbPort.ledOn(ctl)) {
                UsbPort.led(pose, buffers, emissive);
            }
            pose.m_85849_();
        }
        pose.m_85849_();
    }

    private static boolean deitada(ScreenBlockEntity be) {
        BlockState s = be.m_58900_();
        return s.m_61138_((Property)ScreenBlock.Caixa.DEITADA) && (Boolean)s.m_61143_((Property)ScreenBlock.Caixa.DEITADA) != false;
    }

    private static boolean portTile(ScreenBlockEntity be, WallInfo w) {
        if (w.row() != w.rows() - 1 || be.m_58904_() == null) {
            return false;
        }
        Direction f = be.facing();
        BlockPos o = w.origin(be.m_58899_(), f);
        for (int c = w.col() + 1; c < w.cols(); ++c) {
            if (!WallManager.memberAt((BlockGetter)be.m_58904_(), w, o, f, c, w.row())) continue;
            return false;
        }
        return true;
    }

    private static boolean ledOn(ScreenBlockEntity ctl) {
        boolean reading;
        if (!ctl.isOn()) {
            return false;
        }
        MediaProgram p = ctl.tapeProgram();
        boolean bl = reading = !ctl.usbMenu() && p != null && p.hasMedia() && p.clock().playing();
        if (!reading) {
            return true;
        }
        long slot = System.currentTimeMillis() / 85L;
        return slot * -7046029254386353131L >>> 62 != 0L;
    }

    private static void led(PoseStack pose, MultiBufferSource buffers, boolean emissive) {
        float cx = 0.0390625f;
        float cz = -0.2265625f;
        float y = 0.0254375f;
        Vector3f n = pose.m_85850_().m_252943_().transform(new Vector3f(0.0f, 1.0f, 0.0f));
        Matrix4f m = pose.m_85850_().m_252922_();
        VertexConsumer vc = buffers.m_6299_(CBRenderTypes.screen(ScreenRenderer.WHITE, true, emissive));
        float g = 0.034375f;
        float c = 0.010625f;
        UsbPort.quadY(vc, m, n, cx - g, cz - g, cx + g, cz + g, y, 1433993160);
        UsbPort.quadY(vc, m, n, cx - c, cz - c, cx + c, cz + c, y + 0.001f, -4915232);
    }

    private static void quadZ(VertexConsumer vc, Matrix4f m, Vector3f n, float x0, float y0, float x1, float y1, float z, int argb, int light) {
        UsbPort.vertex(vc, m, n, x0, y1, z, 0.0f, 0.0f, argb, light);
        UsbPort.vertex(vc, m, n, x0, y0, z, 0.0f, 1.0f, argb, light);
        UsbPort.vertex(vc, m, n, x1, y0, z, 1.0f, 1.0f, argb, light);
        UsbPort.vertex(vc, m, n, x1, y1, z, 1.0f, 0.0f, argb, light);
    }

    private static void quadY(VertexConsumer vc, Matrix4f m, Vector3f n, float x0, float z0, float x1, float z1, float y, int argb) {
        UsbPort.vertex(vc, m, n, x0, y, z0, 0.0f, 0.0f, argb, 0xF000F0);
        UsbPort.vertex(vc, m, n, x0, y, z1, 0.0f, 1.0f, argb, 0xF000F0);
        UsbPort.vertex(vc, m, n, x1, y, z1, 1.0f, 1.0f, argb, 0xF000F0);
        UsbPort.vertex(vc, m, n, x1, y, z0, 1.0f, 0.0f, argb, 0xF000F0);
    }

    private static void vertex(VertexConsumer vc, Matrix4f m, Vector3f n, float x, float y, float z, float u, float v, int argb, int light) {
        vc.m_252986_(m, x, y, z).m_6122_(argb >> 16 & 0xFF, argb >> 8 & 0xFF, argb & 0xFF, argb >>> 24).m_7421_(u, v).m_86008_(OverlayTexture.f_118083_).m_85969_(light).m_5601_(n.x(), n.y(), n.z()).m_5752_();
    }

    private record Spot(float x, float y, float z, Vector3f out, Vector3f logo) {
    }
}

