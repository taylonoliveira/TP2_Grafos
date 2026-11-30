import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class AdjListGraph implements IGraph {
    private final List<Vertex> vertices;
    private final List<Edge> edges;
    private final List<List<Edge>> adj;
    private final GraphType type;

    public AdjListGraph(int numVertices, GraphType type) {
        if (numVertices < 0 || type == null) {
            throw new IllegalArgumentException("Numero de vertices ou tipo invalido.");
        }
        this.type = type;
        vertices = new ArrayList<>();
        edges = new ArrayList<>();
        adj = new ArrayList<>();

        for (int i = 0; i < numVertices; i++) {
            vertices.add(new Vertex(i));
            adj.add(new ArrayList<>());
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
        if (u == v || !Double.isFinite(weight) || getEdge(u, v) != null) {
            throw new IllegalArgumentException("Laco, peso invalido ou aresta duplicada.");
        }
        Edge edge = new Edge(vertices.get(u), vertices.get(v), weight);
        edges.add(edge);
        adj.get(u).add(edge);

        // Aresta nao dirigida: o mesmo objeto aparece nas duas listas.
        if (type == GraphType.UNDIRECTED) {
            adj.get(v).add(edge);
        }
    }

    public Edge getEdge(int u, int v) {
        validateVertex(u);
        validateVertex(v);

        for (Edge edge : adj.get(u)) {
            if (edge.getU().getId() == u && edge.getV().getId() == v) {
                return edge;
            }
            if (type == GraphType.UNDIRECTED &&
                    edge.getU().getId() == v && edge.getV().getId() == u) {
                return edge;
            }
        }
        return null;
    }

    public List<Edge> adj(int u) {
        validateVertex(u);
        return Collections.unmodifiableList(adj.get(u));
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
