package peaceful;

import java.nio.file.*;
import java.util.*;
import net.minecraft.client.MinecraftClient;
import net.fabricmc.loader.api.FabricLoader;

final class Benchmark {
    private static long previous, elapsed, duration;
    private static int count;
    private static boolean running;
    private static final int[] histogram=new int[10001];
    private static String result="";
    static void start(){
        Arrays.fill(histogram,0);
        running=true;previous=0;count=0;elapsed=-3000000000L;
        duration=Module.BENCH.number("time")*1000000000L;
    }
    static void frame(MinecraftClient mc){
        if(!running)return;
        if(!Module.BENCH.active()||mc.player==null){running=false;return;}
        if(mc.isPaused()||mc.currentScreen!=null){previous=0;return;}
        long now=System.nanoTime(),dt=previous==0?0:now-previous;previous=now;
        if(dt<=0)return;
        if(elapsed<0){elapsed=Math.min(0,elapsed+dt);return;}
        elapsed+=dt;
        histogram[(int)Math.min(10000,Math.round(dt/100000.))]++;count++;
        if(elapsed<duration)return;
        running=false;
        int slow=Math.max(1,(count+99)/100),left=slow;
        long sum=0;
        for(int i=10000;i>=0&&left>0;i--){
            int n=Math.min(left,histogram[i]);sum+=(long)n*i;left-=n;
        }
        long avg=Math.round(count*1e9/elapsed),low=Math.round(slow*10000./Math.max(1,sum));
        result=avg+" FPS   ·   1% low "+low;
        Pulse.message(Lang.t("Teste concluído")+" · "+result);
        var file=FabricLoader.getInstance().getConfigDir().resolve("peaceful-bench.tsv");
        String row=System.currentTimeMillis()+"\t"+avg+"\t"+low+"\t"+duration/1000000000L+"\t"+mc.getWindow().getFramebufferWidth()+"x"+mc.getWindow().getFramebufferHeight()+"\n";
        try{Files.writeString(file,row,StandardOpenOption.CREATE,StandardOpenOption.APPEND);}
        catch(java.io.IOException ex){System.err.println("Peaceful benchmark: "+ex);}
    }
    static List<String> lines(){
        if(!running)return result.isEmpty()?List.of():List.of(result);
        return List.of(elapsed<0?Lang.t("Aquecimento")+"  "+(-elapsed/1000000000L+1)+"s":"Benchmark  "+((duration-elapsed)/1000000000L+1)+"s");
    }
}
