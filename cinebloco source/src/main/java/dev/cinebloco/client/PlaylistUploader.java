/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.core.BlockPos
 *  net.minecraft.world.InteractionHand
 */
package dev.cinebloco.client;

import dev.cinebloco.net.C2SPlaylistUpload;
import dev.cinebloco.net.CBNetwork;
import dev.cinebloco.screen.MediaItem;
import dev.cinebloco.screen.MediaProgram;
import dev.cinebloco.screen.RepeatMode;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;
import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionHand;

public final class PlaylistUploader {
    private static final int PART_BYTES = 28000;

    private PlaylistUploader() {
    }

    public static void send(BlockPos pos, String channel, MediaProgram.Edit edit) {
        PlaylistUploader.send(pos, channel, edit, false);
    }

    public static void send(BlockPos pos, String channel, MediaProgram.Edit edit, boolean quiet) {
        PlaylistUploader.send(pos, channel, edit, quiet, 0);
    }

    public static void sendMp3(MediaProgram.Edit edit, boolean quiet) {
        PlaylistUploader.send(BlockPos.f_121853_, "", edit, quiet, 1);
    }

    public static void sendPendrive(InteractionHand hand, List<MediaItem> items) {
        PlaylistUploader.send(BlockPos.f_121853_, "", new MediaProgram.Edit(items, false, RepeatMode.TODOS, 10), true, hand == InteractionHand.MAIN_HAND ? 2 : 3);
    }

    private static void send(BlockPos pos, String channel, MediaProgram.Edit edit, boolean quiet, int target) {
        ArrayList parts = new ArrayList();
        ArrayList<MediaItem> cur = new ArrayList<MediaItem>();
        int bytes = 0;
        for (MediaItem it : edit.items()) {
            int sz = it.wireSize();
            if (!cur.isEmpty() && bytes + sz > 28000) {
                parts.add(cur);
                cur = new ArrayList();
                bytes = 0;
            }
            cur.add(it);
            bytes += sz;
        }
        parts.add(cur);
        long id = ThreadLocalRandom.current().nextLong();
        for (int i = 0; i < parts.size(); ++i) {
            CBNetwork.sendToServer(new C2SPlaylistUpload(pos, channel, id, i, parts.size(), edit.shuffle(), edit.repeat(), edit.slideSeconds(), edit.playIndex(), quiet, target, (List)parts.get(i)));
        }
    }
}

