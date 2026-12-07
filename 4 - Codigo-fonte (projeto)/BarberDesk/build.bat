@echo off
setlocal
rem ==============================================================
rem  BarberDesk - gera o executavel dist\BarberDesk.jar
rem  Requer JDK 17+ (variavel JAVA_HOME ou javac no PATH).
rem  Nao precisa de Maven: as bibliotecas estao na pasta lib\
rem ==============================================================
cd /d "%~dp0"

set "JBIN="
if defined JAVA_HOME set "JBIN=%JAVA_HOME%\bin\"

echo [1/3] Compilando o codigo-fonte...
if exist build rmdir /s /q build
mkdir build\classes
rem lista os .java com caminho relativo (evita problemas com acentos no caminho da pasta)
setlocal enabledelayedexpansion
set "BASE=%CD%\"
(for /r "src\main\java" %%F in (*.java) do (set "f=%%F" & echo !f:%BASE%=!)) > build\fontes.txt
endlocal
"%JBIN%javac" -encoding UTF-8 --release 17 -nowarn -cp "lib\flatlaf-3.4.1.jar;lib\mysql-connector-j-8.3.0.jar" -d build\classes @build\fontes.txt
if errorlevel 1 goto erro

echo [2/3] Copiando recursos (logo, SQL, configuracao)...
xcopy /e /q /y src\main\resources build\classes\ >nul

echo [3/3] Montando o .jar com as bibliotecas embutidas...
pushd build\classes
for %%L in (..\..\lib\*.jar) do "%JBIN%jar" xf "%%L"
if exist META-INF\*.SF del /q META-INF\*.SF
if exist META-INF\*.RSA del /q META-INF\*.RSA
if exist META-INF\MANIFEST.MF del /q META-INF\MANIFEST.MF
popd
if not exist dist mkdir dist
"%JBIN%jar" --create --file dist\BarberDesk.jar --main-class br.com.barberdesk.Main -C build\classes .
if errorlevel 1 goto erro

echo.
echo Pronto: dist\BarberDesk.jar
echo Para executar:  java -jar dist\BarberDesk.jar
exit /b 0

:erro
echo.
echo ERRO ao gerar o .jar. Verifique se o JDK 17+ esta instalado.
exit /b 1
