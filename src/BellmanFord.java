import java.util.Arrays;

public class BellmanFord {

    public static ResultadoCaminhos executar(IGraph grafo, int origem) {
        if (grafo.type() != GraphType.DIRECTED) {
            throw new IllegalArgumentException("Use um grafo dirigido.");
        }

        int n = grafo.numVertices();
        if (origem < 0 || origem >= n) {
            throw new IndexOutOfBoundsException("Origem invalida: " + origem);
        }

        double[] dist = new double[n];
        int[] pred = new int[n];

        Arrays.fill(dist, Double.POSITIVE_INFINITY);
        Arrays.fill(pred, -1);
        dist[origem] = 0;

        boolean matriz = grafo instanceof AdjMatrixGraph;

        // No maximo V-1 passagens de relaxamento.
        // Se nenhuma distancia mudou, nao precisamos continuar.
        for (int i = 1; i < n; i++) {
            if (!passagem(grafo, matriz, dist, pred, true)) {
                break;
            }
        }

        // Uma melhoria ainda possivel indica ciclo negativo alcancavel.
        // A passagem final verifica sem modificar as distancias.
        boolean cicloNegativo = passagem(grafo, matriz, dist, pred, false);
        return new ResultadoCaminhos(origem, dist, pred, cicloNegativo);
    }

    private static boolean passagem(IGraph grafo, boolean matriz,
            double[] dist, int[] pred, boolean atualizar) {
        boolean mudou = false;
        int n = grafo.numVertices();

        // Mesma ordem de vertices para as duas representacoes.
        for (int u = 0; u < n; u++) {
            if (dist[u] == Double.POSITIVE_INFINITY) {
                continue;
            }

            if (matriz) {
                for (int v = 0; v < n; v++) {
                    Edge aresta = grafo.getEdge(u, v);
                    if (aresta != null && relaxar(u, v, aresta, dist, pred, atualizar)) {
                        mudou = true;
                    }
                }
            } else {
                for (Edge aresta : grafo.adj(u)) {
                    int v = aresta.getV().getId();
                    if (relaxar(u, v, aresta, dist, pred, atualizar)) {
                        mudou = true;
                    }
                }
            }
        }
        return mudou;
    }

    private static boolean relaxar(int u, int v, Edge aresta,
            double[] dist, int[] pred, boolean atualizar) {
        double novaDist = dist[u] + aresta.getWeight();
        if (novaDist < dist[v]) {
            if (atualizar) {
                dist[v] = novaDist;
                pred[v] = u;
            }
            return true;
        }
        return false;
    }
}
