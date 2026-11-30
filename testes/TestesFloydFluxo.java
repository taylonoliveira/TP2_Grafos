import java.util.List;
import java.util.Random;

public class TestesFloydFluxo {
    private static int testes = 0;

    public static void main(String[] args) {
        testarFloyd();
        testarFord();
        System.out.println("Floyd-Warshall e Ford-Fulkerson: " + testes + " verificacoes aprovadas.");
    }

    private static void testarFloyd() {
        AdjMatrixGraph g = Exemplos.exemploFloyd();
        double[][] esperado = {
            {0,1,-3,2,-4}, {3,0,-4,1,-1}, {7,4,0,5,3},
            {2,-1,-5,0,-2}, {8,5,1,6,0}
        };
        ResultadoTodosCaminhos r = FloydWarshall.executar(g);
        for (int i = 0; i < 5; i++) {
            for (int j = 0; j < 5; j++) {
                conferir(r.distancia(i, j) == esperado[i][j], "Matriz de Floyd incorreta");
            }
        }
        conferir(r.caminhoAte(0, 2).equals(List.of(0, 4, 3, 2)), "Caminho conhecido incorreto");
        compararBellman(g);

        // Pesos zero e vertices inalcancaveis.
        g = criar(4, new int[][]{{0,1,0}, {1,2,-2}, {0,2,5}});
        compararBellman(g);
        ResultadoTodosCaminhos desconexo = FloydWarshall.executar(g);
        conferir(desconexo.distancia(0, 3) == Double.POSITIVE_INFINITY, "Infinito incorreto");
        conferir(desconexo.caminhoAte(0, 3).isEmpty(), "Caminho inexistente");
        conferir(desconexo.predecessor(0, 3) == -1, "Predecessor inexistente incorreto");
        conferir(desconexo.distancia(0, 2) == -2, "Aresta de peso zero incorreta");

        conferir(!FloydWarshall.executar(novo(0)).temCicloNegativo(), "Grafo vazio");
        compararBellman(novo(1));

        // Ciclo negativo em um componente separado tambem deve ser detectado.
        g = criar(4, new int[][]{{0,1,2}, {2,3,-5}, {3,2,1}});
        ResultadoTodosCaminhos ciclo = FloydWarshall.executar(g);
        conferir(ciclo.temCicloNegativo(), "Ciclo negativo nao detectado");
        conferir(ciclo.distancia(2, 2) < 0, "Diagonal deveria ser negativa");
        rejeita(IllegalStateException.class, () -> ciclo.caminhoAte(2, 3));
        rejeita(IllegalArgumentException.class, () -> FloydWarshall.executar(
                new AdjMatrixGraph(3, GraphType.UNDIRECTED)));

        // Pesos gerados por potenciais: nenhum ciclo pode ser negativo,
        // pois as diferencas de potenciais se cancelam no ciclo.
        Random random = new Random(42);
        for (int teste = 0; teste < 50; teste++) {
            int n = 2 + random.nextInt(6);
            g = novo(n);
            int[] potencial = new int[n];
            for (int v = 0; v < n; v++) {
                potencial[v] = random.nextInt(11) - 5;
            }
            for (int u = 0; u < n; u++) {
                for (int v = 0; v < n; v++) {
                    if (u != v && random.nextBoolean()) {
                        int peso = random.nextInt(6) + potencial[v] - potencial[u];
                        g.addEdge(u, v, peso);
                    }
                }
            }
            compararBellman(g);
        }
    }

    private static void compararBellman(AdjMatrixGraph g) {
        int n = g.numVertices();
        int total = g.numEdges();
        ResultadoTodosCaminhos floyd = FloydWarshall.executar(g);
        conferir(!floyd.temCicloNegativo(), "Ciclo negativo inesperado");

        for (int s = 0; s < n; s++) {
            ResultadoCaminhos bellman = BellmanFord.executar(g, s);
            conferir(!bellman.temCicloNegativo(), "Bellman-Ford detectou ciclo");
            for (int t = 0; t < n; t++) {
                double dist = floyd.distancia(s, t);
                conferir(dist == bellman.distancia(t), "Floyd diverge de Bellman-Ford");
                List<Integer> caminho = floyd.caminhoAte(s, t);
                if (dist == Double.POSITIVE_INFINITY) {
                    conferir(caminho.isEmpty() && floyd.predecessor(s, t) == -1,
                            "Destino inalcancavel");
                } else {
                    conferir(caminho.get(0) == s && caminho.get(caminho.size() - 1) == t,
                            "Extremidades incorretas");
                    conferir(caminho.size() <= n, "Caminho com ciclo");
                    double custo = 0;
                    boolean[] visto = new boolean[n];
                    for (int i = 0; i < caminho.size(); i++) {
                        int v = caminho.get(i);
                        conferir(!visto[v], "Vertice repetido");
                        visto[v] = true;
                        if (i > 0) {
                            int u = caminho.get(i - 1);
                            Edge e = g.getEdge(u, v);
                            conferir(e != null && floyd.predecessor(s, v) == u,
                                    "Predecessor incorreto");
                            custo += e.getWeight();
                        }
                    }
                    conferir(custo == dist, "Custo do caminho incorreto");
                }
            }
        }
        conferir(g.numEdges() == total, "Grafo alterado");
    }

    private static void testarFord() {
        validarFluxo(Exemplos.exemploFluxo(), 0, 5, 23);
        validarFluxo(Exemplos.outroExemploFluxo(), 0, 5, 10);

        // Caso em que a BFS precisa cancelar um fluxo anterior
        // atravessando uma aresta inversa da rede residual.
        AdjMatrixGraph g = criar(6, new int[][]{
            {0,1,1}, {0,2,1}, {1,3,1}, {1,4,1}, {2,3,1}, {3,5,1}, {4,5,1}
        });
        ResultadoFluxo r = validarFluxo(g, 0, 5, 2);
        conferir(r.fluxo(1, 3) == 0 && r.fluxo(1, 4) == 1, "Nao cancelou fluxo anterior");

        validarFluxo(criar(4, new int[][]{{0,1,4}, {2,3,7}}), 0, 3, 0);
        validarFluxo(criar(3, new int[][]{{0,1,0}, {1,2,5}}), 0, 2, 0);
        validarFluxo(novo(2), 0, 1, 0);
        AdjMatrixGraph frac = novo(3);
        frac.addEdge(0, 1, 0.5);
        frac.addEdge(1, 2, 0.75);
        frac.addEdge(0, 2, 0.25);
        validarFluxo(frac, 0, 2, 0.75);

        rejeita(IllegalArgumentException.class, () -> FordFulkerson.executar(
                criar(2, new int[][]{{0,1,-1}}), 0, 1));
        rejeita(IllegalArgumentException.class, () -> FordFulkerson.executar(
                criar(2, new int[][]{{0,1,2}, {1,0,3}}), 0, 1));
        rejeita(IllegalArgumentException.class, () -> FordFulkerson.executar(novo(2), 0, 0));
        rejeita(IndexOutOfBoundsException.class, () -> FordFulkerson.executar(novo(2), 0, 2));
        rejeita(IllegalArgumentException.class, () -> FordFulkerson.executar(
                new AdjMatrixGraph(2, GraphType.UNDIRECTED), 0, 1));

        // Valida 60 redes pequenas usando enumeracao independente de cortes.
        Random random = new Random(42);
        for (int teste = 0; teste < 60; teste++) {
            int n = 2 + random.nextInt(7);
            g = novo(n);
            for (int u = 0; u < n; u++) {
                for (int v = u + 1; v < n; v++) {
                    if (random.nextBoolean()) {
                        int cap = random.nextInt(11);
                        if (random.nextBoolean()) {
                            g.addEdge(u, v, cap);
                        } else {
                            g.addEdge(v, u, cap);
                        }
                    }
                }
            }
            int s = random.nextInt(n);
            int t = (s + 1 + random.nextInt(n - 1)) % n;
            validarFluxo(g, s, t, enumerarCortes(g, s, t));
        }
    }

    private static ResultadoFluxo validarFluxo(AdjMatrixGraph g, int s, int t,
            double esperado) {
        int n = g.numVertices();
        double[][] pesos = new double[n][n];
        int total = g.numEdges();
        for (Edge e : g.edges()) {
            pesos[e.getU().getId()][e.getV().getId()] = e.getWeight();
        }
        ResultadoFluxo r = FordFulkerson.executar(g, s, t);
        conferir(r.valor() == esperado, "Fluxo maximo incorreto");
        conferir(r.capacidadeCorte() == esperado, "Corte minimo incorreto");
        conferir(r.getLadoOrigem().contains(s) && r.getLadoDestino().contains(t),
                "Particao incorreta");
        conferir(r.getLadoOrigem().size() + r.getLadoDestino().size() == n, "Corte incompleto");

        double[] saldo = new double[n];
        double corte = 0;
        for (int u = 0; u < n; u++) {
            for (int v = 0; v < n; v++) {
                double f = r.fluxo(u, v);
                conferir(f >= 0 && f <= pesos[u][v], "Restricao de capacidade violada");
                saldo[u] -= f;
                saldo[v] += f;
                if (r.getLadoOrigem().contains(u) && r.getLadoDestino().contains(v)) {
                    corte += pesos[u][v];
                }
                Edge e = g.getEdge(u, v);
                conferir(e == null ? pesos[u][v] == 0 : e.getWeight() == pesos[u][v],
                        "Capacidade alterada");
            }
        }
        for (int v = 0; v < n; v++) {
            conferir(saldo[v] == (v == s ? -esperado : v == t ? esperado : 0),
                    "Conservacao do fluxo violada");
        }
        conferir(corte == esperado, "Capacidade do corte calculada incorretamente");
        conferir(g.numEdges() == total, "Arestas alteradas");
        // Repete a execucao no mesmo grafo (deve preservar a entrada).
        conferir(FordFulkerson.executar(g, s, t).valor() == esperado,
                "Repeticao produziu outro resultado");
        return r;
    }

    private static double enumerarCortes(AdjMatrixGraph g, int s, int t) {
        double minimo = Double.POSITIVE_INFINITY;
        // Cada mascara indica o conjunto de vertices do lado S.
        for (int mascara = 0; mascara < (1 << g.numVertices()); mascara++) {
            if ((mascara & (1 << s)) == 0 || (mascara & (1 << t)) != 0) {
                continue;
            }
            double soma = 0;
            for (Edge e : g.edges()) {
                if ((mascara & (1 << e.getU().getId())) != 0
                        && (mascara & (1 << e.getV().getId())) == 0) {
                    soma += e.getWeight();
                }
            }
            minimo = Math.min(minimo, soma);
        }
        return minimo;
    }

    private static AdjMatrixGraph novo(int n) {
        return new AdjMatrixGraph(n, GraphType.DIRECTED);
    }

    private static AdjMatrixGraph criar(int n, int[][] arestas) {
        AdjMatrixGraph g = novo(n);
        for (int[] e : arestas) {
            g.addEdge(e[0], e[1], e[2]);
        }
        return g;
    }

    private static void conferir(boolean condicao, String mensagem) {
        if (!condicao) {
            throw new AssertionError(mensagem);
        }
        testes++;
    }

    private static void rejeita(Class<? extends RuntimeException> tipo, Runnable acao) {
        try {
            acao.run();
        } catch (RuntimeException e) {
            conferir(tipo.isInstance(e), "Excecao incorreta: " + e);
            return;
        }
        throw new AssertionError("Excecao esperada: " + tipo.getSimpleName());
    }
}
