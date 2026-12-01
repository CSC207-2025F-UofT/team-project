package data_access;

import entity.GeneInteraction;
import use_case.gene.GeneInteractionDataAccessInterface;

import java.util.ArrayList;
import java.util.List;

public class GeneInteractionDataAccessObject
        implements GeneInteractionDataAccessInterface {

    private final List<GeneInteraction> interactions = new ArrayList<>();

    @Override
    public void save(GeneInteraction interaction) {
        for (int i = 0; i < interactions.size(); i++) {
            if (interactions.get(i).getId().equals(interaction.getId())) {
                interactions.set(i, interaction);
                return;
            }
        }

        interactions.add(interaction);
    }

    @Override
    public void delete(String id) {
        interactions.removeIf(interaction -> interaction.getId().equals(id));
    }

    @Override
    public GeneInteraction getInteractionById(String id) {
        for (GeneInteraction interaction : interactions) {
            if (interaction.getId().equals(id)) {
                return interaction;
            }
        }

        return null;
    }

    @Override
    public boolean existsById(String id) {
        return getInteractionById(id) != null;
    }

    @Override
    public List<GeneInteraction> getAllInteractions() {
        return new ArrayList<>(interactions);
    }

    @Override
    public List<GeneInteraction> getInteractionsByGeneId(String geneId) {
        List<GeneInteraction> results = new ArrayList<>();

        for (GeneInteraction interaction : interactions) {
            if (interaction.getLeftGene().getId().equals(geneId)
                    || interaction.getRightGene().getId().equals(geneId)) {
                results.add(interaction);
            }
        }

        return results;
    }

    @Override
    public List<GeneInteraction> getInteractionsBetweenGenes(
            String geneId1, String geneId2) {

        List<GeneInteraction> results = new ArrayList<>();

        for (GeneInteraction interaction : interactions) {
            String left = interaction.getLeftGene().getId();
            String right = interaction.getRightGene().getId();

            boolean forward = left.equals(geneId1)
                    && right.equals(geneId2);

            boolean backward = left.equals(geneId2)
                    && right.equals(geneId1);

            if (forward || backward) {
                results.add(interaction);
            }
        }

        return results;
    }
}