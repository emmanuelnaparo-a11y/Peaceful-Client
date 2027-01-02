@echo off
setlocal
set "repo=%~1"
if not defined repo set /p "repo=Cole o caminho da pasta Peaceful-Client e pressione Enter: "
if not defined repo exit /b 1
set "repo=%repo:"=%"
where py >nul 2>&1
if errorlevel 1 (python "%~dp0aplicar.py" "%repo%") else (py -3 "%~dp0aplicar.py" "%repo%")
pause
