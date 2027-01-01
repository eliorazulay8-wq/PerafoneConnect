/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  javax.annotation.Nullable
 *  net.minecraft.core.BlockPos
 *  net.minecraft.core.Direction
 *  net.minecraft.core.Vec3i
 *  net.minecraft.nbt.CompoundTag
 *  net.minecraft.nbt.Tag
 *  net.minecraft.network.chat.Component
 *  net.minecraft.network.protocol.Packet
 *  net.minecraft.network.protocol.game.ClientGamePacketListener
 *  net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket
 *  net.minecraft.server.level.ServerLevel
 *  net.minecraft.server.level.ServerPlayer
 *  net.minecraft.sounds.SoundEvent
 *  net.minecraft.sounds.SoundSource
 *  net.minecraft.util.Mth
 *  net.minecraft.world.Containers
 *  net.minecraft.world.item.Item
 *  net.minecraft.world.item.ItemStack
 *  net.minecraft.world.level.Level
 *  net.minecraft.world.level.block.Block
 *  net.minecraft.world.level.block.entity.BlockEntity
 *  net.minecraft.world.level.block.entity.BlockEntityType
 *  net.minecraft.world.level.block.state.BlockState
 *  net.minecraft.world.level.block.state.properties.Property
 *  net.minecraft.world.phys.AABB
 *  net.minecraft.world.phys.Vec3
 *  net.minecraftforge.api.distmarker.Dist
 *  net.minecraftforge.fml.DistExecutor
 *  net.minecraftforge.registries.RegistryObject
 */
package dev.cinebloco.block;

import dev.cinebloco.CBRegistry;
import dev.cinebloco.CBSons;
import dev.cinebloco.block.FitaAnim;
import dev.cinebloco.block.Foco;
import dev.cinebloco.block.ScreenBlock;
import dev.cinebloco.block.TelaoParte;
import dev.cinebloco.block.TvParte;
import dev.cinebloco.block.WallManager;
import dev.cinebloco.channel.Channel;
import dev.cinebloco.channel.ChannelManager;
import dev.cinebloco.channel.Channels;
import dev.cinebloco.client.media.MediaManager;
import dev.cinebloco.compat.WaterFramesImport;
import dev.cinebloco.config.CBConfig;
import dev.cinebloco.item.PendriveItem;
import dev.cinebloco.item.TabletItem;
import dev.cinebloco.item.TapeItem;
import dev.cinebloco.screen.AccessMode;
import dev.cinebloco.screen.ControlAction;
import dev.cinebloco.screen.MediaItem;
import dev.cinebloco.screen.MediaProgram;
import dev.cinebloco.screen.PlaybackClock;
import dev.cinebloco.screen.RepeatMode;
import dev.cinebloco.screen.ScreenAccess;
import dev.cinebloco.screen.ScreenGeometry;
import dev.cinebloco.screen.ScreenSettings;
import dev.cinebloco.screen.ScreenType;
import dev.cinebloco.screen.WallInfo;
import dev.cinebloco.server.MediaRules;
import dev.cinebloco.server.ServerClock;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Vec3i;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.Containers;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.registries.RegistryObject;

public class ScreenBlockEntity
extends BlockEntity {
    public static final int FORMAT_VERSION = 2;
    private ScreenSettings settings;
    private final ScreenAccess access = new ScreenAccess();
    private MediaProgram program = new MediaProgram();
    private String channel = "";
    @Nullable
    private WallInfo wall;
    private ItemStack tape = ItemStack.f_41583_;
    @Nullable
    private MediaProgram tapeProgram;
    private boolean usbMenu;
    private boolean usbNaTela = true;
    private int usbPage;
    private boolean on = true;
    private boolean solo;
    private int lastKey = -1;
    private long lastKeyTime;
    private long fitaEntrou;
    private long fitaToca;
    private long fitaSaiu;
    private byte fitaSaiuTipo;
    @Nullable
    private Vec3 fitaDe;
    private boolean somEntra;
    private boolean resumeOnPower;
    private int cor = -1;
    private long idleSince = -1L;
    private long lastRedstoneMs = 0L;
    @Nullable
    public Object clientData;

    public ScreenBlockEntity(BlockPos pos, BlockState state) {
        super((BlockEntityType)CBRegistry.SCREEN_BE.get(), pos, state);
        this.settings = ScreenSettings.defaultsFor(this.type());
        this.access.mode = CBConfig.safe(CBConfig.DEFAULT_ACCESS, AccessMode.SO_CONTROLE);
    }

    public ScreenType type() {
        ScreenType screenType;
        Block block = this.m_58900_().m_60734_();
        if (block instanceof ScreenBlock) {
            ScreenBlock b = (ScreenBlock)block;
            screenType = b.type;
        } else {
            screenType = ScreenType.QUADRO;
        }
        return screenType;
    }

    public Direction facing() {
        Direction direction;
        BlockState s = this.m_58900_();
        Block block = s.m_60734_();
        if (block instanceof ScreenBlock) {
            ScreenBlock b = (ScreenBlock)block;
            direction = b.facing(s);
        } else {
            direction = Direction.NORTH;
        }
        return direction;
    }

    public ScreenSettings settings() {
        return this.settings;
    }

    public Component displayName() {
        ScreenBlockEntity c;
        String n = ((c = this.controller()) != null ? c : this).settings.name;
        return n == null || n.isBlank() ? this.m_58900_().m_60734_().m_49954_() : Component.m_237113_((String)n);
    }

    public ScreenAccess access() {
        return this.access;
    }

    public MediaProgram program() {
        return this.program;
    }

    public String channelId() {
        return this.channel;
    }

    @Nullable
    public WallInfo wall() {
        return this.wall;
    }

    public ItemStack tape() {
        return this.tape;
    }

    @Nullable
    public MediaProgram tapeProgram() {
        return this.tapeProgram;
    }

    public boolean hasPendrive() {
        return PendriveItem.is(this.tape);
    }

    public boolean hasTablet() {
        return TabletItem.is(this.tape);
    }

    public boolean usbMenu() {
        return this.usbMenu && this.usbNaTela && this.tapeProgram != null && this.hasPendrive();
    }

    public boolean usbNaTela() {
        return this.usbNaTela;
    }

    public int usbPage() {
        return this.usbPage;
    }

    public boolean isOn() {
        return this.on;
    }

    public int cor() {
        return this.cor;
    }

    public void pintar(int nova) {
        this.cor = nova;
        this.markUpdated();
    }

    public Source source() {
        if (this.tapeProgram != null && (this.usbNaTela || !this.hasPendrive())) {
            return Source.TAPE;
        }
        if (!this.channel.isEmpty()) {
            return Source.CHANNEL;
        }
        return Source.SELF;
    }

    @Nullable
    public Channel tunedChannel() {
        return this.channel.isEmpty() ? null : Channels.find(this.f_58857_, this.channel);
    }

    @Nullable
    public MediaProgram effectiveProgram() {
        return switch (this.source()) {
            default -> throw new IncompatibleClassChangeError();
            case Source.TAPE -> this.tapeProgram;
            case Source.CHANNEL -> {
                Channel c = this.tunedChannel();
                if (c == null) {
                    yield null;
                }
                yield c.program;
            }
            case Source.SELF -> this.program;
        };
    }

    @Nullable
    private MediaProgram ownedProgram() {
        return switch (this.source()) {
            default -> throw new IncompatibleClassChangeError();
            case Source.TAPE -> this.tapeProgram;
            case Source.SELF -> this.program;
            case Source.CHANNEL -> null;
        };
    }

    public String sourceKey() {
        return switch (this.source()) {
            default -> throw new IncompatibleClassChangeError();
            case Source.TAPE -> "tape";
            case Source.CHANNEL -> "ch:" + this.channel;
            case Source.SELF -> "self";
        };
    }

    public boolean inWall() {
        return this.wall != null;
    }

    public boolean solo() {
        return this.solo;
    }

    public int lastKey() {
        return this.lastKey;
    }

    public long fitaEntrou() {
        return this.fitaEntrou;
    }

    public long fitaSaiu() {
        return this.fitaSaiu;
    }

    public int fitaSaiuTipo() {
        return this.fitaSaiuTipo;
    }

    @Nullable
    public Vec3 fitaDe() {
        return this.fitaDe;
    }

    public long lastKeyTime() {
        return this.lastKeyTime;
    }

    public void pressKey(int key) {
        this.lastKey = key;
        this.lastKeyTime = this.f_58857_ != null ? this.f_58857_.m_46467_() : 0L;
        this.markUpdated();
    }

    public void setSolo(boolean v) {
        if (this.solo == v) {
            return;
        }
        this.solo = v;
        this.markUpdated();
    }

    public boolean isWallMember() {
        return this.wall != null && !this.wall.isMaster(this.f_58858_);
    }

    @Nullable
    public ScreenBlockEntity controller() {
        if (this.wall == null || this.wall.isMaster(this.f_58858_)) {
            return this;
        }
        if (this.f_58857_ == null || !this.f_58857_.m_46749_(this.wall.master())) {
            return null;
        }
        BlockEntity blockEntity = this.f_58857_.m_7702_(this.wall.master());
        if (blockEntity instanceof ScreenBlockEntity) {
            ScreenBlockEntity m = (ScreenBlockEntity)blockEntity;
            if (m.wall != null && m.wall.id() == this.wall.id() && m.wall.isMaster(m.f_58858_)) {
                return m;
            }
        }
        return null;
    }

    public boolean hasMedia() {
        MediaProgram p = this.effectiveProgram();
        return p != null && p.hasMedia();
    }

    public AABB screenBounds() {
        return ScreenGeometry.bounds(this.f_58858_, this.facing(), this.type(), this.settings);
    }

    public Vec3 screenCenter() {
        return ScreenGeometry.center(this.f_58858_, this.facing(), this.type(), this.settings);
    }

    public AABB interactionBounds() {
        if (this.wall == null) {
            return this.screenBounds();
        }
        Direction f = this.facing();
        BlockPos origin = this.wall.origin(this.f_58858_, f);
        BlockPos far = WallInfo.at(origin, f, this.wall.cols() - 1, this.wall.rows() - 1);
        return new AABB(origin).m_82367_(new AABB(far)).m_82400_(0.1);
    }

    public int analogProgress() {
        ScreenBlockEntity c = this.controller();
        if (c == null || !c.on) {
            return 0;
        }
        MediaProgram p = c.effectiveProgram();
        if (p == null || !p.hasMedia()) {
            return 0;
        }
        long dur = p.effectiveDuration();
        if (dur <= 0L) {
            return p.clock().playing() ? 15 : 1;
        }
        long pos = p.position(ServerClock.now());
        return 1 + (int)Math.min(14L, pos * 14L / dur);
    }

    public static void serverTick(Level level, BlockPos pos, BlockState state, ScreenBlockEntity be) {
        long t = level.m_46467_() + pos.m_121878_();
        if (t % 2L != 0L) {
            return;
        }
        be.tickServer(t % 20L == 0L);
    }

    /*
     * Unable to fully structure code
     */
    private void tickServer(boolean slow) {
        block18: {
            if (this.f_58857_ == null) {
                return;
            }
            changed = false;
            if (slow) {
                if (!this.channel.isEmpty() && Channels.find(this.f_58857_, this.channel) == null) {
                    this.channel = "";
                    changed = true;
                }
                if (this.type() == ScreenType.TELAO) {
                    TelaoParte.completar(this.f_58857_, this.f_58858_, this.facing());
                }
                if (this.type() == ScreenType.TV && TvParte.conferir(this.f_58857_, this.f_58858_, this.facing(), this.settings)) {
                    changed = true;
                }
                if (this.focar()) {
                    changed = true;
                }
                if (this.wall != null && !this.wall.isMaster(this.f_58858_) && this.f_58857_.m_46749_(this.wall.master()) && this.controller() == null) {
                    this.wall = null;
                    changed = true;
                }
            }
            now = ServerClock.now();
            if (!this.somEntra || now < this.fitaEntrou) break block18;
            this.somEntra = false;
            var6_4 = this.tape.m_41720_();
            if (!(var6_4 instanceof TapeItem)) ** GOTO lbl-1000
            t = (TapeItem)var6_4;
            if (t.kind == TapeItem.Kind.VHS) {
                v0 = true;
            } else lbl-1000:
            // 2 sources

            {
                v0 = false;
            }
            this.somFita(true, v0);
        }
        if (this.fitaToca > 0L && now >= this.fitaToca) {
            this.fitaToca = 0L;
            if (this.tapeProgram != null && this.on && !this.tapeProgram.clock().playing()) {
                this.tapeProgram.clock().play(now);
                changed = true;
            }
        }
        if (slow && this.fitaSaiu != 0L && now - this.fitaSaiu > 10000L) {
            this.fitaSaiu = 0L;
            this.fitaSaiuTipo = 0;
            this.m_6596_();
        }
        if (this.program.tick(now)) {
            changed = true;
        }
        if (this.tapeProgram != null && this.tapeProgram.tick(now)) {
            changed = true;
            if (this.hasPendrive() && this.usbNaTela && !this.usbMenu && this.type().hasScreen() && this.tapeProgram.finished(now)) {
                PendriveItem.setPosition(this.tape, 0, 0L);
                this.usbMenu = true;
            }
        }
        if (slow && this.autoOff()) {
            changed = true;
        }
        if (changed) {
            this.markUpdated();
        }
        if (slow || changed) {
            this.updateBlockState();
        }
    }

    private boolean autoOff() {
        boolean active;
        if (this.f_58857_ == null || !this.on || !this.type().isTv() || this.wall != null && !this.wall.isMaster(this.f_58858_)) {
            return false;
        }
        long now = this.f_58857_.m_46467_();
        MediaProgram p = this.effectiveProgram();
        boolean bl = active = p != null && p.hasMedia() && !this.usbMenu() && (p.clock().playing() || p.isImage());
        if (this.idleSince < 0L || active) {
            this.idleSince = now;
            return false;
        }
        int min = CBConfig.safe(CBConfig.AUTO_OFF_MINUTES, 5);
        if (min <= 0 || now - this.idleSince < (long)min * 1200L) {
            return false;
        }
        this.setPower(false);
        return true;
    }

    public void onPlaced(@Nullable ServerPlayer placer) {
        if (placer != null) {
            this.access.owner = placer.m_20148_();
            this.access.ownerName = placer.m_36316_().getName();
        }
        this.settings.sanitize(this.type(), CBConfig.limits());
        this.focar();
        long now = ServerClock.now();
        this.program.setItems(MediaRules.filter(this.program.items(), placer), now);
        if (this.program.hasMedia()) {
            this.program.control(ControlAction.RESTART, 0L, now);
        }
        this.channel = "";
        this.wall = null;
        this.tape = ItemStack.f_41583_;
        this.tapeProgram = null;
        this.usbMenu = false;
        this.usbNaTela = true;
        this.usbPage = 0;
        this.on = true;
        this.solo = false;
        if (this.type().isTv()) {
            this.setPower(false);
        }
        this.updateBlockState();
        this.markUpdated();
    }

    public void conferirTv() {
        if (this.f_58857_ == null || this.f_58857_.f_46443_ || this.type() != ScreenType.TV) {
            return;
        }
        if (this.wall != null) {
            this.keepWallGeometry(this.settings);
        }
        TvParte.conferir(this.f_58857_, this.f_58858_, this.facing(), this.settings);
        this.markUpdated();
    }

    public void applySettings(ScreenSettings incoming) {
        ScreenSettings s = incoming.sanitize(this.type(), CBConfig.limits());
        if (this.wall != null) {
            this.keepWallGeometry(s);
        }
        this.settings = s;
        if (this.type() == ScreenType.TV && this.f_58857_ != null) {
            TvParte.conferir(this.f_58857_, this.f_58858_, this.facing(), s);
        }
        this.focar();
        this.updateBlockState();
        this.markUpdated();
        if (this.wall != null && this.wall.isMaster(this.f_58858_) && this.f_58857_ != null) {
            for (ScreenBlockEntity m : WallManager.members(this.f_58857_, this)) {
                if (m == this || m.settings.showFrame == s.showFrame) continue;
                m.settings.showFrame = s.showFrame;
                m.updateBlockState();
                m.markUpdated();
            }
        }
    }

    public boolean focar() {
        if (this.f_58857_ == null || this.f_58857_.f_46443_ || this.type() != ScreenType.PROJETOR || !this.settings.autoFoco) {
            return false;
        }
        float d = Foco.distancia(this.f_58857_, this.f_58858_, this.facing(), this.settings, CBConfig.limits().maxProjection());
        if (Float.isNaN(d) || Math.abs(d - this.settings.projectionDistance) < 0.01f) {
            return false;
        }
        this.settings.projectionDistance = d;
        return true;
    }

    public void applyProgram(List<MediaItem> validItems, MediaProgram.Edit edit) {
        this.sairDoUsb();
        this.program.apply(validItems, edit, ServerClock.now());
        if (!this.on && edit.playIndex() >= 0 && this.program.clock().playing()) {
            this.on = true;
            this.resumeOnPower = false;
        }
        this.updateBlockState();
        this.markUpdated();
    }

    public void castNow(MediaItem item, long startMs) {
        this.sairDoUsb();
        long now = ServerClock.now();
        ArrayList<MediaItem> items = new ArrayList<MediaItem>(this.program.items());
        int at = this.program.hasMedia() ? Math.min(items.size(), this.program.index() + 1) : items.size();
        items.add(at, item);
        while (items.size() > 500) {
            items.remove(at == items.size() - 1 ? 0 : items.size() - 1);
        }
        at = items.indexOf(item);
        this.program.apply(items, new MediaProgram.Edit(items, this.program.shuffle(), this.program.repeat(), this.program.slideSeconds(), at), now);
        if (this.program.index() != at) {
            this.program.jump(at, now);
        }
        if (startMs > 1000L) {
            this.program.control(ControlAction.SEEK, startMs, now);
        }
        this.program.control(ControlAction.PLAY, 0L, now);
        this.on = true;
        this.resumeOnPower = false;
        this.updateBlockState();
        this.markUpdated();
    }

    public void deviceControl(ControlAction action, long value) {
        switch (action) {
            case VOLUME: {
                this.settings.volume = Math.max(0.0f, Math.min(1.0f, (float)value / 100.0f));
                break;
            }
            case MUTE: {
                this.settings.muted = !this.settings.muted;
                break;
            }
            case POWER: {
                this.setPower(!this.on);
                break;
            }
        }
        this.updateBlockState();
        this.markUpdated();
    }

    public void programControl(ControlAction action, long value) {
        MediaProgram p = this.ownedProgram();
        if (p == null || this.f_58857_ == null) {
            return;
        }
        if (!(this.on || action != ControlAction.PLAY && action != ControlAction.TOGGLE && action != ControlAction.RESTART)) {
            this.on = true;
            this.resumeOnPower = false;
        }
        p.control(action, value, ServerClock.now());
        if (this.usbMenu && p == this.tapeProgram && p.clock().playing()) {
            this.usbMenu = false;
        }
        this.updateBlockState();
        this.markUpdated();
    }

    private void setPower(boolean value) {
        if (value == this.on) {
            return;
        }
        this.on = value;
        MediaProgram own = this.ownedProgram();
        long now = ServerClock.now();
        if (!this.on) {
            boolean bl = this.resumeOnPower = own != null && own.clock().playing();
            if (own != null) {
                own.pause(now);
            }
        } else if (this.resumeOnPower && own != null) {
            own.control(ControlAction.PLAY, 0L, now);
            this.resumeOnPower = false;
        }
    }

    public void reportMedia(String key, int serial, long ms, boolean isImage) {
        if (!key.equals(this.sourceKey())) {
            return;
        }
        if (this.source() == Source.CHANNEL) {
            Level level;
            Channel c = this.tunedChannel();
            if (c != null && c.program.reportDuration(serial, ms, isImage) && (level = this.f_58857_) instanceof ServerLevel) {
                ServerLevel sl = (ServerLevel)level;
                ChannelManager.get(sl.m_7654_()).changed(c);
            }
            return;
        }
        MediaProgram p = this.ownedProgram();
        if (p != null && p.reportDuration(serial, ms, isImage)) {
            this.markUpdated();
        }
    }

    public void tune(String channelId) {
        String string = this.channel = channelId == null ? "" : channelId;
        if (!this.channel.isEmpty()) {
            this.sairDoUsb();
        }
        if (!this.channel.isEmpty() && !this.on) {
            this.on = true;
            this.resumeOnPower = false;
        }
        this.updateBlockState();
        this.markUpdated();
    }

    public void setAccessMode(AccessMode mode) {
        this.access.mode = mode;
        this.markUpdated();
    }

    public boolean addTrusted(UUID id, String name) {
        if (this.access.trusted.size() >= 32 || this.access.isOwner(id)) {
            return false;
        }
        this.access.trusted.put(id, name);
        this.markUpdated();
        return true;
    }

    public void removeTrusted(UUID id) {
        if (this.access.trusted.remove(id) != null) {
            this.markUpdated();
        }
    }

    public void onRedstonePulse() {
        ScreenBlockEntity c = this.controller();
        if (c == null) {
            return;
        }
        if (c != this) {
            c.onRedstonePulse();
            return;
        }
        long now = ServerClock.now();
        if (now - this.lastRedstoneMs < 250L) {
            return;
        }
        this.lastRedstoneMs = now;
        if (this.source() == Source.CHANNEL) {
            this.deviceControl(ControlAction.POWER, 0L);
        } else {
            this.programControl(ControlAction.TOGGLE, 0L);
        }
    }

    public ItemStack insertTape(ItemStack one) {
        return this.insertTape(one, null);
    }

    public ItemStack insertTape(ItemStack one, @Nullable Vec3 de) {
        long now = ServerClock.now();
        ItemStack old = this.removeTape();
        Vec3 rel = de == null ? null : de.m_82546_(Vec3.m_82512_((Vec3i)this.f_58858_));
        long entra = now;
        Item item = old.m_41720_();
        if (item instanceof TapeItem) {
            TapeItem velha = (TapeItem)item;
            boolean vhs = velha.kind == TapeItem.Kind.VHS;
            this.marcarSaida(vhs, rel, now);
            entra = now + (long)FitaAnim.sai(vhs);
        }
        this.tape = one;
        this.tapeProgram = MediaProgram.single(new MediaItem(TapeItem.url(one), TapeItem.title(one), 0L), RepeatMode.NENHUM, now);
        this.tapeProgram.startAt(now, TapeItem.position(one));
        item = one.m_41720_();
        if (item instanceof TapeItem) {
            TapeItem nova = (TapeItem)item;
            this.tapeProgram.pause(now);
            this.fitaEntrou = entra;
            this.fitaToca = entra + (long)FitaAnim.entra(nova.kind == TapeItem.Kind.VHS);
            this.fitaDe = rel;
            boolean bl = this.somEntra = entra > now;
            if (!this.somEntra) {
                this.somFita(true, nova.kind == TapeItem.Kind.VHS);
            }
        }
        this.on = true;
        this.resumeOnPower = false;
        this.updateBlockState();
        this.markUpdated();
        return old;
    }

    public ItemStack ejectTape() {
        return this.ejectTape(null);
    }

    public ItemStack ejectTape(@Nullable Vec3 de) {
        ItemStack out = this.removeTape();
        Item item = out.m_41720_();
        if (item instanceof TapeItem) {
            TapeItem t = (TapeItem)item;
            this.marcarSaida(t.kind == TapeItem.Kind.VHS, de == null ? null : de.m_82546_(Vec3.m_82512_((Vec3i)this.f_58858_)), ServerClock.now());
        }
        this.updateBlockState();
        this.markUpdated();
        return out;
    }

    private void marcarSaida(boolean vhs, @Nullable Vec3 rel, long now) {
        this.fitaSaiu = now;
        this.fitaSaiuTipo = (byte)(vhs ? 1 : 2);
        this.fitaDe = rel;
        this.fitaEntrou = 0L;
        this.fitaToca = 0L;
        this.somEntra = false;
        this.somFita(false, vhs);
    }

    private void somFita(boolean entra, boolean vhs) {
        if (this.f_58857_ == null || this.f_58857_.f_46443_) {
            return;
        }
        RegistryObject<SoundEvent> som = vhs ? (entra ? CBSons.VHS_ENTRA : CBSons.VHS_SAI) : (entra ? CBSons.K7_ENTRA : CBSons.K7_SAI);
        this.f_58857_.m_5594_(null, this.f_58858_, (SoundEvent)som.get(), SoundSource.BLOCKS, 1.0f, 1.0f);
    }

    private ItemStack removeTape() {
        if (this.tape.m_41619_()) {
            return ItemStack.f_41583_;
        }
        ItemStack out = this.tape;
        if (this.tapeProgram != null) {
            if (PendriveItem.is(out)) {
                if (!this.usbMenu) {
                    this.savePendrive(out);
                }
            } else {
                long pos = this.tapeProgram.position(ServerClock.now());
                long dur = this.tapeProgram.effectiveDuration();
                TapeItem.setPosition(out, dur > 0L && pos >= dur - 1500L ? 0L : pos);
            }
        }
        this.tape = ItemStack.f_41583_;
        this.tapeProgram = null;
        this.usbMenu = false;
        this.usbNaTela = true;
        this.usbPage = 0;
        return out;
    }

    public ItemStack insertTablet(ItemStack one) {
        ItemStack old = this.removeTape();
        this.tape = one;
        this.on = true;
        this.resumeOnPower = false;
        this.updateBlockState();
        this.markUpdated();
        return old;
    }

    public ItemStack insertPendrive(ItemStack one, List<MediaItem> valid) {
        ItemStack old = this.removeTape();
        this.tape = one;
        long now = ServerClock.now();
        boolean screen = this.type().hasScreen();
        this.tapeProgram = new MediaProgram();
        this.tapeProgram.apply(valid, new MediaProgram.Edit(valid, false, screen ? RepeatMode.NENHUM : RepeatMode.TODOS, 10), now);
        this.on = true;
        this.resumeOnPower = false;
        this.usbPage = 0;
        this.usbNaTela = true;
        this.usbMenu = screen;
        if (screen) {
            this.tapeProgram.pause(now);
        } else {
            this.startPendrive(PendriveItem.lastIndex(one), PendriveItem.lastPosition(one));
        }
        this.updateBlockState();
        this.markUpdated();
        return old;
    }

    public void usbPlay(int i) {
        if (!this.hasPendrive() || this.tapeProgram == null || this.tapeProgram.size() == 0) {
            return;
        }
        this.voltarAoUsb();
        this.startPendrive(i, 0L);
        this.updateBlockState();
        this.markUpdated();
    }

    public void usbResume() {
        if (!this.hasPendrive() || this.tapeProgram == null || this.tapeProgram.size() == 0) {
            return;
        }
        this.voltarAoUsb();
        this.startPendrive(PendriveItem.lastIndex(this.tape), PendriveItem.lastPosition(this.tape));
        this.updateBlockState();
        this.markUpdated();
    }

    public void usbToMenu() {
        if (!this.hasPendrive() || this.tapeProgram == null || !this.type().hasScreen()) {
            return;
        }
        if (!this.usbNaTela) {
            this.voltarAoUsb();
            this.usbMenu = true;
            this.updateBlockState();
            this.markUpdated();
            return;
        }
        if (this.usbMenu) {
            return;
        }
        this.savePendrive(this.tape);
        this.tapeProgram.pause(ServerClock.now());
        this.usbMenu = true;
        this.markUpdated();
    }

    private void sairDoUsb() {
        if (!this.hasPendrive() || this.tapeProgram == null || !this.usbNaTela) {
            return;
        }
        if (!this.usbMenu) {
            this.savePendrive(this.tape);
        }
        this.tapeProgram.pause(ServerClock.now());
        this.usbNaTela = false;
        this.usbMenu = false;
    }

    private void voltarAoUsb() {
        if (this.usbNaTela) {
            return;
        }
        this.usbNaTela = true;
        if (this.program.clock().playing()) {
            this.program.pause(ServerClock.now());
        }
    }

    public void usbPage(int page) {
        if (!this.usbMenu()) {
            return;
        }
        this.usbPage = Mth.m_14045_((int)page, (int)0, (int)32);
        this.markUpdated();
    }

    private void startPendrive(int index, long positionMs) {
        long now = ServerClock.now();
        this.tapeProgram.jump(Mth.m_14045_((int)index, (int)0, (int)(this.tapeProgram.size() - 1)), now);
        if (positionMs > 0L) {
            this.tapeProgram.control(ControlAction.SEEK, positionMs, now);
        }
        this.tapeProgram.control(ControlAction.PLAY, 0L, now);
        this.usbMenu = false;
        this.on = true;
        this.resumeOnPower = false;
    }

    private void savePendrive(ItemStack s) {
        if (this.tapeProgram == null || !this.tapeProgram.hasMedia()) {
            return;
        }
        int i = this.tapeProgram.index();
        long pos = this.tapeProgram.position(ServerClock.now());
        long dur = this.tapeProgram.effectiveDuration();
        if (dur > 0L && pos >= dur - 1500L) {
            ++i;
            pos = 0L;
        }
        if (i >= this.tapeProgram.size()) {
            i = 0;
            pos = 0L;
        }
        PendriveItem.setPosition(s, i, pos);
    }

    public void joinWall(WallInfo info) {
        this.wall = info;
        this.keepWallGeometry(this.settings);
        if (this.type() == ScreenType.TV && this.f_58857_ != null) {
            TvParte.ajustar(this.f_58857_, this.f_58858_, this.facing(), this.settings.width);
        }
        this.markUpdated();
    }

    public void leaveWall() {
        if (this.wall == null) {
            return;
        }
        this.wall = null;
        this.markUpdated();
    }

    private void keepWallGeometry(ScreenSettings s) {
        if (!this.type().resizable() && this.type() != ScreenType.TV) {
            return;
        }
        s.width = 1.0f;
        s.height = 1.0f;
        s.offsetX = 0.0f;
        s.offsetY = 0.0f;
        s.rotation = 0.0f;
    }

    void inheritFrom(ScreenBlockEntity old) {
        this.settings = ScreenSettings.defaultsFor(this.type()).load(old.settings.save(new CompoundTag()));
        this.access.load(old.access.save(new CompoundTag()));
        this.program = new MediaProgram().load(old.program.save(new CompoundTag()));
        this.channel = old.channel;
        this.on = old.on;
        this.resumeOnPower = old.resumeOnPower;
        this.markUpdated();
    }

    void onBroken() {
        if (this.f_58857_ == null) {
            return;
        }
        ItemStack t = this.removeTape();
        if (!t.m_41619_()) {
            Containers.m_18992_((Level)this.f_58857_, (double)((double)this.f_58858_.m_123341_() + 0.5), (double)((double)this.f_58858_.m_123342_() + 0.5), (double)((double)this.f_58858_.m_123343_() + 0.5), (ItemStack)t);
        }
        if (this.wall == null) {
            return;
        }
        if (this.type().joinsByTouch()) {
            WallManager.afterBreak(this.f_58857_, this);
        } else {
            WallManager.dissolve(this.f_58857_, this);
        }
    }

    void updateBlockState() {
        if (this.f_58857_ == null || this.f_58857_.f_46443_ || this.m_58901_()) {
            return;
        }
        BlockState state = this.m_58900_();
        if (this.f_58857_.m_8055_(this.f_58858_) != state) {
            return;
        }
        BlockState next = state;
        if (next.m_61138_((Property)ScreenBlock.Omni.FRAME) && this.type() == ScreenType.QUADRO) {
            next = (BlockState)next.m_61124_((Property)ScreenBlock.Omni.FRAME, (Comparable)Boolean.valueOf(this.settings.showFrame));
        }
        if (next.m_61138_((Property)ScreenBlock.LIT)) {
            ScreenBlockEntity c = this.controller();
            boolean acende = this.type().hasScreen() || this.type().audioOnly();
            next = (BlockState)next.m_61124_((Property)ScreenBlock.LIT, (Comparable)Boolean.valueOf(acende && c != null && c.on && c.hasMedia() && (this.type() != ScreenType.SUPORTE || c.hasTablet())));
        }
        if (next != state) {
            this.f_58857_.m_7731_(this.f_58858_, next, 3);
        }
    }

    public void markUpdated() {
        if (this.f_58857_ != null) {
            this.idleSince = this.f_58857_.m_46467_();
        }
        this.m_6596_();
        if (this.f_58857_ != null && !this.f_58857_.f_46443_) {
            this.f_58857_.m_7260_(this.f_58858_, this.m_58900_(), this.m_58900_(), 2);
        }
    }

    protected void m_183515_(CompoundTag tag) {
        super.m_183515_(tag);
        this.writeState(tag);
    }

    private CompoundTag writeState(CompoundTag tag) {
        tag.m_128405_("cbv", 2);
        tag.m_128365_("settings", (Tag)this.settings.save(new CompoundTag()));
        tag.m_128365_("access", (Tag)this.access.save(new CompoundTag()));
        tag.m_128365_("program", (Tag)this.program.save(new CompoundTag()));
        if (!this.channel.isEmpty()) {
            tag.m_128359_("channel", this.channel);
        }
        if (this.wall != null) {
            tag.m_128365_("wall", (Tag)this.wall.save(new CompoundTag()));
        }
        if (!this.tape.m_41619_()) {
            tag.m_128365_("tape", (Tag)this.tape.m_41739_(new CompoundTag()));
        }
        if (this.tapeProgram != null) {
            tag.m_128365_("tapeProgram", (Tag)this.tapeProgram.save(new CompoundTag()));
        }
        if (this.usbMenu) {
            tag.m_128379_("usbMenu", true);
        }
        if (!this.usbNaTela) {
            tag.m_128379_("usbFora", true);
        }
        if (this.usbPage > 0) {
            tag.m_128405_("usbPage", this.usbPage);
        }
        tag.m_128379_("on", this.on);
        if (this.solo) {
            tag.m_128379_("solo", true);
        }
        if (this.cor != -1) {
            tag.m_128405_("cor", this.cor);
        }
        if (this.lastKey >= 0) {
            tag.m_128405_("tecla", this.lastKey);
            tag.m_128356_("teclaT", this.lastKeyTime);
        }
        if (this.resumeOnPower) {
            tag.m_128379_("resume", true);
        }
        if (this.fitaEntrou != 0L) {
            tag.m_128356_("fitaEntrou", this.fitaEntrou);
        }
        if (this.fitaToca != 0L) {
            tag.m_128356_("fitaToca", this.fitaToca);
        }
        if (this.fitaSaiu != 0L) {
            tag.m_128356_("fitaSaiu", this.fitaSaiu);
            tag.m_128344_("fitaSaiuTipo", this.fitaSaiuTipo);
        }
        if (this.fitaDe != null) {
            tag.m_128350_("fitaDeX", (float)this.fitaDe.f_82479_);
            tag.m_128350_("fitaDeY", (float)this.fitaDe.f_82480_);
            tag.m_128350_("fitaDeZ", (float)this.fitaDe.f_82481_);
        }
        return tag;
    }

    public void m_142466_(CompoundTag tag) {
        int novaCor;
        String ch;
        super.m_142466_(tag);
        long now = ServerClock.now();
        if (WaterFramesImport.isWaterFramesTag(tag)) {
            WaterFramesImport.Imported imp = WaterFramesImport.read(tag, this.type(), now);
            this.settings = imp.settings();
            this.program = imp.program();
            this.on = imp.on();
            if (imp.owner() != null) {
                this.access.owner = imp.owner();
            }
            return;
        }
        CompoundTag st = tag.m_128469_("settings");
        if (tag.m_128441_("settings")) {
            this.settings = ScreenSettings.defaultsFor(this.type()).load(st);
        }
        if (tag.m_128441_("access")) {
            this.access.load(tag.m_128469_("access"));
        }
        if (tag.m_128441_("program")) {
            this.program = new MediaProgram().load(tag.m_128469_("program"));
        }
        if (!this.program.hasMedia() && !st.m_128461_("url").isBlank()) {
            boolean loop = !st.m_128441_("loop") || st.m_128471_("loop");
            PlaybackClock clock = tag.m_128441_("clock") ? new PlaybackClock().load(tag.m_128469_("clock")) : new PlaybackClock();
            this.program = MediaProgram.restored(List.of(st.m_128461_("url").strip()), 0, loop ? RepeatMode.TODOS : RepeatMode.NENHUM, clock, tag.m_128451_("serial"), tag.m_128454_("duration"), now);
        }
        this.channel = (ch = Channel.normalizeId(tag.m_128461_("channel"))) == null ? "" : ch;
        this.wall = tag.m_128441_("wall") ? WallInfo.load(tag.m_128469_("wall")) : null;
        this.tape = tag.m_128441_("tape") ? ItemStack.m_41712_((CompoundTag)tag.m_128469_("tape")) : ItemStack.f_41583_;
        this.tapeProgram = !this.tape.m_41619_() && tag.m_128441_("tapeProgram") ? new MediaProgram().load(tag.m_128469_("tapeProgram")) : null;
        this.usbMenu = tag.m_128471_("usbMenu");
        this.usbNaTela = !tag.m_128471_("usbFora");
        this.usbPage = tag.m_128451_("usbPage");
        this.on = !tag.m_128441_("on") || tag.m_128471_("on");
        this.solo = tag.m_128471_("solo");
        int n = novaCor = tag.m_128441_("cor") ? tag.m_128451_("cor") : -1;
        if (novaCor != this.cor) {
            this.cor = novaCor;
            if (this.f_58857_ != null && this.f_58857_.f_46443_) {
                this.f_58857_.m_7260_(this.f_58858_, this.m_58900_(), this.m_58900_(), 8);
            }
        }
        this.lastKey = tag.m_128441_("tecla") ? tag.m_128451_("tecla") : -1;
        this.lastKeyTime = tag.m_128454_("teclaT");
        this.resumeOnPower = tag.m_128471_("resume");
        this.fitaEntrou = tag.m_128454_("fitaEntrou");
        this.fitaToca = tag.m_128454_("fitaToca");
        this.fitaSaiu = tag.m_128454_("fitaSaiu");
        this.fitaSaiuTipo = tag.m_128445_("fitaSaiuTipo");
        this.fitaDe = tag.m_128441_("fitaDeX") ? new Vec3((double)tag.m_128457_("fitaDeX"), (double)tag.m_128457_("fitaDeY"), (double)tag.m_128457_("fitaDeZ")) : null;
    }

    public CompoundTag m_5995_() {
        return this.writeState(new CompoundTag());
    }

    @Nullable
    public Packet<ClientGamePacketListener> m_58483_() {
        return ClientboundBlockEntityDataPacket.m_195640_((BlockEntity)this);
    }

    public void onLoad() {
        super.onLoad();
        if (this.f_58857_ != null && this.f_58857_.f_46443_) {
            DistExecutor.unsafeRunWhenOn((Dist)Dist.CLIENT, () -> () -> MediaManager.onScreenLoaded(this));
        }
    }

    public void m_7651_() {
        if (this.f_58857_ != null && this.f_58857_.f_46443_) {
            DistExecutor.unsafeRunWhenOn((Dist)Dist.CLIENT, () -> () -> MediaManager.onScreenUnloaded(this));
        }
        super.m_7651_();
    }

    public void onChunkUnloaded() {
        if (this.f_58857_ != null && this.f_58857_.f_46443_) {
            DistExecutor.unsafeRunWhenOn((Dist)Dist.CLIENT, () -> () -> MediaManager.onScreenUnloaded(this));
        }
        super.onChunkUnloaded();
    }

    public AABB getRenderBoundingBox() {
        return this.screenBounds();
    }

    public static enum Source {
        SELF,
        CHANNEL,
        TAPE;

    }
}

