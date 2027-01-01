package com.perafone.calls;
import java.util.*;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
final class DeviceManager {
    private record Attempt(int failures,long until){}
    private static final Map<UUID,UUID> unlocked=new HashMap<>();
    private static final Map<UUID,Attempt> attempts=new HashMap<>();
    private static final Map<UUID,Long> lastMail=new HashMap<>();
    static void logout(ServerPlayer p){unlocked.remove(p.getUUID());lastMail.remove(p.getUUID());}
    private static boolean usable(ServerPlayer p,ItemStack s){return p.isAlive()&&!p.isSpectator()&&PhoneHardware.isPhone(s)&&s.getCount()==1&&PhoneHardware.canOperate(s)&&BatteryManager.battery(p)>0;}
    // Protected item access for add-on phone functions. Unconfigured legacy phones must complete the intro.
    static boolean allowed(ServerPlayer p,ItemStack s){
        if(!PhoneHardware.isPhone(s))return true;
        UUID id=PhoneHardware.id(s);if(id==null)return true;var pin=DeviceData.get(p).phones.get(id);
        return pin==null||!pin.enabled()||s.getCount()==1&&id.equals(unlocked.get(p.getUUID()));
    }
    private static void reply(ServerPlayer p,UUID id,String state,String status){PerafoneCalls.sendRepairState(p,17,id,state+";"+status);}
    private static void mark(ServerPlayer p,ItemStack s,boolean pin){PhoneHardware.mutate(s,t->{t.putBoolean("setupComplete",true);t.putBoolean("pinProtected",pin);});p.getInventory().setChanged();}
    private static void readyOrEmail(ServerPlayer p,UUID id,DeviceData d,String message){
        if(d.accounts.address(p.getUUID())==null)reply(p,id,"email","Create your in-game email");
        else reply(p,id,"ready",message);
    }
    private static void emailStep(ServerPlayer p,UUID id,DeviceData d){
        String address=d.accounts.address(p.getUUID());
        reply(p,id,address==null?"email":"email_existing",address==null?"Choose your email name":address);
    }
    static void act(ServerPlayer p,String cmd){
        if(cmd.equals("lock")){unlocked.remove(p.getUUID());return;}
        ItemStack s=PhoneHardware.held(p);if(!usable(p,s)){reply(p,p.getUUID(),"error","Hold one working, charged Perafone.");return;}
        UUID id=PhoneHardware.ensureId(s);p.getInventory().setChanged();DeviceData d=DeviceData.get(p);DeviceData.Pin pin=d.phones.get(id);
        if(cmd.equals("status")){
            unlocked.remove(p.getUUID());
            if(pin==null){reply(p,id,"intro","Welcome to PeraOS");return;}
            mark(p,s,pin.enabled());
            if(!pin.enabled()){unlocked.put(p.getUUID(),id);readyOrEmail(p,id,d,"Welcome back");return;}
            reply(p,id,"locked","Enter your PIN");return;
        }
        boolean accountAccess=pin==null||!pin.enabled()||id.equals(unlocked.get(p.getUUID()));
        if(cmd.equals("account_status")&&accountAccess){emailStep(p,id,d);return;}
        if((cmd.startsWith("account:")||cmd.equals("account_continue"))&&accountAccess){
            String address=d.accounts.address(p.getUUID());
            if(cmd.startsWith("account:")){
                if(address!=null){emailStep(p,id,d);return;}
                String alias=cmd.substring(8);
                if(MailAccounts.normalize(alias)==null){reply(p,id,"email","Use 3-24 letters, numbers, . _ or -");return;}
                if(!d.accounts.register(p.getUUID(),alias)){reply(p,id,"email","Email name is already taken");return;}
                d.setDirty();address=d.accounts.address(p.getUUID());
            }
            if(address==null){emailStep(p,id,d);return;}
            if(pin==null){reply(p,id,"setup",address);return;}
            unlocked.put(p.getUUID(),id);reply(p,id,"ready","Email linked");return;
        }
        if(cmd.startsWith("setup:")&&pin==null){
            if(d.accounts.address(p.getUUID())==null){emailStep(p,id,d);return;}
            String value=cmd.substring(6);if(!value.isEmpty()&&!DeviceRules.validPin(value)){reply(p,id,"setup","Use 4-8 digits");return;}
            String salt=DeviceRules.salt();d.phones.put(id,new DeviceData.Pin(salt,value.isEmpty()?"":DeviceRules.hash(salt,value)));d.setDirty();
            mark(p,s,!value.isEmpty());unlocked.put(p.getUUID(),id);reply(p,id,"ready","Setup complete");return;
        }
        if(cmd.startsWith("unlock:")&&pin!=null&&pin.enabled()){
            long now=System.currentTimeMillis();Attempt a=attempts.get(id);
            if(a!=null&&a.until>now){reply(p,id,"locked","Try again in "+((a.until-now+999)/1000)+" seconds");return;}
            if(DeviceRules.matches(pin.salt(),pin.hash(),cmd.substring(7))){attempts.remove(id);unlocked.put(p.getUUID(),id);readyOrEmail(p,id,d,"Unlocked");return;}
            int misses=a==null?1:a.failures+1;attempts.put(id,new Attempt(misses>=5?0:misses,misses>=5?now+30000:0));reply(p,id,"locked",misses>=5?"Too many tries. Wait 30 seconds.":"Incorrect PIN");return;
        }
        if(cmd.startsWith("change:")&&pin!=null&&id.equals(unlocked.get(p.getUUID()))){
            String[] fields=cmd.substring(7).split(":",-1);
            if(fields.length!=2||pin.enabled()&&!DeviceRules.matches(pin.salt(),pin.hash(),fields[0])||!fields[1].isEmpty()&&!DeviceRules.validPin(fields[1])){reply(p,id,"settings","Incorrect current PIN or invalid new PIN");return;}
            String salt=DeviceRules.salt();d.phones.put(id,new DeviceData.Pin(salt,fields[1].isEmpty()?"":DeviceRules.hash(salt,fields[1])));d.setDirty();mark(p,s,!fields[1].isEmpty());reply(p,id,"settings",fields[1].isEmpty()?"PIN removed":"PIN updated");return;
        }
        reply(p,id,"error","Reopen the phone to continue");
    }
    private static void mailReply(ServerPlayer p,String message){PerafoneCalls.sendRepairState(p,18,p.getUUID(),"status;"+message);}
    static void mail(ServerPlayer p,UUID recipient,String cmd){
        ItemStack s=PhoneHardware.held(p);if(!usable(p,s)||!allowed(p,s)){mailReply(p,"Unlock a working phone first");return;}
        DeviceData d=DeviceData.get(p);String own=d.accounts.address(p.getUUID());
        if(own==null){mailReply(p,"Create an email during phone setup");return;}
        if(cmd.equals("account")){PerafoneCalls.sendRepairState(p,18,p.getUUID(),"account;"+own);return;}
        var q=d.inbox(p.getUUID());
        if(cmd.startsWith("read:")){
            int index;try{index=Integer.parseInt(cmd.substring(5));}catch(NumberFormatException e){return;}
            if(q.isEmpty()){PerafoneCalls.sendRepairState(p,18,p.getUUID(),"empty");return;}
            index=Math.max(0,Math.min(q.size()-1,index));var mail=new ArrayList<>(q).get(index);
            // delimiter removed before wire serialization
            String text="mail;"+index+";"+q.size()+";"+mail.name().replace(';',':')+";"+mail.subject().replace(';',':')+";"+mail.body().replace(';',':');
            PerafoneCalls.sendRepairState(p,18,mail.from(),text);return;
        }
        if(cmd.startsWith("send:")||cmd.startsWith("sendto:")){
            long now=System.currentTimeMillis();if(now-lastMail.getOrDefault(p.getUUID(),0L)<1000){mailReply(p,"Wait before sending again");return;}
            lastMail.put(p.getUUID(),now);
            boolean addressSend=cmd.startsWith("sendto:");
            String[] f=cmd.substring(addressSend?7:5).split("\\|",addressSend?3:2);
            if(addressSend){if(f.length!=3){mailReply(p,"Enter email address and message");return;}
                recipient=d.accounts.resolve(f[0]);if(recipient==null){mailReply(p,"Unknown PeraMail address");return;}
                f=new String[]{f[1],f[2]};
            }
            if(f.length!=2){mailReply(p,"Enter subject and message");return;}
            String subject=DeviceRules.clean(f[0],36),body=DeviceRules.clean(f[1],180);
            if(subject.isEmpty()||body.isEmpty()){mailReply(p,"Enter subject and message");return;}
            ServerPlayer to=recipient==null?null:p.server.getPlayerList().getPlayer(recipient);
            if(recipient==null||(!addressSend&&to==null)){mailReply(p,"Select an online player");return;}
            d.deliver(recipient,new DeviceData.Mail(p.getUUID(),own,subject,body,p.level().getGameTime()));
            mailReply(p,"Email sent");
            if(to!=null)PerafoneCalls.sendRepairState(to,19,p.getUUID(),"New PeraMail message");return;
        }
    }
}
