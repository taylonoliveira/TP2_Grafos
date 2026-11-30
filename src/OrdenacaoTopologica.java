import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class OrdenacaoTopologica {
    public static List<Integer> executar(IGraph grafo) {
        if (grafo.type() != GraphType.DIRECTED) {
            throw new IllegalArgumentException("O grafo precisa ser dirigido.");
        }

        int[] estado = new int[grafo.numVertices()];
        List<Integer> resultado = new ArrayList<>();

        for (int u = 0; u < grafo.numVertices(); u++) {
            if (estado[u] == 0) {
                visitar(grafo, u, estado, resultado);
            }
        }

        Collections.reverse(resultado);
        return resultado;
    }

    private static void visitar(IGraph grafo, int u,
            int[] estado, List<Integer> resultado) {
        // 0 = nao visitado, 1 = em processamento, 2 = concluido.
        estado[u] = 1;

        for (Edge aresta : grafo.adj(u)) {
            int v = aresta.getV().getId();

            if (estado[v] == 1) {
                throw new IllegalArgumentException("O grafo possui um ciclo.");
            }
            if (estado[v] == 0) {
                visitar(grafo, v, estado, resultado);
            }
        }

        estado[u] = 2;
        resultado.add(u);
    }
}
