Desde 13d.105, habilite também R2 e confira ../GUIA-13d105.md antes da publicação.

# Publicar o online (uma vez só)

1. Crie uma conta grátis em cloudflare.com e abra "Workers & Pages" uma vez, para criar o seu endereço workers.dev.
2. Copie o **Account ID** (aparece em Workers & Pages).
3. Em My Profile > API Tokens > Create Token > Custom token, dê: Account > Workers Scripts > Edit e Account > D1 > Edit.
4. No GitHub: Settings > Secrets and variables > Actions > New repository secret. Crie `CLOUDFLARE_ACCOUNT_ID` e `CLOUDFLARE_API_TOKEN`.
5. Actions > **Peaceful - publicar o online** > Run workflow.
6. Deu certo? Rode **Peaceful - 22 mods e launcher** e baixe o novo .exe.

O workflow grava o endereço em `config.json`. Ao subir uma source nova, mantenha o `onlineUrl`.
Nunca cole o token em arquivo, conversa ou print.
Sem o launcher: crie `config/peaceful-online.txt` na pasta do jogo com o endereço.
