package data_access;

import entity.GeneGraph;
import java.util.HashMap;
import java.util.Map;
import use_case.visualize_genes.GeneGraphCacheInterface;

/**
 * Keeps the last graph for each account while the demo is running.
 */
public final class InMemoryGeneGraphCache implements GeneGraphCacheInterface {
    private final Map<String, GeneGraph> graphs = new HashMap<>();

    @Override
    public void save(String username, GeneGraph graph) {
        graphs.put(username, graph);
    }

    @Override
    public GeneGraph load(String username) {
        return graphs.get(username);
    }
}
