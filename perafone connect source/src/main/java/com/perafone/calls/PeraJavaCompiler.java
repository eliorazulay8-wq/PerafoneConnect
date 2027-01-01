package com.perafone.calls;
import com.perafone.api.PeraGame;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.util.*;
import java.util.jar.*;
import javax.tools.*;

/** Compiles explicitly entered local code, never PeraStore downloads. Annotation processors disabled. */
final class PeraJavaCompiler {
    static final String TEMPLATE="""
package pera.user;
import com.perafone.api.PeraGame;
public class Game implements PeraGame {
    int x=50, y=50;
    public void draw(Canvas c) {
        c.rect(0,0,c.width(),c.height(),0xff182a43);
        c.rect(x,y,24,24,0xff69d5ab);
        c.text("Use arrow keys",8,8,0xffffffff);
    }
    public boolean keyDown(int key,int modifiers) {
        if(key==263) x-=5;
        if(key==262) x+=5;
        if(key==265) y-=5;
        if(key==264) y+=5;
        return true;
    }
}
""";
    static final String THREE_D="""
package pera.user;
import com.perafone.api.PeraGame;
import java.util.Random;
import java.nio.file.*;
/** Save as Game.java when building this project. Original 3D obstacle game. */
public class Game implements PeraGame {
    private final Random random=new Random();
    private float x, obstacleX, obstacleZ=18;
    private boolean left,right,lost;
    private int score,best,viewWidth=300;
    private Path data;
    private static final int[] F={0,1,2,0,2,3,4,6,5,4,7,6,0,4,5,0,5,1,2,6,7,2,7,3,0,3,7,0,7,4,1,5,6,1,6,2};
    private void reset(){x=0;score=0;lost=false;obstacleZ=18;obstacleX=random.nextInt(5)-2;}
    public void open(Path dir){data=dir;try{best=Integer.parseInt(Files.readString(dir.resolve("best.txt")).strip());}catch(Exception ignored){}reset();}
    public void close(){try{Files.writeString(data.resolve("best.txt"),Integer.toString(best));}catch(Exception ignored){}}
    public void tick(){
        if(lost)return;
        if(left)x-=.14f;if(right)x+=.14f;x=Math.max(-2.5f,Math.min(2.5f,x));
        obstacleZ-=.13f+Math.min(.22f,score*.004f);
        if(obstacleZ<2.4f&&obstacleZ>1.3f&&Math.abs(x-obstacleX)<.85f){lost=true;return;}
        if(obstacleZ<=1.2f){score++;best=Math.max(best,score);obstacleZ=18;obstacleX=random.nextInt(5)-2;}
    }
    private void box(Canvas c,float px,float py,float pz,float sx,float sy,float sz,int color,float focal){
        float[] v={px-sx,py-sy,pz-sz,px+sx,py-sy,pz-sz,px+sx,py+sy,pz-sz,px-sx,py+sy,pz-sz,
                   px-sx,py-sy,pz+sz,px+sx,py-sy,pz+sz,px+sx,py+sy,pz+sz,px-sx,py+sy,pz+sz};
        int[] colors=new int[12];java.util.Arrays.fill(colors,color);colors[2]=colors[3]=0xffba7954;colors[4]=colors[5]=0xfff0ca7b;
        c.mesh(v,F,colors,focal);
    }
    public void draw(Canvas c){
        int w=c.width(),h=c.height();viewWidth=w;float focal=Math.min(w,h)*.8f;
        c.rect(0,0,w,h,0xff14243b);
        c.triangle(w/2f,h*.48f,w*.12f,h,w*.88f,h,0xff304b64);
        c.triangle(w/2f,h*.48f,w*.49f,h,w*.51f,h,0xff92c8d0);
        box(c,obstacleX,-.55f,obstacleZ,.40f,.55f,.40f,0xffd68d59,focal);
        box(c,x,-.60f,2,.35f,.20f,.25f,0xff65d2c5,focal);
        c.text("PRISM RUNNER  Score "+score+"  Best "+best,8,8,0xffffffff);
        c.text(lost?"GAME OVER - Space or tap to restart":"Left / right or tap either side",8,h-13,0xffffffff);
    }
    public boolean keyDown(int key,int mods){if(key==263||key==65)left=true;if(key==262||key==68)right=true;if(key==32&&lost)reset();return true;}
    public boolean keyUp(int key,int mods){if(key==263||key==65)left=false;if(key==262||key==68)right=false;return true;}
    public boolean mouseDown(double px,double py,int button){if(lost){reset();return true;}x=Math.max(-2.5f,Math.min(2.5f,(float)(px/viewWidth*6-3)));return true;}
}
""";
    record Result(Path jar,String message){}
    static Result compile(Path root,String name,String code)throws Exception{
        if(!name.matches("[A-Za-z0-9][A-Za-z0-9 _-]{0,39}"))throw new IOException("Use a 1-40 character project name");
        if(code.isBlank()||code.length()>200000)throw new IOException("Source limit: 200,000 characters");
        JavaCompiler compiler=ToolProvider.getSystemJavaCompiler();
        if(compiler==null)throw new IOException("A full JDK 21+ is required. Configure Minecraft to use its Java executable.");
        Path work=Files.createTempDirectory("pera-javac-");
        try {
            Path sdk=work.resolve("sdk"),classes=work.resolve("classes"),source=work.resolve("Game.java");Files.createDirectories(classes);
            for(String type:new String[]{"PeraGame.class","PeraGame$Canvas.class"}){
                String path="com/perafone/api/"+type;Path dest=sdk.resolve(path);Files.createDirectories(dest.getParent());
                try(InputStream in=PeraGame.class.getResourceAsStream("/"+path)){if(in==null)throw new IOException("Missing SDK class "+type);Files.copy(in,dest);}
            }
            Files.writeString(source,code,StandardCharsets.UTF_8);
            DiagnosticCollector<JavaFileObject> diagnostics=new DiagnosticCollector<>();
            boolean ok;
            try(StandardJavaFileManager manager=compiler.getStandardFileManager(diagnostics,Locale.ROOT,StandardCharsets.UTF_8)){
                ok=compiler.getTask(null,manager,diagnostics,List.of("-proc:none","-source","21","-target","21","-classpath",sdk.toString(),"-d",classes.toString()),null,manager.getJavaFileObjects(source.toFile())).call();
            }
            if(!ok){StringBuilder msg=new StringBuilder();for(var d:diagnostics.getDiagnostics()){if(d.getKind()==Diagnostic.Kind.ERROR){msg.append("Line ").append(d.getLineNumber()).append(": ").append(d.getMessage(Locale.ROOT)).append('\n');if(msg.length()>3000)break;}}return new Result(null,msg.toString());}
            if(!Files.isRegularFile(classes.resolve("pera/user/Game.class")))return new Result(null,"Main class must be pera.user.Game");
            Manifest mf=new Manifest();mf.getMainAttributes().put(Attributes.Name.MANIFEST_VERSION,"1.0");mf.getMainAttributes().putValue("Pera-App-Class","pera.user.Game");mf.getMainAttributes().putValue("Pera-App-Name",name);
            Path projects=root.resolve("projects");Files.createDirectories(projects);if(Files.isSymbolicLink(projects))throw new IOException("Invalid projects folder");
            Path output=root.resolve(name+".jar");for(int version=2;Files.exists(output,LinkOption.NOFOLLOW_LINKS)||Files.exists(projects.resolve(output.getFileName().toString().replace(".jar",".java")),LinkOption.NOFOLLOW_LINKS);version++){if(version>999)throw new IOException("Too many versions");output=root.resolve(name+"-"+version+".jar");}
            Path tempJar=work.resolve("output.jar");
            try(JarOutputStream jar=new JarOutputStream(Files.newOutputStream(tempJar),mf);var paths=Files.walk(classes)){
                for(Path p:paths.filter(Files::isRegularFile).toList()){jar.putNextEntry(new JarEntry(classes.relativize(p).toString().replace('\\','/')));Files.copy(p,jar);jar.closeEntry();}
            }
            Files.copy(tempJar,output);
            Path saved=projects.resolve(output.getFileName().toString().replace(".jar",".java"));Files.writeString(saved,code,StandardCharsets.UTF_8,StandardOpenOption.CREATE_NEW);
            return new Result(output,"Built "+output.getFileName()+" and saved its Java source.");
        }finally{try(var paths=Files.walk(work)){for(Path p:paths.sorted(Comparator.reverseOrder()).toList())Files.deleteIfExists(p);}}
    }
    static String loadSource(Path root,String name)throws IOException{if(!name.matches("[A-Za-z0-9][A-Za-z0-9 _-]{0,49}"))throw new IOException("Invalid project name");Path projects=root.resolve("projects");if(Files.isSymbolicLink(projects))throw new IOException("Invalid projects folder");Path path=projects.resolve(name+".java");if(!Files.isRegularFile(path,LinkOption.NOFOLLOW_LINKS)||Files.size(path)>800000)throw new IOException("Source not found. Enter its project name.");return Files.readString(path,StandardCharsets.UTF_8);}
    private PeraJavaCompiler(){}
}
