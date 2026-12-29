import zipfile,json,re
z=zipfile.ZipFile('../armas/novas.zip')
models={n.split('/')[-1][:-5]:json.loads(z.read(n)) for n in z.namelist() if '/manel3/models/item/' in n and n.endswith('.json')}
names=[n for n in models if not re.search(r'(_[0-9]+|_gui|_leve)$',n) and not n.startswith('umbra_')]
from pathlib import Path
from PIL import Image,ImageDraw
from miniaturas import FACES,quads,rot,F
import numpy as np,io,sys
# Mantém o centro de cada peça e a orientação das faces ao adaptar ângulos ao formato antigo.
def convert(e):
 r=e.get('rotation')
 if not r or r['angle'] in [-45,-22.5,0,22.5,45]:return
 axis=r['axis'];a=r['angle'];q=round(a/90)*90
 center=[(u+v)/2 for u,v in zip(e['from'],e['to'])]
 new=rot(center,axis,a,r['origin'])
 pts=[rot(e[k],axis,q,center) for k in ('from','to')]
 span=[abs(u-v)/2 for u,v in zip(*pts)]
 new=[min(32-w,max(-16+w,x)) for x,w in zip(new,span)]
 for key,sign in [('from',-1),('to',1)]:e[key]=[round(x+sign*w,5) for x,w in zip(new,span)]
 r.update(origin=new,angle=round((a-q)/22.5)*22.5)
 if q:
  faces={}
  for face,info in e['faces'].items():
   codes=[''.join(str(round(v)) for v in rot(list(map(int,b)),axis,q,(.5,.5,.5))) for b in FACES[face][:4]]
   target=next(f for f,data in FACES.items() if set(data[:4])==set(codes))
   info['rotation']=(info.get('rotation',0)+90*FACES[target].index(codes[0]))%360
   faces[target]=info
  e['faces']=faces
def thumbs(m,tex,id):
 points,colors=zip(*quads(m,tex))
 p=np.asarray(points)-8
 def rotate(p,axis,deg):
  matrix=np.array([rot(v,axis,deg,(0,0,0)) for v in np.eye(3)])
  return p@matrix
 for axis,a in zip('zyx',m['display']['gui'].get('rotation',[0,0,0])[::-1]):p=rotate(p,axis,a)
 p-=(p.max((0,1))+p.min((0,1)))/2
 scale=120/max(np.max(abs(p[:,:,1])),np.max(np.hypot(p[:,:,0],p[:,:,2])))
 for i in range(8):
  frame=rotate(p,'y',45*i)
  xy=128+frame[:,:,:2]*[scale,-scale]
  img=Image.new('RGBA',(256,256));draw=ImageDraw.Draw(img)
  for j in frame[:,:,2].mean(1).argsort():draw.polygon(xy[j].reshape(-1).tolist(),fill=colors[j])
  img.resize((128,128),Image.Resampling.LANCZOS).save(F/f'textures/guarda/{id}_{i}.png')
lista=F.parent/'peaceful/guarda_novas.txt'
lines=dict(l.split() for l in lista.read_text().splitlines() if l.strip())
for name in ['machado_rhitta']+sorted(set(names)-{'machado_rhitta','skeleton_king','skeleton_king_arm'}):
 if len(sys.argv)>1 and name not in sys.argv[1:]:continue
 id='nova_'+name
 group=5 if name=='bone_dragon_bow' else 3 if name in ['machado_rhitta','berserker_double_axe','wolf_bearded_axe'] else 1
 for stage in (['','_0','_1','_2'] if group==5 else ['']):
  m=models[name+('_pulling'+stage if stage else '')]
  tex={}
  for key,ref in list(m['textures'].items()):
   base=ref.split('/')[-1]; png=f'assets/manel3/textures/item/{base}.png'
   dest=F/f'textures/item/n/m3_{base}.png'
   dest.write_bytes(z.read(png))
   if png+'.mcmeta' in z.namelist():Path(str(dest)+'.mcmeta').write_bytes(z.read(png+'.mcmeta'))
   im=Image.open(dest).convert('RGBA')
   if im.width!=im.height and png+'.mcmeta' not in z.namelist():
    im=im.resize((512,512),Image.Resampling.LANCZOS)
    im.save(dest)
   tex[key]=im.crop((0,0,im.width,im.width))
   m['textures'][key]='fallen:item/n/m3_'+base
  m['textures'].setdefault('particle',next(iter(m['textures'].values())))
  for e in m['elements']:convert(e)
  (F/f'models/item/w/{id}{stage}.json').write_text(json.dumps(m,separators=(',',':')))
  if not stage:thumbs(m,tex,id)
 lines[id]=str(group)
 print(id,flush=True)
if len(sys.argv)==1:lista.write_text('\n'.join(k+' '+v for k,v in lines.items()))

