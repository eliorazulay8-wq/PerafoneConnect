package com.perafone.calls;
import java.util.*;
/** World-local email aliases. Never handles external email or Google credentials. */
final class MailAccounts {
    static final String DOMAIN="@peramail.mc";
    private final Map<UUID,String> byPlayer=new HashMap<>();
    private final Map<String,UUID> byAlias=new HashMap<>();
    static String normalize(String value){
        if(value==null)return null;
        String n=value.strip().toLowerCase(Locale.ROOT);
        if(n.endsWith(DOMAIN))n=n.substring(0,n.length()-DOMAIN.length());
        if(!n.matches("[a-z0-9][a-z0-9._-]{2,23}")||n.endsWith(".")||n.contains(".."))return null;
        return n;
    }
    boolean register(UUID player,String value){
        String alias=normalize(value);if(alias==null)return false;
        String old=byPlayer.get(player);if(old!=null)return old.equals(alias);
        if(byAlias.containsKey(alias))return false;
        byPlayer.put(player,alias);byAlias.put(alias,player);return true;
    }
    String address(UUID player){String n=byPlayer.get(player);return n==null?null:n+DOMAIN;}
    UUID resolve(String address){String n=normalize(address);return n==null?null:byAlias.get(n);}
    Map<UUID,String> snapshot(){return Map.copyOf(byPlayer);}
}
