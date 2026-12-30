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
  if(n==90||n==120){
   var world=c.getField("field_1687").get(client);
   var net=c.getMethod("method_1562").invoke(client);
   for(int i=0;i<(n==90?2:1);i++){
    var profile=Class.forName("com.mojang.authlib.GameProfile").getConstructor(UUID.class,String.class).newInstance(new UUID(5L,n+i),"Test"+(n+i));
    var other=mc("745").getConstructors()[0].newInstance(world,profile,null);
    double x=(double)mc("1297").getMethod("method_23317").invoke(local);
    double y=(double)mc("1297").getMethod("method_23318").invoke(local);
    double z=(double)mc("1297").getMethod("method_23321").invoke(local);
    mc("1297").getMethod("method_5808",double.class,double.class,double.class,float.class,float.class).invoke(other,x+i,y,z-2,0f,0f);
    world.getClass().getMethod("method_2942",int.class,mc("1297")).invoke(world,9000+n+i,other);
    mc("1309").getField("field_6252").set(other,true);
    mc("1309").getField("field_6279").set(other,0);
    expected=n==90?null:other;
   }
   var packet=mc("2663").getConstructor(mc("1297"),byte.class).newInstance(local,(byte)2);
   net.getClass().getMethod("method_11148",mc("2663")).invoke(net,packet);
  }
  if(n==101||n==140){
   var field=Class.forName("peaceful.Duel").getDeclaredField("opponent");field.setAccessible(true);
   if(field.get(null)!=expected)throw new AssertionError("Rival at "+n+" "+field.get(null));
   System.out.println("LEGACY VERIFIED "+n);
   shot(client,n==101?"ambiguous":"unique");
  }
  if(n==155){System.out.println("WORLD COMPLETE");c.getMethod("method_1592").invoke(client);}
 }
 static Object expected; static int age;
}
