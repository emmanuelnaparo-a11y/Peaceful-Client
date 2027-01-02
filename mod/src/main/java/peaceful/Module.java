package peaceful;

import java.util.LinkedHashMap;
import java.util.Map;

public enum Module {
    FPS("FPS", "HUD", "Quadros por segundo", true, 0, 0),
    PING("Ping", "HUD", "Latência do servidor", true, 0, .07f),
    STREAKS("Streaks", "PvP", "Sequência de abates estimados", true, 0, .02f),
    KILLFEED("Combat HUD", "PvP", "Mostra seu adversário ao dar ou receber um golpe", true, 1, .02f),
    CPS("CPS", "PvP", "Cliques por segundo", true, 0, .14f),
    COORDS("Coordenadas", "HUD", "Sua posição X Y Z", false, 0, .21f),
    CLOCK("Relógio", "HUD", "Hora do computador", false, 1, 0),
    DATE("Data", "HUD", "Data de hoje", false, 1, .07f),
    MEMORY("Memória", "HUD", "RAM usada pelo Java", false, 1, .14f),
    SERVER("Servidor", "HUD", "Endereço conectado", false, 1, .21f),
    SERVERNAME("Nome do servidor", "HUD", "Nome salvo na lista", false, 1, .28f),
    PLAYERS("Jogadores", "HUD", "Quantos estão online", false, 1, .35f),
    PLAYTIME("Tempo de jogo", "HUD", "Desde que abriu", false, 1, .42f),
    SPEED("Velocidade", "HUD", "Quão rápido você anda", false, 1, .49f),
    GAMETIME("Hora no jogo", "HUD", "Dia e hora do mundo", false, 1, .62f),
    WAYPOINTS("Waypoints", "HUD", "B marca, agachado+B apaga", false, 0, .3f),
    KEYS("Teclas", "PvP", "W A S D, espaço e mouse", false, 0, .75f),
    REACH("Distância do golpe", "PvP", "Alcance do último ataque", false, 0, .42f),
    ARMOR("Armadura", "PvP", "Durabilidade das peças", false, 1, .75f),
    ARMORWARN("Aviso de armadura", "PvP", "Avisa quando vai quebrar", false, .5f, .2f),
    COOLDOWN("Recarga de ataque", "PvP", "Força do próximo golpe", false, .5f, .58f),
    POTIONS("Efeitos de poção", "PvP", "Nível e tempo", false, 1, .55f),
    TARGET("Target HUD", "PvP", "Vida do último alvo", false, .65f, .55f),
    ITEMS("Contador de itens", "PvP", "Totens, maçãs, pérolas e flechas", false, 0, .55f),
    COMBO("Combo", "PvP", "Golpes seguidos sem levar dano", false, .5f, .68f),
    RIVAL("Rival Counter", "PvP", "Placar contra o último rival", false, 0f, 0.23f),
    REVENGE("Revenge", "PvP", "Vingança contra o último rival", false, 0.5f, 0.278f),
    RECAP("Combat Recap", "PvP", "Resumo do duelo estimado", false, 0f, 0.326f),
    TRACKER("Totem Tracker", "PvP", "Totens usados pelo alvo", false, 1f, 0.374f),
    VICTORY("Victory Banner", "PvP", "Vitória no duelo", false, 0.5f, 0.422f),
    MILESTONE("Kill Milestones", "PvP", "A cada cinco abates seguidos", false, 0.5f, 0.47f),
    COMBOTIME("Combo Timer", "PvP", "Duração do combo atual", false, 0f, 0.518f),
    LASTDEATH("Death Recap", "PvP", "Última derrota após renascer", false, 0.5f, 0.566f),
    PEARL("Pearl Timer", "PvP", "Recarga da pérola", false, 0f, 0.614f),
    WATERMARK("Watermark", "HUD", "Marca e nome do jogador", false, 1f, 0.662f),
    HISTORY("Notification Center", "HUD", "Últimos três avisos", false, 0f, 0.71f),
    ONLINE("Online Peaceful", "Jogo", "Contador de usuários", false, 0, 0),
    THEMES("Temas", "Visual", "Cor dos menus, HUD e inventário", false, 0, 0),
    MENUS("Menus Peaceful", "Visual", "Menus novos do jogo", true, 0, 0),
    TARGETRING("Target Ring", "PvP", "Destaca quem você acertou", false, 0, 0),
    KILLFX("Kill Effect", "PvP", "Efeito no seu abate", false, 0, 0),
    HITSOUND("Hit Sound", "PvP", "Som ao acertar", false, 0, 0),
    POPTWEAKS("Pop Tweaks", "PvP", "Animação do totem na tela", false, 0, 0),
    FREELOOK("Freelook", "PvP", "Segure Alt para olhar", false, 0, 0),
    SPRINT("Auto Sprint", "Jogo", "Corre sem segurar a tecla", false, 0, .9f),
    SNEAK("Auto Agachar", "Jogo", "Fica agachado", false, .2f, .9f),
    TSNEAK("Alternar agachar", "Jogo", "Um toque liga e desliga", false, .4f, .9f),
    TSPRINT("Alternar correr", "Jogo", "Um toque liga e desliga", false, .6f, .9f),
    ZOOM("Zoom", "Jogo", "Segure C para aproximar", false, 0, 0),
    BRIGHT("Brilho total", "Jogo", "Enxergue no escuro", false, 0, 0),
    RENDERDIST("Distância de render", "FPS", "Chunks visíveis", false, 0, 0),
    SIMDIST("Simulação", "FPS", "Chunks ativos", false, 0, 0),
    MAXFPS("Limite de FPS", "FPS", "FPS máximo", false, 0, 0),
    NOVSYNC("Sem VSync", "FPS", "Sem sincronia vertical", false, 0, 0),
    NOAO("Sem luz suave", "FPS", "Iluminação simples", false, 0, 0),
    NOSHADOWS("Sem sombras", "FPS", "Sombras de entidades", false, 0, 0),
    NOFABULOUS("Transparência simples", "FPS", "Sem transparência avançada", false, 0, 0),
    MINIMAL("Modo minimalista", "Visual", "Menos partículas", false, 0, 0),
    FOV("FOV", "Visual", "Campo de visão fixo", false, 0, 0),
    LOWFIRE("Low Fire", "Visual", "Fogo mais baixo", false, 0, 0),
    LOWSHIELD("Low Shield", "Visual", "Escudo mais baixo", false, 0, 0),
    VIEWMODEL("Viewmodel", "Visual", "Posição das mãos", false, 0, 0),
    CROSSHAIR("Mira", "Visual", "Mira personalizada", false, 0, 0),
    STRETCH("Esticada", "Visual", "Imagem esticada", false, 0, 0),
    NOTILT("Damage Tilt", "Visual", "Sem inclinar no dano", false, 0, 0),
    NOBOB("Sem balanço", "Visual", "Câmera firme", false, 0, 0),
    NOFOVFX("Sem efeito de FOV", "Visual", "FOV estável", false, 0, 0),
    NOVIGNETTE("Sem vinheta", "Visual", "Sem bordas escuras", false, 0, 0),
    NODISTORT("Sem distorção", "Visual", "Náusea e portal", false, 0, 0),
    NODARKPULSE("Sem pulso escuro", "Visual", "Efeito Darkness", false, 0, 0),
    NOGLINT("Sem brilho", "Visual", "Itens encantados", false, 0, 0),
    NOLIGHTNING("Sem clarão", "Visual", "Céu não pisca", false, 0, 0),
    NOBLUR("Sem desfoque", "Visual", "Menu nítido", false, 0, 0),
    LESSDEBUG("Debug reduzido", "Visual", "F3 essencial", false, 0, 0),
    NOTEXTBG("Texto sem fundo", "Visual", "Mantém o do chat", false, 0, 0),
    NOSCORE("Esconder placar", "Visual", "Sem scoreboard", false, 0, 0),
    NOBOSSBAR("Esconder bossbar", "Visual", "Sem barra de chefe", false, 0, 0),
    NOEFFECTICONS("Esconder efeitos", "Visual", "Sem ícones no topo", false, 0, 0),
    HURTCOLOR("Cor de dano", "Visual", "Flash de quem apanha", false, 0, 0),
    SATURATION("Color Saturation", "Visual", "Saturação do mundo", false, 0, 0),
    HITBOX("HITBOX", "Visual", "Caixas de colisão", false, 0, 0),
    BLOCKOUTLINE("Contorno de bloco", "Visual", "Destaca o bloco mirado", false, 0, 0),
    KILLSOUND("Kill Sound", "PvP", "Som quando seu alvo morre", false, 0, 0),
    KILLCOUNT("Abates", "HUD", "Abates confirmados nesta sessão", false, .5f, .08f),
    MEDIA("Spotify HUD", "HUD", "Mídia do Windows", false, .5f, .17f),
    ISLAND("Dynamic Island", "HUD", "Avisos animados", false, 0, 0),
    FRAMES("FPS Graph", "FPS", "Tempo por quadro", false, 0, 0),
    SMOOTHSLOT("Hotbar Animations", "Visual", "Seleção animada", false, 0, 0),
    STREAMER("Streamer Mode", "Visual", "Ocultar dados do Peaceful", false, 0, 0),
    JUMPCIRCLE("Jump Circle", "Visual", "Anel no salto", false, 0, 0),
    HITSPARK("Hit Particles", "PvP", "Partículas ao atacar", false, 0, 0),
    DAMAGENUM("Damage Numbers", "PvP", "Variação da vida do alvo", false, 0, 0),
    MOTION("Motion Blur", "Visual", "Desfoque ao girar a câmera", false, 0, 0),
    DIRECTION("Damage Compass", "PvP", "Direção do último agressor", false, 0f, 0.23f),
    MARKER("Hit Marker", "PvP", "Marca ao detectar dano", false, 0.5f, 0.278f),
    CINEMA("Kill Cinematic", "Visual", "Barras de cinema após abate", false, 0f, 0.326f),
    TRAIL("Sword Trails", "Visual", "Rastro ao atacar com espada", false, 1f, 0.374f),
    SKY("Custom Sky", "Visual", "Estrelas ao redor do jogador", false, 0.5f, 0.422f),
    HALO("Auréola Neon", "Visual", "Anel de luz sobre a cabeça", false, 0, 0),
    CRYSTALWINGS("Asas de Cristal", "Visual", "Asas de luz que batem nas costas", false, 0, 0),
    AURA("Aura", "Visual", "Partículas ao redor do corpo", false, 0.5f, 0.47f),
    STEPS("Footsteps", "Visual", "Rastros ao caminhar", false, 0f, 0.518f),
    WEATHER("Custom Weather", "Visual", "Neve ou pétalas locais", false, 0.5f, 0.566f),
    WINGS("Custom Elytra", "Visual", "Textura local da elytra", false, 0f, 0.614f),
    LIFE("Health Vignette", "Visual", "Bordas de vida baixa", false, 1f, 0.662f),
    DESIGN("HUD Studio", "HUD", "Tema, fonte e animação", false, 0f, 0.71f),
    AUTOHUD("HUD Profiles", "HUD", "Layout automático por servidor", false, 1f, 0.758f),
    PHYSICS("Item Physics", "Visual", "Giro no ar e repouso no chão", false, 0,0),
    HANDGLOW("Hand Glow", "Visual", "Brilho nas mãos em primeira pessoa e F5", false, 0,0),
    GLINT("Custom Glint", "Visual", "Cor e animação do encantamento", false, 0,0),
    INVANIM("Inventory Animations", "Visual", "Abertura de inventários e baús", false, 0,0),
    INVPHOTO("Custom Inventory", "Visual", "Fundo do inventário com foto", false, 0,0),
    BAG("Inventory HUD", "HUD", "Mochila na tela", false, 1,.62f),
    PVPSTATS("Combat Statistics", "PvP", "Desempenho de combate na sessão", false, 0,.39f),
    TAG("Combat Tag", "PvP", "Tempo desde o último golpe PvP", false, .5f,.15f),
    ANNOUNCE("Kill Announcer", "PvP", "Avisos de abates rápidos", false, 0,0),
    FOCUS("Combat Mode", "PvP", "Simplifica o HUD em combate", false, 0,0),
    BENCH("FPS Benchmark", "FPS", "Meça e compare o desempenho", false, 1,.32f),
    NSTUFF("Outline NStuff","Visual","Contorno dos itens nas mãos",false,0,0),
    SHULKERTIPS("ShulkerBox Tips","Jogo","Conteúdo da shulker ao apontar",false,0,0),
    CAPESTUDIO("Cape Studio", "Visual", "Capa local em terceira pessoa", false, 0, 0);

    public record Opt(String key, String label, String[] values) {}

    public final String title, category, about;
    private final boolean defOn;
    private final float defX, defY;
    public boolean on, fav;
    public int scale = 100, hotkey = 0;
    public float px, py;
    final Map<String, Opt> options = new LinkedHashMap<>();
    final Map<String, Integer> values = new LinkedHashMap<>();

    Module(String title, String category, String about, boolean on, float x, float y) {
        this.title = title; this.category = category; this.about = about; this.on = defOn = on;
        px = defX = x; py = defY = y;
    }

    static {
        String[] yes = {"sim", "não"}, no = {"não", "sim"};
        for (Module m : values()) {
            if (m.isHud() && m!=BAG && m!=KEYS && m!=TARGET && m!=ARMOR && m!=ITEMS && m!=STREAKS && m!=KILLFEED && m!=HISTORY && m!=RECAP && m!=LASTDEATH && m!=COOLDOWN) m.opt("badge","Ícone",no);
            if (m.isHud()) { m.opt("bg", "Fundo", "50%", "75%", "25%", "0%"); m.opt("border", "Borda", no); m.opt("shadow", "Sombra do texto", yes); }
            if (m == TARGETRING) m.opt("estilo", "Estilo", "bolinha", "trio", "atomo", "sobe", "vagalumes", "orbita", "anel", "quadrado", "losango", "espiral");
            if (m == THEMES) { m.opt("globalRGB","RGB global",no); m.opt("cor", "Cor", "rainbow", "branco", "vermelho", "laranja", "amarelo", "verde", "ciano", "azul", "roxo", "rosa", "minha"); m.axis("hue", "Minha cor", 0, 359, 210); m.axis("forca", "Força da cor", 20, 100, 65); m.opt("inv", "Inventário", "suave", "escuro", "original", "azul", "roxo", "verde"); }
            if (m == TARGETRING) m.opt("cor", "Cor", "rainbow", "branco", "vermelho", "laranja", "amarelo", "verde", "ciano", "azul", "roxo", "rosa");
            if (m == KILLFX) m.opt("estilo", "Estilo", "abismo", "raio", "petalas", "buraco", "almas", "laminas", "galaxia", "sortear", "gelo", "inferno", "glitch");
            if (m == KILLFX) { m.opt("tam", "Tamanho", "100%", "125%", "150%", "75%"); m.opt("dur", "Duração", "normal", "longa", "curta"); m.opt("players", "Só em jogadores", no); }
            if (m == TARGETRING) { m.opt("esp", "Espessura", "100%", "150%", "60%"); m.opt("op", "Opacidade", "100%", "70%", "40%"); m.opt("vel", "Velocidade", "100%", "150%", "50%"); m.opt("glow", "Brilho", yes); }
            if (m == HITSOUND) {
                m.opt("som", "Acerto", "cristal", "sino", "pop", "madeira", "lamina", "bolha", "synth", "taiko", "proprio","Bell","Chime","Flute","Harp","Pling","Snare","Bass","Cowbell");
                m.opt("crit", "Crítico", "sino", "cristal", "pop", "madeira", "lamina", "bolha", "synth", "taiko", "proprio","Bell","Chime","Flute","Harp","Pling","Snare","Bass","Cowbell");
                m.opt("abate", "Abate", "taiko", "cristal", "sino", "pop", "madeira", "lamina", "bolha", "synth", "proprio","Bell","Chime","Flute","Harp","Pling","Snare","Bass","Cowbell");
                m.opt("vol", "Volume", "80%", "100%", "60%", "40%"); m.opt("tom", "Tom", "normal", "grave", "agudo"); m.opt("var", "Variar o tom", yes);
            }
            if (m == MENUS) { m.opt("idioma", "Idioma · Language", "English", "Español", "Português"); m.opt("painel", "Opacidade do Click GUI", "75%", "90%", "100%", "55%"); m.opt("escuro", "Escurecer o jogo", "médio", "forte", "leve"); }
            switch (m) {
                case FPS, PING, COORDS, MEMORY, PLAYERS, REACH, CPS, SERVER, SERVERNAME, SPEED, COMBO -> m.opt("label", "Rótulo", yes);
                default -> {}
            }
            switch (m) {
                case COORDS -> { m.opt("dir", "Direção", no); m.opt("biome", "Bioma", no); m.opt("column", "Coluna", no); m.opt("dec", "Casas decimais", "0", "1", "2"); }
                case SPEED -> { m.opt("unit", "Unidade", "blocos/s", "km/h"); m.opt("vert", "Contar subida e queda", no); }
                case GAMETIME -> { m.opt("dia", "Mostrar o dia", yes); m.opt("h", "Formato", "24h", "12h"); }
                case ITEMS -> { m.opt("totem", "Totens", yes); m.opt("maca", "Maçãs douradas", yes); m.opt("perola", "Pérolas", yes); m.opt("flecha", "Flechas", yes); }
                case COMBO -> m.opt("time", "Zera após", "3 s", "5 s", "2 s");
                case KILLFEED -> m.opt("dur", "Duração", "4 s", "2 s", "6 s", "8 s", "10 s", "15 s");
                case STREAKS -> m.opt("dur", "Duração", "4 s", "2 s", "6 s");
                case POPTWEAKS -> { m.opt("tam", "Tamanho", "50%", "25%", "75%", "100%", "0%"); m.opt("pos", "Posição", "centro", "cima", "baixo", "esquerda", "direita"); m.opt("part", "Partículas", yes); }
                case CLOCK -> { m.opt("h", "Formato", "24h", "12h"); m.opt("sec", "Segundos", no); }
                case PLAYTIME -> m.opt("fmt", "Formato", "hh:mm:ss", "minutos");
                case DATE -> m.opt("fmt", "Formato", "DD/MM", "MM/DD", "extenso");
                case MEMORY -> m.opt("unit", "Unidade", "MB", "GB", "%");
                case SERVER -> m.opt("hide", "Ocultar IP", no);
                case CPS -> m.opt("buttons", "Botões", "os dois", "esquerdo");
                case KEYS -> { m.opt("mouse", "Mouse", yes); m.opt("space", "Espaço", yes); m.opt("press", "Ao pressionar", "claro", "cinza", "borda"); }
                case REACH -> m.opt("time", "Visível", "3 s", "5 s", "10 s");
                case ARMOR -> { m.opt("num", "Mostrar", "número", "%"); m.opt("dirx", "Posição", "vertical", "horizontal"); }
                case ARMORWARN -> { m.opt("limit", "Limite", "15%", "25%", "10%", "5%"); m.opt("sound", "Som", yes); m.opt("blink", "Piscar", yes); }
                case POTIONS -> { m.opt("order", "Ordem", "tempo", "nome"); m.opt("blink", "Piscar no fim", yes); }
                case TARGET -> { m.opt("time", "Visível", "3 s", "5 s", "10 s"); m.opt("hp", "Vida", yes); m.opt("arm", "Armadura e mãos", yes); m.opt("tot", "Totens", yes); m.opt("range", "Distância", yes); }
                case FREELOOK -> { m.opt("sens", "Sensibilidade", "100%", "150%", "50%"); m.opt("invert", "Inverter", no); }
                case WAYPOINTS -> { m.opt("max", "Distância máxima", "sem limite", "100 m", "500 m", "2000 m"); m.opt("meters", "Mostrar metros", yes);
                    m.opt("wtam", "Tamanho", "100%", "150%", "75%"); m.opt("wtom", "Tom", "branco", "cinza", "preto"); m.opt("wfundo", "Fundo", yes); }
                case SPRINT -> m.opt("aviso", "Indicador", yes);
                case SNEAK -> m.opt("ind", "Indicador", no);
                case TSNEAK, TSPRINT -> m.opt("ind", "Indicador", yes);
                case ZOOM -> { m.opt("level", "Nível", "4x", "6x", "8x", "2x"); m.opt("smooth", "Suave", yes); m.opt("slow", "Mira lenta", yes); }
                case BRIGHT -> m.opt("power", "Intensidade", "máxima", "média");
                case RENDERDIST -> { m.opt("n", "Chunks", "8", "12", "16", "32", "4"); }
                case SIMDIST -> { m.opt("n", "Chunks", "8", "12", "16", "32", "5"); }
                case MAXFPS -> { m.opt("n", "Máximo", "120", "60", "144", "240", "260"); }
                case MINIMAL -> { m.opt("n", "Partículas", "menos", "mínimas"); }
                case FOV -> { m.opt("n", "Graus", "90", "100", "110", "70", "30"); }
                case LOWFIRE -> { m.opt("h", "Altura", "baixo", "mínimo"); }
                case LOWSHIELD -> { m.opt("h", "Altura", "baixo", "mínimo"); }
                case VIEWMODEL -> {
                    for (String key : new String[]{"x","y","z"})
                        m.axis(key, key.equals("x") ? "Lados" : key.equals("y") ? "Altura" : "Distância", -150, 150, 0,10,20,-20,-10);
                    m.axis("size","Escala",10,250,100,80,60,120);
                    m.axis("rot","Rotação",-180,180,0,15,30,-15);
                    m.axis("flat","Altura dos itens",1,100,100);
                }
                case CROSSHAIR -> { m.opt("shape", "Formato", "cruz", "bolinha", "quadrado", "desenho"); m.opt("len", "Tamanho", "4", "6", "8", "2"); m.opt("gap", "Espaço", "0", "2", "4"); m.opt("thick", "Espessura", "1", "2", "3"); m.opt("tone", "Tom", "branco", "cinza", "preto","RGB");m.axis("red","Red",0,255,255);m.axis("green","Green",0,255,45);m.axis("blue","Blue",0,255,90);m.opt("rainbow","Rainbow",no); m.opt("out", "Contorno", "sim", "não"); m.opt("dot", "Ponto", "não", "sim"); }
                case STRETCH -> { m.opt("r", "Proporção", "4:3", "5:4", "16:10"); }
                case NOTILT -> { m.opt("n", "Intensidade", "0%", "25%", "50%"); }
                case NODISTORT -> { m.opt("n", "Intensidade", "0%", "25%", "50%"); }
                case NODARKPULSE -> { m.opt("n", "Intensidade", "0%", "25%", "50%"); }
                case HURTCOLOR -> { m.opt("tone", "Tom", "branco", "cinza", "preto","RGB");m.axis("red","Red",0,255,255);m.axis("green","Green",0,255,45);m.axis("blue","Blue",0,255,90);m.opt("rainbow","Rainbow",no); m.opt("alpha", "Opacidade", "50%", "70%", "30%"); }
                case KILLCOUNT -> {m.opt("players","Jogadores",yes);}
                case MEDIA -> m.opt("artist","Artista",yes);
                case ISLAND -> m.opt("time","Duração","3 s","2 s","5 s");
                case FRAMES -> m.opt("side","Posição","alto","baixo");
                case SMOOTHSLOT -> {m.opt("rainbow","Rainbow",no);m.opt("duration","Duração","140 ms","80 ms","220 ms","350 ms");m.opt("look","Estilo","Frame","Line","Glow");m.axis("hue","Minha cor",0,359,205);}
                case PHYSICS -> m.opt("spin","Velocidade","100%","50%","150%","200%");
                case HANDGLOW -> {
                    m.opt("style","Estilo","Neon","Plasma","Aurora","Inferno","Pulse","Spark");
                    m.opt("palette","Cor","Cyan / Pink","Lime","Ice","Violet","Rainbow","Custom");
                    m.axis("hue","Minha cor",0,359,105);
                    m.axis("hue2","Segunda cor",0,359,178);
                    m.axis("power","Intensidade","%",20,220,115);
                    m.axis("radius","Tamanho","%",50,200,115);
                    m.axis("speed","Velocidade","%",0,200,100);
                    m.opt("first","Primeira pessoa",yes);
                    m.opt("third","Terceira pessoa",yes);
                    m.opt("items","Com item na mão",yes);
                    m.opt("side","Mãos","Ambas","Direita","Esquerda");
                }
                case GLINT -> {m.axis("hue","Minha cor",0,359,282);m.opt("speed","Velocidade","100%","150%","200%");m.opt("power","Intensidade","100%","60%","140%");m.opt("rainbow","Rainbow",no);}
                case INVANIM -> {m.opt("look","Estilo","Zoom","Slide","Bounce");m.axis("duration","Duração"," ms",80,400,180);}
                case INVPHOTO -> {m.opt("chest","Foto dos baús",no);m.opt("photo","Foto",yes);m.opt("opacity","Opacidade","85%","100%","65%","40%","20%");m.opt("mix","Força da foto","65%","35%","85%","100%");m.opt("border","Borda",yes);m.axis("hue","Minha cor",0,359,210);}
                case BAG -> {m.opt("bar","Hotbar",no);m.opt("count","Quantidade",yes);m.opt("empty","Espaços vazios",yes);}
                case PVPSTATS -> m.opt("detail","Detalhes",yes);
                case TAG -> m.opt("time","Duração","15 s","10 s","20 s","25 s","30 s","60 s");
                case ANNOUNCE -> {m.opt("window","Intervalo","5 s","3 s","8 s","10 s");m.opt("double","Double Kill","sino","cristal","taiko","synth");m.opt("triple","Triple Kill","synth","taiko","sino","cristal");m.opt("multi","Multi Kill","taiko","sino","synth","cristal");m.opt("vol","Volume","80%","40%","60%","100%");}
                case FOCUS -> {m.opt("fps","FPS / Ping",no);m.opt("bag","Inventory HUD",yes);}
                case BENCH -> m.opt("time","Duração","30 s","15 s","60 s","120 s");
                case STREAMER -> m.opt("target","Ocultar alvo",yes);
                case NSTUFF -> {m.opt("rainbow","Rainbow",no);m.axis("r","Red",0,255,0);m.axis("g","Green",0,255,255);m.axis("b","Blue",0,255,255);m.axis("width","Espessura","%",20,180,68);m.opt("ench","Só encantados",no);}
                case MARKER -> {m.opt("shape","Estilo","X","Plus","Diamond","Ring","Brackets","Star");m.axis("size","Tamanho","%",50,220,100);}
                case JUMPCIRCLE -> {m.axis("radius","Raio","%",40,220,100,75,150);m.opt("shape","Estilo","Nova","Orbit","Lotus","Pulse");m.opt("rainbow","Rainbow",yes);}
                case HITSPARK -> {m.axis("density","Partículas",1,96,14,8,24);m.axis("size","Tamanho","%",30,350,110);m.opt("shape","Estilo","Spark","Star","Heart","Ring","Comet","Snow");m.opt("rainbow","Rainbow",yes);}
                case DAMAGENUM -> {
                    m.opt("decimal","Casas decimais",yes);
                    m.opt("look","Estilo","Float","Burst","Arc");
                    m.opt("unit","Unidade","HP","Hearts");
                    m.axis("tam","Tamanho","%",60,220,110);
                    m.axis("duration","Duração"," ms",400,2000,900);
                    m.axis("hue","Vida média",0,359,48);
                    m.axis("healthy","Vida alta",0,359,103);
                    m.axis("critical","Vida baixa",0,359,355);
                    m.axis("heal","Cura",0,359,156);
                    m.opt("rainbow","Rainbow",no);
                }
                case MOTION -> m.opt("level","Intensidade","2","1","3");
                case DESIGN -> {
                    m.opt("style","Preset","Midnight","Minimal","Sakura","Samurai","Glass");
                    m.opt("font","Fonte","Minecraft","Medium","Semi");
                    m.opt("motion","Entrada","Slide","Zoom","Bounce","Off");
                }
                case WEATHER -> m.opt("style","Estilo","Snow","Sakura","Ember");
                case WINGS -> m.opt("wing","Elytra","Midnight","Sakura","elytra.png");
                case WATERMARK -> m.opt("nick","Nick",yes);
                case CAPESTUDIO -> m.opt("cape","Capa","preta","branca","personalizada");
                case SATURATION -> m.opt("n", "Saturação", "150%", "200%", "100%", "50%", "0%");
                case HITBOX -> { m.opt("tone", "Tom", "branco", "cinza", "preto","RGB");m.axis("red","Red",0,255,255);m.axis("green","Green",0,255,45);m.axis("blue","Blue",0,255,90);m.opt("rainbow","Rainbow",no); m.opt("thick", "Espessura", "1", "2", "3"); m.opt("players", "Jogadores", "sim", "não"); m.opt("mobs", "Mobs", "sim", "não"); m.opt("items", "Itens", "não", "sim"); }
                case BLOCKOUTLINE -> { m.opt("tone", "Tom", "branco", "cinza", "preto","RGB");m.axis("red","Red",0,255,255);m.axis("green","Green",0,255,45);m.axis("blue","Blue",0,255,90);m.opt("rainbow","Rainbow",no); m.opt("thick", "Espessura", "2", "3", "1"); m.opt("fill", "Preenchimento", "não", "sim"); }
                case NOVIGNETTE -> m.opt("border", "Aviso da borda", yes);
                case NOSCORE, NOBOSSBAR, NOEFFECTICONS -> m.opt("tab", "Mostrar no Tab", no);
                default -> {}
            }
            if (m == KILLSOUND) {
                m.opt("som", "Som", "taiko", "cristal", "sino", "pop", "madeira", "lamina", "bolha", "synth", "proprio","Bell","Chime","Flute","Harp","Pling","Snare","Bass","Cowbell");
                m.opt("vol", "Volume", "80%", "100%"); m.opt("tom", "Tom", "normal", "grave", "agudo"); m.opt("var", "Variar o tom", no);
            }
            // todo ajuste de número é livre
            switch (m) {
                case CROSSHAIR -> { m.free("len", 1, 40); m.free("gap", 0, 20); m.free("thick", 1, 10); }
                case HITBOX -> m.free("thick", 1, 25);
                case BLOCKOUTLINE -> m.free("thick", 1, 10);
                case COMBO, REACH, TARGET -> m.free("time", 1, 30);
                case KILLFX -> m.free("tam", 25, 300);
                case POPTWEAKS -> m.free("tam", 0, 100);
                case TARGETRING -> { m.free("esp", 20, 300); m.free("op", 10, 100); m.free("vel", 10, 300); }
                case HITSOUND, KILLSOUND -> m.free("vol", 0, 100);
                case COORDS -> m.free("dec", 0, 3);
                case WAYPOINTS -> m.free("wtam", 50, 300);
                case ARMORWARN -> m.free("limit", 1, 90);
                case FREELOOK -> m.free("sens", 10, 300);
                case ZOOM -> m.free("level", 2, 20);
                case RENDERDIST -> m.free("n", 2, 32);
                case SIMDIST -> m.free("n", 5, 32);
                case MAXFPS -> m.free("n", 30, 260);
                case FOV -> m.free("n", 30, 110);
                case NOTILT, NODISTORT, NODARKPULSE -> m.free("n", 0, 100);
                case SATURATION -> m.free("n", 0, 300);
                case HURTCOLOR -> m.free("alpha", 10, 100);
                default -> {}
            }
            // todo módulo tem este ajuste; ver active()
            m.opt("when", "Ativar em", "sempre", "um jogador", "multijogador");
        }
    }

    /** Onde o jogador está: 0 menus, 1 um jogador, 2 multijogador. */
    static java.util.function.IntSupplier place = () -> 0;

    /** Ligado e permitido no lugar atual. Nos menus vale só o ligado. */
    // Preserve ordinal IDs for previously saved bindings and profiles.
    boolean retired() {
        return switch(this) {
            case RIVAL, REVENGE, VICTORY, MILESTONE, CINEMA, HANDGLOW, ISLAND, WATERMARK, HISTORY,
                 RECAP, COMBOTIME, LASTDEATH, TAG, ANNOUNCE, FOCUS, DIRECTION, STREAMER,
                 TRAIL, SKY, AURA, HALO, CRYSTALWINGS, STEPS, LIFE, CAPESTUDIO -> true;
            default -> false;
        };
    }
    public boolean active() {
        if (retired()) return false;
        if (!on) return false;
        int when = values.get("when");
        if (when == 0) return true;
        int now = place.getAsInt();
        return now == 0 || when == now;
    }

    // Índices iniciais preservam perfis antigos. Posições em centésimos de bloco.
    private final Map<String,int[]> ranges = new LinkedHashMap<>();
    private final Map<String,Integer> lows = new java.util.HashMap<>();
    private void axis(String key,String label,int lo,int hi,int... legacy) { axis(key,label,"",lo,hi,legacy); }
    /** Os valores antigos ficam nos primeiros índices, então perfis salvos continuam iguais. */
    private void axis(String key,String label,String suffix,int lo,int hi,int... legacy) {
        int[] table = new int[hi-lo+1];
        java.util.Arrays.fill(table,-1);
        String[] labels = new String[table.length];
        int index=0;
        for(int n:legacy) { table[n-lo]=index; labels[index++]=n+suffix; }
        for(int n=lo;n<=hi;n++) if(table[n-lo]<0) { table[n-lo]=index; labels[index++]=n+suffix; }
        ranges.put(key,table);
        lows.put(key,lo);
        opt(key,label,labels);
    }
    /** Troca uma lista de números por um controle deslizante, mantendo o sufixo ("%", " s", "x"). */
    private void free(String key,int lo,int hi) {
        Opt o = options.get(key);
        String suffix = o.values()[0].replaceAll("^\\d+", "");
        int[] legacy = java.util.Arrays.stream(o.values()).mapToInt(v -> Integer.parseInt(v.substring(0, v.length() - suffix.length()))).toArray();
        axis(key,o.label(),suffix,lo,hi,legacy);
    }
    boolean slider(String key) { return ranges.containsKey(key); }
    int minimum(String key) { return lows.get(key); }
    float fraction(String key) { return (signed(key)-minimum(key))/(float)(ranges.get(key).length-1); }
    void drag(String key,double fraction) {
        int[] table=ranges.get(key);
        values.put(key,table[(int)Math.round(Math.max(0,Math.min(1,fraction))*(table.length-1))]);
    }
    String displayValue(String key) {
        return switch(key) {
            case "size" -> this == VIEWMODEL ? get(key)+"%" : get(key);
            case "flat","forca" -> get(key)+"%";
            case "hue","rot" -> get(key)+"°";
            case "x","y","z" -> java.math.BigDecimal.valueOf(Integer.parseInt(get(key)),2).toPlainString().replace('.',',');
            default -> get(key);
        };
    }

    private void opt(String key, String label, String... v) { options.put(key, new Opt(key, label, v)); values.put(key, 0); }

    String get(String key) { Opt o = options.get(key); return o == null ? "" : o.values[Math.floorMod(values.get(key), o.values.length)]; }
    public boolean is(String key) { return get(key).equals("sim"); }
    public int number(String key) {
        String text=get(key);
        int n=0;
        for(int i=0;i<text.length();i++) {
            char c=text.charAt(i);
            if(c>='0' && c<='9') n=n*10+c-'0';
        }
        return n;
    }

    int signed(String key) { return Integer.parseInt(get(key).replaceAll("[^-0-9]", "")); }

    /** Tem algo para desenhar na tela (e portanto aparece no editor). */
    boolean isHud() {
        if (this==BAG || this==PVPSTATS || this==TAG || this==BENCH || this==KILLCOUNT || this==MEDIA) return true;
        return ordinal() < RENDERDIST.ordinal() && switch (name()) { case "FREELOOK", "ZOOM", "BRIGHT", "WAYPOINTS", "ONLINE", "MENUS", "THEMES", "TARGETRING", "KILLFX", "HITSOUND", "KILLSOUND", "POPTWEAKS" -> false; default -> true; };
    }

    void toggle() { if(retired())return;
        on = !on;
        Pulse.message(Lang.t(title) + (on ? "  ·  ON" : "  ·  OFF"));
        if (!on) return;
        if (this == SPRINT) TSPRINT.on = false;
        if (this == TSPRINT) SPRINT.on = false;
        if (this == SNEAK) TSNEAK.on = false;
        if (this == TSNEAK) SNEAK.on = false;
    }

    void resetPosition() { px = defX; py = defY; scale = 100; }

    /** Volta liga/desliga, ajustes e posição; não mexe em atalho nem favorito. */
    void resetLook() { resetPosition(); on = defOn; values.replaceAll((k, v) -> 0); }

    boolean isDefault(boolean on, int scale, float x, float y, boolean noValues) {
        return on == defOn && scale == 100 && x == defX && y == defY && noValues;
    }

    void reset() { resetPosition(); on = defOn; hotkey = 0; values.replaceAll((k, v) -> 0); }
}
