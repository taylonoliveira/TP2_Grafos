@echo off
setlocal
cd /d "%~dp0"
set "ACAO=%~1"
if "%ACAO%"=="" set "ACAO=menu"
if not "%~2"=="" goto uso
if /i "%ACAO%"=="menu" goto compilar
if /i "%ACAO%"=="testes" goto compilar
if /i "%ACAO%"=="benchmark" goto compilar
goto uso

:compilar
if not exist "build\classes" mkdir "build\classes"
(
    for %%F in (src\*.java) do echo src/%%~nxF
    for %%F in (testes\*.java) do echo testes/%%~nxF
) > "build\fontes.txt"
javac -encoding UTF-8 -d build\classes @build\fontes.txt || exit /b 1
if /i "%ACAO%"=="menu" goto menu
if /i "%ACAO%"=="testes" goto testes
goto benchmark

:menu
java -cp build\classes Menu
exit /b %errorlevel%

:testes
for %%T in (TestesRepresentacoes TestesBuscas TestesArvoresGeradoras TestesCaminhosMinimos TestesFloydFluxo TestesMenu TestesBenchmark) do (
    java -cp build\classes %%T || exit /b 1
)
exit /b 0

:benchmark
jar cfm build\memoria-agent.jar manifesto_memoria.mf -C build\classes MemoriaGrafo.class || exit /b 1
java -Xms512m -Xmx512m -XX:+UseSerialGC -javaagent:build\memoria-agent.jar -cp build\classes Benchmark
exit /b %errorlevel%

:uso
echo Uso: executar.bat [menu^|testes^|benchmark]
exit /b 1
