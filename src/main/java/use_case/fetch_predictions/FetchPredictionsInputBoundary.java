package use_case.fetch_predictions;

public interface FetchPredictionsInputBoundary {

    void execute(FetchPredictionsInputData fetchPredictionsInputData);

    void switchToCreatePredictionView();

    void switchToLoginView();
}
