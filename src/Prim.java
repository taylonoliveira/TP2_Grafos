import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
import java.util.PriorityQueue;

public class Prim {

    // Uma entrada da fila guarda o vertice e sua chave naquele momento.
    private static class Entrada {
        int vertice;
        double chave;

        Entrada(int vertice, double chave) {
            this.vertice = vertice;
            this.chave = chave;
        }
    }

    public static List<Edge> executar(IGraph grafo, int origem) {
        if (grafo.type() != GraphType.UNDIRECTED || grafo.numVertices() == 0) {
            throw new IllegalArgumentException("Prim requer um grafo nao dirigido e nao vazio.");
        }

        int n = grafo.numVertices();
        if (origem < 0 || origem >= n) {
            throw new IndexOutOfBoundsException("Origem invalida: " + origem);
        }

        boolean[] naArvore = new boolean[n];
        double[] chave = new double[n];
        Edge[] predecessor = new Edge[n];
        Arrays.fill(chave, Double.POSITIVE_INFINITY);

        PriorityQueue<Entrada> fila = new PriorityQueue<>(
                Comparator.comparingDouble(e -> e.chave));

        List<Edge> arvore = new ArrayList<>();
        chave[origem] = 0;
        fila.add(new Entrada(origem, 0));

        while (!fila.isEmpty()) {
            int u = fila.poll().vertice;

            // Entradas antigas da fila sao descartadas.
            if (naArvore[u]) {
                continue;
            }

            naArvore[u] = true;
            if (predecessor[u] != null) {
                arvore.add(predecessor[u]);
            }

            for (Edge aresta : grafo.adj(u)) {
                int v = aresta.getU().getId() == u
                        ? aresta.getV().getId()
                        : aresta.getU().getId();

                if (!naArvore[v] && aresta.getWeight() < chave[v]) {
                    chave[v] = aresta.getWeight();
                    predecessor[v] = aresta;

                    // PriorityQueue nao tem diminui-chave:
                    // inserimos a chave atualizada e ignoramos as antigas.
                    fila.add(new Entrada(v, chave[v]));
                }
            }
        }

        if (arvore.size() != n - 1) {
            throw new IllegalArgumentException("Grafo desconexo: nao existe AGM.");
        }
        return arvore;
    }
}
