# TP2 — Algoritmos de Grafos

Trabalho Prático 2 da disciplina de **Algoritmos e Classificação de Dados (ACD)** — Engenharia de Computação, UNIPAMPA, campus Bagé.

**Autor:** Taylon Pinto de Oliveira.

Implementação orientada a objetos em Java de grafos dirigidos ou não dirigidos, ponderados ou não, com lista de adjacência (LA) e matriz de adjacência (MA). O projeto inclui um menu demonstrativo, testes de correção, experimento de desempenho, análise reproduzível e artigo científico.

## Algoritmos

| Opção do menu | Algoritmo | Representação da demonstração |
|---:|---|---|
| 1 | Busca em largura (BFS) | LA |
| 2 | Busca em profundidade (DFS) | LA |
| 3 | Ordenação topológica | LA |
| 4 | Kruskal | LA |
| 5 | Prim | LA |
| 6 | Dijkstra | LA e MA |
| 7 | Bellman-Ford | LA e MA |
| 8 | Floyd-Warshall | MA |
| 9 | Ford-Fulkerson | MA |

O menu exibe a identificação do algoritmo, o grafo de entrada, o resultado e o tempo de execução em milissegundos. A opção 0 encerra o programa.

## Como executar

### Pré-requisito

Instale o **JDK 21** e confirme que os comandos `java`, `javac` e `jar` estão disponíveis. O código não depende de bibliotecas Java externas, Maven ou Gradle.

Abra o terminal na raiz do repositório (onde estão este README e os scripts).

**Windows — Prompt de Comando:**

```bat
executar.bat menu
executar.bat testes
executar.bat benchmark
```

No PowerShell, use `.\executar.bat menu`, `.\executar.bat testes` ou `.\executar.bat benchmark`.

**Linux/macOS:**

```bash
sh executar.sh menu
sh executar.sh testes
sh executar.sh benchmark
```

Cada comando compila automaticamente o código. O benchmark cria também o agente Java necessário à medição de memória. Os scripts são opcionais: as implementações, os testes e o benchmark são classes Java independentes.

Para compilar e abrir o menu manualmente, execute:

```bash
mkdir build
javac -encoding UTF-8 -d build src/*.java
java -cp build Menu
```

No CMD, use `mkdir build`, `javac -encoding UTF-8 -d build src\*.java` e `java -cp build Menu`.

## Estrutura

```text
TP2_Grafos/
├── src/                       Classes Java: estruturas, algoritmos, menu e benchmark
├── testes/                    Testes automatizados por assunto
├── entradas/
│   ├── exemplo.gr             Grafo pequeno para teste do leitor
│   └── oficiais/              15 grafos originais do professor (.gr)
├── resultados/
│   ├── coleta_final/          Coleta real em Windows, usada no artigo
│   └── analise/               Resumos estatísticos e testes de hipóteses
├── analise/
│   ├── analisar.py            Análise estatística e geração de gráficos
│   └── requirements.txt       Dependências Python
├── artigo/
│   ├── Artigo_TP2_Grafos.pdf  Artigo final compilado pelo pdfLaTeX
│   ├── artigo.tex             Fonte LaTeX
│   ├── tabela_tempos.tex      Tabela de tempos médios
│   └── figuras/               Quatro gráficos vetoriais utilizados no artigo
├── apresentacao/
│   └── TP2_Grafos_Apresentacao.pdf
├── executar.bat
├── executar.sh
├── manifesto_memoria.mf
├── .gitignore
├── .gitattributes
└── README.md
```

As classes `Vertex`, `Edge`, `GraphType`, `IGraph`, `AdjListGraph` e `AdjMatrixGraph` compõem as representações de grafos. A classe `Exemplos` concentra as entradas pequenas utilizadas pelo menu; `GraphReader` lê o formato do professor e `LeitorExperimento` trata as entradas do benchmark. Os nove algoritmos estão em classes Java individuais, sem dependência do menu.

## Testes

`executar.bat testes` (ou `sh executar.sh testes`) executa as sete suítes de validação: representações, buscas e ordenação topológica, árvores geradoras, caminhos mínimos de origem única, Floyd-Warshall e fluxo máximo, menu e entradas do benchmark. Os testes verificam exemplos conhecidos, casos-limite e consistência entre representações.

## Experimento computacional

- **Entradas:** os 15 grafos oficiais (100, 200 e 500 vértices; densidade nominal de 0,2 a 1,0).
- **Tratamentos:** Dijkstra e Bellman-Ford, cada um executado em LA e MA.
- **Repetições:** 10 aquecimentos, 10 execuções medidas por tratamento e 5 amostras de memória estrutural por grafo/representação.
- **Tempo:** `System.nanoTime()`, medindo a chamada do algoritmo, sem leitura, construção ou impressão do grafo.
- **Memória:** tamanho estimado dos objetos alcançáveis da estrutura e volume de bytes alocados pela thread durante a execução, registrados separadamente.
- **Validação:** conferência de distâncias, checksums e valores das 15 entradas originais.

Os arquivos oficiais contêm arcos paralelos. Usa-se o menor peso por par dirigido nas duas representações, preservando distâncias mínimas, mas não a multiplicidade das arestas. Por isso, a densidade efetiva é menor que a nominal. Em esclarecimento por e-mail, o professor confirmou que as arestas paralelas não deveriam existir nos arquivos e validou manter apenas o menor peso, pois multigrafos estão fora do escopo do TP2. As limitações e o efeito na densidade são discutidos no artigo. Os arquivos originais permanecem intactos.

### Coleta entregue

A pasta [resultados/coleta_final](resultados/coleta_final) contém a coleta real de 29/11/2026 em Windows 10, JDK 21.0.12.1:

| Arquivo | Conteúdo |
|---|---|
| `resultados.csv` | 600 tempos medidos, alocação, GC e checksums |
| `grafos.csv` | Densidades, número de arcos, pesos e SHA-256 dos 15 arquivos |
| `memoria_grafos.csv` | 150 amostras de memória estrutural |
| `ambiente.txt` | Configuração de hardware, JVM e parâmetros |
| `CONCLUIDO.txt` | Quantidades e horário da conclusão da coleta |

Novas execuções criam uma pasta separada `resultados/execucao_AAAAMMDD_HHMMSS/`. Não substituem a coleta entregue e estão excluídas do versionamento pelo `.gitignore`.

## Reproduzir a análise

Requer Python 3.11 ou superior (testado com Python 3.12).

```bash
python -m pip install -r analise/requirements.txt
python analise/analisar.py
```

O script usa a coleta final por padrão e grava em `build/analise/`: quatro tabelas CSV, a tabela LaTeX e os quatro gráficos em PDF, sem sobrescrever os resultados entregues. Para analisar outra coleta com o mesmo desenho experimental e exatamente 10 repetições por tratamento:

```bash
python analise/analisar.py resultados/execucao_AAAAMMDD_HHMMSS
```

Pode-se informar uma pasta de saída opcional como segundo argumento. Os CSVs de referência estão em [resultados/analise](resultados/analise). Os gráficos do artigo incluem boxplots com as 10 medidas de cada tratamento, densidade nominal/efetiva e ambas as métricas de memória.

## Resultados resumidos

| Indicador | Resultado observado |
|---|---:|
| Comparações com menor tempo médio para LA | 30/30 |
| Redução mediana relativa do tempo médio de Dijkstra (LA em relação a MA) | 30,85% |
| Redução mediana relativa do tempo médio de Bellman-Ford (LA em relação a MA) | 60,01% |
| Grafos com menor memória estrutural em LA | 15/15 |

No fator A (representação), 15/15 contrastes foram significativos para cada algoritmo com correção de Holm por algoritmo; o ajuste conjunto dos 30 contrastes não rejeitou a igualdade das médias a 5%. No fator B (densidade), 10/12 contrastes entre os extremos nominais foram significativos. Essas análises são exploratórias, condicionadas aos grafos e ao computador avaliados. Não rejeitar igualdade não comprova equivalência.

## Entregáveis

- [Artigo final (PDF)](artigo/Artigo_TP2_Grafos.pdf)
- [Fonte LaTeX e gráficos](artigo): para editar no Overleaf, envie os arquivos da pasta mantendo `figuras/` e utilize `artigo.tex` como documento principal (pdfLaTeX). Para compilar localmente, entre em `artigo/` e execute `pdflatex artigo.tex` duas vezes.
- [Apresentação (PDF)](apresentacao/TP2_Grafos_Apresentacao.pdf) — versão revisada conforme as orientações de apresentação do TP2: nove slides principais e dois de apoio para os questionamentos.
- [Resultados da análise (CSV)](resultados/analise)

A declaração de uso de inteligência artificial integra o artigo. Os tempos e as medições de memória apresentados são da execução local realizada pelo discente.

**Origem dos grafos:** arquivos de texto `RandomGraphSamples.zip` fornecidos no enunciado do TP2 (GTgraph-random). Referências e detalhes metodológicos constam no artigo.
