package com.perafone.calls;

import java.util.*;

/** World-scoped rules. Call only on the server thread. Never trusts client balances. */
final class EcosystemRules {
    static final int MAX_POSTS=80, MAX_LISTINGS=100, MAX_ACCOUNTS=10000;
    static final Set<String> COMMODITIES=Set.of("iron","gold","diamond","redstone","copper");
    record Post(String author,String body){}
    record Offer(UUID id,UUID seller,String sellerName,String item,int count,int price){}
    record Location(String dimension,int x,int y,int z){}
    static final class Profile {
        String company="", note="", plan="Basic"; Location location;
        long earnings;
    }
    final Map<UUID,Profile> profiles=new HashMap<>();
    final LinkedHashMap<UUID,Offer> offers=new LinkedHashMap<>();
    final ArrayDeque<Post> posts=new ArrayDeque<>();
    Profile profile(UUID player){
        if(!profiles.containsKey(player)&&profiles.size()>=MAX_ACCOUNTS)throw new IllegalArgumentException("World account limit reached");
        return profiles.computeIfAbsent(player,k->new Profile());
    }
    static String text(String raw,int max){
        String s=raw.strip();if(s.isEmpty()||s.length()>max||s.chars().anyMatch(Character::isISOControl))
            throw new IllegalArgumentException("Enter 1-"+max+" printable characters");
        return s;
    }
    void post(String author,String raw){posts.addFirst(new Post(text(author,32),text(raw,140)));while(posts.size()>MAX_POSTS)posts.removeLast();}
    void company(UUID who,String name){profile(who).company=text(name,32);}
    void note(UUID who,String value){profile(who).note=text(value,180);}
    static void validateOffer(String item,int count,int price){
        if(!COMMODITIES.contains(item)||count<1||count>64||price<1||price>64)throw new IllegalArgumentException("Use iron/gold/diamond/redstone/copper, 1-64 units, 1-64 emeralds");
    }
    Offer list(UUID who,String name,String item,int count,int price){
        validateOffer(item,count,price); if(offers.size()>=MAX_LISTINGS||offers.values().stream().filter(o->o.seller.equals(who)).count()>=8)throw new IllegalArgumentException("Listing limit reached");
        profile(who); Offer o=new Offer(UUID.randomUUID(),who,text(name,32),item,count,price); offers.put(o.id,o);return o;
    }
    Offer byIndex(int index){
        if(index<1||index>offers.size())throw new IllegalArgumentException("Listing unavailable; refresh");
        return new ArrayList<>(offers.values()).get(index-1);
    }
    Offer require(UUID id){Offer o=offers.get(id);if(o==null)throw new IllegalArgumentException("Listing no longer available");return o;}
    Offer checkPurchase(UUID buyer,UUID id){
        Offer o=require(id);if(o.seller.equals(buyer))throw new IllegalArgumentException("Cannot buy your own listing");
        if(profile(o.seller).earnings>1_000_000-o.price)throw new IllegalArgumentException("Seller must claim earnings first");
        return o;
    }
    void completePurchase(UUID buyer,UUID id){Offer o=checkPurchase(buyer,id);profile(o.seller).earnings+=o.price;offers.remove(id);}
    void cancel(UUID who,UUID id){if(!require(id).seller.equals(who))throw new IllegalArgumentException("You do not own this listing");offers.remove(id);}
    static int signal(int distance,int range){return distance>range?0:Math.max(1,Math.min(5,5-distance*5/Math.max(1,range)));}
    static int temperature(int old,boolean active,boolean charging,boolean submerged){
        int target=submerged?23:active&&charging?48:active?39:charging?35:24;
        return Math.max(18,Math.min(55,old+Integer.signum(target-old)));
    }
}
