package com.perafone.calls;
import com.perafone.api.PeraGame;
import java.io.*;
import java.net.*;
import java.nio.file.*;
import java.util.*;
import java.util.concurrent.*;
public class PeraRuntimeTest {
    static void check(boolean b,String s){if(!b)throw new AssertionError(s);}
    static class Canvas implements PeraGame.Canvas {
        int shapes,meshes,text;
        public int width(){return 400;} public int height(){return 200;}
        public void rect(int x,int y,int w,int h,int c){shapes++;}
        public void text(String s,int x,int y,int c){text++;}
        public void triangle(float a,float b,float c,float d,float e,float f,int col){shapes++;}
        public void mesh(float[] v,int[] i,int[] c,float f){check(i.length/3==c.length,"mesh faces");meshes++;}
    }
    public static void main(String[] args)throws Exception {
        Path root=LocalJavaApps.root(Files.createTempDirectory("runtime-test-"));
        try(ServerSocket socket=new ServerSocket(0,1,InetAddress.getLoopbackAddress())){
            var accepted=CompletableFuture.supplyAsync(()->{try(var s=socket.accept()){return s.getInputStream().read();}catch(Exception e){throw new CompletionException(e);}});
            String code="""
                package pera.user;
                import com.perafone.api.PeraGame;
                import java.nio.file.*;
                import java.net.*;
                public class Game implements PeraGame {
                    int value;
                    public void open(Path p)throws Exception{
                        Files.writeString(p.resolve("test.txt"),"started");
                        try(Socket s=new Socket("127.0.0.1",PORT)){s.getOutputStream().write(42);}
                    }
                    public void tick(){value++;}
                    public void draw(Canvas c){c.rect(value,0,10,10,0xffffffff);c.text("ok",0,0,0xffffffff);}
                    public boolean keyDown(int k,int m){value+=10;return true;}
                }
                """.replace("PORT",Integer.toString(socket.getLocalPort()));
            var result=PeraJavaCompiler.compile(root,"Runtime Test",code);check(result.jar()!=null,result.message());
            check(PeraJavaCompiler.loadSource(root,"Runtime Test").equals(code),"source persistence");
            var item=LocalJavaApps.inspect(result.jar());check(item.name().equals("Runtime Test"),"manifest title");
            check(LocalJavaApps.list(root).size()==1,"local app listing");
            try(var running=LocalJavaApps.open(root,item)){
                check(accepted.get(3,TimeUnit.SECONDS)==42,"real network I/O");
                check(Files.readString(root.resolve("data").resolve(item.hash()).resolve("test.txt")).equals("started"),"real file I/O");
                var game=((PeraGameAdapter)running.app()).game;var canvas=new Canvas();game.tick();game.keyDown(262,0);game.draw(canvas);check(canvas.shapes==1&&canvas.text==1,"render callbacks");
            }
            var second=PeraJavaCompiler.compile(root,"Runtime Test",code);check(second.jar()!=null&&!result.jar().equals(second.jar()),"versioned builds");
            var bad=PeraJavaCompiler.compile(root,"Broken","package pera.user; public class Game {broken}");check(bad.jar()==null&&bad.message().contains("Line"),"compiler diagnostics");
            var prism=PeraJavaCompiler.compile(root,"Prism Runner",PeraJavaCompiler.THREE_D);check(prism.jar()!=null,prism.message());
            try(var running=LocalJavaApps.open(root,LocalJavaApps.inspect(prism.jar()))){var game=((PeraGameAdapter)running.app()).game;var canvas=new Canvas();game.tick();game.keyDown(262,0);game.draw(canvas);check(canvas.meshes==2&&canvas.shapes>=3,"3D project geometry and HUD");}
            Files.write(result.jar(),new byte[]{0},StandardOpenOption.APPEND);
            try{LocalJavaApps.open(root,item);throw new AssertionError("Changed app allowed");}catch(IOException expected){}
            System.out.println("In-game SDK: JDK compiler, diagnostics, versioned builds, source persistence, manifest, approval fingerprint, local JAR load, real file/socket I/O, input/render callbacks and 3D game passed.");
        }finally{try(var files=Files.walk(root.getParent())){for(var f:files.sorted(Comparator.reverseOrder()).toList())Files.deleteIfExists(f);}}
    }
}
