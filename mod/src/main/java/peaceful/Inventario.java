package peaceful;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.texture.NativeImage;
import net.minecraft.client.texture.NativeImageBackedTexture;
import net.minecraft.util.Identifier;

/** Cor do fundo do inventário e dos baús: repinta as texturas quando a escolha muda. */
public final class Inventario {
    private static final String[] TELAS = {"anvil.png", "beacon.png", "blast_furnace.png", "brewing_stand.png", "cartography_table.png", "crafting_table.png", "creative_inventory/tab_inventory.png", "creative_inventory/tab_item_search.png", "creative_inventory/tab_items.png", "creative_inventory/tabs.png", "dispenser.png", "enchanting_table.png", "furnace.png", "generic_54.png", "grindstone.png", "hopper.png", "horse.png", "inventory.png", "legacy_smithing.png", "loom.png", "shulker_box.png", "smithing.png", "smoker.png", "stonecutter.png", "villager2.png"};
    private static String aplicada = "original";

    private static String escolha() { return Module.THEMES.active()?Module.THEMES.get("inv"):"original"; }
    private static String lastPhoto="";
    private static final java.io.File folder=net.fabricmc.loader.api.FabricLoader.getInstance().getConfigDir().resolve("peaceful").toFile();
    private static int ticks;
    static void watch(MinecraftClient mc){
        if(Module.INVPHOTO.active() && ++ticks%15==0) aplicar(mc);
    }
    private static final java.io.File chestFolder=new java.io.File(folder,"chests");
    static void openChest(){
        chestFolder.mkdirs();
        net.minecraft.util.Util.getOperatingSystem().open(chestFolder);
    }
    private static int chestSlot(int u,int v){
        int n=cell(u,v,7,17,9,6);
        if(n==0)n=cell(u,v,7,139,9,3);
        if(n==0)n=cell(u,v,7,197,9,1);
        return n;
    }
    private static java.io.File photo(java.io.File folder){
        var files=folder.listFiles(f -> {
            String n=f.getName().toLowerCase(java.util.Locale.ROOT);
            return f.isFile()&&!n.equals("elytra.png")&&!n.equals("cape.png")&&!n.equals("capa.png")
                    &&(n.endsWith(".png")||n.endsWith(".jpg")||n.endsWith(".jpeg"));
        });
        if(files==null)return null;
        return java.util.Arrays.stream(files).max(java.util.Comparator.comparingLong(java.io.File::lastModified)
            .thenComparing(java.io.File::getName)).orElse(null);
    }
    private static java.awt.image.BufferedImage crop(java.io.File f,int w,int h) throws Exception {
        if(f==null||f.length()>24000000)throw new java.io.IOException("Photo too large");
        try(var in=javax.imageio.ImageIO.createImageInputStream(f)){
            var reader=javax.imageio.ImageIO.getImageReaders(in).next();
            try{
                reader.setInput(in);
                int width=reader.getWidth(0),height=reader.getHeight(0);
                if((long)width*height>64000000)throw new java.io.IOException("Photo too large");
                var param=reader.getDefaultReadParam();
                int down=Math.max(1,Math.min(width/w,height/h)/2);
                param.setSourceSubsampling(down,down,0,0);
                var src=reader.read(0,param);
                double scale=Math.max((double)w/src.getWidth(),(double)h/src.getHeight());
                int sw=(int)Math.ceil(src.getWidth()*scale),sh=(int)Math.ceil(src.getHeight()*scale);
                var img=new java.awt.image.BufferedImage(w,h,java.awt.image.BufferedImage.TYPE_INT_RGB);
                var g=img.createGraphics();
                g.setRenderingHint(java.awt.RenderingHints.KEY_INTERPOLATION,java.awt.RenderingHints.VALUE_INTERPOLATION_BICUBIC);
                g.drawImage(src,(w-sw)/2,(h-sh)/2,sw,sh,null);g.dispose();
                return img;
            }finally{reader.dispose();}
        }
    }
    static int edge(){if(Theme.global())return 0xff000000|Theme.rgb();return java.awt.Color.HSBtoRGB(Module.INVPHOTO.number("hue")/360f,.65f,1);}
    // Coordinates are in the vanilla 256 x 256 inventory sheet, even for HD packs.
    private static int cell(int u,int v,int x,int y,int nx,int ny){
        u-=x;v-=y;
        if(u<0||v<0||u>=nx*18||v>=ny*18)return 0;
        return u%18==0||v%18==0?1:u%18==17||v%18==17?2:3;
    }
    private static int slot(int u,int v){
        int n=cell(u,v,7,83,9,3);
        if(n==0)n=cell(u,v,7,141,9,1);
        if(n==0)n=cell(u,v,7,7,1,4);
        if(n==0)n=cell(u,v,76,61,1,1);
        if(n==0)n=cell(u,v,97,17,2,2);
        if(n==0)n=cell(u,v,153,27,1,1);
        return n;
    }
    private static int mix(int c,int rgb,int strength,int opacity){
        int v=(c>>>24)*opacity/100<<24;
        for(int b=0;b<=16;b+=8)v|=(((c>>b&255)*(100-strength)+(rgb>>b&255)*strength)/100)<<b;
        return v;
    }
    private static final java.util.Map<String,NativeImageBackedTexture> active=new java.util.HashMap<>();
    private static final java.util.Map<String,int[]> base=new java.util.HashMap<>();
    private static String glintKey="";
    private static long tick;
    static void glint(MinecraftClient mc){
        var mod=Module.GLINT;
        boolean enabled=mod.active()&&!Module.NOGLINT.active();
        if(!enabled&&glintKey.isEmpty())return;
        long time=System.currentTimeMillis()/50;
        if(time==tick)return;
        tick=time;
        int hue=Theme.global()?(int)(System.currentTimeMillis()%4000*360/4000):mod.is("rainbow")?(int)(time*3%360):mod.number("hue");
        int speed=mod.number("speed")-100;
        String key=enabled?hue+":"+speed+":"+mod.number("power"):"";
        boolean reset=!key.equals(glintKey);
        if(!reset&&speed==0)return;
        glintKey=key;
        int tint=Theme.accent(java.awt.Color.HSBtoRGB(hue/360f,.85f,1));
        for(String name:new String[]{"enchanted_glint_item","enchanted_glint_entity","enchanted_glint_armor","enchanted_item_glint"}){
            var id=Identifier.of("minecraft","textures/misc/"+name+".png");
            try{
                if(mc.getResourceManager().getResource(id).isEmpty())continue;
                var texture=active.get(name);
                boolean fresh=texture==null||mc.getTextureManager().getTexture(id)!=texture;
                if(!enabled && texture==null)continue;
                if(fresh||!enabled){
                    var resource=mc.getResourceManager().getResource(id);
                    if(resource.isEmpty())continue;
                    NativeImage img;
                    try(var in=resource.get().getInputStream()){img=NativeImage.read(in);}
                    if(enabled&&(img.getWidth()>1024||img.getHeight()>1024)){img.close();continue;}
                    texture=new NativeImageBackedTexture(img);
                    mc.getTextureManager().registerTexture(id,texture);
                    if(!enabled){active.remove(name);base.remove(name);continue;}
                    active.put(name,texture);
                    int[] pixels=new int[img.getWidth()*img.getHeight()];
                    for(int i=0;i<pixels.length;i++)pixels[i]=ler(img,i%img.getWidth(),i/img.getWidth());
                    base.put(name,pixels);
                }
                var img=texture.getImage();
                if(img==null){active.remove(name);continue;}
                int w=img.getWidth(),offset=(int)(time*speed/100%w);
                int[] pixels=base.get(name);
                int power=mod.number("power");
                for(int i=0;i<pixels.length;i++){
                    int c=pixels[i-i%w+(i%w+offset)%w];
                    int lum=Math.min(255,Math.max(c&255,Math.max(c>>8&255,c>>16&255))*power/100);
                    int col=(c&0xff000000)|((tint>>16&255)*lum/255<<16)|((tint>>8&255)*lum/255<<8)|(tint&255)*lum/255;
                    gravar(img,i%w,i/w,col);
                }
                texture.upload();
            }catch(Exception ex){System.err.println("Peaceful glint: "+ex);}
        }
    }

    /** Fundo escuro pede título claro. */
    public static int titulo(int original) {
        return aplicada.equals("original") || aplicada.equals("suave") ? original : 0xFFE4E6EA;
    }

    static void aplicar(MinecraftClient mc) {
        String cor = escolha();
        var mod=Module.INVPHOTO;
        var file=mod.active()&&mod.is("photo")?photo(folder):null;
        var chestFile=mod.active()&&mod.is("chest")?photo(chestFolder):null;
        int rows=mc.currentScreen instanceof net.minecraft.client.gui.screen.ingame.GenericContainerScreen screen
            ? screen.getScreenHandler().getRows():6;
        int gap=(6-rows)*18;
        String key=mod.active()?mod.number("opacity")+":"+mod.number("mix")+":"+(file==null?"":file.getName()+":"+file.length()+":"+file.lastModified()):"";
        if(chestFile!=null)key+=":"+gap+":"+chestFile.getName()+":"+chestFile.length()+":"+chestFile.lastModified();
        if(cor.equals(aplicada)&&key.equals(lastPhoto))return;
        boolean onlyInventory=cor.equals(aplicada);
        lastPhoto=key;
        float[] f = switch (cor) {
            case "suave" -> new float[]{.72f, .72f, .74f};
            case "escuro" -> new float[]{.27f, .28f, .31f};
            case "azul" -> new float[]{.26f, .33f, .52f};
            case "roxo" -> new float[]{.36f, .27f, .50f};
            case "verde" -> new float[]{.25f, .40f, .30f};
            default -> new float[]{1, 1, 1};
        };
        for (String nome : TELAS) {
            boolean player=nome.equals("inventory.png");
            boolean chest=nome.equals("generic_54.png");
            if(onlyInventory&&!player&&!chest)continue;
            String caminho = "textures/gui/container/" + nome;
            var res=mc.getResourceManager().getResource(Identifier.of("minecraft",caminho));
            if(res.isEmpty())continue;
            try (var in = res.get().getInputStream()) {
                if (in == null) continue;
                NativeImage img = NativeImage.read(in);
                int w=img.getWidth()*176/256,h=img.getHeight()*(chest?222:166)/256;
                java.awt.image.BufferedImage pic=null;
                int skip=chest?img.getHeight()*gap/256:0;
                // Vanilla draws the bottom 96 pixels from y=126 regardless of chest size.
                int split=img.getHeight()*126/256;
                var source=chest?chestFile:player?file:null;
                if(source!=null)try{pic=crop(source,w,h-skip);}catch(Exception ex){Pulse.message(Lang.t("Foto inválida"));}
                for (int y = 0; y < img.getHeight(); y++)
                    for (int x = 0; x < img.getWidth(); x++) {
                        int c = ler(img, x, y);
                        if ((c >>> 24) == 0) continue;
                        if(((player&&mod.active())||(chest&&pic!=null&&(y<split-skip||y>=split)))&&x<w&&y<h){
                            int shade=(c&255)/3;
                            int rgb=pic==null?0x12151a:pic.getRGB(x,y>=split?y-skip:y);
                            int strength=pic==null?80:mod.number("mix");
                            int pixel=mix(c,rgb,Math.min(100,strength*(55+shade)/120),mod.number("opacity"));
                            int kind=chest?chestSlot(x*256/img.getWidth(),y*256/img.getHeight()):slot(x*256/img.getWidth(),y*256/img.getHeight());
                            if(kind!=0)pixel=mix(pixel,kind==2?0xffffff:0x090c12,kind==1?75:kind==2?43:38,100);
                            gravar(img,x,y,pixel);
                            continue;
                        }
                        gravar(img, x, y, c & 0xFF000000 | (int) ((c >> 16 & 255) * f[0]) << 16 | (int) ((c >> 8 & 255) * f[1]) << 8 | (int) ((c & 255) * f[2]));
                    }
                mc.getTextureManager().registerTexture(Identifier.of("minecraft", caminho), new NativeImageBackedTexture(img));
            } catch (Exception e) {
                System.err.println("Peaceful inventário: " + nome + " " + e.getMessage());
            }
        }
        aplicada = cor;
    }

    private static int ler(NativeImage i, int x, int y) { int c = i.getColor(x, y); return c & 0xFF00FF00 | (c >> 16 & 255) | (c & 255) << 16; }
    private static void gravar(NativeImage i, int x, int y, int c) { i.setColor(x, y, c & 0xFF00FF00 | (c >> 16 & 255) | (c & 255) << 16); }
}
