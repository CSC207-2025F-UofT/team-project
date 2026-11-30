package entity;

public class GeneInteraction {
    private final Gene leftGene;
    private final Gene rightGene;
    private final String relationshipName;
    private final boolean directed;

    public GeneInteraction(Gene leftGene, Gene rightGene,
                           String relationshipName, boolean directed) {
        if (leftGene == null || rightGene == null) {
            throw new IllegalArgumentException("Both genes are required.");
        }
        if (leftGene == rightGene) {
            throw new IllegalArgumentException("Choose two different genes.");
        }
        if (relationshipName == null || relationshipName.isBlank()) {
            throw new IllegalArgumentException("Relationship name cannot be blank.");
        }

        this.leftGene = leftGene;
        this.rightGene = rightGene;
        this.relationshipName = relationshipName.strip();
        this.directed = directed;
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
}
