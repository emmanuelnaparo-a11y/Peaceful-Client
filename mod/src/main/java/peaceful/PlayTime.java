package peaceful;
import java.io.*;
import java.nio.file.*;
import java.util.Properties;
import java.util.concurrent.*;
import net.minecraft.client.MinecraftClient;
import net.fabricmc.loader.api.FabricLoader;

/** Conta apenas ticks dentro de um mundo. Uma fila por processo, sem enviar endereços. */
final class PlayTime {
    private static final Path DIR=FabricLoader.getInstance().getConfigDir();
    private static final Path FILE=DIR.resolve("peaceful-tempo.tsv");
    private static final ExecutorService WRITER=Executors.newSingleThreadExecutor(r->{
        Thread t=new Thread(r,"Peaceful-Tempo");t.setDaemon(true);return t;
    });
    private static final Properties saved=new Properties();
    private static String server="";
    private static long last,elapsed;
    private static boolean initialized;
    static void tick(MinecraftClient mc){
        long now=System.nanoTime();
        var entry=mc.getCurrentServerEntry();
        String key=mc.player==null||mc.world==null||Pulse.streamer()?"":mc.isInSingleplayer()?"Singleplayer":entry==null?"":entry.address;
        if(!server.equals(key)){
            flush();server=key;
        }else if(!key.isBlank()&&last!=0&&!mc.isPaused()){
            elapsed+=Math.min(1000,(now-last)/1000000);
            if(elapsed>=60000)flush();
        }
        last=now;
    }
    private static void flush(){
        if(server.isBlank()||elapsed<=0)return;
        String key=server.replaceAll("[\\p{Cntrl}]","").toLowerCase(java.util.Locale.ROOT);
        long add=elapsed;elapsed=0;
        WRITER.execute(()->{
            try{
                if(!initialized){
                    if(Files.isRegularFile(FILE)&&Files.size(FILE)<1048576)
                        for(String row:Files.readAllLines(FILE)){
                            String[] pair=row.split("\t");
                            if(pair.length==2&&pair[1].matches("[0-9]{1,15}"))saved.setProperty(pair[0],pair[1]);
                        }
                    initialized=true;
                }
                saved.setProperty(key,String.valueOf(Long.parseLong(saved.getProperty(key,"0"))+add));
                Path temp=Files.createTempFile(DIR,"tempo",".tmp");
                try{
                    try(var w=Files.newBufferedWriter(temp)){
                        for(String k:saved.stringPropertyNames())w.write(k+"\t"+saved.getProperty(k)+"\n");
                    }
                    Files.move(temp,FILE,StandardCopyOption.REPLACE_EXISTING);
                }finally{Files.deleteIfExists(temp);}
            }catch(IOException ex){System.err.println("Peaceful: erro ao salvar tempo local.");}
        });
    }
    static void stop(){
        flush();WRITER.shutdown();
        try{WRITER.awaitTermination(1200,TimeUnit.MILLISECONDS);}catch(InterruptedException e){Thread.currentThread().interrupt();}
    }
}