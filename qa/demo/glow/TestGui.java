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
   for(Object mod:mods){
    boolean on=mod.toString().equals("HANDGLOW");
    module.getField("on").set(mod,on);
    if(on){var f=module.getDeclaredField("values");f.setAccessible(true);values=(Map<String,Integer>)f.get(mod);}
   }
   mc("1297").getMethod("method_36456",float.class).invoke(local,135f);
   mc("1297").getMethod("method_36457",float.class).invoke(local,13f);
  }
  if(n<60)return;
  int step=(n-60)/22;
  if((n-60)%22==0){
   if(step==15){System.out.println("GLOW COMPLETE");c.getMethod("method_1592").invoke(client);return;}
   int view=step<6||step>=13?0:step==12?2:1;
   if(step==6||step==12)mc("1297").getMethod("method_36456",float.class).invoke(local,step==6?315f:135f);
   var opts=c.getField("field_1690").get(client);
   opts.getClass().getMethod("method_31043",mc("5498")).invoke(opts,mc("5498").getEnumConstants()[view]);
   int style=step%6;
   values.put("style",style);values.put("palette",new int[]{0,1,4,3,2,0}[style]);
   if(step==13){
    var inv=mc("1657").getMethod("method_31548").invoke(local);
    var sword=mc("1802").getField("field_8802").get(null);
    var stack=mc("1792").getMethod("method_7854").invoke(sword);
    mc("1263").getMethod("method_5447",int.class,mc("1799")).invoke(inv,0,stack);
   }
  }
  if((n-60)%22==18)shot(client,"glow-"+step);
 }
 static int age;
 static Map<String,Integer> values;
}
