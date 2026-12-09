package interface_adapter.planned_meal.create_plan;

import use_case.planned_meal.create_plan.CreatePlanInputBoundary;
import use_case.planned_meal.create_plan.CreatePlanInputData;

import java.time.LocalDate;
import java.util.List;
import java.util.Objects;

/** Converts a date and slot names into a Create Plan request. */
public class CreatePlanController {

    private final CreatePlanInputBoundary interactor;

    public CreatePlanController(CreatePlanInputBoundary interactor) {
        this.interactor = Objects.requireNonNull(interactor);
    }

    public void execute(LocalDate date, List<String> mealSlotNames) {
        CreatePlanInputData inputData =
                new CreatePlanInputData(date, mealSlotNames);

        interactor.execute(inputData);
    }
}
