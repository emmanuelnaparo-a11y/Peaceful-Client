"""Validação de artefatos, sem executar classes do jogo."""
from pathlib import Path
import hashlib, json, sys, shutil, zipfile
versions = json.loads(Path("versions.json").read_text())
if len(versions)!=22 or len(set(versions))!=22:
    sys.exit("Lista de versões inválida")

def check(path, version):
    with zipfile.ZipFile(path) as jar:
        meta=json.loads(jar.read("fabric.mod.json"))
        if meta["id"]!="peaceful" or meta["depends"]["minecraft"]!=version:
            sys.exit(f"Mod incompatível em {path}")
        for name in ("CombatStats","MatchLog","SprintLabel","BladeRules","BladeBadge","Atelier","Backdrop","Bench","Peaceful","ClickGui","Module","Friends","FriendsScreen","Online","Guarda","Wardrobe","Curvas","Echo","Combat","Visual","Ui","Hud","Pulse","PlayTime","Media","CapeLocal","mixin/CapeLocalMixin","PopTweaks","mixin/PopMixin","mixin/PopParticleMixin"):
            data=jar.read(f"peaceful/{name}.class")
            if data[:4]!=bytes.fromhex("cafebabe"):
                sys.exit(f"Classe inválida: {name}")
        jar.getinfo("assets/peaceful/textures/menu/curvas.png")
        for resource in ("media.txt","textures/capes/preta.png","textures/capes/branca.png","font/semi.ttf"):
            jar.getinfo("assets/peaceful/"+resource)
        if tuple(map(int,version.split("."))) < (1,20,2):
            jar.getinfo("peaceful/HudAntigo.class")
            jar.getinfo("assets/peaceful/textures/antigo/widgets.png")
        else:
            for sprite in ("hotbar","hotbar_selection","hotbar_offhand_left","hotbar_offhand_right"):
                jar.getinfo(f"assets/peaceful/textures/gui/sprites/hud/{sprite}.png")
        if version in ("1.19.2","1.19.3"):
            jar.getinfo("peaceful/mixin/PauseTitleMixin.class")
        if tuple(map(int,version.split(".")))<(1,21,4):
            jar.getinfo("peaceful/BladeResources.class")
            jar.getinfo("peaceful/mixin/BladePackMixin.class")
        jar.getinfo("assets/peaceful/atelier.json")
        for i in range(10):
            for f in range(8):jar.getinfo(f"assets/peaceful/textures/capes/s{i}_{f}.png")
        catalog=jar.read("assets/peaceful/guarda_novas.txt").decode().splitlines()
        if len(set(catalog))<63 or "nova_machado_rhitta 3" not in catalog: sys.exit("Catálogo incompleto")
        for row in catalog:
            key,group=row.split()
            for j in range(8): jar.getinfo(f"assets/fallen/textures/guarda/{key}_{j}.png")
            stages=[""]+(["_0","_1","_2"] if group in ("5","6") else [])+(["_carregada"] if group=="6" else [])
            for stage in stages:
                model=json.loads(jar.read(f"assets/fallen/models/item/w/{key}{stage}.json"))
                for tex in model["textures"].values():
                    if tex.startswith("fallen:"): jar.getinfo("assets/fallen/textures/"+tex[7:]+".png")
                if tuple(map(int,version.split(".")))>=(1,21,4):
                    jar.getinfo(f"assets/fallen/items/w/{key}{stage}.json")
        bad=jar.testzip()
        if bad: sys.exit(f"Arquivo danificado: {bad}")

out=Path("saida")
if len(sys.argv)>1 and sys.argv[1]!="--app":
    v=sys.argv[1]
    if v not in versions: sys.exit("Versão desconhecida")
    jars=[p for p in Path("mod/build/libs").glob("*.jar") if not p.name.endswith(("-sources.jar","-dev.jar","-javadoc.jar"))]
    if len(jars)!=1: sys.exit(f"Esperado um JAR para {v}, encontrados {jars}")
    check(jars[0],v)
    out.mkdir(exist_ok=True)
    shutil.copyfile(jars[0],out/f"peaceful-{v}.jar")
else:
    if "--app" in sys.argv: out=Path("dist/win-unpacked/resources/app")
    expected={f"peaceful-{v}.jar" for v in versions}
    actual={p.name for p in out.glob("peaceful*.jar")}
    if expected!=actual: sys.exit(f"JARs faltando ou inesperados: {expected^actual}")
    for v in versions: check(out/f"peaceful-{v}.jar",v)
    hashes={v:hashlib.sha256((out/f"peaceful-{v}.jar").read_bytes()).hexdigest() for v in versions}
    index=out/"peaceful-jars.json"
    if "--app" in sys.argv:
        if json.loads(index.read_text("utf8"))!=hashes:
            sys.exit("Índice dos mods diverge do launcher empacotado")
    else:
        index.write_text(json.dumps(hashes,indent=2),"utf8")
    print("22 JARs conferidos em",out)
