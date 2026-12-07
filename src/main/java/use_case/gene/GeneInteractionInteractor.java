package use_case.gene;

import entity.Gene;
import entity.GeneInteraction;

public class GeneInteractionInteractor
        implements GeneInteractionInputBoundary {

    private final GeneDataAccessInterface geneDAO;
    private final GeneInteractionDataAccessInterface interactionDAO;
    private final GeneInteractionFactory factory;
    private final GeneInteractionOutputBoundary presenter;

    public GeneInteractionInteractor(
            GeneDataAccessInterface geneDAO,
            GeneInteractionDataAccessInterface interactionDAO,
            GeneInteractionFactory factory,
            GeneInteractionOutputBoundary presenter) {

        this.geneDAO = geneDAO;
        this.interactionDAO = interactionDAO;
        this.factory = factory;
        this.presenter = presenter;
    }

    @Override
    public void addInteraction(
            AddGeneInteractionInputData inputData) {

        Gene left = geneDAO.getGeneById(
                inputData.getLeftGeneId());

        Gene right = geneDAO.getGeneById(
                inputData.getRightGeneId());

        if (left == null || right == null) {
            presenter.prepareFailView("Gene not found.");
            return;
        }

        GeneInteraction interaction;

        try {
            if ("CUSTOM".equals(inputData.getType())) {

                interaction = factory.createCustom(
                        left,
                        right,
                        inputData.getRelationshipName(),
                        inputData.isDirected(),
                        inputData.getDescription());

            } else {

                interaction = factory.createPreset(
                        left,
                        right,
                        inputData.getType(),
                        inputData.isDirected(),
                        inputData.getDescription());
            }

        } catch (IllegalArgumentException e) {
            presenter.prepareFailView(e.getMessage());
            return;
        }

        interactionDAO.save(interaction);

        presentUpdatedInteractions(
                "Interaction added successfully.");
    }

    @Override
    public void editInteraction(
            EditGeneInteractionInputData inputData) {

        GeneInteraction interaction =
                interactionDAO.getInteractionById(
                        inputData.getId());

        if (interaction == null) {
            presenter.prepareFailView(
                    "Interaction not found.");
            return;
        }

        try {
            interaction.setRelationshipName(
                    inputData.getRelationshipName());

            interaction.setDirected(
                    inputData.isDirected());

            interaction.setDescription(
                    inputData.getDescription());

        } catch (IllegalArgumentException e) {
            presenter.prepareFailView(e.getMessage());
            return;
        }

        interactionDAO.save(interaction);

        presentUpdatedInteractions(
                "Interaction updated successfully.");
    }

    @Override
    public void deleteInteraction(
            DeleteGeneInteractionInputData inputData) {

        String id = inputData.getId();

        if (!interactionDAO.existsById(id)) {
            presenter.prepareFailView(
                    "Interaction not found.");
            return;
        }

        interactionDAO.delete(id);

        presentUpdatedInteractions(
                "Interaction deleted successfully.");
    }

    @Override
    public void getAllInteractions() {

        GeneInteractionOutputData outputData =
                new GeneInteractionOutputData(
                        interactionDAO.getAllInteractions(),
                        "",
                        false);

        presenter.prepareSuccessView(outputData);
    }

    private void presentUpdatedInteractions(String message) {

        GeneInteractionOutputData outputData =
                new GeneInteractionOutputData(
                        interactionDAO.getAllInteractions(),
                        message,
                        true);

        presenter.prepareSuccessView(outputData);
    }
}