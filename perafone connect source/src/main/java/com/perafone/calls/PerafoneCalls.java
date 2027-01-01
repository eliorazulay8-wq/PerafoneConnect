package com.perafone.calls;

import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.bus.api.IEventBus;

import net.neoforged.bus.api.SubscribeEvent;

import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.RegistryFriendlyByteBuf;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

@Mod(PerafoneCalls.MOD_ID)
public final class PerafoneCalls {
    public static final String MOD_ID = "perafone_calls";
    private static final String PROTOCOL = "15";
    private static final int MESSAGE=0, VOICE_CALL=1, VIDEO_CALL=2, ACCEPT=3, DECLINE=4, END_CALL=5, APP_OPEN=6, APP_CLOSE=7, GPS_REQUEST=8, COMPUTER_STATUS=9, PLACE_PHONE=10, COMPUTER_CLOSE=11, WEATHER_REQUEST=12;
    private static final int INCOMING=0, CALL_STATE=1, CHAT_MESSAGE=2, ERROR=3;
    private static final Map<UUID, PendingCall> PENDING = new HashMap<>();
    private static final Map<UUID, ActiveCall> ACTIVE = new HashMap<>();
    private static final Map<UUID, Long> LAST_MESSAGE = new HashMap<>();
    private static final Map<UUID, ComputerUse> ACTIVE_COMPUTERS = new HashMap<>();

    public PerafoneCalls(IEventBus modBus) {
        RepairContent.init();
        BankContent.init();
        AssemblyContent.init();
        DeveloperContent.init(modBus);
        PerafoneContent.BLOCKS.register(modBus);
        PerafoneContent.ITEMS.register(modBus);
        PerafoneContent.BLOCK_ENTITIES.register(modBus);
        modBus.addListener(PerafoneContent::addCreativeContents);
        modBus.addListener(RepairContent::creative);
        modBus.addListener(BankContent::creative);
        modBus.addListener(AssemblyContent::creative);
        modBus.addListener(PerafoneCalls::registerPayloads);
        NeoForge.EVENT_BUS.register(this);
        NeoForge.EVENT_BUS.register(new BatteryManager());
        NeoForge.EVENT_BUS.register(new RepairManager());
        NeoForge.EVENT_BUS.register(new ComputerInteractionHandler());
        NeoForge.EVENT_BUS.register(new PhonePlacementManager());
        NeoForge.EVENT_BUS.register(new SmartHomeManager());
        NeoForge.EVENT_BUS.register(new DeviceTracker());
        NeoForge.EVENT_BUS.register(new LiveVideoManager());
        NeoForge.EVENT_BUS.register(new CameraShareServer());
    }

    public static void sendAction(int type, UUID target, String text) {
        PacketDistributor.sendToServer(new ActionPacket(type, target, text == null ? "" : text));
    }

    public static void syncBattery(ServerPlayer p) {
        send(p,4,p.getUUID(),"",Integer.toString(BatteryManager.battery(p)),BatteryManager.charging(p),false);
    }
    public static void endForBattery(ServerPlayer p) {
        end(p.getUUID(),"Ended (battery empty)");
    }
    private static void send(ServerPlayer p, int type, UUID other, String name, String text, boolean video, boolean outgoing) {
        PacketDistributor.sendToPlayer(p, new NotifyPacket(type, other, name, text, video, outgoing));
    }

    public static void sendRepairState(ServerPlayer player,int type,UUID token,String snapshot){
        send(player,type,token,"",snapshot,false,false);
    }

    static boolean busy(UUID id) { return PENDING.containsKey(id) || ACTIVE.containsKey(id); }

    private static void act(ServerPlayer sender, ActionPacket p) {
        if (sender == null) return;
        if(p.action==20){EcosystemManager.act(sender,p.target,p.text);return;}
        if(p.action==21){ConnectedManager.act(sender,p.target,p.text);return;}
        if(p.action==22){SmartHomeManager.act(sender,p.target,p.text);return;}
        if(p.action==23){LiveVideoManager.control(sender,p.target,p.text);return;}
        if(p.action==16){DeviceManager.act(sender,p.text);return;}
        if(p.action==19){StoreManager.act(sender,p.target,p.text);return;}
        if(p.action==18){AiManager.act(sender,p.target,p.text);return;}
        if(p.action==17){DeviceManager.mail(sender,p.target,p.text);return;}
        if(p.action==13){RepairManager.act(sender,p.target,p.text);return;}
        if(p.action==15){AssemblyManager.act(sender,p.target,p.text);return;}
        if(p.action==14){BankManager.act(sender,p.target,p.text);return;}
        if(p.action!=APP_CLOSE&&p.action!=END_CALL&&p.action!=DECLINE&&p.action!=COMPUTER_STATUS&&p.action!=COMPUTER_CLOSE&&p.action!=PLACE_PHONE&&!DeviceManager.allowed(sender,PhoneHardware.active(sender))){send(sender,ERROR,sender.getUUID(),"","Unlock your Perafone first.",false,false);return;}
        if (p.action!=COMPUTER_STATUS && p.action!=COMPUTER_CLOSE && p.action!=PLACE_PHONE && p.action!=APP_CLOSE && p.action!=END_CALL && p.action!=DECLINE
            && !PhoneHardware.canOperate(PhoneHardware.active(sender))) {
            send(sender,ERROR,sender.getUUID(),"","Phone needs to be reassembled or repaired.",false,false);
            return;
        }
        if (p.action != COMPUTER_STATUS && p.action != COMPUTER_CLOSE && !BatteryManager.hasPhone(sender)) return;
        switch (p.action) {
            case MESSAGE -> message(sender, p.target, p.text);
            case VOICE_CALL -> startCall(sender, p.target, false);
            case VIDEO_CALL -> startCall(sender, p.target, true);
            case ACCEPT -> accept(sender);
            case DECLINE -> decline(sender);
            case END_CALL -> end(sender.getUUID(), "Ended");
            case APP_OPEN -> BatteryManager.setAppOpen(sender,true);
            case APP_CLOSE -> BatteryManager.setAppOpen(sender,false);
            case GPS_REQUEST -> sendGpsSnapshot(sender);
            case COMPUTER_STATUS -> sendComputerStatus(sender, p.text);
            case PLACE_PHONE -> PhonePlacementManager.placeOrMove(sender);
            case COMPUTER_CLOSE -> ACTIVE_COMPUTERS.remove(sender.getUUID());
            case WEATHER_REQUEST -> sendWeatherForecast(sender);
            default -> { }
        }
    }

    public static void openComputer(ServerPlayer player, net.minecraft.core.BlockPos pos, boolean gaming) {
        ACTIVE_COMPUTERS.put(player.getUUID(), new ComputerUse(pos, player.level().dimension().location(), player.level().getGameTime()));
        send(player, 7, player.getUUID(), gaming ? "gaming" : "office", computerStatus(player, pos), false, false);
    }

    public static boolean isComputerInUse(Level level, BlockPos pos) {
        if (!(level instanceof ServerLevel serverLevel)) return false;
        long now = serverLevel.getGameTime();
        ACTIVE_COMPUTERS.entrySet().removeIf(entry -> now - entry.getValue().lastTick > 60
                || serverLevel.getServer().getPlayerList().getPlayer(entry.getKey()) == null);
        for (var entry : ACTIVE_COMPUTERS.entrySet()) {
            ComputerUse use = entry.getValue();
            if (use.pos.equals(pos) && use.dimension.equals(serverLevel.dimension().location())) return true;
        }
        return false;
    }

    private static void sendComputerStatus(ServerPlayer player, String coordinates) {
        try {
            String[] xyz = coordinates.split(",");
            if (xyz.length != 3) return;
            net.minecraft.core.BlockPos pos = new net.minecraft.core.BlockPos(
                    Integer.parseInt(xyz[0]), Integer.parseInt(xyz[1]), Integer.parseInt(xyz[2]));
            if (player.distanceToSqr(pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5) > 64.0) return;
            boolean gaming = player.level().getBlockState(pos).is(PerafoneContent.GAMING_PC.get());
            boolean office = player.level().getBlockState(pos).is(PerafoneContent.OFFICE_PC.get());
            if (!gaming && !office) return;
            ComputerUse active = ACTIVE_COMPUTERS.get(player.getUUID());
            if (active == null || !active.pos.equals(pos)) return;
            ACTIVE_COMPUTERS.put(player.getUUID(), new ComputerUse(pos, player.level().dimension().location(), player.level().getGameTime()));
            send(player, 8, player.getUUID(), gaming ? "gaming" : "office", computerStatus(player, pos), false, false);
        } catch (RuntimeException ignored) { }
    }

    private static String computerStatus(ServerPlayer player, net.minecraft.core.BlockPos pos) {
        boolean powered = PowerNetwork.isPowered(player.level(), pos);
        boolean internet = powered && HomeNetwork.hasInternet(player.level(), pos);
        boolean monitor = HomeNetwork.hasMonitor(player.level(), pos);
        if (monitor) {
            for (net.minecraft.core.Direction direction : net.minecraft.core.Direction.values()) {
                net.minecraft.core.BlockPos adjacent = pos.relative(direction);
                if (player.level().getBlockState(adjacent).is(PerafoneContent.COMPUTER_MONITOR.get())) {
                    monitor = PowerNetwork.isPowered(player.level(), adjacent);
                    break;
                }
            }
        }
        return pos.getX() + "," + pos.getY() + "," + pos.getZ() + ";" + powered + ";" + internet + ";" + monitor;
    }

    private static void sendGpsSnapshot(ServerPlayer requester) {
        for (ServerPlayer target : requester.server.getPlayerList().getPlayers()) {
            String dimension = target.level().dimension().location().toString();
            String coords = target.getBlockX() + "," + target.getBlockY() + "," + target.getBlockZ() + ";" + dimension;
            send(requester, 5, target.getUUID(), target.getGameProfile().getName(), coords, false, false);
        }
    }

    private static void sendWeatherForecast(ServerPlayer requester) {
        ServerLevel level = requester.serverLevel();
        net.minecraft.world.level.storage.LevelData rawData = level.getLevelData();
        if (!(rawData instanceof net.minecraft.world.level.storage.ServerLevelData data)) return;
        boolean rain = data.isRaining();
        boolean thunder = rain && data.isThundering();
        boolean cycle = level.getGameRules().getBoolean(net.minecraft.world.level.GameRules.RULE_WEATHER_CYCLE);
        long knownTicks = -1L;
        if (cycle) {
            if (data.getClearWeatherTime() > 0) knownTicks = data.getClearWeatherTime();
            else if (thunder) knownTicks = Math.max(0, Math.min(data.getRainTime(), data.getThunderTime()));
            else knownTicks = Math.max(0, data.getRainTime());
        }
        String weather = thunder ? "thunder" : rain ? "rain" : "clear";
        String forecast = level.getDayTime() + ";" + weather + ";" + cycle + ";" + knownTicks;
        send(requester, 9, requester.getUUID(), level.dimension().location().toString(), forecast, false, false);
    }
    private static void message(ServerPlayer sender, UUID targetId, String raw) {
        if (targetId == null) return;
        String text = raw == null ? "" : raw.strip();
        if (text.isEmpty() || text.length() > 280) {
            send(sender, ERROR, targetId, "", "Message must be 1–280 characters.", false, false); return;
        }
        long now = System.currentTimeMillis();
        if (now - LAST_MESSAGE.getOrDefault(sender.getUUID(), 0L) < 700) {
            send(sender, ERROR, targetId, "", "Wait a moment before sending another message.", false, false); return;
        }
        ServerPlayer recipient = sender.server.getPlayerList().getPlayer(targetId);
        if (recipient == null) {
            send(sender, ERROR, targetId, "", "That player is offline.", false, false); return;
        }
        LAST_MESSAGE.put(sender.getUUID(), now);
        send(sender, CHAT_MESSAGE, targetId, recipient.getGameProfile().getName(), text, false, true);
        send(recipient, CHAT_MESSAGE, sender.getUUID(), sender.getGameProfile().getName(), text, false, false);
    }

    static void startCall(ServerPlayer caller, UUID targetId, boolean video) {
        if (targetId == null || caller.getUUID().equals(targetId)) {
            send(caller, ERROR, targetId, "", "Choose another online player.", video, false); return;
        }
        ServerPlayer target = caller.server.getPlayerList().getPlayer(targetId);
        if (target == null) {
            send(caller, ERROR, targetId, "", "That player is offline.", video, false); return;
        }
        if (busy(caller.getUUID()) || busy(targetId) || LiveVideoManager.busy(caller) || LiveVideoManager.busy(target)) {
            send(caller, ERROR, targetId, target.getGameProfile().getName(), "One of you is already in a call.", video, false); return;
        }
        PendingCall call = new PendingCall(caller.getUUID(), targetId, video);
        PENDING.put(call.caller, call); PENDING.put(call.target, call);
        send(target, INCOMING, call.caller, caller.getGameProfile().getName(),
                video ? "Incoming video call" : "Incoming voice call", video, false);
        send(caller, CALL_STATE, call.target, target.getGameProfile().getName(), "Calling…", video, false);
    }

    private static void accept(ServerPlayer target) {
        PendingCall call = PENDING.get(target.getUUID());
        if (call == null || !call.target.equals(target.getUUID())) return;
        ServerPlayer caller = target.server.getPlayerList().getPlayer(call.caller);
        if (caller == null) {
            clearPending(call); send(target, CALL_STATE, call.caller, "", "Ended (caller offline)", call.video, false); return;
        }
        if (!VoiceBridgeAccess.connect(call.caller, call.target)) {
            clearPending(call);
            send(caller, CALL_STATE, call.target, target.getGameProfile().getName(), "Ended (install Simple Voice Chat or leave other groups)", call.video, false);
            send(target, CALL_STATE, call.caller, caller.getGameProfile().getName(), "Ended (install Simple Voice Chat or leave other groups)", call.video, false);
            return;
        }
        clearPending(call);
        ActiveCall active = new ActiveCall(call.caller, call.target, call.video);
        ACTIVE.put(call.caller, active); ACTIVE.put(call.target, active);
        send(caller, CALL_STATE, call.target, target.getGameProfile().getName(), "Connected", call.video, false);
        send(target, CALL_STATE, call.caller, caller.getGameProfile().getName(), "Connected", call.video, false);
    }

    private static void decline(ServerPlayer target) {
        PendingCall call = PENDING.get(target.getUUID());
        if (call == null || !call.target.equals(target.getUUID())) return;
        clearPending(call);
        ServerPlayer caller = target.server.getPlayerList().getPlayer(call.caller);
        if (caller != null) send(caller, CALL_STATE, call.target, target.getGameProfile().getName(), "Declined", call.video, false);
        send(target, CALL_STATE, call.caller, caller == null ? "Caller" : caller.getGameProfile().getName(), "Declined", call.video, false);
    }

    private static void clearPending(PendingCall call) { PENDING.remove(call.caller); PENDING.remove(call.target); }

    private static void end(UUID id, String reason) {
        PendingCall pending = PENDING.get(id);
        if (pending != null) {
            clearPending(pending);
            var server = net.neoforged.neoforge.server.ServerLifecycleHooks.getCurrentServer();
            if (server != null) {
                ServerPlayer a = server.getPlayerList().getPlayer(pending.caller);
                ServerPlayer b = server.getPlayerList().getPlayer(pending.target);
                if (a != null) send(a, CALL_STATE, pending.target, b == null ? "Player" : b.getGameProfile().getName(), reason, pending.video, false);
                if (b != null) send(b, CALL_STATE, pending.caller, a == null ? "Player" : a.getGameProfile().getName(), reason, pending.video, false);
            }
            return;
        }
        ActiveCall call = ACTIVE.get(id);
        if (call == null) return;
        ACTIVE.remove(call.caller); ACTIVE.remove(call.target);
        VoiceBridgeAccess.disconnect(call.caller, call.target);
        var server = net.neoforged.neoforge.server.ServerLifecycleHooks.getCurrentServer();
        if (server != null) {
            ServerPlayer a = server.getPlayerList().getPlayer(call.caller), b = server.getPlayerList().getPlayer(call.target);
            if (a != null) send(a, CALL_STATE, call.target, b == null ? "Player" : b.getGameProfile().getName(), reason, call.video, false);
            if (b != null) send(b, CALL_STATE, call.caller, a == null ? "Player" : a.getGameProfile().getName(), reason, call.video, false);
        }
    }

    private record PendingCall(UUID caller, UUID target, boolean video) { }
    private record ActiveCall(UUID caller, UUID target, boolean video) { }
    private record ComputerUse(BlockPos pos, ResourceLocation dimension, long lastTick) { }

    private static void registerPayloads(RegisterPayloadHandlersEvent event) {
        var registrar = event.registrar(PROTOCOL);
        LiveVideoPacket.register(registrar);
        CameraSharePacket.register(registrar);
        registrar.playToServer(ActionPacket.TYPE, ActionPacket.CODEC, (payload, context) ->
            context.enqueueWork(() -> {
                if (context.player() instanceof ServerPlayer player) act(player, payload);
            }));
        registrar.playToClient(NotifyPacket.TYPE, NotifyPacket.CODEC, (payload, context) ->
            context.enqueueWork(() -> ClientHooks.receive(payload.kind, payload.other, payload.name, payload.text, payload.video, payload.outgoing)));
    }

    private record ActionPacket(int action, UUID target, String text) implements CustomPacketPayload {
        private static final Type<ActionPacket> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath(MOD_ID, "action"));
        private static final StreamCodec<RegistryFriendlyByteBuf, ActionPacket> CODEC = StreamCodec.of(
            (b,p) -> { b.writeVarInt(p.action); b.writeUUID(p.target == null ? new UUID(0,0) : p.target); b.writeUtf(p.text == null ? "" : p.text, p.action==19?32767:p.action==21?2048:280); },
            b -> {int action=b.readVarInt();return new ActionPacket(action,b.readUUID(),b.readUtf(action==19?32767:action==21?2048:280));});
        @Override public Type<? extends CustomPacketPayload> type() { return TYPE; }
    }

    private record NotifyPacket(int kind, UUID other, String name, String text, boolean video, boolean outgoing) implements CustomPacketPayload {
        private static final Type<NotifyPacket> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath(MOD_ID, "notify"));
        private static final StreamCodec<RegistryFriendlyByteBuf, NotifyPacket> CODEC = StreamCodec.of(
            (b,p) -> { b.writeVarInt(p.kind); b.writeUUID(p.other == null ? new UUID(0,0) : p.other); b.writeUtf(p.name == null ? "" : p.name,64); b.writeUtf(p.text == null ? "" : p.text,(p.kind==21?32767:(p.kind==24||p.kind==25)?16384:280)); b.writeBoolean(p.video); b.writeBoolean(p.outgoing); },
            b -> {int kind=b.readVarInt();return new NotifyPacket(kind,b.readUUID(),b.readUtf(64),b.readUtf((kind==21?32767:(kind==24||kind==25)?16384:280)),b.readBoolean(),b.readBoolean());});
        @Override public Type<? extends CustomPacketPayload> type() { return TYPE; }
    }

    @SubscribeEvent
    public void onLogin(PlayerEvent.PlayerLoggedInEvent event){if(event.getEntity() instanceof ServerPlayer p)DeveloperContent.giveGuide(p);}

    @SubscribeEvent
    public void onLogout(PlayerEvent.PlayerLoggedOutEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) {
            end(player.getUUID(), "Ended (player left)");
            BankManager.logout(player);
            AssemblyManager.logout(player);
            LiveVideoManager.logout(player);
            CameraShareServer.logout(player);
            DeviceManager.logout(player);
            AiManager.logout(player);
            LaptopManager.close(player);
            player.getPersistentData().putBoolean(BatteryManager.APP_OPEN,false);
            if (!PhonePlacementManager.hasPlacedPhone(player))
                player.getPersistentData().putBoolean(BatteryManager.CHARGING,false);
            LAST_MESSAGE.remove(player.getUUID());
            ACTIVE_COMPUTERS.remove(player.getUUID());
        }
    }
}
