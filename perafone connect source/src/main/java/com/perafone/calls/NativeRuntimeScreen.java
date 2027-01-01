package com.perafone.calls;
import com.perafone.api.PeraJavaApp;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.*;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.Util;
import java.nio.file.Path;
import java.util.*;
import java.util.concurrent.CompletableFuture;

/** In-game app host, Java IDE and local approval screen. No OS process launcher. */
final class NativeRuntimeScreen extends Screen {
    private enum Mode{HOME,STUDIO,CONFIRM,RUN,DIAGNOSTICS}
    private Mode mode=Mode.HOME;
    private String diagnostics="",status="",code=PeraJavaCompiler.TEMPLATE,name="My Game";
    private Path root;private List<LocalJavaApps.App> apps=List.of();private int page;
    private LocalJavaApps.App pending;private LocalJavaApps.Running running;private PeraJavaApp app;
    private MultiLineEditBox editor;private EditBox project;private int ax,ay,aw,ah;private boolean busy,closed;
    NativeRuntimeScreen(){super(Component.literal("Pera Runtime"));try{root=LocalJavaApps.root(Minecraft.getInstance().gameDirectory.toPath());refresh();}catch(Exception e){status=e.getMessage();}}
    private void btn(String text,int x,int y,int w,Runnable f){var b=Button.builder(Component.literal(text),b0->f.run()).bounds(x,y,Math.max(1,w),20).build();addRenderableWidget(b);}
    private void rebuild(){clearWidgets();init();}
    private void capture(){if(editor!=null)code=editor.getValue();if(project!=null)name=project.getValue();}
    private void home(){capture();stop();mode=Mode.HOME;pending=null;rebuild();}
    private void refresh(){if(root==null||busy)return;busy=true;status="Reading local apps...";CompletableFuture.supplyAsync(()->{try{return LocalJavaApps.list(root);}catch(Exception e){throw new java.util.concurrent.CompletionException(e);}}).whenComplete((list,e)->Minecraft.getInstance().execute(()->{if(closed)return;busy=false;if(e!=null){status="Cannot read app folder";}else{apps=list;status=apps.size()+" local app(s)";}rebuild();}));}
    @Override protected void init(){
        editor=null;project=null;int left=10,right=width-10,w=right-left;ax=8;ay=30;aw=width-16;ah=height-58;
        btn("Close",right-60,5,60,this::onClose);
        if(mode==Mode.RUN){btn("Stop app",left,5,80,this::home);return;}
        if(mode==Mode.HOME){
            int third=(w-8)/3;
            btn("Java Studio",left,29,third,()->{mode=Mode.STUDIO;status="";rebuild();});
            btn("Refresh",left+third+4,29,third,this::refresh);
            btn("Open app folder",left+2*(third+4),29,third,()->{if(root!=null)Util.getPlatform().openPath(root);});
            btn("Remote game session",left,52,w,()->Minecraft.getInstance().setScreen(new RemoteGameScreen()));
            int visible=Math.max(1,(height-136)/24);
            page=Math.min(page,Math.max(0,(apps.size()-1)/visible));
            for(int i=0;i<visible&&page*visible+i<apps.size();i++){
                LocalJavaApps.App a=apps.get(page*visible+i);btn(font.plainSubstrByWidth(a.name()+" / Java",w-12),left,77+i*24,w,()->{pending=a;mode=Mode.CONFIRM;status="";rebuild();});
            }
            btn("Previous",left,height-27,70,()->{page=Math.max(0,page-1);rebuild();});
            btn("3D project",left+74,height-27,90,()->{code=PeraJavaCompiler.THREE_D;name="Prism Runner";mode=Mode.STUDIO;status="";rebuild();});
            btn("Next",right-70,height-27,70,()->{page++;rebuild();});
        }else if(mode==Mode.STUDIO){
            project=new EditBox(font,left,29,w,20,Component.literal("Project name"));project.setMaxLength(40);project.setValue(name);project.setResponder(v->name=v);addRenderableWidget(project);
            editor=new MultiLineEditBox(font,left,55,w,Math.max(28,height-117),Component.literal("Java source"),Component.literal("Game.java"));editor.setCharacterLimit(200000);editor.setValue(code);editor.setValueListener(v->code=v);addRenderableWidget(editor);
            btn("Back",left,height-27,65,this::home);
            btn(busy?"Building...":"Build local JAR",left+69,height-27,Math.max(70,w-143),this::build);
            btn("Load source",right-70,height-27,70,()->{if(!busy)try{capture();code=PeraJavaCompiler.loadSource(root,name);editor.setValue(code);status="Loaded project";}catch(Exception e){status=e.getMessage();}});
        }else if(mode==Mode.DIAGNOSTICS){
            var log=new MultiLineEditBox(font,left,29,w,Math.max(30,height-66),Component.literal("Compiler diagnostics"),Component.literal("Build log"));log.setValue(diagnostics);addRenderableWidget(log);
            btn("Back to Studio",left,height-27,w,()->{mode=Mode.STUDIO;status="";rebuild();});
        }else if(mode==Mode.CONFIRM){
            btn("Cancel",left,height-27,w/2-2,this::home);
            btn("Run trusted app",left+w/2+2,height-27,w/2-2,this::launch);
        }
    }
    private void build(){
        if(busy||root==null)return;capture();busy=true;status="Compiling Java source (JDK 21+ required)...";String n=name,s=code;
        CompletableFuture.supplyAsync(()->{try{return PeraJavaCompiler.compile(root,n,s);}catch(Exception e){throw new java.util.concurrent.CompletionException(e);}}).whenComplete((r,e)->Minecraft.getInstance().execute(()->{
            if(closed)return;busy=false;status=e==null?r.message():(e.getCause()==null?e.toString():e.getCause().getMessage());
            if(e==null&&r.jar()!=null)try{pending=LocalJavaApps.inspect(r.jar());mode=Mode.CONFIRM;apps=LocalJavaApps.list(root);}catch(Exception ex){status=ex.getMessage();}
            else{diagnostics=Objects.toString(status,"Build failed");status="Build failed. Review the diagnostics.";mode=Mode.DIAGNOSTICS;}
            rebuild();
        }));rebuild();
    }
    private void launch(){if(pending==null||root==null)return;try{running=LocalJavaApps.open(root,pending);app=running.app();mode=Mode.RUN;status="";rebuild();}catch(Exception e){status=e.getMessage();}}
    private void stop(){PeraJavaApp old=app;app=null;try{if(running!=null)running.close();else if(old!=null)old.close();}catch(Throwable ignored){}finally{running=null;}}
    private void fault(Throwable e){if(e instanceof VirtualMachineError error)throw error;stop();mode=Mode.HOME;status="App stopped: "+e.getClass().getSimpleName()+" "+Objects.toString(e.getMessage(),"");rebuild();}
    @Override public void tick(){if(app!=null)try{app.tick();}catch(Throwable e){fault(e);}}
    @Override public void render(GuiGraphics g,int mx,int my,float pt){
        g.fill(0,0,width,height,0xff101d2b);
        g.drawString(font,"PERA / Java Runtime",mode==Mode.RUN?102:10,11,0xffa6e5d6);
        if(mode==Mode.RUN&&app!=null){
            g.fill(ax,ay,ax+aw,ay+ah,0xff0a121b);
            g.enableScissor(ax,ay,ax+aw,ay+ah);g.pose().pushPose();g.pose().translate(ax,ay,0);
            Throwable problem=null;try{app.render(g,aw,ah,mx-ax,my-ay,pt);g.flush();}catch(Throwable e){problem=e;}finally{g.pose().popPose();g.disableScissor();}
            if(problem!=null)fault(problem);
        }else if(mode==Mode.CONFIRM&&pending!=null){
            g.drawString(font,font.plainSubstrByWidth(pending.name(),width-20),10,35,0xffffffff);
            drawWrap(g,"This Java app runs INSIDE your Minecraft client JVM. It may access files, network, graphics and any permissions your game has. Only run code you wrote or trust.",10,52,width-20,0xffffcc8c,5);
            drawWrap(g,"SHA-256: "+pending.hash(),10,108,width-20,0xffb2c8d8,3);
        }
        super.render(g,mx,my,pt);
        if(status!=null&&!status.isBlank())drawWrap(g,status,10,height-46,width-20,0xffffd39a,2);
    }
    private void drawWrap(GuiGraphics g,String s,int x,int y,int w,int color,int max){var list=font.split(Component.literal(s),Math.max(10,w));for(int i=0;i<Math.min(max,list.size());i++)g.drawString(font,list.get(i),x,y+i*10,color);}
    private boolean inside(double x,double y){return x>=ax&&y>=ay&&x<ax+aw&&y<ay+ah;}
    @Override public boolean mouseClicked(double x,double y,int b){if(super.mouseClicked(x,y,b))return true;if(app!=null&&inside(x,y))try{return app.mouseClicked(x-ax,y-ay,b);}catch(Throwable e){fault(e);return true;}return false;}
    @Override public boolean mouseReleased(double x,double y,int b){if(app!=null)try{if(app.mouseReleased(x-ax,y-ay,b))return true;}catch(Throwable e){fault(e);return true;}return super.mouseReleased(x,y,b);}
    @Override public boolean mouseDragged(double x,double y,int b,double a,double c){if(app!=null&&inside(x,y))try{return app.mouseDragged(x-ax,y-ay,b,a,c);}catch(Throwable e){fault(e);return true;}return super.mouseDragged(x,y,b,a,c);}
    @Override public boolean mouseScrolled(double x,double y,double a,double b){if(app!=null&&inside(x,y))try{return app.mouseScrolled(x-ax,y-ay,a,b);}catch(Throwable e){fault(e);return true;}return super.mouseScrolled(x,y,a,b);}
    @Override public boolean keyPressed(int k,int s,int m){if(k==256)return super.keyPressed(k,s,m);if(app!=null)try{if(app.keyPressed(k,s,m))return true;}catch(Throwable e){fault(e);return true;}return super.keyPressed(k,s,m);}
    @Override public boolean keyReleased(int k,int s,int m){if(app!=null)try{if(app.keyReleased(k,s,m))return true;}catch(Throwable e){fault(e);return true;}return super.keyReleased(k,s,m);}
    @Override public boolean charTyped(char c,int m){if(app!=null)try{if(app.charTyped(c,m))return true;}catch(Throwable e){fault(e);return true;}return super.charTyped(c,m);}
    @Override public boolean isPauseScreen(){return false;}
    @Override public void removed(){closed=true;stop();super.removed();}
}
