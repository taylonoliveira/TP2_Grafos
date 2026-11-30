import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;

public class TestesBenchmark {
    private static int testes = 0;

    public static void main(String[] args) throws Exception {
        Path temporario = Files.createTempFile("tp2-paralelas", ".gr");
        try {
            Files.writeString(temporario, "p sp 4 7\n"
                    + "a 1 2 7\na 1 2 3\na 1 2 9\na 2 3 0\n"
                    + "a 1 3 10\na 2 4 5\na 3 4 1\n");
            LeitorExperimento.Dados d = LeitorExperimento.ler(temporario);
            conferir(d.vertices == 4, "Vertices incorretos");
            conferir(d.arestasNominais == 7 && d.arestasEfetivas == 5, "Contagem incorreta");
            conferir(d.paralelasRemovidas() == 2, "Paralelas incorretas");
            conferir(d.pesoMinimo == 0 && d.pesoMaximo == 10, "Pesos incorretos");
            conferir(d.densidadeNominal() == 7.0 / 12 && d.densidadeEfetiva() == 5.0 / 12,
                    "Densidade incorreta");
            double[] esperado = {0, 3, 3, 4};
            for (boolean matriz : new boolean[]{false, true}) {
                IGraph g = d.construir(matriz);
                conferir(g.numEdges() == 5, "Arestas efetivas");
                conferir(g.getEdge(0, 1).getWeight() == 3, "Nao manteve menor peso");
                conferir(g.getEdge(1, 2).getWeight() == 0, "Perdeu peso zero");
                conferir(g.getEdge(1, 0) == null, "Inseriu aresta reversa");
                conferir(Arrays.equals(esperado, Dijkstra.executar(g, 0).getDistancias()), "Dijkstra");
                conferir(Arrays.equals(esperado, BellmanFord.executar(g, 0).getDistancias()), "Bellman-Ford");
            }

            // Leitura deve falhar com capacidade/peso negativo, laco, vertice
            // fora do intervalo, formato ou numero de linhas incorreto.
            for (String invalido : new String[]{
                "p sp 2 1\na 1 2 -1\n",
                "p sp 2 1\na 1 1 0\n",
                "p sp 2 1\na 1 3 1\n",
                "p sp 2 1\na 1 2 NaN\n",
                "p sp 2 2\na 1 2 1\n",
                "p sp 2 1\nz 1 2 1\n"
            }) {
                Files.writeString(temporario, invalido);
                try {
                    LeitorExperimento.ler(temporario);
                    throw new AssertionError("Esperava entrada invalida.");
                } catch (IOException e) {
                    testes++;
                }
            }
        } finally {
            Files.deleteIfExists(temporario);
        }

        // Contagens independentes dos arquivos originais do professor.
        int[][] efetivas = {
            {1773,3266,4438,5391,6215},
            {7205,13072,17929,21907,25167},
            {45108,82141,112525,137330,157800}
        };
        int[] tamanhos = {100, 200, 500};
        Path pasta = Path.of(args.length > 0 ? args[0] : "entradas/oficiais");
        for (int i = 0; i < tamanhos.length; i++) {
            int n = tamanhos[i];
            for (int j = 0; j < 5; j++) {
                int e = n * (n - 1) * (j + 1) / 5;
                LeitorExperimento.Dados d = LeitorExperimento.ler(
                        pasta.resolve("sample" + n + "-" + e + ".gr"));
                conferir(d.vertices == n, "Tamanho oficial");
                conferir(d.arestasNominais == e, "Arestas nominais oficiais");
                conferir(d.arestasEfetivas == efetivas[i][j], "Arestas efetivas oficiais");
                conferir(d.pesoMinimo == 0 && d.pesoMaximo == 99, "Intervalo oficial");
            }
        }
        System.out.println("Benchmark e entradas oficiais: " + testes + " verificacoes aprovadas.");
    }

    private static void conferir(boolean condicao, String mensagem) {
        if (!condicao) throw new AssertionError(mensagem);
        testes++;
    }
}
