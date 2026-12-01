package use_case.edit_meal.remove;

public interface RemovePlannedPortionOutputBoundary {
    void prepareSuccessView(RemovePlannedPortionOutputData outputData);
    void prepareFailView(String errorMessage);
}