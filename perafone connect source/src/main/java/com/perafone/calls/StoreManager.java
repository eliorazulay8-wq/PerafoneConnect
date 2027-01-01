package com.perafone.calls;
import com.google.gson.*;
import java.util.*;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
final class StoreManager {
    static void send(ServerPlayer p,UUID token,String kind,JsonElement data){JsonObject root=new JsonObject();root.addProperty("kind",kind);root.add("data",data);String wire=root.toString();if(wire.length()>32767){root=new JsonObject();root.addProperty("kind","error");root.addProperty("data","App data exceeds the packet limit");wire=root.toString();}PerafoneCalls.sendRepairState(p,21,token,wire);}
    static void status(ServerPlayer p,UUID token,String kind,String text){send(p,token,kind,new JsonPrimitive(text));}
    private static boolean ready(ServerPlayer p){ItemStack s=PhoneHardware.held(p);return p.isAlive()&&!p.isSpectator()&&PhoneHardware.isPhone(s)&&s.getCount()==1&&PhoneHardware.canOperate(s)&&BatteryManager.battery(p)>0&&DeviceManager.allowed(p,s);}
    static JsonObject item(StoreRegistry r,UUID who,StoreRegistry.Listing l,boolean source){JsonObject o=new JsonObject();o.addProperty("id",l.id().toString());o.addProperty("title",l.title());o.addProperty("author",l.author());o.addProperty("kind",l.kind());o.addProperty("public",l.published());o.addProperty("own",l.owner().equals(who));o.addProperty("installed",r.installed(who,l.id()));if(source)o.addProperty("code",l.source());return o;}
    private static void list(ServerPlayer p,UUID token,StoreRegistry r,boolean mine,int page){var apps=r.list(p.getUUID(),mine);int count=Math.max(1,(apps.size()+3)/4);page=Math.max(0,Math.min(count-1,page));JsonObject o=new JsonObject();o.addProperty("mine",mine);o.addProperty("page",page);o.addProperty("pages",count);JsonArray a=new JsonArray();for(int i=page*4;i<Math.min(apps.size(),page*4+4);i++)a.add(item(r,p.getUUID(),apps.get(i),false));o.add("apps",a);send(p,token,"list",o);}
    static void act(ServerPlayer p,UUID token,String cmd){
        if(cmd.startsWith("os:")){PeraOsUpdateManager.act(p,token,cmd);return;}
        if(cmd.equals("close_laptop")){LaptopManager.close(p);return;}
        if(!LaptopManager.ready(p)&&!ready(p)){status(p,token,"error","Use a nearby laptop or hold one charged, unlocked phone.");return;}
        UUID who=p.getUUID();StoreData d=StoreData.get(p);StoreRegistry r=d.registry;
        try{
            if(cmd.startsWith("list:")){String[] q=cmd.split(":",3);list(p,token,r,q[1].equals("mine"),Integer.parseInt(q[2]));return;}
            if(cmd.startsWith("save:")){StoreRegistry.Listing l=r.create(who,p.getGameProfile().getName(),cmd.substring(5));d.setDirty();send(p,token,"detail",item(r,who,l,true));return;}
            if(cmd.startsWith("generate:")){AiManager.generate(p,token,cmd.substring(9));return;}
            String[] q=cmd.split(":",2);if(q.length!=2)throw new IllegalArgumentException("Invalid store request");UUID id=UUID.fromString(q[1]);StoreRegistry.Listing l=r.apps.get(id);
            if(l==null||!r.visible(who,l))throw new IllegalArgumentException("App unavailable");
            switch(q[0]){
                case "info"->{}
                case "install"->{if(!r.install(who,id))throw new IllegalArgumentException("Installed app limit reached");d.setDirty();}
                case "publish"->{if(!r.publish(who,id))throw new IllegalArgumentException("Only its creator can publish");d.setDirty();if(!l.published())for(ServerPlayer other:p.server.getPlayerList().getPlayers())PerafoneCalls.sendRepairState(other,23,id,"New PeraStore app: "+l.title());}
                case "remove"->{r.remove(who,id);d.setDirty();}
                case "delete"->{if(!r.delete(who,id))throw new IllegalArgumentException("Only its creator can delete");d.setDirty();list(p,token,r,true,0);return;}
                case "run"->{if(!r.canOpen(who,l))throw new IllegalArgumentException("Install the app first");send(p,token,"run",item(r,who,l,true));return;}
                default->throw new IllegalArgumentException("Unknown store action");
            }
            send(p,token,"detail",item(r,who,r.apps.get(id),true));
        }catch(IllegalArgumentException|IndexOutOfBoundsException e){String msg=e.getMessage()==null?"Invalid app request":e.getMessage();status(p,token,"error",msg.substring(0,Math.min(180,msg.length())));}
    }
}
