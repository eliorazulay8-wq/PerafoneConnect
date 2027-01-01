package com.perafone.calls;
import com.google.gson.*;
import net.minecraft.Util;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import java.nio.file.*;
import java.util.*;

final class PeraOsLaptopScreen extends Screen {
    private List<Path> files=List.of();private int page,npage,previewX,previewY,previewW,previewH;private long seen;private boolean canPublish,confirm;
    private String current="Checking server...",status="",fileName="",appName="";private PeraOsRelease imported;private MiniRuntime runtime;private Button publish,preview;
    private boolean aiMode,aiBusy,settingsOpen,closed;private String aiDraft="",aiStatus="";private int aiScroll;
    private EditBox aiInput;private Button aiAsk,aiBuild;
    private final List<AiApi.Turn> aiHistory=new ArrayList<>();
    PeraOsLaptopScreen(){super(Component.literal("PeraOS Update Laptop"));PeraOsUpdateClient.reset();seen=PeraOsUpdateClient.revision;PeraOsUpdateClient.send("os:laptop_status");refreshFiles();}
    private Path game(){return Minecraft.getInstance().gameDirectory.toPath();}
    private void refreshFiles(){try{files=PeraOsPackage.files(game());page=0;}catch(Exception e){status="Cannot open updates folder";files=List.of();}}
    private void load(Path file){try{imported=PeraOsPackage.read(file);fileName=file.getFileName().toString();appName=imported.script().isEmpty()?"":PeraScript.parse(imported.script()).name();status="Validated package. Review before publishing.";confirm=false;npage=0;}catch(Exception e){imported=null;fileName="";appName="";status=Objects.toString(e.getMessage(),"Invalid package");confirm=false;}runtime=null;rebuild();}
    private void rebuild(){clearWidgets();init();}
    private Button btn(String s,int x,int y,int w,Runnable r){return addRenderableWidget(Button.builder(Component.literal(s),b->r.run()).bounds(x,y,Math.max(1,w),20).build());}
    private int nfiles(){return Math.max(1,(height-160)/23);}
    private int split(){return Math.max(104,Math.min(200,width*2/5));}
    private void rememberDraft(){if(aiInput!=null)aiDraft=aiInput.getValue();}
    private void append(AiApi.Turn turn){aiHistory.add(turn);while(aiHistory.size()>10)aiHistory.remove(0);}
    private void aiRequest(boolean build){
        if(aiBusy)return;rememberDraft();
        String key=LocalAiSettings.key(game());if(key.isEmpty()){aiStatus="Set your key in AI Settings first.";return;}
        String prompt=aiDraft.strip();
        if(prompt.isEmpty()&&(!build||aiHistory.isEmpty())){aiStatus="Describe your update.";return;}
        if(prompt.length()>1200){aiStatus="Message is too long.";return;}
        if(!prompt.isEmpty()){append(new AiApi.Turn("user",prompt));aiDraft="";if(aiInput!=null)aiInput.setValue("");}
        List<AiApi.Turn> context=new ArrayList<>(aiHistory);
        if(build){if(imported!=null)context.add(new AiApi.Turn("user","Current imported package for possible revision: "+PeraOsPackage.encode(imported)));
            context.add(new AiApi.Turn("user","Build the final compatible .peraos package from our conversation. Return only the required JSON."));}
        aiBusy=true;aiStatus=build?"Building and validating release...":"Thinking...";
        AiApi.ask(key,List.copyOf(context),build?PeraOsAi.BUILD:PeraOsAi.CHAT,build).whenComplete((result,failure)->Minecraft.getInstance().execute(()->{
            if(closed)return;aiBusy=false;
            if(failure!=null||result==null){aiStatus="AI request failed.";return;}if(!result.error().isEmpty()){aiStatus=result.error();return;}
            if(!build){append(new AiApi.Turn("assistant",result.text()));aiStatus="Reply ready.";aiScroll=0;return;}
            try{PeraOsRelease release=PeraOsAi.decode(result.text());
                imported=release;appName=release.script().isEmpty()?"":PeraScript.parse(release.script()).name();confirm=false;
                append(new AiApi.Turn("assistant","Created draft package "+PeraOsPackage.encode(release)));
                try{Path file=PeraOsAi.save(game(),release);fileName=file.getFileName().toString();refreshFiles();status="AI package saved. Review before publishing.";}
                catch(Exception e){fileName="Unsaved generated package";status="Generated and validated, but file could not be saved.";}
                aiStatus="Package ready for review.";aiMode=false;rebuild();
            }catch(RuntimeException e){aiStatus="AI output invalid: "+Objects.toString(e.getMessage(),"Invalid .peraos");}
        }));
    }
    private void openSettings(){rememberDraft();settingsOpen=true;Minecraft.getInstance().setScreen(new PeraAiConfigScreen(this));}
    private void publish(){if(!canPublish||imported==null||PeraOsUpdateClient.waiting())return;if(!confirm){confirm=true;publish.setMessage(Component.literal("Confirm publish"));status="Publish this package to all phones on this server?";return;}confirm=false;status="";PeraOsUpdateClient.send("os:laptop_publish:"+PeraOsPackage.encode(imported));rebuild();}
    @Override protected void init(){
        btn("Close",width-54,5,48,this::onClose);
        aiInput=null;
        if(aiMode){
            btn("Back to packages",8,5,106,()->{rememberDraft();aiMode=false;rebuild();});
            btn("AI Settings",Math.max(118,width-132),5,72,()->{if(!aiBusy)openSettings();});
            int w=width-16,half=(w-4)/2;
            aiInput=new EditBox(font,8,height-52,w,20,Component.literal("Your message"));aiInput.setMaxLength(1200);aiInput.setValue(aiDraft);aiInput.setResponder(v->aiDraft=v);addRenderableWidget(aiInput);
            aiAsk=btn("Send message",8,height-28,half,()->aiRequest(false));aiBuild=btn("Build .peraos",12+half,height-28,half,()->aiRequest(true));
            btn("Older",8,height-99,52,()->aiScroll+=5);btn("Latest",64,height-99,52,()->aiScroll=0);
            btn("New chat",width-75,height-99,67,()->{if(!aiBusy){aiHistory.clear();aiScroll=0;aiStatus="New chat";}});
            aiAsk.active=aiBuild.active=!aiBusy;return;
        }
        if(runtime!=null){btn("Back to package",8,5,108,()->{runtime=null;rebuild();});return;}
        int left=8,lw=split()-12,right=split()+6,rw=width-right-8;
        btn("Perafone AI",left,78,lw,()->{if(PeraWebLaunch.configured().isEmpty())settingsOpen=true;status=PeraWebLaunch.open();});
        btn("API AI (optional)",left,102,lw,()->{aiMode=true;confirm=false;rebuild();});
        btn("Open update folder",left,30,lw,()->{try{Util.getPlatform().openPath(PeraOsPackage.folder(game()));}catch(Exception e){status="Cannot open update folder";}});
        btn("Refresh files",left,54,lw,()->{refreshFiles();rebuild();});
        int n=nfiles(),pages=Math.max(1,(files.size()+n-1)/n);page=Math.min(page,pages-1);
        for(int i=0;i<n&&i+page*n<files.size();i++){Path path=files.get(i+page*n);btn(font.plainSubstrByWidth(path.getFileName().toString(),lw-10),left,126+i*23,lw,()->load(path));}
        int half=(lw-4)/2;
        btn("< "+(page+1)+"/"+pages,left,height-28,half,()->{page=Math.max(0,page-1);rebuild();});btn("Next >",left+half+4,height-28,half,()->{page=Math.min(pages-1,page+1);rebuild();});
        preview=btn("Preview bundled app",right,height-72,rw,()->{try{runtime=new MiniRuntime(PeraScript.parse(imported.script()));rebuild();}catch(RuntimeException e){status=e.getMessage();}});
        publish=btn(confirm?"Confirm publish":"Publish update to server",right,height-48,rw,this::publish);
        btn("Refresh server",right,height-24,rw,()->{confirm=false;PeraOsUpdateClient.send("os:laptop_status");rebuild();});
        preview.active=imported!=null&&!imported.script().isEmpty();publish.active=canPublish&&imported!=null&&!PeraOsUpdateClient.waiting();
    }
    @Override public void onFilesDrop(List<Path> paths){if(paths.size()!=1){status="Drop exactly one .peraos file";return;}if(PeraOsUpdateClient.waiting()){status="Wait for server response before importing";return;}load(paths.getFirst());}
    @Override public void tick(){
        boolean waiting=PeraOsUpdateClient.waiting();
        if(seen!=PeraOsUpdateClient.revision){seen=PeraOsUpdateClient.revision;
            try{if(PeraOsUpdateClient.kind.equals("os_laptop")){var data=PeraOsUpdateClient.data.getAsJsonObject();current=data.getAsJsonObject("latest").get("version").getAsString();canPublish=data.get("publisher").getAsBoolean();status=data.get("message").getAsString();confirm=false;}
                else if(PeraOsUpdateClient.kind.equals("error")){status=PeraOsUpdateClient.message;confirm=false;}
            }catch(RuntimeException e){status="Invalid server response";canPublish=false;}rebuild();
        }
        if(publish!=null)publish.active=!aiMode&&runtime==null&&canPublish&&imported!=null&&!waiting;
        if(aiMode&&aiAsk!=null){aiAsk.active=aiBuild.active=!aiBusy;}
    }
    private void line(GuiGraphics g,String text,int x,int y,int w,int color){g.drawString(font,font.plainSubstrByWidth(text,Math.max(1,w)),x,y,color,false);}
    @Override public void render(GuiGraphics g,int mx,int my,float pt){
        g.fill(0,0,width,height,0xff14232e);
        if(aiMode){
            line(g,"PeraOS AI / GPT-6.2 Sol High",8,31,width-16,0xffb7eee0);
            line(g,"Messages go to OpenAI; API charges may apply.",8,44,width-16,0xffa8cecd);
            List<net.minecraft.util.FormattedCharSequence> rows=new ArrayList<>();
            for(var t:aiHistory)rows.addAll(font.split(Component.literal((t.role().equals("user")?"You: ":"AI: ")+t.text()),width-18));
            if(rows.isEmpty())rows.addAll(font.split(Component.literal("Tell me what you want to add or change. Chat first, then Build .peraos."),width-18));
            int visible=Math.max(1,(height-162)/10);aiScroll=Math.max(0,Math.min(aiScroll,Math.max(0,rows.size()-visible)));int start=Math.max(0,rows.size()-visible-aiScroll);
            for(int i=start;i<Math.min(rows.size(),start+visible);i++)g.drawString(font,rows.get(i),8,58+(i-start)*10,0xffd4e9e8,false);
            line(g,aiStatus.isEmpty()?(LocalAiSettings.key(game()).isEmpty()?"API key not configured":"Local API key configured"):aiStatus,8,height-70,width-16,0xffffd09b);
            super.render(g,mx,my,pt);return;
        }
        if(runtime!=null){
            float scale=Math.min((width-12)/155f,(height-36)/280f);previewW=Math.max(1,(int)(155*scale));previewH=Math.max(1,(int)(280*scale));previewX=(width-previewW)/2;previewY=30;
            g.pose().pushPose();g.pose().translate(previewX,previewY,0);g.pose().scale(scale,scale,1);
            runtime.draw(new MiniRuntime.Canvas(){public void ret(int a,int b,int c,int d,int color){g.fill(a,b,a+c,b+d,color);}public void arred(int a,int b,int c,int d,int r,int color){ret(a,b,c,d,color);}public void texto(String s,int a,int b,int c,float sc){g.pose().pushPose();g.pose().translate(a,b,0);g.pose().scale(sc,sc,1);g.drawString(font,s,0,0,c,false);g.pose().popPose();}},0,0,155,280);g.pose().popPose();super.render(g,mx,my,pt);return;
        }
        line(g,"PERAOS / Update Laptop",8,11,width-70,0xffb7eee0);
        int right=split()+6,rw=width-right-8;g.fill(split(),28,split()+1,height-8,0xff435961);
        line(g,"Server release: "+current,right,31,rw,0xffd4ede9);
        line(g,canPublish?"Publisher access":"Read only / operator required",right,45,rw,0xff9acbc4);
        if(imported==null){line(g,"Drop a .peraos file here",right,66,rw,0xffe4f6f2);line(g,"Or select one from the folder.",right,80,rw,0xffaccccf);}
        else{line(g,fileName,right,60,rw,0xffbed7d9);g.fill(right,74,right+rw,91,0xff000000|imported.accent());line(g,"PeraOS "+imported.version(),right+4,79,rw-8,0xffffffff);
            int max=Math.max(0,(height-184)/10),y=97;List<net.minecraft.util.FormattedCharSequence> rows=font.split(Component.literal(imported.notes()),Math.max(1,rw));for(int i=0;i<Math.min(max,rows.size());i++,y+=10)g.drawString(font,rows.get(i),right,y,0xffd8e9ee,false);
            if(y<height-92)line(g,imported.script().isEmpty()?"No bundled app":"Bundled app: "+appName,right,y+3,rw,0xffa7e6d5);
        }
        line(g,status.isEmpty()?PeraOsUpdateClient.message:status,right,height-86,rw,0xffffd09b);
        super.render(g,mx,my,pt);
    }
    @Override public boolean mouseClicked(double mx,double my,int b){if(super.mouseClicked(mx,my,b))return true;if(runtime!=null&&mx>=previewX&&mx<previewX+previewW&&my>=previewY&&my<previewY+previewH){if(runtime.touch((int)((mx-previewX)*155/previewW),(int)((my-previewY)*280/previewH))){runtime=null;rebuild();}return true;}return false;}
    @Override public boolean keyPressed(int k,int scan,int mods){if(aiMode&&k==257){aiRequest(false);return true;}if(runtime!=null&&k!=256&&runtime.key(k))return true;return super.keyPressed(k,scan,mods);}
    @Override public boolean isPauseScreen(){return false;}
    @Override public void removed(){if(settingsOpen){settingsOpen=false;super.removed();return;}closed=true;if(Minecraft.getInstance().getConnection()!=null)PerafoneCalls.sendAction(19,UUID.randomUUID(),"os:laptop_close");PeraOsUpdateClient.reset();super.removed();}
}
