import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class ResultadoTodosCaminhos {
    private final double[][] distancias;
    private final int[][] predecessores;
    private final boolean cicloNegativo;

    public ResultadoTodosCaminhos(double[][] distancias,
            int[][] predecessores, boolean cicloNegativo) {
        this.distancias = distancias;
        this.predecessores = predecessores;
        this.cicloNegativo = cicloNegativo;
    }

    public boolean temCicloNegativo() {
        return cicloNegativo;
    }

    public double distancia(int origem, int destino) {
        return distancias[origem][destino];
    }

    public int predecessor(int origem, int destino) {
        return predecessores[origem][destino];
    }

    public List<Integer> caminhoAte(int origem, int destino) {
        if (cicloNegativo) {
            throw new IllegalStateException("Existe ciclo negativo no grafo.");
        }
        List<Integer> caminho = new ArrayList<>();
        if (distancia(origem, destino) == Double.POSITIVE_INFINITY) {
            return caminho;
        }

        // Volta do destino ate a origem, seguindo a linha de predecessores.
        int atual = destino;
        caminho.add(atual);
        while (atual != origem) {
            atual = predecessores[origem][atual];
            if (atual == -1 || caminho.size() >= distancias.length) {
                throw new IllegalStateException("Sequencia de predecessores invalida.");
            }
            caminho.add(atual);
        }
        Collections.reverse(caminho);
        return caminho;
    }
}
