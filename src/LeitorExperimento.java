import java.io.BufferedReader;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;

// Le os arquivos oficiais sem alterar o leitor de grafos simples do TP2.
public class LeitorExperimento {
    public static class Dados {
        public final int vertices;
        public final int arestasNominais;
        public final int arestasEfetivas;
        public final double pesoMinimo;
        public final double pesoMaximo;
        private final double[][] pesos;

        private Dados(int vertices, int nominais, int efetivas,
                double min, double max, double[][] pesos) {
            this.vertices = vertices;
            this.arestasNominais = nominais;
            this.arestasEfetivas = efetivas;
            this.pesoMinimo = min;
            this.pesoMaximo = max;
            this.pesos = pesos;
        }

        public int paralelasRemovidas() {
            return arestasNominais - arestasEfetivas;
        }

        public double densidadeNominal() {
            return vertices > 1 ? arestasNominais / ((double) vertices * (vertices - 1)) : 0;
        }

        public double densidadeEfetiva() {
            return vertices > 1 ? arestasEfetivas / ((double) vertices * (vertices - 1)) : 0;
        }

        // Mesma ordem de insercao para LA e MA; fora da cronometragem.
        public IGraph construir(boolean matriz) {
            IGraph g = matriz ? new AdjMatrixGraph(vertices, GraphType.DIRECTED)
                    : new AdjListGraph(vertices, GraphType.DIRECTED);
            for (int u = 0; u < vertices; u++) {
                for (int v = 0; v < vertices; v++) {
                    if (pesos[u][v] != Double.POSITIVE_INFINITY) {
                        g.addEdge(u, v, pesos[u][v]);
                    }
                }
            }
            return g;
        }
    }

    public static Dados ler(Path arquivo) throws IOException {
        int n = 0, declaradas = -1, lidas = 0, distintas = 0, linha = 0;
        double min = Double.POSITIVE_INFINITY, max = Double.NEGATIVE_INFINITY;
        double[][] pesos = null;

        try (BufferedReader leitor = Files.newBufferedReader(arquivo, StandardCharsets.UTF_8)) {
            String texto;
            while ((texto = leitor.readLine()) != null) {
                linha++;
                texto = texto.trim();
                if (texto.isEmpty()) continue;
                String[] campos = texto.split("\\s+");
                if (campos[0].equals("c")) continue;
                try {
                    if (campos[0].equals("p") && campos.length == 4
                            && campos[1].equals("sp") && pesos == null) {
                        n = Integer.parseInt(campos[2]);
                        declaradas = Integer.parseInt(campos[3]);
                        if (n < 1 || declaradas < 0) {
                            throw new IllegalArgumentException("Cabecalho invalido.");
                        }
                        pesos = new double[n][n];
                        for (double[] row : pesos) Arrays.fill(row, Double.POSITIVE_INFINITY);
                    } else if (campos[0].equals("a") && campos.length == 4 && pesos != null) {
                        int u = Integer.parseInt(campos[1]) - 1;
                        int v = Integer.parseInt(campos[2]) - 1;
                        double w = Double.parseDouble(campos[3]);
                        if (u < 0 || u >= n || v < 0 || v >= n || u == v
                                || !Double.isFinite(w) || w < 0) {
                            throw new IllegalArgumentException("Aresta invalida no experimento.");
                        }

                        lidas++;
                        min = Math.min(min, w);
                        max = Math.max(max, w);
                        if (pesos[u][v] == Double.POSITIVE_INFINITY) distintas++;
                        // Arestas paralelas: menor peso preserva as distancias minimas.
                        pesos[u][v] = Math.min(pesos[u][v], w);
                    } else {
                        throw new IllegalArgumentException("Formato inesperado.");
                    }
                } catch (IllegalArgumentException e) {
                    throw new IOException(arquivo + ":" + linha + ": " + e.getMessage(), e);
                }
            }
        }
        if (pesos == null || lidas != declaradas) {
            throw new IOException("Cabecalho ausente ou quantidade incorreta: " + arquivo);
        }
        return new Dados(n, declaradas, distintas, min, max, pesos);
    }
}
