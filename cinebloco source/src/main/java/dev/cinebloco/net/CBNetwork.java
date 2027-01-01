/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.resources.ResourceLocation
 *  net.minecraft.server.level.ServerPlayer
 *  net.minecraftforge.network.NetworkDirection
 *  net.minecraftforge.network.NetworkRegistry
 *  net.minecraftforge.network.PacketDistributor
 *  net.minecraftforge.network.simple.SimpleChannel
 */
package dev.cinebloco.net;

import dev.cinebloco.CineBloco;
import dev.cinebloco.net.C2SAccessEdit;
import dev.cinebloco.net.C2SBotao;
import dev.cinebloco.net.C2SChannelOp;
import dev.cinebloco.net.C2SControl;
import dev.cinebloco.net.C2SEditScreen;
import dev.cinebloco.net.C2SFileAck;
import dev.cinebloco.net.C2SFileChunk;
import dev.cinebloco.net.C2SFileOffer;
import dev.cinebloco.net.C2SFileRequest;
import dev.cinebloco.net.C2SFoco;
import dev.cinebloco.net.C2SInspecionar;
import dev.cinebloco.net.C2SMediaInfo;
import dev.cinebloco.net.C2SMp3Control;
import dev.cinebloco.net.C2SMp3Info;
import dev.cinebloco.net.C2SMp3Mode;
import dev.cinebloco.net.C2SOpenPlayer;
import dev.cinebloco.net.C2SPendriveName;
import dev.cinebloco.net.C2SPhoneCast;
import dev.cinebloco.net.C2SPlaylistUpload;
import dev.cinebloco.net.C2STapeOp;
import dev.cinebloco.net.C2STapeRecord;
import dev.cinebloco.net.C2SWallOp;
import dev.cinebloco.net.S2CChannelSync;
import dev.cinebloco.net.S2CClockSync;
import dev.cinebloco.net.S2CFeedback;
import dev.cinebloco.net.S2CFileChunk;
import dev.cinebloco.net.S2CFileStatus;
import dev.cinebloco.net.S2CFoco;
import dev.cinebloco.net.S2CFones;
import dev.cinebloco.net.S2CInspecionar;
import dev.cinebloco.net.S2CMp3Stop;
import dev.cinebloco.net.S2CMp3Sync;
import dev.cinebloco.net.S2COpenEditor;
import dev.cinebloco.net.S2CPolicySync;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.NetworkDirection;
import net.minecraftforge.network.NetworkRegistry;
import net.minecraftforge.network.PacketDistributor;
import net.minecraftforge.network.simple.SimpleChannel;

public final class CBNetwork {
    private static final String VERSION = "16";
    public static SimpleChannel CHANNEL;

    private CBNetwork() {
    }

    public static void register() {
        CHANNEL = NetworkRegistry.newSimpleChannel((ResourceLocation)CineBloco.id("main"), () -> VERSION, VERSION::equals, VERSION::equals);
        int id = 0;
        CHANNEL.messageBuilder(C2SEditScreen.class, id++, NetworkDirection.PLAY_TO_SERVER).encoder(C2SEditScreen::encode).decoder(C2SEditScreen::decode).consumerMainThread(C2SEditScreen::handle).add();
        CHANNEL.messageBuilder(C2SControl.class, id++, NetworkDirection.PLAY_TO_SERVER).encoder(C2SControl::encode).decoder(C2SControl::decode).consumerMainThread(C2SControl::handle).add();
        CHANNEL.messageBuilder(C2SMediaInfo.class, id++, NetworkDirection.PLAY_TO_SERVER).encoder(C2SMediaInfo::encode).decoder(C2SMediaInfo::decode).consumerMainThread(C2SMediaInfo::handle).add();
        CHANNEL.messageBuilder(C2SAccessEdit.class, id++, NetworkDirection.PLAY_TO_SERVER).encoder(C2SAccessEdit::encode).decoder(C2SAccessEdit::decode).consumerMainThread(C2SAccessEdit::handle).add();
        CHANNEL.messageBuilder(C2SPlaylistUpload.class, id++, NetworkDirection.PLAY_TO_SERVER).encoder(C2SPlaylistUpload::encode).decoder(C2SPlaylistUpload::decode).consumerMainThread(C2SPlaylistUpload::handle).add();
        CHANNEL.messageBuilder(C2SChannelOp.class, id++, NetworkDirection.PLAY_TO_SERVER).encoder(C2SChannelOp::encode).decoder(C2SChannelOp::decode).consumerMainThread(C2SChannelOp::handle).add();
        CHANNEL.messageBuilder(C2SWallOp.class, id++, NetworkDirection.PLAY_TO_SERVER).encoder(C2SWallOp::encode).decoder(C2SWallOp::decode).consumerMainThread(C2SWallOp::handle).add();
        CHANNEL.messageBuilder(C2STapeOp.class, id++, NetworkDirection.PLAY_TO_SERVER).encoder(C2STapeOp::encode).decoder(C2STapeOp::decode).consumerMainThread(C2STapeOp::handle).add();
        CHANNEL.messageBuilder(C2STapeRecord.class, id++, NetworkDirection.PLAY_TO_SERVER).encoder(C2STapeRecord::encode).decoder(C2STapeRecord::decode).consumerMainThread(C2STapeRecord::handle).add();
        CHANNEL.messageBuilder(C2SOpenPlayer.class, id++, NetworkDirection.PLAY_TO_SERVER).encoder(C2SOpenPlayer::encode).decoder(C2SOpenPlayer::decode).consumerMainThread(C2SOpenPlayer::handle).add();
        CHANNEL.messageBuilder(C2SMp3Control.class, id++, NetworkDirection.PLAY_TO_SERVER).encoder(C2SMp3Control::encode).decoder(C2SMp3Control::decode).consumerMainThread(C2SMp3Control::handle).add();
        CHANNEL.messageBuilder(C2SMp3Mode.class, id++, NetworkDirection.PLAY_TO_SERVER).encoder(C2SMp3Mode::encode).decoder(C2SMp3Mode::decode).consumerMainThread(C2SMp3Mode::handle).add();
        CHANNEL.messageBuilder(C2SMp3Info.class, id++, NetworkDirection.PLAY_TO_SERVER).encoder(C2SMp3Info::encode).decoder(C2SMp3Info::decode).consumerMainThread(C2SMp3Info::handle).add();
        CHANNEL.messageBuilder(C2SFileOffer.class, id++, NetworkDirection.PLAY_TO_SERVER).encoder(C2SFileOffer::encode).decoder(C2SFileOffer::decode).consumerMainThread(C2SFileOffer::handle).add();
        CHANNEL.messageBuilder(C2SFileChunk.class, id++, NetworkDirection.PLAY_TO_SERVER).encoder(C2SFileChunk::encode).decoder(C2SFileChunk::decode).consumerNetworkThread(C2SFileChunk::handle).add();
        CHANNEL.messageBuilder(C2SFileAck.class, id++, NetworkDirection.PLAY_TO_SERVER).encoder(C2SFileAck::encode).decoder(C2SFileAck::decode).consumerNetworkThread(C2SFileAck::handle).add();
        CHANNEL.messageBuilder(C2SFileRequest.class, id++, NetworkDirection.PLAY_TO_SERVER).encoder(C2SFileRequest::encode).decoder(C2SFileRequest::decode).consumerMainThread(C2SFileRequest::handle).add();
        CHANNEL.messageBuilder(C2SPhoneCast.class, id++, NetworkDirection.PLAY_TO_SERVER).encoder(C2SPhoneCast::encode).decoder(C2SPhoneCast::decode).consumerMainThread(C2SPhoneCast::handle).add();
        CHANNEL.messageBuilder(C2SPendriveName.class, id++, NetworkDirection.PLAY_TO_SERVER).encoder(C2SPendriveName::encode).decoder(C2SPendriveName::decode).consumerMainThread(C2SPendriveName::handle).add();
        CHANNEL.messageBuilder(C2SInspecionar.class, id++, NetworkDirection.PLAY_TO_SERVER).encoder(C2SInspecionar::encode).decoder(C2SInspecionar::decode).consumerMainThread(C2SInspecionar::handle).add();
        CHANNEL.messageBuilder(C2SFoco.class, id++, NetworkDirection.PLAY_TO_SERVER).encoder(C2SFoco::encode).decoder(C2SFoco::decode).consumerMainThread(C2SFoco::handle).add();
        CHANNEL.messageBuilder(C2SBotao.class, id++, NetworkDirection.PLAY_TO_SERVER).encoder(C2SBotao::encode).decoder(C2SBotao::decode).consumerMainThread(C2SBotao::handle).add();
        CHANNEL.messageBuilder(S2COpenEditor.class, id++, NetworkDirection.PLAY_TO_CLIENT).encoder(S2COpenEditor::encode).decoder(S2COpenEditor::decode).consumerMainThread(S2COpenEditor::handle).add();
        CHANNEL.messageBuilder(S2CClockSync.class, id++, NetworkDirection.PLAY_TO_CLIENT).encoder(S2CClockSync::encode).decoder(S2CClockSync::decode).consumerMainThread(S2CClockSync::handle).add();
        CHANNEL.messageBuilder(S2CFeedback.class, id++, NetworkDirection.PLAY_TO_CLIENT).encoder(S2CFeedback::encode).decoder(S2CFeedback::decode).consumerMainThread(S2CFeedback::handle).add();
        CHANNEL.messageBuilder(S2CPolicySync.class, id++, NetworkDirection.PLAY_TO_CLIENT).encoder(S2CPolicySync::encode).decoder(S2CPolicySync::decode).consumerMainThread(S2CPolicySync::handle).add();
        CHANNEL.messageBuilder(S2CChannelSync.class, id++, NetworkDirection.PLAY_TO_CLIENT).encoder(S2CChannelSync::encode).decoder(S2CChannelSync::decode).consumerMainThread(S2CChannelSync::handle).add();
        CHANNEL.messageBuilder(S2CMp3Sync.class, id++, NetworkDirection.PLAY_TO_CLIENT).encoder(S2CMp3Sync::encode).decoder(S2CMp3Sync::decode).consumerMainThread(S2CMp3Sync::handle).add();
        CHANNEL.messageBuilder(S2CMp3Stop.class, id++, NetworkDirection.PLAY_TO_CLIENT).encoder(S2CMp3Stop::encode).decoder(S2CMp3Stop::decode).consumerMainThread(S2CMp3Stop::handle).add();
        CHANNEL.messageBuilder(S2CFileStatus.class, id++, NetworkDirection.PLAY_TO_CLIENT).encoder(S2CFileStatus::encode).decoder(S2CFileStatus::decode).consumerNetworkThread(S2CFileStatus::handle).add();
        CHANNEL.messageBuilder(S2CFileChunk.class, id++, NetworkDirection.PLAY_TO_CLIENT).encoder(S2CFileChunk::encode).decoder(S2CFileChunk::decode).consumerNetworkThread(S2CFileChunk::handle).add();
        CHANNEL.messageBuilder(S2CInspecionar.class, id++, NetworkDirection.PLAY_TO_CLIENT).encoder(S2CInspecionar::encode).decoder(S2CInspecionar::decode).consumerMainThread(S2CInspecionar::handle).add();
        CHANNEL.messageBuilder(S2CFoco.class, id++, NetworkDirection.PLAY_TO_CLIENT).encoder(S2CFoco::encode).decoder(S2CFoco::decode).consumerMainThread(S2CFoco::handle).add();
        CHANNEL.messageBuilder(S2CFones.class, id++, NetworkDirection.PLAY_TO_CLIENT).encoder(S2CFones::encode).decoder(S2CFones::decode).consumerMainThread(S2CFones::handle).add();
    }

    public static void sendTo(ServerPlayer player, Object msg) {
        CHANNEL.send(PacketDistributor.PLAYER.with(() -> player), msg);
    }

    public static void sendToAll(Object msg) {
        CHANNEL.send(PacketDistributor.ALL.noArg(), msg);
    }

    public static void sendToServer(Object msg) {
        CHANNEL.sendToServer(msg);
    }
}

