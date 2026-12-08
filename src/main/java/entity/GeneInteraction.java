package entity;

import java.util.UUID;

/**
 * Represents a directed or undirected relationship
 * between two genes.
 */
public class GeneInteraction {

    private final String id;
    private final Gene leftGene;
    private final Gene rightGene;
    private String relationshipName;
    private boolean directed;
    private String description;

    public GeneInteraction(Gene leftGene, Gene rightGene,
                           String relationshipName,
                           boolean directed,
                           String description) {
        this(UUID.randomUUID().toString(), leftGene, rightGene,
                relationshipName, directed, description);
    }

    public GeneInteraction(String id, Gene leftGene, Gene rightGene,
                           String relationshipName,
                           boolean directed,
                           String description) {

        if (id == null || id.trim().isEmpty()) {
            throw new IllegalArgumentException(
                    "Interaction ID cannot be empty.");
        }

        this.id = id;
        if (leftGene == null || rightGene == null) {
            throw new IllegalArgumentException(
                    "Both genes are required.");
        }

        this.leftGene = leftGene;
        this.rightGene = rightGene;

        setRelationshipName(relationshipName);
        setDirected(directed);
        setDescription(description);
    }

    public String getId() {
        return id;
    }

    public Gene getLeftGene() {
        return leftGene;
    }

    public Gene getRightGene() {
        return rightGene;
    }

    public String getRelationshipName() {
        return relationshipName;
    }

    public boolean isDirected() {
        return directed;
    }

    public String getDescription() {
        return description;
    }

    public void setRelationshipName(String relationshipName) {
        if (relationshipName == null ||
                relationshipName.trim().isEmpty()) {
            throw new IllegalArgumentException(
                    "Relationship name cannot be empty.");
        }

        this.relationshipName = relationshipName.trim();
    }

    public void setDirected(boolean directed) {
        this.directed = directed;
    }

    public void setDescription(String description) {
        this.description = description;
    }
}