package use_case.gene;

public interface GeneInteractionOutputBoundary {

    void prepareSuccessView(
            GeneInteractionOutputData outputData);

    void prepareFailView(String errorMessage);
}