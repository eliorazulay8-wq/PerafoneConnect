package com.perafone.calls;
import de.maxhenkel.voicechat.api.Group;
import de.maxhenkel.voicechat.api.ForgeVoicechatPlugin;
import de.maxhenkel.voicechat.api.VoicechatApi;
import de.maxhenkel.voicechat.api.VoicechatPlugin;
import de.maxhenkel.voicechat.api.VoicechatServerApi;
import de.maxhenkel.voicechat.api.VoicechatConnection;

import java.util.UUID;
@ForgeVoicechatPlugin
public final class VoiceBridge implements VoicechatPlugin {
    private static volatile VoicechatServerApi serverApi;
    private record Pair(UUID a,UUID b){static Pair of(UUID x,UUID y){return x.compareTo(y)<=0?new Pair(x,y):new Pair(y,x);}}
    private static final java.util.Map<Pair,UUID> GROUPS=new java.util.HashMap<>();
    @Override public String getPluginId() { return "perafone_calls"; }
    @Override public void initialize(VoicechatApi api) {
        if (api instanceof VoicechatServerApi server) serverApi = server;
    }
    @Override public void registerEvents(de.maxhenkel.voicechat.api.events.EventRegistration registration) {
        registration.registerEvent(de.maxhenkel.voicechat.api.events.ClientSoundEvent.class, e -> CameraRecording.voice(new UUID(0,2),e.getRawAudio()));
        registration.registerEvent(de.maxhenkel.voicechat.api.events.ClientReceiveSoundEvent.EntitySound.class,e -> CameraRecording.voice(e.getId(),e.getRawAudio()));
        registration.registerEvent(de.maxhenkel.voicechat.api.events.ClientReceiveSoundEvent.LocationalSound.class,e -> CameraRecording.voice(e.getId(),e.getRawAudio()));
        registration.registerEvent(de.maxhenkel.voicechat.api.events.ClientReceiveSoundEvent.StaticSound.class,e -> CameraRecording.voice(e.getId(),e.getRawAudio()));
    }
    public static VoicechatServerApi getServerApi() { return serverApi; }

    public static boolean connect(UUID firstId, UUID secondId) {
        VoicechatServerApi api = serverApi;
        if (api == null) return false;
        VoicechatConnection first = api.getConnectionOf(firstId);
        VoicechatConnection second = api.getConnectionOf(secondId);
        if (first == null || second == null || !first.isInstalled() || !second.isInstalled() ||
                first.getGroup() != null || second.getGroup() != null) return false;
        Group group = api.groupBuilder().setName("Perafone call").setPassword(UUID.randomUUID().toString())
                .setPersistent(false).setHidden(true).setType(Group.Type.ISOLATED).build();
        first.setGroup(group);
        second.setGroup(group);
        GROUPS.put(Pair.of(firstId,secondId),group.getId());
        return true;
    }

    public static void disconnect(UUID firstId, UUID secondId) {
        VoicechatServerApi api = serverApi;
        if (api == null) return;
        VoicechatConnection first = api.getConnectionOf(firstId);
        VoicechatConnection second = api.getConnectionOf(secondId);
        UUID a=GROUPS.remove(Pair.of(firstId,secondId)),b=a;
        if (first != null&&a!=null&&first.getGroup()!=null&&a.equals(first.getGroup().getId())) first.setGroup(null);
        if (second != null&&b!=null&&second.getGroup()!=null&&b.equals(second.getGroup().getId())) second.setGroup(null);
    }
}
