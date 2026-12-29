#!/usr/bin/env python3
"""Vídeo da 13d.4: a entrada real do launcher com nome e skin simulados. Uso: python3 video_etapa13d4.py SAIDA"""
import sys,pathlib,subprocess,tempfile,base64,io,shutil
from PIL import Image,ImageDraw
from playwright.sync_api import sync_playwright
AQUI=pathlib.Path(__file__).parent; saida=pathlib.Path(sys.argv[1]); saida.mkdir(parents=True,exist_ok=True)
s=Image.new('RGBA',(64,64)); d=ImageDraw.Draw(s)
d.rectangle((8,8,15,15),fill=(200,200,200,255)); d.rectangle((8,8,15,10),fill=(50,50,50,255))
d.point([(10,12),(13,12)],fill=(20,20,20,255)); b=io.BytesIO(); s.save(b,'PNG')
skin='data:image/png;base64,'+base64.b64encode(b.getvalue()).decode()
FALSO=f"window.peace={{on(){{}},state:async()=>({{name:'Jogador',versions:['1.21.1'],maxRam:8,instances:[]}}),servers:async()=>[],perfil:async()=>({{name:'Jogador',skin:'{skin}'}})}};"
tmp=pathlib.Path(tempfile.mkdtemp())
with sync_playwright() as p:
    nav=p.chromium.launch(); c=nav.new_context(viewport={'width':960,'height':540},record_video_dir=str(tmp),record_video_size={'width':960,'height':540})
    g=c.new_page(); g.add_init_script(FALSO); g.goto((AQUI/'src/index.html').resolve().as_uri()); g.wait_for_timeout(3500)
    g.screenshot(path=str(saida/'etapa13d4.png')); g.wait_for_timeout(2500); c.close(); nav.close()
mp4=saida/'etapa13d4.mp4'
subprocess.run(['ffmpeg','-y','-loglevel','error','-i',str(next(tmp.glob('*.webm'))),'-pix_fmt','yuv420p','-crf','30','-an',str(mp4)],check=True)
(saida/'etapa13d4.html').write_text('<!doctype html><meta charset="utf-8"><body style="margin:0;background:#000"><video style="width:100%" autoplay loop muted controls src="data:video/mp4;base64,'+base64.b64encode(mp4.read_bytes()).decode()+'"></video>',encoding='utf-8')
