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

import dev.cinebloco.client.ClientPolicy;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.network.NetworkEvent;

public record S2CPolicySync(boolean enabled, List<String> entries, int files, long maxFileBytes) {
    private static final int MAX_ENTRIES = 512;

    public static void encode(S2CPolicySync m, FriendlyByteBuf b) {
        b.writeBoolean(m.enabled);
        int n = Math.min(512, m.entries.size());
        b.m_130130_(n);
        for (int i = 0; i < n; ++i) {
            b.m_130072_(m.entries.get(i), 255);
        }
        b.writeByte(m.files);
        b.m_130103_(m.maxFileBytes);
    }

    public static S2CPolicySync decode(FriendlyByteBuf b) {
        boolean enabled = b.readBoolean();
        int n = Math.min(512, b.m_130242_());
        ArrayList<String> list = new ArrayList<String>(n);
        for (int i = 0; i < n; ++i) {
            list.add(b.m_130136_(255));
        }
        return new S2CPolicySync(enabled, list, b.readByte(), b.m_130258_());
    }

    public static void handle(S2CPolicySync m, Supplier<NetworkEvent.Context> ctx) {
        DistExecutor.unsafeRunWhenOn((Dist)Dist.CLIENT, () -> () -> ClientPolicy.update(m.enabled, m.entries, m.files, m.maxFileBytes));
    }
}

