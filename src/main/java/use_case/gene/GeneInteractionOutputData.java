package use_case.gene;

import entity.GeneInteraction;

import java.util.ArrayList;
import java.util.List;

public class GeneInteractionOutputData {

    private final List<InteractionInfo> interactions;
    private final String message;
    private final boolean dataChanged;

    public GeneInteractionOutputData(
            List<GeneInteraction> interactions,
            String message,
            boolean dataChanged) {

        List<InteractionInfo> result = new ArrayList<>();

        for (GeneInteraction interaction : interactions) {
            result.add(new InteractionInfo(interaction));
        }

        this.interactions = List.copyOf(result);
        this.message = message;
        this.dataChanged = dataChanged;
    }

    public List<InteractionInfo> getInteractions() {
        return interactions;
    }

    public String getMessage() {
        return message;
    }

    public boolean isDataChanged() {
        return dataChanged;
    }

    public static class InteractionInfo {

        private final String id;
        private final String leftGeneId;
        private final String rightGeneId;
        private final String leftGeneName;
        private final String rightGeneName;
        private final String relationshipName;
        private final boolean directed;
        private final String description;

        public InteractionInfo(GeneInteraction interaction) {
            this.id = interaction.getId();

            this.leftGeneId =
                    interaction.getLeftGene().getId();

            this.rightGeneId =
                    interaction.getRightGene().getId();

            this.leftGeneName =
                    interaction.getLeftGene().getName();

            this.rightGeneName =
                    interaction.getRightGene().getName();

            this.relationshipName =
                    interaction.getRelationshipName();

            this.directed = interaction.isDirected();
            this.description = interaction.getDescription();
        }

        public String getId() {
            return id;
        }

        public String getLeftGeneId() {
            return leftGeneId;
        }

        public String getRightGeneId() {
            return rightGeneId;
        }

        public String getLeftGeneName() {
            return leftGeneName;
        }

        public String getRightGeneName() {
            return rightGeneName;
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
}