package data_access;

import entity.Gene;
import entity.GeneGraph;
import entity.GeneInteraction;
import use_case.visualize_genes.GeneGraphDataAccessInterface;
import use_case.visualize_genes.GeneGraphStorageException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.function.Function;

/**
 * Converts the team's gene records into an immutable, read-only display snapshot.
 * Both providers must return only the requested account's authorized records.
 * This adapter neither changes records nor infers relationships from paper tags.
 */
public final class TeamGeneGraphDataAccessObject implements GeneGraphDataAccessInterface {
    private final Function<String, List<Gene>> genesForUser;
    private final Function<String, List<GeneInteraction>> interactionsForUser;

    public TeamGeneGraphDataAccessObject(Function<String, List<Gene>> genesForUser,
                                        Function<String, List<GeneInteraction>> interactionsForUser) {
        this.genesForUser = Objects.requireNonNull(genesForUser);
        this.interactionsForUser = Objects.requireNonNull(interactionsForUser);
    }

    @Override
    public GeneGraph loadForUser(String username) {
        if (username == null || username.isBlank()) {
            throw new GeneGraphStorageException("A signed-in account is required to load its gene graph.", null);
        }
        try {
            List<Gene> genes = Objects.requireNonNull(genesForUser.apply(username),
                    "The gene provider returned no collection.");
            List<GeneInteraction> interactions = Objects.requireNonNull(interactionsForUser.apply(username),
                    "The relationship provider returned no collection.");
            List<GeneGraph.Node> nodes = new ArrayList<>();
            for (Gene gene : genes) {
                List<String> orthologs = new ArrayList<>(gene.getOrthologNames());
                Collections.sort(orthologs);
                String description = orthologs.isEmpty() ? "No ortholog names recorded."
                        : "Ortholog names: " + String.join(", ", orthologs);
                nodes.add(new GeneGraph.Node(gene.getId(), gene.getName(), description));
            }
            List<GeneGraph.Edge> edges = new ArrayList<>();
            for (GeneInteraction interaction : interactions) {
                // Directed records are displayed from their left endpoint to their right endpoint.
                edges.add(new GeneGraph.Edge(interaction.getId(), interaction.getLeftGene().getId(),
                        interaction.getRightGene().getId(), interaction.getRelationshipName(),
                        interaction.isDirected()));
            }
            String description;
            if (nodes.isEmpty()) {
                description = "No saved genes or recorded relationships have been loaded for this account.";
            }
            else if (edges.isEmpty()) {
                description = "Saved genes are shown. No recorded relationships have been loaded.";
            }
            else {
                description = "Saved genes and recorded relationships for this account.";
            }
            // GeneGraph validates unique IDs and requires every edge endpoint to exist in nodes.
            return new GeneGraph("Gene relationships", description, false, nodes, edges);
        }
        catch (GeneGraphStorageException exception) {
            throw exception;
        }
        catch (RuntimeException exception) {
            throw new GeneGraphStorageException("The account's gene records could not form a valid graph.", exception);
        }
    }
}
