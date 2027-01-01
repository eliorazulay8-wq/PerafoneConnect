/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.core.BlockPos
 *  net.minecraft.core.BlockPos$MutableBlockPos
 *  net.minecraft.core.Direction
 *  net.minecraft.core.Position
 *  net.minecraft.core.Vec3i
 *  net.minecraft.util.Mth
 *  net.minecraft.world.level.BlockGetter
 *  net.minecraft.world.level.Level
 *  net.minecraft.world.level.block.state.BlockState
 *  net.minecraft.world.phys.AABB
 *  net.minecraft.world.phys.BlockHitResult
 *  net.minecraft.world.phys.Vec3
 *  net.minecraft.world.phys.shapes.VoxelShape
 */
package dev.cinebloco.block;

import dev.cinebloco.screen.ScreenGeometry;
import dev.cinebloco.screen.ScreenSettings;
import dev.cinebloco.screen.ScreenType;
import java.util.Arrays;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Position;
import net.minecraft.core.Vec3i;
import net.minecraft.util.Mth;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.VoxelShape;

public final class Foco {
    private static final int COLUNAS = 5;
    private static final int LINHAS = 3;
    private static final float LENTE = 2.0f;
    private static final double FOLGA = 0.3;

    private Foco() {
    }

    public static float distancia(Level level, BlockPos pos, Direction facing, ScreenSettings s, float max) {
        ScreenType.Rect r = ScreenGeometry.rect(ScreenType.PROJETOR, s);
        if (r == null) {
            return Float.NaN;
        }
        double[] batidas = new double[15];
        int n = 0;
        for (int i = 0; i < 5; ++i) {
            for (int j = 0; j < 3; ++j) {
                double py;
                double px = Mth.m_14139_((double)(((double)i + 0.5) / 5.0), (double)r.x0(), (double)r.x1());
                double d = Foco.raio(level, pos, ScreenGeometry.toWorld(pos, facing, px, py = Mth.m_14139_((double)(((double)j + 0.5) / 3.0), (double)r.y0(), (double)r.y1()), 2.0), facing, max);
                if (!(d >= 0.0)) continue;
                batidas[n++] = d;
            }
        }
        Arrays.sort(batidas, 0, n);
        int melhor = -1;
        int quantos = 1;
        for (int a = 0; a < n; ++a) {
            int c = 0;
            for (int b = a; b < n && batidas[b] - batidas[a] <= 0.3; ++b) {
                ++c;
            }
            if (c <= true || c < quantos) continue;
            quantos = c;
            melhor = a;
        }
        return melhor < 0 ? Float.NaN : (float)Mth.m_14008_((double)batidas[melhor], (double)0.1f, (double)max);
    }

    private static double raio(Level level, BlockPos self, Vec3 from, Direction d, float max) {
        Vec3 dir = new Vec3((double)d.m_122429_(), (double)d.m_122430_(), (double)d.m_122431_());
        Vec3 to = from.m_82549_(dir.m_82490_((double)max));
        BlockPos start = BlockPos.m_274446_((Position)from);
        BlockPos.MutableBlockPos p = new BlockPos.MutableBlockPos();
        int fim = Mth.m_14167_((float)max) + 1;
        for (int k = 0; k <= fim; ++k) {
            VoxelShape forma;
            p.m_122154_((Vec3i)start, d.m_122429_() * k, d.m_122430_() * k, d.m_122431_() * k);
            if (p.equals((Object)self)) continue;
            if (!level.m_46749_((BlockPos)p)) {
                return -1.0;
            }
            BlockState st = level.m_8055_((BlockPos)p);
            if (st.m_60795_() || (forma = st.m_60812_((BlockGetter)level, (BlockPos)p)).m_83281_()) continue;
            if (k == 0 && Foco.dentro(forma, from, (BlockPos)p)) {
                return -2.0;
            }
            BlockHitResult hit = forma.m_83220_(from, to, (BlockPos)p);
            if (hit == null) continue;
            double dist = hit.m_82450_().m_82546_(from).m_82526_(dir);
            return dist <= (double)max ? dist : -1.0;
        }
        return -1.0;
    }

    private static boolean dentro(VoxelShape forma, Vec3 v, BlockPos p) {
        double x = v.f_82479_ - (double)p.m_123341_();
        double y = v.f_82480_ - (double)p.m_123342_();
        double z = v.f_82481_ - (double)p.m_123343_();
        for (AABB b : forma.m_83299_()) {
            if (!(x > b.f_82288_) || !(x < b.f_82291_) || !(y > b.f_82289_) || !(y < b.f_82292_) || !(z > b.f_82290_) || !(z < b.f_82293_)) continue;
            return true;
        }
        return false;
    }
}

