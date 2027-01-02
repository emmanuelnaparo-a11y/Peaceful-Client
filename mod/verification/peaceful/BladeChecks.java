package peaceful;

import com.google.gson.*;
import java.util.*;

public final class BladeChecks {
    static final String BASE="minecraft:item/diamond_sword";
    static final Set<String> assets=Set.of("demo:item/solar","demo:item/luna");
    static JsonObject parse(String text){return JsonParser.parseString(text).getAsJsonObject();}
    static JsonObject load(JsonObject base,JsonObject item){return BladeRules.adapt(base,item,BASE,assets::contains);}
    static void check(boolean b){if(!b)throw new AssertionError("BladeRules");}
    static String resolve(JsonObject baked,int data) {
        String selected=BASE;
        for(var node:baked.getAsJsonArray("overrides")){
            var r=node.getAsJsonObject();
            if(data>=r.getAsJsonObject("predicate").get("custom_model_data").getAsInt())
                selected=r.get("model").getAsString();
        }
        return selected;
    }
    public static void main(String[] args){
        var base=parse("{\"parent\":\"item/handheld\",\"textures\":{\"layer0\":\"item/diamond_sword\"}}");
        var pack=parse("""
            {"model":{"type":"minecraft:range_dispatch","property":"minecraft:custom_model_data",
            "fallback":{"type":"minecraft:model","model":"minecraft:item/diamond_sword"},
            "entries":[{"threshold":92,"model":{"type":"model","model":"demo:item/luna"}},
                       {"threshold":91,"model":{"type":"model","model":"demo:item/solar"}},
                       {"threshold":93,"model":{"type":"model","model":"item/diamond_sword"}}]}}
            """);
        var output=load(base,pack);
        check(!base.has("overrides")&&output.has("textures"));
        check(resolve(output,90).equals(BASE));
        check(resolve(output,91).equals("demo:item/solar"));
        check(resolve(output,92).equals("demo:item/luna"));
        check(resolve(output,93).equals(BASE));
        check(load(output,pack)==null);
        check(load(base,new JsonObject())==null);
        check(BladeRules.adapt(base,pack,BASE,name->false)==null);
        var node=pack.getAsJsonObject("model");
        node.addProperty("index",1);check(load(base,pack)==null);
        node.addProperty("index",0);node.addProperty("scale",.5);
        check(resolve(load(base,pack),182).equals("demo:item/solar"));
        node.addProperty("type","select");check(load(base,pack)==null);
        node.addProperty("type","model");node.addProperty("model","demo:item/luna");
        check(load(base,pack).get("parent").getAsString().equals("demo:item/luna"));
        node.addProperty("model","demo:../attack");check(BladeRules.adapt(base,pack,BASE,x->true)==null);
        System.out.println("Peaceful: sword pack rules OK");
    }
}
