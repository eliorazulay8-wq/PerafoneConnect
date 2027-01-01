/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.core.BlockPos
 *  net.minecraft.network.FriendlyByteBuf
 *  net.minecraft.server.level.ServerPlayer
 *  net.minecraftforge.network.NetworkEvent$Context
 */
package dev.cinebloco.net;

import dev.cinebloco.block.TapeActions;
import dev.cinebloco.net.ServerGuard;
import dev.cinebloco.security.Permissions;
import java.util.function.Supplier;
import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.NetworkEvent;

public record C2STapeOp(BlockPos pos, int op, int value) {
    public static final int EJECT = 0;
    public static final int USB_PLAY = 1;
    public static final int USB_RESUME = 2;
    public static final int USB_MENU = 3;
    public static final int USB_PAGE = 4;

    public C2STapeOp(BlockPos pos) {
        this(pos, 0, 0);
    }

    public static void encode(C2STapeOp m, FriendlyByteBuf b) {
        b.m_130064_(m.pos);
        b.writeByte(m.op);
        b.m_130130_(m.value);
    }

    public static C2STapeOp decode(FriendlyByteBuf b) {
        return new C2STapeOp(b.m_130135_(), b.readByte(), b.m_130242_());
    }

    public static void handle(C2STapeOp m, Supplier<NetworkEvent.Context> ctx) {
        ServerPlayer p = ctx.get().getSender();
        if (m.op == 0) {
            ServerGuard.run(p, m.pos, Permissions.Need.VIEW, ServerGuard.Rate.EDIT, be -> TapeActions.eject(p, be));
        } else {
            ServerGuard.run(p, m.pos, Permissions.Need.CONTROL, ServerGuard.Rate.CONTROL, be -> TapeActions.usb(p, be, m.op, m.value));
        }
    }
}

