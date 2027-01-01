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

public record S2CFoco(int entityId, boolean ativo, boolean principal) {
    public static void encode(S2CFoco m, FriendlyByteBuf b) {
        b.m_130130_(m.entityId);
        b.writeBoolean(m.ativo);
        b.writeBoolean(m.principal);
    }

    public static S2CFoco decode(FriendlyByteBuf b) {
        return new S2CFoco(b.m_130242_(), b.readBoolean(), b.readBoolean());
    }

    public static void handle(S2CFoco m, Supplier<NetworkEvent.Context> ctx) {
        DistExecutor.unsafeRunWhenOn((Dist)Dist.CLIENT, () -> () -> MaoEstado.focoRemoto(m.entityId, m.ativo, m.principal));
    }
}

