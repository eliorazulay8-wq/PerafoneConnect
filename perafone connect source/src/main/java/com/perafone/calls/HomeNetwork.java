package com.perafone.calls;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.Level;

import java.util.ArrayDeque;
import java.util.HashSet;
import java.util.Set;

public final class HomeNetwork {
    private static final int MAX_NODES = 512;
    private static final int WIFI_RANGE = 32;
    private static final int WIFI_VERTICAL_RANGE = 12;

    private HomeNetwork() { }

    public static boolean hasInternet(Level level, BlockPos computer) {
        if (hasWiredInternet(level, computer)) return true;
        if (!PowerNetwork.isPowered(level, computer)) return false;
        return findWirelessRouter(level, computer);
    }

    private static boolean hasWiredInternet(Level level, BlockPos start) {
        boolean router = false;
        boolean provider = false;
        ArrayDeque<BlockPos> queue = new ArrayDeque<>();
        Set<BlockPos> visited = new HashSet<>();
        for (Direction direction : Direction.values()) queue.add(start.relative(direction));

        int inspected = 0;
        while (!queue.isEmpty() && inspected++ < MAX_NODES) {
            BlockPos pos = queue.removeFirst();
            if (!level.hasChunkAt(pos) || !visited.add(pos)) continue;
            if (level.getBlockState(pos).is(PerafoneContent.HOME_ROUTER.get())) {
                router |= PowerNetwork.isPowered(level, pos);
            } else if (level.getBlockState(pos).is(PerafoneContent.INTERNET_NODE.get())) {
                provider |= PowerNetwork.isPowered(level, pos);
            } else if (level.getBlockState(pos).is(PerafoneContent.ETHERNET_CABLE.get())) {
                for (Direction direction : Direction.values()) queue.add(pos.relative(direction));
            } else continue;
            if (router && provider) return true;
        }
        return false;
    }

    private static boolean findWirelessRouter(Level level, BlockPos computer) {
        BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();
        int horizontalRangeSq = WIFI_RANGE * WIFI_RANGE;
        for (int dx = -WIFI_RANGE; dx <= WIFI_RANGE; dx++) {
            for (int dz = -WIFI_RANGE; dz <= WIFI_RANGE; dz++) {
                int horizontalDistanceSq = dx * dx + dz * dz;
                if (horizontalDistanceSq > horizontalRangeSq) continue;
                for (int dy = -WIFI_VERTICAL_RANGE; dy <= WIFI_VERTICAL_RANGE; dy++) {
                    if (horizontalDistanceSq + dy * dy > horizontalRangeSq) continue;
                    cursor.setWithOffset(computer, dx, dy, dz);
                    if (!level.hasChunkAt(cursor) || !level.getBlockState(cursor).is(PerafoneContent.HOME_ROUTER.get())) continue;
                    if (PowerNetwork.isPowered(level, cursor) && routerHasProviderLink(level, cursor)) return true;
                }
            }
        }
        return false;
    }

    private static boolean routerHasProviderLink(Level level, BlockPos routerPos) {
        ArrayDeque<BlockPos> queue = new ArrayDeque<>();
        Set<BlockPos> visited = new HashSet<>();
        for (Direction direction : Direction.values()) queue.add(routerPos.relative(direction));

        int inspected = 0;
        while (!queue.isEmpty() && inspected++ < MAX_NODES) {
            BlockPos pos = queue.removeFirst();
            if (!level.hasChunkAt(pos) || !visited.add(pos)) continue;
            if (level.getBlockState(pos).is(PerafoneContent.INTERNET_NODE.get())) {
                if (PowerNetwork.isPowered(level, pos)) return true;
            } else if (level.getBlockState(pos).is(PerafoneContent.ETHERNET_CABLE.get())) {
                for (Direction direction : Direction.values()) queue.add(pos.relative(direction));
            }
        }
        return false;
    }

    public static boolean hasMonitor(Level level, BlockPos computer) {
        for (Direction direction : Direction.values()) {
            BlockPos neighbor = computer.relative(direction);
            if (level.hasChunkAt(neighbor) && level.getBlockState(neighbor).is(PerafoneContent.COMPUTER_MONITOR.get())) return true;
        }
        return false;
    }
}
