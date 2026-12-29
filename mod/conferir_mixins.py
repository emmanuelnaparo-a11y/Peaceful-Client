#!/usr/bin/env python3
"""Confere se cada método alvo dos mixins existe na classe, nas 22 versões (Yarn). Uso: python3 conferir_mixins.py PASTA_YARN
Não compila: não vê parâmetros, nem se o método herdado é sobrescrito na própria classe (o mixin exige isso)."""
import sys,re,shutil,subprocess,tempfile,pathlib
aqui=pathlib.Path(__file__).resolve().parent; yarn=pathlib.Path(sys.argv[1])
V='1.19.2 1.19.3 1.19.4 1.20 1.20.1 1.20.2 1.20.3 1.20.4 1.20.5 1.20.6 1.21 1.21.1 1.21.2 1.21.3 1.21.4 1.21.5 1.21.6 1.21.7 1.21.8 1.21.9 1.21.10 1.21.11'.split()
def classes(v):
    """nome yarn -> (métodos com nome, super desconhecido)"""
    out={}
    for f in (yarn/v/'mappings').rglob('*.mapping'):
        pilha=[]
        for l in f.read_text(encoding='utf-8').splitlines():
            n=len(l)-len(l.lstrip('\t')); p=l.strip().split()
            if not p: continue
            if p[0]=='CLASS':
                pilha=pilha[:n]+[p[-1] if len(p)>2 else p[1]]
                nome='.'.join(x.split('/')[-1] for x in pilha); out.setdefault(nome,set())
            elif p[0]=='METHOD' and len(p)>=4 and pilha: out['.'.join(x.split('/')[-1] for x in pilha[:n])].add(p[2])
    return out
# os mapas só listam um método onde ele é declarado primeiro: olhar também os pais
PAIS={'SliderWidget':['ClickableWidget'],'PressableWidget':['ClickableWidget'],'TabButtonWidget':['ClickableWidget'],'TextFieldWidget':['ClickableWidget'],
      'ClickableWidget':['Drawable','Element'],'EntryListWidget':['ContainerWidget','ScrollableWidget','ClickableWidget','AbstractParentElement','Drawable'],
      'ClientPlayNetworkHandler':['ClientCommonNetworkHandler','ClientPlayPacketListener','PacketListener']}
def todos(C,c):
    r=set(C.get(c,()))
    for pai in PAIS.get(c,[]): r|=todos(C,pai)
    return r
for v in V:
    tmp=pathlib.Path(tempfile.mkdtemp())/'m'; shutil.copytree(aqui,tmp)
    r=subprocess.run([sys.executable,str(tmp/'adaptar.py'),v,str(tmp)],capture_output=True,text=True)
    if r.returncode: print(v,'ADAPTADOR FALHOU',r.stderr[-300:]); continue
    C=classes(v); base=tmp/'src/main'
    lista=re.findall(r'"(\w+(?:Mixin|Accessor))"',(base/'resources/peaceful.mixins.json').read_text())
    for nome in lista:
        f=base/f'java/peaceful/mixin/{nome}.java'
        if not f.exists(): print(v,nome,'ARQUIVO NÃO EXISTE'); continue
        s=f.read_text(encoding='utf-8')
        m=re.search(r'@Mixin\(\s*(?:value\s*=\s*)?([\w.]+)\.class',s)
        t=re.search(r'@Mixin\(targets\s*=\s*"([\w.$]+)"',s)   # classe interna escrita por extenso
        if t: m=[None,'.'.join(x for x in re.split(r'[.$]',t[1]) if x[0].isupper())]
        if not m: print(v,nome,'sem alvo reconhecido'); continue
        alvo=m[1].split('.'); classe='.'.join(x for x in alvo if x[0].isupper())
        if classe not in C: print(v,nome,'CLASSE NÃO EXISTE',classe); continue
        for met in re.findall(r'\bmethod\s*=\s*\{?\s*"([^"(]+)',s)+re.findall(r'@(?:Invoker|Accessor)\("(\w+)"\)',s):
            if met.startswith('<') or met.startswith('method_') or met in todos(C,classe): continue
            if re.search(r'@Accessor\("%s"\)'%met,s): continue  # campo, não método
            tolera='require = 0' in s
            print(v,nome,f'{classe}.{met}','não está na classe',"(tolerado: fica sem efeito)" if tolera else '(PODE FECHAR O JOGO)')
    shutil.rmtree(tmp.parent)
print('fim')
