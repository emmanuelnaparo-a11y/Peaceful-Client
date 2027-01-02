package peaceful;
import net.minecraft.client.MinecraftClient;
import net.minecraft.util.math.Vec3d;
import java.util.*;
import static java.lang.Math.*;
import static peaceful.Module.COSMETICS;

final class Atelier {
 static final String[] keys={"wings","halo","mask","crown","coat","aura","steps"};
 static final String[] names={"Asas","Auréola","Máscara","Coroa","Roupa","Aura","Pegadas"};
 static final String[] styles={"Luna","Solar","Jade","Coral","Polar","Violeta","Rubi","Ouro","Prisma","Eclipse"};
 static void options(Module m){
   for(int i=0;i<keys.length;i++){
     String[] v=new String[11];v[0]=i==0?"Luna":"—";
     System.arraycopy(styles,0,v,1,10);if(i==0)v[1]="—";
     m.opt(keys[i],names[i],v);
   }
 }
 static int index(String value){for(int i=0;i<styles.length;i++)if(styles[i].equals(value))return i;return -1;}
 static int pick(String key){return index(COSMETICS.get(key));}
 private static final class Models {
  static final java.util.concurrent.CompletableFuture<Map<String,double[][][]>> all=java.util.concurrent.CompletableFuture.supplyAsync(Models::read);
  static Map<String,double[][][]> read(){
    try(var r=new java.io.InputStreamReader(Atelier.class.getResourceAsStream("/assets/peaceful/atelier.json"),java.nio.charset.StandardCharsets.UTF_8)){
     var obj=new com.google.gson.Gson().fromJson(r,com.google.gson.JsonObject.class);
     Map<String,double[][][]> data=new HashMap<>();
     for(String k:keys)data.put(k,new com.google.gson.Gson().fromJson(obj.get(k),double[][][].class));
     return data;
    }catch(Exception e){System.err.println("Peaceful Atelier "+e);return Map.of();}
  }
 }
 record Step(Vec3d pos,double yaw,long time){}
 static final ArrayDeque<Step> steps=new ArrayDeque<>();
 static java.lang.ref.WeakReference<Object> world=new java.lang.ref.WeakReference<>(null);
 static Vec3d last;
 static void tick(MinecraftClient mc){
  var p=mc.player;
  if(world.get()!=mc.world){world=new java.lang.ref.WeakReference<>(mc.world);last=null;steps.clear();}
  if(p==null||!COSMETICS.active()||pick("steps")<0){
    last=null;if(!steps.isEmpty())steps.clear();return;
  }
  if(!p.isOnGround()||p.isInvisible()||p.isSpectator())return;
  Vec3d v=new Vec3d(p.getX(),p.getY(),p.getZ());
  if(last==null||last.squaredDistanceTo(v)>.22){
   last=v;if(steps.size()>=10)steps.removeFirst();
   steps.addLast(new Step(v,toRadians(p.getYaw()),System.currentTimeMillis()));
  }
 }
 static boolean active(){return COSMETICS.active() && MinecraftClient.getInstance().player!=null;}
 static void draw(Vec3d cam,long now,float delta){
  if(!active())return;
  var mc=MinecraftClient.getInstance();var p=mc.player;
  if(p==null||p.isInvisible()||p.isSpectator())return;
  boolean hidden=mc.options.getPerspective().isFirstPerson()||p.isSwimming()||p.isSleeping();
  while(!steps.isEmpty()&&now-steps.peekFirst().time>1800)steps.removeFirst();
  if(hidden&&steps.isEmpty())return;
  var data=Models.all.getNow(null);if(data==null)return;
  Vec3d pos=p.getLerpedPos(delta).subtract(cam);
  double time=(now%3600000)/1000.;
  double crouch=p.isSneaking()?-.22:0;
  for(String k:keys){
   int i=pick(k);if(i<0)continue;
   var models=data.get(k);if(models==null)continue;
   if(k.equals("steps")){
    for(Step s:steps){
     double fade=min(1,max(0,(1800-(now-s.time))/520.));
     mesh(models[i],s.pos.subtract(cam),s.yaw,0,0,0,fade);
    }
    continue;
   }
   if(hidden)continue;
   boolean head=k.equals("mask")||k.equals("crown");
   double yaw=toRadians(head?p.getHeadYaw():p.bodyYaw),flap=0,bob=crouch;
   if(k.equals("wings"))flap=.28+.24*sin(time*(2.3+i*.12));
   if(k.equals("halo")||k.equals("aura")){
    yaw=time*(k.equals("halo")?.65:1.3);bob+=.035*sin(time*3);
   }
   mesh(models[i],pos,yaw,flap,bob,head?toRadians(p.getPitch()):0,1);
  }
 }
 // Each row stores a baked colour and four local vertices. No per-face allocations.
 private static void mesh(double[][] quads,Vec3d pos,double yaw,double flap,double bob,double pitch,double scale){
  double cs=cos(yaw),sn=sin(yaw),cp=cos(pitch),sp=sin(pitch),cf=cos(flap),sf=sin(flap);
  for(double[] b:quads){
   int col=(int)b[0];float r=(col>>16&255)/255f,g=(col>>8&255)/255f,bl=(col&255)/255f,l=1f;
   for(int j=1;j<=10;j+=3){
    double x=b[j]*scale,y=b[j+1]-1.5,z=b[j+2]*scale;
    if(flap!=0){
     double u=abs(x)-.12,v=z+.19;
     x=copySign(.12+u*cf+v*sf,x);
     z=-.19+v*cf-u*sf;
    }
    double depth=z*cp+y*sp;
    Fx.buf.vertex(Fx.mat,(float)(pos.x+x*cs-depth*sn),(float)(pos.y+1.5+bob+y*cp-z*sp),(float)(pos.z+x*sn+depth*cs)).color(r*l,g*l,bl*l,1f);
   }
  }
 }
}
