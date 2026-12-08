package use_case.visualize_genes;

import entity.GeneGraph;

public interface GeneGraphCacheInterface {
    void save(String username, GeneGraph graph);

    /**
     * Returns this user's last displayed snapshot, or null when none has been saved.
     */
    GeneGraph load(String username);
}
