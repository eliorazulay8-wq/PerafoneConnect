package com.perafone.calls;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

public final class PerafoneGeneratorBlockEntity extends BlockEntity {
    private static final int TICKS_PER_FUEL = 20 * 60;
    private static final int MAX_FUEL = TICKS_PER_FUEL * 10;
    private int fuelTicks;

    public PerafoneGeneratorBlockEntity(BlockPos pos, BlockState state) {
        super(PerafoneContent.POWER_GENERATOR_ENTITY.get(), pos, state);
    }

    public boolean addFuel() {
        if (fuelTicks >= MAX_FUEL) return false;
        fuelTicks = Math.min(MAX_FUEL, fuelTicks + TICKS_PER_FUEL);
        setChanged();
        sync();
        return true;
    }

    public boolean isGenerating() {
        return fuelTicks > 0;
    }

    public int fuelSeconds() {
        return fuelTicks / 20;
    }

    private void sync() {
        if (level != null && !level.isClientSide) {
            level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), 3);
        }
    }

    public static void serverTick(Level level, BlockPos pos, BlockState state, PerafoneGeneratorBlockEntity entity) {
        if (level.isClientSide || level.getGameTime() % 20 != 0) return;
        if (entity.fuelTicks <= 0) {
            if (entity.pullFuelFromHopper(level, pos)) entity.sync();
            return;
        }
        if (!PowerNetwork.hasActiveDemand(level, pos)) return;
        entity.fuelTicks = Math.max(0, entity.fuelTicks - 20);
        entity.setChanged();
        if (entity.fuelTicks == 0) {
            if (!entity.pullFuelFromHopper(level, pos)) PowerNetwork.turnOffUnpoweredLights(level, pos);
            entity.sync();
        } else if (entity.fuelTicks % 100 == 0) {
            entity.sync();
        }
    }

    private boolean pullFuelFromHopper(Level level, BlockPos pos) {
        for (Direction direction : Direction.values()) {
            BlockPos neighbor = pos.relative(direction);
            if (level.getBlockEntity(neighbor) instanceof FuelHopperBlockEntity hopper
                    && hopper.takeOneIronCoal() && addFuel()) return true;
        }
        return false;
    }

    @Override
    protected void saveAdditional(CompoundTag tag, net.minecraft.core.HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.putInt("FuelTicks", fuelTicks);
    }

    @Override
    protected void loadAdditional(CompoundTag tag, net.minecraft.core.HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        fuelTicks = Math.max(0, Math.min(MAX_FUEL, tag.getInt("FuelTicks")));
    }

    @Override
    public CompoundTag getUpdateTag(net.minecraft.core.HolderLookup.Provider registries) {
        CompoundTag tag = super.getUpdateTag(registries);
        tag.putInt("FuelTicks", fuelTicks);
        return tag;
    }

    @Override
    public ClientboundBlockEntityDataPacket getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }
}
