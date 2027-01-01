package com.perafone.calls;
import java.util.*;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.network.chat.Component;

final class ConnectedManager {
    static void act(ServerPlayer p,UUID token,String cmd){
        if(!EcosystemManager.ready(p)){send(p,token,"Hold one charged, working and unlocked device.");return;}
        long now=p.server.overworld().getGameTime();var tag=p.getPersistentData();String stamp="perafone_connected_last";
        if(tag.contains(stamp)&&now>=tag.getLong(stamp)&&now-tag.getLong(stamp)<5){send(p,token,"Wait a moment and refresh.");return;}tag.putLong(stamp,now);
        var d=ConnectedData.get(p);var r=d.docs;UUID who=p.getUUID();
        try{var a=r.account(who);
            String[] parts=cmd.split(":",2);String val=parts.length==2?parts[1]:"";
            switch(parts[0]){
                case "sim" -> {int number=r.number(who);d.setDirty();send(p,token,"PeraSIM number: "+number+"\nIn-game calls use Simple Voice Chat; online players only.");}
                case "dial" -> {r.number(who);d.setDirty();var target=r.lookup(Integer.parseInt(val.strip()));var q=p.server.getPlayerList().getPlayer(target);if(q==null||!BatteryManager.hasPhone(q)||BatteryManager.battery(q)<=0)throw new IllegalArgumentException("Recipient offline or unavailable");PerafoneCalls.startCall(p,target,false);send(p,token,"Dial request sent; see call status.");}
                case "track" -> {UUID id=PhoneHardware.ensureId(PhoneHardware.held(p));p.getInventory().setChanged();a.trackedDevice=id;var pos=p.blockPosition();a.lastLocation=new EcosystemRules.Location(p.level().dimension().location().toString(),pos.getX(),pos.getY(),pos.getZ());d.setDirty();send(p,token,"Tracking enabled for this device: last position updates while you hold it or when dropped nearby.");}
                case "stoptrack" -> {a.trackedDevice=null;a.lastLocation=null;d.setDirty();send(p,token,"Tracking disabled. Location cleared.");}
                case "locate" -> {var q=a.lastLocation;send(p,token,q==null?"Enable tracking on your device first.":"Last known device position\n"+q.dimension()+"\n"+q.x()+", "+q.y()+", "+q.z()+"\nNot live tracking of other players.");}
                case "files" -> {var b=new StringBuilder("PeraDrive | "+a.files.size()+"/"+ConnectedRules.FILES+" documents");a.files.forEach((name,txt)->b.append("\n").append(name).append(" (").append(txt.length()).append(" chars)"));send(p,token,b.toString());}
                case "save" -> {String[] f=pair(val);r.save(who,f[0],f[1]);d.setDirty();send(p,token,"Saved: "+f[0]);}
                case "read" -> send(p,token,val+"\n"+r.read(who,val));
                case "delete" -> {r.delete(who,val);d.setDirty();send(p,token,"Deleted: "+val);}
                case "nearby" -> {var b=new StringBuilder("Bluetooth simulation | "+(a.shares?"Discoverable":"Receiving off"));for(var q:p.server.getPlayerList().getPlayers())if(q!=p&&q.level()==p.level()&&q.distanceToSqr(p)<=64&&EcosystemManager.ready(q)&&r.account(q.getUUID()).shares)b.append("\n").append(q.getGameProfile().getName());send(p,token,b.toString());}
                case "share" -> {String[] f=pair(val);var q=p.server.getPlayerList().getPlayerByName(f[0].strip());if(q==null||!EcosystemManager.ready(q))throw new IllegalArgumentException("Recipient unavailable; hold and unlock a device");r.offer(who,p.getGameProfile().getName(),q.getUUID(),f[1],Math.sqrt(q.distanceToSqr(p)),q.level()==p.level());d.setDirty();q.displayClientMessage(Component.literal("[PeraShare] "+p.getGameProfile().getName()+" offered a document. Open workspace inbox to accept or decline."),false);send(p,token,"Offer sent. Receiver must accept.");}
                case "inbox" -> {var b=new StringBuilder("Incoming document offers");for(var o:a.inbox.values())b.append("\n").append(o.id()).append(" ").append(o.filename()).append(" from ").append(o.senderName());send(p,token,b.toString());}
                case "accept" -> {r.accept(who,UUID.fromString(val));d.setDirty();send(p,token,"Document accepted and saved.");}
                case "decline" -> {r.decline(who,UUID.fromString(val));d.setDirty();send(p,token,"Document declined.");}
                case "sharing" -> {a.shares=!a.shares;d.setDirty();send(p,token,"Receiving "+(a.shares?"enabled":"disabled"));}
                case "theme" -> {a.theme=ConnectedRules.theme(Integer.parseInt(val));d.setDirty();send(p,token,"THEME:"+a.theme+"\nTheme saved.");}
                case "business" -> {var b=new StringBuilder("Companies | Directory");for(var c:d.businesses.companies.values()){if(b.length()>10000)break;b.append("\n").append(c.owner).append(" ").append(c.name).append(" (").append(c.staff.size()).append(" staff)").append(c.invites.contains(who)?" [invited]":"").append(c.staff.contains(who)?" [member]":"");}send(p,token,b.toString());}
                case "found" -> {var c=d.businesses.register(who,val);d.setDirty();send(p,token,"Registered "+c.name);}
                case "hire" -> {var q=p.server.getPlayerList().getPlayerByName(val.strip());if(q==null)throw new IllegalArgumentException("Player must be online");d.businesses.invite(who,q.getUUID());d.setDirty();q.displayClientMessage(Component.literal("[PeraCompany] Invitation from "+p.getGameProfile().getName()+". Open company directory."),false);send(p,token,"Invitation sent.");}
                case "join" -> {d.businesses.join(who,UUID.fromString(val));d.setDirty();send(p,token,"Joined company.");}
                case "leave" -> {d.businesses.leave(who,UUID.fromString(val));d.setDirty();send(p,token,"Left company.");}
                case "fire" -> {var q=p.server.getPlayerList().getPlayerByName(val.strip());UUID id=q!=null?q.getUUID():UUID.fromString(val);d.businesses.remove(who,id);d.setDirty();send(p,token,"Membership removed.");}
                case "settings" -> send(p,token,"THEME:"+a.theme+"\nShare receiving: "+(a.shares?"On":"Off")+"\nThemes 0-5");
                default -> send(p,token,"Unknown document request.");
            }
        }catch(IllegalArgumentException ex){send(p,token,ex.getMessage()==null?"Invalid request":ex.getMessage());}
    }
    static String[] pair(String val){String[] f=val.split("\\|",2);if(f.length!=2)throw new IllegalArgumentException("Separate fields using |");return f;}
    static void send(ServerPlayer p,UUID token,String value){PerafoneCalls.sendRepairState(p,25,token,value.substring(0,Math.min(value.length(),16384)));}
}
