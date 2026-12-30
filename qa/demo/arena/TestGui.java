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
  var set=c.getMethod("method_1507",mc("437"));
  if(n==20||n==50)set.invoke(client,new Object[]{null});
  if(n==55){
   module=Class.forName("peaceful.Module");mods=module.getEnumConstants();
   for(var m:mods)module.getField("on").set(m,Set.of("NSTUFF","SHULKERTIPS").contains(m.toString()));
   var inv=mc("1657").getMethod("method_31548").invoke(local);
   for(int ix:new int[]{0,40}){
    var item=mc("1802").getField(ix==0?"field_8802":"field_8288").get(null);
    var stack=mc("1792").getMethod("method_7854").invoke(item);
    mc("1263").getMethod("method_5447",int.class,mc("1799")).invoke(inv,ix,stack);
   }
   mc("1297").getMethod("method_36456",float.class).invoke(local,0f);
   mc("1297").getMethod("method_36457",float.class).invoke(local,10f);
   if(mc("1297").getMethod("method_24515")!=null){
    var pos=mc("1297").getMethod("method_24515").invoke(local);
    var world=c.getField("field_1687").get(client);
    var glass=mc("2246").getField("field_10033").get(null);
    var state=mc("2248").getMethod("method_9564").invoke(glass);
    var add=mc("2338").getMethod("method_10069",int.class,int.class,int.class);
    var place=world.getClass().getMethod("method_8652",mc("2338"),mc("2680"),int.class);
    for(int x=-3;x<3;x++)for(int z=-3;z<3;z++)for(int y=-1;y<5;y++)
     if(x==-3||x==2||z==-3||z==2||y==-1||y==4)place.invoke(world,add.invoke(pos,x,y,z),state,3);
   }
  }
  if(n==95)shot(client,"arena-edge");
  if(n==100){
   var test=Class.forName("peaceful.Combat").getDeclaredMethod("test",c);test.setAccessible(true);test.invoke(null,client);
  }
  if(n==113||n==132)shot(client,"arena-glass"+n);
  if(n==143&&Boolean.getBoolean("qa.shulker")){
   var inv=mc("1657").getMethod("method_31548").invoke(local);
   var stack=mc("1792").getMethod("method_7854");
   var box=stack.invoke(mc("1802").getField("field_8545").get(null));
   var sword=stack.invoke(mc("1802").getField("field_8802").get(null));
   var charm=stack.invoke(mc("1802").getField("field_8288").get(null));
   var data=mc("9288").getMethod("method_57493",List.class).invoke(null,List.of(sword,charm,sword,charm));
   mc("1799").getMethod("method_57379",mc("9331"),Object.class).invoke(box,mc("9334").getField("field_49622").get(null),data);
   for(int i=9;i<=35;i++)mc("1263").getMethod("method_5447",int.class,mc("1799")).invoke(inv,i,box);
   set.invoke(client,mc("490").getConstructor(mc("1657")).newInstance(local));
  }
  if(n==162)shot(client,"arena-shulker");
  if(n==168){
   gui=Class.forName("peaceful.ClickGui").getConstructor().newInstance();set.invoke(client,gui);
  }
  if(n>=170){
   int step=(n-170)/30;
   if(step==5){System.out.println("ARENA COMPLETE");c.getMethod("method_1592").invoke(client);return;}
   if((n-170)%30==0){
    var open=gui.getClass().getDeclaredMethod("open",module);open.setAccessible(true);
    for(var m:mods)if(m.toString().equals(new String[]{"HITSPARK","POPTWEAKS","MARKER","JUMPCIRCLE","NSTUFF"}[step]))open.invoke(gui,m);
   }
   if((n-170)%30==22)shot(client,"arena-preview"+step);
  }
 }
 static int age;
}
