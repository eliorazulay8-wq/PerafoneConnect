/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  javax.annotation.Nullable
 *  net.minecraft.core.BlockPos
 *  net.minecraft.core.Direction
 *  net.minecraft.nbt.CompoundTag
 *  net.minecraft.util.Mth
 */
package dev.cinebloco.screen;

import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.util.Mth;

public record WallInfo(int id, BlockPos master, int col, int row, int cols, int rows) {
    public static final int MAX_SIDE = 16;
    public static final int MAX_SCREENS = 256;

    public boolean isMaster(BlockPos self) {
        return this.master.equals((Object)self);
    }

    public static Direction right(Direction facing) {
        return facing.m_122428_();
    }

    public BlockPos origin(BlockPos self, Direction facing) {
        return self.m_5484_(WallInfo.right(facing), -this.col).m_6630_(this.row);
    }

    public static BlockPos at(BlockPos origin, Direction facing, int c, int r) {
        return origin.m_5484_(WallInfo.right(facing), c).m_6625_(r);
    }

    public CompoundTag save(CompoundTag t) {
        t.m_128405_("id", this.id);
        t.m_128356_("master", this.master.m_121878_());
        t.m_128405_("col", this.col);
        t.m_128405_("row", this.row);
        t.m_128405_("cols", this.cols);
        t.m_128405_("rows", this.rows);
        return t;
    }

    @Nullable
    public static WallInfo load(CompoundTag t) {
        if (!t.m_128441_("master")) {
            return null;
        }
        int cols = Mth.m_14045_((int)t.m_128451_("cols"), (int)1, (int)16);
        int rows = Mth.m_14045_((int)t.m_128451_("rows"), (int)1, (int)16);
        return new WallInfo(t.m_128451_("id"), BlockPos.m_122022_((long)t.m_128454_("master")), Mth.m_14045_((int)t.m_128451_("col"), (int)0, (int)(cols - 1)), Mth.m_14045_((int)t.m_128451_("row"), (int)0, (int)(rows - 1)), cols, rows);
    }
}

