"""Exercita contagem, perfis e indicador sem abrir o Minecraft."""
from pathlib import Path
import subprocess,tempfile,shutil
j=Path('mod/src/main/java/peaceful')
source='''import java.util.*;
import java.util.regex.*;
import java.io.*;
import java.util.zip.*;
import java.nio.charset.StandardCharsets;
class SessionTest {
static class Pulse {static void message(String s){}}
static class Atelier {static void options(Module m){}}
'''
for name in ['MatchLog','SprintLabel','Module','Movable','ProfileCode']:
 s=(j/(name+'.java')).read_text('utf8')
 source+='\n'.join(l for l in s.splitlines() if not l.startswith(('package ','import '))).replace('final class ','static final class ')+'\n'
source+='''
static void check(boolean b,String s){if(!b)throw new AssertionError(s);}
static void test(){
 var m=new MatchLog();
 m.hit("Ana",0);m.hit("Leo",100);
 m.death("Ana",200);m.death("Ana",201);
 m.message("Manel","§c[PvP] Ana foi morta por Manel!",220);
 m.message("Manel","Você matou Ana",230);
 m.tick(1200,true);check(m.kills==1,"dedup");
 m.death("Leo",1300);m.tick(2300,true);check(m.kills==2,"second target");
 m.hit("Gui",2400);m.death("Gui",2600);m.message("Manel","Gui was slain by Maria",2650);
 m.tick(3500,true);check(m.kills==2,"other killer");
 m.hit("Lea",3600);m.death("Lea",3700);m.revive("Lea");m.tick(4800,true);
 m.hit("Joe",5000);m.death("Joe",5500);m.tick(6600,false);
 m.hit("Nick",7000);m.death("Nick",17000);m.tick(18100,true);
 m.message("Manel","<Alex> Manel matou Ana",18101);
 check(m.kills==2,"totem, manual, timeout, chat");
 m.message("Manel","Gabriel was shot by Manel using bow",18102);
 m.message("Manel","Manel matou Bia",18103);
 m.message("Manel","You killed Carl!",18104);
 m.message("Manel","Você matou Sol",18105);
 check(m.kills==6,"messages");
 m.alive(false);m.alive(false);m.alive(true);m.alive(false);
 check(m.deaths==2,"respawn");m.clear();check(m.kills==0&&m.deaths==0,"reset");
 check(Module.SPRINT.isHud()&&Module.SPRINT.is("ind")&&Module.COMBATSTATS.isHud(),"hud");
 check(SprintLabel.clean("  ").equals("Auto Sprint Toggled"),"default");
 String custom="Correndo rápido ⚡";
 var code=ProfileCode.encode(List.of("SPRINT true false 0 100 0.0 0.9 ind=1",SprintLabel.line(custom)));
 ProfileCode.apply(ProfileCode.decode(code));
 check(Module.SPRINT.on&&!Module.SPRINT.is("ind")&&SprintLabel.value.equals(custom),"share");
 Module.SPRINT.reset();check(SprintLabel.value.equals(SprintLabel.DEFAULT)&&Module.SPRINT.is("ind"),"restore");
 Module.TSPRINT.on=true;Module.SPRINT.toggle();check(!Module.TSPRINT.on,"sprint conflict");
 System.out.println("OK 104 - contagem, mensagens, sprint e Profile");
}
}
SessionTest.test();
/exit
'''
with tempfile.TemporaryDirectory() as tmp:
 f=Path(tmp)/'check.jsh';f.write_text(source,'utf8')
 cmd=['jshell'] if shutil.which('jshell') else ['java','-m','jdk.jshell/jdk.internal.jshell.tool.JShellToolProvider']
 r=subprocess.run(cmd+['--execution','local',str(f)],capture_output=True,encoding='utf8')
 print(r.stdout,r.stderr[:1300])
 assert 'OK 104' in r.stdout
