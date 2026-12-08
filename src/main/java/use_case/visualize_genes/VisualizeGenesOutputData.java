package use_case.visualize_genes;

import entity.GeneGraph;
import java.util.Objects;

public final class VisualizeGenesOutputData {
    private final String username;
    private final GeneGraph graph;
    private final String status;
    private final boolean cached;

    public VisualizeGenesOutputData(String username, GeneGraph graph, String status, boolean cached) {
        this.username = Objects.requireNonNull(username);
        this.graph = Objects.requireNonNull(graph);
        this.status = Objects.requireNonNull(status);
        this.cached = cached;
    }

    public String getUsername() {
        return username;
    }

    public GeneGraph getGraph() {
        return graph;
    }

    public String getStatus() {
        return status;
    }

    public boolean isCached() {
        return cached;
    }
}
