package peaceful;

import com.google.gson.*;
import java.util.*;
import java.util.function.Predicate;
import java.util.regex.Pattern;

/** Traduz apenas seletores que o predicado numérico antigo consegue representar. */
public final class BladeRules {
    private static final Pattern ID=Pattern.compile("[a-z0-9_.-]+:[a-z0-9_.-]+(/[a-z0-9_.-]+)*");
    private static String key(JsonObject o,String k) {
        if (!o.has(k)||!o.get(k).isJsonPrimitive()||!o.getAsJsonPrimitive(k).isString()) return "";
        String s=o.get(k).getAsString();
        return s.startsWith("minecraft:")?s.substring(10):s;
    }
    private static String model(JsonObject node) {
        if(node==null||!"model".equals(key(node,"type")))return null;
        String name=key(node,"model");
        if(name.indexOf(':')<0)name="minecraft:"+name;
        if(name.length()>250||name.contains("..")||name.contains("/./")||!ID.matcher(name).matches())return null;
        return name;
    }
    private static double number(JsonObject o,String name,double def) {
        if(!o.has(name))return def;
        var n=o.getAsJsonPrimitive(name);
        return n.isNumber()?n.getAsDouble():Double.NaN;
    }
    /** null mantém o recurso original. Nunca altera o JSON recebido. */
    public static JsonObject adapt(JsonObject legacy,JsonObject item,String self,Predicate<String> exists) {
        try {
            if(legacy.has("overrides")&&legacy.getAsJsonArray("overrides").size()>0)return null;
            JsonObject node=item.getAsJsonObject("model");
            if(node==null)return null;
            String direct=model(node);
            if(direct!=null){
                if(self.equals(direct)||!exists.test(direct))return null;
                JsonObject alias=new JsonObject();alias.addProperty("parent",direct);return alias;
            }
            if(!"range_dispatch".equals(key(node,"type"))||!"custom_model_data".equals(key(node,"property"))
                    ||number(node,"index",0)!=0)return null;
            double scale=number(node,"scale",1);
            if(!Double.isFinite(scale)||scale<=0)return null;
            JsonArray entries=node.getAsJsonArray("entries");
            if(entries==null||entries.size()==0||entries.size()>2048)return null;
            String fallback=model(node.getAsJsonObject("fallback"));
            if(node.has("fallback")&&fallback==null)return null;
            TreeMap<Integer,String> rules=new TreeMap<>();
            Map<String,Boolean> checked=new HashMap<>();
            for(JsonElement el:entries){
                JsonObject row=el.getAsJsonObject();
                double t=Math.ceil(number(row,"threshold",Double.NaN)/scale);
                if(!Double.isFinite(t)||t<0||t>16777216)return null;
                String target=model(row.getAsJsonObject("model"));
                if(target==null||rules.put((int)t,target)!=null)return null;
                if(!target.equals(self)&&!checked.computeIfAbsent(target,exists::test))return null;
            }
            JsonObject result=legacy.deepCopy();
            if(fallback!=null&&!fallback.equals(self)){
                if(!exists.test(fallback))return null;
                result=new JsonObject();result.addProperty("parent",fallback);
            }
            JsonArray out=new JsonArray();
            for(var e:rules.entrySet()){
                JsonObject rule=new JsonObject(),predicate=new JsonObject();
                predicate.addProperty("custom_model_data",e.getKey());
                rule.add("predicate",predicate);rule.addProperty("model",e.getValue());out.add(rule);
            }
            result.add("overrides",out);
            return result;
        }catch(RuntimeException invalid){return null;}
    }
}
