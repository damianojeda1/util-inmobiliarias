@echo off
powershell.exe -NoProfile -ExecutionPolicy RemoteSigned -File "%~dp0Abrir-UtilInmobiliaria.ps1" -DebugConsola
set "resultado=%errorlevel%"
pause
exit /b %resultado%
