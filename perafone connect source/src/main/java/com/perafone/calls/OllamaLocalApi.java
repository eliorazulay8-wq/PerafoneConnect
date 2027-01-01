package com.perafone.calls;
import com.google.gson.*;
import java.net.URI;
import java.net.http.*;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.io.*;
import java.util.*;

final class OllamaLocalApi {
    private final URI base;
    private final HttpClient client=HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(3)).followRedirects(HttpClient.Redirect.NEVER).build();
    OllamaLocalApi(){this(URI.create("http://127.0.0.1:11434"));}
    OllamaLocalApi(URI base){if(!"http".equals(base.getScheme())||!"127.0.0.1".equals(base.getHost())||base.getPort()<1||base.getUserInfo()!=null)throw new IllegalArgumentException("Loopback only");this.base=base;}
    private JsonObject request(String path,JsonObject body)throws IOException,InterruptedException {
        var builder=HttpRequest.newBuilder(base.resolve(path)).timeout(Duration.ofMinutes(5));
        if(body!=null)builder.header("Content-Type","application/json").POST(HttpRequest.BodyPublishers.ofString(body.toString()));
        var result=client.send(builder.build(),HttpResponse.BodyHandlers.ofInputStream());
        try(var in=result.body()){
            if(result.statusCode()!=200)throw new IOException("Ollama returned HTTP "+result.statusCode()+". Check the installed model.");
            byte[] bytes=in.readNBytes(262145);if(bytes.length>262144)throw new IOException("Ollama response too large");
            return JsonParser.parseString(new String(bytes,StandardCharsets.UTF_8)).getAsJsonObject();
        }
    }
    List<String> models() throws IOException,InterruptedException{
        List<String> models=new ArrayList<>();
        for(var entry:request("/api/tags",null).getAsJsonArray("models")){
            String name=entry.getAsJsonObject().get("name").getAsString();
            // Exclude explicit cloud models; local service only.
            if(name.matches("[A-Za-z0-9_.:/-]{1,128}")&&!name.toLowerCase(Locale.ROOT).contains("cloud")&&models.size()<100)models.add(name);
        }return models;
    }
    String chat(String model,String mode,JsonArray history)throws IOException,InterruptedException{
        if(!models().contains(model))throw new IllegalArgumentException("Select an installed local model.");
        JsonObject body=new JsonObject();body.addProperty("model",model);body.addProperty("stream",false);
        JsonObject opts=new JsonObject();opts.addProperty("num_predict",4096);opts.addProperty("num_ctx",8192);body.add("options",opts);
        JsonArray messages=new JsonArray();JsonObject system=new JsonObject();system.addProperty("role","system");
        system.addProperty("content",switch(mode){case "os"->PeraOsAi.BUILD;case "app"->PeraScript.AI_INSTRUCTIONS;default->PeraOsAi.CHAT+" You also help write original PeraScript apps and games."+" "+PeraScript.AI_INSTRUCTIONS.replace("Output one original PeraScript program, no markdown.","Explain code when asked.");});
        messages.add(system);for(var turn:history)messages.add(turn);
        if(mode.equals("os"))body.addProperty("format","json");
        body.add("messages",messages);
        JsonObject response=request("/api/chat",body);
        if(!mode.equals("chat")&&response.has("done_reason")&&"length".equals(response.get("done_reason").getAsString()))throw new IOException("Model output was cut off. Try a smaller request.");
        String answer=response.getAsJsonObject("message").get("content").getAsString();
        if(answer.isBlank()||answer.length()>24000)throw new IOException("Empty or oversized answer. Try again.");
        return answer;
    }
}
