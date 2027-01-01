package com.perafone.calls;
import java.util.*;
import com.google.gson.*;
public class AiApiTest {
    static void check(boolean b){if(!b)throw new AssertionError();}
    public static void main(String[] args){
        var turns=List.of(new AiApi.Turn("user","What is 2+2?\n\"quoted\""),new AiApi.Turn("assistant","4"),new AiApi.Turn("user","And 5?"));
        JsonObject req=JsonParser.parseString(AiApi.requestBody(turns)).getAsJsonObject();
        check(req.get("model").getAsString().equals("gpt-6.2-sol"));
        check(req.getAsJsonObject("reasoning").get("effort").getAsString().equals("high"));
        check(!req.get("store").getAsBoolean()&&req.get("max_output_tokens").getAsInt()==4096&&!req.has("tools"));
        check(req.getAsJsonArray("input").size()==3&&req.getAsJsonArray("input").get(0).getAsJsonObject().get("content").getAsString().equals(turns.getFirst().text()));
        var result=AiApi.parse(200,"{\"status\":\"completed\",\"output\":[{\"type\":\"reasoning\",\"summary\":[{\"text\":\"hidden\"}]},{\"type\":\"message\",\"content\":[{\"type\":\"output_text\",\"text\":\"Nine.\"}]}]}");
        check(result.text().equals("Nine.")&&result.error().isEmpty());
        check(AiApi.parse(429,"{}").error().contains("quota"));
        check(AiApi.parse(401,"credential details").text().isEmpty());
        check(!AiApi.parse(200,"{}").error().isEmpty()&&!AiApi.parse(200,"invalid JSON").error().isEmpty());
        check(AiApi.parse(200,"{\"status\":\"incomplete\",\"output\":[{\"type\":\"message\",\"content\":[{\"type\":\"output_text\",\"text\":\"partial\"}]}]}").text().contains("incomplete"));
        System.out.println("GPT-6.2 Sol High request schema, JSON escaping, output-only parsing, partial response and error handling passed; no external request.");
    }
}
