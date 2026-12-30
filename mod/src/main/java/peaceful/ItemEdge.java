package peaceful;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.item.ItemStack;
import net.minecraft.util.Identifier;
import org.joml.Matrix4f;
import java.util.*;
import static java.lang.Math.*;

public final class ItemEdge {
    private record Edge(float x,float y,int dx,int dy){}
    private record Shape(int width,List<Edge> edges){}
    private static final Map<Identifier,Shape> cache=new HashMap<>();
    private static Object resources;
    private static Shape read(Identifier id){
        var edges=new ArrayList<Edge>();
        try{
            var texture=Identifier.of(id.getNamespace(),"textures/item/"+id.getPath()+".png");
            var file=MinecraftClient.getInstance().getResourceManager().getResource(texture);
            if(file.isPresent())try(var in=file.get().getInputStream()){
                var image=javax.imageio.ImageIO.read(in);
                int n=min(128,min(image.getWidth(),image.getHeight()));
                boolean[][] opaque=new boolean[n+2][n+2];
                for(int y=0;y<n;y++)for(int x=0;x<n;x++)
                    opaque[x+1][y+1]=(image.getRGB(x*image.getWidth()/n,y*min(image.getHeight(),image.getWidth())/n)>>>24)>64;
                for(int y=1;y<=n;y++)for(int x=1;x<=n;x++)if(opaque[x][y]){
                    for(int d:new int[]{-1,1}){
                        if(!opaque[x+d][y])edges.add(new Edge((x-.5f+d*.5f)/n-.5f,.5f-(y-.5f)/n,d,0));
                        if(!opaque[x][y+d])edges.add(new Edge((x-.5f)/n-.5f,.5f-(y-.5f+d*.5f)/n,0,-d));
                    }
                }
                return new Shape(n,edges);
            }
        }catch(Exception ignored){}
        return new Shape(16,List.of());
    }
    static int color(){
        Module m=Module.NSTUFF;
        return m.is("rainbow")?java.awt.Color.HSBtoRGB(System.currentTimeMillis()%3600/3600f,1,1):
                0xff000000|m.number("r")<<16|m.number("g")<<8|m.number("b");
    }
    public static void draw(ItemStack item,MatrixStack matrices,VertexConsumerProvider buffers,boolean left){
        if(Module.NSTUFF.is("ench")&&!item.hasGlint())return;
        var rm=MinecraftClient.getInstance().getResourceManager();
        if(resources!=rm){cache.clear();resources=rm;}
        var id=net.minecraft.registry.Registries.ITEM.getId(item.getItem());
        Shape shape=cache.computeIfAbsent(id,ItemEdge::read);
        if(shape.edges.isEmpty())return;
        int rgb=color();
        float width=Module.NSTUFF.number("width")/1600f;
        emit(matrices.peek().getPositionMatrix(),buffers.getBuffer(RenderLayer.getDebugQuads()),shape,rgb,width,left);
    }
    private static void emit(Matrix4f mat,VertexConsumer out,Shape shape,int rgb,float w,boolean left){
        float r=(rgb>>16&255)/255f,g=(rgb>>8&255)/255f,b=(rgb&255)/255f;
        float h=.5f/shape.width;
        int hand=left?-1:1;
        for(Edge e:shape.edges){
            // Cap both faces and join their outer edges across the sprite thickness.
            for(int side=-1;side<=1;side++)for(int i=0;i<4;i++){
                float along=(i==0||i==3?-1:1)*(h+w*.48f)*(side==0?1:side);
                float away=side!=0&&i<2?-.0004f:w;
                float x=e.x+e.dx*away-e.dy*along,y=e.y+e.dy*away+e.dx*along;
                float u=.9063078f*x-.4226183f*y,v=.4226183f*x+.9063078f*y;
                float z=.68f*u+.070625f;
                int face=side==0?(i<2?-1:1):side;
                out.vertex(mat,hand*.070625f-face*.0212f,.2f+.68f*v,z).color(r,g,b,1f);
            }
        }
    }
}
