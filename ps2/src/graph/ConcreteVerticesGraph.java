package graph;

import java.util.*;

/**
 * ConcreteVerticesGraph implements Graph<String> using Vertex objects.
 */
public class ConcreteVerticesGraph implements Graph<String> {

    private final List<Vertex> vertices = new ArrayList<>();

    public ConcreteVerticesGraph() { checkRep(); }

    private void checkRep() {
        Set<String> names = new HashSet<>();
        for (Vertex v : vertices) {
            if (!names.add(v.getName())) throw new RuntimeException("Duplicate vertex: " + v.getName());
            for (String t : v.targets().keySet()) {
                if (vertices.stream().noneMatch(x -> x.getName().equals(t)))
                    throw new RuntimeException("Edge target does not exist: " + t);
            }
        }
    }

    private Vertex findVertex(String name) {
        for (Vertex v : vertices) if (v.getName().equals(name)) return v;
        return null;
    }

    @Override
    public boolean add(String vertex) {
        Objects.requireNonNull(vertex);
        if (findVertex(vertex) != null) return false;
        vertices.add(new Vertex(vertex));
        checkRep();
        return true;
    }

    @Override
    public int set(String source, String target, int weight) {
        Objects.requireNonNull(source);
        Objects.requireNonNull(target);
        if (weight < 0) throw new IllegalArgumentException();

        Vertex s = findVertex(source);
        if (s == null) { s = new Vertex(source); vertices.add(s); }
        Vertex t = findVertex(target);
        if (t == null) { t = new Vertex(target); vertices.add(t); }

        int prev = s.setTarget(target, weight);
        checkRep();
        return prev;
    }

    @Override
    public boolean remove(String vertex) {
        Objects.requireNonNull(vertex);
        Vertex v = findVertex(vertex);
        if (v == null) return false;
        vertices.remove(v);
        for (Vertex u : vertices) u.removeTarget(vertex);
        checkRep();
        return true;
    }

    @Override
    public Set<String> vertices() {
        Set<String> names = new HashSet<>();
        for (Vertex v : vertices) names.add(v.getName());
        return Collections.unmodifiableSet(names);
    }

    @Override
    public Map<String, Integer> sources(String target) {
        Map<String, Integer> map = new HashMap<>();
        for (Vertex v : vertices) {
            Integer w = v.targets().get(target);
            if (w != null) map.put(v.getName(), w);
        }
        return Collections.unmodifiableMap(map);
    }

    @Override
    public Map<String, Integer> targets(String source) {
        Vertex v = findVertex(source);
        if (v == null) return Collections.emptyMap();
        return Collections.unmodifiableMap(new HashMap<>(v.targets()));
    }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder("Vertices: ");
        sb.append(vertices());
        sb.append("\nEdges:\n");
        for (Vertex v : vertices) {
            for (Map.Entry<String, Integer> e : v.targets().entrySet()) {
                sb.append("  ").append(v.getName()).append(" -> ").append(e.getKey())
                        .append(" (").append(e.getValue()).append(")\n");
            }
        }
        return sb.toString();
    }

    private static class Vertex {
        private final String name;
        private final Map<String, Integer> targets = new HashMap<>();

        public Vertex(String name) { this.name = Objects.requireNonNull(name); }

        public String getName() { return name; }

        public Map<String, Integer> targets() { return targets; }

        public int setTarget(String target, int weight) {
            int prev = targets.getOrDefault(target, 0);
            if (weight == 0) targets.remove(target);
            else targets.put(target, weight);
            return prev;
        }

        public void removeTarget(String target) { targets.remove(target); }

        @Override
        public String toString() { return name + " -> " + targets; }
    }

    public static Graph<String> empty() {
        return new ConcreteVerticesGraph();
    }
}
