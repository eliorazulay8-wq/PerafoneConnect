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
