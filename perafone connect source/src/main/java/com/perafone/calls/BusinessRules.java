package com.perafone.calls;

import java.util.*;

/** One business per founder. Invitations require acceptance. No owner can silently enroll players. */
final class BusinessRules {
    static final class Company {
        final UUID owner;String name;final LinkedHashSet<UUID> staff=new LinkedHashSet<>(),invites=new LinkedHashSet<>();
        Company(UUID owner,String name){this.owner=owner;this.name=name;}
    }
    final LinkedHashMap<UUID,Company> companies=new LinkedHashMap<>();
    Company owned(UUID who){var c=companies.get(who);if(c==null)throw new IllegalArgumentException("Register your own company first");return c;}
    Company register(UUID who,String name){
        String n=EcosystemRules.text(name,32);
        if(companies.values().stream().anyMatch(c->!c.owner.equals(who)&&c.name.equalsIgnoreCase(n)))throw new IllegalArgumentException("Company name taken");
        if(!companies.containsKey(who)&&companies.size()>=2000)throw new IllegalArgumentException("World company limit");
        var c=companies.computeIfAbsent(who,k->new Company(who,n));c.name=n;return c;
    }
    void invite(UUID owner,UUID who){var c=owned(owner);if(owner.equals(who)||c.staff.contains(who)||c.invites.size()>=16||c.staff.size()>=16)throw new IllegalArgumentException("Cannot invite");c.invites.add(who);}
    void join(UUID who,UUID owner){var c=owned(owner);if(!c.invites.contains(who)||c.staff.size()>=16)throw new IllegalArgumentException("No available invitation");c.invites.remove(who);c.staff.add(who);}
    void remove(UUID owner,UUID who){var c=owned(owner);c.staff.remove(who);c.invites.remove(who);}
    void leave(UUID who,UUID owner){var c=owned(owner);c.staff.remove(who);c.invites.remove(who);}
}
