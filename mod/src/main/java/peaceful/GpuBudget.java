package peaceful;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.TimeUnit;

/** An optional per-process Windows 3D target. Sampling never blocks rendering. */
final class GpuBudget {
    private static final int target=Integer.getInteger("peaceful.gpu",0);
    private static final int fixed=Integer.getInteger("peaceful.fps",0);
    private static final int ceiling=fixed>=30&&fixed<=240?fixed:Integer.MAX_VALUE;
    private static volatile int adaptive=120;
    private static volatile long last;
    private static boolean started;
    static int limit(){
        if(target<20||target>95||!System.getProperty("os.name","").startsWith("Windows"))return ceiling;
        if(!started){
            started=true;
            Thread t=new Thread(GpuBudget::sample,"Peaceful-GPU");
            t.setDaemon(true);t.start();
        }
        return Math.min(ceiling,last!=0&&System.nanoTime()-last<18000000000L?adaptive:60);
    }
    static int adjust(int fps,int load,int goal){
        if(Math.abs(load-goal)<=5)return fps;
        int step=load>goal?-Math.max(5,Math.min(30,(load-goal))):5;
        return Math.max(30,Math.min(240,fps+step));
    }
    private static void sample(){
        long pid=ProcessHandle.current().pid();
        String script="""
            $ErrorActionPreference='Stop'
            while([Console]::ReadLine() -eq 'poll'){
                $engines=Get-CimInstance Win32_PerfFormattedData_GPUPerformanceCounters_GPUEngine -Filter 'Name LIKE ''pid_PIDNUM_%engtype_3D%''' |
                    Where-Object {$_.Name.StartsWith('pid_PIDNUM'+'_')}
                $peak=($engines|Measure-Object UtilizationPercentage -Maximum).Maximum
                if($null -eq $peak){[Console]::WriteLine('-1')}else{[Console]::WriteLine([int]$peak)}
            }
            """.replace("PIDNUM",Long.toString(pid));
        Process worker=null;
        try{
            worker=new ProcessBuilder(System.getenv("SystemRoot")+"\\System32\\WindowsPowerShell\\v1.0\\powershell.exe",
                "-NoProfile","-NonInteractive","-WindowStyle","Hidden","-Command",script)
                .redirectError(ProcessBuilder.Redirect.DISCARD).start();
            try(var in=worker.inputReader(StandardCharsets.US_ASCII);var out=worker.outputWriter(StandardCharsets.US_ASCII)){
                int misses=0;
                while(worker.isAlive()){
                    out.write("poll\n");out.flush();
                    String row=in.readLine();
                    if(row==null)break;
                    int load=Integer.parseInt(row);
                    if(load>=0){
                        if(last==0)adaptive=Math.min(60,ceiling);
                        adaptive=Math.min(ceiling,adjust(adaptive,load,target));
                        last=System.nanoTime();misses=0;
                    }else if(++misses>=6)break;
                    TimeUnit.SECONDS.sleep(3);
                }
            }
        }catch(Exception ex){System.err.println("Peaceful GPU: "+ex);}
        finally{
            if(worker!=null)worker.destroy();
            last=0;
            System.err.println("Peaceful GPU: 3D telemetry unavailable. Using a maximum of 60 FPS.");
        }
    }
}
