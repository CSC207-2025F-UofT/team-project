package use_case.visualize_genes;

import entity.GeneGraph;

/**
 * Implement with the team's gene library; visualization does not change that library.
 */
public interface GeneGraphDataAccessInterface {
    GeneGraph loadForUser(String username);
}
