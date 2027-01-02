package peaceful;

import com.google.gson.*;
import net.minecraft.resource.Resource;
import net.minecraft.resource.ResourceManager;
import net.minecraft.util.Identifier;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.*;

/** Somente o pacote ativo. Nenhum download, gravação ou alteração de pilhas. */
public final class BladeResources {
    private static final Set<String> PATHS=Set.of(
        "models/item/wooden_sword.json","models/item/stone_sword.json",
        "models/item/iron_sword.json","models/item/golden_sword.json",
        "models/item/diamond_sword.json","models/item/netherite_sword.json");
    private static final ThreadLocal<Boolean> READING=new ThreadLocal<>();
    public static boolean sword(Identifier id){
        return "minecraft".equals(id.getNamespace())&&PATHS.contains(id.getPath());
    }
    private static JsonObject json(Resource file) throws IOException {
        try(InputStream input=file.getInputStream()){
            byte[] b=input.readNBytes(1048577);
            if(b.length>1048576)throw new IOException("Modelo grande");
            return JsonParser.parseString(new String(b,StandardCharsets.UTF_8)).getAsJsonObject();
        }
    }
    private static boolean exists(ResourceManager rm,String name){
        int i=name.indexOf(':');
        Identifier id=Identifier.of(name.substring(0,i),"models/"+name.substring(i+1)+".json");
        return rm.getResource(id).isPresent();
    }
    public static Resource convert(ResourceManager rm,Identifier id,Resource original){
        if(!sword(id)||READING.get()!=null)return original;
        READING.set(true);
        try{
            String path=id.getPath();
            var item=rm.getResource(Identifier.of("minecraft","items/"+path.substring("models/item/".length())));
            if(item.isEmpty())return original;
            String self="minecraft:"+path.substring(7,path.length()-5);
            var fixed=BladeRules.adapt(json(original),json(item.get()),self,name->exists(rm,name));
            if(fixed==null)return original;
            byte[] data=fixed.toString().getBytes(StandardCharsets.UTF_8);
            return new Resource(original.getPack(),()->new ByteArrayInputStream(data));
        }catch(IOException|RuntimeException|StackOverflowError malformed){
            return original;
        }finally{READING.remove();}
    }
    public static Map<Identifier,Resource> adaptAll(ResourceManager rm, Map<Identifier,Resource> files){
        Map<Identifier,Resource> result=files;
        for(String path:PATHS){
            Identifier id=Identifier.of("minecraft",path);
            Resource old=files.get(id);if(old==null)continue;
            Resource replacement=convert(rm,id,old);
            if(old==replacement)continue;
            if(result==files)result=new LinkedHashMap<>(files);
            result.put(id,replacement);
        }
        return result;
    }
}
