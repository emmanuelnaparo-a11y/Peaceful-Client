package peaceful;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.model.ModelPart;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.util.math.MatrixStack;
import org.joml.Matrix4f;
import static java.lang.Math.*;
import static peaceful.Module.HANDGLOW;

/** Hand-local light shells. Neither pose nor arm angles are changed. */
public final class HandGlow {
    private static boolean show(boolean left, boolean first){
        if(!HANDGLOW.active()||!HANDGLOW.is(first?"first":"third"))return false;
        var p=MinecraftClient.getInstance().player;
        if(p==null||p.isSpectator()||p.isInvisible())return false;
        return !HANDGLOW.get("side").equals(left?"Direita":"Esquerda");
    }
    public static void arm(MatrixStack matrices,VertexConsumerProvider buffers,ModelPart arm,boolean left,boolean first){
        if(!show(left,first)||!arm.visible)return;
        matrices.push();
        try{
            arm.rotate(matrices);
            matrices.translate(left?.058f:-.058f,.45f,0);
            draw(matrices,buffers,left,first,false);
        }finally{matrices.pop();}
    }
    public static void grip(MatrixStack matrices,VertexConsumerProvider buffers,boolean left){
        if(!show(left,true)||!HANDGLOW.is("items"))return;
        matrices.push();
        try{
            matrices.translate(0,.045f,0);
            draw(matrices,buffers,left,true,true);
        }finally{matrices.pop();}
    }
    private static void draw(MatrixStack matrices,VertexConsumerProvider buffers,boolean left,boolean first,boolean grip){
        new HandGlow(matrices.peek().getPositionMatrix(),buffers.getBuffer(RenderLayer.getLightning()),left,first,grip).emit();
    }

    private final Matrix4f matrix;
    private final VertexConsumer buf;
    private final float radius,power,half,reach;
    private final double t;
    private final String style;
    private final int c1,c2;
    private HandGlow(Matrix4f mat,VertexConsumer out,boolean left,boolean first,boolean grip){
        matrix=mat;buf=out;
        style=HANDGLOW.get("style");
        t=(System.nanoTime()%3600000000000L)*1e-11*HANDGLOW.number("speed")+(left?1.3:0);
        float scale=HANDGLOW.number("radius")*.01f;
        radius=(grip?.18f:first?.145f:.23f)*scale;
        half=grip?.09f:.139f;
        reach=grip?.105f:first?.18f:.166f;
        power=(grip?.76f:first?.85f:1.08f)*HANDGLOW.number("power")*.01f;
        int a,b;
        switch(HANDGLOW.get("palette")){
            case "Lime" -> {a=0x60ff00;b=0xccff00;}
            case "Ice" -> {a=0x45faff;b=0x1860ff;}
            case "Violet" -> {a=0x7622ff;b=0xff53ed;}
            case "Rainbow" -> {a=hue(t*.17);b=hue(t*.17+.27);}
            case "Custom" -> {a=hue(HANDGLOW.number("hue")/360.);b=hue(HANDGLOW.number("hue2")/360.);}
            default -> {a=0x00ffff;b=0xff00c4;}
        }
        c1=first&&!grip?b:a;c2=first&&!grip?a:b;
    }
    private static int hue(double x){return java.awt.Color.HSBtoRGB((float)x,1,1);}
    private void v(float x,float y,float z,int c,float alpha){
        buf.vertex(matrix,x,y,z).color((c>>16&255)/255f,(c>>8&255)/255f,(c&255)/255f,min(1f,alpha*power));
    }
    private void box(float cx,float cy,float cz,float w,float h,float d,int a,int b,float opacity){
        float x=cx-w,X=cx+w,y=cy-h,Y=cy+h,z=cz-d,Z=cz+d;
        v(x,y,z,a,opacity);v(x,Y,z,b,opacity);v(X,Y,z,b,opacity);v(X,y,z,a,opacity);
        v(x,y,Z,a,opacity);v(X,y,Z,a,opacity);v(X,Y,Z,b,opacity);v(x,Y,Z,b,opacity);
        v(x,y,z,a,opacity);v(x,y,Z,a,opacity);v(x,Y,Z,b,opacity);v(x,Y,z,b,opacity);
        v(X,y,z,a,opacity);v(X,Y,z,b,opacity);v(X,Y,Z,b,opacity);v(X,y,Z,a,opacity);
        v(x,y,z,a,opacity);v(X,y,z,a,opacity);v(X,y,Z,a,opacity);v(x,y,Z,a,opacity);
        v(x,Y,z,b,opacity);v(x,Y,Z,b,opacity);v(X,Y,Z,b,opacity);v(X,Y,z,b,opacity);
    }
    private void outline(float w,float h,float r,int a,int b,float opacity){
        for(int i=-1;i<=1;i+=2)for(int k=-1;k<=1;k+=2){
            int c=k<0?a:b;
            box(i*w,0,k*w,r,h+r,r,a,b,opacity);
            box(i*w,k*h,0,r,r,w,c,c,opacity);
            box(0,k*h,i*w,w,r,r,c,c,opacity);
        }
    }
    private void bulb(float x,float y,float z,float r,int color,float bright){
        for(int i=1;i<=5;i++){
            float u=r*i*.2f;
            box(x,y,z,u,u,u,color,color,bright*(6-i)*.029f);
        }
    }
    private void emit(){
        float pulse=(float)(.5+.5*sin(t*4));
        boolean flash=style.equals("Pulse");
        float size=radius*(flash?.45f+.7f*pulse:.93f+.07f*pulse);
        boolean neon=style.equals("Neon");
        for(int i=1;i<=14;i++){
            float p=i/14f,s=size*p;
            box(0,0,0,half+s,reach+s,half+s,c1,c2,(1-p)*(1-p)*(neon?.045f:.095f));
        }
        if(neon||flash||style.equals("Spark")){
            float width=half+(reach>.17f?-.007f:.009f);
            outline(width,reach,.006f,0xffffff,0xffffff,.66f);
            for(int i=1;i<=7;i++)outline(width,reach,.008f+size*i*.063f,c1,c2,.19f*(8-i)/7);
        }
        if(neon||flash)return;
        boolean fire=style.equals("Inferno"),arc=style.equals("Aurora"),spark=style.equals("Spark");
        int n=arc?36:spark?12:18;
        for(int i=0;i<n;i++){
            double f=(i*.61803398875+t*(fire?.85:.52))%1;
            double angle=i*2.4+t*2.1;
            float y=(float)((.5-f)*(reach*2+size*1.5));
            float dist=half+size*(float)(.45+.35*sin(i*73+t*3));
            float r=size*(float)(.36*sin(f*PI)+.08);
            if(arc){
                angle=i*PI/9+t*2.5;
                y=(float)(sin(angle*1.5+t)*reach*.86);
                dist=half+size*(i<18?.34f:.68f);
                r=size*.19f;
            }else if(fire){dist=half+size*.25f;r*=1.45f-(float)f;}
            else if(spark){dist=half+size*(float)f;r*=.32f;}
            float x=(float)cos(angle)*dist,z=(float)sin(angle)*dist;
            int c=arc?(i<18?c1:c2):(i%2==0?c1:c2);
            bulb(x,y,z,r,c,arc?.69f:1);
            if(spark){
                box(x,y,z,r*.24f,r*2.4f,r*.24f,0xffffff,c,.84f);
                box(x,y,z,r*1.65f,r*.22f,r*.22f,c,c,.76f);
            }
        }
    }
}
