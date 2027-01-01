package com.perafone.calls;
import com.google.gson.*;
import dev.cinebloco.client.peraos.*;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.ResourceLocation;
import java.util.*;
final class PeraStoreApp extends App {
    private int x,y,w,h,mode,page,pages=1,cursor,template,scroll;private boolean mine,confirmDelete;
    private long revision=-1;private String draft=PeraScript.COUNTER,idea="",localStatus="";
    private List<String> files=List.of();private int filePage,filePick=-1;private String fileName="";
    private JsonArray apps=new JsonArray();private JsonObject selected;private MiniRuntime runtime;private int returnMode;
    public String id(){return "perafone_store";}public String nome(){return "PeraStore";}
    public int fundo(){return 0xff152838;}public boolean barraEscura(){return true;}
    public ResourceLocation icone(){return ResourceLocation.fromNamespaceAndPath(PerafoneCalls.MOD_ID,"textures/app/icons/store.png");}
    public void abriu(){StoreClient.open();mode=0;mine=false;page=0;list();PerafoneCalls.sendAction(6,null,"");}
    public void fechou(){PerafoneCalls.sendAction(7,null,"");}
    private void list(){StoreClient.send("list:"+(mine?"mine":"public")+":"+page);}
    private void action(String s){localStatus="";StoreClient.send(s);}
    private void update(){
        if(revision==StoreClient.revision)return;revision=StoreClient.revision;
        try{switch(StoreClient.kind){
            case "list"->{JsonObject o=StoreClient.data.getAsJsonObject();apps=o.getAsJsonArray("apps");page=o.get("page").getAsInt();pages=o.get("pages").getAsInt();mine=o.get("mine").getAsBoolean();mode=0;confirmDelete=false;}
            case "detail"->{selected=StoreClient.data.getAsJsonObject();mode=1;confirmDelete=false;}
            case "run"->{runtime=new MiniRuntime(PeraScript.parse(StoreClient.data.getAsJsonObject().get("code").getAsString()));mode=4;returnMode=1;}
            case "ai_code"->{draft=StoreClient.data.getAsString();cursor=draft.length();scroll=0;mode=2;localStatus="AI code ready. Preview, then save.";}
        }}catch(RuntimeException e){localStatus="Cannot open app response";}
    }
    private java.nio.file.Path filesRoot() throws java.io.IOException{return PeraFiles.root(Minecraft.getInstance().gameDirectory.toPath());}
    private void openFiles(){mode=6;filePage=0;filePick=-1;localStatus="";refreshFiles();}
    private void refreshFiles(){try{files=PeraFiles.list(filesRoot());filePage=Math.min(filePage,Math.max(0,(files.size()-1)/4));}catch(Exception e){localStatus="Cannot read scripts folder";files=List.of();}}
    private void openFile(boolean play){if(filePick<0||filePick>=files.size())return;try{String code=PeraFiles.read(filesRoot(),files.get(filePick));if(play){runtime=new MiniRuntime(PeraScript.parse(code));returnMode=6;mode=4;}else{draft=code;cursor=draft.length();scroll=0;mode=2;localStatus="File loaded";}}catch(Exception e){localStatus=e.getMessage()==null?"File error":e.getMessage();}}
    private void saveFile(){try{PeraFiles.save(filesRoot(),fileName,draft);mode=6;localStatus="File saved";refreshFiles();}catch(Exception e){localStatus=e instanceof java.nio.file.FileAlreadyExistsException?"Name exists; choose another":e.getMessage()==null?"File error":e.getMessage();}}
    private String selected(String key){return selected.get(key).getAsString();}private boolean flag(String key){return selected.get(key).getAsBoolean();}
    private static String clip(String s,int n){return s.length()<=n?s:s.substring(0,Math.max(1,n-1))+"…";}
    private void button(Tela t,int xx,int yy,int ww,int hh,String label){t.arred(xx,yy,ww,hh,3,0xff35556b);t.texto(clip(label,Math.max(3,(ww-7)/4)),xx+4,yy+5,0xfff0f7fd,.76f);}
    private void line(Tela t,String s,int yy,int color){t.texto(clip(s,Math.max(5,(w-10)/4)),x+5,yy,color,.78f);}
    private void status(Tela t,int yy){String s=localStatus.isEmpty()?StoreClient.status:localStatus;int max=Math.max(5,(w-10)/4);if(!s.isEmpty()){line(t,s,yy,0xffffd19c);if(s.length()>max)line(t,s.substring(max),yy+11,0xffffd19c);}}
    public void desenhar(Tela t,int x,int y,int w,int h,int mx,int my,float pt){
        this.x=x;this.y=y;this.w=w;this.h=h;update();if(mode==0&&!mine&&StoreClient.catalogDirty&&!StoreClient.waiting){StoreClient.catalogDirty=false;list();}
        if(mode==4&&runtime!=null){runtime.draw(t,x,y,w,h);return;}
        line(t,"PeraStore",y+5,0xfface5db);int third=(w-16)/3,half=(w-12)/2;
        if(mode==0){
            button(t,x+w/2,y+2,w/2-4,18,"Java");
            button(t,x+4,y+23,third,19,"Store");button(t,x+8+third,y+23,third,19,"My apps");button(t,x+12+third*2,y+23,third,19,"Studio");
            line(t,mine?"Installed & created":"Community apps",y+48,0xffa6cadd);
            for(int i=0;i<apps.size();i++){JsonObject a=apps.get(i).getAsJsonObject();int yy=y+63+i*32;t.arred(x+4,yy,w-8,29,4,0xff263f53);
                t.texto(clip(a.get("title").getAsString(),Math.max(5,(w-16)/4)),x+8,yy+5,0xfff0f7ff,.82f);t.texto(clip(a.get("author").getAsString()+" / "+a.get("kind").getAsString(),Math.max(5,(w-16)/4)),x+8,yy+17,0xffa6cadd,.66f);}
            if(apps.isEmpty())line(t,"No apps yet",y+72,0xffa6cadd);
            status(t,y+h-51);button(t,x+4,y+h-25,half,19,"< "+(page+1)+"/"+pages);button(t,x+8+half,y+h-25,half,19,"Next >");
        }else if(mode==1&&selected!=null){
            line(t,selected("title"),y+25,0xfff0f7ff);line(t,"By "+selected("author"),y+40,0xffafd9e7);
            line(t,selected("kind")+(flag("public")?" / Public":" / Private"),y+55,0xffafd9e7);
            button(t,x+4,y+75,w-8,22,flag("installed")||flag("own")?"Open app":"Install");button(t,x+4,y+102,w-8,22,"Edit code / copy");
            if(flag("own")&&!flag("public"))button(t,x+4,y+129,w-8,22,"Publish to store");
            if(flag("installed"))button(t,x+4,y+157,w-8,22,"Uninstall");
            if(flag("own"))button(t,x+4,y+185,w-8,22,confirmDelete?"Confirm delete":"Delete creation");
            status(t,y+h-49);button(t,x+4,y+h-23,w-8,19,"Back to store");
        }else if(mode==2){
            line(t,"Studio / PeraScript",y+22,0xffb5dbe8);
            button(t,x+4,y+38,half,18,"Template");button(t,x+8+half,y+38,half,18,"AI build");
            int chars=Math.max(6,(w-14)/4),maxLines=Math.max(3,(h-141)/10);List<String> lines=new ArrayList<>();String before=draft.substring(0,cursor),after=draft.substring(cursor);String shown=before+"|"+after;
            for(String ln:shown.split("\\n",-1)){if(ln.isEmpty())lines.add("");else for(int a=0;a<ln.length();a+=chars)lines.add(ln.substring(a,Math.min(ln.length(),a+chars)));}
            scroll=Math.max(0,Math.min(scroll,Math.max(0,lines.size()-maxLines)));int first=Math.max(0,lines.size()-maxLines-scroll);
            t.arred(x+4,y+60,w-8,maxLines*10+5,3,0xff0c1d2b);for(int i=first;i<Math.min(lines.size(),first+maxLines);i++)t.texto(lines.get(i),x+7,y+63+(i-first)*10,0xffd9f0e4,.73f);
            line(t,draft.length()+"/"+PeraScript.MAX_SOURCE+"  Up/Down scroll",y+h-78,0xffa4cadd);
            button(t,x+4,y+h-62,half,19,"Preview");button(t,x+8+half,y+h-62,half,19,"Save app");
            status(t,y+h-40);int quarter=(w-20)/4;button(t,x+4,y+h-19,quarter,17,"Back");button(t,x+8+quarter,y+h-19,quarter,17,"Files");button(t,x+12+quarter*2,y+h-19,quarter,17,"Help");button(t,x+16+quarter*3,y+h-19,quarter,17,"Clear");
        }else if(mode==3){
            line(t,"AI App Studio",y+25,0xffa7e4d8);button(t,x+4,y+40,w-8,19,"Perafone AI");
            int chars=Math.max(8,(w-12)/4);String shown=idea+"|";for(int i=0,yy=y+64;i<shown.length()&&yy<y+h-88;i+=chars,yy+=11)t.texto(shown.substring(i,Math.min(shown.length(),i+chars)),x+5,yy,0xffedf6fe,.8f);
            line(t,"Uses your OpenAI API key",y+h-83,0xffa6cadd);status(t,y+h-65);
            button(t,x+4,y+h-39,w-8,19,StoreClient.waiting?"Generating...":"Generate code");button(t,x+4,y+h-19,w-8,17,"Back to studio");
        }else if(mode==6){
            line(t,"Files / .pera",y+25,0xffa7e4d8);line(t,"perafone_scripts folder",y+41,0xffa6cadd);
            for(int i=0;i<4&&filePage*4+i<files.size();i++){int idx=filePage*4+i;int yy=y+58+i*25;t.arred(x+4,yy,w-8,22,3,filePick==idx?0xff4b7986:0xff263f53);line(t,files.get(idx),yy+6,0xffe6f1fa);}
            button(t,x+4,y+162,half,18,"< Page");button(t,x+8+half,y+162,half,18,"Next >");
            button(t,x+4,y+184,half,18,"Play");button(t,x+8+half,y+184,half,18,"Edit");
            status(t,y+h-47);button(t,x+4,y+h-22,half,19,"Save .pera");button(t,x+8+half,y+h-22,half,19,"Back");
        }else if(mode==7){
            line(t,"Save .pera file",y+25,0xffa7e4d8);line(t,"Type a file name:",y+53,0xffe6f1fa);line(t,fileName+"|",y+75,0xffffffff);line(t,".pera is added automatically",y+95,0xffa6cadd);
            status(t,y+h-49);button(t,x+4,y+h-24,half,20,"Save");button(t,x+8+half,y+h-24,half,20,"Cancel");
        }else if(mode==5){
            String[] rules={"app Name / color #RRGGBB","script (advanced mode)","var score = 0","on start / tick / draw","on tap / key","set score = score + 1","if condition / else / end","repeat 10 / while expr","function name(a) / end","call name(1)","text 0,0,score,\"#FFFFFF\"","rect 5,5,10,10,\"#00FF00\"","Canvas 140 x 200","Ctrl+V paste / Ctrl+C copy","Template: Crystal Quest","Preview then Save"};
            for(int i=0;i<rules.length;i++)line(t,rules[i],y+22+i*11,0xffe6f1fa);
            button(t,x+4,y+h-23,w-8,19,"Back to studio");
        }
    }
    public boolean toque(int mx,int my){
        if(mx<x||mx>=x+w||my<y||my>=y+h)return false;int dy=my-y;
        if(mode==4){if(runtime.touch(mx,my)){mode=returnMode;runtime=null;}return true;}
        if(mode==0){if(dy>=2&&dy<20&&mx>=x+w/2){Minecraft.getInstance().setScreen(new NativeRuntimeScreen());return true;}if(dy>=23&&dy<42){int part=Math.min(2,(mx-x)*3/w);if(part==2){mode=2;cursor=draft.length();localStatus="";}else if(!StoreClient.waiting){mine=part==1;page=0;list();}return true;}
            if(dy>=63&&dy<63+apps.size()*32){int i=(dy-63)/32;action("info:"+apps.get(i).getAsJsonObject().get("id").getAsString());return true;}
            if(dy>=h-25){if(!StoreClient.waiting){page=Math.max(0,Math.min(pages-1,page+(mx<x+w/2?-1:1)));list();}return true;}
        }else if(mode==1&&selected!=null){
            if(dy>=75&&dy<97){action((flag("installed")||flag("own")?"run:":"install:")+selected("id"));return true;}
            if(dy>=102&&dy<124){draft=selected("code");cursor=draft.length();scroll=0;mode=2;localStatus="Editing a new copy";return true;}
            if(dy>=129&&dy<151&&flag("own")&&!flag("public")){action("publish:"+selected("id"));return true;}
            if(dy>=157&&dy<179&&flag("installed")){action("remove:"+selected("id"));return true;}
            if(dy>=185&&dy<207&&flag("own")){if(confirmDelete)action("delete:"+selected("id"));else confirmDelete=true;return true;}
            if(dy>=h-23){mode=0;list();return true;}
        }else if(mode==2){
            if(dy>=38&&dy<56){if(mx<x+w/2){draft=PeraScript.TEMPLATES[Math.floorMod(template++,PeraScript.TEMPLATES.length)];cursor=draft.length();scroll=0;}else{mode=3;localStatus="";}return true;}
            if(dy>=h-62&&dy<h-43){try{var p=PeraScript.parse(draft);if(mx<x+w/2){runtime=new MiniRuntime(p);returnMode=2;mode=4;}else action("save:"+draft);}catch(IllegalArgumentException e){localStatus=e.getMessage();}return true;}
            if(dy>=h-19){int part=Math.min(3,(mx-x)*4/w);if(part==0){mode=0;list();}else if(part==1)openFiles();else if(part==2)mode=5;else{draft="";cursor=0;scroll=0;}return true;}
        }else if(mode==3){if(dy>=40&&dy<59){localStatus=PeraWebLaunch.open();return true;}if(dy>=h-39&&dy<h-20){if(!idea.isBlank())action("generate:"+idea);return true;}if(dy>=h-19){if(!StoreClient.waiting)mode=2;return true;}}
        else if(mode==6){if(dy>=58&&dy<158){int idx=filePage*4+(dy-58)/25;if(idx<files.size())filePick=idx;return true;}
            if(dy>=162&&dy<180){filePage=Math.max(0,Math.min(Math.max(0,(files.size()-1)/4),filePage+(mx<x+w/2?-1:1)));filePick=-1;return true;}
            if(dy>=184&&dy<202){openFile(mx<x+w/2);return true;}
            if(dy>=h-22){if(mx<x+w/2){mode=7;fileName="";localStatus="";}else mode=2;return true;}}
        else if(mode==7&&dy>=h-24){if(mx<x+w/2)saveFile();else mode=6;return true;}
        else if(mode==5&&dy>=h-23){mode=2;return true;}return false;
    }
    private void insert(String text){String s=text.replace("\r","").replace("\u0000","");if(draft.length()+s.length()>PeraScript.MAX_SOURCE)s=s.substring(0,Math.max(0,PeraScript.MAX_SOURCE-draft.length()));draft=draft.substring(0,cursor)+s+draft.substring(cursor);cursor+=s.length();scroll=0;}
    public boolean digitando(){return mode==2||mode==3||mode==7||(mode==4&&runtime!=null&&runtime.advanced!=null);}
    public boolean tecla(int key,int scan,int mods){
        if(mode==4&&runtime!=null)return runtime.key(key);
        if(mode==7){if(key==259){if(!fileName.isEmpty())fileName=fileName.substring(0,fileName.length()-1);return true;}if(key==257){saveFile();return true;}return false;}
        if(mode==3){if(key==259){if(!idea.isEmpty())idea=idea.substring(0,idea.length()-1);return true;}if(key==257){if(!idea.isBlank())action("generate:"+idea);return true;}return false;}
        if(mode!=2)return false;
        if(key==259){if(cursor>0){draft=draft.substring(0,cursor-1)+draft.substring(cursor);cursor--;}return true;}
        if(key==261){if(cursor<draft.length())draft=draft.substring(0,cursor)+draft.substring(cursor+1);return true;}
        if(key==257){insert("\n");return true;}if(key==263){cursor=Math.max(0,cursor-1);return true;}if(key==262){cursor=Math.min(draft.length(),cursor+1);return true;}
        if(key==265){scroll+=3;return true;}if(key==264){scroll=Math.max(0,scroll-3);return true;}
        if(key==86&&(mods&2)!=0){insert(Minecraft.getInstance().keyboardHandler.getClipboard());return true;}
        if(key==67&&(mods&2)!=0){Minecraft.getInstance().keyboardHandler.setClipboard(draft);return true;}return false;
    }
    public boolean caractere(char c,int mods){if(Character.isISOControl(c)||Character.isSurrogate(c))return false;if(mode==7){if(fileName.length()<40)fileName+=c;return true;}if(mode==2){insert(String.valueOf(c));return true;}if(mode==3){if(idea.length()<240)idea+=c;return true;}return false;}
}
