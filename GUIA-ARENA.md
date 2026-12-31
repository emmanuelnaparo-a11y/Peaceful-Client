# Peaceful • Combate e inventário

## Edit HUD
Arraste a bolinha branca do canto para ajustar cada HUD de 50% a 200%. Durante o arraste, a bolinha muda de cor e mostra a porcentagem. Para mover, arraste o corpo do HUD. Ctrl+Z desfaz o último ajuste e Concluir salva. Placar, barra de chefe e efeitos também têm controle de tamanho.

Para ajustar um módulo desligado, abra as configurações dele e escolha **Ajustar no editor de HUD**. Ele fica visível para edição sem ser ativado. Ao ligá-lo mais tarde, o tamanho escolhido já estará salvo.

## Visual
**Outline NStuff** segue a silhueta em primeira pessoa, inclusive em itens 3D. A cor pode ser RGB ou Rainbow. Deixe Só encantados desligado para todos os itens. O efeito usa a profundidade das mãos em conjunto. Se uma das mãos estiver encantada, a outra também pode receber a borda. Partes do braço também podem entrar na silhueta. Shaders que alteram a profundidade podem interferir.

**Cor de dano (Hit Color)** tem RGB, Rainbow e opacidade com prévia. Para a cor personalizada, selecione RGB e desligue Rainbow.

**Inventory Animations** anima a abertura de inventários e contêineres com Zoom, Slide ou Bounce. A duração varia de 80 a 400 ms.

**HUD** usa texto branco por padrão. Para colorir os indicadores juntos, ative Temas e escolha Rainbow. Capas, ícones e elementos de contraste mantêm cores próprias.

**Spotify HUD** mostra capa, título, artista e progresso. Com uma faixa ativa, abra o chat para clicar em −, anterior, reproduzir ou pausar, próxima e +. Também há atalhos nas configurações do módulo. Cada clique ajusta o volume do aplicativo Spotify em cinco pontos no mixer do dispositivo padrão do Windows. O navegador e o volume geral do computador ficam intactos.

## GPU e FPS
No launcher, abra Configurações → Jogo. As duas opções são independentes e começam desligadas. Ative e reinicie o Minecraft para aplicar. Para começar, teste 60 FPS e ajuste conforme a fluidez.

- **Limite de FPS** permite escolher de 30 a 240 FPS. Se o jogo ou o módulo Limite de FPS já limitar mais, o menor teto ativo prevalece.
- **Meta de GPU 3D** permite escolher de 20% a 95%. O Windows informa o uso do motor 3D do processo do Minecraft. A cada amostra, o client ajusta o teto de FPS. A meta é aproximada e o teto adaptativo não desce de 30 FPS. Sem leitura, o teto de segurança é de 60 FPS. Gravação de vídeo, Discord, navegador e outros processos também podem elevar o total exibido pelo Gerenciador de Tarefas.

## Combate

**Damage Numbers** mostra as variações de vida que o servidor informa para jogadores próximos (até 24 blocos) e criaturas atingidas. O sinal + indica cura e o sinal − indica perda. A cor da perda depende da vida restante. Acima de 65% fica verde, acima de 25% até 65% fica amarelo e até 25% fica vermelho. Ajuste as quatro cores, unidade, estilo, duração e tamanho na prévia. Absorção temporária fica fora da conta. O indicador inclui dano causado por terceiros e não atribui abates.

**Temas → RGB global** sincroniza as cores dos HUDs e efeitos visuais, com prioridade sobre cores locais. A opção de cor Rainbow também ativa a sincronização. Para voltar às cores individuais, desligue Temas ou desative RGB global e escolha uma cor fixa. Imagens e ícones originais preservam suas cores.

**Wallpaper Engine** fica em Configurações → Recursos. Escolha uma imagem, GIF, MP4 ou WebM local. Mantenha o arquivo na mesma pasta. Vídeos ficam sem áudio e pausam quando o launcher perde o foco. Original remove a seleção.

**Jump Circle** tem Nova, Orbit, Lotus e Pulse, controle de raio e Rainbow. A prévia fica nos ajustes.

## Jogo
**ShulkerBox Tips** mostra até 27 espaços ao passar o mouse na shulker do inventário. Depende dos dados que o servidor envia ao cliente.

## PvP
- Hit Particles oferece Spark, Star, Heart, Ring, Comet e Snow, de 1 a 96 partículas e tamanho de 30% a 350%. Valores altos podem reduzir o FPS.
- Hit Marker oferece X, Plus, Diamond, Ring, Brackets e Star. A escala varia entre 50% e 220%.
- Hit Sound tem mais oito opções dos blocos musicais do Minecraft. Use os botões de teste nos ajustes.
- Pop Tweaks mostra o tamanho relativo e a posição do totem. Em 0% a prévia fica vazia.
- Kill Effect passa a ser desenhado depois dos blocos translúcidos. A opção Testar no mundo permite visualizar o efeito.
- Os abates de jogadores só entram nas estatísticas se o servidor identificar o autor em mensagem reconhecida para um alvo recente. Servidores sem anúncio ou com formatos próprios podem deixar de contar abates legítimos. As estatísticas anteriores foram preservadas.
- Revenge, Rival Counter, Victory Banner e Kill Milestones estão desativados e fora do menu. Seus identificadores foram reservados para manter os perfis antigos compatíveis.
