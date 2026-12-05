package interface_adapter.researcher_data_fetch;

import ViewManager.ViewManager;
import ViewManager.ViewManagerModel;
import entities.CognitiveData;
import interface_adapter.researcher_graph_stats.ResearcherGraphViewModel;
import use_case.resercher_data_fetch.ResearcherDataFetchOutputBoundary;
import use_case.resercher_data_fetch.ResearcherDataFetchOutputData;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.List;

public class ResearcherDataFetchPresenter implements ResearcherDataFetchOutputBoundary {
    private final ResearcherDataFetchViewModel viewModel;
    private final ViewManagerModel viewManagerModel;

    public ResearcherDataFetchPresenter(
            ResearcherDataFetchViewModel viewModel,  ViewManagerModel viewManagerModel) {
        this.viewModel = viewModel;
        this.viewManagerModel = viewManagerModel;
    }

    @Override
    public void prepareSuccessView(
            ResearcherDataFetchOutputData outputData) {

        List<CognitiveDataTable> table = new ArrayList<>();

        for (CognitiveData data : outputData.getRecord()) {

            CognitiveDataTable row = new CognitiveDataTable(
                    data.getDate(),
                    data.getProductivityRating(),
                    ((Number) data.getCognitiveTest()[1]).doubleValue(),
                    data.getMood(),
                    (String) data.getCognitiveTest()[0]
            );

            table.add(row);
        }

        ResearcherDataFetchState state = viewModel.getState();

        state.setTable(table);
        state.setError(null);

        viewModel.setState(state);
        viewModel.notifyStateChanged();
    }

    @Override
    public void prepareFailView(String error) {

        ResearcherDataFetchState state = viewModel.getState();

        state.setError(error);

        viewModel.setState(state);
        viewModel.notifyStateChanged();
    }

    public void switchToGraphView(String testType){
        if("Memory".equals(testType)){
            viewManagerModel.setState(ResearcherGraphViewModel.MEMORY_NAME);
        }
        else if("Attention".equals(testType)){
            viewManagerModel.setState(ResearcherGraphViewModel.ATTENTION_NAME);
        }
        else if("All".equals(testType)){
            viewManagerModel.setState(ResearcherGraphViewModel.MOOD_NAME);
        }
        else{
            return;
        }
        viewManagerModel.notifyViewChanged();
    }


}
