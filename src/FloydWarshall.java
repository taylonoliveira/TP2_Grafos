import java.util.Arrays;

public class FloydWarshall {

    public static ResultadoTodosCaminhos executar(AdjMatrixGraph grafo) {
        if (grafo.type() != GraphType.DIRECTED) {
            throw new IllegalArgumentException("Use um grafo dirigido.");
        }
        int n = grafo.numVertices();
        double[][] dist = new double[n][n];
        int[][] pred = new int[n][n];

        // Inicializa com os pesos diretos ou infinito (sem aresta).
        for (int i = 0; i < n; i++) {
            Arrays.fill(dist[i], Double.POSITIVE_INFINITY);
            Arrays.fill(pred[i], -1);
            dist[i][i] = 0;
            for (int j = 0; j < n; j++) {
                Edge e = grafo.getEdge(i, j);
                if (e != null) {
                    dist[i][j] = e.getWeight();
                    pred[i][j] = i;
                }
            }
        }

        // Testa cada vertice k como intermediario entre i e j.
        for (int k = 0; k < n; k++) {
            for (int i = 0; i < n; i++) {
                for (int j = 0; j < n; j++) {
                    double alternativa = dist[i][k] + dist[k][j];
                    if (alternativa < dist[i][j]) {
                        dist[i][j] = alternativa;
                        pred[i][j] = pred[k][j];
                    }
                }
            }
        }

        // Uma distancia negativa de um vertice a ele mesmo indica ciclo negativo.
        boolean cicloNegativo = false;
        for (int i = 0; i < n; i++) {
            if (dist[i][i] < 0) {
                cicloNegativo = true;
            }
        }

        return new ResultadoTodosCaminhos(dist, pred, cicloNegativo);
    }
}
