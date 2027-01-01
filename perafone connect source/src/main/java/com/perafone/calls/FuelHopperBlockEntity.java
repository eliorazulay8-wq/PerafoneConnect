package com.perafone.calls;

import net.minecraft.core.BlockPos;
import net.minecraft.core.NonNullList;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;

public final class FuelHopperBlockEntity extends BlockEntity {
    public static final int SLOT_COUNT = 27;
    private final NonNullList<ItemStack> items = NonNullList.withSize(SLOT_COUNT, ItemStack.EMPTY);

    public FuelHopperBlockEntity(BlockPos pos, BlockState state) {
        super(PerafoneContent.FUEL_HOPPER_ENTITY.get(), pos, state);
    }

    public int insertIronCoal(ItemStack source) {
        if (!source.is(PerafoneContent.IRON_COAL.get()) || source.isEmpty()) return 0;
        int remaining = source.getCount();
        for (int i = 0; i < items.size() && remaining > 0; i++) {
            ItemStack stored = items.get(i);
            if (!stored.isEmpty() && ItemStack.isSameItemSameComponents(stored, source)) {
                int added = Math.min(remaining, stored.getMaxStackSize() - stored.getCount());
                if (added > 0) {
                    stored.grow(added);
                    remaining -= added;
                }
            }
        }
        for (int i = 0; i < items.size() && remaining > 0; i++) {
            if (items.get(i).isEmpty()) {
                int added = Math.min(remaining, source.getMaxStackSize());
                items.set(i, new ItemStack(PerafoneContent.IRON_COAL.get(), added));
                remaining -= added;
            }
        }
        int inserted = source.getCount() - remaining;
        if (inserted > 0) {
            setChanged();
            sync();
        }
        return inserted;
    }

    public boolean takeOneIronCoal() {
        for (ItemStack stored : items) {
            if (!stored.isEmpty() && stored.is(PerafoneContent.IRON_COAL.get())) {
                stored.shrink(1);
                setChanged();
                sync();
                return true;
            }
        }
        return false;
    }

    public ItemStack extractIronCoal(int amount) {
        for (int i = 0; i < items.size(); i++) {
            ItemStack stored = items.get(i);
            if (!stored.isEmpty() && stored.is(PerafoneContent.IRON_COAL.get())) {
                ItemStack result = ContainerHelper.removeItem(items, i, Math.min(amount, stored.getCount()));
                if (!result.isEmpty()) {
                    setChanged();
                    sync();
                }
                return result;
            }
        }
        return ItemStack.EMPTY;
    }

    public int storedCount() {
        int total = 0;
        for (ItemStack stack : items) if (stack.is(PerafoneContent.IRON_COAL.get())) total += stack.getCount();
        return total;
    }

    private void sync() {
        if (level != null && !level.isClientSide) level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), 3);
    }

    @Override
    protected void saveAdditional(CompoundTag tag, net.minecraft.core.HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.put("Inventory", ContainerHelper.saveAllItems(new CompoundTag(), items, registries));
    }

    @Override
    protected void loadAdditional(CompoundTag tag, net.minecraft.core.HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        ContainerHelper.loadAllItems(tag.getCompound("Inventory"), items, registries);
    }

    @Override
    public CompoundTag getUpdateTag(net.minecraft.core.HolderLookup.Provider registries) {
        CompoundTag tag = super.getUpdateTag(registries);
        tag.put("Inventory", ContainerHelper.saveAllItems(new CompoundTag(), items, registries));
        return tag;
    }

    @Override
    public ClientboundBlockEntityDataPacket getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }
}
