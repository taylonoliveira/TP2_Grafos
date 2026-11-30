import java.util.Arrays;
import java.util.Comparator;
import java.util.PriorityQueue;

public class Dijkstra {

    private static class Entrada {
        int vertice;
        double distancia;

        Entrada(int vertice, double distancia) {
            this.vertice = vertice;
            this.distancia = distancia;
        }
    }

    public static ResultadoCaminhos executar(IGraph grafo, int origem) {
        if (grafo.type() != GraphType.DIRECTED) {
            throw new IllegalArgumentException("Use um grafo dirigido.");
        }

        int n = grafo.numVertices();
        if (origem < 0 || origem >= n) {
            throw new IndexOutOfBoundsException("Origem invalida: " + origem);
        }

        // Dijkstra exige pesos nao negativos.
        // A validacao e igual para as duas representacoes.
        for (Edge aresta : grafo.edges()) {
            if (aresta.getWeight() < 0) {
                throw new IllegalArgumentException("Dijkstra nao aceita pesos negativos.");
            }
        }

        double[] dist = new double[n];
        int[] pred = new int[n];
        boolean[] finalizado = new boolean[n];

        Arrays.fill(dist, Double.POSITIVE_INFINITY);
        Arrays.fill(pred, -1);
        dist[origem] = 0;

        PriorityQueue<Entrada> fila = new PriorityQueue<>(
                Comparator.comparingDouble((Entrada e) -> e.distancia)
                        .thenComparingInt(e -> e.vertice));
        fila.add(new Entrada(origem, 0));

        boolean matriz = grafo instanceof AdjMatrixGraph;

        while (!fila.isEmpty()) {
            int u = fila.poll().vertice;

            // Ignora uma entrada antiga da fila.
            if (finalizado[u]) {
                continue;
            }
            finalizado[u] = true;

            if (matriz) {
                // MA: percorre a linha u e consulta todas as celulas.
                for (int v = 0; v < n; v++) {
                    Edge aresta = grafo.getEdge(u, v);
                    if (aresta != null) {
                        relaxar(u, v, aresta, dist, pred, finalizado, fila);
                    }
                }
            } else {
                // LA: percorre apenas as arestas existentes que saem de u.
                for (Edge aresta : grafo.adj(u)) {
                    int v = aresta.getV().getId();
                    relaxar(u, v, aresta, dist, pred, finalizado, fila);
                }
            }
        }

        return new ResultadoCaminhos(origem, dist, pred, false);
    }

    private static void relaxar(int u, int v, Edge aresta,
            double[] dist, int[] pred, boolean[] finalizado,
            PriorityQueue<Entrada> fila) {
        double novaDist = dist[u] + aresta.getWeight();

        if (!finalizado[v] && novaDist < dist[v]) {
            dist[v] = novaDist;
            pred[v] = u;

            // A nova chave fica na fila; a antiga sera descartada.
            fila.add(new Entrada(v, novaDist));
        }
    }
}
