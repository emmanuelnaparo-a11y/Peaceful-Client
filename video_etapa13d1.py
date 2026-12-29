#!/usr/bin/env python3
"""Vídeo da 13d.1: a interface real do launcher com dados simulados. Uso: python3 video_etapa13d1.py SAIDA"""
import sys,pathlib,subprocess,tempfile,base64
from playwright.sync_api import sync_playwright
AQUI=pathlib.Path(__file__).parent; saida=pathlib.Path(sys.argv[1]); saida.mkdir(parents=True,exist_ok=True)
FALSO="""window.peace={on(){},state:async()=>({name:'Jogador',versions:['1.21.1'],maxRam:8,instances:[{id:'a',name:'Minha instância',version:'1.21.1',ram:4}]}),
servers:async()=>[],repair:async()=>'',log:async()=>'== LAUNCHER ==\\n(exemplo simulado)\\nBaixando Fabric\\nAbrindo o Minecraft\\n\\n== JOGO ==\\nLoading Minecraft 1.21.1 with Fabric Loader\\nSound engine started'};"""
tmp=pathlib.Path(tempfile.mkdtemp()); n=0
with sync_playwright() as p:
    b=p.chromium.launch(); g=b.new_page(viewport={'width':960,'height':540}); g.add_init_script(FALSO)
    g.goto((AQUI/'src/index.html').resolve().as_uri()); g.evaluate("skip();go('inst')"); g.wait_for_timeout(1200)
    def grava(seg):
        global n
        for _ in range(int(seg*10)):
            g.screenshot(path=str(tmp/f'{n:04}.png')); n+=1; g.wait_for_timeout(60)
    grava(1.5); g.click('text=Editar'); grava(2.5); g.click('#rep'); grava(1.5); g.click('#rep'); grava(2); g.click('#vlog'); grava(3); b.close()
mp4=saida/'etapa13d1.mp4'
subprocess.run(['ffmpeg','-y','-loglevel','error','-framerate','10','-i',str(tmp/'%04d.png'),'-pix_fmt','yuv420p','-crf','30',str(mp4)],check=True)
(saida/'etapa13d1.html').write_text('<!doctype html><meta charset="utf-8"><body style="margin:0;background:#000"><video style="width:100%" autoplay loop muted controls src="data:video/mp4;base64,'+base64.b64encode(mp4.read_bytes()).decode()+'"></video>',encoding='utf-8')
