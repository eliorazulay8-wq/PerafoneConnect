package com.perafone.calls;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.LinkedHashMap;

public final class PhoneClientState {
    public static UUID selected, callPartner, incomingPartner;
    public static String incomingName="", status="Ready", callStatus="";
    public static boolean callVideo;
    public static int batteryPercent=100;
    public static boolean batteryCharging;
    public static final Map<UUID,GpsPoint> gpsPoints=new LinkedHashMap<>();
    public static UUID gpsSelected;
    public static double waypointX,waypointZ;
    public static boolean waypointSet;
    public static void clearGps(){gpsPoints.clear();}
    public static void putGps(UUID id,String name,int x,int y,int z,String dimension){if(id!=null)gpsPoints.put(id,new GpsPoint(id,name,x,y,z,dimension));}
    public record GpsPoint(UUID id,String name,int x,int y,int z,String dimension){}
    private static final Map<UUID,List<Message>> MESSAGES=new HashMap<>();
    private PhoneClientState() { }
    public static void addMessage(UUID id,String name,String text,boolean outgoing) {
        if(id==null)return;
        selected=id;
        List<Message> list=MESSAGES.computeIfAbsent(id,k->new ArrayList<>());
        list.add(new Message(name,text,outgoing));
        while(list.size()>80)list.remove(0);
        status=outgoing?"Message sent to "+name:"New message from "+name;
    }
    public static List<Message> messages(UUID id) { return id==null?List.of():MESSAGES.getOrDefault(id,List.of()); }
    public static void setIncoming(UUID id,String name,boolean video) {
        incomingPartner=id; incomingName=name; callVideo=video; callStatus=video?"Incoming video call":"Incoming voice call";
        selected=id; status=callStatus+" from "+name;
    }
    public static void setCallState(UUID id,String name,String state,boolean video) {
        callVideo=video; callStatus=state; status=state+(name.isEmpty()?"":" · "+name);
        if("Connected".equals(state)){callPartner=id;incomingPartner=null;incomingName="";}
        else if(state.equals("Ended")||state.startsWith("Ended ")||state.equals("Declined")){
            callPartner=null;incomingPartner=null;incomingName="";
        } else if(state.equals("Calling…")) callPartner=id;
    }
    public static void setStatus(String value){status=value;}
    public static void setBattery(int percent,boolean charging){batteryPercent=Math.max(0,Math.min(100,percent));batteryCharging=charging;}
    public record Message(String name,String text,boolean outgoing){ }
}
