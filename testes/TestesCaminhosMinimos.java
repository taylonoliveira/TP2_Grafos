import java.util.Arrays;
import java.util.List;
import java.util.Random;

public class TestesCaminhosMinimos {
    private static int testes = 0;

    public static void main(String[] args) throws Exception {
        for (boolean matriz : new boolean[]{false, true}) {
            IGraph g = Exemplos.exemploCaminhos(matriz);
            verificar(g, 0, new double[]{0, 8, 9, 5, 7}, true);

            g = GraphReader.read("entradas/exemplo.gr", matriz);
            verificar(g, 0, new double[]{0, 5, 0, 3, 4}, true);

            // Exemplo de pesos negativos, sem ciclo negativo.
            g = novo(5, matriz);
            adicionar(g, new int[][]{
                {0,1,6}, {0,3,7}, {1,2,5}, {1,3,8}, {1,4,-4},
                {2,1,-2}, {3,2,-3}, {3,4,9}, {4,0,2}, {4,2,7}
            });
            verificar(g, 0, new double[]{0, 2, 4, 7, -2}, false);
            final IGraph comNegativo = g;
            rejeita(IllegalArgumentException.class,
                    () -> Dijkstra.executar(comNegativo, 0));

            // Ciclo negativo alcancavel.
            g = novo(4, matriz);
            adicionar(g, new int[][]{{0,1,1}, {1,2,-3}, {2,1,1}});
            ResultadoCaminhos r = BellmanFord.executar(g, 0);
            conferir(r.temCicloNegativo(), "Ciclo negativo nao detectado");
            rejeita(IllegalStateException.class, () -> r.caminhoAte(2));

            // Ciclo negativo em componente que nao e alcancavel da origem.
            g = novo(5, matriz);
            adicionar(g, new int[][]{{0,1,0}, {2,3,-3}, {3,2,1}});
            double inf = Double.POSITIVE_INFINITY;
            verificar(g, 0, new double[]{0, 0, inf, inf, inf}, false);
            final IGraph desconexo = g;
            rejeita(IllegalArgumentException.class,
                    () -> Dijkstra.executar(desconexo, 0));

            g = novo(4, matriz);
            adicionar(g, new int[][]{{0,1,0}, {1,2,2}, {0,2,5}});
            verificar(g, 0, new double[]{0, 0, 2, inf}, true);

            final IGraph unico = novo(1, matriz);
            verificar(unico, 0, new double[]{0}, true);
            rejeita(IndexOutOfBoundsException.class, () -> Dijkstra.executar(unico, -1));
            rejeita(IndexOutOfBoundsException.class, () -> BellmanFord.executar(unico, 1));
            IGraph naoDirigido = matriz
                    ? new AdjMatrixGraph(2, GraphType.UNDIRECTED)
                    : new AdjListGraph(2, GraphType.UNDIRECTED);
            rejeita(IllegalArgumentException.class, () -> Dijkstra.executar(naoDirigido, 0));
            rejeita(IllegalArgumentException.class, () -> BellmanFord.executar(naoDirigido, 0));
        }

        // Gera os mesmos grafos para LA e MA e verifica o menor caminho
        // por enumeracao exaustiva dos caminhos simples, independentemente.
        Random random = new Random(42);
        for (int i = 0; i < 60; i++) {
            int n = 2 + random.nextInt(5);
            boolean negativos = i % 2 != 0;
            IGraph la = novo(n, false);
            IGraph ma = novo(n, true);
            for (int u = 0; u < n; u++) {
                for (int v = 0; v < n; v++) {
                    // Para pesos negativos, usa um DAG (sem ciclos).
                    if (u != v && (!negativos || u < v) && random.nextBoolean()) {
                        int peso = negativos ? random.nextInt(15) - 7 : random.nextInt(11);
                        la.addEdge(u, v, peso);
                        ma.addEdge(u, v, peso);
                    }
                }
            }
            int origem = random.nextInt(n);
            double[] esperado = new double[n];
            Arrays.fill(esperado, Double.POSITIVE_INFINITY);
            enumerar(la, origem, 0, new boolean[n], esperado);
            verificar(la, origem, esperado, !negativos);
            verificar(ma, origem, esperado, !negativos);
        }
        System.out.println("Caminhos minimos de origem unica: " + testes + " verificacoes passaram.");
    }

    private static IGraph novo(int n, boolean matriz) {
        return matriz ? new AdjMatrixGraph(n, GraphType.DIRECTED)
                      : new AdjListGraph(n, GraphType.DIRECTED);
    }

    private static void adicionar(IGraph g, int[][] arestas) {
        for (int[] e : arestas) {
            g.addEdge(e[0], e[1], e[2]);
        }
    }

    private static void enumerar(IGraph g, int u, double custo,
            boolean[] visitado, double[] minima) {
        minima[u] = Math.min(minima[u], custo);
        visitado[u] = true;
        for (Edge e : g.adj(u)) {
            int v = e.getV().getId();
            if (!visitado[v]) {
                enumerar(g, v, custo + e.getWeight(), visitado, minima);
            }
        }
        visitado[u] = false;
    }

    private static void verificar(IGraph g, int origem, double[] esperado,
            boolean testarDijkstra) {
        int numArestas = g.numEdges();
        verificarResultado(g, origem, esperado, BellmanFord.executar(g, origem));
        if (testarDijkstra) {
            verificarResultado(g, origem, esperado, Dijkstra.executar(g, origem));
        }
        conferir(g.numEdges() == numArestas, "Grafo alterado");
    }

    private static void verificarResultado(IGraph g, int origem,
            double[] esperado, ResultadoCaminhos r) {
        conferir(!r.temCicloNegativo(), "Ciclo negativo incorreto");
        conferir(Arrays.equals(esperado, r.getDistancias()),
                "Esperado " + Arrays.toString(esperado)
                + "; obtido " + Arrays.toString(r.getDistancias()));
        for (int v = 0; v < esperado.length; v++) {
            List<Integer> caminho = r.caminhoAte(v);
            conferir(r.distancia(v) == esperado[v], "Distancia incorreta");
            if (esperado[v] == Double.POSITIVE_INFINITY) {
                conferir(caminho.isEmpty() && r.predecessor(v) == -1,
                        "Vertice inalcancavel com predecessor ou caminho");
            } else {
                conferir(!caminho.isEmpty() && caminho.get(0) == origem
                        && caminho.get(caminho.size() - 1) == v,
                        "Extremidades incorretas");
                conferir(caminho.size() <= g.numVertices(), "Caminho longo demais");
                boolean[] visitado = new boolean[g.numVertices()];
                double custo = 0;
                for (int i = 0; i < caminho.size(); i++) {
                    int x = caminho.get(i);
                    conferir(!visitado[x], "Caminho com ciclo");
                    visitado[x] = true;
                    if (i > 0) {
                        int anterior = caminho.get(i - 1);
                        Edge e = g.getEdge(anterior, x);
                        conferir(e != null && r.predecessor(x) == anterior,
                                "Aresta ou predecessor invalido");
                        custo += e.getWeight();
                    }
                }
                conferir(custo == esperado[v], "Custo do caminho incorreto");
                if (v == origem) {
                    conferir(r.predecessor(v) == -1, "Origem possui predecessor");
                }
            }
        }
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
