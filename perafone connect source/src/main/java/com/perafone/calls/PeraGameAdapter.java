package com.perafone.calls;
import com.perafone.api.*;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.*;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.GameRenderer;
import org.lwjgl.opengl.GL11;
import java.nio.file.Path;
import java.util.*;

final class PeraGameAdapter implements PeraJavaApp {
    final PeraGame game;
    PeraGameAdapter(PeraGame game){this.game=game;}
    public void open(Path p)throws Exception{game.open(p);}
    public void close()throws Exception{game.close();}
    public void tick(){game.tick();}
    public void render(GuiGraphics g,int w,int h,int mx,int my,float p){game.draw(new Surface(g,w,h));}
    public boolean mouseClicked(double x,double y,int b){return game.mouseDown(x,y,b);}
    public boolean mouseReleased(double x,double y,int b){return game.mouseUp(x,y,b);}
    public boolean mouseDragged(double x,double y,int b,double dx,double dy){return game.mouseDrag(x,y,b,dx,dy);}
    public boolean keyPressed(int k,int s,int m){return game.keyDown(k,m);}
    public boolean keyReleased(int k,int s,int m){return game.keyUp(k,m);}
    public boolean charTyped(char c,int m){return game.character(c);}
    public boolean mouseScrolled(double x,double y,double a,double b){return game.scroll(b);}
    static final class Surface implements PeraGame.Canvas {
        final GuiGraphics g; final int w,h;
        Surface(GuiGraphics g,int w,int h){this.g=g;this.w=w;this.h=h;}
        public int width(){return w;}
        public int height(){return h;}
        public void rect(int x,int y,int a,int b,int c){if(a>0&&b>0)g.fill(x,y,x+a,y+b,c);}
        public void text(String s,int x,int y,int c){g.drawString(Minecraft.getInstance().font,s,x,y,c,false);}
        private void renderTriangles(java.util.function.Consumer<BufferBuilder> fill){
            g.flush();
            boolean culled=GL11.glIsEnabled(GL11.GL_CULL_FACE),depth=GL11.glIsEnabled(GL11.GL_DEPTH_TEST);
            var shader=RenderSystem.getShader();float[] tint=RenderSystem.getShaderColor().clone();
            try{RenderSystem.disableCull();RenderSystem.disableDepthTest();RenderSystem.setShaderColor(1,1,1,1);RenderSystem.setShader(GameRenderer::getPositionColorShader);
                BufferBuilder buffer=Tesselator.getInstance().begin(VertexFormat.Mode.TRIANGLES,DefaultVertexFormat.POSITION_COLOR);fill.accept(buffer);BufferUploader.drawWithShader(buffer.buildOrThrow());
            }finally{if(culled)RenderSystem.enableCull();else RenderSystem.disableCull();if(depth)RenderSystem.enableDepthTest();else RenderSystem.disableDepthTest();RenderSystem.setShaderColor(tint[0],tint[1],tint[2],tint[3]);RenderSystem.setShader(()->shader);}
        }
        private void vertex(BufferBuilder b,float x,float y,int color){b.addVertex(g.pose().last().pose(),x,y,0).setColor(color);}
        public void triangle(float a,float b,float c,float d,float e,float f,int col){renderTriangles(buf->{vertex(buf,a,b,col);vertex(buf,c,d,col);vertex(buf,e,f,col);});}
        public void mesh(float[] v,int[] ix,int[] colors,float focal){
            if(v.length%3!=0||ix.length%3!=0||colors.length!=ix.length/3||ix.length>300000||!Float.isFinite(focal)||focal<=0)throw new IllegalArgumentException("Invalid mesh");
            for(float f:v)if(!Float.isFinite(f))throw new IllegalArgumentException("Non-finite vertex");
            ArrayList<Integer> visible=new ArrayList<>();
            for(int i=0;i<ix.length;i+=3){boolean ok=true;for(int n=0;n<3;n++){int a=ix[i+n];if(a<0||a>=v.length/3)throw new IllegalArgumentException("Invalid index");if(v[a*3+2]<=.05f)ok=false;}if(ok)visible.add(i);}
            if(visible.isEmpty())return;
            visible.sort((a,b)->Float.compare(depth(v,ix,b),depth(v,ix,a)));
            renderTriangles(buf->{for(int i:visible)for(int n=0;n<3;n++){int k=ix[i+n]*3;vertex(buf,w*.5f+v[k]*focal/v[k+2],h*.5f-v[k+1]*focal/v[k+2],colors[i/3]);}});
        }
        private static float depth(float[] v,int[] ix,int i){return v[ix[i]*3+2]+v[ix[i+1]*3+2]+v[ix[i+2]*3+2];}
    }
}
