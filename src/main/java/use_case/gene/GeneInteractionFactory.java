package use_case.gene;

import entity.Gene;
import entity.GeneInteraction;

public class GeneInteractionFactory {

    public GeneInteraction createPreset(
            Gene left,
            Gene right,
            String type,
            boolean directed,
            String description) {

        if (type == null) {
            throw new IllegalArgumentException(
                    "Interaction type is required.");
        }

        switch (type) {
            case "ACTIVATES":
                return new GeneInteraction(
                        left, right, "activates",
                        directed, description);

            case "INHIBITS":
                return new GeneInteraction(
                        left, right, "inhibits",
                        directed, description);

            case "BINDS":
                return new GeneInteraction(
                        left, right, "binds",
                        directed, description);

            default:
                throw new IllegalArgumentException(
                        "Invalid interaction type.");
        }
    }

    public GeneInteraction createCustom(
            Gene left,
            Gene right,
            String relationshipName,
            boolean directed,
            String description) {

        return new GeneInteraction(
                left, right, relationshipName,
                directed, description);
    }
}