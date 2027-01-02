package peaceful;
import java.nio.file.*;
import net.minecraft.client.MinecraftClient;
import net.fabricmc.loader.api.FabricLoader;
// Uma medição por pedido. Descarta trechos com tela aberta e os primeiros cinco segundos.
final class Bench {
 static final Path dir=FabricLoader.getInstance().getConfigDir();
 static final Path request=dir.resolve("peaceful-bench.request");
 static boolean checking=true,armed;
 static long start,last;
 static int frames,peak;
 static void tick(MinecraftClient mc){
  if(checking){checking=false;armed=Files.isRegularFile(request);}
  if(armed&&(mc.player==null||mc.currentScreen!=null||mc.isPaused()||mc.options.hudHidden)){start=last=0;frames=peak=0;}
 }
 static void frame(){
  if(!armed||MinecraftClient.getInstance().currentScreen!=null)return;
  long now=System.nanoTime();
  if(start==0){start=now;return;}
  long duration=now-start-5000000000L;
  if(duration<0)return;
  if(last!=0)peak=Math.max(peak,(int)((now-last)/1000000));
  last=now;frames++;
  if(duration<30000000000L)return;
  armed=false;
  String row=System.currentTimeMillis()+"\t"+Math.round(frames*1e9/duration)+"\t"+peak+"\n";
  java.util.concurrent.CompletableFuture.runAsync(()->{
    try{Files.writeString(dir.resolve("peaceful-bench.tsv"),row,StandardOpenOption.CREATE,StandardOpenOption.APPEND);
        Files.deleteIfExists(request);}
    catch(java.io.IOException e){System.err.println("Peaceful: benchmark indisponível");}
  });
 }
}
