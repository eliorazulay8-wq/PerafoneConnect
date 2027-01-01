package com.perafone.calls;
import java.util.*;
import com.google.gson.*;
public class StoreRulesTest {
    static void check(boolean b){if(!b)throw new AssertionError();}
    static void rejects(String code){try{PeraScript.parse(code);throw new AssertionError("Accepted invalid script");}catch(IllegalArgumentException expected){}}
    public static void main(String[] args){
        for(String code:PeraScript.TEMPLATES)check(!PeraScript.parse(code).name().isEmpty());
        var p=PeraScript.parse(PeraScript.COUNTER);check(p.kind()==PeraScript.Kind.APP&&p.buttons().size()==3&&p.buttons().get(0).amount()==1);
        check(PeraScript.parse(PeraScript.QUIZ).quiz().size()==2);
        check(PeraScript.parse(PeraScript.TAP).seconds()==20&&PeraScript.add(9999,10)==9999);
        rejects("app Unsafe\nexec del");rejects("app Unsafe\njava System.exit(0)");rejects("app Unsafe\nbutton Run|shell cmd");rejects("app Bad\ngame tap 0");rejects("app Quiz\ngame quiz");rejects("app Quiz\ngame quiz\nquestion Q|A|B|C|4");rejects("app X\ntext "+"a".repeat(1800));rejects("app Test\n//\u0000");
        check(PeraScript.generated("```txt\n"+PeraScript.TAP+"\n```").equals(PeraScript.TAP));
        StoreRegistry r=new StoreRegistry();r.seed();UUID a=UUID.randomUUID(),b=UUID.randomUUID();
        check(r.list(a,false).size()==PeraScript.TEMPLATES.length);
        var app=r.create(a,"A",PeraScript.COUNTER);check(r.installed(a,app.id())&&!r.visible(b,app)&&!r.install(b,app.id())&&!r.publish(b,app.id()));
        check(r.publish(a,app.id())&&r.list(b,false).size()==PeraScript.TEMPLATES.length+1);
        var published=r.apps.get(app.id());check(r.visible(b,published)&&!r.canOpen(b,published)&&r.install(b,app.id())&&r.canOpen(b,published));
        check(!r.delete(b,app.id())&&r.remove(b,app.id())&&!r.canOpen(b,published));
        check(r.install(b,app.id())&&r.delete(a,app.id())&&!r.installed(b,app.id())&&!r.apps.containsKey(app.id()));
        for(int i=0;i<StoreRegistry.MAX_OWN;i++)r.create(a,"A",PeraScript.COUNTER);
        try{r.create(a,"A",PeraScript.COUNTER);throw new AssertionError();}catch(IllegalArgumentException expected){}
        var req=JsonParser.parseString(AiApi.requestBody(List.of(new AiApi.Turn("user","Make a mining game")),PeraScript.AI_INSTRUCTIONS)).getAsJsonObject();
        check(req.get("model").getAsString().equals("gpt-6.2-sol")&&req.getAsJsonObject("reasoning").get("effort").getAsString().equals("high")&&req.get("instructions").getAsString().contains("PeraScript"));
        System.out.println("PeraScript parser, templates, safety bounds, AI code validation, store ownership, private/public install, uninstall/delete and creation cap passed.");
    }
}
