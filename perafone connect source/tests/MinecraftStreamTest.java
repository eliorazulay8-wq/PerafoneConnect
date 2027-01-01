package com.perafone.calls;
import java.nio.file.*;
import java.util.concurrent.atomic.AtomicInteger;
public class MinecraftStreamTest {
    static void check(boolean b,String s){if(!b)throw new AssertionError(s);}
    static void mainPreferences()throws Exception{
        Path dir=Files.createTempDirectory("pera-mc-prefs");
        try{
            check(MinecraftStreamSettings.load(dir).equals(MinecraftStreamSettings.DEFAULT),"default prefs");
            var p=new MinecraftStreamSettings(5908,144,true,false);p.save(dir);
            check(MinecraftStreamSettings.load(dir).equals(p),"preferences round trip");
            String saved=Files.readString(MinecraftStreamSettings.path(dir));check(!saved.contains("password")&&!saved.contains("secret"),"no credential properties");
            Files.writeString(MinecraftStreamSettings.path(dir),"port=-1\nfps=10000");check(MinecraftStreamSettings.load(dir).equals(MinecraftStreamSettings.DEFAULT),"bad configuration fallback");
        }finally{Files.deleteIfExists(MinecraftStreamSettings.path(dir));Files.deleteIfExists(dir.resolve("config"));Files.deleteIfExists(dir);}
    }
    public static void main(String[] args)throws Exception{
        mainPreferences();AtomicInteger calls=new AtomicInteger();var display=new RemoteGameBridgeTest.FakeDisplay();
        try(var host=new PeraLinkHost.Host(0,display,"Test1234".toCharArray(),true,true,()->{calls.incrementAndGet();},s->{})){
            try(var denied=new RemoteFramebuffer(host.port(),"Wrong123".toCharArray())){
                RemoteGameBridgeTest.waitFor(()->denied.finished(),"bad password closed");denied.openMinecraftLauncher();check(calls.get()==0,"no unauthenticated launch");
            }
            try(var c=new RemoteFramebuffer(host.port(),"Test1234".toCharArray(),120,true)){
                RemoteGameBridgeTest.waitFor(c::supportsLauncher,"launcher capability");c.openMinecraftLauncher();c.openMinecraftLauncher();
                RemoteGameBridgeTest.waitFor(()->calls.get()==1,"launch request");Thread.sleep(250);check(calls.get()==1,"one request per session");
                RemoteGameBridgeTest.waitFor(()->c.latest()!=null,"video still available");check(c.latest().jpeg()!=null&&c.supportsRelative(),"JPEG and relative coexist");
            }
        }
        try(var host=new PeraLinkHost.Host(0,display,"Test1234".toCharArray(),false,true,()->{calls.incrementAndGet();},s->{});var c=new RemoteFramebuffer(host.port(),"Test1234".toCharArray(),120,true)){
            RemoteGameBridgeTest.waitFor(()->c.latest()!=null,"view-only stream");check(!c.supportsLauncher(),"no launch for view-only");c.openMinecraftLauncher();Thread.sleep(150);check(calls.get()==1,"view-only cannot launch");
        }
        System.out.println("Minecraft stream settings, no secret persistence, authorized launcher extension, one-shot request, bad-password rejection, view-only rejection, JPEG and relative capability passed (mock launcher callback only).");
    }
}
