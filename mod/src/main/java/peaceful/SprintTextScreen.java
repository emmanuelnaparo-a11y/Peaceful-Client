package peaceful;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;
import net.fabricmc.loader.api.FabricLoader;
import java.nio.file.*;

/** Edita o texto do aviso do Auto Sprint. Vazio volta ao padrão. */
final class SprintTextScreen extends Screen {
    private static final String PADRAO="Auto Sprint Toggled";
    private static final Path FILE=FabricLoader.getInstance().getConfigDir().resolve("peaceful-sprint.txt");
    private static String saved;
    private final Screen parent;
    private String input;
    SprintTextScreen(Screen parent){
        super(Text.literal("Auto Sprint"));this.parent=parent;
        input=label();
    }
    static String label(){
        if(saved==null){
            saved="";
            try{if(Files.isRegularFile(FILE)&&Files.size(FILE)<1024)saved=Files.readString(FILE).strip();}catch(Exception ignored){}
        }
        return saved.isEmpty()?PADRAO:saved;
    }
    private void save(){
        saved=input.strip();
        try{Files.writeString(FILE,saved);}catch(Exception e){System.err.println("Peaceful sprint: "+e);}
        close();
    }
    public void render(DrawContext ctx,int mx,int my,float delta){
        ctx.fill(0,0,width,height,0xC0000000);
        int x=width/2-110,y=height/2-42;
        Ui.round(ctx,x,y,220,84,12,0xF50D0D0D);
        ctx.drawText(textRenderer,Ui.text("Texto do aviso"),x+12,y+10,0xFFFFFFFF,false);
        Ui.round(ctx,x+12,y+26,196,18,9,0x22FFFFFF);
        ctx.drawText(textRenderer,Text.literal(input+"_"),x+19,y+31,0xFFFFFFFF,false);
        ctx.drawText(textRenderer,Ui.text("Enter salva  ·  Esc cancela"),x+12,y+58,0xFFAFAFAF,false);
    }
    public boolean charTyped(char chr,int modifiers){
        if(input.length()<28&&chr>=32&&chr!=127&&chr!='§')input+=chr;
        return true;
    }
    public boolean keyPressed(int key,int scan,int modifiers){
        if(key==259){if(!input.isEmpty())input=input.substring(0,input.length()-1);return true;}
        if(key==257||key==335){save();return true;}
        return super.keyPressed(key,scan,modifiers);
    }
    public void close(){client.setScreen(parent);}
}
