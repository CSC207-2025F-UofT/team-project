package use_case.gene;

public class EditGeneInteractionInputData {

    private final String id;
    private final String relationshipName;
    private final boolean directed;
    private final String description;

    public EditGeneInteractionInputData(
            String id,
            String relationshipName,
            boolean directed,
            String description) {

        this.id = id;
        this.relationshipName = relationshipName;
        this.directed = directed;
        this.description = description;
    }

    public String getId() {
        return id;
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