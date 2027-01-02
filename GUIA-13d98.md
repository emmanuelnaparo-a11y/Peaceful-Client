# Peaceful 13d.98

## Client

Use o Click GUI para ligar os módulos. Todos os 11 começam desligados. O Profile existente continua responsável pelas configurações.

- **HUD** — Abates estima as mortes do último alvo atingido em até cinco segundos. A contagem é local e pode incluir abates de terceiros. Dynamic Island mostra avisos curtos ao alternar módulos e ao contar abates.
- **Spotify HUD** — Usa a sessão de mídia do Windows por PowerShell, prioriza o Spotify e tenta outra sessão se necessário. Ative, inicie a reprodução e abra os ajustes do módulo para voltar, pausar ou avançar. A capa depende do aplicativo. Se o Windows bloquear a integração, a mídia pode ficar indisponível.
- **PvP** — Hit Particles acompanha o ataque. Damage Numbers observa a queda de vida e absorção por até 480 ms. Servidores que escondem os valores ou outras fontes de dano podem afetar o resultado.
- **Visual** — Jump Circle marca o salto. Hotbar Animations move o indicador sob o slot selecionado. Motion Blur aplica desfoque direcional ao girar a câmera e pode reduzir FPS. A partir de 1.21.6, o shader arredonda a saturação para a dezena mais próxima.
- **Cape Studio** — Escolha preta, branca ou personalizada. Na pasta aberta pelo módulo, coloque cape.png em 64 × 32 ou múltiplo proporcional até 1024 × 512 e recarregue. Confira em terceira pessoa com capas habilitadas. Só aparece localmente.
- **Streamer Mode** — Oculta servidor, coordenadas, mídia e dados do menu de pausa do Peaceful. O nome do alvo é opcional. Não cobre chat, lista de jogadores, placar do servidor, outros mods ou gravações externas.
- **FPS Graph** — Mostra tempo por quadro e pico em milissegundos nas últimas 80 amostras. Quanto menor o pico, melhor.

## Launcher

Em Ajustes → Recursos, selecione Original, Aurora, Brasa ou Noite. A abertura original foi mantida. A memória automática estima a RAM com base na memória física, memória livre e quantidade de mods. A opção preserva a RAM salva.

O backup automático é opcional. Antes de jogar, guarda saves, config, options.txt e servers.dat a cada 24 h em game/automaticos/ID. Mantém as três cópias automáticas mais recentes. Para restaurar, feche o jogo, guarde uma cópia da instância atual e copie os itens desejados para game/instances/ID. Os backups podem conter endereços de servidores.

Tempo mostra o uso por servidor salvo localmente em config/peaceful-tempo.tsv a cada minuto e ao sair. O modo streamer suspende a contagem e não apaga o histórico. O singleplayer é agrupado.

Falhas sugere uma causa a partir do log. Conflitos examina metadados Fabric dos JARs ativos e compara dependências presentes. Pode deixar de identificar dependências ausentes, embutidas e aliases. Desativar cópias pede confirmação e renomeia duplicatas idênticas para .disabled. Use Mods para reativar.

A galeria lê galeria.json do repositório configurado ou os exemplos incluídos se a consulta falhar. Códigos pessoais ficam no launcher local. Copie o código PAZ1 e importe pelo Profile do Click GUI após salvar seu perfil atual. Não há upload público automático.

A atualização incremental exige uma base anterior em cache, mapa .delta.json, digest da release e suporte a intervalos HTTP. Sem isso, baixa o instalador completo.

## Validação

Foram geradas 22 árvores de código com 63 armas cada. A análise sintática de 1.751 arquivos Java não resolve dependências, tipos nem mixins em execução. Passaram teste_inicio.js, teste_diagnostico.js e teste98.js. O teste de ping em teste_launcher.js foi bloqueado por EACCES na conexão local. Os testes da atualização usam dados simulados. Não houve compilação, publicação nem execução no Minecraft ou Electron. Verifique também login, FPS, mídia, temas, capas e troca de versões no Windows. Alguns diagnósticos ainda estão em português.

Para compilar, envie o conteúdo do ZIP GitHub com .github na raiz. Execute o workflow de 22 mods e launcher. O empacotamento depende da aprovação dos 22 JARs por check_jars.py.