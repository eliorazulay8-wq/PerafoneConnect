/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  javax.annotation.Nullable
 *  net.minecraft.nbt.CompoundTag
 *  net.minecraft.network.FriendlyByteBuf
 *  net.minecraftforge.api.distmarker.Dist
 *  net.minecraftforge.fml.DistExecutor
 *  net.minecraftforge.network.NetworkEvent$Context
 */
package dev.cinebloco.net;

import dev.cinebloco.channel.Channel;
import dev.cinebloco.client.ClientChannels;
import java.util.function.Supplier;
import javax.annotation.Nullable;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.network.NetworkEvent;

public record S2CChannelSync(Op op, String id, @Nullable CompoundTag data) {
    public static S2CChannelSync reset() {
        return new S2CChannelSync(Op.RESET, "", null);
    }

    public static S2CChannelSync put(Channel c) {
        return new S2CChannelSync(Op.PUT, c.id, c.save(new CompoundTag()));
    }

    public static S2CChannelSync removed(String id) {
        return new S2CChannelSync(Op.REMOVE, id, null);
    }

    public static void encode(S2CChannelSync m, FriendlyByteBuf b) {
        b.writeByte(m.op.ordinal());
        b.m_130072_(m.id, 24);
        b.m_130079_(m.data);
    }

    public static S2CChannelSync decode(FriendlyByteBuf b) {
        byte op = b.readByte();
        Op o = op >= 0 && op < Op.values().length ? Op.values()[op] : Op.PUT;
        return new S2CChannelSync(o, b.m_130136_(24), b.m_130260_());
    }

    public static void handle(S2CChannelSync m, Supplier<NetworkEvent.Context> ctx) {
        DistExecutor.unsafeRunWhenOn((Dist)Dist.CLIENT, () -> () -> ClientChannels.apply(m));
    }

    public static enum Op {
        RESET,
        PUT,
        REMOVE;

    }
}

