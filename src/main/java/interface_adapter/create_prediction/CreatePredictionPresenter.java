package interface_adapter.create_prediction;

import interface_adapter.ViewManagerModel;
import interface_adapter.dashboard.DashboardViewModel;
import use_case.create_prediction.CreatePredictionInputData;
import use_case.create_prediction.CreatePredictionOutputBoundary;
import use_case.create_prediction.CreatePredictionOutputData;

public class CreatePredictionPresenter implements CreatePredictionOutputBoundary {

    private final CreatePredictionViewModel createPredictionViewModel;
    private final ViewManagerModel viewManagerModel;

    public CreatePredictionPresenter(CreatePredictionViewModel createPredictionViewModel, ViewManagerModel viewManagerModel){
        this.createPredictionViewModel = createPredictionViewModel;
        this.viewManagerModel = viewManagerModel;

    }

    @Override
    public void prepareSuccessView(CreatePredictionOutputData outputData){
        System.out.println(outputData.getTitle());
        System.out.println(outputData.getDescription());

        viewManagerModel.setState(DashboardViewModel.VIEW_NAME);
        viewManagerModel.notifyViewChanged();
    }

    @Override
    public void prepareFailView(String errorMessage){

        final CreatePredictionState predictionState = createPredictionViewModel.getState();
        predictionState.setPredictionError(errorMessage);
        createPredictionViewModel.notifyStateChanged();
    }



    public void switchToDashboardView(){
        viewManagerModel.setState(DashboardViewModel.VIEW_NAME);
        viewManagerModel.notifyViewChanged();
    }
}

