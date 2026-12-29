package peaceful;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.network.AbstractClientPlayerEntity;
import net.minecraft.client.render.*;
import net.minecraft.entity.LivingEntity;
import net.minecraft.util.Identifier;
import static java.lang.Math.*;

/** Cópia cosmética da skin, sem criar entidade ou alterar o jogador. */
final class Echo {
    final Identifier skin;
    final float yaw;
    final int id;
    private Echo(Identifier skin,float yaw,int id) { this.skin=skin; this.yaw=yaw; this.id=id; }
    static Echo capture(LivingEntity target) {
        if (!(target instanceof AbstractClientPlayerEntity player) || player.isInvisible()) return null;
        return new Echo(player.getSkinTextures().texture(),player.getYaw(),player.getId());
    }
    private static double ease(double p) { p=max(0,min(1,p)); return p*p*(3-2*p); }
    record Pose(double x,double y,double scale,double spin,double tilt,double arms) {}
    static Pose pose(String style,double t) {
        double p=ease(t/2.1), f=1-ease((t-1.15)/1.1);
        return switch(style) {
            case "abismo" -> {
                double fall=ease((t-.12)/2.12);
                yield new Pose(.13*sin(t*5)*sin(PI*fall),-.42*fall,1-.98*fall,fall*5,.44*sin(PI*fall),1.9*sin(PI*fall));
            }
            case "buraco" -> new Pose(.36*sin(t*6)*sin(PI*p),p,1-p,p*9,p*1.8,p);
            case "galaxia" -> new Pose(.36*sin(t*5)*sin(PI*p),p*1.05,f,p*8,.5*p,p*1.2);
            case "raio" -> new Pose(.05*sin(60*t)*f,.24*sin(PI*p),1-ease((t-.46)/.78),0,-.28*p,.65*p);
            case "gelo" -> new Pose(0,0,1-ease((t-1.45)/.55),0,0,.19);
            case "glitch" -> new Pose(.16*sin(floor(t*18)*7)*p,p*.32,f,.24*sin(t*19),0,.25);
            case "laminas" -> new Pose(0,-.16*p,f,-p*2,1.38*p,.8*p);
            case "inferno" -> new Pose(0,.45*p,f,1.2*p,-.35*p,p*1.45);
            case "petalas" -> new Pose(.38*p,.64*p,f,p*3,.26*p,p*1.35);
            default -> new Pose(0,p*1.95,f,p*1.5,-.22*p,p*1.45);
        };
    }

    // x,y,z do centro, dimensões e origem UV de cada parte (skin 64x64).
    private static final int[][] PARTS={
        {0,28,0,8,8,8,0,0},{0,18,0,8,12,4,16,16},
        {-6,18,0,4,12,4,40,16},{6,18,0,4,12,4,32,48},
        {-2,6,0,4,12,4,0,16},{2,6,0,4,12,4,16,48},
        {0,28,0,8,8,8,32,0},{0,18,0,8,12,4,16,32},
        {-6,18,0,4,12,4,40,32},{6,18,0,4,12,4,48,48},
        {-2,6,0,4,12,4,0,32},{2,6,0,4,12,4,0,48}
    };
    private static final int[][] FACES={{2,3,1,0},{7,6,4,5},{6,2,0,4},{3,7,5,1},{6,7,3,2},{0,1,5,4}};
    void draw(VertexConsumerProvider provider,String style,double t,double x,double y,double z) {
        Pose p=pose(style,t);
        if (p.scale()<.015) return;
        var out=provider.getBuffer(RenderLayer.getEntityCutoutNoCull(skin));
        double a=PI+p.spin()-toRadians(yaw), c=cos(a),s=sin(a), ct=cos(p.tilt()),st=sin(p.tilt()), unit=p.scale()*.05625;
        for(int i=0;i<PARTS.length;i++) {
            int[] b=PARTS[i];
            int w=b[3],h=b[4],d=b[5], limb=i%6;
            double pad=i<6?0:limb==0?.46:.22;
            double swing=limb<2?0:(limb%2==0?-1:1)*p.arms()*(limb<4?1:.18);
            double cs=cos(swing),sn=sin(swing);
            for(int face=0;face<6;face++) {
                int u=b[6]+switch(face){case 0,4 -> d;case 1 -> d+w+d;case 2 -> 0;default -> d+w;};
                int v=b[7]+(face<4?d:0);
                for(int j=0;j<4;j++) {
                    int k=FACES[face][j];
                    double dx=((k&1)==0?-1:1)*(w*.5+pad),dy=((k&2)==0?-1:1)*(h*.5+pad);
                    double dz=((k&4)==0?-1:1)*(d*.5+pad);
                    double lx=b[0]+dx*cs-(dy-h*.5)*sn;
                    double ly=b[1]+h*.5+dx*sn+(dy-h*.5)*cs;
                    double yy=ly*ct-dz*st,zz=ly*st+dz*ct;
                    float tx=(u+((j==1||j==2)?(face==2||face==3?d:w):0))/64f;
                    float ty=(v+(j>=2?(face<4?h:d):0))/64f;
                    out.vertex(Fx.mat,(float)(x+p.x()+unit*(lx*c+zz*s)),(float)(y+p.y()+unit*yy),(float)(z+unit*(zz*c-lx*s)))
                       .color(255,255,255,255).texture(tx,ty).overlay(OverlayTexture.DEFAULT_UV).light(15728880).normal(0f,1f,0f);
                }
            }
        }
    }

    void preview(DrawContext ctx,String style,double t,int cx,int floor) {
        Pose p=pose(style,t);
        if(p.scale()<.045)return;
        double scale=1.22*p.scale();
        int center=cx+(int)round(22*p.x()),bottom=floor-(int)round(22*p.y());
        for(int i=0;i<7;i++) {
            int[] b=PARTS[i];
            int w=max(1,(int)round(b[3]*scale)),h=max(1,(int)round(b[4]*scale));
            int dx=(int)round((b[0]+(i==2?-1:i==3?1:0)*5*sin(p.arms()))*scale);
            int dy=(int)round((b[1]+b[4]*.5)*scale);
            ctx.drawTexture(skin,center+dx-w/2,bottom-dy,w,h,b[6]+b[5],b[7]+b[5],b[3],b[4],64,64);
        }
    }
}
