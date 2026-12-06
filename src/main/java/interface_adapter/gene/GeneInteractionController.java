package interface_adapter.gene;

import use_case.gene.AddGeneInteractionInputData;
import use_case.gene.DeleteGeneInteractionInputData;
import use_case.gene.EditGeneInteractionInputData;
import use_case.gene.GeneInteractionInputBoundary;

public class GeneInteractionController {

    private final GeneInteractionInputBoundary interactor;

    public GeneInteractionController(
            GeneInteractionInputBoundary interactor) {

        this.interactor = interactor;
    }

    public void addInteraction(
            String leftGeneId,
            String rightGeneId,
            String type,
            String relationshipName,
            boolean directed,
            String description) {

        AddGeneInteractionInputData inputData =
                new AddGeneInteractionInputData(
                        leftGeneId,
                        rightGeneId,
                        type,
                        relationshipName,
                        directed,
                        description);

        interactor.addInteraction(inputData);
    }

    public void editInteraction(
            String id,
            String relationshipName,
            boolean directed,
            String description) {

        EditGeneInteractionInputData inputData =
                new EditGeneInteractionInputData(
                        id,
                        relationshipName,
                        directed,
                        description);

        interactor.editInteraction(inputData);
    }

    public void deleteInteraction(String id) {

        DeleteGeneInteractionInputData inputData =
                new DeleteGeneInteractionInputData(id);

        interactor.deleteInteraction(inputData);
    }

    public void getAllInteractions() {
        interactor.getAllInteractions();
    }
}