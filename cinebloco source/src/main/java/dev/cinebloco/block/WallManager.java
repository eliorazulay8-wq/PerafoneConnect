/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  javax.annotation.Nullable
 *  net.minecraft.core.BlockPos
 *  net.minecraft.core.Direction
 *  net.minecraft.server.level.ServerPlayer
 *  net.minecraft.world.level.BlockGetter
 *  net.minecraft.world.level.Level
 *  net.minecraft.world.level.block.entity.BlockEntity
 */
package dev.cinebloco.block;

import dev.cinebloco.block.ScreenBlockEntity;
import dev.cinebloco.net.S2CFeedback;
import dev.cinebloco.screen.ScreenType;
import dev.cinebloco.screen.WallInfo;
import dev.cinebloco.security.Permissions;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;

public final class WallManager {
    private WallManager() {
    }

    public static Result form(ServerPlayer p, ScreenBlockEntity origin) {
        Level level = origin.m_58904_();
        ScreenType type = origin.type();
        Direction facing = origin.facing();
        if (level == null) {
            return Result.fail("cinebloco.wall.unsupported", "");
        }
        if (!type.wallable()) {
            return Result.fail("cinebloco.wall.unsupported", "");
        }
        if (!facing.m_122434_().m_122479_()) {
            return Result.fail("cinebloco.wall.vertical_only", "");
        }
        Direction right = WallInfo.right(facing);
        BlockPos o = origin.m_58899_();
        ArrayList<ScreenBlockEntity> members = new ArrayList<ScreenBlockEntity>();
        HashSet<BlockPos> seen = new HashSet<BlockPos>();
        ArrayDeque<BlockPos> queue = new ArrayDeque<BlockPos>();
        seen.add(o);
        queue.add(o);
        while (!queue.isEmpty()) {
            ScreenBlockEntity s;
            BlockPos cur = (BlockPos)queue.poll();
            BlockPos[] blockPosArray = level.m_7702_(cur);
            if (!(blockPosArray instanceof ScreenBlockEntity) || (s = (ScreenBlockEntity)blockPosArray).type() != type || s.facing() != facing) continue;
            members.add(s);
            if (members.size() > 256) {
                return Result.fail("cinebloco.wall.too_big", String.valueOf(16));
            }
            for (BlockPos n : new BlockPos[]{cur.m_121945_(right), cur.m_121945_(right.m_122424_()), cur.m_7494_(), cur.m_7495_()}) {
                if (!seen.add(n) || !level.m_46749_(n)) continue;
                queue.add(n);
            }
        }
        if (members.size() < 2) {
            return Result.fail("cinebloco.wall.alone", "");
        }
        int minC = Integer.MAX_VALUE;
        int maxC = Integer.MIN_VALUE;
        int minR = Integer.MAX_VALUE;
        int maxR = Integer.MIN_VALUE;
        for (ScreenBlockEntity m : members) {
            int c = WallManager.col(o, m.m_58899_(), right);
            int r = WallManager.row(o, m.m_58899_());
            minC = Math.min(minC, c);
            maxC = Math.max(maxC, c);
            minR = Math.min(minR, r);
            maxR = Math.max(maxR, r);
        }
        int cols = maxC - minC + 1;
        int rows = maxR - minR + 1;
        if (cols > 16 || rows > 16) {
            return Result.fail("cinebloco.wall.too_big", String.valueOf(16));
        }
        if (cols * rows != members.size()) {
            return Result.fail("cinebloco.wall.not_rect", String.valueOf(cols * rows - members.size()));
        }
        for (ScreenBlockEntity m : members) {
            if (Permissions.can(p, m, Permissions.Need.EDIT)) continue;
            BlockPos b = m.m_58899_();
            return Result.fail("cinebloco.wall.no_permission", b.m_123341_() + " " + b.m_123342_() + " " + b.m_123343_());
        }
        for (ScreenBlockEntity m : members) {
            if (m.wall() == null) continue;
            WallManager.dissolve(level, m);
        }
        int id = level.m_213780_().m_188502_();
        if (id == 0) {
            id = 1;
        }
        for (ScreenBlockEntity m : members) {
            m.joinWall(new WallInfo(id, o, WallManager.col(o, m.m_58899_(), right) - minC, WallManager.row(o, m.m_58899_()) - minR, cols, rows));
        }
        for (ScreenBlockEntity m : members) {
            m.updateBlockState();
        }
        return new Result(true, "cinebloco.wall.formed", cols + "\u00d7" + rows);
    }

    public static void dissolve(Level level, ScreenBlockEntity any) {
        if (any.wall() == null) {
            return;
        }
        List<ScreenBlockEntity> touched = WallManager.members(level, any);
        for (ScreenBlockEntity m : touched) {
            m.leaveWall();
        }
        for (ScreenBlockEntity m : touched) {
            m.updateBlockState();
        }
    }

    public static List<ScreenBlockEntity> members(Level level, ScreenBlockEntity any) {
        ArrayList<ScreenBlockEntity> out = new ArrayList<ScreenBlockEntity>();
        WallInfo w = any.wall();
        if (w == null) {
            out.add(any);
            return out;
        }
        Direction f = any.facing();
        BlockPos origin = w.origin(any.m_58899_(), f);
        for (int c = 0; c < w.cols(); ++c) {
            for (int r = 0; r < w.rows(); ++r) {
                ScreenBlockEntity m;
                BlockEntity blockEntity;
                BlockPos p = WallInfo.at(origin, f, c, r);
                if (!level.m_46749_(p) || !((blockEntity = level.m_7702_(p)) instanceof ScreenBlockEntity) || (m = (ScreenBlockEntity)blockEntity).wall() == null || m.wall().id() != w.id()) continue;
                out.add(m);
            }
        }
        return out;
    }

    public static boolean memberAt(BlockGetter level, WallInfo w, BlockPos origin, Direction facing, int c, int r) {
        ScreenBlockEntity m;
        if (c < 0 || r < 0 || c >= w.cols() || r >= w.rows()) {
            return false;
        }
        BlockEntity blockEntity = level.m_7702_(WallInfo.at(origin, facing, c, r));
        return blockEntity instanceof ScreenBlockEntity && (m = (ScreenBlockEntity)blockEntity).wall() != null && m.wall().id() == w.id();
    }

    public static void placed(ScreenBlockEntity be, @Nullable ServerPlayer p, boolean separate) {
        if (separate) {
            be.setSolo(true);
            return;
        }
        Level level = be.m_58904_();
        if (level == null || !be.facing().m_122434_().m_122479_()) {
            return;
        }
        List<ScreenBlockEntity> group = WallManager.connected(level, be, false);
        if (group == null) {
            if (p != null) {
                S2CFeedback.send(p, false, "cinebloco.wall.too_big", String.valueOf(16));
            }
            return;
        }
        if (group.size() < 2) {
            return;
        }
        Result r = WallManager.merge(level, p, group, WallManager.pickMaster(group, be));
        if (p != null) {
            S2CFeedback.send(p, r.ok(), r.key(), r.arg());
        }
    }

    public static Result joinManual(ServerPlayer p, ScreenBlockEntity be) {
        Level level = be.m_58904_();
        if (level == null) {
            return Result.fail("cinebloco.wall.unsupported", "");
        }
        if (!be.facing().m_122434_().m_122479_()) {
            return Result.fail("cinebloco.wall.vertical_only", "");
        }
        List<ScreenBlockEntity> group = WallManager.connected(level, be, true);
        if (group == null) {
            return Result.fail("cinebloco.wall.too_big", String.valueOf(16));
        }
        if (group.size() < 2) {
            return Result.fail("cinebloco.wall.alone", "");
        }
        Result r = WallManager.merge(level, p, group, be);
        if (r.ok()) {
            for (ScreenBlockEntity m : group) {
                m.setSolo(false);
            }
        }
        return r;
    }

    public static void separate(Level level, ScreenBlockEntity any) {
        List<ScreenBlockEntity> ms = WallManager.members(level, any);
        WallManager.dissolve(level, any);
        for (ScreenBlockEntity m : ms) {
            m.setSolo(true);
        }
    }

    public static void afterBreak(Level level, ScreenBlockEntity broken) {
        WallInfo w = broken.wall();
        if (w == null) {
            return;
        }
        BlockPos gone = broken.m_58899_();
        ArrayList<Object> rest = new ArrayList<Object>();
        for (Object m : WallManager.members(level, broken)) {
            if (m.m_58899_().equals((Object)gone)) continue;
            rest.add(m);
        }
        ScreenBlockEntity master = null;
        for (ScreenBlockEntity screenBlockEntity : rest) {
            if (!w.isMaster(screenBlockEntity.m_58899_())) continue;
            master = screenBlockEntity;
        }
        for (ScreenBlockEntity screenBlockEntity : rest) {
            screenBlockEntity.leaveWall();
        }
        HashMap<BlockPos, ScreenBlockEntity> byPos = new HashMap<BlockPos, ScreenBlockEntity>();
        for (ScreenBlockEntity screenBlockEntity : rest) {
            byPos.put(screenBlockEntity.m_58899_(), screenBlockEntity);
        }
        Direction direction = WallInfo.right(broken.facing());
        HashSet<BlockPos> hashSet = new HashSet<BlockPos>();
        ArrayList<List> parts = new ArrayList<List>();
        for (ScreenBlockEntity screenBlockEntity : rest) {
            if (!hashSet.add(screenBlockEntity.m_58899_())) continue;
            ArrayList<ScreenBlockEntity> arrayList = new ArrayList<ScreenBlockEntity>();
            ArrayDeque<BlockPos> queue = new ArrayDeque<BlockPos>();
            queue.add(screenBlockEntity.m_58899_());
            while (!queue.isEmpty()) {
                BlockPos cur = (BlockPos)queue.poll();
                arrayList.add((ScreenBlockEntity)((Object)byPos.get(cur)));
                for (BlockPos n : new BlockPos[]{cur.m_121945_(direction), cur.m_121945_(direction.m_122424_()), cur.m_7494_(), cur.m_7495_()}) {
                    if (!byPos.containsKey(n) || !hashSet.add(n)) continue;
                    queue.add(n);
                }
            }
            parts.add(arrayList);
        }
        parts.sort(Comparator.comparingInt(part -> part.size()).reversed());
        boolean heir = w.isMaster(gone);
        for (List list : parts) {
            ScreenBlockEntity head;
            ScreenBlockEntity screenBlockEntity = head = master != null && list.contains((Object)master) ? master : null;
            if (head == null && heir) {
                head = (ScreenBlockEntity)((Object)list.get(0));
                head.inheritFrom(broken);
                heir = false;
            }
            if (list.size() < 2) continue;
            WallManager.merge(level, null, list, head != null ? head : (ScreenBlockEntity)((Object)list.get(0)));
        }
        for (ScreenBlockEntity screenBlockEntity : rest) {
            screenBlockEntity.updateBlockState();
        }
    }

    @Nullable
    private static List<ScreenBlockEntity> connected(Level level, ScreenBlockEntity start, boolean withSolo) {
        ScreenType type = start.type();
        Direction facing = start.facing();
        Direction right = WallInfo.right(facing);
        ArrayList<ScreenBlockEntity> out = new ArrayList<ScreenBlockEntity>();
        HashSet<BlockPos> seen = new HashSet<BlockPos>();
        ArrayDeque<BlockPos> queue = new ArrayDeque<BlockPos>();
        seen.add(start.m_58899_());
        queue.add(start.m_58899_());
        while (!queue.isEmpty()) {
            ScreenBlockEntity s;
            BlockPos cur = (BlockPos)queue.poll();
            BlockPos[] blockPosArray = level.m_7702_(cur);
            if (!(blockPosArray instanceof ScreenBlockEntity) || (s = (ScreenBlockEntity)blockPosArray).type() != type || s.facing() != facing || s != start && s.solo() && !withSolo) continue;
            out.add(s);
            if (out.size() > 256) {
                return null;
            }
            for (BlockPos n : new BlockPos[]{cur.m_121945_(right), cur.m_121945_(right.m_122424_()), cur.m_7494_(), cur.m_7495_()}) {
                if (!seen.add(n) || !level.m_46749_(n)) continue;
                queue.add(n);
            }
        }
        return out;
    }

    private static ScreenBlockEntity pickMaster(List<ScreenBlockEntity> members, ScreenBlockEntity placed) {
        HashMap<Integer, Integer> sizes = new HashMap<Integer, Integer>();
        for (ScreenBlockEntity m : members) {
            if (m.wall() == null) continue;
            sizes.merge(m.wall().id(), 1, Integer::sum);
        }
        ScreenBlockEntity best = null;
        int bestScore = -1;
        for (ScreenBlockEntity m : members) {
            int score;
            int size;
            if (m == placed) continue;
            if (m.wall() == null) {
                size = 1;
            } else {
                if (!m.wall().isMaster(m.m_58899_())) continue;
                size = sizes.getOrDefault(m.wall().id(), 1);
            }
            if ((score = size * 2 + (m.hasMedia() ? 1 : 0)) <= bestScore) continue;
            best = m;
            bestScore = score;
        }
        if (best != null) {
            return best;
        }
        for (ScreenBlockEntity m : members) {
            if (m == placed) continue;
            return m;
        }
        return placed;
    }

    private static Result merge(Level level, @Nullable ServerPlayer p, List<ScreenBlockEntity> members, ScreenBlockEntity master) {
        Direction right = WallInfo.right(master.facing());
        BlockPos o = master.m_58899_();
        int minC = Integer.MAX_VALUE;
        int maxC = Integer.MIN_VALUE;
        int minR = Integer.MAX_VALUE;
        int maxR = Integer.MIN_VALUE;
        for (ScreenBlockEntity m : members) {
            int c = WallManager.col(o, m.m_58899_(), right);
            int r = WallManager.row(o, m.m_58899_());
            minC = Math.min(minC, c);
            maxC = Math.max(maxC, c);
            minR = Math.min(minR, r);
            maxR = Math.max(maxR, r);
        }
        int cols = maxC - minC + 1;
        int rows = maxR - minR + 1;
        if (cols > 16 || rows > 16) {
            return Result.fail("cinebloco.wall.too_big", String.valueOf(16));
        }
        if (p != null) {
            for (ScreenBlockEntity m : members) {
                if (Permissions.can(p, m, Permissions.Need.EDIT)) continue;
                BlockPos b = m.m_58899_();
                return Result.fail("cinebloco.wall.no_permission", b.m_123341_() + " " + b.m_123342_() + " " + b.m_123343_());
            }
        }
        for (ScreenBlockEntity m : members) {
            m.leaveWall();
        }
        int id = level.m_213780_().m_188502_();
        if (id == 0) {
            id = 1;
        }
        boolean frame = master.settings().showFrame;
        for (ScreenBlockEntity m : members) {
            m.settings().showFrame = frame;
            m.joinWall(new WallInfo(id, o, WallManager.col(o, m.m_58899_(), right) - minC, WallManager.row(o, m.m_58899_()) - minR, cols, rows));
        }
        for (ScreenBlockEntity m : members) {
            m.updateBlockState();
        }
        return new Result(true, "cinebloco.wall.joined", cols + " \u00d7 " + rows);
    }

    private static int col(BlockPos origin, BlockPos p, Direction right) {
        return (p.m_123341_() - origin.m_123341_()) * right.m_122429_() + (p.m_123343_() - origin.m_123343_()) * right.m_122431_();
    }

    private static int row(BlockPos origin, BlockPos p) {
        return origin.m_123342_() - p.m_123342_();
    }

    public record Result(boolean ok, String key, String arg) {
        static Result fail(String key, String arg) {
            return new Result(false, key, arg);
        }
    }
}

