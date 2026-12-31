package peaceful;
import java.util.*;
class Pulse {static void message(String s){}}
public class Audit {
 public static void main(String[] args) {
  var titles=new HashSet<String>();
  for(Module m:Module.values()){
   if(m.retired()){m.on=true;assert !m.active();m.on=false;continue;}
   assert titles.add(m.title):m;
   assert !m.about.isBlank()&&!m.category.isBlank();
   assert !Lang.t(m.about).equals(m.about):m.about;
   assert m.options.containsKey("when");
   boolean initial=m.on;m.toggle();assert m.on!=initial;m.toggle();assert m.on==initial;
   for(int when=0;when<3;when++){
    m.on=true;m.values.put("when",when);
    for(int place=0;place<3;place++){
     int context=place;Module.place=()->context;
     assert m.active()==(when==0||place==0||when==place):m;
     m.on=false;assert !m.active();m.on=true;
    }
   }
   int sliders=0;
   for(var o:m.options.values()){
    String k=o.key();
    assert o.values().length>0;
    for(int n=0;n<o.values().length;n++){
     m.values.put(k,n);assert m.get(k).equals(o.values()[n]):m+"."+k;
     assert !m.displayValue(k).isBlank():m+"."+k;
     if(m.slider(k)){
      float f=m.fraction(k);assert f>=0&&f<=1;
      m.drag(k,f);assert m.values.get(k)==n:m+"."+k+"."+n;
     }
    }
    if(m.slider(k)){sliders++;m.drag(k,-1);assert m.fraction(k)==0;m.drag(k,2);assert m.fraction(k)==1;}
    m.values.put(k,0);
   }
   m.hotkey=86;m.fav=true;m.scale=190;m.reset();
   assert m.scale==100&&m.hotkey==0&&m.fav&&m.values.values().stream().allMatch(i->i==0);
   System.out.printf("%s\t%s\t%s\t%d\t%d\t%s%n",m.name(),m.title,m.category,m.options.size(),sliders,m.isHud());
  }
  Module d=Module.DAMAGENUM;
  assert d.number("healthy")==103 && d.number("hue")==48 && d.number("critical")==355 && d.number("heal")==156;
  Module theme=Module.THEMES;
  theme.on=true;
  assert Theme.global();
  theme.values.put("cor",1);
  assert !Theme.global() && Theme.accent(0x78335577)==0x78335577;
  theme.values.put("globalRGB",1);
  assert Theme.global() && Theme.accent(0x78000000)>>>24==0x78;
  theme.on=false;
  assert !Theme.global();
  Module p=Module.POPTWEAKS;p.on=true;
  for(int i=0;i<=100;i++){
   p.drag("tam",i/100.);assert PopTweaks.scale()==i/100f;assert PopTweaks.hidden()==(i==0);
  }
  int[][] positions={{0,0},{0,-1},{0,1},{-1,0},{1,0}};
  for(int i=0;i<5;i++){p.values.put("pos",i);assert PopTweaks.side()==positions[i][0]&&PopTweaks.down()==positions[i][1];}
  p.values.put("part",1);assert PopTweaks.noParticles();p.on=false;assert !PopTweaks.noParticles()&&PopTweaks.unchanged();
 }
}

