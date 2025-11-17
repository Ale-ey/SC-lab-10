package graph;

import static org.junit.Assert.*;
import org.junit.Test;
import java.util.*;

/**
 * Tests for instance methods of Graph<String>.
 */
public abstract class GraphInstanceTest {

    // --- Testing strategy ---
    // Partition the operations as follows:
    // add(vertex):
    //   - vertex not in graph
    //   - vertex already in graph
    //
    // remove(vertex):
    //   - vertex exists
    //   - vertex does not exist
    //
    // set(source, target, weight):
    //   - new edge
    //   - update existing edge
    //   - remove existing edge (weight 0)
    //   - remove non-existing edge (weight 0)
    //
    // vertices():
    //   - empty graph
    //   - graph with 1 vertex
    //   - graph with multiple vertices
    //
    // sources(target):
    //   - no incoming edges
    //   - 1 incoming edge
    //   - multiple incoming edges
    //
    // targets(source):
    //   - no outgoing edges
    //   - 1 outgoing edge
    //   - multiple outgoing edges

    public abstract Graph<String> emptyInstance();

    @Test(expected=AssertionError.class)
    public void testAssertionsEnabled() {
        assert false; // ensure -ea is set
    }

    @Test
    public void testInitialVerticesEmpty() {
        assertEquals("expected new graph to have no vertices",
                Collections.emptySet(), emptyInstance().vertices());
    }

    @Test
    public void testAddVertex() {
        Graph<String> g = emptyInstance();
        assertTrue(g.add("A"));
        assertTrue(g.vertices().contains("A"));
    }

    @Test
    public void testAddDuplicateVertex() {
        Graph<String> g = emptyInstance();
        g.add("A");
        assertFalse(g.add("A"));
    }

    @Test
    public void testRemoveVertex() {
        Graph<String> g = emptyInstance();
        g.add("A");
        assertTrue(g.remove("A"));
        assertFalse(g.vertices().contains("A"));
    }

    @Test
    public void testRemoveNonExistentVertex() {
        Graph<String> g = emptyInstance();
        assertFalse(g.remove("X"));
    }

    @Test
    public void testAddEdge() {
        Graph<String> g = emptyInstance();
        g.add("A");
        g.add("B");
        assertEquals(0, g.set("A", "B", 5));
        Map<String, Integer> expectedTargets = new HashMap<>();
        expectedTargets.put("B", 5);
        assertEquals(expectedTargets, g.targets("A"));
    }

    @Test
    public void testUpdateEdge() {
        Graph<String> g = emptyInstance();
        g.set("A", "B", 5);
        assertEquals(5, g.set("A", "B", 10));
        Map<String, Integer> expectedTargets = new HashMap<>();
        expectedTargets.put("B", 10);
        assertEquals(expectedTargets, g.targets("A"));
    }

    @Test
    public void testRemoveEdge() {
        Graph<String> g = emptyInstance();
        g.set("A", "B", 5);
        assertEquals(5, g.set("A", "B", 0));
        assertTrue(g.targets("A").isEmpty());
    }

    @Test
    public void testRemoveNonExistentEdge() {
        Graph<String> g = emptyInstance();
        assertEquals(0, g.set("A", "B", 0)); // removing non-existent edge
    }

    @Test
    public void testVerticesAfterEdges() {
        Graph<String> g = emptyInstance();
        g.set("A", "B", 5);
        g.set("C", "A", 3);
        Set<String> expectedVertices = new HashSet<>(Arrays.asList("A", "B", "C"));
        assertEquals(expectedVertices, g.vertices());
    }

    @Test
    public void testSources() {
        Graph<String> g = emptyInstance();
        g.set("X", "A", 1);
        g.set("Y", "A", 2);
        Map<String, Integer> expectedSources = new HashMap<>();
        expectedSources.put("X", 1);
        expectedSources.put("Y", 2);
        assertEquals(expectedSources, g.sources("A"));
    }

    @Test
    public void testTargets() {
        Graph<String> g = emptyInstance();
        g.set("A", "X", 1);
        g.set("A", "Y", 2);
        Map<String, Integer> expectedTargets = new HashMap<>();
        expectedTargets.put("X", 1);
        expectedTargets.put("Y", 2);
        assertEquals(expectedTargets, g.targets("A"));
    }

    @Test
    public void testSourcesNoEdges() {
        Graph<String> g = emptyInstance();
        g.add("A");
        assertTrue(g.sources("A").isEmpty());
    }

    @Test
    public void testTargetsNoEdges() {
        Graph<String> g = emptyInstance();
        g.add("A");
        assertTrue(g.targets("A").isEmpty());
    }

    @Test
    public void testUnmodifiableVertices() {
        Graph<String> g = emptyInstance();
        g.add("A");
        try {
            g.vertices().add("B");
            fail("vertices() should return unmodifiable set");
        } catch (UnsupportedOperationException e) {
            // expected
        }
    }

    @Test
    public void testUnmodifiableSourcesTargets() {
        Graph<String> g = emptyInstance();
        g.set("A", "B", 5);
        try {
            g.sources("B").put("C", 1);
            fail("sources() should return unmodifiable map");
        } catch (UnsupportedOperationException e) {
            // expected
        }
        try {
            g.targets("A").put("C", 1);
            fail("targets() should return unmodifiable map");
        } catch (UnsupportedOperationException e) {
            // expected
        }
    }
}
