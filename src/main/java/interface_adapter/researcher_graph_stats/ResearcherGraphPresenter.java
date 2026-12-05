package interface_adapter.researcher_graph_stats;

import ViewManager.ViewManagerModel;
import entities.CognitiveData;

import interface_adapter.researcher_data_fetch.ResearcherDataFetchState;
import interface_adapter.researcher_data_fetch.ResearcherDataFetchViewModel;
import use_case.researcher_graph_stats.ResearcherGraphOutputBoundary;
import use_case.researcher_graph_stats.ResearcherGraphOutputData;


import java.util.ArrayList;
import java.util.List;

public class ResearcherGraphPresenter implements ResearcherGraphOutputBoundary {
    private final ResearcherGraphViewModel viewModel;
    private final ViewManagerModel viewManagerModel;
    private final ResearcherDataFetchViewModel dataViewModel;
    public ResearcherGraphPresenter(
            ResearcherGraphViewModel viewModel, ViewManagerModel viewManagerModel, ResearcherDataFetchViewModel dataViewModel) {

        this.viewModel = viewModel;
        this.viewManagerModel = viewManagerModel;
        this.dataViewModel = dataViewModel;
    }


    public void prepareSuccessView(
            ResearcherGraphOutputData outputData) {

      ResearcherGraphState state = new ResearcherGraphState();
      ResearcherDataFetchState stateData = dataViewModel.getState();
      viewModel.setState(state);
      state.setTitle(outputData.getTitle());
      state.setType(outputData.getType());
      state.setxTitle(outputData.getxTitle());
      state.setyTitle(outputData.getyTitle());
      state.setxVal(outputData.getxVal());
      state.setyVal(outputData.getyVal());


      switch (stateData.getTestType()){


          case "Memory":
              viewManagerModel.setState(viewModel.MEMORY_NAME);
              break;
          case "Attention":
              viewManagerModel.setState(viewModel.ATTENTION_NAME);
              break;
          case "All":
              viewManagerModel.setState(viewModel.MOOD_NAME);
              break;
          default:
              return;
      }
      viewModel.notifyStateChanged();

      viewManagerModel.notifyViewChanged();
    }


    public void prepareFailView(String error) {

        ResearcherGraphState state = viewModel.getState();

        state.setError(error);

        viewModel.setState(state);
        viewModel.notifyStateChanged();
    }

}
