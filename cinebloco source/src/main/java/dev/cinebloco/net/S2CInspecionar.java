/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.network.FriendlyByteBuf
 *  net.minecraftforge.api.distmarker.Dist
 *  net.minecraftforge.fml.DistExecutor
 *  net.minecraftforge.network.NetworkEvent$Context
 */
package dev.cinebloco.net;

import dev.cinebloco.client.mao.MaoEstado;
import java.util.function.Supplier;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.network.NetworkEvent;

public record S2CInspecionar(int entityId, boolean principal, int variacao) {
    public static void encode(S2CInspecionar m, FriendlyByteBuf b) {
        b.m_130130_(m.entityId);
        b.writeBoolean(m.principal);
        b.writeByte(m.variacao);
    }

    public static S2CInspecionar decode(FriendlyByteBuf b) {
        return new S2CInspecionar(b.m_130242_(), b.readBoolean(), Math.max(0, Math.min(15, b.readByte())));
    }

    public static void handle(S2CInspecionar m, Supplier<NetworkEvent.Context> ctx) {
        DistExecutor.unsafeRunWhenOn((Dist)Dist.CLIENT, () -> () -> MaoEstado.inspecaoRemota(m.entityId, m.principal, m.variacao));
    }
}

