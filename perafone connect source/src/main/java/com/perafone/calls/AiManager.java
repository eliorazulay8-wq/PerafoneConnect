package com.perafone.calls;

import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.*;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;

/** Runs on the server thread; only the HTTP request executes asynchronously. */
final class AiManager {
    private static final int MAX_PER_DAY=50, MAX_IN_FLIGHT=2, MAX_TURNS=8;
    private static final Map<UUID,List<AiApi.Turn>> history=new HashMap<>();
    private static final Map<UUID,UUID> pending=new HashMap<>();
    private static final Map<UUID,Long> last=new HashMap<>();
    private static LocalDate date=LocalDate.now(ZoneOffset.UTC);
    private static int requestsToday=0;
    private static int inFlight=0;
    private static String key(){String k=System.getenv("OPENAI_API_KEY");return k==null?"":k.strip();}
    private static boolean permitted(ServerPlayer p){
        // Single-player host only by default. On a dedicated server the owner explicitly allowlists UUIDs.
        if(!p.server.isDedicatedServer())return p.server.isSingleplayerOwner(p.getGameProfile());
        String ids=System.getenv("PERAFONE_AI_ALLOWED_PLAYERS");
        if(ids==null)return false;
        for(String id:ids.split(","))if(p.getUUID().toString().equalsIgnoreCase(id.strip()))return true;
        return false;
    }
    private static boolean phoneReady(ServerPlayer p){
        ItemStack s=PhoneHardware.held(p);
        return p.isAlive()&&!p.isSpectator()&&PhoneHardware.isPhone(s)&&s.getCount()==1&&PhoneHardware.canOperate(s)
            &&BatteryManager.battery(p)>0&&DeviceManager.allowed(p,s);
    }
    private static void send(ServerPlayer p,UUID token,String text){PerafoneCalls.sendRepairState(p,20,token,text);}
    private static void error(ServerPlayer p,UUID token,String reason){send(p,token,"error:"+reason);}
    private static String availability(ServerPlayer p){return availability(p,false);}
    private static String availability(ServerPlayer p,boolean laptop){
        if(!permitted(p))return "AI access is not enabled for this player.";
        if(key().isEmpty())return "Set OPENAI_API_KEY on the Minecraft host and restart.";
        if(!phoneReady(p)&&!(laptop&&LaptopManager.ready(p)))return "Hold one charged, unlocked Perafone.";
        return "";
    }
    static void logout(ServerPlayer p){history.remove(p.getUUID());pending.remove(p.getUUID());last.remove(p.getUUID());}
    private static String reserve(UUID id,UUID token){
        if(pending.containsKey(id))return "One question is already running.";
        long now=System.currentTimeMillis();
        if(now-last.getOrDefault(id,0L)<12000)return "Wait 12 seconds between questions.";
        LocalDate today=LocalDate.now(ZoneOffset.UTC);if(!today.equals(date)){date=today;requestsToday=0;}
        if(requestsToday>=MAX_PER_DAY)return "Host daily AI request limit reached (50).";
        if(inFlight>=MAX_IN_FLIGHT)return "AI is busy. Try again shortly.";
        requestsToday++;inFlight++;last.put(id,now);pending.put(id,token);return "";
    }
    static void generate(ServerPlayer p,UUID token,String idea){
        String unavailable=availability(p,true);
        if(!unavailable.isEmpty()){StoreManager.status(p,token,"error",unavailable);return;}
        String prompt=idea.strip();if(prompt.isBlank()||prompt.length()>240){StoreManager.status(p,token,"error","Describe your app in 1-240 characters.");return;}
        UUID id=p.getUUID();String limit=reserve(id,token);if(!limit.isEmpty()){StoreManager.status(p,token,"error",limit);return;}
        StoreManager.status(p,token,"ai_start","GPT-6.2 Sol High is writing code...");
        var server=p.server;
        AiApi.ask(key(),List.of(new AiApi.Turn("user",prompt)),PeraScript.AI_INSTRUCTIONS).whenComplete((result,failure)->server.execute(()->{
            inFlight=Math.max(0,inFlight-1);if(!token.equals(pending.get(id)))return;pending.remove(id);
            ServerPlayer current=server.getPlayerList().getPlayer(id);if(current==null||current!=p)return;
            if(failure!=null||result==null||!result.error().isEmpty()){StoreManager.status(current,token,"error",result==null?"AI request failed.":result.error());return;}
            try{String code=PeraScript.generated(result.text());StoreManager.status(current,token,"ai_code",code);}
            catch(IllegalArgumentException ex){StoreManager.status(current,token,"error","AI produced invalid code: "+ex.getMessage());}
        }));
    }
    static void act(ServerPlayer p,UUID token,String cmd){
        UUID id=p.getUUID();String unavailable=availability(p);
        if("status".equals(cmd)){send(p,token,unavailable.isEmpty()?"status:Ready - messages go to OpenAI.":"status:"+unavailable);return;}
        if(!unavailable.isEmpty()){error(p,token,unavailable);return;}
        if("clear".equals(cmd)){if(pending.containsKey(id)){error(p,token,"Wait for the current reply.");return;}history.remove(id);send(p,token,"cleared:New chat");return;}
        if(!cmd.startsWith("ask:"))return;
        String prompt=cmd.substring(4).strip();
        if(prompt.isBlank()||prompt.length()>240){error(p,token,"Enter a question (1-240 characters).");return;}
        String limit=reserve(id,token);if(!limit.isEmpty()){error(p,token,limit);return;}
        List<AiApi.Turn> turns=new ArrayList<>(history.getOrDefault(id,List.of()));
        turns.add(new AiApi.Turn("user",prompt));
        send(p,token,"begin:Thinking (High)...");
        var server=p.server;
        AiApi.ask(key(),List.copyOf(turns)).whenComplete((result,failure)->server.execute(()->{
            inFlight=Math.max(0,inFlight-1);
            if(!token.equals(pending.get(id)))return;
            pending.remove(id);
            ServerPlayer current=server.getPlayerList().getPlayer(id);
            if(current==null||current!=p)return;
            if(failure!=null||result==null){error(current,token,"AI request failed.");return;}
            if(!result.error().isEmpty()){error(current,token,result.error());return;}
            turns.add(new AiApi.Turn("assistant",result.text()));
            while(turns.size()>MAX_TURNS)turns.remove(0);
            history.put(id,List.copyOf(turns));
            // Notify packets have a 280-character text field; chunk at code-point boundaries.
            String answer=result.text();for(int i=0;i<answer.length();){
                int end=Math.min(answer.length(),i+240);
                if(end<answer.length()&&Character.isHighSurrogate(answer.charAt(end-1)))end--;
                send(current,token,"part:"+answer.substring(i,end));i=end;
            }
            send(current,token,"done:Reply complete");
        }));
    }
}
