from pathlib import Path
import json,os,sys,shutil,subprocess as sp,zipfile
import tempfile
root=Path(__file__).resolve().parent
case=sys.argv[1]
assert case in ("legacy","combat","modern","plus","glow","player","arena")
v="1.21.1" if case=="modern" else "1.19.2"
g=Path(sys.argv[2]).resolve()
jar=Path(sys.argv[3]).resolve()
if case in ("glow","player","arena"):v=jar.stem.removeprefix("peaceful-")
assert jar.name=="peaceful-"+v+".jar"
dest=Path(tempfile.mkdtemp(prefix="peaceful-demo-"))
print(dest,flush=True)
if case=="player":
 folder=dest/'config/peaceful'
 folder.mkdir(parents=True)
 shutil.copyfile(root.parents[1]/'src/img/fundo.png',folder/'inventory.png')
d=dest/'mods'
d.mkdir(exist_ok=True,parents=True)
shutil.copyfile(jar,d/'peaceful.jar')
api=next((g/'instances').glob('*/mods/fabric-api-*+'+v+'.jar'))
shutil.copyfile(api,d/'fabric-api.jar')
sp.run(['javac','--release','17','-d',str(dest),str(root/case/'TestGui.java')],check=True)
with zipfile.ZipFile(d/'qa.jar','w') as z:
 z.write(dest/'TestGui.class','TestGui.class')
 z.writestr('fabric.mod.json',json.dumps(dict(schemaVersion=1,id='peacefultest',version='1.0.0',environment='client',entrypoints={'client':['TestGui::init']})))
folder=g/'versions'/('fabric-'+v)
data=json.loads((folder/(v+'.json')).read_text())
fab=json.loads((folder/('fabric-'+v+'.json')).read_text())
lib=[]
for x in fab['libraries']+data['libraries']:
 name=x['name']
 if 'natives-' in name and not name.endswith('natives-windows'):continue
 if 'rules' in x and not any(r.get('os',{}).get('name')=='windows' for r in x['rules']):continue
 group,art,ver,*rest=name.split(':')
 path=g/'libraries'/group.replace('.','/')/art/ver/('-'.join([art,ver]+rest)+'.jar')
 if path.exists():lib.append(path)
 else:print('missing',path)
lib.append(folder/('fabric-'+v+'.jar'))
(dest/'options.txt').write_text('tutorialStep:none\njoinedFirstServer:true\npauseOnLostFocus:false\nrenderDistance:3\nsimulationDistance:5\nguiScale:2\nmaxFps:40\nfullscreen:false\nversion:'+str(3120 if v=='1.19.2' else 3955)+'\n')
args=['-Dqa.shulker='+str(case=='arena' and v=='1.21.1').lower(),'-Xmx1550m','-XX:ActiveProcessorCount=3','-Djava.net.useSystemProxies=false','-Dhttps.proxyHost=127.0.0.1','-Dhttps.proxyPort=1','-cp',';'.join(map(str,lib)),fab['mainClass'],'--username','HudTester','--version',v,'--gameDir',str(dest),'--assetsDir',str(g/'assets'),'--assetIndex','fabric-'+v,'--uuid','00000000000000000000000000000001','--accessToken','0','--userType','legacy','--width','1000','--height','650','--demo']
(dest/'args.txt').write_text('\n'.join('"'+a.replace(chr(92),'/')+'"' for a in args))
java=next((g/('java-17' if v=='1.19.2' else 'java-21')).glob('*/bin/java.exe'))
with (dest/'test.log').open('w') as f:
 r=sp.run([str(java),'@args.txt'],cwd=dest,stdout=f,stderr=sp.STDOUT,timeout=300)
 print(r.returncode)

log=(dest/"test.log").read_text("utf8",errors="replace")
if case=="player":
 assert r.returncode==0 and "PLAYER COMPLETE" in log, dest
 for name in ("inventory","music","142","167","185","204"):
  assert (dest/"screenshots"/("player-"+name+".png")).is_file()
 sys.exit()
if case=="arena":
 assert r.returncode==0 and "ARENA COMPLETE" in log,dest
 for shot in ["edge","glass113","glass132","shulker"]+["preview"+str(i) for i in range(5)]:
  assert (dest/"screenshots"/("arena-"+shot+".png")).is_file()
 sys.exit()
if case=="glow":
 assert r.returncode==0 and "GLOW COMPLETE" in log, dest
 assert all((dest/"screenshots"/f"glow-{i}.png").exists() for i in range(15))
 sys.exit()
assert r.returncode==0 and "WORLD COMPLETE" in log, dest
if case=="plus":assert "CREDITS OK" in log and (dest/"config/peaceful-bench.tsv").is_file()
elif case=="legacy":assert log.count("LEGACY VERIFIED")==2
else:assert log.count("DUEL VERIFIED")==3
if case=="combat":assert log.count("STREAK VERIFIED")==8
