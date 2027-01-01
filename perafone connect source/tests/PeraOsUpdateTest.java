package com.perafone.calls;
import com.google.gson.*;
import java.util.*;
import net.minecraft.nbt.CompoundTag;
public class PeraOsUpdateTest {
    static void check(boolean ok,String msg){if(!ok)throw new AssertionError(msg);}
    static void rejects(Runnable r,String msg){try{r.run();throw new AssertionError("Accepted "+msg);}catch(IllegalArgumentException expected){}}
    static JsonObject draft(String v,String n,int a,String s){var j=new JsonObject();j.addProperty("version",v);j.addProperty("notes",n);j.addProperty("accent",a);j.addProperty("script",s);return j;}
    public static void main(String[] args){
        var base=PeraOsRelease.BASE;check(!base.differs(base),"factory no update");
        var a=PeraOsRelease.build(draft("2.0","Added system counter",0x287b69,PeraScript.COUNTER));
        check(a.differs(base)&&!a.differs(a)&&!base.differs(a),"release availability");
        check(a.equals(PeraOsRelease.read(a.payload().toString())),"release JSON round trip");
        var d=new PeraOsUpdateData();d.publish(a);CompoundTag saved=d.save(new CompoundTag(),null);
        check(PeraOsUpdateData.load(saved,null).latest.equals(a),"world save round trip");
        var b=PeraOsRelease.build(draft("2.0","Same label new release",0x123456,""));
        check(b.differs(a)&&!b.id().equals(a.id()),"immutable distinct release id");
        d.publish(b);check(PeraOsUpdateData.decode(a.payload().toString()).equals(a),"older device snapshot survives later releases");
        check(PeraOsUpdateData.decode("broken").equals(base),"invalid legacy data fallback");
        check(!a.summary().has("script")&&a.summary().get("hasApp").getAsBoolean(),"metadata only on status");
        var program=PeraScript.parse(a.script());check(program.name().equals("Ore Counter"),"bundled system app parses");
        rejects(()->PeraOsRelease.build(draft("bad/version","",0,"")),"version");
        rejects(()->PeraOsRelease.build(draft("3.0","x".repeat(361),0,"")),"notes length");
        rejects(()->PeraOsRelease.build(draft("3.0","",-1,"")),"accent");
        rejects(()->PeraOsRelease.build(draft("3.0","",0,"import java.lang.Runtime;")),"arbitrary java");
        System.out.println("PeraOS release validation, version IDs, world serialization, legacy fallback, old-device manifest persistence model, bundled app parser passed.");
    }
}
