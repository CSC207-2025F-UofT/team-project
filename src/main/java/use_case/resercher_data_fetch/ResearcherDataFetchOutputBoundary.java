package use_case.resercher_data_fetch;

public interface ResearcherDataFetchOutputBoundary {
    void prepareSuccessView(ResearcherDataFetchOutputData outputData);
    void prepareFailView(String err);
    void switchToGraphView(String testType);
}
