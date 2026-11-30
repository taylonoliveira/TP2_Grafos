import java.util.ArrayList;
import java.util.LinkedList;
import java.util.List;
import java.util.Queue;

public class BFS {
    public static List<Integer> executar(IGraph grafo, int origem) {
        if (origem < 0 || origem >= grafo.numVertices()) {
            throw new IndexOutOfBoundsException("Origem invalida: " + origem);
        }

        boolean[] visitado = new boolean[grafo.numVertices()];
        Queue<Integer> fila = new LinkedList<>();
        List<Integer> resultado = new ArrayList<>();

        visitado[origem] = true;
        fila.add(origem);

        while (!fila.isEmpty()) {
            int u = fila.poll();
            resultado.add(u);

            for (Edge aresta : grafo.adj(u)) {
                int v = aresta.getU().getId() == u
                        ? aresta.getV().getId()
                        : aresta.getU().getId();

                if (!visitado[v]) {
                    visitado[v] = true;
                    fila.add(v);
                }
            }
        }
        return resultado;
    }
}
