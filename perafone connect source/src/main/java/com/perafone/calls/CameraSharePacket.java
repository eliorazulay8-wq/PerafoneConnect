package com.perafone.calls;
import java.util.UUID;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.registration.PayloadRegistrar;

record CameraSharePacket(int kind,UUID id,UUID peer,int value,byte[] data) implements CustomPacketPayload {
    static final int OFFER=0,INVITE=1,ACCEPT=2,START=3,CHUNK=4,FINISH=5,CANCEL=6,ACK=7;
    static final Type<CameraSharePacket> TYPE=new Type<>(ResourceLocation.fromNamespaceAndPath(PerafoneCalls.MOD_ID,"camera_share"));
    static final StreamCodec<RegistryFriendlyByteBuf,CameraSharePacket> CODEC=StreamCodec.of(
        (b,p)->{if(p.kind<0||p.kind>7||p.data.length>CameraShareRules.CHUNK||p.kind!=CHUNK&&p.data.length!=0)throw new IllegalArgumentException("Invalid clip packet");b.writeByte(p.kind);b.writeUUID(p.id);b.writeUUID(p.peer);b.writeInt(p.value);b.writeByteArray(p.data);},
        b->{int k=b.readUnsignedByte();UUID id=b.readUUID(),peer=b.readUUID();int value=b.readInt();byte[] data=b.readByteArray(CameraShareRules.CHUNK);if(k>7||k!=CHUNK&&data.length!=0)throw new IllegalArgumentException("Invalid clip packet");return new CameraSharePacket(k,id,peer,value,data);}
    );
    @Override public Type<? extends CustomPacketPayload> type(){return TYPE;}
    static CameraSharePacket control(int kind,UUID id,UUID peer,int value){return new CameraSharePacket(kind,id,peer,value,new byte[0]);}
    static void register(PayloadRegistrar registrar){registrar.playBidirectional(TYPE,CODEC,(p,context)->context.enqueueWork(()->{
        if(context.player() instanceof ServerPlayer player)CameraShareServer.receive(player,p);else CameraShareClient.receive(p);
    }));}
}
