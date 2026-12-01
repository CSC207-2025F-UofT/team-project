package use_case.edit_meal.add;

import use_case.edit_meal.LoadPlannedPortionsOutputData;

public interface AddPlannedMealOutputBoundary {
    void prepareSuccessView(AddPlannedMealOutputData outputData);
    void prepareFailView(String errorMessage);
    void prepareOptionsView(AddPlannedMealOptionsOutputData outputData);
    void preparePortionsView(LoadPlannedPortionsOutputData outputData);
}
