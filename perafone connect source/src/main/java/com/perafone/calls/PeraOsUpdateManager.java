package com.perafone.calls;
import com.google.gson.*;
import java.util.*;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;

final class PeraOsUpdateManager {
    private static ItemStack phone(ServerPlayer p){
        ItemStack s=PhoneHardware.held(p);
        if(!p.isAlive()||p.isSpectator()||!PhoneHardware.isPhone(s)||s.getCount()!=1||!PhoneHardware.canOperate(s)||BatteryManager.battery(p)<=0||!DeviceManager.allowed(p,s))throw new IllegalArgumentException("Hold one working, charged and unlocked phone");
        return s;
    }
    private static boolean admin(ServerPlayer p){return p.hasPermissions(2);}
    private static void response(ServerPlayer p,UUID token,ItemStack s,String message){
        UUID id=PhoneHardware.ensureId(s);p.getInventory().setChanged();
        PeraOsRelease installed=PeraOsUpdateData.installed(s),latest=PeraOsUpdateData.get(p).latest;
        JsonObject j=new JsonObject();j.addProperty("phone",id.toString());j.addProperty("publisher",admin(p));j.add("installed",installed.summary());j.add("latest",latest.summary());j.addProperty("available",latest.differs(installed));j.addProperty("message",message);
        StoreManager.send(p,token,"os_state",j);
    }
    private static void announce(ServerPlayer p,PeraOsRelease release){
        String notice="PeraOS "+release.version()+" available. Open Software Update.";
        for(ServerPlayer player:p.server.getPlayerList().getPlayers()){
            player.displayClientMessage(Component.literal(notice),false);
            PerafoneCalls.sendRepairState(player,23,release.id(),notice);
        }
    }
    private static void laptopState(ServerPlayer p,UUID token,String message){
        JsonObject state=new JsonObject();state.add("latest",PeraOsUpdateData.get(p).latest.summary());state.addProperty("publisher",admin(p));state.addProperty("message",message);StoreManager.send(p,token,"os_laptop",state);
    }
    static void act(ServerPlayer p,UUID token,String cmd){
        try{
            if(cmd.equals("os:laptop_close")){LaptopManager.close(p);return;}
            if(cmd.startsWith("os:laptop_")){
                if(!LaptopManager.readyUpdate(p))throw new IllegalArgumentException("Use a nearby PeraOS Update Laptop");
                if(cmd.equals("os:laptop_status")){laptopState(p,token,"");return;}
                if(cmd.startsWith("os:laptop_publish:")){
                    if(!admin(p))throw new IllegalArgumentException("Only world operators can publish PeraOS updates");
                    PeraOsRelease release=PeraOsPackage.parse(cmd.substring("os:laptop_publish:".length()));
                    PeraOsUpdateData d=PeraOsUpdateData.get(p);
                    if(PeraOsPackage.sameContents(release,d.latest)){laptopState(p,token,"This package is already published");return;}
                    d.publish(release);laptopState(p,token,"Published "+release.version());announce(p,release);return;
                }
                throw new IllegalArgumentException("Invalid update laptop request");
            }
            ItemStack s=phone(p);UUID id=PhoneHardware.ensureId(s);p.getInventory().setChanged();
            PeraOsUpdateData d=PeraOsUpdateData.get(p);
            if(cmd.equals("os:status")){response(p,token,s,"");return;}
            if(cmd.startsWith("os:publish:")){
                if(!admin(p))throw new IllegalArgumentException("Only world operators can publish PeraOS updates");
                var release=PeraOsRelease.build(JsonParser.parseString(cmd.substring(11)).getAsJsonObject());
                d.publish(release);response(p,token,s,"Published "+release.version());
                announce(p,release);
                return;
            }
            if(cmd.startsWith("os:install:")){
                String[] parts=cmd.substring(11).split(":",-1);if(parts.length!=2||!id.equals(UUID.fromString(parts[0])))throw new IllegalArgumentException("Phone changed; refresh first");
                if(!d.latest.id().equals(UUID.fromString(parts[1]))||d.latest.id().equals(PeraOsRelease.BASE_ID))throw new IllegalArgumentException("Release changed; refresh first");
                if(BatteryManager.battery(p)<20)throw new IllegalArgumentException("Charge to at least 20% before updating");
                PeraOsUpdateData.install(s,d.latest);p.getInventory().setChanged();response(p,token,s,"Update installed");return;
            }
            if(cmd.startsWith("os:run:")){
                if(!id.equals(UUID.fromString(cmd.substring(7))))throw new IllegalArgumentException("Phone changed; refresh first");
                String code=PeraOsUpdateData.installed(s).script();if(code.isEmpty())throw new IllegalArgumentException("This release has no bundled app");
                StoreManager.send(p,token,"os_run",new JsonPrimitive(code));return;
            }
            throw new IllegalArgumentException("Invalid OS request");
        }catch(RuntimeException e){String msg=Objects.toString(e.getMessage(),"Invalid update");StoreManager.status(p,token,"error",msg.substring(0,Math.min(160,msg.length())));}
    }
}
