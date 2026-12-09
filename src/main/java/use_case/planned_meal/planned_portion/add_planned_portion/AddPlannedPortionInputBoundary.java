package use_case.planned_meal.planned_portion.add_planned_portion;
import java.time.LocalDate;

/**
 * Input boundary for creating a daily meal plan.
 */
public interface AddPlannedPortionInputBoundary {

    void execute(AddPlannedPortionInputData inputData);
    void loadOptions(LocalDate date);
    void loadPortions(LocalDate date, String mealSlotId);
}

