package use_case.visualize_genes;

public interface VisualizeGenesOutputBoundary {
    void prepareSuccessView(VisualizeGenesOutputData output);

    void prepareFailView(String message);
}
