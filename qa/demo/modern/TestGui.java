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
   for(Object mod:mods)module.getField("on").set(mod,Set.of("POPTWEAKS","STREAKS","KILLFEED").contains(mod.toString()));
   for(Object mod:mods)if(mod.toString().equals("POPTWEAKS")){
    var f=module.getDeclaredField("values");f.setAccessible(true);
    var map=(Map<String,Integer>)f.get(mod);map.put("pos",4);map.put("tam",0);
   }
   for(Object mod:mods)if(mod.toString().equals("KILLFEED"))module.getField("py").set(mod,.11f);
   System.out.println("WORLD READY");
  }
  if(n==93||n==121){
   var profile=Class.forName("com.mojang.authlib.GameProfile").getConstructor(UUID.class,String.class).newInstance(new UUID(1L,n),n==93?"PlayerB":"PlayerC");
   var other=mc("745").getConstructors()[0].newInstance(c.getField("field_1687").get(client),profile);
   var world=c.getField("field_1687").get(client);
   world.getClass().getMethod("method_53875",mc("1297")).invoke(world,other);
   var sources=mc("1297").getMethod("method_48923").invoke(local);
   var damage=sources.getClass().getMethod("method_48802",mc("1657")).invoke(sources,n==93?local:other);
   var packet=mc("8143").getConstructor(mc("1297"),mc("1282")).newInstance(n==93?other:local,damage);
   var net=c.getMethod("method_1562").invoke(client);
   net.getClass().getMethod("method_49034",mc("8143")).invoke(net,packet);
   expected=other;
  }
  if(n==110||n==142||n==221){
   var field=Class.forName("peaceful.Duel").getDeclaredField("opponent");field.setAccessible(true);
   if(field.get(null)!=(n==221?null:expected))throw new AssertionError("Rival at "+n);
   System.out.println("DUEL VERIFIED "+n);
   shot(client,n==110?"hud-out":n==142?"hud-in":"expired");
  }
  if(n==235){System.out.println("WORLD COMPLETE");c.getMethod("method_1592").invoke(client);}
 }
 static Object expected; static int age;
}
