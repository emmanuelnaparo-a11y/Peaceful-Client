"""Importa as armas de ../armas/novas.zip: modelos, texturas, miniaturas e lista. Uso: python3 armas_novas.py"""
import json,zipfile,io,math,pathlib
from PIL import Image
from miniaturas import miniaturas
S=pathlib.Path(__file__).parent; R=S/'mod/src/main/resources/assets'; F=R/'fallen'
Z=zipfile.ZipFile(S.parent/'armas/novas.zip'); N=Z.namelist()
ARMAS={1:dict(abyssal_trident='tridente_abissal',amethyst_spear='lanca_ametista',chaos_blade='lamina_do_caos',chaos_blade_single='lamina_do_caos_curta',
  sakura_katana='katana_sakura',thunder_sword='espada_trovao',void_blade='lamina_do_vazio',wither_sword='espada_sombria',zenith_scythe='foice_zenite'),
 2:dict(picareta_infernal='picareta_infernal',living_ice_hammer='martelo_de_gelo',zenith_hammer='martelo_zenite'),
 3:dict(machado_infernal='machado_infernal',glacial_cleaver='cutelo_glacial'),
 5:dict(thunder_bow='arco_do_trovao'),6:dict(soul_crossbow='besta_das_almas')}
ESTAGIOS=dict(thunder_bow=dict(pulling_0='_0',pulling_1='_1',pulling_2='_2'),soul_crossbow=dict(pulling_0='_0',pulling_1='_1',pulling_2='_2',arrow='_carregada'))
achar=lambda fim:next((n for n in N if n.endswith(fim)),None)
for d in ('models/item/w','textures/item/n','textures/guarda'): (F/d).mkdir(parents=True,exist_ok=True)
linhas=[]; avisos=[]
for grupo,armas in ARMAS.items():
    itens=[(o,n,o) for o,n in armas.items()]+[(f'{o}_{e}',armas[o]+suf,None) for o in armas for e,suf in ESTAGIOS.get(o,{}).items()]
    ler=lambda o:json.loads(Z.read(achar(f'/models/{o}.json') or achar(f'/models/item/{o}.json')))
    for origem,novo,base_ in itens:
        nome='nova_'+novo; m=ler(origem); tex={}
        if ':' in m.get('parent','') and m['parent'].startswith('zenith:'):
            pai=ler(m.pop('parent').split('/')[-1]); m={**pai,**m,'textures':{**pai.get('textures',{}),**m.get('textures',{})}}
        for chave,ref in list(m.get('textures',{}).items()):
            if ref.startswith('#'): continue
            base=ref.split('/')[-1].split(':')[-1]; png=achar(f'manel2/textures/item/{base}.png') or achar(f'manel/textures/{base}.png')
            dados=Z.read(png); (F/f'textures/item/n/{base}.png').write_bytes(dados)
            if png+'.mcmeta' in N: (F/f'textures/item/n/{base}.png.mcmeta').write_bytes(Z.read(png+'.mcmeta'))
            im=Image.open(io.BytesIO(dados)).convert('RGBA'); tex[chave]=im.crop((0,0,im.width,im.width)) if im.height>im.width and png+'.mcmeta' in N else im
            m['textures'][chave]=f'fallen:item/n/{base}'
        for e in m.get('elements',[]):
            r=e.get('rotation')
            if r and r.get('angle') not in (-45,-22.5,0,22.5,45): avisos.append(f'{novo}: ângulo {r.get("angle")}')
            if not all(-16<=x<=32 for x in e['from']+e['to']): avisos.append(f'{novo}: fora do limite')
        (F/f'models/item/w/{nome}.json').write_text(json.dumps(m,separators=(',',':'))); miniaturas(m,tex,nome)
        if base_: linhas.append(f'{nome} {grupo}')
# mantém o que outros geradores (arsenal.py) puseram na lista
lista=R/'peaceful/guarda_novas.txt'; meus={l.split()[0] for l in linhas}
outras=[l for l in lista.read_text().split('\n') if l and l.split()[0] not in meus] if lista.exists() else []
lista.write_text('\n'.join(linhas+outras))
print(len(linhas),'armas; avisos:',len(avisos),sorted(set(avisos))[:6])
