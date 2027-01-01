package com.perafone.calls;
import com.google.gson.*;
import java.nio.file.*;
import java.util.*;
public class PeraOsAiTest {
 static void check(boolean b,String msg){if(!b)throw new AssertionError(msg);}
 static void reject(Runnable r){try{r.run();throw new AssertionError("invalid accepted");}catch(IllegalArgumentException expected){}}
 public static void main(String[] args)throws Exception{
    Path a=Files.createTempDirectory("pera-ai-config"),b=Files.createTempDirectory("pera-ai-other");
    String dummy="sk-test-local-only-000000000000";
    try{
       check(LocalAiSettings.key(a).isEmpty(),"initial key absent");
       LocalAiSettings.save(a,dummy,false);check(LocalAiSettings.key(a).equals(dummy)&&!Files.exists(LocalAiSettings.file(a)),"session-only, no file");
       LocalAiSettings.save(a,dummy,true);check(Files.readString(LocalAiSettings.file(a)).equals(dummy),"optional saved key");
       check(LocalAiSettings.key(b).isEmpty()&&LocalAiSettings.key(a).equals(dummy),"separate instance and reload");
       LocalAiSettings.clear(a);check(LocalAiSettings.key(a).isEmpty()&&!Files.exists(LocalAiSettings.file(a)),"remove saved key");
       var body=JsonParser.parseString(AiApi.requestBody(List.of(new AiApi.Turn("user","Add a utility")),PeraOsAi.BUILD,true)).getAsJsonObject();
       check(body.get("model").getAsString().equals("gpt-6.2-sol")&&body.getAsJsonObject("reasoning").get("effort").getAsString().equals("high")&&body.get("max_output_tokens").getAsInt()==12000,"package request profile");
       check(!body.toString().contains(dummy)&&!body.has("tools")&&!body.get("store").getAsBoolean(),"no key in request body");
       PeraOsRelease example=PeraOsPackage.read(Path.of(args[0]));
       String wire=PeraOsPackage.encode(example);
       JsonObject response=new JsonObject();response.addProperty("status","completed");JsonArray output=new JsonArray(),content=new JsonArray();JsonObject msg=new JsonObject(),part=new JsonObject();
       msg.addProperty("type","message");part.addProperty("type","output_text");part.addProperty("text",wire);content.add(part);msg.add("content",content);output.add(msg);response.add("output",output);
       var result=AiApi.parse(200,response.toString(),true);check(result.error().isEmpty(),"mock AI result");
       var release=PeraOsAi.decode(result.text());check(PeraOsPackage.sameContents(example,release),"AI draft validated");
       Path first=PeraOsAi.save(a,release),second=PeraOsAi.save(a,release);check(!first.equals(second)&&PeraOsPackage.sameContents(PeraOsPackage.read(first),release),"save without overwrite");
       reject(()->PeraOsAi.decode("{\"format\":\"peraos-1\",\"version\":\"3.0\",\"notes\":\"\",\"accent\":0,\"script\":\"import java.lang.Runtime;\"}"));
       response.addProperty("status","incomplete");check(!AiApi.parse(200,response.toString(),true).error().isEmpty(),"no partial packages");
       check(!AiApi.parse(401,"secret details",true).error().contains("secret details"),"errors redact body");
    }finally{for(Path p:List.of(a,b))try(var paths=Files.walk(p)){for(Path q:paths.sorted(Comparator.reverseOrder()).toList())Files.deleteIfExists(q);}}
    System.out.println("Local key lifecycle, request profile, mocked AI response/validation, safe file creation, invalid package and incomplete response rejection passed (no API calls).");
 }
}
