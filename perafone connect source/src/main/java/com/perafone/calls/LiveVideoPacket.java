package com.perafone.calls;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.registration.PayloadRegistrar;
import net.minecraft.server.level.ServerPlayer;
import java.util.UUID;

/** Fixed 28,800-byte RGB565 frame, no variable allocation or image decompression. */
record LiveVideoPacket(UUID call,byte[] pixels) implements CustomPacketPayload {
    static final Type<LiveVideoPacket> TYPE=new Type<>(ResourceLocation.fromNamespaceAndPath(PerafoneCalls.MOD_ID,"doorbell_frame"));
    static final StreamCodec<RegistryFriendlyByteBuf,LiveVideoPacket> CODEC=StreamCodec.of(
        (b,p)->{if(p.pixels.length!=LiveVideoRules.BYTES)throw new IllegalArgumentException("Wrong frame length");b.writeUUID(p.call);b.writeBytes(p.pixels);},
        b->{UUID call=b.readUUID();if(b.readableBytes()!=LiveVideoRules.BYTES)throw new IllegalArgumentException("Wrong frame length");byte[] pixels=new byte[LiveVideoRules.BYTES];b.readBytes(pixels);return new LiveVideoPacket(call,pixels);}
    );
    @Override public Type<? extends CustomPacketPayload> type(){return TYPE;}
    static void register(PayloadRegistrar registrar){
        registrar.playBidirectional(TYPE,CODEC,(payload,context)->context.enqueueWork(()->{
            if(context.player() instanceof ServerPlayer p)LiveVideoManager.frame(p,payload);
            else LiveVideoClient.receiveFrame(payload.call,payload.pixels);
        }));
    }
    static void sendToServer(UUID id,byte[] data){PacketDistributor.sendToServer(new LiveVideoPacket(id,data));}
}
