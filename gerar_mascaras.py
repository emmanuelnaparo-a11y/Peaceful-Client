"""Gera cobertura subpixel offline, sem rasterizar cantos no loop de renderização."""
import numpy as np
from pathlib import Path
from PIL import Image
root=Path('mod/src/main')
dst=root/'resources/assets/peaceful/textures/menu/curvas.png'
atlas=np.zeros((2048,2048),np.uint8)
items=[(396,240,14),(362,36,14),(87,64,10),(26,26,13),(20,10,5),(8,8,4),(20,20,10),(118,20,10),(42,30,10),(57,57,8),(59,59,9),(16,16,8),(10,10,5),(11,11,6),(6,6,3),(4,4,2),(2,2,1),(372,19,8),(28,13,6),(9,9,4),(100,3,1),(98,20,10),(204,20,10),(200,20,10),(400,212,11),(132,196,9),(17,17,7),(48,15,7),(300,21,10)]
# 3 amostras por unidade, máscaras de altura e raio conhecidos.
shelves=[];end=0
entries=[];seen=set()
for w,h,r,stroke in sorted([(w,h,r,0) for w,h,r in items]+[(w,h,r,1) for w,h,r in items if h>=18 and w>=98 and h<=20]+[(2*r+1,2*r+1,r,b) for r in range(1,21) for b in (0,1)],key=lambda v:-v[1]):
 if (w,h,r,stroke) in seen:continue
 seen.add((w,h,r,stroke))
 W,H=w*3,h*3
 shelf=next((row for row in shelves if row[0]+W+4<=2048 and row[2]>=H+4),None)
 if shelf is None:
  shelf=[0,end,H+4];shelves.append(shelf);end+=H+4
 x,y,line=shelf
 shelf[0]+=W+4
 assert y+H+4<=2048
 Y,X=np.ogrid[:H,:W];R=min(W/2,H/2,3*r)
 dist=R-np.hypot(np.maximum(abs(X+.5-W/2)-(W/2-R),0),np.maximum(abs(Y+.5-H/2)-(H/2-R),0))
 v=np.clip(dist+.5,0,1)
 if stroke:v-=np.clip(dist-2.5,0,1)
 atlas[y+2:y+H+2,x+2:x+W+2]=(v*255+.5).astype('uint8')
 entries.append(f'            case {((w*512+h)*64+r)*2+stroke} -> {((x+2)<<12)+(y+2)};')
 x+=W+4;line=max(line,H)
im=Image.new('RGBA',(2048,2048),'white');im.putalpha(Image.fromarray(atlas));im.save(dst,optimize=True)
Path(str(dst)+'.mcmeta').write_text('{"texture":{"blur":true,"clamp":true}}')
(root/'java/peaceful/Curvas.java').write_text("""package peaceful;
// Gerado por gerar_mascaras.py
final class Curvas {
    static int uv(int w,int h,int r,boolean stroke) {
        if(w>511 || h>511 || r>31) return -1;
        return switch (((w*512+h)*64+r)*2+(stroke?1:0)) {
"""+'\n'.join(entries)+"""
            default -> -1;
        };
    }
}
""")
print(end)

