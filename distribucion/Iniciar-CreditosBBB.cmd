@echo off
setlocal
powershell.exe -NoLogo -NoProfile -ExecutionPolicy Bypass -File "%~dp0Iniciar-CreditosBBB.ps1"
set "resultado=%errorlevel%"
if not "%resultado%"=="0" pause
exit /b %resultado%
