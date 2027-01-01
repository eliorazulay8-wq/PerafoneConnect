package com.perafone.calls;

import java.util.*;
import java.nio.charset.StandardCharsets;
final class StoreRegistry {
    static final int MAX_WORLD=200,MAX_OWN=16,MAX_INSTALLED=24;
    static final UUID SYSTEM=new UUID(0,0);
    record Listing(UUID id,UUID owner,String author,String source,boolean published){
        String title(){return PeraScript.parse(source).name();}
        String kind(){return PeraScript.parse(source).kind().name();}
    }
    final Map<UUID,Listing> apps=new LinkedHashMap<>();
    final Map<UUID,LinkedHashSet<UUID>> installed=new HashMap<>();
    void seed(){for(String source:PeraScript.TEMPLATES){String name=PeraScript.parse(source).name();UUID id=UUID.nameUUIDFromBytes(("perastore:"+name).getBytes(StandardCharsets.UTF_8));apps.putIfAbsent(id,new Listing(id,SYSTEM,"PeraStore",source,true));}}
    boolean installed(UUID who,UUID id){return installed.getOrDefault(who,new LinkedHashSet<>()).contains(id);}
    boolean visible(UUID who,Listing l){return l.published()||l.owner().equals(who);}
    boolean canOpen(UUID who,Listing l){return l.owner().equals(who)||installed(who,l.id())&&l.published();}
    Listing create(UUID owner,String author,String code){
        PeraScript.parse(code);
        if(apps.size()>=MAX_WORLD)throw new IllegalArgumentException("Store is full");
        if(apps.values().stream().filter(a->a.owner().equals(owner)).count()>=MAX_OWN)throw new IllegalArgumentException("Maximum 16 creations per player");
        if(installed.getOrDefault(owner,new LinkedHashSet<>()).size()>=MAX_INSTALLED)throw new IllegalArgumentException("Uninstall an app first");
        UUID id=UUID.randomUUID();Listing l=new Listing(id,owner,author,code,false);apps.put(id,l);installed.computeIfAbsent(owner,k->new LinkedHashSet<>()).add(id);return l;
    }
    boolean install(UUID who,UUID id){Listing l=apps.get(id);if(l==null||!visible(who,l))return false;var set=installed.computeIfAbsent(who,k->new LinkedHashSet<>());return set.contains(id)||set.size()<MAX_INSTALLED&&set.add(id);}
    boolean publish(UUID who,UUID id){Listing l=apps.get(id);if(l==null||!l.owner().equals(who))return false;apps.put(id,new Listing(id,who,l.author(),l.source(),true));return true;}
    boolean remove(UUID who,UUID id){var set=installed.get(who);return set!=null&&set.remove(id);}
    boolean delete(UUID who,UUID id){Listing l=apps.get(id);if(l==null||!l.owner().equals(who))return false;apps.remove(id);installed.values().forEach(s->s.remove(id));return true;}
    List<Listing> list(UUID who,boolean mine){return apps.values().stream().filter(l->mine?installed(who,l.id())||l.owner().equals(who):l.published()).sorted(Comparator.comparing(Listing::title,String.CASE_INSENSITIVE_ORDER)).toList();}
}
