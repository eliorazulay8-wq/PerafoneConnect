package com.perafone.calls;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import java.util.*;

/** Two independently navigable, asynchronously updated app panes. */
final class PeraWorkspaceScreen extends Screen {
    private record Action(String label,String command,boolean input){}
    private static Action a(String label,String command){return new Action(label,command,false);}
    private static Action in(String label,String command){return new Action(label,command,true);}
    private enum Page {
        STATUS("Status",0,"",new Action[]{a("Refresh","status")}),
        FILES("PeraDrive",21,"files",new Action[]{a("List","files"),in("Read","read"),in("Save","save"),in("Delete","delete")}),
        SHARE("PeraShare",21,"nearby",new Action[]{a("Nearby","nearby"),in("Offer","share"),a("Inbox","inbox"),in("Accept","accept"),in("Decline","decline"),a("On/Off","sharing")}),
        HOME("PeraHome",22,"home",new Action[]{a("Devices","home"),in("Toggle","toggle"),in("Arm","arm"),in("Events","events"),in("Live view","view"),a("Doorbell calls","bellui")}),
        SOCIAL("Social",20,"social",new Action[]{a("Feed","social"),in("Post","post")}),
        MARKET("Market",20,"market",new Action[]{a("List","market"),in("Sell","sell"),in("Buy","buy"),in("Cancel","cancel"),a("Claim","claim")}),
        COMPANIES("Companies",21,"business",new Action[]{a("Directory","business"),in("Register","found"),in("Invite","hire"),in("Join","join"),in("Leave","leave"),in("Remove","fire")}),
        FIND("Find device",21,"locate",new Action[]{a("Last known","locate"),a("Enable","track"),a("Disable","stoptrack")}),
        NETWORK("Network",20,"network",new Action[]{a("Signal","network")}),
        CALLS("PeraSIM calls",21,"sim",new Action[]{a("My number","sim"),in("Dial","dial"),a("Accept","callaccept"),a("Decline","calldecline"),a("End","callend")}),
        CARE("Device care",20,"realism",new Action[]{a("Status","realism"),a("Toggle wear","wear")}),
        ASSISTANT("Voice assistant",0,"",new Action[]{in("Local","local"),in("Server AI","ai"),a("Mic","mic"),a("Read aloud","speak"),in("Ollama AI","ollama")}),
        SETTINGS("Settings",21,"settings",new Action[]{a("Refresh","settings"),in("Theme 0-5","theme")});
        final String name,refresh;final int channel;final Action[] actions;
        Page(String name,int channel,String refresh,Action[] actions){this.name=name;this.channel=channel;this.refresh=refresh;this.actions=actions;}
    }
    private static final int[] THEMES={0xff255d73,0xff315caa,0xff8850a2,0xff326d46,0xffa26a28,0xff626575};
    private final class Pane {
        Page page;String body="",draft="";UUID request;boolean localAiWaiting;int offset;EditBox input;long sent;
        final List<UUID> entries=new ArrayList<>();
        int x,y,w,h,bodyY,bodyBottom;
        Pane(Page page){this.page=page;}
        void response(String s){
            request=null;offset=0;entries.clear();StringBuilder visible=new StringBuilder();
            for(String line:s.split("\\R",-1)){
                if(line.length()>37&&line.charAt(36)==' ')try{entries.add(UUID.fromString(line.substring(0,36)));line=entries.size()+". "+line.substring(37);}catch(IllegalArgumentException ignored){}
                if(line.startsWith("THEME:"))try{theme=ConnectedRules.theme(Integer.parseInt(line.substring(6)));line="Theme: "+theme;}catch(IllegalArgumentException ignored){}
                visible.append(line).append('\n');
            }body=visible.toString();
        }
    }
    private final Pane left=new Pane(Page.STATUS),right=new Pane(Page.FILES);
    private final String device;private boolean split,opened,handoff;private long cameraRequested;private Pane cameraPane;private int theme=0;private UUID themeRequest;
    PeraWorkspaceScreen(String device){super(Component.literal("Pera Workspace"));this.device=device;split=device.equals("tablet")||device.equals("fold");}
    static void receive(UUID id,String text){
        if(Minecraft.getInstance().screen instanceof PeraWorkspaceScreen s){if(id.equals(s.themeRequest)){s.themeRequest=null;try{s.theme=ConnectedRules.theme(Integer.parseInt(text.split("\\R",2)[0].substring(6)));}catch(RuntimeException ignored){}return;}for(Pane p:new Pane[]{s.left,s.right})if(id.equals(p.request))p.response(text);}
    }
    private boolean dual(){return split&&width>=360&&!device.equals("watch");}
    private void button(int x,int y,int w,int h,String label,Runnable r){addRenderableWidget(Button.builder(Component.literal(label),b->r.run()).bounds(x,y,w,h).build());}
    @Override protected void init(){
        if(!opened){opened=true;PerafoneCalls.sendAction(6,null,"");left.body="Open an app using Previous / Next. Two panes keep their own app state.";right.body="Select List to load your documents.";themeRequest=UUID.randomUUID();PerafoneCalls.sendAction(21,themeRequest,"settings");}
        if(left.input!=null)left.draft=left.input.getValue();if(right.input!=null)right.draft=right.input.getValue();
        int total=dual()?Math.min(width-20,640):Math.min(width-20,device.equals("watch")?245:390);
        int l=(width-total)/2,top=22;button(l,2,Math.min(125,total/2),18,dual()?"Single pane":"Split screen",()->{if(!device.equals("watch")&&width>=360){split=!split;rebuildWidgets();}else left.body="Split screen requires a wider device display.";});
        button(l+total-58,2,58,18,"Close",this::onClose);
        int pw=dual()?(total-8)/2:total;buildPane(left,l,top,pw,height-top-8);
        if(dual())buildPane(right,l+pw+8,top,pw,height-top-8);else right.input=null;
    }
    private void buildPane(Pane p,int x,int y,int w,int h){
        p.x=x;p.y=y;p.w=w;p.h=h;
        button(x+4,y+21,48,18,"Previous",()->change(p,-1));button(x+w-45,y+21,41,18,"Next",()->change(p,1));
        int rows=(p.page.actions.length+1)/2;int controlsY=y+h-(rows*20+29);p.bodyY=y+44;p.bodyBottom=Math.max(p.bodyY+11,controlsY-19);
        button(x+4,p.bodyBottom,41,16,"Up",()->p.offset=Math.max(0,p.offset-4));button(x+w-45,p.bodyBottom,41,16,"Down",()->p.offset+=4);
        p.input=new EditBox(font,x+4,controlsY,w-8,18,Component.literal("Action input"));p.input.setMaxLength(1100);p.input.setValue(p.draft);p.input.setHint(Component.literal(hint(p.page)));addRenderableWidget(p.input);
        int half=(w-12)/2;for(int i=0;i<p.page.actions.length;i++){Action action=p.page.actions[i];button(x+4+(i%2)*(half+4),controlsY+20+(i/2)*20,half,18,action.label,()->act(p,action));}
    }
    private static String hint(Page page){return switch(page){case FILES->"name | text (save)";case SHARE->"player | file or offer number";case HOME,MARKET->"device/listing number or item qty price";case ASSISTANT->"Say or type a request";case SETTINGS->"0 to 5";default->"Enter text if needed";};}
    private void change(Pane p,int step){
        p.page=Page.values()[Math.floorMod(p.page.ordinal()+step,Page.values().length)];p.offset=0;p.body="Press an action to load "+p.page.name;p.draft="";p.request=null;p.entries.clear();if(p.input!=null)p.input.setValue("");
        if(p.page==Page.ASSISTANT)AiClient.open();
        rebuildWidgets();
    }
    private void request(Pane p,int channel,String cmd){p.request=UUID.randomUUID();p.sent=System.currentTimeMillis();p.body="Loading...";p.offset=0;PerafoneCalls.sendAction(channel,p.request,cmd);}
    private static boolean usesEntry(String c){return Set.of("buy","cancel","accept","decline","toggle","arm","events","view","join","leave").contains(c);}
    private void act(Pane p,Action action){
        String value=p.input==null?p.draft:p.input.getValue().strip();p.draft=value;
        if(p.page==Page.STATUS){var pl=minecraft.player;if(pl!=null){var stack=PhoneHardware.held(pl);p.response("PeraOS workspace\n"+device+" | Battery "+PhoneClientState.batteryPercent+"%\nRAM "+PhoneHardware.ram(stack)+" GB\nStorage "+PhoneHardware.storage(stack)+" GB\nCoordinates "+pl.blockPosition().toShortString());}return;}
        if(p.page==Page.ASSISTANT){assistant(p,action.command,value);return;}
        if(p.page==Page.HOME&&action.command.equals("bellui")){if(!LiveVideoClient.openBell(this))p.body="No active doorbell invitation.";return;}
        if(p.page==Page.CALLS&&action.command.startsWith("call")){PerafoneCalls.sendAction(switch(action.command){case "callaccept"->3;case "calldecline"->4;default->5;},null,"");return;}
        if(p.request!=null){p.body="Waiting for previous action.";return;}
        if(action.input&&value.isBlank()){p.body="Enter "+hint(p.page);return;}
        if(usesEntry(action.command)){try{value=p.entries.get(Integer.parseInt(value)-1).toString();}catch(RuntimeException e){try{UUID.fromString(value);}catch(RuntimeException bad){p.body="Choose a number shown in the latest list.";return;}}}
        if(action.input&&p.page.channel==20&&value.length()>240){p.body="Use 240 characters or fewer.";return;}
        if(action.input&&p.page.channel==22&&value.length()>100){p.body="Select a valid device.";return;}
        if(action.command.equals("view")){cameraRequested=System.currentTimeMillis();cameraPane=p;}
        request(p,p.page.channel,action.command+(action.input?":"+value:""));
    }
    private void assistant(Pane p,String action,String value){
        switch(action){
            case "local" -> local(p,value);
            case "ai" -> {if(AiClient.waiting){p.body="Wait for the pending AI answer.";return;}if(value.isBlank()||value.length()>240){p.body="Enter a question of 1-240 characters.";return;}AiClient.ask(value);p.body="AI request sent to configured server API. ";p.offset=0;}
            case "ollama" -> {
                if(p.localAiWaiting){p.body="Local model is still working.";return;}
                String[] fields=value.split("\\|",2);if(fields.length!=2||fields[0].isBlank()||fields[1].isBlank()){p.body="Enter installed-model | question. Ollama must be running locally.";return;}
                p.localAiWaiting=true;p.body="Asking installed local model...";
                java.util.concurrent.CompletableFuture.supplyAsync(()->{
                    try{var history=new com.google.gson.JsonArray();var m=new com.google.gson.JsonObject();m.addProperty("role","user");m.addProperty("content",fields[1].strip());history.add(m);return new OllamaLocalApi().chat(fields[0].strip(),"chat",history);}
                    catch(Exception e){return "Local AI unavailable. Start Ollama and check the installed model name.";}
                }).thenAccept(answer->Minecraft.getInstance().execute(()->{p.localAiWaiting=false;if(Minecraft.getInstance().screen==this&&p.page==Page.ASSISTANT){p.body=answer;p.offset=0;}}));
            }
            case "mic" -> {p.body="Listening locally for up to 7 seconds. Review recognized text before sending.";LocalSpeech.listen().thenAccept(r->Minecraft.getInstance().execute(()->{
                if(Minecraft.getInstance().screen!=this||p.page!=Page.ASSISTANT)return;
                if(!r.error().isEmpty()){p.body=r.error();return;}p.draft=r.text().substring(0,Math.min(240,r.text().length()));if(p.input!=null)p.input.setValue(p.draft);p.body="Recognized. Press Local or Ask AI to submit."; }));}
            case "speak" -> {String text=p.body;if(p.body.startsWith("AI request sent")&&!AiClient.turns.isEmpty()){var line=AiClient.turns.get(AiClient.turns.size()-1);if(line.role().equals("AI"))text=line.text();}LocalSpeech.speak(text).thenAccept(r->{if(!r.error().isEmpty())Minecraft.getInstance().execute(()->{if(Minecraft.getInstance().screen==this)p.body=r.error();});});}
        }
    }
    private void local(Pane p,String text){
        var q=text.toLowerCase(Locale.ROOT);var pl=Minecraft.getInstance().player;
        if(q.contains("battery")){p.body="Battery: "+PhoneClientState.batteryPercent+" percent.";return;}
        if(q.contains("coordinate")||q.contains("location")){p.body=pl==null?"No world":"Your position is "+pl.blockPosition().toShortString();return;}
        if(q.contains("time")){p.body=pl==null?"No world":"World time: "+(pl.level().getDayTime()%24000)+" ticks.";return;}
        if(q.contains("open")||q.contains("show")){
            for(Page page:Page.values())if(page!=Page.ASSISTANT&&(q.contains(page.name.toLowerCase(Locale.ROOT))||(page==Page.FILES&&q.contains("files"))||(page==Page.HOME&&q.contains("home")))){
                p.page=page;p.body="Opened "+page.name;p.draft="";if(p.input!=null)p.input.setValue("");rebuildWidgets();return;}
        }
        p.body="Local assistant: ask for battery, coordinates, time, or open files/home/network. For general questions use Ask AI (server API).";
    }
    @Override public void tick(){
        for(Pane p:new Pane[]{left,right})if(p.request!=null&&System.currentTimeMillis()-p.sent>12000){p.request=null;p.body="Server response timed out.";}
        if(minecraft.player==null||!PhoneHardware.isPhone(PhoneHardware.held(minecraft.player))||PhoneClientState.batteryPercent<=0){onClose();}
    }
    @Override public void render(GuiGraphics g,int mx,int my,float partialTick){
        renderBackground(g,mx,my,partialTick);g.fill(0,0,width,height,0xff0d1420);
        renderPane(g,left);if(dual())renderPane(g,right);super.render(g,mx,my,partialTick);
    }
    private void renderPane(GuiGraphics g,Pane p){
        g.fill(p.x,p.y,p.x+p.w,p.y+p.h,0xff192738);g.fill(p.x,p.y,p.x+p.w,p.y+19,THEMES[theme]);
        g.drawCenteredString(font,p.page.name,p.x+p.w/2,p.y+5,0xffffffff);
        String body=p.body;
        if(p.page==Page.CALLS)body+="\n"+PhoneClientState.callStatus+(PhoneClientState.incomingPartner!=null?"\nIncoming: "+PhoneClientState.incomingName:"");
        if(p.page==Page.ASSISTANT&&p.body.startsWith("AI request sent")){body+="\n"+AiClient.status;if(AiClient.waiting&&!AiClient.answer.isEmpty())body+="\n"+AiClient.answer;else if(!AiClient.turns.isEmpty()){var line=AiClient.turns.get(AiClient.turns.size()-1);if(line.role().equals("AI"))body+="\n"+line.text();}}
        var lines=font.split(Component.literal(body),Math.max(10,p.w-12));int count=Math.max(1,(p.bodyBottom-p.bodyY)/11);p.offset=Math.max(0,Math.min(p.offset,Math.max(0,lines.size()-count)));
        for(int i=0;i<count&&p.offset+i<lines.size();i++)g.drawString(font,lines.get(p.offset+i),p.x+6,p.bodyY+i*11,0xffe5eef8,false);
    }
    @Override public boolean isPauseScreen(){return false;}
    boolean allowCamera(){boolean allowed=cameraRequested>0&&cameraPane!=null&&cameraPane.page==Page.HOME&&System.currentTimeMillis()-cameraRequested<12000;cameraRequested=0;if(allowed&&cameraPane!=null){cameraPane.request=null;cameraPane.body="Live camera opened.";}cameraPane=null;return allowed;}
    void handoffToVideo(LiveVideoScreen target){handoff=true;Minecraft.getInstance().setScreen(target);}
    @Override public void removed(){LocalSpeech.cancel();if(handoff){handoff=false;return;}if(minecraft!=null&&minecraft.getConnection()!=null){PerafoneCalls.sendAction(7,null,"");DeviceGate.removed();}}
}
