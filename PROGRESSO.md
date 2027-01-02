## 13d.110 • Wallpaper e mods locais

Use apenas source/. Fotos usam encaixe integral por padrão. Preserve a opção de corte e os botões de importação de JAR em Editar e Mods. A fonte Java não mudou. Confira 00-LEIA-PRIMEIRO.txt.

## 13d.109 • Novidades integradas

A fonte inclui NOVIDADES.md no instalador e a tela de seis notas em Ajustes. A tela usa o título da versão como identificador local.

## 13d.109

Fonte integrada. Use esta pasta inteira com .github/ para compilar. Quatro abas, JAR local, menu simplificado e tratamento de saída do jogo. A base do mod permanece 13d.105.

## 13d.105 — Código de dez letras no launcher

Leia source/GUIA-13d105.md antes de continuar. Instâncias → Mods → Compartilhar perfil lê os arquivos enquanto o jogo está aberto. Instâncias → Importar código confirma uma nova instância. A base 13d.104 não incluía o código PF1 da captura. Não há conversor PF1. O novo compartilhamento usa share.js, main.js, preload.js, src/index.html, src/i18n.js e online/codes.js no Worker com D1 e R2 privado. Não houve mudança no mod. Mantidas as 22 versões.

Testado localmente com autenticação e R2 simulados. Ainda é preciso publicar o online na conta Cloudflare do usuário, conferir /profiles/check, gerar o launcher pelo GitHub Actions e testar em duas máquinas. Não publique nada sem autorização. O usuário pode escolher o fluxo do GitHub ou o BAT descrito no guia. Preserve login, abertura, visual, perfis, importação .mrpack e opção gráfica da 13d.104.

## 13d.104 — Importação, falha AMD, Combat Statistics e Auto Sprint

Leia source/GUIA-13d104.md. Base 13d.103 mais a importação dos quatro arquivos enviados em Peaceful_mrpack.zip. O ZIP recebido contém código do launcher, sem o modpack original. Foram integradas as partes da importação sobre a base atual, mantendo a abertura, o Studio e o atualizador da base. Outros recursos externos mencionados no patch, como shareUI.js, não vieram no anexo.

### Se o jogo fechar em atio6axx.dll

1. Após atualizar o launcher, clique em Jogar na mesma instância. Se o registro ainda contiver a falha, escolha Testar em janela. Se não aparecer, abra Instâncias → Mods, desative Ixeris e selecione modo janela nos ajustes. Não é preciso apagar a instância.
2. O teste abre em janela, desativa os JARs com nome Ixeris e desliga shaders quando encontra enableShaders=true em config/iris.properties. Evita instalar mods adicionais de desempenho nessa tentativa. As novas importações também pulam esses extras. Mods já instalados são preservados. A instalação do Peaceful e a conferência da Fabric API continuam.
3. As alterações da instância permanecem até reverter. Reative uma coisa por vez em Mods, nas opções de shaders e na tela cheia do jogo. A primeira cópia de cada configuração modificada fica ao lado do arquivo com sufixo .antes-peaceful. O teste não altera o driver. Se o erro persistir, confira a atualização do driver AMD e reinicie o Windows.
4. O registro aponta uma falha nativa no driver. A última linha do Ixeris não confirma a origem. Para investigar, peça o .mrpack real ou a lista de mods e os trechos Problematic frame e Native frames do hs_err_pid do mesmo erro, sem tokens, dados pessoais ou linha de comando. O relatório antigo fica em game/hs_err_pid1452.log. Novos relatórios são direcionados à pasta da instância.

### No mod

- PvP → Combat Statistics. Ative para mostrar kills de jogadores, mortes e K/D por conexão. Respawn mantém o total. Há opção de zerar. A base disponível tinha apenas Abates, que foi mantido e recebeu a nova contagem. Se houver outra edição com um contador diferente, comparar a fonte antes de mesclar.
- A contagem usa mensagens reconhecidas e deduplica os eventos. Estimar sem mensagem considera mortes observadas de jogadores atingidos recentemente. Pode contar assistência em servidores que omitem o autor. Desligue para exigir confirmação por mensagem. Formatos personalizados podem não ser reconhecidos.
- Jogo → Auto Sprint → Indicador. Auto Sprint Toggled aparece durante a corrida. Em Editar texto da corrida, use até 32 caracteres e Enter para salvar no Profile. Esc cancela e o texto vazio restaura o padrão.

### Verificação

Passaram as verificações de fontes para 22 versões, testes isolados de contagem, sprint e Profile e teste offline do importador com pacote sintético, reconhecimento da falha, backup, reversão de conflito e reativação. O teste de Discord usou socket simulado por restrição do ambiente. Sem compilação do jogo, Windows real, driver AMD ou servidor real. A próxima etapa é confirmar o resultado na instância do usuário. Não prometer resolução do problema no driver.

## 13d.103 — Espadas de servidores

Leia source/GUIA-13d103.md. A versão local permanece em uso. BladeRules traduz definições simples e range_dispatch de custom_model_data numérico, índice zero. BladeResources e BladePackMixin aplicam essa adaptação em memória nos 14 alvos até 1.21.3. Nos outros oito o jogo usa o formato moderno nativo. O indicador Visual → Espadas do servidor é independente e usa os dados do jogador na mira em todas as versões. O exemplo da 1.19.2 fica na raiz do ZIP completo. Não ative o pacote de exemplo por padrão.

As 22 fontes foram geradas e conferidas. Rodaram em JShell os testes isolados de regras, carregamento simulado da 1.19.2 e 1.21.3 e do guarda-roupa. Sem build local nem teste no jogo. A próxima verificação é o GitHub Actions e a renderização em servidor real. Se eu enviar um pacote, confira a definição, o modelo, o atlas e os identificadores efetivamente recebidos na versão local antes de ampliar o conversor. Não presuma que uma skin ausente pode ser reconstituída. Aguarde meu retorno.

## 13d.102 — Acabamento dos 80 cosméticos

As oito categorias mantêm os dez estilos e a ordem anterior dos Profiles. O gerador catalogo101.py cria facetas com sombreamento, emblemas de capa com oito quadros e dados idênticos em src/atelier.js e assets/peaceful/atelier.json. O formato mudou. Mantenha Atelier.java, o adaptador e o Skin Studio sincronizados. Execute o gerador na raiz da source com Pillow caso altere as geometrias. O catálogo do jogo é carregado em segundo plano quando necessário.

No launcher, vá a Ajustes → Recursos → Skin Studio. Arraste para girar e use a roda para ampliar. Selecione uma peça, clique em Fixar na prévia e escolha outra categoria para combinar. Limpar conjunto remove as peças fixadas e restaura o zoom, mantendo a peça atual. A prévia animada usa profundidade por pixel, uma skin de exemplo editável e os mesmos quadros das capas do jogo. A opção de fixar vale só para a prévia.

No jogo, use Click GUI → Visual → Cosméticos para asas, auréolas, máscaras, coroas, roupas, auras e pegadas. As dez capas animadas ficam em Visual → Cape Studio. Use terceira pessoa para conferir. As peças são locais. O desenho é estilizado e a roupa usa o tronco como referência, sem simular tecido. Combinações com armadura, elytra e poses extremas podem gerar sobreposição.

Foram conferidos 80 modelos distintos no renderizador isolado, a estrutura das facetas, os oito quadros de cada capa e a geração das 22 versões. Passaram os testes locais de modelos, inicialização, atualização, diagnóstico e teste98. Não houve compilação, conferência contra os ramos Yarn ou teste no Minecraft e Electron no Windows. A prévia em GUI 2 é uma simulação. Falta validar o build no Actions, o custo em FPS com conjuntos completos e o posicionamento real ao agachar, atacar, correr e girar a cabeça. Aguarde meu retorno e priorize os problemas que eu relatar.

## 13d.101 — Visuais e recursos do launcher

Leia source/GUIA-13d101.md. O código já inclui Animated Background, Swing Studio, Critical Effects, nove tons no Hit Color existente, 70 acessórios e dez capas animadas. O launcher mantém layout e abertura e adiciona em Ajustes → Recursos os wallpapers locais, Skin Studio, Cape Studio, biblioteca de pacotes, galeria, comparação de FPS, modo compacto, reparo opcional e opções do Discord. Preserve os Profiles. Para alterar a geometria compartilhada, edite catalogo101.py e regenere os recursos a partir de source/ com Pillow.

As fontes passaram nas verificações de geração das 22 versões. Passaram os testes Node de inicialização, atualizações, diagnóstico, teste98 e teste101. Em teste_launcher o canal do Discord foi simulado em memória por restrição do ambiente. A prévia é uma simulação em canvas. Sem compilação, validação de mapeamentos Yarn, publicação, testes em Windows ou medição real de FPS.

Próximo passo após meu retorno é corrigir primeiro os erros do Actions ou problemas observados no jogo e no launcher. Confira as 22 versões, principalmente os mixins de mão e capa, a geometria em terceira pessoa, os efeitos e o salvamento das capas. Preserve os recursos que já existiam. Não crie outra etapa sem meu pedido.

## 13d.100 — Atualizações no launcher

O 0.3.3 instalado retornou HTTP 403 ao consultar a API do GitHub. Não há evidência suficiente para determinar o motivo do bloqueio. A consulta agora compartilha pedidos simultâneos e guarda o resultado por 30 segundos. Em 403 ou 429, respeita uma pausa na API e tenta a página pública releases/latest do próprio repositório. Se encontrar versão nova e mapa incremental válido, usa tamanho e SHA-256 para verificar o instalador. Sem esses dados, oferece a página oficial da versão para download manual. Se nenhuma consulta funcionar, avisa o usuário.

O arquivo atualizacao.js pode substituir o de mesmo nome da instalação 0.3.3 com o launcher fechado e cópia do original. A instalação local não foi alterada. A source completa inclui ainda ajustes de mensagem e teste no Actions. Foram mantidos os 22 mods da 13d.99 sem mudanças.

Passaram os testes simulados teste_atualizacao.js, teste_inicio.js, teste98.js e teste_diagnostico.js. A rede local negou a consulta real com EACCES. Testar no Windows em Ajustes → Sobre, verificar versão igual e nova, download e instalação. Não houve compilação ou publicação.

## 13d.99 — Pop Tweaks

Até 1.21.5, a escala agora atua na matriz própria da animação, preservando a curva e o sinal de cada eixo. O deslocamento acompanha o tamanho. A partir de 1.21.6 o adaptador usa a matriz de perspectiva do InGameOverlayRenderer. O ajuste de partículas permanece independente. Nenhuma migração do Profile é necessária.

Teste no jogo com PvP → Pop Tweaks ligado e posição Centro. Compare 100%, 10%, 0% e o módulo desligado ao consumir um totem. Com 10%, espere um décimo da largura e da altura no mesmo instante da animação. Com 0%, o modelo deve sumir sem cortar o som. Confira as quatro posições laterais, partículas e a troca de Profile. Confira também a mão e a hotbar. A simulação é ilustrativa.

Verificados o caminho de render em 1.19.2 e 1.21.1 pelo bytecode local, o cálculo isolado dos 101 valores e o estado desligado, a geração de 22 versões com 63 armas e a sintaxe de 1.751 arquivos Java. Falta compilar no Actions e jogar para confirmar os mixins em execução. Não foi alterada a instalação local.

# Peaceful 13d.98

Leia GUIA-13d98.md para os novos recursos, instruções e testes.

## Onde paramos

13d.98 sobre 13d.97. Leia primeiro source/GUIA-13d98.md para os recursos, testes e limitações atuais. Preserve o Profile existente, o tema da hotbar, as teclas Rainbow, as fontes, a abertura e as 63 armas. Não crie outro sistema de presets.

O código inclui os 11 novos módulos e as funções do launcher descritas no guia. As 22 adaptações passaram pelo teste estrutural e a sintaxe Java foi analisada. Ainda não houve compilação desta etapa. Primeiro trate qualquer erro do Actions informado pelo usuário. Depois confira no jogo se os mixins de capa, os shaders e os eventos de render funcionam, especialmente em 1.19.2 e 1.21.11. Compare FPS no mesmo cenário com e sem menus. Verifique o registro do coletor de lixo em caso de travadas. Teste a mídia do Windows, o ping local bloqueado por EACCES neste ambiente, o instalador incremental e a restauração de uma cópia em instância de teste. Revise as mensagens de diagnóstico ainda em português. Não publique nada sem pedido.

O serviço online já foi publicado em https://peaceful-online.sonhandoalto.workers.dev e a rota /saude precisa de conferência.

## Histórico anterior

# Etapa 13d.47b
13d.47b — visual original do launcher e prévia com abertura.

O HTML e o CSS antes do script, as imagens e a animação de entrada foram conferidos com a 13d.40. Foi restaurado o rótulo Java. A abertura original dura 4,2 segundos antes da transição. A opção Animação de entrada continua ligada por padrão e respeita a preferência salva. Não redesenhe o launcher e não reproduza a interface em um vídeo ilustrativo. Use python previa_launcher.py previa.html para mostrar a própria página com dados de demonstração, sem executar Electron ou acessar conta real. A prévia é apenas visual. A captura anterior com uma cópia externa de Electron falhou por permissão de leitura no Windows. Não reutilize essa cópia. O launcher compilado ainda precisa ser testado.

13d.47 — abertura do jogo pelo launcher.

O launcher seleciona a instância criada e usa o mesmo fluxo em Jogar e na entrada por servidor. Bloqueia cliques simultâneos desde o início, permite cancelar a preparação e informa falhas de instância, JAR, Fabric API ou encerramento inesperado. Reutiliza a sessão válida e o perfil Fabric compatível. Para um perfil ausente ou inválido, procura um Loader estável. Preserva o JAR local quando o conteúdo já coincide.

O workflow valida os 22 mods, gera peaceful-jars.json com SHA-256 e confere o índice novamente no aplicativo empacotado. Para testar via npm start, extraia os 22 JARs e o índice de peaceful-todas ao lado de main.js. No launcher empacotado esses arquivos entram automaticamente. Para instalar só o mod, copie apenas o JAR da versão que você usa.

Validação local com node teste_inicio.js, test_versions.py e arquivos de teste para check_jars.py. As 22 adaptações passaram com 63 armas cada. A prévia atual é o HTML de demonstração. Ainda falta executar o workflow real, testar a conta Microsoft, a rede e a abertura no Windows. A Click GUI ficou intacta.

# Etapa 13d.46
13d.46 — guarda-roupa e compatibilidade das armas.

- Correções de seleção, busca com acentos, remoção da última favorita, recorte da grade e áreas de clique. O clique considera a animação e a escala. A seleção vazia não equipa nada. Pesquisa por Rita, Rhitta ou Machado Rita. Mesmos cartões e dock inferior.
- Guarda.java valida cada linha, ignora combinações incompatíveis e grava primeiro em arquivo temporário. Wardrobe reaproveita os identificadores das miniaturas e limita o trabalho às linhas da área visível. ClickGui e Wardrobe usam divisão decimal para escala. Em 1.21.4+ o adaptador inclui também modelos de puxada de pacotes opcionais no diretório fallen/models/item/w.
- 63 armas e 80 modelos incluídos. Os modelos antigos externos continuam ausentes. Não recriar as 67 armas antigas.
- Passaram os testes isolados de 441 pares, favoritos, filtros e persistência em pasta temporária. Conferidos os arquivos dos 80 modelos, as 22 adaptações e a sintaxe de 1.172 arquivos. O primeiro teste detectou uma transformação de Identifier incompleta na 1.20.6 e anteriores, corrigida antes de repetir as 22.
- Ainda sem build do mod, testes de renderização no jogo, medição de FPS ou login real. Não há cópias locais dos mapeamentos Yarn. O diagnóstico manual de Yarn está em .github/workflows/versoes.yml.

# Etapa 13d.45
13d.45 — correções solicitadas, sem avançar as outras etapas.

- O jogador mostrou no Minecraft 1.21.1 cerca de 420 FPS no jogo, 15 no Click GUI e 21 no ESC. Manter a aparência. Ui usa máscaras de cantos transparentes geradas por gerar_mascaras.py e registradas em Curvas.java. Nunca excluir curvas.png nem seu mcmeta. ClickGui guarda listas e posições das opções, Wardrobe guarda filtros. Foram mantidos desfoque, transições, cores e dock.
- Viewmodel tem controles arrastáveis de posição em centésimos, escala 10–250%, rotação de -180° a 180° e altura da espada de 1–100% em primeira pessoa. Padrão 100%. Após escolher um controle, setas esquerda e direita refinam. Os valores antigos continuam nos primeiros índices das opções. Não confundir size do Viewmodel com m.scale do HUD.
- Nos HUDs de texto, Ícone começa desligado. Há opção por módulo. Poções também permite desligar seus ícones. Os itens de armadura e a skin do Target HUD são conteúdo do módulo, e os ícones de navegação do Click GUI continuam.
- Kill Effect usa o último alvo atacado em até 5 segundos, status de morte ou vida zerada. Echo desenha uma cópia visual da skin com seis partes, sem equipamentos, sem manipular entidade real. O abismo puxa para baixo e não tem o boneco preto. A prévia usa a skin local. Os dez estilos têm movimento próprio. Servidores que removem o alvo sem avisar a morte podem não ativar o efeito. A identificação do autor do abate é aproximada. Não adicionar áudio aos efeitos. O script gerar_fx.py agora escreve Fx-base.java.txt para não sobrescrever os ajustes manuais.
- Testes isolados e de adaptação passaram. Ainda não houve build desta versão, medição real de FPS ou validação do comportamento em servidor. Ver TESTES-13d45.md.

# 13d.42 a 13d.44
13d.42 a 13d.44 escritas nas 22 versões. Amigos abre no ícone central do menu inicial. A tela usa Friends.java, Online.java e Servers.joinFriend. Lista, atualização, pedidos por nick, aceitar, recusar, remover com confirmação e entrar em servidor compartilhado. Mostrar meu servidor começa desligado em cada sessão. O Worker continua local. Falta configurar o D1, publicar e testar com duas contas reais.

O catálogo passou de 33 para 63 armas. O Machado Rhitta estava em armas/novas.zip, na pasta manel3 ignorada pelo importador antigo. Buscar Rita ou Rhitta, categoria Machados. Foram importadas 30 armas com importar_manel3.py, incluindo 3 machados e um arco com estágios. Adaptados ângulos, coordenadas e seis texturas verticais. A geometria pode diferir um pouco do modelo original. Não importar os efeitos ou partes de entidade como armas. O pacote antigo de 67 continua separado. Não inventar os modelos ausentes. Se receber o ZIP antigo, mesclar e verificar duplicatas e modelos faltantes.

Conferidos 80 modelos, 504 prévias não vazias, 22 adaptações com o mesmo catálogo e os testes locais do Worker. Sem build do Gradle, sem abrir o jogo nem o launcher. A compilação antiga de 1.21.1 não valida esta versão. Não há mapeamentos Yarn locais. O diagnóstico manual de Yarn está em .github/workflows/versoes.yml. O fluxo principal é Peaceful - 22 mods e launcher em launcher.yml.

# Etapa 13d.41
13d.41 escrita. O fluxo automático antigo só compilava 1.21.1. Agora o push e o comando manual de launcher.yml usam versions.json com as 22 versões. O launcher exige o JAR correto. check_jars.py confere metadados e classes antes e depois de empacotar. Friends.java usa a autenticação de Online.java e implementa lista, pedidos, aceitar e remover em segundo plano. Sem tela nesta etapa. O endereço do servidor continua privado por padrão.

Verificado localmente com test_versions.py (22 adaptações, metadados e lista de módulos), node --check main.js, node teste.mjs em online/ e JARs simulados (22 aceitos, ausente e trocado rejeitados). O teste de ping local deu EACCES. Sem mapeamentos Yarn locais, use o diagnóstico manual no Actions. Sem compilação, publicação do Worker, login real ou teste no Minecraft. A simulação em GUI 2 mostra a grade existente.

## Histórico anterior
# Progresso
Rodar: `npm install && npm start`. Refazer o vídeo: `python3 build.py` (ajuste o caminho de saída no script).
- [x] 1. Tema paz, intro animada, início, em preto e branco (espadas só no Click GUI, etapa 4)
- [~] 2. Login, instâncias e Jogar (ESCRITA; só sintaxe e telas simuladas conferidas, falta testar no Windows)
- [~] 3. Modrinth, Fabric, servidores, botão Discord (ESCRITA, não testada). Falta: ajustes, ping/ícone, Rich Presence, rolagem infinita, aviso de atualização, lista/remoção de mods
- [~] 4. Mod 1.21.1 + Click GUI com 5 módulos (ESCRITA, nunca compilada). Compila em .github/workflows/mod.yml; o .jar vai como peaceful.jar na pasta do launcher
- [~] 5. HUD e editor (ESCRITA)
- [~] 6. Módulos PvP e jogo (ESCRITA, não compilada; vídeo: `python3 video_etapa6.py`)
- [~] 7. Módulos visuais e FPS: ESCRITA, não compilada (32 módulos; perfis Leve/Turbo/Batata removidos a pedido). Vídeo: `python3 video_etapa7.py saida`
- [~] 8. Guarda-roupa de armas (ESCRITA, não compilada): `Guarda.java`, `Wardrobe.java`, mixins ItemRenderer e ModelElement. Vídeo: `python3 video_etapa8.py saida`
- [-] 9. CANCELADA
- [-] 10. CANCELADA
- [~] 11. COMPLETA NO CÓDIGO, não compilada; aguardando aprovação. Vídeo: `python3 video_etapa11b.py saida`
- [~] 12. ESCRITA, não compilada; aguardando aprovação. Vídeo: `python3 video_etapa12b.py saida`
- [~] 13. Worker (`online/`, testado com D1 e Mojang imitadas), `Online.java`, `versoes.yml`. Faltam os adaptadores de versão. · Todas as versões (1.19.2–1.21.11) e online

## Etapa 4, visual v2
- Click GUI redesenhado (ClickGui.java, ícones e fonte Montserrat em assets/peaceful). Referência: ../clickgui_exemplos, em preto e branco.
- NUNCA COMPILADO. Vídeo = simulação em navegador: `python3 video_clickgui.py` (gera em ./saida).
- Pendente: botão Discord no rodapé do Click GUI.

## Etapa 5 (ESCRITA, NUNCA COMPILADA)
- Categorias em dock embaixo; HUD com tamanho, fundo, rótulo, 24h, segundos, direção; editor (arrastar, ímã, roda, Ctrl+Z, restaurar); Discord.
- Falta: CPS e demais itens de HUD, cor do texto, opacidade, favoritos, tecla por módulo.
- Vídeo (simulação): `python3 video_etapa5.py`.

Próxima: compilar, aprovar a 6 e fazer a 7. Ver ../PROMPT.md

- Ajuste da etapa 6: Click GUI refeito (ajustes no lugar da grade, ícones novos, animações). Aguardando aprovação.

## Etapa 7 (ESCRITA, NUNCA COMPILADA)
- `Visual.java`: troca opções do jogo e guarda o valor anterior em `config/peaceful-antes.properties`.
- Mixins novos: InGameHud, BossBarHud, Overlay (Low Fire), HeldItem (Viewmodel/Low Shield), TextBg; esticada em GameRendererMixin. Nomes da API NÃO conferidos: corrigir o que o Gradle acusar.
- Limites: Low Fire sem opacidade; brilho de encantamento é global; Debug reduzido é o do jogo (sem escolher linhas); Mira própria esconde o indicador de ataque embaixo da mira; Damage Tilt oferece 0/25/50%.

## Etapa 7b
- `World.java`: cor de dano, saturação (shader próprio em assets/minecraft/shaders), HITBOX e contorno de bloco. Mira com bolinha redonda. Discord fora do Click GUI. Vídeo: `python3 video_etapa7b.py saida`

## Etapa 8
- 67 armas de espadas/picaretas/machados.zip em assets/fallen. ModelElementMixin libera ângulos livres (sem ele o 1.21.1 recusa 3786 rotações).
- Fora: novas.zip (formato diferente), favoritos, animar textura (conferir .mcmeta), prévia 3D real (usa 8 quadros prontos).
- Aviso: vários nomes/texturas parecem de packs pagos e de animes; conferir a licença antes de publicar.
- Conferido sem o jogo: liga/desliga e ícones dos 58 módulos; 18 módulos de opções restauram o valor (teste com classes falsas); nomes de API e alvos de mixin contra o Yarn 1.21.1.

## Target Ring colorido
Bolinhas e troca de cor, não compilado. Vídeo: `python3 video_ring.py saida`

Visual 2 do menu: `arte_menu.py` (logo e botões), `Ui.java`.

## Etapa 11 (restante, ESCRITA, NUNCA COMPILADA)
- Kill effects Gelo, Inferno e Glitch; SEM som no kill effect (pedido); prévia nos ajustes; tamanho, duração, só em jogadores, Testar (3 blocos à frente).
- Target Ring: espessura, opacidade, velocidade, brilho.
- Hit Sound: sons separados para acerto, crítico e abate; lâmina, bolha, synth, taiko; volume, tom, variação, ouvir, `config/peaceful/hit.ogg` (`OwnSound.java`).
- Ajustes: botões que não cabem quebram em linhas (Kill Effect, Target Ring, Hit Sound).
- Sons sintetizados em `gerar_sons.py` (originais). Efeitos: editar `fx.py` e rodar `gerar_fx.py`.
- Conferido sem o jogo: só o `Fx.java` compilou (com tipos falsos). Todo o resto não foi compilado.
- A testar no jogo: detecção de crítico, abate, `hit.ogg` próprio (OpenAL direto, o ponto mais arriscado), Testar, cliques nos botões em várias linhas.

## Etapa 12 (restante, ESCRITA, NUNCA COMPILADA)
- `MenuListMixin` (cartões, seleção, barra de rolagem), `MenuTextFieldMixin`, `MenuFx` (transição e indicador de carregamento), boneco 3D na inicial (`PlayerSkinWidget` do jogo, telas com largura >= 540).
- Mixins novos com require = 0: se um alvo não bater, o jogo abre e só aquele visual falta. Conferir cada um no jogo e olhar o log.
- Falta do pedido original: busca e favoritos no Multijogador; abas de "Criar mundo" continuam as originais.

## Etapa 13a (launcher; aguardando aprovação)
- `ping.js`, `mods.js`, busca de instância. Teste: `node teste_launcher.js`. Vídeo: `python3 video_etapa13a.py saida`
- Não testada no Electron/Windows. `mod/` não foi alterado.
- Próxima: 13b (adaptadores de versão). Ver ../PROMPT.md

## 13a.2 (ajustes do launcher, aguardando aprovação)
- Entrada leve, tamanhos menores, selo de versão, andamento da abertura (`launch.js` envia `ready` ao achar 'Sound engine started' no log; testar no Windows).

## 13a.3 (aguardando aprovação)
- Entrada rica de volta e mais leve; instâncias em tela cheia com foto e nome; correção da digitação. Não testado no Electron/Windows.

## 13b (ESCRITA, não compilada)
- `mod/adaptar.py` (1.20.5, 1.20.6, 1.21, 1.21.1), `.github/workflows/grupo-13b.yml`, launcher aceita `peaceful-<versão>.jar`. Cards de instância menores.

## 13b.2 (ESCRITA, não compilada)
- `adaptar.py` cobre 1.20.2–1.20.4. Sem desfoque no Click GUI nessas versões.

## 13b.3 (ESCRITA, não compilada)
- Adaptador 1.20/1.20.1. Sem boneco 3D e sem estilo de listas/campos nessas versões.

## 13b.4
- Workflow `todos-os-erros`: tenta as 22 versões e gera o artefato `erros.txt`. Ainda não rodado.

## 13b.5 (ESCRITA, não compilada; aguardando aprovação)
- `mod/conferir.py` confere nomes contra o Yarn das 22 versões; resultado em `relatorio-yarn.txt`.
- Corrigido em `adaptar.py`: 1.20.2 (renderButton), pacotes de ConnectScreen/LevelLoadingScreen (1.20–1.20.2), saturação (1.20–1.20.4), módulo Sem desfoque (idem), F3 e caixa preenchida (1.20/1.20.1).
- Desfoque próprio do Click GUI em 1.20–1.20.4 (`mod/antigo/`). Vídeo: `python3 video_etapa13b5.py saida`.

## 13c.1 (ESCRITA, não compilada; aguardando aprovação)
- 1.21.2 e 1.21.3 no `adaptar.py` + `mod/novo/` (desenho com cor, saturação no formato novo). `grupo-13b` compila 11 versões.

## 13c.2 (ESCRITA, não compilada; aguardando aprovação)
- 1.21.4 no `adaptar.py`: armas por `item_model` (`mod/novo4/`), boneco e fogo na tela ajustados. `grupo-13b` compila 12 versões.

## 13c.3 (ESCRITA, não compilada; aguardando aprovação)
- 1.21.5 no `adaptar.py`: `getTickProgress`, sem `beginWrite`/`enableBlend`, armas por tags de item, saturação no formato novo (`mod/novo5/`), loom 1.10.5 e Gradle 8.12 nos workflows.
- Correção para 1.21.2–1.21.5: cor de dano usa `setColorArgb` (`setColor` provavelmente deixou de ser público).
- Conferido: `adaptar.py` aplica nas 13 versões (1.20–1.21.5); nomes da 1.21.5 contra o Yarn e assinaturas comparadas com a 1.21.4. NÃO compilado nem aberto no jogo.
- Não conferido (fora do Yarn): `RenderPass.setUniform`, formato do post_effect, loom 1.10.5.
- Vídeo: `python3 video_etapa13c3.py saida`

## 13c.4 (ESCRITA, não compilada; aguardando aprovação)
- 1.21.6, 1.21.7 e 1.21.8 no `adaptar.py` + `mod/novo6/`: matrizes 2D, `RenderPipelines`, ícones de efeito, recorte sem multiplicar por k, prévia do Kill Effect por `QuadFill`, saturação com um post_effect por valor.
- Conferido: adaptador aplica nas 16 versões (1.20–1.21.8); nomes contra o Yarn. NÃO compilado nem aberto no jogo.
- Não conferido (fora do Yarn): transformação do recorte, `getEffectTexture` ser estático, formato do post_effect, loom 1.10.5.
- Faltam: 1.19.2–1.19.4 e 1.21.9–1.21.11.
- Vídeo: `python3 video_etapa13c4.py saida`

## 13c.5 (PARCIAL, não compilada)
- `mod/novo9.py`: entrada do Click GUI na 1.21.9–1.21.11. Essas versões AINDA NÃO compilam. 1.19.x não começou.
- Conferido: adaptador roda na 1.21.8 e, com --tentar, na 1.21.9–11. Visual igual ao da 13c4.

## 13c.6 (PARCIAL, não compilada)
- `novo9.py`: mouse, entidades, online, menus e efeitos no mundo (1.21.10/11). Faltam skin, mão, mixins, mundo na 1.21.9 e todo o 1.19.x.
- Conferido só que o adaptador roda (1.21.8–1.21.11). Visual sem mudança.

## 13c.7 (não compilada)
- 1.21.9–11: skin, mão, item, botões. 1.21.9 ainda sem efeitos no mundo (não compila). 1.19.x não começou.

## 13c.8 (parcial, não compilada)
- 1.19.2: camada de desenho e telas. Ainda não compila.

## 13c.9 (ESCRITA, não compilada)
- 1.19.2, 1.19.3 e 1.19.4: `mod/novo19.py` + `novo19/` (DrawContext, Imediato). Adaptador roda nas três; nomes conferidos no Yarn (`conferir.py` precisa também do ramo 1.21.1 como base).
- Sem "Sem inclinação" e "Sem brilho" na 1.19.2/1.19.3 (opções não existem no jogo).
- Não conferido: assinaturas completas, Fabric API antiga, desenho direto dos efeitos, itens no HUD.
- Falta: 1.21.9 (efeitos no mundo). Visual sem mudança, sem vídeo novo.

## 13c.10 (ESCRITA, não compilada)
- 1.21.9: efeitos no mundo por `mod/novo9x/` (contexto próprio + mixin em WorldRenderer.render e drawBlockOutline). As 22 versões têm código.
- Testar no jogo: posição dos efeitos, profundidade, gráficos "Fabulous", contorno de bloco.

## 13c.11 (revisão antes de compilar, NADA compilado)
- Adaptador roda nas 22 versões sem --tentar. Corrigidos: workflows (YAML inválido e Gradle das 1.21.9–11), Loom/loader da 1.21.9+, nomes da 1.21.11.
- Usar o workflow `todos-os-erros` e corrigir o que aparecer. Loom 1.11/1.14 e loader 0.17.2/0.18.1 não conferidos em build.

## 13d.1 (launcher; aguardando aprovação)
- `manut.js`: Reparar instância (apaga versões, natives e bibliotecas; mundos e mods ficam) e registro (launcher.log + latest.log, token escondido). Botões na janela Editar.
- Testado: `node teste_launcher.js`. NÃO testado no Electron/Windows. Vídeo: `python3 video_etapa13d1.py saida` (dados simulados).

## 13d.2 (launcher; aguardando aprovação)
- `perfil.js`: nome e skin guardados em perfil.json; saudação com o rosto na entrada (entrada passou de 3,6 para 4,2 s). Aparece a partir da segunda abertura com conta.
- Testado: `node teste_launcher.js` (Mojang simulada). NÃO testado no Electron/Windows. Vídeo: `python3 video_etapa13d2.py saida`.
- 13d.3: logo e anel menores na entrada, sem encostar no PEACEFUL (conferido em 960x540 e 1280x760 no navegador).
- 13d.4: saída da entrada sem zoom (fundido de 0,35 s). Conferido por quadros no navegador.
- 13d.5: saída da entrada em camadas com abertura em círculo de luz (aguarda aprovação).

## 13e (ESCRITA, não compilada)
- 1.19.2/1.19.3: "Damage Tilt" e "Sem brilho" agora têm mixin (`mod/novo19/Sem*Mixin.java`, com require=0). Testar no jogo se têm efeito.
- `conferir.py` ignora métodos do Java puro (menos alarme falso).
- Conferido: adaptador roda nas 22; em todas, mesma lista de 63 módulos e mesmo dock, todos com ícone, sintaxe Java válida, mixins com arquivo. `conferir.py` nas 22. NADA compilado.
- Vídeo: `python3 video_etapa13e.py saida`

## 13f (ESCRITA, não compilada)
- Todos os 63 módulos têm "Ativar em" (sempre, um jogador, multijogador) via `Module.active()`. O código usa `active()`, não `.on` (menos interface e salvamento).
- "Mostrar no Tab" em placar, bossbar e efeitos; "Aviso da borda" na vinheta.
- Online, Menus, Target Ring, Kill Effect e Hit Sound não mostram mais a seção Aparência, que não fazia nada.
- Conferido: lógica do active() nos 63, adaptador e sintaxe nas 22, `conferir.py`. NADA compilado. Vídeo: `python3 video_etapa13f.py saida`

## 13d.6 (launcher; aguardando aprovação)
- Janela Editar: Duplicar, Fazer backup (ficam 3) e Restaurar backup (`manut.js`). Excluir a instância apaga os backups dela. Uma cópia por vez, nunca com o jogo aberto.
- Testado: `node teste_launcher.js` (arquivos em pasta temporária) e a tela no navegador com dados simulados. NÃO testado no Electron/Windows.
- Falta: importar mods e configurações. Vídeo: `python3 video_etapa13d6.py saida`.

## 13d.7 (launcher; aguardando aprovação)
- Janela Editar: Importar. Copia mods Fabric, config (sem sobrescrever), options.txt (guarda options.txt.antes) e servers.dat; faz backup antes. Pula fabric-api, peaceful e o que já existe.
- Não confere a versão dos mods.
- Testado: `node teste_launcher.js` e a tela no navegador com dados simulados. NÃO testado no Electron/Windows (inclusive a janela de escolher pasta). Vídeo: `python3 video_etapa13d7.py saida`.

## 13d.8 (launcher; aguardando aprovação)
- Janela Editar: Exportar perfil e Importar perfil (.json com peaceful.txt e peaceful-guarda.txt; o anterior fica como .antes). Sem waypoints.
- Testado: `node teste_launcher.js` e a tela no navegador com dados simulados. NÃO testado no Electron/Windows. Vídeo: `python3 video_etapa13d8.py saida`.

## 13d.9 (ESCRITA, não compilada; aguardando aprovação)
- Guarda-roupa: favoritas (☆ no canto do card), filtro "Favoritas", aviso de lista vazia e dica de busca. Salvas em `peaceful-guarda.txt` (linhas `f id`), então entram no exportar/importar perfil.
- Conferido: `adaptar.py` roda nas 22 com o código novo (1.21.9–11 com `--tentar`). NÃO rodado: `conferir.py` (sem o Yarn aqui), sintaxe Java e compilação.
- Vídeo: `python3 video_etapa13d9.py saida`.

## 13d.10 (ESCRITA, não compilada; aguardando aprovação)
- 14 armas de `armas/novas.zip` no guarda-roupa (`armas_novas.py` gera modelos, texturas, miniaturas e `assets/peaceful/guarda_novas.txt`; ids `nova_*`). `adaptar.py` cria os `items/w` delas da 1.21.4 em diante.
- Ficaram fora: arco, besta (precisam dos estágios de puxada e não há botão para eles), armadura, coroa e efeito `zenith_slash`.
- Conferido: adaptador nas 22, ângulos e limites dos modelos, miniaturas renderizadas. NÃO testado no jogo (mão, inventário, chão). Vídeo: `python3 video_etapa13d10.py saida`.

## 13d.11 (ESCRITA, não compilada; aguardando aprovação)
- Guarda-roupa redesenhado (`Wardrobe.java`): painel arredondado, palco com a arma flutuando e partículas, botões redondos por ferramenta, cards em cascata com brilho, busca, dock de categorias embaixo.
- Conferido: `adaptar.py` nas 22. NÃO rodado: `conferir.py`, compilação e jogo. Testar recorte da grade e ícones de ferramenta em cada grupo. Vídeo: `python3 video_etapa13d11.py saida`.

## 13d.12 (ESCRITA, não compilada; aguardando aprovação)
- Arco do trovão e besta das almas, com estágios de puxada escolhidos em `Guarda.stage()`; botões "Arco" e "Besta" no guarda-roupa e filtro "Arcos".
- `conferir_armas.py`: 23 modelos `nova_*` sem problemas (texturas, limites, rotações, UV). `adaptar.py` ok nas 22. NÃO testado no jogo; `CrossbowItem.isCharged` e o uso do `item_model` na 1.21.4+ não conferidos no Yarn.
- Vídeo: `python3 video_etapa13d12.py saida`.

## 13d.13 (launcher; aguardando aprovação)
- Aba Ajustes (`ajustes.js`): ao abrir o jogo (manter/minimizar), animação de entrada, memória das instâncias novas, tela e tamanho da janela, Java (automático ou escolhido), versão, abrir pasta, restaurar padrão.
- Testado: `node teste_launcher.js`, sintaxe e a tela real no navegador com dados simulados. NÃO testado no Electron/Windows (minimizar, escolher javaw.exe, tamanho da janela do jogo).
- Mod sem mudança. `adaptar.py` ok nas 22 (63 módulos). `conferir.py` rodado nas 22 (`relatorio-yarn.txt`): nada novo; `getMatrices()`/`at()` são alarme falso (métodos próprios) e `sessionService()` na 1.21.9–11 segue sem confirmação.
- Vídeo: `python3 video_etapa13d13.py saida`.

## 13d.14 (launcher; aguardando aprovação)
- Janela Editar: "Verificar arquivos" (`verificar.js`): SHA-1 do jogo, bibliotecas e assets; apaga os com defeito, que são baixados ao jogar. Testado com arquivos de mentira em pasta temporária; NÃO com um download real.

## 13d.15 (launcher; aguardando aprovação)
- Rich Presence (`discord.js`, sem dependência): Ajustes > Geral > "Mostrar no Discord" (começa desligado). Mostra só "No launcher" ou "Jogando Minecraft X". Testado com Discord imitado no Linux; NÃO com o Discord real nem no Windows.

## 13d.16 (launcher; aguardando aprovação)
- Aviso de atualização (`atualizacao.js`): preencher `"repo": "usuario/repositorio"` em `config.json`. Sem isso, nada aparece. O repositório precisa ser público e ter um release com tag tipo `v0.4.0` (maior que a `version` do package.json). Testado com respostas imitadas.
- Vídeo das três: `python3 video_etapa13d16.py saida`.

## 13d.17 (launcher; aguardando aprovação)
- Login obrigatório: tela de login (código grande, "Copiar e abrir") antes de tudo; depois a abertura; depois o client. "Sair" volta ao login. Conta salva entra direto; sem internet mostra "Tentar de novo". No `main.js`, as rotas não respondem sem sessão.
- Testado: navegador com conta simulada e `main.js` com Electron imitado (31 rotas bloqueadas). NÃO testado no Electron/Windows nem com login real.
- Vídeo: `python3 video_etapa13d17.py saida`.

## 13d.18 (arsenal original; NÃO testado no jogo; aguardando aprovação)
- 17 armas originais em 8 temas, preto e branco, 12 tipos (`arsenal.py` gera modelos, texturas com brilho animado, miniaturas e a lista). Arco da mata e besta glacial com puxada. Sem mudança em Java.
- Miniaturas saíram para `miniaturas.py`; `armas_novas.py` agora mantém na lista o que não é dele (saída igual à anterior).
- Conferido: `conferir_armas.py` (47 modelos, 0 problemas), `adaptar.py` nas 22 (63 módulos, 33 armas na lista; `items/w` da 1.21.4 em diante).
- Testar no jogo: tamanho e posição na mão (1ª e 3ª pessoa), inventário, chão, puxada e besta carregada, brilho animado.
- Vídeo: `python3 video_etapa13d18.py saida`.

## 13d.19 (teclas configuráveis; ESCRITA, não compilada; aguardando aprovação)
- Click GUI: botão de teclado ao lado do X abre "Teclas" (menu, zoom, freelook, waypoint e atalhos de módulo), aviso de conflito e "Restaurar padrão" com confirmação. Aviso também na linha "Tecla de atalho" do módulo. `Keys.java` novo.
- As 4 principais são as mesmas dos Controles do jogo (salvas em options.txt); atalhos de módulo em peaceful.txt.
- Trocado `InputUtil.fromKeyCode` por `Type.KEYSYM.createFromCode` (provável erro de compilação na 1.21.9+; não conferido).
- Conferido: `adaptar.py` nas 22, chaves/parênteses, 63 módulos. NÃO compilado; `conferir.py` não rodado (sem Yarn aqui).
- Testar no jogo: trocar cada tecla, conflito, restaurar, reabrir o jogo. Zoom (C) já mostra conflito: o jogo usa C no criativo.
- Vídeo: `python3 video_etapa13d19.py saida`.

## 13d.20 (Perfis; ESCRITA, não compilada; aguardando aprovação)
- Botão de boneco no cabeçalho do Click GUI abre "Perfis": salvar com nome, usar, atualizar e apagar (com confirmação), até 8. `Profiles.java`; arquivos em `config/peaceful-perfis/`.
- Guarda módulos, ajustes, favoritos, atalhos, posições do HUD e as 4 teclas. NÃO guarda as armas do guarda-roupa. Não são os perfis Leve/Turbo/Batata.
- `Peaceful.java` ganhou `lines()`/`apply()`; `novo19.py` adapta o campo de nome na 1.19.x.
- Conferido: `adaptar.py` nas 22, chaves/parênteses. NÃO compilado; `conferir.py` não rodado (sem Yarn aqui).
- Testar no jogo: digitar o nome (1.19.x e 1.21.9+ principalmente), salvar, usar (módulos de opções do jogo devem mudar), apagar, reabrir.
- Vídeo: `python3 video_etapa13d20.py saida`.

## 13d.21 (perfil por código; ESCRITA, mod não compilado; aguardando aprovação)
- Aba Perfis: "Código" copia o perfil; "Colar código" lê a área de transferência, cria um perfil (nome do campo ou "Importado") sem aplicar. `ProfileCode.java` (prefixo PAZ1-).
- Vão módulos, ajustes e HUD; teclas, atalhos, favoritos, armas, waypoints e hit.ogg ficam de fora. O launcher não foi mudado.
- TESTADO: `Module.java` + `ProfileCode.java` compilados sozinhos com Java 21: ida e volta, códigos estragados/gigantes recusados, valores limitados (pior caso 1032 letras). `adaptar.py` ok nas 22.
- Testar no jogo: copiar, colar em outro PC/versão, usar, reabrir.
- Vídeo: `python3 video_etapa13d21.py saida`.

## 13d.22 (editor de HUD move o jogo; ESCRITA, mod não compilado; aguardando aprovação)
- Editor de HUD arrasta placar, barra de chefe e efeitos (`Movable.java`, `HudMove.java`, mixins InGameHud e BossBarHud). Restaurar e Ctrl+Z valem. Sem mudar o tamanho dessas três.
- Posições vão em peaceful.txt, nos perfis e no código compartilhado (linhas `@mover`).
- Testar no jogo nas 22: os quadros do editor batem com o lugar real? (tamanhos são fixos: o placar e os efeitos reais variam) várias barras de chefe, efeitos, placar, F3.

## 13d.23 (aparência do Click GUI; ESCRITA, mod não compilado; aguardando aprovação)
- Em "Menus Peaceful" (botão direito): opacidade (55–100%) e quanto escurecer o jogo. Desfoque continua no módulo "Sem desfoque".
- TESTADO (13d.22/23): `Module`, `Movable` e `ProfileCode` compilados sozinhos com Java 21; `adaptar.py` ok nas 22.
- Vídeo das duas: `python3 video_etapa13d23.py saida`.

## 13d.24 (menus iguais na 1.20–1.20.4; ESCRITA, mod não compilado; aguardando aprovação)
- Listas: cartões, seleção, sem fundo de terra e barra fina na 1.20–1.20.4. Campos de texto de vidro na 1.20/1.20.1.
- Corrigido erro de build na 1.20.2 (`getX()` na lista).
- Conferido: `adaptar.py` nas 22, sintaxe Java (1.19.4, 1.20, 1.20.2, 1.20.4, 1.21.1), nomes no Yarn e mesma lista de módulos nas 22. NÃO testado no jogo.
- Falta: listas/campos na 1.19.x; boneco 3D na 1.19.2–1.20.1. Vídeo: `python3 video_etapa13d24.py saida`.

## 13d.25 (menus iguais também na 1.19 e boneco 3D; ESCRITA, mod não compilado; aguardando aprovação)
- 1.19.2–1.19.4: listas em cartões com barra fina e caixa de texto de vidro. 1.19.2–1.20.1: boneco com a skin, gira ao arrastar.
- Conferido: `adaptar.py` nas 22, sintaxe (1.19.2, 1.20, 1.20.1), nomes no Yarn, mesmos 63 módulos nas 22. NÃO testado no jogo.
- Vídeo: `python3 video_etapa13d25.py saida`.

## 13d.26 (workflow do launcher; aguardando aprovação)
- O workflow `mod` compilou no GitHub (versão padrão, 1.21.1): primeiro build real.
- Faltava workflow do launcher. Novo `.github/workflows/launcher.yml` (manual): compila as 22, põe os `peaceful-<versão>.jar` no app e gera instalador e portátil do Windows. Versão que falhar vira aviso, sem travar o launcher.
- `package.json`: configuração do electron-builder (25.1.8, `asar` desligado).
- TESTADO: `electron-builder --win dir` gerou a pasta do app com um jar de mentira. Instalador, execução no Windows e o workflow no GitHub NÃO testados.
- Vídeo: `python3 video_etapa13d26.py saida`.

## 13d.27 (sobras da etapa 6; ESCRITA, não compilada com o Minecraft; aguardando aprovação)
- Waypoints: distância máxima, mostrar metros, tamanho, tom e fundo. Teclas: ao pressionar claro/cinza/borda. Target HUD: liga/desliga vida, armadura e distância. Padrões iguais aos de antes.
- Corrigido erro de build na 1.19.2/1.19.3: `Module.number` precisava ser público (`SemInclinacaoMixin`).
- Conferido: `adaptar.py` nas 22, checagem parcial com javac nas 22 (sem as bibliotecas do jogo), 63 módulos. NÃO testado no jogo.
- Vídeo: `python3 video_etapa13d27.py saida`.

## 13d.28 (Target HUD novo; ESCRITA, não compilada com o Minecraft; aguardando aprovação)
- Cartão com cabeça da skin (criaturas: inicial), barra de vida animada com rastro, cantos suaves.
- No editor de HUD e na prévia aparece mesmo sem alvo, usando o próprio jogador, para mover e redimensionar.
- Conferido: `adaptar.py` e checagem parcial com javac nas 22; NÃO testado no jogo.
- Sem confirmação no Yarn: `getSkin().body().texturePath()` (1.21.9–1.21.11).
- Vídeo: `python3 video_etapa13d28.py saida`.

## 13d.29 (itens no Target HUD; ESCRITA, não compilada com o Minecraft; aguardando aprovação)
- Linha de informações só com HP e metros. Embaixo: armadura, mão principal, mão secundária e totens USADOS (`Totems.java`, `TotemMixin`, status 35). O inventário dos outros não chega ao cliente.
- Conferido: `adaptar.py` e checagem parcial com javac nas 22. NÃO testado no jogo.
- Vídeo: `python3 video_etapa13d29.py saida`.

## 13d.30 (slots redondos no Target HUD; ESCRITA, não compilada com o Minecraft; aguardando aprovação)
- Armadura, mãos e totem em círculos de 18 px com borda. Conferido: `adaptar.py` e checagem parcial com javac nas 22.
- Vídeo: `python3 video_etapa13d30.py saida`.

## 13d.31 (aguarda aprovação, NÃO compilada)
- Slots do Target HUD viraram textura suavizada `textures/menu/slot.png` (antes: fill em degraus). `adaptar.py` rodou nas 22 e a linha do desenho foi convertida em todas.
- `.github/workflows/launcher.yml` conferido (já existia, da 13d.26); é pasta oculta e pode ficar fora no envio ao GitHub. Vídeo: `video_etapa13d31.py`.

## 13d.32 (aguarda aprovação, NÃO compilada)
- `Servers.java`: busca e favoritos (`peaceful-favoritos.txt`); o bloco Multijogador do menu abre essa tela; "Lista completa" abre a original. `adaptar.py` ajusta connect, pacote e rolagem por versão.
- Conferido nas 22: adaptador roda; Target HUD, TotemMixin e 63 módulos presentes; conferir.py só com avisos esperados/falsos (getMatrices na 1.19 é da classe própria; sessionService é componente de record). Vídeo: `video_etapa13d32.py`.

## 13d.33 (aguarda aprovação, NÃO compilada)
- Servidores em cartões (`Servers.java`); status por protocolo próprio em Java puro (`ServerStatus.java`): mensagem, jogadores, ping, ícone em preto e branco, SRV.
- Conferido: ServerStatus testado com servidor falso; tipos da tela com classes do jogo imitadas; `adaptar.py` nas 22; `conferir.py` (novos avisos são métodos do Java/TotemMixin herdado). Módulos não foram alterados nem testados no jogo.

## 13d.34 (aguarda aprovação, NÃO compilada)
- Cantos dos Servidores por textura suavizada (antes: degraus). `adaptar.py` nas 22. Vídeo: `video_etapa13d34.py`.

## 13d.35 (aguarda aprovação, NÃO compilada)
- `Ui.smooth`: cantos suavizados em todo o mod (substitui degraus e as texturas da 13d.34). Cartão do Target HUD agora com raio 4 e borda única.
- Conferido: `adaptar.py` nas 22; `Ui.java` compilado com javac e DrawContext imitado. Módulos não testados no jogo.

## 13d.36 (aguarda aprovação, NÃO compilada)
- Servidores com fonte, ícone e estrela suaves; `withFont` ajustado na 1.21.9–11. Conferido: `adaptar.py` nas 22, `conferir.py`, tela desenhada por teste em Java. Módulos não testados no jogo.

## 13d.37 (aguarda aprovação, NÃO compilada)
- Fonte lisa como padrão do jogo; `oversample` 2. Conferido: `adaptar.py` nas 22, JSON válido, acentos presentes. Não testado no jogo; módulos sem mudança de código.

## 13d.38 (ESCRITA, não compilada; aguarda aprovação)
- Menu de pausa novo (`PauseMenu.java`): moldura, logo e nome do client, resumo embaixo; botões em cápsula sem textura.
- HUD em cápsulas lisas com ícone; cantos redondos também em teclas, barras, editor, controle deslizante e listas.
- Conferido: adaptador e sintaxe nas 22 (63 módulos), conferir.py. Testar no jogo: menu em GUI 2, 3 e 4, F3+Esc, mods com botões extras, 1.19.2/3 (título antigo como subtítulo).
- Vídeo (PIL, simulação): `python3 video_etapa13d38.py saida`.

## 13d.39: Amigos, parte 1 (servidor; aguarda aprovação)
- `online/worker.js`: `/amigos`, `/amigos/pedir`, `/amigos/remover`; `/ping` aceita `servidor` (opcional). Amizade só com os dois lados; só amigo vê online e servidor.
- `schema.sql` mudou (colunas nick e servidor, tabela amigos): recriar o banco se já existir.
- Testado: `node teste.mjs` (D1 imitado com SQLite, Mojang imitada). Não publicado.
- Parte 2 (mod): tela de Amigos em todas as versões, com opção "mostrar meu servidor" DESLIGADA por padrão. Proposta em `etapa13d39-amigos.png`.

## 13d.40: bordas redondas no que faltava (aguarda aprovação)
- `Ui.round` em barras de rolagem, barras de ping, linhas dos cartões/botões, partículas e prévia do Kill Effect (`Servers`, `MainMenu`, `Wardrobe`, `Combat`, `novo19/MenuListMixin`).
- Retos de propósito: mira, linhas de 1 px, escurecimento de tela inteira.
- Conferido: `adaptar.py` nas 22 sem erro. Módulos não mudaram. NÃO compilado nem testado no jogo.

## Correção de compilação (aguarda o Actions)
Correção dos erros do GitHub Actions (só `mod/adaptar.py`): as 14 versões que falharam foram ajustadas; NÃO recompilado. 1.20.5–1.21.4 sem mudança. Na 1.19.2/1.19.3 o mixin de botões/sliders passou para ClickableWidget (`SliderAccessor`): testar os menus no jogo. Próximo: rodar o workflow e corrigir o que aparecer.

## 13d.49 (aguarda aprovação)
13d.49: abas de Criar mundo em pílulas (`mixin/MenuTabMixin.java`, 1.19.4+; 1.19.2/1.19.3 não têm abas). `adaptar.py` nas 22 sem erro. NÃO compilado. Testar: abrir Criar mundo, trocar de aba, teclado. Pendente antes de funções novas: rodar o workflow com as correções de compilação.

## 13d.50 (aguarda aprovação)
13d.50: diagnóstico e reparo por instância no launcher (`diagnostico.js`, botão Diagnóstico, rotas `diag`/`fix`). Diagnosticar só lê; reparar desativa (não apaga) jar sobrando; mundos, configs e mods pessoais intocados. Fabric API manual passa a contar. Passaram `node teste_diagnostico.js` (22 versões, pastas temporárias) e `teste_inicio.js`; `adaptar.py` 22/22. NÃO testado no Electron/Windows. Limite: a versão da Fabric API é deduzida pelo nome do arquivo.

## 13d.51 (aguarda aprovação)
- Janela Editar do launcher cabe na tela. Testado no navegador, não no Electron. Mod sem mudança.

## 13d.52 (aguarda aprovação, NÃO compilada)
- Cantos do chat, placar e dicas nas 22. Testado só o desenho (Java com classes imitadas) e o adaptador.

## 13d.53
- Cantos do chat, placar e dica com raio 8.

## 13d.54 (aguarda aprovação, NÃO compilada)
- Cantos da lista do Tab.

## 13d.55
- conferir_mixins.py e menus com require = 0. NÃO compilada.

## 13d.56 (ESCRITA, não compilada; aguarda aprovação)
- `mod/conferir_parametros.py`: tipos dos mixins nas 22. 14 erros corrigidos no `adaptar.py` (1.19.2/3 vinheta; 1.21.9+ OverlayMixin e MenuListMixin).
- `adaptar.py` 22/22, `conferir_mixins.py` sem alvo obrigatório ausente. Vídeo: `python3 video_etapa13d56.py saida`.

## 13d.57 (não compilada; aguarda aprovação)
- Barra de itens e avisos redondos por textura (1.20.2+). `python3 mod/gerar_hud_redondo.py` recria. 1.19.2–1.20.1 sem mudança.
- `adaptar.py` 22/22. Vídeo: `python3 video_etapa13d57.py saida`.

## 13d.58 (não compilada; aguarda aprovação)
- `HudAntigo.java`: barra e avisos redondos na 1.19.2–1.20.1. Atlas de peças: `mod/gerar_hud_redondo.py`.
- `adaptar.py` 22/22. Vídeo: `python3 video_etapa13d58.py saida`.

## 13d.59: barra de chefe, XP, pulo e localizador em cápsulas (preto e branco; chefe perde a cor) nas 22, só textura (`mod/gerar_hud_redondo.py`; 1.19.2–1.20.1 por `HudAntigo.java`). Adaptador ok nas 22; NÃO compilado. A ponta da parte preenchida continua reta (o jogo recorta a textura; precisaria de mixin). Entalhes da barra de chefe seguem os originais. Testar: chefe, XP, cavalo/camelo, pacote de texturas. Aguarda aprovação.

## 13d.60: inventário, baús, bancada, shulker, ejetor e funil com cantos redondos nas 22 (`mod/gerar_telas_redondas.py`, só textura, tema claro; pacote do jogador tem prioridade; a animação do vídeo é só da prévia). Destaque redondo do slot só na 1.21.2+. Faltam: fornalhas, bigorna, encantamento, criativo e demais telas. NÃO compilado. Testar: cada tela, baú duplo, livro de receitas e efeitos no inventário. Aguarda aprovação.

## 13d.61: fornalha, alto-forno, defumador, suporte de poções, bigorna, encantamento e criativo (painéis, abas, rolagem) redondos nas 22, só textura (mesmo gerador). Adaptador ok; NÃO compilado. Faltam: rebolo, ferraria, cortador de pedra, tear, cartografia, sinalizador, aldeão, cavalo, livros, progressos. Testar: progresso das fornalhas e poções, texto da bigorna, opções do encantamento, abas do criativo. Aguarda aprovação.

## 13d.62: rebolo, ferraria (layout antigo próprio na 1.19), cortador de pedra, tear, sinalizador, aldeão, cavalo e livro redondos, só textura (`mod/gerar_telas_redondas.py`). Adaptador ok nas 22; NÃO compilado; posições das texturas feitas de memória, sem comparar com o jogo. Faltam cartografia e progressos. Testar cada tela na 1.19.2, 1.20.1, 1.21.1 e 1.21.11. Próximo: build (erros.txt), testes no jogo, publicar online e testar launcher. Aguarda aprovação.

## 13d.63: mesa de cartografia e janela de progressos redondas, só textura. Adaptador ok nas 22; NÃO compilado; posições de memória (cartografia principalmente). Abas dos progressos seguem originais. Próximo: somente build (workflow todos-os-erros), depois testes no jogo, online e launcher. Aguarda aprovação.

## 13d.64: 5 módulos novos nas 22 versões (68 no total): Velocidade, Hora no jogo, Contador de itens, Combo e Pop Tweaks (MODULOS #23). Arquivos: `Extra.java`, `PopTweaks.java`, `mixin/PopMixin.java`, `mixin/PopParticleMixin.java`; variantes do Pop Tweaks no fim do `adaptar.py`. Ícones novos. Conferido: `adaptar.py` 22/22 (68 módulos em cada), sintaxe Java sem erro, `conferir.py` sem aviso novo, `conferir_mixins.py` sem alvo obrigatório ausente, `conferir_parametros.py` 0 problemas (há 10 alvos não verificáveis). NÃO compilado nem testado no jogo. Testar: totem na 1.19.2, 1.20.6, 1.21.1, 1.21.8 e 1.21.11 (tamanho, posição, partículas, som); nas 1.21.6+ a posição usa ModifyArgs e é a parte com mais risco. Combo é aproximado (o cliente não sabe se o servidor aceitou o golpe). Vídeo: `python3 video_etapa13d64.py saida`. Aguarda aprovação.

## 13d.65: correções do primeiro build da 13d.64 (nenhuma das 22 tinha compilado). (1) `Hud.java`: `var net` escondia o pacote `net.*` no Contador de itens; agora usa `import ...Items` (erro das 22; na 1.20 ficava escondido pelo erro seguinte). (2) 1.20: o Fabric dessa versão não tem `model.loading.v1`; usa `novo19.modelos_antigos`, como a 1.19.x. PENDENTE: a 1.21.11 mostrou 8 erros e só 7 apareceram nas imagens; o oitavo é desconhecido (pedir o começo do log ou o `erros.txt`). Conferido: `adaptar.py` 22/22 (68 módulos), sintaxe, `conferir_parametros.py` 0 problemas. NÃO recompilado. Sem mudança visual. Próximo: rodar o workflow de novo.

## 13d.66: segundo build (13d.65): 20 das 22 compilaram. Corrigidas as duas restantes no `adaptar.py`: 1.21.11 (`QuadFill` ganhou `color(int)`, agora obrigatório) e 1.20 (`renderButton` precisa ser `public`). Conferido: `adaptar.py` 22/22 (68 módulos), sintaxe e `conferir_parametros.py` sem problemas. Essas duas NÃO foram recompiladas. Sem mudança visual. Próximo: rodar o workflow; com as 22 ok, testar o launcher gerado e o mod no jogo (Pop Tweaks, telas e HUD arredondados).

## 13d.67 (não compilada; aguarda aprovação)
- Launcher: contorno amarelo, partículas, "Carregar mais". Mod: mira, cores dos servidores (`Motd.java`), fonte (`ajustar_fonte.py`). `Motd` testado sozinho; `adaptar.py` 22/22.

## 13d.68 (não compilada; FPS não medido)
- `modrinth.ensurePerf` chamado em `main.js`; flags G1 em `launch.js`; totens "usou N". `adaptar.py` 22/22; instalação testada com rede simulada.

## 13d.69/13d.70 (não compiladas)
- Intro no SplashOverlay e módulo Temas. `adaptar.py` 22/22; `Theme` testado sozinho. `conferir_mixins.py`/`conferir_parametros.py` NÃO rodados (sem Yarn/tree-sitter aqui).
## 13d.71 parte 1 (não compilada)
- Idioma do mod (inglês padrão, espanhol, português): 69 módulos e base do Click GUI. `adaptar.py` 22/22; `conferir_parametros.py` 0 problemas. Falta: ajustes e outras telas (parte 2), launcher (parte 3).
## 13d.71 concluída (não compilada)
- Três idiomas no Click GUI (incl. ajustes) e no launcher (`src/i18n.js`). `adaptar.py` 22/22; launcher visto no navegador.
## 13d.72 (não compilada)
- Texto de correndo/agachado nos módulos Alternar correr/agachar, 3 idiomas. `adaptar.py` 22/22.

## 13d.74
13d.74: os 22 mods compilaram no GitHub; o job `launcher` parou em `teste_inicio.js` porque o simulador não tinha `modrinth.ensurePerf`. Só o teste foi corrigido (o launcher não mudou). Ensaiado no Linux com JARs falsos: check_jars, teste_inicio, npm install, electron-builder `--win dir` e check_jars `--app`. Instalador/portátil (nsis) e o .exe no Windows NÃO testados. Próximo: rodar o workflow de novo.


## 13d.75
PROMPT.md enxugado (só regras e o que falta); versão anterior em PROMPT-historico.md. Sem mudança de código.

## 13d.76: publicação do online (aguarda o usuário rodar)
- `.github/workflows/publicar-online.yml` cria o D1, aplica o schema, publica o Worker, confere `/saude` e grava `onlineUrl` no `config.json`.
- `launch.js` grava `config/peaceful-online.txt` na instância quando há `onlineUrl`.
- Worker: rota `/saude`, erro `mojang` (403/429/5xx), uma gravação por ping e índices em `token` e `visto`.
- NÃO publicado de verdade (sem acesso à conta Cloudflare). O mod não mudou.

Online publicado pelo usuário com o .bat: https://peaceful-online.sonhandoalto.workers.dev. Gravado no config.json. Login real do mod ainda não testado.

## 13d.77: atualizar pelo launcher
- O workflow numera `0.3.<run>`, grava `repo` no config.json e publica o instalador como release.
- Botão "Atualizar" baixa, confere tamanho/sha256, instala em silêncio e reabre. Portátil só abre a página. Repositório precisa ser público.
- NÃO testado no Windows nem no GitHub.

## 13d.78: intro
- SplashMixin sempre opaco, torii e letras arredondadas, fecha o overlay antes do fade da Mojang; MainMenu clareia do escuro.
- adaptar.py nas 22 OK. NÃO compilado; conferir.py/mixins/parametros não rodados.

## 13d.83: etapas 1 a 5
- Fonte Inter (TTF), botões dos menus sem sombra; tema em Configurações; Inventario.java + RotuloMixin; sliders (Module.free); altura para qualquer item.
- adaptar.py nas 22 e teste dos sliders OK. NÃO compilado; conferir.py/mixins/parametros não rodados.

## 13d.90: etapas 6 a 12
- Editor de desenho (mira, totem, espada via pacote Peaceful-Desenhos), linha da HITBOX até 25, módulo Kill Sound, mods em tela cheia com ícone, barra de rolagem.
- adaptar.py nas 22, teste_inicio, teste_launcher e leitura de ícone OK. NÃO compilado nem testado no jogo/Windows.

## 13d.91
13d.91: o editor `Desenho.java` passou a ser `Arte.java`. O `adaptar.py` copiava o auxiliar `novo*/Desenho.java` por cima dele na 1.21.2–1.21.11 (mira, totem e espada não compilariam). Editor completo nas 22 após o adaptador; NÃO compilado. O totem da foto 13d.90 era um desenho errado da simulação: o editor abre com a textura do jogo (`Arte.original`). Testar: Meu totem > Original.

## 13d.92 (aguarda teste, NÃO compilada)
- Fotos em cor; editor maior com abas Totem/Espada; cache de 50 ms no HUD; memória/G1 e registro de GC no launcher. Travadas sem causa confirmada.

## 13d.93 (aguarda teste, NÃO compilada)
- Editor 16/32/64, pincel, base padrão, tamanho na mão.

## 13d.94 (aguarda teste, NÃO compilada)
- Abertura nova; recarga no jogo sem logo; desenho acima da tela de trás.

## 13d.95 (não compilada; aguarda teste)
- Ícones do HUD lisos (58 sprites + icons.png), `SlotMixin` até 1.21.1, `killsound.png`.
- `mod/conferir_alvos.py` (novo): alvos internos dos mixins nas 22: 69, sem suspeitos.
- Conferido: adaptar 22/22 (70 módulos, todos com ícone), conferir_parametros 0, teste_inicio OK. Vídeo: `video_etapa13d95.py`.

## 13d.96: espadas do servidor
- O guarda-roupa não troca mais itens com desenho do servidor (CustomModelData; 1.21.2+ também item_model). Nas 22.
- Relato "espadas de pedra": causa NÃO confirmada (pacote do servidor recusado ou versão do jogo diferente). Falta servidor, versão e foto.
- adaptar.py nas 22 e teste_inicio.js ok. Não compilado.

## 13d.97 — HUD, hotbar e ESC. Base 13d.96, com a proteção para espadas do servidor. Comparada com a 13d.95, a base mudou apenas Guarda.java, adaptar.py e PROGRESSO.md.
- De 1.19.2 a 1.20.1, os quatro recortes da hotbar têm prioridade no atlas widgets mesmo com pacotes externos. De 1.20.2 em diante, quatro sprites próprios usam o namespace peaceful.
- Teclas acompanham Temas (incluindo Rainbow), com espaço arredondado. HUD com fonte semi, contraste para tons escuros e cache limitado de textos e medidas. As teclas consultam o estado a cada quadro. O ESC reutiliza o rodapé e nas versões 1.19.2/3 o título vai para dentro do painel.
- A verificação test_versions.py consulta as tags de espada em Guarda.java. Adaptação das 22 versões com 63 armas, análise sintática de 1.641 arquivos Java e teste_inicio.js passaram. Faltaram os ramos locais do Yarn para as verificações por mapeamento. Não compilado nem medido no jogo. A prévia HTML usa a fonte e os sprites reais em simulação.
