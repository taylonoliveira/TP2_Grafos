import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.util.Scanner;
import java.util.regex.Pattern;

public class TestesMenu {
    private static int testes = 0;

    public static void main(String[] args) {
        // Uma sessao executa os nove algoritmos (11 execucoes, pois
        // Dijkstra e Bellman-Ford sao executados tanto em LA quanto em MA).
        String saida = simular("1\n2\n3\n4\n5\n6\n3\n7\n3\n8\n9\n0\n");

        String[] cabecalhos = {
            "=== BFS (LA) ===", "=== DFS (LA) ===",
            "=== Ordenacao topologica (LA) ===", "=== Kruskal (LA) ===",
            "=== Prim (LA) ===", "=== Dijkstra (LA) ===",
            "=== Dijkstra (MA) ===", "=== Bellman-Ford (LA) ===",
            "=== Bellman-Ford (MA) ===", "=== Floyd-Warshall (MA) ===",
            "=== Ford-Fulkerson (MA) ==="
        };
        for (String cabecalho : cabecalhos) {
            conferir(contar(saida, cabecalho) == 1, "Opcao nao executada: " + cabecalho);
        }

        conferir(saida.contains("Resultado: [0, 1, 2, 3, 4]"), "Resultado BFS");
        conferir(saida.contains("Resultado: [0, 1, 3, 4, 2]"), "Resultado DFS");
        conferir(saida.contains("Resultado: [0, 2, 1, 3, 4]"), "Resultado topologica");
        conferir(contar(saida, "Peso total: 16.00") == 2, "Peso da AGM");
        conferir(contar(saida, "Destino 2: distancia = 9.0") == 4, "Distancias de origem unica");
        conferir(saida.contains("Matriz de distancias minimas:"), "Matriz Floyd");
        conferir(saida.contains("Caminho de 0 a 2: [0, 4, 3, 2]"), "Caminho Floyd");
        conferir(saida.contains("Fluxo maximo: 23.0"), "Fluxo maximo");
        conferir(saida.contains("Capacidade do corte: 23.0"), "Corte minimo");
        conferir(contar(saida, "Grafo de entrada:") == 11, "Entradas nao apresentadas");
        conferir(contar(saida, "Tempo: ") == 11, "Faltam tempos de execucao");
        conferir(Pattern.compile("^Tempo: [0-9]+\\.[0-9]{6} ms$", Pattern.MULTILINE)
                .matcher(saida).results().count() == 11, "Formato dos tempos incorreto");
        conferir(saida.contains("Programa encerrado."), "Nao encerrou o programa");

        // Escolhas individuais de representacao.
        for (int algoritmo : new int[]{6, 7}) {
            String nome = algoritmo == 6 ? "Dijkstra" : "Bellman-Ford";
            for (int escolha : new int[]{1, 2}) {
                saida = simular(algoritmo + "\n" + escolha + "\n0\n");
                String representacao = escolha == 1 ? "LA" : "MA";
                conferir(saida.contains("=== " + nome + " (" + representacao + ") ==="),
                        "Representacao incorreta");
                conferir(contar(saida, "Tempo: ") == 1, "Executou outra representacao");
            }
        }

        // Voltar nos submenus nao executa algoritmo nem encerra o menu.
        saida = simular("6\n0\n7\n0\n1\n0\n");
        conferir(contar(saida, "Tempo: ") == 1 && saida.contains("=== BFS (LA) ==="),
                "Voltar no submenu falhou");

        // Letras, numeros fora do intervalo e linhas vazias.
        saida = simular("abc\n-1\n10\n\n6\n99\ny\n 2 \n0\n");
        conferir(contar(saida, "Opcao invalida.") == 6, "Validacao de entrada falhou");
        conferir(saida.contains("=== Dijkstra (MA) ==="), "Recuperacao apos erro falhou");
        conferir(contar(saida, "Tempo: ") == 1, "Execucao inesperada");

        // Encerramento direto e fim da entrada, inclusive dentro do submenu.
        for (String entrada : new String[]{"0\n", "", "6\n"}) {
            saida = simular(entrada);
            conferir(saida.contains("Programa encerrado."), "Fim de entrada nao tratado");
            conferir(!saida.contains("Tempo: "), "Executou sem opcao valida");
        }

        System.out.println("Menu: " + testes + " verificacoes aprovadas.");
    }

    private static String simular(String entrada) {
        // Captura a saida de uma sessao para verificar o menu automaticamente.
        PrintStream original = System.out;
        ByteArrayOutputStream bytes = new ByteArrayOutputStream();
        try (Scanner teclado = new Scanner(entrada);
                PrintStream captura = new PrintStream(bytes, true, StandardCharsets.UTF_8)) {
            System.setOut(captura);
            Menu.executar(teclado);
        } finally {
            System.setOut(original);
        }
        return bytes.toString(StandardCharsets.UTF_8);
    }

    private static int contar(String texto, String trecho) {
        int total = 0;
        int indice = 0;
        while ((indice = texto.indexOf(trecho, indice)) != -1) {
            total++;
            indice += trecho.length();
        }
        return total;
    }

    private static void conferir(boolean condicao, String mensagem) {
        if (!condicao) {
            throw new AssertionError(mensagem);
        }
        testes++;
    }
}
