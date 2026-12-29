# Verificações da 13d.45

## Resultados locais

- python test_versions.py adaptou as 22 versões em cópias. Foram verificados catálogo, classes, opções, máscaras e pontos específicos dos adaptadores. A análise sintática com JavacTask.parse percorreu 1.172 arquivos sem diagnósticos. Não resolve referências a bibliotecas, mapeamentos ou mixins.
- JShell com a lógica isolada do enum, sem Fabric, verificou 1.605 posições, restauração dos padrões e alternância de ícone. Foram verificadas 3.010 amostras das poses em Echo, incluindo valores finitos e escala.
- O teste de Ui.smooth contou invocações de fill na 13d.44 e drawTexture na 13d.45 com um contexto simulado em escala 2. Em cada caso, apenas uma forma, sem texto ou ícones. Os números não são FPS, tempo de quadro ou chamadas efetivas à GPU.

| Forma | Dimensões | Alfa | Antes | Agora |
|---|---|---|---|---|
| Cartão | 87 × 64 | 12 | 195 | 1 |
| Círculo | 26 × 26 | 255 | 259 | 1 |
| Botão | 98 × 20 | 216 | 199 | 1 |
| Painel | 396 × 240 | 216 | 299 | 1 |

## Testes pendentes no jogo

1. Começar pela 1.21.1, mesma posição do jogador, escala 2, distância, FPS máximo, módulos e VSync iguais. Após aquecimento, registrar 30 segundos de jogo, Click GUI, ESC, Opções, Servidores e Armas. Comparar FPS médio e 1% low com a versão anterior. Conferir também GUI 3 e 4, bordas, transparência e transição em todas as famílias de versões.
2. Testar arrastar, setas, perfil antigo, restauração e reinicialização. Testar espada normal e personalizada, mão secundária e itens não afetados. Conferir o alinhamento dos HUDs ao ligar e desligar Ícone.
3. Testar os dez estilos com Testar no mundo e um abate real. Conferir se não há corpo duplicado, se a cópia usa a skin certa, e se um totem ou simples desconexão não dispara o efeito. Conferir saída do mundo e troca de servidor.
