package com.perafone.calls;
import com.google.gson.*;
import com.sun.net.httpserver.*;
import java.io.*;
import java.net.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.security.SecureRandom;
import java.util.*;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicBoolean;

/** Local-only browser studio. No credentials, external assets, arbitrary file paths or execution. */
final class PeraWebServer implements AutoCloseable {
    private static PeraWebServer active;
    private final HttpServer server;private final ExecutorService workers;
    private final String prefix,origin;private final Path game;private final OllamaLocalApi ollama;
    private final AtomicBoolean busy=new AtomicBoolean();
    static synchronized URI open(Path game)throws IOException{
        if(active==null)active=new PeraWebServer(game,new OllamaLocalApi());
        return active.uri();
    }
    PeraWebServer(Path game,OllamaLocalApi ollama)throws IOException{
        this.game=game;this.ollama=ollama;
        byte[] token=new byte[24];new SecureRandom().nextBytes(token);prefix="/"+Base64.getUrlEncoder().withoutPadding().encodeToString(token)+"/";
        server=HttpServer.create(new InetSocketAddress(InetAddress.getByName("127.0.0.1"),0),16);
        origin="http://127.0.0.1:"+server.getAddress().getPort();
        workers=Executors.newFixedThreadPool(4,r->{Thread t=new Thread(r,"Pera Web AI");t.setDaemon(true);return t;});
        server.setExecutor(workers);server.createContext("/",this::handle);
        Thread starter=new Thread(server::start,"Pera Web start");starter.setDaemon(true);starter.start();
        try{starter.join();}catch(InterruptedException e){Thread.currentThread().interrupt();close();throw new IOException("Web startup interrupted");}
    }
    URI uri(){return URI.create(origin+prefix);}
    @Override public void close(){server.stop(0);workers.shutdownNow();}
    private static void reply(HttpExchange e,int status,String type,byte[] data)throws IOException{
        e.getResponseHeaders().set("Content-Type",type);e.sendResponseHeaders(status,data.length);try(var out=e.getResponseBody()){out.write(data);}
    }
    private static void json(HttpExchange e,int status,JsonObject data)throws IOException{reply(e,status,"application/json; charset=utf-8",data.toString().getBytes(StandardCharsets.UTF_8));}
    private static void error(HttpExchange e,int status,String reason)throws IOException{JsonObject j=new JsonObject();j.addProperty("error",reason);json(e,status,j);}
    private static JsonObject read(HttpExchange e)throws IOException{
        if(!Objects.toString(e.getRequestHeaders().getFirst("Content-Type"),"").startsWith("application/json"))throw new IllegalArgumentException("JSON required.");
        byte[] data=e.getRequestBody().readNBytes(65537);if(data.length>65536)throw new IllegalArgumentException("Request too large.");
        return JsonParser.parseString(new String(data,StandardCharsets.UTF_8)).getAsJsonObject();
    }
    private static String string(JsonObject j,String key,int max){var v=j.get(key);if(v==null||!v.isJsonPrimitive()||!v.getAsJsonPrimitive().isString())throw new IllegalArgumentException("Invalid "+key);String s=v.getAsString();if(s.length()>max)throw new IllegalArgumentException(key+" too long");return s;}
    private void handle(HttpExchange e)throws IOException{
        try{
            var headers=e.getResponseHeaders();headers.set("Cache-Control","no-store");headers.set("Referrer-Policy","no-referrer");headers.set("X-Content-Type-Options","nosniff");headers.set("X-Frame-Options","DENY");headers.set("Content-Security-Policy","default-src 'none'; script-src 'self'; style-src 'self'; connect-src 'self'; base-uri 'none'; frame-ancestors 'none'; form-action 'none'");
            String path=e.getRequestURI().getRawPath(),method=e.getRequestMethod();
            if(!origin.substring(7).equals(e.getRequestHeaders().getFirst("Host"))||!path.startsWith(prefix)){error(e,404,"Not found");return;}
            String route=path.substring(prefix.length());
            if(method.equals("GET")&&(route.isEmpty()||route.equals("studio.css")||route.equals("studio.js"))){
                String file=route.isEmpty()?"index.html":route;String type=route.isEmpty()?"text/html":route.endsWith(".css")?"text/css":"text/javascript";
                try(var in=getClass().getResourceAsStream("/assets/perafone_calls/web/"+file)){if(in==null){error(e,404,"Missing web asset");return;}reply(e,200,type+"; charset=utf-8",in.readAllBytes());}return;
            }
            if(!method.equals("POST")||!origin.equals(e.getRequestHeaders().getFirst("Origin"))){error(e,403,"Same-origin POST required");return;}
            if(route.equals("api/models")){JsonObject result=new JsonObject();JsonArray list=new JsonArray();for(String s:ollama.models())list.add(s);result.add("models",list);json(e,200,result);return;}
            if(route.equals("api/chat")){
                if(!busy.compareAndSet(false,true)){error(e,429,"A model is already generating.");return;}
                try{
                    JsonObject query=read(e);String mode=string(query,"mode",8),model=string(query,"model",128);
                    if(!Set.of("chat","os","app").contains(mode))throw new IllegalArgumentException("Unknown mode");
                    JsonArray history=query.getAsJsonArray("history");if(history==null||history.isEmpty()||history.size()>10)throw new IllegalArgumentException("Conversation must contain 1-10 messages.");
                    JsonArray safe=new JsonArray();int length=0;
                    for(var turn:history){var o=turn.getAsJsonObject();String role=string(o,"role",12),content=string(o,"content",12000);length+=content.length();if(!Set.of("user","assistant").contains(role)||length>24000)throw new IllegalArgumentException("Conversation too long or invalid.");JsonObject item=new JsonObject();item.addProperty("role",role);item.addProperty("content",content);safe.add(item);}
                    String answer=ollama.chat(model,mode,safe);JsonObject out=new JsonObject();out.addProperty("mode",mode);
                    if(mode.equals("os")){var release=PeraOsAi.decode(answer);out.addProperty("text","Validated PeraOS "+release.version()+" draft. "+release.notes());out.addProperty("file",PeraOsPackage.encode(release));}
                    else if(mode.equals("app")){String code=PeraScript.generated(answer);out.addProperty("text","Validated PeraScript draft: "+PeraScript.parse(code).name());out.addProperty("file",code);}
                    else out.addProperty("text",answer);
                    json(e,200,out);
                }finally{busy.set(false);}return;
            }
            if(route.equals("api/save")){
                var query=read(e);String mode=string(query,"mode",8),file=string(query,"file",24000);String name;
                if(mode.equals("os"))name=PeraOsAi.save(game,PeraOsAi.decode(file)).getFileName().toString();
                else if(mode.equals("app")){String code=PeraScript.generated(file);name="PeraApp-"+UUID.randomUUID().toString().substring(0,8)+".pera";PeraFiles.save(PeraFiles.root(game),name,code);}
                else throw new IllegalArgumentException("No package to save");
                JsonObject result=new JsonObject();result.addProperty("filename",name);json(e,200,result);return;
            }
            error(e,404,"Not found");
        }catch(IllegalArgumentException|IllegalStateException|JsonParseException ex){error(e,400,"Invalid request or generated package. "+Objects.toString(ex.getMessage(),""));}
        catch(InterruptedException ex){Thread.currentThread().interrupt();error(e,503,"Request interrupted.");}
        catch(Exception ex){error(e,503,"Local request failed. Make sure Ollama is running with an installed model, or check Minecraft folder access.");}
        finally{e.close();}
    }
}
