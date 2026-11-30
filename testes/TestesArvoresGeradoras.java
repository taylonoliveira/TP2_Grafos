import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class TestesArvoresGeradoras {

    private static int verificacoes;

    public static void main(String[] args) {
        testarExemplo();
        testarPesos();
        testarLimites();
        testarGrafosAleatorios();
        System.out.println("Arvores geradoras minimas: " + verificacoes + " verificacoes aprovadas.");
    }

    private static void testarExemplo() {
        IGraph g = new AdjListGraph(5, GraphType.UNDIRECTED);
        g.addEdge(0, 1, 2);
        g.addEdge(0, 3, 6);
        g.addEdge(1, 2, 3);
        g.addEdge(1, 3, 8);
        g.addEdge(1, 4, 5);
        g.addEdge(2, 4, 7);
        g.addEdge(3, 4, 9);

        List<Edge> original = new ArrayList<>(g.edges());
        conferirArvore(g, Kruskal.executar(g), 16);
        for (int raiz = 0; raiz < g.numVertices(); raiz++) {
            conferirArvore(g, Prim.executar(g, raiz), 16);
        }
        verificar(g.edges().equals(original), "Grafo original preservado.");
    }

    private static void testarPesos() {
        IGraph g = new AdjListGraph(4, GraphType.UNDIRECTED);
        g.addEdge(1, 0, -3);
        g.addEdge(2, 1, 0);
        g.addEdge(3, 2, 2);
        g.addEdge(0, 3, 2);
        g.addEdge(0, 2, 4);
        conferirArvore(g, Kruskal.executar(g), -1);
        conferirArvore(g, Prim.executar(g, 3), -1);
    }

    private static void testarLimites() {
        IGraph isolado = new AdjListGraph(1, GraphType.UNDIRECTED);
        conferirArvore(isolado, Kruskal.executar(isolado), 0);
        conferirArvore(isolado, Prim.executar(isolado, 0), 0);

        IGraph desconexo = new AdjListGraph(4, GraphType.UNDIRECTED);
        desconexo.addEdge(0, 1);
        desconexo.addEdge(2, 3);
        rejeitar(IllegalArgumentException.class, () -> Kruskal.executar(desconexo));
        rejeitar(IllegalArgumentException.class, () -> Prim.executar(desconexo, 0));

        IGraph dirigido = new AdjListGraph(2, GraphType.DIRECTED);
        dirigido.addEdge(0, 1);
        rejeitar(IllegalArgumentException.class, () -> Kruskal.executar(dirigido));
        rejeitar(IllegalArgumentException.class, () -> Prim.executar(dirigido, 0));

        IGraph vazio = new AdjListGraph(0, GraphType.UNDIRECTED);
        rejeitar(IllegalArgumentException.class, () -> Kruskal.executar(vazio));
        rejeitar(IllegalArgumentException.class, () -> Prim.executar(vazio, 0));
        rejeitar(IndexOutOfBoundsException.class, () -> Prim.executar(isolado, -1));
        rejeitar(IndexOutOfBoundsException.class, () -> Prim.executar(isolado, 1));
    }

    // Com grafos pequenos, examinamos todas as combinacoes de n-1
    // arestas para achar independentemente o menor custo possivel.
    private static void testarGrafosAleatorios() {
        Random random = new Random(123);
        for (int caso = 0; caso < 30; caso++) {
            int n = 5;
            IGraph g = new AdjListGraph(n, GraphType.UNDIRECTED);

            // Uma cadeia garante que o grafo e conexo.
            for (int u = 0; u < n - 1; u++) {
                g.addEdge(u, u + 1, random.nextInt(15) - 5);
            }
            for (int u = 0; u < n; u++) {
                for (int v = u + 2; v < n; v++) {
                    if (random.nextBoolean()) {
                        g.addEdge(u, v, random.nextInt(15) - 5);
                    }
                }
            }

            double minimo = menorCustoExaustivo(g);
            conferirArvore(g, Kruskal.executar(g), minimo);
            conferirArvore(g, Prim.executar(g, caso % n), minimo);
        }
    }

    private static double menorCustoExaustivo(IGraph g) {
        List<Edge> arestas = g.edges();
        int n = g.numVertices();
        double menor = Double.POSITIVE_INFINITY;
        for (int mascara = 0; mascara < (1 << arestas.size()); mascara++) {
            if (Integer.bitCount(mascara) != n - 1) {
                continue;
            }
            List<Edge> candidata = new ArrayList<>();
            for (int i = 0; i < arestas.size(); i++) {
                if ((mascara & (1 << i)) != 0) {
                    candidata.add(arestas.get(i));
                }
            }
            if (conexa(n, candidata)) {
                menor = Math.min(menor, custo(candidata));
            }
        }
        return menor;
    }

    private static void conferirArvore(IGraph g, List<Edge> arvore, double esperado) {
        verificar(arvore.size() == g.numVertices() - 1, "V-1 arestas");
        verificar(g.edges().containsAll(arvore), "Arestas pertencem ao grafo");
        verificar(conexa(g.numVertices(), arvore), "Arvore conecta todos os vertices");
        verificar(Math.abs(custo(arvore) - esperado) < 1e-9, "Custo minimo");
    }

    private static boolean conexa(int n, List<Edge> arestas) {
        IGraph candidata = new AdjListGraph(n, GraphType.UNDIRECTED);
        for (Edge e : arestas) {
            try {
                candidata.addEdge(e.getU().getId(), e.getV().getId(), e.getWeight());
            } catch (IllegalArgumentException ex) {
                return false;
            }
        }
        return BFS.executar(candidata, 0).size() == n;
    }

    private static double custo(List<Edge> arestas) {
        double total = 0;
        for (Edge e : arestas) {
            total += e.getWeight();
        }
        return total;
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
