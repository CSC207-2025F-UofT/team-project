package use_case.planned_meal.planned_portion.remove_planned_portion;

public interface RemovePlannedPortionOutputBoundary {
    void prepareSuccessView(RemovePlannedPortionOutputData outputData);
    void prepareFailView(String errorMessage);
}