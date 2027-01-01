package com.perafone.calls;
import com.google.gson.*;
import java.util.*;
import net.minecraft.client.Minecraft;
final class PeraOsUpdateClient {
    static UUID token;static Object connection;static long sent,revision;static String kind="",message="";static JsonElement data;
    static void reset(){token=null;connection=Minecraft.getInstance().getConnection();kind="";data=null;message="";revision++;}
    static boolean waiting(){if(token!=null&&(connection!=Minecraft.getInstance().getConnection()||System.currentTimeMillis()-sent>10000)){token=null;message="Request timed out; refresh";revision++;}return token!=null;}
    static void send(String cmd){if(waiting())return;connection=Minecraft.getInstance().getConnection();if(connection==null){message="No server connection";return;}token=UUID.randomUUID();sent=System.currentTimeMillis();message="Working...";PerafoneCalls.sendAction(19,token,cmd);}
    static boolean receive(UUID id,String wire){if(token==null||!token.equals(id)||connection!=Minecraft.getInstance().getConnection())return false;
        token=null;try{JsonObject j=JsonParser.parseString(wire).getAsJsonObject();kind=j.get("kind").getAsString();data=j.get("data");message=kind.equals("error")?data.getAsString():"";}catch(RuntimeException e){kind="error";data=null;message="Invalid update response";}revision++;return true;
    }
}
