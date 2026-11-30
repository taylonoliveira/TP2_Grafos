import java.util.ArrayList;
import java.util.List;

public class ResultadoFluxo {
    private final double valor;
    private final double[][] fluxos;
    private final boolean[] ladoOrigem;
    private final double capacidadeCorte;

    public ResultadoFluxo(double valor, double[][] fluxos,
            boolean[] ladoOrigem, double capacidadeCorte) {
        this.valor = valor;
        this.fluxos = fluxos;
        this.ladoOrigem = ladoOrigem;
        this.capacidadeCorte = capacidadeCorte;
    }

    public double valor() {
        return valor;
    }

    public double fluxo(int u, int v) {
        return fluxos[u][v];
    }

    public List<Integer> getLadoOrigem() {
        return verticesDoLado(true);
    }

    public List<Integer> getLadoDestino() {
        return verticesDoLado(false);
    }

    private List<Integer> verticesDoLado(boolean lado) {
        List<Integer> vertices = new ArrayList<>();
        for (int v = 0; v < ladoOrigem.length; v++) {
            if (ladoOrigem[v] == lado) {
                vertices.add(v);
            }
        }
        return vertices;
    }

    public double capacidadeCorte() {
        return capacidadeCorte;
    }
}
