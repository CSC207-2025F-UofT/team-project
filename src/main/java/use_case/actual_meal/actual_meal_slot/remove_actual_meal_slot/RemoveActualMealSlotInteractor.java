package use_case.actual_meal.actual_meal_slot.remove_actual_meal_slot;

import entity.DailyFoodLog;
import entity.MealSlot;
import entity.RecordedMeal;
import use_case.actual_meal.ActualMealDataAccessException;
import use_case.actual_meal.ActualMealDataAccessInterface;
import use_case.actual_meal.actual_meal_slot.add_actual_meal_slot.ActualMealSlotOption;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * Removes one Actual slot and its recorded meals through a single log save.
 * Planned slots and meals are never changed by this operation.
 */
public final class RemoveActualMealSlotInteractor implements RemoveActualMealSlotInputBoundary {
    private final ActualMealDataAccessInterface dataAccess;
    private final RemoveActualMealSlotOutputBoundary presenter;

    public RemoveActualMealSlotInteractor(
            ActualMealDataAccessInterface dataAccess,
            RemoveActualMealSlotOutputBoundary presenter) {
        this.dataAccess = Objects.requireNonNull(dataAccess);
        this.presenter = Objects.requireNonNull(presenter);
    }

    @Override
    public void loadOptions(LocalDate date) {
        if (date == null) {
            presenter.prepareFailView("Please select a date.");
            return;
        }
        try {
            DailyFoodLog log = dataAccess.findLogByDate(date);
            List<ActualMealSlotOption> options = log == null ? List.of()
                    : log.getActualSlots().stream()
                            .map(slot -> new ActualMealSlotOption(slot.getId(), slot.getName()))
                            .collect(Collectors.toList());
            presenter.prepareOptions(options);
        } catch (ActualMealDataAccessException exception) {
            presenter.prepareFailView(
                    "Unable to load actual meal slots. Please try again.");
        }
    }

    @Override
    public void execute(RemoveActualMealSlotInputData inputData) {
        if (inputData == null || inputData.getDate() == null) {
            presenter.prepareFailView("Please select a date.");
            return;
        }
        if (inputData.getSlotId() == null || inputData.getSlotId().isBlank()) {
            presenter.prepareFailView("Please select an actual meal slot.");
            return;
        }

        LocalDate date = inputData.getDate();
        try {
            DailyFoodLog storedLog = dataAccess.findLogByDate(date);
            MealSlot slot = storedLog == null
                    ? null : storedLog.getActualSlotById(inputData.getSlotId());
            if (slot == null) {
                presenter.prepareFailView("The actual meal slot does not exist.");
                return;
            }

            DailyFoodLog updatedLog = copyLog(storedLog);
            updatedLog.removeActualSlot(slot.getId());
            dataAccess.saveLog(updatedLog);
            presenter.prepareSuccessView(new RemoveActualMealSlotOutputData(
                    date, slot.getId(), slot.getName()));
        } catch (ActualMealDataAccessException exception) {
            presenter.prepareFailView(
                    "Unable to remove the actual meal slot. Please try again.");
        }
    }

    /** Copies the log before removing the slot and its associated meals. */
    private static DailyFoodLog copyLog(DailyFoodLog original) {
        List<RecordedMeal> copiedMeals = new ArrayList<>();
        for (RecordedMeal meal : original.getRecordedMeals()) {
            copiedMeals.add(new RecordedMeal(
                    meal.getId(), meal.getMealSlotId(), meal.getConsumedAt(), meal.getPortions()));
        }
        return new DailyFoodLog(
                original.getId(), original.getDate(), original.getActualSlots(), copiedMeals);
    }
}
