/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  javax.annotation.Nullable
 *  net.minecraft.nbt.CompoundTag
 *  net.minecraft.nbt.ListTag
 *  net.minecraft.nbt.Tag
 *  net.minecraft.server.MinecraftServer
 *  net.minecraft.server.level.ServerPlayer
 *  net.minecraft.util.Mth
 *  net.minecraft.world.entity.LivingEntity
 *  net.minecraft.world.item.ItemStack
 *  net.minecraft.world.level.saveddata.SavedData
 *  net.minecraftforge.network.PacketDistributor
 */
package dev.cinebloco.portable;

import dev.cinebloco.item.Mp3Item;
import dev.cinebloco.net.CBNetwork;
import dev.cinebloco.net.S2CFeedback;
import dev.cinebloco.net.S2CFones;
import dev.cinebloco.net.S2CMp3Stop;
import dev.cinebloco.net.S2CMp3Sync;
import dev.cinebloco.portable.CuriosCompat;
import dev.cinebloco.portable.Mp3State;
import dev.cinebloco.screen.ControlAction;
import dev.cinebloco.screen.MediaProgram;
import dev.cinebloco.server.MediaRules;
import dev.cinebloco.server.ServerClock;
import java.util.Collection;
import java.util.Comparator;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;
import javax.annotation.Nullable;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraftforge.network.PacketDistributor;

public final class PortableManager
extends SavedData {
    private static final String FILE = "cinebloco_mp3";
    public static final int MAX_STATES = 512;
    private final Map<UUID, Mp3State> states = new LinkedHashMap<UUID, Mp3State>();
    private final Map<UUID, UUID> active = new HashMap<UUID, UUID>();
    private final Map<UUID, Integer> fones = new HashMap<UUID, Integer>();

    public static PortableManager get(MinecraftServer server) {
        return (PortableManager)server.m_129783_().m_8895_().m_164861_(PortableManager::load, PortableManager::new, FILE);
    }

    @Nullable
    public Mp3State active(ServerPlayer p) {
        UUID id = this.active.get(p.m_20148_());
        return id == null ? null : this.states.get(id);
    }

    @Nullable
    public Mp3State get(UUID id) {
        return this.states.get(id);
    }

    public void tick(MinecraftServer server) {
        long now = ServerClock.now();
        List players = server.m_6846_().m_11314_();
        LinkedHashMap<ServerPlayer, ItemStack> found = new LinkedHashMap<ServerPlayer, ItemStack>();
        for (ServerPlayer p : players) {
            ItemStack s = this.pick(p);
            if (s == null) continue;
            found.put(p, s);
        }
        HashMap<UUID, ServerPlayer> claimed = new HashMap<UUID, ServerPlayer>();
        for (Map.Entry e : found.entrySet()) {
            UUID id = Mp3Item.id((ItemStack)e.getValue());
            if (id == null || !id.equals(this.active.get(((ServerPlayer)e.getKey()).m_20148_()))) continue;
            claimed.put(id, (ServerPlayer)e.getKey());
        }
        for (ServerPlayer p : players) {
            Mp3State st;
            ItemStack s = (ItemStack)found.get(p);
            UUID id = s == null ? null : this.identify(p, s, claimed);
            UUID prev = this.active.get(p.m_20148_());
            if (!Objects.equals(prev, id)) {
                if (prev != null) {
                    this.release(p, prev, now);
                }
                if (id != null) {
                    this.acquire(p, id, now);
                }
            }
            if (id != null && (st = this.states.get(id)) != null && st.program.tick(now)) {
                this.changed(p, st);
            }
            this.fones(p, id == null ? null : this.states.get(id), s);
        }
    }

    private void fones(ServerPlayer p, @Nullable Mp3State st, @Nullable ItemStack s) {
        boolean usando;
        boolean bl = usando = st != null && !st.speaker && !p.m_5833_() && st.program.hasMedia() && st.program.clock().playing();
        int agora = usando ? 1 + (s != null && Mp3Item.preto(s) ? 1 : 0) + 2 * st.fone : 0;
        Integer antes = this.fones.get(p.m_20148_());
        if ((antes == null ? 0 : antes) == agora) {
            return;
        }
        if (agora == 0) {
            this.fones.remove(p.m_20148_());
        } else {
            this.fones.put(p.m_20148_(), agora);
        }
        CBNetwork.CHANNEL.send(PacketDistributor.TRACKING_ENTITY_AND_SELF.with(() -> p), (Object)PortableManager.fonesDe(p.m_19879_(), agora));
    }

    private static S2CFones fonesDe(int entityId, int codigo) {
        return codigo == 0 ? new S2CFones(entityId, false, false, 0) : new S2CFones(entityId, true, (codigo - 1) % 2 == 1, (codigo - 1) / 2);
    }

    @Nullable
    private ItemStack pick(ServerPlayer p) {
        if (p.m_5833_()) {
            return null;
        }
        ItemStack main = p.m_21205_();
        ItemStack off = p.m_21206_();
        if (Mp3Item.is(main)) {
            return main;
        }
        if (Mp3Item.is(off)) {
            return off;
        }
        UUID prev = this.active.get(p.m_20148_());
        ItemStack carried = p.f_36096_.m_142621_();
        if (prev != null && Mp3Item.is(carried) && prev.equals(Mp3Item.id(carried))) {
            return carried;
        }
        ItemStack first = null;
        for (List list : List.of(CuriosCompat.equipped((LivingEntity)p), p.m_150109_().f_35974_)) {
            for (ItemStack s : list) {
                if (!Mp3Item.is(s)) continue;
                if (prev != null && prev.equals(Mp3Item.id(s))) {
                    return s;
                }
                if (first != null) continue;
                first = s;
            }
        }
        return first;
    }

    private UUID identify(ServerPlayer p, ItemStack s, Map<UUID, ServerPlayer> claimed) {
        Mp3State st;
        UUID id = Mp3Item.id(s);
        Mp3State mp3State = st = id == null ? null : this.states.get(id);
        if (st == null) {
            st = new Mp3State(id != null ? id : UUID.randomUUID());
            this.put(st);
            Mp3Item.setId(s, st.id);
        } else {
            ServerPlayer owner = claimed.get(st.id);
            if (owner != null && owner != p) {
                Mp3State copy = st.copy(UUID.randomUUID());
                copy.program.pause(ServerClock.now());
                this.put(copy);
                Mp3Item.setId(s, copy.id);
                st = copy;
            }
        }
        claimed.put(st.id, p);
        return st.id;
    }

    private void acquire(ServerPlayer p, UUID id, long now) {
        Mp3State st = this.states.get(id);
        if (st == null) {
            return;
        }
        this.active.put(p.m_20148_(), id);
        st.lastUsed = System.currentTimeMillis();
        if (st.autoPaused) {
            st.autoPaused = false;
            if (st.program.hasMedia()) {
                st.program.control(ControlAction.PLAY, 0L, now);
            }
        }
        this.m_77762_();
        this.send(p, st);
    }

    private void release(ServerPlayer p, UUID id, long now) {
        this.active.remove(p.m_20148_());
        Mp3State st = this.states.get(id);
        if (st != null && st.program.clock().playing()) {
            st.program.pause(now);
            st.autoPaused = true;
            this.m_77762_();
        }
        CBNetwork.CHANNEL.send(PacketDistributor.TRACKING_ENTITY_AND_SELF.with(() -> p), (Object)new S2CMp3Stop(p.m_19879_()));
        this.fones(p, null, null);
    }

    public void control(ServerPlayer p, ControlAction a, long value) {
        Mp3State st = this.active(p);
        if (st == null) {
            S2CFeedback.send(p, false, "cinebloco.mp3.none");
            return;
        }
        switch (a) {
            case VOLUME: {
                st.volume = Mth.m_14036_((float)((float)value / 100.0f), (float)0.0f, (float)1.0f);
                st.muted = false;
                break;
            }
            case MUTE: {
                st.muted = !st.muted;
                break;
            }
            case POWER: {
                return;
            }
            default: {
                st.autoPaused = false;
                st.program.control(a, value, ServerClock.now());
            }
        }
        this.changed(p, st);
    }

    public void setMode(ServerPlayer p, boolean speaker, int range, int fone) {
        Mp3State st = this.active(p);
        if (st == null) {
            return;
        }
        if (fone >= 0 && fone < 3) {
            st.fone = fone;
        }
        boolean wasSpeaker = st.speaker;
        st.speaker = speaker;
        st.range = Mth.m_14045_((int)range, (int)4, (int)32);
        if (wasSpeaker && !speaker) {
            CBNetwork.CHANNEL.send(PacketDistributor.TRACKING_ENTITY.with(() -> p), (Object)new S2CMp3Stop(p.m_19879_()));
        }
        this.changed(p, st);
    }

    public void upload(ServerPlayer p, MediaProgram.Edit edit, boolean quiet) {
        Mp3State st = this.active(p);
        if (st == null) {
            S2CFeedback.send(p, false, "cinebloco.mp3.none");
            return;
        }
        MediaRules.Validated v = MediaRules.validate(edit.items(), p);
        if (!v.ok()) {
            S2CFeedback.send(p, false, "cinebloco.msg.item_bad", String.valueOf(v.errorIndex() + 1));
            return;
        }
        st.autoPaused = false;
        st.program.apply(v.items(), edit, ServerClock.now());
        this.changed(p, st);
        if (!quiet) {
            S2CFeedback.send(p, true, "cinebloco.msg.saved");
        }
    }

    public void reportDuration(ServerPlayer p, UUID id, int serial, long ms) {
        Mp3State st = this.active(p);
        if (st != null && st.id.equals(id) && st.program.reportDuration(serial, ms, false)) {
            this.changed(p, st);
        }
    }

    public void onStartTracking(ServerPlayer watcher, ServerPlayer carrier) {
        Integer f;
        Mp3State st = this.active(carrier);
        if (st != null && st.speaker) {
            CBNetwork.sendTo(watcher, new S2CMp3Sync(carrier.m_19879_(), st.save(new CompoundTag())));
        }
        if ((f = this.fones.get(carrier.m_20148_())) != null && f != 0) {
            CBNetwork.sendTo(watcher, PortableManager.fonesDe(carrier.m_19879_(), f));
        }
    }

    public void onLogout(ServerPlayer p) {
        UUID id = this.active.get(p.m_20148_());
        if (id != null) {
            this.release(p, id, ServerClock.now());
        }
    }

    public void resend(ServerPlayer p) {
        Mp3State st = this.active(p);
        if (st != null) {
            this.send(p, st);
        }
        this.fones.remove(p.m_20148_());
        this.fones(p, st, st == null ? null : this.pick(p));
    }

    private void send(ServerPlayer carrier, Mp3State st) {
        S2CMp3Sync msg = new S2CMp3Sync(carrier.m_19879_(), st.save(new CompoundTag()));
        if (st.speaker) {
            CBNetwork.CHANNEL.send(PacketDistributor.TRACKING_ENTITY_AND_SELF.with(() -> carrier), (Object)msg);
        } else {
            CBNetwork.sendTo(carrier, msg);
        }
    }

    private void changed(ServerPlayer carrier, Mp3State st) {
        this.m_77762_();
        this.send(carrier, st);
        this.fones(carrier, st, this.pick(carrier));
    }

    private void put(Mp3State st) {
        st.lastUsed = System.currentTimeMillis();
        this.states.put(st.id, st);
        if (this.states.size() > 512) {
            Collection<UUID> carried = this.active.values();
            this.states.values().stream().filter(s -> !carried.contains(s.id)).min(Comparator.comparingLong(s -> s.lastUsed)).ifPresent(s -> this.states.remove(s.id));
        }
        this.m_77762_();
    }

    public CompoundTag m_7176_(CompoundTag tag) {
        ListTag list = new ListTag();
        for (Mp3State s : this.states.values()) {
            list.add((Object)s.save(new CompoundTag()));
        }
        tag.m_128365_("mp3", (Tag)list);
        return tag;
    }

    private static PortableManager load(CompoundTag tag) {
        PortableManager m = new PortableManager();
        ListTag list = tag.m_128437_("mp3", 10);
        for (int i = 0; i < list.size(); ++i) {
            Mp3State s = Mp3State.load(list.m_128728_(i));
            if (s == null) continue;
            m.states.put(s.id, s);
        }
        return m;
    }
}

