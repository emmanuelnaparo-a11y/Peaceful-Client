# Peaceful • PvP e HUD

## Instalação

No Windows, abra o executável portátil. Ele usa o mesmo nome de aplicativo do Peaceful e pode encontrar suas instâncias anteriores. Antes de abrir uma instância antiga, use **Editar → Fazer backup**. A instalação do mod ocorre ao jogar. O executável local não tem assinatura digital.

Para uma instalação manual do mod, escolha somente o JAR que corresponde exatamente à sua versão do Minecraft. Use Fabric Loader e Fabric API compatíveis. Mantenha uma única cópia de Peaceful na pasta de mods. O índice JSON serve ao launcher.

## Peaceful Plus

O launcher portátil inclui os 22 mods. Escolha a instância antes de abrir os painéis do launcher. No jogo, use Shift direito. Clique com o botão esquerdo para ativar um módulo e com o direito para configurar. Os módulos novos são opcionais. Ao migrar um perfil, as configurações de Hotbar Animations são aproveitadas.

### Inventário e itens

- **Custom Inventory**. No launcher, abra Configurações → Recursos e localize Resource Pack Manager. Clique em Foto do inventário e escolha um PNG ou JPEG de até 24 MB. O launcher guarda uma cópia local na instância. No jogo, ligue Custom Inventory e abra o inventário de sobrevivência. O ajuste preserva a proporção e corta as sobras pelas laterais ou pelo topo e base. Use uma imagem com o assunto no centro. A grade tem contraste próprio. Ajuste a opacidade, a força da foto e a cor da borda. Desative Foto para usar só o fundo escuro.
- Para instalar a foto manualmente, abra a pasta pelo botão do módulo. Salve como inventory.png ou inventory.jpg em config/peaceful. O PNG tem prioridade. Feche e reabra o inventário para recarregar a imagem. Para desfazer uma troca feita no launcher, use a cópia inventory.previous.png, quando disponível.
- **Inventory HUD**. Exibe os 27 espaços da mochila e, se quiser, a hotbar. Quantidades, espaços vazios e fundo são configuráveis. Ajuste posição e tamanho em Editar HUD.
- **Item Physics**. Itens soltos giram no ar e repousam no chão. Objetos planos deitam e blocos ficam em pé. Regule o giro entre 50% e 200%. A alteração é local e visual.
- **Custom Glint**. Ajuste a cor, a intensidade e a animação da textura do brilho. Rainbow alterna cores. Sem brilho tem prioridade. Use as texturas normais de encantamento com até 1024 pixels em cada dimensão. Shaders e pacotes que substituem o efeito podem mudar o resultado.
- **Hotbar Animations**. O módulo existente ganhou moldura, linha e brilho com cor e tempo de transição ajustáveis. A indicação animada acompanha o slot. **Hit Particles** já existia. Use 8, 14 ou 24 partículas por ataque.

### PvP e BoxPvP

- **Abates** acompanha vários alvos recentes. Uma mensagem de sistema reconhecida pode confirmar o abate em até 12 segundos. Exemplos de formatos aceitos incluem “Você matou Jogador”, “Jogador foi morto por SeuNick” e “Jogador was slain by SeuNick”. Mensagens normais de jogadores ficam de fora. O rastreamento é local e depende de ter encontrado o alvo no mundo.
- No modo padrão, uma morte também pode contar por proximidade no tempo com um golpe. Esse modo ainda pode incluir assistências. Ative **Só confirmação do servidor** em Abates para exigir uma mensagem reconhecida em eliminações de jogadores. A regra também vale para a sequência, o placar e os anúncios. Em servidores que não enviam avisos compatíveis ou usam formatos próprios, esse modo pode perder eliminações. O contador de Abates só soma enquanto estiver ligado.
- **Combat Statistics** mostra abates, mortes, K/D, precisão e melhor sequência na conexão atual. A precisão é a proporção de tentativas de golpe em jogadores para as quais houve registro de dano no alvo. Cliques no ar ficam fora. Pode subestimar em servidores com lag. O botão Zerar abates afeta o contador isolado.
- **Combat Tag** exibe uma contagem local de 10 a 60 segundos desde o último golpe PvP detectado. O tempo real da penalidade depende do servidor. **Combat Mode** usa o mesmo prazo para ocultar módulos secundários do HUD Peaceful. Escolha se mantém FPS, ping e mochila. Após a contagem, o layout reaparece.
- **Kill Announcer** exibe Double Kill, Triple Kill e Multi Kill. Escolha sons separados, volume e intervalo entre abates. O anúncio não depende de ativar a Dynamic Island.

### Launcher e desempenho

Abra Configurações → Recursos (Settings → Features) após escolher a instância.

- **FPS Benchmark**. Entre no mundo e abra as opções do módulo. Selecione 15, 30, 60 ou 120 segundos e clique em Iniciar teste. O jogo descarta três segundos de aquecimento e pausa a medição nos menus. Deixe o HUD visível. Repita o mesmo trajeto com a mesma resolução, limite de FPS e distância de renderização. Em Configurações → Recursos, abra Resultados para comparar as últimas 30 medições da instância. A barra superior mostra a média e a inferior representa o 1% low, calculado pelo tempo médio do 1% de quadros mais lentos. O histórico local fica em config/peaceful-bench.tsv.
- **Resource Pack Manager**. Abra Pacotes para instalar ZIPs, ver ícones e formatos, ativar, desativar e mudar a ordem. O pacote ativo do topo tem prioridade. Também lê pastas existentes e aceita os pacotes baixados pelo Modrinth. O arquivo pack.mcmeta precisa estar na raiz. Feche o jogo antes de alterar a seleção. O launcher preserva os outros ajustes e salva options.before-peaceful.txt na primeira alteração de um options.txt existente. Confira se o pacote serve para sua versão.
- **Crash Assistant**. Abra o painel na instância desejada. Ele analisa localmente até cinco relatórios recentes, incluindo latest.log, mostra um trecho relevante e sugere como investigar erros de memória, Java, mods, dependências, mixins, gráficos e arquivos danificados. Nenhum log é enviado. Diagnóstico abre a verificação de arquivos. O assistente não remove mods automaticamente.

## Click GUI

Use Shift direito ou o atalho que você já configurou. Clique com o botão esquerdo para ligar e com o direito para ajustar. Os novos recursos opcionais começam desligados, exceto Streaks e Combat HUD. Use **Editar HUD** para mover e redimensionar os elementos ligados. Ctrl+Z desfaz a última mudança.

### PvP

- **Combat HUD** exibe seu nome à esquerda e o adversário à direita no primeiro golpe dado ou recebido entre jogadores. O próximo golpe troca o adversário e reinicia o tempo. O painel fecha na morte, na troca de mundo ou após 4 segundos sem golpes. Clique com o botão direito para escolher de 2 a 15 segundos. O modo streamer oculta os nomes. O painel reutiliza o lugar do antigo Kill Feed nos perfis salvos.
- A partir da 1.19.4, o painel usa o autor do dano enviado pelo servidor, inclusive para projéteis quando o atirador está carregado. Na 1.19.2 e na 1.19.3, ele cruza seu ataque com o aviso de dano no alvo. Ao receber dano sem identificação, estima o autor pela animação recente de um único jogador próximo voltado para você. Pode errar ou não aparecer em grupos, com lag ou à distância.
- **Streaks** mostra a última eliminação e a sequência atual. A sequência reinicia com a morte ou troca de mundo.
- **Rival Counter** guarda o placar por jogador na conexão. **Revenge** aparece ao eliminar o último jogador identificado como responsável pela sua morte. **Victory Banner** e **Kill Milestones** marcam vitórias e múltiplos de cinco.
- **Combat Recap** resume um duelo. A primeira seta indica perda de vida observada no alvo e a segunda, perda de vida própria. Os números de totens correspondem ao jogador local e ao alvo. **Death Recap** mostra a última derrota após renascer. Um ponto de interrogação indica agressor desconhecido.
- **Totem Tracker** acompanha os usos informados pelo servidor. **Pearl Timer** mostra a porcentagem de recarga restante. **Combo Timer** acompanha o combo atual. **Damage Compass** depende dos dados de agressor disponíveis no cliente. **Hit Marker** depende da queda de vida observada no alvo.
- **Aviso de armadura** já existia. Ajuste limite, som e piscar. Use **Kill Effect** para a morte e **Pop Tweaks** para o totem. Em Pop Tweaks, ligue o módulo e use 0% para ocultar. Partículas têm controle separado.
- Abates, placares e danos são estimativas locais. A morte de um alvo atingido nos últimos cinco segundos pode contar como abate no modo padrão, inclusive em assistências. Servidores que ocultam vida ou alteram pacotes podem produzir valores diferentes dos oficiais.

### Visual

**Sword Trails** acompanha ataques com espada. **Aura** e **Footsteps** ficam mais visíveis em terceira pessoa. **Custom Sky** desenha estrelas e **Custom Weather** acrescenta neve, pétalas ou brasas localmente. Os efeitos não alteram o clima do servidor. **Kill Cinematic** cria barras de cinema após o abate. **Health Vignette** fica visível abaixo de metade da vida.

Em **Custom Elytra**, use Midnight ou Sakura. Para arte própria, abra a pasta pelo módulo e coloque um PNG de 64 × 32 chamado elytra.png. Selecione outra opção e volte ao arquivo para recarregar.

### HUD

Em **HUD Studio**, selecione Minimal, Glass, Midnight, Sakura ou Samurai. Glass combina transparência, brilho e bordas. Selecione a fonte e a animação de entrada. Na 1.19.2 o jogo usa a fonte nativa, com opções em negrito ou itálico. As outras versões também oferecem Medium e Semi.

**HUD Profiles** guarda posição, escala e ativação por endereço de servidor. Mundos locais compartilham um layout. O modo streamer suspende a seleção por servidor. **Notification Center** mostra até três avisos recentes. **Watermark** permite ocultar o nome.

## Launcher

Abra **Ajustes → Recursos**. Em inglês, use **Settings → Features**. O idioma dos menus do mod é independente e fica em **Menus Peaceful → Language**.

- **Peaceful Wrapped** e **Performance Center** usam os dados locais coletados a partir desta atualização. FPS é a média de quadros de HUD observados, RAM é o pico de heap Java amostrado, e falhas vêm dos arquivos de crash da instância. O uso do F1 pode reduzir a contagem de quadros. Os registros ficam em config/peaceful-stats.tsv.
- **Replay Gallery** lê screenshots, clips e replays na instância selecionada. Aponte seu gravador para a pasta de clipes. A galeria exibe arquivos PNG, JPEG, MP4 e WebM compatíveis com o Electron e não grava partidas.
- **Live Wallpaper** usa vídeo local MP4 ou WebM em loop e sem áudio. Mantenha o arquivo no mesmo caminho. Clique em Original para voltar ao fundo padrão.
- **Cloud Sync** exporta ou importa o perfil da versão pela pasta escolhida. Use uma pasta sincronizada pelo OneDrive, Google Drive ou Dropbox e repita a importação no outro computador. Nenhuma conta de nuvem foi conectada automaticamente. A transferência inclui peaceful.txt e peaceful-guarda.txt. Antes de importar, faça backup das configurações.
- A **galeria de perfis** permite buscar, colar, guardar e copiar códigos PAZ1. O catálogo remoto e as atualizações online exigem um repositório configurado no build. O pacote local mantém a configuração original sem repositório. **Update Center** exibe os destaques locais.
- **Smart Repair** abre o diagnóstico e pede uma ação separada para o reparo. A estrela nos cartões de servidor coloca os favoritos no topo. Clique com o botão direito no cartão para personalizar o nome e a cor, sem alterar o endereço de conexão.

## Verificação do código

Na raiz do projeto, execute node teste_plus.js, node teste_idiomas.js, node teste_studio.js, node teste_inicio.js, node teste_diagnostico.js e python -X utf8 test_versions.py. Para verificar os JARs compilados na pasta saida, execute python check_jars.py e python -X utf8 qa/check_modules.py com JDK 21. O fluxo .github/workflows/launcher.yml contém a matriz de compilação.

A auditoria verifica o cadastro, nomes, descrições, ativação, opções, escalas dos controles deslizantes, ícones e referências de código. Isola o envio de notificações para testar a lógica sem abrir o jogo. Não equivale a um teste de cada efeito no servidor.

### Testes de combate no mundo de demonstração

No Windows com JDK 21 e os arquivos de jogo do Peaceful já baixados, execute este comando em PowerShell a partir da pasta do código. Cada execução abre o Minecraft com jogadores simulados, cria uma pasta temporária própria, registra imagens em screenshots e fecha o jogo ao terminar.

```powershell
python qa/demo/run.py plus "$env:APPDATA/peaceful-client/game" saida/peaceful-1.19.2.jar
python qa/demo/run.py combat "$env:APPDATA/peaceful-client/game" saida/peaceful-1.19.2.jar
python qa/demo/run.py legacy "$env:APPDATA/peaceful-client/game" saida/peaceful-1.19.2.jar
python qa/demo/run.py modern "$env:APPDATA/peaceful-client/game" saida/peaceful-1.21.1.jar
```

O caso plus confere o benchmark e o crédito de abates com troca de alvo. O caso combat verifica a troca de alvo, o tempo do painel e a contagem de mortes repetidas. O caso legacy simula um aviso de dano com dois possíveis agressores e depois com um único agressor. O caso modern envia pacotes simulados de dano ao cliente. As classes de teste ficam fora dos JARs distribuídos.

Para validar os pontos de renderização do Item Physics, use python qa/verify_drop.py seguido do caminho de GRADLE_USER_HOME contendo os caches do Fabric Loom das 22 versões.
