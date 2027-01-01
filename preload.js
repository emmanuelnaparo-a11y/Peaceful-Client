const {contextBridge,ipcRenderer:r}=require('electron');
contextBridge.exposeInMainWorld('peace',{...Object.fromEntries(['novidades','shareProfile','studio','state','login','logout','save','edit','del','play','cancel','servers','addServer','delServer','search','install','discord','installed','ping','mods','modChange','repair','dup','backup','restore','import','expPerfil','impPerfil','log','perfil','cfg','cfgPadrao','javaEscolher','javaAuto','pasta','verify','diag','fix','central','galeria','atualizacao','baixar','abrirLogin'].map(n=>[n,a=>r.invoke(n,a)])),on:f=>r.on('ev',(_,m)=>f(m))});

