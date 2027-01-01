/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.sun.jna.Callback
 *  com.sun.jna.Library
 *  com.sun.jna.Pointer
 *  com.sun.jna.ptr.IntByReference
 *  com.sun.jna.ptr.PointerByReference
 */
package dev.cinebloco.client.vlc;

import com.sun.jna.Callback;
import com.sun.jna.Library;
import com.sun.jna.Pointer;
import com.sun.jna.ptr.IntByReference;
import com.sun.jna.ptr.PointerByReference;

public interface LibVlc
extends Library {
    public static final int STATE_NOTHING = 0;
    public static final int STATE_OPENING = 1;
    public static final int STATE_BUFFERING = 2;
    public static final int STATE_PLAYING = 3;
    public static final int STATE_PAUSED = 4;
    public static final int STATE_STOPPED = 5;
    public static final int STATE_ENDED = 6;
    public static final int STATE_ERROR = 7;

    public Pointer libvlc_new(int var1, String[] var2);

    public void libvlc_release(Pointer var1);

    public String libvlc_get_version();

    public String libvlc_errmsg();

    public long libvlc_clock();

    public Pointer libvlc_media_new_location(Pointer var1, String var2);

    public void libvlc_media_add_option(Pointer var1, String var2);

    public void libvlc_media_release(Pointer var1);

    public Pointer libvlc_media_player_new_from_media(Pointer var1);

    public void libvlc_media_player_release(Pointer var1);

    public int libvlc_media_player_play(Pointer var1);

    public void libvlc_media_player_set_pause(Pointer var1, int var2);

    public void libvlc_media_player_stop(Pointer var1);

    public long libvlc_media_player_get_length(Pointer var1);

    public long libvlc_media_player_get_time(Pointer var1);

    public void libvlc_media_player_set_time(Pointer var1, long var2);

    public int libvlc_media_player_set_rate(Pointer var1, float var2);

    public int libvlc_media_player_get_state(Pointer var1);

    public int libvlc_media_player_is_seekable(Pointer var1);

    public int libvlc_video_get_track(Pointer var1);

    public int libvlc_video_set_track(Pointer var1, int var2);

    public void libvlc_video_set_callbacks(Pointer var1, LockCb var2, UnlockCb var3, DisplayCb var4, Pointer var5);

    public void libvlc_video_set_format_callbacks(Pointer var1, FormatCb var2, CleanupCb var3);

    public void libvlc_audio_set_callbacks(Pointer var1, AudioPlayCb var2, AudioPauseCb var3, AudioResumeCb var4, AudioFlushCb var5, AudioDrainCb var6, Pointer var7);

    public void libvlc_audio_set_format(Pointer var1, String var2, int var3, int var4);

    public static interface AudioDrainCb
    extends Callback {
        public void invoke(Pointer var1);
    }

    public static interface AudioFlushCb
    extends Callback {
        public void invoke(Pointer var1, long var2);
    }

    public static interface AudioResumeCb
    extends Callback {
        public void invoke(Pointer var1, long var2);
    }

    public static interface AudioPauseCb
    extends Callback {
        public void invoke(Pointer var1, long var2);
    }

    public static interface AudioPlayCb
    extends Callback {
        public void invoke(Pointer var1, Pointer var2, int var3, long var4);
    }

    public static interface CleanupCb
    extends Callback {
        public void invoke(Pointer var1);
    }

    public static interface FormatCb
    extends Callback {
        public int invoke(PointerByReference var1, Pointer var2, IntByReference var3, IntByReference var4, Pointer var5, Pointer var6);
    }

    public static interface DisplayCb
    extends Callback {
        public void invoke(Pointer var1, Pointer var2);
    }

    public static interface UnlockCb
    extends Callback {
        public void invoke(Pointer var1, Pointer var2, Pointer var3);
    }

    public static interface LockCb
    extends Callback {
        public Pointer invoke(Pointer var1, Pointer var2);
    }
}

