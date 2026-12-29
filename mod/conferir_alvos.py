#!/usr/bin/env python3
"""Confere os `target = "Lclasse;metodo(...)"` dos mixins nas 22 versões. Se o método não existe com essa assinatura,
o ajuste some calado (require = 0). Uso: python3 conferir_alvos.py PASTA_YARN. Não vê se a chamada está mesmo lá dentro."""
import sys,re,json,shutil,subprocess,tempfile,pathlib
aqui=pathlib.Path(__file__).resolve().parent; yarn=pathlib.Path(sys.argv[1])
V=(aqui/'conferir_mixins.py').read_text(encoding='utf-8').split("V='")[1].split("'")[0].split()
def mapas(v):
    inter={}; M={}
    for f in (yarn/v/'mappings').rglob('*.mapping'):
        pilha=[]
        for l in f.read_text(encoding='utf-8').splitlines():
            n=len(l)-len(l.lstrip('\t')); p=l.split()
            if not p: continue
            if p[0]=='CLASS':
                nome=p[2] if len(p)>2 else p[1]
                if n: nome=pilha[n-1][0]+'$'+nome; i=pilha[n-1][1]+'$'+p[1].split('/')[-1]
                else: i=p[1]
                pilha=pilha[:n]+[(nome,i)]; inter[i]=nome; M.setdefault(nome,{})
            elif p[0]=='METHOD' and pilha and len(p)>=3:
                M[pilha[n-1][0]].setdefault(p[2] if len(p)>3 else p[1],[]).append(p[-1])
    tr=lambda d: re.sub(r'L([^;]+);',lambda m:'L'+inter.get(m[1],m[1])+';',d)
    return {c:{n:[tr(d) for d in ds] for n,ds in ms.items()} for c,ms in M.items()}
saida={}; total=0
for v in V:
    tmp=pathlib.Path(tempfile.mkdtemp())/'m'; shutil.copytree(aqui,tmp)
    subprocess.run([sys.executable,str(tmp/'adaptar.py'),v,str(tmp)],capture_output=True,check=True)
    M=mapas(v); base=tmp/'src/main'
    for nome in json.loads((base/'resources/peaceful.mixins.json').read_text(encoding='utf-8'))['client']:
        s=(base/f'java/peaceful/mixin/{nome}.java').read_text(encoding='utf-8')
        s=re.sub(r'"\s*\+\s*"','',s)
        for dono,met,desc in re.findall(r'target\s*=\s*"L(net/minecraft/[\w/$]+);(\w+)(\([^"]*)"',s):
            total+=1
            ds=M.get(dono,{}).get(met)
            # método herdado ou sobrescrito não aparece na classe: só acusa quando há o nome com outra assinatura
            if ds and desc not in ds: saida.setdefault(f'{nome}: {dono.split("/")[-1]}.{met}{desc}  (no jogo: {" | ".join(ds)})'.replace('net/minecraft/',''),[]).append(v)
            elif not ds and not any(desc in x.get(met,[]) for x in M.values()): saida.setdefault(f'{nome}: {dono.split("/")[-1]}.{met} não existe com essa assinatura'.replace('net/minecraft/',''),[]).append(v)
    shutil.rmtree(tmp.parent)
for k,v in saida.items(): print(k,'->',' '.join(v))
print(f'conferidos: {total} alvos; suspeitos: {len(saida)}')
