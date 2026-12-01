package data_access;

import entity.Gene;
import entity.GeneInteraction;
import org.json.JSONObject;
import use_case.gene.GeneDataAccessInterface;

public class GeneInteractionMapper {

    public JSONObject toJSON(GeneInteraction interaction) {

        JSONObject json = new JSONObject();

        json.put("id", interaction.getId());
        json.put("leftGeneId",
                interaction.getLeftGene().getId());
        json.put("rightGeneId",
                interaction.getRightGene().getId());

        json.put("relationshipName",
                interaction.getRelationshipName());
        json.put("directed", interaction.isDirected());

        json.put("description",
                interaction.getDescription() == null
                        ? JSONObject.NULL
                        : interaction.getDescription());

        return json;
    }

    public GeneInteraction fromJSON(
            JSONObject json,
            GeneDataAccessInterface geneDAO) {

        Gene left = geneDAO.getGeneById(
                json.getString("leftGeneId"));

        Gene right = geneDAO.getGeneById(
                json.getString("rightGeneId"));

        if (left == null || right == null) {
            throw new IllegalArgumentException(
                    "Interaction references a missing gene.");
        }

        String description = null;

        if (!json.isNull("description")) {
            description = json.getString("description");
        }

        return new GeneInteraction(
                json.getString("id"),
                left,
                right,
                json.getString("relationshipName"),
                json.getBoolean("directed"),
                description);
    }
}