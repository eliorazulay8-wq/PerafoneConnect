package com.perafone.calls;

import com.perafone.api.PeraJavaApp;
import com.perafone.api.PeraGame;
import java.io.*;
import java.net.*;
import java.nio.file.*;
import java.security.*;
import java.util.*;
import java.util.jar.*;

/** No packets or PeraScript entry points. Only an explicit local UI confirmation calls open. */
final class LocalJavaApps {
    static final long MAX_BYTES=128L*1024*1024;
    record App(Path path,String name,String main,String hash){}
    record Running(URLClassLoader loader,PeraJavaApp app,Path snapshot,Path temp) implements AutoCloseable {
        @Override public void close() throws Exception {
            try{app.close();}finally{try{loader.close();}finally{Files.deleteIfExists(snapshot);Files.deleteIfExists(temp);}}
        }
    }
    static Path root(Path game) throws IOException {
        Path p=game.resolve("perafone_java_apps").toAbsolutePath().normalize();Files.createDirectories(p);
        if(Files.isSymbolicLink(p)||!Files.isDirectory(p,LinkOption.NOFOLLOW_LINKS))throw new IOException("Invalid app folder");
        return p;
    }
    static List<App> list(Path root) throws IOException {
        ArrayList<App> result=new ArrayList<>();
        try(var files=Files.list(root)){
            for(Path p:files.filter(f->f.getFileName().toString().toLowerCase(Locale.ROOT).endsWith(".jar")).sorted().limit(50).toList()){
                try{result.add(inspect(p));}catch(Exception ignored){}
            }
        }
        return List.copyOf(result);
    }
    static App inspect(Path p)throws Exception{
        if(!Files.isRegularFile(p,LinkOption.NOFOLLOW_LINKS)||Files.size(p)>MAX_BYTES)throw new IOException("Invalid or oversized app JAR");
        try(JarFile jar=new JarFile(p.toFile(),false)){
            Manifest manifest=jar.getManifest();if(manifest==null)throw new IOException("No manifest");
            Attributes a=manifest.getMainAttributes();
            String main=a.getValue("Pera-App-Class"),name=a.getValue("Pera-App-Name");
            if(main==null||!main.matches("[A-Za-z_$][A-Za-z0-9_$]*(\\.[A-Za-z_$][A-Za-z0-9_$]*)+")||main.length()>180)throw new IOException("Missing Pera-App-Class");
            if(a.getValue(Attributes.Name.CLASS_PATH)!=null)throw new IOException("External Class-Path not allowed: package dependencies into the JAR");
            if(jar.getJarEntry(main.replace('.','/')+".class")==null)throw new IOException("Entry class missing");
            if(name==null||name.isBlank())name=p.getFileName().toString();
            name=name.replaceAll("[\\p{Cntrl}§]","").strip();if(name.isEmpty())name="Java app";if(name.length()>60)name=name.substring(0,60);
            return new App(p.toAbsolutePath().normalize(),name,main,sha(p));
        }
    }
    private static String sha(Path p)throws Exception{
        MessageDigest d=MessageDigest.getInstance("SHA-256");long total=0;byte[] b=new byte[65536];
        try(InputStream in=Files.newInputStream(p,LinkOption.NOFOLLOW_LINKS)){for(int n;(n=in.read(b))!=-1;){total+=n;if(total>MAX_BYTES)throw new IOException("App too large");d.update(b,0,n);}}
        return HexFormat.of().formatHex(d.digest());
    }
    static Running open(Path root,App confirmed)throws Exception{
        Path p=confirmed.path();if(!p.getParent().equals(root)||Files.isSymbolicLink(p))throw new IOException("App is not in the local app folder");
        if(!inspect(p).equals(confirmed))throw new IOException("App changed. Refresh and approve it again.");
        Path temp=Files.createTempDirectory("pera-java-");Path snapshot=temp.resolve("app.jar");URLClassLoader loader=null;PeraJavaApp app=null;
        try{
            Files.copy(p,snapshot,LinkOption.NOFOLLOW_LINKS);
            if(!sha(snapshot).equals(confirmed.hash()))throw new IOException("App changed during launch");
            loader=new URLClassLoader(new URL[]{snapshot.toUri().toURL()},PeraJavaApp.class.getClassLoader());
            Class<?> cls=Class.forName(confirmed.main(),false,loader);
            if(cls.getClassLoader()!=loader||(!PeraJavaApp.class.isAssignableFrom(cls)&&!PeraGame.class.isAssignableFrom(cls)))throw new IOException("App must implement PeraGame or PeraJavaApp");
            Object instance=cls.getConstructor().newInstance();
            app=instance instanceof PeraJavaApp direct?direct:new PeraGameAdapter((PeraGame)instance);
            Path data=root.resolve("data").resolve(confirmed.hash());Files.createDirectories(data);
            app.open(data);
            return new Running(loader,app,snapshot,temp);
        }catch(Throwable e){
            if(app!=null)try{app.close();}catch(Throwable ignored){}
            if(loader!=null)try{loader.close();}catch(IOException ignored){}
            Files.deleteIfExists(snapshot);Files.deleteIfExists(temp);
            if(e instanceof Exception ex)throw ex;
            if(e instanceof VirtualMachineError err)throw err;
            throw new IOException("Java app failed: "+e.getClass().getSimpleName());
        }
    }
    private LocalJavaApps(){}
}
