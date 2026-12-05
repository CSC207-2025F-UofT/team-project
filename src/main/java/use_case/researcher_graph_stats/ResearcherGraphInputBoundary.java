package use_case.researcher_graph_stats;

import use_case.resercher_data_fetch.ResearcherFetchDataInputData;

public interface ResearcherGraphInputBoundary {
    void execute(ResearcherGraphInputData inputData);
}
