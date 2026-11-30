import java.util.ArrayList;
import java.util.List;

public class DFS {
    public static List<Integer> executar(IGraph grafo, int origem) {
        if (origem < 0 || origem >= grafo.numVertices()) {
            throw new IndexOutOfBoundsException("Origem invalida: " + origem);
        }

        boolean[] visitado = new boolean[grafo.numVertices()];
        List<Integer> resultado = new ArrayList<>();
        visitar(grafo, origem, visitado, resultado);
        return resultado;
    }

    // Visita todos os componentes, inclusive vertices isolados.
    public static List<Integer> executarCompleto(IGraph grafo) {
        boolean[] visitado = new boolean[grafo.numVertices()];
        List<Integer> resultado = new ArrayList<>();

        for (int u = 0; u < grafo.numVertices(); u++) {
            if (!visitado[u]) {
                visitar(grafo, u, visitado, resultado);
            }
        }
        return resultado;
    }

    private static void visitar(IGraph grafo, int u,
            boolean[] visitado, List<Integer> resultado) {
        visitado[u] = true;
        resultado.add(u);

        for (Edge aresta : grafo.adj(u)) {
            int v = aresta.getU().getId() == u
                    ? aresta.getV().getId()
                    : aresta.getU().getId();

            if (!visitado[v]) {
                visitar(grafo, v, visitado, resultado);
            }
        }
    }
}
