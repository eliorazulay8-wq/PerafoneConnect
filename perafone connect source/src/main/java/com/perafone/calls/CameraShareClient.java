package com.perafone.calls;

import java.io.*;
import java.nio.file.*;
import java.time.*;
import java.time.format.DateTimeFormatter;
import java.util.*;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.network.PacketDistributor;

@EventBusSubscriber(modid=PerafoneCalls.MOD_ID,value=Dist.CLIENT)
public final class CameraShareClient {
    private static UUID id,peer;
    private static int size,offset;
    private static boolean incoming,started,accepted;
    private static Path source,partial,target;
    private static InputStream input;
    private static OutputStream output;
    private static Object connection;
    private static long last;
    private static String status="";
    private static UUID ZERO=new UUID(0,0);
    private static void send(int kind,int value){PacketDistributor.sendToServer(CameraSharePacket.control(kind,id,peer==null?ZERO:peer,value));}
    public static boolean busy(){return id!=null;}
    public static boolean invited(){return busy()&&incoming&&!accepted;}
    public static String status(){return status;}
    public static String peerName(UUID uuid){var p=ClientHooks.findPlayer(uuid);return p==null?"Player":p.getProfile().getName();}
    public static List<UUID> peers(){var mc=Minecraft.getInstance();if(mc.getConnection()==null||mc.player==null)return List.of();return mc.getConnection().getOnlinePlayers().stream().map(p->p.getProfile().getId()).filter(p->!p.equals(mc.player.getUUID())).sorted().toList();}
    public static void offer(Path path,UUID recipient){
        if(busy()||!CameraRecording.permitted()||!CameraRecording.clips().contains(path))return;
        try{
            long length=Files.size(path);if(length>CameraShareRules.MAX||length<224){status="Sharing limit: 64 MiB";return;}
            if(Files.isSymbolicLink(path))return;
            id=UUID.randomUUID();peer=recipient;size=(int)length;source=path;incoming=false;last=System.nanoTime();status="Waiting for "+peerName(peer);send(CameraSharePacket.OFFER,size);
        }catch(Exception e){reset("Cannot offer video");}
    }
    public static void accept(){if(!invited()||!CameraRecording.permitted())return;try{accepted=true;last=System.nanoTime();send(CameraSharePacket.ACCEPT,0);status="Preparing download";}catch(Exception e){reset("Unable to accept");}}
    public static void cancel(){if(!busy())return;try{send(CameraSharePacket.CANCEL,0);}catch(Exception ignored){}reset("Sharing cancelled");}
    private static void notice(String msg){var p=Minecraft.getInstance().player;if(p!=null)p.displayClientMessage(Component.literal("[PeraCamera] "+msg),false);}
    static void receive(CameraSharePacket p){
        if(p.kind()==CameraSharePacket.INVITE){
            if(busy()||p.value()<224||p.value()>CameraShareRules.MAX){PacketDistributor.sendToServer(CameraSharePacket.control(CameraSharePacket.CANCEL,p.id(),p.peer(),0));return;}
            id=p.id();peer=p.peer();size=p.value();incoming=true;last=System.nanoTime();
            status="Video from "+peerName(peer)+" ("+(size/1024)+" KiB)";notice(status+". Open Camera > Videos to accept or decline.");return;
        }
        if(id==null||!id.equals(p.id()))return;
        last=System.nanoTime();
        try{
            switch(p.kind()){
                case CameraSharePacket.START -> {
                    if(started||p.value()!=size||incoming&&!accepted)throw new IOException("Invalid start");
                    if(incoming){
                        Files.createDirectories(CameraRecording.directory());
                        String name="Pera-"+DateTimeFormatter.ofPattern("yyyyMMdd-HHmmss").format(LocalDateTime.now())+"-"+UUID.randomUUID().toString().substring(0,8);
                        target=CameraRecording.directory().resolve(name+".avi");partial=target.resolveSibling(name+".part");
                        output=Files.newOutputStream(partial,StandardOpenOption.CREATE_NEW,StandardOpenOption.WRITE);
                    }else {if(Files.isSymbolicLink(source)||Files.size(source)!=size)throw new IOException("Video changed");input=Files.newInputStream(source);}
                    started=true;status=incoming?"Receiving video":"Sending video";
                }
                case CameraSharePacket.CHUNK -> {
                    if(!incoming||!started||p.value()!=offset||p.data().length==0||p.data().length>size-offset)throw new IOException("Invalid video chunk");
                    output.write(p.data());offset+=p.data().length;status="Receiving "+(100L*offset/size)+"%";
                }
                case CameraSharePacket.FINISH -> {
                    if(!incoming||!started||offset!=size)throw new IOException("Incomplete video");
                    output.close();output=null;
                    try(var reader=new CameraAvi.Reader(partial)){if(reader.count()==0)throw new IOException("Empty clip");}
                    Files.move(partial,target);partial=null;send(CameraSharePacket.ACK,size);reset("Video received; refresh library");notice(status);
                }
                case CameraSharePacket.ACK -> {if(!incoming&&offset==size){reset("Video delivered");notice(status);}}
                case CameraSharePacket.CANCEL -> reset("Share declined, expired or cancelled");
                default -> {}
            }
        }catch(Exception e){cancel();status="Transfer failed";}
    }
    @SubscribeEvent public static void tick(ClientTickEvent.Post event){
        CameraRecording.tick();
        var c=Minecraft.getInstance().getConnection();
        if(c!=connection){connection=c;reset("");return;}
        if(!busy())return;
        long elapsed=System.nanoTime()-last;
        if(elapsed>(started?15_000_000_000L:65_000_000_000L)){cancel();return;}
        if(!started||incoming||offset>=size)return;
        try{
            byte[] data=input.readNBytes(Math.min(CameraShareRules.CHUNK,size-offset));if(data.length==0)throw new IOException("File truncated");
            PacketDistributor.sendToServer(new CameraSharePacket(CameraSharePacket.CHUNK,id,peer,offset,data));offset+=data.length;last=System.nanoTime();status="Sending "+(100L*offset/size)+"%";
            if(offset==size){input.close();input=null;status="Waiting for delivery";}
        }catch(Exception e){cancel();status="Send failed";}
    }
    private static void reset(String msg){
        try{if(input!=null)input.close();}catch(Exception ignored){}
        try{if(output!=null)output.close();}catch(Exception ignored){}
        try{if(partial!=null)Files.deleteIfExists(partial);}catch(Exception ignored){}
        id=peer=null;size=offset=0;incoming=started=accepted=false;input=null;output=null;source=partial=target=null;status=msg;
    }
}
