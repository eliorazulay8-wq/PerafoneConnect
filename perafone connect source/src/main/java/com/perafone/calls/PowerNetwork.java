package com.perafone.calls;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.server.level.ServerLevel;

import java.util.ArrayDeque;
import java.util.HashSet;
import java.util.Set;

public final class PowerNetwork {
    private static final int MAX_NODES = 256;

    private PowerNetwork() { }

    public static boolean isPowered(Level level, BlockPos consumer) {
        ArrayDeque<BlockPos> queue = new ArrayDeque<>();
        Set<BlockPos> visited = new HashSet<>();
        for (Direction direction : Direction.values()) queue.add(consumer.relative(direction));

        int inspected = 0;
        while (!queue.isEmpty() && inspected++ < MAX_NODES) {
            BlockPos pos = queue.removeFirst();
            if (!level.hasChunkAt(pos) || !visited.add(pos)) continue;
            if (level.getBlockState(pos).is(PerafoneContent.POWER_GENERATOR.get())) {
                BlockEntity blockEntity = level.getBlockEntity(pos);
                if (blockEntity instanceof PerafoneGeneratorBlockEntity generator && generator.isGenerating()) return true;
                continue;
            }
            if (!level.getBlockState(pos).is(PerafoneContent.POWER_CABLE.get())
                    && !level.getBlockState(pos).is(PerafoneContent.WALL_OUTLET.get())) continue;
            for (Direction direction : Direction.values()) queue.add(pos.relative(direction));
        }
        return false;
    }

    public static boolean hasActiveDemand(Level level, BlockPos generatorPos) {
        ArrayDeque<BlockPos> queue = new ArrayDeque<>();
        Set<BlockPos> visited = new HashSet<>();
        for (Direction direction : Direction.values()) queue.add(generatorPos.relative(direction));

        int inspected = 0;
        while (!queue.isEmpty() && inspected++ < MAX_NODES) {
            BlockPos pos = queue.removeFirst();
            if (!level.hasChunkAt(pos) || !visited.add(pos)) continue;
            if (isActiveConsumer(level, pos)) return true;
            if (!isWire(level, pos)) continue;
            for (Direction direction : Direction.values()) queue.add(pos.relative(direction));
        }
        return false;
    }

    public static void turnOffUnpoweredLights(Level level, BlockPos generatorPos) {
        ArrayDeque<BlockPos> queue = new ArrayDeque<>();
        Set<BlockPos> visited = new HashSet<>();
        for (Direction direction : Direction.values()) queue.add(generatorPos.relative(direction));

        int inspected = 0;
        while (!queue.isEmpty() && inspected++ < MAX_NODES) {
            BlockPos pos = queue.removeFirst();
            if (!level.hasChunkAt(pos) || !visited.add(pos)) continue;
            var state = level.getBlockState(pos);
            if (state.getBlock() instanceof SmartHomeBlock && state.getValue(SmartHomeBlock.ACTIVE) && !isPowered(level,pos)) level.setBlock(pos,state.setValue(SmartHomeBlock.ACTIVE,false),3);
            if (state.is(PerafoneContent.CEILING_LIGHT.get()) && state.getValue(CeilingLightBlock.LIT)
                    && !isPowered(level, pos)) {
                level.setBlock(pos, state.setValue(CeilingLightBlock.LIT, false), 3);
            }
            if (!isWire(level, pos)) continue;
            for (Direction direction : Direction.values()) queue.add(pos.relative(direction));
        }
    }

    private static boolean isActiveConsumer(Level level, BlockPos pos) {
        var state = level.getBlockState(pos);
        if (state.getBlock() instanceof SmartHomeBlock) return true;
        if (PerafoneContent.chargingBlock(state)) return BatteryManager.hasActiveChargeAt(level, pos);
        if (state.is(PerafoneContent.CELL_TOWER.get()) || state.is(PerafoneContent.HOME_ROUTER.get()) || state.is(PerafoneContent.INTERNET_NODE.get())) return true;
        if (state.is(PerafoneContent.CEILING_LIGHT.get())) return state.getValue(CeilingLightBlock.LIT);
        if (state.is(PerafoneContent.OFFICE_PC.get()) || state.is(PerafoneContent.GAMING_PC.get())) {
            return PerafoneCalls.isComputerInUse(level, pos);
        }
        return false;
    }

    private static boolean isWire(Level level, BlockPos pos) {
        return level.getBlockState(pos).is(PerafoneContent.POWER_CABLE.get())
                || level.getBlockState(pos).is(PerafoneContent.WALL_OUTLET.get());
    }
}
