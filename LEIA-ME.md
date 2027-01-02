## 13d.110 • Wallpaper e mods locais

Use apenas source/. Fotos usam encaixe integral por padrão. Preserve a opção de corte e os botões de importação de JAR em Editar e Mods. A fonte Java não mudou. Confira 00-LEIA-PRIMEIRO.txt.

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

# Peaceful 13d.47b

Extraia a source na raiz do repositório, mantendo .github/workflows, main.js, versions.json, mod/ e package.json lado a lado. Inclua a pasta oculta .github no commit e substitua os workflows antigos. Para as armas antigas, mescle o conteúdo de armas-peaceful.zip antes do push e preserve os arquivos nova_*.

No GitHub Actions use **Peaceful - 22 mods e launcher**. O push já dispara o fluxo. O comando gradle build isolado em mod/ ainda tem 1.21.1 como padrão.

Após sucesso, baixe peaceful-todas (22 JARs e índice) e PeacefulClient-Windows (portátil e instalador). Cada instância usa só o JAR da sua versão. Se uma versão falhar, abra o primeiro passo vermelho de mod nessa versão e copie a mensagem de erro. Os artefatos mod-* são intermediários. Os diagnósticos manuais não geram o pacote final.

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

## Testes do guarda-roupa

Na raiz da source, execute `python teste_guarda.py` com JDK 21 e JShell no PATH. O teste usa trechos Java da source, uma pasta temporária e o catálogo incluído. Depois execute `python conferir_armas.py` com Pillow e `python test_versions.py`. O diagnóstico manual do GitHub também executa o teste de guarda-roupa. A compilação completa continua em Peaceful - 22 mods e launcher.

Para validar no Minecraft, abra Shift direito → Armas. Pesquise Rita, faça uma busca sem resultados e apague o último caractere. Marque a estrela, equipe a ferramenta e reabra o jogo para verificar a persistência. Confira também o último cartão com a grade rolada nas escalas 2, 3 e 4, a arma em primeira e terceira pessoa, inventário, hotbar, chão, arco em uso e besta carregada.

## Histórico

13d.45 — correções solicitadas, sem avançar as outras etapas.

- O jogador mostrou no Minecraft 1.21.1 cerca de 420 FPS no jogo, 15 no Click GUI e 21 no ESC. Manter a aparência. Ui usa máscaras de cantos transparentes geradas por gerar_mascaras.py e registradas em Curvas.java. Nunca excluir curvas.png nem seu mcmeta. ClickGui guarda listas e posições das opções, Wardrobe guarda filtros. Foram mantidos desfoque, transições, cores e dock.
- Viewmodel tem controles arrastáveis de posição em centésimos, escala 10–250%, rotação de -180° a 180° e altura da espada de 1–100% em primeira pessoa. Padrão 100%. Após escolher um controle, setas esquerda e direita refinam. Os valores antigos continuam nos primeiros índices das opções. Não confundir size do Viewmodel com m.scale do HUD.
- Nos HUDs de texto, Ícone começa desligado. Há opção por módulo. Poções também permite desligar seus ícones. Os itens de armadura e a skin do Target HUD são conteúdo do módulo, e os ícones de navegação do Click GUI continuam.
- Kill Effect usa o último alvo atacado em até 5 segundos, status de morte ou vida zerada. Echo desenha uma cópia visual da skin com seis partes, sem equipamentos, sem manipular entidade real. O abismo puxa para baixo e não tem o boneco preto. A prévia usa a skin local. Os dez estilos têm movimento próprio. Servidores que removem o alvo sem avisar a morte podem não ativar o efeito. A identificação do autor do abate é aproximada. Não adicionar áudio aos efeitos. O script gerar_fx.py agora escreve Fx-base.java.txt para não sobrescrever os ajustes manuais.
- Testes isolados e de adaptação passaram. Ainda não houve build desta versão, medição real de FPS ou validação do comportamento em servidor. Ver TESTES-13d45.md.
## Online

Em online/wrangler.toml falta o identificador verdadeiro de D1. Para um banco novo aplique online/schema.sql. Se já há uma tabela users, confira as colunas nick e servidor antes de migrar, pois CREATE TABLE IF NOT EXISTS não altera tabelas existentes. Após a publicação, coloque a URL HTTPS do Worker no arquivo config/peaceful-online.txt de cada instância. Não coloque tokens no arquivo. Abra Amigos nas duas contas e use o nick para enviar o pedido. Para entrar, a outra pessoa deve aceitar o pedido e ativar Mostrar meu servidor. O status pode levar até 150 segundos para expirar após desconexão.

A lista das 63 armas está em ARMAS.md. A source já inclui os arquivos gerados. A pasta armas/novas.zip do pacote completo é necessária apenas para repetir a importação.
