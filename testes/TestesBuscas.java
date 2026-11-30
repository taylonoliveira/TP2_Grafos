import java.util.Arrays;
import java.util.HashSet;
import java.util.List;

public class TestesBuscas {
    private static int verificacoes;

    public static void main(String[] args) {
        for (boolean matriz : new boolean[]{false, true}) {
            IGraph g = criar(matriz, 6, GraphType.DIRECTED);
            g.addEdge(0, 1);
            g.addEdge(0, 2);
            g.addEdge(1, 3);
            g.addEdge(2, 3);
            g.addEdge(3, 4);
            // O vertice 5 esta isolado.
            verificar(BFS.executar(g, 0).equals(Arrays.asList(0, 1, 2, 3, 4)), "BFS");
            verificar(DFS.executar(g, 0).equals(Arrays.asList(0, 1, 3, 4, 2)), "DFS");
            verificar(BFS.executar(g, 5).equals(Arrays.asList(5)), "BFS isolado");
            verificar(DFS.executar(g, 5).equals(Arrays.asList(5)), "DFS isolado");
            verificar(DFS.executarCompleto(g).equals(Arrays.asList(0, 1, 3, 4, 2, 5)), "DFS completo");

            List<Integer> ordem = OrdenacaoTopologica.executar(g);
            verificar(ordem.size() == 6 && new HashSet<>(ordem).size() == 6, "Topologica inclui todos");
            for (Edge e : g.edges()) {
                verificar(ordem.indexOf(e.getU().getId()) < ordem.indexOf(e.getV().getId()),
                        "Precedencia topologica");
            }
            g.addEdge(4, 0);
            rejeitar(IllegalArgumentException.class, () -> OrdenacaoTopologica.executar(g));
            rejeitar(IndexOutOfBoundsException.class, () -> BFS.executar(g, -1));
            rejeitar(IndexOutOfBoundsException.class, () -> DFS.executar(g, 6));

            IGraph naoDirigido = criar(matriz, 3, GraphType.UNDIRECTED);
            naoDirigido.addEdge(1, 0);
            naoDirigido.addEdge(2, 1);
            verificar(BFS.executar(naoDirigido, 0).equals(Arrays.asList(0, 1, 2)), "BFS nao dirigido");
            verificar(DFS.executar(naoDirigido, 0).equals(Arrays.asList(0, 1, 2)), "DFS nao dirigido");
            rejeitar(IllegalArgumentException.class, () -> OrdenacaoTopologica.executar(naoDirigido));
            IGraph vazio = criar(matriz, 0, GraphType.DIRECTED);
            verificar(DFS.executarCompleto(vazio).isEmpty(), "DFS vazio");
            verificar(OrdenacaoTopologica.executar(vazio).isEmpty(), "Topologica vazia");
        }
        System.out.println("Buscas e ordenacao topologica: " + verificacoes + " verificacoes aprovadas.");
    }

    private static IGraph criar(boolean matriz, int n, GraphType tipo) {
        return matriz ? new AdjMatrixGraph(n, tipo) : new AdjListGraph(n, tipo);
    }

    private static void verificar(boolean condicao, String nome) {
        if (!condicao) {
            throw new AssertionError("Falha: " + nome);
        }
        verificacoes++;
    }

    private static void rejeitar(Class<? extends RuntimeException> tipo, Runnable acao) {
        try {
            acao.run();
        } catch (RuntimeException e) {
            verificar(tipo.isInstance(e), "Excecao esperada: " + tipo.getSimpleName());
            return;
        }
        throw new AssertionError("Excecao esperada: " + tipo.getSimpleName());
    }
}
