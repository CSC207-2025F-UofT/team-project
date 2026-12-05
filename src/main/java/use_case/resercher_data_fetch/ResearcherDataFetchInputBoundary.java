package use_case.resercher_data_fetch;

public interface ResearcherDataFetchInputBoundary {
    void execute(ResearcherFetchDataInputData inputData);
    void switchToGraphView(String testType);
}
