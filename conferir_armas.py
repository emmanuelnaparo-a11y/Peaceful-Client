"""Confere os modelos nova_* contra as regras de carregamento do Minecraft. NÃO substitui o teste no jogo."""
import json,pathlib
from PIL import Image
R=pathlib.Path(__file__).parent/'mod/src/main/resources/assets'; erros=[]; n=0
for f in sorted((R/'fallen/models/item/w').glob('nova_*.json')):
    m=json.loads(f.read_text()); n+=1; tx=m.get('textures',{})
    def ruim(s): erros.append(f'{f.stem}: {s}')
    if m.get('parent','item/handheld') not in ('item/handheld','item/generated'): ruim('parent '+m['parent'])
    for k,v in tx.items():
        if v.startswith('#'):
            if v[1:] not in tx: ruim('referência '+v)
            continue
        ns,cam=v.split(':'); p=R/ns/'textures'/(cam+'.png')
        if not p.exists(): ruim('falta textura '+v); continue
        w,h=Image.open(p).size; meta=p.with_name(p.name+'.mcmeta')
        if meta.exists():
            a=json.loads(meta.read_text()).get('animation',{})
            if h%a.get('height',a.get('width',w)): ruim(f'animação {w}x{h}')
        elif w!=h: ruim(f'textura {w}x{h} sem mcmeta')
    if 'elements' in m and 'particle' not in tx: ruim('sem particle (só aviso)')
    for e in m.get('elements',[]):
        if not all(-16<=c<=32 for c in e['from']+e['to']): ruim('elemento fora de -16..32')
        r=e.get('rotation')
        if r and (r.get('angle') not in (-45,-22.5,0,22.5,45) or r.get('axis') not in ('x','y','z')): ruim(f'rotação {r}')
        for face in e['faces'].values():
            if face.get('texture','')[1:] not in tx: ruim('face sem textura '+str(face.get('texture')))
            if face.get('rotation',0) not in (0,90,180,270): ruim('rotação de face')
            if not all(0<=c<=16 for c in face.get('uv',[0,0,16,16])): ruim('uv fora de 0..16')
    for nome,d in m.get('display',{}).items():
        if any(abs(c)>80 for c in d.get('translation',[])) or any(abs(c)>4 for c in d.get('scale',[])): ruim('display além do limite (o jogo corta) '+nome)
    if 'elements' in m and not m.get('display'): ruim('sem display')
print(n,'modelos;',len(set(erros)),'problemas'); print('\n'.join(sorted(set(erros))[:25]))
