import java.util.List;
import java.util.Locale;
import java.util.Scanner;

public class Menu {

    public static void main(String[] args) {
        try (Scanner teclado = new Scanner(System.in)) {
            executar(teclado);
        }
    }

    public static void executar(Scanner teclado) {
        while (true) {
            mostrarMenu();
            int opcao = lerOpcao(teclado, "Escolha uma opcao: ", 9);

            switch (opcao) {
                case 0:
                    System.out.println("Programa encerrado.");
                    return;
                case 1:
                case 2:
                case 3:
                    demonstrarBusca(opcao);
                    break;
                case 4:
                case 5:
                    demonstrarAGM(opcao);
                    break;
                case 6:
                case 7:
                    escolherRepresentacao(teclado, opcao);
                    break;
                case 8:
                    demonstrarFloyd(Exemplos.exemploFloyd());
                    break;
                case 9:
                    demonstrarFluxo(Exemplos.exemploFluxo(), 0, 5);
                    break;
            }
        }
    }

    private static void mostrarMenu() {
        System.out.println("\n=======================================");
        System.out.println("       TP2 - ALGORITMOS DE GRAFOS");
        System.out.println("=======================================");
        System.out.println("1 - Busca em largura (BFS)");
        System.out.println("2 - Busca em profundidade (DFS)");
        System.out.println("3 - Ordenacao topologica");
        System.out.println("4 - Kruskal");
        System.out.println("5 - Prim");
        System.out.println("6 - Dijkstra");
        System.out.println("7 - Bellman-Ford");
        System.out.println("8 - Floyd-Warshall");
        System.out.println("9 - Ford-Fulkerson");
        System.out.println("0 - Sair");
        System.out.println("---------------------------------------");
    }

    // Le uma linha inteira; entradas invalidas nao encerram o programa.
    // O fim da entrada (EOF) equivale a escolher 0.
    private static int lerOpcao(Scanner teclado, String mensagem, int maximo) {
        while (true) {
            System.out.print(mensagem);
            if (!teclado.hasNextLine()) {
                System.out.println();
                return 0;
            }
            try {
                int opcao = Integer.parseInt(teclado.nextLine().trim());
                if (opcao >= 0 && opcao <= maximo) {
                    return opcao;
                }
            } catch (NumberFormatException e) {
                // Solicita outra opcao em vez de interromper a execucao.
            }
            System.out.println("Opcao invalida. Digite um numero de 0 a " + maximo + ".");
        }
    }

    private static void demonstrarBusca(int opcao) {
        IGraph grafo = Exemplos.exemploBuscas(false);
        String nome = opcao == 1 ? "BFS"
                : opcao == 2 ? "DFS" : "Ordenacao topologica";
        imprimirEntrada(nome, grafo);

        if (opcao != 3) {
            System.out.println("Origem: 0");
        }

        List<Integer> resultado;
        long inicio = System.nanoTime();
        if (opcao == 1) {
            resultado = BFS.executar(grafo, 0);
        } else if (opcao == 2) {
            resultado = DFS.executar(grafo, 0);
        } else {
            resultado = OrdenacaoTopologica.executar(grafo);
        }
        long tempo = System.nanoTime() - inicio;

        System.out.println("Resultado: " + resultado);
        imprimirTempo(tempo);
    }

    private static void demonstrarAGM(int opcao) {
        IGraph grafo = Exemplos.exemploAGM();
        imprimirEntrada(opcao == 4 ? "Kruskal" : "Prim", grafo);
        if (opcao == 5) {
            System.out.println("Origem: 0");
        }

        long inicio = System.nanoTime();
        List<Edge> arvore = opcao == 4
                ? Kruskal.executar(grafo)
                : Prim.executar(grafo, 0);
        long tempo = System.nanoTime() - inicio;

        System.out.println("Arestas da arvore geradora minima:");
        double custo = 0;
        for (Edge e : arvore) {
            imprimirAresta(e, false);
            custo += e.getWeight();
        }
        System.out.println("Total de arestas: " + arvore.size());
        System.out.printf(Locale.US, "Peso total: %.2f%n", custo);
        imprimirTempo(tempo);
    }

    private static void escolherRepresentacao(Scanner teclado, int algoritmo) {
        System.out.println("\nRepresentacao do grafo:");
        System.out.println("1 - Lista de adjacencia (LA)");
        System.out.println("2 - Matriz de adjacencia (MA)");
        System.out.println("3 - Ambas (LA e MA)");
        System.out.println("0 - Voltar");
        int escolha = lerOpcao(teclado, "Representacao: ", 3);

        if (escolha == 1 || escolha == 3) {
            demonstrarCaminhos(algoritmo, false);
        }
        if (escolha == 2 || escolha == 3) {
            demonstrarCaminhos(algoritmo, true);
        }
    }

    private static void demonstrarCaminhos(int algoritmo, boolean matriz) {
        IGraph grafo = Exemplos.exemploCaminhos(matriz);
        imprimirEntrada(algoritmo == 6 ? "Dijkstra" : "Bellman-Ford", grafo);
        System.out.println("Origem: 0");

        long inicio = System.nanoTime();
        ResultadoCaminhos resultado = algoritmo == 6
                ? Dijkstra.executar(grafo, 0)
                : BellmanFord.executar(grafo, 0);
        long tempo = System.nanoTime() - inicio;

        if (resultado.temCicloNegativo()) {
            System.out.println("Ciclo negativo alcancavel; solucao invalida.");
        } else {
            for (int v = 0; v < grafo.numVertices(); v++) {
                double d = resultado.distancia(v);
                System.out.println("Destino " + v + ": distancia = "
                        + (d == Double.POSITIVE_INFINITY ? "INF" : String.valueOf(d))
                        + ", predecessor = " + resultado.predecessor(v)
                        + ", caminho = " + resultado.caminhoAte(v));
            }
        }
        imprimirTempo(tempo);
    }

    private static void imprimirEntrada(String algoritmo, IGraph grafo) {
        boolean dirigido = grafo.type() == GraphType.DIRECTED;
        String representacao = grafo instanceof AdjMatrixGraph ? "MA" : "LA";
        System.out.println("\n=== " + algoritmo + " (" + representacao + ") ===");
        System.out.println("Grafo de entrada: " + (dirigido ? "dirigido" : "nao dirigido"));
        System.out.println("Vertices: " + grafo.numVertices()
                + "; arestas: " + grafo.numEdges());
        for (Edge e : grafo.edges()) {
            imprimirAresta(e, dirigido);
        }
    }

    private static void imprimirAresta(Edge e, boolean dirigido) {
        String seta = dirigido ? " -> " : " -- ";
        System.out.println(e.getU().getId() + seta + e.getV().getId()
                + " (peso " + e.getWeight() + ")");
    }

    private static void imprimirTempo(long tempo) {
        System.out.printf(Locale.US, "Tempo: %.6f ms%n", tempo / 1_000_000.0);
    }

    private static void demonstrarFloyd(AdjMatrixGraph g) {
        imprimirEntrada("Floyd-Warshall", g);
        long inicio = System.nanoTime();
        ResultadoTodosCaminhos r = FloydWarshall.executar(g);
        long tempo = System.nanoTime() - inicio;

        if (r.temCicloNegativo()) {
            System.out.println("Ciclo negativo detectado; solucao invalida.");
        } else {
            int n = g.numVertices();
            System.out.println("Matriz de distancias minimas:");
            imprimirCabecalho(n);
            for (int i = 0; i < n; i++) {
                System.out.printf("%8d", i);
                for (int j = 0; j < n; j++) {
                    double d = r.distancia(i, j);
                    System.out.printf(Locale.US, "%8s", d == Double.POSITIVE_INFINITY
                            ? "INF" : String.valueOf(d));
                }
                System.out.println();
            }

            System.out.println("Matriz de predecessores (- = sem predecessor):");
            imprimirCabecalho(n);
            for (int i = 0; i < n; i++) {
                System.out.printf("%8d", i);
                for (int j = 0; j < n; j++) {
                    int p = r.predecessor(i, j);
                    System.out.printf("%8s", p == -1 ? "-" : String.valueOf(p));
                }
                System.out.println();
            }
            if (n > 0) {
                int destino = Math.min(2, n - 1);
                System.out.println("Caminho de 0 a " + destino + ": " + r.caminhoAte(0, destino));
            }
        }
        imprimirTempo(tempo);
    }

    private static void demonstrarFluxo(AdjMatrixGraph g, int origem, int destino) {
        imprimirEntrada("Ford-Fulkerson", g);
        System.out.println("Origem: " + origem + "; destino: " + destino);
        long inicio = System.nanoTime();
        ResultadoFluxo r = FordFulkerson.executar(g, origem, destino);
        long tempo = System.nanoTime() - inicio;

        System.out.println("Fluxo / capacidade de cada aresta:");
        for (Edge e : g.edges()) {
            int u = e.getU().getId();
            int v = e.getV().getId();
            System.out.println(u + " -> " + v + ": " + r.fluxo(u, v) + " / " + e.getWeight());
        }
        System.out.println("Fluxo maximo: " + r.valor());
        System.out.println("Corte minimo: S = " + r.getLadoOrigem() + "; T = " + r.getLadoDestino());
        System.out.println("Capacidade do corte: " + r.capacidadeCorte());
        imprimirTempo(tempo);
    }

    private static void imprimirCabecalho(int n) {
        System.out.printf("%8s", "");
        for (int j = 0; j < n; j++) {
            System.out.printf("%8d", j);
        }
        System.out.println();
    }
}
