"""Run production Match logic against isolated combat events."""
from pathlib import Path
import tempfile,subprocess
src=Path(__file__).resolve().parents[1]/'mod/src/main/java/peaceful'
with tempfile.TemporaryDirectory() as tmp:
 root=Path(tmp)
 files={
 'peaceful/Module':(src/'Module.java').read_text('utf8'),
 'peaceful/Match':(src/'Match.java').read_text('utf8'),
 'net/minecraft/entity/LivingEntity':"""package net.minecraft.entity;
 public class LivingEntity{public LivingEntity getName(){return this;}public String getString(){return "";}
 public boolean isAlive(){return true;} public boolean isDead(){return false;}
 public boolean isRemoved(){return false;} public int getHealth(){return 20;}
 }""",
 'net/minecraft/entity/player/PlayerEntity':"""package net.minecraft.entity.player;
 public class PlayerEntity extends net.minecraft.entity.LivingEntity{
 String name;public PlayerEntity(String n){name=n;}
 public PlayerEntity getName(){return this;}public String getString(){return name;}
 }""",
 'net/minecraft/client/MinecraftClient':"""package net.minecraft.client;
 public class MinecraftClient{
 static MinecraftClient mc=new MinecraftClient(); public static MinecraftClient getInstance(){return mc;}
 public net.minecraft.entity.player.PlayerEntity player=new net.minecraft.entity.player.PlayerEntity("Alpha");
 public Object world;public Object getNetworkHandler(){return this;}
 }""",
 'peaceful/Events':"""package peaceful;
 import net.minecraft.entity.player.PlayerEntity;
 import net.minecraft.entity.LivingEntity;
 class Combat{
 static int streak;
 static void sound(Module m,String name){}
 static void deathNotice(LivingEntity e){credit(e,false);}
 static void credit(LivingEntity e,boolean server){if(Match.credit(e,server)){streak++;Match.win();}}
 }
 class Pulse{static void message(String s){}}
 class Lang{static String t(String s){return s;}}
 public class Events{
 public static void main(String[] args){
 PlayerEntity a=new PlayerEntity("Beta"),b=new PlayerEntity("Gamma");
 Match.attack(a);Match.damage(a,true);Match.stolen(a);Combat.deathNotice(a);
 assert Match.kills==0;
 Match.message("Delta matou Beta");assert Match.kills==0;
 Match.attack(b);Combat.deathNotice(b);assert Match.kills==0;
 Match.message("Gamma was slain by Alpha");assert Match.kills==1;
 Match.message("Alpha matou Gamma");assert Match.kills==1;
 PlayerEntity c=new PlayerEntity("Epsilon");
 Match.attack(c);Match.damage(c,true);Combat.deathNotice(c);assert Match.kills==2;
 Match.message("Epsilon was slain by Alpha");assert Match.kills==2;
 PlayerEntity d=new PlayerEntity("Zeta");
 Match.attack(d);Match.damage(d,true);Match.stolen(d);Match.damage(d,true);Combat.deathNotice(d);assert Match.kills==3;
 System.out.println("OK last hit, assist, delayed confirmation, duplicate");
 }
 }"""}
 paths=[]
 for name,s in files.items():
  p=root/(name+'.java');p.parent.mkdir(parents=True,exist_ok=True);p.write_text(s,'utf8');paths.append(str(p))
 subprocess.run(['javac','-encoding','UTF-8','-d',tmp,*paths],check=True)
 subprocess.run(['java','-ea','-cp',tmp,'peaceful.Events'],check=True)
