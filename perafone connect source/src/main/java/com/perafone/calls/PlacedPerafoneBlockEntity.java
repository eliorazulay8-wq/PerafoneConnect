package com.perafone.calls;

import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

import java.util.UUID;

public final class PlacedPerafoneBlockEntity extends BlockEntity {
    private UUID owner;
    private net.minecraft.world.item.ItemStack phone=net.minecraft.world.item.ItemStack.EMPTY;
    public net.minecraft.world.item.ItemStack phone(){return phone;}
    public void setPhone(net.minecraft.world.item.ItemStack stack){phone=stack.copyWithCount(1);setChanged();}

    public PlacedPerafoneBlockEntity(BlockPos pos, BlockState state) {
        super(PerafoneContent.PLACED_PHONE_ENTITY.get(), pos, state);
    }

    public UUID getOwner() {
        return owner;
    }

    public void setOwner(UUID owner) {
        this.owner = owner;
        setChanged();
    }

    @Override
    protected void saveAdditional(CompoundTag tag, net.minecraft.core.HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        if (owner != null) tag.putUUID("Owner", owner);
        if(!phone.isEmpty())tag.put("Phone",phone.save(registries));
    }

    @Override
    protected void loadAdditional(CompoundTag tag, net.minecraft.core.HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        owner = tag.hasUUID("Owner") ? tag.getUUID("Owner") : null;
        phone=net.minecraft.world.item.ItemStack.parseOptional(registries,tag.getCompound("Phone"));
    }
}
