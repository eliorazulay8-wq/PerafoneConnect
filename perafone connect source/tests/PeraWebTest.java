package com.perafone.calls;
import com.google.gson.*;
import com.sun.net.httpserver.*;
import java.net.*;
import java.net.http.*;
import java.nio.file.*;
import java.nio.charset.StandardCharsets;
public final class PeraWebTest{
 static void check(boolean b,String s){if(!b)throw new AssertionError(s);}
 static void response(HttpExchange e,String content)throws java.io.IOException{byte[] b=content.getBytes(StandardCharsets.UTF_8);e.sendResponseHeaders(200,b.length);try(var o=e.getResponseBody()){o.write(b);}}
 public static void main(String[] args)throws Exception{
  var fake=HttpServer.create(new InetSocketAddress("127.0.0.1",0),0);
  fake.createContext("/api/tags",e->response(e,"{\"models\":[{\"name\":\"test:7b\"},{\"name\":\"test:cloud\"}]}"));
  fake.createContext("/api/chat",e->{var q=JsonParser.parseString(new String(e.getRequestBody().readAllBytes(),StandardCharsets.UTF_8)).getAsJsonObject();check(!q.get("stream").getAsBoolean(),"nonstreaming");check(e.getRequestHeaders().getFirst("Authorization")==null,"no key");String prompt=q.getAsJsonArray("messages").get(1).getAsJsonObject().get("content").getAsString();String answer=switch(prompt){case "update"->"{\"format\":\"peraos-1\",\"version\":\"2.1\",\"notes\":\"New theme\",\"accent\":2653033,\"script\":\"\"}";case "app"->"app Counter\ncolor #287B69\ntext Count items.\ncounter 0\nbutton Add|add 1";case "bad"->"invalid code";default->"Hello";};var m=new JsonObject();m.addProperty("content",answer);var out=new JsonObject();out.add("message",m);response(e,out.toString());});
  fake.start();Path game=Files.createTempDirectory("pera-web-test");
  try(var web=new PeraWebServer(game,new OllamaLocalApi(URI.create("http://127.0.0.1:"+fake.getAddress().getPort())))){
   var uri=web.uri();String origin="http://"+uri.getAuthority();var client=HttpClient.newHttpClient();
   var html=client.send(HttpRequest.newBuilder(uri).GET().build(),HttpResponse.BodyHandlers.ofString());check(html.statusCode()==200&&html.body().contains("No API key"),"HTML");
   check(html.headers().firstValue("Content-Security-Policy").isPresent(),"CSP");
   check(client.send(HttpRequest.newBuilder(uri.resolve("studio.js")).GET().build(),HttpResponse.BodyHandlers.ofString()).statusCode()==200,"JS");
   check(client.send(HttpRequest.newBuilder(URI.create(origin+"/")).GET().build(),HttpResponse.BodyHandlers.ofString()).statusCode()==404,"session prefix");
   check(post(client,uri,"api/models","{}","https://example.com").statusCode()==403,"foreign origin rejected");
   var models=post(client,uri,"api/models","{}",origin);check(models.statusCode()==200&&models.body().contains("test:7b")&&!models.body().contains("cloud"),"models");
   for(String mode:new String[]{"chat","os","app"}){
    String prompt=mode.equals("os")?"update":mode;
    var chat=post(client,uri,"api/chat",request(mode,prompt),origin);check(chat.statusCode()==200,"chat "+mode+" "+chat.body());
    if(!mode.equals("chat")){var result=JsonParser.parseString(chat.body()).getAsJsonObject();var save=post(client,uri,"api/save",result.toString(),origin);check(save.statusCode()==200,"saved "+mode+" "+save.body());}
   }
   check(post(client,uri,"api/chat",request("app","bad"),origin).statusCode()==400,"invalid script rejected");
   check(PeraOsPackage.files(game).size()==1,"os file");check(PeraFiles.list(PeraFiles.root(game)).size()==1,"app file");
   System.out.println("Local website, model list, chat, both package formats, saves, and origin checks passed.");
  }finally{fake.stop(0);}
 }
 static String request(String mode,String prompt){var msg=new JsonObject();msg.addProperty("role","user");msg.addProperty("content",prompt);var hist=new JsonArray();hist.add(msg);var q=new JsonObject();q.add("history",hist);q.addProperty("mode",mode);q.addProperty("model","test:7b");return q.toString();}
 static HttpResponse<String> post(HttpClient c,URI u,String path,String body,String origin)throws Exception{return c.send(HttpRequest.newBuilder(u.resolve(path)).header("Content-Type","application/json").header("Origin",origin).POST(HttpRequest.BodyPublishers.ofString(body)).build(),HttpResponse.BodyHandlers.ofString());}
}
