package com.perafone.calls;
import com.google.gson.*;
import java.util.*;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.*;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
final class LaptopStudioScreen extends Screen {
    private int x,y,w,h,mode,page,pages=1,template,filePage,returnMode;private boolean mine,confirmDelete;
    private long revision=-1;private String draft=PeraAdvanced.EXAMPLE,idea="",status="",fileName="my_app";
    private JsonArray apps=new JsonArray();private JsonObject selected;private MultiLineEditBox edit;private EditBox nameField;
    private float previewScale=1;private MiniRuntime runtime;private List<String> files=List.of();private int previewX,previewY,previewW,previewH;
    LaptopStudioScreen(){super(Component.literal("Pera Laptop"));StoreClient.open();revision=StoreClient.revision;list(false,0);}
    private void list(boolean m,int p){mine=m;page=p;mode=0;send("list:"+(m?"mine":"public")+":"+p);}
    private void send(String s){status="";StoreClient.send(s);}
    private void capture(){if(edit!=null){if(mode==2)draft=edit.getValue();if(mode==3)idea=edit.getValue();}}
    private void go(int m){capture();mode=m;status="";rebuild();}
    private void rebuild(){clearWidgets();init();}
    private void btn(String label,int xx,int yy,int ww,Runnable r){addRenderableWidget(Button.builder(Component.literal(label),b->r.run()).bounds(xx,yy,ww,20).build());}
    private String str(String k){return selected.get(k).getAsString();}
    private boolean flag(String k){return selected.get(k).getAsBoolean();}
    private void preview(String code,int back){try{runtime=new MiniRuntime(PeraScript.parse(code));returnMode=back;go(4);}catch(RuntimeException e){status=e.getMessage();}}
    private java.nio.file.Path root() throws java.io.IOException{return PeraFiles.root(Minecraft.getInstance().gameDirectory.toPath());}
    private void openFiles(){capture();try{files=PeraFiles.list(root());filePage=0;go(5);}catch(Exception e){status="Cannot read files";}}
    @Override protected void init(){
        x=10;y=10;w=width-20;h=height-20;edit=null;nameField=null;int left=x+5,top=y+29,nav=Math.max(58,Math.min(100,w/4)),rx=left+nav+7,rw=w-nav-17;
        btn("PeraStore",left,top,nav,()->{capture();list(false,0);rebuild();});
        btn("My apps",left,top+24,nav,()->{capture();list(true,0);rebuild();});
        btn("Studio",left,top+48,nav,()->go(2));
        btn("Files",left,top+72,nav,this::openFiles);
        btn("AI Build",left,top+96,nav,()->go(3));
        if(top+120+20<y+h-25)btn("Minecraft",left,top+120,nav,()->{capture();Minecraft.getInstance().setScreen(new RemoteGameScreen(true));});
        btn("Close",left,y+h-25,nav,this::onClose);
        btn("Java Runtime",x+w-98,y+4,93,()->{capture();Minecraft.getInstance().setScreen(new NativeRuntimeScreen());});
        if(mode==0){
            for(int i=0;i<apps.size();i++){JsonObject a=apps.get(i).getAsJsonObject();String id=a.get("id").getAsString();String label=a.get("title").getAsString()+" / "+a.get("author").getAsString();btn(font.plainSubstrByWidth(label,rw-10),rx,top+16+i*24,rw,()->send("info:"+id));}
            btn("<",rx,y+h-25,36,()->{if(page>0)list(mine,page-1);});btn("Refresh",rx+40,y+h-25,Math.max(40,rw-80),()->list(mine,page));btn(">",rx+rw-36,y+h-25,36,()->{if(page+1<pages)list(mine,page+1);});
        }else if(mode==1&&selected!=null){
            int yy=top+37;btn(flag("installed")||flag("own")?"Run app":"Install",rx,yy,rw,()->send((flag("installed")||flag("own")?"run:":"install:")+str("id")));yy+=24;
            btn("Edit a copy",rx,yy,rw,()->{draft=str("code");go(2);});yy+=24;
            if(flag("own")&&!flag("public")){btn("Publish to all PeraStores",rx,yy,rw,()->send("publish:"+str("id")));yy+=24;}
            if(flag("installed")){btn("Uninstall",rx,yy,rw,()->send("remove:"+str("id")));yy+=24;}
            if(flag("own"))btn(confirmDelete?"Confirm delete":"Delete creation",rx,yy,rw,()->{if(confirmDelete)send("delete:"+str("id"));else{confirmDelete=true;rebuild();}});
        }else if(mode==2||mode==3){
            boolean ai=mode==3;
            edit=new MultiLineEditBox(font,rx,top+17,rw,Math.max(25,h-111),Component.literal(ai?"Describe a game or app":"Write PeraScript"),Component.literal(ai?"AI prompt":"PeraScript editor"));
            edit.setCharacterLimit(ai?240:PeraScript.MAX_SOURCE);edit.setValue(ai?idea:draft);edit.setValueListener(v->{if(ai)idea=v;else draft=v;});addRenderableWidget(edit);
            int bw=(rw-8)/3,by=y+h-47;
            if(ai){btn("Generate",rx,by,rw,()->{capture();send("generate:"+idea);});}
            else{btn("Template",rx,by,bw,()->{draft=PeraScript.TEMPLATES[template++%PeraScript.TEMPLATES.length];edit.setValue(draft);});btn("Preview",rx+bw+4,by,bw,()->{capture();preview(draft,2);});btn("Save app",rx+2*(bw+4),by,bw,()->{capture();send("save:"+draft);});btn("Save .pera",rx,y+h-24,rw,()->go(6));}
        }else if(mode==4){
            previewScale=Math.min((h-40)/280f,rw/155f);previewH=(int)(280*previewScale);previewW=(int)(155*previewScale);previewX=rx+(rw-previewW)/2;previewY=top;
        }else if(mode==5){
            int count=Math.max(1,(h-100)/24);filePage=Math.min(filePage,Math.max(0,(files.size()-1)/count));
            for(int i=0;i<count&&filePage*count+i<files.size();i++){String f=files.get(filePage*count+i);btn(font.plainSubstrByWidth(f,rw-10),rx,top+16+i*24,rw,()->{try{draft=PeraFiles.read(root(),f);go(2);}catch(Exception e){status=e.getMessage();}});}
            btn("Previous",rx,y+h-25,rw/2-2,()->{filePage=Math.max(0,filePage-1);rebuild();});btn("Next",rx+rw/2+2,y+h-25,rw/2-2,()->{filePage++;rebuild();});
        }else if(mode==6){
            nameField=new EditBox(font,rx,top+20,rw,20,Component.literal("Filename"));nameField.setMaxLength(48);nameField.setValue(fileName);addRenderableWidget(nameField);
            btn("Save script file",rx,top+45,rw,()->{try{fileName=nameField.getValue();PeraFiles.save(root(),fileName,draft);openFiles();status="Saved .pera file";}catch(Exception e){status=e.getMessage()==null?"File save failed":e.getMessage();}});
        }
    }
    @Override public void tick(){
        if(revision!=StoreClient.revision){revision=StoreClient.revision;try{capture();switch(StoreClient.kind){
            case "list"->{JsonObject o=StoreClient.data.getAsJsonObject();apps=o.getAsJsonArray("apps");page=o.get("page").getAsInt();pages=o.get("pages").getAsInt();mine=o.get("mine").getAsBoolean();mode=0;}
            case "detail"->{selected=StoreClient.data.getAsJsonObject();mode=1;confirmDelete=false;}
            case "run"->{runtime=new MiniRuntime(PeraScript.parse(StoreClient.data.getAsJsonObject().get("code").getAsString()));returnMode=1;mode=4;}
            case "ai_code"->{draft=StoreClient.data.getAsString();mode=2;status="AI code ready. Preview, then save.";}
            default->{}
        }rebuild();}catch(RuntimeException e){status="Invalid store response";}}
        if(mode==0&&!mine&&StoreClient.catalogDirty&&!StoreClient.waiting){StoreClient.catalogDirty=false;list(false,page);}
    }
    @Override public void render(GuiGraphics g,int mx,int my,float pt){
        g.fill(0,0,width,height,0xff0d1721);g.fill(x,y,x+w,y+h,0xff172c3c);g.drawString(font,"PERA OS  /  Developer Laptop",x+7,y+9,0xff9ae6d7);
        int rx=x+12+Math.max(58,Math.min(100,w/4)),rw=w-Math.max(58,Math.min(100,w/4))-17;
        String heading=switch(mode){case 0->mine?"Installed & created ("+(page+1)+"/"+pages+")":"Community apps ("+(page+1)+"/"+pages+")";case 1->selected==null?"App":str("title")+" / "+str("author");case 2->"PeraScript Studio";case 3->"AI Build - describe your app";case 5->"Local .pera files - click to edit";case 6->"Save file (.pera)";default->"";};
        g.drawString(font,font.plainSubstrByWidth(heading,rw),rx,y+29,0xffe7f7fc);
        if(mode==1&&selected!=null)g.drawString(font,str("kind")+(flag("public")?" / Public":" / Private"),rx,y+47,0xffa6cadd);
        if(mode==4&&runtime!=null){g.pose().pushPose();g.pose().translate(previewX,previewY,0);g.pose().scale(previewScale,previewScale,1f);runtime.draw(new MiniRuntime.Canvas(){public void ret(int a,int b,int c,int d,int col){g.fill(a,b,a+c,b+d,col);}public void arred(int a,int b,int c,int d,int r,int col){ret(a,b,c,d,col);}public void texto(String s,int a,int b,int c,float scale){g.pose().pushPose();g.pose().translate(a,b,0);g.pose().scale(scale,scale,1f);g.drawString(font,s,0,0,c,false);g.pose().popPose();}},0,0,155,280);g.pose().popPose();}
        super.render(g,mx,my,pt);String s=status.isEmpty()?StoreClient.status:status;if(s!=null&&!s.isEmpty())g.drawString(font,font.plainSubstrByWidth(s,rw),rx,y+h-59,0xffffd199);
    }
    @Override public boolean mouseClicked(double a,double b,int button){if(mode==4&&runtime!=null&&a>=previewX&&a<previewX+previewW&&b>=previewY&&b<previewY+previewH){if(runtime.touch((int)((a-previewX)/previewScale),(int)((b-previewY)/previewScale))){runtime=null;go(returnMode);}return true;}return super.mouseClicked(a,b,button);}
    @Override public boolean keyPressed(int key,int scan,int mods){if(mode==4&&key!=256&&runtime!=null&&runtime.key(key))return true;return super.keyPressed(key,scan,mods);}
    @Override public boolean isPauseScreen(){return false;}
    @Override public void removed(){if(Minecraft.getInstance().getConnection()!=null)PerafoneCalls.sendAction(19,UUID.randomUUID(),"close_laptop");super.removed();}
}
