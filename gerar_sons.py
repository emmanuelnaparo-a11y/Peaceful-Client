"""Sintetiza os sons do Peaceful (originais). Precisa de numpy e ffmpeg."""
import numpy as np, pathlib, subprocess, json
A=pathlib.Path(__file__).parent/'mod/src/main/resources/assets/peaceful'; SR=44100; rng=np.random.default_rng(7)
def t(d): return np.arange(int(SR*d))/SR
def tone(f,d,dec,f1=None):
    x=t(d); fr=f+((f1 if f1 else f)-f)*x/d
    return np.sin(2*np.pi*np.cumsum(fr)/SR)*np.exp(-x*dec)
def noise(d,dec,smooth=1):
    n=np.convolve(rng.standard_normal(int(SR*d)),np.ones(smooth)/smooth,'same'); return n*np.exp(-t(d)*dec)
def mix(*parts):
    n=max(int(SR*s)+len(a) for s,a in parts); o=np.zeros(n)
    for s,a in parts: i=int(SR*s); o[i:i+len(a)]+=a
    return o
def save(name,x):
    x=x/max(1e-9,np.abs(x).max())*.8
    k=200; x[:40]*=np.linspace(0,1,40); x[-k:]*=np.linspace(1,0,k)
    subprocess.run(['ffmpeg','-v','error','-y','-f','f32le','-ar',str(SR),'-ac','1','-i','-','-c:a','libvorbis','-q:a','4',str(A/'sounds'/(name+'.ogg'))],input=x.astype('<f4').tobytes(),check=True)
S={
 'lamina':mix((0,noise(.16,28)*.7),(0,tone(3100,.22,18,2600)*.4),(0,tone(4700,.15,30)*.2)),
 'bolha':tone(320,.14,16,1100),
 'synth':mix((0,tone(880,.18,18,440)),(0,tone(1760,.12,30,880)*.4)),
 'taiko':mix((0,tone(150,.35,10,62)),(0,noise(.06,70,24)*1.5)),
}
for n,x in S.items(): save(n,x)
p=A/'sounds.json'; j=json.loads(p.read_text())
for n in S: j[n]={"sounds":["peaceful:"+n]}
p.write_text(json.dumps(j,separators=(',',':')))
