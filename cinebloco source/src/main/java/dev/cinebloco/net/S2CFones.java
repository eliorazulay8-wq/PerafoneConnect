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

import dev.cinebloco.client.ClientFones;
import java.util.function.Supplier;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.network.NetworkEvent;

public record S2CFones(int entityId, boolean usando, boolean preto, int estilo) {
    public static void encode(S2CFones m, FriendlyByteBuf b) {
        b.m_130130_(m.entityId);
        b.writeBoolean(m.usando);
        b.writeBoolean(m.preto);
        b.writeByte(m.estilo);
    }

    public static S2CFones decode(FriendlyByteBuf b) {
        return new S2CFones(b.m_130242_(), b.readBoolean(), b.readBoolean(), b.readByte());
    }

    public static void handle(S2CFones m, Supplier<NetworkEvent.Context> ctx) {
        DistExecutor.unsafeRunWhenOn((Dist)Dist.CLIENT, () -> () -> ClientFones.set(m.entityId, m.usando, m.preto, m.estilo));
    }
}

