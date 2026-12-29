package peaceful;
import java.nio.file.*;
import net.minecraft.util.Identifier;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.texture.NativeImage;
import net.minecraft.client.texture.NativeImageBackedTexture;
import net.fabricmc.loader.api.FabricLoader;

public final class CapeLocal {
    private static final Path DIR=FabricLoader.getInstance().getConfigDir().resolve("peaceful-capas");
    private static final Identifier CUSTOM=Identifier.of("peaceful","dynamic/cape");
    private static final Identifier DARK=Identifier.of("peaceful","textures/capes/preta.png");
    private static final Identifier LIGHT=Identifier.of("peaceful","textures/capes/branca.png");
    private static boolean loaded;
    private static String last="";
    static void folder(){
        try{Files.createDirectories(DIR);net.minecraft.util.Util.getOperatingSystem().open(DIR.toFile());}
        catch(Exception e){Pulse.message("Pasta indisponível");}
    }
    static String reload(){
        loaded=false;
        Path f=DIR.resolve("cape.png");
        try{
            if(!Files.isRegularFile(f)||Files.size(f)>2097152)return "Use cape.png de 64 × 32";
            byte[] b=Files.readAllBytes(f);
            var header=java.nio.ByteBuffer.wrap(b);
            int w=header.getInt(16),h=header.getInt(20);
            if(header.getLong(0)!=0x89504e470d0a1a0aL||w<64||w>1024||w%64!=0||h*2!=w)return "Use cape.png de 64 × 32";
            upload(CUSTOM,b);loaded=true;
            return "Capa carregada";
        }catch(Exception e){return "PNG inválido";}
    }
    static void upload(Identifier id,byte[] bytes)throws Exception{
        NativeImage image=NativeImage.read(new java.io.ByteArrayInputStream(bytes));
        MinecraftClient.getInstance().getTextureManager().registerTexture(id,new NativeImageBackedTexture(image));
    }
    static void tick(){
        String opt=Module.CAPESTUDIO.active()?Module.CAPESTUDIO.get("cape"):"";
        if(!opt.equals(last)){last=opt;if(opt.equals("personalizada"))Pulse.message(reload());}
    }
    public static Identifier get(){
        if(!Module.CAPESTUDIO.active())return null;
        return switch(Module.CAPESTUDIO.get("cape")){
            case "preta" -> DARK;
            case "branca" -> LIGHT;
            default -> loaded?CUSTOM:null;
        };
    }
}