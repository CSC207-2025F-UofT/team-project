package use_case.actual_meal.actual_meal_slot.add_actual_meal_slot;

import entity.DailyFoodLog;
import entity.MealSlot;
import entity.RecordedMeal;
import use_case.actual_meal.ActualMealDataAccessException;
import use_case.actual_meal.ActualMealDataAccessInterface;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.UUID;

/**
 * Adds a named Actual meal slot without requiring a Planned meal plan.
 * The slot is stored in the date's food log, creating that log if needed.
 */
public final class AddActualMealSlotInteractor
        implements AddActualMealSlotInputBoundary {

    private final ActualMealDataAccessInterface dataAccess;
    private final AddActualMealSlotOutputBoundary presenter;

    public AddActualMealSlotInteractor(
            ActualMealDataAccessInterface dataAccess,
            AddActualMealSlotOutputBoundary presenter) {
        this.dataAccess = Objects.requireNonNull(dataAccess);
        this.presenter = Objects.requireNonNull(presenter);
    }

    @Override
    public void execute(AddActualMealSlotInputData inputData) {
        if (inputData == null || inputData.getDate() == null) {
            presenter.prepareFailView("Please select a date.");
            return;
        }
        if (inputData.getName() == null || inputData.getName().isBlank()) {
            presenter.prepareFailView("Meal slot name cannot be empty.");
            return;
        }

        LocalDate date = inputData.getDate();
        String name = inputData.getName().strip();

        try {
            DailyFoodLog storedLog = dataAccess.findLogByDate(date);
            DailyFoodLog updatedLog = storedLog == null
                    ? new DailyFoodLog(UUID.randomUUID().toString(), date)
                    : copyLog(storedLog);

            MealSlot newSlot =
                    new MealSlot(UUID.randomUUID().toString(), name);
            updatedLog.addActualSlot(newSlot);

            dataAccess.saveLog(updatedLog);

            presenter.prepareSuccessView(
                    new AddActualMealSlotOutputData(
                            date, newSlot.getId(), newSlot.getName()));
        } catch (ActualMealDataAccessException exception) {
            presenter.prepareFailView(
                    "Unable to save the actual meal slot. Please try again.");
        }
    }

    /** Copies the log so a failed save cannot mutate the loaded record. */
    private static DailyFoodLog copyLog(DailyFoodLog original) {
        List<RecordedMeal> copiedMeals = new ArrayList<>();

        for (RecordedMeal meal : original.getRecordedMeals()) {
            copiedMeals.add(new RecordedMeal(
                    meal.getId(),
                    meal.getMealSlotId(),
                    meal.getConsumedAt(),
                    meal.getPortions()));
        }

        return new DailyFoodLog(
                original.getId(),
                original.getDate(),
                original.getActualSlots(),
                copiedMeals);
    }
}
