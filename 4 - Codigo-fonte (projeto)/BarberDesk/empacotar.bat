@echo off
setlocal
rem ==============================================================
rem  BarberDesk - gera a versao portatil com BarberDesk.exe
rem  (com a logo como icone e o banco MariaDB embutido)
rem  Requer JDK 17+ com a ferramenta jpackage.
rem  Resultado: dist\BarberDesk\BarberDesk.exe
rem ==============================================================
cd /d "%~dp0"

set "JBIN="
if defined JAVA_HOME set "JBIN=%JAVA_HOME%\bin\"

call "%~dp0build.bat"
if errorlevel 1 exit /b 1

echo.
echo Gerando o BarberDesk.exe com jpackage...
rem Se a variavel RUNTIME_IMAGE apontar para um runtime Java 17 pronto, ele e usado;
rem senao o jpackage monta um runtime enxuto so com os modulos necessarios.
set RUNTIME_OPT=--add-modules java.base,java.datatransfer,java.xml,java.prefs,java.desktop,java.logging,java.management,java.security.sasl,java.naming,java.transaction.xa,java.sql,jdk.charsets,jdk.crypto.ec,jdk.localedata,jdk.unsupported
if defined RUNTIME_IMAGE set RUNTIME_OPT=--runtime-image "%RUNTIME_IMAGE%"
if exist dist\entrada rmdir /s /q dist\entrada
if exist dist\BarberDesk rmdir /s /q dist\BarberDesk
mkdir dist\entrada
copy /y dist\BarberDesk.jar dist\entrada\ >nul

"%JBIN%jpackage" --type app-image ^
  --name BarberDesk ^
  --app-version 2.0.0 ^
  --vendor "Equipe BarberDesk - UniRios" ^
  --description "BarberDesk - Sistema de gestao para barbearia" ^
  --icon assets\logoBarberDesk.ico ^
  --input dist\entrada ^
  --main-jar BarberDesk.jar ^
  --main-class br.com.barberdesk.Main ^
  --java-options "-Dfile.encoding=UTF-8" ^
  %RUNTIME_OPT% ^
  --dest dist
if errorlevel 1 goto erro
rmdir /s /q dist\entrada

echo Copiando o banco de dados embutido (MariaDB)...
xcopy /e /i /q /y empacotamento\mariadb dist\BarberDesk\app\mariadb >nul

echo.
echo Pronto: dist\BarberDesk\BarberDesk.exe
exit /b 0

:erro
echo.
echo ERRO ao gerar o .exe. Verifique se o JDK 17+ (com jpackage) esta instalado.
exit /b 1
