package com.perafone.calls;

import com.google.gson.*;
import java.net.URI;
import java.net.http.*;
import java.time.Duration;
import java.util.*;
import java.util.concurrent.CompletableFuture;

/** Text-only OpenAI Responses API. No tools, no fallback model and no network access until asked. */
final class AiApi {
    static final String MODEL="gpt-6.2-sol", EFFORT="high";
    static final int MAX_OUTPUT=4096, MAX_TEXT=5000;
    private static final URI ENDPOINT=URI.create("https://api.openai.com/v1/responses");
    record Turn(String role,String text){}
    record Result(String text,String error){}
    private static final HttpClient HTTP=HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(15))
        .followRedirects(HttpClient.Redirect.NEVER).build();
    static String requestBody(List<Turn> turns){return requestBody(turns,null);}
    static String requestBody(List<Turn> turns,String customInstructions){return requestBody(turns,customInstructions,false);}
    static String requestBody(List<Turn> turns,String customInstructions,boolean release){
        JsonObject root=new JsonObject();root.addProperty("model",MODEL);
        JsonObject reasoning=new JsonObject();reasoning.addProperty("effort",EFFORT);root.add("reasoning",reasoning);
        root.addProperty("store",false);root.addProperty("max_output_tokens",release?12000:MAX_OUTPUT);
        root.addProperty("instructions",customInstructions!=null?customInstructions:"You are a helpful text assistant inside a Minecraft phone app. Answer the user's request accurately and concisely in plain text suitable for a small display. Do not imply you can control Minecraft, see the game, browse, or access files. Never reveal hidden reasoning; give a useful concise explanation instead.");
        JsonArray input=new JsonArray();for(Turn turn:turns){JsonObject item=new JsonObject();item.addProperty("role",turn.role());item.addProperty("content",turn.text());input.add(item);}root.add("input",input);
        return root.toString();
    }
    static CompletableFuture<Result> ask(String key,List<Turn> turns){return ask(key,turns,null);}
    static CompletableFuture<Result> ask(String key,List<Turn> turns,String instructions){return ask(key,turns,instructions,false);}
    static CompletableFuture<Result> ask(String key,List<Turn> turns,String instructions,boolean release){
        try{
            var req=HttpRequest.newBuilder(ENDPOINT).timeout(Duration.ofSeconds(150)).header("Authorization","Bearer "+key)
                .header("Content-Type","application/json").POST(HttpRequest.BodyPublishers.ofString(requestBody(turns,instructions,release))).build();
            return HTTP.sendAsync(req,HttpResponse.BodyHandlers.ofString()).handle((r,e)->e!=null
                ?new Result("","Connection failed or request timed out. Try again later."):parse(r.statusCode(),r.body(),release));
        }catch(RuntimeException e){return CompletableFuture.completedFuture(new Result("","Invalid API configuration."));}
    }
    static Result parse(int code,String body){return parse(code,body,false);}
    static Result parse(int code,String body,boolean release){
        if(code!=200)return new Result("",switch(code){
            case 401,403->"API key or model access denied.";
            case 429->"API rate limit or billing quota reached.";
            case 400,404->"Model or API request unavailable. Check account access.";
            default->"OpenAI API error ("+code+"). Try again later.";
        });
        try{
            JsonObject root=JsonParser.parseString(body).getAsJsonObject();
            StringBuilder text=new StringBuilder();
            if(!root.has("output")||!root.get("output").isJsonArray())return new Result("","No response text returned.");
            for(JsonElement item:root.getAsJsonArray("output")){
                if(!item.isJsonObject())continue;JsonObject msg=item.getAsJsonObject();
                if(!"message".equals(get(msg,"type"))||!msg.has("content")||!msg.get("content").isJsonArray())continue;
                for(JsonElement entry:msg.getAsJsonArray("content")){
                    if(!entry.isJsonObject())continue;JsonObject c=entry.getAsJsonObject();String kind=get(c,"type");
                    String part="output_text".equals(kind)?get(c,"text"):"refusal".equals(kind)?get(c,"refusal"):"";
                    if(!part.isEmpty()){if(text.length()>0)text.append('\n');text.append(part);}
                }
            }
            if(text.toString().isBlank())return new Result("","No visible answer. The model may have reached its token limit.");
            String visible=text.toString().replace("\r","").replace("\u0000","");
            if(release&&(visible.length()>PeraOsPackage.MAX_WIRE||"incomplete".equals(get(root,"status"))))return new Result("","Incomplete or oversized package; ask for a smaller release.");
            if(!release&&visible.length()>MAX_TEXT)visible=visible.substring(0,MAX_TEXT-30)+"\n[Answer shortened for phone]";
            if("incomplete".equals(get(root,"status")))visible+="\n[Response incomplete]";
            return new Result(visible,"");
        }catch(RuntimeException e){return new Result("","Unable to read the API response.");}
    }
    private static String get(JsonObject o,String key){JsonElement e=o.get(key);return e!=null&&e.isJsonPrimitive()?e.getAsString():"";}
}
