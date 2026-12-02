package interface_adapter.researcher_graph_stats;

import entities.CognitiveData;
import interface_adapter.researcher_data_fetch.CognitiveDataTable;
import use_case.researcher_graph_stats.ResearcherGraphOutputBoundary;
import use_case.researcher_graph_stats.ResearcherGraphOutputData;


import java.util.ArrayList;
import java.util.List;

public class ResearcherGraphPresenter implements ResearcherGraphOutputBoundary {
    private final ResearcherGraphViewModel viewModel;

    public ResearcherGraphPresenter(
            ResearcherGraphViewModel viewModel) {

        this.viewModel = viewModel;
    }


    public void prepareSuccessView(
            ResearcherGraphOutputData outputData) {

        List<CognitiveDataTable> table = new ArrayList<>();
        ResearcherGraphState state = viewModel.getState();
        state.setData(outputData.getData());
        viewModel.setState(state);
        viewModel.notifyStateChanged();
    }


    public void prepareFailView(String error) {

        ResearcherGraphState state = viewModel.getState();

        state.setError(error);

        viewModel.setState(state);
        viewModel.notifyStateChanged();
    }

}
