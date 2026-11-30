package use_case.gene;

public interface GeneInteractionInputBoundary {

    void addInteraction(AddGeneInteractionInputData inputData);

    void editInteraction(EditGeneInteractionInputData inputData);

    void deleteInteraction(DeleteGeneInteractionInputData inputData);

    void getAllInteractions();
}