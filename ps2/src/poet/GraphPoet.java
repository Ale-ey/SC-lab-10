package poet;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.util.*;
import graph.Graph;
import graph.ConcreteEdgesGraph;

/**
 * A graph-based poetry generator.
 */
public class GraphPoet {

    private final Graph<String> graph = new ConcreteEdgesGraph();

    // Abstraction function:
    //   AF(graph) = words as vertices, edges represent adjacency counts in corpus
    // Representation invariant:
    //   graph != null
    // Safety from rep exposure:
    //   graph is private, returned poems are new strings

    public GraphPoet(File corpus) throws IOException {
        Objects.requireNonNull(corpus);
        List<String> words = Arrays.asList(new String(Files.readAllBytes(corpus.toPath()))
                .split("\\s+"));
        for (int i = 0; i < words.size() - 1; i++) {
            String w1 = words.get(i).toLowerCase();
            String w2 = words.get(i + 1).toLowerCase();
            graph.set(w1, w2, graph.targets(w1).getOrDefault(w2, 0) + 1);
        }
        checkRep();
    }

    private void checkRep() {
        if (graph == null) throw new RuntimeException("Graph is null");
    }

    public String poem(String input) {
        String[] words = input.split("\\s+");
        if (words.length == 0) return "";
        StringBuilder sb = new StringBuilder();
        sb.append(words[0]);
        for (int i = 1; i < words.length; i++) {
            String prev = words[i - 1].toLowerCase();
            String curr = words[i].toLowerCase();
            String bridge = null;
            int maxWeight = 0;
            for (String candidate : graph.targets(prev).keySet()) {
                int w1 = graph.targets(prev).get(candidate);
                int w2 = graph.targets(candidate).getOrDefault(curr, 0);
                int sum = w1 + w2;
                if (w2 > 0 && sum > maxWeight) {
                    maxWeight = sum;
                    bridge = candidate;
                }
            }
            if (bridge != null) sb.append(" ").append(bridge);
            sb.append(" ").append(words[i]);
        }
        return sb.toString();
    }

    @Override
    public String toString() { return graph.toString(); }
}
