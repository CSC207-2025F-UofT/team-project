package use_case.delete_prediction;

public class DeletePredictionInteractor implements DeletePredictionInputBoundary {
    final DeletePredictionOutputBoundary deletePredictionOutputObject;
    final DeletePredictionDataAccessInterface deletePredictionDataAccessObject;


    public DeletePredictionInteractor(DeletePredictionOutputBoundary deletePredictionOutputBoundary, DeletePredictionDataAccessInterface deletePredictionDataAccessObject){
        this.deletePredictionOutputObject = deletePredictionOutputBoundary;
        this.deletePredictionDataAccessObject = deletePredictionDataAccessObject;
    }

    @Override 
    public void execute(DeletePredictionInputData deletePredictionInputData){
        final String title = deletePredictionInputData.getTitle();
        boolean success = deletePredictionDataAccessObject.delete(title);
        if (!success){
            deletePredictionOutputObject.prepareFailView("Failed to delete prediction");
        }
    }
}
