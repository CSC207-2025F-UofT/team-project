package entity;

import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class GeneGraphTest {
    private GeneGraph.Node node(String id) {
        return new GeneGraph.Node(id, "Gene " + id, "");
    }

    private GeneGraph.Edge edge(String id, String source, String target) {
        return new GeneGraph.Edge(id, source, target, "Recorded link", true);
    }

    @Test
    void snapshotRejectsDuplicateIdsAndMissingEndpoints() {
        assertThrows(IllegalArgumentException.class, () -> new GeneGraph("Graph", "", false,
                List.of(node("a"), node("a")), List.of()));
        assertThrows(IllegalArgumentException.class, () -> new GeneGraph("Graph", "", false,
                List.of(node("a")), List.of(edge("one", "a", "missing"))));
        assertThrows(IllegalArgumentException.class, () -> new GeneGraph("Graph", "", false,
                List.of(node("a"), node("b")), List.of(edge("same", "a", "b"), edge("same", "b", "a"))));
    }

    @Test
    void snapshotDefensivelyCopiesListsAndKeepsIsolatedNodes() {
        List<GeneGraph.Node> nodes = new ArrayList<>(List.of(node("a"), node("isolated")));
        List<GeneGraph.Edge> edges = new ArrayList<>(List.of(edge("self", "a", "a")));
        GeneGraph graph = new GeneGraph("Graph", "Description", false, nodes, edges);
        nodes.clear();
        edges.clear();
        assertEquals(2, graph.getNodes().size());
        assertEquals(1, graph.getEdges().size());
        assertThrows(UnsupportedOperationException.class, () -> graph.getNodes().clear());
        assertThrows(UnsupportedOperationException.class, () -> graph.getEdges().clear());
    }

    @Test
    void allowsEmptyGraphsButRejectsUnidentifiedNodesAndRelationships() {
        assertTrue(new GeneGraph("Empty graph", "", false, List.of(), List.of()).getNodes().isEmpty());
        assertThrows(IllegalArgumentException.class, () -> new GeneGraph.Node(" ", "Gene", ""));
        assertThrows(IllegalArgumentException.class, () -> new GeneGraph.Node("id", "", ""));
        assertThrows(IllegalArgumentException.class, () -> new GeneGraph.Edge("id", "a", "b", null, false));
    }
}
