/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.network.FriendlyByteBuf
 *  net.minecraft.server.level.ServerPlayer
 *  net.minecraft.world.InteractionHand
 *  net.minecraftforge.network.NetworkEvent$Context
 *  net.minecraftforge.network.PacketDistributor
 */
package dev.cinebloco.net;

import dev.cinebloco.item.PhoneItem;
import dev.cinebloco.net.CBNetwork;
import dev.cinebloco.net.S2CFoco;
import dev.cinebloco.net.ServerGuard;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Supplier;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraftforge.network.NetworkEvent;
import net.minecraftforge.network.PacketDistributor;

public record C2SFoco(boolean ativo, boolean principal) {
    private static final Map<UUID, Boolean> FOCO = new ConcurrentHashMap<UUID, Boolean>();

    public static void encode(C2SFoco m, FriendlyByteBuf b) {
        b.writeBoolean(m.ativo);
        b.writeBoolean(m.principal);
    }

    public static C2SFoco decode(FriendlyByteBuf b) {
        return new C2SFoco(b.readBoolean(), b.readBoolean());
    }

    public static void handle(C2SFoco m, Supplier<NetworkEvent.Context> ctx) {
        Boolean antes;
        ServerPlayer p = ctx.get().getSender();
        if (p == null || !ServerGuard.rateOk(p, ServerGuard.Rate.INFO)) {
            return;
        }
        boolean ativo = m.ativo && PhoneItem.is(p.m_21120_(m.principal ? InteractionHand.MAIN_HAND : InteractionHand.OFF_HAND));
        if (!(ativo != ((antes = ativo ? FOCO.put(p.m_20148_(), m.principal) : FOCO.remove(p.m_20148_())) != null) || ativo && antes != m.principal)) {
            return;
        }
        CBNetwork.CHANNEL.send(PacketDistributor.TRACKING_ENTITY.with(() -> p), (Object)new S2CFoco(p.m_19879_(), ativo, m.principal));
    }

    public static void aoComecarAVer(ServerPlayer quem, ServerPlayer alvo) {
        Boolean principal = FOCO.get(alvo.m_20148_());
        if (principal != null) {
            CBNetwork.sendTo(quem, new S2CFoco(alvo.m_19879_(), true, principal));
        }
    }

    public static void esquecer(ServerPlayer p) {
        FOCO.remove(p.m_20148_());
    }
}

