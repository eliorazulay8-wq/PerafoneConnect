/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.mojang.blaze3d.vertex.PoseStack$Pose
 *  com.mojang.blaze3d.vertex.VertexConsumer
 *  javax.annotation.Nullable
 *  net.minecraft.client.Minecraft
 *  net.minecraft.client.multiplayer.ClientLevel
 *  net.minecraft.client.renderer.RenderType
 *  net.minecraft.core.BlockPos
 *  net.minecraft.core.Direction
 *  net.minecraft.util.Mth
 *  net.minecraft.world.level.BlockGetter
 *  net.minecraft.world.level.Level
 *  net.minecraft.world.level.block.entity.BlockEntity
 *  net.minecraft.world.level.block.state.BlockState
 *  net.minecraft.world.level.block.state.properties.BlockStateProperties
 *  net.minecraft.world.level.block.state.properties.Property
 *  net.minecraft.world.phys.AABB
 *  net.minecraft.world.phys.Vec3
 *  net.minecraft.world.phys.shapes.Shapes
 *  net.minecraft.world.phys.shapes.VoxelShape
 *  net.minecraftforge.api.distmarker.Dist
 *  net.minecraftforge.client.event.RenderHighlightEvent$Block
 *  net.minecraftforge.eventbus.api.SubscribeEvent
 *  net.minecraftforge.fml.common.Mod$EventBusSubscriber
 */
package dev.cinebloco.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import dev.cinebloco.block.ScreenBlock;
import dev.cinebloco.block.ScreenBlockEntity;
import dev.cinebloco.block.TelaoParte;
import dev.cinebloco.block.TvParte;
import dev.cinebloco.client.ScreenButtons;
import dev.cinebloco.screen.ScreenType;
import javax.annotation.Nullable;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.Mth;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RenderHighlightEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid="cinebloco", value={Dist.CLIENT})
public final class Contorno {
    private Contorno() {
    }

    @SubscribeEvent
    public static void contorno(RenderHighlightEvent.Block e) {
        BlockEntity blockEntity;
        Minecraft mc = Minecraft.m_91087_();
        ClientLevel lvl = mc.f_91073_;
        if (lvl == null) {
            return;
        }
        BlockPos pos = e.getTarget().m_82425_();
        BlockPos meio = ScreenBlock.meio(pos, lvl.m_8055_(pos));
        if (meio == null || !((blockEntity = lvl.m_7702_(meio)) instanceof ScreenBlockEntity)) {
            return;
        }
        ScreenBlockEntity be = (ScreenBlockEntity)blockEntity;
        ScreenType tipo = be.type();
        if (tipo != ScreenType.TV && tipo != ScreenType.TELAO && tipo != ScreenType.QUADRO) {
            return;
        }
        Vec3 cam = e.getCamera().m_90583_();
        VertexConsumer vc = e.getMultiBufferSource().m_6299_(RenderType.m_110504_());
        PoseStack.Pose pose = e.getPoseStack().m_85850_();
        if (tipo == ScreenType.QUADRO) {
            if (!Contorno.quadro(pose, vc, be, cam)) {
                return;
            }
        } else {
            double ox = (double)meio.m_123341_() - cam.f_82479_;
            double oy = (double)meio.m_123342_() - cam.f_82480_;
            double oz = (double)meio.m_123343_() - cam.f_82481_;
            Contorno.inteiro((Level)lvl, be).m_83224_((x0, y0, z0, x1, y1, z1) -> Contorno.aresta(pose, vc, x0 + ox, y0 + oy, z0 + oz, x1 + ox, y1 + oy, z1 + oz));
        }
        e.setCanceled(true);
    }

    public static VoxelShape inteiro(Level lvl, ScreenBlockEntity be) {
        BlockPos m = be.m_58899_();
        BlockState ms = be.m_58900_();
        VoxelShape forma = ms.m_60808_((BlockGetter)lvl, m);
        if (be.type() != ScreenType.TV && be.type() != ScreenType.TELAO || !ms.m_61138_((Property)BlockStateProperties.f_61374_)) {
            return forma;
        }
        Direction f = (Direction)ms.m_61143_((Property)BlockStateProperties.f_61374_);
        for (int lado = 0; lado < 3; ++lado) {
            for (int cima = 0; cima < 2; ++cima) {
                BlockPos p;
                BlockState ps;
                if (lado == 1 && cima == 0 || !((ps = lvl.m_8055_(p = TelaoParte.pos(m, f, lado, cima == 1))).m_60734_() instanceof TvParte) && !(ps.m_60734_() instanceof TelaoParte) || !TelaoParte.principal(p, ps).equals((Object)m)) continue;
                forma = Shapes.m_83110_((VoxelShape)forma, (VoxelShape)ps.m_60808_((BlockGetter)lvl, p).m_83216_((double)(p.m_123341_() - m.m_123341_()), (double)(p.m_123342_() - m.m_123342_()), (double)(p.m_123343_() - m.m_123343_())));
            }
        }
        return forma;
    }

    public static AABB caixa(Level lvl, ScreenBlockEntity be) {
        Vec3[] c;
        if (be.type() == ScreenType.QUADRO && be.wall() == null && (c = Contorno.cantosDoQuadro(be)) != null) {
            AABB a = new AABB(c[0], c[2]);
            for (Vec3 v : c) {
                a = a.m_82367_(new AABB(v, v));
            }
            return a;
        }
        VoxelShape forma = Contorno.inteiro(lvl, be);
        return (forma.m_83281_() ? new AABB(0.0, 0.0, 0.0, 1.0, 1.0, 1.0) : forma.m_83215_()).m_82338_(be.m_58899_());
    }

    @Nullable
    private static Vec3[] cantosDoQuadro(ScreenBlockEntity be) {
        ScreenBlockEntity dono = be.controller() != null ? be.controller() : be;
        Vec3[] c = ScreenButtons.corners(dono);
        if (c == null) {
            return null;
        }
        Vec3 dir = c[1].m_82546_(c[0]);
        Vec3 baixo = c[3].m_82546_(c[0]);
        if (dir.m_82556_() < 1.0E-8 || baixo.m_82556_() < 1.0E-8) {
            return null;
        }
        Vec3 fundo = dir.m_82537_(baixo).m_82541_();
        boolean moldura = dono.settings().showFrame;
        Vec3 frente = fundo.m_82490_(moldura ? -0.015625 : -0.0625);
        Vec3 tras = fundo.m_82490_(moldura ? 0.046875 : 0.0);
        return new Vec3[]{c[0].m_82549_(frente), c[1].m_82549_(frente), c[2].m_82549_(frente), c[3].m_82549_(frente), c[0].m_82549_(tras), c[1].m_82549_(tras), c[2].m_82549_(tras), c[3].m_82549_(tras)};
    }

    @Nullable
    public static Vec3[] cantosDaImagem(ScreenBlockEntity be) {
        return ScreenButtons.corners(be);
    }

    @Nullable
    public static float[] naTela(ScreenBlockEntity be, Vec3 ponto) {
        if (be.wall() != null) {
            return null;
        }
        Vec3[] c = ScreenButtons.corners(be);
        if (c == null) {
            return null;
        }
        Vec3 ex = c[1].m_82546_(c[0]);
        Vec3 ey = c[3].m_82546_(c[0]);
        if (ex.m_82556_() < 1.0E-8 || ey.m_82556_() < 1.0E-8) {
            return null;
        }
        Vec3 p = ponto.m_82546_(c[0]);
        return new float[]{(float)(p.m_82526_(ex) / ex.m_82556_()), (float)(p.m_82526_(ey) / ey.m_82556_())};
    }

    private static boolean quadro(PoseStack.Pose pose, VertexConsumer vc, ScreenBlockEntity be, Vec3 cam) {
        Vec3[] c = Contorno.cantosDoQuadro(be);
        if (c == null) {
            return false;
        }
        for (int i = 0; i < 4; ++i) {
            int j = (i + 1) % 4;
            Contorno.linha(pose, vc, c[i], c[j], cam);
            Contorno.linha(pose, vc, c[i + 4], c[j + 4], cam);
            Contorno.linha(pose, vc, c[i], c[i + 4], cam);
        }
        return true;
    }

    private static void linha(PoseStack.Pose pose, VertexConsumer vc, Vec3 a, Vec3 b, Vec3 cam) {
        Contorno.aresta(pose, vc, a.f_82479_ - cam.f_82479_, a.f_82480_ - cam.f_82480_, a.f_82481_ - cam.f_82481_, b.f_82479_ - cam.f_82479_, b.f_82480_ - cam.f_82480_, b.f_82481_ - cam.f_82481_);
    }

    private static void aresta(PoseStack.Pose pose, VertexConsumer vc, double x0, double y0, double z0, double x1, double y1, double z1) {
        float dx = (float)(x1 - x0);
        float dy = (float)(y1 - y0);
        float dz = (float)(z1 - z0);
        float n = Mth.m_14116_((float)(dx * dx + dy * dy + dz * dz));
        if (n < 1.0E-6f) {
            return;
        }
        vc.m_252986_(pose.m_252922_(), (float)x0, (float)y0, (float)z0).m_85950_(0.0f, 0.0f, 0.0f, 0.4f).m_252939_(pose.m_252943_(), dx /= n, dy /= n, dz /= n).m_5752_();
        vc.m_252986_(pose.m_252922_(), (float)x1, (float)y1, (float)z1).m_85950_(0.0f, 0.0f, 0.0f, 0.4f).m_252939_(pose.m_252943_(), dx, dy, dz).m_5752_();
    }
}

