package use_case.gene;

public class AddGeneInteractionInputData {

    private final String leftGeneId;
    private final String rightGeneId;
    private final String type;
    private final String relationshipName;
    private final boolean directed;
    private final String description;

    public AddGeneInteractionInputData(
            String leftGeneId,
            String rightGeneId,
            String type,
            String relationshipName,
            boolean directed,
            String description) {

        this.leftGeneId = leftGeneId;
        this.rightGeneId = rightGeneId;
        this.type = type;
        this.relationshipName = relationshipName;
        this.directed = directed;
        this.description = description;
    }

    public String getLeftGeneId() {
        return leftGeneId;
    }

    public String getRightGeneId() {
        return rightGeneId;
    }

    public String getType() {
        return type;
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
}