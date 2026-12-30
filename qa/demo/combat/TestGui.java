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
  if(n==65||n==125||n==185){
   if(n==125||n==185)for(Object mod:mods)if(mod.toString().equals("POPTWEAKS")){
    var f=module.getDeclaredField("values");f.setAccessible(true);
    var map=(Map<String,Integer>)f.get(mod);
    map.put("tam",n==125?4:3);map.put("pos",0);
   }
   var renderer=c.getField("field_1773").get(client);
   var totem=mc("1802").getField("field_8288").get(null);
   var stack=mc("1792").getMethod("method_7854").invoke(totem);
   renderer.getClass().getMethod("method_3189",mc("1799")).invoke(renderer,stack);
  }
  if(n==84||n==144||n==204)shot(client,"test-"+n);
  if(n>=238 && n<=245){
   var profile=Class.forName("com.mojang.authlib.GameProfile").getConstructor(UUID.class,String.class).newInstance(new UUID(1L,8L),"PlayerA");
   var other=mc("745").getConstructors()[0].newInstance(c.getField("field_1687").get(client),profile,null);
   var combat=Class.forName("peaceful.Combat");
   var attack=combat.getDeclaredMethod("hit",mc("1309"),boolean.class);attack.setAccessible(true);
   var death=combat.getMethod("deathNotice",mc("1297"));
   attack.invoke(null,other,false);death.invoke(null,other);death.invoke(null,other);
   var streak=combat.getDeclaredField("streak");streak.setAccessible(true);
   if(streak.getInt(null)!=n-237)throw new AssertionError("Duplicate");
   System.out.println("STREAK VERIFIED");
  }
  if(n==257||n==285){
   var profile=Class.forName("com.mojang.authlib.GameProfile").getConstructor(UUID.class,String.class).newInstance(new UUID(1L,n),n==257?"PlayerB":"PlayerC");
   var other=mc("745").getConstructors()[0].newInstance(c.getField("field_1687").get(client),profile,null);
   var duel=Class.forName("peaceful.Duel");
   var hurt=duel.getMethod("hurt",mc("1297"));
   if(n==257){
    var attack=Class.forName("peaceful.Combat").getDeclaredMethod("hit",mc("1309"),boolean.class);attack.setAccessible(true);
    attack.invoke(null,other,false);hurt.invoke(null,other);
   }else{
    mc("1309").getMethod("method_6015",mc("1309")).invoke(local,other);
    hurt.invoke(null,local);
   }
   expected=other;
  }
  if(n==274||n==306||n==385){
   var field=Class.forName("peaceful.Duel").getDeclaredField("opponent");field.setAccessible(true);
   if(field.get(null)!=(n==385?null:expected))throw new AssertionError("Rival at "+n);
   System.out.println("DUEL VERIFIED "+n);
   shot(client,n==274?"hud-out":n==306?"hud-in":"expired");
  }
  if(n==395){
   gui=Class.forName("peaceful.ClickGui").getConstructor().newInstance();
   c.getMethod("method_1507",mc("437")).invoke(client,gui);
  }
  if(n==430)shot(client,"menu-final");
  if(n==455){System.out.println("WORLD COMPLETE");c.getMethod("method_1592").invoke(client);}
 }
 static Object expected; static int age;
}
