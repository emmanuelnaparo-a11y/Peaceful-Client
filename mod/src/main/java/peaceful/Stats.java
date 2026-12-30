package peaceful;
import java.io.*;
import java.nio.file.*;
import java.util.*;
import java.util.concurrent.*;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.MinecraftClient;

final class Stats {
    private static final Path DIR=FabricLoader.getInstance().getConfigDir();
    private static final ExecutorService writer=Executors.newSingleThreadExecutor(r->{Thread t=new Thread(r,"Peaceful-Stats");t.setDaemon(true);return t;});
    private static int kills,deaths,peak,frames;
    private static long last,elapsed,base;
    private static String server="";
    private static final Map<String,List<String>> layouts=new HashMap<>();
    static void event(boolean win,int streak){if(win)kills++;else deaths++;peak=Math.max(peak,streak);}
    static void frame(){frames++;}
    static void tick(MinecraftClient mc){
        long now=System.currentTimeMillis();
        var entry=mc.getCurrentServerEntry();
        String next=mc.player==null||!Module.AUTOHUD.active()||Pulse.streamer()?"":mc.isInSingleplayer()?"local":entry==null?"":UUID.nameUUIDFromBytes(entry.address.toLowerCase(Locale.ROOT).getBytes(java.nio.charset.StandardCharsets.UTF_8)).toString();
        if(!server.equals(next)){
            if(!server.isEmpty())saveLayout();
            else layouts.put("",layout());
            server=next;
            var data=layouts.get(next);
            if(data==null){
                var f=DIR.resolve("peaceful-hud-"+next+".txt");
                try{if(Files.isRegularFile(f)&&Files.size(f)<65536)data=Files.readAllLines(f);}catch(IOException ignored){}
            }
            for(String line:data==null?layouts.getOrDefault("",List.of()):data){
                try{
                    String[] v=line.split(" ");Module m=Module.valueOf(v[0]);
                    if(!m.isHud())continue;
                    float x=Float.parseFloat(v[1]),y=Float.parseFloat(v[2]);int s=Integer.parseInt(v[3]);
                    if(x>=0&&x<=1&&y>=0&&y<=1&&s>=25&&s<=400){m.px=x;m.py=y;m.scale=s;m.on=Boolean.parseBoolean(v[4]);}
                }catch(RuntimeException ignored){}
            }
        }
        if(mc.player!=null&&!mc.isPaused()){
            if(last!=0)elapsed+=Math.min(1000,Math.max(0,now-last));
            last=now;
            if(base==0)base=now;
            if(now-base>=60000)flush();
        }else{if(last!=0)flush();last=0;frames=0;}
    }
    private static List<String> layout(){
        List<String> l=new ArrayList<>();
        for(Module m:Module.values())if(m.isHud())l.add(m.name()+" "+m.px+" "+m.py+" "+m.scale+" "+m.on);
        return l;
    }
    static void saveLayout(){
        if(server.isEmpty()||writer.isShutdown())return;
        var data=layout();layouts.put(server,data);
        var f=DIR.resolve("peaceful-hud-"+server+".txt");
        writer.execute(()->{try{Files.write(f,data);}catch(IOException e){System.err.println("Peaceful HUD: "+e);}});
    }
    private static void flush(){
        if(elapsed<1&&kills+deaths==0){base=0;frames=0;return;}
        Runtime rt=Runtime.getRuntime();
        String row=java.time.LocalDate.now()+"\t"+elapsed+"\t"+kills+"\t"+deaths+"\t"+peak+"\t"+Math.round(frames*1000./Math.max(1000,elapsed))+"\t"+((rt.totalMemory()-rt.freeMemory())>>20)+"\n";
        writer.execute(()->{try{Files.writeString(DIR.resolve("peaceful-stats.tsv"),row,StandardOpenOption.CREATE,StandardOpenOption.APPEND);}catch(IOException e){System.err.println("Peaceful stats: "+e);}});
        kills=deaths=peak=frames=0;elapsed=base=0;
    }
    static void stop(){saveLayout();flush();writer.shutdown();try{writer.awaitTermination(2,TimeUnit.SECONDS);}catch(InterruptedException e){Thread.currentThread().interrupt();}}
}
