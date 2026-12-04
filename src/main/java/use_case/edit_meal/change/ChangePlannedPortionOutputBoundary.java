package use_case.edit_meal.change;

public interface ChangePlannedPortionOutputBoundary {
    void prepareSuccessView(ChangePlannedPortionOutputData outputData);

    void prepareFailView(String errorMessage);
}
