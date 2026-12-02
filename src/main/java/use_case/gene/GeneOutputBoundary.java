package use_case.gene;

public interface GeneOutputBoundary {

    void prepareSuccessView(GeneOutputData outputData);

    void prepareFailView(String errorMessage);
}