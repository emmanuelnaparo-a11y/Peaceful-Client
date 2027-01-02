"""Exercita a lógica Java em JShell, sem compilar o mod ou abrir o Minecraft."""
from pathlib import Path
import tempfile,subprocess,json
base=Path(__file__).resolve().parent/'mod/src/main'
j=base/'java/peaceful'
g=(j/'Guarda.java').read_text('utf8')
w=(j/'Wardrobe.java').read_text('utf8')
catalog=(base/'resources/assets/peaceful/guarda_novas.txt').read_text('utf8').splitlines()
def part(s,a,b):return s[s.index(a):s.index(b,s.index(a))]
src="""import java.util.*;
import java.nio.file.*;
import java.nio.charset.StandardCharsets;
import java.io.IOException;
class Guarda {
"""+part(g,'    record Weapon','    private static final Path FILE')+part(g,'    static boolean fits','    /** Nome do modelo')+part(g,'    static List<String> models','    static void load()')+part(g,'    static void restore','    static boolean save()')+part(g,'    static boolean persist','    /** Item com desenho próprio')+"""
 static boolean save(){return persist(Path.of("settings.txt"));}
}
class Wardrobe {
 private String picked,query="";
 private int x,y,group,scroll;
 private float k=1,shown;
 private boolean confirm;
 void close(){}
"""+part(w,'    private List<Guarda.Weapon> visibleWeapons','    private final HashMap<String,Identifier[]>')+part(w,'    private final java.util.ArrayList<Hit>','    private void thumb')+part(w,'    private static boolean in','    /** 0 a 1')+part(w,'    public boolean mouseClicked','    @Override')+"""
 static void check(boolean ok,String test){if(!ok)throw new AssertionError(test);}
 void run() throws Exception {
  for(String row:Files.readAllLines(Path.of("catalog.txt"))){
   String[] fields=row.split(" ");
   var weapon=new Guarda.Weapon(fields[0],Integer.parseInt(fields[1]));
   Guarda.ALL.add(weapon); Guarda.byId.put(fields[0],weapon);
  }
  check(Guarda.models().size()>=80,"estágios");
  String axe="nova_machado_rhitta";
  for(String q:List.of("Rita","Rhitta","MACHADO RITA","machado_rhitta")){
   query=q;reconcile(true);check(axe.equals(picked),"busca "+q);
  }
  query="lança";reconcile(true);check(picked!=null,"acentos");
  query="ritaxyz";reconcile(true);check(picked==null,"busca vazia");
  query="";group=4;reconcile(true);check(Guarda.byId.get(picked).group()>=5,"arcos");
  group=3;reconcile(true);check(Guarda.byId.get(picked).group()==3,"machados");
  String first=picked;
  hits.add(new Hit(axe,148,31));
  mouseClicked(206,40,0);check(first.equals(picked),"intervalo");
  mouseClicked(160,40,0);check(axe.equals(picked),"cartão");
  mouseClicked(196,37,0);check(Guarda.favorites.contains(axe),"favoritar");
  group=5;reconcile(true);check(axe.equals(picked),"aba favoritas");
  mouseClicked(51,170,0);check(axe.equals(Guarda.equipped[2]),"equipar");
  var file=Path.of("settings.txt");
  Guarda.restore(file);
  check(axe.equals(Guarda.equipped[2]) && Guarda.favorites.contains(axe),"reabrir");
  hits.add(new Hit(axe,148,31));mouseClicked(196,37,0);
  check(picked==null && list().isEmpty(),"remover última favorita");
  Files.writeString(file,"99 "+axe+"\\ntexto "+axe+"\\n6 "+axe+"\\n2   "+axe+"\\nf "+axe+"\\n");
  Guarda.restore(file);
  check(Guarda.equipped[6]==null && Guarda.favorites.contains(axe) && axe.equals(Guarda.equipped[2]),"linhas inválidas");
  int pairs=0;
  for(var weapon:Guarda.ALL) for(int slot=0;slot<7;slot++){
   Arrays.fill(Guarda.equipped,null);
   picked=weapon.id();mouseClicked(16+slot*18,170,0);
   boolean expected=weapon.group()<4?slot<5:weapon.group()==slot;
   check(expected==picked.equals(Guarda.equipped[slot]),"compatibilidade");
   if(expected){Guarda.restore(file);check(picked.equals(Guarda.equipped[slot]),"persistência");}
   pairs++;
  }
  for(int scale=2;scale<=4;scale++){
   k=(float)Math.min(1,2.0/scale);
   for(float zoom:new float[]{.86f,1f,1.03f}){
    paintedScale=zoom;
    check(Math.abs(localX((200+zoom*(160-200))*k)-160)<.001 && Math.abs(localY((119+zoom*(40-119))*k)-40)<.001,"escala");
   }
  }
  System.out.println("OK "+pairs+" pares, "+Guarda.models().size()+" modelos, busca, favoritos, persistência, escalas 2-4");
 }
}
new Wardrobe().run();
/exit
"""
with tempfile.TemporaryDirectory() as tmp:
 root=Path(tmp)
 (root/'catalog.txt').write_text('\n'.join(catalog),'utf8')
 (root/'test.jsh').write_text(src,'utf8')
 result=subprocess.run(['jshell','--execution','local','test.jsh'],cwd=root,capture_output=True,encoding='utf8',errors='replace')
 print(result.stdout)
 if 'OK '+str(len(catalog)*7)+' pares' not in result.stdout:raise SystemExit(result.stderr[-1600:])
