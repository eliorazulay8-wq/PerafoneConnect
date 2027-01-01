/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.nbt.CompoundTag
 *  net.minecraft.network.FriendlyByteBuf
 *  net.minecraftforge.api.distmarker.Dist
 *  net.minecraftforge.fml.DistExecutor
 *  net.minecraftforge.network.NetworkEvent$Context
 */
package dev.cinebloco.net;

import dev.cinebloco.client.ClientMp3s;
import java.util.function.Supplier;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.network.NetworkEvent;

public record S2CMp3Sync(int entityId, CompoundTag state) {
    public static void encode(S2CMp3Sync m, FriendlyByteBuf b) {
        b.m_130130_(m.entityId);
        b.m_130079_(m.state);
    }

    public static S2CMp3Sync decode(FriendlyByteBuf b) {
        int id = b.m_130242_();
        CompoundTag t = b.m_130260_();
        return new S2CMp3Sync(id, t == null ? new CompoundTag() : t);
    }

    public static void handle(S2CMp3Sync m, Supplier<NetworkEvent.Context> ctx) {
        DistExecutor.unsafeRunWhenOn((Dist)Dist.CLIENT, () -> () -> ClientMp3s.put(m.entityId, m.state));
    }
}

