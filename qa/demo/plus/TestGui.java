import java.lang.reflect.*;
import java.util.*;
import java.io.*;
public class TestGui {
 static int ticks;
 static Object gui;
 static Class<?> module;
 static Object[] mods;
 static Class<?> mc(String name)throws Exception{return Class.forName("net.minecraft.class_"+name);}
 public static void init()throws Exception{
  var event=Class.forName("net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents").getField("END_CLIENT_TICK").get(null);
  var iface=Class.forName("net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents$EndTick");
  var handler=Proxy.newProxyInstance(iface.getClassLoader(),new Class[]{iface},(proxy,fn,args)->{
   if(fn.getName().equals("onEndTick")){
    try{tick(args[0]);}catch(Throwable e){e.printStackTrace();args[0].getClass().getMethod("method_1592").invoke(args[0]);}
   }
   return null;
  });
  Class.forName("net.fabricmc.fabric.api.event.Event").getMethod("register",Object.class).invoke(event,handler);
 }
 static void shot(Object client,String name)throws Exception{
  Object fb=client.getClass().getMethod("method_1522").invoke(client);
  for(var m:mc("318").getMethods())if(m.getName().equals("method_22690")&&m.getParameterCount()==4)
   m.invoke(null,new File("."),name+".png",fb,(java.util.function.Consumer<Object>)s->{}); else if(m.getName().equals("method_22690")&&m.getParameterCount()==5)m.invoke(null,new File("."),name+".png",fb,1,(java.util.function.Consumer<Object>)s->{});
 }
 static void tick(Object client)throws Exception{
  var c=client.getClass();
  if(c.getMethod("method_18506").invoke(client)!=null)return;
  if(++ticks==40){
   var title=mc("442").getConstructor().newInstance();
   Field field=mc("437").getDeclaredField("field_22787");field.setAccessible(true);field.set(title,client);
   var launch=mc("442").getDeclaredMethod("method_19858",boolean.class,mc("4185"));launch.setAccessible(true);
   launch.invoke(title,new File("saves/Demo_World/level.dat").exists(),null);
   return;
  }
  var local=c.getField("field_1724").get(client);
  if(local==null)return;
  int n=++age;
  if(n==20||n==50||n==60||n==118||n==180||n==239)c.getMethod("method_1507",mc("437")).invoke(client,new Object[]{null});
  if(n==55){
   module=Class.forName("peaceful.Module");mods=module.getEnumConstants();
   for(Object mod:mods)module.getField("on").set(mod,Set.of("PHYSICS","SMOOTHSLOT","GLINT","INVPHOTO","BAG","BENCH","PVPSTATS","ANNOUNCE","STREAKS","KILLFEED","KILLCOUNT").contains(mod.toString()));
   for(Object mod:mods)if(mod.toString().equals("BENCH")){
    var f=module.getDeclaredField("values");f.setAccessible(true);
    var map=(Map<String,Integer>)f.get(mod);map.put("time",1);
   }
   for(Object mod:mods)if(mod.toString().equals("KILLFEED"))module.getField("py").set(mod,.11f);
   System.out.println("WORLD READY");
  }
  if(n==72){
   var inventory=mc("1657").getMethod("method_31548").invoke(local);
   var world=c.getField("field_1687").get(client);
   int[] ids={8367,8288,8634,8802};
   for(int i=0;i<4;i++){
    var item=mc("1802").getField("field_"+ids[i]).get(null);
    var stack=mc("1792").getMethod("method_7854").invoke(item);
    if(i%2==0)mc("1799").getMethod("method_7939",int.class).invoke(stack,16);
    mc("1263").getMethod("method_5447",int.class,mc("1799")).invoke(inventory,9+i,stack);
    double x=(double)mc("1297").getMethod("method_23317").invoke(local);
    double y=(double)mc("1297").getMethod("method_23318").invoke(local);
    double z=(double)mc("1297").getMethod("method_23321").invoke(local);
    var drop=mc("1542").getConstructor(mc("1937"),double.class,double.class,double.class,mc("1799")).newInstance(world,x-1+i*.6,y+.7,z+2,stack);
    try{world.getClass().getMethod("method_53875",mc("1297")).invoke(world,drop);}
    catch(NoSuchMethodException ex){world.getClass().getMethod("method_2942",int.class,mc("1297")).invoke(world,9900+i,drop);}
   }
   mc("1297").getMethod("method_36456",float.class).invoke(local,0f);
   mc("1297").getMethod("method_36457",float.class).invoke(local,30f);
  }
  if(n==77){
   var inv=mc("490").getConstructor(mc("1657")).newInstance(local);
   c.getMethod("method_1507",mc("437")).invoke(client,inv);
  }
  if(n==99)shot(client,"inventory-photo");
  if(n==130){
   var start=Class.forName("peaceful.Benchmark").getDeclaredMethod("start");start.setAccessible(true);start.invoke(null);
  }
  if(n==149)shot(client,"inventory-hud");
  if(n==180){
   var combat=Class.forName("peaceful.Combat");
   var attack=combat.getDeclaredMethod("hit",mc("1309"),boolean.class);attack.setAccessible(true);
   var death=combat.getMethod("deathNotice",mc("1297"));
   Object[] others=new Object[3];
   for(int i=0;i<3;i++){
    var profile=Class.forName("com.mojang.authlib.GameProfile").getConstructor(UUID.class,String.class).newInstance(new UUID(3L,7L+i),"Rival"+i);
    var ctor=mc("745").getConstructors()[0];var w=c.getField("field_1687").get(client);
    others[i]=ctor.getParameterCount()==3?ctor.newInstance(w,profile,null):ctor.newInstance(w,profile);
    attack.invoke(null,others[i],false);
   }
   var feed=Class.forName("peaceful.Match").getMethod("message",String.class);
   feed.invoke(null,"Other matou Rival1");
   feed.invoke(null,"HudTester matou Rival0");
   feed.invoke(null,"Rival2 was slain by HudTester");
   for(Object e:others)death.invoke(null,e);
   var streak=combat.getDeclaredField("streak");streak.setAccessible(true);
   if(streak.getInt(null)!=2)throw new AssertionError("Bad credit: "+streak.getInt(null));
   System.out.println("CREDITS OK");
  }
  if(n==197)shot(client,"double");
  if(n>=500 && finished==0){
   var running=Class.forName("peaceful.Benchmark").getDeclaredField("running");running.setAccessible(true);
   if(!running.getBoolean(null))finished=n;
   if(n>=1800)throw new AssertionError("Benchmark timed out");
  }
  if(finished>0 && n==finished+12)shot(client,"bench");
  if(finished>0 && n==finished+30){System.out.println("WORLD COMPLETE");c.getMethod("method_1592").invoke(client);}
 }
 static int age,finished;
}
