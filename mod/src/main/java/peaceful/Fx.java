package peaceful;
import net.minecraft.client.render.VertexConsumer;
import org.joml.*;
import static java.lang.Math.*;

/** Base de gerar_fx.py com ajustes manuais da 13d.45. Pontos redondos virados para a câmera. */
final class Fx {
static VertexConsumer buf; static Matrix4f mat; static double ox,oy,oz; static Vector3f right,up;
static float mode=-2; static double tr=1,tg=1,tb=1;
static double sc=1,esp=1,al=1; static boolean glow=true,flat;
static void cor(double h){ boolean global=Theme.global(); if(!global&&mode==-2){tr=tg=tb=1;return;} int v=global?Theme.rgb():java.awt.Color.HSBtoRGB((float)(mode<0?h:mode),.75f,1); tr=(v>>16&255)/255.0; tg=(v>>8&255)/255.0; tb=(v&255)/255.0; }
static void bola(double x,double y,double z,double s,double h){ cor(h); dot(x,y,z,s,1,1); dot(x-s*.25,y+s*.3,z,s*.3,2,.9); }
static void play(String n,double t,double f){tr=tg=tb=1; switch(n){case "abismo" -> abismo(t,f);case "raio" -> raio(t,f);case "petalas" -> petalas(t,f);case "buraco" -> buraco(t,f);case "almas" -> almas(t,f);case "laminas" -> laminas(t,f);case "galaxia" -> galaxia(t,f);case "orbita" -> orbita(t,f);case "anel" -> anel(t,f);case "quadrado" -> quadrado(t,f);case "losango" -> losango(t,f);case "espiral" -> espiral(t,f);case "bolinha" -> bolinha(t,f);case "trio" -> trio(t,f);case "atomo" -> atomo(t,f);case "sobe" -> sobe(t,f);case "vagalumes" -> vagalumes(t,f);case "gelo" -> gelo(t,f);case "inferno" -> inferno(t,f);case "glitch" -> glitch(t,f);default -> {}}}
static void finish(String style,double t,double fade){
    // A shock wave followed by trails that converge or disperse with the body.
    double hue=switch(style){
        case "inferno" -> .055; case "petalas" -> .94; case "laminas" -> .99;
        case "raio","gelo" -> .55; case "almas" -> .46; case "glitch" -> .34;
        case "galaxia" -> .75; default -> .69;
    };
    boolean inward=style.equals("abismo")||style.equals("buraco");
    double burst=min(1,t/.82), radius=1.24*(1-pow(1-burst,3));
    float prev=mode; mode=-1;
    if(burst<1)for(int i=0;i<80;i++){
        double a=i*PI/40;
        cor(hue+.065*sin(a*3-t*6));
        dot(radius*cos(a),.055+.045*sin(4*a+t*6),radius*sin(a),.045-.022*burst,1,fade*(1-burst));
    }
    for(int i=0;i<34;i++){
        double u=(t-(i%7)*.105)/(1.45+.09*(i%8));
        if(u<=0||u>=1)continue;
        cor(hue+.036*sin(i*7+t*2));
        for(int j=0;j<5;j++){
            double v=max(0,u-j*.013), a=i*2.39996+v*(inward?5:1.5)+.16*sin(v*6+i);
            double r=inward?(1-v)*.96:.12+(.54+.09*(i%5))*(1-pow(1-v,3));
            double y=inward?(1-v)*(1.6+.3*sin(i)):.18+v*(1.3+.29*(i%6))+.22*sin(PI*v*2+i);
            double light=sin(PI*v)*fade*(1-j*.19);
            dot(r*cos(a),y,r*sin(a),.034*(1-j*.14),1,light);
            if(j==0)dot(r*cos(a),y,r*sin(a),.013,2,light);
        }
    }
    mode=prev;tr=tg=tb=1;
}
static void dot(double x,double y,double z,double s,double c,double a){
 if(s<=0||a<=0)return; disc(x,y,z,s*esp,c,a*al); if(c>.5&&glow)disc(x,y,z,s*esp*2.2,c,a*al*.18);}
static void disc(double x,double y,double z,double s,double c,double a){
 if(flat || s<.028) {
  v(x,y,z,-s,-s,c,a);v(x,y,z,s,-s,c,a);v(x,y,z,s,s,c,a);v(x,y,z,-s,s,c,a);return;
 }
 for(int i=0;i<8;i+=2){v(x,y,z,0,0,c,a); for(int j=0;j<3;j++){double w=(i+j)*PI/4; v(x,y,z,cos(w)*s,sin(w)*s,c,a);}}}
static void v(double x,double y,double z,double u,double w,double c,double a){
 if(flat) buf.vertex(mat,(float)((x+u)*sc),(float)((z*.35-y-w)*sc),0).color((float)(c>1?1:c*tr),(float)(c>1?1:c*tg),(float)(c>1?1:c*tb),(float)min(1,a));
 else buf.vertex(mat,(float)(ox+(x+right.x*u+up.x*w)*sc),(float)(oy+(y+right.y*u+up.y*w)*sc),(float)(oz+(z+right.z*u+up.z*w)*sc)).color((float)(c>1?1:c*tr),(float)(c>1?1:c*tg),(float)(c>1?1:c*tb),(float)min(1,a));}
static void line(double x1,double y1,double z1,double x2,double y2,double z2,double s,double c,double a){
 int n=(int)ceil(sqrt((x2-x1)*(x2-x1)+(y2-y1)*(y2-y1)+(z2-z1)*(z2-z1))/.07)+1;
 for(int i=0;i<=n;i++){double p=i/(double)n; dot(x1+(x2-x1)*p,y1+(y2-y1)*p,z1+(z2-z1)*p,s,c,a);}}
static void abismo(double t,double f){
 double opening=min(1,t*5)*min(1,max(0,(2.55-t)*2.5));
 for(int i=0;i<64;i++){
  double a=i*PI/32+t*1.4, radius=opening*(.82+.035*sin(6*a-4*t));
  dot(cos(a)*radius,.03,sin(a)*radius,.035*opening,1,f);
 }
 for(int i=0;i<56;i++){
  double p=(i*.618+t*.82)%1, a=i*2.4+p*5.8+t, r=(1-p)*opening;
  dot(cos(a)*r, .04+(1-p)*(1-p)*1.6*opening, sin(a)*r,.017+.019*(1-p),.75+.25*p,f*(1-p*p));
 }
}
static void raio(double t,double f){double a=0,r=0,x=0,y=0,z=0,p=0,q=0,o=0,h=0;int k=0;
o=max(0,1-abs(t-.5)*1.3);
line(0,0,0,0,3,0,.2*o,1,o*.35); line(0,0,0,0,3,0,.07*o,1,o);
for(int i=0;i<40;i++){
a=i*PI/20; r=t*1.3;
dot(cos(a)*r,.03,sin(a)*r,.05,1,max(0,1-t/2.0)*f);
p=(t*.35+i/40.0)%1; r=.3+(i%5)*.15; a=i*2.4+t;
if(t>.6){
line(cos(a)*r,p*2.4,sin(a)*r,cos(a)*r+.1,p*2.4+.07,sin(a)*r,.025,1,f*(1-p));
}
}
}
static void petalas(double t,double f){double a=0,r=0,x=0,y=0,z=0,p=0,q=0,o=0,h=0;int k=0;
for(int i=0;i<110;i++){
p=max(0,t-(i%9)*.1); a=i*2.4+p*1.6; r=.15+(i%5)*.05+p*p*.1;
dot(cos(a)*r+p*p*.1,.1+(i%37)*.046+sin(p*3+i)*.12*p,sin(a)*r,.035+(i%4)*.008,.65+(i%3)*.17,f);
}
}
static void buraco(double t,double f){double a=0,r=0,x=0,y=0,z=0,p=0,q=0,o=0,h=0;int k=0;
if(t<2.2){
dot(0,1,0,.34*min(1,t),0,f);
for(int i=0;i<90;i++){
p=(i/90.0+t*.7)%1; r=(1-p)*1.6+.3; a=i*2.4+p*6;
dot(cos(a)*r,1+sin(i)*(1-p)*.8,sin(a)*r,.05*p+.01,1,f*p);
}
}
if(t>2.2){
p=min(1,(t-2.2)/1.6); q=1-(1-p)*(1-p);
for(int i=0;i<70;i++){
y=1-2*(i+.5)/70.0; r=sqrt(1-y*y)*q*1.8; a=i*2.4;
dot(cos(a)*r,1+y*q*1.3,sin(a)*r,.08*(1-p),1,1-p);
}
}
}
static void almas(double t,double f){double a=0,r=0,x=0,y=0,z=0,p=0,q=0,o=0,h=0;int k=0;
for(int i=0;i<7;i++){
p=max(0,min(1,(t-i*.2)/2.5));
for(int j=0;j<12;j++){
q=p-j*.025; a=i*.9+t*1.8-j*.16; r=.8-q*.4;
if(q>0 && p<1){
dot(cos(a)*r,q*2.6,sin(a)*r,.12*(1-j/12.0),1,(1-j/12.0)*f);
}
}
}
}
static void laminas(double t,double f){double a=0,r=0,x=0,y=0,z=0,p=0,q=0,o=0,h=0;int k=0;
for(int i=0;i<8;i++){
a=i*PI/4; p=max(0,min(1,(t-i*.12)/.5)); y=(1-p*p)*2; x=cos(a)*1.1; z=sin(a)*1.1;
if(p>0){
line(x,y+.05,z,x,y+1,z,.035,1,f*p); line(x-.16,y+.75,z,x+.16,y+.75,z,.03,1,f*p);
}
if(p>=1){
r=min(.4,(t-i*.12-.5)*.8); dot(x,.03,z,r,1,max(0,.5-r)*f);
}
}
}
static void galaxia(double t,double f){double a=0,r=0,x=0,y=0,z=0,p=0,q=0,o=0,h=0;int k=0;
for(int i=0;i<150;i++){
r=.15+(i%50)/50.0*1.4; a=(i%3)*2.09+r*2.5+t*2; r=r*min(1,t);
dot(cos(a)*r+sin(i*7)*.07,1+cos(a)*r*.4,sin(a)*r,.02+(i%7)*.006,1,f);
}
}
static void orbita(double t,double f){double a=0,r=0,x=0,y=0,z=0,p=0,q=0,o=0,h=0;int k=0;
cor(t*.2);
for(int i=0;i<32;i++){
k=i/2; a=t*3+(i%2)*PI-k*.14;
dot(cos(a)*.7,1+sin(a*2)*.25,sin(a)*.7,.1*(1-k/18.0),1,1-k/16.0);
}
}
static void anel(double t,double f){double a=0,r=0,x=0,y=0,z=0,p=0,q=0,o=0,h=0;int k=0;
cor(t*.2);
for(int i=0;i<200;i++){
k=i/40; a=i*PI/20;
dot(cos(a)*.65,.9+sin(t*2.5-k*.15)*.85,sin(a)*.65,.035,1,1-k/5.0);
}
}
static void quadrado(double t,double f){double a=0,r=0,x=0,y=0,z=0,p=0,q=0,o=0,h=0;int k=0;
cor(t*.2);
for(int i=0;i<8;i++){
k=i/4; a=t*(1.5-k*3)+i*PI/2; r=.95-k*.28;
line(cos(a)*r,.04,sin(a)*r,cos(a+PI/2)*r,.04,sin(a+PI/2)*r,.03,1,1-k*.4);
}
}
static void losango(double t,double f){double a=0,r=0,x=0,y=0,z=0,p=0,q=0,o=0,h=0;int k=0;
cor(t*.2);
y=2.25+sin(t*3)*.1;
for(int i=0;i<4;i++){
a=t*2.5+i*PI/2; x=cos(a)*.22; z=sin(a)*.22;
line(0,y+.3,0,x,y,z,.025,1,1); line(x,y,z,0,y-.3,0,.025,1,1); line(x,y,z,cos(a+PI/2)*.22,y,sin(a+PI/2)*.22,.025,1,1);
}
}
static void espiral(double t,double f){double a=0,r=0,x=0,y=0,z=0,p=0,q=0,o=0,h=0;int k=0;
cor(t*.2);
for(int i=0;i<70;i++){
p=i/70.0; a=p*12-t*4;
dot(cos(a)*.62,p*1.9,sin(a)*.62,.045,1,sin(p*PI));
}
}
static void bolinha(double t,double f){double a=0,r=0,x=0,y=0,z=0,p=0,q=0,o=0,h=0;int k=0;
for(int i=0;i<24;i++){
a=t*2.8-i*.09; cor(t*.25);
dot(cos(a)*.75,1+sin(a*.7)*.55,sin(a)*.75,.12*(1-i/26.0),1,(1-i/24.0)*.6);
}
a=t*2.8; bola(cos(a)*.75,1+sin(a*.7)*.55,sin(a)*.75,.18,t*.25);
}
static void trio(double t,double f){double a=0,r=0,x=0,y=0,z=0,p=0,q=0,o=0,h=0;int k=0;
for(int i=0;i<36;i++){
q=i%3; k=i/3; a=t*2.5+q*2.094-k*.1; cor(t*.2+q*.33);
dot(cos(a)*.75,1+sin(a*2)*.2,sin(a)*.75,.09*(1-k/13.0),1,(1-k/12.0)*.6);
if(k==0){
bola(cos(a)*.75,1+sin(a*2)*.2,sin(a)*.75,.12,t*.2+q*.33);
}
}
}
static void atomo(double t,double f){double a=0,r=0,x=0,y=0,z=0,p=0,q=0,o=0,h=0;int k=0;
for(int i=0;i<42;i++){
q=i%3; k=i/3; a=t*3+q*2.1-k*.09; r=cos(a)*.8; cor(t*.2+q*.12);
dot(r*cos(q*1.05),1+sin(a)*.85,r*sin(q*1.05),.08*(1-k/15.0),1,(1-k/14.0)*.7);
if(k==0){
bola(r*cos(q*1.05),1+sin(a)*.85,r*sin(q*1.05),.11,t*.2+q*.12);
}
}
}
static void sobe(double t,double f){double a=0,r=0,x=0,y=0,z=0,p=0,q=0,o=0,h=0;int k=0;
for(int i=0;i<26;i++){
p=t*2-i*.05; a=p*2.8; cor(t*.25);
dot(cos(a)*.65,1+sin(p*.8)*.9,sin(a)*.65,.11*(1-i/28.0),1,(1-i/26.0)*.6);
}
a=t*5.6; bola(cos(a)*.65,1+sin(t*1.6)*.9,sin(a)*.65,.16,t*.25);
}
static void vagalumes(double t,double f){double a=0,r=0,x=0,y=0,z=0,p=0,q=0,o=0,h=0;int k=0;
for(int i=0;i<8;i++){
a=i*2.4+t*(.6+(i%3)*.35);
bola(cos(a)*.8,1+sin(t*1.7+i*2)*.85,sin(a)*.8,.07,t*.15+i/8.0);
}
}
static void gelo(double t,double f){double a=0,r=0,x=0,y=0,z=0,p=0,q=0,o=0,h=0;int k=0;
o=min(1,t*1.4);
if(t<2.2){
for(int i=0;i<6;i++){
a=i*PI/3+.3; x=cos(a)*.55*o; z=sin(a)*.55*o;
line(x,0,z,x,1.3*o,z,.035,1,.75*f); line(x,1.3*o,z,0,2.2*o,0,.035,1,.75*f); line(x,0,z,0,0,0,.02,1,.5*f);
}
if(t>1.3){
p=min(1,(t-1.3)/.7);
for(int i=0;i<5;i++){
a=i*1.9+.4; y=.4+i*.3;
line(cos(a)*.56,y,sin(a)*.56,cos(a+.5*p)*.56,y+.4*p*sin(i*2.3),sin(a+.5*p)*.56,.014,1,f);
}
}
}
if(t>2.2){
p=t-2.2;
for(int i=0;i<70;i++){
a=i*2.4; r=.5+p*(.6+(i%5)*.22); y=max(.03,.15+(i%11)*.18+p*(i%4)*.5-p*p*1.4);
line(cos(a)*r,y,sin(a)*r,cos(a)*r+sin(i)*.12,y+cos(i)*.14,sin(a)*r,.028,1,f*max(0,1-p/1.7));
}
}
}
static void inferno(double t,double f){double a=0,r=0,x=0,y=0,z=0,p=0,q=0,o=0,h=0;int k=0;
o=min(1,t*2)*max(0,min(1,(3-t)*1.5));
for(int i=0;i<130;i++){
p=(t*(.8+(i%5)*.12)+i/130.0)%1; a=i*2.4+p*4; r=(.12+(i%7)*.06)*(1-p*.6);
dot(cos(a)*r,p*2.7*o,sin(a)*r,(.13*(1-p)+.015)*o,.55+(1-p)*.45,f*o);
}
for(int i=0;i<48;i++){
a=i*PI/24; r=min(1,t*1.5)*(.95+sin(i*5)*.09);
dot(cos(a)*r,.02,sin(a)*r,.07,.6,f); dot(cos(a*3)*r*(i%6)/6.0,.02,sin(a*3)*r*(i%6)/6.0,.09,.2,f*min(1,t));
}
for(int i=0;i<24;i++){
p=(t*.45+i/24.0)%1; a=i*2.4+p*2;
dot(cos(a)*(.3+p*.8),p*3,sin(a)*(.3+p*.8),.025,1,f*(1-p));
}
}
static void glitch(double t,double f){double a=0,r=0,x=0,y=0,z=0,p=0,q=0,o=0,h=0;int k=0;
q=max(0,t-1.6);
for(int i=0;i<22;i+=2){
y=i*.085+.05; h=sin(i*9.7+sin(t*13+i)*7)*(.06+min(t,1.6)*.16); r=.14+(i%4)*.07;
x=h*(1+q*2); o=.45+(i%3)*.27; a=f*max(0,1-q*(.45+(i%5)*.1));
line(x-r,y,sin(i*3.1)*q*.6,x+r,y,sin(i*3.1)*q*.6,.019,o,a*.55);
}
for(int i=0;i<50;i++){
p=(t*1.7+i*.137)%1;
x=sin(i*12.9+sin(t*9)*3)*(.3+p*.6); y=.1+(i%19)*.1;
line(x,y,cos(i*4.7)*.4,x+.07,y,cos(i*4.7)*.4,.018,1,f*(1-p)*min(1,t*2));
}
}
}
