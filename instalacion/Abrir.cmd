@echo off
powershell.exe -NoProfile -ExecutionPolicy RemoteSigned -File "%~dp0Abrir-UtilInmobiliaria.ps1"
if errorlevel 1 pause
