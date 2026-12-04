package use_case.edit_meal.add;
import java.time.LocalDate;

/**
 * Input boundary for creating a daily meal plan.
 */
public interface AddPlannedMealInputBoundary {

    void execute(AddPlannedMealInputData inputData);
    void loadOptions(LocalDate date);
    void loadPortions(LocalDate date, String mealSlotId);
}

