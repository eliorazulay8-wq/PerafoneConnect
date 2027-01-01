package com.perafone.calls;
import java.util.*;
final class BankClient {
    static long balance;static int cash;static String status="Connecting…";static List<String> history=List.of();
    static long updated;
    static void receive(String text){try{String[] p=text.split(";",-1);if(p.length<3)return;balance=Long.parseLong(p[0]);cash=Integer.parseInt(p[1]);status=p[2];history=List.of(Arrays.copyOfRange(p,3,p.length));updated=System.currentTimeMillis();}catch(RuntimeException ignored){}}
    static void action(String cmd,UUID target){PerafoneCalls.sendAction(14,target,cmd);status="Waiting for server…";}
}
