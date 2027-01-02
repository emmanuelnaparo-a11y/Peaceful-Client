package peaceful;
import net.minecraft.util.Identifier;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.*;
import java.util.Base64;

public final class Media {
    static volatile boolean playing;
    static volatile int position,duration;
    static String title(){return song.isEmpty()?Lang.t(status):song;}
    static String subtitle(){return artist.isBlank()?"Spotify":artist;}
    static int left,top;
    static float scale;
    static long drawn;
    public static boolean click(int button){
        var mc=net.minecraft.client.MinecraftClient.getInstance();
        if(button!=0||!(mc.currentScreen instanceof net.minecraft.client.gui.screen.ChatScreen)
           ||!enabled||song.isEmpty()||mc.options.hudHidden||System.nanoTime()-drawn>250000000L||scale<=0)return false;
        var win=mc.getWindow();
        double[] x={0}, y={0};
        org.lwjgl.glfw.GLFW.glfwGetCursorPos(win.getHandle(),x,y);
        double px=(x[0]*win.getScaledWidth()/win.getWidth()-left)/scale;
        double py=(y[0]*win.getScaledHeight()/win.getHeight()-top)/scale;
        if(py<37||py>=61||px<66||px>=198)return false;
        action(px<88?4:px<118?1:px<146?2:px<176?3:5);
        return true;
    }
    static final Identifier EMPTY=Identifier.of("peaceful","textures/gui/player_empty.png");
    static final Identifier PLAY=Identifier.of("peaceful","textures/gui/player_play.png");
    static final Identifier PAUSE=Identifier.of("peaceful","textures/gui/player_pause.png");
    static volatile long sampled;
    static double fraction(){
        if(duration<=0)return 0;
        double delta=playing?Math.min(2,(System.nanoTime()-sampled)/1e9):0;
        return Math.min(1,Math.max(0,(position+delta)/duration));
    }
    static boolean cover;
    private static byte[] source;
    private static final java.util.Map<Integer,Identifier> ids=new java.util.HashMap<>();
    private static final java.util.Set<Integer> sizes=new java.util.HashSet<>();
    /** Capa redimensionada para o tamanho exato em pixels; uma textura por tamanho usado. */
    static Identifier coverAt(int side){
        Identifier id=ids.computeIfAbsent(side,n->Identifier.of("peaceful","dynamic/cover_"+n));
        if(source==null)return null;
        if(!sizes.contains(side))try{CapeLocal.upload(id,Sharp.resize(source,side));sizes.add(side);}catch(Exception e){return null;}
        return id;
    }
    private static final BlockingQueue<Integer> commands=new ArrayBlockingQueue<>(4);
    private static volatile boolean enabled;
    private static volatile Process process;
    private static Thread thread;
    private static volatile String song="",artist="",status="Spotify";
    private static volatile byte[] art;
    private static long retry;
    static String line(boolean show){
        if(song.isEmpty())return status;
        String s=show&&!artist.isBlank()?song+" · "+artist:song;
        return s.length()>38?s.substring(0,37)+"…":s;
    }
    static void action(int n){
        if(enabled && n>=1 && n<=5)commands.offer(n);
    }
    static void stop(){
        enabled=false;Process p=process;if(p!=null)p.destroy();
        commands.clear();position=duration=0;playing=false;song="";artist="";art=null;source=null;sizes.clear();cover=false;
    }
    static void tick(){
        boolean active=Module.MEDIA.active()&&!Pulse.streamer();
        if(!active){if(enabled)stop();return;}
        enabled=true;
        if(!System.getProperty("os.name","").startsWith("Windows")){status="Requer Windows";return;}
        if((thread==null||!thread.isAlive())&&System.currentTimeMillis()>=retry){
            retry=System.currentTimeMillis()+30000;
            thread=new Thread(Media::run,"Peaceful-Media");thread.setDaemon(true);thread.start();
        }
        byte[] bytes=art;
        if(bytes!=null){
            art=null;cover=false;
            source=bytes.length>0?bytes:null;sizes.clear();cover=source!=null;
        }
    }
    private static String decode(String v){return new String(Base64.getDecoder().decode(v),StandardCharsets.UTF_8);}
    private static void run(){
        try(var resource=Media.class.getResourceAsStream("/assets/peaceful/media.txt")){
            String script=new String(resource.readAllBytes(),StandardCharsets.UTF_8);
            String exe=System.getenv("SystemRoot")+"\\System32\\WindowsPowerShell\\v1.0\\powershell.exe";
            Process p=new ProcessBuilder(exe,"-NoProfile","-NonInteractive","-WindowStyle","Hidden","-Command",script)
                    .redirectError(ProcessBuilder.Redirect.DISCARD).start();
            process=p;
            try(var read=p.inputReader(StandardCharsets.US_ASCII);var out=p.outputWriter(StandardCharsets.US_ASCII)){
                while(enabled && p.isAlive()){
                    Integer cmd=commands.poll(800,TimeUnit.MILLISECONDS);
                    out.write((cmd==null?0:cmd)+"\n");out.flush();
                    long until=System.currentTimeMillis()+7000;
                    while(enabled && !read.ready()&&p.isAlive()&&System.currentTimeMillis()<until) Thread.sleep(50);
                    if(!enabled||!read.ready())break;
                    String row=read.readLine();if(row==null)break;
                    String[] fields=row.split(":",-1);
                    if(fields.length==2 && fields[0].equals("volume")){
                        int level=Integer.parseInt(fields[1]);
                        net.minecraft.client.MinecraftClient.getInstance().execute(()->Pulse.message(
                            level<0?Lang.t("Volume do Spotify indisponível"):"Spotify  "+level+"%"));
                        continue;
                    }
                    if(fields.length!=6)continue;
                    playing=fields[3].equals("1");
                    position=Integer.parseInt(fields[4]);duration=Integer.parseInt(fields[5]);sampled=System.nanoTime();
                    String title=decode(fields[0]),who=decode(fields[1]);
                    if(!enabled)break;
                    if(!fields[2].equals("-"))art=Base64.getDecoder().decode(fields[2]);
                    artist=who;song=title;status="Sem mídia";
                }
            }
        }catch(Exception e){status="Mídia indisponível";}
        finally{
            Process p=process;if(p!=null)p.destroy();process=null;
            song="";artist="";art=new byte[0];status="Mídia indisponível";
        }
    }
}