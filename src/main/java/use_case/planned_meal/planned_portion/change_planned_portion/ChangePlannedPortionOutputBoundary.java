package use_case.planned_meal.planned_portion.change_planned_portion;

public interface ChangePlannedPortionOutputBoundary {
    void prepareSuccessView(ChangePlannedPortionOutputData outputData);

    void prepareFailView(String errorMessage);
}
