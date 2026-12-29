import pathlib,re
S=pathlib.Path(__file__).parent; out=[]; names=[]; depth=0
for l in (S/'fx.py').read_text().splitlines():
    s=l.strip()
    if not s or s[0]=='#': continue
    n=(len(l)-len(l.lstrip()))//4
    while depth>n: out.append('}'); depth-=1
    s=s.replace(' and ',' && ').replace('//','/')
    if m:=re.match(r'def (\w+)',s): names.append(m[1]); out.append(f'static void {m[1]}(double t,double f){{double a=0,r=0,x=0,y=0,z=0,p=0,q=0,o=0,h=0;int k=0;'); depth+=1
    elif m:=re.match(r'for (\w) in range\((\d+)\):',s): out.append(f'for(int {m[1]}=0;{m[1]}<{m[2]};{m[1]}++){{'); depth+=1
    elif s.startswith('if '): out.append(f'if({s[3:-1]}){{'); depth+=1
    else: out.append(re.sub(r'\bk=i/(\d+)',r'k=i/\1',s)+';')
out+=['}']*depth
sw=''.join(f'case "{x}" -> {x}(t,f);' for x in names)
# A versão ajustada de Fx.java contém o efeito da 13d.45. Gerar a base separadamente.
(S/'Fx-base.java.txt').write_text('''package peaceful;
import net.minecraft.client.render.VertexConsumer;
import org.joml.*;
import static java.lang.Math.*;

/** GERADO por gerar_fx.py a partir de fx.py. Pontos redondos virados para a câmera. */
final class Fx {
static VertexConsumer buf; static Matrix4f mat; static double ox,oy,oz; static Vector3f right,up;
static float mode=-2; static double tr=1,tg=1,tb=1;
static double sc=1,esp=1,al=1; static boolean glow=true,flat;
static void cor(double h){ if(mode==-2){tr=tg=tb=1;return;} int v=java.awt.Color.HSBtoRGB((float)(mode<0?h:mode),.75f,1); tr=(v>>16&255)/255.0; tg=(v>>8&255)/255.0; tb=(v&255)/255.0; }
static void bola(double x,double y,double z,double s,double h){ cor(h); dot(x,y,z,s,1,1); dot(x-s*.25,y+s*.3,z,s*.3,2,.9); }
static void play(String n,double t,double f){tr=tg=tb=1; switch(n){'''+sw+'''default -> {}}}
static void dot(double x,double y,double z,double s,double c,double a){
 if(s<=0||a<=0)return; disc(x,y,z,s*esp,c,a*al); if(c>.5&&glow)disc(x,y,z,s*esp*2.2,c,a*al*.18);}
static void disc(double x,double y,double z,double s,double c,double a){
 for(int i=0;i<8;i+=2){v(x,y,z,0,0,c,a); for(int j=0;j<3;j++){double w=(i+j)*PI/4; v(x,y,z,cos(w)*s,sin(w)*s,c,a);}}}
static void v(double x,double y,double z,double u,double w,double c,double a){
 if(flat) buf.vertex(mat,(float)((x+u)*sc),(float)((z*.35-y-w)*sc),0).color((float)(c>1?1:c*tr),(float)(c>1?1:c*tg),(float)(c>1?1:c*tb),(float)min(1,a));
 else buf.vertex(mat,(float)(ox+(x+right.x*u+up.x*w)*sc),(float)(oy+(y+right.y*u+up.y*w)*sc),(float)(oz+(z+right.z*u+up.z*w)*sc)).color((float)(c>1?1:c*tr),(float)(c>1?1:c*tg),(float)(c>1?1:c*tb),(float)min(1,a));}
static void line(double x1,double y1,double z1,double x2,double y2,double z2,double s,double c,double a){
 int n=(int)ceil(sqrt((x2-x1)*(x2-x1)+(y2-y1)*(y2-y1)+(z2-z1)*(z2-z1))/.07)+1;
 for(int i=0;i<=n;i++){double p=i/(double)n; dot(x1+(x2-x1)*p,y1+(y2-y1)*p,z1+(z2-z1)*p,s,c,a);}}
'''+'\n'.join(out)+'\n}\n')
