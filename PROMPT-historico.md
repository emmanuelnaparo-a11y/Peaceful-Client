# LEIA PRIMEIRO: onde paramos (13d.72)

13d.72 (NÃO compilada): "Alternar correr" e "Alternar agachar" mostram no HUD "Sprinting/Sneaking (toggled)" (nos 3 idiomas) só enquanto se está correndo/agachado; o ajuste Indicador vem ligado neles (`Hud.java`, `Module.java`, `idiomas.tsv`). `adaptar.py` 22/22. Testar: ligar o módulo, tocar na tecla, mover no editor de HUD. Se quem já usava não vir o texto, conferir o ajuste Indicador.
PRÓXIMA: só o que eu pedir ou relatar dos testes.

# Anterior (13d.71)


13d.71 (NÃO compilada): três idiomas (inglês padrão, espanhol, português), só no Click GUI e no launcher, como pedido. Mod: `Lang.java` + `assets/peaceful/idiomas.tsv`, escolha em "Menus Peaceful" > Idioma · Language. Launcher: `src/i18n.js`, escolha em Ajustes > Geral. Chave de tradução = texto em português: texto novo precisa de linha nos dois dicionários. NÃO traduza outras telas nem refaça nada sem eu pedir.
`adaptar.py` 22/22 e `teste_launcher.js` ok. Launcher conferido no navegador com dados falsos, não no Electron. Testar no jogo e no Windows: trocar os três, reabrir, textos cortados.
PRÓXIMA: corrigir o que eu relatar dos testes.

# Anterior (13d.70)


13d.69 intro (`mixin/SplashMixin.java`, TAIL do SplashOverlay, usa @Shadow reloadCompleteTime) e 13d.70 Temas (módulo THEMES: rainbow, 9 cores ou "minha" com matiz e força; `Theme.tint` troca o branco em Ui, Click GUI, HUD; moldura no inventário com `HandledScreenAccessor`). NÃO compiladas; adaptar 22/22. São 69 módulos.
Testar primeiro: se o jogo ABRE (SplashMixin/Accessor) e o inventário.
Faltava: 13d.71 idiomas em Ajustes, launcher e mod: inglês (principal), espanhol, português.

# Anterior (13d.68)

13d.68 feita (não compilada/não medida): launcher instala Sodium, Lithium, ImmediatelyFast, FerriteCore e EntityCulling uma vez por instância (`modrinth.ensurePerf`, testado em Node com rede simulada); flags G1; Target HUD mostra "usou N". TESTAR: se o jogo abre com o Sodium nas versões usadas e o FPS antes/depois. Se ainda cair ao segurar espada, reduzir elementos das armas `nova_*` (até 777 cubos) ou desequipar no Guarda-roupa para comparar.
PRÓXIMA: 13d.69 intro (não há mixin de SplashOverlay ainda; na intro inicial a fonte do mod ainda não carregou).

# Anterior (13d.67)

13d.67 feita (NÃO compilada): sem contorno amarelo no launcher; partículas só param com o jogo aberto e o launcher sem foco; botão "Carregar mais" no Modrinth; mira com espaço 0 por padrão e sem buraco; ícone e mensagem dos servidores com cor (`Motd.java`); fonte com pixels inteiros (`mod/ajustar_fonte.py`, semi passou de 8.5 para 8). `adaptar.py` 22/22.
Testar no jogo: letras na escala de GUI 2, 3 e 4; 1.20.5+ (texto agora do mesmo tamanho das antigas).

## Pedidos do usuário que faltam (uma etapa por vez, nas 22; entregar foto pequena, source zipada e este prompt)
1. 13d.68 DESEMPENHO (prioridade): caiu de ~500 para ~100 FPS; segurar espada derruba de ~300 para ~100 (ver armas `nova_*`: quantidade de elementos dos modelos; `Ui.round`, HUD e mixins por quadro). Pedir a versão (vista: 1.19.2) e se cai com os módulos desligados.
2. 13d.69 Intro bonita no lugar da tela da Mojang Studios.
3. 13d.70 Idiomas no Ajustes: inglês (principal), espanhol e português, no launcher e no mod.
4. 13d.71 Temas: cor do menu (Esc), Click GUI, módulos ativos e inventário, com seletor de cor e modo rainbow. O usuário pediu cores: isso substitui a antiga regra só preto e branco.
5. 13d.72 Target HUD: o cliente não recebe o inventário dos outros jogadores; só dá para mostrar mãos, armadura e contar os totens que estouraram. Explicar e fazer a contagem.

---

# Peaceful Client: continuar a partir da 13d.66

Você é um desenvolvedor sênior de Electron e Fabric e um designer de interfaces. O projeto já foi começado: trabalhe em `source/`, sem recomeçar. Antes de programar, leia `source/PROGRESSO.md`, o código, `DESIGN.md`, `MODULOS.md` e as imagens.

## Minhas regras (valem acima de tudo, inclusive do DESIGN.md e do MODULOS.md)
- NÃO faça pets nem emotes (etapas 9 e 10 canceladas). Ignore qualquer menção a eles nos documentos.
- Sempre mande, ao fim de cada fase, o prompt pronto para a próxima.
- Uma etapa por vez. Pare e espere eu aprovar.
- Responda em português, em linguagem simples.
- NÃO tente compilar: eu compilo pelo GitHub Actions. Faça as etapas; se eu colar erros do Gradle, corrija.
- Economize créditos.
- No final de toda etapa envie um vídeo ou foto PEQUENO (até 960x540, cerca de 12 s), sempre simulando a interface na escala de GUI 2 do Minecraft (tela lógica 960x540) para economizar créditos.
- No final de TODA etapa envie: um vídeo (MP4 e HTML que roda como vídeo), a source, um .zip completo como este e este prompt atualizado dentro dele, sem o que já foi feito.
- Preto e branco, sem cores e sem RGB/rainbow, mesmo onde os documentos pedirem.
- Tema PAZ, nada de dojo. Use as fotos de `source/src/img/`. Sem frases como "respire fundo" ou "jogue em paz".
- Referências são só exemplo: não copie arte, textura, nome ou som. A única coisa a copiar são as ESPADAS (só no Click GUI).
- No Click GUI as categorias ficam EMBAIXO, em um dock separado da janela. Nunca em barra lateral.
- Bonito, estético, chamativo, com animações fluidas em TUDO.
- Click GUI compacto (tamanho de escala de GUI 2 em qualquer escala, cerca de 400x240), com dica ao passar o mouse. Simulações sempre na escala de GUI 2 (representa 1920x1080).
- Entrada do Click GUI: painel abre do centro, brilho na borda, cards em cascata diagonal e dock subindo com quique (cerca de 0,8 s).
- Tela de ajustes: prévia ao vivo, seções Geral, Aparência e Do módulo, escolhas visíveis em botões e Restaurar com confirmação.
- Click GUI estilo Lunar/Badlion: cards com ícone desenhado (nunca siglas), nome e botão Ligado/Desligado. Os ajustes abrem no lugar da grade, com botão voltar. Nada de painel lateral.
- NÃO mude o visual do Click GUI já feito. Vídeos seguem o desenho de `video_etapa11b.py` (fundo desfocado, grade de cards).
- Kill Effect SEM som. A prévia nos ajustes não pode pesar no FPS.
- Pacotes leves, para compartilhar.
- Não diga que testou o que não testou. Sem botão falso ou "em breve".

- No launcher só entra quem fizer login na Microsoft: login, depois a abertura, depois o client. Rota nova no `main.js` usa `rota()` (bloqueada sem conta).

- NÃO recrie os perfis Leve, Turbo e Batata. NÃO coloque Discord no Click GUI (no launcher continua).

- Ao terminar cada etapa, confira se TODOS os módulos continuam funcionando e diga como conferiu.

- Tudo que envolver Click GUI, módulos novos e outras mudanças entra em TODAS as 22 versões.

## Onde paramos

13d.74: os 22 mods compilaram no GitHub; o job `launcher` parou em `teste_inicio.js` porque o simulador não tinha `modrinth.ensurePerf`. Só o teste foi corrigido (o launcher não mudou). Ensaiado no Linux com JARs falsos: check_jars, teste_inicio, npm install, electron-builder `--win dir` e check_jars `--app`. Instalador/portátil (nsis) e o .exe no Windows NÃO testados. Próximo: rodar o workflow de novo.

13d.66: segundo build (13d.65): 20 das 22 compilaram. Corrigidas as duas restantes no `adaptar.py`: 1.21.11 (`QuadFill` ganhou `color(int)`, agora obrigatório) e 1.20 (`renderButton` precisa ser `public`). Conferido: `adaptar.py` 22/22 (68 módulos), sintaxe e `conferir_parametros.py` sem problemas. Essas duas NÃO foram recompiladas. Sem mudança visual. Próximo: rodar o workflow; com as 22 ok, testar o launcher gerado e o mod no jogo (Pop Tweaks, telas e HUD arredondados).

13d.64: 5 módulos novos nas 22 versões (68 no total): Velocidade, Hora no jogo, Contador de itens, Combo e Pop Tweaks (MODULOS #23). Arquivos: `Extra.java`, `PopTweaks.java`, `mixin/PopMixin.java`, `mixin/PopParticleMixin.java`; variantes do Pop Tweaks no fim do `adaptar.py`. Ícones novos. Conferido: `adaptar.py` 22/22 (68 módulos em cada), sintaxe Java sem erro, `conferir.py` sem aviso novo, `conferir_mixins.py` sem alvo obrigatório ausente, `conferir_parametros.py` 0 problemas (há 10 alvos não verificáveis). NÃO compilado nem testado no jogo. Testar: totem na 1.19.2, 1.20.6, 1.21.1, 1.21.8 e 1.21.11 (tamanho, posição, partículas, som); nas 1.21.6+ a posição usa ModifyArgs e é a parte com mais risco. Combo é aproximado (o cliente não sabe se o servidor aceitou o golpe). Vídeo: `python3 video_etapa13d64.py saida`. Aguarda aprovação.

13d.57 a 13d.63 escritas (HUD e telas do jogo arredondados só por textura, posições feitas de memória); NÃO compiladas. Amigos já está pronto no mod (13d.42–44).

PRÓXIMA ETAPA: eu rodo o workflow `todos-os-erros` e envio o `erros.txt`; corrija antes de qualquer função nova. Depois: testes no jogo, launcher no Windows, publicar o online e testar Amigos com duas contas. Não publique o Worker nem altere contas.

13d.56: `mod/conferir_parametros.py yarn` (novo) confere tipos de @Inject, @Accessor e @Shadow nas 22. Achou 14 assinaturas erradas, que fechariam o jogo: vinheta (1.19.2/3), fogo na tela e listas (1.21.9–1.21.11). Corrigidas no fim do `adaptar.py`; agora 0 diferenças (10 alvos não verificáveis). NÃO compilado. Testar: abrir o jogo nessas 5 versões, Low Fire pegando fogo e as listas de mundos/servidores. Rode as duas conferências (`conferir_mixins.py` e `conferir_parametros.py`) antes de entregar. Aguarda aprovação.

13d.55: corrigido fechamento na 1.21.11 (`ModelElementMixin` removido pelo adaptador; testar armas com ângulos nessa versão). `mod/conferir_mixins.py yarn` confere os alvos dos mixins nas 22 (nenhum obrigatório ausente, considerando herança; 1.20–1.20.4 têm 2 alvos tolerados em `MenuListMixin`). Mixins `Menu*` agora usam `require = 0` pelo `adaptar.py`. Não detecta parâmetros nem override ausente. Sem mudança visual. NÃO compilado.

13d.54: lista do Tab com painéis e linhas redondos (`Bloco.TAB`, `TabBlocoMixin`), 22 versões no `adaptar.py`. NÃO compilado. Testar Tab com cabeçalho e rodapé e muitos jogadores. Faltam com cantos retos: barra de itens e avisos (toasts). Nas versões antigas exigem mixins que desenham textura, arriscados sem compilar: fazer só depois do build passar.

13d.53: o usuário achou os cantos da 13d.52 quadrados. Raio de chat, placar e dica subiu para 8 (antes 4–5), com folga de 3 no chat/placar. Cantos precisam ser bem visíveis. NÃO compilado. Vale o roteiro de testes da 13d.52.

13d.52: chat, placar e dicas com cantos redondos (`Bloco.java`, `Ui.roundEnds`, mixins `BlocoFill`, `ChatBloco`, `PlacarBloco`, `Tooltip`; 1.19.x em `mod/novo19/`; 1.21.2+ a dica é textura em `assets/minecraft/textures/gui/sprites/tooltip`). Todos os mixins usam `require = 0`: se um alvo não casar, o jogo abre e o canto fica reto. `adaptar.py` 22/22. NÃO compilado. Testar em cada grupo: chat (várias linhas, rolagem, GUI 2/3/4), placar, dica de item; principalmente 1.19.x (dica), 1.21.6+ e 1.21.11 (chat). Lista do Tab, avisos e hotbar continuam originais. Aguarda aprovação.

13d.51: a janela Editar do launcher saía da tela em 960x540 (título e Salvar/Cancelar escondidos). Agora usa duas colunas ao editar (uma coluna abaixo de 720 px) e nunca passa da altura da tela, com rolagem. Só CSS e uma linha em `editar()`; o resto do launcher não mudou. Conferido com o `index.html` real no navegador em 960x540, 1280x720 e 860x500, `teste_launcher.js`, `teste_inicio.js`, `teste_diagnostico.js` e `adaptar.py` 22/22. NÃO testado no Electron/Windows. Vídeo: `python3 video_etapa13d51.py saida`. Aguarda aprovação.
Regra reforçada: toda mudança vale nas 22 versões, todas as bordas arredondadas sem pixel aparente, prévias na escala GUI 2, vídeo ou foto pequeno no fim de cada etapa.

13d.50: diagnóstico e reparo por instância no launcher (`diagnostico.js`, botão Diagnóstico, rotas `diag`/`fix`). Diagnosticar só lê; reparar desativa (não apaga) jar sobrando; mundos, configs e mods pessoais intocados. Fabric API manual passa a contar. Passaram `node teste_diagnostico.js` (22 versões, pastas temporárias) e `teste_inicio.js`; `adaptar.py` 22/22. NÃO testado no Electron/Windows. Limite: a versão da Fabric API é deduzida pelo nome do arquivo.

13d.49: abas de Criar mundo em pílulas (`mixin/MenuTabMixin.java`, 1.19.4+; 1.19.2/1.19.3 não têm abas). `adaptar.py` nas 22 sem erro. NÃO compilado. Testar: abrir Criar mundo, trocar de aba, teclado. Pendente antes de funções novas: rodar o workflow com as correções de compilação.

13d.47b — visual original do launcher e prévia com abertura.

O HTML e o CSS antes do script, as imagens e a animação de entrada foram conferidos com a 13d.40. Foi restaurado o rótulo Java. A abertura original dura 4,2 segundos antes da transição. A opção Animação de entrada continua ligada por padrão e respeita a preferência salva. Não redesenhe o launcher e não reproduza a interface em um vídeo ilustrativo. Use python previa_launcher.py previa.html para mostrar a própria página com dados de demonstração, sem executar Electron ou acessar conta real. A prévia é apenas visual. A captura anterior com uma cópia externa de Electron falhou por permissão de leitura no Windows. Não reutilize essa cópia. O launcher compilado ainda precisa ser testado.

13d.47 — abertura do jogo pelo launcher.

O launcher seleciona a instância criada e usa o mesmo fluxo em Jogar e na entrada por servidor. Bloqueia cliques simultâneos desde o início, permite cancelar a preparação e informa falhas de instância, JAR, Fabric API ou encerramento inesperado. Reutiliza a sessão válida e o perfil Fabric compatível. Para um perfil ausente ou inválido, procura um Loader estável. Preserva o JAR local quando o conteúdo já coincide.

O workflow valida os 22 mods, gera peaceful-jars.json com SHA-256 e confere o índice novamente no aplicativo empacotado. Para testar via npm start, extraia os 22 JARs e o índice de peaceful-todas ao lado de main.js. No launcher empacotado esses arquivos entram automaticamente. Para instalar só o mod, copie apenas o JAR da versão que você usa.

Validação local com node teste_inicio.js, test_versions.py e arquivos de teste para check_jars.py. As 22 adaptações passaram com 63 armas cada. A prévia atual é o HTML de demonstração. Ainda falta executar o workflow real, testar a conta Microsoft, a rede e a abertura no Windows. A Click GUI ficou intacta.

13d.46 — guarda-roupa e compatibilidade das armas.

- Correções de seleção, busca com acentos, remoção da última favorita, recorte da grade e áreas de clique. O clique considera a animação e a escala. A seleção vazia não equipa nada. Pesquisa por Rita, Rhitta ou Machado Rita. Mesmos cartões e dock inferior.
- Guarda.java valida cada linha, ignora combinações incompatíveis e grava primeiro em arquivo temporário. Wardrobe reaproveita os identificadores das miniaturas e limita o trabalho às linhas da área visível. ClickGui e Wardrobe usam divisão decimal para escala. Em 1.21.4+ o adaptador inclui também modelos de puxada de pacotes opcionais no diretório fallen/models/item/w.
- 63 armas e 80 modelos incluídos. Os modelos antigos externos continuam ausentes. Não recriar as 67 armas antigas.
- Passaram os testes isolados de 441 pares, favoritos, filtros e persistência em pasta temporária. Conferidos os arquivos dos 80 modelos, as 22 adaptações e a sintaxe de 1.172 arquivos. O primeiro teste detectou uma transformação de Identifier incompleta na 1.20.6 e anteriores, corrigida antes de repetir as 22.
- Ainda sem build do mod, testes de renderização no jogo, medição de FPS ou login real. Não há cópias locais dos mapeamentos Yarn. O diagnóstico manual de Yarn está em .github/workflows/versoes.yml.

## Histórico da interface
13d.45 — correções solicitadas, sem avançar as outras etapas.

- O jogador mostrou no Minecraft 1.21.1 cerca de 420 FPS no jogo, 15 no Click GUI e 21 no ESC. Manter a aparência. Ui usa máscaras de cantos transparentes geradas por gerar_mascaras.py e registradas em Curvas.java. Nunca excluir curvas.png nem seu mcmeta. ClickGui guarda listas e posições das opções, Wardrobe guarda filtros. Foram mantidos desfoque, transições, cores e dock.
- Viewmodel tem controles arrastáveis de posição em centésimos, escala 10–250%, rotação de -180° a 180° e altura da espada de 1–100% em primeira pessoa. Padrão 100%. Após escolher um controle, setas esquerda e direita refinam. Os valores antigos continuam nos primeiros índices das opções. Não confundir size do Viewmodel com m.scale do HUD.
- Nos HUDs de texto, Ícone começa desligado. Há opção por módulo. Poções também permite desligar seus ícones. Os itens de armadura e a skin do Target HUD são conteúdo do módulo, e os ícones de navegação do Click GUI continuam.
- Kill Effect usa o último alvo atacado em até 5 segundos, status de morte ou vida zerada. Echo desenha uma cópia visual da skin com seis partes, sem equipamentos, sem manipular entidade real. O abismo puxa para baixo e não tem o boneco preto. A prévia usa a skin local. Os dez estilos têm movimento próprio. Servidores que removem o alvo sem avisar a morte podem não ativar o efeito. A identificação do autor do abate é aproximada. Não adicionar áudio aos efeitos. O script gerar_fx.py agora escreve Fx-base.java.txt para não sobrescrever os ajustes manuais.
- Testes isolados e de adaptação passaram. Ainda não houve build desta versão, medição real de FPS ou validação do comportamento em servidor. Ver TESTES-13d45.md.

## Contexto anterior
13d.42 a 13d.44 escritas nas 22 versões. Amigos abre no ícone central do menu inicial. A tela usa Friends.java, Online.java e Servers.joinFriend. Lista, atualização, pedidos por nick, aceitar, recusar, remover com confirmação e entrar em servidor compartilhado. Mostrar meu servidor começa desligado em cada sessão. O Worker continua local. Falta configurar o D1, publicar e testar com duas contas reais.

O catálogo passou de 33 para 63 armas. O Machado Rhitta estava em armas/novas.zip, na pasta manel3 ignorada pelo importador antigo. Buscar Rita ou Rhitta, categoria Machados. Foram importadas 30 armas com importar_manel3.py, incluindo 3 machados e um arco com estágios. Adaptados ângulos, coordenadas e seis texturas verticais. A geometria pode diferir um pouco do modelo original. Não importar os efeitos ou partes de entidade como armas. O pacote antigo de 67 continua separado. Não inventar os modelos ausentes. Se receber o ZIP antigo, mesclar e verificar duplicatas e modelos faltantes.

Conferidos 80 modelos, 504 prévias não vazias, 22 adaptações com o mesmo catálogo e os testes locais do Worker. Sem build do Gradle, sem abrir o jogo nem o launcher. A compilação antiga de 1.21.1 não valida esta versão. Não há mapeamentos Yarn locais. O diagnóstico manual de Yarn está em .github/workflows/versoes.yml. O fluxo principal é Peaceful - 22 mods e launcher em launcher.yml.

Mantenha Ui.round e Ui.outline, os cantos suaves em todos os fundos e o dock inferior. Use a escala GUI 2 nas prévias. Verifique também as escalas 3 e 4 no jogo.

Cada etapa: fazer, rodar `adaptar.py` nas 22, atualizar este prompt, zipar e entregar ANTES de qualquer extra. O online ainda precisa ser publicado por mim.


Etapas 1 a 8, 11 e 12 estão ESCRITAS. Só a 1.21.1 foi compilada até agora; eu cuido disso pelo GitHub (o conteúdo de `source/` é a raiz do repositório).

Este pacote é leve e não traz os modelos das 67 armas antigas (`source/mod/src/main/resources/assets/fallen`): não os recrie nem mude o guarda-roupa por isso. Eu junto o `armas-peaceful.zip` antes de compilar, somando os arquivos sem apagar as `nova_*`. `menus_exemplos/` é a referência dos menus já feitos.

Todo módulo tem ajuste próprio ("Ativar em"): módulo novo ganha ajustes e usa `active()` no lugar de `.on`, inclusive nas strings do `adaptar.py`. Antes de entregar mudanças no mod: rode `adaptar.py` nas 22, `conferir.py` e, se mexer em armas, `conferir_armas.py`.

### Falta testar no jogo (nas 22)
- 63 armas `nova_*` (mexa nas originais por `arsenal.py`, nunca à mão): mão, inventário, chão, puxada do arco e besta carregada.
- Guarda-roupa: recorte da grade, ícones de ferramenta, favoritas, filtro e salvamento.
- Ajustes de cada módulo; Damage Tilt e Sem brilho na 1.19.2/1.19.3.
- Kill Effects, Target Ring, Hit Sound (detecção de crítico, abate, `hit.ogg` próprio).
- 1.21.4+: armas por `item_model`. 1.21.5: saturação, ferramentas e cor de dano. 1.21.6–1.21.8: recorte do Click GUI em escala 3 e 4, ícones de efeito, prévia do Kill Effect. 1.20–1.20.4: desfoque.
- 1.21.9–1.21.11: entrada do Click GUI, skin, mão, efeitos no mundo (na 1.21.9 por `mod/novo9x/`).

### Não conferido
- Nomes: rode `python3 conferir.py yarn` com cada ramo de github.com/FabricMC/yarn em `yarn/<versão>/`. Último resultado em `relatorio-yarn.txt` ("ver se é herdado" é esperado). Ele não vê mudança de parâmetros.
- `sessionService()` na 1.21.9–11; `CrossbowItem.isCharged`; `RenderPass.setUniform`; formato do post_effect; Fabric API, loom 1.8.13/1.10.5/1.11/1.14 e loaders.

Sobras da etapa 6 (só se eu pedir): waypoints com nome, ocultar um a um e lista; cabeça do alvo no Target HUD; tooltip e descrição em 3 idiomas.

Pendências do launcher (13d): testar no Electron, login, download e abertura do jogo (o azureClientId precisa ser liberado pela Mojang, senão dá erro 403); publicar o online.

## Etapas que faltam
- 13d: testar o launcher no Windows e publicar o online (`online/`, falta publicar).
- Testar Amigos com o online publicado.

---
# Detalhes do que falta

## Identificadores do projeto (públicos, ficam no `launcher/config.json`)
```json
{
  "discordClientId": "1577072032557043753",
  "azureClientId": "a26057b8-4e33-4da5-be84-836cb56a0079",
  "javaPath": "java",
  "onlineUrl": "https://fallen-online.sonhandoalto.workers.dev"
}
```
Convite do Discord: `https://discord.gg/gKCuTuwNNN`. Nunca coloque client secret ou token no app.

## Click GUI translúcido (é isso que "clean" quer dizer aqui)
- Painéis **transparentes como vidro fosco**: o jogo aparece por trás, com desfoque leve e borda fina.
- Opacidade e desfoque ajustáveis, com texto sempre legível em cenários claros e escuros.
- Sem blocos de cor sólida pesados. A cor aparece em bordas, ícones, textos ativos e brilhos suaves.

## Mod: Click GUI (abre no Shift direito)
Dock embaixo da janela com: Todos, HUD, PvP, Mundo, Utilidades, Guarda-roupa, Kill Effects, Amigos, Perfis e Tema. Busca ao digitar, favoritos, cada módulo em um card que expande com seus ajustes, e tooltip explicando o que faz.

Os módulos e o que cada um faz estão no **Anexo** no fim deste prompt. Implemente todos. O editor de HUD permite arrastar, redimensionar, desfazer e mover placar, bossbar e efeitos.

**Guarda-roupa:** só armas (67 modelos prontos).

## Menus customizados dentro do jogo
`menus_exemplos/` mostra só quais telas existem hoje. **Não copie o layout nem a arte:** desenhe menus novos.

**Telas:** inicial, Um jogador, criar mundo, Multijogador, adicionar e conexão direta, Opções e **todas as subtelas** (vídeo, controles, sons, idioma, pacotes de recursos, chat, skin, acessibilidade), pausa, carregando, conectando e desconectado.

- Um único sistema visual: os mesmos botões, sliders, listas, barras de rolagem, fontes e ícones em todas.
- Fundo do app (ou o escolhido pelo usuário) em **todas** as telas. Hoje Multijogador e Acessibilidade ficam com fundo preto liso.
- A cor de destaque escolhida vale em tudo.
- Tela inicial: logo, nick, boneco 3D com cosméticos e botões Um jogador, Multijogador, Módulos, Opções, Discord e Sair.
- Multijogador: cards de servidor com ícone, MOTD, jogadores e ping, busca e favoritos.
- Sliders legíveis: o marcador não pode cobrir o texto, como acontece hoje.
- Transições suaves, navegação por teclado e Esc, e layout correto em qualquer resolução e escala de GUI.
- Há opção para voltar aos menus originais.

## Versões (obrigatório: todas)
**Tudo igual em todas as versões:** mesmos menus, módulos, armas, efeitos e sons, da 1.19.2 à 1.21.11. Muda só o código de adaptação, nunca o visual ou a função. Compare capturas das mesmas telas entre os grupos de versões.

1.19.2, 1.19.3, 1.19.4, 1.20, 1.20.1, 1.20.2, 1.20.3, 1.20.4, 1.20.5, 1.20.6, 1.21, 1.21.1, 1.21.2, 1.21.3, 1.21.4, 1.21.5, 1.21.6, 1.21.7, 1.21.8, 1.21.9, 1.21.10 e 1.21.11.
- Todas aparecem no launcher, com Click GUI, HUD, Kill Effect, cosméticos e armas funcionando. Java 17 até a 1.20.4 e Java 21 da 1.20.5 em diante.
- Use `mod/build.gradle` e `mod/adaptar.py` como exemplo de adaptadores.
- Compilar não basta: abra o jogo em cada grupo de adaptadores e diga quais versões foram testadas de verdade.

## Online (Cloudflare Worker + D1)
Rotas `/auth`, `/ping` e `/sala`. A conta é provada pela Mojang (`session/minecraft/join`), e o token nunca vai para o servidor próprio. Serve para o contador de online, identificar usuários Peaceful, capas. Incluir ocultar fotos dos outros e denunciar.

## Melhorias a fazer
1. Verificar Amigos com duas contas, incluindo recusa, remoção, privacidade e servidor indisponível.

## Desempenho (meta geral)
- Com HUD, alvo na hitbox e efeitos ligados, o FPS médio cai no máximo 10% em relação ao Fabric com os mesmos mods de otimização, sem o Peaceful.
- Módulo desligado não custa nada. Sem leituras de disco ou rede no desenho de cada quadro.
- Meça em um PC fraco (vídeo integrado, 8 GB) e em um forte, e informe FPS médio e 1% low.

## Última correção
Correção dos erros do GitHub Actions (só `mod/adaptar.py`): as 14 versões que falharam foram ajustadas; NÃO recompilado. 1.20.5–1.21.4 sem mudança. Na 1.19.2/1.19.3 o mixin de botões/sliders passou para ClickableWidget (`SliderAccessor`): testar os menus no jogo. Próximo: rodar o workflow e corrigir o que aparecer.
