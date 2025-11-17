package graph;

import java.util.*;

/**
 * ConcreteEdgesGraph implements Graph<String> using a list of edges and a set of vertices.
 */
public class ConcreteEdgesGraph implements Graph<String> {

    private final Set<String> vertices = new HashSet<>();
    private final List<Edge> edges = new ArrayList<>();

    public ConcreteEdgesGraph() { checkRep(); }

    private void checkRep() {
        if (vertices == null || edges == null)
            throw new RuntimeException("vertices or edges null");
        for (Edge e : edges) {
            if (!vertices.contains(e.getSource()) || !vertices.contains(e.getTarget()))
                throw new RuntimeException("Edge connects nonexistent vertex: " + e);
            if (e.getWeight() < 0)
                throw new RuntimeException("Edge weight negative: " + e);
        }
    }

    @Override
    public boolean add(String vertex) {
        Objects.requireNonNull(vertex);
        boolean added = vertices.add(vertex);
        checkRep();
        return added;
    }

    @Override
    public int set(String source, String target, int weight) {
        Objects.requireNonNull(source);
        Objects.requireNonNull(target);
        if (weight < 0) throw new IllegalArgumentException();

        vertices.add(source);
        vertices.add(target);

        for (Iterator<Edge> it = edges.iterator(); it.hasNext(); ) {
            Edge e = it.next();
            if (e.getSource().equals(source) && e.getTarget().equals(target)) {
                int prev = e.getWeight();
                if (weight == 0) it.remove();
                else e.setWeight(weight);
                checkRep();
                return prev;
            }
        }

        if (weight != 0) edges.add(new Edge(source, target, weight));
        checkRep();
        return 0;
    }

    @Override
    public boolean remove(String vertex) {
        Objects.requireNonNull(vertex);
        boolean removed = vertices.remove(vertex);
        if (removed) edges.removeIf(e -> e.getSource().equals(vertex) || e.getTarget().equals(vertex));
        checkRep();
        return removed;
    }

    @Override
    public Set<String> vertices() {
        return Collections.unmodifiableSet(new HashSet<>(vertices));
    }

    @Override
    public Map<String, Integer> sources(String target) {
        Objects.requireNonNull(target);
        Map<String, Integer> result = new HashMap<>();
        for (Edge e : edges) if (e.getTarget().equals(target)) result.put(e.getSource(), e.getWeight());
        return Collections.unmodifiableMap(result);
    }

    @Override
    public Map<String, Integer> targets(String source) {
        Objects.requireNonNull(source);
        Map<String, Integer> result = new HashMap<>();
        for (Edge e : edges) if (e.getSource().equals(source)) result.put(e.getTarget(), e.getWeight());
        return Collections.unmodifiableMap(result);
    }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();
        sb.append("Vertices: ").append(vertices).append("\nEdges:\n");
        for (Edge e : edges) sb.append("  ").append(e).append("\n");
        return sb.toString();
    }

    private static class Edge {
        private final String source;
        private final String target;
        private int weight;

        public Edge(String source, String target, int weight) {
            if (source == null || target == null) throw new IllegalArgumentException();
            if (weight < 0) throw new IllegalArgumentException();
            this.source = source;
            this.target = target;
            this.weight = weight;
        }

        public String getSource() { return source; }
        public String getTarget() { return target; }
        public int getWeight() { return weight; }
        public void setWeight(int w) { weight = w; }

        @Override
        public String toString() { return source + " -> " + target + " (" + weight + ")"; }
    }

    // Static empty() method to support Graph.empty()
    public static Graph<String> empty() {
        return new ConcreteEdgesGraph();
    }
}
