package peaceful;
import net.minecraft.client.gui.DrawContext;
public final class Backdrop {
 public static void draw(DrawContext ctx,int w,int h){
    Module m=Module.ANIMBG;
    boolean active=m.active();
    double t=active?System.currentTimeMillis()*.00007*m.number("speed"):0;
    int pad=active?Math.max(2,w/28):0;
    int x=-pad+(int)(pad*Math.sin(t)),y=-pad+(int)(pad*Math.cos(t*.6));
    ctx.drawTexture(MainMenu.FUNDO,x,y,w+pad*2,h+pad*2,0,0,960,540,960,540);
    if(!active||m.get("style").equals("panorama"))return;
    boolean snow=m.get("style").equals("neve");
    for(int i=0;i<38;i++){
        int px=(int)((i*.618%1)*w+9*Math.sin(t+i));
        int py=(int)((i*.347+(snow?t*(.12+i%5*.02):0))%1*h);
        int alpha=(int)(93+64*Math.sin(t*3+i));
        Ui.round(ctx,px,py,2,2,1,(alpha<<24)|0xFFFFFF);
    }
 }
}
