package peaceful;

import net.minecraft.client.gui.DrawContext;
import java.awt.Font;
import java.awt.image.BufferedImage;
import java.util.ArrayList;

// Rasterize once. Each horizontal stroke becomes one camera-facing quad.
final class DamageFont {
    private record Run(int x,int y,int end) {}
    private record Glyph(int width,Run[] runs,Run[] shadow) {}
    private static final Glyph[] glyphs=new Glyph[128];
    static {
        var img=new BufferedImage(32,32,BufferedImage.TYPE_INT_RGB);
        var g=img.createGraphics();
        g.setFont(new Font("SansSerif",Font.BOLD,22));
        for(char c:"0123456789+-.<".toCharArray()){
            g.clearRect(0,0,32,32);
            g.drawString(String.valueOf(c),0,23);
            glyphs[c]=new Glyph(g.getFontMetrics().charWidth(c),strokes(img,false),strokes(img,true));
        }
        g.dispose();
    }
    // Exclude foreground pixels so translucent quads never fight for depth.
    private static Run[] strokes(BufferedImage img,boolean shadow){
            var runs=new ArrayList<Run>();
            for(int y=0;y<32;y++){
                int start=-1;
                for(int x=0;x<=32;x++){
                    boolean ink=x<32 && (img.getRGB(x,y)&255)>0;
                    if(shadow ? !ink && x>0 && y>=2 && x<32 && (img.getRGB(x-1,y-2)&255)>0 : ink){
                        if(start<0)start=x;
                    }else if(start>=0){
                        runs.add(new Run(start,y-14,x));
                        start=-1;
                    }
                }
            }
            return runs.toArray(Run[]::new);
    }
    private static int left(String text){
        int w=0;
        for(int i=0;i<text.length();i++)w+=glyphs[text.charAt(i)].width;
        return -w/2;
    }
    static void world(String text,double scale,double x,double y,double alpha){
        for(int pass=1;pass>=0;pass--){
            int pos=left(text);
            for(int i=0;i<text.length();i++){
                Glyph g=glyphs[text.charAt(i)];
                for(Run r:pass==1?g.shadow:g.runs){
                    double a=x+(pos+r.x)*scale,b=x+(pos+r.end)*scale;
                    double top=y-r.y*scale,bottom=top-scale;
                    double c=1-pass,f=alpha*(1-.32*pass);
                    Fx.v(0,0,0,a,bottom,c,f);Fx.v(0,0,0,b,bottom,c,f);
                    Fx.v(0,0,0,b,top,c,f);Fx.v(0,0,0,a,top,c,f);
                }
                pos+=g.width;
            }
        }
    }
    static void preview(DrawContext ctx,String text,int x,int y,double scale,int color){
        int pos=left(text);
        for(int i=0;i<text.length();i++){
            Glyph g=glyphs[text.charAt(i)];
            for(Run r:g.runs){
                int l=x+(int)Math.round((pos+r.x)*scale),right=x+(int)Math.round((pos+r.end)*scale);
                int t=y+(int)Math.round(r.y*scale),b=y+(int)Math.round((r.y+1)*scale);
                if(right>l && b>t)ctx.fill(l,t,right,b,color);
            }
            pos+=g.width;
        }
    }
}
