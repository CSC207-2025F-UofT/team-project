package use_case.researcher_graph_stats;

import interface_adapter.graphs.GraphData;

public class ResearcherGraphOutputData {
    private final GraphData data;

    public ResearcherGraphOutputData(GraphData data){
        this.data = data;
    }

    public GraphData getData() {
        return data;
    }
}
