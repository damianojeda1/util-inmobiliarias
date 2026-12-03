@echo off
echo Cerra Util Inmobiliaria antes de actualizar.
powershell.exe -NoProfile -ExecutionPolicy RemoteSigned -File "%~dp0Actualizar-UtilInmobiliaria.ps1" %*
set "resultado=%errorlevel%"
pause
exit /b %resultado%
