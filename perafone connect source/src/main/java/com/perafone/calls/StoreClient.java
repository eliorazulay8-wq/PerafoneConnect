package com.perafone.calls;
import com.google.gson.*;
import java.util.*;
import net.minecraft.client.Minecraft;
final class StoreClient {
    static UUID request;static Object connection;static boolean waiting;static String status="",kind="";static JsonElement data;
    static long revision;static boolean catalogDirty;
    static void open(){Object c=Minecraft.getInstance().getConnection();if(c!=connection){connection=c;waiting=false;request=null;kind="";data=null;revision++;} }
    static void send(String cmd){if(waiting)return;request=UUID.randomUUID();waiting=true;status="Working...";
        if(cmd.startsWith("generate:")){
            String key=LocalAiSettings.key(Minecraft.getInstance().gameDirectory.toPath());
            if(!key.isEmpty()){
                String prompt=cmd.substring(9).strip();if(prompt.isEmpty()||prompt.length()>240){waiting=false;status="Describe your app in 1-240 characters.";kind="error";revision++;return;}
                UUID token=request;Object session=connection;status="GPT-6.2 Sol High is writing code...";
                AiApi.ask(key,List.of(new AiApi.Turn("user",prompt)),PeraScript.AI_INSTRUCTIONS).whenComplete((answer,failure)->Minecraft.getInstance().execute(()->{
                    if(!token.equals(request)||session!=connection||session!=Minecraft.getInstance().getConnection())return;
                    waiting=false;try{
                        if(failure!=null||answer==null)throw new IllegalArgumentException("AI request failed.");
                        if(!answer.error().isEmpty())throw new IllegalArgumentException(answer.error());
                        data=new JsonPrimitive(PeraScript.generated(answer.text()));kind="ai_code";status="";
                    }catch(RuntimeException e){kind="error";status=Objects.toString(e.getMessage(),"Invalid AI code");}revision++;
                }));return;
            }
        }
        PerafoneCalls.sendAction(19,request,cmd);
    }
    static void receive(UUID token,String packet){
        if(PeraOsUpdateClient.receive(token,packet))return;
        if(!Objects.equals(connection,Minecraft.getInstance().getConnection())||!token.equals(request))return;
        try{JsonObject o=JsonParser.parseString(packet).getAsJsonObject();kind=o.get("kind").getAsString();data=o.get("data");
            if(kind.equals("ai_start")){status=data.getAsString();return;}
            waiting=false;status=kind.equals("error")?data.getAsString():"";revision++;
        }catch(RuntimeException e){waiting=false;status="Invalid store response";}
    }
}
