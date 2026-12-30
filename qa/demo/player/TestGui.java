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
   for(var m:mods)module.getField("on").set(m,m.toString().equals("INVPHOTO"));
   var inv=mc("1657").getMethod("method_31548").invoke(local);
   var getStack=mc("1263").getMethod("method_5438",int.class);
   var setStack=mc("1263").getMethod("method_5447",int.class,mc("1799"));
   var totem=mc("1802").getField("field_8288").get(null);
   var empty=mc("1799").getField("field_8037").get(null);
   var remaining=Class.forName("peaceful.Totems").getDeclaredMethod("remaining",mc("1309"));
   remaining.setAccessible(true);
   var previous=new ArrayList<Object>();
   try{
    for(int i=0;i<=40;i++){
     previous.add(getStack.invoke(inv,i));
     if(i<=35||i==40)setStack.invoke(inv,i,(i==0||i==9||i==40)?mc("1792").getMethod("method_7854").invoke(totem):empty);
    }
    if(!remaining.invoke(null,local).equals("3"))throw new AssertionError("inventory total");
    setStack.invoke(inv,40,empty);
    if(!remaining.invoke(null,local).equals("2"))throw new AssertionError("offhand removed");
    System.out.println("TOTEMS 3 -> 2 VERIFIED");
   }finally{for(int i=0;i<previous.size();i++)setStack.invoke(inv,i,previous.get(i));}
   var file=new File("config/peaceful/inventory.png");
   var pic=javax.imageio.ImageIO.read(file);
   var copy=new java.awt.image.BufferedImage(pic.getWidth(),pic.getHeight(),1);
   copy.createGraphics().drawImage(pic,0,0,null);
   javax.imageio.ImageIO.write(copy,"jpg",new File(file.getParent(),"88f3ac5d59.jpg"));
   file.delete();
   set.invoke(client,mc("490").getConstructor(mc("1657")).newInstance(local));
  }
  if(n==78)shot(client,"player-inventory");
  if(n==80){
   set.invoke(client,new Object[]{null});
   for(var m:mods)if(m.toString().equals("MEDIA"))module.getField("on").set(m,true);
  }
  if(n>=83&&n<=100){
   var media=Class.forName("peaceful.Media");
   for(var e:Map.of("song","Luzes da Cidade","artist","Peaceful Demo","playing",true,"position",72,"duration",180).entrySet()){
    var f=media.getDeclaredField(e.getKey());f.setAccessible(true);f.set(null,e.getValue());
   }
   if(n==83){
    var pic=javax.imageio.ImageIO.read(new File("config/peaceful/88f3ac5d59.jpg"));
    var cover=new java.awt.image.BufferedImage(64,64,1);
    cover.createGraphics().drawImage(pic,0,0,64,64,null);
    var out=new ByteArrayOutputStream();javax.imageio.ImageIO.write(cover,"png",out);
    var f=media.getDeclaredField("art");f.setAccessible(true);f.set(null,out.toByteArray());
   }
  }
  if(n==95)shot(client,"player-music");
  if(n==101){
   for(var m:mods)module.getField("on").set(m,false);
   gui=Class.forName("peaceful.ClickGui").getConstructor().newInstance();
   set.invoke(client,gui);
  }
  if(n==105||n==148){
   var open=gui.getClass().getDeclaredMethod("open",module);open.setAccessible(true);
   for(var m:mods)if(m.toString().equals(n==105?"TARGETRING":"KILLFX")){
    var f=module.getDeclaredField("values");f.setAccessible(true);
    ((Map)f.get(m)).put("estilo",n==105?2:6);
    open.invoke(gui,m);
   }
  }
  if(n==142||n==167||n==185||n==204)shot(client,"player-"+n);
  if(n==215){System.out.println("PLAYER COMPLETE");c.getMethod("method_1592").invoke(client);}
 }
 static int age;
}
