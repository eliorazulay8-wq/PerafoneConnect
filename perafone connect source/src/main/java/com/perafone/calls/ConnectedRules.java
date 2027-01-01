package com.perafone.calls;

import java.util.*;

/** Bounded, world-local document transfer. No host paths, executables or automatic acceptance. */
final class ConnectedRules {
    static final int FILES=16, INBOX=8, MAX_TEXT=1000;
    record Offer(UUID id,UUID sender,String senderName,String filename,String text){}
    static final class Account {
        final LinkedHashMap<String,String> files=new LinkedHashMap<>();
        final LinkedHashMap<UUID,Offer> inbox=new LinkedHashMap<>();
        int theme=0, number=0; boolean shares=true;
        UUID trackedDevice; EcosystemRules.Location lastLocation;
    }
    final Map<UUID,Account> accounts=new HashMap<>();
    Account account(UUID id){
        if(!accounts.containsKey(id)&&accounts.size()>=10000)throw new IllegalArgumentException("World document account limit reached");
        return accounts.computeIfAbsent(id,k->new Account());
    }
    static String filename(String name){
        String s=name.strip();if(!s.matches("[A-Za-z0-9][A-Za-z0-9 _-]{0,31}"))throw new IllegalArgumentException("Use 1-32 letters, numbers, spaces, _ or -");return s;
    }
    static String content(String text){
        if(text.length()>MAX_TEXT||text.chars().anyMatch(c->Character.isISOControl(c)&&c!='\n'&&c!='\t'))throw new IllegalArgumentException("Document exceeds 1000 characters or contains control characters");return text;
    }
    void save(UUID owner,String name,String text){
        name=filename(name);text=content(text);var a=account(owner);if(!a.files.containsKey(name)&&a.files.size()>=FILES)throw new IllegalArgumentException("Document limit reached");a.files.put(name,text);
    }
    String read(UUID owner,String name){String s=account(owner).files.get(filename(name));if(s==null)throw new IllegalArgumentException("Document not found");return s;}
    void delete(UUID owner,String name){if(account(owner).files.remove(filename(name))==null)throw new IllegalArgumentException("Document not found");}
    Offer offer(UUID from,String fromName,UUID to,String name,double distance,boolean sameDimension){
        if(from.equals(to)||!sameDimension||!Double.isFinite(distance)||distance<0||distance>8)throw new IllegalArgumentException("Recipient must be within 8 blocks in the same dimension");
        var a=account(to);if(!a.shares)throw new IllegalArgumentException("Recipient has turned off nearby sharing");
        if(a.inbox.size()>=INBOX)throw new IllegalArgumentException("Recipient inbox full");
        var o=new Offer(UUID.randomUUID(),from,EcosystemRules.text(fromName,32),filename(name),read(from,name));a.inbox.put(o.id,o);return o;
    }
    void accept(UUID to,UUID id){var a=account(to);var o=a.inbox.get(id);if(o==null)throw new IllegalArgumentException("Offer unavailable");
        if(a.files.containsKey(o.filename))throw new IllegalArgumentException("Rename or remove existing document before accepting");
        save(to,o.filename,o.text);a.inbox.remove(id);
    }
    void decline(UUID to,UUID id){if(account(to).inbox.remove(id)==null)throw new IllegalArgumentException("Offer unavailable");}
    int number(UUID who){
        var a=account(who);if(a.number!=0)return a.number;
        var used=new HashSet<Integer>();for(var q:accounts.values())used.add(q.number);
        for(int n=7000000;n<7010000;n++)if(!used.contains(n)){a.number=n;return n;}
        throw new IllegalArgumentException("No SIM numbers available");
    }
    UUID lookup(int number){if(number<7000000||number>=7010000)throw new IllegalArgumentException("Invalid PeraSIM number");return accounts.entrySet().stream().filter(e->e.getValue().number==number).map(Map.Entry::getKey).findFirst().orElseThrow(()->new IllegalArgumentException("Number not registered"));}
    static int theme(int n){if(n<0||n>5)throw new IllegalArgumentException("Theme must be 0-5");return n;}
}
