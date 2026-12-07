package use_case.fetch_predictions;


import entity.Prediction;

import java.util.List;

public class FetchPredictionsInteractor implements FetchPredictionsInputBoundary {
    private final FetchPredictionsOutputBoundary dashboardPresenter;
    private final FetchPredictionsDataAccessInterface fetchPredictionsDataAccessObject;


    public FetchPredictionsInteractor(FetchPredictionsOutputBoundary dashboardPresenter, FetchPredictionsDataAccessInterface fetchPredictionsDataAccessObject){
        this.dashboardPresenter = dashboardPresenter;
        this.fetchPredictionsDataAccessObject = fetchPredictionsDataAccessObject;
    }

    @Override
    public void execute(FetchPredictionsInputData fetchPredictionsInputData){

        List<Prediction> results = fetchPredictionsDataAccessObject.fetch();

        if (results.isEmpty()){
            dashboardPresenter.prepareFailView("No predictions exist");
        } else {

            FetchPredictionsOutputData outputData = new FetchPredictionsOutputData(results);
            dashboardPresenter.prepareSuccessView(outputData);
        }

    }

    public void switchToCreatePredictionView(){
        dashboardPresenter.switchToCreatePredictionView();
    }

    public void switchToLoginView() {
        dashboardPresenter.switchToLoginView();
    }


}
