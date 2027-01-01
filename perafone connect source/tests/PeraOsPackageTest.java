package com.perafone.calls;
import java.io.*;
import java.nio.file.*;
import java.util.*;
import com.google.gson.*;
import net.minecraft.nbt.CompoundTag;
public class PeraOsPackageTest{
 static void check(boolean b,String m){if(!b)throw new AssertionError(m);}
 static void reject(Runnable r,String msg){try{r.run();throw new AssertionError("accepted "+msg);}catch(IllegalArgumentException expected){}}
 static void mainFile(Path f)throws Exception{
   PeraOsRelease a=PeraOsPackage.read(f),b=PeraOsPackage.parse(PeraOsPackage.encode(a));
   check(PeraOsPackage.sameContents(a,b)&&!a.id().equals(b.id()),"portable release content; server-assigned IDs");
   check(PeraScript.parse(a.script()).name().equals("Pera Quick Tools"),"sample app");
   PeraOsUpdateData save=new PeraOsUpdateData();save.publish(a);
   var loaded=PeraOsUpdateData.load(save.save(new CompoundTag(),null),null);
   check(loaded.latest.equals(a),"publisher world save and release snapshot");
   JsonObject j=JsonParser.parseString(PeraOsPackage.encode(a)).getAsJsonObject();
   j.addProperty("java","Runtime.exec");reject(()->PeraOsPackage.parse(j.toString()),"unexpected executable field");j.remove("java");
   j.addProperty("script","import java.lang.Runtime;");reject(()->PeraOsPackage.parse(j.toString()),"Java source");
   j.addProperty("script","");j.addProperty("accent",1.5);reject(()->PeraOsPackage.parse(j.toString()),"fractional RGB");
   j.addProperty("accent",999);j.addProperty("format","future-format");reject(()->PeraOsPackage.parse(j.toString()),"unknown format");
   reject(()->PeraOsPackage.parse("x".repeat(PeraOsPackage.MAX_WIRE+1)),"too large packet");
   Path temp=Files.createTempDirectory("peraos-test");try{
     Path dir=PeraOsPackage.folder(temp);Files.copy(f,dir.resolve("release.peraos"));Files.writeString(dir.resolve("bad.txt"),"abc");Files.writeString(dir.resolve("big.peraos"),"x".repeat(PeraOsPackage.MAX_BYTES+1));check(PeraOsPackage.files(temp).size()==2,"filtered folder listing");
     try{PeraOsPackage.read(dir.resolve("bad.txt"));throw new AssertionError("accepted wrong extension");}catch(IOException expected){}
     try{PeraOsPackage.read(dir.resolve("big.peraos"));throw new AssertionError("accepted oversized file");}catch(IOException expected){}
     check(PeraOsPackage.sameContents(PeraOsPackage.read(dir.resolve("release.peraos")),a),"folder import");
   }finally{try(var paths=Files.walk(temp)){for(Path p:paths.sorted(Comparator.reverseOrder()).toList())Files.delete(p);}}
 }
 public static void main(String[] args)throws Exception{mainFile(Path.of(args[0]));System.out.println(".peraos sample import, validation, re-encoding, world persistence, duplicate-content detection, executable field rejection, folder and size bounds passed.");}
}
