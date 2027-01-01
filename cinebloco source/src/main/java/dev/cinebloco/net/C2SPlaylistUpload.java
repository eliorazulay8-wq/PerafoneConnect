/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.core.BlockPos
 *  net.minecraft.network.FriendlyByteBuf
 *  net.minecraft.server.level.ServerPlayer
 *  net.minecraft.world.InteractionHand
 *  net.minecraftforge.network.NetworkEvent$Context
 */
package dev.cinebloco.net;

import dev.cinebloco.net.S2CFeedback;
import dev.cinebloco.net.ServerGuard;
import dev.cinebloco.portable.PortableManager;
import dev.cinebloco.screen.MediaItem;
import dev.cinebloco.screen.MediaProgram;
import dev.cinebloco.screen.RepeatMode;
import dev.cinebloco.security.Permissions;
import dev.cinebloco.server.ChannelActions;
import dev.cinebloco.server.MediaRules;
import dev.cinebloco.server.PendriveActions;
import dev.cinebloco.server.PlaylistUploads;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;
import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraftforge.network.NetworkEvent;

public record C2SPlaylistUpload(BlockPos pos, String channel, long uploadId, int part, int parts, boolean shuffle, RepeatMode repeat, int slideSeconds, int playIndex, boolean quiet, int target, List<MediaItem> items) {
    public static final int MAX_PARTS = 64;
    public static final int TARGET_SCREEN = 0;
    public static final int TARGET_MP3 = 1;
    public static final int TARGET_PENDRIVE_MAIN = 2;
    public static final int TARGET_PENDRIVE_OFF = 3;

    public boolean mp3() {
        return this.target == 1;
    }

    public static void encode(C2SPlaylistUpload m, FriendlyByteBuf b) {
        b.m_130064_(m.pos);
        b.m_130072_(m.channel, 24);
        b.writeLong(m.uploadId);
        b.m_130130_(m.part);
        b.m_130130_(m.parts);
        b.writeBoolean(m.shuffle);
        b.writeByte(m.repeat.ordinal());
        b.m_130130_(m.slideSeconds);
        b.m_130130_(m.playIndex + 1);
        b.writeBoolean(m.quiet);
        b.writeByte(m.target);
        b.m_130130_(m.items.size());
        for (MediaItem it : m.items) {
            it.write(b);
        }
    }

    public static C2SPlaylistUpload decode(FriendlyByteBuf b) {
        BlockPos pos = b.m_130135_();
        String channel = b.m_130136_(24);
        long id = b.readLong();
        int part = b.m_130242_();
        int parts = b.m_130242_();
        boolean shuffle = b.readBoolean();
        RepeatMode repeat = RepeatMode.byIndex(b.readByte());
        int slide = b.m_130242_();
        int play = b.m_130242_() - 1;
        boolean quiet = b.readBoolean();
        byte target = b.readByte();
        int n = Math.min(500, b.m_130242_());
        ArrayList<MediaItem> items = new ArrayList<MediaItem>(n);
        for (int i = 0; i < n; ++i) {
            items.add(MediaItem.read(b));
        }
        return new C2SPlaylistUpload(pos, channel, id, part, parts, shuffle, repeat, slide, play, quiet, target, items);
    }

    public static void handle(C2SPlaylistUpload m, Supplier<NetworkEvent.Context> ctx) {
        ServerPlayer p = ctx.get().getSender();
        if (p == null || !ServerGuard.rateOk(p, ServerGuard.Rate.UPLOAD)) {
            return;
        }
        List<MediaItem> all = PlaylistUploads.accept(p, m.uploadId, m.part, m.parts, m.items);
        if (all == null) {
            return;
        }
        MediaProgram.Edit edit = new MediaProgram.Edit(all, m.shuffle, m.repeat, m.slideSeconds, m.playIndex);
        if (m.target == 2 || m.target == 3) {
            PendriveActions.write(p, m.target == 2 ? InteractionHand.MAIN_HAND : InteractionHand.OFF_HAND, all);
            return;
        }
        if (m.mp3()) {
            PortableManager.get(p.f_8924_).upload(p, edit, m.quiet);
            return;
        }
        ServerGuard.run(p, m.pos, Permissions.Need.VIEW, ServerGuard.Rate.EDIT, be -> {
            if (!m.channel.isEmpty()) {
                ChannelActions.edit(p, m.channel, edit, m.quiet);
                return;
            }
            if (!ServerGuard.allowed(p, be, Permissions.Need.EDIT)) {
                return;
            }
            MediaRules.Validated v = MediaRules.validate(edit.items(), p);
            if (!v.ok()) {
                S2CFeedback.send(p, false, "cinebloco.msg.item_bad", String.valueOf(v.errorIndex() + 1));
                return;
            }
            be.applyProgram(v.items(), edit);
            if (!m.quiet) {
                S2CFeedback.send(p, true, "cinebloco.msg.saved");
            }
        });
    }
}

