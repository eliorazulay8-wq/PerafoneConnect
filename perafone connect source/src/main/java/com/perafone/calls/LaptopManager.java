package com.perafone.calls;
import java.util.*;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.Level;
final class LaptopManager {
    private record Session(ResourceKey<Level> dimension,BlockPos pos,long expiry,boolean update){}
    private static final Map<UUID,Session> sessions=new HashMap<>();
    static void open(ServerPlayer p,BlockPos pos){open(p,pos,false);}
    static void openUpdate(ServerPlayer p,BlockPos pos){open(p,pos,true);}
    private static void open(ServerPlayer p,BlockPos pos,boolean update){sessions.put(p.getUUID(),new Session(p.level().dimension(),pos.immutable(),System.currentTimeMillis()+600000,update));PerafoneCalls.sendRepairState(p,22,p.getUUID(),update?"os_update":"");}
    static boolean ready(ServerPlayer p){return ready(p,false);}
    static boolean readyUpdate(ServerPlayer p){return ready(p,true);}
    private static boolean ready(ServerPlayer p,boolean update){Session s=sessions.get(p.getUUID());if(s==null||s.update()!=update)return false;if(!p.isAlive()||p.isSpectator()||s.expiry()<System.currentTimeMillis()||!s.dimension().equals(p.level().dimension())||p.distanceToSqr(s.pos().getX()+.5,s.pos().getY()+.5,s.pos().getZ()+.5)>36||!p.level().hasChunkAt(s.pos())||!p.level().getBlockState(s.pos()).is(update?UpdateLaptopContent.BLOCK.get():DeveloperContent.LAPTOP.get())){close(p);return false;}sessions.put(p.getUUID(),new Session(s.dimension(),s.pos(),System.currentTimeMillis()+600000,update));return true;}
    static void close(ServerPlayer p){sessions.remove(p.getUUID());}
}
