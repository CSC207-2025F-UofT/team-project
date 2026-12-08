package use_case.view_papers_by_gene;

public interface ViewPapersByGeneOutputBoundary {
    void prepareSuccessView(ViewPapersByGeneOutputData output);

    void prepareFailView(String message);
}
