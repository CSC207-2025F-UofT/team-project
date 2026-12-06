package use_case.actual_meal.slot;

import java.util.List;

public interface RemoveActualMealSlotOutputBoundary {
    void prepareOptions(List<ActualMealSlotOption> options);

    void prepareSuccessView(RemoveActualMealSlotOutputData outputData);

    void prepareFailView(String errorMessage);
}
