
import java.util.*;

public class Graph {
    private final List<String> nodes;
    private final Map<String, Integer> index;   // label -> idx
    private final int[][] adj01;                // matriz 0/1
    private final Map<String, Map<String, Double>> cost; // costos por arista
    private final Map<String, Double> h;        // heurística h(n) al objetivo

    public Graph(List<String> nodes, int[][] adj01,
                 Map<String, Map<String, Double>> cost,
                 Map<String, Double> h) {
        this.nodes = List.copyOf(nodes);
        this.index = new HashMap<>();
        for (int i = 0; i < nodes.size(); i++) index.put(nodes.get(i), i);
        this.adj01 = adj01;
        this.cost = cost;
        this.h = h;
    }

    public List<String> getNodes() { return nodes; }
    public boolean containsNode(String u) { return index.containsKey(u); }
    public double heuristic(String u) { return h.getOrDefault(u, 0.0); }

    public List<Edge> neighbors(String u) {
        List<Edge> out = new ArrayList<>();
        Integer i = index.get(u);
        if (i == null) return out;
        for (int j = 0; j < nodes.size(); j++) {
            if (adj01[i][j] == 1) {
                String v = nodes.get(j);
                double w = 1.0;
                Map<String, Double> row = cost.get(u);
                if (row != null && row.containsKey(v)) w = row.get(v);
                out.add(new Edge(v, w));
            }
        }
        return out;
    }
}
