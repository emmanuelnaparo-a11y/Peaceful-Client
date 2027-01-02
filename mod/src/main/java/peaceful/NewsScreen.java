package peaceful;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;
import net.fabricmc.loader.api.FabricLoader;
import java.nio.file.*;

/** Aviso de novidades: aparece uma vez no menu principal a cada texto novo. */
final class NewsScreen extends Screen {
    private static final String[][] ITENS={
        {"♫","Spotify nítido","Capa, logo e letras sem pixel"},
        {"♫","Spotify com volume","Player redesenhado, com + e -"},
        {"✦","HUDs mais nítidos","Texto no tamanho certo da tela"},
        {"⚔","Abates certos","Conta o último golpe, sem assistência"},
        {"➤","Aviso de Auto Sprint","Com o texto que você quiser"},
        {"★","Aba Favoritos","No Click GUI"},
        {"✦","Cosméticos novos","Auréola Neon e Asas de Cristal"},
        {"✸","Damage Numbers novo","Mostra cura e cores pela vida"},
        {"✿","RGB global","Nos efeitos e HUDs, além do Rainbow"},
        {"✚","Editor de HUD","Redimensione cada HUD pela bolinha"},
        {"⚔","Espada 3D","Em todos os materiais do jogo"},
        {"❖","Inventário renovado","Animações, slots e foto nos baús"},
        {"❖","PvP e visual","Shulkers, contornos e prévias"},
        {"◎","Meta de FPS","Meta de GPU e limite de FPS"},
        {"⚡","Mais leveza","Menos trabalho dos HUDs a cada quadro"},
        {"✉","Novidades","Aviso no launcher e no jogo"}
    };
    private static final int[] CORES={0xFF57E389,0xFFFF7B72,0xFF8FE9FF,0xFFFFD866,0xFFC9A0FF,0xFFFFA657};
    private static final Path FILE=FabricLoader.getInstance().getConfigDir().resolve("peaceful-novidades.txt");
    private static final String MARCA=Integer.toString(java.util.Arrays.deepHashCode(ITENS));
    private static Boolean pending;
    private final Screen parent;
    private int bx,by,pagina;
    private static final int POR_PAGINA=5;
    private static final int PAGINAS=(ITENS.length+POR_PAGINA-1)/POR_PAGINA;
    NewsScreen(Screen parent){super(Text.literal("Novidades"));this.parent=parent;}
    static boolean pending(){
        if(pending==null){
            pending=true;
            try{pending=!Files.isRegularFile(FILE)||!Files.readString(FILE).equals(MARCA);}catch(Exception ignored){}
        }
        return pending;
    }
    public void render(DrawContext ctx,int mx,int my,float delta){
        ctx.fill(0,0,width,height,0xE6050608);
        int w=Math.min(280,width-12),h=POR_PAGINA*25+62,x=(width-w)/2,y=Math.max(2,(height-h)/2);
        Ui.round(ctx,x,y,w,h,14,0xF5101216);
        Ui.outline(ctx,x,y,w,h,14,0x668FE9FF);
        ctx.drawText(textRenderer,Text.literal("✦ Novidades do Peaceful ✦  "+(pagina+1)+"/"+PAGINAS),x+14,y+11,0xFF8FE9FF,true);
        for(int i=pagina*POR_PAGINA;i<Math.min(ITENS.length,(pagina+1)*POR_PAGINA);i++){
            int row=y+26+(i-pagina*POR_PAGINA)*25;
            Ui.round(ctx,x+8,row,w-16,23,7,0x14FFFFFF);
            ctx.drawText(textRenderer,Text.literal(ITENS[i][0]),x+15,row+8,CORES[i%CORES.length],true);
            ctx.drawText(textRenderer,Text.literal(ITENS[i][1]),x+32,row+3,0xFFFFFFFF,false);
            ctx.drawText(textRenderer,Text.literal(ITENS[i][2]),x+32,row+13,0xFFA9AFAD,false);
        }
        bx=x+w/2-45;by=y+h-28;
        Ui.round(ctx,bx,by,90,20,10,mx>=bx&&mx<bx+90&&my>=by&&my<by+20?0xFFFFFFFF:0xFFDDF8FF);
        String botao=pagina<PAGINAS-1?"Próxima ›":"Bora jogar!";
        ctx.drawText(textRenderer,Text.literal(botao),bx+45-textRenderer.getWidth(botao)/2,by+6,0xFF101010,false);
    }
    public boolean mouseClicked(double mx,double my,int button) {
        if(button==0&&mx>=bx&&mx<bx+90&&my>=by&&my<by+20){if(pagina<PAGINAS-1)pagina++;else close();}
        return true;
    }
    public void close(){
        pending=false;
        try{Files.writeString(FILE,MARCA);}catch(Exception e){System.err.println("Peaceful novidades: "+e);}
        client.setScreen(parent);
    }
}
