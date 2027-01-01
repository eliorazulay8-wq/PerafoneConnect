package com.perafone.calls;

import java.util.*;
import net.minecraft.client.Minecraft;

final class AiClient {
    record Line(String role,String text){}
    static final List<Line> turns=new ArrayList<>();
    static String status="Checking API configuration...",answer="";
    static boolean waiting,clearing;
    private static UUID request,statusRequest;
    private static Object connection;
    static void open(){
        Object c=Minecraft.getInstance().getConnection();
        if(connection!=c){connection=c;turns.clear();answer="";waiting=clearing=false;request=null;}
        statusRequest=UUID.randomUUID();PerafoneCalls.sendAction(18,statusRequest,"status");
    }
    static void ask(String prompt){
        if(waiting||clearing||prompt.isBlank())return;
        request=UUID.randomUUID();answer="";waiting=true;status="Sending...";
        add(new Line("You",prompt));PerafoneCalls.sendAction(18,request,"ask:"+prompt);
    }
    static void clear(){
        if(waiting||clearing)return;
        request=UUID.randomUUID();clearing=true;PerafoneCalls.sendAction(18,request,"clear");
    }
    private static void add(Line t){turns.add(t);while(turns.size()>12)turns.remove(0);}
    static void receive(UUID token,String packet){
        if(!Objects.equals(connection,Minecraft.getInstance().getConnection()))return;
        int i=packet.indexOf(':');if(i<0)return;String kind=packet.substring(0,i),text=packet.substring(i+1);
        if("status".equals(kind)&&token.equals(statusRequest)){if(!waiting)status=text;return;}
        if(!token.equals(request))return;
        switch(kind){
            case "begin"->status=text;
            case "part"->{if(waiting&&answer.length()<6000)answer+=text;}
            case "done"->{if(waiting&&!answer.isEmpty())add(new Line("AI",answer));answer="";waiting=false;status=text;}
            case "error"->{answer="";waiting=false;clearing=false;status=text;}
            case "cleared"->{turns.clear();answer="";waiting=false;clearing=false;status=text;}
        }
    }
}
