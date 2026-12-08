package use_case.planned_meal.planned_portion.add_planned_portion;

import use_case.planned_meal.LoadPlannedPortionsOutputData;

public interface AddPlannedPortionOutputBoundary {
    void prepareSuccessView(AddPlannedPortionOutputData outputData);
    void prepareFailView(String errorMessage);
    void prepareOptionsView(AddPlannedPortionOptionsOutputData outputData);
    void preparePortionsView(LoadPlannedPortionsOutputData outputData);
}
