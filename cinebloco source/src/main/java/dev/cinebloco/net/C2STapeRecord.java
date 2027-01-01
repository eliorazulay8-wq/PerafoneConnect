/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.network.FriendlyByteBuf
 *  net.minecraft.server.level.ServerPlayer
 *  net.minecraft.world.InteractionHand
 *  net.minecraft.world.item.ItemStack
 *  net.minecraftforge.network.NetworkEvent$Context
 */
package dev.cinebloco.net;

import dev.cinebloco.item.TapeItem;
import dev.cinebloco.net.S2CFeedback;
import dev.cinebloco.net.ServerGuard;
import dev.cinebloco.security.UrlPolicy;
import dev.cinebloco.server.MediaRules;
import java.util.function.Supplier;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.network.NetworkEvent;

public record C2STapeRecord(InteractionHand hand, String title, String url) {
    public static void encode(C2STapeRecord m, FriendlyByteBuf b) {
        b.m_130068_((Enum)m.hand);
        b.m_130072_(m.title, 32);
        b.m_130072_(m.url, 2048);
    }

    public static C2STapeRecord decode(FriendlyByteBuf b) {
        return new C2STapeRecord((InteractionHand)b.m_130066_(InteractionHand.class), b.m_130136_(32), b.m_130136_(2048));
    }

    public static void handle(C2STapeRecord m, Supplier<NetworkEvent.Context> ctx) {
        ServerPlayer p = ctx.get().getSender();
        if (p == null || !p.m_6084_() || p.m_5833_() || !ServerGuard.rateOk(p, ServerGuard.Rate.EDIT)) {
            return;
        }
        ItemStack held = p.m_21120_(m.hand);
        if (!(held.m_41720_() instanceof TapeItem)) {
            return;
        }
        String url = m.url.strip();
        if (url.isEmpty()) {
            ItemStack one = C2STapeRecord.takeOne(held);
            TapeItem.erase(one);
            C2STapeRecord.giveBack(p, held, one);
            S2CFeedback.send(p, true, "cinebloco.tape.erased");
            return;
        }
        UrlPolicy.Check c = MediaRules.check(url, p);
        if (c.status() != UrlPolicy.Status.OK) {
            S2CFeedback.send(p, false, (String)(c.status() == UrlPolicy.Status.NOT_ALLOWED ? c.status().key + ".fita" : c.status().key));
            return;
        }
        ItemStack one = C2STapeRecord.takeOne(held);
        TapeItem.record(one, c.url(), C2STapeRecord.cleanTitle(m.title));
        C2STapeRecord.giveBack(p, held, one);
        S2CFeedback.send(p, true, "cinebloco.tape.recorded");
    }

    private static ItemStack takeOne(ItemStack held) {
        return held.m_41613_() > 1 ? held.m_41620_(1) : held;
    }

    private static void giveBack(ServerPlayer p, ItemStack held, ItemStack one) {
        if (one != held && !p.m_150109_().m_36054_(one)) {
            p.m_36176_(one, false);
        }
    }

    static String cleanTitle(String raw) {
        StringBuilder b = new StringBuilder();
        for (char ch : (raw == null ? "" : raw).toCharArray()) {
            if (ch == '\u00a7' || Character.isISOControl(ch)) continue;
            b.append(ch);
        }
        String s = b.toString().strip();
        return s.length() > 32 ? s.substring(0, 32) : s;
    }
}

