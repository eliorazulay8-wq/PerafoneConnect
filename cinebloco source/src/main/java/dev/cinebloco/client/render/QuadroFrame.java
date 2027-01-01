/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.mojang.blaze3d.vertex.PoseStack
 *  com.mojang.blaze3d.vertex.PoseStack$Pose
 *  com.mojang.blaze3d.vertex.VertexConsumer
 *  javax.annotation.Nullable
 *  net.minecraft.client.renderer.MultiBufferSource
 *  net.minecraft.client.renderer.RenderType
 *  net.minecraft.client.renderer.texture.OverlayTexture
 *  net.minecraft.core.BlockPos
 *  net.minecraft.core.Direction
 *  net.minecraft.resources.ResourceLocation
 *  net.minecraft.world.level.BlockGetter
 *  net.minecraft.world.level.Level
 */
package dev.cinebloco.client.render;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import dev.cinebloco.CineBloco;
import dev.cinebloco.block.Pintura;
import dev.cinebloco.block.ScreenBlockEntity;
import dev.cinebloco.block.WallManager;
import dev.cinebloco.client.render.CBRenderTypes;
import dev.cinebloco.client.render.ScreenRenderer;
import dev.cinebloco.screen.ScreenType;
import dev.cinebloco.screen.WallInfo;
import javax.annotation.Nullable;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;

final class QuadroFrame {
    private static final ResourceLocation TEX = CineBloco.id("textures/block/quadro_moldura.png");
    private static final float F = 0.03125f;
    private static final float ZF = 0.9375f;
    private static final float ZB = 1.0f;
    private static final float FACE = 0.0f;
    private static final float OUT = 0.125f;
    private static final float IN = 0.25f;
    private static final float BACK = 0.375f;
    private static final float S = 0.125f;
    private static int tinta = 0xFFFFFF;

    private QuadroFrame() {
    }

    static void render(ScreenBlockEntity be, PoseStack pose, MultiBufferSource buffers, int light, ScreenType.Rect r, @Nullable WallInfo wall, boolean back, float brilho, boolean emissive) {
        float x0 = r.x0() / 16.0f;
        float x1 = r.x1() / 16.0f;
        float y0 = r.y0() / 16.0f;
        float y1 = r.y1() / 16.0f;
        boolean top = true;
        boolean bottom = true;
        boolean left = true;
        boolean right = true;
        boolean cTL = false;
        boolean cTR = false;
        boolean cBL = false;
        boolean cBR = false;
        Level lvl = be.m_58904_();
        if (wall != null && lvl != null) {
            Direction f = be.facing();
            BlockPos o = wall.origin(be.m_58899_(), f);
            int c = wall.col();
            int w = wall.row();
            boolean nl = WallManager.memberAt((BlockGetter)lvl, wall, o, f, c - 1, w);
            boolean nr = WallManager.memberAt((BlockGetter)lvl, wall, o, f, c + 1, w);
            boolean nu = WallManager.memberAt((BlockGetter)lvl, wall, o, f, c, w - 1);
            boolean nd = WallManager.memberAt((BlockGetter)lvl, wall, o, f, c, w + 1);
            left = !nl;
            right = !nr;
            top = !nu;
            bottom = !nd;
            cTL = nl && nu && !WallManager.memberAt((BlockGetter)lvl, wall, o, f, c - 1, w - 1);
            cTR = nr && nu && !WallManager.memberAt((BlockGetter)lvl, wall, o, f, c + 1, w - 1);
            cBL = nl && nd && !WallManager.memberAt((BlockGetter)lvl, wall, o, f, c - 1, w + 1);
            cBR = nr && nd && !WallManager.memberAt((BlockGetter)lvl, wall, o, f, c + 1, w + 1);
        }
        VertexConsumer vc = buffers.m_6299_(RenderType.m_110452_((ResourceLocation)TEX));
        PoseStack.Pose p = pose.m_85850_();
        tinta = Pintura.tinta(be.cor(), 0);
        float ya = y0 + (bottom ? 0.03125f : 0.0f);
        float yb = y1 - (top ? 0.03125f : 0.0f);
        if (top) {
            QuadroFrame.hbar(vc, p, light, x0, x1, y1 - 0.03125f, y1, true, left, right);
        }
        if (bottom) {
            QuadroFrame.hbar(vc, p, light, x0, x1, y0, y0 + 0.03125f, false, left, right);
        }
        if (left) {
            QuadroFrame.vbar(vc, p, light, x1 - 0.03125f, x1, ya, yb, true);
        }
        if (right) {
            QuadroFrame.vbar(vc, p, light, x0, x0 + 0.03125f, ya, yb, false);
        }
        if (cTL) {
            QuadroFrame.corner(vc, p, light, x1 - 0.03125f, y1 - 0.03125f, true, true);
        }
        if (cTR) {
            QuadroFrame.corner(vc, p, light, x0, y1 - 0.03125f, false, true);
        }
        if (cBL) {
            QuadroFrame.corner(vc, p, light, x1 - 0.03125f, y0, true, false);
        }
        if (cBR) {
            QuadroFrame.corner(vc, p, light, x0, y0, false, false);
        }
        if (brilho > 0.01f) {
            VertexConsumer g = buffers.m_6299_(CBRenderTypes.screen(ScreenRenderer.WHITE, false, emissive));
            int a = Math.round(brilho * 220.0f);
            float zf = 0.9373125f;
            if (top) {
                QuadroFrame.brilho(g, p, x0, y1 - 0.03125f, x1, y1, zf, a);
            }
            if (bottom) {
                QuadroFrame.brilho(g, p, x0, y0, x1, y0 + 0.03125f, zf, a);
            }
            if (left) {
                QuadroFrame.brilho(g, p, x1 - 0.03125f, ya, x1, yb, zf, a);
            }
            if (right) {
                QuadroFrame.brilho(g, p, x0, ya, x0 + 0.03125f, yb, zf, a);
            }
            if (cTL) {
                QuadroFrame.brilho(g, p, x1 - 0.03125f, y1 - 0.03125f, x1, y1, zf, a);
            }
            if (cTR) {
                QuadroFrame.brilho(g, p, x0, y1 - 0.03125f, x0 + 0.03125f, y1, zf, a);
            }
            if (cBL) {
                QuadroFrame.brilho(g, p, x1 - 0.03125f, y0, x1, y0 + 0.03125f, zf, a);
            }
            if (cBR) {
                QuadroFrame.brilho(g, p, x0, y0, x0 + 0.03125f, y0 + 0.03125f, zf, a);
            }
        }
        if (!back) {
            return;
        }
        float bx0 = x0 + (right ? 0.03125f : 0.0f);
        float bx1 = x1 - (left ? 0.03125f : 0.0f);
        QuadroFrame.quad(vc, p, light, 0.0f, 0.0f, 1.0f, new float[]{bx0, yb, 1.0f, 0.0f, 0.5f, bx0, ya, 1.0f, 0.0f, 1.0f, bx1, ya, 1.0f, 0.5f, 1.0f, bx1, yb, 1.0f, 0.5f, 0.5f});
        if (wall == null) {
            float cx = (x0 + x1) / 2.0f;
            float cy = (y0 + y1) / 2.0f;
            float hx = 0.09375f;
            float hy = 0.125f;
            float z = 1.000125f;
            QuadroFrame.quad(vc, p, 0xF000F0, 0.0f, 0.0f, 1.0f, new float[]{cx - hx, cy + hy, z, 0.5625f, 0.5f, cx - hx, cy - hy, z, 0.5625f, 1.0f, cx + hx, cy - hy, z, 0.9375f, 1.0f, cx + hx, cy + hy, z, 0.9375f, 0.5f});
        }
    }

    private static void brilho(VertexConsumer vc, PoseStack.Pose p, float x0, float y0, float x1, float y1, float z, int alpha) {
        float[] v = new float[]{x1, y1, 0.0f, 0.0f, x1, y0, 0.0f, 1.0f, x0, y0, 1.0f, 1.0f, x0, y1, 1.0f, 0.0f};
        for (int i = 0; i < 16; i += 4) {
            vc.m_252986_(p.m_252922_(), v[i], v[i + 1], z).m_6122_(255, 255, 255, alpha).m_7421_(v[i + 2], v[i + 3]).m_86008_(OverlayTexture.f_118083_).m_85969_(0xF000F0).m_252939_(p.m_252943_(), 0.0f, 0.0f, -1.0f).m_5752_();
        }
    }

    private static void hbar(VertexConsumer vc, PoseStack.Pose p, int light, float x0, float x1, float ya, float yb, boolean top, boolean leftEnd, boolean rightEnd) {
        float vt = top ? 0.0f : 0.125f;
        float vb = top ? 0.125f : 0.0f;
        QuadroFrame.quad(vc, p, light, 0.0f, 0.0f, -1.0f, new float[]{x1, yb, 0.9375f, 0.0f, vt, x1, ya, 0.9375f, 0.0f, vb, x0, ya, 0.9375f, 1.0f, vb, x0, yb, 0.9375f, 1.0f, vt});
        if (top) {
            QuadroFrame.up(vc, p, light, x0, x1, yb, 0.125f);
            QuadroFrame.down(vc, p, light, x0, x1, ya, 0.25f);
        } else {
            QuadroFrame.down(vc, p, light, x0, x1, ya, 0.125f);
            QuadroFrame.up(vc, p, light, x0, x1, yb, 0.25f);
        }
        QuadroFrame.quad(vc, p, light, 0.0f, 0.0f, 1.0f, new float[]{x0, yb, 1.0f, 0.0f, 0.375f, x0, ya, 1.0f, 0.0f, 0.5f, x1, ya, 1.0f, 1.0f, 0.5f, x1, yb, 1.0f, 1.0f, 0.375f});
        if (leftEnd) {
            QuadroFrame.east(vc, p, light, x1, ya, yb, 0.125f);
        }
        if (rightEnd) {
            QuadroFrame.west(vc, p, light, x0, ya, yb, 0.125f);
        }
    }

    private static void vbar(VertexConsumer vc, PoseStack.Pose p, int light, float xa, float xb, float ya, float yb, boolean left) {
        float vo = left ? 0.0f : 0.125f;
        float vi = left ? 0.125f : 0.0f;
        QuadroFrame.quad(vc, p, light, 0.0f, 0.0f, -1.0f, new float[]{xb, yb, 0.9375f, 1.0f, vo, xb, ya, 0.9375f, 0.0f, vo, xa, ya, 0.9375f, 0.0f, vi, xa, yb, 0.9375f, 1.0f, vi});
        if (left) {
            QuadroFrame.east(vc, p, light, xb, ya, yb, 0.125f);
            QuadroFrame.west(vc, p, light, xa, ya, yb, 0.25f);
        } else {
            QuadroFrame.west(vc, p, light, xa, ya, yb, 0.125f);
            QuadroFrame.east(vc, p, light, xb, ya, yb, 0.25f);
        }
        QuadroFrame.quad(vc, p, light, 0.0f, 0.0f, 1.0f, new float[]{xa, yb, 1.0f, 1.0f, 0.375f, xa, ya, 1.0f, 0.0f, 0.375f, xb, ya, 1.0f, 0.0f, 0.5f, xb, yb, 1.0f, 1.0f, 0.5f});
    }

    private static void corner(VertexConsumer vc, PoseStack.Pose p, int light, float xa, float ya, boolean left, boolean top) {
        float xb = xa + 0.03125f;
        float yb = ya + 0.03125f;
        float vm = 0.0625f;
        QuadroFrame.quad(vc, p, light, 0.0f, 0.0f, -1.0f, new float[]{xb, yb, 0.9375f, 0.5f, vm, xb, ya, 0.9375f, 0.5f, vm, xa, ya, 0.9375f, 0.52f, vm, xa, yb, 0.9375f, 0.52f, vm});
        if (left) {
            QuadroFrame.west(vc, p, light, xa, ya, yb, 0.25f);
        } else {
            QuadroFrame.east(vc, p, light, xb, ya, yb, 0.25f);
        }
        if (top) {
            QuadroFrame.down(vc, p, light, xa, xb, ya, 0.25f);
        } else {
            QuadroFrame.up(vc, p, light, xa, xb, yb, 0.25f);
        }
        QuadroFrame.quad(vc, p, light, 0.0f, 0.0f, 1.0f, new float[]{xa, yb, 1.0f, 0.0f, 0.375f, xa, ya, 1.0f, 0.0f, 0.5f, xb, ya, 1.0f, 0.1f, 0.5f, xb, yb, 1.0f, 0.1f, 0.375f});
    }

    private static void up(VertexConsumer vc, PoseStack.Pose p, int light, float x0, float x1, float y, float v) {
        QuadroFrame.quad(vc, p, light, 0.0f, 1.0f, 0.0f, new float[]{x0, y, 0.9375f, 0.0f, v, x0, y, 1.0f, 0.0f, v + 0.125f, x1, y, 1.0f, 1.0f, v + 0.125f, x1, y, 0.9375f, 1.0f, v});
    }

    private static void down(VertexConsumer vc, PoseStack.Pose p, int light, float x0, float x1, float y, float v) {
        QuadroFrame.quad(vc, p, light, 0.0f, -1.0f, 0.0f, new float[]{x0, y, 1.0f, 0.0f, v + 0.125f, x0, y, 0.9375f, 0.0f, v, x1, y, 0.9375f, 1.0f, v, x1, y, 1.0f, 1.0f, v + 0.125f});
    }

    private static void east(VertexConsumer vc, PoseStack.Pose p, int light, float x, float y0, float y1, float v) {
        QuadroFrame.quad(vc, p, light, 1.0f, 0.0f, 0.0f, new float[]{x, y1, 1.0f, 1.0f, v + 0.125f, x, y0, 1.0f, 0.0f, v + 0.125f, x, y0, 0.9375f, 0.0f, v, x, y1, 0.9375f, 1.0f, v});
    }

    private static void west(VertexConsumer vc, PoseStack.Pose p, int light, float x, float y0, float y1, float v) {
        QuadroFrame.quad(vc, p, light, -1.0f, 0.0f, 0.0f, new float[]{x, y1, 0.9375f, 1.0f, v, x, y0, 0.9375f, 0.0f, v, x, y0, 1.0f, 0.0f, v + 0.125f, x, y1, 1.0f, 1.0f, v + 0.125f});
    }

    private static void quad(VertexConsumer vc, PoseStack.Pose p, int light, float nx, float ny, float nz, float[] v) {
        for (int i = 0; i < 20; i += 5) {
            vc.m_252986_(p.m_252922_(), v[i], v[i + 1], v[i + 2]).m_6122_(tinta >> 16 & 0xFF, tinta >> 8 & 0xFF, tinta & 0xFF, 255).m_7421_(v[i + 3], v[i + 4]).m_86008_(OverlayTexture.f_118083_).m_85969_(light).m_252939_(p.m_252943_(), nx, ny, nz).m_5752_();
        }
    }
}

