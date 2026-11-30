import java.util.ArrayDeque;
import java.util.Arrays;
import java.util.Queue;

public class FordFulkerson {

    public static ResultadoFluxo executar(AdjMatrixGraph grafo, int origem, int destino) {
        if (grafo.type() != GraphType.DIRECTED) {
            throw new IllegalArgumentException("Use uma rede dirigida.");
        }
        int n = grafo.numVertices();
        if (origem < 0 || origem >= n || destino < 0 || destino >= n) {
            throw new IndexOutOfBoundsException("Origem ou destino invalido.");
        }
        if (origem == destino) {
            throw new IllegalArgumentException("Origem e destino devem ser distintos.");
        }

        double[][] residual = new double[n][n];

        // Copia a matriz de capacidades. O grafo de entrada fica intacto.
        for (int u = 0; u < n; u++) {
            for (int v = 0; v < n; v++) {
                Edge e = grafo.getEdge(u, v);
                if (e == null) {
                    continue;
                }
                if (e.getWeight() < 0) {
                    throw new IllegalArgumentException("Capacidade negativa.");
                }
                // Segue a hipotese das aulas: sem arestas antiparalelas.
                if (grafo.getEdge(v, u) != null) {
                    throw new IllegalArgumentException("Arestas antiparalelas: transforme a rede antes.");
                }
                residual[u][v] = e.getWeight();
            }
        }

        double valor = 0;
        int[] pred = new int[n];

        // Busca caminhos aumentadores por BFS (versao Edmonds-Karp).
        while (buscarCaminho(residual, origem, destino, pred)) {
            double aumento = Double.POSITIVE_INFINITY;

            // O gargalo e a menor capacidade residual ao longo do caminho.
            for (int v = destino; v != origem; v = pred[v]) {
                int u = pred[v];
                aumento = Math.min(aumento, residual[u][v]);
            }

            // Atualiza capacidades residuais direta e inversa.
            for (int v = destino; v != origem; v = pred[v]) {
                int u = pred[v];
                residual[u][v] -= aumento;
                residual[v][u] += aumento;
            }
            valor += aumento;
        }

        // A ultima BFS (sem caminho) encontrou todos os vertices
        // alcancaveis da origem: esse e o lado S do corte minimo.
        boolean[] ladoOrigem = new boolean[n];
        for (int v = 0; v < n; v++) {
            ladoOrigem[v] = pred[v] != -1;
        }

        double[][] fluxo = new double[n][n];
        double capacidadeCorte = 0;
        for (Edge e : grafo.edges()) {
            int u = e.getU().getId();
            int v = e.getV().getId();
            // Sem antiparalelas, a capacidade residual inversa e o fluxo atual.
            fluxo[u][v] = residual[v][u];
            if (ladoOrigem[u] && !ladoOrigem[v]) {
                capacidadeCorte += e.getWeight();
            }
        }

        return new ResultadoFluxo(valor, fluxo, ladoOrigem, capacidadeCorte);
    }

    private static boolean buscarCaminho(double[][] residual, int origem,
            int destino, int[] pred) {
        Arrays.fill(pred, -1);
        pred[origem] = origem;

        Queue<Integer> fila = new ArrayDeque<>();
        fila.add(origem);

        while (!fila.isEmpty()) {
            int u = fila.remove();
            for (int v = 0; v < residual.length; v++) {
                if (pred[v] == -1 && residual[u][v] > 0) {
                    pred[v] = u;
                    if (v == destino) {
                        return true;
                    }
                    fila.add(v);
                }
            }
        }
        return false;
    }
}
