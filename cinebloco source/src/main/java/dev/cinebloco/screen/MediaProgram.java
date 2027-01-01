/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  javax.annotation.Nullable
 *  net.minecraft.nbt.CompoundTag
 *  net.minecraft.nbt.ListTag
 *  net.minecraft.nbt.StringTag
 *  net.minecraft.nbt.Tag
 *  net.minecraft.network.FriendlyByteBuf
 *  net.minecraft.util.Mth
 *  net.minecraft.util.RandomSource
 */
package dev.cinebloco.screen;

import dev.cinebloco.screen.ControlAction;
import dev.cinebloco.screen.MediaItem;
import dev.cinebloco.screen.PlaybackClock;
import dev.cinebloco.screen.RepeatMode;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import javax.annotation.Nullable;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;

public final class MediaProgram {
    public static final int MAX_ITEMS = 500;
    public static final long MAX_DURATION_MS = 172800000L;
    public static final int MIN_SLIDE = 2;
    public static final int MAX_SLIDE = 600;
    private final List<MediaItem> items = new ArrayList<MediaItem>();
    private int index;
    private int upNext = -1;
    private boolean shuffle;
    private RepeatMode repeat = RepeatMode.TODOS;
    private int slideSeconds = 10;
    private PlaybackClock clock = new PlaybackClock();
    private int serial;
    private long durationMs;
    private boolean durationIsHint;
    private boolean image;
    private final RandomSource rng = RandomSource.m_216327_();

    @Nullable
    public MediaItem currentItem() {
        return this.index >= 0 && this.index < this.items.size() ? this.items.get(this.index) : null;
    }

    public String currentUrl() {
        MediaItem it = this.currentItem();
        return it == null ? "" : it.url();
    }

    public String currentTitle() {
        MediaItem it = this.currentItem();
        return it == null ? "" : it.title();
    }

    public boolean hasMedia() {
        return !this.currentUrl().isEmpty();
    }

    public List<MediaItem> items() {
        return Collections.unmodifiableList(this.items);
    }

    public List<String> playlist() {
        ArrayList<String> out = new ArrayList<String>(this.items.size());
        for (MediaItem it : this.items) {
            out.add(it.url());
        }
        return out;
    }

    public String urlAt(int i) {
        return i >= 0 && i < this.items.size() ? this.items.get(i).url() : "";
    }

    public int index() {
        return this.index;
    }

    public int upNext() {
        return this.upNext;
    }

    public int size() {
        return this.items.size();
    }

    public boolean shuffle() {
        return this.shuffle;
    }

    public RepeatMode repeat() {
        return this.repeat;
    }

    public int slideSeconds() {
        return this.slideSeconds;
    }

    public PlaybackClock clock() {
        return this.clock;
    }

    public int serial() {
        return this.serial;
    }

    public long durationMs() {
        return this.durationMs;
    }

    public boolean isImage() {
        return this.image;
    }

    public boolean loopsCurrent() {
        return this.repeat == RepeatMode.UM || this.repeat == RepeatMode.TODOS && this.items.size() <= 1;
    }

    public long effectiveDuration() {
        if (this.durationMs > 0L) {
            return this.durationMs;
        }
        if (this.image && this.items.size() > 1) {
            return (long)this.slideSeconds * 1000L;
        }
        return 0L;
    }

    public long position(long nowMs) {
        return this.clock.positionAt(nowMs, this.effectiveDuration(), this.loopsCurrent());
    }

    public void pause(long nowMs) {
        this.clock.pause(nowMs);
    }

    public void setItems(List<MediaItem> list, long nowMs) {
        String current = this.currentUrl();
        ArrayList<MediaItem> incoming = new ArrayList<MediaItem>(list);
        this.items.clear();
        for (MediaItem it : incoming) {
            if (it == null || it.url().isBlank() || this.items.size() >= 500) continue;
            this.items.add(it);
        }
        int keep = -1;
        for (int i = 0; i < this.items.size() && !current.isEmpty(); ++i) {
            if (!this.items.get(i).url().equals(current)) continue;
            keep = i;
            break;
        }
        if (keep >= 0) {
            this.index = keep;
            this.pickUpNext();
        } else {
            this.index = 0;
            this.newItem(nowMs);
        }
    }

    public void setPlaylist(List<String> urls, long nowMs) {
        ArrayList<MediaItem> list = new ArrayList<MediaItem>(urls.size());
        for (String u : urls) {
            list.add(MediaItem.of(u));
        }
        this.setItems(list, nowMs);
    }

    public void setShuffle(boolean shuffle) {
        this.shuffle = shuffle;
        this.pickUpNext();
    }

    public void setRepeat(RepeatMode repeat) {
        this.repeat = repeat == null ? RepeatMode.TODOS : repeat;
        this.pickUpNext();
    }

    public void setSlideSeconds(int s) {
        this.slideSeconds = Mth.m_14045_((int)s, (int)2, (int)600);
    }

    public void apply(List<MediaItem> validItems, Edit edit, long nowMs) {
        this.shuffle = edit.shuffle();
        this.repeat = edit.repeat() == null ? RepeatMode.TODOS : edit.repeat();
        this.setSlideSeconds(edit.slideSeconds());
        this.setItems(validItems, nowMs);
        int play = edit.playIndex();
        if (play >= 0 && play < this.items.size() && play != this.index) {
            this.jump(play, nowMs);
        }
        if (play >= 0 && play < this.items.size() && !this.clock.playing()) {
            this.clock.play(nowMs);
        }
    }

    public void startAt(long nowMs, long positionMs) {
        this.clock = PlaybackClock.of(nowMs, positionMs, true);
    }

    public boolean tick(long nowMs) {
        boolean last;
        if (!this.hasMedia()) {
            return false;
        }
        long dur = this.effectiveDuration();
        if (dur <= 0L) {
            return false;
        }
        if (this.loopsCurrent()) {
            this.clock.normalize(nowMs, dur, true);
            return false;
        }
        if (!this.clock.playing() || this.clock.positionAt(nowMs) < dur + 150L) {
            return false;
        }
        boolean bl = last = !this.shuffle && this.index >= this.items.size() - 1;
        if (this.repeat == RepeatMode.NENHUM && last) {
            this.clock.pause(nowMs);
            this.clock.seek(nowMs, dur);
            return true;
        }
        this.next(nowMs);
        return true;
    }

    public void next(long nowMs) {
        if (this.items.isEmpty()) {
            return;
        }
        this.index = this.upNext >= 0 && this.upNext < this.items.size() && this.upNext != this.index ? this.upNext : this.computeNext();
        this.newItem(nowMs);
    }

    public void prev(long nowMs) {
        if (this.items.isEmpty()) {
            return;
        }
        if (this.items.size() == 1 || this.clock.positionAt(nowMs) > 3000L) {
            this.clock.restart(nowMs);
            this.clock.play(nowMs);
            return;
        }
        this.index = (this.index - 1 + this.items.size()) % this.items.size();
        this.newItem(nowMs);
    }

    public void jump(int i, long nowMs) {
        if (i >= 0 && i < this.items.size()) {
            this.index = i;
            this.newItem(nowMs);
        }
    }

    public void control(ControlAction action, long value, long nowMs) {
        long dur = this.effectiveDuration();
        long pos = this.position(nowMs);
        switch (action) {
            case PLAY: {
                if (this.atEnd(nowMs)) {
                    this.clock.restart(nowMs);
                }
                this.clock.play(nowMs);
                break;
            }
            case PAUSE: {
                this.clock.pause(nowMs);
                break;
            }
            case TOGGLE: {
                if (this.clock.playing()) {
                    this.clock.pause(nowMs);
                    break;
                }
                this.control(ControlAction.PLAY, 0L, nowMs);
                break;
            }
            case STOP: {
                this.clock.pause(nowMs);
                this.clock.seek(nowMs, 0L);
                break;
            }
            case RESTART: {
                this.clock.restart(nowMs);
                this.clock.play(nowMs);
                break;
            }
            case SEEK: {
                this.clock.seek(nowMs, MediaProgram.clampPos(value, dur));
                break;
            }
            case SKIP: {
                this.clock.seek(nowMs, MediaProgram.clampPos(pos + value, dur));
                break;
            }
            case NEXT: {
                this.next(nowMs);
                break;
            }
            case PREV: {
                this.prev(nowMs);
                break;
            }
            case JUMP: {
                this.jump((int)value, nowMs);
                break;
            }
            case REPEAT: {
                this.setRepeat(this.repeat.next());
                break;
            }
            case SHUFFLE: {
                this.setShuffle(!this.shuffle);
                break;
            }
        }
    }

    public boolean reportDuration(int serial, long ms, boolean isImage) {
        if (serial != this.serial || this.image) {
            return false;
        }
        if (this.durationMs > 0L && !this.durationIsHint) {
            return false;
        }
        if (isImage) {
            this.image = true;
            this.durationMs = 0L;
            this.durationIsHint = false;
            return true;
        }
        if (ms <= 0L || ms > 172800000L) {
            return false;
        }
        this.durationMs = ms;
        this.durationIsHint = false;
        return true;
    }

    public boolean finished(long nowMs) {
        return this.hasMedia() && !this.shuffle && this.index >= this.items.size() - 1 && !this.clock.playing() && this.atEnd(nowMs);
    }

    private boolean atEnd(long nowMs) {
        long d = this.effectiveDuration();
        return !this.loopsCurrent() && d > 0L && this.clock.positionAt(nowMs) >= d;
    }

    private static long clampPos(long p, long dur) {
        long max = dur > 0L ? dur : 0x1FFFFFFFFFFFFFFFL;
        return Math.max(0L, Math.min(max, p));
    }

    private int computeNext() {
        if (this.items.isEmpty()) {
            return 0;
        }
        if (this.shuffle && this.items.size() > 1) {
            int n = this.rng.m_188503_(this.items.size() - 1);
            return n >= this.index ? n + 1 : n;
        }
        return (this.index + 1) % this.items.size();
    }

    private void pickUpNext() {
        this.upNext = this.items.size() <= 1 || this.repeat == RepeatMode.UM || this.repeat == RepeatMode.NENHUM && !this.shuffle && this.index >= this.items.size() - 1 ? -1 : this.computeNext();
    }

    private void newItem(long nowMs) {
        ++this.serial;
        MediaItem it = this.currentItem();
        this.durationMs = it == null ? 0L : it.hintMs();
        this.durationIsHint = this.durationMs > 0L;
        this.image = false;
        this.clock = new PlaybackClock();
        this.clock.restart(nowMs);
        this.pickUpNext();
    }

    public CompoundTag save(CompoundTag t) {
        ListTag urls = new ListTag();
        ListTag titles = new ListTag();
        ListTag thumbs = new ListTag();
        ListTag sources = new ListTag();
        long[] hints = new long[this.items.size()];
        boolean anyTitle = false;
        boolean anyHint = false;
        boolean anyThumb = false;
        boolean anySource = false;
        for (int i = 0; i < this.items.size(); ++i) {
            MediaItem it = this.items.get(i);
            urls.add((Object)StringTag.m_129297_((String)it.url()));
            titles.add((Object)StringTag.m_129297_((String)it.title()));
            thumbs.add((Object)StringTag.m_129297_((String)it.thumb()));
            sources.add((Object)StringTag.m_129297_((String)it.source()));
            hints[i] = it.hintMs();
            anyTitle |= !it.title().isEmpty();
            anyHint |= it.hintMs() > 0L;
            anyThumb |= !it.thumb().isEmpty();
            anySource |= !it.source().isEmpty();
        }
        t.m_128365_("list", (Tag)urls);
        if (anyTitle) {
            t.m_128365_("titles", (Tag)titles);
        }
        if (anyHint) {
            t.m_128388_("hints", hints);
        }
        if (anyThumb) {
            t.m_128365_("thumbs", (Tag)thumbs);
        }
        if (anySource) {
            t.m_128365_("sources", (Tag)sources);
        }
        t.m_128405_("idx", this.index);
        t.m_128405_("next", this.upNext);
        t.m_128379_("shuffle", this.shuffle);
        t.m_128344_("repeat", (byte)this.repeat.ordinal());
        t.m_128405_("slide", this.slideSeconds);
        t.m_128365_("clock", (Tag)this.clock.save(new CompoundTag()));
        t.m_128405_("serial", this.serial);
        t.m_128356_("duration", this.durationMs);
        if (this.durationIsHint) {
            t.m_128379_("hint", true);
        }
        t.m_128379_("image", this.image);
        return t;
    }

    public MediaProgram load(CompoundTag t) {
        this.items.clear();
        ListTag urls = t.m_128437_("list", 8);
        ListTag titles = t.m_128437_("titles", 8);
        ListTag thumbs = t.m_128437_("thumbs", 8);
        ListTag sources = t.m_128437_("sources", 8);
        long[] hints = t.m_128467_("hints");
        for (int i = 0; i < urls.size() && this.items.size() < 500; ++i) {
            String u = urls.m_128778_(i);
            if (u.isBlank()) continue;
            this.items.add(new MediaItem(u, i < titles.size() ? titles.m_128778_(i) : "", i < hints.length ? hints[i] : 0L, i < thumbs.size() ? thumbs.m_128778_(i) : "", i < sources.size() ? sources.m_128778_(i) : ""));
        }
        this.index = Mth.m_14045_((int)t.m_128451_("idx"), (int)0, (int)Math.max(0, this.items.size() - 1));
        int n = this.upNext = t.m_128441_("next") ? t.m_128451_("next") : -1;
        if (this.upNext >= this.items.size()) {
            this.upNext = -1;
        }
        this.shuffle = t.m_128471_("shuffle");
        this.repeat = t.m_128441_("repeat") ? RepeatMode.byIndex(t.m_128445_("repeat")) : RepeatMode.TODOS;
        this.slideSeconds = t.m_128441_("slide") ? Mth.m_14045_((int)t.m_128451_("slide"), (int)2, (int)600) : 10;
        this.clock = t.m_128441_("clock") ? new PlaybackClock().load(t.m_128469_("clock")) : new PlaybackClock();
        this.serial = t.m_128451_("serial");
        this.durationMs = Math.max(0L, Math.min(172800000L, t.m_128454_("duration")));
        this.durationIsHint = t.m_128471_("hint");
        this.image = t.m_128471_("image");
        return this;
    }

    public MediaProgram copy() {
        return new MediaProgram().load(this.save(new CompoundTag()));
    }

    public static MediaProgram single(MediaItem item, RepeatMode repeat, long nowMs) {
        MediaProgram p = new MediaProgram();
        p.repeat = repeat;
        p.setItems(item == null || item.url().isBlank() ? List.of() : List.of(item), nowMs);
        return p;
    }

    public static MediaProgram restored(List<String> urls, int index, RepeatMode repeat, PlaybackClock clock, int serial, long durationMs, long nowMs) {
        MediaProgram p = new MediaProgram();
        p.repeat = repeat == null ? RepeatMode.TODOS : repeat;
        p.setPlaylist(urls, nowMs);
        p.index = Mth.m_14045_((int)index, (int)0, (int)Math.max(0, p.items.size() - 1));
        p.clock = clock;
        p.serial = serial;
        p.durationMs = Math.max(0L, Math.min(172800000L, durationMs));
        p.durationIsHint = false;
        p.pickUpNext();
        return p;
    }

    public record Edit(List<MediaItem> items, boolean shuffle, RepeatMode repeat, int slideSeconds, int playIndex) {
        public Edit(List<MediaItem> items, boolean shuffle, RepeatMode repeat, int slideSeconds) {
            this(items, shuffle, repeat, slideSeconds, -1);
        }

        public void write(FriendlyByteBuf b) {
            int n = Math.min(500, this.items.size());
            b.m_130130_(n);
            for (int i = 0; i < n; ++i) {
                this.items.get(i).write(b);
            }
            b.writeBoolean(this.shuffle);
            b.writeByte(this.repeat.ordinal());
            b.m_130130_(this.slideSeconds);
            b.m_130130_(this.playIndex + 1);
        }

        public static Edit read(FriendlyByteBuf b) {
            int n = Math.min(500, b.m_130242_());
            ArrayList<MediaItem> list = new ArrayList<MediaItem>(n);
            for (int i = 0; i < n; ++i) {
                list.add(MediaItem.read(b));
            }
            return new Edit(list, b.readBoolean(), RepeatMode.byIndex(b.readByte()), b.m_130242_(), b.m_130242_() - 1);
        }

        public static Edit of(MediaProgram p) {
            return new Edit(new ArrayList<MediaItem>(p.items), p.shuffle, p.repeat, p.slideSeconds);
        }
    }
}

