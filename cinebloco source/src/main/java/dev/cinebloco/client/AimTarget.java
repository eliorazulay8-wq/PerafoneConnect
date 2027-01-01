/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  javax.annotation.Nullable
 *  net.minecraft.client.Minecraft
 *  net.minecraft.world.level.block.entity.BlockEntity
 *  net.minecraft.world.phys.AABB
 *  net.minecraft.world.phys.BlockHitResult
 *  net.minecraft.world.phys.HitResult
 *  net.minecraft.world.phys.HitResult$Type
 *  net.minecraft.world.phys.Vec3
 */
package dev.cinebloco.client;

import dev.cinebloco.block.ScreenBlockEntity;
import dev.cinebloco.client.media.MediaManager;
import java.util.Optional;
import javax.annotation.Nullable;
import net.minecraft.client.Minecraft;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

public final class AimTarget {
    public static final double REACH = 8.0;

    private AimTarget() {
    }

    @Nullable
    public static Hit find(Minecraft mc) {
        if (mc.f_91074_ == null || mc.f_91073_ == null) {
            return null;
        }
        Vec3 eye = mc.f_91074_.m_20299_(1.0f);
        Vec3 end = eye.m_82549_(mc.f_91074_.m_20252_(1.0f).m_82490_(8.0));
        HitResult hr = mc.f_91077_;
        double blockDist = hr != null && hr.m_6662_() != HitResult.Type.MISS ? hr.m_82450_().m_82554_(eye) : Double.MAX_VALUE;
        ScreenBlockEntity found = null;
        ScreenBlockEntity aimedBlock = null;
        double best = Double.MAX_VALUE;
        if (hr instanceof BlockHitResult) {
            BlockEntity blockEntity;
            BlockHitResult bhr = (BlockHitResult)hr;
            if (hr.m_6662_() == HitResult.Type.BLOCK && (blockEntity = mc.f_91073_.m_7702_(bhr.m_82425_())) instanceof ScreenBlockEntity) {
                ScreenBlockEntity be;
                found = aimedBlock = (be = (ScreenBlockEntity)blockEntity);
                best = blockDist;
            }
        }
        for (ScreenBlockEntity be : MediaManager.loaded()) {
            double d;
            Optional hit;
            AABB box;
            if (be.m_58901_() || be.m_58904_() != mc.f_91073_ || (box = be.inWall() ? be.interactionBounds() : be.screenBounds()).m_82399_().m_82557_(eye) > 1024.0 || box.m_82390_(eye) || (hit = box.m_82371_(eye, end)).isEmpty() || !((d = ((Vec3)hit.get()).m_82554_(eye)) < best - 0.01) || !(d <= blockDist + 0.05)) continue;
            best = d;
            found = be;
        }
        if (found == null) {
            return null;
        }
        ScreenBlockEntity c = found.controller();
        return new Hit(c != null ? c : found, found != aimedBlock, best);
    }

    public record Hit(ScreenBlockEntity device, boolean onImageOnly, double distance) {
    }
}

