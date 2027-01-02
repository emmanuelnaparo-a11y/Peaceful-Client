# Peaceful Client: continuar a partir da 13d.111

Você é um desenvolvedor sênior de Electron e Fabric e um designer de interfaces. O projeto já existe: trabalhe em `./`, sem recomeçar. Antes de programar, leia `./PROGRESSO.md`, o código, `DESIGN.md` e `MODULOS.md`. O histórico antigo está em `./PROMPT-historico.md` (só consulta).

## Minhas regras (valem acima dos outros documentos)
- Em toda atualização, revise ./NOVIDADES.md, altere o título com a versão e descreva as mudanças reais no formato existente. Mantenha a tela em Ajustes e a abertura automática uma vez por versão.
- Responda em português simples. Economize créditos.
- Uma etapa por vez: pare e espere eu aprovar.
- No fim de cada etapa: vídeo ou foto pequeno (até 960x540, simulando GUI 2), source, .zip completo e este prompt SEM o que já foi feito.
- Toda mudança no mod vale nas 22 versões (1.19.2 a 1.21.11). Todas as bordas arredondadas, sem pixel aparente.
- Não diga que testou o que não testou. Sem botão falso ou "em breve".
- NÃO compile: eu compilo pelo GitHub Actions. Se eu colar um erro, corrija antes de qualquer coisa.
- Visual preto e branco por padrão; cores só pelo módulo Temas, que eu pedi.
- NÃO mude o visual do Click GUI nem do launcher sem eu pedir. Categorias em um dock embaixo, nunca na lateral.
- NÃO faça pets nem emotes, não recrie os perfis Leve/Turbo/Batata, sem Discord no Click GUI.
- Kill Effect sem som. No launcher só entra quem faz login Microsoft; rota nova no `main.js` usa `rota()`.
- Idiomas (inglês, espanhol, português) só no Click GUI e no launcher.

## Onde paramos

13d.111 inclui Elytra Disable em Visual, desligado por padrão. O adaptador gera o mixin para as 22 versões. Teste em multiplayer após o build.

Leia 00-LEIA-PRIMEIRO.txt. A fonte integrada está em ./. Preserve as quatro abas, importação local de JAR e compartilhamento. Não reintroduza a aba CurseForge. A pasta somente-launcher/ é uma alternativa para quem tem a fonte privada original, não a misture com ./. Se chegar um ZIP completo original do usuário, preserve os módulos originais.

## 13d.110 • Wallpaper e mods locais

Use apenas ./. Fotos usam encaixe integral por padrão. Preserve a opção de corte e os botões de importação de JAR em Editar e Mods. A fonte Java não mudou. Confira 00-LEIA-PRIMEIRO.txt.

## Histórico recente

## 13d.105 — Código de dez letras no launcher

Leia ./GUIA-13d105.md antes de continuar. Instâncias → Mods → Compartilhar perfil lê os arquivos enquanto o jogo está aberto. Instâncias → Importar código confirma uma nova instância. A base 13d.104 não incluía o código PF1 da captura. Não há conversor PF1. O novo compartilhamento usa share.js, main.js, preload.js, src/index.html, src/i18n.js e online/codes.js no Worker com D1 e R2 privado. Não houve mudança no mod. Mantidas as 22 versões.

Testado localmente com autenticação e R2 simulados. Ainda é preciso publicar o online na conta Cloudflare do usuário, conferir /profiles/check, gerar o launcher pelo GitHub Actions e testar em duas máquinas. Não publique nada sem autorização. O usuário pode escolher o fluxo do GitHub ou o BAT descrito no guia. Preserve login, abertura, visual, perfis, importação .mrpack e opção gráfica da 13d.104.

## Histórico

## 13d.104 — Importação, falha AMD, Combat Statistics e Auto Sprint

Leia ./GUIA-13d104.md. Base 13d.103 mais a importação dos quatro arquivos enviados em Peaceful_mrpack.zip. O ZIP recebido contém código do launcher, sem o modpack original. Foram integradas as partes da importação sobre a base atual, mantendo a abertura, o Studio e o atualizador da base. Outros recursos externos mencionados no patch, como shareUI.js, não vieram no anexo.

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

Leia ./GUIA-13d103.md. A versão local permanece em uso. BladeRules traduz definições simples e range_dispatch de custom_model_data numérico, índice zero. BladeResources e BladePackMixin aplicam essa adaptação em memória nos 14 alvos até 1.21.3. Nos outros oito o jogo usa o formato moderno nativo. O indicador Visual → Espadas do servidor é independente e usa os dados do jogador na mira em todas as versões. O exemplo da 1.19.2 fica na raiz do ZIP completo. Não ative o pacote de exemplo por padrão.

As 22 fontes foram geradas e conferidas. Rodaram em JShell os testes isolados de regras, carregamento simulado da 1.19.2 e 1.21.3 e do guarda-roupa. Sem build local nem teste no jogo. A próxima verificação é o GitHub Actions e a renderização em servidor real. Se eu enviar um pacote, confira a definição, o modelo, o atlas e os identificadores efetivamente recebidos na versão local antes de ampliar o conversor. Não presuma que uma skin ausente pode ser reconstituída. Aguarde meu retorno.


## 13d.102 — Acabamento dos 80 cosméticos

As oito categorias mantêm os dez estilos e a ordem anterior dos Profiles. O gerador catalogo101.py cria facetas com sombreamento, emblemas de capa com oito quadros e dados idênticos em src/atelier.js e assets/peaceful/atelier.json. O formato mudou. Mantenha Atelier.java, o adaptador e o Skin Studio sincronizados. Execute o gerador na raiz da source com Pillow caso altere as geometrias. O catálogo do jogo é carregado em segundo plano quando necessário.

No launcher, vá a Ajustes → Recursos → Skin Studio. Arraste para girar e use a roda para ampliar. Selecione uma peça, clique em Fixar na prévia e escolha outra categoria para combinar. Limpar conjunto remove as peças fixadas e restaura o zoom, mantendo a peça atual. A prévia animada usa profundidade por pixel, uma skin de exemplo editável e os mesmos quadros das capas do jogo. A opção de fixar vale só para a prévia.

No jogo, use Click GUI → Visual → Cosméticos para asas, auréolas, máscaras, coroas, roupas, auras e pegadas. As dez capas animadas ficam em Visual → Cape Studio. Use terceira pessoa para conferir. As peças são locais. O desenho é estilizado e a roupa usa o tronco como referência, sem simular tecido. Combinações com armadura, elytra e poses extremas podem gerar sobreposição.

Foram conferidos 80 modelos distintos no renderizador isolado, a estrutura das facetas, os oito quadros de cada capa e a geração das 22 versões. Passaram os testes locais de modelos, inicialização, atualização, diagnóstico e teste98. Não houve compilação, conferência contra os ramos Yarn ou teste no Minecraft e Electron no Windows. A prévia em GUI 2 é uma simulação. Falta validar o build no Actions, o custo em FPS com conjuntos completos e o posicionamento real ao agachar, atacar, correr e girar a cabeça. Aguarde meu retorno e priorize os problemas que eu relatar.


## 13d.101 — Visuais e recursos do launcher

Leia ./GUIA-13d101.md. O código já inclui Animated Background, Swing Studio, Critical Effects, nove tons no Hit Color existente, 70 acessórios e dez capas animadas. O launcher mantém layout e abertura e adiciona em Ajustes → Recursos os wallpapers locais, Skin Studio, Cape Studio, biblioteca de pacotes, galeria, comparação de FPS, modo compacto, reparo opcional e opções do Discord. Preserve os Profiles. Para alterar a geometria compartilhada, edite catalogo101.py e regenere os recursos a partir de ./ com Pillow.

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

## Etapa anterior

13d.98 sobre 13d.97. Leia primeiro ./GUIA-13d98.md para os recursos, testes e limitações atuais. Preserve o Profile existente, o tema da hotbar, as teclas Rainbow, as fontes, a abertura e as 63 armas. Não crie outro sistema de presets.

O código inclui os 11 novos módulos e as funções do launcher descritas no guia. As 22 adaptações passaram pelo teste estrutural e a sintaxe Java foi analisada. Ainda não houve compilação desta etapa. Primeiro trate qualquer erro do Actions informado pelo usuário. Depois confira no jogo se os mixins de capa, os shaders e os eventos de render funcionam, especialmente em 1.19.2 e 1.21.11. Compare FPS no mesmo cenário com e sem menus. Verifique o registro do coletor de lixo em caso de travadas. Teste a mídia do Windows, o ping local bloqueado por EACCES neste ambiente, o instalador incremental e a restauração de uma cópia em instância de teste. Revise as mensagens de diagnóstico ainda em português. Não publique nada sem pedido.

O serviço online já foi publicado em https://peaceful-online.sonhandoalto.workers.dev e a rota /saude precisa de conferência.

## O que falta
1. Eu abrir o endereço com `/saude` e confirmar que responde `{"ok":true}`.
2. Eu rodar "22 mods e launcher" e mandar o erro, se houver.
3. Eu testar no Windows: instalador, login, download e abertura do jogo (erro 403 = o azureClientId ainda não foi liberado pela Mojang).
4. Eu testar no jogo: abertura em cada grupo de versões (intro e temas mexem na abertura e no inventário), FPS com Sodium e espada na mão, menus, HUD, Target HUD, Kill Effect, armas, guarda-roupa, idiomas.
5. Testar Amigos com duas contas. Se o login do online falhar com erro `mojang`, a Mojang está recusando o Worker: investigar.

Corrija o que eu relatar.

## Etapas que eu pedi
Todas as 12 (e a intro) estão feitas, aguardando meu teste no jogo e no launcher: fonte Inter; tema em Configurações; cor do inventário; controles deslizantes; altura dos itens; mira desenhada; linha da HITBOX; Kill Sound; editor de totem e de espada (`EditorScreen.java`, `Arte.java`); mods em tela cheia com ícones; barra de rolagem. Nada foi compilado.
Pendente só se eu pedir: outros usuários do Peaceful verem meu totem/espada (precisa do online).
Corrija o que eu relatar. Não comece função nova sem eu pedir.

## Antes de entregar mudanças
Rode `adaptar.py` nas 22, `conferir.py`, `conferir_mixins.py` e `conferir_parametros.py` (precisam dos ramos do Yarn) e `node teste_inicio.js`. Se mexer em armas, `conferir_armas.py`. Todo módulo tem ajuste próprio e usa `active()`. Texto novo do Click GUI precisa de linha nos dois dicionários.

## Dados do projeto
Identificadores públicos em `./config.json`. Discord: https://discord.gg/gKCuTuwNNN. Nunca coloque segredo ou token no app.
