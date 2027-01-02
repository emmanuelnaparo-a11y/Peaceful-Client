@echo off
cd /d "%~dp0"
where node >nul 2>nul
if errorlevel 1 (
  echo Instale o Node.js LTS na pagina que vai abrir e rode este arquivo de novo.
  start https://nodejs.org/pt-br/download
  pause
  exit /b 1
)
node publicar.mjs
echo.
pause
