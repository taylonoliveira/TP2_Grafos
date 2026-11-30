import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class ResultadoCaminhos {
    private final int origem;
    private final double[] distancias;
    private final int[] predecessores;
    private final boolean cicloNegativo;

    public ResultadoCaminhos(int origem, double[] distancias,
            int[] predecessores, boolean cicloNegativo) {
        this.origem = origem;
        this.distancias = distancias;
        this.predecessores = predecessores;
        this.cicloNegativo = cicloNegativo;
    }

    public boolean temCicloNegativo() {
        return cicloNegativo;
    }

    public double distancia(int v) {
        return distancias[v];
    }

    public int predecessor(int v) {
        return predecessores[v];
    }

    public double[] getDistancias() {
        return distancias.clone();
    }

    public List<Integer> caminhoAte(int destino) {
        if (cicloNegativo) {
            throw new IllegalStateException("Existe ciclo negativo alcancavel.");
        }

        List<Integer> caminho = new ArrayList<>();
        if (distancias[destino] == Double.POSITIVE_INFINITY) {
            return caminho;
        }

        // Volta pelos predecessores e depois inverte o caminho.
        int atual = destino;
        while (atual != -1) {
            caminho.add(atual);
            if (atual == origem) {
                break;
            }
            atual = predecessores[atual];
        }
        Collections.reverse(caminho);
        return caminho;
    }
}
