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
        if(py<28||py>48||px<86||px>=158)return false;
        action(1+(int)((px-86)/24));
        return true;
    }
    static final Identifier COVER=Identifier.of("peaceful","dynamic/cover");
    static boolean cover;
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
        if(enabled && n>=1 && n<=3)commands.offer(n);
    }
    static void stop(){
        enabled=false;Process p=process;if(p!=null)p.destroy();
        commands.clear();song="";artist="";art=null;cover=false;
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
            if(bytes.length>0)try{CapeLocal.upload(COVER,bytes);cover=true;}catch(Exception ignored){}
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
                    if(fields.length!=6)continue;
                    playing=fields[3].equals("1");
                    position=Integer.parseInt(fields[4]);duration=Integer.parseInt(fields[5]);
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