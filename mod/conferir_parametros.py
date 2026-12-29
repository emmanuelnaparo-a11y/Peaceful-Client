#!/usr/bin/env python3
"""Confere TIPOS nos mixins das 22 versões (Yarn): parâmetros do @Inject, tipo do @Accessor e campos/métodos @Shadow.
Erro nisso fecha o jogo mesmo com require = 0. Uso: python3 conferir_parametros.py PASTA_YARN
Precisa de: pip install tree-sitter tree-sitter-java. Não compila e não vê se um método herdado é sobrescrito."""
import sys,re,json,shutil,subprocess,tempfile,pathlib
import tree_sitter_java
from tree_sitter import Parser,Language
P=Parser(Language(tree_sitter_java.language()))
aqui=pathlib.Path(__file__).resolve().parent; yarn=pathlib.Path(sys.argv[1])
V=(aqui/'conferir_mixins.py').read_text(encoding='utf-8').split("V='")[1].split("'")[0].split()
PRIM=dict(Z='boolean',B='byte',C='char',S='short',I='int',J='long',F='float',D='double',V='void')
PAIS={'SliderWidget':['ClickableWidget'],'PressableWidget':['ClickableWidget'],'TabButtonWidget':['ClickableWidget'],'TextFieldWidget':['ClickableWidget'],
      'ClickableWidget':['Drawable','Element'],'EntryListWidget':['ContainerWidget','ScrollableWidget','ClickableWidget','AbstractParentElement','Drawable'],
      'ClientPlayNetworkHandler':['ClientCommonNetworkHandler','ClientPlayPacketListener','PacketListener']}
def mapas(v):
    inter={}; C={}
    for f in (yarn/v/'mappings').rglob('*.mapping'):
        pilha=[]
        for l in f.read_text(encoding='utf-8').splitlines():
            n=len(l)-len(l.lstrip('\t')); p=l.split()
            if not p: continue
            if p[0]=='CLASS':
                nome=(p[2] if len(p)>2 else p[1]).split('/')[-1]; i=p[1].split('/')[-1]
                pilha=pilha[:n]+[(nome,i)]
                inter['$'.join(x[1] for x in pilha)]=nome
                C.setdefault('.'.join(x[0] for x in pilha),{'M':{},'F':{}})
            elif pilha and p[0] in('METHOD','FIELD') and len(p)>=3:
                c=C['.'.join(x[0] for x in pilha[:n])]
                nome=p[2] if len(p)>3 else p[1]
                if p[0]=='METHOD': c['M'].setdefault(nome,[]).append(p[-1])
                else: c['F'][nome]=p[-1]
    return inter,C
def tipos(desc,inter):
    out=[]; i=0
    while i<len(desc):
        a=0
        while desc[i]=='[': a+=1; i+=1
        if desc[i]=='L':
            j=desc.index(';',i); cam=desc[i+1:j].split('/')[-1]; i=j+1
            t=inter.get(cam,cam.split('$')[-1])
        else: t=PRIM[desc[i]]; i+=1
        out.append(t+'[]'*a)
    return out
def procura(C,c,tipo,nome):
    r=C.get(c,{}).get(tipo,{}).get(nome)
    if r: return r
    for pai in PAIS.get(c,[]):
        r=procura(C,pai,tipo,nome)
        if r: return r
def simples(t): return re.sub(r'<.*>','',t,flags=re.S).split('.')[-1].strip()
def nos(n):
    yield n
    for f in n.children: yield from nos(f)
def texto(n): return n.text.decode()
def confere(v,nome,s,C,inter,saida,cont):
    m=re.search(r'@Mixin\(\s*(?:value\s*=\s*)?([\w.]+)\.class',s)
    t=re.search(r'@Mixin\(targets\s*=\s*"([\w.$]+)"',s)
    alvo=t[1] if t else (m[1] if m else None)
    if not alvo: return
    classe='.'.join(x for x in re.split(r'[.$]',alvo) if x[0].isupper())
    if classe not in C: return
    for n in nos(P.parse(s.encode()).root_node):
        if n.type not in('method_declaration','field_declaration'): continue
        mods=next((c for c in n.children if c.type=='modifiers'),None)
        if not mods: continue
        a=texto(mods)
        if n.type=='field_declaration':
            if '@Shadow' not in a: continue
            campo=texto(n.child_by_field_name('declarator').child_by_field_name('name'))
            d=procura(C,classe,'F',campo); cont['shadow']+=1
            if not d: saida.append(f'{v} {nome} @Shadow {classe}.{campo}: campo não existe')
            elif tipos(d,inter)[0]!=simples(texto(n.child_by_field_name('type'))): saida.append(f'{v} {nome} @Shadow {campo}: o jogo usa {tipos(d,inter)[0]}, o mixin usa {texto(n.child_by_field_name("type"))}')
            continue
        metodo=texto(n.child_by_field_name('name'))
        # @Coerce aceita um tipo pai do original
        ps=['*' if 'Coerce ' in texto(p) else simples(texto(p.child_by_field_name('type'))) for p in n.child_by_field_name('parameters').children if p.type=='formal_parameter']
        ret=simples(texto(n.child_by_field_name('type')))
        ac=re.search(r'@Accessor(?:\("(\w+)"\))?',a)
        if ac:
            campo=ac[1] or re.sub(r'^\w*?\$?(get|set|is)','',metodo); campo=campo[0].lower()+campo[1:]
            d=procura(C,classe,'F',campo); quer=ret if ret!='void' else ps[0]; cont['accessor']+=1
            if not d: saida.append(f'{v} {nome} @Accessor {classe}.{campo}: campo não existe')
            elif tipos(d,inter)[0]!=quer: saida.append(f'{v} {nome} @Accessor {campo}: o jogo usa {tipos(d,inter)[0]}, o mixin usa {quer}')
            continue
        if '@Shadow' in a:
            ds=procura(C,classe,'M',metodo); cont['shadow']+=1
            if not ds: cont['nv']+=1
            elif not any(tipos(d[1:d.index(')')],inter)==ps for d in ds): saida.append(f'{v} {nome} @Shadow {metodo}{ps}: assinatura diferente')
            continue
        if '@Inject' not in a: continue
        ci=next((i for i,p in enumerate(ps) if p.startswith('CallbackInfo')),None)
        if ci is None: saida.append(f'{v} {nome} {metodo}: @Inject sem CallbackInfo'); continue
        for alvo_m in re.findall(r'\bmethod\s*=\s*\{?\s*"([^"]+)"',a):
            nm,_,desc=alvo_m.partition('(')
            ds=procura(C,classe,'M',nm)
            if not ds or nm.startswith(('<','method_')): cont['nv']+=1; continue
            if desc:
                quer=tipos(desc.split(')')[0],inter) if 'class_' in desc else [x for x in tipos(desc.split(')')[0],{})]
                ds=[d for d in ds if tipos(d[1:d.index(')')],inter)==quer] or ds
            cont['inject']+=1
            opcoes=[(tipos(d[1:d.index(')')],inter),tipos(d[d.index(')')+1:],inter)[0]) for d in ds]
            args=ps[:ci]
            def serve(q,r): return (not args or len(args)==len(q) and all(a in('*',b) for a,b in zip(args,q))) and (ps[ci]=='CallbackInfo')==(r=='void')
            if not any(serve(q,r) for q,r in opcoes):
                saida.append(f'{v} {nome} {classe}.{nm}: o mixin recebe {args}+{ps[ci]}, o jogo tem {" ou ".join(f"{q}->{r}" for q,r in opcoes)}')
total={'inject':0,'accessor':0,'shadow':0,'nv':0}; saida=[]
for v in V:
    tmp=pathlib.Path(tempfile.mkdtemp())/'m'; shutil.copytree(aqui,tmp)
    r=subprocess.run([sys.executable,str(tmp/'adaptar.py'),v,str(tmp)],capture_output=True,text=True)
    if r.returncode: saida.append(f'{v} ADAPTADOR FALHOU'); continue
    inter,C=mapas(v); base=tmp/'src/main'
    j=json.loads((base/'resources/peaceful.mixins.json').read_text(encoding='utf-8'))
    for nome in j.get('client',[])+j.get('mixins',[]):
        f=base/f'java/peaceful/mixin/{nome}.java'
        if f.exists(): confere(v,nome,f.read_text(encoding='utf-8'),C,inter,saida,total)
        else: saida.append(f'{v} {nome}: arquivo não existe')
    shutil.rmtree(tmp.parent)
print('\n'.join(saida) or 'nenhuma diferença de tipo')
print(f"conferidos: {total['inject']} injeções, {total['accessor']} accessors, {total['shadow']} shadows; não verificáveis: {total['nv']}; problemas: {len(saida)}")
