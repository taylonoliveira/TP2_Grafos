import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public class Kruskal {

    public static List<Edge> executar(IGraph grafo) {
        if (grafo.type() != GraphType.UNDIRECTED || grafo.numVertices() == 0) {
            throw new IllegalArgumentException("Kruskal requer um grafo nao dirigido e nao vazio.");
        }

        int n = grafo.numVertices();
        int[] pai = new int[n];
        int[] tamanho = new int[n];
        for (int i = 0; i < n; i++) {
            pai[i] = i;
            tamanho[i] = 1;
        }

        // Ordena uma copia para nao alterar a ordem do grafo original.
        List<Edge> arestas = new ArrayList<>(grafo.edges());
        arestas.sort(Comparator.comparingDouble(Edge::getWeight));

        List<Edge> arvore = new ArrayList<>();
        for (Edge aresta : arestas) {
            int u = encontrar(pai, aresta.getU().getId());
            int v = encontrar(pai, aresta.getV().getId());

            // Se estao em componentes diferentes, a aresta nao cria ciclo.
            if (u != v) {
                arvore.add(aresta);
                unir(pai, tamanho, u, v);
                if (arvore.size() == n - 1) {
                    break;
                }
            }
        }

        if (arvore.size() != n - 1) {
            throw new IllegalArgumentException("Grafo desconexo: nao existe AGM.");
        }
        return arvore;
    }

    // Encontra o representante e comprime o caminho.
    private static int encontrar(int[] pai, int v) {
        if (pai[v] != v) {
            pai[v] = encontrar(pai, pai[v]);
        }
        return pai[v];
    }

    // Une as duas componentes, ligando a menor a maior.
    private static void unir(int[] pai, int[] tamanho, int u, int v) {
        if (tamanho[u] < tamanho[v]) {
            pai[u] = v;
            tamanho[v] += tamanho[u];
        } else {
            pai[v] = u;
            tamanho[u] += tamanho[v];
        }
    }
}
