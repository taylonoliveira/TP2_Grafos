import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class AdjMatrixGraph implements IGraph {
    private final List<Vertex> vertices;
    private final List<Edge> edges;
    private final Edge[][] matrix;
    private final GraphType type;

    public AdjMatrixGraph(int numVertices, GraphType type) {
        if (numVertices < 0 || type == null) {
            throw new IllegalArgumentException("Numero de vertices ou tipo invalido.");
        }
        this.type = type;
        vertices = new ArrayList<>();
        edges = new ArrayList<>();
        matrix = new Edge[numVertices][numVertices];

        for (int i = 0; i < numVertices; i++) {
            vertices.add(new Vertex(i));
        }
    }

    public GraphType type() {
        return type;
    }

    public List<Vertex> vertices() {
        return Collections.unmodifiableList(vertices);
    }

    public List<Edge> edges() {
        return Collections.unmodifiableList(edges);
    }

    public void addEdge(int u, int v) {
        addEdge(u, v, 1.0);
    }

    public void addEdge(int u, int v, double weight) {
        validateVertex(u);
        validateVertex(v);
        if (u == v || !Double.isFinite(weight) || matrix[u][v] != null) {
            throw new IllegalArgumentException("Laco, peso invalido ou aresta duplicada.");
        }
        Edge edge = new Edge(vertices.get(u), vertices.get(v), weight);
        edges.add(edge);
        matrix[u][v] = edge;

        // Aresta nao dirigida: as duas posicoes apontam para o mesmo objeto.
        if (type == GraphType.UNDIRECTED) {
            matrix[v][u] = edge;
        }
    }

    public Edge getEdge(int u, int v) {
        validateVertex(u);
        validateVertex(v);
        return matrix[u][v];
    }

    public List<Edge> adj(int u) {
        validateVertex(u);
        List<Edge> vizinhos = new ArrayList<>();

        // Percorre a linha u e retorna apenas as arestas existentes.
        for (int v = 0; v < numVertices(); v++) {
            if (matrix[u][v] != null) {
                vizinhos.add(matrix[u][v]);
            }
        }
        return Collections.unmodifiableList(vizinhos);
    }

    public int numVertices() {
        return vertices.size();
    }

    public int numEdges() {
        return edges.size();
    }

    private void validateVertex(int u) {
        if (u < 0 || u >= numVertices()) {
            throw new IndexOutOfBoundsException("Vertice invalido: " + u);
        }
    }
}
