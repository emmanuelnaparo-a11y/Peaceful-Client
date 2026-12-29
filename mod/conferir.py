#!/usr/bin/env python3
"""Confere o código contra o Yarn (sem compilar). Uso: conferir.py PASTA_YARN [versões...]
PASTA_YARN/<versão>/mappings = ramo <versão> de github.com/FabricMC/yarn. Não substitui o build."""
import sys,re,pathlib,shutil,tempfile,subprocess,json
AQUI=pathlib.Path(__file__).parent; Y=pathlib.Path(sys.argv[1])
TODAS=('1.19.2 1.19.3 1.19.4 1.20 1.20.1 1.20.2 1.20.3 1.20.4 1.20.5 1.20.6 1.21 1.21.1 '+' '.join(f'1.21.{i}' for i in range(2,12))).split()
def yarn(v):
    C={}; inter={}; pend=[]
    for f in (Y/v/'mappings').rglob('*.mapping'):
        pilha={}
        for l in f.read_text(encoding='utf-8').splitlines():
            n=len(l)-len(l.lstrip('\t')); p=l.split()
            if not p: continue
            if p[0]=='CLASS':
                o,nm=p[1],p[2] if len(p)>2 else p[1]
                if n: po,pn=pilha[n-1]; o=o if '/' in o else po+'$'+o; nm=nm if '/' in nm else pn+'$'+nm
                pilha[n]=(o,nm); inter[o]=nm; C.setdefault(nm,{})
            elif p[0] in('METHOD','FIELD') and n-1 in pilha:
                nome=p[2] if len(p)>3 else p[1]
                C[pilha[n-1][1]].setdefault(nome,[]).append(p[-1])
    t=lambda d:re.sub(r'L([^;]+);',lambda m:'L'+inter.get(m[1],m[1])+';',d)
    return {c:{k:[t(d) for d in ds] for k,ds in m.items()} for c,m in C.items()}
def codigo(v):
    d=pathlib.Path(tempfile.mkdtemp())/'mod'; shutil.copytree(AQUI,d)
    r=subprocess.run([sys.executable,d/'adaptar.py',v,d,'--tentar'],capture_output=True,text=True)
    fs={p.name:re.sub(r'//.*|/\*[\s\S]*?\*/','',p.read_text(encoding='utf-8')) for p in (d/'src/main/java/peaceful').rglob('*.java')}
    shutil.rmtree(d.parent); return fs,(r.stderr.strip() if r.returncode else '')
def nomes(C): return {k for m in C.values() for k in m}
base=yarn('1.21.1'); bn=nomes(base)
# métodos do Java puro não estão no Yarn: sem isto viram alarme falso
JAVA=set('toLowerCase substring startsWith keySet removeIf computeIfAbsent freeMemory ofString'.split())
bn-=JAVA
def conferir(v):
    C=base if v=='1.21.1' else yarn(v); todos=nomes(C); fs,erro=codigo(v); out=[]
    if erro: out.append('adaptador: '+erro)
    proprios={m for s in fs.values() for m in re.findall(r'\b(?:void|int|float|double|boolean|String|static \w+)\s+(\w+)\s*\(',s)}
    for arq,s in sorted(fs.items()):
        imp={}
        for c in re.findall(r'import (net\.minecraft\.[\w.]+);',s):
            ps=c.split('.'); i=next(i for i,x in enumerate(ps) if x[0].isupper()); k='/'.join(ps[:i+1])+''.join('$'+x for x in ps[i+1:])
            imp[ps[-1]]=k
            if k not in C: out.append(f'{arq}: classe {c} não existe')
        alvo=re.search(r'@Mixin\(\s*(?:value\s*=\s*)?([\w.]+)\.class',s)
        if alvo:
            a=alvo[1]; k=imp.get(a.split('.')[0],a.replace('.','/'))
            if '.' in a and a.split('.')[0] in imp: k+='$'+a.split('.',1)[1].replace('.','$')
            for m in re.findall(r'method\s*=\s*"([^"]+)"',s):
                nome,_,d=m.partition('('); d='('+d if d else ''
                ds=C.get(k,{}).get(nome)
                if nome=='<init>': continue
                if ds is None: out.append(f'{arq}: mixin {a}.{nome} '+('não declarado nesta classe (ver se é herdado)' if nome in todos else 'NÃO EXISTE'))
                elif d and d not in ds: out.append(f'{arq}: mixin {a}.{nome} assinatura mudou: {ds}')
        usados=set(re.findall(r'(?<![\w$])([a-z]\w+)\s*\(',s))
        for n in sorted(usados-proprios-{'ifPresent','replaceAll','trim'}):  # os três são do Java
            if n in bn and n not in todos: out.append(f'{arq}: método {n}() não existe')
    return out
if __name__=='__main__':
    res={v:conferir(v) for v in (sys.argv[2:] or TODAS)}
    for v,o in res.items(): print(f'== {v}: {len(o)} suspeita(s)'); print(''.join(f'   {x}\n' for x in o),end='')
