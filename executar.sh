#!/bin/sh
# Execute na pasta do projeto; requer OpenJDK 21 (ou um JDK compatível).
set -eu
cd "$(dirname "$0")"
acao="${1:-menu}"
case "$acao" in
    menu|testes|benchmark) ;;
    *) echo "Uso: ./executar.sh [menu|testes|benchmark]" >&2; exit 1 ;;
esac
[ "$#" -le 1 ] || { echo "Uso: ./executar.sh [menu|testes|benchmark]" >&2; exit 1; }
mkdir -p build/classes
# O fallback usa as mesmas ferramentas do JDK quando os lançadores não estão
# presentes no PATH, mas os módulos do compilador e do jar estão disponíveis.
if command -v javac >/dev/null 2>&1; then
    javac -encoding UTF-8 -d build/classes src/*.java testes/*.java
else
    java -m jdk.compiler/com.sun.tools.javac.Main -encoding UTF-8 -d build/classes src/*.java testes/*.java
fi
case "$acao" in
    menu)
        java -cp build/classes Menu
        ;;
    testes)
        for teste in TestesRepresentacoes TestesBuscas TestesArvoresGeradoras TestesCaminhosMinimos TestesFloydFluxo TestesMenu TestesBenchmark; do
            java -cp build/classes "$teste"
        done
        ;;
    benchmark)
        if command -v jar >/dev/null 2>&1; then
            jar cfm build/memoria-agent.jar manifesto_memoria.mf -C build/classes MemoriaGrafo.class
        else
            java -m jdk.jartool/sun.tools.jar.Main cfm build/memoria-agent.jar manifesto_memoria.mf -C build/classes MemoriaGrafo.class
        fi
        java -Xms512m -Xmx512m -XX:+UseSerialGC -javaagent:build/memoria-agent.jar -cp build/classes Benchmark
        ;;
esac
