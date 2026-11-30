import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.Random;

public class TestesRepresentacoes {
    private static int verificacoes = 0;

    public static void main(String[] args) throws IOException {
        for (boolean matriz : new boolean[]{false, true}) {
            testarDirigido(criar(matriz, 4, GraphType.DIRECTED));
            testarNaoDirigido(criar(matriz, 4, GraphType.UNDIRECTED));
            testarLimites(matriz);
            testarLeitura(matriz);
        }
        testarEquivalencia(GraphType.DIRECTED);
        testarEquivalencia(GraphType.UNDIRECTED);
        System.out.println("Todos os testes passaram: " + verificacoes + " verificacoes.");
    }

    private static IGraph criar(boolean matriz, int n, GraphType tipo) {
        if (matriz) {
            return new AdjMatrixGraph(n, tipo);
        }
        return new AdjListGraph(n, tipo);
    }

    private static void testarDirigido(IGraph g) {
        verificar(g.type() == GraphType.DIRECTED, "Tipo dirigido");
        verificar(g.numVertices() == 4, "Quantidade de vertices");
        verificar(g.numEdges() == 0, "Grafo inicialmente vazio");

        g.vertices().get(0).setLabel("A");
        verificar(g.vertices().get(0).getLabel().equals("A"), "Rotulo");
        verificar(g.vertices().get(3).getId() == 3, "ID");

        g.addEdge(0, 1);
        g.addEdge(1, 0, 0);
        g.addEdge(1, 2, -2.5);
        verificar(g.getEdge(0, 1).getWeight() == 1.0, "Peso padrao");
        verificar(g.getEdge(1, 0).getWeight() == 0.0, "Peso zero");
        verificar(g.getEdge(1, 2).getWeight() == -2.5, "Peso negativo");
        verificar(g.getEdge(2, 1) == null, "Direcao da aresta");
        verificar(g.adj(1).size() == 2, "Adjacencia de saida");
        verificar(g.adj(3).isEmpty(), "Vertice isolado");
        verificar(g.numEdges() == 3 && g.edges().size() == 3, "Contagem");
    }

    private static void testarNaoDirigido(IGraph g) {
        verificar(g.type() == GraphType.UNDIRECTED, "Tipo nao dirigido");
        g.addEdge(0, 1, 2.5);
        g.addEdge(2, 0);
        verificar(g.getEdge(0, 1) == g.getEdge(1, 0), "Aresta simetrica");
        verificar(g.getEdge(0, 2) == g.getEdge(2, 0), "Aresta simetrica 2");
        verificar(g.adj(0).size() == 2 && g.adj(1).size() == 1, "Adjacencia incidente");
        verificar(g.numEdges() == 2 && g.edges().size() == 2, "Contagem sem duplicar");
        esperarErro(IllegalArgumentException.class, () -> g.addEdge(1, 0));
        verificar(g.numEdges() == 2, "Duplicata nao modifica contagem");
    }

    private static void testarLimites(boolean matriz) {
        IGraph g = criar(matriz, 2, GraphType.DIRECTED);
        verificar(criar(matriz, 0, GraphType.DIRECTED).numVertices() == 0, "Grafo vazio");
        esperarErro(IllegalArgumentException.class, () -> criar(matriz, -1, GraphType.DIRECTED));
        esperarErro(IndexOutOfBoundsException.class, () -> g.addEdge(-1, 0));
        esperarErro(IndexOutOfBoundsException.class, () -> g.getEdge(0, 2));
        esperarErro(IndexOutOfBoundsException.class, () -> g.adj(2));
        esperarErro(IllegalArgumentException.class, () -> g.addEdge(0, 0));
        esperarErro(IllegalArgumentException.class, () -> g.addEdge(0, 1, Double.NaN));
        g.addEdge(0, 1);
        esperarErro(IllegalArgumentException.class, () -> g.addEdge(0, 1));
        esperarErro(UnsupportedOperationException.class, () -> g.edges().clear());
        esperarErro(UnsupportedOperationException.class, () -> g.adj(0).clear());
        verificar(g.numEdges() == 1, "Estrutura protegida");
    }

    private static void testarLeitura(boolean matriz) throws IOException {
        IGraph g = GraphReader.read("entradas/exemplo.gr", matriz);
        verificar(g.numVertices() == 5 && g.numEdges() == 8, "Leitura do cabecalho");
        verificar(g.getEdge(0, 2).getWeight() == 0.0, "Leitura e conversao de IDs");
        verificar(g.getEdge(2, 0) == null, "Ausencia de aresta");
        verificar(g.getEdge(4, 1).getWeight() == 4.0, "Ultimo vertice");

        Path arquivo = Files.createTempFile("tp2-invalido", ".gr");
        try {
            Files.write(arquivo, Arrays.asList("p sp 2 1", "a 1 3 1"));
            try {
                GraphReader.read(arquivo.toString(), matriz);
                throw new AssertionError("Leitor aceitou vertice inexistente.");
            } catch (IOException e) {
                verificar(true, "Leitor rejeita arquivo invalido");
            }
        } finally {
            Files.deleteIfExists(arquivo);
        }
    }

    // Dois grafos recebem os mesmos vertices, arestas e pesos.
    // A ordem interna das listas pode variar, mas a estrutura deve ser igual.
    private static void testarEquivalencia(GraphType tipo) {
        int n = 12;
        IGraph lista = new AdjListGraph(n, tipo);
        IGraph matriz = new AdjMatrixGraph(n, tipo);
        Random random = new Random(123);

        for (int u = 0; u < n; u++) {
            for (int v = 0; v < n; v++) {
                if (u == v || (tipo == GraphType.UNDIRECTED && u > v)) {
                    continue;
                }
                if (random.nextBoolean()) {
                    double peso = random.nextInt(11) - 5;
                    lista.addEdge(u, v, peso);
                    matriz.addEdge(u, v, peso);
                }
            }
        }

        verificar(lista.numEdges() == matriz.numEdges(), "Total equivalente");
        for (int u = 0; u < n; u++) {
            verificar(lista.adj(u).size() == matriz.adj(u).size(), "Grau equivalente");
            for (int v = 0; v < n; v++) {
                Edge a = lista.getEdge(u, v);
                Edge b = matriz.getEdge(u, v);
                verificar((a == null && b == null) ||
                        (a != null && b != null && a.getWeight() == b.getWeight()),
                        "Equivalencia de arestas");
            }
        }
    }

    private static void verificar(boolean condicao, String descricao) {
        if (!condicao) {
            throw new AssertionError("Falhou: " + descricao);
        }
        verificacoes++;
    }

    private static void esperarErro(Class<? extends RuntimeException> tipo, Runnable acao) {
        try {
            acao.run();
        } catch (RuntimeException e) {
            verificar(tipo.isInstance(e), "Tipo de excecao");
            return;
        }
        throw new AssertionError("Excecao esperada: " + tipo.getSimpleName());
    }
}
