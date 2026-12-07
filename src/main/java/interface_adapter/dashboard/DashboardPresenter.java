package interface_adapter.dashboard;

import interface_adapter.ViewManagerModel;
import interface_adapter.create_prediction.CreatePredictionViewModel;
import interface_adapter.login.LoginViewModel;
import use_case.delete_prediction.DeletePredictionOutputBoundary;
import use_case.delete_prediction.DeletePredictionOutputData;
import use_case.fetch_predictions.FetchPredictionsOutputBoundary;
import use_case.fetch_predictions.FetchPredictionsOutputData;
import view.DashboardView;

public class DashboardPresenter implements FetchPredictionsOutputBoundary, DeletePredictionOutputBoundary {

    private final DashboardViewModel dashboardViewModel;
    private final ViewManagerModel viewManagerModel;

    public DashboardPresenter(DashboardViewModel dashboardViewModel, ViewManagerModel viewManagerModel){
        this.dashboardViewModel = dashboardViewModel;
        this.viewManagerModel = viewManagerModel;
    }

    @Override
    public void prepareSuccessView(FetchPredictionsOutputData outputData){
        final DashboardState state = dashboardViewModel.getState();

        state.setPredictions(outputData.getPredictions());

        dashboardViewModel.notifyStateChanged();
    }

    @Override
    public void prepareSuccessView(DeletePredictionOutputData outputData){

    }

    @Override
    public void prepareFailView(String errorMessage){
        final DashboardState dashboardState = dashboardViewModel.getState();

        dashboardState.setFetchError(errorMessage);

        dashboardViewModel.notifyStateChanged();
    }


    public void switchToLoginView(){
        viewManagerModel.setState(LoginViewModel.VIEW_NAME);
        viewManagerModel.notifyViewChanged();
    }

    public void switchToCreatePredictionView(){
        viewManagerModel.setState(CreatePredictionViewModel.VIEW_NAME);
        viewManagerModel.notifyViewChanged();
    }
}
