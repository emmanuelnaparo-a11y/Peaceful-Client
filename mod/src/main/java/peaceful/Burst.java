package peaceful;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import static java.lang.Math.*;

final class Burst {
    static boolean previewed(Module m){
        return m==Module.HURTCOLOR||m==Module.DAMAGENUM||m==Module.HITSPARK||m==Module.MARKER||m==Module.POPTWEAKS||m==Module.JUMPCIRCLE||m==Module.NSTUFF;
    }
    static void preview(DrawContext ctx,Module m,int x,int y){
        if(m==Module.HURTCOLOR){
            Ui.round(ctx,x-50,y-12,100,24,6,0xff777777);
            Ui.round(ctx,x-50,y-12,100,24,6,(255*m.number("alpha")/100<<24)|World.hitRgb());
            return;
        }
        if(m==Module.DAMAGENUM){
            int duration=m.number("duration");
            double t=(System.currentTimeMillis()%duration)/(double)duration;
            int size=Math.max(1,(int)Math.round(3*Pulse.popScale(t)));
            String sample=Pulse.damageText(7.5f);
            boolean arc=m.get("look").equals("Arc");
            int left=x-2*size*sample.length()+(arc?(int)(35*t):0);
            int top=y-2*size+10-(int)(arc?90*t-75*t*t:24*t);
            int rgb=Pulse.damageRgb()&0xffffff|(int)(255*(1-t*t))<<24;
            for(int i=0;i<sample.length();i++)for(int k=0;k<15;k++)if(Pulse.bit(sample.charAt(i),k)==1){
                int u=left+(4*i+k%3)*size,v=top+k/3*size;
                ctx.fill(u,v,u+size,v+size,rgb);
            }
            return;
        }
        if(m==Module.NSTUFF){Ui.round(ctx,x-50,y-8,100,16,8,ItemEdge.color());return;}
        if(m==Module.MARKER){marker(ctx,x,y,System.currentTimeMillis()%700/700.);return;}
        String pos=m.get("pos");
        float scale=m.number("tam")*.038f;
        if(scale<=0)return;
        x+=pos.equals("esquerda")?-42:pos.equals("direita")?42:0;
        y+=pos.equals("cima")?-9:pos.equals("baixo")?9:0;
        ctx.getMatrices().push();
        ctx.getMatrices().translate(x, y, 0);
        ctx.getMatrices().scale(scale, scale, 1);
        ctx.drawItem(new ItemStack(Items.TOTEM_OF_UNDYING),-8,-8);
        ctx.getMatrices().pop();
    }
    static void marker(DrawContext ctx,int x,int y,double t){
        String style=Module.MARKER.get("shape");
        double size=Module.MARKER.number("size")*.01*(1+.32*exp(-8*t));
        int color=((int)(255*(1-t*t))<<24)|0xffffff;
        for(int i=0;i<80;i++){
            double a=i*PI/40,r=7,u=cos(a),v=sin(a);
            switch(style){
                case "Diamond" -> r/=abs(u)+abs(v);
                case "Ring" -> {}
                case "Brackets" -> {if(abs(v)>.91)continue;u=copySign(1,u);if(abs(v)>.8)u*=.72;}
                default -> {
                    int n=style.equals("Star")?8:4;
                    a=2*PI*(i%n)/n+(style.equals("X")?PI/4:0);
                    r=4+(i/n)*(.25*n/4);u=cos(a);v=sin(a);
                }
            }
            int px=x+(int)round(size*r*u),py=y+(int)round(size*r*v);
            ctx.fill(px-1,py-1,px+1,py+1,color);
        }
    }
    private static void tint(Module m,double h){
        int c=m.is("rainbow")?java.awt.Color.HSBtoRGB((float)h,.78f,1):Theme.tint(0xffffffff);
        Fx.tr=(c>>16&255)/255.;Fx.tg=(c>>8&255)/255.;Fx.tb=(c&255)/255.;
    }
    static void sparks(double t,int count){
        Module m=Module.HITSPARK;
        String shape=m.get("shape");
        for(int i=0;i<count;i++){
            double a=i*2.399963,r=.11+t*(.44+i%5*.145),x=r*cos(a),z=r*sin(a);
            double y=t*(1.05+i%7*.18)-1.2*t*t;
            double s=.00052*m.number("size")*(1-.65*t),fade=1-t*t;
            tint(m,i*.097+t*.35);
            if(Fx.flat)y+=.92;
            if(shape.equals("Spark")||shape.equals("Comet")){
                int n=shape.equals("Spark")?1:6;
                for(int k=0;k<n;k++)Fx.dot(x*(1-k*.045),y-k*.025,z*(1-k*.045),s*(1-k*.13),1,fade*(1-k*.13));
                Fx.dot(x,y,z,s*.43,2,fade);
                continue;
            }
            for(int k=0;k<24;k++){
                double q=k*PI/12,u=cos(q),v=sin(q);
                if(shape.equals("Heart")){u=pow(sin(q),3);v=(13*cos(q)-5*cos(2*q)-2*cos(3*q)-cos(4*q))/16;}
                if(shape.equals("Snow")){u=cos(k*PI/3)*(1-k/30.);v=sin(k*PI/3)*(1-k/30.);}
                if(shape.equals("Star")){double f=.65+.35*cos(q*5);u*=f;v*=f;}
                double dx=u*s*1.55;
                Fx.dot(x+dx*Fx.right.x,y+v*s*1.55,z+dx*Fx.right.z,s*.31,1,fade);
            }
        }
    }
    static void jump(double t,int size){
        Module m=Module.JUMPCIRCLE;
        double r=size*.013*(1-pow(1-t,3)),fade=sin(PI*pow(t,.68));
        String style=m.get("shape");
        for(int i=0;i<180;i++){
            double a=i*PI/90+t*1.6,c=cos(a),s=sin(a);
            tint(m,i/180.+t*.62);
            double y=Fx.flat?.88:.025;
            Fx.dot(r*c,y,r*s,.023,1,fade);
            Fx.dot(r*c,y,r*s,.062,1,.17*fade);
            double inner=switch(style){
                case "Lotus" -> .45+.45*abs(sin(4*a-t*4));
                case "Orbit" -> .79+.14*cos(3*a+t*7);
                case "Pulse" -> .44+.38*sin(t*PI);
                default -> i%15==0?.69:.87;
            };
            if(!style.equals("Nova")||i%15<10)Fx.dot(inner*r*c,y+.01,inner*r*s,.016,1,fade);
            if(i%15==0)Fx.dot(.94*r*c,y+.38*t,.94*r*s,.033,2,fade);
        }
    }
}
