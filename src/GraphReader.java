import java.io.BufferedReader;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Paths;

public class GraphReader {
    // Formato do TP2: c comentario, p sp V E, a u v peso.
    // No arquivo os vertices sao numerados de 1 a V; em Java, de 0 a V-1.
    public static IGraph read(String arquivo, boolean usarMatriz) throws IOException {
        IGraph grafo = null;
        int numArestas = -1;
        int linha = 0;

        try (BufferedReader leitor = Files.newBufferedReader(
                Paths.get(arquivo), StandardCharsets.UTF_8)) {
            String texto;

            while ((texto = leitor.readLine()) != null) {
                linha++;
                texto = texto.trim();
                if (texto.isEmpty()) {
                    continue;
                }
                String[] campos = texto.split("\\s+");
                if (campos[0].equals("c")) {
                    continue;
                }

                try {
                    if (campos[0].equals("p") && campos.length == 4 &&
                            campos[1].equals("sp") && grafo == null) {
                        int n = Integer.parseInt(campos[2]);
                        numArestas = Integer.parseInt(campos[3]);

                        if (numArestas < 0 || numArestas > (long) n * (n - 1)) {
                            throw new IllegalArgumentException("Numero de arestas invalido.");
                        }

                        if (usarMatriz) {
                            grafo = new AdjMatrixGraph(n, GraphType.DIRECTED);
                        } else {
                            grafo = new AdjListGraph(n, GraphType.DIRECTED);
                        }
                    } else if (campos[0].equals("a") && campos.length == 4 &&
                            grafo != null) {
                        int u = Integer.parseInt(campos[1]) - 1;
                        int v = Integer.parseInt(campos[2]) - 1;
                        double peso = Double.parseDouble(campos[3]);
                        grafo.addEdge(u, v, peso);
                    } else {
                        throw new IllegalArgumentException("Formato inesperado.");
                    }
                } catch (IllegalArgumentException | IndexOutOfBoundsException e) {
                    throw new IOException(arquivo + ":" + linha + ": " + e.getMessage(), e);
                }
            }
        }

        if (grafo == null || grafo.numEdges() != numArestas) {
            throw new IOException("Cabecalho ausente ou quantidade de arestas incorreta: " + arquivo);
        }

        return grafo;
    }
}
