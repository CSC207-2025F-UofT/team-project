package use_case.researcher_graph_stats;

public interface ResearcherGraphOutputBoundary {
    void prepareSuccessView(ResearcherGraphOutputData outputData);
    void prepareFailView(String err);
}
