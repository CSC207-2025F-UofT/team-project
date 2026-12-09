package use_case.actual_meal.actual_portion.change_actual_portion;

import entity.DailyFoodLog;
import entity.FoodPortion;
import entity.MealSlot;
import entity.RecordedMeal;
import use_case.actual_meal.ActualMealDataAccessException;
import use_case.actual_meal.ActualMealDataAccessInterface;
import use_case.actual_meal.ActualPortionOption;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * Resizes a consumed portion using its saved nutrition snapshot.
 * Later Food Bank edits therefore do not change the recorded meal.
 */
public final class ChangeActualPortionInteractor implements ChangeActualPortionInputBoundary {
    private final ActualMealDataAccessInterface dataAccess;
    private final ChangeActualPortionOutputBoundary presenter;

    public ChangeActualPortionInteractor(ActualMealDataAccessInterface dataAccess,
                                         ChangeActualPortionOutputBoundary presenter) {
        this.dataAccess = Objects.requireNonNull(dataAccess);
        this.presenter = Objects.requireNonNull(presenter);
    }

    @Override
    public void loadOptions(LocalDate date, String slotId) {
        if (date == null || slotId == null || slotId.isBlank()) {
            presenter.prepareFailView("Please select an actual meal slot.");
            return;
        }
        try {
            DailyFoodLog log = dataAccess.findLogByDate(date);
            if (log == null || log.getActualSlotById(slotId) == null) {
                presenter.prepareFailView("The selected actual meal slot does not exist.");
                return;
            }
            List<ActualPortionOption> options = new ArrayList<>();
            for (RecordedMeal meal : log.getRecordedMeals()) {
                if (slotId.equals(meal.getMealSlotId())) {
                    for (int index = 0; index < meal.getPortions().size(); index++) {
                        FoodPortion portion = meal.getPortions().get(index);
                        options.add(new ActualPortionOption(meal.getId(), index,
                                portion.getFoodName(), portion.getQuantityGrams()));
                    }
                }
            }
            presenter.prepareOptionsView(new ChangeActualPortionOptionsOutputData(options));
        } catch (ActualMealDataAccessException exception) {
            presenter.prepareFailView("Unable to load actual foods. Please try again.");
        }
    }

    @Override
    public void execute(ChangeActualPortionInputData inputData) {
        if (inputData == null || inputData.getDate() == null
                || inputData.getSlotId() == null || inputData.getSlotId().isBlank()
                || inputData.getRecordedMealId() == null
                || inputData.getRecordedMealId().isBlank()
                || inputData.getPortionIndex() < 0) {
            presenter.prepareFailView("Please select a valid actual food portion.");
            return;
        }
        if (!Double.isFinite(inputData.getNewGrams())
                || inputData.getNewGrams() <= 0) {
            presenter.prepareFailView("Enter a positive quantity in grams.");
            return;
        }

        try {
            DailyFoodLog stored = dataAccess.findLogByDate(inputData.getDate());
            MealSlot slot = stored == null ? null
                    : stored.getActualSlotById(inputData.getSlotId());
            RecordedMeal meal = stored == null ? null
                    : stored.getMealById(inputData.getRecordedMealId());
            if (slot == null || meal == null
                    || !inputData.getSlotId().equals(meal.getMealSlotId())
                    || inputData.getPortionIndex() >= meal.getPortions().size()) {
                presenter.prepareFailView("The selected actual food portion no longer exists.");
                return;
            }

            DailyFoodLog updated = copyLog(stored);
            RecordedMeal updatedMeal = updated.getMealById(meal.getId());
            FoodPortion oldPortion = updatedMeal.getPortions()
                    .get(inputData.getPortionIndex());
            FoodPortion replacement;
            try {
                double factor = inputData.getNewGrams()
                        / oldPortion.getQuantityGrams();
                replacement = new FoodPortion(oldPortion.getFoodId(),
                        oldPortion.getFoodName(), inputData.getNewGrams(),
                        oldPortion.getNutrition().scale(factor));
            } catch (IllegalArgumentException exception) {
                presenter.prepareFailView("Food quantity is out of range.");
                return;
            }
            updatedMeal.replacePortion(inputData.getPortionIndex(), replacement);
            dataAccess.saveLog(updated);
            presenter.prepareSuccessView(new ChangeActualPortionOutputData(
                    slot.getName(), oldPortion.getFoodName(), inputData.getNewGrams()));
        } catch (ActualMealDataAccessException exception) {
            presenter.prepareFailView("Unable to update the actual food. Please try again.");
        }
    }

    /** Copies recorded meals before changing a portion in the loaded log. */
    private static DailyFoodLog copyLog(DailyFoodLog original) {
        List<RecordedMeal> meals = new ArrayList<>();
        for (RecordedMeal meal : original.getRecordedMeals()) {
            meals.add(new RecordedMeal(meal.getId(), meal.getMealSlotId(),
                    meal.getConsumedAt(), meal.getPortions()));
        }
        return new DailyFoodLog(original.getId(), original.getDate(),
                original.getActualSlots(), meals);
    }
}
