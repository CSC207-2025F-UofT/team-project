package interface_adapter.dashboard;

import use_case.delete_prediction.DeletePredictionInputBoundary;
import use_case.delete_prediction.DeletePredictionInputData;

public class DeletePredictionController {

    private final DeletePredictionInputBoundary deletePredictionInteractor;

    public DeletePredictionController(DeletePredictionInputBoundary deletePredictionInteractor){
        this.deletePredictionInteractor = deletePredictionInteractor;
    }

    public void execute(String title){
        final DeletePredictionInputData inputData = new DeletePredictionInputData(title);
        deletePredictionInteractor.execute(inputData);
    }
}
