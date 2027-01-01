package peaceful;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.io.*;
import javax.imageio.ImageIO;

/** Contas para o player desenhar texto e capa no tamanho real da tela. */
final class Sharp {
    static int quarters(float pixels){return Math.max(4,Math.min(32,Math.round(pixels*4)));}
    static float snap(float scale,double gui){return (float)(quarters((float)(scale*gui))/4.0/gui);}
    /** Reduz pela metade várias vezes antes do ajuste final, para não serrilhar. */
    static byte[] resize(byte[] png,int side)throws IOException{
        BufferedImage img=ImageIO.read(new ByteArrayInputStream(png));
        if(img==null)throw new IOException("imagem inválida");
        do{
            int w=Math.max(side,img.getWidth()/2),h=Math.max(side,img.getHeight()/2);
            BufferedImage out=new BufferedImage(w,h,BufferedImage.TYPE_INT_ARGB);
            var g=out.createGraphics();
            g.setRenderingHint(RenderingHints.KEY_INTERPOLATION,RenderingHints.VALUE_INTERPOLATION_BICUBIC);
            g.setRenderingHint(RenderingHints.KEY_RENDERING,RenderingHints.VALUE_RENDER_QUALITY);
            g.drawImage(img,0,0,w,h,null);g.dispose();img=out;
        }while(img.getWidth()!=side||img.getHeight()!=side);
        var bytes=new ByteArrayOutputStream();ImageIO.write(img,"png",bytes);
        return bytes.toByteArray();
    }
}
