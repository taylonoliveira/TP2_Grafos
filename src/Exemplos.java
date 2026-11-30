// Grafos pequenos utilizados pelo menu e pelos testes.
public class Exemplos {

    public static IGraph exemploBuscas(boolean matriz) {
        IGraph grafo = matriz
                ? new AdjMatrixGraph(5, GraphType.DIRECTED)
                : new AdjListGraph(5, GraphType.DIRECTED);

        grafo.addEdge(0, 1);
        grafo.addEdge(0, 2);
        grafo.addEdge(1, 3);
        grafo.addEdge(2, 3);
        grafo.addEdge(3, 4);
        return grafo;
    }

    public static IGraph exemploAGM() {
        // Conforme o material da disciplina: lista de adjacencia.
        IGraph grafo = new AdjListGraph(5, GraphType.UNDIRECTED);

        grafo.addEdge(0, 1, 2);
        grafo.addEdge(0, 3, 6);
        grafo.addEdge(1, 2, 3);
        grafo.addEdge(1, 3, 8);
        grafo.addEdge(1, 4, 5);
        grafo.addEdge(2, 4, 7);
        grafo.addEdge(3, 4, 9);
        return grafo;
    }

    public static IGraph exemploCaminhos(boolean matriz) {
        IGraph grafo = matriz
                ? new AdjMatrixGraph(5, GraphType.DIRECTED)
                : new AdjListGraph(5, GraphType.DIRECTED);
        grafo.addEdge(0, 1, 10);
        grafo.addEdge(0, 3, 5);
        grafo.addEdge(1, 2, 1);
        grafo.addEdge(1, 3, 2);
        grafo.addEdge(2, 4, 4);
        grafo.addEdge(3, 1, 3);
        grafo.addEdge(3, 2, 9);
        grafo.addEdge(3, 4, 2);
        grafo.addEdge(4, 0, 7);
        grafo.addEdge(4, 2, 6);
        return grafo;
    }

    public static AdjMatrixGraph exemploFloyd() {
        // Exemplo classico de caminhos minimos com pesos negativos.
        return criar(5, new int[][]{
            {0,1,3}, {0,2,8}, {0,4,-4},
            {1,3,1}, {1,4,7}, {2,1,4},
            {3,0,2}, {3,2,-5}, {4,3,6}
        });
    }

    public static AdjMatrixGraph exemploFluxo() {
        // Primeiro exemplo de fluxo maximo do material da aula.
        return criar(6, new int[][]{
            {0,1,16}, {0,2,13}, {1,3,12}, {2,1,4}, {2,4,14},
            {3,2,9}, {3,5,20}, {4,3,7}, {4,5,4}
        });
    }

    public static AdjMatrixGraph outroExemploFluxo() {
        // Segundo exemplo do material da aula.
        return criar(6, new int[][]{
            {0,1,7}, {0,4,4}, {1,2,5}, {1,3,3},
            {2,5,8}, {3,2,3}, {3,5,5}, {4,1,3}, {4,3,2}
        });
    }

    private static AdjMatrixGraph criar(int n, int[][] arestas) {
        AdjMatrixGraph g = new AdjMatrixGraph(n, GraphType.DIRECTED);
        for (int[] e : arestas) {
            g.addEdge(e[0], e[1], e[2]);
        }
        return g;
    }
}
