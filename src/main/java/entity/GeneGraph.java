package entity;

import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;

/**
 * An immutable display snapshot; the gene-management feature remains the source of truth.
 */
public final class GeneGraph {
    private final String title;
    private final String description;
    private final boolean sample;
    private final List<Node> nodes;
    private final List<Edge> edges;

    public GeneGraph(String title, String description, boolean sample, List<Node> nodes, List<Edge> edges) {
        this.title = required(title);
        this.description = Objects.requireNonNull(description, "Description is required.");
        this.sample = sample;
        this.nodes = List.copyOf(nodes);
        this.edges = List.copyOf(edges);
        Set<String> nodeIds = new HashSet<>();
        for (Node node : this.nodes) {
            if (!nodeIds.add(node.getId())) {
                throw new IllegalArgumentException("Gene IDs must be unique within a graph.");
            }
        }
        Set<String> edgeIds = new HashSet<>();
        for (Edge edge : this.edges) {
            if (!edgeIds.add(edge.getId())) {
                throw new IllegalArgumentException("Relationship IDs must be unique within a graph.");
            }
            if (!nodeIds.contains(edge.getSourceId()) || !nodeIds.contains(edge.getTargetId())) {
                throw new IllegalArgumentException("Every relationship must refer to existing genes.");
            }
        }
    }

    private static String required(String value) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException("Graph IDs, labels, and titles must not be blank.");
        }
        return value;
    }

    public String getTitle() {
        return title;
    }

    public String getDescription() {
        return description;
    }

    public boolean isSample() {
        return sample;
    }

    public List<Node> getNodes() {
        return nodes;
    }

    public List<Edge> getEdges() {
        return edges;
    }

    public static final class Node {
        private final String id;
        private final String label;
        private final String description;

        public Node(String id, String label, String description) {
            this.id = required(id);
            this.label = required(label);
            this.description = Objects.requireNonNull(description, "Description is required.");
        }

        public String getId() {
            return id;
        }

        public String getLabel() {
            return label;
        }

        public String getDescription() {
            return description;
        }
    }

    public static final class Edge {
        private final String id;
        private final String sourceId;
        private final String targetId;
        private final String label;
        private final boolean directed;

        public Edge(String id, String sourceId, String targetId, String label, boolean directed) {
            this.id = required(id);
            this.sourceId = required(sourceId);
            this.targetId = required(targetId);
            this.label = required(label);
            this.directed = directed;
        }

        public String getId() {
            return id;
        }

        public String getSourceId() {
            return sourceId;
        }

        public String getTargetId() {
            return targetId;
        }

        public String getLabel() {
            return label;
        }

        public boolean isDirected() {
            return directed;
        }
    }
}
